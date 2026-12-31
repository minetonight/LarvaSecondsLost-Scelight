package io.github.minetonight.larvasecondslostextmod;

import io.github.minetonight.larvasecondslostextmod.rhythm.PlayerRhythmAnalysis;
import io.github.minetonight.larvasecondslostextmod.rhythm.RhythmPhaseStats;
import io.github.minetonight.larvasecondslostextmod.zergproduction.ZergProductionCapacity;

import java.util.Arrays;

/** Builds {@link LarvaTableViewModel}s for the phase tables. */
final class LarvaPhaseTableViewModels {

    /** Epic 30: the Zerg production capacity row, worded as the Terran and Protoss one. */
    static final String PRODUCTION_CAPACITY = "Production capacity [%]";

    /** Epic 30 (4.7): its ranking row, only when the band file ranks it in a phase (the rated-set rule, maintainer 2026-12-26). */
    static final String CAPACITY_RANKING = "capacity ranking";

    /** Row labels of the single-replay phase table, in display order: 11 rows, 12 with the capacity ranking. */
    static final String[] SINGLE_REPLAY_ROW_LABELS = rowLabels( LarvaPhaseBenchmarkRatingFormatter.hasCapacityBands() );

    /** @return the row labels, with the capacity ranking row after the capacity row when {@code capacityRanked} */
    static String[] rowLabels( final boolean capacityRanked ) {
        final String[] base = new String[] {
            "Phase span",
            "Inject uptime [%]",
            "Inject-missed larva [lrv / htch / min]",
            "Larva gen [lrv / htch / min]",
            "larva gen ranking",
            "Larva missed [lrv / htch / min]",
            "larva missed ranking",
            "Larva spending gap [s]",
            "larva spending gap ranking",
            "Larva wait [s]",
            PRODUCTION_CAPACITY
        };
        if ( !capacityRanked )
            return base;
        final String[] labels = Arrays.copyOf( base, base.length + 1 );
        labels[ base.length ] = CAPACITY_RANKING;
        return labels;
    }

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
        return fromPlayerPhaseTable( table, rhythm, report, SINGLE_REPLAY_ROW_LABELS );
    }

    /** As above with the row labels given: {@link #rowLabels(boolean)} (tests). */
    static LarvaTableViewModel fromPlayerPhaseTable( final LarvaPlayerPhaseTable table, final PlayerRhythmAnalysis rhythm,
            final LarvaAnalysisReport report, final String[] rowLabels ) {
        final LarvaGamePhase[] phases = LarvaGamePhase.values();
        // Epic 27: the player's level (S13); no ranks for a player who started with fewer workers than the bands' games (OQ-2)
        final LarvaRater rater = report == null || table == null ? LarvaRater.LEVEL_ONLY : report.getRater( table.getPlayerName() );
        final ZergProductionCapacity capacity = report == null || table == null ? null
                : report.getZergProductionByPlayerName().get( table.getPlayerName() );
        final String[] headers = new String[ phases.length ];
        final String[][] cells = new String[ rowLabels.length ][ phases.length ];
        final LarvaTableViewModel.Bold[][] bold = new LarvaTableViewModel.Bold[ rowLabels.length ][ phases.length ];
        final String[][] tooltips = new String[ rowLabels.length ][ phases.length ];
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
            final LarvaRanking spawnedRanking = RATING_FORMATTER.rankSpawnedLarva( phase, spawned, rater );
            final LarvaRanking missedRanking = RATING_FORMATTER.rankMissedLarva( phase, missed, rater );
            setRanking( cells, bold, tooltips, 4, column, spawnedRanking ); // S13: the level, colored against the player's level
            cells[ 5 ][ column ] = LarvaStatFormat.formatRate( missed );
            setRanking( cells, bold, tooltips, 6, column, missedRanking );
            // Epic 22: the larva spending gap (named spending gap until 2026-12-16, larva gap until 5.0.1) with its rounds, its ranking, and the larva wait (not rated: OQ-10)
            final RhythmPhaseStats rhythmStats = rhythm == null ? null : rhythm.getPhaseStats( phase );
            final Double gapLoops = rhythmStats == null ? null : rhythmStats.getSpendingGapLoops();
            cells[ 7 ][ column ] = formatSpendingGap( rhythmStats );
            setRanking( cells, bold, tooltips, 8, column, RATING_FORMATTER.rankSpendingGap( phase, gapLoops, rater ) );
            cells[ 9 ][ column ] = LarvaStatFormat.formatSeconds( rhythmStats == null ? null : rhythmStats.getLarvaWaitLoops() );
            final Double ratio = capacityRatio( capacity, table.getPhaseInterval( phase ) );
            cells[ 10 ][ column ] = LarvaTerranProtossTableViewModels.capacity( ratio );
            if ( rowLabels.length > 11 )
                setRanking( cells, bold, tooltips, 11, column, RATING_FORMATTER.rankProductionCapacity( phase, ratio, rater ) );
        }
        return new LarvaTableViewModel( null, LarvaTableViewModel.DEFAULT_CORNER_LABEL, headers, rowLabels, cells, bold )
                .withCellTooltips( tooltips );
    }

    /** Puts a ranking into a table cell: its text, its marked part and its tooltip (Epic 27, S13). */
    static void setRanking( final String[][] cells, final LarvaTableViewModel.Bold[][] bold, final String[][] tooltips, final int row,
            final int column, final LarvaRanking ranking ) {
        cells[ row ][ column ] = ranking.getText();
        bold[ row ][ column ] = LarvaTableViewModel.boldLabel( ranking );
        tooltips[ row ][ column ] = ranking.getTooltip();
    }

    /** @return {@code 84% (under)}: the phase's production capacity (Epic 30); {@code n/a} without the analysis, the phase or income left for larva */
    static String productionCapacity( final ZergProductionCapacity capacity, final LarvaPhaseInterval interval ) {
        return LarvaTerranProtossTableViewModels.capacity( capacityRatio( capacity, interval ) );
    }

    /** @return the phase's capacity / income left for larva; null without the analysis, the phase or income left for larva */
    static Double capacityRatio( final ZergProductionCapacity capacity, final LarvaPhaseInterval interval ) {
        if ( capacity == null || interval == null || interval.getEndLoop() <= interval.getStartLoop() )
            return null;
        return LarvaZergCapacity.phaseWindow( capacity, interval ).getRatio();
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
