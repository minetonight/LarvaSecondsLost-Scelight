package io.github.minetonight.larvasecondslostextmod.rhythm;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/** Half-open loop intervals {@code [start, end)} as {@code int[] { start, end }}: merging and overlap (Epic 22). */
public final class LoopIntervals {

    private static final Comparator< int[] > BY_START = new Comparator< int[] >() {
        @Override
        public int compare( final int[] left, final int[] right ) {
            return left[ 0 ] != right[ 0 ] ? Integer.compare( left[ 0 ], right[ 0 ] ) : Integer.compare( left[ 1 ], right[ 1 ] );
        }
    };

    private LoopIntervals() {
    }

    /** @return the union of the intervals: sorted, disjoint, empty intervals dropped */
    public static List< int[] > merge( final List< int[] > intervals ) {
        final List< int[] > sorted = new ArrayList<>();
        for ( final int[] interval : intervals )
            if ( interval[ 1 ] > interval[ 0 ] )
                sorted.add( new int[] { interval[ 0 ], interval[ 1 ] } );
        Collections.sort( sorted, BY_START );
        final List< int[] > merged = new ArrayList<>();
        for ( final int[] interval : sorted ) {
            final int[] last = merged.isEmpty() ? null : merged.get( merged.size() - 1 );
            if ( last != null && interval[ 0 ] <= last[ 1 ] )
                last[ 1 ] = Math.max( last[ 1 ], interval[ 1 ] );
            else
                merged.add( interval );
        }
        return merged;
    }

    /**
     * @param merged sorted, disjoint intervals (from {@link #merge(List)})
     * @return the loops of {@code [from, to)} covered by them
     */
    public static int overlap( final List< int[] > merged, final int from, final int to ) {
        if ( to <= from || merged.isEmpty() )
            return 0;
        int low = 0;
        int high = merged.size() - 1;
        while ( low < high ) { // first interval whose end is after from
            final int mid = ( low + high ) >>> 1;
            if ( merged.get( mid )[ 1 ] <= from )
                low = mid + 1;
            else
                high = mid;
        }
        int total = 0;
        for ( int i = low; i < merged.size() && merged.get( i )[ 0 ] < to; i++ )
            total += Math.max( 0, Math.min( merged.get( i )[ 1 ], to ) - Math.max( merged.get( i )[ 0 ], from ) );
        return total;
    }
}
