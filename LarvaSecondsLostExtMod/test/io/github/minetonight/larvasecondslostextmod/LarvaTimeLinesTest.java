package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

import org.junit.Test;

/** Epic 31 (S05): the replay page's two time lines, their times, the span and where they paint. */
public class LarvaTimeLinesTest {

    private static final int RAIL_LEFT = 300;

    private static final int RAIL_WIDTH = 600;

    /** 10:00 on the game clock. */
    private static final long LENGTH_MS = 600000L;

    @Test
    public void leftAndRightSetOneLineEachAndCtrlRemovesIt() {
        final LarvaTimeLines lines = new LarvaTimeLines();
        assertTrue( lines.isEmpty() );
        lines.press( LarvaTimeLines.FIRST, 1344, false );
        lines.press( LarvaTimeLines.SECOND, 4032, false );
        assertEquals( Integer.valueOf( 1344 ), lines.get( LarvaTimeLines.FIRST ) );
        assertEquals( "\u0394 2:00", lines.spanText() );
        lines.press( LarvaTimeLines.FIRST, 9999, true );
        assertNull( lines.get( LarvaTimeLines.FIRST ) );
        assertNull( "no span with one line", lines.spanText() );
        lines.clear();
        assertTrue( lines.isEmpty() );
    }

    @Test
    public void spanDoesNotDependOnTheOrder() {
        final LarvaTimeLines lines = new LarvaTimeLines();
        lines.set( LarvaTimeLines.FIRST, 4032 );
        lines.set( LarvaTimeLines.SECOND, 1344 );
        assertEquals( "\u0394 2:00", lines.spanText() );
    }

    @Test
    public void xAndLoopAreInverseOnTheRail() {
        assertEquals( RAIL_LEFT + RAIL_WIDTH / 2, LarvaTimeLines.xOf( LarvaGameClock.secondsToLoops( 300 ), RAIL_LEFT, RAIL_WIDTH, LENGTH_MS ) );
        final int loop = LarvaTimeLines.loopAt( RAIL_LEFT + RAIL_WIDTH / 2, RAIL_LEFT, RAIL_WIDTH, LENGTH_MS );
        assertEquals( "5:00", LarvaGameClock.format( loop ) );
        assertEquals( "left of the rail is its start", 0, LarvaTimeLines.loopAt( 10, RAIL_LEFT, RAIL_WIDTH, LENGTH_MS ) );
        assertEquals( "right of the rail is its end", "10:00",
                LarvaGameClock.format( LarvaTimeLines.loopAt( 5000, RAIL_LEFT, RAIL_WIDTH, LENGTH_MS ) ) );
    }

    @Test
    public void linesRunOverTheWholeHeightAndTheBoxesSitAtTheVisibleTop() {
        final BufferedImage image = new BufferedImage( 1000, 800, BufferedImage.TYPE_INT_RGB );
        final Graphics2D g = image.createGraphics();
        g.setFont( new Font( Font.SANS_SERIF, Font.PLAIN, 12 ) );
        final FontMetrics fm = g.getFontMetrics();
        final LarvaTimeLines lines = new LarvaTimeLines();
        lines.set( LarvaTimeLines.FIRST, LarvaGameClock.secondsToLoops( 120 ) );
        lines.set( LarvaTimeLines.SECOND, LarvaGameClock.secondsToLoops( 480 ) );
        final Rectangle visible = new Rectangle( 0, 300, 1000, 400 );
        lines.paint( g, fm, LarvaPalette.DARK, RAIL_LEFT, RAIL_WIDTH, LENGTH_MS, 800, visible, 1000 );
        final int x1 = LarvaTimeLines.xOf( lines.get( LarvaTimeLines.FIRST ), RAIL_LEFT, RAIL_WIDTH, LENGTH_MS );
        final int line = LarvaPalette.DARK.timeLine.getRGB() & 0xFFFFFF;
        assertTrue( "dotted near the top", dotted( image, x1, 0, 20, line ) );
        assertTrue( "dotted near the bottom", dotted( image, x1, 770, 790, line ) );
        final int row = LarvaTimeLines.rowHeight( fm );
        assertEquals( "line 1's box in the first row of the visible part", LarvaPalette.DARK.timeLineBox.getRGB() & 0xFFFFFF,
                image.getRGB( x1 + 4, 300 + row / 2 ) & 0xFFFFFF );
        assertFalse( "no box above the visible part", ( image.getRGB( x1 + 4, 300 - row / 2 ) & 0xFFFFFF ) == ( LarvaPalette.DARK.timeLineBox.getRGB() & 0xFFFFFF ) );
        assertEquals( new Rectangle( 0, 300, 1000, 3 * row + 1 ), LarvaTimeLines.boxStrip( fm, visible ) );
        g.dispose();
    }

