package hu.aleks.larvasecondslostextmod;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Table buckets of the multi-replay analysis (E17-S11, FR-12). {@link #ALL} pools every game; {@code ZVP}, {@code ZVT} and
 * {@code ZVZ} are the matchups of a Zerg player, decided by the opponent's race (D-7). {@code TVZ} and {@code PVZ} are the
 * matchups of a Terran or Protoss player against Zerg (Epic 23); the Zerg tables and band keys use {@link #ZERG_BUCKETS} only.
 *
 * <p>Declaration order is the display order (OQ-3).</p>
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
    PVZ( "PvZ" );

    /** The buckets of a Zerg player's tables and band keys, in display order: All, ZvP, ZvT, ZvZ. */
    public static final List< LarvaMatchupBucket > ZERG_BUCKETS = Collections.unmodifiableList( Arrays.asList( ALL, ZVP, ZVT, ZVZ ) );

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
                return LarvaRace.TERRAN;
            case PVZ :
                return LarvaRace.PROTOSS;
            default :
                return null;
        }
    }

    /**
     * The matchup of a player (D-7, Epic 23): a Zerg player by the opponent's race, a Terran or Protoss player against Zerg only.
     *
     * @param race the player's race; may be null
     * @param opponentRace the race of the other player of a two-player game; may be null
     * @return {@code ZVP}, {@code ZVT}, {@code ZVZ}, {@code TVZ} or {@code PVZ}; null for any other pairing
     */
    public static LarvaMatchupBucket of( final LarvaRace race, final LarvaRace opponentRace ) {
        if ( race == null || opponentRace == null )
            return null;
        switch ( race ) {
            case ZERG :
                return opponentRace == LarvaRace.PROTOSS ? ZVP : opponentRace == LarvaRace.TERRAN ? ZVT : opponentRace == LarvaRace.ZERG ? ZVZ : null;
            case TERRAN :
                return opponentRace == LarvaRace.ZERG ? TVZ : null;
            case PROTOSS :
                return opponentRace == LarvaRace.ZERG ? PVZ : null;
            default :
                return null;
        }
    }
}
