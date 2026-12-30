package io.github.minetonight.larvasecondslostextmod;

import io.github.minetonight.larvasecondslostextmod.rhythm.PlayerRhythmAnalysis;
import io.github.minetonight.larvasecondslostextmod.rhythm.RhythmPhaseStats;
import io.github.minetonight.larvasecondslostextmod.zergproduction.ZergProductionCapacity;

/** Builds {@link LarvaTableViewModel}s for the phase tables. */
final class LarvaPhaseTableViewModels {

    /** Epic 30: the Zerg production capacity row, worded as the Terran and Protoss one; value only until the 4.7 bands. */
    static final String PRODUCTION_CAPACITY = "Production capacity [%]";

    /** Row labels of the single-replay phase table, in display order. */
    static final String[] SINGLE_REPLAY_ROW_LABELS = new String[] {
        "Phase span",
        "Inject uptime [%]",
        "Inject-missed larva [lrv / htch / min]",
        "Larva gen [lrv / htch / min]",
        "larva gen ranking",
        "Larva missed [lrv / htch / min]",
        "larva missed ranking",
        "Larva gap [s]",
        "larva gap ranking",
        "Larva wait [s]",
        PRODUCTION_CAPACITY
    };

    private static final LarvaPhaseBenchmarkRatingFormatter RATING_FORMATTER = new LarvaPhaseBenchmarkRatingFormatter();

    private LarvaPhaseTableViewModels() {
    }

    /**
     * Builds the 11-row, 4-phase table of the single-replay page.
     *
     * @param table player phase table
     * @param report analysis report providing the replay time basis; <code>null</code> uses a plain 16 loops per second fallback
     * @return the view model (no title, corner label <code>Metric</code>)
     */
    static LarvaTableViewModel fromPlayerPhaseTable( final LarvaPlayerPhaseTable table, final LarvaAnalysisReport report ) {
        final PlayerRhythmAnalysis rhythm = report == null || table == null ? null : report.getRhythmAnalysisByPlayerName().get( table.getPlayerName() );
        return fromPlayerPhaseTable( table, rhythm, report );
    }

