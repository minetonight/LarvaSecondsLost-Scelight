package io.github.minetonight.larvasecondslostextmod.production;

import io.github.minetonight.larvasecondslostextmod.LarvaGameClock;
import io.github.minetonight.larvasecondslostextmod.LarvaGamePhase;
import io.github.minetonight.larvasecondslostextmod.LarvaPhaseInterval;
import io.github.minetonight.larvasecondslostextmod.LarvaRace;
import io.github.minetonight.larvasecondslostextmod.energy.PlayerEnergyAnalysis;
import io.github.minetonight.larvasecondslostextmod.energy.TownhallAbility;
import io.github.minetonight.larvasecondslostextmod.energy.TownhallEnergyStats;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The skill metrics of epic 23, 3.11 (S26), in loops: P1 townhall uptime until 6:00 with its pauses, the army uptime over the game,
 * P2 chrono efficiency, P3 MULE wait (and the chrono wait), P4 group all-idle, P5 production capacity, and the unpicked candidates
 * (spending quotient, unspent resources, third townhall, townhalls at 6:00, army supply at 6, 8 and 10 min).
 */
public final class PickedMetricsCalculator {

    /** What the calculator reads; everything but the race, the structures, the production and the end is optional. */
    public static final class Inputs {

        final LarvaRace race;

        final PlayerStructures structures;

        final PlayerProductionAnalysis production;

        final int endLoop;

        PlayerEnergyAnalysis energy;

        ChronoWindows chrono = ChronoWindows.none();

        ResearchIntervals.Result research = ResearchIntervals.none();

        ProductionCapacity capacity;

        PlayerStatsSamples samples = PlayerStatsSamples.none();

        Map< LarvaGamePhase, LarvaPhaseInterval > phases = Collections.emptyMap();

        public Inputs( final LarvaRace race, final PlayerStructures structures, final PlayerProductionAnalysis production, final int endLoop ) {
            this.race = race;
            this.structures = structures;
            this.production = production;
            this.endLoop = endLoop;
        }

        public Inputs energy( final PlayerEnergyAnalysis value ) {
            energy = value;
            return this;
        }

        public Inputs chrono( final ChronoWindows value ) {
            chrono = value;
            return this;
        }

        public Inputs research( final ResearchIntervals.Result value ) {
            research = value;
            return this;
        }

        public Inputs capacity( final ProductionCapacity value ) {
            capacity = value;
            return this;
        }

        public Inputs samples( final PlayerStatsSamples value ) {
            samples = value;
            return this;
        }

        public Inputs phases( final Map< LarvaGamePhase, LarvaPhaseInterval > value ) {
            phases = value;
            return this;
        }
    }

    /** P1's window end and the townhall count: 6:00 on the game clock (8,064 loops). */
    public static final int SIX_MINUTES = LarvaGameClock.secondsToLoops( 360 );

    /** The other window end S14 compares (F-18). */
    public static final int SEVEN_MINUTES = LarvaGameClock.secondsToLoops( 420 );

    private PickedMetricsCalculator() {
    }

    /** @return the player's skill metrics */
    public static PlayerSkillMetrics compute( final Inputs in ) {
        final Map< String, WindowSkillMetrics > windows = new LinkedHashMap<>();
        for ( final LarvaGamePhase phase : LarvaGamePhase.values() ) {
            final LarvaPhaseInterval interval = in.phases.get( phase );
            if ( interval != null && interval.getEndLoop() > interval.getStartLoop() )
                windows.put( phase.name(), window( in, interval.getStartLoop(), interval.getEndLoop() ) );
        }
        windows.put( PlayerSkillMetrics.TO6MIN, window( in, 0, Math.min( in.endLoop, SIX_MINUTES ) ) );
        windows.put( PlayerSkillMetrics.TO7MIN, window( in, 0, Math.min( in.endLoop, SEVEN_MINUTES ) ) );
        windows.put( PlayerSkillMetrics.GAME, window( in, 0, in.endLoop ) );
        final Integer[] armySupply = new Integer[ PlayerSkillMetrics.ARMY_SUPPLY_MINUTES.length ];
        for ( int i = 0; i < armySupply.length; i++ ) {
            final int loop = LarvaGameClock.secondsToLoops( 60 * PlayerSkillMetrics.ARMY_SUPPLY_MINUTES[ i ] );
            armySupply[ i ] = loop < in.endLoop ? in.samples.armySupplyAt( loop ) : null;
        }
        return new PlayerSkillMetrics( windows, thirdTownhallLoop( in.structures ), townhallsAt( in.structures, SIX_MINUTES, in.endLoop ), armySupply,
                in.research, in.capacity );
    }

    private static WindowSkillMetrics window( final Inputs in, final int from, final int to ) {
        final WindowSkillMetrics m = new WindowSkillMetrics( from, to );
        m.uptime = in.production.window( from, to );
        m.groupAllIdle = groupAllIdle( in.production, from, to );
        pauses( in.production, from, to, m );
        if ( in.race == LarvaRace.PROTOSS )
            m.chrono = ChronoUse.of( in.chrono, in.production, in.research, from, to );
        if ( in.energy != null )
            energyWaits( in.energy, in.race == LarvaRace.TERRAN ? TownhallAbility.MULE : TownhallAbility.CHRONO_BOOST, from, to, m );
        m.income = in.samples.incomeIn( from, to );
        m.incomePerMinute = in.samples.incomePerMinuteIn( from, to );
        m.unspent = in.samples.meanUnspentIn( from, to );
        if ( in.capacity != null && m.income != null && m.income.doubleValue() > 0.0d ) {
            m.capacity = Double.valueOf( in.capacity.capacityIn( from, to, true ) / m.income.doubleValue() );
            m.capacityArmyOnly = Double.valueOf( in.capacity.capacityIn( from, to, false ) / m.income.doubleValue() );
        }
        return m;
    }

