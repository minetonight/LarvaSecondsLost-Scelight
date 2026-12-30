package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * Epic 27, S11: the player's MMR, its league on its server and its value on the Europe scale. The expected Europe-scale values are
 * those of {@code benchmark-data/tools/mmr_curve.py europe_scale} on the same limits file, so the module and the curves agree.
 */
public class LarvaPlayerMmrTest {

    private static final double EPS = 0.01d;

    private static final LarvaLeagueLimits LIMITS = LarvaLeagueLimits.get();

    @Test
    public void theLimitsArePackaged() {
        assertEquals( "69", LIMITS.getSeason() );
        assertTrue( LIMITS.knows( "AMERICAS" ) && LIMITS.knows( "EUROPE" ) && LIMITS.knows( "KOREA" ) );
    }

    @Test
    public void theEuropeScaleMatchesTheCurveTool() {
        assertEquals( 3147.368d, LIMITS.europeScale( 3000, "AMERICAS" ), EPS );
        assertEquals( 1616.975d, LIMITS.europeScale( 1500, "AMERICAS" ), EPS );
        assertEquals( 5277.122d, LIMITS.europeScale( 5200, "AMERICAS" ), EPS ); // above master 1: shifted by the end offset
        assertEquals( 1009d, LIMITS.europeScale( 900, "AMERICAS" ), EPS ); // below bronze 3: shifted by the start offset
        assertEquals( 3195.029d, LIMITS.europeScale( 3500, "KOREA" ), EPS );
        assertEquals( 6102.677d, LIMITS.europeScale( 6000, "KOREA" ), EPS );
        assertEquals( 3450d, LIMITS.europeScale( 3450, "EUROPE" ), EPS );
        assertEquals( 3661.456d, LIMITS.europeScale( 4043, "KOREA" ), EPS ); // GM's lowest MMR does not fold the scale
        assertEquals( 3883.834d, LIMITS.europeScale( 4300, "KOREA" ), EPS );
        assertEquals( 4646.05d, LIMITS.europeScale( 4600, "AMERICAS" ), EPS );
        assertEquals( 6590d, LIMITS.europeScale( 6400, "AMERICAS" ), EPS ); // above the ladder's top
        assertTrue( Double.isNaN( LIMITS.europeScale( 3450, "CHINA" ) ) );
    }

    @Test
    public void theLeagueIsReadOnThePlayersServer() {
        assertEquals( "Platinum 2", LIMITS.leagueOf( 3000, "EUROPE" ).toString() );
        assertEquals( "Platinum 1", LIMITS.leagueOf( 3000, "AMERICAS" ).toString() );
        assertEquals( "Diamond 3", LIMITS.leagueOf( 3280, "EUROPE" ).toString() ); // the lowest MMR of a tier is in it
        assertEquals( "Platinum 1", LIMITS.leagueOf( 3279, "EUROPE" ).toString() );
        assertEquals( "GM", LIMITS.leagueOf( 5005, "EUROPE" ).toString() );
        assertEquals( "Master 1", LIMITS.leagueOf( 5004, "EUROPE" ).toString() );
        assertEquals( "Bronze 3", LIMITS.leagueOf( 400, "EUROPE" ).toString() );
        assertEquals( "Diamond 1", LIMITS.leagueOf( 4500, "KOREA" ).toString() ); // not GM: GM starts above master 1
        assertNull( LIMITS.leagueOf( 3000, null ) );
    }

    @Test
    public void aPlayerWithoutARatingHasNoMmr() {
        assertNull( LarvaPlayerMmr.of( null, Integer.valueOf( 2 ), LIMITS ) );
        assertNull( LarvaPlayerMmr.of( Integer.valueOf( 0 ), Integer.valueOf( 2 ), LIMITS ) );
        assertNull( LarvaPlayerMmr.of( Integer.valueOf( 3000 ), Integer.valueOf( 5 ), LIMITS ) ); // China: no limits
        assertNull( LarvaPlayerMmr.of( Integer.valueOf( 3000 ), null, LIMITS ) );
        assertNull( LarvaPlayerMmr.ratingOf( "3000" ) );
        assertEquals( Integer.valueOf( 3000 ), LarvaPlayerMmr.ratingOf( Long.valueOf( 3000 ) ) );
    }

    @Test
    public void theOverviewShowsTheMmrAndTheLeague() {
        final LarvaPlayerMmr mmr = LarvaPlayerMmr.of( Integer.valueOf( 3450 ), Integer.valueOf( 1 ), LIMITS );
        assertEquals( "AMERICAS", mmr.getServer() );
        assertEquals( ", 3,450 MMR (Diamond 3)", LarvaPlayerMmr.overviewSuffix( mmr ) );
        assertEquals( LIMITS.europeScale( 3450, "AMERICAS" ), mmr.getEuropeMmr(), EPS );
        assertEquals( "", LarvaPlayerMmr.overviewSuffix( null ) );
    }

    @Test
    public void tiersAreNamedWithTheirNumberExceptGmAndPro() {
        assertEquals( "Diamond 1", LarvaLeagueTier.of( LarvaLeague.DIAMOND, 1 ).toString() );
        assertEquals( "pro", LarvaLeagueTier.of( LarvaLeague.PRO, 0 ).toString() );
        assertEquals( 3280d, LIMITS.europeStart( LarvaLeague.DIAMOND ), EPS );
        assertEquals( 5005d, LIMITS.europeStart( LarvaLeague.GRANDMASTER ), EPS );
        assertTrue( Double.isNaN( LIMITS.europeMiddle( LarvaLeagueTier.of( LarvaLeague.GRANDMASTER, 0 ) ) ) );
        assertEquals( 3446.5d, LIMITS.europeMiddle( LarvaLeagueTier.of( LarvaLeague.DIAMOND, 3 ) ), EPS );
    }
}
