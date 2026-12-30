package io.github.minetonight.larvasecondslostextmod;

import io.github.minetonight.larvasecondslostextmod.zergproduction.ZergCapacityLevel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The Production capacity lane of a Zerg player (Epic 30, S05), painted under the Larva spent lane: whether the larva born could spend
 * the income left for larva, over the game. Times are display milliseconds, as the other rails. Immutable.
 */
final class LarvaZergCapacityLaneModel {

    static final String TITLE = "Production capacity";

    /** The label when the full one does not fit the label column. */
    static final String SHORT_TITLE = "Capacity";

    /** One sample window's hover area and its tooltip. */
    static final class Hover {

        final long startMs;

        final long endMs;

        final String tooltip;

        Hover( final long startMs, final long endMs, final String tooltip ) {
            this.startMs = startMs;
            this.endMs = endMs;
            this.tooltip = tooltip;
        }
    }

    /** One painted run of one shade, with a hover per sample window. */
    static final class Segment {

        final long startMs;

        final long endMs;

        final ZergCapacityLevel level;

        final List< Hover > hovers;

        Segment( final long startMs, final long endMs, final ZergCapacityLevel level, final List< Hover > hovers ) {
            this.startMs = startMs;
            this.endMs = endMs;
            this.level = level;
            this.hovers = Collections.unmodifiableList( new ArrayList<>( hovers ) );
        }
    }

    final List< Segment > segments;

    LarvaZergCapacityLaneModel( final List< Segment > segments ) {
        this.segments = Collections.unmodifiableList( new ArrayList<>( segments ) );
    }
}
