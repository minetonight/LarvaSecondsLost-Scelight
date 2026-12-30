package io.github.minetonight.larvasecondslostextmod;

/**
 * Immutable pooled result of one phase in one bucket of one tracked player (E17-S11, D-1, D-2, D-3, D-9).
 *
 * <p>Every value is <code>null</code> when its denominator is 0 (D-10, OQ-13); the view model turns <code>null</code> into
 * {@code n/a}. Rates come from {@link LarvaPhaseStats} built over the summed counts, so there is no second formula.</p>
 */
public final class LarvaAggregatedPhaseCell {

    private final LarvaGamePhase phase;

    private final LarvaPhaseStats pooledStats;

    private final Double missedPerHatchPerMinute;

    private final Double missedInjectPerHatchPerMinute;

    private final Double spawnedPerHatchPerMinute;

    private final Double injectUptimePercent;

    private final LarvaRanking spawnedRanking;

    private final LarvaRanking missedRanking;

    private final Long meanEndMs;

    private final int reachedCount;

    private final int gameCount;

    /** Epic 22: pooled spending gap in loops, mean rounds per game, the gap's ranking, pooled larva wait in loops (null: none). */
    private final Double spendingGapLoops;

    private final Double meanRounds;

    private final LarvaRanking spendingGapRanking;

    private final Double larvaWaitLoops;

    /** Epic 30: the pooled Zerg production capacity (1.0 = 100%), or null. */
    private final Double productionCapacity;

    /** Epic 30 in 5.0: the ranking of the pooled capacity's distance from its target, or null. */
    private final LarvaRanking productionCapacityRanking;

    LarvaAggregatedPhaseCell( final LarvaGamePhase phase, final LarvaPhaseStats pooled, final LarvaRanking spawnedRanking,
            final LarvaRanking missedRanking, final Long meanEndMs, final int reachedCount, final int gameCount ) {
        this( phase, pooled, spawnedRanking, missedRanking, meanEndMs, reachedCount, gameCount, null, null, null, null );
    }

    LarvaAggregatedPhaseCell( final LarvaGamePhase phase, final LarvaPhaseStats pooled, final LarvaRanking spawnedRanking,
            final LarvaRanking missedRanking, final Long meanEndMs, final int reachedCount, final int gameCount, final Double spendingGapLoops,
            final Double meanRounds, final LarvaRanking spendingGapRanking, final Double larvaWaitLoops ) {
        this( phase, pooled, spawnedRanking, missedRanking, meanEndMs, reachedCount, gameCount, spendingGapLoops, meanRounds, spendingGapRanking,
                larvaWaitLoops, null );
    }

    LarvaAggregatedPhaseCell( final LarvaGamePhase phase, final LarvaPhaseStats pooled, final LarvaRanking spawnedRanking,
            final LarvaRanking missedRanking, final Long meanEndMs, final int reachedCount, final int gameCount, final Double spendingGapLoops,
            final Double meanRounds, final LarvaRanking spendingGapRanking, final Double larvaWaitLoops, final Double productionCapacity ) {
        this( phase, pooled, spawnedRanking, missedRanking, meanEndMs, reachedCount, gameCount, spendingGapLoops, meanRounds, spendingGapRanking,
                larvaWaitLoops, productionCapacity, null );
    }

    /**
     * @param productionCapacity Epic 30: summed capacity / summed money for larva, or null
     * @param productionCapacityRanking its ranking (Epic 30 in 5.0), or null
     */
    LarvaAggregatedPhaseCell( final LarvaGamePhase phase, final LarvaPhaseStats pooled, final LarvaRanking spawnedRanking,
            final LarvaRanking missedRanking, final Long meanEndMs, final int reachedCount, final int gameCount, final Double spendingGapLoops,
            final Double meanRounds, final LarvaRanking spendingGapRanking, final Double larvaWaitLoops, final Double productionCapacity,
            final LarvaRanking productionCapacityRanking ) {
        this.productionCapacity = productionCapacity;
        this.productionCapacityRanking = productionCapacityRanking;
        this.spendingGapLoops = spendingGapLoops;
        this.meanRounds = meanRounds;
        this.spendingGapRanking = spendingGapRanking;
        this.larvaWaitLoops = larvaWaitLoops;
        this.phase = phase;
        this.pooledStats = pooled;
        this.missedPerHatchPerMinute = pooled == null ? null : pooled.getMissedLarvaPerHatchPerMinute();
        this.missedInjectPerHatchPerMinute = pooled == null ? null : pooled.getMissedInjectLarvaPerHatchPerMinute();
        this.spawnedPerHatchPerMinute = pooled == null ? null : pooled.getSpawnedLarvaPerHatchPerMinute();
        this.injectUptimePercent = pooled == null ? null : pooled.getInjectUptimePercentage();
        this.spawnedRanking = spawnedRanking;
        this.missedRanking = missedRanking;
        this.meanEndMs = meanEndMs;
        this.reachedCount = reachedCount;
        this.gameCount = gameCount;
    }

