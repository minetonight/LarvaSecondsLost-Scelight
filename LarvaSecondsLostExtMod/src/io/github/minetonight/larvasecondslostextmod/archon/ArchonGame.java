package io.github.minetonight.larvasecondslostextmod.archon;

import hu.scelightapi.sc2.rep.model.IEvent;
import hu.scelightapi.sc2.rep.model.IReplay;
import hu.scelightapi.sc2.rep.model.details.IDetails;
import hu.scelightapi.sc2.rep.model.details.IPlayer;
import hu.scelightapi.sc2.rep.model.details.IResult;
import hu.scelightapi.sc2.rep.model.gameevents.IGameEvents;
import hu.scelightapi.sc2.rep.model.initdata.lobbystate.ISlot;
import hu.scelightapi.sc2.rep.model.initdata.userinitdata.IUserInitData;
import hu.scelightapi.sc2.rep.repproc.IFormat;
import hu.scelightapi.sc2.rep.repproc.IRepProcessor;
import hu.scelightapi.sc2.rep.repproc.IUser;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * An archon replay seen as a game between the players of the game, not between people (Epic 37, D-02): one {@link IUser} and one
 * {@link IPlayer} per player, named after all partners. The analysis reads the view like any other replay.
 *
 * <p>Scelight's own lists hold people in lobby order, while the tracker events count players; the player's number in Scelight's list is
 * then another player or nobody.</p>
 */
final class ArchonGame {

    /** Between the partners' names (D-04). */
    static final String PARTNER_SEPARATOR = " + ";

    /** Raw {@code control} values of a lobby slot. */
    private static final int CONTROL_HUMAN = 2;

    private static final int CONTROL_COMPUTER = 3;

    private static final String PLAYER_SETUP = "PlayerSetup";

    private static final String SCALED_RATING = "scaledRating";

    /** User ids are 0 to 15; 16 is the game itself. */
    private static final int USER_COUNT = 17;

    private final IReplay replay;

    private final ISlot[] slots;

    /** One per player, by player id. */
    private final List< IUser > users = new ArrayList<>();

    private final List< IPlayer > players = new ArrayList<>();

    /** Every partner's user id leads to the team. */
    private final IUser[] byUserId = new IUser[ USER_COUNT ];

    private final IUser[] byPlayerId;

    /** @param replay an archon replay */
    ArchonGame( final IReplay replay ) {
        this.replay = replay;
        slots = slotsOf( replay );
        final List< ArchonTeams.Setup > setups = setupsOf( replay );
        final List< ArchonTeams.Seat > seats = seatsOf( slots );
        final List< ArchonTeams.Team > teams = ArchonTeams.of( setups.isEmpty() ? withoutExtraComputers( seats ) : seats, setups );
        final int[] lastCommandLoops = lastCommandLoops();
        byPlayerId = new IUser[ teams.isEmpty() ? 1 : teams.get( teams.size() - 1 ).playerId + 1 ];
        for ( final ArchonTeams.Team team : teams ) {
            final IUser user = userOf( team, lastCommandLoops );
            users.add( user );
            players.add( user.getPlayer() );
            byPlayerId[ team.playerId ] = user;
            for ( final ArchonTeams.Seat seat : team.getPeople() )
                if ( seat.userId.intValue() < USER_COUNT )
                    byUserId[ seat.userId.intValue() ] = user;
        }
    }

    /** @return true if anyone in the replay's lobby plays under an archon leader */
    static boolean isArchon( final IReplay replay ) {
        return ArchonTeams.isArchon( seatsOf( slotsOf( replay ) ) );
    }

    /** @return the players' users; the index is the tracker's player id */
    IUser[] getUsersByPlayerId() {
        return byPlayerId;
    }

    /** @return the players' users; the index is the user id of a person */
    IUser[] getUsersByUserId() {
        return byUserId;
    }

    /** @return the replay with one player per player of the game in its details */
    IReplay getReplay() {
        final IDetails details = InterfaceView.of( IDetails.class, replay.getDetails(),
                Collections.< String, Object >singletonMap( "getPlayerList", players.toArray( new IPlayer[ players.size() ] ) ) );
        return InterfaceView.of( IReplay.class, replay, Collections.< String, Object >singletonMap( "getDetails", details ) );
    }

