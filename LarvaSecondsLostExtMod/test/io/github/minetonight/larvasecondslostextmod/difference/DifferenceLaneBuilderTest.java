package io.github.minetonight.larvasecondslostextmod.difference;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import io.github.minetonight.larvasecondslostextmod.supply.SupplyUnits;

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
        assertEquals( DifferenceLevel.EVEN, supply.getSegments().get( 0 ).getLevel() );
        assertEquals( 2, supply.getSegments().get( 0 ).getWindows().size() );
        assertEquals( 320, supply.getSegments().get( 0 ).getEndLoop() );
        assertEquals( DifferenceLevel.AHEAD_1, supply.getSegments().get( 1 ).getLevel() );
        assertEquals( DifferenceLevel.AHEAD_2, supply.getSegments().get( 2 ).getLevel() );
        assertSame( opponent.get( 0 ), supply.getSegments().get( 0 ).getWindows().get( 1 ).getOpponent() );

        final DifferenceLane army = DifferenceLaneBuilder.build( DifferenceKind.ARMY_VALUE, own, opponent );
        // 0-320 even, 320-480 +900 (second shade), 480-640 +2,500 (fourth shade)
        assertEquals( Arrays.asList( DifferenceLevel.EVEN, DifferenceLevel.AHEAD_2, DifferenceLevel.AHEAD_4 ), levels( army ) );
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

    private static List< DifferenceLevel > levels( final DifferenceLane lane ) {
        final DifferenceLevel[] levels = new DifferenceLevel[ lane.getSegments().size() ];
        for ( int i = 0; i < levels.length; i++ )
            levels[ i ] = lane.getSegments().get( i ).getLevel();
        return Arrays.asList( levels );
    }

    /** @param army the army's value, minerals only */
    private static GameStateSample sample( final int loop, final int supply, final int army ) {
        return new GameStateSample( loop, supply * SupplyUnits.ONE, ( supply + 8 ) * SupplyUnits.ONE, army, 0 );
    }
}
