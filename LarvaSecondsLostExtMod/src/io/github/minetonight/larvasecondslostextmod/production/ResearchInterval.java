package io.github.minetonight.larvasecondslostextmod.production;

/** One research on a Protoss research structure: {@code [start, end)}, the end at its {@code Upgrade} event (epic 23, 3.11 P2). */
public final class ResearchInterval {

    private final String upgrade;

    private final int structureTag;

    private final int start;

    private final int end;

    private final boolean conflict;

    public ResearchInterval( final String upgrade, final int structureTag, final int start, final int end, final boolean conflict ) {
        this.upgrade = upgrade;
        this.structureTag = structureTag;
        this.start = start;
        this.end = end;
        this.conflict = conflict;
    }

    public String getUpgrade() {
        return upgrade;
    }

    public int getStructureTag() {
        return structureTag;
    }

    public int getStart() {
        return start;
    }

    public int getEnd() {
        return end;
    }

    /** @return true when it overlaps another research on the same structure (every candidate was busy) */
    public boolean isConflict() {
        return conflict;
    }

    @Override
    public String toString() {
        return upgrade + "@" + structureTag + "[" + start + "," + end + ")" + ( conflict ? " conflict" : "" );
    }
}
