package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

import org.junit.Test;

/** Epic 33, S02: labels staggered into the first row where they fit (D-05). Axis 100 to 900; 0:00 and the length are 30 wide. */
public class LarvaAxisMarkLayoutTest {

    private static LarvaAxisMarkLayout place( final int[] xs, final int[] widths ) {
        return LarvaAxisMarkLayout.place( 100, 900, 30, 30, xs, widths, 6 );
    }

    @Test
    public void labelsApartAllStayInTheFirstRow() {
        final LarvaAxisMarkLayout layout = place( new int[] { 300, 500, 700 }, new int[] { 40, 40, 40 } );
        assertArrayEquals( new int[] { 0, 0, 0 }, layout.rows );
        assertArrayEquals( "centered on the ticks", new int[] { 280, 480, 680 }, layout.lefts );
        assertEquals( 1, layout.rowCount );
    }

    @Test
    public void overlappingLabelsMoveDownAndAFreeRowIsReused() {
        final LarvaAxisMarkLayout layout = place( new int[] { 300, 320, 340, 500 }, new int[] { 40, 40, 40, 40 } );
        assertArrayEquals( new int[] { 0, 1, 2, 0 }, layout.rows );
        assertEquals( 3, layout.rowCount );
    }

    @Test
    public void aLabelUnderZeroOrTheLengthMovesDownAndStaysInsideTheAxis() {
        final LarvaAxisMarkLayout layout = place( new int[] { 100, 900 }, new int[] { 40, 40 } );
        assertArrayEquals( "under 0:00 and the length", new int[] { 1, 1 }, layout.rows );
        assertArrayEquals( "clamped to the axis", new int[] { 100, 860 }, layout.lefts );
    }

    @Test
    public void theGapCountsAsOverlap() {
        assertArrayEquals( "4 px apart, the gap is 6", new int[] { 0, 1 }, place( new int[] { 300, 344 }, new int[] { 40, 40 } ).rows );
        assertArrayEquals( "6 px apart", new int[] { 0, 0 }, place( new int[] { 300, 346 }, new int[] { 40, 40 } ).rows );
    }

    @Test
    public void noMarksOneRow() {
        assertEquals( 1, place( new int[ 0 ], new int[ 0 ] ).rowCount );
    }
}
