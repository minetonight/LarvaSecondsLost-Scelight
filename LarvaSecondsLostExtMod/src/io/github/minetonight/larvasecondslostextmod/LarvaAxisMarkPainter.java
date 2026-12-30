package io.github.minetonight.larvasecondslostextmod;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.Stroke;
import java.util.List;

/**
 * Paints a player's phase and milestone ticks on a time axis with their short labels below, staggered into rows (Epic 33). The axis line,
 * {@code 0:00} and the length are the page's; this painter keeps their places free in the first row.
 */
final class LarvaAxisMarkPainter {

    /** Half the height of a milestone tick; the axis' end ticks are as long. */
    static final int TICK = 4;

    /** Half the height of a phase tick: a little longer, phases frame the milestones. */
    static final int PHASE_TICK = 6;

    /** The step from one label row to the next, as a text line of the page. */
    static final int ROW_STEP = 14;

    /** The space kept between two labels of a row. */
    static final int GAP = 6;

    /** The space between the wrench and a worker label's text. */
    static final int WRENCH_GAP = 1;

    private LarvaPalette palette = LarvaPalette.LIGHT;

    private LarvaTextScale text = LarvaTextScale.ONE;

    void setPalette( final LarvaPalette palette ) {
        this.palette = palette;
    }

    void setTextScale( final LarvaTextScale text ) {
        this.text = text;
    }

    /** @return the label rows beyond the first that the marks need */
    int extraRows( final FontMetrics fm, final List< LarvaAxisMark > marks, final int railLeft, final int railWidth, final long lengthMs,
            final String endLabel ) {
        return marks.isEmpty() ? 0 : layout( fm, marks, railLeft, railWidth, lengthMs, endLabel ).rowCount - 1;
    }

    /** @return the height the extra label rows add below the axis */
    int extraHeight( final FontMetrics fm, final List< LarvaAxisMark > marks, final int railLeft, final int railWidth, final long lengthMs,
            final String endLabel ) {
        return extraRows( fm, marks, railLeft, railWidth, lengthMs, endLabel ) * text.px( ROW_STEP );
    }

    LarvaAxisMarkLayout layout( final FontMetrics fm, final List< LarvaAxisMark > marks, final int railLeft, final int railWidth,
            final long lengthMs, final String endLabel ) {
        final int[] xs = new int[ marks.size() ];
        final int[] widths = new int[ marks.size() ];
        for ( int i = 0; i < xs.length; i++ ) {
            xs[ i ] = LarvaTimeLines.xOf( marks.get( i ).loop, railLeft, railWidth, lengthMs );
            widths[ i ] = labelWidth( fm, marks.get( i ) );
        }
        return LarvaAxisMarkLayout.place( railLeft, railLeft + railWidth, fm.stringWidth( "0:00" ), fm.stringWidth( endLabel ), xs, widths,
                text.px( GAP ) );
    }

    /**
     * @param axisY the axis line's y
     * @param firstBaseline the baseline of {@code 0:00} and the length, the first label row
     * @param hotspots receives each label's and tick's tooltip
     */
    void paint( final Graphics2D g, final FontMetrics fm, final List< LarvaAxisMark > marks, final int railLeft, final int railWidth,
            final long lengthMs, final String endLabel, final int axisY, final int firstBaseline, final LarvaSupplyRailPainter.Hotspots hotspots ) {
        if ( marks.isEmpty() )
            return;
        final LarvaAxisMarkLayout layout = layout( fm, marks, railLeft, railWidth, lengthMs, endLabel );
        final Stroke stroke = g.getStroke();
        for ( int i = 0; i < marks.size(); i++ ) {
            final LarvaAxisMark mark = marks.get( i );
            final Color color = colorOf( mark.group );
            final int x = LarvaTimeLines.xOf( mark.loop, railLeft, railWidth, lengthMs );
            final int half = mark.group == LarvaAxisMark.Group.PHASE ? PHASE_TICK : TICK;
            g.setColor( color );
            g.setStroke( new BasicStroke( mark.group == LarvaAxisMark.Group.PHASE ? 2f : 1f ) );
            g.drawLine( x, axisY - half, x, axisY + half );
            g.setStroke( stroke );

            final int baseline = firstBaseline + layout.rows[ i ] * text.px( ROW_STEP );
            int left = layout.lefts[ i ];
            final int width = labelWidth( fm, mark );
            if ( mark.group == LarvaAxisMark.Group.WORKERS ) {
                paintWrench( g, left, baseline, wrenchSize( fm ) );
                left += wrenchSize( fm ) + WRENCH_GAP;
            }
            g.drawString( mark.label, left, baseline );

            final String tooltip = "<html>" + mark.tooltip + "</html>";
            hotspots.add( new Rectangle( layout.lefts[ i ], baseline - fm.getAscent(), width, fm.getAscent() + fm.getDescent() ), tooltip );
            hotspots.add( new Rectangle( x - 3, axisY - half, 7, 2 * half + 1 ), tooltip );
        }
        g.setStroke( stroke );
    }

    Color colorOf( final LarvaAxisMark.Group group ) {
        switch ( group ) {
            case PHASE :
                return palette.axisPhase;
            case WORKERS :
                return palette.axisWorkers;
            case QUEENS :
                return palette.axisQueens;
            case SUPPLY :
            default :
                return palette.axisSupply;
        }
    }

    static int labelWidth( final FontMetrics fm, final LarvaAxisMark mark ) {
        final int textWidth = fm.stringWidth( mark.label );
        return mark.group == LarvaAxisMark.Group.WORKERS ? wrenchSize( fm ) + WRENCH_GAP + textWidth : textWidth;
    }

    /** @return the wrench's square side: the height of the label's capitals */
    static int wrenchSize( final FontMetrics fm ) {
        return Math.max( 7, fm.getAscent() - fm.getAscent() / 5 );
    }

    /** A wrench in a square of side {@code size} standing on the baseline: a handle up to the right, an open ring at its end. */
    static void paintWrench( final Graphics2D g, final int left, final int baseline, final int size ) {
        final Stroke stroke = g.getStroke();
        g.setStroke( new BasicStroke( Math.max( 1.5f, size / 6f ), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND ) );
        final int bottom = baseline - 1;
        final int radius = Math.max( 2, size * 3 / 10 );
        final int cx = left + size - radius - 1;
        final int cy = bottom - size + radius + 1;
        g.drawLine( left + 1, bottom, cx - radius / 2, cy + radius / 2 );
        g.drawArc( cx - radius, cy - radius, 2 * radius, 2 * radius, 90, 270 ); // the jaw opens to the top right
        g.setStroke( stroke );
    }
}
