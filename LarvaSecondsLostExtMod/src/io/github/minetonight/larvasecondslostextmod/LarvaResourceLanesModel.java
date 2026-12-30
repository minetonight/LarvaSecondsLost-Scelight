package io.github.minetonight.larvasecondslostextmod;

import io.github.minetonight.larvasecondslostextmod.resources.ResourceBankLevel;
import io.github.minetonight.larvasecondslostextmod.resources.ResourceKind;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The resource lanes of a player block (Epic 24, 3.6): the heat maps of the unspent resources, minerals and gas, each with its label
 * parts (title, spending quotient, ranking); in a 1v1 also the income delta lanes under them (Epic 28). Times are display milliseconds,
 * as the other rails. Immutable.
 */
final class LarvaResourceLanesModel {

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

    /** One colored run of a lane, with a hover per sample window (as the difference lanes). */
    static final class Segment {

        final long startMs;

        final long endMs;

        final ResourceBankLevel level;

        final List< Hover > hovers;

        Segment( final long startMs, final long endMs, final ResourceBankLevel level, final List< Hover > hovers ) {
            this.startMs = startMs;
            this.endMs = endMs;
            this.level = level;
            this.hovers = Collections.unmodifiableList( new ArrayList<>( hovers ) );
        }

        /** A segment with one hover over its whole length. */
        Segment( final long startMs, final long endMs, final ResourceBankLevel level, final String tooltip ) {
            this( startMs, endMs, level, Collections.singletonList( new Hover( startMs, endMs, tooltip ) ) );
        }
    }

    /** One lane: {@code Resources available (85 SQ) like Diamond} and its segments. */
    static final class Lane {

        final ResourceKind kind;

        /** {@code Resources available}, {@code Minerals available}, {@code Gas available} */
        final String title;

        /** the kind's spending quotient, or null */
        final Integer sq;

        /** the SQ's league ranking; {@link LarvaRanking#NOT_AVAILABLE} without one */
        final LarvaRanking ranking;

        final List< Segment > segments;

        Lane( final ResourceKind kind, final String title, final Integer sq, final LarvaRanking ranking, final List< Segment > segments ) {
            this.kind = kind;
            this.title = title;
            this.sq = sq;
            this.ranking = ranking == null ? LarvaRanking.NOT_AVAILABLE : ranking;
            this.segments = Collections.unmodifiableList( new ArrayList<>( segments ) );
        }

        /** @return {@code (85 SQ)}, or null without an SQ */
        String sqText() {
            return sq == null ? null : "(" + sq + " SQ)";
        }

        /** @return true when the ranking has a value worth showing (not {@code n/a}) */
        boolean isRanked() {
            return !LarvaStatFormat.NOT_AVAILABLE.equals( ranking.getText() );
        }

        /** @return the whole label as plain text, for the dumps: {@code Resources available (85 SQ) like Diamond} */
        String labelText() {
            final StringBuilder text = new StringBuilder( title );
            if ( sq != null )
                text.append( ' ' ).append( sqText() );
            if ( isRanked() )
                text.append( ' ' ).append( ranking.getText() );
            return text.toString();
        }
    }

    final String playerName;

    final List< Lane > lanes;

    /** the income delta lanes under the bank lanes in a 1v1 (Epic 28), or null */
    final LarvaIncomeDeltaLanesModel incomeDelta;

    LarvaResourceLanesModel( final String playerName, final List< Lane > lanes ) {
        this( playerName, lanes, null );
    }

    /** @param incomeDelta the income delta lanes under the bank lanes (Epic 28), or null (not a 1v1) */
    LarvaResourceLanesModel( final String playerName, final List< Lane > lanes, final LarvaIncomeDeltaLanesModel incomeDelta ) {
        this.playerName = playerName;
        this.lanes = Collections.unmodifiableList( new ArrayList<>( lanes ) );
        this.incomeDelta = incomeDelta;
    }

    /** @return a copy with the income delta lanes (Epic 28) */
    LarvaResourceLanesModel withIncomeDelta( final LarvaIncomeDeltaLanesModel delta ) {
        return new LarvaResourceLanesModel( playerName, lanes, delta );
    }
}
