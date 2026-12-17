package io.github.minetonight.larvasecondslostextmod.resources;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * One heat-map lane of a player (Epic 24, 3.6): the segments of one resource kind, each a run of sample windows of one bank level.
 * Immutable.
 */
public final class ResourceLane {

    /** A run of windows of one level: {@code [startLoop, endLoop)}, with the highest bank of its samples. */
    public static final class Segment {

        private final int startLoop;

        private final int endLoop;

        private final ResourceBankLevel level;

        private final int highest;

        public Segment( final int startLoop, final int endLoop, final ResourceBankLevel level, final int highest ) {
            this.startLoop = startLoop;
            this.endLoop = endLoop;
            this.level = level;
            this.highest = highest;
        }

        public int getStartLoop() {
            return startLoop;
        }

        /** @return the end loop, exclusive */
        public int getEndLoop() {
            return endLoop;
        }

        public ResourceBankLevel getLevel() {
            return level;
        }

        /** @return the highest bank of the segment's samples */
        public int getHighest() {
            return highest;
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
