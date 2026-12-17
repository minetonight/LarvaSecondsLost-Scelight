package io.github.minetonight.larvasecondslostextmod.rhythm;

/** A {@code Larva → Egg} of a player: the larva was spent (Epic 22). Every egg counts, overlords included (epic 0.1). */
public final class EggStart {

    private final int loop;

    private final int tag;

    public EggStart( final int loop, final int tag ) {
        this.loop = loop;
        this.tag = tag;
    }

    public int getLoop() {
        return loop;
    }

    /** @return the larva tag, which is also the egg tag */
    public int getTag() {
        return tag;
    }
}
