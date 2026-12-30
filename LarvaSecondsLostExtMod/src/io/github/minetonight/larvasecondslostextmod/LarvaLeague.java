package io.github.minetonight.larvasecondslostextmod;

/**
 * The leagues a stat is compared with (Epic 27, 5.0), weakest first. Bronze to master have three tiers; GM and pro have none. Pro is
 * not a ladder league: it is the tournament games of the pro tier.
 */
enum LarvaLeague {

    BRONZE( "Bronze", true ), SILVER( "Silver", true ), GOLD( "Gold", true ), PLATINUM( "Platinum", true ), DIAMOND( "Diamond", true ),
    MASTER( "Master", true ), GRANDMASTER( "GM", false ), PRO( "pro", false );

    private final String text;

    private final boolean tiered;

    LarvaLeague( final String text, final boolean tiered ) {
        this.text = text;
        this.tiered = tiered;
    }

    /** @return the league's name in texts: {@code Platinum}, {@code GM}, {@code pro} */
    String getText() {
        return text;
    }

    /** @return true for the leagues with tiers 1 to 3 (bronze to master) */
    boolean isTiered() {
        return tiered;
    }

    /** @return the league of a {@code larva-league-limits.properties} tier key prefix ({@code DIAMOND}), or null */
    static LarvaLeague ofKey( final String key ) {
        for ( final LarvaLeague league : values() )
            if ( league.name().equals( key ) )
                return league;
        return null;
    }
}
