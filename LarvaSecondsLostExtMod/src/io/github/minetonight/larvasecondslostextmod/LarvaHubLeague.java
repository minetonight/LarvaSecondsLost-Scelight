package io.github.minetonight.larvasecondslostextmod;

/**
 * The league and tier set on the Larva hub (Epic 27, S14): the level of the player's games without an MMR, on every page that has no
 * choice of its own. The hub loads it at start and sets it on a change; null until set.
 */
final class LarvaHubLeague {

    /** Where the setting came from, in the rank tooltips. */
    static final String SOURCE = "the league set on the Larva hub";

    private static volatile LarvaLeagueTier tier;

    private LarvaHubLeague() {
    }

    /** @return the hub's league and tier, or null when not set */
    static LarvaLeagueTier get() {
        return tier;
    }

    /** @param value the hub's league and tier; null clears it */
    static void set( final LarvaLeagueTier value ) {
        tier = value;
    }
}
