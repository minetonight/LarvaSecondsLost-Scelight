package io.github.minetonight.larvasecondslostextmod.production;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.TreeSet;

/**
 * The states of one slot of one production structure over its life (epic 23, 3.2): the main slot, or the reactor slot while a finished
 * reactor is attached. Precedence: flying, producing, busy-other, not available (maxed), idle. A supply block is idle (OQ-6).
 */
public final class StructureTimeline {

    /** The state of a slot at a loop. */
    public enum State {
        /** Inside a production interval or a warp gate cooldown. */
        PRODUCING,
        /** Morphing, transforming or building an add-on: busy (OQ-4). */
        BUSY_OTHER,
        /** Available and not busy; a supply block included. */
        IDLE,
        /** Lifted off: not available (OQ-3). */
        FLYING,
        /** Maxed out: nothing can be built (OQ-6). */
        NOT_AVAILABLE;

        /** @return true while producing or busy-other */
        public boolean isBusy() {
            return this == PRODUCING || this == BUSY_OTHER;
        }

        /** @return true while the slot counts in the uptime's denominator */
        public boolean isAvailable() {
            return isBusy() || this == IDLE;
        }
    }

    /** One stretch of one state. */
    public static final class Span {

        private final State state;

        private final int start;

        private final int end;

        Span( final State state, final int start, final int end ) {
            this.state = state;
            this.start = start;
            this.end = end;
        }

        public State getState() {
            return state;
        }

        public int getStart() {
            return start;
        }

        /** @return the end loop (exclusive) */
        public int getEnd() {
            return end;
        }

        @Override
        public String toString() {
            return state + "[" + start + ',' + end + ')';
        }
    }

    private final int structureTag;

    private final ProductionGroup group;

    private final int slot;

    private final List< Span > spans;

    private StructureTimeline( final int structureTag, final ProductionGroup group, final int slot, final List< Span > spans ) {
        this.structureTag = structureTag;
        this.group = group;
        this.slot = slot;
        this.spans = Collections.unmodifiableList( spans );
    }

    /**
     * @param structureTag the structure
     * @param group its production group
     * @param slot {@link ProductionInterval#MAIN_SLOT} or {@link ProductionInterval#REACTOR_SLOT}
     * @param windows when the slot exists: the life for the main slot, the attachments of finished reactors for the reactor slot
     * @param producing production intervals and warp gate cooldowns on the slot
     * @param busyOther morph, transform and add-on spans
     * @param flying flying spans
     * @param maxed the player's maxed intervals
     * @return the timeline
     */
    static StructureTimeline build( final int structureTag, final ProductionGroup group, final int slot, final List< int[] > windows,
            final List< int[] > producing, final List< int[] > busyOther, final List< int[] > flying, final List< int[] > maxed ) {
        final List< int[] > window = LoopIntervals.merge( windows );
        final List< int[] > fly = LoopIntervals.merge( flying );
        final List< int[] > prod = LoopIntervals.merge( producing );
        final List< int[] > other = LoopIntervals.merge( busyOther );
        final List< int[] > max = LoopIntervals.merge( maxed );
        final TreeSet< Integer > points = new TreeSet<>();
        for ( final List< int[] > list : Arrays.asList( window, fly, prod, other, max ) )
            for ( final int[] interval : list ) {
                points.add( Integer.valueOf( interval[ 0 ] ) );
                points.add( Integer.valueOf( interval[ 1 ] ) );
            }
        final List< Span > spans = new ArrayList<>();
        Integer previous = null;
        for ( final Integer point : points ) {
            if ( previous != null && LoopIntervals.contains( window, previous.intValue() ) )
                add( spans, stateAt( previous.intValue(), fly, prod, other, max ), previous.intValue(), point.intValue() );
            previous = point;
        }
        return new StructureTimeline( structureTag, group, slot, spans );
    }

    private static State stateAt( final int loop, final List< int[] > fly, final List< int[] > prod, final List< int[] > other,
            final List< int[] > max ) {
        if ( LoopIntervals.contains( fly, loop ) )
            return State.FLYING;
        if ( LoopIntervals.contains( prod, loop ) )
            return State.PRODUCING;
        if ( LoopIntervals.contains( other, loop ) )
            return State.BUSY_OTHER;
        if ( LoopIntervals.contains( max, loop ) )
            return State.NOT_AVAILABLE;
        return State.IDLE;
    }

