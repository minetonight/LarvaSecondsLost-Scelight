package io.github.minetonight.larvasecondslostextmod.archon;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import hu.scelightapi.sc2.rep.factory.IRepParserEngine;
import hu.scelightapi.sc2.rep.model.IEvent;
import hu.scelightapi.sc2.rep.model.IReplay;
import hu.scelightapi.sc2.rep.model.details.IDetails;
import hu.scelightapi.sc2.rep.model.details.IPlayer;
import hu.scelightapi.sc2.rep.model.initdata.IInitData;
import hu.scelightapi.sc2.rep.model.initdata.lobbystate.ILobbyState;
import hu.scelightapi.sc2.rep.model.initdata.lobbystate.ISlot;
import hu.scelightapi.sc2.rep.model.initdata.userinitdata.IUserInitData;
import hu.scelightapi.sc2.rep.model.trackerevents.ITrackerEvents;
import hu.scelightapi.sc2.rep.repproc.IUser;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.junit.Test;

/**
 * E37-S02, S04: the adapter between Scelight's people and the game's players, on fake replay objects. A fake {@code IRepProcessor} needs
 * the Scelight runtime, so the processor's view is covered by {@code ant TEST_GOLDEN_ARCHON} and the other goldens.
 */
public class ArchonGameTest {

    private static final Path FILE = Paths.get( "archon.SC2Replay" );

    private static final Integer HUMAN = Integer.valueOf( 2 );

    /** Answers by method name: a fake of any Scelight interface. */
    private static final class Fake {

        private final Map< String, Object > answers = new HashMap<>();

        Fake with( final String method, final Object value ) {
            answers.put( method, value );
            return this;
        }

        < T > T as( final Class< T > type ) {
            return InterfaceView.of( type, null, answers );
        }
    }

    private static ISlot slot( final int userId, final Integer leader, final int team ) {
        return new Fake().with( "getControl", HUMAN ).with( "getObserve", Integer.valueOf( 0 ) ).with( "getUserId", Integer.valueOf( userId ) )
                .with( "getTandemLeaderUserId", leader ).with( "getWorkingSetSlotId", Integer.valueOf( 10 + userId ) )
                .with( "getTeamId", Integer.valueOf( team ) ).as( ISlot.class );
    }

    /** A seat of the A.I.; in an archon team of the A.I. the second seat has a leader that is no user. */
    private static ISlot computer( final int workingSetSlotId, final Integer leader ) {
        return new Fake().with( "getControl", Integer.valueOf( 3 ) ).with( "getObserve", Integer.valueOf( 0 ) ).with( "getUserId", null )
                .with( "getTandemLeaderUserId", leader ).with( "getWorkingSetSlotId", Integer.valueOf( workingSetSlotId ) )
                .with( "getTeamId", Integer.valueOf( 1 ) ).as( ISlot.class );
    }

    private static IPlayer person( final int userId, final String name ) {
        return new Fake().with( "getWorkingSetSlotId", Integer.valueOf( 10 + userId ) ).with( "getName", name ).with( "getToon", null )
                .with( "getArgb", new int[] { 255, userId, 0, 0 } ).as( IPlayer.class );
    }

    private static IUserInitData uid( final String name, final Integer mmr ) {
        return new Fake().with( "getName", name ).with( "getFullName", "[clan]" + name ).with( "get", new InterfaceView.Answer() {
            @Override
            public Object answer( final Object[] args ) {
                final Object key = args[ 0 ] instanceof Object[] ? ( (Object[]) args[ 0 ] )[ 0 ] : args[ 0 ];
                return "scaledRating".equals( key ) ? mmr : null;
            }
        } ).as( IUserInitData.class );
    }

    private static IEvent setup( final int playerId, final int slotId ) {
        return new Fake().with( "getLoop", Integer.valueOf( 0 ) ).with( "getName", "PlayerSetup" ).with( "getPlayerId", Integer.valueOf( playerId ) )
                .with( "get", Integer.valueOf( slotId ) ).as( IEvent.class );
    }

