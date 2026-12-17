package io.github.minetonight.larvasecondslostextmod.production;

import static org.junit.Assert.assertEquals;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

/** The group bar (OR of busy) and the all-idle time (E23-S10, OQ-13). */
public class GroupTimelineTest {

    private static final List< int[] > NONE = Collections.emptyList();

    private static StructureTimeline slot( final int tag, final int start, final int end, final List< int[] > producing, final List< int[] > flying ) {
        return StructureTimeline.build( tag, ProductionGroup.BARRACKS, ProductionInterval.MAIN_SLOT, Arrays.asList( new int[] { start, end } ),
                producing, NONE, flying, NONE );
    }

    @Test
    public void oneBuildingBusyKeepsTheBarOnAndNothingAllIdle() {
        final GroupTimeline group = GroupTimeline.of( ProductionGroup.BARRACKS, Arrays.asList(
                slot( 1, 1000, 9000, Arrays.asList( new int[] { 2000, 3000 } ), NONE ), slot( 2, 1000, 9000, NONE, NONE ) ) );
        assertEquals( 1000, group.busyLoopsIn( 2000, 3000 ) );
        assertEquals( 0, group.allIdleLoopsIn( 2000, 3000 ) );
    }

    @Test
    public void bothIdleIsAllIdle() {
        final GroupTimeline group = GroupTimeline.of( ProductionGroup.BARRACKS, Arrays.asList(
                slot( 1, 1000, 9000, Arrays.asList( new int[] { 2000, 3000 } ), NONE ), slot( 2, 1000, 9000, NONE, NONE ) ) );
        assertEquals( 1000, group.allIdleLoopsIn( 3000, 4000 ) );
        assertEquals( 8000 - 1000, group.allIdleLoopsIn( 0, 9000 ) );
        assertEquals( 8000, group.availableLoopsIn( 0, 9000 ) );
    }

    @Test
    public void handOffBetweenBuildingsKeepsTheBarOn() {
        final GroupTimeline group = GroupTimeline.of( ProductionGroup.BARRACKS, Arrays.asList(
                slot( 1, 1000, 9000, Arrays.asList( new int[] { 2000, 3000 } ), NONE ),
                slot( 2, 1000, 9000, Arrays.asList( new int[] { 3000, 4000 } ), NONE ) ) );
        assertEquals( 1, group.getBusySpans().size() );
        assertEquals( 2000, group.getBusySpans().get( 0 )[ 0 ] );
        assertEquals( 4000, group.getBusySpans().get( 0 )[ 1 ] );
    }

    @Test
    public void aFlyingBuildingIsNotAvailableButTheOtherStillCanBeAllIdle() {
        final GroupTimeline group = GroupTimeline.of( ProductionGroup.BARRACKS, Arrays.asList(
                slot( 1, 1000, 9000, NONE, Arrays.asList( new int[] { 2000, 3000 } ) ), slot( 2, 1000, 9000, NONE, NONE ) ) );
        assertEquals( 1000, group.allIdleLoopsIn( 2000, 3000 ) );
        // With the second building gone, the flying one leaves the group without an available building.
        final GroupTimeline alone = GroupTimeline.of( ProductionGroup.BARRACKS, Arrays.asList(
                slot( 1, 1000, 9000, NONE, Arrays.asList( new int[] { 2000, 3000 } ) ) ) );
        assertEquals( 0, alone.availableLoopsIn( 2000, 3000 ) );
    }
}
