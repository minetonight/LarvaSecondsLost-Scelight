package io.github.minetonight.larvasecondslostextmod;

/**
 * The league and tier a replay page rates its players without an MMR at (Epic 27, S15): custom games carry no MMR. Empty, the page
 * uses the Larva hub's setting (S14). One per analysis report, so a page's choice never reaches another page or the hub. The page
 * changes it on the Swing thread and rebuilds its models; the painters read it there too.
 */
final class LarvaPageLeague {

    /** Where the page's own choice came from, in the rank tooltips. */
    static final String PAGE_SOURCE = "the league chosen on this page";

    private volatile LarvaLeagueTier tier;

    /** @return the page's own choice, or null when the page follows the hub */
    LarvaLeagueTier getChosen() {
        return tier;
    }

    /** @param tier the page's choice; null follows the hub */
    void choose( final LarvaLeagueTier tier ) {
        this.tier = tier;
    }

    /** @return the level of the page's choice, else of the hub's setting; {@link LarvaRater#LEVEL_ONLY} without either */
    LarvaRater rater() {
        final LarvaLeagueTier chosen = tier;
        if ( chosen != null )
            return LarvaRater.ofLeagueTier( chosen, PAGE_SOURCE, LarvaLeagueLimits.get() );
        return LarvaRater.ofLeagueTier( LarvaHubLeague.get(), LarvaHubLeague.SOURCE, LarvaLeagueLimits.get() );
    }
}
