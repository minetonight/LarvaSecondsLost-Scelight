package io.github.minetonight.larvasecondslostextmod;

import io.github.minetonight.larvasecondslostextmod.LarvaProductionBenchmarkRatingFormatter.Metric;
import io.github.minetonight.larvasecondslostextmod.production.PlayerSkillMetrics;
import io.github.minetonight.larvasecondslostextmod.production.ProductionGameSums;
import io.github.minetonight.larvasecondslostextmod.production.WindowSums;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

/**
 * Deterministic text dump of a {@link LarvaAggregationResult} for integration diffs (E17-S12, epic §8). Machine
 * independent by construction: file names only (no folders), dates in UTC with a fixed pattern, numbers through
 * {@link LarvaStatFormat} and {@link Locale#ROOT}, fixed line separator {@code \n}, no run timestamps or durations.
 */
final class LarvaMultiAnalysisDumpFormatter {

    private static final String NL = "\n";

    private static final String DATE_PATTERN = "yyyy-MM-dd HH:mm:ss";

    private static final String NO_DATE = "none";

    /** @return the dump text, ending with a newline */
    String format( final LarvaAggregationResult result ) {
        final StringBuilder sb = new StringBuilder();
        sb.append( "== Multi analysis dump ==" ).append( NL );
        sb.append( "filter: " ).append( result.getFilterSummary().toText() ).append( NL );
        sb.append( "distinct eligible games: " ).append( result.getDistinctGameCount() ).append( NL );
        sb.append( "date range (UTC): " ).append( formatDate( result.getStartDate() ) ).append( " .. " ).append( formatDate( result.getEndDate() ) )
                .append( NL );
        appendSkipped( sb, result );
        sb.append( "tracked players: " ).append( result.getPlayers().size() ).append( NL );
        int rank = 0;
        for ( final LarvaAggregationResult.PlayerResult player : result.getPlayers() )
            appendPlayer( sb, ++rank, player );
        return sb.toString();
    }

    /**
     * System property the golden runs set (2026-12-16): the goldens are committed, and no player identity key may be, so their player lines
     * read {@code key=<redacted>}. Other dumps keep the key.
     */
    static final String REDACT_KEYS_PROPERTY = "larva.dump.redactKeys";

    static final String REDACTED_KEY = "<redacted>";

    private static String key( final String identityKey ) {
        return Boolean.getBoolean( REDACT_KEYS_PROPERTY ) ? REDACTED_KEY : identityKey;
    }

    private static void appendSkipped( final StringBuilder sb, final LarvaAggregationResult result ) {
        sb.append( "skipped: " ).append( result.getSkipped().size() ).append( NL );
        for ( final LarvaSkippedReplay skipped : result.getSkipped() )
            sb.append( "  " ).append( skipped.getFile() ).append( " | " ).append( skipped.getReason() ).append( NL );
    }

    private static void appendPlayer( final StringBuilder sb, final int rank, final LarvaAggregationResult.PlayerResult player ) {
        final LarvaTrackedPlayer tracked = player.getPlayer();
        sb.append( "player " ).append( rank ).append( ": name=" ).append( tracked.getDisplayName() ).append( " key=" ).append( key( tracked.getIdentityKey() ) )
                .append( " games=" ).append( tracked.getGameCount() ).append( " last=" ).append( formatDate( tracked.getLastGameDate() ) ).append( NL );
        if ( !tracked.isZerg() ) {
            appendTerranProtossPlayer( sb, player );
            return;
        }
        for ( final LarvaMatchupBucket bucket : LarvaMatchupBucket.ZERG_BUCKETS ) {
            sb.append( "  bucket " ).append( bucket ).append( " games=" ).append( player.getGameCount( bucket ) ).append( NL );
            for ( final LarvaGamePhase phase : LarvaGamePhase.values() )
                appendPhase( sb, player.getPhaseCell( bucket, phase ) );
            for ( final LarvaGamePhase phase : LarvaGamePhase.values() )
                appendRhythm( sb, player.getPhaseCell( bucket, phase ) );
            for ( final LarvaMilestone milestone : LarvaMilestone.values() )
                appendMilestone( sb, player.getMilestoneCell( bucket, milestone ) );
            appendSupply( sb, player.getSupplyCell( bucket ) );
        }
    }

