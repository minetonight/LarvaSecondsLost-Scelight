package io.github.minetonight.larvasecondslostextmod.difference;

import static org.junit.Assert.assertEquals;

import io.github.minetonight.larvasecondslostextmod.supply.SupplyUnits;

import java.util.HashSet;
import java.util.Set;

import org.junit.Test;

/** Epic 28 (D-11, D-12) and Epic 36 (D-04, D-05): the maintainer's limits, each inclusive, mirrored for the two players. */
public class DifferenceKindTest {

    @Test
    public void supplyStepsAt10_20_35_50() {
        final DifferenceKind kind = DifferenceKind.SUPPLY;
        final int one = SupplyUnits.ONE;
        assertEquals( 4, kind.getSteps() );
        assertEquals( 0, kind.step( 0 ) );
        assertEquals( 0, kind.step( 10 * one ) );
        assertEquals( 1, kind.step( 10 * one + one / 2 ) );
        assertEquals( 1, kind.step( 20 * one ) );
        assertEquals( 2, kind.step( 21 * one ) );
        assertEquals( 2, kind.step( 35 * one ) );
        assertEquals( 3, kind.step( 50 * one ) );
        assertEquals( 4, kind.step( 51 * one ) );
        assertEquals( -1, kind.step( -11 * one ) );
        assertEquals( -4, kind.step( -120 * one ) );
    }

    @Test
    public void armyValueStepsAsTheResourceHeatMap() {
        final DifferenceKind kind = DifferenceKind.ARMY_VALUE;
        assertEquals( 4, kind.getSteps() );
        assertEquals( 0, kind.step( 300 ) );
        assertEquals( 0, kind.step( -300 ) );
        assertEquals( 1, kind.step( 301 ) );
        assertEquals( -1, kind.step( -600 ) );
        assertEquals( -2, kind.step( -900 ) );
        assertEquals( 3, kind.step( 2000 ) );
        assertEquals( 4, kind.step( 2001 ) );
        assertEquals( -4, kind.step( -9000 ) );
    }

    /** Losing more is the worse side: a positive gap gives a negative shade. */
    @Test
    public void armyLossesHaveTenStepsAndLessIsBetter() {
        final DifferenceKind kind = DifferenceKind.ARMY_LOSSES;
        final int[] limits = { 500, 1000, 2000, 4000, 6000, 8000, 10000, 12000, 14000, 16000 };
        assertEquals( limits.length, kind.getSteps() );
        assertEquals( 0, kind.step( 0 ) );
        for ( int i = 0; i < limits.length; i++ ) {
            assertEquals( "lost " + limits[ i ] + " more", -i, kind.step( limits[ i ] ) );
            assertEquals( "lost " + limits[ i ] + " less", i, kind.step( -limits[ i ] ) );
            assertEquals( "lost " + ( limits[ i ] + 1 ) + " more", -i - 1, kind.step( limits[ i ] + 1 ) );
            assertEquals( "lost " + ( limits[ i ] + 1 ) + " less", i + 1, kind.step( -limits[ i ] - 1 ) );
        }
        assertEquals( -10, kind.step( 80000 ) );
    }

    /** A narrow label column shows the short title alone, so the army lanes must not share one. */
    @Test
    public void shortTitlesDiffer() {
        final Set< String > titles = new HashSet<>();
        for ( final DifferenceKind kind : DifferenceKind.values() )
            titles.add( kind.getShortTitle() );
        assertEquals( DifferenceKind.values().length, titles.size() );
    }
}
