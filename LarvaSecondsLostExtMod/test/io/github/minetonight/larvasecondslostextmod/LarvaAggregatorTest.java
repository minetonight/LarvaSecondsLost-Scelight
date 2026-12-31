package io.github.minetonight.larvasecondslostextmod;

import static io.github.minetonight.larvasecondslostextmod.LarvaTestFixtures.DAY_MS;
import static io.github.minetonight.larvasecondslostextmod.LarvaTestFixtures.game;
import static io.github.minetonight.larvasecondslostextmod.LarvaTestFixtures.player;
import static io.github.minetonight.larvasecondslostextmod.LarvaTestFixtures.stats;
import static io.github.minetonight.larvasecondslostextmod.LarvaTestFixtures.summaryOf;
import static io.github.minetonight.larvasecondslostextmod.LarvaTestFixtures.terranProtoss;
import static io.github.minetonight.larvasecondslostextmod.LarvaTestFixtures.tracked;
import static io.github.minetonight.larvasecondslostextmod.LarvaTestFixtures.versusZerg;
import static io.github.minetonight.larvasecondslostextmod.LarvaTestFixtures.withEnd;
import static io.github.minetonight.larvasecondslostextmod.LarvaTestFixtures.withMilestone;
import static io.github.minetonight.larvasecondslostextmod.LarvaTestFixtures.withStats;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import io.github.minetonight.larvasecondslostextmod.LarvaProductionBenchmarkRatingFormatter.Metric;
import io.github.minetonight.larvasecondslostextmod.production.PlayerSkillMetrics;
import io.github.minetonight.larvasecondslostextmod.production.ProductionGameSums;
import io.github.minetonight.larvasecondslostextmod.production.ProductionTestSums;
import io.github.minetonight.larvasecondslostextmod.production.WindowSums;

import org.junit.Test;

/**
 * Aggregation engine (E17-S11). Synthetic records only.
 *
 * <h3>Worked example for sign-off (checkpoint "aggregation numbers signed off")</h3>
 * <p>Tracked player {@code A}, EARLY phase, three eligible games. Rate = count * 1344 / hatchery-eligible loops
 * (1344 = 60 s * 22.4 loops/s, a game clock minute), uptime = active * 100 / eligible loops. Counts are summed first, then divided
 * (D-1, D-2). Until 2026-11-26 a minute was 960 loops (Normal-speed seconds); the hatchery loops below are 1.4 times the signed-off
 * ones, so every rate is unchanged.</p>
 * <pre>
 * game  matchup  missed  missedInject  spawned  hatchLoops  injElig  injActive  EARLY length  100 supply
 * g1    ZvP      10      4             48      13440        8000     6000       300 000 ms    400 000 ms
 * g2    ZvT       5      1             20       2688        1000     1000       120 000 ms    (not reached)
 * g3    ZvZ       3      1              8        672         200      100        61 000 ms    500 001 ms
 *
 * ZvP : missed 10*1344/13440 = 1.00   spawned 48*1344/13440 = 4.80   missedInject 0.40   uptime 6000*100/8000 = 75.00 %
 * ZvT : missed  5*1344/2688  = 2.50   spawned 20*1344/2688  = 10.00  missedInject 0.50   uptime 100.00 %
 * ZvZ : missed  3*1344/672   = 6.00   spawned  8*1344/672   = 16.00  missedInject 2.00   uptime 50.00 %
 *
 * ALL : missed 18, missedInject 6, spawned 76, loops 16800, injElig 9200, injActive 7100
 *       missed 18*1344/16800 = 1.44   spawned 76*1344/16800 = 6.08   missedInject 6*1344/16800 = 0.48
 *       uptime 7100*100/9200 = 77.1739 %
 *       (the mean of the three bucket missed rates would be (1.00+2.50+6.00)/3 = 3.1667, which is wrong on purpose)
 *       EARLY length: (300000+120000+61000)/3 = 160 333.33 -> 160 333 ms, 3/3
 *       100 supply: (400000+500001)/2 = 450 000.5 -> 450 001 ms (half-up), 2/3
 * </pre>
 */
public class LarvaAggregatorTest {

    private static final double EPS = 0.005d;

    private static final LarvaGamePhase EARLY = LarvaGamePhase.EARLY;

    private final LarvaAggregator aggregator = new LarvaAggregator();

    private static LarvaAggregationPlayerRecord early( final LarvaMatchupBucket matchup, final int missed, final int missedInject,
            final int spawned, final long loops, final long injElig, final long injActive ) {
        return withStats( player( "A", matchup ), stats( EARLY, missed, missedInject, spawned, loops, injElig, injActive ) ).build();
    }

    private LarvaAggregationResult.PlayerResult run( final List< LarvaAggregationGameRecord > games, final String... trackedNames ) {
        final List< LarvaTrackedPlayer > tracked = new ArrayList<>();
        for ( final String name : trackedNames )
            tracked.add( tracked( name, games.size() ) );
        return aggregator.aggregate( games, tracked, summaryOf( games.size() ) ).getPlayers().get( 0 );
    }

    private static List< LarvaAggregationGameRecord > workedExampleGames() {
        final LarvaAggregationPlayerRecord.Builder g1 = withStats( player( "A", LarvaMatchupBucket.ZVP ),
                stats( EARLY, 10, 4, 48, 13440, 8000, 6000 ) );
        withEnd( g1, EARLY, 300000 );
        withMilestone( g1, LarvaMilestone.SUPPLY_100, 9000 );
        final LarvaAggregationPlayerRecord.Builder g2 = withStats( player( "A", LarvaMatchupBucket.ZVT ),
                stats( EARLY, 5, 1, 20, 2688, 1000, 1000 ) );
        withEnd( g2, EARLY, 120000 );
        final LarvaAggregationPlayerRecord.Builder g3 = withStats( player( "A", LarvaMatchupBucket.ZVZ ),
                stats( EARLY, 3, 1, 8, 672, 200, 100 ) );
        withEnd( g3, EARLY, 61000 );
        withMilestone( g3, LarvaMilestone.SUPPLY_100, 10001 );
        return Arrays.asList( game( 1, g1.build() ), game( 2, g2.build() ), game( 3, g3.build() ) );
    }

