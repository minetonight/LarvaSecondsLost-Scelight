package io.github.minetonight.larvasecondslostextmod.zergproduction;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import io.github.minetonight.larvasecondslostextmod.resources.ResourceSample;
import io.github.minetonight.larvasecondslostextmod.rhythm.LarvaLife;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

/** E30-S05: the shade limits (OQ-5) and the lane's windows, trailing spans (OQ-4), fallback costs and segments. */
public class ZergCapacityLaneTest {

    @Test
    public void levelLimitsWidenAwayFrom100Percent() {
        assertEquals( ZergCapacityLevel.NO_MONEY, ZergCapacityLevel.of( null ) );
        assertEquals( ZergCapacityLevel.UNDER_5, ZergCapacityLevel.of( Double.valueOf( 0.3999 ) ) );
        assertEquals( ZergCapacityLevel.UNDER_4, ZergCapacityLevel.of( Double.valueOf( 0.40 ) ) );
        assertEquals( ZergCapacityLevel.UNDER_3, ZergCapacityLevel.of( Double.valueOf( 0.55 ) ) );
        assertEquals( ZergCapacityLevel.UNDER_2, ZergCapacityLevel.of( Double.valueOf( 0.70 ) ) );
        assertEquals( ZergCapacityLevel.UNDER_1, ZergCapacityLevel.of( Double.valueOf( 0.85 ) ) );
        assertEquals( ZergCapacityLevel.EVEN, ZergCapacityLevel.of( Double.valueOf( 0.95 ) ) );
        assertEquals( ZergCapacityLevel.EVEN, ZergCapacityLevel.of( Double.valueOf( 1.05 ) ) );
        assertEquals( ZergCapacityLevel.OVER_1, ZergCapacityLevel.of( Double.valueOf( 1.0501 ) ) );
        assertEquals( ZergCapacityLevel.OVER_1, ZergCapacityLevel.of( Double.valueOf( 1.20 ) ) );
        assertEquals( ZergCapacityLevel.OVER_2, ZergCapacityLevel.of( Double.valueOf( 1.40 ) ) );
        assertEquals( ZergCapacityLevel.OVER_3, ZergCapacityLevel.of( Double.valueOf( 1.70 ) ) );
        assertEquals( ZergCapacityLevel.OVER_4, ZergCapacityLevel.of( Double.valueOf( 2.00 ) ) );
        assertEquals( ZergCapacityLevel.OVER_5, ZergCapacityLevel.of( Double.valueOf( 2.0001 ) ) );
        assertEquals( 5, ZergCapacityLevel.UNDER_5.getStep() );
        assertEquals( 0, ZergCapacityLevel.EVEN.getStep() );
        assertTrue( ZergCapacityLevel.OVER_2.isOver() );
    }

    /** A natural larva every 240 loops and an egg (a drone) for each; the bank fills by 50 per 160-loop sample until 1600. */
    private static ZergProductionCapacity steady( final int bankStep ) {
        final List< LarvaLife > lives = new ArrayList<>();
        final List< ZergCharge > charges = new ArrayList<>();
        for ( int loop = 240; loop < 3200; loop += 240 ) {
            lives.add( new LarvaLife( loop, loop, loop + 10, LarvaLife.EndKind.EGG, Integer.valueOf( 900 ) ) );
            charges.add( new ZergCharge( loop + 10, ZergCharge.Kind.EGG, "Drone", Integer.valueOf( 50 ) ) );
        }
        final List< ResourceSample > samples = new ArrayList<>();
        for ( int loop = 0; loop <= 3200; loop += 160 )
            samples.add( new ResourceSample( loop, 50 + ( loop < 1600 ? bankStep * loop / 160 : bankStep * 10 ), 0, 500, 0 ) );
        return new ZergProductionCapacity( ZergLarvaBirths.of( lives ), null, charges, samples );
    }

