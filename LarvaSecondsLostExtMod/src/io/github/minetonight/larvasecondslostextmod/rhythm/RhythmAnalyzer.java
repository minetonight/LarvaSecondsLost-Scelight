package io.github.minetonight.larvasecondslostextmod.rhythm;

import io.github.minetonight.larvasecondslostextmod.LarvaGamePhase;
import io.github.minetonight.larvasecondslostextmod.LarvaPhaseInterval;
import io.github.minetonight.larvasecondslostextmod.LarvaPlayerResourceSnapshot;
import io.github.minetonight.larvasecondslostextmod.supply.SupplyUnits;
import io.github.minetonight.larvasecondslostextmod.supply.SupplyZone;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Facade of the spending rhythm (Epic 22, S05): rounds, gaps, larva waits and the per-round snapshots of one player.
 * {@code LarvaReplayAnalyzer} calls it once per Zerg player after the supply analysis and the phase tables.
 */
public final class RhythmAnalyzer {

    /** Minerals for the cheapest supply-costing larva unit (drone, zergling pair). */
    static final int MINERALS_FOR_UNIT = 50;

    /** Minerals for an overlord, which needs no supply. */
    static final int MINERALS_FOR_OVERLORD = 100;

    /** Supply values are fixed point (×4096) up to this cap. */
    private static final int SUPPLY_CAP = 200 * SupplyUnits.ONE;

    private RhythmAnalyzer() {
    }

    /** @return the supply zones (opening, block, maxed) as {@code [start, end)} loop intervals */
    public static List< int[] > supplyIntervals( final List< SupplyZone > zones ) {
        final List< int[] > intervals = new ArrayList<>();
        if ( zones != null )
            for ( final SupplyZone zone : zones )
                intervals.add( new int[] { zone.getStartLoop(), zone.getEndLoop() } );
        return intervals;
    }

    /** @return the maxed-out zones (200/200) as {@code [start, end)} loop intervals */
    public static List< int[] > maxedIntervals( final List< SupplyZone > zones ) {
        final List< int[] > intervals = new ArrayList<>();
        if ( zones != null )
            for ( final SupplyZone zone : zones )
                if ( zone.getKind() == SupplyZone.Kind.MAXED )
                    intervals.add( new int[] { zone.getStartLoop(), zone.getEndLoop() } );
        return intervals;
    }

    /** Without maxed zones: the could-spend check relies on the snapshot alone. */
    public static PlayerRhythmAnalysis analyzePlayer( final PlayerLarvaLives lives, final List< int[] > supplyIntervals,
            final Map< LarvaGamePhase, LarvaPhaseInterval > phases, final List< LarvaPlayerResourceSnapshot > snapshots ) {
        return analyzePlayer( lives, supplyIntervals, Collections.< int[] >emptyList(), phases, snapshots );
    }

    /**
     * @param lives the player's larva lives and egg starts
     * @param supplyIntervals supply zones as {@code [start, end)} (see {@link #supplyIntervals(List)}); empty without a supply analysis
     * @param maxedIntervals the maxed-out zones (see {@link #maxedIntervals(List)}): a round that ends in one could not spend more
     * @param phases the player's phase intervals
     * @param snapshots the player's resource snapshots, sorted by loop (may be empty)
     */
    public static PlayerRhythmAnalysis analyzePlayer( final PlayerLarvaLives lives, final List< int[] > supplyIntervals,
            final List< int[] > maxedIntervals, final Map< LarvaGamePhase, LarvaPhaseInterval > phases,
            final List< LarvaPlayerResourceSnapshot > snapshots ) {
        final List< SpendingRound > rounds = SpendingRoundDetector.detect( lives.getEggStarts() );
        final List< SpendingGap > gaps = SpendingGapFilter.filter( rounds, lives, supplyIntervals, phases );
        final List< RoundSnapshot > roundSnapshots = new ArrayList<>( rounds.size() );
        for ( final SpendingRound round : rounds )
            roundSnapshots.add( snapshot( round, lives, snapshots, maxedIntervals ) );

        final Map< LarvaGamePhase, Integer > roundCounts = new EnumMap<>( LarvaGamePhase.class );
        for ( final SpendingRound round : rounds ) {
            final LarvaGamePhase phase = RhythmPhases.phaseOf( phases, round.getStartLoop() );
            if ( phase != null )
                roundCounts.put( phase, Integer.valueOf( count( roundCounts, phase ) + 1 ) );
        }
        final Map< LarvaGamePhase, List< SpendingGap > > gapsByPhase = new EnumMap<>( LarvaGamePhase.class );
        for ( final SpendingGap gap : gaps ) {
            if ( gap.getPhase() == null )
                continue;
            List< SpendingGap > list = gapsByPhase.get( gap.getPhase() );
            if ( list == null ) {
                list = new ArrayList<>();
                gapsByPhase.put( gap.getPhase(), list );
            }
            list.add( gap );
        }
        final Map< LarvaGamePhase, LarvaWaitCalculator.PhaseWaits > waits = LarvaWaitCalculator.waitsByPhase( lives.getLives(), phases );
        final Map< LarvaGamePhase, RhythmPhaseStats > stats = new EnumMap<>( LarvaGamePhase.class );
        for ( final LarvaGamePhase phase : LarvaGamePhase.values() ) {
            final LarvaPhaseInterval interval = phases == null ? null : phases.get( phase );
            if ( interval == null || interval.getEndLoop() <= interval.getStartLoop() )
                continue;
            final List< SpendingGap > phaseGaps = gapsByPhase.get( phase );
            final LarvaWaitCalculator.PhaseWaits phaseWaits = waits.get( phase );
            stats.put( phase, RhythmPhaseStats.of( phase, count( roundCounts, phase ),
                    phaseGaps == null ? Collections.< SpendingGap >emptyList() : phaseGaps,
                    phaseWaits == null ? Collections.< Integer >emptyList() : phaseWaits.getWaits(), phaseWaits == null ? 0 : phaseWaits.getUnused() ) );
        }
        return new PlayerRhythmAnalysis( lives.getPlayerId(), rounds, roundSnapshots, gaps, stats, lives.getEggStartsWithoutBirth(),
                lives.getOtherEnds(), lives.getDroneEggs() );
    }

