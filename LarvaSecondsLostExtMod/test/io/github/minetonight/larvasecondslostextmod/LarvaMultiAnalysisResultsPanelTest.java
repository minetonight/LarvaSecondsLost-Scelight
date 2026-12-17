package io.github.minetonight.larvasecondslostextmod;

import static io.github.minetonight.larvasecondslostextmod.LarvaTestFixtures.game;
import static io.github.minetonight.larvasecondslostextmod.LarvaTestFixtures.player;
import static io.github.minetonight.larvasecondslostextmod.LarvaTestFixtures.stats;
import static io.github.minetonight.larvasecondslostextmod.LarvaTestFixtures.summaryOf;
import static io.github.minetonight.larvasecondslostextmod.LarvaTestFixtures.tracked;
import static io.github.minetonight.larvasecondslostextmod.LarvaTestFixtures.withStats;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import io.github.minetonight.larvasecondslostextmod.production.ProductionTestSums;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

import org.junit.Test;

/** Layout rules of the results panel (E17-S15, OQ-1, AC-14.1), laid out headless at a fixed size. */
public class LarvaMultiAnalysisResultsPanelTest {

    private static final int WIDE = 2000;

    private static LarvaAggregationPlayerRecord record( final String name ) {
        return withStats( player( name, LarvaMatchupBucket.ZVT ), stats( LarvaGamePhase.EARLY, 7, 6, 66, 12391, 8267, 4528 ) ).build();
    }

    private static LarvaMultiAnalysisViewModel model( final List< LarvaTrackedPlayer > tracked, final List< LarvaSkippedReplay > skipped ) {
        final LarvaAggregationResult result = new LarvaAggregator().aggregate(
                Arrays.asList( game( 1, record( "A" ), record( "B" ) ), game( 2, record( "A" ) ) ), tracked, summaryOf( 2 ), skipped );
        return LarvaMultiAnalysisViewModelBuilder.build( result, Locale.US, TimeZone.getTimeZone( "UTC" ) );
    }

    private static LarvaMultiAnalysisResultsPanel layout( final LarvaMultiAnalysisViewModel model, final int width ) {
        final LarvaMultiAnalysisResultsPanel panel = new LarvaMultiAnalysisResultsPanel( model );
        panel.setSize( width, panel.getPreferredSize().height );
        layoutTree( panel );
        return panel;
    }

    /** A component without a peer is never validated by {@code validate()}, so lay the tree out by hand, top down. */
    private static void layoutTree( final java.awt.Container container ) {
        container.doLayout();
        for ( final java.awt.Component child : container.getComponents() )
            if ( child instanceof java.awt.Container )
                layoutTree( (java.awt.Container) child );
    }

    /** AC 2/5: columns have equal width, player 1 left, tables stacked in the same order and not clipped when there is room. */
    @Test
    public void twoPlayersGetTwoEqualColumnsWithAlignedTables() {
        final LarvaMultiAnalysisResultsPanel panel = layout( model( Arrays.asList( tracked( "A", 2 ), tracked( "B", 1 ) ),
                Arrays.< LarvaSkippedReplay >asList() ), WIDE );
        final Rectangle left = panel.getColumnBounds( 0 );
        final Rectangle right = panel.getColumnBounds( 1 );
        assertEquals( left.width, right.width );
        assertTrue( right.x > left.x );
        assertEquals( 6, panel.getTables( 0 ).size() );
        assertEquals( 6, panel.getTables( 1 ).size() );
        for ( int i = 0; i < 6; i++ ) {
            assertEquals( "row alignment of table " + i, panel.boundsInPanel( panel.getTables( 0 ).get( i ) ).y,
                    panel.boundsInPanel( panel.getTables( 1 ).get( i ) ).y );
            assertFalse( LarvaMultiAnalysisResultsPanel.isClipped( panel.getTables( 0 ).get( i ) ) );
            assertFalse( LarvaMultiAnalysisResultsPanel.isClipped( panel.getTables( 1 ).get( i ) ) );
        }
    }

