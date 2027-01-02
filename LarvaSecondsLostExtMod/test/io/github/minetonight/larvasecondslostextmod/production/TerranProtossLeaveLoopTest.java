package io.github.minetonight.larvasecondslostextmod.production;

import static org.junit.Assert.assertEquals;

import hu.scelightapi.sc2.rep.model.IEvent;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

/**
 * A T/P player's analysis ends at the player's leave or at the game's last sample with supply, whichever comes first (F-22): the winner
 * may stay on the victory screen long after.
 */
public class TerranProtossLeaveLoopTest {

    /** @return a game event with only a name, a loop and a user id */
    private static IEvent event( final String name, final int loop, final int userId ) {
        return (IEvent) Proxy.newProxyInstance( IEvent.class.getClassLoader(), new Class< ? >[] { IEvent.class }, new InvocationHandler() {
            @Override
            public Object invoke( final Object proxy, final Method method, final Object[] args ) {
                switch ( method.getName() ) {
                    case "getName" :
                        return name;
                    case "getLoop" :
                        return Integer.valueOf( loop );
                    case "getUserId" :
                        return Integer.valueOf( userId );
                    default :
                        return null;
                }
            }
        } );
    }

    @Test
    public void thePlayersOwnLeaveEndsTheAnalysis() {
        final IEvent[] events = { event( "Cmd", 100, 1 ), event( "GameUserLeave", 20000, 1 ), event( "GameUserLeave", 25000, 0 ) };
        assertEquals( 20000, TerranProtossReplayAnalyzer.leaveLoopOf( events, 1, 25000 ) );
        assertEquals( 25000, TerranProtossReplayAnalyzer.leaveLoopOf( events, 0, 25000 ) );
    }

    /** E37-S03, D-07. */
    @Test
    public void anArchonTeamPlaysUntilItsLastPartnerLeaves() {
        final IEvent[] events = { event( "GameUserLeave", 9000, 1 ), event( "GameUserLeave", 20000, 2 ), event( "GameUserLeave", 25000, 0 ) };
        assertEquals( 20000, TerranProtossReplayAnalyzer.leaveLoopOf( events, new int[] { 1, 2 }, 25000 ) );
        assertEquals( 9000, TerranProtossReplayAnalyzer.leaveLoopOf( events, new int[] { 1 }, 25000 ) );
        assertEquals( "a partner who never left", 25000, TerranProtossReplayAnalyzer.leaveLoopOf( events, new int[] { 1, 3 }, 25000 ) );
    }

    @Test
    public void olderBuildsNameItUserLeave() {
        assertEquals( 900, TerranProtossReplayAnalyzer.leaveLoopOf( new IEvent[] { event( "UserLeave", 900, 2 ) }, 2, 5000 ) );
    }

    @Test
    public void withoutALeaveTheReplayEnds() {
        assertEquals( 5000, TerranProtossReplayAnalyzer.leaveLoopOf( new IEvent[] { event( "Cmd", 100, 1 ) }, 1, 5000 ) );
        assertEquals( 5000, TerranProtossReplayAnalyzer.leaveLoopOf( null, 1, 5000 ) );
        assertEquals( 5000, TerranProtossReplayAnalyzer.leaveLoopOf( new IEvent[] { event( "GameUserLeave", 5100, 1 ) }, 1, 5000 ) );
    }

    @Test
    public void theVictoryScreenAfterTheLastSampleIsLeftOut() {
        // the game's last sample at 18708, when the opponent left; the winner leaves at 18920
        final List< int[] > samples = Arrays.asList( new int[] { 18560, 200, 211 }, new int[] { 18708, 194, 211 } );
        assertEquals( 18708, TerranProtossReplayAnalyzer.endLoopOf( 18920, samples ) );
    }

    @Test
    public void aPlayerWipedOutEndsAtTheLastSampleWithSupply() {
        final List< int[] > samples = Arrays.asList( new int[] { 29760, 3, 8 }, new int[] { 29920, 3, 0 }, new int[] { 30074, 0, 0 } );
        assertEquals( 29920, TerranProtossReplayAnalyzer.endLoopOf( 30109, samples ) );
    }

    @Test
    public void theLeaveEndsTheGameWhenItComesFirst() {
        final List< int[] > samples = Arrays.asList( new int[] { 4320, 40, 54 }, new int[] { 4323, 40, 54 } );
        assertEquals( 4321, TerranProtossReplayAnalyzer.endLoopOf( 4321, samples ) );
        assertEquals( 4323, TerranProtossReplayAnalyzer.endLoopOf( 4323, samples ) );
    }

    @Test
    public void withoutSamplesWithSupplyTheLeaveEndsTheGame() {
        assertEquals( 5000, TerranProtossReplayAnalyzer.endLoopOf( 5000, null ) );
        assertEquals( 5000, TerranProtossReplayAnalyzer.endLoopOf( 5000, Collections.< int[] > emptyList() ) );
        assertEquals( 5000, TerranProtossReplayAnalyzer.endLoopOf( 5000, Arrays.asList( new int[] { 4800, 0, 0 } ) ) );
    }
}