    private static void add( final List< Span > spans, final State state, final int start, final int end ) {
        final Span last = spans.isEmpty() ? null : spans.get( spans.size() - 1 );
        if ( last != null && last.state == state && last.end == start )
            spans.set( spans.size() - 1, new Span( state, last.start, end ) );
        else
            spans.add( new Span( state, start, end ) );
    }

    public int getStructureTag() {
        return structureTag;
    }

    public ProductionGroup getGroup() {
        return group;
    }

    /** @return {@link ProductionInterval#MAIN_SLOT} or {@link ProductionInterval#REACTOR_SLOT} */
    public int getSlot() {
        return slot;
    }

    /** @return the states in loop order; gaps where the slot does not exist */
    public List< Span > getSpans() {
        return spans;
    }

    /** @return the state at a loop, or null where the slot does not exist */
    public State stateAt( final int loop ) {
        for ( final Span span : spans )
            if ( span.start <= loop && loop < span.end )
                return span.state;
        return null;
    }

    /** @return the loops of a state inside {@code [from, to)} */
    public long loopsIn( final State state, final int from, final int to ) {
        long loops = 0;
        for ( final Span span : spans )
            if ( span.state == state )
                loops += Math.max( 0, Math.min( to, span.end ) - Math.max( from, span.start ) );
        return loops;
    }

    /** @return the busy loops (producing or busy-other) inside {@code [from, to)} */
    public long busyLoopsIn( final int from, final int to ) {
        return loopsIn( State.PRODUCING, from, to ) + loopsIn( State.BUSY_OTHER, from, to );
    }

    /** @return the available loops (busy or idle) inside {@code [from, to)} */
    public long availableLoopsIn( final int from, final int to ) {
        return busyLoopsIn( from, to ) + loopsIn( State.IDLE, from, to );
    }

    /**
     * The army production gap's stretches (2026-12-19): each run of idle loops, clipped to {@code [from, to)}, is one gap; a span of another
     * state or a loop where the slot does not exist (a reactor detached) ends it. Each gap counts at most {@code capLoops}, so one forgotten
     * building does not outweigh the rhythm of the others.
     *
     * @return {gaps, capped idle loops} inside {@code [from, to)}
     */
    public long[] idleGapsIn( final int from, final int to, final int capLoops ) {
        long gaps = 0;
        long loops = 0;
        int start = -1;
        int end = -1;
        for ( final Span span : spans ) {
            if ( span.state == State.IDLE && start >= 0 && span.start == end ) {
                end = span.end;
                continue;
            }
            if ( start >= 0 ) {
                final int length = Math.min( to, end ) - Math.max( from, start );
                if ( length > 0 ) {
                    gaps++;
                    loops += Math.min( length, capLoops );
                }
                start = -1;
            }
            if ( span.state == State.IDLE ) {
                start = span.start;
                end = span.end;
            }
        }
        if ( start >= 0 ) {
            final int length = Math.min( to, end ) - Math.max( from, start );
            if ( length > 0 ) {
                gaps++;
                loops += Math.min( length, capLoops );
            }
        }
        return new long[] { gaps, loops };
    }

    /**
     * The idle stretches, uncapped (Epic 29's gap histograms; the worker pauses): a run of idle spans that touch is one stretch.
     *
     * @return {start, end} of each stretch, in order
     */
    public List< int[] > idleStretches() {
        final List< int[] > stretches = new ArrayList<>();
        int[] current = null;
        for ( final Span span : spans ) {
            if ( span.state != State.IDLE ) {
                current = null;
                continue;
            }
            if ( current != null && current[ 1 ] == span.start )
                current[ 1 ] = span.end;
            else {
                current = new int[] { span.start, span.end };
                stretches.add( current );
            }
        }
        return stretches;
    }

    /** @return the spans of the given states as merged intervals */
    List< int[] > intervalsOf( final boolean busy ) {
        final List< int[] > intervals = new ArrayList<>();
        for ( final Span span : spans )
            if ( busy ? span.state.isBusy() : span.state.isAvailable() )
                intervals.add( new int[] { span.start, span.end } );
        return LoopIntervals.merge( intervals );
    }
}
