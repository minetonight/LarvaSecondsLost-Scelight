package io.github.minetonight.larvasecondslostextmod;

import io.github.minetonight.larvasecondslostextmod.LarvaProductionBenchmarkRatingFormatter.Metric;
import io.github.minetonight.larvasecondslostextmod.production.PlayerSkillMetrics;
import io.github.minetonight.larvasecondslostextmod.production.WindowSums;

import java.util.List;

/**
 * The multi page's tables of a tracked Terran or Protoss player (E23-S23; epic 23, 3.9): the milestones with the two uptime rows, Supply
 * Management, and one phase table per bucket (All, then TvZ or PvZ). Every value is pooled over the games (Σ busy / Σ available and so
 * on) and ranked against the per-game bands of the player's matchup; the texts are the replay page's. Pure and stateless.
 */
final class LarvaMultiTerranProtossTables {

    /** The first row of a phase table, as the Zerg tables'. */
    static final String PHASE_END_ROW = LarvaMultiAnalysisViewModelBuilder.PHASE_ROW_LABELS[ 0 ];

    static final String MILESTONE_TITLE = "Milestones (median time, reached / games; uptimes pooled over the games)";

    static final String ARMY_UPTIME_ROW = "Army uptime, game [%]";

    /** The Terran row (2026-12-19): the army production gap over the game, pooled. */
    static final String ARMY_GAP_ROW = "Army production gap, game [s]";

    private LarvaMultiTerranProtossTables() {
    }

    /** @return the rows of the race's phase table: the replay page's, the phase span replaced by the mean phase end */
    static String[] phaseRowLabels( final LarvaRace race ) {
        final String[] rows = LarvaTerranProtossTableViewModels.phaseRowLabels( race );
        rows[ 0 ] = PHASE_END_ROW;
        return rows;
    }

    /** @return {@code CC uptime 0:00-6:00 [%]} or {@code Nexus uptime 0:00-6:00 [%]} */
    static String townhallUptimeRow( final LarvaRace race ) {
        return ( race == LarvaRace.TERRAN ? "CC" : "Nexus" ) + " uptime 0:00-6:00 [%]";
    }

    /** @return the bucket's phase table: a column per phase, a value row and its ranking row per rated metric */
    static LarvaTableViewModel phaseTable( final LarvaAggregationResult.PlayerResult player, final LarvaMatchupBucket bucket ) {
        final LarvaGamePhase[] phases = LarvaGamePhase.values();
        final String[] labels = phaseRowLabels( player.getPlayer().getRace() );
        final String[] headers = new String[ phases.length ];
        final String[][] cells = new String[ labels.length ][ phases.length ];
        final LarvaTableViewModel.Bold[][] bold = new LarvaTableViewModel.Bold[ labels.length ][ phases.length ];
        final String[][] tooltips = new String[ labels.length ][ phases.length ];
        for ( int column = 0; column < phases.length; column++ ) {
            headers[ column ] = LarvaPhaseHeaderLabels.resolve( phases[ column ] );
            final LarvaAggregatedPhaseCell phaseCell = player.getPhaseCell( bucket, phases[ column ] );
            final LarvaAggregatedProductionCell cell = player.getProductionCell( bucket, phases[ column ].name() );
            cells[ 0 ][ column ] = LarvaMultiAnalysisViewModelBuilder.timeWithCount( phaseCell.getMeanEndMs(), phaseCell.getReachedCount(),
                    phaseCell.getGameCount() );
            for ( int row = 1; row < labels.length; row++ ) {
                final Metric metric = LarvaTerranProtossTableViewModels.rankedMetric( labels[ row ] );
                if ( metric == null ) {
                    cells[ row ][ column ] = LarvaTerranProtossTableViewModels.pooledCell( labels[ row ], cell == null ? null : cell.getPooled(),
                            cell == null ? 0 : cell.getWindowGames() );
                    continue;
                }
                final LarvaRanking ranking = cell == null ? LarvaRanking.NOT_AVAILABLE : cell.getRanking( metric );
                LarvaPhaseTableViewModels.setRanking( cells, bold, tooltips, row, column, ranking );
            }
        }
        return gameLine( player.getProductionCell( bucket, PlayerSkillMetrics.GAME ) ).applyTo( new LarvaTableViewModel(
                LarvaMultiAnalysisViewModelBuilder.bucketTitle( bucket, player.getGameCount( bucket ) ), LarvaTableViewModel.DEFAULT_CORNER_LABEL,
                headers, labels, cells, bold ).withCellTooltips( tooltips ), labels );
    }

