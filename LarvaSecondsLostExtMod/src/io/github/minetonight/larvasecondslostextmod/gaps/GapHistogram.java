package io.github.minetonight.larvasecondslostextmod.gaps;

import io.github.minetonight.larvasecondslostextmod.LarvaGameClock;

import java.util.Arrays;
import java.util.List;

/**
 * How often each gap length occurred (Epic 29, D-05): no bins; each gap counts at its length rounded to a whole game clock second, so a
 * 1 s gap stands at 1 on the axis and a 3 s gap at 3. The median is of the exact lengths.
 */
public final class GapHistogram {

    private static final GapHistogram EMPTY = new GapHistogram( new int[ 0 ], 0, null );

    /** The count of each whole second, index 0 to the longest gap. */
    private final int[] counts;

    private final int total;

    private final Double medianLoops;

    private GapHistogram( final int[] counts, final int total, final Double medianLoops ) {
        this.counts = counts;
        this.total = total;
        this.medianLoops = medianLoops;
    }

    /** @return the histogram of the gaps; an empty one for none */
    public static GapHistogram of( final List< Gap > gaps ) {
        if ( gaps.isEmpty() )
            return EMPTY;
        final int[] lengths = new int[ gaps.size() ];
        int maxSecond = 0;
        for ( int i = 0; i < lengths.length; i++ ) {
            lengths[ i ] = gaps.get( i ).getLengthLoops();
            maxSecond = Math.max( maxSecond, LarvaGameClock.roundSeconds( lengths[ i ] ) );
        }
        final int[] counts = new int[ maxSecond + 1 ];
        for ( final int length : lengths )
            counts[ LarvaGameClock.roundSeconds( length ) ]++;
        Arrays.sort( lengths );
        final int middle = lengths.length / 2;
        final double median = lengths.length % 2 == 1 ? lengths[ middle ] : ( lengths[ middle - 1 ] + (double) lengths[ middle ] ) / 2.0d;
        return new GapHistogram( counts, lengths.length, Double.valueOf( median ) );
    }

    /** @return true without a gap */
    public boolean isEmpty() {
        return total == 0;
    }

    /** @return the number of gaps */
    public int getTotal() {
        return total;
    }

    /** @return the longest gap in whole seconds; -1 when empty */
    public int getMaxSecond() {
        return counts.length - 1;
    }

    /** @return how many gaps round to the second; 0 outside the axis */
    public int getCount( final int second ) {
        return second < 0 || second >= counts.length ? 0 : counts[ second ];
    }

    /** @return the highest count of one second; 0 when empty */
    public int getMaxCount() {
        int max = 0;
        for ( final int count : counts )
            max = Math.max( max, count );
        return max;
    }

    /** @return the median length in loops (a mean of the two middle ones for an even count); null when empty */
    public Double getMedianLoops() {
        return medianLoops;
    }
}
