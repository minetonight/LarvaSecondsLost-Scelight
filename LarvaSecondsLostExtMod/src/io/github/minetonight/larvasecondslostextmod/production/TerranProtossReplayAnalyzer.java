package io.github.minetonight.larvasecondslostextmod.production;

import io.github.minetonight.larvasecondslostextmod.LarvaGamePhase;
import io.github.minetonight.larvasecondslostextmod.LarvaPhaseInterval;
import io.github.minetonight.larvasecondslostextmod.LarvaRace;
import io.github.minetonight.larvasecondslostextmod.energy.EnergyAnalyzer;
import io.github.minetonight.larvasecondslostextmod.energy.EnergyTownhall;
import io.github.minetonight.larvasecondslostextmod.energy.PlayerEnergyAnalysis;
import io.github.minetonight.larvasecondslostextmod.energy.TownhallAbility;
import io.github.minetonight.larvasecondslostextmod.energy.TownhallCast;
import io.github.minetonight.larvasecondslostextmod.energy.TownhallCastCollector;
import io.github.minetonight.larvasecondslostextmod.queens.ReplayCommandStream;
import io.github.minetonight.larvasecondslostextmod.supply.PlayerSupplyAnalysis;
import io.github.minetonight.larvasecondslostextmod.supply.PlayerSupplyEvents;
import io.github.minetonight.larvasecondslostextmod.supply.SupplyAnalyzer;
import io.github.minetonight.larvasecondslostextmod.supply.SupplyBlock;
import io.github.minetonight.larvasecondslostextmod.supply.SupplyBlockCauseClassifier;
import io.github.minetonight.larvasecondslostextmod.supply.SupplyEventCollector;
import io.github.minetonight.larvasecondslostextmod.supply.SupplyUnits;
import io.github.minetonight.larvasecondslostextmod.supply.SupplyZone;
import hu.scelightapi.sc2.rep.model.IEvent;
import hu.scelightapi.sc2.rep.model.trackerevents.ITrackerEvents;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The Terran and Protoss players of one replay (epic 23): one pass over the tracker events, one over the commands, then per player the
 * structures, the townhall energy, the production intervals, the warp gate cooldowns and the uptimes. {@code LarvaReplayAnalyzer} calls it for the T/P player of a TvZ or PvZ game.
 */
public final class TerranProtossReplayAnalyzer {

    /** A player to analyze. */
    public static final class Player {

        final int playerId;

        /** The player's user id; the first partner's in archon mode. */
        final int userId;

        /** All user ids of the player: more than one in archon mode (Epic 37). */
        final int[] userIds;

        final LarvaRace race;

        final Map< LarvaGamePhase, LarvaPhaseInterval > phases;

        final List< int[] > supplySamples;

        final int endLoop;

        final LarvaRace opponentRace;

        /**
         * @param playerId the tracker player id
         * @param userId the user id of the player's commands
         * @param race {@link LarvaRace#TERRAN} or {@link LarvaRace#PROTOSS}
         */
        public Player( final int playerId, final int userId, final LarvaRace race ) {
            this( playerId, userId, race, Collections.< LarvaGamePhase, LarvaPhaseInterval >emptyMap(), Collections.< int[] >emptyList() );
        }

        /**
         * @param playerId the tracker player id
         * @param userId the user id of the player's commands
         * @param race {@link LarvaRace#TERRAN} or {@link LarvaRace#PROTOSS}
         * @param phases the player's phases (uptime per phase)
         * @param supplySamples {loop, foodUsed, foodMade} of the player's {@code PlayerStats}, in loop order (maxed loops are not available)
         */
        public Player( final int playerId, final int userId, final LarvaRace race, final Map< LarvaGamePhase, LarvaPhaseInterval > phases,
                final List< int[] > supplySamples ) {
            this( playerId, userId, race, phases, supplySamples, Integer.MAX_VALUE );
        }

