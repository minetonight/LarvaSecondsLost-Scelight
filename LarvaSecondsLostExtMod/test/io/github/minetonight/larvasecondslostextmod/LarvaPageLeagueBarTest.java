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
    public void aLadderGameShowsTheMmrsLeagueLocked() {
        LarvaHubLeague.set( LarvaLeagueTier.of( LarvaLeague.GOLD, 2 ) );
        final LarvaAnalysisReport report = LarvaPageLeagueFixture.ladderGame();
        bar.showFor( report );
        assertTrue( bar.isVisible() );
        assertTrue( bar.getPicker().isLocked() );
        assertFalse( bar.getPicker().getLeagueBox().isEnabled() );
        assertFalse( bar.getPicker().getTierBox().isEnabled() );
        assertEquals( report.getPlayerMmr( LarvaPageLeagueFixture.PLAYER ).getLeagueTier(), bar.getPicker().getChoice() );
        assertTrue( "showing tells no one", chosen.isEmpty() );
        assertTrue( LarvaPageLeagueBar.mmrHint( report ).contains( LarvaPageLeagueFixture.PLAYER + ": 3,450 MMR (" ) );
    }

    @Test
    public void aCustomGameAfterALadderGameUnlocksTheBoxes() {
        bar.showFor( LarvaPageLeagueFixture.ladderGame() );
        bar.showFor( LarvaPageLeagueFixture.customGame() );
        assertFalse( bar.getPicker().isLocked() );
        assertTrue( bar.getPicker().getLeagueBox().isEnabled() );
        assertEquals( LarvaPageLeagueBar.LABEL, labelText() );
    }

    @Test
    public void noReportHidesTheBar() {
        bar.showFor( LarvaPageLeagueFixture.ladderGame() );
        bar.showFor( null );
        assertFalse( bar.isVisible() );
    }

    private String labelText() {
        for ( final java.awt.Component child : bar.getComponents() )
            if ( child instanceof javax.swing.JLabel )
                return ( (javax.swing.JLabel) child ).getText();
        return null;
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
