package io.github.minetonight.larvasecondslostextmod;

import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;

/**
 * Paints one player's Larva spent lane on the replay page (Epic 22, S09, epic 3.4), between the Supply Management rail and the first
 * hatchery rail: a thin gray track in the overlord lane's look, named "Larva spent" left of it; a green tick per spending round; after
 * a round that left larva while minerals and supply allowed more, a raspberry box with the number of larva left. When the next tick
 * falls inside that box, the box is left out and the tick turns red; the tooltip tells the larva left either way.
 */
final class LarvaSpendingLanePainter {

    /** Receives a tick's or box's hover area. */
    interface Hotspots {
        void add( Rectangle bounds, String tooltip );
    }

    /** Height of the band the ticks and boxes fill; the 6 px track sits in its middle. */
    static final int BAND_HEIGHT = 14;

    /** Top of the band relative to the row top (the row's label baseline is {@code y + 2}, as on a hatchery row). */
    static final int BAND_TOP = -6;

    static final int TRACK_HEIGHT = LarvaRailStyle.LANE_HEIGHT;

    static final int TRACK_TOP = BAND_TOP + ( BAND_HEIGHT - TRACK_HEIGHT ) / 2;

    static final int TICK_WIDTH = 2;

    /** Space from this row's baseline to the next row's first baseline, as between hatchery rows. */
    static final int ROW_HEIGHT = 24;

    /** Padding left and right of the number in a leftover box. */
    static final int BOX_PADDING = 2;

    /** The colors to paint with (Epic 25); the light theme until the page sets its own. */
    private LarvaPalette palette = LarvaPalette.LIGHT;

    /** The font size choice (Epic 31): the row steps and the leftover boxes grow with the text; {@link LarvaTextScale#ONE} by default. */
    private LarvaTextScale text = LarvaTextScale.ONE;

    /** Sets the colors of the next paint. */
    void setPalette( final LarvaPalette palette ) {
        this.palette = palette;
    }

    /** Sets the text scale of the next paint (Epic 31). */
    void setTextScale( final LarvaTextScale text ) {
        this.text = text;
    }

    /** Space the Production capacity lane's row adds under the Larva spent row (Epic 30), baseline to baseline. */
    static final int CAPACITY_ROW_HEIGHT = 20;

    /** Top of the capacity lane relative to its row's baseline: the 8 px lane sits where the Larva spent track sits on its row. */
    static final int CAPACITY_LANE_TOP = -4;

    /** Extra height of a window's tooltip area above and below the capacity lane, as the resource lanes. */
    private static final int HOVER_PAD = 4;

    static int heightOf( final LarvaSpendingLaneModel model ) {
        return heightOf( model, LarvaTextScale.ONE );
    }

    /** @return {@link #heightOf(LarvaSpendingLaneModel)} at the text scale (Epic 31) */
    static int heightOf( final LarvaSpendingLaneModel model, final LarvaTextScale text ) {
        return text.atLeast( ROW_HEIGHT ) + ( model.capacity == null ? 0 : text.atLeast( CAPACITY_ROW_HEIGHT ) );
    }

    /** @return the width of a leftover box: two digits plus padding */
    static int boxWidth( final FontMetrics fm ) {
        return fm.stringWidth( "00" ) + 2 * BOX_PADDING;
    }

    /**
     * @param y the row top, as for a hatchery row
     * @return the height used
     */
    int paint( final Graphics2D g, final FontMetrics fm, final LarvaSpendingLaneModel model, final int railLeft, final int railWidth, final int y,
            final long replayLengthMs, final Hotspots hotspots ) {
        final int bandY = y + BAND_TOP;
        final int trackY = y + TRACK_TOP;
        LarvaRailStyle.paintTrack( g, palette, railLeft, trackY, Math.max( 6, railWidth ), TRACK_HEIGHT, LarvaRailStyle.LANE_ARC, palette.outline );
        g.setColor( palette.outline );
        g.drawString( LarvaSpendingLaneModel.TITLE, railLeft - LarvaRailStyle.STATUS_LABEL_GAP - fm.stringWidth( LarvaSpendingLaneModel.TITLE ),
                trackY + TRACK_HEIGHT );

        final int boxWidth = boxWidth( fm );
        // Epic 31: a leftover box holds a number, so it grows with the text, centered on the track as the band
        final int boxHeight = text.atLeast( BAND_HEIGHT );
        final int boxY = trackY + TRACK_HEIGHT / 2 - boxHeight / 2;
        final int count = model.ticks.size();
        final int[] xs = new int[ count ];
        for ( int i = 0; i < count; i++ )
            xs[ i ] = railLeft + LarvaSupplyRailPainter.scale( model.ticks.get( i ).ms, replayLengthMs, railWidth );
        for ( int i = 0; i < count; i++ ) {
            final LarvaSpendingLaneModel.Tick tick = model.ticks.get( i );
            final int x = xs[ i ];
            boolean red = false;
            if ( tick.couldSpend && tick.larvaLeft > 0 ) {
                final int boxLeft = x + TICK_WIDTH;
                final boolean nextInside = i + 1 < count && xs[ i + 1 ] < boxLeft + boxWidth;
                if ( nextInside )
                    red = true;
                else {
                    paintBox( g, fm, boxLeft, boxY, boxWidth, boxHeight, Math.min( tick.larvaLeft, 99 ) );
                    if ( hotspots != null && tick.tooltip != null )
                        hotspots.add( new Rectangle( boxLeft, boxY, boxWidth, boxHeight ), tick.tooltip );
                }
            }
            g.setColor( red ? palette.spendingRedTick : palette.spendingTick );
            g.fillRect( x, bandY, TICK_WIDTH, BAND_HEIGHT );
            if ( hotspots != null && tick.tooltip != null ) // a little wider than the tick, so it can be found with the mouse
                hotspots.add( new Rectangle( x - 1, bandY, TICK_WIDTH + 2, BAND_HEIGHT ), tick.tooltip );
        }
        if ( model.capacity != null )
            paintCapacity( g, fm, model.capacity, railLeft, railWidth, y + text.atLeast( ROW_HEIGHT ), replayLengthMs, hotspots );
        return heightOf( model, text );
    }

