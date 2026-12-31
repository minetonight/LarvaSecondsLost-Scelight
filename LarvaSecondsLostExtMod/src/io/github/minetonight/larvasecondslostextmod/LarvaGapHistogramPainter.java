package io.github.minetonight.larvasecondslostextmod;

import io.github.minetonight.larvasecondslostextmod.gaps.GapHistogram;
import io.github.minetonight.larvasecondslostextmod.gaps.GapKind;
import io.github.minetonight.larvasecondslostextmod.gaps.PlayerGaps;

import java.awt.BasicStroke;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.Stroke;
import java.util.ArrayList;
import java.util.List;

/**
 * Paints a player's gap histogram (Epic 29) right of the metrics table: two dropdowns above (gap and phase), then one thin vertical line
 * per whole second at its place on the axis (1 s at 1, 3 s at 3), as tall as the gaps of that length, and the median as a dashed line.
 * The dropdowns are painted; the page opens their option list (see {@link #paintOptions}).
 */
final class LarvaGapHistogramPainter {

    /** The width beside the table. */
    static final int WIDTH = 360;

    /** The height below the table, when the page is too narrow to have it beside. */
    static final int HEIGHT_BELOW = 180;

    static final int COMBO_HEIGHT = 18;

    static final int OPTION_HEIGHT = 18;

    private static final int COMBO_GAP = 6;

    private static final int COMBO_TEXT_PAD = 6;

    private static final int ARROW_WIDTH = 14;

    private static final int PLOT_TOP_GAP = 8;

    private static final int X_LABEL_HEIGHT = 14;

    private static final int PLOT_INSET = 4;

    private static final int[] STEPS = { 1, 2, 5, 10, 15, 30, 60, 120, 300, 600, 1200 };

    private static final int MAX_TICKS = 8;

    /** The phase dropdown's options, All first. */
    static final String ALL_PHASES = "All phases";

    /** Where the painted parts are, for the page's hover and clicks. */
    interface Hotspots {

        /** A tooltip area: a line's column or the median. */
        void add( Rectangle bounds, String tooltip );

        /** A dropdown: the gap (kindCombo) or the phase. */
        void combo( Rectangle bounds, boolean kindCombo );
    }

    private LarvaPalette palette = LarvaPalette.LIGHT;

    /** The font size choice (Epic 31): the dropdowns, their options and the axis labels grow with the text; {@link LarvaTextScale#ONE} by default. */
    private LarvaTextScale text = LarvaTextScale.ONE;

    void setPalette( final LarvaPalette palette ) {
        this.palette = palette;
    }

    /** Sets the text scale of the next paint (Epic 31). */
    void setTextScale( final LarvaTextScale text ) {
        this.text = text;
    }

    LarvaTextScale getTextScale() {
        return text;
    }

    /** @return the phase dropdown's options: All phases, Early, Mid, Late, End */
    static List< String > phaseOptions() {
        final List< String > options = new ArrayList<>();
        options.add( ALL_PHASES );
        for ( final LarvaGamePhase phase : LarvaGamePhase.values() )
            options.add( phase.getDisplayLabel() );
        return options;
    }

    /** @return the gap dropdown's options, the kinds' titles */
    static List< String > kindOptions( final PlayerGaps gaps ) {
        final List< String > options = new ArrayList<>();
        for ( final GapKind kind : gaps.getKinds() )
            options.add( kind.getTitle() );
        return options;
    }

