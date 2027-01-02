package io.github.minetonight.larvasecondslostextmod;

import io.github.minetonight.larvasecondslostextmod.supply.SupplyBlockCause;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.List;

/**
 * Paints one player's Supply Management rail on the replay page (Epic 21, S07, sections 3.2, 3.3, 3.5) in the style of the hatchery
 * rails ({@link LarvaRailStyle}), outlined purple: four label lines; on top the thin provider lane (named "Overlords" like the inject
 * lane, "Depots" or "Pylons" for Terran and Protoss) with a bar per block-ending provider (no tooltip) and a tick where one was
 * killed; below it the rail with a bar per zone, colored by cause (hover: tooltip). In a 1v1 the supply, army value and army
 * losses difference lanes follow under the label lines ({@link LarvaDifferenceLanePainter}, Epic 28, Epic 36).
 */
final class LarvaSupplyRailPainter {

    /** Receives a zone's hover area. */
    interface Hotspots {
        void add( Rectangle bounds, String tooltip );
    }

    /** Name of the Zerg lane, right-aligned left of the rail as "Inject" and "Missed" on the hatchery rows; the model names its own. */
    static final String LANE_LABEL = LarvaSupplyVocabulary.ZERG.laneLabel;

    static final int LANE_HEIGHT = LarvaRailStyle.LANE_HEIGHT;

    /** Top of the provider lane below the row top (the first label baseline is at {@code y + 2}, as on a hatchery row). */
    static final int LANE_TOP = 2;

    static final int RAIL_HEIGHT = LarvaRailStyle.RAIL_HEIGHT;

    /** Top of the rail below the row top: under the lane, the gap of a hatchery rail and its inject lane between them. */
    static final int RAIL_TOP = LANE_TOP + LANE_HEIGHT + LarvaRailStyle.LANE_GAP;

    static final int LINE_STEP = 14;

    /** Space from the last label baseline to the next row's first baseline, as between hatchery rows. */
    static final int GAP_BELOW_TEXT = 24;

    /** The colors to paint with (Epic 25); the light theme until the page sets its own. */
    private LarvaPalette palette = LarvaPalette.LIGHT;

    private final LarvaDifferenceLanePainter differencePainter = new LarvaDifferenceLanePainter();

    /** The font size choice (Epic 31): the label lines' steps and the gap below them; {@link LarvaTextScale#ONE} by default. */
    private LarvaTextScale text = LarvaTextScale.ONE;

    /** Sets the colors of the next paint. */
    void setPalette( final LarvaPalette palette ) {
        this.palette = palette;
        differencePainter.setPalette( palette );
    }

    /** Sets the text scale of the next paint (Epic 31). */
    void setTextScale( final LarvaTextScale text ) {
        this.text = text;
        differencePainter.setTextScale( text );
    }

    /** @return the bar color of a zone's cause */
    Color colorOf( final SupplyBlockCause cause ) {
        switch ( cause ) {
            case PROVIDER_LOST_FAR :
                return palette.supplyScout;
            case PROVIDER_LOST_AT_HOME :
                return palette.supplyHome;
            case TOWN_HALL_LOST :
                return palette.supplyHatchery;
            case MAXED :
                return palette.supplyMaxed;
            case OPENING :
                return palette.supplyOpening;
            case FORGOT :
            default :
                return palette.supplyForgot;
        }
    }

    /** @return the height of the rail's row: its label lines, the difference lanes (Epic 28) and the gap to the next row */
    static int heightOf( final LarvaSupplyRailModel model ) {
        return heightOf( model, LarvaTextScale.ONE );
    }

    /** @return {@link #heightOf(LarvaSupplyRailModel)} at the text scale (Epic 31) */
    static int heightOf( final LarvaSupplyRailModel model, final LarvaTextScale text ) {
        return text.px( LINE_STEP ) * ( model.getTextLines().size() - 1 ) + text.atLeast( GAP_BELOW_TEXT )
                + LarvaDifferenceLanePainter.heightOf( model.difference, text );
    }

    /** @return the top of the difference lanes: under the last label line's descent */
    static int differenceTop( final LarvaSupplyRailModel model, final int y ) {
        return differenceTop( model, y, LarvaTextScale.ONE );
    }

    private static int differenceTop( final LarvaSupplyRailModel model, final int y, final LarvaTextScale text ) {
        return y + 2 + text.px( LINE_STEP ) * ( model.getTextLines().size() - 1 ) + text.px( TEXT_DESCENT );
    }

    /** Space below a label baseline that the letters' descent takes. */
    static final int TEXT_DESCENT = 4;

