package io.github.minetonight.larvasecondslostextmod;

import io.github.minetonight.larvasecondslostextmod.resources.ResourceBankLevel;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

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

    /** Secondary text: lane details, text lines. */
    static final Color SUBTLE_TEXT_COLOR = new Color( 92, 104, 117 );

    /** Ticks for lost larva and lost overlord eggs. */
    static final Color MARKER_COLOR = Color.BLACK;

    /** The hatchery rail's 3-larva red. On the T/P lanes: idle time and energy at 200, so red means lost time across the page (OQ-31). */
    static final Color LOST_TIME_COLOR = new Color( 220, 70, 70 );

    /** T/P lanes: a unit in production, as the inject lane's green (epic 23, 3.8). */
    static final Color PRODUCING_COLOR = new Color( 67, 160, 71 );

    /** T/P lanes: a morph, transform or add-on build (busy, OQ-4). */
    static final Color BUSY_OTHER_COLOR = new Color( 96, 125, 139 );

    /** T/P lanes: the hatching of a lifted building (not available, OQ-3). */
    static final Color FLYING_HATCH_COLOR = new Color( 120, 128, 138 );

    /** T/P add-on lanes: a tech lab attached. */
    static final Color TECH_LAB_COLOR = new Color( 154, 163, 173 );

    /**
     * T/P lanes: the chrono boost stripe on the boosted building's rail. A light teal (maintainer, 2026-12-17; a dark blue until then, too
     * dark to see): it sits mostly on the green producing bars, where a classic teal blends in, so it leans towards cyan and light.
     */
    static final Color CHRONO_COLOR = new Color( 0, 200, 210 );

    /**
     * Hatchery rails: the stripe of a queen in training (2026-12-16), as the chrono stripe of the T/P rails. A bright violet purple
     * (maintainer, 2026-12-17; a dark purple until then): unlike the gray track, the red 3-larva bars and the green inject lane, and bluer
     * than the T/P energy's purple-pink.
     */
    static final Color QUEEN_TRAINING_COLOR = new Color( 170, 0, 255 );

    /** Energy lanes: 50 energy or more, below 200 (epic 23, 3.5), in the purple-pink of the game's energy bar (maintainer, 2026-12-16). */
    static final Color ENERGY_READY_COLOR = new Color( 196, 84, 214 );

    /** Energy lanes: at 200, regeneration lost. */
    static final Color ENERGY_CAPPED_COLOR = LOST_TIME_COLOR;

    /**
     * Epic 24 (3.6, OQ-13): the resource heat map's colors by {@link ResourceBankLevel}: up to 300 the track (no fill), then yellow,
     * orange, red-orange, deep red, purple, blue, indigo.
     */
    private static final Color[] RESOURCE_LEVEL_COLORS = { RAIL_COLOR, new Color( 247, 214, 64 ), new Color( 245, 146, 35 ),
            new Color( 214, 87, 32 ), new Color( 183, 28, 28 ), new Color( 142, 68, 173 ), new Color( 30, 110, 220 ), new Color( 63, 33, 140 ) };

    /** @return the heat map's color of the level (the track's gray for the lowest) */
    static Color resourceLevelColor( final ResourceBankLevel level ) {
        return RESOURCE_LEVEL_COLORS[ level.ordinal() ];
    }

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

    /** Paints an empty track: the outer and inner gray fill, and the outline in {@code outline}. */
    static void paintTrack( final Graphics2D g, final int x, final int y, final int width, final int height, final int arc, final Color outline ) {
        if ( outsideClip( g, x, y, width, height ) )
            return;
        g.setColor( RAIL_COLOR );
        g.fillRoundRect( x, y, width, height, arc, arc );
        g.setColor( LIFETIME_RAIL_COLOR );
        g.fillRoundRect( x + 1, y + 1, Math.max( 4, width - 2 ), Math.max( 3, height - 2 ), Math.max( 0, arc - 1 ), Math.max( 0, arc - 1 ) );
        g.setColor( outline );
        g.drawRoundRect( x, y, width, height, arc, arc );
    }

    /** Paints a bar in {@code fill} with the dark outline. */
    static void paintBar( final Graphics2D g, final int x, final int y, final int width, final int height, final int arc, final Color fill ) {
        if ( outsideClip( g, x, y, width, height ) )
            return;
        g.setColor( fill );
        g.fillRoundRect( x, y, width, height, arc, arc );
        g.setColor( OUTLINE_COLOR );
        g.drawRoundRect( x, y, width, height, arc, arc );
    }

    /** Paints a tick centered on {@code centerX}. */
    static void paintMarker( final Graphics2D g, final int centerX, final int y, final int height ) {
        if ( outsideClip( g, centerX - MARKER_WIDTH / 2, y, MARKER_WIDTH, height ) )
            return;
        g.setColor( MARKER_COLOR );
        g.fillRoundRect( centerX - MARKER_WIDTH / 2, y, MARKER_WIDTH, height, MARKER_ARC, MARKER_ARC );
    }
}
