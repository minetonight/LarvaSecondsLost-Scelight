package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class LarvaReplayPageControllerTest {

    private static final Path FILE = Paths.get( "/replays/x.SC2Replay" ).toAbsolutePath();
    private static final LarvaReplayPageSummary SUMMARY = new LarvaReplayPageSummary( null, "mode", null, 0L, 0L, null );

    /** Records submissions; the test delivers results by hand. */
    private static final class FakeQueue implements LarvaReplayAnalysisQueue {
        final List< String > sources = new ArrayList< String >();
        final List< Long > ids = new ArrayList< Long >();

        @Override
        public void submit( final LarvaReplayPageController controller, final String sourceDescription, final long requestId ) {
            sources.add( sourceDescription );
            ids.add( Long.valueOf( requestId ) );
        }

        long lastId() {
            return ids.get( ids.size() - 1 ).longValue();
        }
    }

    private static final class FakeView implements LarvaReplayPageView {
        final List< String > calls = new ArrayList< String >();

        @Override
        public void showBusy( final Path replayFile, final String sourceDescription ) {
            calls.add( "busy:" + sourceDescription );
        }

        @Override
        public void showSummary( final LarvaReplayPageSummary summary ) {
            calls.add( "summary" );
        }

        @Override
        public void showRerated( final LarvaReplayPageSummary summary ) {
            calls.add( "rerated" );
        }

        @Override
        public void showError( final Path replayFile, final String sourceDescription, final String errorMessage ) {
            calls.add( "error:" + errorMessage );
        }
    }

    private FakeQueue queue;
    private LarvaReplayPageController controller;

    @Before
    public void setUp() {
        queue = new FakeQueue();
        controller = new LarvaReplayPageController( FILE, queue, new StdErrLogger( false, false ) );
        LarvaHubLeague.load( null );
    }

    @After
    public void tearDown() {
        controller.dispose();
        LarvaHubLeague.load( null );
    }

    private static final LarvaLeagueTier GOLD_2 = LarvaLeagueTier.of( LarvaLeague.GOLD, 2 );
    private static final LarvaLeagueTier DIAMOND_1 = LarvaLeagueTier.of( LarvaLeague.DIAMOND, 1 );

    /** Analyzes the report's game on a page with a view attached; @return the view */
    private FakeView showGame( final LarvaAnalysisReport report ) {
        final FakeView view = new FakeView();
        controller.attach( view );
        controller.requestAnalysis( "x" );
        controller.onAnalysisSucceeded( queue.lastId(), LarvaPageLeagueFixture.summaryOf( report ) );
        drainEdt();
        view.calls.clear();
        return view;
    }

    /**
     * Runs what the EDT has queued: a hub league set off the EDT posts the page's re-rating there, and without this it may
     * arrive after the test cleared the view's calls.
     */
    private static void drainEdt() {
        try {
            javax.swing.SwingUtilities.invokeAndWait( new Runnable() {
                @Override
                public void run() {
                    // nothing: only waits for the events queued before it
                }
            } );
        } catch ( final Exception e ) {
            throw new AssertionError( "the EDT did not drain: " + e );
        }
    }

    private String tooltips() {
        return LarvaPageLeagueFixture.phaseTooltips( controller.getSummary() );
    }

    @Test
    public void aCustomGameRatesAtTheHubsLeagueThenAtThePagesChoice() {
        LarvaHubLeague.set( GOLD_2 );
        final FakeView view = showGame( LarvaPageLeagueFixture.customGame() );
        final String atGold = tooltips();
        assertTrue( atGold, atGold.contains( "Gold 2 (" + LarvaHubLeague.SOURCE + ")" ) );

        controller.choosePageLeague( DIAMOND_1 );
        final String atDiamond = tooltips();
        assertTrue( atDiamond, atDiamond.contains( "Diamond 1 (" + LarvaPageLeague.PAGE_SOURCE + ")" ) );
        assertFalse( atDiamond.contains( "Gold 2" ) );
        assertEquals( java.util.Arrays.asList( "rerated" ), view.calls );
        assertEquals( DIAMOND_1, controller.getPageLeague() );
        assertEquals( "the hub stays", GOLD_2, LarvaHubLeague.get() );
    }

    @Test
    public void aHubChangeReratesAPageThatFollowsTheHub() {
        LarvaHubLeague.set( GOLD_2 );
        final FakeView view = showGame( LarvaPageLeagueFixture.customGame() );
        LarvaHubLeague.set( DIAMOND_1 ); // off the EDT in the test: the listener posts to it
        controller.followHub();
        assertTrue( view.calls.contains( "rerated" ) );
        assertTrue( tooltips().contains( "Diamond 1 (" + LarvaHubLeague.SOURCE + ")" ) );
    }

    @Test
    public void aHubChangeLeavesAPageWithItsOwnChoice() {
        LarvaHubLeague.set( GOLD_2 );
        final FakeView view = showGame( LarvaPageLeagueFixture.customGame() );
        controller.choosePageLeague( DIAMOND_1 );
        view.calls.clear();
        LarvaHubLeague.set( LarvaLeagueTier.of( LarvaLeague.MASTER, 3 ) );
        controller.followHub();
        assertTrue( view.calls.isEmpty() );
        assertTrue( tooltips().contains( "Diamond 1" ) );
    }

    @Test
    public void aLadderGameIsNotReratedByTheHub() {
        final FakeView view = showGame( LarvaPageLeagueFixture.ladderGame() );
        LarvaHubLeague.set( GOLD_2 );
        controller.followHub();
        assertTrue( view.calls.isEmpty() );
        assertFalse( tooltips().contains( "Gold 2" ) );
    }

    @Test
    public void thePagesLeagueSurvivesRefresh() {
        LarvaHubLeague.set( GOLD_2 );
        showGame( LarvaPageLeagueFixture.customGame() );
        controller.choosePageLeague( DIAMOND_1 );
        controller.requestAnalysis( LarvaModuleHubActions.SOURCE_REFRESH );
        controller.onAnalysisSucceeded( queue.lastId(), LarvaPageLeagueFixture.summaryOf( LarvaPageLeagueFixture.customGame() ) );
        assertTrue( tooltips().contains( "Diamond 1 (" + LarvaPageLeague.PAGE_SOURCE + ")" ) );
    }

    @Test
    public void choosingWithoutAFinishedAnalysisIsIgnored() {
        controller.requestAnalysis( "x" );
        controller.choosePageLeague( DIAMOND_1 );
        assertNull( controller.getPageLeague() );
    }

    @Test
    public void startsBusyAndBoundToItsReplay() {
        assertEquals( LarvaReplayPageController.State.BUSY, controller.getState() );
        assertEquals( FILE, controller.getReplayFile() );
    }

    @Test
    public void requestSubmitsOnceWithTheSourceDescription() {
        controller.requestAnalysis( "Manual replay selection" );
        assertEquals( 1, queue.sources.size() );
        assertEquals( "Manual replay selection", queue.sources.get( 0 ) );
    }

    @Test
    public void busyToReady() {
        controller.requestAnalysis( "s" );
        controller.onAnalysisSucceeded( queue.lastId(), SUMMARY );
        assertEquals( LarvaReplayPageController.State.READY, controller.getState() );
        assertSame( SUMMARY, controller.getSummary() );
    }

    @Test
    public void busyToError() {
        controller.requestAnalysis( "s" );
        controller.onAnalysisFailed( queue.lastId(), "corrupt" );
        assertEquals( LarvaReplayPageController.State.ERROR, controller.getState() );
        assertEquals( "corrupt", controller.getErrorMessage() );
        assertNull( controller.getSummary() );
    }

    @Test
    public void resultAfterDisposeIsIgnored() {
        controller.requestAnalysis( "s" );
        final FakeView view = new FakeView();
        controller.attach( view );
        view.calls.clear();
        controller.dispose();
        controller.onAnalysisSucceeded( queue.lastId(), SUMMARY );
        controller.onAnalysisFailed( queue.lastId(), "late" );
        assertTrue( controller.isDisposed() );
        assertEquals( LarvaReplayPageController.State.BUSY, controller.getState() );
        assertTrue( "no component update after dispose", view.calls.isEmpty() );
        assertNull( controller.getView() );
    }

    @Test
    public void requestAfterDisposeSubmitsNothing() {
        controller.dispose();
        controller.requestAnalysis( "s" );
        assertTrue( queue.sources.isEmpty() );
    }

    @Test
    public void disposeTwiceIsHarmless() {
        controller.dispose();
        controller.dispose();
        assertTrue( controller.isDisposed() );
    }

    @Test
    public void refreshInPlaceShowsBusyAgainAndOnlyTheNewResultCounts() {
        final FakeView view = new FakeView();
        controller.attach( view );
        controller.requestAnalysis( "first" );
        final long firstId = queue.lastId();
        controller.onAnalysisSucceeded( firstId, SUMMARY );
        controller.requestAnalysis( "Larva replay page refresh" );
        assertEquals( LarvaReplayPageController.State.BUSY, controller.getState() );
        assertNull( controller.getSummary() );
        assertEquals( FILE, controller.getReplayFile() );
        assertEquals( "busy:Larva replay page refresh", view.calls.get( view.calls.size() - 1 ) );
        controller.onAnalysisSucceeded( queue.lastId(), SUMMARY );
        assertEquals( LarvaReplayPageController.State.READY, controller.getState() );
    }

    @Test
    public void supersededResultIsIgnored() {
        controller.requestAnalysis( "first" );
        final long firstId = queue.lastId();
        controller.requestAnalysis( "second" );
        controller.onAnalysisSucceeded( firstId, SUMMARY );
        assertEquals( LarvaReplayPageController.State.BUSY, controller.getState() );
        controller.onAnalysisFailed( queue.lastId(), "boom" );
        assertEquals( LarvaReplayPageController.State.ERROR, controller.getState() );
    }

    @Test
    public void componentCreatedAfterTheResultRendersTheFinishedState() {
        controller.requestAnalysis( "s" );
        controller.onAnalysisSucceeded( queue.lastId(), SUMMARY );
        final FakeView late = new FakeView();
        controller.attach( late );
        assertEquals( 1, late.calls.size() );
        assertEquals( "summary", late.calls.get( 0 ) );
    }

    @Test
    public void componentCreatedAfterAFailureRendersTheError() {
        controller.requestAnalysis( "s" );
        controller.onAnalysisFailed( queue.lastId(), "corrupt" );
        final FakeView late = new FakeView();
        controller.attach( late );
        assertEquals( "error:corrupt", late.calls.get( 0 ) );
    }

    @Test
    public void componentCreatedWhileBusyRendersBusyThenGetsTheResult() {
        controller.requestAnalysis( "src" );
        final FakeView view = new FakeView();
        controller.attach( view );
        assertEquals( "busy:src", view.calls.get( 0 ) );
        controller.onAnalysisSucceeded( queue.lastId(), SUMMARY );
        assertEquals( "summary", view.calls.get( 1 ) );
    }

    @Test
    public void attachAfterDisposeDoesNothing() {
        controller.dispose();
        final FakeView view = new FakeView();
        controller.attach( view );
        assertTrue( view.calls.isEmpty() );
        assertFalse( view == controller.getView() );
    }

}
