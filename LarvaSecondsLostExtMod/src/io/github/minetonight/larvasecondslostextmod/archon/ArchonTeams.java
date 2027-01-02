package io.github.minetonight.larvasecondslostextmod.archon;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Who plays which player (Epic 37, D-01): in archon mode several people share one player of the game. The tracker's {@code PlayerSetup}
 * events name the users of every player; partners have the same player id. Works on plain values, without Scelight types.
 */
final class ArchonTeams {

    /** A lobby slot of a person or computer that plays (no observers). */
    static final class Seat {

        final int slotIndex;

        /** Null for a computer player. */
        final Integer userId;

        /** The user id of the archon team's leader; null for the leader and for everyone who plays alone. */
        final Integer leaderUserId;

        Seat( final int slotIndex, final Integer userId, final Integer leaderUserId ) {
            this.slotIndex = slotIndex;
            this.userId = userId;
            this.leaderUserId = leaderUserId;
        }
    }

    /** One {@code PlayerSetup} event of the tracker: the player a lobby slot plays. */
    static final class Setup {

        final int playerId;

        final int slotIndex;

        Setup( final int playerId, final int slotIndex ) {
            this.playerId = playerId;
            this.slotIndex = slotIndex;
        }
    }

    /** A player of the game and the seats that play it, in lobby order. */
    static final class Team {

        final int playerId;

        final List< Seat > seats;

        Team( final int playerId, final List< Seat > seats ) {
            this.playerId = playerId;
            this.seats = Collections.unmodifiableList( new ArrayList<>( seats ) );
        }

        /** @return the seat without a leader above it: the team's color, slot and MMR come from it */
        Seat getLeader() {
            for ( final Seat seat : seats )
                if ( seat.leaderUserId == null )
                    return seat;
            return seats.get( 0 );
        }

        /** @return the team's people; empty for a computer player */
        List< Seat > getPeople() {
            final List< Seat > people = new ArrayList<>();
            for ( final Seat seat : seats )
                if ( seat.userId != null )
                    people.add( seat );
            return people;
        }

        /** @return true if more than one person plays the player */
        boolean isArchon() {
            return getPeople().size() > 1;
        }
    }

    private static final Comparator< Seat > LOBBY_ORDER = new Comparator< Seat >() {
        @Override
        public int compare( final Seat a, final Seat b ) {
            return Integer.compare( a.slotIndex, b.slotIndex );
        }
    };

    private ArchonTeams() {
    }

    /** @return true if anyone in the lobby plays under a leader */
    static boolean isArchon( final List< Seat > seats ) {
        for ( final Seat seat : seats )
            if ( seat.leaderUserId != null )
                return true;
        return false;
    }

    /**
     * @param seats the lobby's playing seats
     * @param setups the tracker's {@code PlayerSetup} events; empty if the replay was read without its events
     * @return the players by player id. Without setups the seats are grouped by their leader and numbered in lobby order, which is not
     *         always the game's order: good enough for names and races, not for reading tracker events.
     */
    static List< Team > of( final List< Seat > seats, final List< Setup > setups ) {
        final Map< Integer, List< Seat > > byPlayerId = new TreeMap<>();
        if ( setups.isEmpty() )
            groupByLeader( seats, byPlayerId );
        else
            for ( final Setup setup : setups )
                for ( final Seat seat : seats )
                    if ( seat.slotIndex == setup.slotIndex )
                        seatsOf( byPlayerId, setup.playerId ).add( seat );
        final List< Team > teams = new ArrayList<>();
        for ( final Map.Entry< Integer, List< Seat > > entry : byPlayerId.entrySet() ) {
            Collections.sort( entry.getValue(), LOBBY_ORDER );
            teams.add( new Team( entry.getKey().intValue(), entry.getValue() ) );
        }
        return teams;
    }

    private static void groupByLeader( final List< Seat > seats, final Map< Integer, List< Seat > > byPlayerId ) {
        final List< Seat > ordered = new ArrayList<>( seats );
        Collections.sort( ordered, LOBBY_ORDER );
        final Map< Integer, Integer > playerIdByLeader = new TreeMap<>();
        int playerId = 0;
        for ( final Seat seat : ordered ) {
            final Integer leader = seat.leaderUserId == null ? seat.userId : seat.leaderUserId;
            Integer known = leader == null ? null : playerIdByLeader.get( leader );
            if ( known == null ) {
                known = Integer.valueOf( ++playerId );
                if ( leader != null )
                    playerIdByLeader.put( leader, known );
            }
            seatsOf( byPlayerId, known.intValue() ).add( seat );
        }
    }

    private static List< Seat > seatsOf( final Map< Integer, List< Seat > > byPlayerId, final int playerId ) {
        List< Seat > seats = byPlayerId.get( Integer.valueOf( playerId ) );
        if ( seats == null )
            byPlayerId.put( Integer.valueOf( playerId ), seats = new ArrayList<>() );
        return seats;
    }
}
