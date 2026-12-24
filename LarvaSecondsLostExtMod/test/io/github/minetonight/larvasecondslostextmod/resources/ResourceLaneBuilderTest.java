package io.github.minetonight.larvasecondslostextmod.resources;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

/** E24-S06: the heat map's levels and the lane's windows and segments (3.6, OQ-7 to OQ-9). */
public class ResourceLaneBuilderTest {

    private static ResourceSample bank( final int loop, final int minerals, final int gas ) {
        return new ResourceSample( loop, minerals, gas, 0, 0 );
    }

    /** Every limit is inclusive: 300 is empty, 301 yellow, …, 10,000 blue, 10,001 indigo. */
    @Test
    public void levelsByTheMaintainersLimits() {
        final int[] limits = { 300, 600, 900, 2000, 3000, 5000, 10000 };
        final ResourceBankLevel[] levels = ResourceBankLevel.values();
        for ( int i = 0; i < limits.length; i++ ) {
            assertEquals( levels[ i ], ResourceBankLevel.of( limits[ i ] ) );
            assertEquals( levels[ i + 1 ], ResourceBankLevel.of( limits[ i ] + 1 ) );
        }
        assertEquals( ResourceBankLevel.EMPTY, ResourceBankLevel.of( 0 ) );
        assertEquals( ResourceBankLevel.INDIGO, ResourceBankLevel.of( 50000 ) );
        assertFalse( ResourceBankLevel.EMPTY.isFilled() );
        assertTrue( ResourceBankLevel.YELLOW.isFilled() );
    }

    @Test
    public void rangeTexts() {
        assertEquals( "up to 300", ResourceBankLevel.EMPTY.getRangeText() );
        assertEquals( "301 to 600", ResourceBankLevel.YELLOW.getRangeText() );
        assertEquals( "901 to 2,000", ResourceBankLevel.RED_ORANGE.getRangeText() );
        assertEquals( "5,001 to 10,000", ResourceBankLevel.BLUE.getRangeText() );
        assertEquals( "over 10,000", ResourceBankLevel.INDIGO.getRangeText() );
    }

    /** A sample's bank holds until the next sample; neighbors of one level merge, keeping the highest bank and the windows. */
    @Test
    public void windowsMergeByLevel() {
        final List< ResourceSample > samples = Arrays.asList( bank( 1, 50, 0 ), bank( 160, 250, 0 ), bank( 320, 450, 0 ), bank( 480, 590, 0 ),
                bank( 640, 100, 0 ), bank( 800, 100, 0 ) );
        final List< ResourceLane.Segment > segments = ResourceLaneBuilder.build( ResourceKind.MINERALS, samples ).getSegments();
        assertEquals( 3, segments.size() );
        assertSegment( segments.get( 0 ), 1, 320, ResourceBankLevel.EMPTY, 250 );
        assertSegment( segments.get( 1 ), 320, 640, ResourceBankLevel.YELLOW, 590 );
        assertSegment( segments.get( 2 ), 640, 800, ResourceBankLevel.EMPTY, 100 );
        final List< ResourceLane.Window > yellow = segments.get( 1 ).getWindows(); // one hover per sample window
        assertEquals( 2, yellow.size() );
        assertEquals( 320, yellow.get( 0 ).getStartLoop() );
        assertEquals( 480, yellow.get( 0 ).getEndLoop() );
        assertEquals( 590, yellow.get( 1 ).getSample().getMinerals() );
    }

    /** The combined lane adds minerals and gas: 250 + 100 is yellow, though each alone is empty. */
    @Test
    public void theCombinedLaneAddsBothResources() {
        final List< ResourceSample > samples = Arrays.asList( bank( 1, 250, 100 ), bank( 160, 0, 0 ) );
        assertEquals( ResourceBankLevel.YELLOW, ResourceLaneBuilder.build( ResourceKind.RESOURCES, samples ).getSegments().get( 0 ).getLevel() );
        assertEquals( ResourceBankLevel.EMPTY, ResourceLaneBuilder.build( ResourceKind.GAS, samples ).getSegments().get( 0 ).getLevel() );
    }

    /** The samples at the very end (same loop, F-8) open no window; one sample alone gives no segment. */
    @Test
    public void endSamplesAndSingleSamples() {
        final List< ResourceSample > samples = Arrays.asList( bank( 1, 0, 0 ), bank( 160, 700, 0 ), bank( 200, 700, 0 ), bank( 200, 9000, 0 ) );
        final List< ResourceLane.Segment > segments = ResourceLaneBuilder.build( ResourceKind.MINERALS, samples ).getSegments();
        assertEquals( 2, segments.size() );
        assertSegment( segments.get( 1 ), 160, 200, ResourceBankLevel.ORANGE, 700 );
        assertTrue( ResourceLaneBuilder.build( ResourceKind.GAS, Arrays.asList( bank( 1, 0, 0 ) ) ).getSegments().isEmpty() );
        assertTrue( ResourceLaneBuilder.build( ResourceKind.GAS, Collections.< ResourceSample >emptyList() ).getSegments().isEmpty() );
    }

    private static void assertSegment( final ResourceLane.Segment segment, final int start, final int end, final ResourceBankLevel level,
            final int highest ) {
        assertEquals( start, segment.getStartLoop() );
        assertEquals( end, segment.getEndLoop() );
        assertEquals( level, segment.getLevel() );
        assertEquals( highest, segment.getHighest() );
    }
}
