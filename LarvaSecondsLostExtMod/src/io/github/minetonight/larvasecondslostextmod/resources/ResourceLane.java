package io.github.minetonight.larvasecondslostextmod.resources;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * One heat-map lane of a player (Epic 24, 3.6): the segments of one resource kind, each a run of sample windows of one bank level.
 * Immutable.
 */
public final class ResourceLane {

    /** One sample window {@code [startLoop, endLoop)}: the bank of its sample holds until the next sample. */
    public static final class Window {

        private final ResourceSample sample;

        private final int endLoop;

        public Window( final ResourceSample sample, final int endLoop ) {
            this.sample = sample;
            this.endLoop = endLoop;
        }

        public int getStartLoop() {
            return sample.getLoop();
        }

        /** @return the end loop, exclusive */
        public int getEndLoop() {
            return endLoop;
        }

        /** @return the sample at the window's start: its minerals and gas */
        public ResourceSample getSample() {
            return sample;
        }

    }

    /** A run of windows of one level, in loop order, without gaps between them. */
    public static final class Segment {

        private final ResourceBankLevel level;

        private final int highest;

        private final List< Window > windows;

        public Segment( final ResourceBankLevel level, final int highest, final List< Window > windows ) {
            this.level = level;
            this.highest = highest;
            this.windows = Collections.unmodifiableList( new ArrayList<>( windows ) );
        }

        public int getStartLoop() {
            return windows.get( 0 ).getStartLoop();
        }

        /** @return the end loop, exclusive */
        public int getEndLoop() {
            return windows.get( windows.size() - 1 ).getEndLoop();
        }

        public ResourceBankLevel getLevel() {
            return level;
        }

        /** @return the highest bank of the segment's samples */
        public int getHighest() {
            return highest;
        }

        /** @return the sample windows, one hover each (as the difference lanes) */
        public List< Window > getWindows() {
            return windows;
        }

    }

    private final ResourceKind kind;

    private final List< Segment > segments;

    public ResourceLane( final ResourceKind kind, final List< Segment > segments ) {
        this.kind = kind;
        this.segments = Collections.unmodifiableList( new ArrayList<>( segments ) );
    }

    public ResourceKind getKind() {
        return kind;
    }

    /** @return the segments in loop order, without gaps between them */
    public List< Segment > getSegments() {
        return segments;
    }
}
