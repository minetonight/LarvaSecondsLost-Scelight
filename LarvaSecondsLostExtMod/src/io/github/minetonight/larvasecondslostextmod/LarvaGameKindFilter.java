package io.github.minetonight.larvasecondslostextmod;

/**
 * Which games a multi analysis takes (epic 23, 3.9; OQ-22; E23-S21): ladder games, every other game, or all. Not persisted.
 */
public enum LarvaGameKindFilter {

    /** Ladder (AMM) games only: the hub's default, the former "Ladder games only" checkbox on. */
    LADDER( "Ladder" ),

    /** Every game but ladder games: custom lobbies, games against the AI, tournament replays. */
    CUSTOMS( "Customs" ),

    /** All games. */
    MIXED( "Mixed" );

    private final String label;

    private LarvaGameKindFilter( final String label ) {
        this.label = label;
    }

    /** @return the radio button's label */
    public String getLabel() {
        return label;
    }

    /** @return true if a game of this kind passes the filter */
    public boolean accepts( final boolean ladderGame ) {
        switch ( this ) {
            case LADDER :
                return ladderGame;
            case CUSTOMS :
                return !ladderGame;
            case MIXED :
            default :
                return true;
        }
    }

    /** @return the exclusion reason of a game the filter rejects: non-ladder for Ladder, ladder for Customs */
    public LarvaEligibility exclusion() {
        return this == CUSTOMS ? LarvaEligibility.LADDER_GAME : LarvaEligibility.NON_LADDER;
    }

    /** @return the filter of the label or the name, case ignored ({@code ladder}, {@code customs}, {@code mixed}); null for none */
    public static LarvaGameKindFilter parse( final String text ) {
        for ( final LarvaGameKindFilter filter : values() )
            if ( filter.name().equalsIgnoreCase( text ) )
                return filter;
        return null;
    }
}
