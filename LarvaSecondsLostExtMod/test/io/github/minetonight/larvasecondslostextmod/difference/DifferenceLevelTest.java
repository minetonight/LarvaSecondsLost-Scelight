package io.github.minetonight.larvasecondslostextmod.difference;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import io.github.minetonight.larvasecondslostextmod.supply.SupplyUnits;

import org.junit.Test;

/** Epic 28 (D-11, D-12): the maintainer's limits, each inclusive, mirrored for the two players. */
public class DifferenceLevelTest {

    @Test
    public void supplyStepsAt10_20_35_50() {
        final DifferenceKind kind = DifferenceKind.SUPPLY;
        final int one = SupplyUnits.ONE;
        assertEquals( DifferenceLevel.EVEN, kind.level( 0 ) );
        assertEquals( DifferenceLevel.EVEN, kind.level( 10 * one ) );
        assertEquals( DifferenceLevel.AHEAD_1, kind.level( 10 * one + one / 2 ) );
        assertEquals( DifferenceLevel.AHEAD_1, kind.level( 20 * one ) );
        assertEquals( DifferenceLevel.AHEAD_2, kind.level( 21 * one ) );
        assertEquals( DifferenceLevel.AHEAD_2, kind.level( 35 * one ) );
        assertEquals( DifferenceLevel.AHEAD_3, kind.level( 50 * one ) );
        assertEquals( DifferenceLevel.AHEAD_4, kind.level( 51 * one ) );
        assertEquals( DifferenceLevel.BEHIND_1, kind.level( -11 * one ) );
        assertEquals( DifferenceLevel.BEHIND_4, kind.level( -120 * one ) );
    }

    @Test
    public void armyValueStepsAsTheResourceHeatMap() {
        final DifferenceKind kind = DifferenceKind.ARMY_VALUE;
        assertEquals( DifferenceLevel.EVEN, kind.level( 300 ) );
        assertEquals( DifferenceLevel.EVEN, kind.level( -300 ) );
        assertEquals( DifferenceLevel.AHEAD_1, kind.level( 301 ) );
        assertEquals( DifferenceLevel.BEHIND_1, kind.level( -600 ) );
        assertEquals( DifferenceLevel.BEHIND_2, kind.level( -900 ) );
        assertEquals( DifferenceLevel.AHEAD_3, kind.level( 2000 ) );
        assertEquals( DifferenceLevel.AHEAD_4, kind.level( 2001 ) );
        assertEquals( DifferenceLevel.BEHIND_4, kind.level( -9000 ) );
    }

    @Test
    public void onlyEvenIsUnfilled() {
        for ( final DifferenceLevel level : DifferenceLevel.values() )
            assertEquals( level != DifferenceLevel.EVEN, level.isFilled() );
        assertFalse( DifferenceLevel.EVEN.isFilled() );
        assertTrue( DifferenceLevel.BEHIND_4.isFilled() );
    }

    @Test( expected = IllegalArgumentException.class )
    public void fourLimitsAreRequired() {
        DifferenceLevel.of( 5, new int[] { 1, 2, 3 } );
    }
}
