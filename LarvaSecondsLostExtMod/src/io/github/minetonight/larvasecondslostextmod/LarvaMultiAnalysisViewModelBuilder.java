package io.github.minetonight.larvasecondslostextmod;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.Locale;
import java.util.TimeZone;

/**
 * Turns a {@link LarvaAggregationResult} into the display model of the multi page (E17-S15, FR-8, FR-12 to FR-14). Pure
 * and stateless; no cell is ever empty: a missing value reads {@code n/a} (user decision 2026-11-24).
 *
 * <p>Epic 23 (E23-S23, 3.9): a Terran or Protoss player gets an All and a TvZ (or PvZ) table ({@link LarvaMultiTerranProtossTables}).
 * The two columns are built row by row; when a Zerg player is tracked, the rows follow the Zerg tables and the XvZ table sits on the row
 * of the same games seen from the Zerg (TvZ beside ZvT, PvZ beside ZvP), the other rows of that column stay empty (a null table).
 * Without a Zerg player the rows are All, then XvZ. A run with only Zerg as the target race shows the page as before.</p>
 */
final class LarvaMultiAnalysisViewModelBuilder {

    /** Row labels of a matchup table, in display order (FR-12); Epic 30: the capacity ranking only when the band file ranks it. */
    static final String[] PHASE_ROW_LABELS = phaseRowLabels( LarvaPhaseBenchmarkRatingFormatter.hasCapacityBands() );

    /** @return the matchup table's row labels: those of the replay page with the average phase end first */
    static String[] phaseRowLabels( final boolean capacityRanked ) {
        final String[] labels = LarvaPhaseTableViewModels.rowLabels( capacityRanked );
        labels[ 0 ] = "Avg phase end [m:ss]";
        return labels;
    }

    static final String HELP_LINE = "Ranking rows compare the player's averages (milestones: medians; preventive overlords and larva spending gap: pooled over the games) with per-game benchmark bands; they sit closer to the middle than single games.";

    /** The help line of a run with Terran or Protoss as a target race (E23-S23). */
    static final String HELP_LINE_RACES = "Ranking rows compare each player's averages with the per-game benchmark bands of the player's race and"
            + " matchup (milestones: medians; all other rows: pooled over the games); they sit closer to the middle than single games."
            + " All games is ranked while its games are in one matchup.";

    /** Epic 21: the Supply Management table, under the milestones. */
    static final String SUPPLY_TITLE = "Supply Management (preventive overlords pooled over the games)";

    static final String SUPPLY_CORNER_LABEL = "Supply";

    static final String[] SUPPLY_ROW_LABELS = new String[] { "Preventive overlords", "        \"        ranking", "Supply blocks / game",
        "Blocked / game (median)" };

    static final String MILESTONE_TITLE = "Milestones (median time, reached / games)";

    static final String MILESTONE_CORNER_LABEL = "Milestone";

    /**
     * Label of every milestone ranking row (E20-S11): a ditto mark under the milestone of the row above, then {@code ranking}, so the
     * time rows and the ranking rows read alternating. The spaces place the mark under the milestone name in the page font.
     */
    static final String MILESTONE_RANKING_ROW_LABEL = "        \"        ranking";

    private static final String EM_DASH = " — ";

    private LarvaMultiAnalysisViewModelBuilder() {
    }

