package io.github.minetonight.larvasecondslostextmod;

/**
 * Result of the eligibility check of one replay (E17-S10). The declaration order of the exclusion reasons is the order in
 * which the checks run, and the first failing check wins, so every file is counted exactly once.
 */
public enum LarvaEligibility {

    /** The replay is used in the aggregation. */
    ELIGIBLE( "eligible" ),

    /** The record is missing or the replay could not be parsed (set by the batch runner). */
    FAILED_TO_PARSE( "failed to parse" ),

    /** Only with the "Archon" filter: no archon team plays, or more than two players do (Epic 37). */
    NOT_ARCHON( "not archon" ),

    /** An archon game, with every other filter: a team's numbers are not a person's (Epic 37, D-08). */
    ARCHON( "archon" ),

    /** The replay is not a 1v1 game. */
    NOT_1V1( "not 1v1" ),

    /** Only with the "Ladder" filter: the game mode is not AMM (null or unknown included). */
    NON_LADDER( "non-ladder" ),

    /** Only with the "Customs" filter: the game mode is AMM (a ladder game). */
    LADDER_GAME( "ladder" ),

    /** The game is shorter than the minimum length. */
    TOO_SHORT( "< 4 min" ),

    /**
     * No player of a target race in a 1v1 matchup (epic 23, 3.9; epic 24, 3.5): no Zerg when Zerg is a target, no Terran when Terran is,
     * no Protoss when Protoss is.
     */
    NO_TARGET_RACE( "no player of the target races" );

    private final String label;

    private LarvaEligibility( final String label ) {
        this.label = label;
    }

    /** @return short human readable label */
    public String getLabel() {
        return label;
    }
}