    private static void assertCell( final LarvaAggregatedPhaseCell cell, final double missed, final double missedInject,
            final double spawned, final double uptime ) {
        assertEquals( missed, cell.getMissedPerHatchPerMinute().doubleValue(), EPS );
        assertEquals( missedInject, cell.getMissedInjectPerHatchPerMinute().doubleValue(), EPS );
        assertEquals( spawned, cell.getSpawnedPerHatchPerMinute().doubleValue(), EPS );
        assertEquals( uptime, cell.getInjectUptimePercent().doubleValue(), EPS );
    }

    @Test
    public void workedExample_matchesHandCalculation() {
        final LarvaAggregationResult.PlayerResult r = run( workedExampleGames(), "A" );
        assertCell( r.getPhaseCell( LarvaMatchupBucket.ZVP, EARLY ), 1.00, 0.40, 4.80, 75.0 );
        assertCell( r.getPhaseCell( LarvaMatchupBucket.ZVT, EARLY ), 2.50, 0.50, 10.0, 100.0 );
        assertCell( r.getPhaseCell( LarvaMatchupBucket.ZVZ, EARLY ), 6.00, 2.00, 16.0, 50.0 );
        final LarvaAggregatedPhaseCell all = r.getPhaseCell( LarvaMatchupBucket.ALL, EARLY );
        assertCell( all, 1.44, 0.48, 6.08, 77.1739 );
        assertEquals( 160333L, all.getMeanEndMs().longValue() );
        assertEquals( 3, all.getReachedCount() );
        assertEquals( 3, all.getGameCount() );
        final LarvaAggregatedMilestoneCell supply = r.getMilestoneCell( LarvaMatchupBucket.ALL, LarvaMilestone.SUPPLY_100 );
        assertEquals( Integer.valueOf( 9501 ), supply.getMedianLoop() ); // (9000 + 10001) / 2, half up
        assertEquals( 2, supply.getReachedCount() );
        assertEquals( 3, supply.getGameCount() );
        assertEquals( "like Diamond", supply.getRanking() ); // the fixture curve milestone.SUPPLY_100.ALL: about 3,900 MMR (Epic 27, S13)
        // ZvZ has its own band and curve: the one ZvZ game, 10001 loops, is rated against it
        assertEquals( "like Diamond", r.getMilestoneCell( LarvaMatchupBucket.ZVZ, LarvaMilestone.SUPPLY_100 ).getRanking() );
        // ZvP has no band in the fixture
        assertEquals( "n/a", r.getMilestoneCell( LarvaMatchupBucket.ZVP, LarvaMilestone.SUPPLY_100 ).getRanking() );
    }

    /** AC 1 (AC-12.1): every rate equals sum(count) * 1344 / sum(loops), computed independently here. */
    @Test
    public void ac1_pooledRatesEqualSumOverSum() {
        final List< LarvaAggregationGameRecord > games = Arrays.asList(
                game( 1, early( LarvaMatchupBucket.ZVT, 7, 3, 31, 7000, 5000, 2500 ) ),
                game( 2, early( LarvaMatchupBucket.ZVT, 2, 0, 13, 3100, 2000, 1900 ) ),
                game( 3, early( LarvaMatchupBucket.ZVT, 11, 5, 40, 9000, 6000, 1 ) ) );
        final LarvaAggregatedPhaseCell cell = run( games, "A" ).getPhaseCell( LarvaMatchupBucket.ZVT, EARLY );
        assertCell( cell, 20 * 1344d / 19100, 8 * 1344d / 19100, 84 * 1344d / 19100, 4401 * 100d / 13000 );
    }

    /** AC 2 (AC-12.2): All pools the union; with unbalanced loops it differs from the mean of the bucket rates. */
    @Test
    public void ac2_allIsPooledUnionNotMeanOfRates() {
        final LarvaAggregationResult.PlayerResult r = run( workedExampleGames(), "A" );
        final double meanOfBuckets = ( r.getPhaseCell( LarvaMatchupBucket.ZVP, EARLY ).getMissedPerHatchPerMinute()
                + r.getPhaseCell( LarvaMatchupBucket.ZVT, EARLY ).getMissedPerHatchPerMinute()
                + r.getPhaseCell( LarvaMatchupBucket.ZVZ, EARLY ).getMissedPerHatchPerMinute() ) / 3;
        final double all = r.getPhaseCell( LarvaMatchupBucket.ALL, EARLY ).getMissedPerHatchPerMinute();
        assertEquals( 18 * 1344d / 16800, all, 1e-9 );
        assertTrue( Math.abs( all - meanOfBuckets ) > 1.0 );
        assertEquals( 3, r.getGameCount( LarvaMatchupBucket.ALL ) );
    }