    /**
     * @param game the bucket's whole-game window, or null
     * @return the span line: the mean third townhall time and the mean army supply at 8:00 over the games that have them, with their
     *         counts and rankings: {@code Third base: 4:12 (9/12), like GM · Army supply at 8:00: 54 (11/12), ▼ like Gold}
     */
    static LarvaTerranProtossTableViewModels.GameLine gameLine( final LarvaAggregatedProductionCell game ) {
        final WindowSums pooled = game == null ? null : game.getPooled();
        final int games = game == null ? 0 : game.getGameCount();
        final Double third = pooled == null ? null : pooled.getMeanThirdTownhallLoop();
        final Double army = pooled == null ? null : pooled.getMeanArmySupply8();
        final String thirdText = third == null ? null
                : LarvaGameClock.format( (int) Math.round( third.doubleValue() ) ) + " (" + pooled.getThirdTownhallGames() + "/" + games + ")";
        final String armyText = army == null ? null : Math.round( army.doubleValue() ) + " (" + pooled.getArmySupply8Games() + "/" + games + ")";
        return LarvaTerranProtossTableViewModels.gameLine( thirdText, game == null ? LarvaRanking.NOT_AVAILABLE : game.getRanking( Metric.THIRD_TOWNHALL ),
                armyText, "n/a (0/" + games + ")", game == null ? LarvaRanking.NOT_AVAILABLE : game.getRanking( Metric.ARMY_SUPPLY_8 ) );
    }

    /**
     * @return the milestones per bucket, each with its ranking row, then the CC or Nexus uptime from 0:00 to 6:00 and the army uptime over
     *         the game with their ranking rows: the replay page's two uptime columns, pooled
     */
    static LarvaTableViewModel milestoneTable( final LarvaAggregationResult.PlayerResult player ) {
        final List< LarvaMatchupBucket > buckets = player.getBuckets();
        final LarvaRace race = player.getPlayer().getRace();
        final LarvaMilestone[] milestones = LarvaMilestone.of( race );
        final int rows = 2 * milestones.length + 4;
        final String[] headers = new String[ buckets.size() ];
        final String[] rowLabels = new String[ rows ];
        final String[][] cells = new String[ rows ][ buckets.size() ];
        final LarvaTableViewModel.Bold[][] bold = new LarvaTableViewModel.Bold[ rows ][ buckets.size() ];
        final String[][] tooltips = new String[ rows ][ buckets.size() ];
        for ( int m = 0; m < milestones.length; m++ ) {
            rowLabels[ 2 * m ] = LarvaMultiAnalysisViewModelBuilder.milestoneRowLabel( milestones[ m ], race );
            rowLabels[ 2 * m + 1 ] = LarvaMultiAnalysisViewModelBuilder.MILESTONE_RANKING_ROW_LABEL;
        }
        final int uptimes = 2 * milestones.length;
        rowLabels[ uptimes ] = townhallUptimeRow( race );
        rowLabels[ uptimes + 1 ] = LarvaMultiAnalysisViewModelBuilder.MILESTONE_RANKING_ROW_LABEL;
        rowLabels[ uptimes + 2 ] = race == LarvaRace.TERRAN ? ARMY_GAP_ROW : ARMY_UPTIME_ROW;
        rowLabels[ uptimes + 3 ] = LarvaMultiAnalysisViewModelBuilder.MILESTONE_RANKING_ROW_LABEL;
        for ( int column = 0; column < buckets.size(); column++ ) {
            final LarvaMatchupBucket bucket = buckets.get( column );
            headers[ column ] = bucket.getLabel();
            for ( int m = 0; m < milestones.length; m++ ) {
                final LarvaAggregatedMilestoneCell cell = player.getMilestoneCell( bucket, milestones[ m ] );
                cells[ 2 * m ][ column ] = LarvaMultiAnalysisViewModelBuilder.loopWithCount( cell.getMedianLoop(), cell.getReachedCount(),
                        cell.getGameCount() );
                if ( cell.getMedianLoop() != null )
                    bold[ 2 * m ][ column ] = LarvaTableViewModel.bold( 0, LarvaGameClock.format( cell.getMedianLoop().intValue() ).length() );
                LarvaPhaseTableViewModels.setRanking( cells, bold, tooltips, 2 * m + 1, column, cell.getRankingValue() );
            }
            uptimeRows( cells, bold, tooltips, uptimes, column, player.getProductionCell( bucket, PlayerSkillMetrics.TO6MIN ), Metric.WORKER_PRODUCTION );
            uptimeRows( cells, bold, tooltips, uptimes + 2, column, player.getProductionCell( bucket, PlayerSkillMetrics.GAME ), armyMetric( race ) );
        }
        return new LarvaTableViewModel( MILESTONE_TITLE, LarvaMultiAnalysisViewModelBuilder.MILESTONE_CORNER_LABEL, headers, rowLabels, cells, bold )
                .withCellTooltips( tooltips );
    }