    /**
     * @param result the aggregation result
     * @param locale locale of the header dates
     * @param timeZone time zone of the header dates
     * @return the immutable view model
     */
    static LarvaMultiAnalysisViewModel build( final LarvaAggregationResult result, final Locale locale, final TimeZone timeZone ) {
        final String summary = result.getFilterSummary().toText();
        final LarvaMultiAnalysisOptions options = result.getFilterSummary().getOptions();
        final List< String > skipped = skippedLines( result );
        if ( result.getPlayers().isEmpty() || result.getDistinctGameCount() == 0 )
            return new LarvaMultiAnalysisViewModel( null, summary, null, emptyMessage( options ),
                    new ArrayList< LarvaMultiAnalysisViewModel.PlayerSection >(), skipped );
        final List< LarvaMatchupBucket > rows = phaseRows( result.getPlayers() );
        final List< LarvaMultiAnalysisViewModel.PlayerSection > sections = new ArrayList<>();
        for ( final LarvaAggregationResult.PlayerResult player : result.getPlayers() )
            sections.add( new LarvaMultiAnalysisViewModel.PlayerSection( heading( player, options ), player.getPlayer().getRace(),
                    player.getPlayer().isZerg() ? playerTables( player, rows ) : terranProtossTables( player, rows ) ) );
        return new LarvaMultiAnalysisViewModel( header( result, locale, timeZone ), summary, zergOnly( options ) ? HELP_LINE : HELP_LINE_RACES, null,
                sections, skipped );
    }

    /** @return true for the page as before epic 23: Zerg is the only target race */
    private static boolean zergOnly( final LarvaMultiAnalysisOptions options ) {
        return !options.hasTerranOrProtoss();
    }

    /** @return {@code No eligible Zerg games in the selection}, {@code No eligible Zerg or Terran games in the selection} */
    static String emptyMessage( final LarvaMultiAnalysisOptions options ) {
        return zergOnly( options ) ? LarvaMultiAnalysisViewModel.EMPTY_MESSAGE : "No eligible " + options.racesText() + " games in the selection";
    }

    /** Epic 24 (3.5): the phase-table rows of the page, one per matchup pair, named by the pair's first bucket, in display order. */
    static final List< LarvaMatchupBucket > PAIR_ROWS = java.util.Collections.unmodifiableList( java.util.Arrays.asList( LarvaMatchupBucket.ALL,
            LarvaMatchupBucket.ZVP, LarvaMatchupBucket.ZVT, LarvaMatchupBucket.ZVZ, LarvaMatchupBucket.TVP, LarvaMatchupBucket.TVT,
            LarvaMatchupBucket.PVP ) );

    /** @return the row of a bucket's table: PvZ on the row of ZvP, TvZ on ZvT's, PvT on TvP's (the same games), any other its own */
    static LarvaMatchupBucket pairRow( final LarvaMatchupBucket bucket ) {
        switch ( bucket ) {
            case PVZ :
                return LarvaMatchupBucket.ZVP;
            case TVZ :
                return LarvaMatchupBucket.ZVT;
            case PVT :
                return LarvaMatchupBucket.TVP;
            default :
                return bucket;
        }
    }

    /**
     * @return the page's phase-table rows: the pairs of {@link #PAIR_ROWS} that a tracked player has a table for. A page of Zerg players
     *         has All, ZvP, ZvT and ZvZ as before epic 24; a Terran adds TvP and TvT under them, TvZ sitting beside ZvT.
     */
    static List< LarvaMatchupBucket > phaseRows( final List< LarvaAggregationResult.PlayerResult > players ) {
        final Set< LarvaMatchupBucket > used = EnumSet.noneOf( LarvaMatchupBucket.class );
        for ( final LarvaAggregationResult.PlayerResult player : players )
            for ( final LarvaMatchupBucket bucket : player.getBuckets() )
                used.add( pairRow( bucket ) );
        final List< LarvaMatchupBucket > rows = new ArrayList<>();
        for ( final LarvaMatchupBucket row : PAIR_ROWS )
            if ( used.contains( row ) )
                rows.add( row );
        return rows;
    }

    /** @return the player's bucket on the row, or null for an empty cell */
    private static LarvaMatchupBucket bucketOnRow( final LarvaAggregationResult.PlayerResult player, final LarvaMatchupBucket row ) {
        for ( final LarvaMatchupBucket bucket : player.getBuckets() )
            if ( pairRow( bucket ) == row )
                return bucket;
        return null;
    }

