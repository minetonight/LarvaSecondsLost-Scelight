package io.github.minetonight.larvasecondslostextmod.production;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/** Sorted, merged half-open loop intervals {@code [start, end)}: the arithmetic of the production timelines. */
public final class LoopIntervals {

    private static final Comparator< int[] > BY_START = new Comparator< int[] >() {
        @Override
        public int compare( final int[] a, final int[] b ) {
            return a[ 0 ] != b[ 0 ] ? Integer.compare( a[ 0 ], b[ 0 ] ) : Integer.compare( a[ 1 ], b[ 1 ] );
        }
    };

    private LoopIntervals() {
    }

    /** @return the intervals sorted and merged (touching ones joined); empty ones dropped */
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

    /** @return true when a merged list contains the loop */
    static boolean contains( final List< int[] > merged, final int loop ) {
        int low = 0;
        int high = merged.size() - 1;
        while ( low <= high ) {
            final int mid = ( low + high ) >>> 1;
            final int[] interval = merged.get( mid );
            if ( loop < interval[ 0 ] )
                high = mid - 1;
            else if ( loop >= interval[ 1 ] )
                low = mid + 1;
            else
                return true;
        }
        return false;
    }

    /** @return the loops of a merged list inside {@code [from, to)} */
    static long loopsIn( final List< int[] > merged, final int from, final int to ) {
        long loops = 0;
        for ( final int[] interval : merged )
            loops += Math.max( 0, Math.min( to, interval[ 1 ] ) - Math.max( from, interval[ 0 ] ) );
        return loops;
    }

    /** @return the loops of {@code a} that are not in {@code b}, both merged */
    static List< int[] > minus( final List< int[] > a, final List< int[] > b ) {
        final List< int[] > result = new ArrayList<>();
        for ( final int[] interval : a ) {
            int start = interval[ 0 ];
            for ( final int[] cut : b ) {
                if ( cut[ 1 ] <= start || cut[ 0 ] >= interval[ 1 ] )
                    continue;
                if ( cut[ 0 ] > start )
                    result.add( new int[] { start, cut[ 0 ] } );
                start = Math.max( start, cut[ 1 ] );
            }
            if ( start < interval[ 1 ] )
                result.add( new int[] { start, interval[ 1 ] } );
        }
        return result;
    }
}
