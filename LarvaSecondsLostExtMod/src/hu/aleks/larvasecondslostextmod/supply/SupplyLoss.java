package hu.aleks.larvasecondslostextmod.supply;

/** Supply the enemy took: an overlord, an overlord egg (the 8 supply it would have given) or a finished hatchery (Epic 21, 3.1). */
public final class SupplyLoss {

    /** What was lost. */
    public enum Kind {
        OVERLORD, OVERLORD_EGG, TOWN_HALL
    }

    /** Where, by the nearest town hall (OQ-3). */
    public enum Side {
        OWN, ENEMY
    }

    private final int loop;

    private final Kind kind;

    private final int supply;

    private final Side side;

    public SupplyLoss( final int loop, final Kind kind, final int supply, final Side side ) {
        this.loop = loop;
        this.kind = kind;
        this.supply = supply;
        this.side = side;
    }

    public int getLoop() {
        return loop;
    }

    public Kind getKind() {
        return kind;
    }

    /** @return the supply lost, fixed point */
    public int getSupply() {
        return supply;
    }

    public Side getSide() {
        return side;
    }
}
