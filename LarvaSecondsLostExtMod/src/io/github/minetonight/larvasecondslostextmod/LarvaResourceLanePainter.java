package io.github.minetonight.larvasecondslostextmod;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;

/**
 * Paints the resource lanes of a player block (Epic 24, 3.6) between the phase table and the block's time axis: three thin lanes, each
 * a heat map of one bank (bordered rectangles in the level's color over the gray track), with its label in the label column:
 * {@code Resources available (85 SQ) ▲ like Diamond}, the rank in its direction's color. Every sample window is a tooltip hotspot. In a 1v1 the income delta lanes
 * follow ({@link LarvaIncomeDeltaLanePainter}, Epic 28).
 */
final class LarvaResourceLanePainter {

    /** Receives the tooltip areas. */
    interface Hotspots {
        void add( Rectangle bounds, String tooltip );
    }

    /** One lane per row. */
    static final int ROW_STEP = 16;

    /** Thin lanes (the maintainer: "thin lanes"), a little taller than the 6 px rail lanes so the colors read. */
    static final int LANE_HEIGHT = 8;

    /** Space between the phase table and the first lane. */
    static final int TOP_GAP = 10;

    /** Space between a label and the rail. */
    static final int LABEL_GAP = 8;

    /** Extra height of a segment's tooltip area above and below the lane, so the thin lane is easy to hover. */
    private static final int HOVER_PAD = 4;

    /** The colors to paint with (Epic 25); the light theme until the page sets its own. */
    private LarvaPalette palette = LarvaPalette.LIGHT;

    /** Paints the income delta lanes under the bank lanes (Epic 28). */
    private final LarvaIncomeDeltaLanePainter incomeDeltaPainter = new LarvaIncomeDeltaLanePainter();

    /** The font size choice (Epic 31): the row step grows with the label text; {@link LarvaTextScale#ONE} by default. */
    private LarvaTextScale text = LarvaTextScale.ONE;

    /** Sets the colors of the next paint. */
    void setPalette( final LarvaPalette palette ) {
        this.palette = palette;
        incomeDeltaPainter.setPalette( palette );
    }

    /** Sets the text scale of the next paint (Epic 31). */
    void setTextScale( final LarvaTextScale text ) {
        this.text = text;
        incomeDeltaPainter.setTextScale( text );
    }

    /** @return the height the lanes take below the phase table, the income delta lanes included: 0 without lanes */
    static int heightOf( final LarvaResourceLanesModel model ) {
        return heightOf( model, LarvaTextScale.ONE );
    }

    /** @return {@link #heightOf(LarvaResourceLanesModel)} at the text scale (Epic 31) */
    static int heightOf( final LarvaResourceLanesModel model, final LarvaTextScale text ) {
        return model == null || model.lanes.isEmpty() ? 0
                : text.px( TOP_GAP ) + model.lanes.size() * text.atLeast( ROW_STEP ) + LarvaIncomeDeltaLanePainter.heightOf( model.incomeDelta, text );
    }

    /**
     * @param labelX the left edge of the labels
     * @param top the phase table's bottom; the first lane row starts {@link #TOP_GAP} below
     * @param replayLengthMs the time axis' length, for the x scale of the rails
     * @return {@link #heightOf(LarvaResourceLanesModel)}
     */
    int paint( final Graphics2D g, final FontMetrics fm, final LarvaResourceLanesModel model, final int labelX, final int railLeft, final int railWidth,
            final int top, final long replayLengthMs, final Hotspots hotspots ) {
        if ( model == null || model.lanes.isEmpty() )
            return 0;
        final int rowStep = text.atLeast( ROW_STEP );
        int rowTop = top + text.px( TOP_GAP );
        for ( final LarvaResourceLanesModel.Lane lane : model.lanes ) {
            paintLabel( g, fm, lane, labelX, railLeft - text.px( LABEL_GAP ) - labelX, rowTop + ( rowStep + fm.getAscent() - fm.getDescent() ) / 2 );
            if ( hotspots != null && lane.ranking != null && lane.ranking.getTooltip() != null ) // Epic 27, S13: the rank explained
                hotspots.add( new Rectangle( labelX, rowTop, Math.max( 1, railLeft - text.px( LABEL_GAP ) - labelX ), rowStep ),
                        LarvaRanking.tooltipHtml( lane.ranking.getTooltip() ) );
            paintLane( g, lane, railLeft, railWidth, rowTop + ( rowStep - LANE_HEIGHT ) / 2, replayLengthMs, hotspots );
            rowTop += rowStep;
        }
        incomeDeltaPainter.paint( g, fm, model.incomeDelta, labelX, railLeft, railWidth, rowTop, replayLengthMs, hotspots );
        return heightOf( model, text );
    }