    /**
     * Epic 23 (E23-S23): a Terran or Protoss player's buckets. Per phase the mean end, then per window the pooled sums and, after the bar,
     * every row of the page as {@code label=text}; the 0:00 to 6:00 and game windows give the two uptime rows of the milestones table.
     */
    private static void appendTerranProtossPlayer( final StringBuilder sb, final LarvaAggregationResult.PlayerResult player ) {
        final LarvaRace race = player.getPlayer().getRace();
        sb.append( "  race=" ).append( race.getDisplayName() ).append( NL );
        final String[] rows = LarvaMultiTerranProtossTables.phaseRowLabels( race );
        for ( final LarvaMatchupBucket bucket : player.getBuckets() ) {
            sb.append( "  bucket " ).append( bucket ).append( " games=" ).append( player.getGameCount( bucket ) ).append( NL );
            for ( final LarvaGamePhase phase : LarvaGamePhase.values() ) {
                final LarvaAggregatedPhaseCell cell = player.getPhaseCell( bucket, phase );
                sb.append( "    phase " ).append( phase ).append( ": end=" )
                        .append( cell.getMeanEndMs() == null ? LarvaStatFormat.NOT_AVAILABLE : LarvaStatFormat.formatMinSec( cell.getMeanEndMs().longValue() ) )
                        .append( " (" ).append( cell.getMeanEndMs() == null ? "n/a" : cell.getMeanEndMs() + " ms" ).append( ") " )
                        .append( cell.getReachedCount() ).append( '/' ).append( cell.getGameCount() ).append( NL );
            }
            for ( final String window : ProductionGameSums.WINDOWS )
                appendProduction( sb, player.getProductionCell( bucket, window ), rows, race );
            for ( final LarvaMilestone milestone : LarvaMilestone.of( race ) )
                appendMilestone( sb, player.getMilestoneCell( bucket, milestone ) );
            appendSupply( sb, player.getSupplyCell( bucket ) );
        }
    }

    private static void appendProduction( final StringBuilder sb, final LarvaAggregatedProductionCell cell, final String[] rows,
            final LarvaRace race ) {
        final WindowSums pooled = cell.getPooled();
        sb.append( "    production " ).append( cell.getWindow() ).append( ": " ).append( pooled == null ? "no sums" : pooled.describe() ).append( " games=" )
                .append( cell.getWindowGames() ).append( '/' ).append( cell.getGameCount() ).append( " |" );
        if ( PlayerSkillMetrics.TO6MIN.equals( cell.getWindow() ) || PlayerSkillMetrics.GAME.equals( cell.getWindow() ) ) {
            final Metric metric = PlayerSkillMetrics.TO6MIN.equals( cell.getWindow() ) ? Metric.WORKER_PRODUCTION
                    : LarvaMultiTerranProtossTables.armyMetric( race );
            sb.append( " uptime=" ).append( LarvaMultiTerranProtossTables.uptimeText( cell, metric ) ).append( "; rank=" )
                    .append( cell.getRanking( metric ).getText() );
            if ( PlayerSkillMetrics.GAME.equals( cell.getWindow() ) )
                sb.append( "; " ).append( LarvaMultiTerranProtossTables.gameLine( cell ).text );
            sb.append( NL );
            return;
        }
        for ( int row = 1; row < rows.length; row++ ) {
            if ( LarvaTerranProtossTableViewModels.isGameRow( rows[ row ] ) )
                continue;
            final Metric metric = LarvaTerranProtossTableViewModels.rankedMetric( rows[ row ] );
            sb.append( row == 1 ? " " : "; " ).append( rows[ row ] ).append( '=' ).append( metric == null
                    ? LarvaTerranProtossTableViewModels.pooledCell( rows[ row ], pooled, cell.getWindowGames() ) : cell.getRanking( metric ).getText() );
        }
        sb.append( NL );
    }

