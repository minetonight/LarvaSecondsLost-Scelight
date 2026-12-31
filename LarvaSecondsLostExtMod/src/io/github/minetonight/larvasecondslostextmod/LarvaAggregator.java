package io.github.minetonight.larvasecondslostextmod;

import io.github.minetonight.larvasecondslostextmod.LarvaProductionBenchmarkRatingFormatter.Metric;
import io.github.minetonight.larvasecondslostextmod.production.PlayerSkillMetrics;
import io.github.minetonight.larvasecondslostextmod.production.ProductionGameSums;
import io.github.minetonight.larvasecondslostextmod.production.WindowSums;

import io.github.minetonight.larvasecondslostextmod.rhythm.RhythmPhaseStats;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Pools the eligible player-games of the tracked players into per-matchup tables (E17-S11, FR-12, FR-13).
 *
 * <p>Pure and stateless. Rules:</p>
 * <ul>
 * <li>One player-game is one record entry whose identity key equals a tracked player. It counts in {@code ALL} and in its
 * matchup bucket. A game between two tracked players therefore counts in both players' tables (D-7), but once in
 * {@link LarvaAggregationResult#getDistinctGameCount()}.</li>
 * <li>A player-game with an unknown matchup (no opponent race) is omitted entirely (user decision 2026-11-24): not in
 * {@code ALL}, not in a bucket, not in {@code n}, not in the distinct count, and a game whose Zerg player-games are all of
 * that kind does not widen the date range. It is listed as {@code unknown-opponent-race}. The 1v1 filter makes this a
 * safety net. The tracked-player selector still counts such a player-game (it has no matchup knowledge); a player who has
 * only such games ends with empty tables and {@code distinctGameCount == 0}, which the page shows as the empty state.</li>
 * <li>Pooled larva rates come from a {@link LarvaPhaseStats} over the summed counts and loops (D-1, D-2); this class holds no
 * rate formula.</li>
 * <li>Phase end is the mean game time at which the phase ended, over the player-games that reached the phase, reported with {@code k} of {@code n} (D-9, CR-1.1).
 * Milestones are the median loop over the games that reached them, again {@code k/n}, without censoring (D-10, E20-S04), rated
 * against the milestone bands of the bucket (E20-S06).</li>
 * <li>Player-games without phase table are left out and listed as {@code missing-phase-table} (OQ-15). They are not part of
 * {@code n}.</li>
 * <li>Any value without data (zero denominator, empty bucket) is <code>null</code> (OQ-4, OQ-13).</li>
 * <li>Epic 23 (E23-S23, 3.9): a tracked Terran or Protoss player has the buckets All and TvZ (or PvZ), both ranked against the bands
 * of the matchup. Their production cells pool the window sums of the games (Σ busy / Σ available and so on); the 0:00 to 6:00
 * window pools only the games that last until 6:12, as the bands do.</li>
 * </ul>
 */
public final class LarvaAggregator {

    private static final LarvaPhaseBenchmarkRatingFormatter RATINGS = new LarvaPhaseBenchmarkRatingFormatter();

    private static final LarvaMilestoneBenchmarkRatingFormatter MILESTONE_RATINGS = new LarvaMilestoneBenchmarkRatingFormatter();

    private static final LarvaSupplyBenchmarkRatingFormatter SUPPLY_RATINGS = new LarvaSupplyBenchmarkRatingFormatter();

    private static final LarvaProductionBenchmarkRatingFormatter PRODUCTION_RATINGS = new LarvaProductionBenchmarkRatingFormatter();

    /**
     * @param eligible
     *            eligible games (filter already applied)
     * @param tracked
     *            tracked players in rank order
     * @param summary
     *            filter summary to carry into the result
     * @return the immutable result
     * @throws IllegalStateException
     *             if a summed count does not fit an int
     */
    public LarvaAggregationResult aggregate( final List< LarvaAggregationGameRecord > eligible, final List< LarvaTrackedPlayer > tracked,
            final LarvaFilterSummary summary ) {
        return aggregate( eligible, tracked, summary, Collections.< LarvaSkippedReplay > emptyList() );
    }

    /**
     * Same as {@link #aggregate(List, List, LarvaFilterSummary)}, with entries skipped earlier (for example failed files) that
     * are put in front of the missing-phase-table entries found here.
     */
    public LarvaAggregationResult aggregate( final List< LarvaAggregationGameRecord > eligible, final List< LarvaTrackedPlayer > tracked,
            final LarvaFilterSummary summary, final List< LarvaSkippedReplay > priorSkipped ) {
        if ( eligible == null || tracked == null || priorSkipped == null )
            throw new IllegalArgumentException( "Eligible games, tracked players and skipped list are required." );
        final List< LarvaSkippedReplay > skipped = new ArrayList<>( priorSkipped );
        final Set< LarvaAggregationGameRecord > contributing = new HashSet<>();
        final List< LarvaAggregationResult.PlayerResult > players = new ArrayList<>();
        for ( final LarvaTrackedPlayer player : tracked )
            players.add( aggregatePlayer( eligible, player, contributing, skipped ) );

        Date start = null;
        Date end = null;
        for ( final LarvaAggregationGameRecord game : eligible ) {
            final Date date = game.getReplayDate();
            if ( date == null || isOnlyUnknownMatchup( game ) )
                continue;
            if ( start == null || date.before( start ) )
                start = date;
            if ( end == null || date.after( end ) )
                end = date;
        }
        return new LarvaAggregationResult( players, contributing.size(), start, end, summary, skipped );
    }

    private static LarvaAggregationResult.PlayerResult aggregatePlayer( final List< LarvaAggregationGameRecord > eligible,
            final LarvaTrackedPlayer player, final Set< LarvaAggregationGameRecord > contributing, final List< LarvaSkippedReplay > skipped ) {
        final Map< LarvaMatchupBucket, BucketAccumulator > buckets = new EnumMap<>( LarvaMatchupBucket.class );
        final List< LarvaMatchupBucket > playerBuckets = LarvaAggregationResult.bucketsOf( player );
        for ( final LarvaMatchupBucket bucket : playerBuckets )
            buckets.put( bucket, new BucketAccumulator( bucket, ratingBucketOf( player, bucket ) ) );

        for ( final LarvaAggregationGameRecord game : eligible )
            for ( final LarvaAggregationPlayerRecord record : recordsOf( game, player ) ) {
                if ( !player.getIdentityKey().equals( record.getIdentityKey() ) )
                    continue;
                if ( record.isMissingPhaseTable() ) {
                    skipped.add( new LarvaSkippedReplay( describe( game, record ), LarvaSkippedReplay.REASON_MISSING_PHASE_TABLE ) );
                    continue;
                }
                if ( record.getMatchup() == null ) {
                    skipped.add( new LarvaSkippedReplay( describe( game, record ), LarvaSkippedReplay.REASON_UNKNOWN_OPPONENT_RACE ) );
                    continue;
                }
                contributing.add( game );
                buckets.get( LarvaMatchupBucket.ALL ).add( record );
                buckets.get( record.getMatchup() ).add( record );
            }

        if ( !player.isZerg() )
            buckets.get( LarvaMatchupBucket.ALL ).ratingBucket = allRatingBucket( buckets, playerBuckets );

        final Map< LarvaMatchupBucket, Integer > counts = new EnumMap<>( LarvaMatchupBucket.class );
        final Map< LarvaMatchupBucket, Map< LarvaGamePhase, LarvaAggregatedPhaseCell > > phaseCells = new EnumMap<>( LarvaMatchupBucket.class );
        final Map< LarvaMatchupBucket, Map< LarvaMilestone, LarvaAggregatedMilestoneCell > > milestoneCells = new EnumMap<>(
                LarvaMatchupBucket.class );
        final Map< LarvaMatchupBucket, LarvaAggregatedSupplyCell > supplyCells = new EnumMap<>( LarvaMatchupBucket.class );
        final Map< LarvaMatchupBucket, Map< String, LarvaAggregatedProductionCell > > productionCells = new EnumMap<>( LarvaMatchupBucket.class );
        for ( final BucketAccumulator acc : buckets.values() ) {
            counts.put( acc.bucket, acc.games );
            phaseCells.put( acc.bucket, Collections.unmodifiableMap( acc.buildPhaseCells() ) );
            milestoneCells.put( acc.bucket, Collections.unmodifiableMap( acc.buildMilestoneCells() ) );
            supplyCells.put( acc.bucket, acc.buildSupplyCell() );
            if ( !player.isZerg() )
                productionCells.put( acc.bucket, Collections.unmodifiableMap( acc.buildProductionCells() ) );
        }
        return new LarvaAggregationResult.PlayerResult( player, counts, phaseCells, milestoneCells, supplyCells, productionCells );
    }

    /**
     * A Zerg bucket is ranked against its own bands; so is every matchup of a Terran or Protoss player (TvZ, TvP, TvT; PvZ, PvT, PvP:
     * the maintainer's answer to Epic 24 OQ-8, 2026-12-17; 4.1 ranked only TvZ and PvZ). A value whose band was dropped for its matchup
     * shows n/a, as on the replay page. The All of a Terran or Protoss player is decided after the games are added.
     *
     * @return the bands the bucket is ranked against; null for none
     */
    static LarvaMatchupBucket ratingBucketOf( final LarvaTrackedPlayer player, final LarvaMatchupBucket bucket ) {
        if ( player.isZerg() )
            return bucket;
        return bucket == LarvaMatchupBucket.ALL ? null : bucket;
    }

    /**
     * @return the bands of a Terran or Protoss player's All: the one matchup that holds every game of All (then All holds the same
     *         games); null while All has no game or pools games of two matchups (Epic 24, OQ-14: no band fits a mix)
     */
    private static LarvaMatchupBucket allRatingBucket( final Map< LarvaMatchupBucket, BucketAccumulator > buckets,
            final List< LarvaMatchupBucket > playerBuckets ) {
        final int allGames = buckets.get( LarvaMatchupBucket.ALL ).games;
        if ( allGames == 0 )
            return null;
        for ( final LarvaMatchupBucket bucket : playerBuckets )
            if ( bucket != LarvaMatchupBucket.ALL && buckets.get( bucket ).games == allGames )
                return bucket;
        return null;
    }

    /** @return the game's player-games of the tracked player's race: its Zerg players, or its Terran or Protoss player of that race */
    private static List< LarvaAggregationPlayerRecord > recordsOf( final LarvaAggregationGameRecord game, final LarvaTrackedPlayer player ) {
        if ( player.isZerg() )
            return game.getZergPlayers();
        final List< LarvaAggregationPlayerRecord > records = new ArrayList<>();
        for ( final LarvaAggregationPlayerRecord record : game.getTerranProtossPlayers() )
            if ( LarvaTrackedPlayerSelector.terranProtossRace( record ) == player.getRace() )
                records.add( record );
        return records;
    }

    private static String describe( final LarvaAggregationGameRecord game, final LarvaAggregationPlayerRecord record ) {
        return String.valueOf( game.getReplayFile() == null ? null : game.getReplayFile().getFileName() ) + " (" + record.getName() + ")";
    }

    /** True if the game has Zerg player-games and every one of them has an unknown matchup (omitted, so no date range). */
    private static boolean isOnlyUnknownMatchup( final LarvaAggregationGameRecord game ) {
        if ( game.getZergPlayers().isEmpty() )
            return false;
        for ( final LarvaAggregationPlayerRecord record : game.getZergPlayers() )
            if ( record.getMatchup() != null )
                return false;
        return true;
    }

    /** Mean of non-negative values, rounded half-up to a whole number; null if k is 0. */
    static Long meanHalfUp( final long sum, final int k ) {
        if ( k <= 0 )
            return null;
        return Long.valueOf( ( 2L * sum + k ) / ( 2L * k ) );
    }

    /**
     * @param loops loops in any order, not changed
     * @return the median (even count: mean of the two middle values, half up, as Python's statistics.median before rounding); null
     *         for an empty list
     */
    static Integer medianHalfUp( final List< Integer > loops ) {
        if ( loops.isEmpty() )
            return null;
        final List< Integer > sorted = new ArrayList<>( loops );
        Collections.sort( sorted );
        final int middle = sorted.size() / 2;
        if ( sorted.size() % 2 == 1 )
            return sorted.get( middle );
        final long sum = (long) sorted.get( middle - 1 ).intValue() + sorted.get( middle ).intValue();
        return Integer.valueOf( (int) ( ( sum + 1L ) / 2L ) );
    }

    private static int toInt( final long value, final String context ) {
        if ( value < Integer.MIN_VALUE || value > Integer.MAX_VALUE )
            throw new IllegalStateException( "Summed count does not fit an int: " + context + " = " + value );
        return (int) value;
    }

    /** @return where the ranks compare, with the right plural (Epic 34: "in these 1 games" before) */
    static String levelText( final int games, final double median, final boolean withHub ) {
        if ( games == 1 )
            return String.format( Locale.ROOT, "this player's level in this game (%,d MMR, Europe scale%s)", Long.valueOf( Math.round( median ) ),
                    withHub ? "; without an MMR, at " + LarvaHubLeague.get() + ", the hub's league" : "" );
        return String.format( Locale.ROOT, "this player's level in these %d games (median %,d MMR, Europe scale%s)", Integer.valueOf( games ),
                Long.valueOf( Math.round( median ) ), withHub ? "; games without an MMR at " + LarvaHubLeague.get() + ", the hub's league" : "" );
    }

    /** Running sums of one bucket of one player. */
    private static final class BucketAccumulator {

        private final LarvaMatchupBucket bucket;

        /**
         * The bands the bucket is ranked against: the bucket itself, the matchup against Zerg for a Terran or Protoss player's All, or null
         * for none (Epic 24); set before the cells are built.
         */
        private LarvaMatchupBucket ratingBucket;

        private int games;

        /** Epic 23: the pooled production sums per window, and the games that have the window. */
        private final Map< String, WindowSums > productionSums = new HashMap<>();

        private final Map< String, Integer > productionGames = new HashMap<>();

        private final Map< LarvaGamePhase, PhaseSums > phaseSums = new EnumMap<>( LarvaGamePhase.class );

        private final Map< LarvaMilestone, List< Integer > > milestoneLoops = new EnumMap<>( LarvaMilestone.class );

        /** Epic 21: pooled supply numbers over the games with a supply analysis. */
        private int supplyGames;

        private int supplyBlocks;

        private int preventiveProviders;

        private int blockEndingProviders;

        private final List< Integer > blockedLoops = new ArrayList<>();

        /** Epic 27, OQ-2: games whose player started with fewer workers than the bands' games; one of them leaves the bucket unranked */
        private int unrankedGames;

        /** @return the bucket whose bands rank the pooled values; null (no ranks) when a game started with fewer workers (OQ-2) */
        private LarvaMatchupBucket rankingBucket() {
            return unrankedGames > 0 ? null : ratingBucket;
        }

        BucketAccumulator( final LarvaMatchupBucket bucket, final LarvaMatchupBucket ratingBucket ) {
            this.bucket = bucket;
            this.ratingBucket = ratingBucket;
            for ( final LarvaGamePhase phase : LarvaGamePhase.values() )
                phaseSums.put( phase, new PhaseSums() );
            for ( final LarvaMilestone milestone : LarvaMilestone.values() )
                milestoneLoops.put( milestone, new ArrayList< Integer >() );
        }

        /** Epic 27, S13: the Europe-scale MMR of every game with one. */
        private final List< Double > europeMmrs = new ArrayList<>();

        /** @return the pool's level: the median MMR of its games, a game without one at the hub's league (OQ-14); n/a with an unranked game */
        LarvaRater rater() {
            if ( unrankedGames > 0 )
                return LarvaRater.UNRANKED;
            final LarvaRater hub = LarvaRater.ofLeagueTier( LarvaHubLeague.get(), LarvaHubLeague.SOURCE, LarvaLeagueLimits.get() );
            final int withoutMmr = games - europeMmrs.size();
            if ( europeMmrs.isEmpty() && hub.isPro() )
                return hub;
            final List< Double > all = new ArrayList<>( europeMmrs );
            if ( withoutMmr > 0 && !Double.isNaN( hub.getEuropeMmr() ) )
                for ( int i = 0; i < withoutMmr; i++ )
                    all.add( Double.valueOf( hub.getEuropeMmr() ) );
            if ( all.isEmpty() )
                return LarvaRater.LEVEL_ONLY;
            Collections.sort( all );
            final double median = all.size() % 2 == 1 ? all.get( all.size() / 2 ).doubleValue()
                    : ( all.get( all.size() / 2 - 1 ).doubleValue() + all.get( all.size() / 2 ).doubleValue() ) / 2.0d;
            return LarvaRater.ofEuropeMmr( median, levelText( all.size(), median, all.size() > europeMmrs.size() ) );
        }

        void add( final LarvaAggregationPlayerRecord record ) {
            games++;
            if ( !record.isRanked() )
                unrankedGames++;
            if ( record.getEuropeMmr() != null )
                europeMmrs.add( record.getEuropeMmr() );
            for ( final LarvaGamePhase phase : LarvaGamePhase.values() ) {
                final PhaseSums sums = phaseSums.get( phase );
                final LarvaPhaseStats stats = record.getPhaseStats().get( phase );
                if ( stats != null )
                    sums.add( stats );
                final RhythmPhaseStats rhythm = record.getRhythmStats().get( phase );
                if ( rhythm != null )
                    sums.addRhythm( rhythm );
                final double[] capacity = record.getZergCapacity().get( phase );
                if ( capacity != null ) {
                    sums.capacity += capacity[ 0 ];
                    sums.moneyForLarva += capacity[ 1 ];
                }
                final Long endMs = record.getPhaseEndDisplayMs().get( phase );
                if ( endMs != null ) {
                    sums.endMsSum += endMs.longValue();
                    sums.reached++;
                }
            }
            for ( final LarvaMilestone milestone : LarvaMilestone.values() ) {
                final Integer loop = record.getMilestoneLoops().get( milestone );
                if ( loop != null )
                    milestoneLoops.get( milestone ).add( loop );
            }
            addProduction( record.getProduction() );
            if ( record.hasSupply() ) {
                supplyGames++;
                supplyBlocks += record.getSupplyBlocks();
                preventiveProviders += record.getPreventiveProviders();
                blockEndingProviders += record.getBlockEndingProviders();
                blockedLoops.add( Integer.valueOf( record.getBlockedLoops() ) );
            }
        }

        /** Epic 23: adds a Terran or Protoss game's windows; 0:00 to 6:00 only for a game that lasts until 6:12, as in the bands. */
        private void addProduction( final ProductionGameSums production ) {
            if ( production == null )
                return;
            for ( final String window : ProductionGameSums.WINDOWS ) {
                final WindowSums sums = production.get( window );
                if ( sums == null || PlayerSkillMetrics.TO6MIN.equals( window )
                        && production.getEndLoop() < LarvaProductionBenchmarkRatingFormatter.TO6MIN_RANKED_FROM_LOOP )
                    continue;
                final WindowSums pooled = productionSums.get( window );
                productionSums.put( window, pooled == null ? sums : pooled.plus( sums ) );
                final Integer count = productionGames.get( window );
                productionGames.put( window, Integer.valueOf( count == null ? 1 : count.intValue() + 1 ) );
            }
        }

        /** Epic 23: the pooled windows, each ranked against the production bands of the rating bucket. */
        Map< String, LarvaAggregatedProductionCell > buildProductionCells() {
            final Map< String, LarvaAggregatedProductionCell > cells = new LinkedHashMap<>();
            final LarvaRater rater = rater();
            for ( final String window : ProductionGameSums.WINDOWS ) {
                final WindowSums pooled = productionSums.get( window );
                final Map< Metric, LarvaRanking > rankings = new EnumMap<>( Metric.class );
                if ( pooled != null )
                    for ( final Metric metric : Metric.values() )
                        rankings.put( metric, PRODUCTION_RATINGS.rank( metric, rankingBucket(), window, LarvaAggregatedProductionCell.value( metric, pooled ),
                                rater ) );
                final Integer windowGames = productionGames.get( window );
                cells.put( window, new LarvaAggregatedProductionCell( window, pooled, windowGames == null ? 0 : windowGames.intValue(), games, rankings ) );
            }
            return cells;
        }

        /** Epic 21: the preventive share pooled over the games (as the larva rows), rated against the supply bands of the bucket. */
        LarvaAggregatedSupplyCell buildSupplyCell() {
            final LarvaRanking ranking = supplyGames == 0 || unrankedGames > 0 ? LarvaRanking.NOT_AVAILABLE
                    : SUPPLY_RATINGS.rank( ratingBucket, preventiveProviders, blockEndingProviders, supplyBlocks, rater() );
            return new LarvaAggregatedSupplyCell( preventiveProviders, blockEndingProviders, supplyBlocks, supplyGames, medianHalfUp( blockedLoops ),
                    ranking );
        }

        Map< LarvaGamePhase, LarvaAggregatedPhaseCell > buildPhaseCells() {
            final Map< LarvaGamePhase, LarvaAggregatedPhaseCell > cells = new EnumMap<>( LarvaGamePhase.class );
            final LarvaRater rater = rater(); // Epic 27: the pool's level (S13); n/a with an unranked game (OQ-2)
            for ( final LarvaGamePhase phase : LarvaGamePhase.values() ) {
                final PhaseSums sums = phaseSums.get( phase );
                final LarvaPhaseStats pooled = sums.pool( phase, bucket );
                final Double spawned = pooled == null ? null : pooled.getSpawnedLarvaPerHatchPerMinute();
                final Double missed = pooled == null ? null : pooled.getMissedLarvaPerHatchPerMinute();
                // END has no benchmark anchors, so the formatter itself answers n/a (D-3).
                final LarvaRanking spawnedRanking = spawned == null ? null : RATINGS.rankSpawnedLarva( phase, spawned, rater );
                final LarvaRanking missedRanking = missed == null ? null : RATINGS.rankMissedLarva( phase, missed, rater );
                // Epic 22: pooled as the larva rows: summed kept-gap loops / kept gaps, summed wait loops / waited larva
                final Double gapLoops = sums.keptGaps == 0 ? null : Double.valueOf( (double) sums.keptGapLoops / sums.keptGaps );
                final Double meanRounds = sums.rhythmGames == 0 ? null : Double.valueOf( (double) sums.rounds / sums.rhythmGames );
                final Double waitLoops = sums.waitedLarva == 0 ? null : Double.valueOf( (double) sums.waitLoops / sums.waitedLarva );
                final LarvaRanking gapRanking = gapLoops == null ? null : RATINGS.rankSpendingGap( phase, gapLoops, rater );
                // Epic 30: pooled as the Terran and Protoss capacity: summed capacity / summed money for larva
                final Double capacity = sums.moneyForLarva <= 0.0d ? null : Double.valueOf( sums.capacity / sums.moneyForLarva );
                final LarvaRanking capacityRanking = capacity == null ? null : RATINGS.rankProductionCapacity( phase, capacity, rater );
                cells.put( phase, new LarvaAggregatedPhaseCell( phase, pooled, spawnedRanking, missedRanking,
                        meanHalfUp( sums.endMsSum, sums.reached ), sums.reached, games, gapLoops, meanRounds, gapRanking, waitLoops, capacity,
                        capacityRanking ) );
            }
            return cells;
        }

        Map< LarvaMilestone, LarvaAggregatedMilestoneCell > buildMilestoneCells() {
            final Map< LarvaMilestone, LarvaAggregatedMilestoneCell > cells = new EnumMap<>( LarvaMilestone.class );
            final LarvaRater rater = rater();
            for ( final LarvaMilestone milestone : LarvaMilestone.values() ) {
                final List< Integer > loops = milestoneLoops.get( milestone );
                final Integer median = medianHalfUp( loops );
                cells.put( milestone, new LarvaAggregatedMilestoneCell( milestone, median, loops.size(), games,
                        MILESTONE_RATINGS.rank( milestone, rankingBucket(), median, rater ) ) );
            }
            return cells;
        }
    }

    /** Running sums of one phase. */
    private static final class PhaseSums {

        private long missed;

        private long missedInject;

        private long spawned;

        private long hatchEligibleLoops;

        private long injectEligibleLoops;

        private long injectActiveLoops;

        private int statsCount;

        private long endMsSum;

        private int reached;

        /** Epic 22: the spending rhythm, summed over the games that have it in this phase. */
        private int rhythmGames;

        private long keptGaps;

        private long keptGapLoops;

        private long rounds;

        private long waitedLarva;

        private long waitLoops;

        /** Epic 30: the Zerg production capacity and the money for larva, summed over the games with the phase. */
        private double capacity;

        private double moneyForLarva;

        void addRhythm( final RhythmPhaseStats stats ) {
            rhythmGames++;
            keptGaps += stats.getKeptGaps();
            keptGapLoops += stats.getKeptGapLoops();
            rounds += stats.getRounds();
            waitedLarva += stats.getWaitedLarva();
            waitLoops += stats.getWaitLoops();
        }

        void add( final LarvaPhaseStats stats ) {
            statsCount++;
            missed += stats.getMissedLarvaCount();
            missedInject += stats.getMissedInjectLarvaCount();
            spawned += stats.getTotalSpawnedLarvaCount();
            hatchEligibleLoops += stats.getHatchEligibleLoops();
            injectEligibleLoops += stats.getInjectEligibleLoops();
            injectActiveLoops += stats.getInjectActiveLoops();
        }

        /** @return the pooled stats, or null if no player-game had stats for the phase */
        LarvaPhaseStats pool( final LarvaGamePhase phase, final LarvaMatchupBucket bucket ) {
            if ( statsCount == 0 )
                return null;
            final String where = bucket + "/" + phase;
            return new LarvaPhaseStats( phase, null, toInt( missed, where + " missed" ), toInt( missedInject, where + " missedInject" ),
                    toInt( spawned, where + " spawned" ), hatchEligibleLoops, injectEligibleLoops, injectActiveLoops );
        }
    }
}
