package io.github.minetonight.larvasecondslostextmod.rhythm;

import io.github.minetonight.larvasecondslostextmod.LarvaGamePhase;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** The spending rhythm of one player (Epic 22, S05): rounds with their snapshots, gaps, and the stats of each phase. */
public final class PlayerRhythmAnalysis {

    private final int playerId;

    private final List< SpendingRound > rounds;

    private final List< RoundSnapshot > snapshots;

    private final List< SpendingGap > gaps;

    private final Map< LarvaGamePhase, RhythmPhaseStats > statsByPhase;

    private final int eggStartsWithoutBirth;

    private final int otherEnds;

    private final List< int[] > droneEggs;

    /** @return {egg start, drone birth} loops of the drone eggs */
    public List< int[] > getDroneEggs() {
        return droneEggs;
    }

    public PlayerRhythmAnalysis( final int playerId, final List< SpendingRound > rounds, final List< RoundSnapshot > snapshots,
            final List< SpendingGap > gaps, final Map< LarvaGamePhase, RhythmPhaseStats > statsByPhase, final int eggStartsWithoutBirth,
            final int otherEnds ) {
        this( playerId, rounds, snapshots, gaps, statsByPhase, eggStartsWithoutBirth, otherEnds, Collections.< int[] >emptyList() );
    }

    /** @param droneEggs {egg start, drone birth} loops of the drone eggs: the drones in production (2026-12-17) */
    public PlayerRhythmAnalysis( final int playerId, final List< SpendingRound > rounds, final List< RoundSnapshot > snapshots,
            final List< SpendingGap > gaps, final Map< LarvaGamePhase, RhythmPhaseStats > statsByPhase, final int eggStartsWithoutBirth,
            final int otherEnds, final List< int[] > droneEggs ) {
        this.droneEggs = Collections.unmodifiableList( new ArrayList<>( droneEggs ) );
        if ( rounds.size() != snapshots.size() )
            throw new IllegalArgumentException( "one snapshot per round: " + rounds.size() + " rounds, " + snapshots.size() + " snapshots" );
        this.playerId = playerId;
        this.rounds = Collections.unmodifiableList( new ArrayList<>( rounds ) );
        this.snapshots = Collections.unmodifiableList( new ArrayList<>( snapshots ) );
        this.gaps = Collections.unmodifiableList( new ArrayList<>( gaps ) );
        final Map< LarvaGamePhase, RhythmPhaseStats > copy = new EnumMap<>( LarvaGamePhase.class );
        copy.putAll( statsByPhase );
        this.statsByPhase = Collections.unmodifiableMap( copy );
        this.eggStartsWithoutBirth = eggStartsWithoutBirth;
        this.otherEnds = otherEnds;
    }

    public int getPlayerId() {
        return playerId;
    }

    public List< SpendingRound > getRounds() {
        return rounds;
    }

    /** @return one snapshot per round, same order as {@link #getRounds()} */
    public List< RoundSnapshot > getSnapshots() {
        return snapshots;
    }

    /** @return one gap per pair of consecutive rounds; gap i opens with round i */
    public List< SpendingGap > getGaps() {
        return gaps;
    }

    /** @return the phases the player reached, in phase order */
    public Map< LarvaGamePhase, RhythmPhaseStats > getStatsByPhase() {
        return statsByPhase;
    }

    /** @return the phase's stats, or null if the player has none there */
    public RhythmPhaseStats getPhaseStats( final LarvaGamePhase phase ) {
        return statsByPhase.get( phase );
    }

    public int getEggStartsWithoutBirth() {
        return eggStartsWithoutBirth;
    }

    public int getOtherEnds() {
        return otherEnds;
    }
}
