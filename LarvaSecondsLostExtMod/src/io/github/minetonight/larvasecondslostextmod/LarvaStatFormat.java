package io.github.minetonight.larvasecondslostextmod;

/**
 * Shared, locale-independent text formatting for larva statistics tables (single page and multi page).
 *
 * <p>Moved verbatim from {@link LarvaTimelinePreviewComp} and {@link LarvaReplayPageComp}; outputs must stay identical because the single-replay
 * page output is a frozen contract (AC-4.1).</p>
 */
final class LarvaStatFormat {

    /** Text shown when a value does not exist. */
    static final String NOT_AVAILABLE = "n/a";

    private static final double CENTS_PER_UNIT = 100.0d;

    private static final long CENTS_PER_UNIT_LONG = 100L;

    private static final long MS_PER_SECOND = 1000L;

    private static final long SECONDS_PER_MINUTE = 60L;

    private LarvaStatFormat() {
    }

    /**
     * Formats a rate with exactly two fractional digits (rounded half up on the scaled value).
     *
     * <p>Quirk kept for output parity: for values in (-1, 0) that round to a non-zero fraction the minus sign is lost
     * (<code>-0.5</code> gives <code>0.50</code>), because the sign is carried by the integer part only.</p>
     *
     * @param value value; may be <code>null</code>
     * @return e.g. <code>1.68</code>, or {@link #NOT_AVAILABLE} for <code>null</code>
     */
    static String formatRate( final Double value ) {
        if ( value == null )
            return NOT_AVAILABLE;

        final long scaled = Math.round( value.doubleValue() * CENTS_PER_UNIT );
        final long whole = scaled / CENTS_PER_UNIT_LONG;
        final long fraction = Math.abs( scaled % CENTS_PER_UNIT_LONG );
        return String.valueOf( whole ) + '.' + ( fraction < 10L ? "0" : "" ) + fraction;
    }

    /**
     * Formats a percentage value (already in percent) with two fractional digits and a trailing <code>%</code>.
     *
     * @param value value in percent; may be <code>null</code>
     * @return e.g. <code>66.65%</code>, or {@link #NOT_AVAILABLE} for <code>null</code>
     */
    static String formatPercent( final Double value ) {
        return value == null ? NOT_AVAILABLE : formatRate( value ) + "%";
    }

    /**
     * A table cell in seconds (maintainer 2026-12-16: the unit follows the number in every table).
     *
     * @param loops a duration in game loops; may be <code>null</code>
     * @return e.g. <code>21.3s</code>, or {@link #NOT_AVAILABLE} for <code>null</code>
     */
    static String formatSeconds( final Double loops ) {
        return loops == null ? NOT_AVAILABLE : LarvaGameClock.formatSecondsTenths( loops ) + "s";
    }

    /**
     * A gap cell with the count of the player's uses it averages over: the larva, MULE and chrono gaps.
     *
     * @param loops the mean gap in game loops; may be <code>null</code>
     * @param rounds the counted rounds (larva spending rounds, MULE or chrono casts)
     * @return e.g. <code>21.3s (11 rounds)</code> or <code>4.0s (1 round)</code>; {@link #NOT_AVAILABLE} for <code>null</code>
     */
    static String formatGap( final Double loops, final long rounds ) {
        return loops == null ? NOT_AVAILABLE : formatSeconds( loops ) + " (" + rounds + ( rounds == 1L ? " round)" : " rounds)" );
    }

    /** @return {@code 8.2s (34 gaps)}: a mean gap in loops and the stretches behind it (the army production gap, 2026-12-19) */
    static String formatGapCount( final Double loops, final long gaps ) {
        return loops == null ? NOT_AVAILABLE : formatSeconds( loops ) + " (" + gaps + ( gaps == 1L ? " gap)" : " gaps)" );
    }

    /**
     * Formats a duration as <code>m:ss</code> (minutes are not wrapped into hours).
     *
     * @param ms duration in milliseconds; negative values are treated as 0
     * @return e.g. <code>4:10</code>
     */
    static String formatMinSec( final long ms ) {
        final long totalSeconds = Math.max( 0L, ms ) / MS_PER_SECOND;
        final long minutes = totalSeconds / SECONDS_PER_MINUTE;
        final long seconds = totalSeconds % SECONDS_PER_MINUTE;
        return minutes + ":" + ( seconds < 10L ? "0" : "" ) + seconds;
    }
}
