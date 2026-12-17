package io.github.minetonight.larvasecondslostextmod.production;

import io.github.minetonight.larvasecondslostextmod.supply.SupplyUnits;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The player's maxed-out stretches from the {@code PlayerStats} samples (epic 23, 3.2 and OQ-6), with the module's one maxed rule
 * ({@link SupplyUnits#isMaxed(int, int)}): from the first maxed sample to the next sample that is not, or the end.
 */
public final class MaxedIntervals {

    private MaxedIntervals() {
    }

    /**
     * @param samples {loop, foodUsed, foodMade} in tracker fixed point, in loop order
     * @param endLoop the end of the player's game
     * @return the maxed intervals, merged
     */
    public static List< int[] > of( final List< int[] > samples, final int endLoop ) {
        final List< int[] > intervals = new ArrayList<>();
        int open = -1;
        for ( final int[] sample : samples ) {
            final boolean maxed = SupplyUnits.isMaxed( sample[ 1 ], sample[ 2 ] );
            if ( maxed && open < 0 )
                open = sample[ 0 ];
            else if ( !maxed && open >= 0 ) {
                intervals.add( new int[] { open, sample[ 0 ] } );
                open = -1;
            }
        }
        if ( open >= 0 && endLoop > open )
            intervals.add( new int[] { open, endLoop } );
        return Collections.unmodifiableList( LoopIntervals.merge( intervals ) );
    }
}
