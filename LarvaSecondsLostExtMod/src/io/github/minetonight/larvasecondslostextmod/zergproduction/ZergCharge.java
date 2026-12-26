package io.github.minetonight.larvasecondslostextmod.zergproduction;

/**
 * Money a Zerg player put into a larva unit (Epic 30, S02): an egg when it starts, or a morph of a hatched unit (a baneling, a ravager,
 * a lurker, a brood lord, an overseer) when it starts. A cancelled egg or morph is refunded and is no charge. Immutable.
 */
public final class ZergCharge {

    /** What the money went into. */
    public enum Kind {
        /** A larva became an egg: one larva spent. */
        EGG,
        /** A hatched unit started a morph: no larva spent, its cost belongs to the larva it came from (OQ-2). */
        MORPH
    }

    private final int loop;

    private final Kind kind;

    private final String unitType;

    private final Integer cost;

    /**
     * @param loop the loop the egg or the morph started
     * @param kind egg or morph
     * @param unitType what hatched or what the morph became; null for an egg killed before it hatched
     * @param cost minerals plus gas, or null when unknown (an egg killed before it hatched, a unit without a cost in the table)
     */
    public ZergCharge( final int loop, final Kind kind, final String unitType, final Integer cost ) {
        this.loop = loop;
        this.kind = kind;
        this.unitType = unitType;
        this.cost = cost;
    }

    public int getLoop() {
        return loop;
    }

    public Kind getKind() {
        return kind;
    }

    /** @return what hatched or what the morph became; null for an egg killed before it hatched */
    public String getUnitType() {
        return unitType;
    }

    /** @return minerals plus gas, or null when unknown */
    public Integer getCost() {
        return cost;
    }

    public boolean isEgg() {
        return kind == Kind.EGG;
    }

    @Override
    public String toString() {
        return loop + " " + kind + " " + unitType + " " + cost;
    }
}
