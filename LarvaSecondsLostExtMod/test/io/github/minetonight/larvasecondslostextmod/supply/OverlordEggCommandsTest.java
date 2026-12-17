package io.github.minetonight.larvasecondslostextmod.supply;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

public class OverlordEggCommandsTest {

    private static OverlordEggCommands commands( final OverlordEggCommands.LarvaCommand... list ) {
        return OverlordEggCommands.of( Collections.singletonMap( Integer.valueOf( 1 ), (List< OverlordEggCommands.LarvaCommand >) Arrays.asList( list ) ),
                10000 );
    }

    private static OverlordEggCommands.LarvaCommand command( final int loop, final String unit, final int... selection ) {
        return new OverlordEggCommands.LarvaCommand( loop, unit, selection );
    }

    @Test
    public void oneCommandStartsSeveralEggsOverAFewLoops() {
        final OverlordEggCommands eggs = commands( command( 9828, "Overlord", 11, 12, 13 ) );
        assertTrue( eggs.isOverlordEgg( 1, 11, 9828 ) );
        assertTrue( eggs.isOverlordEgg( 1, 12, 9831 ) );
    }

    @Test
    public void theLatestMatchingCommandDecides() {
        final OverlordEggCommands eggs = commands( command( 5810, "Drone", 21, 22 ), command( 5814, "Overlord", 21, 22 ) );
        assertTrue( eggs.isOverlordEgg( 1, 21, 5815 ) );
        final OverlordEggCommands drones = commands( command( 5810, "Overlord", 21, 22 ), command( 5814, "Drone", 21, 22 ) );
        assertFalse( drones.isOverlordEgg( 1, 21, 5815 ) );
    }

    @Test
    public void aLarvaOutsideTheSelectionDoesNotMatch() {
        assertFalse( commands( command( 100, "Overlord", 11 ) ).isOverlordEgg( 1, 99, 100 ) );
    }

    @Test
    public void aCommandTooLongBeforeTheEggDoesNotMatch() {
        final OverlordEggCommands eggs = commands( command( 100, "Overlord", 11 ) );
        assertTrue( eggs.isOverlordEgg( 1, 11, 100 + OverlordEggCommands.MATCH_LOOPS ) );
        assertFalse( eggs.isOverlordEgg( 1, 11, 101 + OverlordEggCommands.MATCH_LOOPS ) );
    }

    @Test
    public void anotherPlayerOrNoCommandsKnowNothing() {
        assertFalse( commands( command( 100, "Overlord", 11 ) ).isOverlordEgg( 2, 11, 100 ) );
        assertFalse( OverlordEggCommands.none().isOverlordEgg( 1, 11, 100 ) );
    }
}
