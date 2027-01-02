package io.github.minetonight.larvasecondslostextmod;

import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;

/**
 * Paints the supply, army value and army losses difference lanes of a player (Epic 28, Epic 36) under the Supply Management rail, in the layout of the income
 * difference lanes: thin lanes on 16 px rows, each a run of bordered rectangles over the gray track, green when the player is better off than
 * the opponent and orange when worse off (the losses lane runs on to indigo and to purple), the label in the label column. Every sample window is a tooltip hotspot.
 */
final class LarvaDifferenceLanePainter {

    /** Space between the rail's last label line and the first lane. */
    static final int TOP_GAP = 4;

    /** Extra height of a window's tooltip area above and below the lane, as the resource lanes. */
    private static final int HOVER_PAD = 4;

    private LarvaPalette palette = LarvaPalette.LIGHT;

    /** The font size choice (Epic 31): the row step grows with the label text; {@link LarvaTextScale#ONE} by default. */
    private LarvaTextScale text = LarvaTextScale.ONE;

    /** Sets the colors of the next paint. */
    void setPalette( final LarvaPalette palette ) {
        this.palette = palette;
    }

    /** Sets the text scale of the next paint (Epic 31). */
    void setTextScale( final LarvaTextScale text ) {
        this.text = text;
    }

    /** @return the height of the lanes: 0 without lanes */
    static int heightOf( final LarvaDifferenceLanesModel model ) {
        return heightOf( model, LarvaTextScale.ONE );
    }

    /** @return {@link #heightOf(LarvaDifferenceLanesModel)} at the text scale (Epic 31) */
    static int heightOf( final LarvaDifferenceLanesModel model, final LarvaTextScale text ) {
        return model == null || model.lanes.isEmpty() ? 0 : text.px( TOP_GAP ) + model.lanes.size() * text.atLeast( LarvaResourceLanePainter.ROW_STEP );
    }

    /**
     * @param top the bottom of the text above; the first lane row starts {@link #TOP_GAP} below
     * @return {@link #heightOf(LarvaDifferenceLanesModel)}
     */
    int paint( final Graphics2D g, final FontMetrics fm, final LarvaDifferenceLanesModel model, final int labelX, final int railLeft,
            final int railWidth, final int top, final long replayLengthMs, final LarvaSupplyRailPainter.Hotspots hotspots ) {
        if ( model == null || model.lanes.isEmpty() )
            return 0;
        final int rowStep = text.atLeast( LarvaResourceLanePainter.ROW_STEP );
        final int laneHeight = LarvaResourceLanePainter.LANE_HEIGHT;
        int rowTop = top + text.px( TOP_GAP );
        for ( final LarvaDifferenceLanesModel.Lane lane : model.lanes ) {
            g.setColor( palette.subtleText );
            g.drawString( fit( fm, lane, railLeft - text.px( LarvaResourceLanePainter.LABEL_GAP ) - labelX ), labelX,
                    rowTop + ( rowStep + fm.getAscent() - fm.getDescent() ) / 2 );
            paintLane( g, lane, railLeft, railWidth, rowTop + ( rowStep - laneHeight ) / 2, replayLengthMs, hotspots );
            rowTop += rowStep;
        }
        return heightOf( model, text );
    }

    private void paintLane( final Graphics2D g, final LarvaDifferenceLanesModel.Lane lane, final int railLeft, final int railWidth, final int laneY,
            final long replayLengthMs, final LarvaSupplyRailPainter.Hotspots hotspots ) {
        if ( lane.segments.isEmpty() )
            return;
        final int laneHeight = LarvaResourceLanePainter.LANE_HEIGHT;
        final long endMs = lane.segments.get( lane.segments.size() - 1 ).endMs;
        LarvaRailStyle.paintTrack( g, palette, railLeft, laneY, Math.max( 2, x( endMs, replayLengthMs, railWidth ) ), laneHeight, 0, palette.outline );
        for ( final LarvaDifferenceLanesModel.Segment segment : lane.segments ) {
            final int startX = railLeft + x( segment.startMs, replayLengthMs, railWidth );
            final int width = Math.max( 1, railLeft + x( segment.endMs, replayLengthMs, railWidth ) - startX );
            if ( segment.step != 0 )
                LarvaRailStyle.paintBar( g, palette, startX, laneY, width, laneHeight, 0, palette.differenceColor( lane.kind, segment.step ) );
            if ( hotspots == null )
                continue;
            for ( final LarvaDifferenceLanesModel.Hover hover : segment.hovers ) {
                final int hoverX = railLeft + x( hover.startMs, replayLengthMs, railWidth );
                final int hoverWidth = Math.max( 1, railLeft + x( hover.endMs, replayLengthMs, railWidth ) - hoverX );
                hotspots.add( new Rectangle( hoverX, laneY - HOVER_PAD, hoverWidth, laneHeight + 2 * HOVER_PAD ), hover.tooltip );
            }
        }
    }

    /** @return the longest label that fits: {@code Army value difference}, {@code Army difference}, then {@code Army} */
    static String fit( final FontMetrics fm, final LarvaDifferenceLanesModel.Lane lane, final int width ) {
        final String shortTitle = lane.kind.getShortTitle();
        for ( final String text : new String[] { lane.title, shortTitle + " difference" } )
            if ( fm.stringWidth( text ) <= width )
                return text;
        return shortTitle;
    }

    private static int x( final long ms, final long replayLengthMs, final int railWidth ) {
        return LarvaResourceLanePainter.x( ms, replayLengthMs, railWidth );
    }
}