    /** AC 4 (OQ-1): one player fills the left column, the right one is an empty placeholder of equal width. */
    @Test
    public void onePlayerLeavesTheRightColumnEmptyButEquallyWide() {
        final LarvaMultiAnalysisResultsPanel panel = layout( model( Arrays.asList( tracked( "A", 2 ) ), Arrays.< LarvaSkippedReplay >asList() ), WIDE );
        assertEquals( 6, panel.getTables( 0 ).size() );
        assertEquals( 0, panel.getTables( 1 ).size() );
        assertEquals( panel.getColumnBounds( 0 ).width, panel.getColumnBounds( 1 ).width );
    }

    /** AC 6 (AC-15.3): the empty state has the summary and the message, no grid and no table. */
    @Test
    public void emptyStateHasNoTables() {
        final LarvaMultiAnalysisViewModel empty = LarvaMultiAnalysisViewModelBuilder.build( new LarvaAggregator().aggregate(
                Arrays.< LarvaAggregationGameRecord >asList(), Arrays.< LarvaTrackedPlayer >asList(), summaryOf( 0 ) ), Locale.US, TimeZone.getDefault() );
        final LarvaMultiAnalysisResultsPanel panel = layout( empty, WIDE );
        assertEquals( 0, panel.getColumnCount() );
        assertEquals( "No eligible Zerg games in the selection", panel.getEmptyText() );
        assertEquals( "", panel.getHeaderText() );
        assertTrue( panel.getSummaryText().startsWith( "selected 0" ) );
    }

    /** AC 7: the toggle shows the count, starts collapsed and expands to the entries. */
    @Test
    public void skippedSectionExpandsToTheEntries() {
        final List< LarvaSkippedReplay > skipped = Arrays.asList( new LarvaSkippedReplay( "x.SC2Replay", LarvaSkippedReplay.REASON_FAILED_TO_PARSE ),
                new LarvaSkippedReplay( "y.SC2Replay", LarvaSkippedReplay.REASON_FAILED_TO_PARSE ) );
        final LarvaMultiAnalysisResultsPanel panel = layout( model( Arrays.asList( tracked( "A", 2 ) ), skipped ), WIDE );
        assertTrue( panel.getSkippedToggleText().contains( "Skipped replays (2)" ) );
        assertFalse( panel.isSkippedExpanded() );
        panel.toggleSkipped();
        assertTrue( panel.isSkippedExpanded() );
        assertTrue( panel.getSkippedListText().contains( "x.SC2Replay — replay could not be parsed" ) );
        panel.toggleSkipped();
        assertFalse( panel.isSkippedExpanded() );
    }

    /**
     * CR-1.2: no compact look and no squeezing. Two single-look tables are wider than Scelight's page area at 1280 px (about
     * 983 px), so the panel reports its full preferred width (the page scroll pane then scrolls horizontally) and, laid out at
     * that width, no table is clipped and every table keeps its own preferred width.
     */
    @Test
    public void twoColumnsKeepTheirFullWidthAndTheNarrowPageScrolls() {
        final int scelightPageWidthAt1280 = 983;
        final String[] headers = new String[] { "Early game [<37]", "Mid game [<67]", "Late game [<90]", "End game [90+]" };
        final String[][] cells = new String[ LarvaMultiAnalysisViewModelBuilder.PHASE_ROW_LABELS.length ][ 4 ];
        for ( final String[] row : cells )
            Arrays.fill( row, "top 100% gold" );
        Arrays.fill( cells[ 0 ], "12:38 (1234/1234)" );
        final LarvaTableViewModel table = new LarvaTableViewModel( "All games \u2014 1234 games", "Metric", headers,
                LarvaMultiAnalysisViewModelBuilder.PHASE_ROW_LABELS, cells );
        final java.util.List< LarvaTableViewModel > tables = Arrays.asList( table, table );
        final LarvaMultiAnalysisViewModel.PlayerSection section = new LarvaMultiAnalysisViewModel.PlayerSection( "Player", tables );
        final LarvaMultiAnalysisViewModel big = new LarvaMultiAnalysisViewModel( "h", "s", "help", null, Arrays.asList( section, section ),
                Arrays.< String >asList() );
        final LarvaMultiAnalysisResultsPanel panel = new LarvaMultiAnalysisResultsPanel( big );
        final int tableWidth = panel.getTables( 0 ).get( 0 ).getPreferredSize().width;
        assertTrue( "preferred width " + panel.getPreferredSize().width, panel.getPreferredSize().width >= 2 * tableWidth );
        assertTrue( panel.getPreferredSize().width > scelightPageWidthAt1280 );
        final LarvaMultiAnalysisResultsPanel laidOut = layout( big, panel.getPreferredSize().width );
        for ( int column = 0; column < 2; column++ )
            for ( final LarvaTableComp comp : laidOut.getTables( column ) ) {
                assertFalse( LarvaMultiAnalysisResultsPanel.isClipped( comp ) );
                assertEquals( tableWidth, comp.getWidth() );
            }
    }

