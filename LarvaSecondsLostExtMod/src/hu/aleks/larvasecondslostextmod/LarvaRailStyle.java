package hu.aleks.larvasecondslostextmod;

import java.awt.Color;
import java.awt.Graphics2D;

/**
 * The look every rail of the replay timeline shares: the hatchery rails and their inject lanes, and the Supply Management rail and its
 * overlord lane (Epic 21). A rail is a rounded gray track; what happened on it is a rounded bar inset in the track, outlined dark; a
 * loss is a black tick across the track.
 */
final class LarvaRailStyle {

    /** Outer fill of a track. */
    static final Color RAIL_COLOR = new Color( 214, 219, 226 );

    /** Inner fill of a track (the time the rail covers). */
    static final Color LIFETIME_RAIL_COLOR = new Color( 194, 201, 210 );

    /** Outline of tracks and bars. */
    static final Color OUTLINE_COLOR = new Color( 90, 90, 90 );

    /** Ticks for lost larva and lost overlord eggs. */
    static final Color MARKER_COLOR = Color.BLACK;

    static final int RAIL_HEIGHT = 16;

    static final int RAIL_ARC = 10;

    /** Arc of a bar inside a main rail. */
    static final int BAR_ARC = 8;

    /** Inset of a bar from the top and bottom of a main rail. */
    static final int BAR_INSET = 2;

    /** Height of a thin lane (inject, missed inject, overlords). */
    static final int LANE_HEIGHT = 6;

    static final int LANE_ARC = 6;

    /** Gap between a main rail and the lane next to it. */
    static final int LANE_GAP = 4;

    /** A bar is never narrower than this, so short windows stay visible and can be hovered. */
    static final int MIN_BAR_WIDTH = 8;

    static final int MARKER_WIDTH = 4;

    static final int MARKER_ARC = 3;

    /** Gap between a lane's right-aligned name and the rail's left edge. */
    static final int STATUS_LABEL_GAP = 8;

    private LarvaRailStyle() {
    }

    /** Paints an empty track: the outer and inner gray fill, and the outline in {@code outline}. */
    static void paintTrack( final Graphics2D g, final int x, final int y, final int width, final int height, final int arc, final Color outline ) {
        g.setColor( RAIL_COLOR );
        g.fillRoundRect( x, y, width, height, arc, arc );
        g.setColor( LIFETIME_RAIL_COLOR );
        g.fillRoundRect( x + 1, y + 1, Math.max( 4, width - 2 ), Math.max( 3, height - 2 ), arc - 1, arc - 1 );
        g.setColor( outline );
        g.drawRoundRect( x, y, width, height, arc, arc );
    }

    /** Paints a bar in {@code fill} with the dark outline. */
    static void paintBar( final Graphics2D g, final int x, final int y, final int width, final int height, final int arc, final Color fill ) {
        g.setColor( fill );
        g.fillRoundRect( x, y, width, height, arc, arc );
        g.setColor( OUTLINE_COLOR );
        g.drawRoundRect( x, y, width, height, arc, arc );
    }

    /** Paints a tick centered on {@code centerX}. */
    static void paintMarker( final Graphics2D g, final int centerX, final int y, final int height ) {
        g.setColor( MARKER_COLOR );
        g.fillRoundRect( centerX - MARKER_WIDTH / 2, y, MARKER_WIDTH, height, MARKER_ARC, MARKER_ARC );
    }
}