    /**
     * As {@link #fromPlayerPhaseTable(LarvaPlayerPhaseTable, LarvaAnalysisReport)} with the player's spending rhythm given (Epic 22).
     *
     * @param rhythm the player's spending rhythm, or <code>null</code> (its rows read {@code n/a})
     */
    static LarvaTableViewModel fromPlayerPhaseTable( final LarvaPlayerPhaseTable table, final PlayerRhythmAnalysis rhythm,
            final LarvaAnalysisReport report ) {
        final LarvaGamePhase[] phases = LarvaGamePhase.values();
        // Epic 27, OQ-2: no ranks for a player who started with fewer workers than the bands' games
        final boolean ranked = report == null || table == null || report.isRanked( table.getPlayerName() );
        final ZergProductionCapacity capacity = report == null || table == null ? null
                : report.getZergProductionByPlayerName().get( table.getPlayerName() );
        final String[] headers = new String[ phases.length ];
        final String[][] cells = new String[ SINGLE_REPLAY_ROW_LABELS.length ][ phases.length ];
        final LarvaTableViewModel.Bold[][] bold = new LarvaTableViewModel.Bold[ SINGLE_REPLAY_ROW_LABELS.length ][ phases.length ];
        for ( int column = 0; column < phases.length; column++ ) {
            final LarvaGamePhase phase = phases[ column ];
            headers[ column ] = LarvaPhaseHeaderLabels.resolve( phase );
            final LarvaPhaseStats stats = table.getPhaseStats( phase );
            final Double spawned = stats == null ? null : stats.getSpawnedLarvaPerHatchPerMinute();
            final Double missed = stats == null ? null : stats.getMissedLarvaPerHatchPerMinute();
            cells[ 0 ][ column ] = formatInterval( table.getPhaseInterval( phase ), report );
            cells[ 1 ][ column ] = LarvaStatFormat.formatPercent( stats == null ? null : stats.getInjectUptimePercentage() );
            // maintainer 2026-12-16: the inject-missed larva follows the inject uptime
            cells[ 2 ][ column ] = LarvaStatFormat.formatRate( stats == null ? null : stats.getMissedInjectLarvaPerHatchPerMinute() );
            cells[ 3 ][ column ] = LarvaStatFormat.formatRate( spawned );
            final LarvaRanking spawnedRanking = ranked ? RATING_FORMATTER.rankSpawnedLarva( phase, spawned ) : LarvaRanking.NOT_AVAILABLE;
            final LarvaRanking missedRanking = ranked ? RATING_FORMATTER.rankMissedLarva( phase, missed ) : LarvaRanking.NOT_AVAILABLE;
            cells[ 4 ][ column ] = spawnedRanking.getText();
            bold[ 4 ][ column ] = LarvaTableViewModel.boldLabel( spawnedRanking ); // E20-S12: the league inside the bands is bold
            cells[ 5 ][ column ] = LarvaStatFormat.formatRate( missed );
            cells[ 6 ][ column ] = missedRanking.getText();
            bold[ 6 ][ column ] = LarvaTableViewModel.boldLabel( missedRanking );
            // Epic 22: the larva gap (named spending gap until 2026-12-16) with its rounds, its ranking, and the larva wait (not rated: OQ-10)
            final RhythmPhaseStats rhythmStats = rhythm == null ? null : rhythm.getPhaseStats( phase );
            final Double gapLoops = rhythmStats == null ? null : rhythmStats.getSpendingGapLoops();
            cells[ 7 ][ column ] = formatSpendingGap( rhythmStats );
            final LarvaRanking gapRanking = ranked ? RATING_FORMATTER.rankSpendingGap( phase, gapLoops ) : LarvaRanking.NOT_AVAILABLE;
            cells[ 8 ][ column ] = gapRanking.getText();
            bold[ 8 ][ column ] = LarvaTableViewModel.boldLabel( gapRanking );
            cells[ 9 ][ column ] = LarvaStatFormat.formatSeconds( rhythmStats == null ? null : rhythmStats.getLarvaWaitLoops() );
            cells[ 10 ][ column ] = productionCapacity( capacity, table.getPhaseInterval( phase ) );
        }
        return new LarvaTableViewModel( null, LarvaTableViewModel.DEFAULT_CORNER_LABEL, headers, SINGLE_REPLAY_ROW_LABELS, cells, bold );
    }

    /** @return {@code 84% (under)}: the phase's production capacity (Epic 30); {@code n/a} without the analysis, the phase or income left for larva */
    static String productionCapacity( final ZergProductionCapacity capacity, final LarvaPhaseInterval interval ) {
        if ( capacity == null || interval == null || interval.getEndLoop() <= interval.getStartLoop() )
            return LarvaStatFormat.NOT_AVAILABLE;
        return LarvaTerranProtossTableViewModels.capacity( LarvaZergCapacity.phaseWindow( capacity, interval ).getRatio() );
    }

    /** @return {@code 15.7s (42 rounds)}: the mean of the kept gaps and the rounds of the phase; {@code n/a} without a kept gap */
    static String formatSpendingGap( final RhythmPhaseStats stats ) {
        return stats == null ? LarvaStatFormat.NOT_AVAILABLE : LarvaStatFormat.formatGap( stats.getSpendingGapLoops(), stats.getRounds() );
    }

    private static String formatInterval( final LarvaPhaseInterval interval, final LarvaAnalysisReport report ) {
        if ( interval == null || interval.getEndLoop() <= interval.getStartLoop() )
            return LarvaStatFormat.NOT_AVAILABLE;
        return LarvaGameClock.format( interval.getStartLoop() ) + "-" + LarvaGameClock.format( interval.getEndLoop() );
    }

}
