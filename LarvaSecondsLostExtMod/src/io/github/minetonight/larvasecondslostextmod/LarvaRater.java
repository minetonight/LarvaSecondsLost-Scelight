package io.github.minetonight.larvasecondslostextmod;

import java.util.Locale;

/**
 * The level a player's stats are compared with (Epic 27, S13): the player's MMR on the Europe scale of the curves, or the pros, or
 * none. It comes from the replay's MMR; for a player without one (custom games), from the league and tier chosen on the replay page
 * (S15) or on the Larva hub (S14). Without any, the ranks show the stat's level only, without a direction. A player who started with
 * fewer workers than the bands' games (S08) is not rated at all. Immutable.
 */
final class LarvaRater {

    /** GM has no tiers and no top: a chosen GM sits this far above GM's start, about the corpus's GM games (Europe GM starts at 5,005). */
    static final double GM_ABOVE_START = 300.0d;

    /** Not rated: every rank reads n/a (8 starting workers, S08). */
    static final LarvaRater UNRANKED = new LarvaRater( false, Double.NaN, false, null );

    /** Rated, but without a level of the player: the stat's level only. */
    static final LarvaRater LEVEL_ONLY = new LarvaRater( true, Double.NaN, false, null );

    private final boolean ranked;

    private final double europeMmr;

    private final boolean pro;

    /** The level after "players at": {@code this player's 3,450 MMR (Platinum 2, Europe)}; null without a level. */
    private final String description;

    private LarvaRater( final boolean ranked, final double europeMmr, final boolean pro, final String description ) {
        this.ranked = ranked;
        this.europeMmr = europeMmr;
        this.pro = pro;
        this.description = description;
    }

    /** @return the level of the replay's MMR: {@code this player's 3,450 MMR (Platinum 2, Europe)} */
    static LarvaRater ofPlayerMmr( final LarvaPlayerMmr mmr ) {
        if ( mmr == null )
            return LEVEL_ONLY;
        return new LarvaRater( true, mmr.getEuropeMmr(), false, String.format( Locale.ROOT, "this player's %,d MMR (%s, %s)",
                Integer.valueOf( mmr.getMmr() ), mmr.getLeagueTier(), mmr.getServerText() ) );
    }

    /**
     * @param tier the chosen league and tier; null gives {@link #LEVEL_ONLY}
     * @param source where it was chosen: {@code the league chosen on this page}
     * @return the level of the tier's middle MMR on the Europe scale; the pros for {@link LarvaLeague#PRO}
     */
    static LarvaRater ofLeagueTier( final LarvaLeagueTier tier, final String source, final LarvaLeagueLimits limits ) {
        if ( tier == null )
            return LEVEL_ONLY;
        if ( tier.getLeague() == LarvaLeague.PRO )
            return new LarvaRater( true, Double.NaN, true, "the pros (" + source + ")" );
        final double mmr = tier.getLeague() == LarvaLeague.GRANDMASTER ? limits.europeStart( LarvaLeague.GRANDMASTER ) + GM_ABOVE_START
                : limits.europeMiddle( tier );
        if ( Double.isNaN( mmr ) )
            return LEVEL_ONLY;
        return new LarvaRater( true, mmr, false, tier + " (" + source + ")" );
    }

    /** @return a level at a Europe-scale MMR with its description (the multi page: the median MMR of the games) */
    static LarvaRater ofEuropeMmr( final double europeMmr, final String description ) {
        return new LarvaRater( true, europeMmr, false, description );
    }

    /** @return false for a player whose ranks read n/a */
    boolean isRanked() {
        return ranked;
    }

    /** @return true if the stats can be compared with a level: an MMR or the pros */
    boolean hasLevel() {
        return pro || !Double.isNaN( europeMmr );
    }

    /** @return true if the stats are compared with the pros */
    boolean isPro() {
        return pro;
    }

    /** @return the Europe-scale MMR, NaN for the pros and without a level */
    double getEuropeMmr() {
        return europeMmr;
    }

    /** @return the level after "players at", or null */
    String getDescription() {
        return description;
    }
}