    /** @return the player's name; with Terran or Protoss as a target, followed by the race: {@code Clem (EU) — Terran} */
    private static String heading( final LarvaAggregationResult.PlayerResult player, final LarvaMultiAnalysisOptions options ) {
        return zergOnly( options ) ? playerName( player ) : playerName( player ) + EM_DASH + player.getPlayer().getRace().getDisplayName();
    }

    /**
     * @param rows the page's phase-table rows ({@link #phaseRows}): each of the player's tables sits on the row of its matchup pair
     *            (Epic 24, 3.5; before: TvZ beside ZvT, PvZ beside ZvP)
     * @return the player's column: milestones, supply, then a phase table or null (an empty cell) per row
     */
    static List< LarvaTableViewModel > terranProtossTables( final LarvaAggregationResult.PlayerResult player, final List< LarvaMatchupBucket > rows ) {
        final List< LarvaTableViewModel > tables = new ArrayList<>();
        tables.add( LarvaMultiTerranProtossTables.milestoneTable( player ) );
        tables.add( LarvaMultiTerranProtossTables.supplyTable( player ) );
        for ( final LarvaMatchupBucket row : rows ) {
            final LarvaMatchupBucket bucket = bucketOnRow( player, row );
            tables.add( bucket == null ? null : LarvaMultiTerranProtossTables.phaseTable( player, bucket ) );
        }
        return tables;
    }

    /**
     * @return {@code Averaged larva stats for A, B for 37 replays from <start> to <end>} (AC-8.1); with Terran or Protoss as a target the
     *         races replace "larva": {@code Averaged Zerg and Terran stats for ...}
     */
    static String header( final LarvaAggregationResult result, final Locale locale, final TimeZone timeZone ) {
        final StringBuilder names = new StringBuilder();
        for ( final LarvaAggregationResult.PlayerResult player : result.getPlayers() ) {
            if ( names.length() > 0 )
                names.append( ", " );
            names.append( playerName( player ) );
        }
        final int n = result.getDistinctGameCount();
        final LarvaMultiAnalysisOptions options = result.getFilterSummary().getOptions();
        final String stats = zergOnly( options ) ? "larva" : options.racesText().replace( " or ", " and " );
        final StringBuilder sb = new StringBuilder( "Averaged " ).append( stats ).append( " stats for " ).append( names ).append( " for " ).append( n )
                .append( n == 1 ? " replay" : " replays" );
        if ( result.getStartDate() != null && result.getEndDate() != null )
            sb.append( ' ' ).append( LarvaShortDateFormatter.formatRange( result.getStartDate(), result.getEndDate(), locale, timeZone ) );
        return sb.toString();
    }

    private static String playerName( final LarvaAggregationResult.PlayerResult player ) {
        final String name = player.getPlayer().getDisplayName();
        if ( name == null || name.trim().length() == 0 )
            return player.getPlayer().getIdentityKey();
        return LarvaRegionNames.withRegionSuffix( name, player.getPlayer().getIdentityKey() );
    }

    private static List< LarvaTableViewModel > playerTables( final LarvaAggregationResult.PlayerResult player, final List< LarvaMatchupBucket > rows ) {
        final List< LarvaTableViewModel > tables = new ArrayList<>();
        // CR-1.3: the small milestone table comes first, then All / ZvP / ZvT / ZvZ (Epic 24: empty cells on the T/P rows below).
        tables.add( milestoneTable( player ) );
        tables.add( supplyTable( player ) ); // Epic 21
        for ( final LarvaMatchupBucket row : rows )
            tables.add( LarvaMatchupBucket.ZERG_BUCKETS.contains( row ) ? phaseTable( player, row ) : null );
        return tables;
    }

    private static LarvaTableViewModel phaseTable( final LarvaAggregationResult.PlayerResult player, final LarvaMatchupBucket bucket ) {
        return phaseTable( player, bucket, PHASE_ROW_LABELS );
    }