    public LarvaGamePhase getPhase() {
        return phase;
    }

    /** @return the pooled stats over the summed counts and loops (immutable), or null if no player-game had data; for dumps and tests */
    public LarvaPhaseStats getPooledStats() {
        return pooledStats;
    }

    /** @return pooled missed larva per hatchery per minute, or null */
    public Double getMissedPerHatchPerMinute() {
        return missedPerHatchPerMinute;
    }

    /** @return pooled missed inject larva per hatchery per minute, or null */
    public Double getMissedInjectPerHatchPerMinute() {
        return missedInjectPerHatchPerMinute;
    }

    /** @return pooled spawned larva per hatchery per minute, or null */
    public Double getSpawnedPerHatchPerMinute() {
        return spawnedPerHatchPerMinute;
    }

    /** @return pooled inject uptime in percent, or null */
    public Double getInjectUptimePercent() {
        return injectUptimePercent;
    }

    /** @return ranking text of the pooled spawned rate; {@code n/a} for END (D-3); null if there is no data */
    public String getSpawnedRanking() {
        return spawnedRanking == null ? null : spawnedRanking.getText();
    }

    /** @return the spawned ranking with its mark (a direction, Epic 27), or null without a rate */
    LarvaRanking getSpawnedRankingValue() {
        return spawnedRanking;
    }

    /** @return ranking text of the pooled missed rate; {@code n/a} for END (D-3); null if there is no data */
    public String getMissedRanking() {
        return missedRanking == null ? null : missedRanking.getText();
    }

    /** @return the missed ranking with its mark (a direction, Epic 27), or null without a rate */
    LarvaRanking getMissedRankingValue() {
        return missedRanking;
    }

    /** @return mean game time in display ms at which the phase ended (CR-1.1), over the player-games that reached the phase (D-9), or null if none did */
    public Long getMeanEndMs() {
        return meanEndMs;
    }

    /** @return k: player-games that reached the phase (duration &gt; 0) */
    public int getReachedCount() {
        return reachedCount;
    }

    /** @return n: player-games in the bucket */
    public int getGameCount() {
        return gameCount;
    }

    /** @return the pooled spending gap in loops (Epic 22), or null */
    public Double getSpendingGapLoops() {
        return spendingGapLoops;
    }

    /** @return the mean rounds per game in the phase, or null */
    public Double getMeanRounds() {
        return meanRounds;
    }

    /** @return {@code 15.7 (42)}: the pooled spending gap in seconds and the mean rounds per game, rounded; {@code n/a} without a kept gap */
    public String getSpendingGapText() {
        if ( spendingGapLoops == null )
            return LarvaStatFormat.NOT_AVAILABLE;
        return LarvaGameClock.formatSecondsTenths( spendingGapLoops ) + " (" + ( meanRounds == null ? 0L : Math.round( meanRounds.doubleValue() ) ) + ")";
    }

    /** @return the spending gap's ranking text, or null */
    public String getSpendingGapRanking() {
        return spendingGapRanking == null ? null : spendingGapRanking.getText();
    }

    /** @return the spending gap's ranking with its mark (a direction, Epic 27), or null */
    public LarvaRanking getSpendingGapRankingValue() {
        return spendingGapRanking;
    }

    /** @return the pooled larva wait in loops (Epic 22; not rated, OQ-10), or null */
    public Double getLarvaWaitLoops() {
        return larvaWaitLoops;
    }

    /** @return the pooled Zerg production capacity, summed capacity over summed money for larva (Epic 30); null without it */
    public Double getProductionCapacity() {
        return productionCapacity;
    }

    /** @return the ranking of the pooled capacity (Epic 30 in 5.0), or null */
    public LarvaRanking getProductionCapacityRankingValue() {
        return productionCapacityRanking;
    }

    /** @return the pooled larva wait in seconds with one decimal, or {@code n/a} */
    public String getLarvaWaitText() {
        return larvaWaitLoops == null ? LarvaStatFormat.NOT_AVAILABLE : LarvaGameClock.formatSecondsTenths( larvaWaitLoops );
    }
}
