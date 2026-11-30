package hu.aleks.larvasecondslostextmod.supply;

import hu.scelightapi.sc2.rep.model.IEvent;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The supply rail of every Zerg player of a replay (Epic 21): collects the events, rebuilds the cap, finds the zones, their causes
 * and their overlords. One call per replay.
 */
public final class SupplyAnalyzer {

    /** What the analysis needs to know about players. */
    public interface PlayerInfo extends OverlordEggCommands.PlayerIds, SupplyBlockCauseClassifier.Teams {
        // nothing more
    }

    private SupplyAnalyzer() {
    }

    /**
     * @param trackerEvents the replay's tracker events; may be null
     * @param gameEvents the replay's game events (for killed overlord eggs); may be null
     * @param players user, player and team mapping
     * @return the analysis per tracker player id, for every Zerg player with samples, in player order
     */
    public static Map< Integer, PlayerSupplyAnalysis > analyze( final IEvent[] trackerEvents, final IEvent[] gameEvents, final PlayerInfo players ) {
        final SupplyEventCollector.Result collected = SupplyEventCollector.collect( trackerEvents );
        final OverlordEggCommands commands = gameEvents == null ? OverlordEggCommands.none()
                : OverlordEggCommands.collect( gameEvents, collected.getDeaths(), players );
        final Map< Integer, PlayerSupplyAnalysis > byPlayerId = new LinkedHashMap<>();
        for ( final Integer playerId : collected.getZergPlayerIds() ) {
            final PlayerSupplyEvents events = collected.getEventsByPlayerId().get( playerId );
            if ( events == null || events.getSamples().isEmpty() )
                continue;
            byPlayerId.put( playerId, analyzePlayer( events, collected.getTownHalls(), commands, players ) );
        }
        return byPlayerId;
    }