    /**
     * @param file the replay file
     * @param processor Scelight's processor of the replay, or null if Scelight failed on it
     * @return a processor of the replay's players
     */
    IRepProcessor asProcessor( final Path file, final IRepProcessor processor ) {
        final Map< String, Object > answers = new HashMap<>();
        answers.put( "getFile", file );
        answers.put( "getReplay", getReplay() );
        answers.put( "getUsers", users.toArray( new IUser[ users.size() ] ) );
        answers.put( "getPlayerUsers", users.toArray( new IUser[ users.size() ] ) );
        answers.put( "getUsersByUserId", byUserId );
        answers.put( "getUsersByPlayerId", byPlayerId );
        answers.put( "getUser", new InterfaceView.Answer() {
            @Override
            public Object answer( final Object[] args ) {
                final int userId = ( (Integer) args[ 0 ] ).intValue();
                return userId < 0 || userId >= byUserId.length ? null : byUserId[ userId ];
            }
        } );
        answers.put( "isArchon", Boolean.TRUE );
        answers.put( "getFormat", new InterfaceView.Answer() {
            @Override
            public Object answer( final Object[] args ) {
                return IFormat.ARCHON;
            }
        } );
        answers.put( "getPlayersGrouped", getPlayersGrouped() );
        answers.put( "getWinnersString", new InterfaceView.Answer() {
            @Override
            public Object answer( final Object[] args ) {
                return winners( players );
            }
        } );
        if ( processor == null )
            answers.put( "getTagTransformation", null );
        return InterfaceView.of( IRepProcessor.class, processor, answers );
    }

    private IUser userOf( final ArchonTeams.Team team, final int[] lastCommandLoops ) {
        final List< IPlayer > partners = new ArrayList<>();
        final List< String > names = new ArrayList<>();
        final List< String > fullNames = new ArrayList<>();
        int lastCommandLoop = 0;
        for ( final ArchonTeams.Seat seat : team.getPeople().isEmpty() ? team.seats.subList( 0, 1 ) : team.getPeople() ) {
            final IPlayer player = playerOf( seat );
            final IUserInitData uid = uidOf( seat );
            if ( player != null )
                partners.add( player );
            names.add( uid != null ? uid.getName() : player == null ? "Player " + team.playerId : player.getName() );
            fullNames.add( uid != null && uid.getFullName() != null ? uid.getFullName() : names.get( names.size() - 1 ) );
            if ( seat.userId != null && seat.userId.intValue() < USER_COUNT )
                lastCommandLoop = Math.max( lastCommandLoop, lastCommandLoops[ seat.userId.intValue() ] );
        }
        final ArchonTeams.Seat leader = team.getLeader();
        final IPlayer player = playerView( playerOf( leader ), join( names ), partners );
        final Map< String, Object > answers = new HashMap<>();
        answers.put( "getName", join( names ) );
        answers.put( "getFullName", join( fullNames ) );
        answers.put( "getPlayer", player );
        answers.put( "getToon", player.getToon() );
        answers.put( "getSlot", slots[ leader.slotIndex ] );
        answers.put( "getSlotIdx", Integer.valueOf( leader.slotIndex ) );
        answers.put( "getUid", ratedUid( team ) );
        answers.put( "getLastCmdLoop", Integer.valueOf( lastCommandLoop ) );
        answers.put( "getSq", Integer.valueOf( 0 ) ); // Scelight's belongs to its own list of people; the module computes its own
        return InterfaceView.of( IUser.class, null, answers );
    }

    private static IPlayer playerView( final IPlayer leader, final String name, final List< IPlayer > partners ) {
        final Map< String, Object > answers = new HashMap<>();
        answers.put( "getName", name );
        if ( leader == null ) { // a computer player without an entry of its own
            answers.put( "getRace", null );
            answers.put( "getResult", null );
            answers.put( "getArgb", null );
            answers.put( "getToon", null );
        }
        if ( partners.size() < 2 )
            return InterfaceView.of( IPlayer.class, leader, answers );
        answers.put( "getPartners", Collections.unmodifiableList( partners ) );
        return InterfaceView.of( IPlayer.class, leader, answers, ArchonTeamPlayer.class );
    }

    /** @return the leader's data, or the first partner's with an MMR if the leader has none */
    private IUserInitData ratedUid( final ArchonTeams.Team team ) {
        final IUserInitData leader = uidOf( team.getLeader() );
        if ( leader != null && leader.get( SCALED_RATING ) != null )
            return leader;
        for ( final ArchonTeams.Seat seat : team.getPeople() ) {
            final IUserInitData uid = uidOf( seat );
            if ( uid != null && uid.get( SCALED_RATING ) != null )
                return uid;
        }
        return leader;
    }

    private IUserInitData uidOf( final ArchonTeams.Seat seat ) {
        final IUserInitData[] uids = replay.getInitData().getUserInitDatas();
        return seat.userId == null || uids == null || seat.userId.intValue() >= uids.length ? null : uids[ seat.userId.intValue() ];
    }

