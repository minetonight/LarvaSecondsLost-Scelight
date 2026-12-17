package io.github.minetonight.larvasecondslostextmod.rhythm;

import static io.github.minetonight.larvasecondslostextmod.rhythm.RhythmTestData.life;
import static io.github.minetonight.larvasecondslostextmod.rhythm.RhythmTestData.lives;
import static io.github.minetonight.larvasecondslostextmod.rhythm.RhythmTestData.phases;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import io.github.minetonight.larvasecondslostextmod.LarvaGamePhase;

import java.util.Arrays;
import java.util.Collections;
import java.util.Map;

import org.junit.Test;

/** E22-S04: larva waits and the phase stats. */
public class LarvaWaitAndStatsTest {

    @Test
    public void waitsGoToThePhaseOfBirth() {
        final PlayerLarvaLives lives = lives( life( 900, 1100, 'E' ), life( 1000, 1000, 'E' ), life( 1200, 1500, 'D' ), life( 1300, 2000, 'A' ) );
        final Map< LarvaGamePhase, LarvaWaitCalculator.PhaseWaits > waits = LarvaWaitCalculator.waitsByPhase( lives.getLives(),
                phases( 2000, 0, 1000 ) );
        assertEquals( Arrays.asList( Integer.valueOf( 200 ) ), waits.get( LarvaGamePhase.EARLY ).getWaits() ); // born Early, used in Mid
        assertEquals( Arrays.asList( Integer.valueOf( 0 ) ), waits.get( LarvaGamePhase.MID ).getWaits() ); // a wait of 0
        assertEquals( 2, waits.get( LarvaGamePhase.MID ).getUnused() ); // died and alive: unused, not in the mean
    }

    @Test
    public void statsMeansMediansAndShares() {
        final SpendingGap kept1 = gap( 300, SpendingGap.Reason.KEPT );
        final SpendingGap kept2 = gap( 500, SpendingGap.Reason.KEPT );
        final SpendingGap out = gap( 1000, SpendingGap.Reason.NO_LARVA );
        // 224 loops = 10 s exactly: not over 10 s; 225 is
        final RhythmPhaseStats stats = RhythmPhaseStats.of( LarvaGamePhase.MID, 4, Arrays.asList( kept1, kept2, out ),
                Arrays.asList( Integer.valueOf( 224 ), Integer.valueOf( 225 ), Integer.valueOf( 10 ), Integer.valueOf( 400 ) ), 3 );
        assertEquals( 400.0, stats.getSpendingGapLoops().doubleValue(), 1e-9 );
        assertEquals( 2, stats.getKeptGaps() );
        assertEquals( 3, stats.getAllGaps() );
        assertEquals( 500.0, stats.getAllGapMedianLoops(), 1e-9 );
        assertEquals( 214.75, stats.getLarvaWaitLoops().doubleValue(), 1e-9 );
        assertEquals( 224.5, stats.getWaitMedianLoops(), 1e-9 ); // even count: mean of the middle two
        assertEquals( 3, stats.getWaitedOver( 0 ) ); // > 5 s (112 loops)
        assertEquals( 2, stats.getWaitedOver( 1 ) ); // > 10 s
        assertEquals( 1, stats.getWaitedOver( 2 ) ); // > 15 s (336 loops)
        assertEquals( 3, stats.getUnusedLarva() );
        assertEquals( 4, stats.getRounds() );
    }

    @Test
    public void emptyPhaseHasNoValues() {
        final RhythmPhaseStats stats = RhythmPhaseStats.of( LarvaGamePhase.END, 1, Collections.< SpendingGap >emptyList(),
                Collections.< Integer >emptyList(), 0 );
        assertNull( stats.getSpendingGapLoops() );
        assertNull( stats.getLarvaWaitLoops() );
        assertEquals( -1.0, stats.getAllGapMedianLoops(), 1e-9 );
    }

    private static SpendingGap gap( final int length, final SpendingGap.Reason reason ) {
        return new SpendingGap( 0, 0, length, 0, 0, reason == SpendingGap.Reason.KEPT ? 0 : length, reason, LarvaGamePhase.MID );
    }
}
