package io.github.minetonight.larvasecondslostextmod.energy;

/** One townhall cast (epic 23, 3.5): the ability, its loop, the caster and whether the replay names it. */
public final class TownhallCast {

    private final TownhallAbility ability;

    private final int loop;

    private final int casterTag;

    private final boolean exact;

    private final double energyBefore;

    private final Integer targetTag;

    private final double x;

    private final double y;

    TownhallCast( final TownhallAbility ability, final int loop, final int casterTag, final boolean exact, final double energyBefore,
            final Integer targetTag, final double x, final double y ) {
        this.ability = ability;
        this.loop = loop;
        this.casterTag = casterTag;
        this.exact = exact;
        this.energyBefore = energyBefore;
        this.targetTag = targetTag;
        this.x = x;
        this.y = y;
    }

    public TownhallAbility getAbility() {
        return ability;
    }

    public int getLoop() {
        return loop;
    }

    public int getCasterTag() {
        return casterTag;
    }

    /** @return true when the replay names the caster (a MULE's creator); false when the caster rule chose it */
    public boolean isExact() {
        return exact;
    }

    /** @return the caster's modeled energy just before the cast */
    public double getEnergyBefore() {
        return energyBefore;
    }

    /** @return the target unit (the chrono boost's structure), or null */
    public Integer getTargetTag() {
        return targetTag;
    }

    /** @return the target point's x in tracker cells, NaN without one */
    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    @Override
    public String toString() {
        return ability + "@" + loop + " by " + casterTag + ( exact ? "" : " (rule)" );
    }
}
