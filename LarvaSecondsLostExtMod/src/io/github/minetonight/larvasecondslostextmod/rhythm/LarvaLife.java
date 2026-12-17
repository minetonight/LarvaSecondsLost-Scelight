package io.github.minetonight.larvasecondslostextmod.rhythm;

/** One larva of a player, from its birth to its end (Epic 22, S02). Loops only. */
public final class LarvaLife {

    /** How a larva ended. */
    public enum EndKind {
        /** It became an egg (the larva was spent). */
        EGG,
        /** It died (killed, or its hatchery died). */
        DIED,
        /** Still a larva when the replay ended. */
        ALIVE,
        /** It changed into anything but an egg (not expected; counted). */
        OTHER
    }

    private final int tag;

    private final int birthLoop;

    private final int endLoop;

    private final EndKind endKind;

    private final Integer creatorTag;

    public LarvaLife( final int tag, final int birthLoop, final int endLoop, final EndKind endKind, final Integer creatorTag ) {
        this.tag = tag;
        this.birthLoop = birthLoop;
        this.endLoop = endLoop;
        this.endKind = endKind;
        this.creatorTag = creatorTag;
    }

    public int getTag() {
        return tag;
    }

    public int getBirthLoop() {
        return birthLoop;
    }

    public int getEndLoop() {
        return endLoop;
    }

    public EndKind getEndKind() {
        return endKind;
    }

    /** @return the creator (hatchery) tag of the birth event, or null */
    public Integer getCreatorTag() {
        return creatorTag;
    }

    /** @return true if the larva became an egg */
    public boolean isSpent() {
        return endKind == EndKind.EGG;
    }

    /** @return loops from birth to egg start (only meaningful when {@link #isSpent()}) */
    public int getWaitLoops() {
        return endLoop - birthLoop;
    }
}
