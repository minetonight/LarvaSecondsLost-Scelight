package io.github.minetonight.larvasecondslostextmod.energy;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.List;

import org.junit.Test;

/** The generalized energy timeline with the townhall rules (E23-S06). */
public class EnergyTimelineTest {

    private static final double E = 1e-9d;

    @Test
    public void fiftyToTwoHundredTakes4267Loops() {
        final EnergyTimeline timeline = EnergyTimeline.townhall( 1000, 20_000 );
        assertEquals( 4267, timeline.loopsToRegenerate( 150.0d ) );
        assertEquals( 50.0d, timeline.energyAt( 1000 ), E );
        assertTrue( timeline.energyAt( 1000 + 4266 ) < 200.0d );
        assertEquals( 200.0d, timeline.energyAt( 1000 + 4267 ), E );
        assertEquals( 0.0d, timeline.energyAt( 999 ), E );
        final List< int[] > red = timeline.capIntervals( 20_000 );
        assertEquals( 1, red.size() );
        assertArrayEquals( new int[] { 5267, 20_000 }, red.get( 0 ) );
        assertArrayEquals( new int[] { 1000, 5267 }, timeline.belowCapIntervals( 50.0d, 20_000 ).get( 0 ) );
    }

    @Test
    public void castAtExactlyFiftyIsAffordable() {
        final EnergyTimeline timeline = EnergyTimeline.townhall( 0, 20_000 );
        assertTrue( timeline.canAfford( 0, 50.0d ) );
        assertEquals( 50.0d, timeline.addSpend( 0, 50.0d ), E );
        assertEquals( 0.0d, timeline.energyAt( 0 ), E );
        assertTrue( !timeline.canAfford( 1421, 50.0d ) );
        assertTrue( timeline.canAfford( 1423, 50.0d ) );
        assertEquals( 0, timeline.getConflictCount() );
    }

    @Test
    public void unaffordableSpendIsAConflictAndEmptiesTheEnergy() {
        final EnergyTimeline timeline = EnergyTimeline.townhall( 0, 20_000 );
        timeline.addSpend( 0, 50.0d );
        timeline.addSpend( 100, 50.0d );
        assertEquals( 1, timeline.getConflictCount() );
        assertEquals( 0.0d, timeline.energyAt( 100 ), E );
    }

    @Test
    public void zonesStopAtTheKnownLimitAndTheEnd() {
        final EnergyTimeline timeline = EnergyTimeline.townhall( 0, 6000 );
        assertArrayEquals( new int[] { 0, 3000 }, timeline.belowCapIntervals( 50.0d, 3000 ).get( 0 ) );
        assertTrue( timeline.capIntervals( 3000 ).isEmpty() );
        assertArrayEquals( new int[] { 4267, 6000 }, timeline.capIntervals( 9000 ).get( 0 ) );
    }

    @Test(expected = IllegalArgumentException.class)
    public void spendsMustComeInOrder() {
        final EnergyTimeline timeline = EnergyTimeline.townhall( 0, 20_000 );
        timeline.addSpend( 500, 50.0d );
        timeline.addSpend( 400, 50.0d );
    }
}