    /** As above with the row labels given: {@link #phaseRowLabels(boolean)} (tests). */
    static LarvaTableViewModel phaseTable( final LarvaAggregationResult.PlayerResult player, final LarvaMatchupBucket bucket,
            final String[] rowLabels ) {
        final LarvaGamePhase[] phases = LarvaGamePhase.values();
        final String[] headers = new String[ phases.length ];
        final String[][] cells = new String[ rowLabels.length ][ phases.length ];
        final LarvaTableViewModel.Bold[][] bold = new LarvaTableViewModel.Bold[ rowLabels.length ][ phases.length ];
        final String[][] tooltips = new String[ rowLabels.length ][ phases.length ];
        for ( int column = 0; column < phases.length; column++ ) {
            final LarvaAggregatedPhaseCell cell = player.getPhaseCell( bucket, phases[ column ] );
            headers[ column ] = LarvaPhaseHeaderLabels.resolve( phases[ column ] );
            cells[ 0 ][ column ] = timeWithCount( cell.getMeanEndMs(), cell.getReachedCount(), cell.getGameCount() );
            cells[ 1 ][ column ] = LarvaStatFormat.formatPercent( cell.getInjectUptimePercent() );
            cells[ 2 ][ column ] = LarvaStatFormat.formatRate( cell.getMissedInjectPerHatchPerMinute() ); // after the uptime (2026-12-16)
            cells[ 3 ][ column ] = LarvaStatFormat.formatRate( cell.getSpawnedPerHatchPerMinute() );
            cells[ 4 ][ column ] = textOrNotAvailable( cell.getSpawnedRanking() );
            bold[ 4 ][ column ] = LarvaTableViewModel.boldLabel( cell.getSpawnedRankingValue() ); // E20-S12: league inside the bands
            tooltips[ 4 ][ column ] = LarvaTableViewModel.tooltipOf( cell.getSpawnedRankingValue() );
            cells[ 5 ][ column ] = LarvaStatFormat.formatRate( cell.getMissedPerHatchPerMinute() );
            cells[ 6 ][ column ] = textOrNotAvailable( cell.getMissedRanking() );
            bold[ 6 ][ column ] = LarvaTableViewModel.boldLabel( cell.getMissedRankingValue() );
            tooltips[ 6 ][ column ] = LarvaTableViewModel.tooltipOf( cell.getMissedRankingValue() );
            // Epic 22: pooled larva spending gap with mean rounds per game, its ranking, pooled larva wait (not rated: OQ-10)
            cells[ 7 ][ column ] = larvaGapText( cell );
            cells[ 8 ][ column ] = textOrNotAvailable( cell.getSpendingGapRanking() );
            bold[ 8 ][ column ] = LarvaTableViewModel.boldLabel( cell.getSpendingGapRankingValue() );
            tooltips[ 8 ][ column ] = LarvaTableViewModel.tooltipOf( cell.getSpendingGapRankingValue() );
            cells[ 9 ][ column ] = LarvaStatFormat.formatSeconds( cell.getLarvaWaitLoops() );
            cells[ 10 ][ column ] = LarvaTerranProtossTableViewModels.capacity( cell.getProductionCapacity() );
            if ( rowLabels.length > 11 ) {
                // Epic 30: the pooled capacity against the per-game curve at the pool's level, as the pooled larva spending gap
                final LarvaRanking capacityRanking = cell.getProductionCapacityRankingValue();
                cells[ 11 ][ column ] = capacityRanking == null ? LarvaStatFormat.NOT_AVAILABLE : capacityRanking.getText();
                bold[ 11 ][ column ] = LarvaTableViewModel.boldLabel( capacityRanking );
                tooltips[ 11 ][ column ] = LarvaTableViewModel.tooltipOf( capacityRanking );
            }
        }
        final int games = player.getGameCount( bucket );
        return new LarvaTableViewModel( bucketTitle( bucket, games ), LarvaTableViewModel.DEFAULT_CORNER_LABEL, headers, rowLabels, cells,
                bold ).withCellTooltips( tooltips );
    }