    /**
     * Paints the dropdowns and the histogram.
     *
     * @param phase the chosen phase, or null for all
     * @return the histogram that was painted
     */
    GapHistogram paint( final Graphics2D g, final FontMetrics fm, final PlayerGaps gaps, final GapKind kind, final LarvaGamePhase phase,
            final int left, final int top, final int width, final int height, final Hotspots hotspots ) {
        final GapHistogram histogram = gaps.histogram( kind, phase );
        final Rectangle kindCombo = new Rectangle( left, top, comboWidth( fm, kindOptions( gaps ) ), text.px( COMBO_HEIGHT ) );
        final Rectangle phaseCombo = new Rectangle( kindCombo.x + kindCombo.width + text.px( COMBO_GAP ), top, comboWidth( fm, phaseOptions() ), text.px( COMBO_HEIGHT ) );
        paintCombo( g, fm, kindCombo, kind.getTitle() );
        paintCombo( g, fm, phaseCombo, phase == null ? ALL_PHASES : phase.getDisplayLabel() );
        hotspots.combo( kindCombo, true );
        hotspots.combo( phaseCombo, false );
        final String summary = summary( histogram );
        if ( summary != null && phaseCombo.x + phaseCombo.width + text.px( COMBO_GAP ) + fm.stringWidth( summary ) <= left + width ) {
            g.setColor( palette.subtleText );
            g.drawString( summary, left + width - fm.stringWidth( summary ), top + text.px( COMBO_HEIGHT ) - text.px( 5 ) );
        }
        final int plotTop = top + text.px( COMBO_HEIGHT ) + text.px( PLOT_TOP_GAP );
        final int baseline = top + height - text.px( X_LABEL_HEIGHT );
        if ( histogram.isEmpty() ) {
            final String empty = emptyText( kind, phase );
            g.setColor( palette.subtleText );
            g.drawString( empty, left + Math.max( 0, ( width - fm.stringWidth( empty ) ) / 2 ), ( plotTop + baseline ) / 2 + fm.getAscent() / 2 );
            return histogram;
        }
        paintPlot( g, fm, histogram, kind, phase, left, plotTop, width, baseline, hotspots );
        return histogram;
    }

    /** @return {@code 41 gaps, median 4.3 s}; null when empty */
    static String summary( final GapHistogram histogram ) {
        if ( histogram.isEmpty() )
            return null;
        return histogram.getTotal() + ( histogram.getTotal() == 1 ? " gap" : " gaps" ) + ", median "
                + LarvaGameClock.formatSecondsTenths( histogram.getMedianLoops() ) + " s";
    }

    /** @return {@code No larva spending gaps.} or {@code No MULE gaps end in the Mid phase.} */
    static String emptyText( final GapKind kind, final LarvaGamePhase phase ) {
        return "No " + kind.getPlural() + ( phase == null ? "." : " end in the " + phase.getDisplayLabel() + " phase." );
    }

    /** @return the tooltip of a second's line: {@code 12 s: 7 of 41 larva spending gaps} */
    static String lineTooltip( final int second, final int count, final GapHistogram histogram, final GapKind kind, final LarvaGamePhase phase ) {
        final String length = second == 0 ? "0 s (under half a second)" : second + " s";
        return "<html><b>" + length + "</b>: " + count + " of " + histogram.getTotal() + " " + kind.getPlural()
                + ( phase == null ? "" : " in the " + phase.getDisplayLabel() + " phase" ) + "</html>";
    }

