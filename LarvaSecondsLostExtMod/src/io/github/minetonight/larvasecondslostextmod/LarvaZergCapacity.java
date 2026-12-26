package io.github.minetonight.larvasecondslostextmod;

import io.github.minetonight.larvasecondslostextmod.zergproduction.ZergCapacityLane;
import io.github.minetonight.larvasecondslostextmod.zergproduction.ZergCapacityWindow;
import io.github.minetonight.larvasecondslostextmod.zergproduction.ZergProductionCapacity;

import java.util.ArrayList;
import java.util.List;

/**
 * The Zerg production capacity of the page's phases (Epic 30): one place that turns a player's {@link ZergProductionCapacity} and phase
 * table into the table's phase windows and the heat map lane, so the replay page, the multi page and the dumps agree.
 */
final class LarvaZergCapacity {

    private LarvaZergCapacity() {
    }

    /**
     * @return the phase's window; without eggs of a known unit in the phase, the cost per larva is the game's, else a drone's
     */
    static ZergCapacityWindow phaseWindow( final ZergProductionCapacity capacity, final LarvaPhaseInterval interval ) {
        final Double game = capacity.costPerLarvaIn( 0, Integer.MAX_VALUE );
        return capacity.window( interval.getStartLoop(), interval.getEndLoop(), game != null ? game.doubleValue() : ZergProductionCapacity.DRONE_COST );
    }

    /** @return the heat map lane over the player's samples, with the phases' costs per larva as fallbacks */
    static ZergCapacityLane lane( final ZergProductionCapacity capacity, final LarvaPlayerPhaseTable table ) {
        final List< int[] > spans = new ArrayList<>();
        if ( table != null )
            for ( final LarvaGamePhase phase : LarvaGamePhase.values() ) {
                final LarvaPhaseInterval interval = table.getPhaseInterval( phase );
                if ( interval != null )
                    spans.add( new int[] { interval.getStartLoop(), interval.getEndLoop() } );
            }
        return ZergCapacityLane.build( capacity, spans, Integer.MAX_VALUE );
    }
}
