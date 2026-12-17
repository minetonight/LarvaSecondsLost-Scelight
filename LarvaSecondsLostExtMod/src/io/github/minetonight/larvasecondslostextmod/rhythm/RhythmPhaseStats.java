package io.github.minetonight.larvasecondslostextmod.rhythm;

import io.github.minetonight.larvasecondslostextmod.LarvaGameClock;
import io.github.minetonight.larvasecondslostextmod.LarvaGamePhase;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The spending rhythm of one player in one phase (Epic 22, S04): rounds, gaps and larva waits, all in loops. The shown values are the
 * mean of the kept gaps (the spending gap) and the mean wait (the larva wait); the rest is for the dump.
 */
public final class RhythmPhaseStats {

    /** Wait thresholds of the dump: share of larva that waited more than 5, 10 and 15 s (epic 3.1). */
    public static final int[] WAIT_OVER_SECONDS = new int[] { 5, 10, 15 };

    private final LarvaGamePhase phase;

    private final int rounds;

    private final int keptGaps;

    private final long keptGapLoops;

    private final int allGaps;

    private final long allGapLoops;

    private final double allGapMedianLoops;

    private final long subtractedGapLoops;

    private final int waitedLarva;

    private final long waitLoops;

    private final double waitMedianLoops;

    private final int[] waitedOver;

    private final int unusedLarva;

    private RhythmPhaseStats( final LarvaGamePhase phase, final int rounds, final int keptGaps, final long keptGapLoops, final int allGaps,
            final long allGapLoops, final double allGapMedianLoops, final long subtractedGapLoops, final int waitedLarva, final long waitLoops,
            final double waitMedianLoops, final int[] waitedOver, final int unusedLarva ) {
        this.phase = phase;
        this.rounds = rounds;
        this.keptGaps = keptGaps;
        this.keptGapLoops = keptGapLoops;
        this.allGaps = allGaps;
        this.allGapLoops = allGapLoops;
        this.allGapMedianLoops = allGapMedianLoops;
        this.subtractedGapLoops = subtractedGapLoops;
        this.waitedLarva = waitedLarva;
        this.waitLoops = waitLoops;
        this.waitMedianLoops = waitMedianLoops;
        this.waitedOver = waitedOver;
        this.unusedLarva = unusedLarva;
    }

    /**
     * @param phase the phase
     * @param rounds rounds whose start is in the phase
     * @param gaps gaps whose first round is in the phase
     * @param waits waits (loops) of the larva born in the phase that became eggs
     * @param unusedLarva larva born in the phase that died or were alive at the end
     */
    public static RhythmPhaseStats of( final LarvaGamePhase phase, final int rounds, final List< SpendingGap > gaps, final List< Integer > waits,
            final int unusedLarva ) {
        int kept = 0;
        long keptLoops = 0;
        long allLoops = 0;
        long subtracted = 0;
        final List< Integer > lengths = new ArrayList<>();
        for ( final SpendingGap gap : gaps ) {
            allLoops += gap.getLengthLoops();
            subtracted += gap.getSubtractedLoops();
            lengths.add( Integer.valueOf( gap.getLengthLoops() ) );
            if ( gap.isKept() ) {
                kept++;
                keptLoops += gap.getLengthLoops();
            }
        }
        long waitSum = 0;
        final int[] over = new int[ WAIT_OVER_SECONDS.length ];
        for ( final Integer wait : waits ) {
            waitSum += wait.intValue();
            for ( int i = 0; i < WAIT_OVER_SECONDS.length; i++ )
                if ( wait.intValue() > LarvaGameClock.secondsToLoops( WAIT_OVER_SECONDS[ i ] ) )
                    over[ i ]++;
        }
        return new RhythmPhaseStats( phase, rounds, kept, keptLoops, gaps.size(), allLoops, median( lengths ), subtracted, waits.size(), waitSum,
                median( waits ), over, unusedLarva );
    }

    /** @return the median (even count: mean of the two middle values), or -1 when empty */
    static double median( final List< Integer > values ) {
        if ( values.isEmpty() )
            return -1;
        final List< Integer > sorted = new ArrayList<>( values );
        Collections.sort( sorted );
        final int middle = sorted.size() / 2;
        return sorted.size() % 2 == 1 ? sorted.get( middle ).intValue() : ( sorted.get( middle - 1 ).intValue() + sorted.get( middle ).intValue() ) / 2.0;
    }

    public LarvaGamePhase getPhase() {
        return phase;
    }

    public int getRounds() {
        return rounds;
    }

    public int getKeptGaps() {
        return keptGaps;
    }

    public long getKeptGapLoops() {
        return keptGapLoops;
    }

    public int getAllGaps() {
        return allGaps;
    }

    public long getAllGapLoops() {
        return allGapLoops;
    }

    /** @return the median of all gaps in loops, or -1 */
    public double getAllGapMedianLoops() {
        return allGapMedianLoops;
    }

    public long getSubtractedGapLoops() {
        return subtractedGapLoops;
    }

    public int getWaitedLarva() {
        return waitedLarva;
    }

    public long getWaitLoops() {
        return waitLoops;
    }

    /** @return the median wait in loops, or -1 */
    public double getWaitMedianLoops() {
        return waitMedianLoops;
    }

    /** @return larva that waited more than {@code WAIT_OVER_SECONDS[ index ]} */
    public int getWaitedOver( final int index ) {
        return waitedOver[ index ];
    }

    public int getUnusedLarva() {
        return unusedLarva;
    }

    /** @return the spending gap: mean of the kept gaps in loops, or null without a kept gap */
    public Double getSpendingGapLoops() {
        return keptGaps == 0 ? null : Double.valueOf( (double) keptGapLoops / keptGaps );
    }

    /** @return the larva wait: mean wait in loops, or null without a larva that became an egg */
    public Double getLarvaWaitLoops() {
        return waitedLarva == 0 ? null : Double.valueOf( (double) waitLoops / waitedLarva );
    }
}