    private static void appendPhase( final StringBuilder sb, final LarvaAggregatedPhaseCell cell ) {
        sb.append( "    phase " ).append( cell.getPhase() ).append( ": " );
        final LarvaPhaseStats stats = cell.getPooledStats();
        if ( stats == null )
            sb.append( "no stats" );
        else
            sb.append( "missed=" ).append( stats.getMissedLarvaCount() ).append( " missedInject=" ).append( stats.getMissedInjectLarvaCount() )
                    .append( " spawned=" ).append( stats.getTotalSpawnedLarvaCount() ).append( " hatchEligibleLoops=" )
                    .append( stats.getHatchEligibleLoops() ).append( " injectEligibleLoops=" ).append( stats.getInjectEligibleLoops() )
                    .append( " injectActiveLoops=" ).append( stats.getInjectActiveLoops() );
        sb.append( " | missed/h/min=" ).append( LarvaStatFormat.formatRate( cell.getMissedPerHatchPerMinute() ) )
                .append( " missedInject/h/min=" ).append( LarvaStatFormat.formatRate( cell.getMissedInjectPerHatchPerMinute() ) )
                .append( " spawned/h/min=" ).append( LarvaStatFormat.formatRate( cell.getSpawnedPerHatchPerMinute() ) )
                .append( " uptime=" ).append( LarvaStatFormat.formatPercent( cell.getInjectUptimePercent() ) )
                .append( " spawnedRank=" ).append( text( cell.getSpawnedRanking() ) ).append( " missedRank=" ).append( text( cell.getMissedRanking() ) )
                .append( " end=" ).append( cell.getMeanEndMs() == null ? LarvaStatFormat.NOT_AVAILABLE : LarvaStatFormat.formatMinSec( cell.getMeanEndMs().longValue() ) )
                .append( " (" ).append( cell.getMeanEndMs() == null ? "n/a" : cell.getMeanEndMs() + " ms" ).append( ") " )
                .append( cell.getReachedCount() ).append( '/' ).append( cell.getGameCount() ).append( NL );
    }

    /** Epic 22: the pooled spending rhythm of the phase. */
    private static void appendRhythm( final StringBuilder sb, final LarvaAggregatedPhaseCell cell ) {
        sb.append( "    rhythm " ).append( cell.getPhase() ).append( ": gapLoops=" ).append( number( cell.getSpendingGapLoops() ) ).append( " rounds/game=" )
                .append( number( cell.getMeanRounds() ) ).append( " waitLoops=" ).append( number( cell.getLarvaWaitLoops() ) ).append( " | gap=" )
                .append( cell.getSpendingGapText() ).append( " gapRank=" ).append( text( cell.getSpendingGapRanking() ) ).append( " wait=" )
                .append( cell.getLarvaWaitText() ).append( " capacity=" ).append( LarvaTerranProtossTableViewModels.capacity( cell.getProductionCapacity() ) )
                .append( NL );
    }

    private static String number( final Double value ) {
        return value == null ? LarvaStatFormat.NOT_AVAILABLE : String.format( Locale.ROOT, "%.2f", value.doubleValue() );
    }

    private static void appendMilestone( final StringBuilder sb, final LarvaAggregatedMilestoneCell cell ) {
        sb.append( "    milestone " ).append( cell.getMilestone().getLabel() ).append( ": " );
        if ( cell.getMedianLoop() == null )
            sb.append( LarvaStatFormat.NOT_AVAILABLE );
        else
            sb.append( LarvaGameClock.format( cell.getMedianLoop().intValue() ) ).append( " (" ).append( cell.getMedianLoop() ).append( " loops)" );
        sb.append( " (" ).append( cell.getReachedCount() ).append( '/' ).append( cell.getGameCount() ).append( ')' ).append( " rank=" )
                .append( text( cell.getRanking() ) ).append( NL );
    }

    /** Epic 21: the Supply Management cell of the bucket. */
    private static void appendSupply( final StringBuilder sb, final LarvaAggregatedSupplyCell cell ) {
        sb.append( "    supply: preventive=" ).append( cell.getPreventiveProviders() ).append( '/' ).append( cell.getBlockEndingProviders() )
                .append( " share=" ).append( LarvaSupplyBenchmarkRatingFormatter.formatShare( cell.getPreventiveProviders(), cell.getBlockEndingProviders() ) )
                .append( " rank=" ).append( text( cell.getRanking().getText() ) ).append( " blocks=" ).append( cell.getSupplyBlocks() ).append( " games=" )
                .append( cell.getSupplyGames() ).append( " blocksPerGame=" ).append( cell.getBlocksPerGameText() ).append( " blocked=" )
                .append( cell.getBlockedText() ).append( NL );
    }

    private static String text( final String value ) {
        // Never a blank: a missing or empty ranking reads n/a (user decision 2026-11-24).
        return value == null || value.trim().length() == 0 ? LarvaStatFormat.NOT_AVAILABLE : value;
    }

    private static String formatDate( final Date date ) {
        if ( date == null )
            return NO_DATE;
        final SimpleDateFormat format = new SimpleDateFormat( DATE_PATTERN, Locale.ROOT );
        format.setTimeZone( TimeZone.getTimeZone( "UTC" ) );
        return format.format( date );
    }
}
