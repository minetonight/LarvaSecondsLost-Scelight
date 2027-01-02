package io.github.minetonight.larvasecondslostextmod.difference;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import io.github.minetonight.larvasecondslostextmod.LarvaPlayerResourceSnapshot;
import io.github.minetonight.larvasecondslostextmod.supply.SupplyUnits;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

/** Epic 28: windows on the player's samples, paired with the opponent's latest sample, merged by shade. */
public class DifferenceLaneBuilderTest {

    @Test
    public void windowsPairWithTheOpponentsLatestSampleAndMergeByShade() {
        final List< GameStateSample > own = Arrays.asList( sample( 0, 12, 0 ), sample( 160, 14, 0 ), sample( 320, 40, 1000 ), sample( 480, 60, 3000 ),
                sample( 640, 61, 3000 ) );
        final List< GameStateSample > opponent = Arrays.asList( sample( 0, 12, 0 ), sample( 320, 20, 100 ), sample( 480, 30, 500 ) );
        final DifferenceLane supply = DifferenceLaneBuilder.build( DifferenceKind.SUPPLY, own, opponent );
        assertEquals( 3, supply.getSegments().size() );
        // 0-320 even (12 v 12, 14 v 12), 320-480 +20 (first shade), 480-640 +30 (second shade)
        assertEquals( 0, supply.getSegments().get( 0 ).getStep() );
        assertEquals( 2, supply.getSegments().get( 0 ).getWindows().size() );
        assertEquals( 320, supply.getSegments().get( 0 ).getEndLoop() );
        assertEquals( 1, supply.getSegments().get( 1 ).getStep() );
        assertEquals( 2, supply.getSegments().get( 2 ).getStep() );
        assertSame( opponent.get( 0 ), supply.getSegments().get( 0 ).getWindows().get( 1 ).getOpponent() );

        final DifferenceLane army = DifferenceLaneBuilder.build( DifferenceKind.ARMY_VALUE, own, opponent );
        // 0-320 even, 320-480 +900 (second shade), 480-640 +2,500 (fourth shade)
        assertEquals( Arrays.asList( 0, 2, 4 ), steps( army ) );
        assertEquals( 2500, army.getSegments().get( 2 ).getWindows().get( 0 ).getGap() );
    }

    @Test
    public void windowsBeforeTheOpponentsFirstSampleAreSkipped() {
        final List< GameStateSample > own = Arrays.asList( sample( 0, 12, 0 ), sample( 160, 13, 0 ), sample( 320, 14, 0 ) );
        final DifferenceLane lane = DifferenceLaneBuilder.build( DifferenceKind.SUPPLY, own, Collections.singletonList( sample( 160, 12, 0 ) ) );
        assertEquals( 1, lane.getSegments().size() );
        assertEquals( 160, lane.getSegments().get( 0 ).getStartLoop() );
        assertTrue( DifferenceLaneBuilder.build( DifferenceKind.SUPPLY, own, Collections.< GameStateSample >emptyList() ).getSegments().isEmpty() );
    }

    /** Epic 36: the losses lane, mirrored for the two players; a missing or negative value counts as 0. */
    @Test
    public void armyLossesMirrorAndKnowTheSamplesAtTheWindowsEnd() {
        final List< GameStateSample > a = Arrays.asList( lost( 0, 0, 0 ), lost( 160, 500, 100 ), lost( 320, 3000, 1500 ), lost( 400, 3000, 1500 ) );
        final List< GameStateSample > b = Arrays.asList( lost( 0, -350, -375 ), lost( 160, -50, 0 ), lost( 320, 300, 0 ) );
        final DifferenceLane ofA = DifferenceLaneBuilder.build( DifferenceKind.ARMY_LOSSES, a, b );
        final DifferenceLane ofB = DifferenceLaneBuilder.build( DifferenceKind.ARMY_LOSSES, b, a );
        // A has lost 0, 600 and 4,200 more; B has no window from 320 on, its last sample opens none
        assertEquals( Arrays.asList( 0, -1, -4 ), steps( ofA ) );
        assertEquals( Arrays.asList( 0, 1 ), steps( ofB ) );
        assertEquals( 600, ofA.getSegments().get( 1 ).getWindows().get( 0 ).getGap() );
        assertEquals( -600, ofB.getSegments().get( 1 ).getWindows().get( 0 ).getGap() );

        final DifferenceLane.Window fight = ofA.getSegments().get( 1 ).getWindows().get( 0 );
        assertSame( a.get( 2 ), fight.getOwnEnd() );
        assertSame( b.get( 2 ), fight.getOpponentEnd() );
        // the opponent's samples stop at 320: its latest one counts
        assertSame( b.get( 2 ), ofA.getSegments().get( 2 ).getWindows().get( 0 ).getOpponentEnd() );
        assertEquals( 0, b.get( 0 ).getArmyLost() );
    }

    @Test
    public void samplesTakeTheArmyLostFromTheSnapshots() {
        final List< GameStateSample > samples = GameStateSample.fromSnapshots( Arrays.asList(
                new LarvaPlayerResourceSnapshot( "A", 0, "", 50, 0, 0, 0, 12, 0, 0, 100, 0 ),
                new LarvaPlayerResourceSnapshot( "A", 160, "", 50, 0, 0, 0, 12, 0, 0, 100, 0, 8775, 2825 ) ) );
        assertEquals( 0, samples.get( 0 ).getArmyLost() );
        assertEquals( 8775, samples.get( 1 ).getArmyMineralsLost() );
        assertEquals( 2825, samples.get( 1 ).getArmyGasLost() );
        assertEquals( 11600, DifferenceKind.ARMY_LOSSES.value( samples.get( 1 ) ) );
    }

    private static List< Integer > steps( final DifferenceLane lane ) {
        final List< Integer > steps = new ArrayList<>();
        for ( final DifferenceLane.Segment segment : lane.getSegments() )
            steps.add( Integer.valueOf( segment.getStep() ) );
        return steps;
    }

    private static GameStateSample lost( final int loop, final int minerals, final int gas ) {
        return new GameStateSample( loop, 0, 0, 0, 0, minerals, gas );
    }

    /** @param army the army's value, minerals only */
    private static GameStateSample sample( final int loop, final int supply, final int army ) {
        return new GameStateSample( loop, supply * SupplyUnits.ONE, ( supply + 8 ) * SupplyUnits.ONE, army, 0, 0, 0 );
    }
}