        /**
         * @param endLoop the player's leave ({@link TerranProtossReplayAnalyzer#leaveLoopOf}): the analysis stops there; the winner may
         *            stay on the victory screen long after
         */
        public Player( final int playerId, final int userId, final LarvaRace race, final Map< LarvaGamePhase, LarvaPhaseInterval > phases,
                final List< int[] > supplySamples, final int endLoop ) {
            this( playerId, userId, race, phases, supplySamples, endLoop, LarvaRace.ZERG );
        }

        /** @param opponentRace the other player's race: the matchup's bucket (Epic 24: every T/P matchup is ranked) */
        public Player( final int playerId, final int userId, final LarvaRace race, final Map< LarvaGamePhase, LarvaPhaseInterval > phases,
                final List< int[] > supplySamples, final int endLoop, final LarvaRace opponentRace ) {
            this( playerId, new int[] { userId }, race, phases, supplySamples, endLoop, opponentRace );
        }

        /** @param userIds the user ids of everyone who plays the player (archon mode: several) */
        public Player( final int playerId, final int[] userIds, final LarvaRace race, final Map< LarvaGamePhase, LarvaPhaseInterval > phases,
                final List< int[] > supplySamples, final int endLoop, final LarvaRace opponentRace ) {
            this.opponentRace = opponentRace;
            this.endLoop = endLoop;
            this.playerId = playerId;
            this.userIds = userIds.clone();
            this.userId = userIds[ 0 ];
            this.race = race;
            this.phases = phases;
            this.supplySamples = supplySamples;
        }
    }

    private static final String GAME_USER_LEAVE = "GameUserLeave";

    private static final String USER_LEAVE = "UserLeave";

    private static final String NEXUS = "Nexus";

    private static final String ORBITAL = "OrbitalCommand";

    /** A T/P player of a 1v1 against Zerg: only the player is its own ally. */
    private static final SupplyBlockCauseClassifier.Teams SELF_ONLY = new SupplyBlockCauseClassifier.Teams() {
        @Override
        public boolean areAllies( final int playerId, final int otherPlayerId ) {
            return playerId == otherPlayerId;
        }
    };

    private TerranProtossReplayAnalyzer() {
    }