    /**
     * Paints the Production capacity lane (Epic 30) on the row below: the label right-aligned in the label column as "Larva spent", the
     * gray track, a rectangle per segment in its shade (none when even or without income left for larva), a hover per sample window.
     *
     * @param baseline the capacity row's baseline
     */
    private void paintCapacity( final Graphics2D g, final FontMetrics fm, final LarvaZergCapacityLaneModel lane, final int railLeft, final int railWidth,
            final int baseline, final long replayLengthMs, final Hotspots hotspots ) {
        final int laneHeight = LarvaResourceLanePainter.LANE_HEIGHT;
        final int laneY = baseline + CAPACITY_LANE_TOP;
        final String title = capacityTitle( fm, railLeft );
        g.setColor( palette.outline );
        g.drawString( title, railLeft - LarvaRailStyle.STATUS_LABEL_GAP - fm.stringWidth( title ), laneY + laneHeight );
        if ( lane.segments.isEmpty() )
            return;
        final long endMs = lane.segments.get( lane.segments.size() - 1 ).endMs;
        LarvaRailStyle.paintTrack( g, palette, railLeft, laneY, Math.max( 2, x( endMs, replayLengthMs, railWidth ) ), laneHeight, 0, palette.outline );
        for ( final LarvaZergCapacityLaneModel.Segment segment : lane.segments ) {
            final int startX = railLeft + x( segment.startMs, replayLengthMs, railWidth );
            final int width = Math.max( 1, railLeft + x( segment.endMs, replayLengthMs, railWidth ) - startX );
            if ( segment.level.getStep() > 0 )
                LarvaRailStyle.paintBar( g, palette, startX, laneY, width, laneHeight, 0, palette.zergCapacityColor( segment.level ) );
            if ( hotspots == null )
                continue;
            for ( final LarvaZergCapacityLaneModel.Hover hover : segment.hovers ) {
                final int hoverX = railLeft + x( hover.startMs, replayLengthMs, railWidth );
                final int hoverWidth = Math.max( 1, railLeft + x( hover.endMs, replayLengthMs, railWidth ) - hoverX );
                hotspots.add( new Rectangle( hoverX, laneY - HOVER_PAD, hoverWidth, laneHeight + 2 * HOVER_PAD ), hover.tooltip );
            }
        }
    }

    /** @return {@code Production capacity}, or {@code Capacity} when the label column is too narrow */
    static String capacityTitle( final FontMetrics fm, final int railLeft ) {
        return railLeft - LarvaRailStyle.STATUS_LABEL_GAP - fm.stringWidth( LarvaZergCapacityLaneModel.TITLE ) >= 0 ? LarvaZergCapacityLaneModel.TITLE
                : LarvaZergCapacityLaneModel.SHORT_TITLE;
    }

    private static int x( final long ms, final long replayLengthMs, final int railWidth ) {
        return LarvaResourceLanePainter.x( ms, replayLengthMs, railWidth );
    }

    private void paintBox( final Graphics2D g, final FontMetrics fm, final int x, final int y, final int width, final int height,
            final int larvaLeft ) {
        LarvaRailStyle.paintBar( g, palette, x, y, width, height, LarvaRailStyle.LANE_ARC, palette.spendingLeftover );
        final String number = String.valueOf( larvaLeft );
        g.setColor( palette.spendingLeftoverText );
        g.drawString( number, x + BOX_PADDING, y + ( height + fm.getAscent() - fm.getDescent() ) / 2 );
    }
}
