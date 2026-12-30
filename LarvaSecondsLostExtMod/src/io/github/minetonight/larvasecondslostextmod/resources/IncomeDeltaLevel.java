package io.github.minetonight.larvasecondslostextmod.resources;

/**
 * The shades of an income delta lane (Epic 28, D-3): the gap between a player's and the opponent's collection rate as a share of the
 * higher of the two. Under 10%, or under 60 per minute (about one worker's income: the rate moves by a worker's trip, early in the game
 * and in gas), the two are even (no fill, the track shows); 10%, 25% and 50% open a deeper shade, green when the player collects more,
 * orange when less. Both players of a game get the same shade, mirrored. Describes the game state; it rates nothing. The
 * colors live with the painter ({@code LarvaPalette}).
 */
public enum IncomeDeltaLevel {

    /** The player collects at most half of the opponent's income: deep orange. */
    FAR_BEHIND,

    /** 25% to 50% less than the opponent: orange. */
    BEHIND,

    /** 10% to 25% less: light orange. */
    SLIGHTLY_BEHIND,

    /** Within 10%, or less than 60 per minute apart: no fill. */
    EVEN,

    /** 10% to 25% more: light green. */
    SLIGHTLY_AHEAD,

    /** 25% to 50% more: green. */
    AHEAD,

    /** At least twice the opponent's income: deep green. */
    FAR_AHEAD;

    /** Lower limits of the light, medium and deep shades, in percent of the higher income (inclusive). */
    static final int SLIGHT_PERCENT = 10;

    static final int CLEAR_PERCENT = 25;

    static final int FAR_PERCENT = 50;

    /** A smaller gap is even whatever its share: about one worker's income per game minute. */
    static final int MIN_GAP = 60;

    /**
     * @param own the player's collection rate
     * @param opponent the opponent's collection rate
     * @return the shade of the player's lane; {@link #EVEN} when neither collects
     */
    public static IncomeDeltaLevel of( final int own, final int opponent ) {
        final int higher = Math.max( own, opponent );
        if ( higher <= 0 || Math.abs( own - opponent ) < MIN_GAP )
            return EVEN;
        final long gapTimes100 = 100L * Math.abs( own - opponent );
        final boolean ahead = own > opponent;
        if ( gapTimes100 >= FAR_PERCENT * (long) higher )
            return ahead ? FAR_AHEAD : FAR_BEHIND;
        if ( gapTimes100 >= CLEAR_PERCENT * (long) higher )
            return ahead ? AHEAD : BEHIND;
        if ( gapTimes100 >= SLIGHT_PERCENT * (long) higher )
            return ahead ? SLIGHTLY_AHEAD : SLIGHTLY_BEHIND;
        return EVEN;
    }

    /**
     * @return how much more (positive) or less (negative) the player collects than the opponent, in whole percent of the opponent's
     *         income, rounded half away from zero: {@code +15} for 2,410 against 2,090, {@code -13} for 2,090 against 2,410, {@code +100}
     *         for twice the opponent's income, {@code -50} for half of it; null when the opponent collects nothing
     */
    public static Integer percentOfOpponent( final int own, final int opponent ) {
        if ( opponent <= 0 )
            return null;
        final long gap = own - (long) opponent;
        final long rounded = ( 200L * Math.abs( gap ) + opponent ) / ( 2L * opponent );
        return Integer.valueOf( (int) ( gap < 0 ? -rounded : rounded ) );
    }

    /** @return false for {@link #EVEN}: no rectangle, the track shows through */
    public boolean isFilled() {
        return this != EVEN;
    }
}