    /**
     * @param trackerEvents the replay's tracker events; may be null
     * @param gameEvents the replay's game events; may be null
     * @param players the players to analyze
     * @param baseBuild the replay's base build
     * @param endLoop the replay end; a player's analysis ends at the earlier of it and the player's leave
     * @return the analysis per tracker player id, in the order of the players
     */
    public static Map< Integer, TerranProtossPlayerAnalysis > analyze( final IEvent[] trackerEvents, final IEvent[] gameEvents, final List< Player > players, final int baseBuild,
            final int endLoop ) {
        final StructureEventCollector structures = new StructureEventCollector();
        final TrainedBirthCollector births = new TrainedBirthCollector();
        final WarpInCollector warpIns = new WarpInCollector();
        final ResearchEventCollector research = new ResearchEventCollector();
        final PlayerStatsSamples.Collector stats = new PlayerStatsSamples.Collector();
        final List< int[] > deaths = new ArrayList<>();
        if ( trackerEvents != null )
            for ( final IEvent event : trackerEvents )
                if ( event != null ) {
                    structures.onEvent( event );
                    births.onEvent( event );
                    warpIns.onEvent( event );
                    research.onEvent( event );
                    stats.onEvent( event );
                    addDeath( event, deaths );
                }
        final Map< Integer, TownhallCastCollector > castsByPlayerId = new LinkedHashMap<>();
        final List< ReplayCommandStream.Listener > listeners = new ArrayList<>();
        listeners.add( structures.landCommandListener() );
        final ResearchCommandCollector researchCommands = new ResearchCommandCollector( TrainTimeTable.packaged() );
        final List< int[] > userIdsByPlayer = new ArrayList<>();
        for ( final Player player : players ) {
            userIdsByPlayer.add( player.userIds );
            final TownhallCastCollector casts = new TownhallCastCollector();
            casts.collectMules( trackerEvents, player.playerId );
            castsByPlayerId.put( Integer.valueOf( player.playerId ), casts );
            listeners.add( casts.commandListener( player.userId ) );
            listeners.add( warpIns.commandListener( player.userId ) );
            listeners.add( researchCommands.commandListener( player.userId ) );
        }
        ReplayCommandStream.read( gameEvents, deaths, ReplayCommandStream.ofPlayers( userIdsByPlayer, new ReplayCommandStream.Listener() {
            @Override
            public void onCommand( final ReplayCommandStream.Command command ) {
                for ( final ReplayCommandStream.Listener listener : listeners )
                    listener.onCommand( command );
            }
        } ) );
        final SupplyEventCollector.Result supplyEvents = SupplyEventCollector.collect( trackerEvents );
        final int lastGameEventLoop = lastGameEventLoop( gameEvents );
        final TrainTimeTable table = TrainTimeTable.packaged();
        final Map< Integer, TerranProtossPlayerAnalysis > byPlayerId = new LinkedHashMap<>();
        for ( final Player player : players ) {
            final Integer key = Integer.valueOf( player.playerId );
            final int playerEnd = Math.min( endLoop, player.endLoop );
            final PlayerStructures own = structures.structuresOf( player.playerId, playerEnd );
            final PlayerEnergyAnalysis energy = EnergyAnalyzer.analyze( player.playerId, player.race, energyTownhallsOf( own, player.race ),
                    castsByPlayerId.get( key ), baseBuild, lastGameEventLoop, playerEnd );
            final ChronoWindows chrono = chronoWindowsOf( energy, table );
            final ProductionIntervalBuilder.Result intervals = ProductionIntervalBuilder.build( own, births.birthsOf( player.playerId ), table,
                    baseBuild, chrono );
            final WarpGateModel.Result warpGates = WarpGateModel.build( own, warpIns.warpInsOf( player.playerId ), warpIns.selectionsOf( player.userId ),
                    table, baseBuild, chrono );
            final List< WarpIn > playerWarpIns = warpIns.warpInsOf( player.playerId );
            final PlayerSupplyAnalysis supply = supplyOf( player, supplyEvents, intervals, playerWarpIns, energy );
            final PlayerProductionAnalysis production = ProductionAnalyzer.analyze( own, intervals, warpGates,
                    supply != null ? maxedOf( supply, playerEnd ) : MaxedIntervals.of( player.supplySamples, playerEnd ), player.phases, playerEnd );
            // the Terran research too since 2026-12-16 (tech labs and research buildings, for the Research group)
            // 2026-12-17: with the research still running at the player's end, from its command
            final ResearchIntervals.Result researchIntervals = ResearchIntervals.build( research.structuresOf( player.playerId, playerEnd ),
                    research.upgradesOf( player.playerId ), researchCommands.ordersOf( player.userId ), playerEnd, table, baseBuild, chrono );
            final PlayerSkillMetrics skill = PickedMetricsCalculator.compute( new PickedMetricsCalculator.Inputs( player.race, own, production, playerEnd )
                    .energy( energy ).chrono( chrono ).research( researchIntervals ).samples( stats.samplesOf( player.playerId ) ).phases( player.phases )
                    .capacity( ProductionCapacity.build( own, intervals, warpGates, production, table, baseBuild ) ) );
            byPlayerId.put( key, new TerranProtossPlayerAnalysis( player.playerId, player.race, own, energy, intervals, warpGates, production, skill,
                    supply, player.phases, baseBuild, table.isMeasured( baseBuild ), playerEnd, chrono, player.opponentRace,
                    startingWorkersOf( stats.samplesOf( player.playerId ) ) ) );
        }
        return byPlayerId;
    }

    /** @return the active workers of the first sample (Epic 27, OQ-2: 8 in patch 5.0.16, 12 otherwise); null without samples */
    static Integer startingWorkersOf( final PlayerStatsSamples samples ) {
        return samples.getSamples().isEmpty() ? null : Integer.valueOf( samples.getSamples().get( 0 ).workersActive );
    }