    private void paintPlot( final Graphics2D g, final FontMetrics fm, final GapHistogram histogram, final GapKind kind, final LarvaGamePhase phase,
            final int left, final int plotTop, final int width, final int baseline, final Hotspots hotspots ) {
        final int maxCount = histogram.getMaxCount();
        final int plotLeft = left + fm.stringWidth( String.valueOf( maxCount ) ) + 4;
        final int xStart = plotLeft + PLOT_INSET;
        final int xEnd = left + width - PLOT_INSET;
        final int step = step( histogram.getMaxSecond(), xEnd - xStart, fm );
        final int axisMax = axisMax( histogram.getMaxSecond(), step );
        final double pixelsPerSecond = ( xEnd - xStart ) / (double) axisMax;
        final int plotHeight = baseline - plotTop;

        // y ticks: 0, the highest count and its half, with faint lines across
        final int half = maxCount / 2;
        final int halfY = baseline - (int) Math.round( half * (double) plotHeight / maxCount );
        g.setColor( palette.tableGrid );
        g.drawLine( plotLeft, plotTop, left + width, plotTop );
        if ( maxCount >= 4 )
            g.drawLine( plotLeft, halfY, left + width, halfY );
        g.setColor( palette.subtleText );
        drawRight( g, fm, String.valueOf( maxCount ), plotLeft - 3, plotTop + fm.getAscent() / 2 );
        if ( maxCount >= 4 )
            drawRight( g, fm, String.valueOf( half ), plotLeft - 3, halfY + fm.getAscent() / 2 );
        drawRight( g, fm, "0", plotLeft - 3, baseline + fm.getAscent() / 2 );

        // the axes and the x ticks
        g.setColor( palette.outline );
        g.drawLine( plotLeft, plotTop, plotLeft, baseline );
        g.drawLine( plotLeft, baseline, left + width, baseline );
        g.setColor( palette.subtleText );
        final List< int[] > labels = new ArrayList<>(); // {second, label x}
        for ( int second = 0; second <= axisMax; second += step ) {
            final int x = x( second, xStart, pixelsPerSecond );
            g.drawLine( x, baseline, x, baseline + 3 );
            final String label = tickLabel( second, axisMax );
            labels.add( new int[] { second, Math.min( x - fm.stringWidth( label ) / 2, left + width - fm.stringWidth( label ) ) } );
        }
        for ( int i = 0; i < labels.size(); i++ ) {
            final String label = tickLabel( labels.get( i )[ 0 ], axisMax );
            // the last label ("240 s") is pushed left to stay inside; the one before it gives way when they would touch
            final boolean touchesLast = i == labels.size() - 2
                    && labels.get( i )[ 1 ] + fm.stringWidth( label ) + 4 > labels.get( i + 1 )[ 1 ];
            if ( !touchesLast )
                g.drawString( label, labels.get( i )[ 1 ], baseline + text.px( X_LABEL_HEIGHT ) - 1 );
        }

        // the median, dashed, behind the lines
        final double medianSeconds = histogram.getMedianLoops().doubleValue() / LarvaGameClock.LOOPS_PER_SECOND;
        final int medianX = (int) Math.round( xStart + medianSeconds * pixelsPerSecond );
        final Stroke stroke = g.getStroke();
        g.setColor( palette.outline );
        g.setStroke( new BasicStroke( 1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[] { 3f, 3f }, 0f ) );
        g.drawLine( medianX, plotTop, medianX, baseline - 1 );
        g.setStroke( stroke );
        hotspots.add( new Rectangle( medianX - 2, plotTop, 5, plotHeight ),
                "<html>median <b>" + LarvaGameClock.formatSecondsTenths( histogram.getMedianLoops() ) + " s</b></html>" );

        // one line per second with gaps
        final int lineWidth = pixelsPerSecond >= 4.0d ? 2 : 1;
        final int columnWidth = Math.max( 3, (int) Math.floor( pixelsPerSecond ) );
        g.setColor( palette.lostTime );
        for ( int second = 0; second <= histogram.getMaxSecond(); second++ ) {
            final int count = histogram.getCount( second );
            if ( count == 0 )
                continue;
            final int x = x( second, xStart, pixelsPerSecond );
            final int lineHeight = Math.max( 1, (int) Math.round( count * (double) plotHeight / maxCount ) );
            g.fillRect( x - lineWidth / 2, baseline - lineHeight, lineWidth, lineHeight );
            hotspots.add( new Rectangle( x - columnWidth / 2, plotTop, columnWidth, plotHeight + 1 ),
                    lineTooltip( second, count, histogram, kind, phase ) );
        }
    }

    /** @return the tick's label: the number, with the unit on the last ({@code 240 s}) */
    private static String tickLabel( final int second, final int axisMax ) {
        return second == axisMax ? second + " s" : String.valueOf( second );
    }

