package io.github.minetonight.larvasecondslostextmod;

/**
 * One bucket of a player's Supply Management table on the multi page (Epic 21, S13): the preventive share pooled over the games,
 * its ranking, supply blocks per game and the median blocked time per game.
 */
final class LarvaAggregatedSupplyCell {

    private final int preventiveProviders;

    private final int blockEndingProviders;

    private final int supplyBlocks;

    private final int supplyGames;

    private final Integer medianBlockedLoops;

    private final LarvaRanking ranking;

    LarvaAggregatedSupplyCell( final int preventiveProviders, final int blockEndingProviders, final int supplyBlocks, final int supplyGames,
            final Integer medianBlockedLoops, final LarvaRanking ranking ) {
        this.preventiveProviders = preventiveProviders;
        this.blockEndingProviders = blockEndingProviders;
        this.supplyBlocks = supplyBlocks;
        this.supplyGames = supplyGames;
        this.medianBlockedLoops = medianBlockedLoops;
        this.ranking = ranking == null ? LarvaRanking.NOT_AVAILABLE : ranking;
    }

    int getPreventiveProviders() {
        return preventiveProviders;
    }

    int getBlockEndingProviders() {
        return blockEndingProviders;
    }

    int getSupplyBlocks() {
        return supplyBlocks;
    }

    /** @return games of the bucket with a supply analysis */
    int getSupplyGames() {
        return supplyGames;
    }

    /** @return the median of the games' blocked loops, or null without games */
    Integer getMedianBlockedLoops() {
        return medianBlockedLoops;
    }

    LarvaRanking getRanking() {
        return ranking;
    }

    /** @return {@code 65% (123/190)}, or {@code n/a (0/0)} */
    String getShareText() {
        return LarvaSupplyBenchmarkRatingFormatter.formatShare( preventiveProviders, blockEndingProviders ) + " (" + preventiveProviders + "/"
                + blockEndingProviders + ")";
    }

    /** @return supply blocks per game with one decimal, or {@code n/a} */
    String getBlocksPerGameText() {
        if ( supplyGames == 0 )
            return LarvaStatFormat.NOT_AVAILABLE;
        final long tenths = Math.round( supplyBlocks * 10.0d / supplyGames );
        return tenths / 10 + "." + tenths % 10;
    }

    /** @return the median blocked time per game ({@code 41s}, {@code 1:28}), or {@code n/a} */
    String getBlockedText() {
        return medianBlockedLoops == null ? LarvaStatFormat.NOT_AVAILABLE : LarvaSupplyTooltipText.duration( medianBlockedLoops.intValue() );
    }
}
