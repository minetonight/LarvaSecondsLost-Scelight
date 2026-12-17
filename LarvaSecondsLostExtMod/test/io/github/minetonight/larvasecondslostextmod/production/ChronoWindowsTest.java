package io.github.minetonight.larvasecondslostextmod.production;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

import java.util.Arrays;
import java.util.Collections;

import org.junit.Test;

/** Chrono windows and the casts that made them (the stripe's hover text names them). Synthetic casts, 448-loop boosts. */
public class ChronoWindowsTest {

    @Test
    public void aCastOnABoostedBuildingExtendsTheWindowAndBothCastsAreKept() {
        final ChronoWindows chrono = ChronoWindows.of( Arrays.asList( new int[] { 3200, 7 }, new int[] { 1000, 7 }, new int[] { 1200, 7 },
                new int[] { 1100, 9 } ), 448, 1.5d );
        assertEquals( 2, chrono.windowsOf( 7 ).size() );
        assertArrayEquals( new int[] { 1000, 1648 }, chrono.windowsOf( 7 ).get( 0 ) );
        assertArrayEquals( new int[] { 3200, 3648 }, chrono.windowsOf( 7 ).get( 1 ) );
        assertEquals( Arrays.asList( Integer.valueOf( 1000 ), Integer.valueOf( 1200 ) ), chrono.castsWithin( 7, 1000, 1648 ) );
        assertEquals( Arrays.asList( Integer.valueOf( 3200 ) ), chrono.castsWithin( 7, 3200, 3648 ) );
        assertEquals( Arrays.asList( Integer.valueOf( 1100 ) ), chrono.castsWithin( 9, 0, 5000 ) );
        assertEquals( Collections.< Integer >emptyList(), chrono.castsWithin( 8, 0, 5000 ) );
        assertEquals( Collections.< Integer >emptyList(), ChronoWindows.none().castsWithin( 7, 0, 5000 ) );
    }
}