    /** AC 3 (AC-12.3, OQ-4): a matchup without games exists with 0 games and only null cells. */
    @Test
    public void ac3_emptyBucketHasNullCells() {
        final List< LarvaAggregationGameRecord > games = Arrays.asList( game( 1, early( LarvaMatchupBucket.ZVT, 1, 1, 5, 1344, 500, 100 ) ) );
        final LarvaAggregationResult.PlayerResult r = run( games, "A" );
        assertEquals( 0, r.getGameCount( LarvaMatchupBucket.ZVP ) );
        for ( final LarvaGamePhase phase : LarvaGamePhase.values() ) {
            final LarvaAggregatedPhaseCell c = r.getPhaseCell( LarvaMatchupBucket.ZVP, phase );
            assertNotNull( c );
            assertNull( c.getMissedPerHatchPerMinute() );
            assertNull( c.getMissedInjectPerHatchPerMinute() );
            assertNull( c.getSpawnedPerHatchPerMinute() );
            assertNull( c.getInjectUptimePercent() );
            assertNull( c.getSpawnedRanking() );
            assertNull( c.getMissedRanking() );
            assertNull( c.getMeanEndMs() );
            assertEquals( 0, c.getReachedCount() );
            assertEquals( 0, c.getGameCount() );
        }
        for ( final LarvaMilestone m : LarvaMilestone.values() ) {
            assertNull( r.getMilestoneCell( LarvaMatchupBucket.ZVP, m ).getMedianLoop() );
            assertEquals( 0, r.getMilestoneCell( LarvaMatchupBucket.ZVP, m ).getGameCount() );
            assertEquals( "n/a", r.getMilestoneCell( LarvaMatchupBucket.ZVP, m ).getRanking() );
        }
    }

    /** AC 1 (CR-1.1, D-9, OQ-13): END ends at 10:00 / 12:00 / 14:00 in 3 of 5 games gives 12:00 with 3/5; LATE never reached gives null with 0/5. */
    @Test
    public void ac1_phaseEndMeanOverReachedGames() {
        final List< LarvaAggregationGameRecord > games = new ArrayList<>();
        final long[] endMs = { 600000, 720000, 840000, 0, 0 };
        for ( int i = 0; i < 5; i++ ) {
            final LarvaAggregationPlayerRecord.Builder b = withStats( player( "A", LarvaMatchupBucket.ZVP ),
                    stats( LarvaGamePhase.END, 1, 0, 2, 1344, 0, 0 ) );
            if ( endMs[ i ] > 0 )
                withEnd( b, LarvaGamePhase.END, endMs[ i ] );
            games.add( game( i + 1, b.build() ) );
        }
        final LarvaAggregationResult.PlayerResult r = run( games, "A" );
        final LarvaAggregatedPhaseCell end = r.getPhaseCell( LarvaMatchupBucket.ALL, LarvaGamePhase.END );
        assertEquals( 720000L, end.getMeanEndMs().longValue() ); // 10:00 / 12:00 / 14:00 -> 12:00
        assertEquals( 3, end.getReachedCount() );
        assertEquals( 5, end.getGameCount() );
        final LarvaAggregatedPhaseCell late = r.getPhaseCell( LarvaMatchupBucket.ALL, LarvaGamePhase.LATE );
        assertNull( late.getMeanEndMs() );
        assertEquals( 0, late.getReachedCount() );
        assertEquals( 5, late.getGameCount() );
    }

    private LarvaAggregatedMilestoneCell supply200( final int... loops ) {
        final List< LarvaAggregationGameRecord > games = new ArrayList<>();
        for ( int i = 0; i < loops.length; i++ ) {
            final LarvaAggregationPlayerRecord.Builder b = withStats( player( "A", LarvaMatchupBucket.ZVZ ),
                    stats( EARLY, 1, 0, 1, 1344, 0, 0 ) );
            if ( loops[ i ] > 0 )
                withMilestone( b, LarvaMilestone.SUPPLY_200, loops[ i ] );
            games.add( game( i + 1, b.build() ) );
        }
        return run( games, "A" ).getMilestoneCell( LarvaMatchupBucket.ALL, LarvaMilestone.SUPPLY_200 );
    }

    /** Epic 27, OQ-2: one game that started with 8 workers leaves the pooled values in place and the bucket without ranks */
    @Test
    public void aGameWithFewerStartingWorkersLeavesThePoolUnranked() {
        final List< LarvaAggregationGameRecord > games = new ArrayList<>();
        for ( int i = 0; i < 2; i++ ) {
            final LarvaAggregationPlayerRecord.Builder b = withStats( player( "A", LarvaMatchupBucket.ZVZ ), stats( EARLY, 1, 0, 1, 1344, 0, 0 ) );
            withMilestone( b, LarvaMilestone.SUPPLY_200, 16000 );
            if ( i == 1 )
                b.startingWorkers( Integer.valueOf( 8 ) );
            games.add( game( i + 1, b.build() ) );
        }
        final LarvaAggregatedMilestoneCell cell = run( games, "A" ).getMilestoneCell( LarvaMatchupBucket.ALL, LarvaMilestone.SUPPLY_200 );
        assertEquals( Integer.valueOf( 16000 ), cell.getMedianLoop() );
        assertEquals( 2, cell.getGameCount() );
        assertEquals( "n/a", cell.getRanking() );
        assertEquals( "like Master", supply200( 16000, 40000, 15600, 0 ).getRanking() ); // the same pool of 12-worker games is ranked
    }

    /** AC 5 (AC-13.1, E20-S04): 2 of 4 games reach 200 supply; even count: the mean of the two middle loops, with 2/4. */
    @Test
    public void ac5_milestoneMedianOverReachedGames_evenCount() {
        final LarvaAggregatedMilestoneCell cell = supply200( 13440, 0, 20160, 0 );
        assertEquals( Integer.valueOf( 16800 ), cell.getMedianLoop() );
        assertEquals( 2, cell.getReachedCount() );
        assertEquals( 4, cell.getGameCount() );
        assertEquals( "like Master", cell.getRanking() ); // the fixture curve: about 4,500 MMR
    }

    /** E20-S04: odd count, the middle loop; a late outlier does not move it (the reason for the median, F-4). */
    @Test
    public void milestoneMedianOverReachedGames_oddCountIgnoresALateOutlier() {
        final LarvaAggregatedMilestoneCell cell = supply200( 16000, 40000, 15600, 0 );
        assertEquals( Integer.valueOf( 16000 ), cell.getMedianLoop() );
        assertEquals( 3, cell.getReachedCount() );
        assertEquals( 4, cell.getGameCount() );
        assertEquals( "like Master", cell.getRanking() ); // the fixture curve: about 4,600 MMR
    }

