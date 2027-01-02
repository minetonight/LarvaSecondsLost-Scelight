package io.github.minetonight.larvasecondslostextmod;

/**
 * Decides whether a replay record takes part in the aggregation (FR-10, OQ-5; epic 23, 3.9). Pure and stateless.
 *
 * <p>Checks run in a fixed order and the first failing check wins: failed to parse, not archon (with the Archon filter) or archon (with
 * the others; Epic 37), not 1v1, excluded by the game kind filter, too short, no player of a target race (Zerg, Terran and Protoss in any
 * 1v1 matchup; epic 24).</p>
 */
public final class LarvaEligibilityFilter {

    /**
     * @param record
     *            the replay record, <code>null</code> if the replay failed to parse
     * @param options
     *            the target races and the game kind filter
     * @return {@link LarvaEligibility#ELIGIBLE} or the first exclusion reason
     */
    public LarvaEligibility evaluate( final LarvaAggregationGameRecord record, final LarvaMultiAnalysisOptions options ) {
        if ( record == null )
            return LarvaEligibility.FAILED_TO_PARSE;
        if ( options.isArchon() && !record.isArchon() )
            return LarvaEligibility.NOT_ARCHON;
        if ( !options.isArchon() && record.isArchon() )
            return LarvaEligibility.ARCHON;
        if ( !options.isArchon() && !record.isOneVsOne() )
            return LarvaEligibility.NOT_1V1;
        if ( !options.getFilter().accepts( record.isLadder() ) )
            return options.getFilter().exclusion();
        if ( record.getLengthLoops() < LarvaAggregationConstants.MIN_GAME_LENGTH_LOOPS )
            return LarvaEligibility.TOO_SHORT;
        if ( !hasTargetPlayer( record, options ) )
            return LarvaEligibility.NO_TARGET_RACE;
        return LarvaEligibility.ELIGIBLE;
    }

    /** @return true if the record has a player of a target race, with the Archon filter a team of one */
    static boolean hasTargetPlayer( final LarvaAggregationGameRecord record, final LarvaMultiAnalysisOptions options ) {
        return !LarvaTrackedPlayerSelector.targetPlayers( record, options ).isEmpty();
    }
}
