package io.github.minetonight.larvasecondslostextmod.resources;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * One income delta lane of a player (Epic 28): the windows of one resource kind, each the player's and the opponent's collection rate
 * over one sample window, merged into segments of one shade. Immutable.
 */
public final class IncomeDeltaLane {

    /** One sample window {@code [startLoop, endLoop)}: both players' rates and workers at its start. */
    public static final class Window {

        private final int startLoop;

        private final int endLoop;

        private final int ownRate;

        private final int opponentRate;

        private final Integer ownWorkers;

        private final Integer opponentWorkers;

        public Window( final int startLoop, final int endLoop, final int ownRate, final int opponentRate, final Integer ownWorkers,
                final Integer opponentWorkers ) {
            this.startLoop = startLoop;
            this.endLoop = endLoop;
            this.ownRate = ownRate;
            this.opponentRate = opponentRate;
            this.ownWorkers = ownWorkers;
            this.opponentWorkers = opponentWorkers;
        }

        public int getStartLoop() {
            return startLoop;
        }

        /** @return the end loop, exclusive */
        public int getEndLoop() {
            return endLoop;
        }

        /** @return the player's collection rate per game minute */
        public int getOwnRate() {
            return ownRate;
        }

        /** @return the opponent's collection rate per game minute */
        public int getOpponentRate() {
            return opponentRate;
        }

        /** @return the player's active workers, or null when unknown */
        public Integer getOwnWorkers() {
            return ownWorkers;
        }

        /** @return the opponent's active workers, or null when unknown */
        public Integer getOpponentWorkers() {
            return opponentWorkers;
        }

        /** @return the player's rate minus the opponent's */
        public int getDelta() {
            return ownRate - opponentRate;
        }

        public IncomeDeltaLevel getLevel() {
            return IncomeDeltaLevel.of( ownRate, opponentRate );
        }
    }

    /** A run of windows of one shade, in loop order, without gaps between them. */
    public static final class Segment {

        private final IncomeDeltaLevel level;

        private final List< Window > windows;

        public Segment( final IncomeDeltaLevel level, final List< Window > windows ) {
            this.level = level;
            this.windows = Collections.unmodifiableList( new ArrayList<>( windows ) );
        }

        public IncomeDeltaLevel getLevel() {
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

    private final ResourceKind kind;

    private final List< Segment > segments;

    public IncomeDeltaLane( final ResourceKind kind, final List< Segment > segments ) {
        this.kind = kind;
        this.segments = Collections.unmodifiableList( new ArrayList<>( segments ) );
    }

    public ResourceKind getKind() {
        return kind;
    }

    /** @return the segments in loop order */
    public List< Segment > getSegments() {
        return segments;
    }
}