    /** Lobby: Solo against Lead and Mate; in the game the team is player 1. */
    private static IReplay replay( final boolean archon, final boolean withEvents ) {
        final ISlot[] slots = { slot( 0, null, 0 ), slot( 1, null, 1 ), slot( 2, archon ? Integer.valueOf( 1 ) : null, 1 ) };
        final IUserInitData[] uids = { uid( "Solo", Integer.valueOf( 3000 ) ), uid( "Lead", null ), uid( "Mate", Integer.valueOf( 4100 ) ) };
        return replay( slots, uids, new IPlayer[] { person( 0, "Solo" ), person( 1, "Lead" ), person( 2, "Mate" ) },
                withEvents ? new IEvent[] { setup( 1, 1 ), setup( 1, 2 ), setup( 2, 0 ) } : null );
    }

    /** Lobby: Lead and Mate against an archon team of the A.I., whose second seat is missing in the player list. */
    private static IReplay againstComputers( final boolean withEvents ) {
        final ISlot[] slots = { slot( 0, null, 0 ), computer( 20, null ), slot( 1, Integer.valueOf( 0 ), 0 ), computer( 21, Integer.valueOf( 2 ) ) };
        final IUserInitData[] uids = { uid( "Lead", null ), uid( "Mate", null ) };
        return replay( slots, uids, new IPlayer[] { person( 0, "Lead" ), person( 10, "A.I. 1 (Easy)" ), person( 1, "Mate" ) },
                withEvents ? new IEvent[] { setup( 1, 0 ), setup( 1, 2 ), setup( 2, 1 ), setup( 2, 3 ) } : null );
    }

    private static IReplay replay( final ISlot[] slots, final IUserInitData[] uids, final IPlayer[] players, final IEvent[] setups ) {
        final IInitData init = new Fake().with( "getLobbyState", new Fake().with( "getSlots", slots ).as( ILobbyState.class ) )
                .with( "getUserInitDatas", uids ).as( IInitData.class );
        final IDetails details = new Fake().with( "getTitle", "A map" ).with( "getPlayerList", players ).as( IDetails.class );
        final ITrackerEvents tracker = setups == null ? null : new Fake().with( "getEvents", setups ).as( ITrackerEvents.class );
        return new Fake().with( "getInitData", init ).with( "getDetails", details ).with( "getTrackerEvents", tracker ).with( "getGameEvents", null )
                .as( IReplay.class );
    }

    @Test
    public void aLeaderAboveSomeoneMakesAnArchonReplay() {
        assertTrue( ArchonGame.isArchon( replay( true, true ) ) );
        assertFalse( ArchonGame.isArchon( replay( false, true ) ) );
        assertFalse( "a replay that could not be read", ArchonGame.isArchon( null ) );
    }

    @Test
    public void anArchonReplayHasOneUserPerPlayer() {
        final ArchonGame game = new ArchonGame( replay( true, true ) );
        final IUser[] byPlayerId = game.getUsersByPlayerId();
        assertEquals( 3, byPlayerId.length );
        assertNull( byPlayerId[ 0 ] );
        assertEquals( "the game's ids, not the lobby's order", "Lead + Mate", byPlayerId[ 1 ].getName() );
        assertEquals( "[clan]Lead + [clan]Mate", byPlayerId[ 1 ].getFullName() );
        assertEquals( "Solo", byPlayerId[ 2 ].getName() );
        assertSame( byPlayerId[ 2 ], game.getUsersByUserId()[ 0 ] );
        assertSame( byPlayerId[ 1 ], game.getUsersByUserId()[ 1 ] );
        assertSame( byPlayerId[ 1 ], game.getUsersByUserId()[ 2 ] );
        assertEquals( "[clan]Lead + [clan]Mate vs [clan]Solo", game.getPlayersGrouped() );
    }