    private static int count( final Map< LarvaGamePhase, Integer > counts, final LarvaGamePhase phase ) {
        final Integer value = counts.get( phase );
        return value == null ? 0 : value.intValue();
    }

    static RoundSnapshot snapshot( final SpendingRound round, final PlayerLarvaLives lives, final List< LarvaPlayerResourceSnapshot > snapshots,
            final List< int[] > maxedIntervals ) {
        final int larvaLeft = lives.larvaCountAt( round.getEndLoop() );
        final LarvaPlayerResourceSnapshot snapshot = firstAtOrAfter( snapshots, round.getEndLoop() );
        final Map< String, Integer > hatched = new LinkedHashMap<>();
        int killed = 0;
        int unhatched = 0;
        for ( final Integer tag : round.getEggTags() ) {
            final List< String > types = lives.getHatchedTypesByEggTag().get( tag );
            if ( types != null && !types.isEmpty() ) {
                for ( final String type : types ) {
                    final Integer old = hatched.get( type );
                    hatched.put( type, Integer.valueOf( old == null ? 1 : old.intValue() + 1 ) );
                }
            } else if ( lives.getEggDeathLoopByTag().containsKey( tag ) )
                killed++;
            else
                unhatched++;
        }
        // The snapshot comes up to 7 s after the round; units that died in between free supply the player did not have at the round end.
        final boolean maxedAtEnd = inside( maxedIntervals, round.getEndLoop() );
        return new RoundSnapshot( larvaLeft, snapshot, !maxedAtEnd && couldSpend( larvaLeft, snapshot ), hatched, killed, unhatched, maxedAtEnd );
    }

    private static boolean inside( final List< int[] > intervals, final int loop ) {
        if ( intervals != null )
            for ( final int[] interval : intervals )
                if ( interval[ 0 ] <= loop && loop < interval[ 1 ] )
                    return true;
        return false;
    }

    /**
     * OQ-6: larva left, and minerals for a unit with a free supply, or minerals for an overlord (which needs no supply). Gas is ignored.
     * An overlord counts only below the 200 cap. A maxed player (198.5 or more at the cap, {@link #isMaxed}) has nothing to spend larva on.
     */
    static boolean couldSpend( final int larvaLeft, final LarvaPlayerResourceSnapshot snapshot ) {
        if ( larvaLeft < 1 || snapshot == null || snapshot.getMineralsCurrent() == null || isMaxed( snapshot ) )
            return false;
        final int minerals = snapshot.getMineralsCurrent().intValue();
        if ( minerals >= MINERALS_FOR_OVERLORD && !isCapReached( snapshot ) )
            return true;
        if ( minerals < MINERALS_FOR_UNIT || snapshot.getFoodUsed() == null || snapshot.getFoodMade() == null )
            return false;
        return Math.min( snapshot.getFoodMade().intValue(), SUPPLY_CAP ) - snapshot.getFoodUsed().intValue() >= SupplyUnits.ONE;
    }

    /** @return true if the supply cap is at 200, so another overlord adds nothing; false if unknown */
    static boolean isCapReached( final LarvaPlayerResourceSnapshot snapshot ) {
        return snapshot != null && snapshot.getFoodMade() != null && snapshot.getFoodMade().intValue() >= SUPPLY_CAP;
    }

    /** @return true if the cap is at 200 and 198.5 or more is used ({@link SupplyUnits#isMaxed(int, int)}); false if unknown */
    public static boolean isMaxed( final LarvaPlayerResourceSnapshot snapshot ) {
        return isCapReached( snapshot ) && snapshot.getFoodUsed() != null
                && SupplyUnits.isMaxed( snapshot.getFoodUsed().intValue(), snapshot.getFoodMade().intValue() );
    }

    /** @return the first snapshot with {@code loop >= loop}, or null; snapshots sorted by loop */
    static LarvaPlayerResourceSnapshot firstAtOrAfter( final List< LarvaPlayerResourceSnapshot > snapshots, final int loop ) {
        if ( snapshots == null || snapshots.isEmpty() )
            return null;
        int low = 0;
        int high = snapshots.size();
        while ( low < high ) {
            final int mid = ( low + high ) >>> 1;
            if ( snapshots.get( mid ).getLoop() < loop )
                low = mid + 1;
            else
                high = mid;
        }
        return low < snapshots.size() ? snapshots.get( low ) : null;
    }
}