    private IPlayer playerOf( final ArchonTeams.Seat seat ) {
        final Integer workingSetSlotId = slots[ seat.slotIndex ].getWorkingSetSlotId();
        if ( workingSetSlotId != null && replay.getDetails().getPlayerList() != null )
            for ( final IPlayer player : replay.getDetails().getPlayerList() )
                if ( player != null && workingSetSlotId.equals( player.getWorkingSetSlotId() ) )
                    return player;
        return null;
    }

    /**
     * An archon team of the A.I. has two computer seats, whose leader is no user of the replay. The player list holds only the first: the
     * way to tell them from two A.I. players when the replay was read without its events.
     */
    private List< ArchonTeams.Seat > withoutExtraComputers( final List< ArchonTeams.Seat > seats ) {
        final List< ArchonTeams.Seat > result = new ArrayList<>();
        for ( final ArchonTeams.Seat seat : seats )
            if ( seat.userId != null || playerOf( seat ) != null )
                result.add( seat );
        return result;
    }

    /** @return the loop of every user's last command, as Scelight counts it ({@code Cmd} events only) */
    private int[] lastCommandLoops() {
        final int[] loops = new int[ USER_COUNT ];
        if ( replay.getGameEvents() != null )
            for ( final IEvent event : replay.getGameEvents().getEvents() )
                if ( event != null && event.getId() == IGameEvents.ID_CMD && event.getUserId() >= 0 && event.getUserId() < USER_COUNT )
                    loops[ event.getUserId() ] = event.getLoop();
        return loops;
    }

    /** As Scelight's: teams apart by {@code vs}, allies by a comma. */
    String getPlayersGrouped() {
        final StringBuilder sb = new StringBuilder();
        Integer lastTeam = null;
        for ( final IUser user : users ) {
            final Integer team = user.getSlot().getTeamId();
            if ( sb.length() > 0 )
                sb.append( team == null || team.equals( lastTeam ) ? ", " : " vs " );
            sb.append( user.getFullName() );
            lastTeam = team;
        }
        return sb.toString();
    }

    private static String winners( final List< IPlayer > players ) {
        final List< String > names = new ArrayList<>();
        for ( final IPlayer player : players )
            if ( player.getResult() != null && player.getResult() == IResult.VICTORY )
                names.add( player.getName() );
        final StringBuilder sb = new StringBuilder();
        for ( final String name : names )
            sb.append( sb.length() == 0 ? "" : ", " ).append( name );
        return sb.toString();
    }

    private static String join( final List< String > names ) {
        final StringBuilder sb = new StringBuilder();
        for ( final String name : names )
            sb.append( sb.length() == 0 ? "" : PARTNER_SEPARATOR ).append( name );
        return sb.toString();
    }

    private static ISlot[] slotsOf( final IReplay replay ) {
        final ISlot[] slots = replay == null || replay.getInitData() == null || replay.getInitData().getLobbyState() == null ? null
                : replay.getInitData().getLobbyState().getSlots();
        return slots == null ? new ISlot[ 0 ] : slots;
    }

    private static List< ArchonTeams.Seat > seatsOf( final ISlot[] slots ) {
        final List< ArchonTeams.Seat > seats = new ArrayList<>();
        for ( int i = 0; i < slots.length; i++ ) {
            final Integer control = slots[ i ] == null ? null : slots[ i ].getControl();
            if ( control == null || control.intValue() != CONTROL_HUMAN && control.intValue() != CONTROL_COMPUTER )
                continue;
            if ( slots[ i ].getObserve() != null && slots[ i ].getObserve().intValue() != 0 )
                continue;
            seats.add( new ArchonTeams.Seat( i, slots[ i ].getUserId(), slots[ i ].getTandemLeaderUserId() ) );
        }
        return seats;
    }

    private static List< ArchonTeams.Setup > setupsOf( final IReplay replay ) {
        final List< ArchonTeams.Setup > setups = new ArrayList<>();
        if ( replay.getTrackerEvents() == null )
            return setups;
        for ( final IEvent event : replay.getTrackerEvents().getEvents() ) {
            if ( event == null )
                continue;
            if ( event.getLoop() > 0 )
                break; // the players are set up before the first loop
            if ( PLAYER_SETUP.equals( event.getName() ) && event.getPlayerId() != null && event.< Object >get( "slotId" ) instanceof Integer )
                setups.add( new ArchonTeams.Setup( event.getPlayerId().intValue(), event.< Integer >get( "slotId" ).intValue() ) );
        }
        return setups;
    }
}