    /** @return the army metric of the milestones table: the production gap for a Terran (2026-12-19), army production for a Protoss */
    static Metric armyMetric( final LarvaRace race ) {
        return race == LarvaRace.TERRAN ? Metric.ARMY_GAP : Metric.ARMY_PRODUCTION;
    }

    /** @return {@code 92%} for a share, {@code 8.2s} for the army production gap in loops */
    private static String valueText( final Metric metric, final Double value ) {
        return metric == Metric.ARMY_GAP ? LarvaStatFormat.formatSeconds( value ) : LarvaTerranProtossTableViewModels.percent( value );
    }

    /** The uptime row ({@code 92% (11/12)}, the percent bold as a milestone's time) and its ranking row. */
    private static void uptimeRows( final String[][] cells, final LarvaTableViewModel.Bold[][] bold, final String[][] tooltips, final int row,
            final int column,
            final LarvaAggregatedProductionCell cell, final Metric metric ) {
        final Double share = cell == null ? null : LarvaAggregatedProductionCell.value( metric, cell.getPooled() );
        final String percent = valueText( metric, share );
        cells[ row ][ column ] = uptimeText( cell, metric );
        if ( share != null )
            bold[ row ][ column ] = LarvaTableViewModel.bold( 0, percent.length() );
        final LarvaRanking ranking = cell == null ? LarvaRanking.NOT_AVAILABLE : cell.getRanking( metric );
        LarvaPhaseTableViewModels.setRanking( cells, bold, tooltips, row + 1, column, ranking );
    }

    /** @return {@code 92% (11/12)}: the pooled share and the games pooled of the bucket's games; {@code n/a (0/0)} without data */
    static String uptimeText( final LarvaAggregatedProductionCell cell, final Metric metric ) {
        final Double share = cell == null ? null : LarvaAggregatedProductionCell.value( metric, cell.getPooled() );
        return valueText( metric, share ) + " (" + ( cell == null ? 0 : cell.getWindowGames() ) + "/"
                + ( cell == null ? 0 : cell.getGameCount() ) + ")";
    }

    /** @return the Supply Management table in the race's words: the pooled preventive share, its ranking, blocks and blocked time */
    static LarvaTableViewModel supplyTable( final LarvaAggregationResult.PlayerResult player ) {
        final List< LarvaMatchupBucket > buckets = player.getBuckets();
        final String providers = LarvaSupplyVocabulary.of( player.getPlayer().getRace() ).provider( 2 );
        final String[] rowLabels = LarvaMultiAnalysisViewModelBuilder.SUPPLY_ROW_LABELS.clone();
        rowLabels[ 0 ] = "Preventive " + providers;
        final String[] headers = new String[ buckets.size() ];
        final String[][] cells = new String[ rowLabels.length ][ buckets.size() ];
        final LarvaTableViewModel.Bold[][] bold = new LarvaTableViewModel.Bold[ rowLabels.length ][ buckets.size() ];
        final String[][] tooltips = new String[ rowLabels.length ][ buckets.size() ];
        for ( int column = 0; column < buckets.size(); column++ ) {
            headers[ column ] = buckets.get( column ).getLabel();
            LarvaMultiAnalysisViewModelBuilder.supplyColumn( player.getSupplyCell( buckets.get( column ) ), cells, bold, tooltips, column );
        }
        return new LarvaTableViewModel( "Supply Management (preventive " + providers + " pooled over the games)",
                LarvaMultiAnalysisViewModelBuilder.SUPPLY_CORNER_LABEL, headers, rowLabels, cells, bold ).withCellTooltips( tooltips );
    }
}
