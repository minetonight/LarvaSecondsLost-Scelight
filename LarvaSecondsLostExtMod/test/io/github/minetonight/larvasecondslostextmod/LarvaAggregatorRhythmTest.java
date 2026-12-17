package io.github.minetonight.larvasecondslostextmod;

import static io.github.minetonight.larvasecondslostextmod.LarvaTestFixtures.game;
import static io.github.minetonight.larvasecondslostextmod.LarvaTestFixtures.player;
import static io.github.minetonight.larvasecondslostextmod.LarvaTestFixtures.summaryOf;
import static io.github.minetonight.larvasecondslostextmod.LarvaTestFixtures.tracked;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import io.github.minetonight.larvasecondslostextmod.rhythm.RhythmPhaseStats;
import io.github.minetonight.larvasecondslostextmod.rhythm.SpendingGap;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.junit.Test;

/** E22-S12: the spending rhythm is pooled over the games (summed loops over summed counts), as the larva rows. */
public class LarvaAggregatorRhythmTest {

    private static Map< LarvaGamePhase, RhythmPhaseStats > mid( final int rounds, final int[] keptGaps, final Integer... waits ) {
        final List< SpendingGap > gaps = new ArrayList<>();
        for ( final int gap : keptGaps )
            gaps.add( new SpendingGap( 0, 0, gap, 0, 0, 0, SpendingGap.Reason.KEPT, LarvaGamePhase.MID ) );
        gaps.add( new SpendingGap( 0, 0, 5000, 5000, 0, 5000, SpendingGap.Reason.NO_LARVA, LarvaGamePhase.MID ) ); // left out: not pooled
        final Map< LarvaGamePhase, RhythmPhaseStats > stats = new EnumMap<>( LarvaGamePhase.class );
        stats.put( LarvaGamePhase.MID, RhythmPhaseStats.of( LarvaGamePhase.MID, rounds, gaps, Arrays.asList( waits ), 0 ) );
        return stats;
    }

    @Test
    public void gapsAndWaitsArePooledOverGames() {
        // game 1: kept gaps 200 and 400; game 2: one kept gap 300 -> pooled (200 + 400 + 300) / 3 = 300 loops = 13.4 s
        final LarvaAggregationPlayerRecord one = player( "A", LarvaMatchupBucket.ZVT ).rhythmStats( mid( 10, new int[] { 200, 400 }, 100, 300 ) ).build();
        final LarvaAggregationPlayerRecord two = player( "A", LarvaMatchupBucket.ZVT ).rhythmStats( mid( 21, new int[] { 300 }, 200 ) ).build();
        final LarvaAggregationResult result = new LarvaAggregator().aggregate( Arrays.asList( game( 1, one ), game( 2, two ) ),
                Arrays.asList( tracked( "A", 2 ) ), summaryOf( 2 ) );
        final LarvaAggregatedPhaseCell cell = result.getPlayers().get( 0 ).getPhaseCell( LarvaMatchupBucket.ALL, LarvaGamePhase.MID );
        assertEquals( 300.0, cell.getSpendingGapLoops().doubleValue(), 1e-9 );
        assertEquals( 15.5, cell.getMeanRounds().doubleValue(), 1e-9 );
        assertEquals( "13.4 (16)", cell.getSpendingGapText() ); // mean rounds 15.5 rounds half up to 16
        assertEquals( 200.0, cell.getLarvaWaitLoops().doubleValue(), 1e-9 ); // (100 + 300 + 200) / 3
        assertEquals( "8.9", cell.getLarvaWaitText() );
        final LarvaAggregatedPhaseCell early = result.getPlayers().get( 0 ).getPhaseCell( LarvaMatchupBucket.ALL, LarvaGamePhase.EARLY );
        assertNull( early.getSpendingGapLoops() );
        assertEquals( "n/a", early.getSpendingGapText() );
        assertEquals( "n/a", early.getLarvaWaitText() );
        assertNull( early.getSpendingGapRanking() );
    }

    @Test
    public void recordsWithoutRhythmGiveNotAvailable() {
        final LarvaAggregationPlayerRecord plain = player( "A", LarvaMatchupBucket.ZVP )
                .rhythmStats( Collections.< LarvaGamePhase, RhythmPhaseStats >emptyMap() ).build();
        final LarvaAggregationResult result = new LarvaAggregator().aggregate( Arrays.asList( game( 1, plain ) ), Arrays.asList( tracked( "A", 1 ) ),
                summaryOf( 1 ) );
        assertEquals( "n/a", result.getPlayers().get( 0 ).getPhaseCell( LarvaMatchupBucket.ZVP, LarvaGamePhase.MID ).getSpendingGapText() );
    }
}