    @Test
    public void oneWindowPerSampleShowingTheTrailingMinute() {
        final ZergCapacityLane lane = ZergCapacityLane.build( steady( 0 ), Collections.< int[] >emptyList(), Integer.MAX_VALUE );
        assertEquals( 20, lane.getWindows().size() ); // 21 samples
        final ZergCapacityLane.Window first = lane.getWindows().get( 0 );
        assertEquals( 0, first.getStartLoop() );
        assertEquals( 160, first.getEndLoop() );
        assertEquals( 0, first.getTrailing().getFrom() ); // the first minute: since the game start
        final ZergCapacityLane.Window late = lane.getWindows().get( 15 );
        assertEquals( 2560 - ZergCapacityLane.TRAILING_LOOPS, late.getTrailing().getFrom() );
        assertEquals( 2560, late.getTrailing().getTo() );
        assertEquals( ZergCapacityLevel.EVEN, late.getLevel() ); // every larva spent, bank flat: 100%
    }

    @Test
    public void aFillingBankReadsUnderAndSegmentsMergeByShade() {
        final ZergCapacityLane lane = ZergCapacityLane.build( steady( 50 ), Collections.< int[] >emptyList(), Integer.MAX_VALUE );
        final ZergCapacityLane.Window filling = lane.getWindows().get( 9 ); // trailing 96-1440: 5 drones, bank +420
        assertTrue( filling.getLevel().isUnder() );
        int windows = 0;
        for ( final ZergCapacityLane.Segment segment : lane.getSegments() ) {
            windows += segment.getWindows().size();
            assertEquals( segment.getLevel(), segment.getWindows().get( 0 ).getLevel() );
        }
        assertEquals( lane.getWindows().size(), windows );
        assertTrue( lane.getSegments().size() < lane.getWindows().size() );
    }

    @Test
    public void noWindowStartsAtOrAfterThePlayersEnd() {
        assertEquals( 5, ZergCapacityLane.build( steady( 0 ), Collections.< int[] >emptyList(), 800 ).getWindows().size() );
    }

    @Test
    public void fallbackCostIsThePhasesThenTheGamesThenADrones() {
        final List< ZergCharge > charges = Arrays.asList( new ZergCharge( 100, ZergCharge.Kind.EGG, "Roach", Integer.valueOf( 100 ) ),
                new ZergCharge( 2000, ZergCharge.Kind.EGG, "Overlord", Integer.valueOf( 100 ) ),
                new ZergCharge( 2100, ZergCharge.Kind.EGG, "Drone", Integer.valueOf( 50 ) ) );
        final ZergProductionCapacity capacity = new ZergProductionCapacity( ZergLarvaBirths.of( Collections.< LarvaLife >emptyList() ), null, charges,
                Collections.< ResourceSample >emptyList() );
        final List< int[] > phases = Arrays.asList( new int[] { 0, 1000 }, new int[] { 1000, 3000 }, new int[] { 3000, 5000 } );
        final Double game = capacity.costPerLarvaIn( 0, Integer.MAX_VALUE );
        assertEquals( 100.0d, ZergCapacityLane.fallbackCostPerLarva( capacity, phases, 500, game ), 1e-9 );
        assertEquals( 75.0d, ZergCapacityLane.fallbackCostPerLarva( capacity, phases, 1500, game ), 1e-9 );
        assertEquals( 250.0d / 3, ZergCapacityLane.fallbackCostPerLarva( capacity, phases, 4000, game ), 1e-9 ); // no eggs in the phase
        final ZergProductionCapacity none = new ZergProductionCapacity( ZergLarvaBirths.of( Collections.< LarvaLife >emptyList() ), null,
                Collections.< ZergCharge >emptyList(), Collections.< ResourceSample >emptyList() );
        assertNull( none.costPerLarvaIn( 0, Integer.MAX_VALUE ) );
        assertEquals( ZergProductionCapacity.DRONE_COST, ZergCapacityLane.fallbackCostPerLarva( none, phases, 500, null ), 1e-9 );
    }
}