    /** E20-S04: one reached game is its own median; none reached gives null, n/a and 0/n. */
    @Test
    public void milestoneMedianOfOneGameAndOfNone() {
        assertEquals( Integer.valueOf( 15000 ), supply200( 0, 15000 ).getMedianLoop() );
        assertEquals( "like GM", supply200( 0, 15000 ).getRanking() ); // the fixture curve: about 5,300 MMR
        final LarvaAggregatedMilestoneCell none = supply200( 0, 0, 0 );
        assertNull( none.getMedianLoop() );
        assertEquals( 0, none.getReachedCount() );
        assertEquals( 3, none.getGameCount() );
        assertEquals( "n/a", none.getRanking() );
    }

    @Test
    public void medianHalfUpRoundsTheMiddlePairUpAndLeavesTheInputAlone() {
        final List< Integer > loops = new ArrayList<>( Arrays.asList( 7, 1, 4, 2 ) );
        assertEquals( Integer.valueOf( 3 ), LarvaAggregator.medianHalfUp( loops ) ); // (2 + 4) / 2
        assertEquals( Integer.valueOf( 4 ), LarvaAggregator.medianHalfUp( Arrays.asList( 3, 4 ) ) ); // 3.5 -> 4
        assertEquals( Arrays.asList( 7, 1, 4, 2 ), loops );
        assertNull( LarvaAggregator.medianHalfUp( new ArrayList< Integer >() ) );
    }

    /** AC 6 (D-7): tracked A vs tracked B in one ZvZ game counts for both players and once in the header n. */
    @Test
    public void ac6_mirrorGameCountsForBothPlayersAndOnceInHeader() {
        final LarvaAggregationPlayerRecord a = withStats( player( "A", LarvaMatchupBucket.ZVZ ), stats( EARLY, 2, 0, 10, 1344, 0, 0 ) ).build();
        final LarvaAggregationPlayerRecord b = withStats( player( "B", LarvaMatchupBucket.ZVZ ), stats( EARLY, 4, 0, 20, 1344, 0, 0 ) ).build();
        final List< LarvaAggregationGameRecord > games = Arrays.asList( game( 1, a, b ) );
        final LarvaAggregationResult result = aggregator.aggregate( games, Arrays.asList( tracked( "A", 1 ), tracked( "B", 1 ) ), summaryOf( 1 ) );
        assertEquals( 1, result.getDistinctGameCount() );
        for ( final LarvaAggregationResult.PlayerResult p : result.getPlayers() ) {
            assertEquals( 1, p.getGameCount( LarvaMatchupBucket.ALL ) );
            assertEquals( 1, p.getGameCount( LarvaMatchupBucket.ZVZ ) );
        }
        assertEquals( 2.0, result.getPlayers().get( 0 ).getPhaseCell( LarvaMatchupBucket.ZVZ, EARLY ).getMissedPerHatchPerMinute(), EPS );
        assertEquals( 4.0, result.getPlayers().get( 1 ).getPhaseCell( LarvaMatchupBucket.ALL, EARLY ).getMissedPerHatchPerMinute(), EPS );
    }

    /** AC 7 (D-3): END ranking is n/a; EARLY/MID/LATE rankings equal the formatter output for the pooled value. */
    @Test
    public void ac7_rankingsComeFromTheFormatter() {
        final LarvaAggregationPlayerRecord.Builder b = player( "A", LarvaMatchupBucket.ZVP );
        for ( final LarvaGamePhase phase : LarvaGamePhase.values() )
            withStats( b, stats( phase, 6, 0, 60, 1344, 0, 0 ) );
        final LarvaAggregationResult.PlayerResult r = run( Arrays.asList( game( 1, b.build() ), game( 2, b.build() ) ), "A" );
        final LarvaPhaseBenchmarkRatingFormatter formatter = new LarvaPhaseBenchmarkRatingFormatter();
        for ( final LarvaGamePhase phase : LarvaGamePhase.values() ) {
            final LarvaAggregatedPhaseCell c = r.getPhaseCell( LarvaMatchupBucket.ALL, phase );
            if ( phase == LarvaGamePhase.END ) {
                assertEquals( "n/a", c.getSpawnedRanking() );
                assertEquals( "n/a", c.getMissedRanking() );
                continue;
            }
            assertEquals( formatter.formatSpawnedLarvaRanking( phase, Double.valueOf( 60.0 ) ), c.getSpawnedRanking() );
            assertEquals( formatter.formatMissedLarvaRanking( phase, Double.valueOf( 6.0 ) ), c.getMissedRanking() );
            // the fixture bands (test/resources) have no early larva gen band
            assertTrue( c.getSpawnedRanking(), phase == LarvaGamePhase.EARLY ? "n/a".equals( c.getSpawnedRanking() ) : c.getSpawnedRanking().startsWith( "like " ) );
        }
    }

