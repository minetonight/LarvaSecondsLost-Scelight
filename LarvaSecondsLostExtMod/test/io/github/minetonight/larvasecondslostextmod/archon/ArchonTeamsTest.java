package io.github.minetonight.larvasecondslostextmod.archon;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import io.github.minetonight.larvasecondslostextmod.archon.ArchonTeams.Seat;
import io.github.minetonight.larvasecondslostextmod.archon.ArchonTeams.Setup;
import io.github.minetonight.larvasecondslostextmod.archon.ArchonTeams.Team;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

/** E37-S01: which people play which player, from the lobby and the tracker's setup events. */
public class ArchonTeamsTest {

    private static final List< Setup > NO_SETUPS = Collections.< Setup > emptyList();

    private static Seat leader( final int slot, final int user ) {
        return new Seat( slot, Integer.valueOf( user ), null );
    }

    private static Seat partner( final int slot, final int user, final int leader ) {
        return new Seat( slot, Integer.valueOf( user ), Integer.valueOf( leader ) );
    }

    private static Seat computer( final int slot ) {
        return new Seat( slot, null, null );
    }

    /** @return {@code 1:0 2:1,2}: every player id with the user ids of its people, {@code -} for a computer */
    private static String text( final List< Team > teams ) {
        final StringBuilder sb = new StringBuilder();
        for ( final Team team : teams ) {
            sb.append( sb.length() == 0 ? "" : " " ).append( team.playerId ).append( ':' );
            String separator = "";
            for ( final Seat seat : team.seats ) {
                sb.append( separator ).append( seat.userId == null ? "-" : seat.userId.toString() );
                separator = ",";
            }
        }
        return sb.toString();
    }

    @Test
    public void oneAgainstTwo() {
        final List< Seat > seats = Arrays.asList( leader( 0, 0 ), leader( 1, 1 ), partner( 2, 2, 1 ) );
        final List< Team > teams = ArchonTeams.of( seats, Arrays.asList( new Setup( 1, 0 ), new Setup( 2, 1 ), new Setup( 2, 2 ) ) );
        assertTrue( ArchonTeams.isArchon( seats ) );
        assertEquals( "1:0 2:1,2", text( teams ) );
        assertFalse( teams.get( 0 ).isArchon() );
        assertTrue( teams.get( 1 ).isArchon() );
        assertEquals( 1, teams.get( 1 ).getLeader().userId.intValue() );
    }

    @Test
    public void theLeaderMayComeAfterThePartnerInTheLobby() {
        final List< Team > teams = ArchonTeams.of( Arrays.asList( partner( 0, 3, 5 ), leader( 1, 5 ), leader( 2, 4 ) ),
                Arrays.asList( new Setup( 1, 1 ), new Setup( 1, 0 ), new Setup( 2, 2 ) ) );
        assertEquals( "names stand in lobby order", "1:3,5 2:4", text( teams ) );
        assertEquals( 5, teams.get( 0 ).getLeader().userId.intValue() );
    }

    @Test
    public void playerIdsComeFromTheGameNotFromTheLobbyOrder() {
        final List< Seat > seats = Arrays.asList( leader( 0, 0 ), partner( 1, 1, 0 ), leader( 2, 2 ), partner( 3, 3, 2 ) );
        final List< Setup > setups = Arrays.asList( new Setup( 1, 2 ), new Setup( 1, 3 ), new Setup( 2, 0 ), new Setup( 2, 1 ) );
        assertEquals( "1:2,3 2:0,1", text( ArchonTeams.of( seats, setups ) ) );
    }

    @Test
    public void fourPartnersAgainstThree() {
        final List< Seat > seats = Arrays.asList( leader( 0, 0 ), partner( 1, 1, 0 ), partner( 2, 2, 0 ), partner( 3, 3, 0 ), leader( 4, 4 ),
                partner( 5, 5, 4 ), partner( 6, 6, 4 ) );
        assertEquals( "1:0,1,2,3 2:4,5,6", text( ArchonTeams.of( seats, NO_SETUPS ) ) );
    }

    @Test
    public void aComputerPlayerHasNoPeople() {
        final List< Team > teams = ArchonTeams.of( Arrays.asList( leader( 0, 0 ), partner( 1, 1, 0 ), computer( 2 ) ),
                Arrays.asList( new Setup( 1, 2 ), new Setup( 2, 0 ), new Setup( 2, 1 ) ) );
        assertEquals( "1:- 2:0,1", text( teams ) );
        assertTrue( teams.get( 0 ).getPeople().isEmpty() );
        assertFalse( teams.get( 0 ).isArchon() );
    }

    @Test
    public void withoutTrackerEventsTheLeadersGroupTheLobby() {
        final List< Seat > seats = Arrays.asList( computer( 3 ), partner( 0, 2, 1 ), leader( 2, 1 ), computer( 4 ), leader( 1, 0 ) );
        assertEquals( "in lobby order, each computer a player of its own", "1:2,1 2:0 3:- 4:-", text( ArchonTeams.of( seats, NO_SETUPS ) ) );
    }

    @Test
    public void aSetupWithoutASeatIsLeftOut() {
        final List< Seat > seats = Arrays.asList( leader( 0, 0 ), leader( 1, 1 ) );
        assertEquals( "1:0", text( ArchonTeams.of( seats, Arrays.asList( new Setup( 1, 0 ), new Setup( 2, 9 ) ) ) ) );
    }

    @Test
    public void withoutALeaderNobodyPlaysArchon() {
        assertFalse( ArchonTeams.isArchon( Arrays.asList( leader( 0, 0 ), leader( 1, 1 ), computer( 2 ) ) ) );
        assertFalse( ArchonTeams.isArchon( Collections.< Seat > emptyList() ) );
    }
}
