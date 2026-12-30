package io.github.minetonight.larvasecondslostextmod;

import java.util.Locale;

/**
 * A player's ladder MMR in one replay (Epic 27, S11): Scelight's {@code scaledRating} of the user's init data, its server, its league
 * and tier on that server, and the MMR on the Europe scale of the curves. Ladder replays carry it; custom games and replays of players
 * without a rating do not (null). Immutable.
 */
final class LarvaPlayerMmr {

    private final int mmr;

    private final String server;

    private final LarvaLeagueTier leagueTier;

    private final double europeMmr;

    private LarvaPlayerMmr( final int mmr, final String server, final LarvaLeagueTier leagueTier, final double europeMmr ) {
        this.mmr = mmr;
        this.server = server;
        this.leagueTier = leagueTier;
        this.europeMmr = europeMmr;
    }

    /**
     * @param rating the replay's {@code scaledRating} of the player; null when the replay has none
     * @param regionId the player's Battle.net region (1 Americas, 2 Europe, 3 Korea); null when unknown
     * @param limits the league limits
     * @return the player's MMR; null without a positive rating or on a server the limits do not know (China)
     */
    static LarvaPlayerMmr of( final Integer rating, final Integer regionId, final LarvaLeagueLimits limits ) {
        if ( rating == null || rating.intValue() <= 0 || limits == null )
            return null;
        final String server = LarvaLeagueLimits.serverOfRegion( regionId );
        if ( !limits.knows( server ) )
            return null;
        return new LarvaPlayerMmr( rating.intValue(), server, limits.leagueOf( rating.intValue(), server ),
                limits.europeScale( rating.intValue(), server ) );
    }

    /** @return the rating of an init-data value: an Integer or other Number; null otherwise */
    static Integer ratingOf( final Object value ) {
        return value instanceof Number ? Integer.valueOf( ( (Number) value ).intValue() ) : null;
    }

    /** @return the MMR on the player's own server */
    int getMmr() {
        return mmr;
    }

    /** @return {@code AMERICAS}, {@code EUROPE} or {@code KOREA} */
    String getServer() {
        return server;
    }

    /** @return {@code Europe}, {@code Americas} or {@code Korea} */
    String getServerText() {
        return server.charAt( 0 ) + server.substring( 1 ).toLowerCase( Locale.ROOT );
    }

    /** @return the league and tier of the MMR on the player's server */
    LarvaLeagueTier getLeagueTier() {
        return leagueTier;
    }

    /** @return the MMR on the Europe scale of the curves */
    double getEuropeMmr() {
        return europeMmr;
    }

    /** @return {@code 3,450 MMR (Platinum 2)} */
    String describe() {
        return String.format( Locale.ROOT, "%,d MMR (%s)", Integer.valueOf( mmr ), leagueTier );
    }

    /** @return {@code , 3,450 MMR (Platinum 2)} to append to the player's overview line; empty without an MMR */
    static String overviewSuffix( final LarvaPlayerMmr playerMmr ) {
        return playerMmr == null ? "" : ", " + playerMmr.describe();
    }
}