    /** AC 8 (AC-7.2): the date range covers the eligible games only. */
    @Test
    public void ac8_dateRangeIgnoresExcludedReplays() {
        final LarvaAggregationPlayerRecord p = early( LarvaMatchupBucket.ZVP, 1, 0, 1, 1344, 0, 0 );
        final LarvaAggregationGameRecord tooShort = new LarvaAggregationGameRecord.Builder().replayFile( java.nio.file.Paths.get( "x.SC2Replay" ) ).replayDate( new Date( 1 * DAY_MS ) )
                .oneVsOne( true ).ladder( true ).lengthLoops( 100 ).addZergPlayer( p ).build();
        final LarvaAggregationGameRecord nonLadder = new LarvaAggregationGameRecord.Builder().replayFile( java.nio.file.Paths.get( "x.SC2Replay" ) ).replayDate( new Date( 99 * DAY_MS ) )
                .oneVsOne( true ).ladder( false ).lengthLoops( 10000 ).addZergPlayer( p ).build();
        final List< LarvaAggregationGameRecord > all = Arrays.asList( tooShort, game( 10, p ), game( 30, p ), game( 20, p ), nonLadder );
        final LarvaEligibilityFilter filter = new LarvaEligibilityFilter();
        final LarvaFilterSummary.Builder summary = new LarvaFilterSummary.Builder();
        final List< LarvaAggregationGameRecord > eligible = new ArrayList<>();
        for ( final LarvaAggregationGameRecord g : all ) {
            final LarvaEligibility e = filter.evaluate( g, LarvaMultiAnalysisOptions.DEFAULT );
            summary.add( e );
            if ( e == LarvaEligibility.ELIGIBLE )
                eligible.add( g );
        }
        final LarvaAggregationResult result = aggregator.aggregate( eligible, Arrays.asList( tracked( "A", 3 ) ), summary.build() );
        assertEquals( 10 * DAY_MS, result.getStartDate().getTime() );
        assertEquals( 30 * DAY_MS, result.getEndDate().getTime() );
        assertEquals( 3, result.getDistinctGameCount() );
        assertEquals( 5, result.getFilterSummary().getSelected() );
    }

    @Test
    public void noGamesGivesNullDatesAndZeroCounts() {
        final LarvaAggregationResult result = aggregator.aggregate( Collections.< LarvaAggregationGameRecord > emptyList(),
                Collections.< LarvaTrackedPlayer > emptyList(), summaryOf( 0 ) );
        assertNull( result.getStartDate() );
        assertNull( result.getEndDate() );
        assertEquals( 0, result.getDistinctGameCount() );
        assertTrue( result.getPlayers().isEmpty() );
    }

    @Test
    public void missingPhaseTableIsSkippedAndListedAndNotCounted() {
        final LarvaAggregationPlayerRecord missing = player( "A", LarvaMatchupBucket.ZVP ).missingPhaseTable( true ).build();
        final List< LarvaAggregationGameRecord > games = Arrays.asList( game( 1, missing ),
                game( 2, early( LarvaMatchupBucket.ZVP, 1, 0, 1, 1344, 0, 0 ) ) );
        final LarvaAggregationResult result = aggregator.aggregate( games, Arrays.asList( tracked( "A", 1 ) ), summaryOf( 2 ) );
        assertEquals( 1, result.getPlayers().get( 0 ).getGameCount( LarvaMatchupBucket.ALL ) );
        assertEquals( 1, result.getDistinctGameCount() );
        assertEquals( 1, result.getSkipped().size() );
        assertEquals( LarvaSkippedReplay.REASON_MISSING_PHASE_TABLE, result.getSkipped().get( 0 ).getReason() );
        assertTrue( result.getSkipped().get( 0 ).getFile().startsWith( "g1.SC2Replay" ) );
    }

    @Test
    public void priorSkippedEntriesComeFirst() {
        final LarvaAggregationResult result = aggregator.aggregate( Collections.< LarvaAggregationGameRecord > emptyList(),
                Collections.< LarvaTrackedPlayer > emptyList(), summaryOf( 0 ),
                Arrays.asList( new LarvaSkippedReplay( "bad.SC2Replay", "failed-to-parse" ) ) );
        assertEquals( "bad.SC2Replay", result.getSkipped().get( 0 ).getFile() );
    }

    /** User decision 2026-11-24: a player-game with unknown matchup is omitted entirely and listed. */
    @Test
    public void unknownMatchupIsOmittedEverywhereAndListed() {
        final LarvaAggregationResult result = aggregator.aggregate(
                Arrays.asList( game( 1, early( LarvaMatchupBucket.ZVP, 1, 0, 1, 1344, 0, 0 ) ), game( 5, early( null, 1, 0, 1, 1344, 0, 0 ) ) ),
                Arrays.asList( tracked( "A", 2 ) ), summaryOf( 2 ) );
        final LarvaAggregationResult.PlayerResult r = result.getPlayers().get( 0 );
        assertEquals( 1, r.getGameCount( LarvaMatchupBucket.ALL ) );
        assertEquals( 1, r.getGameCount( LarvaMatchupBucket.ZVP ) );
        assertEquals( 1, r.getPhaseCell( LarvaMatchupBucket.ALL, EARLY ).getGameCount() );
        assertEquals( 1, result.getDistinctGameCount() );
        assertEquals( new Date( DAY_MS ), result.getStartDate() );
        assertEquals( new Date( DAY_MS ), result.getEndDate() );
        assertEquals( 1, result.getSkipped().size() );
        assertEquals( "g5.SC2Replay (A)", result.getSkipped().get( 0 ).getFile() );
        assertEquals( LarvaSkippedReplay.REASON_UNKNOWN_OPPONENT_RACE, result.getSkipped().get( 0 ).getReason() );
    }

    /** A player whose only games have no matchup gives empty tables and no distinct games, not a broken result. */
    @Test
    public void playerWithOnlyUnknownMatchupGamesHasEmptyResult() {
        final LarvaAggregationResult result = aggregator.aggregate( Arrays.asList( game( 3, early( null, 1, 0, 1, 1344, 0, 0 ) ) ),
                Arrays.asList( tracked( "A", 1 ) ), summaryOf( 1 ) );
        assertEquals( 0, result.getDistinctGameCount() );
        assertNull( result.getStartDate() );
        assertNull( result.getEndDate() );
        final LarvaAggregationResult.PlayerResult r = result.getPlayers().get( 0 );
        for ( final LarvaMatchupBucket bucket : LarvaMatchupBucket.values() )
            assertEquals( 0, r.getGameCount( bucket ) );
        assertNull( r.getPhaseCell( LarvaMatchupBucket.ALL, EARLY ).getMissedPerHatchPerMinute() );
        assertEquals( 1, result.getSkipped().size() );
    }

