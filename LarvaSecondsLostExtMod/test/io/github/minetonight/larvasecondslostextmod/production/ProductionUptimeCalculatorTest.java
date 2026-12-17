package io.github.minetonight.larvasecondslostextmod.production;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

/** Worker, army and reactor uptime and group all-idle over a window (E23-S10). */
public class ProductionUptimeCalculatorTest {

    private static final List< int[] > NONE = Collections.emptyList();

    private static StructureTimeline slot( final ProductionGroup group, final int slot, final int start, final int end, final List< int[] > producing ) {
        return StructureTimeline.build( 1, group, slot, Arrays.asList( new int[] { start, end } ), producing, NONE, NONE, NONE );
    }

    @Test
    public void townhallsAreWorkerProductionEverythingElseArmy() {
        final StructureTimeline nexus = slot( ProductionGroup.NEXUSES, ProductionInterval.MAIN_SLOT, 0, 1000, Arrays.asList( new int[] { 0, 800 } ) );
        final StructureTimeline gate = slot( ProductionGroup.GATEWAYS, ProductionInterval.MAIN_SLOT, 500, 1000, Arrays.asList( new int[] { 600, 700 } ) );
        final List< StructureTimeline > timelines = Arrays.asList( nexus, gate );
        final PhaseUptime window = ProductionUptimeCalculator.window( timelines,
                Arrays.asList( GroupTimeline.of( ProductionGroup.NEXUSES, Arrays.asList( nexus ) ),
                        GroupTimeline.of( ProductionGroup.GATEWAYS, Arrays.asList( gate ) ) ), 0, 1000 );
        assertEquals( 0.8d, window.getWorkerUptime().doubleValue(), 1e-9 );
        assertEquals( 0.2d, window.getArmyUptime().doubleValue(), 1e-9 );
        assertNull( window.getReactorUptime() );
        // The townhall group does not count in all-idle: the gateway is all-idle 400 of its 500 loops.
        assertEquals( 0.8d, window.getGroupAllIdle().doubleValue(), 1e-9 );
    }

    @Test
    public void reactorSlotsCountInArmyAndApart() {
        final StructureTimeline main = slot( ProductionGroup.BARRACKS, ProductionInterval.MAIN_SLOT, 0, 1000, Arrays.asList( new int[] { 0, 1000 } ) );
        final StructureTimeline reactor = slot( ProductionGroup.BARRACKS, ProductionInterval.REACTOR_SLOT, 500, 1000, Arrays.asList( new int[] { 500, 750 } ) );
        final PhaseUptime window = ProductionUptimeCalculator.window( Arrays.asList( main, reactor ), Collections.< GroupTimeline >emptyList(), 0, 1000 );
        assertEquals( 1250d / 1500, window.getArmyUptime().doubleValue(), 1e-9 );
        assertEquals( 0.5d, window.getReactorUptime().doubleValue(), 1e-9 );
        assertNull( window.getWorkerUptime() );
    }

    @Test
    public void aWindowBeforeAnyBuildingHasNoUptime() {
        final StructureTimeline main = slot( ProductionGroup.BARRACKS, ProductionInterval.MAIN_SLOT, 2000, 3000, NONE );
        final PhaseUptime window = ProductionUptimeCalculator.window( Arrays.asList( main ), Collections.< GroupTimeline >emptyList(), 0, 1000 );
        assertNull( window.getArmyUptime() );
        assertNull( window.getGroupAllIdle() );
    }
}