    /** @return {@code 15.7s (42 rounds)}: the pooled larva spending gap and the mean rounds per game, rounded; {@code n/a} without a kept gap */
    static String larvaGapText( final LarvaAggregatedPhaseCell cell ) {
        final Double rounds = cell.getMeanRounds();
        return LarvaStatFormat.formatGap( cell.getSpendingGapLoops(), rounds == null ? 0L : Math.round( rounds.doubleValue() ) );
    }

    private static LarvaTableViewModel milestoneTable( final LarvaAggregationResult.PlayerResult player ) {
        final LarvaMatchupBucket[] buckets = LarvaMatchupBucket.ZERG_BUCKETS.toArray( new LarvaMatchupBucket[ 0 ] );
        final LarvaMilestone[] milestones = LarvaMilestone.values();
        final String[] headers = new String[ buckets.length ];
        // E20-S06: each milestone has its time row, then its ranking row, as the larva rows of the phase tables.
        final String[] rowLabels = new String[ 2 * milestones.length ];
        final String[][] cells = new String[ 2 * milestones.length ][ buckets.length ];
        final LarvaTableViewModel.Bold[][] bold = new LarvaTableViewModel.Bold[ 2 * milestones.length ][ buckets.length ];
        final String[][] tooltips = new String[ 2 * milestones.length ][ buckets.length ];
        for ( int column = 0; column < buckets.length; column++ )
            headers[ column ] = buckets[ column ].getLabel();
        for ( int m = 0; m < milestones.length; m++ ) {
            final int row = 2 * m;
            rowLabels[ row ] = milestoneRowLabel( milestones[ m ] );
            rowLabels[ row + 1 ] = MILESTONE_RANKING_ROW_LABEL;
            for ( int column = 0; column < buckets.length; column++ ) {
                final LarvaAggregatedMilestoneCell cell = player.getMilestoneCell( buckets[ column ], milestones[ m ] );
                cells[ row ][ column ] = loopWithCount( cell.getMedianLoop(), cell.getReachedCount(), cell.getGameCount() );
                // E20-S11: only the time is bold (not the count), so the eye finds it among the counts and the ranking rows
                if ( cell.getMedianLoop() != null )
                    bold[ row ][ column ] = LarvaTableViewModel.bold( 0, LarvaGameClock.format( cell.getMedianLoop().intValue() ).length() );
                cells[ row + 1 ][ column ] = cell.getRanking();
                bold[ row + 1 ][ column ] = LarvaTableViewModel.boldLabel( cell.getRankingValue() ); // E20-S12: league inside the bands
                tooltips[ row + 1 ][ column ] = LarvaTableViewModel.tooltipOf( cell.getRankingValue() );
            }
        }
        return new LarvaTableViewModel( MILESTONE_TITLE, MILESTONE_CORNER_LABEL, headers, rowLabels, cells, bold ).withCellTooltips( tooltips );
    }

    /** Epic 21: per bucket the pooled preventive share (percent bold), its ranking, blocks per game and the median blocked time. */
    private static LarvaTableViewModel supplyTable( final LarvaAggregationResult.PlayerResult player ) {
        final LarvaMatchupBucket[] buckets = LarvaMatchupBucket.ZERG_BUCKETS.toArray( new LarvaMatchupBucket[ 0 ] );
        final String[] headers = new String[ buckets.length ];
        final String[][] cells = new String[ SUPPLY_ROW_LABELS.length ][ buckets.length ];
        final LarvaTableViewModel.Bold[][] bold = new LarvaTableViewModel.Bold[ SUPPLY_ROW_LABELS.length ][ buckets.length ];
        final String[][] tooltips = new String[ SUPPLY_ROW_LABELS.length ][ buckets.length ];
        for ( int column = 0; column < buckets.length; column++ ) {
            headers[ column ] = buckets[ column ].getLabel();
            supplyColumn( player.getSupplyCell( buckets[ column ] ), cells, bold, tooltips, column );
        }
        return new LarvaTableViewModel( SUPPLY_TITLE, SUPPLY_CORNER_LABEL, headers, SUPPLY_ROW_LABELS, cells, bold ).withCellTooltips( tooltips );
    }

