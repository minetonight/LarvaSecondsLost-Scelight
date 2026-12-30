package io.github.minetonight.larvasecondslostextmod;

/** A league and its tier (Epic 27, 5.0): {@code Platinum 2}; GM and pro have tier 0. Immutable. */
final class LarvaLeagueTier {

    private final LarvaLeague league;

    private final int tier;

    private LarvaLeagueTier( final LarvaLeague league, final int tier ) {
        this.league = league;
        this.tier = tier;
    }

    /**
     * @param league the league
     * @param tier 1 to 3 for bronze to master; ignored (0) for GM and pro
     * @return the league and tier
     */
    static LarvaLeagueTier of( final LarvaLeague league, final int tier ) {
        if ( league == null )
            throw new IllegalArgumentException( "league is required" );
        if ( league.isTiered() && ( tier < 1 || tier > 3 ) )
            throw new IllegalArgumentException( "tier must be 1 to 3 for " + league + ": " + tier );
        return new LarvaLeagueTier( league, league.isTiered() ? tier : 0 );
    }

    LarvaLeague getLeague() {
        return league;
    }

    /** @return 1 to 3, or 0 for GM and pro */
    int getTier() {
        return tier;
    }

    /** @return the stored form (Epic 27, S14): {@code PLATINUM 2}, {@code GRANDMASTER}, {@code PRO} */
    String key() {
        return league.isTiered() ? league.name() + " " + tier : league.name();
    }

    /** @return the league and tier of {@link #key()}, or null for null or a malformed key */
    static LarvaLeagueTier ofKey( final String key ) {
        if ( key == null )
            return null;
        final String[] parts = key.trim().split( " " );
        final LarvaLeague league = LarvaLeague.ofKey( parts[ 0 ] );
        if ( league == null || parts.length != ( league.isTiered() ? 2 : 1 ) )
            return null;
        try {
            return of( league, league.isTiered() ? Integer.parseInt( parts[ 1 ] ) : 0 );
        } catch ( final IllegalArgumentException e ) { // NumberFormatException included: not a tier
            return null;
        }
    }

    /** @return {@code Platinum 2}, {@code GM}, {@code pro} */
    @Override
    public String toString() {
        return league.isTiered() ? league.getText() + " " + tier : league.getText();
    }

    @Override
    public boolean equals( final Object o ) {
        return o instanceof LarvaLeagueTier && ( (LarvaLeagueTier) o ).league == league && ( (LarvaLeagueTier) o ).tier == tier;
    }

    @Override
    public int hashCode() {
        return league.hashCode() * 31 + tier;
    }
}
