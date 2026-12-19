package io.github.minetonight.larvasecondslostextmod.production;

import static org.junit.Assert.assertArrayEquals;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

/** The army production gap's idle stretches (2026-12-19): clipped to the window, capped, and broken by any other state or a missing slot. */
public class StructureTimelineGapTest {

    private static final List< int[] > NONE = Collections.emptyList();

    private static StructureTimeline timeline( final List< int[] > windows, final List< int[] > producing, final List< int[] > flying ) {
        return StructureTimeline.build( 1, ProductionGroup.BARRACKS, ProductionInterval.MAIN_SLOT, windows, producing, NONE, flying, NONE );
    }

    @Test
    public void eachIdleRunIsOneGapCappedAtTheLimit() {
        final StructureTimeline t = timeline( Arrays.asList( new int[] { 0, 1000 } ), Arrays.asList( new int[] { 100, 300 }, new int[] { 400, 500 } ), NONE );
        assertArrayEquals( new long[] { 3, 100 + 100 + 500 }, t.idleGapsIn( 0, 1000, 672 ) );
        assertArrayEquals( new long[] { 3, 100 + 100 + 300 }, t.idleGapsIn( 0, 1000, 300 ) );
    }

    @Test
    public void gapsAreClippedToTheWindow() {
        final StructureTimeline t = timeline( Arrays.asList( new int[] { 0, 1000 } ), Arrays.asList( new int[] { 100, 300 }, new int[] { 400, 500 } ), NONE );
        assertArrayEquals( new long[] { 2, 50 + 100 }, t.idleGapsIn( 350, 600, 672 ) );
        assertArrayEquals( new long[] { 0, 0 }, t.idleGapsIn( 120, 280, 672 ) );
    }

    @Test
    public void flyingOrAMissingSlotEndsAGap() {
        final StructureTimeline flying = timeline( Arrays.asList( new int[] { 0, 1000 } ), NONE, Arrays.asList( new int[] { 400, 500 } ) );
        assertArrayEquals( new long[] { 2, 400 + 500 }, flying.idleGapsIn( 0, 1000, 672 ) );
        final StructureTimeline detached = timeline( Arrays.asList( new int[] { 0, 200 }, new int[] { 300, 1000 } ), NONE, NONE );
        assertArrayEquals( new long[] { 2, 200 + 672 }, detached.idleGapsIn( 0, 1000, 672 ) );
    }
}
