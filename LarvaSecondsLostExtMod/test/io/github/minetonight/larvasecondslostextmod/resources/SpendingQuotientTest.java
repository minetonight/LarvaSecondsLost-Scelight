package io.github.minetonight.larvasecondslostextmod.resources;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

/** E24-S05: the spending quotient is Scelight's (F-7), with minerals-only and gas-only variants and the guards of OQ-4. */
public class SpendingQuotientTest {

    private static ResourceSample sample( final int loop, final int minerals, final int gas, final int mineralsRate, final int gasRate ) {
        return new ResourceSample( loop, minerals, gas, mineralsRate, gasRate );
    }

    /** The formula, checked against hand values: 35 × (0.00137 × 1000 − ln 500) + 240 = 70.43 → 70. */
    @Test
    public void scelightsFormula() {
        assertEquals( 70, SpendingQuotient.scelight( 500, 1000 ) );
        assertEquals( 240, SpendingQuotient.scelight( 1, 0 ) );
        assertEquals( (int) Math.round( 35 * ( 0.00137 * 2200 - Math.log( 700 ) ) + 240 ), SpendingQuotient.scelight( 700, 2200 ) );
        assertEquals( -1, SpendingQuotient.scelight( 0, 1000 ) ); // Scelight's ln 0: the reason for the guard
    }

    /** Integer averages, truncated, before the formula: U = 1001 / 2 = 500, I = 2001 / 2 = 1000. */
    @Test
    public void averagesAreTruncatedIntegers() {
        final SpendingQuotient sq = SpendingQuotient.of( Arrays.asList( sample( 1, 400, 100, 600, 400 ), sample( 160, 401, 100, 601, 400 ) ), 10000 );
        assertEquals( 2, sq.getSampleCount() );
        assertEquals( 500, sq.getValue( ResourceKind.RESOURCES ).getUnspent() );
        assertEquals( 1000, sq.getValue( ResourceKind.RESOURCES ).getIncome() );
        assertEquals( Integer.valueOf( 70 ), sq.get( ResourceKind.RESOURCES ) );
        assertEquals( 400, sq.getValue( ResourceKind.MINERALS ).getUnspent() );
        assertEquals( 600, sq.getValue( ResourceKind.MINERALS ).getIncome() );
        assertEquals( Integer.valueOf( SpendingQuotient.scelight( 400, 600 ) ), sq.get( ResourceKind.MINERALS ) );
        assertEquals( Integer.valueOf( SpendingQuotient.scelight( 100, 400 ) ), sq.get( ResourceKind.GAS ) );
    }

    /** Only the samples before the last command count (Scelight: loop &lt; lastCmdLoop). */
    @Test
    public void samplesStopBeforeTheLastCommand() {
        final List< ResourceSample > samples = Arrays.asList( sample( 1, 100, 0, 500, 0 ), sample( 160, 300, 0, 700, 0 ), sample( 320, 5000, 0, 0, 0 ) );
        final SpendingQuotient sq = SpendingQuotient.of( samples, 320 );
        assertEquals( 2, sq.getSampleCount() );
        assertEquals( 200, sq.getValue( ResourceKind.RESOURCES ).getUnspent() );
        assertEquals( 600, sq.getValue( ResourceKind.RESOURCES ).getIncome() );
        assertEquals( 3, SpendingQuotient.of( samples, 321 ).getSampleCount() );
    }

    /** No sample before the last command (or no command at all, −1): no SQ of any kind. */
    @Test
    public void noSamplesNoSq() {
        assertNull( SpendingQuotient.of( Collections.< ResourceSample >emptyList(), 1000 ).get( ResourceKind.RESOURCES ) );
        final SpendingQuotient none = SpendingQuotient.of( Arrays.asList( sample( 1, 100, 0, 500, 0 ) ), -1 );
        assertEquals( 0, none.getSampleCount() );
        assertNull( none.get( ResourceKind.MINERALS ) );
        assertNull( none.getValue( ResourceKind.GAS ) );
    }

    /** A game without gas income: no gas SQ; the total and the minerals SQ stand. A bank below 1 counts as 1. */
    @Test
    public void noGasIncomeNoGasSq() {
        final List< ResourceSample > samples = new ArrayList<>();
        for ( int i = 0; i < 10; i++ )
            samples.add( sample( 1 + 160 * i, 0, 0, 800, 0 ) );
        final SpendingQuotient sq = SpendingQuotient.of( samples, 5000 );
        assertNull( sq.get( ResourceKind.GAS ) );
        assertEquals( Integer.valueOf( SpendingQuotient.scelight( 1, 800 ) ), sq.get( ResourceKind.MINERALS ) );
        assertEquals( Integer.valueOf( SpendingQuotient.scelight( 1, 800 ) ), sq.get( ResourceKind.RESOURCES ) );
    }
}