    /** P4 per group: all-idle loops / available loops, townhalls not included. */
    private static Map< ProductionGroup, Double > groupAllIdle( final PlayerProductionAnalysis production, final int from, final int to ) {
        final Map< ProductionGroup, Double > byGroup = new EnumMap<>( ProductionGroup.class );
        for ( final Map.Entry< ProductionGroup, GroupTimeline > entry : production.getGroups().entrySet() ) {
            if ( entry.getKey().isTownhalls() )
                continue;
            final long available = entry.getValue().availableLoopsIn( from, to );
            if ( available > 0 )
                byGroup.put( entry.getKey(), Double.valueOf( (double) entry.getValue().allIdleLoopsIn( from, to ) / available ) );
        }
        return byGroup;
    }

    /** P1 pauses: idle stretches on any townhall, cut to the window, of at least each threshold. */
    private static void pauses( final PlayerProductionAnalysis production, final int from, final int to, final WindowSkillMetrics m ) {
        final int[] thresholds = new int[ WindowSkillMetrics.PAUSE_SECONDS.length ];
        for ( int i = 0; i < thresholds.length; i++ )
            thresholds[ i ] = LarvaGameClock.secondsToLoops( WindowSkillMetrics.PAUSE_SECONDS[ i ] );
        for ( final StructureTimeline timeline : production.getTimelines() ) {
            if ( !timeline.getGroup().isTownhalls() || timeline.getSlot() != ProductionInterval.MAIN_SLOT )
                continue;
            for ( final int[] stretch : idleStretches( timeline ) ) {
                final int length = Math.min( to, stretch[ 1 ] ) - Math.max( from, stretch[ 0 ] );
                for ( int i = 0; i < thresholds.length; i++ )
                    if ( length >= thresholds[ i ] ) {
                        m.pauseCounts[ i ]++;
                        m.pauseLoops[ i ] += length;
                    }
            }
        }
    }

    /** @return the idle spans of the timeline, touching ones joined */
    static List< int[] > idleStretches( final StructureTimeline timeline ) {
        final List< int[] > stretches = new ArrayList<>();
        int[] current = null;
        for ( final StructureTimeline.Span span : timeline.getSpans() ) {
            if ( span.getState() != StructureTimeline.State.IDLE ) {
                current = null;
                continue;
            }
            if ( current != null && current[ 1 ] == span.getStart() )
                current[ 1 ] = span.getEnd();
            else {
                current = new int[] { span.getStart(), span.getEnd() };
                stretches.add( current );
            }
        }
        return stretches;
    }

    /** P3: the mean energy wait (any cast ends it), the wait only the main ability ends, and the main ability's share of the casts. */
    private static void energyWaits( final PlayerEnergyAnalysis energy, final TownhallAbility main, final int from, final int to, final WindowSkillMetrics m ) {
        long waitSum = 0;
        int waits = 0;
        long mainSum = 0;
        int mainWaits = 0;
        int casts = 0;
        int mainCasts = 0;
        for ( final TownhallEnergyStats stats : energy.statsIn( from, to ) ) {
            for ( final TownhallEnergyStats.Wait wait : stats.getWaits() ) {
                waitSum += wait.getLoops();
                waits++;
            }
            for ( final TownhallEnergyStats.Wait wait : stats.waitsEndedBy( main ) ) {
                mainSum += wait.getLoops();
                mainWaits++;
            }
            casts += stats.getCastCount();
            mainCasts += stats.getCasts( main );
        }
        m.energyWaitLoops = waits == 0 ? null : Double.valueOf( (double) waitSum / waits );
        m.energyWaitSumLoops = waitSum;
        m.energyWaitCount = waits;
        m.mainAbilityWaitLoops = mainWaits == 0 ? null : Double.valueOf( (double) mainSum / mainWaits );
        m.mainAbilityShare = casts == 0 ? null : Double.valueOf( (double) mainCasts / casts );
        m.energyMissed = Double.valueOf( energy.energyMissedIn( from, to ) );
        m.townhallLoops = energy.townhallLoopsIn( from, to );
    }

    /** @return the placement loop of the third finished townhall, or null */
    static Integer thirdTownhallLoop( final PlayerStructures structures ) {
        final List< StructureLife > townhalls = new ArrayList<>();
        for ( final StructureLife life : structures.getLives() )
            if ( life.getGroup().isTownhalls() )
                townhalls.add( life );
        if ( townhalls.size() < 3 )
            return null;
        Collections.sort( townhalls, new Comparator< StructureLife >() {
            @Override
            public int compare( final StructureLife a, final StructureLife b ) {
                return Integer.compare( a.getPlacedLoop(), b.getPlacedLoop() );
            }
        } );
        return Integer.valueOf( townhalls.get( 2 ).getPlacedLoop() );
    }

    /** @return finished townhalls alive at the loop (0 when the game ended before it) */
    static int townhallsAt( final PlayerStructures structures, final int loop, final int endLoop ) {
        if ( loop >= endLoop )
            return 0;
        int count = 0;
        for ( final StructureLife life : structures.getLives() )
            if ( life.getGroup().isTownhalls() && life.getStart() <= loop && life.getEnd() > loop )
                count++;
        return count;
    }
}
