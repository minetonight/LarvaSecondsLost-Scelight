package io.github.minetonight.larvasecondslostextmod.production;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Puts a structure's production intervals on its slots (epic 23, 3.2 and 3.3): the main slot first, the reactor slot while a finished
 * reactor is attached at the interval's start. An interval with no free slot is a conflict: it stays on the slot that frees first,
 * overlapping, and is counted.
 */
public final class SlotAssigner {

    /**
     * Back-to-back births of some units come 3 loops closer than the table's spacing (hellions, widow mines, medivacs, F-14): an overlap
     * this short is cut from the later interval's start instead of making a conflict.
     */
    static final int TOLERANCE_LOOPS = 4;

    private static final Comparator< ProductionInterval > BY_START = new Comparator< ProductionInterval >() {
        @Override
        public int compare( final ProductionInterval a, final ProductionInterval b ) {
            return a.getStart() != b.getStart() ? Integer.compare( a.getStart(), b.getStart() ) : Integer.compare( a.getEnd(), b.getEnd() );
        }
    };

    private SlotAssigner() {
    }

    /**
     * @param intervals one structure's intervals (on the main slot)
     * @param attachments the structure's add-on attachments
     * @return the intervals with their slots, by start
     */
    public static List< ProductionInterval > assign( final List< ProductionInterval > intervals, final List< AddonAttachment > attachments ) {
        final List< ProductionInterval > sorted = new ArrayList<>( intervals );
        Collections.sort( sorted, BY_START );
        final List< ProductionInterval > result = new ArrayList<>();
        int mainFree = Integer.MIN_VALUE;
        int reactorFree = Integer.MIN_VALUE;
        for ( final ProductionInterval interval : sorted ) {
            final int start = interval.getStart();
            final boolean reactor = hasReactorAt( attachments, start );
            if ( mainFree <= start + TOLERANCE_LOOPS ) {
                result.add( interval.onSlot( ProductionInterval.MAIN_SLOT, Math.max( start, Math.min( mainFree, interval.getEnd() ) ), false ) );
                mainFree = interval.getEnd();
            } else if ( reactor && reactorFree <= start + TOLERANCE_LOOPS ) {
                result.add( interval.onSlot( ProductionInterval.REACTOR_SLOT, Math.max( start, Math.min( reactorFree, interval.getEnd() ) ), false ) );
                reactorFree = interval.getEnd();
            } else if ( reactor && reactorFree < mainFree ) {
                result.add( interval.onSlot( ProductionInterval.REACTOR_SLOT, start, true ) );
                reactorFree = Math.max( reactorFree, interval.getEnd() );
            } else {
                result.add( interval.onSlot( ProductionInterval.MAIN_SLOT, start, true ) );
                mainFree = Math.max( mainFree, interval.getEnd() );
            }
        }
        return result;
    }

    /** @return true when a finished reactor is attached at the loop */
    static boolean hasReactorAt( final List< AddonAttachment > attachments, final int loop ) {
        for ( final AddonAttachment attachment : attachments )
            if ( attachment.isReactor() && attachment.getReadyLoop() <= loop && loop < attachment.getEnd() )
                return true;
        return false;
    }
}
