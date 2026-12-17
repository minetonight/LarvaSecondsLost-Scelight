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
 * killed; below it the rail with a bar per zone, colored by cause (hover: tooltip).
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

    /** Outline of the rail and the lane, so they stand apart from the hatchery rails. */
    static final Color RAIL_OUTLINE_COLOR = new Color( 106, 76, 147 );

    static final Color FORGOT_COLOR = new Color( 216, 67, 67 );

    static final Color SCOUT_COLOR = new Color( 240, 140, 46 );

    static final Color HOME_COLOR = new Color( 232, 194, 26 );

    static final Color HATCHERY_COLOR = new Color( 142, 68, 173 );

    static final Color MAXED_COLOR = new Color( 32, 32, 32 );

    static final Color OPENING_COLOR = new Color( 154, 163, 173 );

    static final Color PREVENTIVE_LINE_COLOR = new Color( 67, 160, 71 );

    static final Color REACTIVE_LINE_COLOR = new Color( 198, 40, 40 );

    private static final Color TITLE_COLOR = LarvaRailStyle.OUTLINE_COLOR;

    private static final Color TEXT_COLOR = new Color( 92, 104, 117 );

    static Color colorOf( final SupplyBlockCause cause ) {
        switch ( cause ) {
            case PROVIDER_LOST_FAR :
                return SCOUT_COLOR;
            case PROVIDER_LOST_AT_HOME :
                return HOME_COLOR;
            case TOWN_HALL_LOST :
                return HATCHERY_COLOR;
            case MAXED :
                return MAXED_COLOR;
            case OPENING :
                return OPENING_COLOR;
            case FORGOT :
            default :
                return FORGOT_COLOR;
        }
    }

    /** @return the height of the rail's row: its label lines plus the gap to the next row */
    static int heightOf( final LarvaSupplyRailModel model ) {
        return LINE_STEP * ( model.getTextLines().size() - 1 ) + GAP_BELOW_TEXT;
    }

    /**
     * @param y the row top, as for a hatchery row (its first label baseline is {@code y + 2})
     * @return the height used ({@link #heightOf(LarvaSupplyRailModel)})
     */
    int paint( final Graphics2D g, final FontMetrics fm, final LarvaSupplyRailModel model, final int labelX, final int railLeft, final int railWidth,
            final int y, final long replayLengthMs, final Hotspots hotspots ) {
        paintLabels( g, fm, model, labelX, y );
        final int width = Math.max( 6, scale( model.railEndMs <= 0L ? replayLengthMs : model.railEndMs, replayLengthMs, railWidth ) );
        final int laneY = y + LANE_TOP;
        final int railY = y + RAIL_TOP;

        LarvaRailStyle.paintTrack( g, railLeft, laneY, width, LANE_HEIGHT, LarvaRailStyle.LANE_ARC, RAIL_OUTLINE_COLOR );
        g.setColor( RAIL_OUTLINE_COLOR );
        g.drawString( model.laneLabel, railLeft - LarvaRailStyle.STATUS_LABEL_GAP - fm.stringWidth( model.laneLabel ), laneY + LANE_HEIGHT );
        LarvaRailStyle.paintTrack( g, railLeft, railY, width, RAIL_HEIGHT, LarvaRailStyle.RAIL_ARC, RAIL_OUTLINE_COLOR );

        for ( final LarvaSupplyRailModel.Zone zone : model.zones ) {
            final int startX = railLeft + scale( zone.startMs, replayLengthMs, railWidth );
            final int zoneWidth = barWidth( startX, railLeft + scale( zone.endMs, replayLengthMs, railWidth ) );
            final int barY = railY + LarvaRailStyle.BAR_INSET;
            final int barHeight = RAIL_HEIGHT - 2 * LarvaRailStyle.BAR_INSET;
            LarvaRailStyle.paintBar( g, startX, barY, zoneWidth, barHeight, LarvaRailStyle.BAR_ARC, colorOf( zone.cause ) );
            if ( hotspots != null && zone.tooltip != null )
                hotspots.add( new Rectangle( startX, barY, zoneWidth, barHeight ), zone.tooltip );
        }

        for ( final LarvaSupplyRailModel.Line line : model.lines ) {
            final int startX = railLeft + scale( line.startMs, replayLengthMs, railWidth );
            final int lineWidth = barWidth( startX, railLeft + scale( line.endMs, replayLengthMs, railWidth ) );
            LarvaRailStyle.paintBar( g, startX, laneY + 1, lineWidth, LANE_HEIGHT - 2, LarvaRailStyle.LANE_ARC,
                    line.preventive ? PREVENTIVE_LINE_COLOR : REACTIVE_LINE_COLOR );
        }
        // ticks last, so a later provider's bar does not cover them (as the missed-larva ticks on the hatchery rails)
        for ( final LarvaSupplyRailModel.Line line : model.lines )
            if ( line.killed ) {
                final int startX = railLeft + scale( line.startMs, replayLengthMs, railWidth );
                LarvaRailStyle.paintMarker( g, startX + barWidth( startX, railLeft + scale( line.endMs, replayLengthMs, railWidth ) ), laneY - 1,
                        LANE_HEIGHT + 2 );
            }
        return heightOf( model );
    }

    private static int barWidth( final int startX, final int endX ) {
        return Math.max( LarvaRailStyle.MIN_BAR_WIDTH, endX - startX );
    }

    private static void paintLabels( final Graphics2D g, final FontMetrics fm, final LarvaSupplyRailModel model, final int x, final int y ) {
        final List< String > texts = model.getTextLines();
        g.setColor( TITLE_COLOR );
        g.drawString( texts.get( 0 ), x, y + 2 );
        g.setColor( TEXT_COLOR );
        paintRank( g, fm, model.rank, x, y + 2 + LINE_STEP );
        for ( int i = 2; i < texts.size(); i++ )
            g.drawString( texts.get( i ), x, y + 2 + LINE_STEP * i );
    }

    /** Paints the rank line with its league label in bold (as the ranking cells, E20-S12). */
    private static void paintRank( final Graphics2D g, final FontMetrics fm, final LarvaRanking rank, final int x, final int baseline ) {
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
        g.setFont( bold );
        g.drawString( label, labelX, baseline );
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