    private void paintLane( final Graphics2D g, final LarvaResourceLanesModel.Lane lane, final int railLeft, final int railWidth, final int laneY,
            final long replayLengthMs, final Hotspots hotspots ) {
        if ( lane.segments.isEmpty() )
            return;
        final long endMs = lane.segments.get( lane.segments.size() - 1 ).endMs;
        LarvaRailStyle.paintTrack( g, palette, railLeft, laneY, Math.max( 2, x( endMs, replayLengthMs, railWidth ) ), LANE_HEIGHT, 0, palette.outline );
        for ( final LarvaResourceLanesModel.Segment segment : lane.segments ) {
            final int startX = railLeft + x( segment.startMs, replayLengthMs, railWidth );
            final int width = Math.max( 1, railLeft + x( segment.endMs, replayLengthMs, railWidth ) - startX );
            if ( segment.level.isFilled() )
                LarvaRailStyle.paintBar( g, palette, startX, laneY, width, LANE_HEIGHT, 0, palette.resourceLevelColor( segment.level ) );
            if ( hotspots == null )
                continue;
            for ( final LarvaResourceLanesModel.Hover hover : segment.hovers ) {
                final int hoverX = railLeft + x( hover.startMs, replayLengthMs, railWidth );
                final int hoverWidth = Math.max( 1, railLeft + x( hover.endMs, replayLengthMs, railWidth ) - hoverX );
                hotspots.add( new Rectangle( hoverX, laneY - HOVER_PAD, hoverWidth, LANE_HEIGHT + 2 * HOVER_PAD ), hover.tooltip );
            }
        }
    }

    /** Paints the longest label form that fits the width, a rank with a direction bold in its color. */
    void paintLabel( final Graphics2D g, final FontMetrics fm, final LarvaResourceLanesModel.Lane lane, final int x, final int width, final int baseline ) {
        final Label label = fit( fm, g.getFontMetrics( LarvaFonts.bold( g.getFont() ) ), lane, width );
        g.setColor( palette.subtleText );
        g.drawString( label.text, x, baseline );
        if ( label.ranking == null )
            return;
        final LarvaRanking ranking = label.ranking;
        final String text = ranking.getText();
        int rankX = x + fm.stringWidth( label.text + " " );
        if ( !ranking.hasLabel() ) {
            g.drawString( text, rankX, baseline );
            return;
        }
        final String before = text.substring( 0, ranking.getLabelStart() );
        final String league = text.substring( ranking.getLabelStart(), ranking.getLabelEnd() );
        g.drawString( before, rankX, baseline );
        rankX += fm.stringWidth( before );
        final Font regular = g.getFont();
        final Font bold = LarvaFonts.bold( regular );
        g.setFont( bold );
        final java.awt.Color textColor = g.getColor();
        if ( palette.rankColor( ranking.getDirection() ) != null )
            g.setColor( palette.rankColor( ranking.getDirection() ) );
        g.drawString( league, rankX, baseline );
        g.setColor( textColor );
        rankX += g.getFontMetrics( bold ).stringWidth( league );
        g.setFont( regular );
        g.drawString( text.substring( ranking.getLabelEnd() ), rankX, baseline );
    }

    /** The text before the ranking, and the ranking (or null when it is left out). */
    static final class Label {

        final String text;

        final LarvaRanking ranking;

        Label( final String text, final LarvaRanking ranking ) {
            this.text = text;
            this.ranking = ranking;
        }
    }

    /**
     * @return the longest form that fits (3.6): {@code Resources available (85 SQ) like Diamond}, then without {@code available}, then
     *         without the ranking, then the title alone
     */
    static Label fit( final FontMetrics fm, final FontMetrics boldMetrics, final LarvaResourceLanesModel.Lane lane, final int width ) {
        final String sq = lane.sqText();
        final String shortTitle = lane.kind.getTitle();
        final String[] titles = { lane.title, shortTitle };
        if ( lane.isRanked() )
            for ( final String title : titles ) {
                final String text = sq == null ? title : title + " " + sq;
                if ( fm.stringWidth( text + " " ) + rankingWidth( fm, boldMetrics, lane.ranking ) <= width )
                    return new Label( text, lane.ranking );
            }
        for ( final String title : titles ) {
            final String text = sq == null ? title : title + " " + sq;
            if ( fm.stringWidth( text ) <= width )
                return new Label( text, null );
        }
        return new Label( shortTitle, null );
    }

    private static int rankingWidth( final FontMetrics fm, final FontMetrics boldMetrics, final LarvaRanking ranking ) {
        final String text = ranking.getText();
        if ( !ranking.hasLabel() )
            return fm.stringWidth( text );
        return fm.stringWidth( text.substring( 0, ranking.getLabelStart() ) )
                + boldMetrics.stringWidth( text.substring( ranking.getLabelStart(), ranking.getLabelEnd() ) )
                + fm.stringWidth( text.substring( ranking.getLabelEnd() ) );
    }

    /** @return the x offset of a time on the rail, as the other rails ({@link LarvaSupplyRailPainter#scale}) */
    static int x( final long ms, final long replayLengthMs, final int railWidth ) {
        return LarvaSupplyRailPainter.scale( ms, replayLengthMs, railWidth );
    }
}