    /**
     * @param y the row top, as for a hatchery row (its first label baseline is {@code y + 2})
     * @return the height used ({@link #heightOf(LarvaSupplyRailModel)})
     */
    int paint( final Graphics2D g, final FontMetrics fm, final LarvaSupplyRailModel model, final int labelX, final int railLeft, final int railWidth,
            final int y, final long replayLengthMs, final Hotspots hotspots ) {
        paintLabels( g, fm, model, labelX, y );
        if ( hotspots != null && model.rank.getTooltip() != null ) // Epic 27, S13: the rank line explains its level and percentile
            hotspots.add( new Rectangle( labelX, y + 2 + text.px( LINE_STEP ) - fm.getAscent(), Math.max( 1, railLeft - labelX ), text.px( LINE_STEP ) ),
                    LarvaRanking.tooltipHtml( model.rank.getTooltip() ) );
        final int width = Math.max( 6, scale( model.railEndMs <= 0L ? replayLengthMs : model.railEndMs, replayLengthMs, railWidth ) );
        final int laneY = y + LANE_TOP;
        final int railY = y + RAIL_TOP;

        LarvaRailStyle.paintTrack( g, palette, railLeft, laneY, width, LANE_HEIGHT, LarvaRailStyle.LANE_ARC, palette.supplyRailOutline );
        g.setColor( palette.supplyRailOutline );
        g.drawString( model.laneLabel, railLeft - LarvaRailStyle.STATUS_LABEL_GAP - fm.stringWidth( model.laneLabel ), laneY + LANE_HEIGHT );
        LarvaRailStyle.paintTrack( g, palette, railLeft, railY, width, RAIL_HEIGHT, LarvaRailStyle.RAIL_ARC, palette.supplyRailOutline );

        for ( final LarvaSupplyRailModel.Zone zone : model.zones ) {
            final int startX = railLeft + scale( zone.startMs, replayLengthMs, railWidth );
            final int zoneWidth = barWidth( startX, railLeft + scale( zone.endMs, replayLengthMs, railWidth ) );
            final int barY = railY + LarvaRailStyle.BAR_INSET;
            final int barHeight = RAIL_HEIGHT - 2 * LarvaRailStyle.BAR_INSET;
            LarvaRailStyle.paintBar( g, palette, startX, barY, zoneWidth, barHeight, LarvaRailStyle.BAR_ARC, colorOf( zone.cause ) );
            if ( hotspots != null && zone.tooltip != null )
                hotspots.add( new Rectangle( startX, barY, zoneWidth, barHeight ), zone.tooltip );
        }

        for ( final LarvaSupplyRailModel.Line line : model.lines ) {
            final int startX = railLeft + scale( line.startMs, replayLengthMs, railWidth );
            final int lineWidth = barWidth( startX, railLeft + scale( line.endMs, replayLengthMs, railWidth ) );
            LarvaRailStyle.paintBar( g, palette, startX, laneY + 1, lineWidth, LANE_HEIGHT - 2, LarvaRailStyle.LANE_ARC,
                    line.preventive ? palette.supplyPreventiveLine : palette.supplyReactiveLine );
        }
        // ticks last, so a later provider's bar does not cover them (as the missed-larva ticks on the hatchery rails)
        for ( final LarvaSupplyRailModel.Line line : model.lines )
            if ( line.killed ) {
                final int startX = railLeft + scale( line.startMs, replayLengthMs, railWidth );
                LarvaRailStyle.paintMarker( g, palette, startX + barWidth( startX, railLeft + scale( line.endMs, replayLengthMs, railWidth ) ), laneY - 1,
                        LANE_HEIGHT + 2 );
            }
        differencePainter.paint( g, fm, model.difference, labelX, railLeft, railWidth, differenceTop( model, y, text ), replayLengthMs, hotspots );
        return heightOf( model, text );
    }

    private static int barWidth( final int startX, final int endX ) {
        return Math.max( LarvaRailStyle.MIN_BAR_WIDTH, endX - startX );
    }

    private void paintLabels( final Graphics2D g, final FontMetrics fm, final LarvaSupplyRailModel model, final int x, final int y ) {
        final List< String > texts = model.getTextLines();
        g.setColor( palette.outline );
        g.drawString( texts.get( 0 ), x, y + 2 );
        g.setColor( palette.subtleText );
        paintRank( g, fm, model.rank, x, y + 2 + text.px( LINE_STEP ), palette.rankColor( model.rank.getDirection() ) );
        for ( int i = 2; i < texts.size(); i++ )
            g.drawString( texts.get( i ), x, y + 2 + text.px( LINE_STEP ) * i );
    }

    /** Paints the rank line with its marked part in bold, in its direction's color (as the ranking cells, Epic 27 S13). */
    private static void paintRank( final Graphics2D g, final FontMetrics fm, final LarvaRanking rank, final int x, final int baseline,
            final java.awt.Color markColor ) {
        final String text = rank.getText();
        if ( !rank.hasLabel() ) {
            g.drawString( text, x, baseline );
            return;
        }
        final String before = text.substring( 0, rank.getLabelStart() );
        final String label = text.substring( rank.getLabelStart(), rank.getLabelEnd() );
        g.drawString( before, x, baseline );
        final Font regular = g.getFont();
        final Font bold = LarvaFonts.bold( regular );
        final int labelX = x + fm.stringWidth( before );
        final java.awt.Color textColor = g.getColor();
        g.setFont( bold );
        if ( markColor != null )
            g.setColor( markColor );
        g.drawString( label, labelX, baseline );
        g.setColor( textColor );
        final int afterX = labelX + g.getFontMetrics( bold ).stringWidth( label );
        g.setFont( regular );
        g.drawString( text.substring( rank.getLabelEnd() ), afterX, baseline );
    }

    static int scale( final long value, final long maxValue, final int width ) {
        if ( maxValue <= 0L )
            return 0;
        return (int) ( Math.max( 0L, Math.min( value, maxValue ) ) * width / maxValue );
    }
}
