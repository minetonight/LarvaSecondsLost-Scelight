package io.github.minetonight.larvasecondslostextmod.supply;

/**
 * Supply the enemy took (Epic 21, 3.1; epic 23, 3.6): a provider (an overlord; a depot with its supply drops; a pylon), a provider
 * not yet finished (an overlord egg, a depot or pylon under construction: the 8 supply it would have given) or a finished town hall.
 */
public final class SupplyLoss {

    /** What was lost. */
    public enum Kind {
        PROVIDER, PROVIDER_BUILDING, TOWN_HALL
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