    @Test
    public void zeroDenominatorCellsAreNullButPhaseLengthStillCounts() {
        // Stats exist but with zero hatchery and inject loops: rates and uptime are null (D-10).
        final LarvaAggregationPlayerRecord.Builder b = withStats( player( "A", LarvaMatchupBucket.ZVP ), stats( EARLY, 0, 0, 0, 0, 0, 0 ) );
        withEnd( b, EARLY, 5000 );
        final LarvaAggregatedPhaseCell c = run( Arrays.asList( game( 1, b.build() ) ), "A" ).getPhaseCell( LarvaMatchupBucket.ALL, EARLY );
        assertNull( c.getMissedPerHatchPerMinute() );
        assertNull( c.getInjectUptimePercent() );
        assertNull( c.getSpawnedRanking() );
        assertEquals( 5000L, c.getMeanEndMs().longValue() );
    }

    @Test
    public void meanRoundsHalfUp() {
        assertEquals( 2L, LarvaAggregator.meanHalfUp( 3, 2 ).longValue() );
        assertEquals( 1L, LarvaAggregator.meanHalfUp( 2, 3 ).longValue() );
        assertEquals( 2L, LarvaAggregator.meanHalfUp( 5, 3 ).longValue() );
        assertNull( LarvaAggregator.meanHalfUp( 0, 0 ) );
    }

    @Test
    public void countsBeyondIntRangeFailWithContext() {
        final LarvaAggregationPlayerRecord big = early( LarvaMatchupBucket.ZVP, Integer.MAX_VALUE, 0, 0, 1344, 0, 0 );
        try {
            run( Arrays.asList( game( 1, big ), game( 2, big ) ), "A" );
            fail( "expected IllegalStateException" );
        } catch ( final IllegalStateException expected ) {
            assertTrue( expected.getMessage().contains( "ALL/EARLY missed" ) );
        }
    }

    @Test
    public void resultIsImmutable() {
        final LarvaAggregationResult result = aggregator.aggregate( workedExampleGames(), Arrays.asList( tracked( "A", 3 ) ), summaryOf( 3 ) );
        try {
            result.getPlayers().clear();
            fail( "players list must be unmodifiable" );
        } catch ( final UnsupportedOperationException expected ) {
            // expected
        }
        try {
            result.getSkipped().add( new LarvaSkippedReplay( "x", "y" ) );
            fail( "skipped list must be unmodifiable" );
        } catch ( final UnsupportedOperationException expected ) {
            // expected
        }
        result.getStartDate().setTime( 0L );
        assertEquals( DAY_MS, result.getStartDate().getTime() );
    }

    @Test( expected = IllegalArgumentException.class )
    public void nullInputsAreRejected() {
        aggregator.aggregate( null, Collections.< LarvaTrackedPlayer > emptyList(), summaryOf( 0 ) );
    }

    @Test( expected = IllegalArgumentException.class )
    public void allIsNotAMatchupForTheRecord() {
        player( "A", LarvaMatchupBucket.ALL );
    }

    /** Epic 21: the preventive share is pooled over the games (2 + 1 of 3 + 3 = 50%); blocked time is the median of the games. */
    @Test
    public void supplyIsPooledPerBucket() {
        final List< LarvaAggregationGameRecord > games = Arrays.asList(
                game( 1, player( "A", LarvaMatchupBucket.ZVP ).supply( 3, 900, 2, 3 ).build() ),
                game( 2, player( "A", LarvaMatchupBucket.ZVP ).supply( 2, 300, 1, 3 ).build() ),
                game( 3, player( "A", LarvaMatchupBucket.ZVT ).supply( 0, 0, 0, 0 ).build() ),
                game( 4, player( "A", LarvaMatchupBucket.ZVT ).build() ) );
        final LarvaAggregationResult.PlayerResult r = run( games, "A" );
        final LarvaAggregatedSupplyCell all = r.getSupplyCell( LarvaMatchupBucket.ALL );
        assertEquals( "50% (3/6)", all.getShareText() );
        assertEquals( 3, all.getSupplyGames() );
        assertEquals( "1.7", all.getBlocksPerGameText() );
        assertEquals( Integer.valueOf( 300 ), all.getMedianBlockedLoops() );
        assertEquals( "like Diamond", all.getRanking().getText() ); // the fixture curve supply.PREVENTIVE_OVERLORDS.ALL at 500 per mille
        final LarvaAggregatedSupplyCell zvt = r.getSupplyCell( LarvaMatchupBucket.ZVT );
        assertEquals( "n/a (0/0)", zvt.getShareText() );
        assertEquals( LarvaSupplyBenchmarkRatingFormatter.NO_BLOCKS, zvt.getRanking().getText() );
        assertEquals( "n/a", r.getSupplyCell( LarvaMatchupBucket.ZVZ ).getBlockedText() );
    }

    // ---- Epic 23 (E23-S23): Terran and Protoss players ----

    private static final int LONG_GAME = 20000;

    private static LarvaTrackedPlayer trackedTerranProtoss( final String name, final int games, final LarvaRace race ) {
        return new LarvaTrackedPlayer( name, name, games, new Date( 0L ), race );
    }

    private static LarvaAggregationGameRecord terranGame( final long day, final ProductionGameSums production ) {
        return versusZerg( day, null, terranProtoss( "T", LarvaRace.TERRAN ).production( production ).build() );
    }

    private LarvaAggregationResult.PlayerResult runTerranProtoss( final List< LarvaAggregationGameRecord > games, final LarvaRace race ) {
        return aggregator.aggregate( games, Arrays.asList( trackedTerranProtoss( "T", games.size(), race ) ), summaryOf( games.size() ) )
                .getPlayers().get( 0 );
    }