    @Test
    public void theReplaysPlayerListHoldsTheTeam() {
        final IDetails details = new ArchonGame( replay( true, true ) ).getReplay().getDetails();
        assertEquals( "A map", details.getTitle() );
        assertEquals( 2, details.getPlayerList().length );
        final IPlayer team = details.getPlayerList()[ 0 ];
        assertEquals( "Lead + Mate", team.getName() );
        assertEquals( "the leader's color", 1, team.getArgb()[ 1 ] );
        assertTrue( team instanceof ArchonTeamPlayer );
        assertEquals( 2, ( (ArchonTeamPlayer) team ).getPartners().size() );
        assertEquals( "Mate", ( (ArchonTeamPlayer) team ).getPartners().get( 1 ).getName() );
        assertEquals( "Solo", details.getPlayerList()[ 1 ].getName() );
        assertFalse( details.getPlayerList()[ 1 ] instanceof ArchonTeamPlayer );
    }

    @Test
    public void theTeamsMmrIsAnyPartners() {
        final IUser team = new ArchonGame( replay( true, true ) ).getUsersByPlayerId()[ 1 ];
        assertEquals( Integer.valueOf( 4100 ), team.getUid().< Integer > get( "scaledRating" ) );
    }

    @Test
    public void withoutEventsThePlayersFollowTheLobby() {
        final IUser[] byPlayerId = new ArchonGame( replay( true, false ) ).getUsersByPlayerId();
        assertEquals( "Solo", byPlayerId[ 1 ].getName() );
        assertEquals( "Lead + Mate", byPlayerId[ 2 ].getName() );
    }

    @Test
    public void anArchonTeamOfTheComputerIsOnePlayer() {
        for ( final boolean withEvents : new boolean[] { true, false } ) {
            final IPlayer[] players = new ArchonGame( againstComputers( withEvents ) ).getReplay().getDetails().getPlayerList();
            assertEquals( "events " + withEvents, 2, players.length );
            assertEquals( "Lead + Mate", players[ 0 ].getName() );
            assertEquals( "A.I. 1 (Easy)", players[ 1 ].getName() );
        }
    }

    @Test
    public void aViewWithoutAnObjectBehindItSaysSo() {
        try {
            new ArchonGame( replay( true, true ) ).getUsersByPlayerId()[ 1 ].getApm();
            fail( "nobody knows" );
        } catch ( final IllegalStateException e ) {
            assertEquals( "IUser.getApm() is unknown: Scelight could not process this archon replay.", e.getMessage() );
        }
    }

    @Test
    public void filesNobodyCanReadStayFailures() {
        assertNull( "a broken file", engine( null ).getRepProc( FILE ) );
        assertNull( "no archon team, so nothing to repair", engine( replay( false, true ) ).getRepProc( FILE ) );
        assertNull( engine( null ).parseAndWrapReplay( FILE ) );
    }

    /** An engine whose processor fails, with the replay it can parse. */
    private static ArchonAwareParserEngine engine( final IReplay parsed ) {
        return new ArchonAwareParserEngine( new Fake().with( "getRepProc", null ).with( "parseAndWrapReplay", null ).with( "parseReplay", parsed )
                .as( IRepParserEngine.class ) );
    }

    @Test
    public void aViewHandsExceptionsOnUnwrapped() {
        final IReplay failing = new Fake().with( "getDetails", new InterfaceView.Answer() {
            @Override
            public Object answer( final Object[] args ) {
                throw new UnsupportedOperationException( "inner" );
            }
        } ).as( IReplay.class );
        try {
            InterfaceView.of( IReplay.class, failing, Collections.< String, Object > emptyMap() ).getDetails();
            fail();
        } catch ( final UnsupportedOperationException e ) {
            assertEquals( "inner", e.getMessage() );
        }
    }
}
