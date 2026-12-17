package io.github.minetonight.larvasecondslostextmod.resources;

import java.util.Locale;

/**
 * The heat map's eight levels of a bank (Epic 24, 3.6; the maintainer's limits): each holds banks up to its limit, inclusive. The lowest
 * level has no fill: the lane's gray track shows through (OQ-8). The colors live with the painter ({@code LarvaRailStyle}).
 */
public enum ResourceBankLevel {

    /** Up to 300: empty, gray. */
    EMPTY( 300 ),

    /** 301 to 600: yellow. */
    YELLOW( 600 ),

    /** 601 to 900: orange. */
    ORANGE( 900 ),

    /** 901 to 2,000: red-orange, halfway between orange and deep red (maintainer 2026-12-17; light red until then). */
    RED_ORANGE( 2000 ),

    /** 2,001 to 3,000: deep red. */
    DEEP_RED( 3000 ),

    /** 3,001 to 5,000: purple. */
    PURPLE( 5000 ),

    /** 5,001 to 10,000: blue. */
    BLUE( 10000 ),

    /** Over 10,000: indigo. */
    INDIGO( Integer.MAX_VALUE );

    private final int limit;

    private ResourceBankLevel( final int limit ) {
        this.limit = limit;
    }

    /** @return the level of a bank */
    public static ResourceBankLevel of( final int bank ) {
        for ( final ResourceBankLevel level : values() )
            if ( bank <= level.limit )
                return level;
        return INDIGO;
    }

    /** @return the highest bank of the level, inclusive; {@link Integer#MAX_VALUE} for the last */
    public int getLimit() {
        return limit;
    }

    /** @return false for {@link #EMPTY}: no rectangle, the track shows through */
    public boolean isFilled() {
        return this != EMPTY;
    }

    /** @return {@code up to 300}, {@code 901 to 2,000}, {@code over 10,000} */
    public String getRangeText() {
        if ( this == EMPTY )
            return "up to " + number( limit );
        final int lower = values()[ ordinal() - 1 ].limit + 1;
        if ( this == INDIGO )
            return "over " + number( lower - 1 );
        return number( lower ) + " to " + number( limit );
    }

    /** @return {@code 2,000}: a bank with a thousands separator */
    public static String number( final int value ) {
        return String.format( Locale.ROOT, "%,d", Integer.valueOf( value ) );
    }
}
