package io.github.minetonight.larvasecondslostextmod.production;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * One production group's bar (epic 23, 3.2 and OQ-13): on while any slot of the group is busy (the hand-off between buildings);
 * all-idle while at least one building is available and none is busy.
 */
public final class GroupTimeline {

    private final ProductionGroup group;

    private final List< int[] > busy;

    private final List< int[] > available;

    private final List< int[] > allIdle;

    private GroupTimeline( final ProductionGroup group, final List< int[] > busy, final List< int[] > available ) {
        this.group = group;
        this.busy = busy;
        this.available = available;
        this.allIdle = LoopIntervals.minus( available, busy );
    }

    /**
     * @param group the group
     * @param timelines the timelines of the group's slots (main and reactor)
     * @return the group's bar
     */
    static GroupTimeline of( final ProductionGroup group, final List< StructureTimeline > timelines ) {
        final List< int[] > busy = new ArrayList<>();
        final List< int[] > available = new ArrayList<>();
        for ( final StructureTimeline timeline : timelines ) {
            busy.addAll( timeline.intervalsOf( true ) );
            available.addAll( timeline.intervalsOf( false ) );
        }
        return new GroupTimeline( group, LoopIntervals.merge( busy ), LoopIntervals.merge( available ) );
    }

    public ProductionGroup getGroup() {
        return group;
    }

    /** @return the bar: loops where at least one slot of the group is busy, merged */
    public List< int[] > getBusySpans() {
        return Collections.unmodifiableList( busy );
    }

    /** @return the all-idle stretches: available with no slot busy, merged */
    public List< int[] > getAllIdleSpans() {
        return Collections.unmodifiableList( allIdle );
    }

    /** @return the loops inside {@code [from, to)} where at least one building of the group is available */
    public long availableLoopsIn( final int from, final int to ) {
        return LoopIntervals.loopsIn( available, from, to );
    }

    /** @return the all-idle loops inside {@code [from, to)} */
    public long allIdleLoopsIn( final int from, final int to ) {
        return LoopIntervals.loopsIn( allIdle, from, to );
    }

    /** @return the loops inside {@code [from, to)} where the bar is on */
    public long busyLoopsIn( final int from, final int to ) {
        return LoopIntervals.loopsIn( busy, from, to );
    }
}
