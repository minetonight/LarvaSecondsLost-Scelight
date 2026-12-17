package io.github.minetonight.larvasecondslostextmod.supply;

/**
 * A provider drawn above the supply rail (Epic 21, 3.3; epic 23, 3.6): an overlord egg from its start to its birth, a depot or pylon
 * from its placement to its finish, a supply drop from its cast to its landing; or to its death if the enemy killed it. Green if it
 * started before the block (preventive), red otherwise; a supply drop alike, by its cast (F-22).
 */
public final class ProviderLine {

    private final int startLoop;

    private final int endLoop;

    private final boolean killed;

    private final boolean preventive;

    private final boolean supplyDrop;

    public ProviderLine( final int startLoop, final int endLoop, final boolean killed, final boolean preventive ) {
        this( startLoop, endLoop, killed, preventive, false );
    }

    /**
     * @param supplyDrop true for a Terran supply drop (cast to landing) instead of a supply depot (placement to finish), epic 23, 3.6
     */
    public ProviderLine( final int startLoop, final int endLoop, final boolean killed, final boolean preventive, final boolean supplyDrop ) {
        this.supplyDrop = supplyDrop;
        this.startLoop = startLoop;
        this.endLoop = endLoop;
        this.killed = killed;
        this.preventive = preventive;
    }

    public int getStartLoop() {
        return startLoop;
    }

    /** @return the birth or finish (a supply drop: the landing), or the death of a killed provider */
    public int getEndLoop() {
        return endLoop;
    }

    public boolean isKilled() {
        return killed;
    }

    /** @return true if the provider started before the block began */
    public boolean isPreventive() {
        return preventive;
    }

    /** @return true for a supply drop (Terran) */
    public boolean isSupplyDrop() {
        return supplyDrop;
    }
}
