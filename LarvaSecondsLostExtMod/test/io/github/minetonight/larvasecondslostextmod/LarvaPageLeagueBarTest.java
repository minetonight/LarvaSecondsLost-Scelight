package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/** Epic 27, S15: the replay page's league combos. */
public class LarvaPageLeagueBarTest {

    private final List< LarvaLeagueTier > chosen = new ArrayList<>();

    private LarvaPageLeagueBar bar;

    @Before
    public void setUp() {
        LarvaHubLeague.load( null );
        bar = new LarvaPageLeagueBar( null, new LarvaPageLeagueBar.Listener() {
            @Override
            public void pageLeagueChosen( final LarvaLeagueTier tier ) {
                chosen.add( tier );
            }
        } );
    }

    @After
    public void tearDown() {
        LarvaHubLeague.load( null );
    }

    @Test
    public void aLadderGameShowsNoCombos() {
        bar.showFor( LarvaPageLeagueFixture.ladderGame() );
        assertFalse( bar.isVisible() );
        bar.showFor( null );
        assertFalse( bar.isVisible() );
    }

    @Test
    public void aCustomGameShowsTheHubsLeague() {
        LarvaHubLeague.set( LarvaLeagueTier.of( LarvaLeague.GOLD, 2 ) );
        bar.showFor( LarvaPageLeagueFixture.customGame() );
        assertTrue( bar.isVisible() );
        assertEquals( LarvaLeagueTier.of( LarvaLeague.GOLD, 2 ), bar.getPicker().getChoice() );
        assertTrue( "prefilling tells no one", chosen.isEmpty() );
    }

    @Test
    public void theCombosAreEmptyWithoutAHubLeague() {
        bar.showFor( LarvaPageLeagueFixture.customGame() );
        assertTrue( bar.isVisible() );
        assertNull( bar.getPicker().getChoice() );
    }

    @Test
    public void thePagesOwnChoiceWinsOverTheHub() {
        LarvaHubLeague.set( LarvaLeagueTier.of( LarvaLeague.GOLD, 2 ) );
        final LarvaAnalysisReport report = LarvaPageLeagueFixture.customGame();
        report.getPageLeague().choose( LarvaLeagueTier.of( LarvaLeague.DIAMOND, 1 ) );
        bar.showFor( report );
        assertEquals( LarvaLeagueTier.of( LarvaLeague.DIAMOND, 1 ), bar.getPicker().getChoice() );
    }

    @Test
    public void aCompleteChoiceReachesTheListenerAndAnIncompleteOneDoesNot() {
        bar.showFor( LarvaPageLeagueFixture.customGame() );
        bar.getPicker().getLeagueBox().setSelectedItem( LarvaLeague.DIAMOND ); // no tier yet
        assertTrue( chosen.isEmpty() );
        bar.getPicker().getTierBox().setSelectedItem( Integer.valueOf( 1 ) );
        assertEquals( 1, chosen.size() );
        assertEquals( LarvaLeagueTier.of( LarvaLeague.DIAMOND, 1 ), chosen.get( 0 ) );
        assertNull( "the hub stays", LarvaHubLeague.get() );
    }
}
