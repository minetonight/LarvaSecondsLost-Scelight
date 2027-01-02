package io.github.minetonight.larvasecondslostextmod.difference;

import io.github.minetonight.larvasecondslostextmod.supply.SupplyUnits;

/**
 * What a difference lane compares (Epic 28, D-11 and D-12; Epic 36), with the maintainer's limits of its shades (each inclusive). A lane
 * has one shade per limit on each side: up to the first limit the two players are even (no fill, the track shows), each further limit
 * opens a deeper shade. Both players of a game get the same shade, mirrored. Describes the game state; it rates nothing. The colors live
 * with the painter ({@code LarvaPalette}).
 */
public enum DifferenceKind {

    /** Total supply used, as Scelight's Food Used chart: even up to 10 apart, then 20, 35, 50 and over 50. */
    SUPPLY( "Supply", "Supply", true, 10 * SupplyUnits.ONE, 20 * SupplyUnits.ONE, 35 * SupplyUnits.ONE, 50 * SupplyUnits.ONE ),

    /**
     * Minerals and gas in the standing army, as Scelight's Army Resources Current chart (units in production and eggs not counted): even
     * up to 300 apart, then 600, 900, 2,000 and over 2,000, the steps of the resource heat map.
     */
    ARMY_VALUE( "Army value", "Army", true, 300, 600, 900, 2000 ),

    /**
     * Minerals and gas of the army units lost since the start of the game, as Scelight's Army Resources Lost chart (Epic 36: no workers,
     * buildings or static defense, nothing killed by its own side): less is better. Ten shades, because a Zerg can lose thousands more
     * and win.
     */
    ARMY_LOSSES( "Army losses", "Losses", false, 500, 1000, 2000, 4000, 6000, 8000, 10000, 12000, 14000, 16000 );

    private final String title;

    private final String shortTitle;

    private final boolean moreIsBetter;

    private final int[] limits;

    private DifferenceKind( final String title, final String shortTitle, final boolean moreIsBetter, final int... limits ) {
        this.title = title;
        this.shortTitle = shortTitle;
        this.moreIsBetter = moreIsBetter;
        this.limits = limits;
    }

    /** @return {@code Supply}, {@code Army value}, {@code Army losses} */
    public String getTitle() {
        return title;
    }

    /** @return the title for a narrow label column, one word and different for every kind: {@code Supply}, {@code Army}, {@code Losses} */
    public String getShortTitle() {
        return shortTitle;
    }

    /** @return the compared value of a sample: supply in fixed point, or the minerals and gas of the standing or the lost army */
    public int value( final GameStateSample sample ) {
        switch ( this ) {
            case SUPPLY :
                return sample.getFoodUsed();
            case ARMY_VALUE :
                return sample.getArmyValue();
            default :
                return sample.getArmyLost();
        }
    }

    /**
     * @param gap the player's value minus the opponent's
     * @return the shade: 0 even, 1 to {@link #getSteps()} when the player is better off, negative when worse off; deeper with the gap
     */
    public int step( final long gap ) {
        final long size = Math.abs( gap );
        int step = 0;
        while ( step < limits.length && size > limits[ step ] )
            step++;
        return gap > 0 == moreIsBetter ? step : -step;
    }

    /** @return the number of shades on each side of even: the number of limits */
    public int getSteps() {
        return limits.length;
    }

    /** @return the limits, ascending, a copy */
    public int[] getLimits() {
        return limits.clone();
    }
}
