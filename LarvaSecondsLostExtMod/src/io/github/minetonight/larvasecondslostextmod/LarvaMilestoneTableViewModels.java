package io.github.minetonight.larvasecondslostextmod;

/**
 * Builds the milestone table of the single-replay page (E20-S09): one column per milestone, a time row and a ranking row against
 * the bands of the game's matchup. One game is exactly what the bands describe (league medians of single games).
 */
final class LarvaMilestoneTableViewModels {

    /** Corner label of the table. */
    static final String CORNER_LABEL = "Milestone";

    /** Label of the time row. */
    static final String TIME_ROW_LABEL = "Reached at";

    /** Number of body rows: time and ranking. */
    static final int BODY_ROW_COUNT = 2;

    private static final LarvaMilestoneBenchmarkRatingFormatter RATINGS = new LarvaMilestoneBenchmarkRatingFormatter();

    private LarvaMilestoneTableViewModels() {
    }

    /**
     * @param milestones milestones of one player in one replay
     * @return the view model (no title): {@code m:ss} or {@code n/a} when not reached, and the ranking text
     */
    static LarvaTableViewModel fromPlayerMilestones( final LarvaPlayerMilestones milestones ) {
        final LarvaMatchupBucket bucket = milestones.getRatingBucket();
        final LarvaRace race = bucket.getPlayerRace();
        if ( !milestones.isRanked() ) // Epic 27, OQ-2
            return unranked( milestones, race, bucket.getLabel() );
        final LarvaMilestone[] all = LarvaMilestone.of( race ); // 2026-12-19: queens only for a Zerg
        final String[] headers = new String[ all.length ];
        final String[][] cells = new String[ BODY_ROW_COUNT ][ all.length ];
        final LarvaTableViewModel.Bold[][] bold = new LarvaTableViewModel.Bold[ BODY_ROW_COUNT ][ all.length ];
        final String[][] tooltips = new String[ BODY_ROW_COUNT ][ all.length ];
        for ( int column = 0; column < all.length; column++ ) {
            final Integer loop = milestones.getLoop( all[ column ] );
            headers[ column ] = all[ column ].getLabel( race ); // E23-S12: 44 SCVs, 44 probes
            cells[ 0 ][ column ] = loop == null ? LarvaStatFormat.NOT_AVAILABLE : LarvaGameClock.format( loop.intValue() );
            // Epic 27, S13: the level, colored against the player's level
            LarvaPhaseTableViewModels.setRanking( cells, bold, tooltips, 1, column, RATINGS.rank( all[ column ], bucket, loop, milestones.getRater() ) );
        }
        return new LarvaTableViewModel( null, CORNER_LABEL, headers, new String[] { TIME_ROW_LABEL, rankingRowLabel( bucket ) }, cells,
                bold ).withCellTooltips( tooltips );
    }

    /**
     * A game without a bucket (an unknown opponent race; TvP, TvT and PvP have their own since Epic 24): the milestones in the race's
     * words, every ranking {@code n/a}.
     *
     * @param matchupLabel {@code TvP}, for the ranking row's label
     */
    static LarvaTableViewModel unranked( final LarvaPlayerMilestones milestones, final LarvaRace race, final String matchupLabel ) {
        final LarvaMilestone[] all = LarvaMilestone.of( race );
        final String[] headers = new String[ all.length ];
        final String[][] cells = new String[ BODY_ROW_COUNT ][ all.length ];
        for ( int column = 0; column < all.length; column++ ) {
            final Integer loop = milestones.getLoop( all[ column ] );
            headers[ column ] = all[ column ].getLabel( race );
            cells[ 0 ][ column ] = loop == null ? LarvaStatFormat.NOT_AVAILABLE : LarvaGameClock.format( loop.intValue() );
            cells[ 1 ][ column ] = LarvaStatFormat.NOT_AVAILABLE;
        }
        return new LarvaTableViewModel( null, CORNER_LABEL, headers, new String[] { TIME_ROW_LABEL, "ranking (" + matchupLabel + ")" }, cells,
                new LarvaTableViewModel.Bold[ BODY_ROW_COUNT ][ all.length ] );
    }

    /** @return {@code ranking (ZvP)}, or {@code ranking (All)} when the matchup is unknown */
    static String rankingRowLabel( final LarvaMatchupBucket bucket ) {
        return "ranking (" + bucket.getLabel() + ")";
    }
}
