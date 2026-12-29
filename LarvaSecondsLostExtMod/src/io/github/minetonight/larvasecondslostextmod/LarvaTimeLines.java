package io.github.minetonight.larvasecondslostextmod;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.Stroke;

/**
 * The replay page's two time lines (Epic 31, D-05 to D-08), as the markers of Scelight's charts: a left click sets line 1, a right click
 * line 2, Ctrl+click removes the line. Each line is dotted over the whole page height; its time stands in a box at the top of the
 * visible part of the page, line 1's in the first text row, line 2's in the second; with both lines a third row shows the span
 * between them: an arrow from line to line with its time ({@code Δ 1:23}) in the span color. The lines are loops, shown on the game clock. EDT only.
 */
final class LarvaTimeLines {

    /** Line 1 (left click) and line 2 (right click). */
    static final int FIRST = 0;

    static final int SECOND = 1;

    /** Before the span between the lines, which stands in the third row on an arrow from line to line (a "↔" read as a minus). */
    static final String SPAN_MARK = "\u0394 ";

    /** Length and half height of an arrowhead of the span arrow. */
    private static final int ARROW_HEAD = 5;

    /** The dots: 2 px on, 3 px off. */
    private static final Stroke DOTTED = new BasicStroke( 1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[] { 2f, 3f }, 0f );

    /** Space between a box's text and its edge. */
    private static final int BOX_PAD = 3;

    /** The lines' loops; {@code null}: not set. */
    private final Integer[] loops = new Integer[ 2 ];

    /** @return the line's loop; {@code null} when it is not set */
    Integer get( final int line ) {
        return loops[ line ];
    }

    /** Sets the line at the loop; {@code null} removes it. */
    void set( final int line, final Integer loop ) {
        loops[ line ] = loop;
    }

    /** Removes both lines (another replay opened, D-07). */
    void clear() {
        loops[ FIRST ] = null;
        loops[ SECOND ] = null;
    }

    boolean isEmpty() {
        return loops[ FIRST ] == null && loops[ SECOND ] == null;
    }

    /**
     * Handles a press of the mouse button over the rails (D-05).
     *
     * @param line {@link #FIRST} for the left button, {@link #SECOND} for the right one
     * @param loop the loop under the mouse
     * @param remove Ctrl was down: the line is removed
     */
    void press( final int line, final int loop, final boolean remove ) {
        set( line, remove ? null : Integer.valueOf( loop ) );
    }

    /** @return the span between the lines as {@code Δ 1:23}; {@code null} unless both are set */
    String spanText() {
        if ( loops[ FIRST ] == null || loops[ SECOND ] == null )
            return null;
        return SPAN_MARK + LarvaGameClock.format( Math.abs( loops[ SECOND ] - loops[ FIRST ] ) );
    }

    /** @return the loop at the x of a rail, clamped to the rail: the inverse of the rails' x scale */
    static int loopAt( final int x, final int railLeft, final int railWidth, final long replayLengthMs ) {
        if ( railWidth <= 0 || replayLengthMs <= 0L )
            return 0;
        final int offset = Math.max( 0, Math.min( railWidth, x - railLeft ) );
        return LarvaGameClock.msToLoop( offset * replayLengthMs / railWidth );
    }

    /** @return the x of a loop on the rails, as the rails place a time */
    static int xOf( final int loop, final int railLeft, final int railWidth, final long replayLengthMs ) {
        if ( replayLengthMs <= 0L )
            return railLeft;
        final long ms = Math.min( LarvaGameClock.loopToMs( loop ), replayLengthMs );
        return railLeft + (int) ( ms * railWidth / replayLengthMs );
    }

    /** @return the height of one box row: the text and its padding */
    static int rowHeight( final FontMetrics fm ) {
        return fm.getAscent() + fm.getDescent() + 2 * BOX_PAD;
    }

    /** @return the strip the boxes take at the top of the visible part: the whole width, three rows */
    static Rectangle boxStrip( final FontMetrics fm, final Rectangle visible ) {
        return new Rectangle( visible.x, visible.y, visible.width, 3 * rowHeight( fm ) + 1 );
    }

    /**
     * Paints the lines over the page and their boxes at the top of the visible part.
     *
     * @param height the page height: the lines run from 0 to it
     * @param visible the visible part of the page
     * @param pageRight the rightmost x a box may reach
     */
    void paint( final Graphics2D g, final FontMetrics fm, final LarvaPalette palette, final int railLeft, final int railWidth,
            final long replayLengthMs, final int height, final Rectangle visible, final int pageRight ) {
        if ( isEmpty() )
            return;
        final Stroke stroke = g.getStroke();
        g.setStroke( DOTTED );
        g.setColor( palette.timeLine );
        for ( final Integer loop : loops )
            if ( loop != null ) {
                final int x = xOf( loop, railLeft, railWidth, replayLengthMs );
                g.drawLine( x, 0, x, height );
            }
        g.setStroke( stroke );
        final int row = rowHeight( fm );
        for ( int line = FIRST; line <= SECOND; line++ )
            if ( loops[ line ] != null ) {
                final int x = xOf( loops[ line ], railLeft, railWidth, replayLengthMs );
                paintBox( g, fm, palette, LarvaGameClock.format( loops[ line ] ), x, visible.y + line * row, pageRight, false, palette.timeLine );
            }
        final String span = spanText();
        if ( span != null ) {
            final int x1 = xOf( loops[ FIRST ], railLeft, railWidth, replayLengthMs );
            final int x2 = xOf( loops[ SECOND ], railLeft, railWidth, replayLengthMs );
            paintArrow( g, palette, Math.min( x1, x2 ), Math.max( x1, x2 ), visible.y + 2 * row + row / 2 );
            paintBox( g, fm, palette, span, ( x1 + x2 ) / 2, visible.y + 2 * row, pageRight, true, palette.timeSpan );
        }
    }

    /** Paints a two-headed arrow from line to line; none when the lines are too close for its heads. */
    private static void paintArrow( final Graphics2D g, final LarvaPalette palette, final int left, final int right, final int y ) {
        if ( right - left < 3 * ARROW_HEAD )
            return;
        g.setColor( palette.timeSpan );
        g.drawLine( left + 1, y, right - 1, y );
        g.fillPolygon( new int[] { left + 1, left + 1 + ARROW_HEAD, left + 1 + ARROW_HEAD }, new int[] { y, y - ARROW_HEAD, y + ARROW_HEAD }, 3 );
        g.fillPolygon( new int[] { right - 1, right - 1 - ARROW_HEAD, right - 1 - ARROW_HEAD }, new int[] { y, y - ARROW_HEAD, y + ARROW_HEAD }, 3 );
    }

    /**
     * Paints a box right of the x, or left of it when it would cross the right edge (D-06); a centered box sits around the x.
     *
     * @param color the box's border and text
     */
    private static void paintBox( final Graphics2D g, final FontMetrics fm, final LarvaPalette palette, final String text, final int x, final int top,
            final int pageRight, final boolean centered, final Color color ) {
        final int width = fm.stringWidth( text ) + 2 * BOX_PAD;
        final int height = rowHeight( fm );
        int left = centered ? x - width / 2 : x + 1;
        if ( left + width > pageRight )
            left = centered ? pageRight - width : x - width;
        g.setColor( palette.timeLineBox );
        g.fillRect( left, top, width, height );
        g.setColor( color );
        g.drawRect( left, top, width - 1, height - 1 );
        g.drawString( text, left + BOX_PAD, top + BOX_PAD + fm.getAscent() );
    }
}