    /** Fills one bucket's column of a Supply Management table: the share (percent bold), its ranking, blocks per game, blocked time. */
    static void supplyColumn( final LarvaAggregatedSupplyCell cell, final String[][] cells, final LarvaTableViewModel.Bold[][] bold,
            final String[][] tooltips, final int column ) {
        cells[ 0 ][ column ] = cell.getShareText();
        if ( cell.getBlockEndingProviders() > 0 )
            bold[ 0 ][ column ] = LarvaTableViewModel.bold( 0, cell.getShareText().indexOf( ' ' ) );
        cells[ 1 ][ column ] = textOrNotAvailable( cell.getRanking().getText() );
        bold[ 1 ][ column ] = LarvaTableViewModel.boldLabel( cell.getRanking() );
        tooltips[ 1 ][ column ] = LarvaTableViewModel.tooltipOf( cell.getRanking() );
        cells[ 2 ][ column ] = cell.getBlocksPerGameText();
        cells[ 3 ][ column ] = cell.getBlockedText();
    }

    /** @return {@code 100 supply used at:} or {@code 66 drones made by:} */
    static String milestoneRowLabel( final LarvaMilestone milestone ) {
        return milestoneRowLabel( milestone, LarvaRace.ZERG );
    }

    /** @return {@code 100 supply used at:}, {@code 66 drones made by:}, {@code 66 SCVs made by:} or {@code 66 probes made by:} */
    static String milestoneRowLabel( final LarvaMilestone milestone, final LarvaRace race ) {
        if ( milestone.getKind() == LarvaMilestone.Kind.SUPPLY )
            return milestone.getThreshold() + " supply used at:";
        return milestone.getLabel( race ) + ( milestone.getKind() == LarvaMilestone.Kind.QUEENS ? " trained by:" : " made by:" );
    }

    /** @return {@code All games — 12 games}, {@code ZvP — 0 games} (OQ-4) */
    static String bucketTitle( final LarvaMatchupBucket bucket, final int games ) {
        final String label = bucket == LarvaMatchupBucket.ALL ? "All games" : bucket.getLabel();
        return label + EM_DASH + games + ( games == 1 ? " game" : " games" );
    }

    /** @return {@code m:ss (k/n)}, or {@code n/a (k/n)} when no game reached it (D-9, OQ-13) */
    static String timeWithCount( final Long ms, final int reached, final int games ) {
        final String time = ms == null ? LarvaStatFormat.NOT_AVAILABLE : LarvaStatFormat.formatMinSec( ms.longValue() );
        return time + " (" + reached + "/" + games + ")";
    }

    /** @return {@code m:ss (k/n)} of a loop on the game clock, or {@code n/a (k/n)} when no game reached it (E20-S04) */
    static String loopWithCount( final Integer loop, final int reached, final int games ) {
        final String time = loop == null ? LarvaStatFormat.NOT_AVAILABLE : LarvaGameClock.format( loop.intValue() );
        return time + " (" + reached + "/" + games + ")";
    }

    private static String textOrNotAvailable( final String text ) {
        return text == null || text.trim().length() == 0 ? LarvaStatFormat.NOT_AVAILABLE : text;
    }

    private static List< String > skippedLines( final LarvaAggregationResult result ) {
        final List< String > lines = new ArrayList<>();
        for ( final LarvaSkippedReplay skipped : result.getSkipped() )
            lines.add( skipped.getFile() + EM_DASH + skipped.getReason() );
        return lines;
    }
}