    @Test
    public void theSpanIsAnArrowFromLineToLineInItsOwnColor() {
        final BufferedImage image = new BufferedImage( 1000, 200, BufferedImage.TYPE_INT_RGB );
        final Graphics2D g = image.createGraphics();
        g.setFont( new Font( Font.SANS_SERIF, Font.PLAIN, 12 ) );
        final FontMetrics fm = g.getFontMetrics();
        final LarvaTimeLines lines = new LarvaTimeLines();
        lines.set( LarvaTimeLines.FIRST, LarvaGameClock.secondsToLoops( 100 ) );
        lines.set( LarvaTimeLines.SECOND, LarvaGameClock.secondsToLoops( 500 ) );
        lines.paint( g, fm, LarvaPalette.DARK, RAIL_LEFT, RAIL_WIDTH, LENGTH_MS, 200, new Rectangle( 0, 0, 1000, 200 ), 1000 );
        final int row = LarvaTimeLines.rowHeight( fm );
        final int x1 = LarvaTimeLines.xOf( lines.get( LarvaTimeLines.FIRST ), RAIL_LEFT, RAIL_WIDTH, LENGTH_MS );
        final int span = LarvaPalette.DARK.timeSpan.getRGB() & 0xFFFFFF;
        assertEquals( "the arrow near line 1", span, image.getRGB( x1 + 20, 2 * row + row / 2 ) & 0xFFFFFF );
        assertEquals( "\u0394 6:40", lines.spanText() );
        g.dispose();
    }

    @Test
    public void aBoxFlipsLeftAtTheRightEdge() {
        final BufferedImage image = new BufferedImage( 1000, 200, BufferedImage.TYPE_INT_RGB );
        final Graphics2D g = image.createGraphics();
        g.setFont( new Font( Font.SANS_SERIF, Font.PLAIN, 12 ) );
        final LarvaTimeLines lines = new LarvaTimeLines();
        lines.set( LarvaTimeLines.FIRST, LarvaGameClock.secondsToLoops( 600 ) );
        lines.paint( g, g.getFontMetrics(), LarvaPalette.DARK, RAIL_LEFT, RAIL_WIDTH, LENGTH_MS, 200, new Rectangle( 0, 0, 1000, 200 ), RAIL_LEFT + RAIL_WIDTH );
        final int box = LarvaPalette.DARK.timeLineBox.getRGB() & 0xFFFFFF;
        final int middle = LarvaTimeLines.rowHeight( g.getFontMetrics() ) / 2;
        assertEquals( "left of the line", box, image.getRGB( RAIL_LEFT + RAIL_WIDTH - 6, middle ) & 0xFFFFFF );
        assertFalse( "not right of it", ( image.getRGB( RAIL_LEFT + RAIL_WIDTH + 6, middle ) & 0xFFFFFF ) == box );
        g.dispose();
    }

    /** @return true when the column has line pixels and gaps between them */
    private static boolean dotted( final BufferedImage image, final int x, final int from, final int to, final int color ) {
        int on = 0;
        int off = 0;
        for ( int y = from; y < to; y++ )
            if ( ( image.getRGB( x, y ) & 0xFFFFFF ) == color )
                on++;
            else
                off++;
        return on > 0 && off > 0;
    }
}
