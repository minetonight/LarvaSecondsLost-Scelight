package io.github.minetonight.larvasecondslostextmod.energy;

import java.util.List;

/**
 * Which selected townhall casts (OQ-9, F-13): among those alive that can afford the cost, the one with the most energy, then the
 * lower tag. MULEs name their orbital, so the rule serves scans, supply drops and the nexus spells.
 */
public final class CasterRule {

    private CasterRule() {
    }

    /**
     * @param candidates the selected townhalls of the ability's race
     * @param loop the cast loop, at or after every candidate's last spend
     * @param cost the energy cost
     * @return the caster, or null when no candidate can afford it
     */
    /** @return how many candidates can afford the cost: with one, the caster is certain */
    public static int affordableCount( final List< EnergyTownhall > candidates, final int loop, final double cost ) {
        int count = 0;
        for ( final EnergyTownhall candidate : candidates )
            if ( candidate.getTimeline().canAfford( loop, cost ) )
                count++;
        return count;
    }

    public static EnergyTownhall choose( final List< EnergyTownhall > candidates, final int loop, final double cost ) {
        EnergyTownhall best = null;
        double bestEnergy = 0.0d;
        for ( final EnergyTownhall candidate : candidates ) {
            if ( !candidate.getTimeline().canAfford( loop, cost ) )
                continue;
            final double energy = candidate.getTimeline().energyNow( loop );
            if ( best == null || energy > bestEnergy + EnergyTimeline.EPSILON
                    || Math.abs( energy - bestEnergy ) <= EnergyTimeline.EPSILON && candidate.getTag() < best.getTag() ) {
                best = candidate;
                bestEnergy = energy;
            }
        }
        return best;
    }
}
