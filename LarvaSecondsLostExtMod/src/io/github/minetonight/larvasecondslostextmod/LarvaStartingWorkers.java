package io.github.minetonight.larvasecondslostextmod;

/**
 * The starting-workers rule of the rankings (Epic 27, OQ-2): every band holds games that start with 12 workers. Patch 5.0.16 (22 June to
 * 7 October 2026) started with 8; such a game keeps its analysis and gets no ranks. The count is the active workers of the player's first
 * {@code PlayerStats} sample, not the base build: custom games of 5.0.16 can start with 12.
 */
final class LarvaStartingWorkers {

    /** The starting workers of every game in the bands. */
    static final int OF_THE_BANDS = 12;

    /** The overview's note for a player who started with fewer workers. */
    static final String NOT_RANKED_NOTE = "not ranked: the rankings hold games that start with 12 workers";

    private LarvaStartingWorkers() {
    }

    /**
     * @param startingWorkers the active workers of the player's first {@code PlayerStats} sample; null when unknown
     * @return false for fewer workers than the bands' games; true otherwise and when unknown (the rankings stay as before)
     */
    static boolean isRanked( final Integer startingWorkers ) {
        return startingWorkers == null || startingWorkers.intValue() >= OF_THE_BANDS;
    }

    /** @return {@code , started with 8 workers, not ranked: …} to append to the player's overview line; empty for a ranked player */
    static String overviewSuffix( final Integer startingWorkers ) {
        return isRanked( startingWorkers ) ? "" : ", started with " + startingWorkers + " workers, " + NOT_RANKED_NOTE;
    }
}