    /** @return one player's rail from its events (also the entry point for tests) */
    public static PlayerSupplyAnalysis analyzePlayer( final PlayerSupplyEvents events, final List< TownHall > townHalls,
            final OverlordEggCommands commands, final SupplyBlockCauseClassifier.Teams teams ) {
        final int playerId = events.getPlayerId();
        final SupplyCapLedger ledger = SupplyCapLedger.build( events.getSamples(), events.getCapChanges() );
        final SupplyBlockCauseClassifier classifier = new SupplyBlockCauseClassifier( playerId, townHalls, teams );

        final Map< Integer, List< Integer > > startsByTag = new HashMap<>();
        for ( final EggEvent start : events.getEggStarts() ) {
            List< Integer > starts = startsByTag.get( Integer.valueOf( start.getEggTag() ) );
            if ( starts == null ) {
                starts = new ArrayList<>();
                startsByTag.put( Integer.valueOf( start.getEggTag() ), starts );
            }
            starts.add( Integer.valueOf( start.getLoop() ) );
        }

        // overlords from eggs, and which egg starts did not cost supply
        final List< OverlordTiming.Birth > births = new ArrayList<>();
        final List< long[] > freeEggs = new ArrayList<>();
        int firstOverlordFromEgg = Integer.MAX_VALUE;
        for ( final EggEvent birth : events.getBirths() ) {
            if ( !SupplyUnits.isOverlord( birth.getUnitType() ) )
                continue;
            final int start = lastStartBefore( startsByTag, birth.getEggTag(), birth.getLoop() );
            births.add( new OverlordTiming.Birth( start >= 0 ? start : OverlordTiming.assumedEggStart( birth.getLoop() ), birth.getLoop() ) );
            if ( start >= 0 )
                freeEggs.add( new long[] { birth.getEggTag(), start } );
            firstOverlordFromEgg = Math.min( firstOverlordFromEgg, birth.getLoop() );
        }

        // killed eggs: overlord eggs are losses, other eggs free their supply
        final List< SupplyLoss > losses = new ArrayList<>();
        final List< OverlordTiming.KilledEgg > killedEggs = new ArrayList<>();
        final List< Integer > freed = new ArrayList<>( events.getFreedSupplyLoops() );
        for ( final EggEvent death : events.getEggDeaths() ) {
            final int start = lastStartBefore( startsByTag, death.getEggTag(), death.getLoop() );
            final boolean overlordEgg = start >= 0 && commands.isOverlordEgg( playerId, death.getEggTag(), start );
            if ( overlordEgg ) {
                freeEggs.add( new long[] { death.getEggTag(), start } );
                if ( classifier.isEnemyKill( death.getKillerPlayerId() ) ) {
                    killedEggs.add( new OverlordTiming.KilledEgg( start, death.getLoop() ) );
                    losses.add( new SupplyLoss( death.getLoop(), SupplyLoss.Kind.OVERLORD_EGG, SupplyUnits.OVERLORD_SUPPLY,
                            classifier.sideOf( death.getX(), death.getY(), death.getLoop() ) ) );
                }
            } else
                freed.add( Integer.valueOf( death.getLoop() ) );
        }
        for ( final CapChange change : events.getCapChanges() )
            if ( !change.isGain() && classifier.isEnemyKill( change.getKillerPlayerId() ) )
                losses.add( new SupplyLoss( change.getLoop(),
                        change.getProvider() == CapChange.Provider.TOWN_HALL ? SupplyLoss.Kind.TOWN_HALL : SupplyLoss.Kind.OVERLORD,
                        -SupplyCapLedger.signedSupply( change, ledger.getTownHallSupply() ),
                        classifier.sideOf( change.getX(), change.getY(), change.getLoop() ) ) );
        sortByLoop( losses );

        final int[] costingEggStarts = costingEggStarts( events.getEggStarts(), freeEggs );
        final int[] freedLoops = toSortedArray( freed );
        final int lastLive = events.getLastLiveLoop();
        final List< SupplyZone > zones = new SupplyBlockDetector( events.getSamples(), ledger, events.getCapChanges(), costingEggStarts, freedLoops,
                firstOverlordFromEgg, lastLive ).detect();

        final OverlordTiming timing = new OverlordTiming( births, killedEggs );
        final List< SupplyBlock > blocks = new ArrayList<>();
        for ( final SupplyZone zone : zones )
            blocks.add( new SupplyBlock( zone, classifier.classify( zone, losses ), timing.eggsOf( zone ) ) );
        return new PlayerSupplyAnalysis( playerId, blocks, ledger.getMismatches(), ledger.getTownHallSupply(), lastLive );
    }

    private static int lastStartBefore( final Map< Integer, List< Integer > > startsByTag, final int tag, final int loop ) {
        final List< Integer > starts = startsByTag.get( Integer.valueOf( tag ) );
        int found = -1;
        if ( starts != null )
            for ( final Integer start : starts )
                if ( start.intValue() <= loop )
                    found = start.intValue();
        return found;
    }

    private static int[] costingEggStarts( final List< EggEvent > starts, final List< long[] > freeEggs ) {
        final List< Integer > costing = new ArrayList<>();
        for ( final EggEvent start : starts ) {
            boolean free = false;
            for ( final long[] egg : freeEggs )
                if ( egg[ 0 ] == start.getEggTag() && egg[ 1 ] == start.getLoop() ) {
                    free = true;
                    break;
                }
            if ( !free )
                costing.add( Integer.valueOf( start.getLoop() ) );
        }
        return toSortedArray( costing );
    }

    private static int[] toSortedArray( final List< Integer > values ) {
        final int[] array = new int[ values.size() ];
        for ( int i = 0; i < array.length; i++ )
            array[ i ] = values.get( i ).intValue();
        Arrays.sort( array );
        return array;
    }

    private static void sortByLoop( final List< SupplyLoss > losses ) {
        Collections.sort( losses, new java.util.Comparator< SupplyLoss >() {
            @Override
            public int compare( final SupplyLoss left, final SupplyLoss right ) {
                return Integer.compare( left.getLoop(), right.getLoop() );
            }
        } );
    }
}
