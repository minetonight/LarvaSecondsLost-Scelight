package io.github.minetonight.larvasecondslostextmod.difference;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * One difference lane of a player (Epic 28, Epic 36): sample windows, each the player's and the opponent's samples at its start and end,
 * merged into segments of one shade ({@link DifferenceKind#step(long)}). Immutable.
 */
public final class DifferenceLane {

    /** One sample window {@code [startLoop, endLoop)} with both players' samples at its start and its end. */
    public static final class Window {

        private final DifferenceKind kind;

        private final GameStateSample own;

        private final GameStateSample opponent;

        private final GameStateSample ownEnd;

        private final GameStateSample opponentEnd;

        /**
         * @param own the player's sample that opens the window
         * @param opponent the opponent's latest sample at that loop
         * @param ownEnd the player's next sample, which ends the window
         * @param opponentEnd the opponent's latest sample at the window's end
         */
        public Window( final DifferenceKind kind, final GameStateSample own, final GameStateSample opponent, final GameStateSample ownEnd,
                final GameStateSample opponentEnd ) {
            this.kind = kind;
            this.own = own;
            this.opponent = opponent;
            this.ownEnd = ownEnd;
            this.opponentEnd = opponentEnd;
        }

        public int getStartLoop() {
            return own.getLoop();
        }

        /** @return the end loop, exclusive */
        public int getEndLoop() {
            return ownEnd.getLoop();
        }

        public GameStateSample getOwn() {
            return own;
        }

        public GameStateSample getOpponent() {
            return opponent;
        }

        /** @return the player's sample at the window's end */
        public GameStateSample getOwnEnd() {
            return ownEnd;
        }

        /** @return the opponent's latest sample at the window's end */
        public GameStateSample getOpponentEnd() {
            return opponentEnd;
        }

        /** @return the player's value minus the opponent's (supply in fixed point) */
        public int getGap() {
            return kind.value( own ) - kind.value( opponent );
        }

        /** @return the window's shade, see {@link DifferenceKind#step(long)} */
        public int getStep() {
            return kind.step( getGap() );
        }
    }

    /** A run of windows of one shade, in loop order, without gaps between them. */
    public static final class Segment {

        private final int step;

        private final List< Window > windows;

        public Segment( final int step, final List< Window > windows ) {
            this.step = step;
            this.windows = Collections.unmodifiableList( new ArrayList<>( windows ) );
        }

        /** @return the shade of the segment's windows, see {@link DifferenceKind#step(long)} */
        public int getStep() {
            return step;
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
