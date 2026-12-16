package hu.aleks.larvasecondslostextmod;

/**
 * Decides whether a replay record takes part in the aggregation (FR-10, OQ-5; epic 23, 3.9). Pure and stateless.
 *
 * <p>Checks run in a fixed order and the first failing check wins: failed to parse, not 1v1, excluded by the game kind filter, too
 * short, no player of a target race in a supported matchup (Zerg in any matchup, Terran in TvZ, Protoss in PvZ).</p>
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
        if ( !record.isOneVsOne() )
            return LarvaEligibility.NOT_1V1;
        if ( !options.getFilter().accepts( record.isLadder() ) )
            return options.getFilter().exclusion();
        if ( record.getLengthLoops() < LarvaAggregationConstants.MIN_GAME_LENGTH_LOOPS )
            return LarvaEligibility.TOO_SHORT;
        if ( !hasTargetPlayer( record, options ) )
            return LarvaEligibility.NO_TARGET_RACE;
        return LarvaEligibility.ELIGIBLE;
    }

    /** @return true if the record has a player of a target race; the record lists Terran and Protoss players of TvZ and PvZ only */
    static boolean hasTargetPlayer( final LarvaAggregationGameRecord record, final LarvaMultiAnalysisOptions options ) {
        if ( options.isTarget( LarvaRace.ZERG ) && !record.getZergPlayers().isEmpty() )
            return true;
        for ( final LarvaAggregationPlayerRecord player : record.getTerranProtossPlayers() )
            if ( options.isTarget( LarvaTrackedPlayerSelector.terranProtossRace( player ) ) )
                return true;
        return false;
    }
}
