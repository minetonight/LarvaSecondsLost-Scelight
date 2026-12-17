package io.github.minetonight.larvasecondslostextmod.production;

/** One unit in production on one slot of a structure: {@code [start, end)}, the end being the unit's birth (epic 23, 3.2). */
public final class ProductionInterval {

    /** The structure's own slot. */
    public static final int MAIN_SLOT = 0;

    /** The second slot of a structure with a finished reactor. */
    public static final int REACTOR_SLOT = 1;

    private final String unitType;

    private final int structureTag;

    private final int slot;

    private final int start;

    private final int end;

    private final int chronoLoops;

    private final boolean conflict;

    public ProductionInterval( final String unitType, final int structureTag, final int slot, final int start, final int end, final int chronoLoops,
            final boolean conflict ) {
        this.unitType = unitType;
        this.structureTag = structureTag;
        this.slot = slot;
        this.start = start;
        this.end = end;
        this.chronoLoops = chronoLoops;
        this.conflict = conflict;
    }

    /** @return a copy on another slot */
    ProductionInterval onSlot( final int newSlot, final int newStart, final boolean isConflict ) {
        return new ProductionInterval( unitType, structureTag, newSlot, newStart, end, chronoLoops, isConflict );
    }

    public String getUnitType() {
        return unitType;
    }

    public int getStructureTag() {
        return structureTag;
    }

    /** @return {@link #MAIN_SLOT} or {@link #REACTOR_SLOT} */
    public int getSlot() {
        return slot;
    }

    public int getStart() {
        return start;
    }

    /** @return the loop of the birth */
    public int getEnd() {
        return end;
    }

    public int getLoops() {
        return end - start;
    }

    /** @return loops of the interval under chrono boost */
    public int getChronoLoops() {
        return chronoLoops;
    }

    /** @return true when the structure had no free slot for it: kept and counted (3.2) */
    public boolean isConflict() {
        return conflict;
    }

    @Override
    public String toString() {
        return unitType + "@" + structureTag + "/" + slot + "[" + start + "," + end + ")" + ( conflict ? "!" : "" );
    }
}
