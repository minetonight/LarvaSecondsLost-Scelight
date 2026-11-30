package hu.aleks.larvasecondslostextmod.supply;

/**
 * An overlord egg drawn above the supply rail (Epic 21, 3.3): from its start to its birth, or to its death if the enemy killed it.
 * Green if it started before the block (preventive), red otherwise.
 */
public final class OverlordEgg {

    private final int eggStartLoop;

    private final int endLoop;

    private final boolean killed;

    private final boolean preventive;

    public OverlordEgg( final int eggStartLoop, final int endLoop, final boolean killed, final boolean preventive ) {
        this.eggStartLoop = eggStartLoop;
        this.endLoop = endLoop;
        this.killed = killed;
        this.preventive = preventive;
    }

    public int getEggStartLoop() {
        return eggStartLoop;
    }

    /** @return the birth, or the death of a killed egg */
    public int getEndLoop() {
        return endLoop;
    }

    public boolean isKilled() {
        return killed;
    }

    /** @return true if the egg started before the block began */
    public boolean isPreventive() {
        return preventive;
    }
}
