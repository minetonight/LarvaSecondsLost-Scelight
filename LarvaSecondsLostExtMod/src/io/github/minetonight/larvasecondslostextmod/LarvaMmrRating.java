package io.github.minetonight.larvasecondslostextmod;

import java.util.Locale;

/**
 * Every rank of the module from the MMR curves (Epic 27, S13, OQ-17): the stat's level in words, colored against the player's own level.
 *
 * <ul>
 * <li><b>Level</b>: the league whose median the value is (the median curve read backwards): {@code like Diamond}. At or beyond the pro
 * tier start: {@code like pro}; beyond the curve's best point: {@code like GM} (or {@code above <league>} where the curve ends below
 * GM); worse than its weakest point, or in the bronze range: {@code below <league>}. It needs no level of the player.</li>
 * <li><b>Direction</b>: the share of the games at the player's level ({@link LarvaRater}) the value beats; 70 % or more: green ▲, 30 %
 * or less: red ▼. No level of the player, or a level outside the curve: no direction.</li>
 * <li><b>Tooltip</b>: {@code Typical of Diamond (about 3,900 MMR; could be Platinum to Master). Better than 70 % of players at this
 * player's 3,450 MMR (Platinum 2, Europe).} The "could be" range is where the median's 95 % range reaches the value (S12).</li>
 * </ul>
 */
final class LarvaMmrRating {

    /** A value beating this share of the games at the player's level or more is green ▲. */
    static final double UP_FROM = 0.7d;

    /** A value beating this share or less is red ▼. */
    static final double DOWN_TO = 0.3d;

    private LarvaMmrRating() {
    }

    /**
     * @param key the curve key: {@code <tool>.<band key>}, see {@link LarvaMmrCurves}
     * @param value the value in the band file's unit; null ranks n/a
     * @param rater the player's level; null or not ranked: n/a
     * @return the ranking; n/a for a key without a curve
     */
    static LarvaRanking rank( final String key, final Double value, final LarvaRater rater ) {
        return rank( LarvaMmrCurves.get().curve( key ), LarvaLeagueLimits.get(), value, rater );
    }

    static LarvaRanking rank( final LarvaMmrCurves.Curve curve, final LarvaLeagueLimits limits, final Double value, final LarvaRater rater ) {
        if ( curve == null || value == null || rater == null || !rater.isRanked() || Double.isNaN( value.doubleValue() ) )
            return LarvaRanking.NOT_AVAILABLE;
        final double v = value.doubleValue();
        final Double share = rater.isPro() ? curve.proBeatenShare( v )
                : rater.hasLevel() ? curve.beatenShare( rater.getEuropeMmr(), v ) : null;
        final LarvaRanking.Direction direction = share == null ? LarvaRanking.Direction.NONE
                : share.doubleValue() >= UP_FROM ? LarvaRanking.Direction.UP
                        : share.doubleValue() <= DOWN_TO ? LarvaRanking.Direction.DOWN : LarvaRanking.Direction.NONE;
        final String tooltip = levelSentence( curve, limits, v ) + ( share == null ? "" : ' ' + shareSentence( share.doubleValue(), rater ) );
        return LarvaRanking.level( levelText( curve, limits, v ), direction, tooltip );
    }

    /** @return {@code like Diamond}, {@code like pro}, {@code like GM}, {@code above Master}, {@code below Silver} */
    static String levelText( final LarvaMmrCurves.Curve curve, final LarvaLeagueLimits limits, final double value ) {
        if ( curve.reachesPro( value ) )
            return "like pro";
        final LarvaMmrCurves.Level level = curve.level( value );
        if ( level.side < 0 )
            return "below " + above( leagueAt( curve.xs[ 0 ], limits ) ).getText();
        if ( level.side > 0 ) {
            final LarvaLeague top = leagueAt( curve.xs[ curve.xs.length - 1 ], limits );
            return top == LarvaLeague.GRANDMASTER ? "like GM" : "above " + top.getText();
        }
        final LarvaLeague league = leagueAt( level.mmr, limits );
        return league == LarvaLeague.BRONZE ? "below " + LarvaLeague.SILVER.getText() : "like " + league.getText();
    }

    /** @return {@code Typical of Diamond (about 3,900 MMR; could be Platinum to Master).} or the sentence of a level outside the curve */
    static String levelSentence( final LarvaMmrCurves.Curve curve, final LarvaLeagueLimits limits, final double value ) {
        if ( curve.reachesPro( value ) )
            return "At the level of the pros.";
        final LarvaMmrCurves.Level level = curve.level( value );
        if ( level.side < 0 )
            return "Below what " + above( leagueAt( curve.xs[ 0 ], limits ) ).getText() + " players typically reach.";
        if ( level.side > 0 )
            return "Beyond what " + leagueAt( curve.xs[ curve.xs.length - 1 ], limits ).getText() + " players typically reach.";
        if ( leagueAt( level.mmr, limits ) == LarvaLeague.BRONZE ) // as levelText: the corpus has no bronze games to call a level
            return "Below what " + LarvaLeague.SILVER.getText() + " players typically reach.";
        final LarvaLeague low = boundLeague( curve, limits, value, true );
        final LarvaLeague high = boundLeague( curve, limits, value, false );
        final String range = low == high ? "" : "; could be " + low.getText() + " to " + high.getText();
        return String.format( Locale.ROOT, "Typical of %s (about %,d MMR%s).", leagueAt( level.mmr, limits ).getText(),
                Long.valueOf( Math.round( level.mmr / 100.0d ) * 100L ), range );
    }

    /** @return {@code Better than 70 % of players at this player's 3,450 MMR (Platinum 2, Europe).}; percent in steps of 10 (OQ-16), toward 50 % */
    static String shareSentence( final double share, final LarvaRater rater ) {
        final String who = rater.isPro() ? "the pros' games" : "players at " + rater.getDescription();
        if ( share <= 0.05d )
            return "Worse than 90 % of " + who + ".";
        // toward 50 %, so 70 % or more is always green and 30 % or less always red; the epsilon keeps 0.6999999 (floats) at 70 %
        final double tens = share * 10.0d;
        final long percent = Math.max( 10L, Math.min( 90L, (long) ( share >= 0.5d ? Math.floor( tens + 1e-9d ) : Math.ceil( tens - 1e-9d ) ) * 10L ) );
        return "Better than " + percent + " % of " + who + ".";
    }

    /** @return the league where the median's 95 % range reaches the value: its better bound at the lower MMR, its worse at the higher */
    private static LarvaLeague boundLeague( final LarvaMmrCurves.Curve curve, final LarvaLeagueLimits limits, final double value,
            final boolean betterBound ) {
        final LarvaMmrCurves.Level level = curve.levelOnBound( betterBound, value );
        if ( level.side < 0 )
            return leagueAt( curve.xs[ 0 ], limits );
        if ( level.side > 0 )
            return leagueAt( curve.xs[ curve.xs.length - 1 ], limits );
        return leagueAt( level.mmr, limits );
    }

    /** @return the league of a Europe-scale MMR */
    static LarvaLeague leagueAt( final double europeMmr, final LarvaLeagueLimits limits ) {
        final LarvaLeagueTier tier = limits.leagueOf( europeMmr, LarvaLeagueLimits.EUROPE );
        return tier == null ? LarvaLeague.BRONZE : tier.getLeague();
    }

    /** @return the league above, bronze to silver; GM and pro stay */
    private static LarvaLeague above( final LarvaLeague league ) {
        return league == LarvaLeague.BRONZE ? LarvaLeague.SILVER : league;
    }
}
