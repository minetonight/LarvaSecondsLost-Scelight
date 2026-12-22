package io.github.minetonight.larvasecondslostextmod;

import io.github.minetonight.larvasecondslostextmod.supply.ProviderLine;
import io.github.minetonight.larvasecondslostextmod.supply.PlayerSupplyAnalysis;
import io.github.minetonight.larvasecondslostextmod.supply.SupplyBlock;

import java.util.ArrayList;
import java.util.List;

/** Builds the Supply Management rail of one player (Epic 21, S06, S12). */
final class LarvaSupplyRailModelBuilder {

    static final String RANK_PREFIX = "Rank: ";

    private final LarvaSupplyBenchmarkRatingFormatter ratingFormatter = new LarvaSupplyBenchmarkRatingFormatter();

    /**
     * @param playerName the player
     * @param analysis the player's supply analysis
     * @param bucket the rank's band: the game's matchup, or ALL
     * @param report the analysis report, for resource snapshots; may be null
     */
    LarvaSupplyRailModel build( final String playerName, final PlayerSupplyAnalysis analysis, final LarvaMatchupBucket bucket,
            final LarvaAnalysisReport report ) {
        return build( playerName, analysis, bucket, report, LarvaRace.ZERG );
    }

    /**
     * @param race the player's race: the words of the tooltips and the lane (epic 23, 3.6)
     */
    LarvaSupplyRailModel build( final String playerName, final PlayerSupplyAnalysis analysis, final LarvaMatchupBucket bucket,
            final LarvaAnalysisReport report, final LarvaRace race ) {
        return build( playerName, analysis, bucket, report, race, null );
    }

    /**
     * @param workerWindows {start, end} loops of the player's workers in production (drone eggs, SCVs and probes in training), for the
     *            workers and army supply line of the tooltips (2026-12-17); null: none known
     */
    LarvaSupplyRailModel build( final String playerName, final PlayerSupplyAnalysis analysis, final LarvaMatchupBucket bucket,
            final LarvaAnalysisReport report, final LarvaRace race, final List< int[] > workerWindows ) {
        final LarvaSupplyVocabulary words = LarvaSupplyVocabulary.of( race );
        final String inProductionWords = race == LarvaRace.ZERG ? LarvaProductionReadouts.IN_EGGS : LarvaProductionReadouts.IN_PRODUCTION;
        final List< LarvaSupplyRailModel.Zone > zones = new ArrayList<>();
        final List< LarvaSupplyRailModel.Line > lines = new ArrayList<>();
        for ( final SupplyBlock block : analysis.getBlocks() ) {
            final int firstLoop = block.getZone().getFirstSample().getLoop();
            final LarvaPlayerResourceSnapshot snapshot = report == null ? null : report.findLatestResourceSnapshot( playerName, firstLoop );
            zones.add( new LarvaSupplyRailModel.Zone( LarvaGameClock.loopToMs( block.getZone().getStartLoop() ),
                    LarvaGameClock.loopToMs( block.getZone().getEndLoop() ), block.getCause(),
                    LarvaSupplyTooltipText.tooltip( block, analysis.getTownHallSupply(), snapshot, words, analysis.getCauseWindowLoops(), workerWindows,
                            inProductionWords ) ) );
            for ( final ProviderLine line : block.getProviderLines() )
                lines.add( new LarvaSupplyRailModel.Line( LarvaGameClock.loopToMs( line.getStartLoop() ), LarvaGameClock.loopToMs( line.getEndLoop() ),
                        line.isPreventive(), line.isKilled() ) );
        }
        // Epic 27, OQ-2: no rank for a player who started with fewer workers than the bands' games
        final LarvaRanking ranking = report != null && !report.isRanked( playerName ) ? LarvaRanking.NOT_AVAILABLE
                : ratingFormatter.rank( bucket, analysis.getPreventiveProviders(), analysis.getBlockEndingProviders(), analysis.getBlockCount() );
        return new LarvaSupplyRailModel( rankLine( ranking ), blocksLabel( analysis.getBlockCount(), analysis.getBlockedLoops() ),
                extraLabel( analysis.getOpeningLoops(), analysis.getMaxedLoops() ), LarvaGameClock.loopToMs( analysis.getLastLiveLoop() ), zones, lines,
                words.laneLabel );
    }

    /** @return {@code Rank: } before the ranking, keeping its bold league */
    static LarvaRanking rankLine( final LarvaRanking ranking ) {
        final String text = ranking.getText();
        if ( !ranking.hasLabel() )
            return LarvaRanking.plain( RANK_PREFIX + text );
        return LarvaRanking.withLabel( RANK_PREFIX + text.substring( 0, ranking.getLabelStart() ), text.substring( ranking.getLabelStart(),
                ranking.getLabelEnd() ), text.substring( ranking.getLabelEnd() ) );
    }

    /** @return {@code 3 supply blocks (41 s)}, {@code 1 supply block (9 s)} or {@code no supply blocks} */
    static String blocksLabel( final int blocks, final int blockedLoops ) {
        if ( blocks <= 0 )
            return "no supply blocks";
        return blocks + ( blocks == 1 ? " supply block (" : " supply blocks (" ) + LarvaSupplyTooltipText.duration( blockedLoops ) + ")";
    }

    /** @return {@code opening 14 s, maxed for 1:08}, the parts left out when zero */
    static String extraLabel( final int openingLoops, final int maxedLoops ) {
        final StringBuilder text = new StringBuilder();
        if ( openingLoops > 0 )
            text.append( "opening " ).append( LarvaSupplyTooltipText.duration( openingLoops ) );
        if ( maxedLoops > 0 )
            text.append( text.length() == 0 ? "" : ", " ).append( "maxed for " ).append( LarvaSupplyTooltipText.duration( maxedLoops ) );
        return text.toString();
    }
}
