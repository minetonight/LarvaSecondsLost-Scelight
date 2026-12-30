package io.github.minetonight.larvasecondslostextmod;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

/** Immutable milestones of one player in one replay, for the single-replay page (E20-S09; Terran and Protoss: E23-S12). Loops, not ms. */
final class LarvaPlayerMilestones {

    private final LarvaMatchupBucket matchup;

    private final Map< LarvaMilestone, Integer > loops;

    /** The player's level (Epic 27, S13); {@link LarvaRater#UNRANKED} for fewer starting workers than the bands' games (OQ-2) */
    private final LarvaRater rater;

    LarvaPlayerMilestones( final LarvaMatchupBucket matchup, final Map< LarvaMilestone, Integer > loops ) {
        this( matchup, loops, LarvaRater.LEVEL_ONLY );
    }

    /**
     * @param matchup a matchup ({@code ZVP} … {@code PVP}); null if unknown (not a two-player replay); {@code ALL}
     *            is rejected
     * @param loops first loop at or above each reached milestone ({@link LarvaMilestoneCalculator}); copied
     * @param rater the player's level; {@link LarvaRater#UNRANKED}: the milestones get no ranks ({@link LarvaStartingWorkers})
     */
    LarvaPlayerMilestones( final LarvaMatchupBucket matchup, final Map< LarvaMilestone, Integer > loops, final LarvaRater rater ) {
        this.rater = rater == null ? LarvaRater.LEVEL_ONLY : rater;
        if ( matchup == LarvaMatchupBucket.ALL )
            throw new IllegalArgumentException( "ALL is not a matchup." );
        this.matchup = matchup;
        final EnumMap< LarvaMilestone, Integer > copy = new EnumMap<>( LarvaMilestone.class );
        if ( loops != null )
            copy.putAll( loops );
        this.loops = Collections.unmodifiableMap( copy );
    }

    /** @return the game's matchup, or null if unknown */
    LarvaMatchupBucket getMatchup() {
        return matchup;
    }

    /** @return the bucket whose bands rate this game: its matchup, or {@code ALL} when the matchup is unknown */
    LarvaMatchupBucket getRatingBucket() {
        return matchup == null ? LarvaMatchupBucket.ALL : matchup;
    }

    /** @return false if the milestones get no ranks (the player started with fewer workers than the bands' games) */
    boolean isRanked() {
        return rater.isRanked();
    }

    /** @return the level the milestones are rated at */
    LarvaRater getRater() {
        return rater;
    }

    /** @return loop at which the milestone was first reached, or null if it was not reached */
    Integer getLoop( final LarvaMilestone milestone ) {
        return loops.get( milestone );
    }
}
