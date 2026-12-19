package io.github.minetonight.larvasecondslostextmod.production;

/**
 * Production uptime over one window of loops, a phase or any other (epic 23, 3.2 and 3.8). Holds the loop sums, so windows of several
 * games pool by adding them.
 */
public final class PhaseUptime {

    private final int from;

    private final int to;

    private final long workerBusy;

    private final long workerAvailable;

    private final long armyBusy;

    private final long armyAvailable;

    private final long reactorBusy;

    private final long reactorAvailable;

    private final long groupAllIdle;

    private final long groupAvailable;

    /** The army production gap (2026-12-19): idle stretches of the non-townhall slots and their loops, each capped. */
    private final long armyGaps;

    private final long armyGapLoops;

    PhaseUptime( final int from, final int to, final long workerBusy, final long workerAvailable, final long armyBusy, final long armyAvailable,
            final long reactorBusy, final long reactorAvailable, final long groupAllIdle, final long groupAvailable,
            final long armyGaps, final long armyGapLoops ) {
        this.from = from;
        this.to = to;
        this.workerBusy = workerBusy;
        this.workerAvailable = workerAvailable;
        this.armyBusy = armyBusy;
        this.armyAvailable = armyAvailable;
        this.reactorBusy = reactorBusy;
        this.reactorAvailable = reactorAvailable;
        this.groupAllIdle = groupAllIdle;
        this.groupAvailable = groupAvailable;
        this.armyGaps = armyGaps;
        this.armyGapLoops = armyGapLoops;
    }

    /** @return the window start */
    public int getFrom() {
        return from;
    }

    /** @return the window end (exclusive) */
    public int getTo() {
        return to;
    }

    /** @return worker production: busy / available slot-loops of the townhall group; null without an available townhall */
    public Double getWorkerUptime() {
        return ratio( workerBusy, workerAvailable );
    }

    /** @return army production: busy / available slot-loops of all other groups, reactor slots and warp gates included; null without one */
    public Double getArmyUptime() {
        return ratio( armyBusy, armyAvailable );
    }

    /**
     * @return the army production gap in loops: the mean idle stretch of the non-townhall slots, each capped at
     *         {@link ProductionUptimeCalculator#ARMY_GAP_CAP_LOOPS}; 0 without an idle stretch, null without an available slot
     */
    public Double getArmyGapLoops() {
        return armyAvailable <= 0 ? null : armyGaps == 0 ? Double.valueOf( 0.0d ) : Double.valueOf( (double) armyGapLoops / armyGaps );
    }

    public long getArmyGapCount() {
        return armyGaps;
    }

    public long getArmyGapSumLoops() {
        return armyGapLoops;
    }

    /** @return the reactor slots' busy / available loops (Terran); null without a finished reactor attached */
    public Double getReactorUptime() {
        return ratio( reactorBusy, reactorAvailable );
    }

    /** @return the groups' all-idle / available loops, townhalls not included; null without an available building */
    public Double getGroupAllIdle() {
        return ratio( groupAllIdle, groupAvailable );
    }

    public long getWorkerBusyLoops() {
        return workerBusy;
    }

    public long getWorkerAvailableLoops() {
        return workerAvailable;
    }

    public long getArmyBusyLoops() {
        return armyBusy;
    }

    public long getArmyAvailableLoops() {
        return armyAvailable;
    }

    public long getReactorBusyLoops() {
        return reactorBusy;
    }

    public long getReactorAvailableLoops() {
        return reactorAvailable;
    }

    public long getGroupAllIdleLoops() {
        return groupAllIdle;
    }

    public long getGroupAvailableLoops() {
        return groupAvailable;
    }

    private static Double ratio( final long part, final long whole ) {
        return whole <= 0 ? null : Double.valueOf( (double) part / whole );
    }
}
