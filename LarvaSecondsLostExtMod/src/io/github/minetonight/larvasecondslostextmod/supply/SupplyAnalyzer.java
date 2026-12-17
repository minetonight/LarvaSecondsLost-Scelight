package io.github.minetonight.larvasecondslostextmod.supply;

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
 * and their overlords; {@link #analyzeTerranProtossPlayer} does the same for a Terran or Protoss player. One call per replay.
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
            byPlayerId.put( playerId, analyzeZergPlayer( events, collected.getTownHalls(), commands, players ) );
        }
        return byPlayerId;
    }

    /** @return one player's rail from its events (also the entry point for tests) */
    public static PlayerSupplyAnalysis analyzeZergPlayer( final PlayerSupplyEvents events, final List< TownHall > townHalls,
            final OverlordEggCommands commands, final SupplyBlockCauseClassifier.Teams teams ) {
        final int playerId = events.getPlayerId();
        final SupplyCapLedger ledger = SupplyCapLedger.build( events.getSamples(), events.getCapChanges() );
        final SupplyBlockCauseClassifier classifier = new SupplyBlockCauseClassifier( playerId, townHalls, teams );

        final Map< Integer, List< Integer > > startsByTag = new HashMap<>();
        for ( final UnitEvent start : events.getEggStarts() ) {
            List< Integer > starts = startsByTag.get( Integer.valueOf( start.getTag() ) );
            if ( starts == null ) {
                starts = new ArrayList<>();
                startsByTag.put( Integer.valueOf( start.getTag() ), starts );
            }
            starts.add( Integer.valueOf( start.getLoop() ) );
        }

        // overlords from eggs, and which egg starts did not cost supply
        final List< ProviderTiming.Finished > births = new ArrayList<>();
        final List< long[] > freeEggs = new ArrayList<>();
        int firstOverlordFromEgg = Integer.MAX_VALUE;
        for ( final UnitEvent birth : events.getBirths() ) {
            if ( !SupplyUnits.isOverlord( birth.getUnitType() ) )
                continue;
            final int start = lastStartBefore( startsByTag, birth.getTag(), birth.getLoop() );
            births.add( new ProviderTiming.Finished( start >= 0 ? start : ProviderTiming.assumedEggStart( birth.getLoop() ), birth.getLoop() ) );
            if ( start >= 0 )
                freeEggs.add( new long[] { birth.getTag(), start } );
            firstOverlordFromEgg = Math.min( firstOverlordFromEgg, birth.getLoop() );
        }

        // killed eggs: overlord eggs are losses, other eggs free their supply
        final List< SupplyLoss > losses = new ArrayList<>();
        final List< ProviderTiming.Killed > killedEggs = new ArrayList<>();
        final List< Integer > freed = new ArrayList<>( events.getFreedSupplyLoops() );
        for ( final UnitEvent death : events.getEggDeaths() ) {
            final int start = lastStartBefore( startsByTag, death.getTag(), death.getLoop() );
            final boolean overlordEgg = start >= 0 && commands.isOverlordEgg( playerId, death.getTag(), start );
            if ( overlordEgg ) {
                freeEggs.add( new long[] { death.getTag(), start } );
                if ( classifier.isEnemyKill( death.getKillerPlayerId() ) ) {
                    killedEggs.add( new ProviderTiming.Killed( start, death.getLoop() ) );
                    losses.add( new SupplyLoss( death.getLoop(), SupplyLoss.Kind.PROVIDER_BUILDING, SupplyUnits.OVERLORD_SUPPLY,
                            classifier.sideOf( death.getX(), death.getY(), death.getLoop() ) ) );
                }
            } else
                freed.add( Integer.valueOf( death.getLoop() ) );
        }
        for ( final CapChange change : events.getCapChanges() )
            if ( !change.isGain() && classifier.isEnemyKill( change.getKillerPlayerId() ) )
                losses.add( new SupplyLoss( change.getLoop(),
                        change.getProvider() == CapChange.Provider.TOWN_HALL ? SupplyLoss.Kind.TOWN_HALL : SupplyLoss.Kind.PROVIDER,
                        -SupplyCapLedger.signedSupply( change, ledger.getTownHallSupply() ),
                        classifier.sideOf( change.getX(), change.getY(), change.getLoop() ) ) );
        sortByLoop( losses );

        final int[] costingEggStarts = costingEggStarts( events.getEggStarts(), freeEggs );
        final int[] freedLoops = toSortedArray( freed );
        final int lastLive = events.getLastLiveLoop();
        final List< SupplyZone > zones = new SupplyBlockDetector( events.getSamples(), ledger, events.getCapChanges(), costingEggStarts, freedLoops,
                firstOverlordFromEgg, lastLive ).detect();

        final ProviderTiming timing = new ProviderTiming( births, killedEggs );
        final List< SupplyBlock > blocks = new ArrayList<>();
        for ( final SupplyZone zone : zones )
            blocks.add( new SupplyBlock( zone, classifier.classify( zone, losses ), timing.linesOf( zone ) ) );
        return new PlayerSupplyAnalysis( playerId, blocks, ledger.getMismatches(), ledger.getTownHallSupply(), lastLive );
    }

    /**
     * One Terran or Protoss player's rail (epic 23, 3.6). Providers are supply depots or pylons (+8 at {@code UnitDone}), command
     * centers or nexuses and supply drops (+8 on a depot, {@link SupplyUnits#SUPPLY_DROP_DELAY_LOOPS} after the cast, lost with the
     * depot). A provider's line runs from its placement to its finish; a supply drop's from the cast to the landing. A provider the
     * enemy killed while building is an attempt, like a killed overlord egg.
     *
     * @param events the player's supply events
     * @param townHalls town halls of every player (the side of a loss)
     * @param costingLoops loops where the player started a unit that costs supply (training and warp-ins), any order
     * @param supplyDrops {cast loop, target depot tag} of the player's supply drops
     * @param windowLoops the cause window: a depot's or a pylon's build time
     * @param teams who is allied
     * @return the rail
     */
    public static PlayerSupplyAnalysis analyzeTerranProtossPlayer( final PlayerSupplyEvents events, final List< TownHall > townHalls,
            final int[] costingLoops, final List< int[] > supplyDrops, final int windowLoops, final SupplyBlockCauseClassifier.Teams teams ) {
        final int playerId = events.getPlayerId();
        final SupplyBlockCauseClassifier classifier = new SupplyBlockCauseClassifier( playerId, townHalls, teams, windowLoops );
        final List< CapChange > changes = new ArrayList<>( events.getCapChanges() );
        final List< ProviderTiming.Finished > finished = new ArrayList<>();
        final Map< Integer, Integer > dropsByDepot = addSupplyDrops( changes, supplyDrops, finished );
        Collections.sort( changes, new java.util.Comparator< CapChange >() {
            @Override
            public int compare( final CapChange left, final CapChange right ) {
                return Integer.compare( left.getLoop(), right.getLoop() );
            }
        } );
        final SupplyCapLedger ledger = SupplyCapLedger.buildTerranProtoss( events.getSamples(), changes );

        final Map< Integer, List< Integer > > startsByTag = startsByTag( events.getProviderStarts() );
        int firstProvider = Integer.MAX_VALUE;
        for ( final CapChange change : events.getCapChanges() ) {
            if ( !change.isGain() || change.getProvider() != CapChange.Provider.SUPPLY_STRUCTURE )
                continue;
            final int start = lastStartBefore( startsByTag, change.getTag(), change.getLoop() );
            finished.add( new ProviderTiming.Finished( start >= 0 ? start : change.getLoop() - windowLoops, change.getLoop() ) );
            firstProvider = Math.min( firstProvider, change.getLoop() );
        }
        sortByDone( finished );

        final List< SupplyLoss > losses = new ArrayList<>();
        final List< ProviderTiming.Killed > killedProviders = new ArrayList<>();
        for ( final UnitEvent death : events.getProviderDeaths() ) {
            if ( !classifier.isEnemyKill( death.getKillerPlayerId() ) )
                continue;
            final int start = lastStartBefore( startsByTag, death.getTag(), death.getLoop() );
            killedProviders.add( new ProviderTiming.Killed( start >= 0 ? start : death.getLoop(), death.getLoop() ) );
            losses.add( new SupplyLoss( death.getLoop(), SupplyLoss.Kind.PROVIDER_BUILDING, SupplyUnits.OVERLORD_SUPPLY,
                    classifier.sideOf( death.getX(), death.getY(), death.getLoop() ) ) );
        }
        for ( final CapChange change : events.getCapChanges() ) {
            if ( change.isGain() || !classifier.isEnemyKill( change.getKillerPlayerId() ) )
                continue;
            final boolean townHall = change.getProvider() == CapChange.Provider.TOWN_HALL;
            final Integer drops = dropsByDepot.get( Integer.valueOf( change.getTag() ) );
            final int supply = -SupplyCapLedger.signedSupply( change, ledger.getTownHallSupply() )
                    + ( townHall || drops == null ? 0 : drops.intValue() * SupplyUnits.OVERLORD_SUPPLY );
            losses.add( new SupplyLoss( change.getLoop(), townHall ? SupplyLoss.Kind.TOWN_HALL : SupplyLoss.Kind.PROVIDER, supply,
                    classifier.sideOf( change.getX(), change.getY(), change.getLoop() ) ) );
        }
        sortByLoop( losses );

        final int[] costing = costingLoops.clone();
        Arrays.sort( costing );
        final int lastLive = events.getLastLiveLoop();
        final List< SupplyZone > zones = new SupplyBlockDetector( events.getSamples(), ledger, changes, costing,
                toSortedArray( events.getFreedSupplyLoops() ), firstProvider, lastLive ).detect();

        final ProviderTiming timing = new ProviderTiming( finished, killedProviders, windowLoops );
        final List< SupplyBlock > blocks = new ArrayList<>();
        for ( final SupplyZone zone : zones )
            blocks.add( new SupplyBlock( zone, classifier.classify( zone, losses ), timing.linesOf( zone ) ) );
        return new PlayerSupplyAnalysis( playerId, blocks, ledger.getMismatches(), ledger.getTownHallSupply(), lastLive, windowLoops );
    }

    /**
     * Adds the supply drops that landed: a gain {@link SupplyUnits#SUPPLY_DROP_DELAY_LOOPS} after the cast on a depot alive then, a
     * loss when that depot dies, and a provider line from the cast to the landing.
     *
     * @return drops that landed per depot tag
     */
    private static Map< Integer, Integer > addSupplyDrops( final List< CapChange > changes, final List< int[] > supplyDrops,
            final List< ProviderTiming.Finished > finished ) {
        final Map< Integer, CapChange > depotDeathByTag = new HashMap<>();
        final java.util.Set< Integer > depots = new java.util.HashSet<>();
        for ( final CapChange change : changes ) {
            if ( change.getProvider() != CapChange.Provider.SUPPLY_STRUCTURE )
                continue;
            if ( change.isGain() )
                depots.add( Integer.valueOf( change.getTag() ) );
            else
                depotDeathByTag.put( Integer.valueOf( change.getTag() ), change );
        }
        final Map< Integer, Integer > dropsByDepot = new HashMap<>();
        for ( final int[] drop : supplyDrops ) {
            final Integer tag = Integer.valueOf( drop[ 1 ] );
            final int landed = drop[ 0 ] + SupplyUnits.SUPPLY_DROP_DELAY_LOOPS;
            final CapChange death = depotDeathByTag.get( tag );
            if ( !depots.contains( tag ) || death != null && death.getLoop() <= landed )
                continue;
            changes.add( CapChange.gain( landed, CapChange.Provider.SUPPLY_DROP, drop[ 1 ] ) );
            if ( death != null )
                changes.add( CapChange.loss( death.getLoop(), CapChange.Provider.SUPPLY_DROP, drop[ 1 ], death.getKillerPlayerId(), death.getX(),
                        death.getY() ) );
            finished.add( new ProviderTiming.Finished( drop[ 0 ], landed, true ) );
            final Integer count = dropsByDepot.get( tag );
            dropsByDepot.put( tag, Integer.valueOf( count == null ? 1 : count.intValue() + 1 ) );
        }
        return dropsByDepot;
    }

    private static Map< Integer, List< Integer > > startsByTag( final List< UnitEvent > starts ) {
        final Map< Integer, List< Integer > > startsByTag = new HashMap<>();
        for ( final UnitEvent start : starts ) {
            List< Integer > loops = startsByTag.get( Integer.valueOf( start.getTag() ) );
            if ( loops == null ) {
                loops = new ArrayList<>();
                startsByTag.put( Integer.valueOf( start.getTag() ), loops );
            }
            loops.add( Integer.valueOf( start.getLoop() ) );
        }
        return startsByTag;
    }

    private static void sortByDone( final List< ProviderTiming.Finished > finished ) {
        Collections.sort( finished, new java.util.Comparator< ProviderTiming.Finished >() {
            @Override
            public int compare( final ProviderTiming.Finished left, final ProviderTiming.Finished right ) {
                return Integer.compare( left.getDoneLoop(), right.getDoneLoop() );
            }
        } );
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

    private static int[] costingEggStarts( final List< UnitEvent > starts, final List< long[] > freeEggs ) {
        final List< Integer > costing = new ArrayList<>();
        for ( final UnitEvent start : starts ) {
            boolean free = false;
            for ( final long[] egg : freeEggs )
                if ( egg[ 0 ] == start.getTag() && egg[ 1 ] == start.getLoop() ) {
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
