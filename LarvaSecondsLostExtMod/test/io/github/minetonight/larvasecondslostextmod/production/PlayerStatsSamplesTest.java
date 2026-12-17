package io.github.minetonight.larvasecondslostextmod.production;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.util.Arrays;

import org.junit.Test;

/** Income, unspent resources and army supply from {@code PlayerStats} samples (E23-S26). */
public class PlayerStatsSamplesTest {

    private static final double E = 1e-9d;

    private static PlayerStatsSamples.Sample sample( final int loop, final int minerals, final int gas, final int mineralsRate, final int gasRate,
            final int food, final int workers ) {
        return new PlayerStatsSamples.Sample( loop, minerals, gas, mineralsRate, gasRate, food * 4096, workers );
    }

    private static PlayerStatsSamples samples() {
        // Rates per game minute (1,344 loops): 0 at loop 0, 1,000 + 344 at 1,344, the same at 2,688.
        return new PlayerStatsSamples( Arrays.asList( sample( 0, 50, 0, 0, 0, 12, 12 ), sample( 1344, 150, 50, 1000, 344, 20, 16 ),
                sample( 2688, 250, 100, 1000, 344, 30, 20 ) ) );
    }

    @Test
    public void incomeIntegratesTheRatesPerGameMinute() {
        // First minute: the rate rises linearly from 0 to 1,344, so 672; second minute: 1,344.
        assertEquals( 672d + 1344d, samples().incomeIn( 0, 2688 ).doubleValue(), E );
        // Second half of the first minute: from 672 to 1,344, half a minute.
        assertEquals( 504d, samples().incomeIn( 672, 1344 ).doubleValue(), E );
        assertEquals( 2016d / 2, samples().incomePerMinuteIn( 0, 5000 ).doubleValue(), E );
    }

    @Test
    public void unspentIsTheMeanBankOfTheSamplesInside() {
        assertEquals( ( 50d + 200 + 350 ) / 3, samples().meanUnspentIn( 0, 3000 ).doubleValue(), E );
        assertEquals( 200d, samples().meanUnspentIn( 1000, 2000 ).doubleValue(), E );
        assertNull( samples().meanUnspentIn( 3000, 4000 ) );
    }

    @Test
    public void armySupplyIsFoodUsedMinusWorkers() {
        assertEquals( Integer.valueOf( 4 * 4096 ), samples().armySupplyAt( 2000 ) );
        assertEquals( Integer.valueOf( 10 * 4096 ), samples().armySupplyAt( 2688 ) );
        // More than a sample interval after the last sample: the game ended.
        assertNull( samples().armySupplyAt( 2688 + 1344 ) );
    }

    @Test
    public void noSamplesGiveNull() {
        assertNull( PlayerStatsSamples.none().incomeIn( 0, 1000 ) );
        assertNull( PlayerStatsSamples.none().incomePerMinuteIn( 0, 1000 ) );
        assertNull( PlayerStatsSamples.none().meanUnspentIn( 0, 1000 ) );
        assertNull( PlayerStatsSamples.none().armySupplyAt( 1000 ) );
    }
}