    /** A Terran player's buckets are All, TvZ, TvP and TvT; the sums of the games are pooled (worker 1000 + 3000 of 2000 + 4000 = 66.7%). */
    @Test
    public void terranProductionIsPooledOverTheGames() {
        final WindowSums g1 = ProductionTestSums.window( 1000, 2000, 500, 1000, 300, 2, 0.9d, 1000.0d );
        final WindowSums g2 = ProductionTestSums.window( 3000, 4000, 100, 1000, 100, 2, 0.6d, 3000.0d );
        final LarvaAggregationResult.PlayerResult r = runTerranProtoss(
                Arrays.asList( terranGame( 1, ProductionTestSums.game( LONG_GAME, g1 ) ), terranGame( 2, ProductionTestSums.game( LONG_GAME, g2 ) ) ),
                LarvaRace.TERRAN );
        assertEquals( LarvaMatchupBucket.TERRAN_BUCKETS, r.getBuckets() );
        assertEquals( 0, r.getGameCount( LarvaMatchupBucket.TVT ) );
        for ( final LarvaMatchupBucket bucket : Arrays.asList( LarvaMatchupBucket.ALL, LarvaMatchupBucket.TVZ ) ) {
            assertEquals( 2, r.getGameCount( bucket ) );
            final LarvaAggregatedProductionCell cell = r.getProductionCell( bucket, PlayerSkillMetrics.GAME );
            assertEquals( 2, cell.getWindowGames() );
            assertEquals( 2, cell.getGameCount() );
            final WindowSums pooled = cell.getPooled();
            assertEquals( 4000.0d / 6000.0d, pooled.getWorkerShare().doubleValue(), 1e-9 );
            assertEquals( 600.0d / 2000.0d, pooled.getArmyShare().doubleValue(), 1e-9 );
            assertEquals( 100.0d, pooled.getMeanWaitLoops().doubleValue(), 1e-9 ); // 400 loops over 4 waits, not the mean of 150 and 50
            assertEquals( ( 900.0d + 1800.0d ) / 4000.0d, pooled.getCapacityRatio().doubleValue(), 1e-9 ); // weighted by the income
        }
        assertNull( r.getProductionCell( LarvaMatchupBucket.ZVT, PlayerSkillMetrics.GAME ) );
    }

    /** 0:00 to 6:00 pools only the games that last until 6:12 (8333 loops); the game window keeps them all. */
    @Test
    public void toSixMinutesPoolsOnlyGamesThatLastLongEnough() {
        final int shortGame = LarvaProductionBenchmarkRatingFormatter.TO6MIN_RANKED_FROM_LOOP - 1;
        final WindowSums kept = ProductionTestSums.window( 1000, 1000, 0, 0, 0, 0, 1.0d, 100.0d );
        final WindowSums dropped = ProductionTestSums.window( 0, 1000, 0, 0, 0, 0, 1.0d, 100.0d );
        final LarvaAggregationResult.PlayerResult r = runTerranProtoss( Arrays.asList(
                terranGame( 1, ProductionTestSums.game( LarvaProductionBenchmarkRatingFormatter.TO6MIN_RANKED_FROM_LOOP, kept ) ),
                terranGame( 2, ProductionTestSums.game( shortGame, dropped ) ) ), LarvaRace.TERRAN );
        final LarvaAggregatedProductionCell to6 = r.getProductionCell( LarvaMatchupBucket.ALL, PlayerSkillMetrics.TO6MIN );
        assertEquals( 1, to6.getWindowGames() );
        assertEquals( 2, to6.getGameCount() );
        assertEquals( 1.0d, to6.getPooled().getWorkerShare().doubleValue(), 1e-9 );
        final LarvaAggregatedProductionCell game = r.getProductionCell( LarvaMatchupBucket.ALL, PlayerSkillMetrics.GAME );
        assertEquals( 2, game.getWindowGames() );
        assertEquals( 0.5d, game.getPooled().getWorkerShare().doubleValue(), 1e-9 );
    }

    /** A window no game has reads n/a: no pooled sums, no ranking. */
    @Test
    public void aWindowWithoutGamesIsNotAvailable() {
        final java.util.Map< String, WindowSums > early = new java.util.LinkedHashMap<>();
        early.put( "EARLY", ProductionTestSums.window( 1, 2, 0, 0, 0, 0, 1.0d, 1.0d ) );
        final LarvaAggregationResult.PlayerResult r = runTerranProtoss(
                Arrays.asList( terranGame( 1, ProductionTestSums.game( LONG_GAME, early ) ) ), LarvaRace.TERRAN );
        final LarvaAggregatedProductionCell late = r.getProductionCell( LarvaMatchupBucket.TVZ, "LATE" );
        assertNull( late.getPooled() );
        assertEquals( 0, late.getWindowGames() );
        assertEquals( LarvaRanking.NOT_AVAILABLE, late.getRanking( Metric.WORKER_PRODUCTION ) );
    }

    /** The All column of a Terran or Protoss player holds the matchup's games, so it is ranked against the matchup's bands. */
    @Test
    public void allIsRankedAgainstTheMatchup() {
        final WindowSums sums = ProductionTestSums.window( 1500, 2000, 700, 1000, 200, 2, 0.8d, 1000.0d );
        final LarvaAggregationResult.PlayerResult r = runTerranProtoss(
                Arrays.asList( terranGame( 1, ProductionTestSums.game( LONG_GAME, sums ) ) ), LarvaRace.TERRAN );
        for ( final String window : ProductionGameSums.WINDOWS )
            for ( final Metric metric : Metric.values() )
                assertEquals( window + " " + metric, r.getProductionCell( LarvaMatchupBucket.TVZ, window ).getRanking( metric ).getText(),
                        r.getProductionCell( LarvaMatchupBucket.ALL, window ).getRanking( metric ).getText() );
    }

