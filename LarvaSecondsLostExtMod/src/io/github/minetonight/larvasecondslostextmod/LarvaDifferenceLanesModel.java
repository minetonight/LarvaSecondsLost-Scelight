package io.github.minetonight.larvasecondslostextmod;

import io.github.minetonight.larvasecondslostextmod.difference.DifferenceKind;
import io.github.minetonight.larvasecondslostextmod.difference.DifferenceLevel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The supply and army value difference lanes of a player in a 1v1 (Epic 28): each the player's value against the opponent's over the
 * game, painted under the Supply Management rail. Times are display milliseconds, as the other rails. Immutable.
 */
final class LarvaDifferenceLanesModel {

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

        final DifferenceLevel level;

        final List< Hover > hovers;

        Segment( final long startMs, final long endMs, final DifferenceLevel level, final List< Hover > hovers ) {
            this.startMs = startMs;
            this.endMs = endMs;
            this.level = level;
            this.hovers = Collections.unmodifiableList( new ArrayList<>( hovers ) );
        }
    }

    /** One lane: {@code Supply difference} and its segments. */
    static final class Lane {

        final DifferenceKind kind;

        /** {@code Supply difference}, {@code Army value difference} */
        final String title;

        final List< Segment > segments;

        Lane( final DifferenceKind kind, final String title, final List< Segment > segments ) {
            this.kind = kind;
            this.title = title;
            this.segments = Collections.unmodifiableList( new ArrayList<>( segments ) );
        }
    }

    final String playerName;

    final String opponentName;

    final List< Lane > lanes;

    LarvaDifferenceLanesModel( final String playerName, final String opponentName, final List< Lane > lanes ) {
        this.playerName = playerName;
        this.opponentName = opponentName;
        this.lanes = Collections.unmodifiableList( new ArrayList<>( lanes ) );
    }
}
