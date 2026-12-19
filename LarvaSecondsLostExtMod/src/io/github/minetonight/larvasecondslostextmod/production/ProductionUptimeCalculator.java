package io.github.minetonight.larvasecondslostextmod.production;

import io.github.minetonight.larvasecondslostextmod.LarvaGameClock;
import java.util.Collection;
import java.util.List;

/** Sums the slot timelines and the group bars over a window of loops (epic 23, 3.2): worker, army and reactor uptime, group all-idle. */
public final class ProductionUptimeCalculator {

    /** The army production gap counts each idle stretch up to 30 s (2026-12-19): beyond that a building is forgotten, which army uptime shows. */
    public static final int ARMY_GAP_CAP_LOOPS = LarvaGameClock.secondsToLoops( 30 );

    private ProductionUptimeCalculator() {
    }

    /**
     * @param timelines every slot timeline of the player (main and reactor slots)
     * @param groups the group bars
     * @param from the window start
     * @param to the window end (exclusive)
     * @return the uptimes over the window
     */
    public static PhaseUptime window( final List< StructureTimeline > timelines, final Collection< GroupTimeline > groups, final int from,
            final int to ) {
        long workerBusy = 0;
        long workerAvailable = 0;
        long armyBusy = 0;
        long armyAvailable = 0;
        long armyGaps = 0;
        long armyGapLoops = 0;
        long reactorBusy = 0;
        long reactorAvailable = 0;
        for ( final StructureTimeline timeline : timelines ) {
            final long busy = timeline.busyLoopsIn( from, to );
            final long available = timeline.availableLoopsIn( from, to );
            if ( timeline.getGroup().isTownhalls() ) {
                workerBusy += busy;
                workerAvailable += available;
                continue;
            }
            armyBusy += busy;
            armyAvailable += available;
            final long[] gaps = timeline.idleGapsIn( from, to, ARMY_GAP_CAP_LOOPS );
            armyGaps += gaps[ 0 ];
            armyGapLoops += gaps[ 1 ];
            if ( timeline.getSlot() == ProductionInterval.REACTOR_SLOT ) {
                reactorBusy += busy;
                reactorAvailable += available;
            }
        }
        long allIdle = 0;
        long groupAvailable = 0;
        for ( final GroupTimeline group : groups )
            if ( !group.getGroup().isTownhalls() ) {
                allIdle += group.allIdleLoopsIn( from, to );
                groupAvailable += group.availableLoopsIn( from, to );
            }
        return new PhaseUptime( from, to, workerBusy, workerAvailable, armyBusy, armyAvailable, reactorBusy, reactorAvailable, allIdle,
                groupAvailable, armyGaps, armyGapLoops );
    }
}
