package io.github.minetonight.larvasecondslostextmod;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

/**
 * The look every rail of the replay timeline shares: the hatchery rails and their inject lanes, and the Supply Management rail and its
 * overlord lane (Epic 21). A rail is a rounded gray track; what happened on it is a rounded bar inset in the track, outlined dark; a
 * loss is a black tick across the track. The colors come from a {@link LarvaPalette} (Epic 25).
 */
final class LarvaRailStyle {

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

    /**
     * True if a shape at these bounds (its outline and antialiased edge included) cannot touch the clip: a scroll step repaints a thin
     * strip, and antialiased rounded shapes cost the same outside the clip as inside (E23-S24). No clip: never outside.
     */
    static boolean outsideClip( final Graphics2D g, final int x, final int y, final int width, final int height ) {
        final Rectangle clip = g.getClipBounds();
        return clip != null && !clip.intersects( x - 1, y - 1, Math.max( 0, width ) + 3, Math.max( 0, height ) + 3 );
    }

    /** Paints an empty track: the outer and inner fill of the palette, and the outline in {@code outline}. */
    static void paintTrack( final Graphics2D g, final LarvaPalette palette, final int x, final int y, final int width, final int height,
            final int arc, final Color outline ) {
        if ( outsideClip( g, x, y, width, height ) )
            return;
        g.setColor( palette.rail );
        g.fillRoundRect( x, y, width, height, arc, arc );
        g.setColor( palette.lifetimeRail );
        g.fillRoundRect( x + 1, y + 1, Math.max( 4, width - 2 ), Math.max( 3, height - 2 ), Math.max( 0, arc - 1 ), Math.max( 0, arc - 1 ) );
        g.setColor( outline );
        g.drawRoundRect( x, y, width, height, arc, arc );
    }

    /** Paints a bar in {@code fill} with the palette's outline. */
    static void paintBar( final Graphics2D g, final LarvaPalette palette, final int x, final int y, final int width, final int height,
            final int arc, final Color fill ) {
        if ( outsideClip( g, x, y, width, height ) )
            return;
        g.setColor( fill );
        g.fillRoundRect( x, y, width, height, arc, arc );
        g.setColor( palette.outline );
        g.drawRoundRect( x, y, width, height, arc, arc );
    }

    /** Paints a tick centered on {@code centerX}. */
    static void paintMarker( final Graphics2D g, final LarvaPalette palette, final int centerX, final int y, final int height ) {
        if ( outsideClip( g, centerX - MARKER_WIDTH / 2, y, MARKER_WIDTH, height ) )
            return;
        g.setColor( palette.marker );
        g.fillRoundRect( centerX - MARKER_WIDTH / 2, y, MARKER_WIDTH, height, MARKER_ARC, MARKER_ARC );
    }
}