    /**
     * @return the player's supply rail (epic 23, 3.6): costing events are the starts of supply-costing production intervals and the
     *         warp-ins; supply drops come from the energy casts with a target. Null without samples.
     */
    static PlayerSupplyAnalysis supplyOf( final Player player, final SupplyEventCollector.Result supplyEvents, final ProductionIntervalBuilder.Result intervals,
            final List< WarpIn > warpIns, final PlayerEnergyAnalysis energy ) {
        final PlayerSupplyEvents events = supplyEvents.getEventsByPlayerId().get( Integer.valueOf( player.playerId ) );
        if ( events == null || events.getSamples().isEmpty() )
            return null;
        final List< Integer > costing = new ArrayList<>();
        for ( final ProductionInterval interval : intervals.all() )
            if ( SupplyUnits.costsTerranProtossSupply( interval.getUnitType() ) )
                costing.add( Integer.valueOf( interval.getStart() ) );
        for ( final WarpIn warpIn : warpIns )
            costing.add( Integer.valueOf( warpIn.getLoop() ) );
        final int[] costingLoops = new int[ costing.size() ];
        for ( int i = 0; i < costingLoops.length; i++ )
            costingLoops[ i ] = costing.get( i ).intValue();
        final List< int[] > drops = new ArrayList<>();
        for ( final TownhallCast cast : energy.getCasts( TownhallAbility.SUPPLY_DROP ) )
            if ( cast.getTargetTag() != null )
                drops.add( new int[] { cast.getLoop(), cast.getTargetTag().intValue() } );
        final int window = player.race == LarvaRace.PROTOSS ? SupplyUnits.PYLON_BUILD_LOOPS : SupplyUnits.DEPOT_BUILD_LOOPS;
        return SupplyAnalyzer.analyzeTerranProtossPlayer( events, supplyEvents.getTownHalls(), costingLoops, drops, window, SELF_ONLY );
    }

    /**
     * @return the maxed zones of the supply rail, the one maxed rule of the module (OQ-6), clipped to the game. A maxed zone that lasts
     *         to the last sample runs to {@code endLoop}, as {@link MaxedIntervals} did: the samples of some players stop before the replay
     *         ends.
     */
    static List< int[] > maxedOf( final PlayerSupplyAnalysis supply, final int endLoop ) {
        final List< int[] > maxed = new ArrayList<>();
        for ( final SupplyBlock block : supply.getBlocks() ) {
            final SupplyZone zone = block.getZone();
            if ( zone.getKind() != SupplyZone.Kind.MAXED || zone.getStartLoop() >= endLoop )
                continue;
            final int end = zone.getEndEdge() == SupplyZone.Edge.GAME_END ? endLoop : Math.min( zone.getEndLoop(), endLoop );
            maxed.add( new int[] { zone.getStartLoop(), end } );
        }
        return Collections.unmodifiableList( LoopIntervals.merge( maxed ) );
    }

    /** @return the chrono boosts on the player's structures, from the casts the energy analysis kept */
    static ChronoWindows chronoWindowsOf( final PlayerEnergyAnalysis energy, final TrainTimeTable table ) {
        final List< int[] > boosts = new ArrayList<>();
        for ( final TownhallCast cast : energy.getCasts( TownhallAbility.CHRONO_BOOST ) )
            if ( cast.getTargetTag() != null )
                boosts.add( new int[] { cast.getLoop(), cast.getTargetTag().intValue() } );
        return boosts.isEmpty() ? ChronoWindows.none() : ChronoWindows.of( boosts, table.getChronoLoops(), table.getChronoFactor() );
    }

    /**
     * @return the townhalls with energy (3.5): orbitals from the end of their morph, nexuses from their finish, in display order
     */
    static List< EnergyTownhall > energyTownhallsOf( final PlayerStructures structures, final LarvaRace race ) {
        final List< EnergyTownhall > townhalls = new ArrayList<>();
        for ( final StructureLife life : structures.getLives() ) {
            if ( !life.getGroup().isTownhalls() )
                continue;
            final Integer energyStart = energyStartOf( life );
            if ( energyStart != null && life.getGroup().getRace() == race )
                townhalls.add( new EnergyTownhall( life.getTag(), race, energyStart.intValue(), life.getEnd() ) );
        }
        return townhalls;
    }

