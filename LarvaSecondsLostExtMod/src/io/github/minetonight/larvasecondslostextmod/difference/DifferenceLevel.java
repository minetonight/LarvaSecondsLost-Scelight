package io.github.minetonight.larvasecondslostextmod.difference;

/**
 * The shades of a supply or army value difference lane (Epic 28, D-11): the absolute gap between the player's and the opponent's value,
 * against the four limits of the lane's kind ({@link DifferenceKind}). Up to the first limit the two are even (no fill, the track shows);
 * each further limit opens a deeper shade, green when the player has more, orange when less. Both players of a game get the same shade,
 * mirrored. Describes the game state; it rates nothing. The colors live with the painter ({@code LarvaPalette}).
 */
public enum DifferenceLevel {

    /** More than the last limit less than the opponent: deepest orange. */
    BEHIND_4,

    /** Up to the last limit less: deep orange. */
    BEHIND_3,

    /** Up to the third limit less: orange. */
    BEHIND_2,

    /** Up to the second limit less: light orange. */
    BEHIND_1,

    /** Up to the first limit apart, either way: no fill. */
    EVEN,

    /** Up to the second limit more: light green. */
    AHEAD_1,

    /** Up to the third limit more: green. */
    AHEAD_2,

    /** Up to the last limit more: deep green. */
    AHEAD_3,

    /** More than the last limit more: deepest green. */
    AHEAD_4;

    /** The number of shades on each side of {@link #EVEN}. */
    public static final int STEPS = 4;

    /**
     * @param gap the player's value minus the opponent's
     * @param limits the four ascending limits, each inclusive: up to {@code limits[0]} even, up to {@code limits[1]} the first shade, ...,
     *            over {@code limits[3]} the fourth
     * @return the shade of the player's lane
     */
    public static DifferenceLevel of( final long gap, final int[] limits ) {
        if ( limits.length != STEPS )
            throw new IllegalArgumentException( "Expected " + STEPS + " limits, got " + limits.length );
        final long size = Math.abs( gap );
        int step = 0;
        while ( step < STEPS && size > limits[ step ] )
            step++;
        return values()[ EVEN.ordinal() + ( gap < 0 ? -step : step ) ];
    }

    /** @return false for {@link #EVEN}: no rectangle, the track shows through */
    public boolean isFilled() {
        return this != EVEN;
    }
}
