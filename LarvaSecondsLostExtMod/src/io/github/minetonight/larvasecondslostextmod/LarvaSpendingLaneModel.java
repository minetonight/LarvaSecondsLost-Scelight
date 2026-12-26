package io.github.minetonight.larvasecondslostextmod;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * What the replay page paints for one player's Larva spent lane (Epic 22, S08, epic 3.4): one tick per spending round; times in ms of
 * the game clock. Whether a round's leftover box fits or its tick turns red depends on the paint width, so the painter decides.
 */
final class LarvaSpendingLaneModel {

    static final String TITLE = "Larva spent";

    /** One spending round. */
    static final class Tick {

        final long ms;

        final int larvaLeft;

        final boolean couldSpend;

        final String tooltip;

        Tick( final long ms, final int larvaLeft, final boolean couldSpend, final String tooltip ) {
            this.ms = ms;
            this.larvaLeft = larvaLeft;
            this.couldSpend = couldSpend;
            this.tooltip = tooltip;
        }
    }

    final List< Tick > ticks;

    /** The Production capacity lane painted under this one (Epic 30), or null */
    final LarvaZergCapacityLaneModel capacity;

    LarvaSpendingLaneModel( final List< Tick > ticks ) {
        this( ticks, null );
    }

    LarvaSpendingLaneModel( final List< Tick > ticks, final LarvaZergCapacityLaneModel capacity ) {
        this.ticks = Collections.unmodifiableList( new ArrayList<>( ticks ) );
        this.capacity = capacity;
    }

    /** @return this lane with the Production capacity lane under it (Epic 30) */
    LarvaSpendingLaneModel withCapacity( final LarvaZergCapacityLaneModel capacityLane ) {
        return new LarvaSpendingLaneModel( ticks, capacityLane );
    }
}
