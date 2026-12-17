package io.github.minetonight.larvasecondslostextmod.supply;

/** One PlayerStats sample: supply used and made, in tracker fixed point ({@link SupplyUnits#ONE} per supply). */
public final class SupplySample {

    private final int loop;

    private final int used;

    private final int made;

    public SupplySample( final int loop, final int used, final int made ) {
        this.loop = loop;
        this.used = used;
        this.made = made;
    }

    public int getLoop() {
        return loop;
    }

    /** @return supply used, including units in eggs and in production */
    public int getUsed() {
        return used;
    }

    /** @return supply made; not capped at 200 in the tracker (F-1) */
    public int getMade() {
        return made;
    }

    /** @return the cap that counts: {@code min( made, 200 )} */
    public int getCap() {
        return Math.min( made, SupplyUnits.MAX_CAP );
    }

    /** @return true after the player left (the tracker writes zeros) */
    public boolean isEmpty() {
        return used <= 0 && made <= 0;
    }
}