    private static int x( final int second, final int xStart, final double pixelsPerSecond ) {
        return (int) Math.round( xStart + second * pixelsPerSecond );
    }

    /** @return the tick step: the smallest of 1, 2, 5, 10, 15, 30 s... with at most 8 ticks whose labels do not touch */
    static int step( final int maxSecond, final int plotWidth, final FontMetrics fm ) {
        for ( final int step : STEPS ) {
            final int axisMax = axisMax( maxSecond, step );
            final int ticks = axisMax / step;
            final int labelWidth = fm == null ? 0 : fm.stringWidth( axisMax + " s" ) + 6;
            if ( ticks <= MAX_TICKS && plotWidth / (double) ticks >= labelWidth )
                return step;
        }
        return STEPS[ STEPS.length - 1 ];
    }

    /** @return the axis' end: the longest gap rounded up to the step, at least one step */
    static int axisMax( final int maxSecond, final int step ) {
        return Math.max( step, ( maxSecond + step - 1 ) / step * step );
    }

    /** @return the width of a dropdown that fits its longest option and the arrow */
    int comboWidth( final FontMetrics fm, final List< String > options ) {
        int width = 0;
        for ( final String option : options )
            width = Math.max( width, fm.stringWidth( option ) );
        return width + 2 * text.px( COMBO_TEXT_PAD ) + text.px( ARROW_WIDTH );
    }

    private void paintCombo( final Graphics2D g, final FontMetrics fm, final Rectangle bounds, final String label ) {
        g.setColor( palette.tableRow );
        g.fillRect( bounds.x, bounds.y, bounds.width, bounds.height );
        g.setColor( palette.tableGrid );
        g.drawRect( bounds.x, bounds.y, bounds.width - 1, bounds.height - 1 );
        g.setColor( palette.tableText );
        g.drawString( label, bounds.x + text.px( COMBO_TEXT_PAD ), bounds.y + bounds.height - text.px( 5 ) );
        final int arrowX = bounds.x + bounds.width - text.px( ARROW_WIDTH ) + 2;
        final int arrowY = bounds.y + bounds.height / 2 - 2;
        g.fillPolygon( new int[] { arrowX, arrowX + 8, arrowX + 4 }, new int[] { arrowY, arrowY, arrowY + 5 }, 3 );
    }

    /**
     * Paints an open dropdown's options under it, over what is below.
     *
     * @return the bounds of each option, in order
     */
    List< Rectangle > paintOptions( final Graphics2D g, final FontMetrics fm, final Rectangle combo, final List< String > options, final int selected ) {
        final List< Rectangle > bounds = new ArrayList<>();
        final int top = combo.y + combo.height;
        g.setColor( palette.tableRow );
        g.fillRect( combo.x, top, combo.width, options.size() * text.px( OPTION_HEIGHT ) );
        for ( int i = 0; i < options.size(); i++ ) {
            final Rectangle option = new Rectangle( combo.x, top + i * text.px( OPTION_HEIGHT ), combo.width, text.px( OPTION_HEIGHT ) );
            if ( i == selected ) {
                g.setColor( palette.tableHeader );
                g.fillRect( option.x, option.y, option.width, option.height );
            }
            g.setColor( palette.tableText );
            g.drawString( options.get( i ), option.x + text.px( COMBO_TEXT_PAD ), option.y + option.height - text.px( 5 ) );
            bounds.add( option );
        }
        g.setColor( palette.contentBorder );
        g.drawRect( combo.x, top, combo.width - 1, options.size() * text.px( OPTION_HEIGHT ) - 1 );
        return bounds;
    }

    private static void drawRight( final Graphics2D g, final FontMetrics fm, final String text, final int right, final int baseline ) {
        g.drawString( text, right - fm.stringWidth( text ), baseline );
    }
}
