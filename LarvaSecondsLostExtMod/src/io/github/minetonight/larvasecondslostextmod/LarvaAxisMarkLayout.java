package io.github.minetonight.larvasecondslostextmod;

import java.util.ArrayList;
import java.util.List;

/**
 * Places the labels under a time axis (Epic 33, D-05): {@code 0:00} and the length first in row 0, then each mark's label, in the given
 * order, in the first row where it overlaps no other label. A label is centered on its tick and kept inside the axis. Pure.
 */
final class LarvaAxisMarkLayout {

    /** Each mark's label left edge. */
    final int[] lefts;

    /** Each mark's label row, 0 being the row of {@code 0:00}. */
    final int[] rows;

    /** The rows in use, at least 1. */
    final int rowCount;

    private LarvaAxisMarkLayout( final int[] lefts, final int[] rows, final int rowCount ) {
        this.lefts = lefts;
        this.rows = rows;
        this.rowCount = rowCount;
    }

    /**
     * @param axisLeft the axis' left end, where {@code 0:00} starts
     * @param axisRight the axis' right end, where the length label ends
     * @param startWidth the width of {@code 0:00}
     * @param endWidth the width of the length label
     * @param xs each mark's tick x
     * @param widths each mark's label width
     * @param gap the space kept between two labels of a row
     */
    static LarvaAxisMarkLayout place( final int axisLeft, final int axisRight, final int startWidth, final int endWidth, final int[] xs,
            final int[] widths, final int gap ) {
        final List< List< int[] > > taken = new ArrayList<>();
        taken.add( new ArrayList< int[] >() );
        taken.get( 0 ).add( new int[] { axisLeft, axisLeft + startWidth } );
        taken.get( 0 ).add( new int[] { axisRight - endWidth, axisRight } );

        final int[] lefts = new int[ xs.length ];
        final int[] rows = new int[ xs.length ];
        for ( int i = 0; i < xs.length; i++ ) {
            final int left = Math.max( axisLeft, Math.min( axisRight - widths[ i ], xs[ i ] - widths[ i ] / 2 ) );
            final int right = left + widths[ i ];
            int row = 0;
            while ( row < taken.size() && overlaps( taken.get( row ), left, right, gap ) )
                row++;
            if ( row == taken.size() )
                taken.add( new ArrayList< int[] >() );
            taken.get( row ).add( new int[] { left, right } );
            lefts[ i ] = left;
            rows[ i ] = row;
        }
        return new LarvaAxisMarkLayout( lefts, rows, taken.size() );
    }

    private static boolean overlaps( final List< int[] > row, final int left, final int right, final int gap ) {
        for ( final int[] span : row )
            if ( left < span[ 1 ] + gap && span[ 0 ] < right + gap )
                return true;
        return false;
    }
}
