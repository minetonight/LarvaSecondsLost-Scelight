package io.github.minetonight.larvasecondslostextmod.resources;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

/** Epic 28 (E28-S01): one window per sample of the player, paired with the opponent's sample, merged by shade. */
public class IncomeDeltaLaneBuilderTest {

    @Test
    public void windowsPairAtTheSameLoopAndMergeByShade() {
        final List< ResourceSample > own = Arrays.asList( sample( 0, 0, 0, 12 ), sample( 160, 600, 0, 13 ), sample( 320, 1000, 100, 16 ),
                sample( 480, 1000, 100, 17 ), sample( 640, 1100, 200, 18 ), sample( 700, 0, 0, 18 ) );
        final List< ResourceSample > opponent = Arrays.asList( sample( 0, 0, 0, 12 ), sample( 160, 590, 0, 13 ), sample( 320, 700, 0, 14 ),
                sample( 480, 700, 0, 14 ), sample( 640, 1100, 300, 18 ), sample( 700, 0, 0, 18 ) );
        final IncomeDeltaLane minerals = IncomeDeltaLaneBuilder.build( ResourceKind.MINERALS, own, opponent );
        assertEquals( ResourceKind.MINERALS, minerals.getKind() );
        assertEquals( 3, minerals.getSegments().size() );
        assertSegment( minerals.getSegments().get( 0 ), 0, 320, IncomeDeltaLevel.EVEN, 2 ); // 0 against 0, 600 against 590
        assertSegment( minerals.getSegments().get( 1 ), 320, 640, IncomeDeltaLevel.AHEAD, 2 ); // 1,000 against 700: 30%
        assertSegment( minerals.getSegments().get( 2 ), 640, 700, IncomeDeltaLevel.EVEN, 1 ); // the last sample opens no window

        final IncomeDeltaLane.Window window = minerals.getSegments().get( 1 ).getWindows().get( 0 );
        assertEquals( 1000, window.getOwnRate() );
        assertEquals( 700, window.getOpponentRate() );
        assertEquals( 300, window.getDelta() );
        assertEquals( Integer.valueOf( 16 ), window.getOwnWorkers() );
        assertEquals( Integer.valueOf( 14 ), window.getOpponentWorkers() );

        final IncomeDeltaLane gas = IncomeDeltaLaneBuilder.build( ResourceKind.GAS, own, opponent );
        assertSegment( gas.getSegments().get( 0 ), 0, 320, IncomeDeltaLevel.EVEN, 2 );
        assertSegment( gas.getSegments().get( 1 ), 320, 640, IncomeDeltaLevel.FAR_AHEAD, 2 ); // 100 against 0
        assertSegment( gas.getSegments().get( 2 ), 640, 700, IncomeDeltaLevel.BEHIND, 1 ); // 200 against 300: 33%
    }

    @Test
    public void theOpponentsLatestEarlierSampleStandsInAndNoneSkipsTheWindow() {
        final List< ResourceSample > own = Arrays.asList( sample( 0, 500, 0, 12 ), sample( 160, 500, 0, 12 ), sample( 320, 500, 0, 12 ),
                sample( 480, 500, 0, 12 ) );
        final List< ResourceSample > opponent = Arrays.asList( sample( 100, 200, 0, 12 ), sample( 400, 500, 0, 12 ) );
        final List< IncomeDeltaLane.Segment > segments = IncomeDeltaLaneBuilder.build( ResourceKind.MINERALS, own, opponent ).getSegments();
        assertEquals( 1, segments.size() ); // the window at 0 has no opponent sample yet
        assertSegment( segments.get( 0 ), 160, 480, IncomeDeltaLevel.FAR_AHEAD, 2 ); // both paired with the sample at 100
        assertEquals( 200, segments.get( 0 ).getWindows().get( 1 ).getOpponentRate() );
    }

    @Test
    public void unknownWorkersStayUnknownAndAWindowOfNoLengthIsSkipped() {
        final List< ResourceSample > own = Arrays.asList( new ResourceSample( 0, 0, 0, 500, 0 ), new ResourceSample( 160, 0, 0, 500, 0 ),
                new ResourceSample( 160, 0, 0, 500, 0 ), new ResourceSample( 320, 0, 0, 500, 0 ) );
        final List< IncomeDeltaLane.Segment > segments = IncomeDeltaLaneBuilder.build( ResourceKind.MINERALS, own, own ).getSegments();
        assertEquals( 1, segments.size() );
        assertSegment( segments.get( 0 ), 0, 320, IncomeDeltaLevel.EVEN, 2 );
        assertNull( segments.get( 0 ).getWindows().get( 0 ).getOwnWorkers() );
    }

    @Test
    public void fewerThanTwoSamplesGiveNoSegments() {
        final List< ResourceSample > none = Collections.emptyList();
        final List< ResourceSample > one = Collections.singletonList( sample( 0, 500, 0, 12 ) );
        assertTrue( IncomeDeltaLaneBuilder.build( ResourceKind.MINERALS, none, one ).getSegments().isEmpty() );
        assertTrue( IncomeDeltaLaneBuilder.build( ResourceKind.MINERALS, one, one ).getSegments().isEmpty() );
        assertTrue( IncomeDeltaLaneBuilder.build( ResourceKind.GAS, Arrays.asList( sample( 0, 1, 1, 1 ), sample( 160, 1, 1, 1 ) ), none )
                .getSegments().isEmpty() );
    }

    private static ResourceSample sample( final int loop, final int mineralsRate, final int gasRate, final int workers ) {
        return new ResourceSample( loop, 0, 0, mineralsRate, gasRate, Integer.valueOf( workers ) );
    }

    private static void assertSegment( final IncomeDeltaLane.Segment segment, final int start, final int end, final IncomeDeltaLevel level,
            final int windows ) {
        assertEquals( start, segment.getStartLoop() );
        assertEquals( end, segment.getEndLoop() );
        assertEquals( level, segment.getLevel() );
        assertEquals( windows, segment.getWindows().size() );
    }
}
