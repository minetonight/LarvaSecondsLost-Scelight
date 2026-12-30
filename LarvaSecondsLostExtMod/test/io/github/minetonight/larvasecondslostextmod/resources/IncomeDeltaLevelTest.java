package io.github.minetonight.larvasecondslostextmod.resources;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Epic 28 (E28-S01): the shades' limits as shares of the higher income, the one-worker floor, the gap in percent. */
public class IncomeDeltaLevelTest {

    @Test
    public void limitsAreSharesOfTheHigherIncomeInclusive() {
        assertEquals( IncomeDeltaLevel.EVEN, IncomeDeltaLevel.of( 1000, 901 ) ); // 9.9%
        assertEquals( IncomeDeltaLevel.SLIGHTLY_AHEAD, IncomeDeltaLevel.of( 1000, 900 ) ); // 10%
        assertEquals( IncomeDeltaLevel.SLIGHTLY_AHEAD, IncomeDeltaLevel.of( 1000, 751 ) );
        assertEquals( IncomeDeltaLevel.AHEAD, IncomeDeltaLevel.of( 1000, 750 ) ); // 25%
        assertEquals( IncomeDeltaLevel.AHEAD, IncomeDeltaLevel.of( 1000, 501 ) );
        assertEquals( IncomeDeltaLevel.FAR_AHEAD, IncomeDeltaLevel.of( 1000, 500 ) ); // 50%: twice the opponent's
        assertEquals( IncomeDeltaLevel.FAR_AHEAD, IncomeDeltaLevel.of( 100, 0 ) );
    }

    @Test
    public void theOpponentSeesTheMirroredShade() {
        final int[][] pairs = { { 1000, 900 }, { 1000, 750 }, { 1000, 500 }, { 1000, 950 }, { 2410, 2090 } };
        for ( final int[] pair : pairs ) {
            final IncomeDeltaLevel own = IncomeDeltaLevel.of( pair[ 0 ], pair[ 1 ] );
            final IncomeDeltaLevel opponent = IncomeDeltaLevel.of( pair[ 1 ], pair[ 0 ] );
            assertEquals( IncomeDeltaLevel.values().length - 1 - own.ordinal(), opponent.ordinal() );
        }
        assertEquals( IncomeDeltaLevel.FAR_BEHIND, IncomeDeltaLevel.of( 500, 1000 ) );
        assertEquals( IncomeDeltaLevel.BEHIND, IncomeDeltaLevel.of( 750, 1000 ) );
        assertEquals( IncomeDeltaLevel.SLIGHTLY_BEHIND, IncomeDeltaLevel.of( 900, 1000 ) );
    }

    @Test
    public void aGapUnderOneWorkersIncomeIsEven() {
        assertEquals( IncomeDeltaLevel.EVEN, IncomeDeltaLevel.of( 0, 0 ) );
        assertEquals( IncomeDeltaLevel.EVEN, IncomeDeltaLevel.of( 0, 59 ) ); // 100% of the higher, but less than a worker
        assertEquals( IncomeDeltaLevel.EVEN, IncomeDeltaLevel.of( 300, 242 ) ); // 19%, 58 per minute
        assertEquals( IncomeDeltaLevel.SLIGHTLY_AHEAD, IncomeDeltaLevel.of( 300, 240 ) ); // 20%, 60 per minute
        assertEquals( IncomeDeltaLevel.FAR_BEHIND, IncomeDeltaLevel.of( 0, 60 ) );
    }

    @Test
    public void percentOfOpponentIsSignedAndAsymmetric() {
        assertEquals( Integer.valueOf( 15 ), IncomeDeltaLevel.percentOfOpponent( 2410, 2090 ) );
        assertEquals( Integer.valueOf( -13 ), IncomeDeltaLevel.percentOfOpponent( 2090, 2410 ) );
        assertEquals( Integer.valueOf( 100 ), IncomeDeltaLevel.percentOfOpponent( 600, 300 ) ); // twice the opponent's
        assertEquals( Integer.valueOf( -50 ), IncomeDeltaLevel.percentOfOpponent( 300, 600 ) ); // half of it
        assertEquals( Integer.valueOf( -13 ), IncomeDeltaLevel.percentOfOpponent( 875, 1000 ) ); // -12.5, away from zero
        assertEquals( Integer.valueOf( 0 ), IncomeDeltaLevel.percentOfOpponent( 500, 500 ) );
        assertEquals( Integer.valueOf( -100 ), IncomeDeltaLevel.percentOfOpponent( 0, 80 ) );
        assertNull( IncomeDeltaLevel.percentOfOpponent( 80, 0 ) );
        assertNull( IncomeDeltaLevel.percentOfOpponent( 0, 0 ) );
    }

    @Test
    public void onlyEvenHasNoFill() {
        for ( final IncomeDeltaLevel level : IncomeDeltaLevel.values() )
            if ( level == IncomeDeltaLevel.EVEN )
                assertFalse( level.isFilled() );
            else
                assertTrue( level.isFilled() );
    }
}
