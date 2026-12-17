package io.github.minetonight.larvasecondslostextmod.production;

/**
 * One research on a research structure: {@code [start, end)}, the end at its {@code Upgrade} event (epic 23, 3.11 P2), or, for a research
 * without one, from its command to the player's end (still running), to its cancel or to its structure's death (2026-12-17).
 */
public final class ResearchInterval {

    /** How a research ended (2026-12-17). */
    public enum Ending {
        /** Its {@code Upgrade} event. */
        COMPLETED,
        /** Still in research when the player's game ended. */
        RUNNING,
        /** Cancelled by the player. */
        CANCELLED,
        /** Its structure was destroyed. */
        DESTROYED
    }

    private final String upgrade;

    private final int structureTag;

    private final int start;

    private final int end;

    private final boolean conflict;

    private final Ending ending;

    public ResearchInterval( final String upgrade, final int structureTag, final int start, final int end, final boolean conflict ) {
        this( upgrade, structureTag, start, end, conflict, false );
    }

    /** @param running still researching at the end: {@code end} is the player's end, not a completion */
    public ResearchInterval( final String upgrade, final int structureTag, final int start, final int end, final boolean conflict, final boolean running ) {
        this( upgrade, structureTag, start, end, conflict, running ? Ending.RUNNING : Ending.COMPLETED );
    }

    /** @param ending how it ended: {@code end} is a completion only for {@link Ending#COMPLETED} */
    public ResearchInterval( final String upgrade, final int structureTag, final int start, final int end, final boolean conflict, final Ending ending ) {
        this.upgrade = upgrade;
        this.structureTag = structureTag;
        this.start = start;
        this.end = end;
        this.conflict = conflict;
        this.ending = ending;
    }

    public Ending getEnding() {
        return ending;
    }

    /** @return true for a research still running when the player's game ended (no {@code Upgrade} event) */
    public boolean isRunning() {
        return ending == Ending.RUNNING;
    }

    /** @return true for a research given up: cancelled, or lost with its structure; its structure was busy for it all the same */
    public boolean isGivenUp() {
        return ending == Ending.CANCELLED || ending == Ending.DESTROYED;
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
        return upgrade + "@" + structureTag + "[" + start + "," + end + ")" + ( conflict ? " conflict" : "" ) + ( ending == Ending.COMPLETED ? "" : " " + ending.name().toLowerCase() );
    }
}