    /** A tracked Terran is not fed by a Protoss player-game of the same key: an off-racer is one player per race. */
    @Test
    public void aTrackedTerranTakesOnlyTerranGames() {
        final ProductionGameSums sums = ProductionTestSums.game( LONG_GAME, ProductionTestSums.window( 1, 2, 0, 0, 0, 0, 1.0d, 1.0d ) );
        final List< LarvaAggregationGameRecord > games = Arrays.asList( terranGame( 1, sums ),
                versusZerg( 2, null, terranProtoss( "T", LarvaRace.PROTOSS ).production( sums ).build() ) );
        assertEquals( 1, runTerranProtoss( games, LarvaRace.TERRAN ).getGameCount( LarvaMatchupBucket.ALL ) );
        final LarvaAggregationResult.PlayerResult protoss = runTerranProtoss( games, LarvaRace.PROTOSS );
        assertEquals( LarvaMatchupBucket.PROTOSS_BUCKETS, protoss.getBuckets() );
        assertEquals( 1, protoss.getGameCount( LarvaMatchupBucket.PVZ ) );
    }

    /**
     * Epic 24 (3.5, OQ-8 answered 2026-12-17): a TvT game counts for the Terran player in TvT and All, and TvT is ranked against the TvT
     * bands, like TvZ against the TvZ bands. All pools a TvZ and a TvT game: no band fits the mix, so All is not ranked.
     */
    @Test
    public void everyMatchupIsRankedButAMixedAllIsNot() {
        final ProductionGameSums sums = ProductionTestSums.game( LONG_GAME, ProductionTestSums.window( 1500, 2000, 700, 1000, 200, 2, 0.8d, 1000.0d ) );
        final LarvaAggregationGameRecord tvt = versusZerg( 2, null,
                terranProtoss( "T", LarvaRace.TERRAN ).matchup( LarvaMatchupBucket.TVT ).production( sums ).build() );
        final LarvaAggregationResult.PlayerResult r = runTerranProtoss( Arrays.asList( terranGame( 1, sums ), tvt ), LarvaRace.TERRAN );
        assertEquals( 2, r.getGameCount( LarvaMatchupBucket.ALL ) );
        assertEquals( 1, r.getGameCount( LarvaMatchupBucket.TVZ ) );
        assertEquals( 1, r.getGameCount( LarvaMatchupBucket.TVT ) );
        assertEquals( 0, r.getGameCount( LarvaMatchupBucket.TVP ) );
        assertNotNull( r.getProductionCell( LarvaMatchupBucket.TVT, PlayerSkillMetrics.GAME ).getPooled() );
        final LarvaAggregationResult.PlayerResult tvtOnly = runTerranProtoss( Arrays.asList( tvt ), LarvaRace.TERRAN );
        boolean tvzRanked = false;
        boolean tvtRanked = false;
        for ( final String window : ProductionGameSums.WINDOWS )
            for ( final Metric metric : Metric.values() ) {
                assertEquals( window + " " + metric, LarvaRanking.NOT_AVAILABLE, r.getProductionCell( LarvaMatchupBucket.ALL, window ).getRanking( metric ) );
                assertEquals( "TvT is ranked as a TvT-only All: " + window + " " + metric,
                        tvtOnly.getProductionCell( LarvaMatchupBucket.ALL, window ).getRanking( metric ).getText(),
                        r.getProductionCell( LarvaMatchupBucket.TVT, window ).getRanking( metric ).getText() );
                tvzRanked |= r.getProductionCell( LarvaMatchupBucket.TVZ, window ).getRanking( metric ) != LarvaRanking.NOT_AVAILABLE;
                tvtRanked |= r.getProductionCell( LarvaMatchupBucket.TVT, window ).getRanking( metric ) != LarvaRanking.NOT_AVAILABLE;
            }
        assertTrue( "TvZ keeps its rankings", tvzRanked );
        assertTrue( "TvT is ranked where the TvT bands have the value", tvtRanked );
    }

    /** A rating bucket per bucket: every matchup its own, Zerg or not; the All of a Terran or Protoss is decided on the games. */
    @Test
    public void everyMatchupHasItsOwnRatingBucket() {
        final LarvaTrackedPlayer zerg = LarvaTestFixtures.tracked( "Z", 3 );
        final LarvaTrackedPlayer protoss = trackedTerranProtoss( "P", 3, LarvaRace.PROTOSS );
        assertEquals( LarvaMatchupBucket.ZVZ, LarvaAggregator.ratingBucketOf( zerg, LarvaMatchupBucket.ZVZ ) );
        assertEquals( LarvaMatchupBucket.PVZ, LarvaAggregator.ratingBucketOf( protoss, LarvaMatchupBucket.PVZ ) );
        assertEquals( LarvaMatchupBucket.PVT, LarvaAggregator.ratingBucketOf( protoss, LarvaMatchupBucket.PVT ) );
        assertEquals( LarvaMatchupBucket.PVP, LarvaAggregator.ratingBucketOf( protoss, LarvaMatchupBucket.PVP ) );
        assertNull( LarvaAggregator.ratingBucketOf( protoss, LarvaMatchupBucket.ALL ) );
    }

    /** A Zerg player has no production cells. */
    @Test
    public void aZergPlayerHasNoProductionCells() {
        final LarvaAggregationResult.PlayerResult r = run( workedExampleGames(), "A" );
        assertNull( r.getProductionCell( LarvaMatchupBucket.ALL, PlayerSkillMetrics.GAME ) );
    }

    @Test
    public void oneGameReadsInTheSingular() {
        assertEquals( "this player's level in this game (3,780 MMR, Europe scale)", LarvaAggregator.levelText( 1, 3780d, false ) );
        assertEquals( "this player's level in these 4 games (median 3,780 MMR, Europe scale)", LarvaAggregator.levelText( 4, 3780d, false ) );
    }
}
