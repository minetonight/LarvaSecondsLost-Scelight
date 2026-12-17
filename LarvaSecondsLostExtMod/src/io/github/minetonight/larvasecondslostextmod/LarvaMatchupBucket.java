package io.github.minetonight.larvasecondslostextmod;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Table buckets of the multi-replay analysis (E17-S11, FR-12). {@link #ALL} pools every game; {@code ZVP}, {@code ZVT} and
 * {@code ZVZ} are the matchups of a Zerg player, decided by the opponent's race (D-7). {@code TVZ} and {@code PVZ} are the
 * matchups of a Terran or Protoss player against Zerg (Epic 23); {@code TVP}, {@code TVT}, {@code PVT} and {@code PVP} their other
 * matchups (Epic 24). Each race's tables use its list: {@link #ZERG_BUCKETS}, {@link #TERRAN_BUCKETS}, {@link #PROTOSS_BUCKETS}.
 *
 * <p>Declaration order is the display order (OQ-3); within a race it is the order of its list.</p>
 */
public enum LarvaMatchupBucket {

    /** Every eligible player-game of the tracked player. */
    ALL( "All" ),

    /** Zerg vs. Protoss. */
    ZVP( "ZvP" ),

    /** Zerg vs. Terran. */
    ZVT( "ZvT" ),

    /** Zerg vs. Zerg. */
    ZVZ( "ZvZ" ),

    /** Terran vs. Zerg, seen from the Terran (Epic 23). */
    TVZ( "TvZ" ),

    /** Protoss vs. Zerg, seen from the Protoss (Epic 23). */
    PVZ( "PvZ" ),

    /** Terran vs. Protoss, seen from the Terran (Epic 24). */
    TVP( "TvP" ),

    /** Terran vs. Terran (Epic 24). */
    TVT( "TvT" ),

    /** Protoss vs. Terran, seen from the Protoss (Epic 24). */
    PVT( "PvT" ),

    /** Protoss vs. Protoss (Epic 24). */
    PVP( "PvP" );

    /** The buckets of a Zerg player's tables and band keys, in display order: All, ZvP, ZvT, ZvZ. */
    public static final List< LarvaMatchupBucket > ZERG_BUCKETS = Collections.unmodifiableList( Arrays.asList( ALL, ZVP, ZVT, ZVZ ) );

    /** The buckets of a Terran player's tables (Epic 24, 3.1): All, then TvZ (its 4.0 place), TvP and TvT. */
    public static final List< LarvaMatchupBucket > TERRAN_BUCKETS = Collections.unmodifiableList( Arrays.asList( ALL, TVZ, TVP, TVT ) );

    /** The buckets of a Protoss player's tables (Epic 24, 3.1): All, then PvZ, PvT and PvP. */
    public static final List< LarvaMatchupBucket > PROTOSS_BUCKETS = Collections.unmodifiableList( Arrays.asList( ALL, PVZ, PVT, PVP ) );

    private final String label;

    private LarvaMatchupBucket( final String label ) {
        this.label = label;
    }

    /** @return display label such as {@code ZvP} */
    public String getLabel() {
        return label;
    }

    /** @return the race of the player whose matchup this is; null for {@link #ALL} */
    public LarvaRace getPlayerRace() {
        switch ( this ) {
            case ZVP :
            case ZVT :
            case ZVZ :
                return LarvaRace.ZERG;
            case TVZ :
            case TVP :
            case TVT :
                return LarvaRace.TERRAN;
            case PVZ :
            case PVT :
            case PVP :
                return LarvaRace.PROTOSS;
            default :
                return null;
        }
    }

    /** @return the race's buckets: {@link #ZERG_BUCKETS}, {@link #TERRAN_BUCKETS} or {@link #PROTOSS_BUCKETS}; just All otherwise */
    public static List< LarvaMatchupBucket > bucketsOf( final LarvaRace race ) {
        if ( race == LarvaRace.ZERG )
            return ZERG_BUCKETS;
        if ( race == LarvaRace.TERRAN )
            return TERRAN_BUCKETS;
        if ( race == LarvaRace.PROTOSS )
            return PROTOSS_BUCKETS;
        return Collections.singletonList( ALL );
    }

    /**
     * The matchup of a player (D-7, Epic 23, Epic 24): by the player's race and the opponent's race.
     *
     * @param race the player's race; may be null
     * @param opponentRace the race of the other player of a two-player game; may be null
     * @return the matchup seen from the player, such as {@code TVP}; null when a race is unknown, random or missing
     */
    public static LarvaMatchupBucket of( final LarvaRace race, final LarvaRace opponentRace ) {
        if ( race == null || opponentRace == null )
            return null;
        switch ( race ) {
            case ZERG :
                return opponentRace == LarvaRace.PROTOSS ? ZVP : opponentRace == LarvaRace.TERRAN ? ZVT : opponentRace == LarvaRace.ZERG ? ZVZ : null;
            case TERRAN :
                return opponentRace == LarvaRace.ZERG ? TVZ : opponentRace == LarvaRace.PROTOSS ? TVP : opponentRace == LarvaRace.TERRAN ? TVT : null;
            case PROTOSS :
                return opponentRace == LarvaRace.ZERG ? PVZ : opponentRace == LarvaRace.TERRAN ? PVT : opponentRace == LarvaRace.PROTOSS ? PVP : null;
            default :
                return null;
        }
    }
}
