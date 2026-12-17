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

    static final Color TICK_COLOR = new Color( 67, 160, 71 );

    /** A round whose leftover box did not fit before the next round. */
    static final Color RED_TICK_COLOR = new Color( 198, 40, 40 );

    /** Leftover larva: a red that differs from the hatchery rail's 3-larva bars (220, 70, 70) and the missed-inject red (196, 40, 40). */
    static final Color LEFTOVER_COLOR = new Color( 236, 64, 122 );

    static final Color LEFTOVER_TEXT_COLOR = Color.WHITE;

    static final Color LABEL_COLOR = LarvaRailStyle.OUTLINE_COLOR;

    /** @return the height of the lane's row */
    static int heightOf( final LarvaSpendingLaneModel model ) {
        return ROW_HEIGHT;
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
        LarvaRailStyle.paintTrack( g, railLeft, trackY, Math.max( 6, railWidth ), TRACK_HEIGHT, LarvaRailStyle.LANE_ARC, LarvaRailStyle.OUTLINE_COLOR );
        g.setColor( LABEL_COLOR );
        g.drawString( LarvaSpendingLaneModel.TITLE, railLeft - LarvaRailStyle.STATUS_LABEL_GAP - fm.stringWidth( LarvaSpendingLaneModel.TITLE ),
                trackY + TRACK_HEIGHT );

        final int boxWidth = boxWidth( fm );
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
                    paintBox( g, fm, boxLeft, bandY, boxWidth, Math.min( tick.larvaLeft, 99 ) );
                    if ( hotspots != null && tick.tooltip != null )
                        hotspots.add( new Rectangle( boxLeft, bandY, boxWidth, BAND_HEIGHT ), tick.tooltip );
                }
            }
            g.setColor( red ? RED_TICK_COLOR : TICK_COLOR );
            g.fillRect( x, bandY, TICK_WIDTH, BAND_HEIGHT );
            if ( hotspots != null && tick.tooltip != null ) // a little wider than the tick, so it can be found with the mouse
                hotspots.add( new Rectangle( x - 1, bandY, TICK_WIDTH + 2, BAND_HEIGHT ), tick.tooltip );
        }
        return heightOf( model );
    }

    private static void paintBox( final Graphics2D g, final FontMetrics fm, final int x, final int y, final int width, final int larvaLeft ) {
        LarvaRailStyle.paintBar( g, x, y, width, BAND_HEIGHT, LarvaRailStyle.LANE_ARC, LEFTOVER_COLOR );
        final String text = String.valueOf( larvaLeft );
        g.setColor( LEFTOVER_TEXT_COLOR );
        g.drawString( text, x + BOX_PADDING, y + ( BAND_HEIGHT + fm.getAscent() - fm.getDescent() ) / 2 );
    }
}
