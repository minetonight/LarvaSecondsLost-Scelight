package io.github.minetonight.larvasecondslostextmod.rhythm;

import io.github.minetonight.larvasecondslostextmod.LarvaGamePhase;

/** The gap from the start of one spending round to the start of the next (Epic 22, epic 3.1). Loops only. */
public final class SpendingGap {

    /** Why a gap was kept or left out. */
    public enum Reason {
        /** Unusable time at most half of the gap: it counts. */
        KEPT,
        /** Left out: mostly no larva on any hatchery. */
        NO_LARVA,
        /** Left out: mostly supply blocked, maxed or the opening block. */
        SUPPLY
    }

    private final int roundIndex;

    private final int startLoop;

    private final int lengthLoops;

    private final int noLarvaLoops;

    private final int supplyLoops;

    private final int unusableLoops;

    private final Reason reason;

    private final LarvaGamePhase phase;

    public SpendingGap( final int roundIndex, final int startLoop, final int lengthLoops, final int noLarvaLoops, final int supplyLoops,
            final int unusableLoops, final Reason reason, final LarvaGamePhase phase ) {
        this.roundIndex = roundIndex;
        this.startLoop = startLoop;
        this.lengthLoops = lengthLoops;
        this.noLarvaLoops = noLarvaLoops;
        this.supplyLoops = supplyLoops;
        this.unusableLoops = unusableLoops;
        this.reason = reason;
        this.phase = phase;
    }

    /** @return the index of the round that opens the gap */
    public int getRoundIndex() {
        return roundIndex;
    }

    public int getStartLoop() {
        return startLoop;
    }

    public int getLengthLoops() {
        return lengthLoops;
    }

    public int getNoLarvaLoops() {
        return noLarvaLoops;
    }

    public int getSupplyLoops() {
        return supplyLoops;
    }

    /** @return loops with no larva or in a supply zone, counted once */
    public int getUnusableLoops() {
        return unusableLoops;
    }

    /** @return the gap minus its unusable time (dump only: the OQ-1 alternative) */
    public int getSubtractedLoops() {
        return lengthLoops - unusableLoops;
    }

    public Reason getReason() {
        return reason;
    }

    public boolean isKept() {
        return reason == Reason.KEPT;
    }

    /** @return the phase of the gap's first round, or null */
    public LarvaGamePhase getPhase() {
        return phase;
    }
}