    /**
     * Epic 23 (3.9): a Terran's column skips the empty cells, and its TvZ table sits on the row of the Zerg's ZvT table; Epic 24: its TvP
     * and TvT tables sit on rows below the Zerg's ZvZ.
     */
    @Test
    public void aTerranTableSitsOnTheRowOfTheSameGames() {
        final List< LarvaAggregationGameRecord > games = new ArrayList<>();
        for ( int i = 0; i < 3; i++ )
            games.add( LarvaTestFixtures.versusZerg( i, record( "Z" ), LarvaTestFixtures.terranProtoss( "T", LarvaRace.TERRAN )
                    .production( ProductionTestSums.game( 20000, ProductionTestSums.window( 1, 2, 1, 2, 0, 0, 1.0d, 1.0d ) ) ).build() ) );
        final LarvaMultiAnalysisOptions options = new LarvaMultiAnalysisOptions( EnumSet.of( LarvaRace.ZERG, LarvaRace.TERRAN ),
                LarvaGameKindFilter.LADDER );
        final LarvaFilterSummary.Builder summary = new LarvaFilterSummary.Builder( options );
        for ( int i = 0; i < games.size(); i++ )
            summary.add( LarvaEligibility.ELIGIBLE );
        final LarvaAggregationResult result = new LarvaAggregator().aggregate( games, Arrays.asList(
                new LarvaTrackedPlayer( "Z", "Z", 3, new Date( 0L ), LarvaRace.ZERG ), new LarvaTrackedPlayer( "T", "T", 3, new Date( 0L ), LarvaRace.TERRAN ) ),
                summary.build() );
        final LarvaMultiAnalysisResultsPanel panel = layout( LarvaMultiAnalysisViewModelBuilder.build( result, Locale.US, TimeZone.getTimeZone( "UTC" ) ),
                WIDE );
        assertEquals( 6, panel.getTables( 0 ).size() );
        // milestones, supply, All, TvZ, TvP, TvT (Epic 24); the ZvP and ZvZ cells are empty, and so are the Zerg's cells beside TvP and TvT
        assertEquals( 6, panel.getTables( 1 ).size() );
        assertEquals( panel.boundsInPanel( panel.getTables( 0 ).get( 2 ) ).y, panel.boundsInPanel( panel.getTables( 1 ).get( 2 ) ).y );
        assertEquals( panel.boundsInPanel( panel.getTables( 0 ).get( 4 ) ).y, panel.boundsInPanel( panel.getTables( 1 ).get( 3 ) ).y );
        final java.awt.Rectangle zvz = panel.boundsInPanel( panel.getTables( 0 ).get( 5 ) );
        assertTrue( panel.boundsInPanel( panel.getTables( 1 ).get( 4 ) ).y >= zvz.y + zvz.height );
    }
}
