package io.github.minetonight.larvasecondslostextmod.difference;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * One supply or army value difference lane of a player (Epic 28): sample windows, each the player's and the opponent's sample at its
 * start, merged into segments of one shade. Immutable.
 */
public final class DifferenceLane {

    /** One sample window {@code [startLoop, endLoop)} with both players' samples at its start. */
    public static final class Window {

        private final DifferenceKind kind;

        private final int endLoop;

        private final GameStateSample own;

        private final GameStateSample opponent;

        public Window( final DifferenceKind kind, final int endLoop, final GameStateSample own, final GameStateSample opponent ) {
            this.kind = kind;
            this.endLoop = endLoop;
            this.own = own;
            this.opponent = opponent;
        }

        public int getStartLoop() {
            return own.getLoop();
        }

        /** @return the end loop, exclusive */
        public int getEndLoop() {
            return endLoop;
        }

        public GameStateSample getOwn() {
            return own;
        }

        public GameStateSample getOpponent() {
            return opponent;
        }

        /** @return the player's value minus the opponent's (supply in fixed point) */
        public int getGap() {
            return kind.value( own ) - kind.value( opponent );
        }

        public DifferenceLevel getLevel() {
            return kind.level( getGap() );
        }
    }

    /** A run of windows of one shade, in loop order, without gaps between them. */
    public static final class Segment {

        private final DifferenceLevel level;

        private final List< Window > windows;

        public Segment( final DifferenceLevel level, final List< Window > windows ) {
            this.level = level;
            this.windows = Collections.unmodifiableList( new ArrayList<>( windows ) );
        }

        public DifferenceLevel getLevel() {
            return level;
        }

        public List< Window > getWindows() {
            return windows;
        }

        public int getStartLoop() {
            return windows.get( 0 ).getStartLoop();
        }

        /** @return the end loop, exclusive */
        public int getEndLoop() {
            return windows.get( windows.size() - 1 ).getEndLoop();
        }
    }

    private final DifferenceKind kind;

    private final List< Segment > segments;

    public DifferenceLane( final DifferenceKind kind, final List< Segment > segments ) {
        this.kind = kind;
        this.segments = Collections.unmodifiableList( new ArrayList<>( segments ) );
    }

    public DifferenceKind getKind() {
        return kind;
    }

    /** @return the segments in loop order */
    public List< Segment > getSegments() {
        return segments;
    }
}
