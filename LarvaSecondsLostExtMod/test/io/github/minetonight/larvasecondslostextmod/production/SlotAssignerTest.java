package io.github.minetonight.larvasecondslostextmod.production;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

/** Main slot first, the reactor slot while a finished reactor is attached (E23-S08). */
public class SlotAssignerTest {

    private static ProductionInterval marine( final int start, final int end ) {
        return new ProductionInterval( "Marine", 1, ProductionInterval.MAIN_SLOT, start, end, 0, false );
    }

    private static PlayerStructures reactoredBarracks( final int reactorInit, final int reactorDone ) {
        final StructureEventCollector c = new StructureEventCollector();
        c.onUnitStart( 100, 1, 1, "Barracks", 50, 60, false );
        c.onUnitDone( 1100, 1 );
        c.onUnitStart( reactorInit, 100, 1, "BarracksReactor", 53, 60, false );
        c.onUnitDone( reactorDone, 100 );
        return c.structuresOf( 1, 20_000 );
    }

    @Test
    public void backToBackMarinesTileTheMainSlot() {
        final List< ProductionInterval > slots = SlotAssigner.assign( Arrays.asList( marine( 2000, 2399 ), marine( 2399, 2798 ) ),
                Collections.< AddonAttachment >emptyList() );
        assertEquals( ProductionInterval.MAIN_SLOT, slots.get( 0 ).getSlot() );
        assertEquals( ProductionInterval.MAIN_SLOT, slots.get( 1 ).getSlot() );
        assertTrue( !slots.get( 1 ).isConflict() );
    }

    @Test
    public void twoMarinesAtOnceOnAReactoredBarracks() {
        final PlayerStructures s = reactoredBarracks( 1200, 2000 );
        final List< ProductionInterval > slots = SlotAssigner.assign( Arrays.asList( marine( 2100, 2499 ), marine( 2100, 2499 ) ),
                s.getAttachmentsOf( 1 ) );
        assertEquals( ProductionInterval.MAIN_SLOT, slots.get( 0 ).getSlot() );
        assertEquals( ProductionInterval.REACTOR_SLOT, slots.get( 1 ).getSlot() );
        assertTrue( !slots.get( 0 ).isConflict() && !slots.get( 1 ).isConflict() );
    }

    @Test
    public void aThirdOverlappingMarineIsAConflict() {
        final PlayerStructures s = reactoredBarracks( 1200, 2000 );
        final List< ProductionInterval > slots = SlotAssigner.assign( Arrays.asList( marine( 2100, 2499 ), marine( 2100, 2499 ), marine( 2200, 2599 ) ),
                s.getAttachmentsOf( 1 ) );
        assertTrue( slots.get( 2 ).isConflict() );
        assertEquals( 2200, slots.get( 2 ).getStart() );
    }

    @Test
    public void reactorAttachedHalfwayThroughAnInterval() {
        // The reactor finishes at 2,300: the first marine started before on the main slot; the second starts after on the reactor.
        final PlayerStructures s = reactoredBarracks( 1500, 2300 );
        final List< ProductionInterval > slots = SlotAssigner.assign( Arrays.asList( marine( 2000, 2399 ), marine( 2300, 2699 ), marine( 2250, 2649 ) ),
                s.getAttachmentsOf( 1 ) );
        assertEquals( ProductionInterval.MAIN_SLOT, slots.get( 0 ).getSlot() );
        assertEquals( 2250, slots.get( 1 ).getStart() );
        assertTrue( slots.get( 1 ).isConflict() );
        assertEquals( ProductionInterval.REACTOR_SLOT, slots.get( 2 ).getSlot() );
        assertTrue( !slots.get( 2 ).isConflict() );
    }

    @Test
    public void aFewLoopsOfOverlapAreCutNotAConflict() {
        final List< ProductionInterval > slots = SlotAssigner.assign( Arrays.asList( marine( 2000, 2479 ), marine( 2476, 2955 ) ),
                Collections.< AddonAttachment >emptyList() );
        assertTrue( !slots.get( 1 ).isConflict() );
        assertEquals( 2479, slots.get( 1 ).getStart() );
    }
}
