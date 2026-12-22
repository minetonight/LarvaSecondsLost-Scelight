package io.github.minetonight.larvasecondslostextmod.difference;

import io.github.minetonight.larvasecondslostextmod.supply.SupplyUnits;

/**
 * What a difference lane compares (Epic 28, D-11 and D-12), with the maintainer's four limits of its shades (each inclusive).
 */
public enum DifferenceKind {

    /** Total supply used, as Scelight's Food Used chart: even up to 10 apart, then 20, 35, 50 and over 50. */
    SUPPLY( "Supply", 10 * SupplyUnits.ONE, 20 * SupplyUnits.ONE, 35 * SupplyUnits.ONE, 50 * SupplyUnits.ONE ),

    /**
     * Minerals and gas in the standing army, as Scelight's Army Resources Current chart (units in production and eggs not counted): even
     * up to 300 apart, then 600, 900, 2,000 and over 2,000, the steps of the resource heat map.
     */
    ARMY_VALUE( "Army value", 300, 600, 900, 2000 );

    private final String title;

    private final int[] limits;

    private DifferenceKind( final String title, final int... limits ) {
        this.title = title;
        this.limits = limits;
    }

    /** @return {@code Supply}, {@code Army value} */
    public String getTitle() {
        return title;
    }

    /** @return the compared value of a sample: supply in fixed point, or the army's minerals and gas */
    public int value( final GameStateSample sample ) {
        return this == SUPPLY ? sample.getFoodUsed() : sample.getArmyValue();
    }

    /** @return the shade of a gap (the player's value minus the opponent's) */
    public DifferenceLevel level( final long gap ) {
        return DifferenceLevel.of( gap, limits );
    }

    /** @return the four limits, a copy */
    public int[] getLimits() {
        return limits.clone();
    }
}
