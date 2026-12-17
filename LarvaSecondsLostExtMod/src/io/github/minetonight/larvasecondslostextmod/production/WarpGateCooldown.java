package io.github.minetonight.larvasecondslostextmod.production;

/**
 * One warp-in's cooldown on the warp gate the module assigned it to (epic 23, 3.4 and OQ-10): from the cast to the end of the
 * cooldown, shortened by chrono on that warp gate.
 */
public final class WarpGateCooldown {

    private final String unitType;

    private final int warpGateTag;

    private final int start;

    private final int end;

    private final int chronoLoops;

    private final boolean conflict;

    private final boolean fromSelection;

    WarpGateCooldown( final String unitType, final int warpGateTag, final int start, final int end, final int chronoLoops, final boolean conflict,
            final boolean fromSelection ) {
        this.unitType = unitType;
        this.warpGateTag = warpGateTag;
        this.start = start;
        this.end = end;
        this.chronoLoops = chronoLoops;
        this.conflict = conflict;
        this.fromSelection = fromSelection;
    }

    public String getUnitType() {
        return unitType;
    }

    /** @return the warp gate the module assigned (the replay does not say which one warped the unit in) */
    public int getWarpGateTag() {
        return warpGateTag;
    }

    /** @return the cast, or the end of the previous cooldown when it ended a few loops later (the tolerance of the slots) */
    public int getStart() {
        return start;
    }

    /** @return the end of the cooldown (exclusive) */
    public int getEnd() {
        return end;
    }

    /** @return the cooldown loops inside a chrono window on the warp gate */
    public int getChronoLoops() {
        return chronoLoops;
    }

    /** @return true when no candidate warp gate was ready: the cooldown overlaps another on the same warp gate */
    public boolean isConflict() {
        return conflict;
    }

    /** @return true when the warp gate came from the warp-in command's selection; false when it came from all warp gates (no command,
     *         or no ready warp gate in the selection) */
    public boolean isFromSelection() {
        return fromSelection;
    }

    @Override
    public String toString() {
        return unitType + '[' + start + ',' + end + ")@" + warpGateTag + ( conflict ? "!" : "" ) + ( fromSelection ? "" : "*" );
    }
}
