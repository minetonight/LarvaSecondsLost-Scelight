package io.github.minetonight.larvasecondslostextmod;

import io.github.minetonight.larvasecondslostextmod.resources.IncomeDeltaLevel;
import io.github.minetonight.larvasecondslostextmod.resources.ResourceKind;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The income delta lanes of a player block in a 1v1 (Epic 28): minerals and gas, each the player's collection rate against the
 * opponent's over the game, painted under the resource lanes. Times are display milliseconds, as the other rails. Immutable.
 */
final class LarvaIncomeDeltaLanesModel {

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

        final IncomeDeltaLevel level;

        final List< Hover > hovers;

        Segment( final long startMs, final long endMs, final IncomeDeltaLevel level, final List< Hover > hovers ) {
            this.startMs = startMs;
            this.endMs = endMs;
            this.level = level;
            this.hovers = Collections.unmodifiableList( new ArrayList<>( hovers ) );
        }
    }

    /** One lane: {@code Minerals income difference} and its segments. */
    static final class Lane {

        final ResourceKind kind;

        /** {@code Minerals income difference}, {@code Gas income difference} */
        final String title;

        final List< Segment > segments;

        Lane( final ResourceKind kind, final String title, final List< Segment > segments ) {
            this.kind = kind;
            this.title = title;
            this.segments = Collections.unmodifiableList( new ArrayList<>( segments ) );
        }
    }

    final String playerName;

    final String opponentName;

    final List< Lane > lanes;

    LarvaIncomeDeltaLanesModel( final String playerName, final String opponentName, final List< Lane > lanes ) {
        this.playerName = playerName;
        this.opponentName = opponentName;
        this.lanes = Collections.unmodifiableList( new ArrayList<>( lanes ) );
    }
}