    /** @return the first loop the townhall is a nexus or an orbital command, or null for a CC or fortress over its whole life */
    static Integer energyStartOf( final StructureLife life ) {
        if ( NEXUS.equals( life.getStartType() ) || ORBITAL.equals( life.getStartType() ) )
            return Integer.valueOf( life.getStart() );
        for ( final Integer loop : life.getTypeChangeLoops() )
            if ( ORBITAL.equals( ProductionStructureType.groundTypeOf( life.typeAt( loop.intValue() ) ) ) )
                return loop;
        return null;
    }

    /**
     * @param gameEvents the replay's game events; may be null
     * @param userId the player's user id
     * @param replayEndLoop the replay end
     * @return the loop of the player's first {@code GameUserLeave} (older builds: {@code UserLeave}), at most the replay end; the replay
     *         end without one
     */
    public static int leaveLoopOf( final IEvent[] gameEvents, final int userId, final int replayEndLoop ) {
        if ( gameEvents != null )
            for ( final IEvent event : gameEvents )
                if ( event != null && event.getUserId() == userId
                        && ( GAME_USER_LEAVE.equals( event.getName() ) || USER_LEAVE.equals( event.getName() ) ) )
                    return Math.min( event.getLoop(), replayEndLoop );
        return replayEndLoop;
    }

    /**
     * @param userIds the user ids of everyone who plays the player
     * @return the loop at which the last of them left ({@link #leaveLoopOf(IEvent[], int, int)}): an archon team plays on while one partner
     *         is in the game (Epic 37, D-07)
     */
    public static int leaveLoopOf( final IEvent[] gameEvents, final int[] userIds, final int replayEndLoop ) {
        int last = 0;
        for ( final int userId : userIds )
            last = Math.max( last, leaveLoopOf( gameEvents, userId, replayEndLoop ) );
        return last;
    }

    /**
     * The end of a player's game (F-22): the leave, or the last sample with supply if that comes first. The game writes a last sample
     * when the game ends, so a winner's time on the victory screen falls after it; a player wiped out, or a tracker stream cut short,
     * has no later sample with supply either.
     *
     * @param leaveLoop the player's leave, see {@link #leaveLoopOf}
     * @param supplySamples {loop, foodUsed, foodMade} in loop order; may be null
     * @return the earlier of the leave and the last sample with supply; the leave without such a sample
     */
    public static int endLoopOf( final int leaveLoop, final List< int[] > supplySamples ) {
        if ( supplySamples != null )
            for ( int i = supplySamples.size() - 1; i >= 0; i-- ) {
                final int[] sample = supplySamples.get( i );
                if ( sample[ 1 ] > 0 || sample[ 2 ] > 0 )
                    return Math.min( leaveLoop, sample[ 0 ] );
            }
        return leaveLoop;
    }

    /** @return the loop of the last game event other than a leave, or -1 without one */
    static int lastGameEventLoop( final IEvent[] gameEvents ) {
        int last = -1;
        if ( gameEvents != null )
            for ( final IEvent event : gameEvents )
                if ( event != null && !GAME_USER_LEAVE.equals( event.getName() ) && !USER_LEAVE.equals( event.getName() ) )
                    last = Math.max( last, event.getLoop() );
        return last;
    }

    /** Adds {loop, tag} of a unit death to the list (dead units leave control groups in {@link ReplayCommandStream}). */
    public static void addDeath( final IEvent event, final List< int[] > deaths ) {
        if ( event.getId() != ITrackerEvents.ID_UNIT_DIED )
            return;
        final Object index = event.get( "unitTagIndex" );
        final Object recycle = event.get( "unitTagRecycle" );
        if ( index instanceof Number && recycle instanceof Number )
            deaths.add( new int[] { event.getLoop(), ( (Number) index ).intValue() << 18 | ( (Number) recycle ).intValue() } );
    }
}
