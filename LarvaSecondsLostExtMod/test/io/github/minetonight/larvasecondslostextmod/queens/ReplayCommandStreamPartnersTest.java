package io.github.minetonight.larvasecondslostextmod.queens;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

import hu.scelightapi.sc2.rep.model.IEvent;
import hu.scelightapi.sc2.rep.model.gameevents.IGameEvents;
import hu.scelightapi.sc2.rep.model.gameevents.cmd.ICmdEvent;
import hu.scelightapi.sc2.rep.model.gameevents.selectiondelta.IDelta;
import hu.scelightapi.sc2.rep.model.gameevents.selectiondelta.ISelectionDeltaEvent;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

/** E37-S03: partners of an archon team select for themselves; their commands are one player's. */
public class ReplayCommandStreamPartnersTest {

    /** @param answers method name and value by turns; any other method returns null */
    private static < T > T fake( final Class< T > type, final Object... answers ) {
        return type.cast( Proxy.newProxyInstance( type.getClassLoader(), new Class< ? >[] { type }, new InvocationHandler() {
            @Override
            public Object invoke( final Object proxy, final Method method, final Object[] args ) {
                for ( int i = 0; i < answers.length; i += 2 )
                    if ( method.getName().equals( answers[ i ] ) )
                        return answers[ i + 1 ];
                return null;
            }
        } ) );
    }

    private static IEvent selects( final int loop, final int userId, final Integer... tags ) {
        return fake( ISelectionDeltaEvent.class, "getId", Integer.valueOf( IGameEvents.ID_SELECTION_DELTA ), "getLoop", Integer.valueOf( loop ), "getUserId",
                Integer.valueOf( userId ), "getControlGroupId", Integer.valueOf( SelectionModel.ACTIVE ), "getDelta",
                fake( IDelta.class, "getAddUnitTags", tags ) );
    }

    private static IEvent commands( final int loop, final int userId ) {
        return fake( ICmdEvent.class, "getId", Integer.valueOf( IGameEvents.ID_CMD ), "getLoop", Integer.valueOf( loop ), "getUserId",
                Integer.valueOf( userId ) );
    }

    /** @return {@code loop/user id/selected tags} of every command handed on */
    private static List< String > read( final List< int[] > userIdsByPlayer, final IEvent... events ) {
        final List< String > lines = new ArrayList<>();
        ReplayCommandStream.read( events, Collections.< int[] > emptyList(), ReplayCommandStream.ofPlayers( userIdsByPlayer, new ReplayCommandStream.Listener() {
            @Override
            public void onCommand( final ReplayCommandStream.Command command ) {
                lines.add( command.getLoop() + "/" + command.getUserId() + "/" + Arrays.toString( command.getSelection() ) );
            }
        } ) );
        return lines;
    }

    @Test
    public void everyPartnersCommandIsThePlayersWithThePartnersOwnSelection() {
        final List< int[] > players = Arrays.asList( new int[] { 0 }, new int[] { 1, 2 } );
        assertEquals( Arrays.asList( "20/1/[100]", "21/1/[200]", "22/0/[300]", "23/1/[100]" ),
                read( players, selects( 10, 1, Integer.valueOf( 100 ) ), selects( 11, 2, Integer.valueOf( 200 ) ), selects( 12, 0, Integer.valueOf( 300 ) ),
                        commands( 20, 1 ), commands( 21, 2 ), commands( 22, 0 ), commands( 23, 1 ) ) );
    }

    @Test
    public void usersOfNoPlayerKeepTheirId() {
        assertEquals( Arrays.asList( "5/7/[]" ), read( Arrays.asList( new int[] { 1, 2 } ), commands( 5, 7 ) ) );
    }

    @Test
    public void withoutTeamsTheListenerIsTheSame() {
        final ReplayCommandStream.Listener listener = new ReplayCommandStream.Listener() {
            @Override
            public void onCommand( final ReplayCommandStream.Command command ) {
            }
        };
        assertSame( listener, ReplayCommandStream.ofPlayers( Arrays.asList( new int[] { 0 }, new int[] { 1 } ), listener ) );
    }
}
