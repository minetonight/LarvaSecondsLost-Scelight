package io.github.minetonight.larvasecondslostextmod;

import static io.github.minetonight.larvasecondslostextmod.LarvaTestFixtures.game;
import static io.github.minetonight.larvasecondslostextmod.LarvaTestFixtures.player;
import static io.github.minetonight.larvasecondslostextmod.LarvaTestFixtures.stats;
import static io.github.minetonight.larvasecondslostextmod.LarvaTestFixtures.summaryOf;
import static io.github.minetonight.larvasecondslostextmod.LarvaTestFixtures.terranProtoss;
import static io.github.minetonight.larvasecondslostextmod.LarvaTestFixtures.tracked;
import static io.github.minetonight.larvasecondslostextmod.LarvaTestFixtures.versusZerg;
import static io.github.minetonight.larvasecondslostextmod.LarvaTestFixtures.withEnd;
import static io.github.minetonight.larvasecondslostextmod.LarvaTestFixtures.withMilestone;
import static io.github.minetonight.larvasecondslostextmod.LarvaTestFixtures.withStats;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

import io.github.minetonight.larvasecondslostextmod.production.ProductionTestSums;

import org.junit.Test;

/** View-model builder of the multi page (E17-S15): header, tables, k/n strings, n/a rule, empty state, skipped list. */
public class LarvaMultiAnalysisViewModelBuilderTest {

    private static final Locale LOCALE = Locale.US;
    private static final TimeZone UTC = TimeZone.getTimeZone( "UTC" );
    private static final LarvaAggregator AGGREGATOR = new LarvaAggregator();

    private static LarvaAggregationPlayerRecord record( final String name, final LarvaMatchupBucket matchup ) {
        final LarvaAggregationPlayerRecord.Builder b = withStats( player( name, matchup ), stats( LarvaGamePhase.EARLY, 7, 6, 66, 12391, 8267, 4528 ) );
        withEnd( b, LarvaGamePhase.EARLY, 411666 );
        withMilestone( b, LarvaMilestone.SUPPLY_100, 15200 ); // 11:18 on the game clock
        return b.build();
    }

    private static LarvaMultiAnalysisViewModel build( final List< LarvaAggregationGameRecord > games, final LarvaTrackedPlayer... players ) {
        return LarvaMultiAnalysisViewModelBuilder.build( AGGREGATOR.aggregate( games, Arrays.asList( players ), summaryOf( games.size() ) ), LOCALE, UTC );
    }

    private static List< LarvaAggregationGameRecord > games( final int count, final int withB ) {
        final List< LarvaAggregationGameRecord > games = new ArrayList<>();
        for ( int i = 0; i < count; i++ ) {
            final LarvaMatchupBucket m = i % 2 == 0 ? LarvaMatchupBucket.ZVT : LarvaMatchupBucket.ZVZ;
            games.add( i < withB ? game( i, record( "A", m ), record( "B", m ) ) : game( i, record( "A", m ) ) );
        }
        return games;
    }

    /** AC 1 (AC-8.1): two players, 37 distinct games. */
    @Test
    public void headerNamesBothPlayersCountsDistinctGamesAndShowsDates() {
        final LarvaMultiAnalysisViewModel model = build( games( 37, 5 ), tracked( "A", 37 ), tracked( "B", 5 ) );
        assertEquals( "Averaged larva stats for A, B for 37 replays from 1/1/70 to 2/6/70", model.getHeader() );
        assertEquals( "selected 37 · eligible 37 · excluded: not 1v1 0, non-ladder 0, < 4 min 0, no Zerg 0, failed to parse 0", model.getFilterSummary() );
        assertEquals( LarvaMultiAnalysisViewModelBuilder.HELP_LINE, model.getHelpLine() );
        assertEquals( 2, model.getPlayers().size() );
    }

    @Test
    public void headerWithOnePlayerAndOneReplayIsSingular() {
        final LarvaMultiAnalysisViewModel model = build( games( 1, 0 ), tracked( "A", 1 ) );
        assertEquals( "Averaged larva stats for A for 1 replay from 1/1/70 to 1/1/70", model.getHeader() );
    }

    /** AC 3 (CR-1.3): the milestone table first, then All, ZvP, ZvT, ZvZ; shapes are identical per player. */
    @Test
    public void everyPlayerHasMilestonesFirstThenAllZvpZvtZvz() {
        final LarvaMultiAnalysisViewModel model = build( games( 4, 2 ), tracked( "A", 4 ), tracked( "B", 2 ) );
        for ( final LarvaMultiAnalysisViewModel.PlayerSection section : model.getPlayers() ) {
            final List< LarvaTableViewModel > tables = section.getTables();
            assertEquals( 6, tables.size() ); // milestones, Supply Management (Epic 21), All, ZvP, ZvT, ZvZ
            assertEquals( LarvaMultiAnalysisViewModelBuilder.SUPPLY_TITLE, tables.get( 1 ).getTitle() );
            assertEquals( 4, tables.get( 1 ).getRowCount() );
            for ( int i = 2; i < 6; i++ ) {
                assertEquals( 11, tables.get( i ).getRowCount() ); // seven larva rows, three spending rhythm rows (Epic 22), production capacity (Epic 30)
                assertEquals( 4, tables.get( i ).getColumnCount() );
                assertEquals( "Metric", tables.get( i ).getCornerLabel() );
            }
            assertEquals( "Early game [<37]", tables.get( 2 ).getColumnHeader( 0 ) );
            assertEquals( "End game [90+]", tables.get( 2 ).getColumnHeader( 3 ) );
            assertEquals( LarvaMultiAnalysisViewModelBuilder.MILESTONE_TITLE, tables.get( 0 ).getTitle() );
            assertEquals( 2 * LarvaMilestone.values().length, tables.get( 0 ).getRowCount() ); // time and ranking row per milestone (E20-S06)
            assertEquals( 4, tables.get( 0 ).getColumnCount() );
        }
        final List< LarvaTableViewModel > a = model.getPlayers().get( 0 ).getTables();
        assertEquals( "All games — 4 games", a.get( 2 ).getTitle() );
        assertEquals( "ZvP — 0 games", a.get( 3 ).getTitle() );
        assertEquals( "ZvT — 2 games", a.get( 4 ).getTitle() );
        assertEquals( "ZvZ — 2 games", a.get( 5 ).getTitle() );
        // CR-1.1: row 1 is the phase end, not the phase length
        assertEquals( "Avg phase end [m:ss]", a.get( 2 ).getRowLabel( 0 ) );
        assertEquals( "Inject-missed larva [lrv / htch / min]", a.get( 2 ).getRowLabel( 2 ) ); // right after the inject uptime
        assertEquals( "Larva spending gap [s]", a.get( 2 ).getRowLabel( 7 ) );
        assertEquals( "larva spending gap ranking", a.get( 2 ).getRowLabel( 8 ) );
        assertEquals( "Larva wait [s]", a.get( 2 ).getRowLabel( 9 ) );
    }

    /** AC 3 (AC-12.3, OQ-4): a matchup without games shows n/a everywhere, phase length n/a (0/0). */
    @Test
    public void zeroGameMatchupIsAllNotAvailable() {
        final LarvaTableViewModel zvp = build( games( 4, 0 ), tracked( "A", 4 ) ).getPlayers().get( 0 ).getTables().get( 3 );
        assertEquals( "ZvP — 0 games", zvp.getTitle() );
        for ( int column = 0; column < 4; column++ ) {
            assertEquals( "n/a (0/0)", zvp.getCell( 0, column ) );
            for ( int row = 1; row < zvp.getRowCount(); row++ )
                assertEquals( "n/a", zvp.getCell( row, column ) );
        }
    }

    /** k/n strings, formatted values and the milestone rows in order (AC-13.1, D-9). */
    @Test
    public void cellsCarryFormattedValuesAndReachedOverGames() {
        final List< LarvaTableViewModel > tables = build( games( 2, 0 ), tracked( "A", 2 ) ).getPlayers().get( 0 ).getTables();
        final LarvaTableViewModel all = tables.get( 2 );
        assertEquals( "6:51 (2/2)", all.getCell( 0, 0 ) );
        assertEquals( "n/a (0/2)", all.getCell( 0, 1 ) );
        assertEquals( "54.77%", all.getCell( 1, 0 ) );
        assertEquals( "0.65", all.getCell( 2, 0 ) ); // inject-missed larva, after the inject uptime
        assertEquals( "7.16", all.getCell( 3, 0 ) ); // 66 larva * 1344 / 12391 loops
        assertEquals( "n/a", all.getCell( 4, 0 ) ); // fixture bands: no early larva gen band
        assertEquals( "0.76", all.getCell( 5, 0 ) );
        assertEquals( "n/a", all.getCell( 7, 0 ) ); // no spending rhythm in these records
        assertEquals( "n/a", all.getCell( 9, 0 ) );
        final LarvaTableViewModel milestones = tables.get( 0 );
        assertEquals( "Milestone", milestones.getCornerLabel() );
        // E20-S06: per milestone, in game order, the time row and then its ranking row; E20-S11: the ranking rows are ditto rows
        final String r = LarvaMultiAnalysisViewModelBuilder.MILESTONE_RANKING_ROW_LABEL;
        final String[] expectedLabels = { "4 queens trained by:", r, "44 drones made by:", r, "6 queens trained by:", r, "55 drones made by:", r, "100 supply used at:", r, "66 drones made by:", r,
            "150 supply used at:", r, "80 drones made by:", r, "200 supply used at:", r };
        assertEquals( "\"        ranking", r.trim() );
        assertEquals( expectedLabels.length, milestones.getRowCount() );
        for ( int row = 0; row < expectedLabels.length; row++ )
            assertEquals( expectedLabels[ row ], milestones.getRowLabel( row ) );
        assertEquals( "All", milestones.getColumnHeader( 0 ) );
        assertEquals( "ZvZ", milestones.getColumnHeader( 3 ) );
        assertEquals( "11:18 (2/2)", milestones.getCell( 8, 0 ) );
        assertEquals( "11:18 (1/1)", milestones.getCell( 8, 2 ) );
        assertEquals( "n/a (0/1)", milestones.getCell( 10, 3 ) );
        assertEquals( "n/a (0/0)", milestones.getCell( 8, 1 ) );
        // Epic 27, S13: 11:18 is slower than the fixture curves' weakest point, in All and in ZvT's own curve
        assertEquals( "below Silver", milestones.getCell( 9, 0 ) );
        assertEquals( "below Silver", milestones.getCell( 9, 2 ) );
        assertEquals( "n/a", milestones.getCell( 9, 1 ) ); // no ZvP band, no games
        assertEquals( "n/a", milestones.getCell( 11, 3 ) ); // not reached
        // E20-S11: only the time is bold, not the count, not n/a; Epic 27: a ranking is marked only with a direction (no MMR here)
        assertEquals( "11:18", milestones.getBoldText( 8, 0 ) );
        assertEquals( "", milestones.getBoldText( 10, 3 ) );
        assertEquals( "", milestones.getBoldText( 9, 0 ) );
        assertEquals( "", all.getBoldText( 0, 0 ) );
    }

    /** User decision 2026-11-24: no blank cell anywhere, also not for a ranking without rate (END, no benchmark). */
    @Test
    public void noCellIsEverEmpty() {
        final LarvaMultiAnalysisViewModel model = build( games( 3, 1 ), tracked( "A", 3 ), tracked( "B", 1 ) );
        for ( final LarvaMultiAnalysisViewModel.PlayerSection section : model.getPlayers() )
            for ( final LarvaTableViewModel table : section.getTables() )
                for ( int row = 0; row < table.getRowCount(); row++ )
                    for ( int column = 0; column < table.getColumnCount(); column++ ) {
                        final String cell = table.getCell( row, column );
                        assertTrue( table.getTitle() + " r" + row + " c" + column, cell != null && cell.trim().length() > 0 );
                    }
        assertEquals( "n/a", model.getPlayers().get( 0 ).getTables().get( 2 ).getCell( 3, 3 ) );
        // fixture games have no supply analysis: the Supply Management table reads n/a
        final LarvaTableViewModel supply = model.getPlayers().get( 0 ).getTables().get( 1 );
        assertEquals( "n/a (0/0)", supply.getCell( 0, 0 ) );
        assertEquals( "n/a", supply.getCell( 1, 0 ) );
        assertEquals( "n/a", supply.getCell( 2, 0 ) );
        assertEquals( "n/a", supply.getCell( 3, 0 ) );
        assertFalse( model.toText().contains( "|  |" ) );
        assertFalse( model.toText().contains( "| \n" ) );
    }

    /** AC 6 (AC-15.3): no eligible games or no tracked player gives the empty state. */
    @Test
    public void noGamesOrNoTrackedPlayerGivesEmptyState() {
        final LarvaMultiAnalysisViewModel none = build( new ArrayList< LarvaAggregationGameRecord >() );
        assertTrue( none.isEmpty() );
        assertNull( none.getHeader() );
        assertNull( none.getHelpLine() );
        assertEquals( "No eligible Zerg games in the selection", none.getEmptyMessage() );
        assertTrue( none.getPlayers().isEmpty() );
        assertTrue( none.getFilterSummary().startsWith( "selected 0" ) );
        // a tracked player whose only games were omitted (unknown matchup) must not give an empty-looking table page
        final LarvaMultiAnalysisViewModel unknown = build( Arrays.asList( game( 1, record( "A", null ) ) ), tracked( "A", 1 ) );
        assertTrue( unknown.isEmpty() );
        assertEquals( 1, unknown.getSkippedLines().size() );
    }

    /** AC 7 (OQ-15): parse failures and missing-phase-table player-games are listed as {@code file — reason}. */
    @Test
    public void skippedListHasEntriesWithReasons() {
        final List< LarvaAggregationGameRecord > games = Arrays.asList( game( 1, record( "A", LarvaMatchupBucket.ZVP ) ),
                game( 2, player( "A", LarvaMatchupBucket.ZVT ).missingPhaseTable( true ).build() ) );
        final List< LarvaSkippedReplay > prior = Arrays.asList( new LarvaSkippedReplay( "bad1.SC2Replay", LarvaSkippedReplay.REASON_FAILED_TO_PARSE ),
                new LarvaSkippedReplay( "bad2.SC2Replay", "replay could not be parsed: boom" ) );
        final LarvaAggregationResult result = AGGREGATOR.aggregate( games, Arrays.asList( tracked( "A", 1 ) ), summaryOf( 2 ), prior );
        final List< String > lines = LarvaMultiAnalysisViewModelBuilder.build( result, LOCALE, UTC ).getSkippedLines();
        assertEquals( Arrays.asList( "bad1.SC2Replay — replay could not be parsed", "bad2.SC2Replay — replay could not be parsed: boom",
                "g2.SC2Replay (A) — missing-phase-table" ), lines );
    }

    @Test
    public void textDumpListsPlayersTablesAndSkipped() {
        final String text = build( games( 2, 0 ), tracked( "A", 2 ) ).toText();
        assertTrue( text.startsWith( "header: Averaged larva stats for A for 2 replays" ) );
        assertTrue( text.contains( "player 1: A\ntable: " + LarvaMultiAnalysisViewModelBuilder.MILESTONE_TITLE + "\n" ) );
        assertTrue( text.contains( "table: All games — 2 games\n  Metric | Early game [<37] | Mid game [<67]" ) );
        assertTrue( text.contains( "  Avg phase end [m:ss] | 6:51 (2/2) | n/a (0/2) | n/a (0/2) | n/a (0/2)\n" ) );
        assertTrue( text.endsWith( "skipped (0):\n" ) );
    }

    /** AC 4 (CR-1.4): the heading and the header carry the region of the toon; a name: key gets no suffix. */
    @Test
    public void headingAndHeaderCarryTheRegionSuffix() {
        final LarvaAggregationPlayerRecord us = LarvaTestFixtures.player( "Scorpion", LarvaMatchupBucket.ZVT ).identityKey( "1-S2-1-111" ).build();
        final LarvaAggregationPlayerRecord eu = LarvaTestFixtures.player( "Scorpion", LarvaMatchupBucket.ZVT ).identityKey( "2-S2-1-222" ).build();
        final LarvaAggregationPlayerRecord bot = LarvaTestFixtures.player( "Bot", LarvaMatchupBucket.ZVT ).identityKey( "name:Bot" ).build();
        final List< LarvaAggregationGameRecord > games = Arrays.asList( game( 1, us, eu ), game( 2, us, eu ), game( 3, bot ) );
        final LarvaMultiAnalysisViewModel model = build( games, new LarvaTrackedPlayer( "1-S2-1-111", "Scorpion", 2, new java.util.Date( 0L ) ),
                new LarvaTrackedPlayer( "2-S2-1-222", "Scorpion", 2, new java.util.Date( 0L ) ),
                new LarvaTrackedPlayer( "name:Bot", "Bot", 1, new java.util.Date( 0L ) ) );
        assertEquals( "Scorpion (US)", model.getPlayers().get( 0 ).getHeading() );
        assertEquals( "Scorpion (EU)", model.getPlayers().get( 1 ).getHeading() );
        assertEquals( "Bot", model.getPlayers().get( 2 ).getHeading() );
        assertTrue( model.getHeader(), model.getHeader().startsWith( "Averaged larva stats for Scorpion (US), Scorpion (EU), Bot for 3 replays" ) );
    }

    /** AC 1 (CR-1.1): the cell reads {@code m:ss (k/n)}; the user's example "mid game ends at 9:10", and none reached. */
    @Test
    public void phaseEndCellReadsMinSecWithCount() {
        assertEquals( "9:10 (5/5)", LarvaMultiAnalysisViewModelBuilder.timeWithCount( Long.valueOf( 550000L ), 5, 5 ) );
        assertEquals( "12:00 (3/5)", LarvaMultiAnalysisViewModelBuilder.timeWithCount( Long.valueOf( 720000L ), 3, 5 ) );
        assertEquals( "n/a (0/5)", LarvaMultiAnalysisViewModelBuilder.timeWithCount( null, 0, 5 ) );
    }

    // ---- Epic 23 (E23-S23): Terran and Protoss players on the page ----

    private static LarvaMultiAnalysisOptions options( final LarvaRace first, final LarvaRace... more ) {
        return new LarvaMultiAnalysisOptions( EnumSet.of( first, more ), LarvaGameKindFilter.LADDER );
    }

    private static LarvaTrackedPlayer trackedRace( final String name, final int games, final LarvaRace race ) {
        return new LarvaTrackedPlayer( name, name, games, new Date( 0L ), race );
    }

    private static LarvaAggregationPlayerRecord terranProtossRecord( final String name, final LarvaRace race ) {
        return terranProtoss( name, race ).production( ProductionTestSums.game( 20000,
                ProductionTestSums.window( 1500, 2000, 700, 1000, 200, 2, 0.8d, 1000.0d ) ) ).build();
    }

    /** {@code count} games of the Zerg {@code Z} against a player of {@code race} named {@code name} */
    private static List< LarvaAggregationGameRecord > versusGames( final int count, final String name, final LarvaRace race ) {
        final LarvaMatchupBucket zergSide = LarvaMatchupBucket.of( LarvaRace.ZERG, race );
        final List< LarvaAggregationGameRecord > games = new ArrayList<>();
        for ( int i = 0; i < count; i++ )
            games.add( versusZerg( i, record( "Z", zergSide ), terranProtossRecord( name, race ) ) );
        return games;
    }

    private static LarvaMultiAnalysisViewModel build( final List< LarvaAggregationGameRecord > games, final LarvaMultiAnalysisOptions options,
            final LarvaTrackedPlayer... players ) {
        final LarvaFilterSummary.Builder summary = new LarvaFilterSummary.Builder( options );
        for ( int i = 0; i < games.size(); i++ )
            summary.add( LarvaEligibility.ELIGIBLE );
        return LarvaMultiAnalysisViewModelBuilder.build( AGGREGATOR.aggregate( games, Arrays.asList( players ), summary.build() ), LOCALE, UTC );
    }

    private static List< String > titles( final LarvaMultiAnalysisViewModel.PlayerSection section ) {
        final List< String > titles = new ArrayList<>();
        for ( final LarvaTableViewModel table : section.getTables() )
            titles.add( table == null ? null : table.getTitle() );
        return titles;
    }

    /**
     * With a Zerg tracked, a Terran's column follows the rows of the matchup pairs (Epic 24): its TvZ games sit on the ZvT row, ZvP and
     * ZvZ are empty cells, and its TvP and TvT tables come last, beside empty Zerg cells.
     */
    @Test
    public void aTerranBesideAZergPutsTvzOnTheZvtRow() {
        final LarvaMultiAnalysisViewModel model = build( versusGames( 3, "T", LarvaRace.TERRAN ), options( LarvaRace.ZERG, LarvaRace.TERRAN ),
                trackedRace( "Z", 3, LarvaRace.ZERG ), trackedRace( "T", 3, LarvaRace.TERRAN ) );
        assertEquals( "Z — Zerg", model.getPlayers().get( 0 ).getHeading() );
        assertEquals( "T — Terran", model.getPlayers().get( 1 ).getHeading() );
        final List< String > zerg = titles( model.getPlayers().get( 0 ) );
        final List< String > terran = titles( model.getPlayers().get( 1 ) );
        assertEquals( Arrays.asList( "All games — 3 games", "ZvP — 0 games", "ZvT — 3 games", "ZvZ — 0 games" ), zerg.subList( 2, 6 ) );
        assertEquals( Arrays.asList( LarvaMultiTerranProtossTables.MILESTONE_TITLE, "Supply Management (preventive supply depots pooled over the games)",
                "All games — 3 games", null, "TvZ — 3 games", null, "TvP — 0 games", "TvT — 0 games" ), terran );
        assertEquals( Arrays.asList( null, null ), zerg.subList( 6, 8 ) );
        assertTrue( model.getHeader().startsWith( "Averaged Zerg and Terran stats for Z, T for 3 replays" ) );
        assertEquals( LarvaMultiAnalysisViewModelBuilder.HELP_LINE_RACES, model.getHelpLine() );
    }

    /** A Protoss beside a Zerg: the PvZ games sit on the ZvP row. */
    @Test
    public void aProtossBesideAZergPutsPvzOnTheZvpRow() {
        final LarvaMultiAnalysisViewModel model = build( versusGames( 2, "P", LarvaRace.PROTOSS ), options( LarvaRace.ZERG, LarvaRace.PROTOSS ),
                trackedRace( "Z", 2, LarvaRace.ZERG ), trackedRace( "P", 2, LarvaRace.PROTOSS ) );
        final List< String > protoss = titles( model.getPlayers().get( 1 ) );
        assertEquals( Arrays.asList( "All games — 2 games", "PvZ — 2 games", null, null, "PvT — 0 games", "PvP — 0 games" ), protoss.subList( 2, 8 ) );
        assertEquals( "Supply Management (preventive pylons pooled over the games)", protoss.get( 1 ) );
    }

    /**
     * Without a Zerg tracked, the rows are the pairs the two players have (Epic 24): All, PvZ, TvZ, then TvP beside PvT (the same games),
     * TvT and PvP.
     */
    @Test
    public void terranAndProtossWithoutAZergShowAllThenTheirMatchup() {
        final List< LarvaAggregationGameRecord > games = new ArrayList<>( versusGames( 3, "T", LarvaRace.TERRAN ) );
        for ( int i = 0; i < 2; i++ )
            games.add( versusZerg( 10 + i, null, terranProtossRecord( "P", LarvaRace.PROTOSS ) ) );
        final LarvaMultiAnalysisViewModel model = build( games, options( LarvaRace.TERRAN, LarvaRace.PROTOSS ),
                trackedRace( "T", 3, LarvaRace.TERRAN ), trackedRace( "P", 2, LarvaRace.PROTOSS ) );
        assertEquals( 2, model.getPlayers().size() );
        assertEquals( Arrays.asList( "All games — 3 games", null, "TvZ — 3 games", "TvP — 0 games", "TvT — 0 games", null ),
                titles( model.getPlayers().get( 0 ) ).subList( 2, 8 ) );
        assertEquals( 8, model.getPlayers().get( 0 ).getTables().size() );
        assertEquals( Arrays.asList( "All games — 2 games", "PvZ — 2 games", null, "PvT — 0 games", null, "PvP — 0 games" ),
                titles( model.getPlayers().get( 1 ) ).subList( 2, 8 ) );
        assertTrue( model.getHeader().startsWith( "Averaged Terran and Protoss stats for T, P for 5 replays" ) );
    }

    /** A Terran alone: All, TvZ, TvP, TvT, the order of its milestone columns. */
    @Test
    public void aTerranAloneHasAllThenItsThreeMatchups() {
        final LarvaMultiAnalysisViewModel model = build( versusGames( 3, "T", LarvaRace.TERRAN ), options( LarvaRace.TERRAN ),
                trackedRace( "T", 3, LarvaRace.TERRAN ) );
        assertEquals( Arrays.asList( "All games — 3 games", "TvZ — 3 games", "TvP — 0 games", "TvT — 0 games" ),
                titles( model.getPlayers().get( 0 ) ).subList( 2, 6 ) );
        final LarvaTableViewModel milestones = model.getPlayers().get( 0 ).getTables().get( 0 );
        assertEquals( 4, milestones.getColumnCount() );
        assertEquals( "TvT", milestones.getColumnHeader( 3 ) );
    }

    /** The rows of a page: the matchup pairs of its players, in a fixed order; Zerg players alone keep All, ZvP, ZvT, ZvZ. */
    @Test
    public void pairRowsJoinTheSameGamesSeenFromBothSides() {
        assertEquals( LarvaMatchupBucket.ZVT, LarvaMultiAnalysisViewModelBuilder.pairRow( LarvaMatchupBucket.TVZ ) );
        assertEquals( LarvaMatchupBucket.ZVP, LarvaMultiAnalysisViewModelBuilder.pairRow( LarvaMatchupBucket.PVZ ) );
        assertEquals( LarvaMatchupBucket.TVP, LarvaMultiAnalysisViewModelBuilder.pairRow( LarvaMatchupBucket.PVT ) );
        assertEquals( LarvaMatchupBucket.PVP, LarvaMultiAnalysisViewModelBuilder.pairRow( LarvaMatchupBucket.PVP ) );
        final LarvaMultiAnalysisViewModel zerg = build( games( 2, 0 ), tracked( "A", 2 ) );
        assertEquals( 6, zerg.getPlayers().get( 0 ).getTables().size() );
    }

    /** An empty cell is a null table, and the text dump reads it {@code table: (none)}. */
    @Test
    public void anEmptyCellIsNamedInTheTextDump() {
        final LarvaMultiAnalysisViewModel model = build( versusGames( 3, "T", LarvaRace.TERRAN ), options( LarvaRace.ZERG, LarvaRace.TERRAN ),
                trackedRace( "Z", 3, LarvaRace.ZERG ), trackedRace( "T", 3, LarvaRace.TERRAN ) );
        assertTrue( model.toText().contains( LarvaMultiAnalysisViewModel.NO_TABLE + "\n" ) );
    }

    /** The empty state names the target races; the default (Zerg) keeps the former text and help line. */
    @Test
    public void emptyStateNamesTheTargetRaces() {
        assertEquals( "No eligible Zerg or Terran games in the selection",
                build( new ArrayList< LarvaAggregationGameRecord >(), options( LarvaRace.ZERG, LarvaRace.TERRAN ) ).getEmptyMessage() );
        assertEquals( "No eligible Zerg games in the selection",
                build( new ArrayList< LarvaAggregationGameRecord >(), LarvaMultiAnalysisOptions.DEFAULT ).getEmptyMessage() );
        final LarvaMultiAnalysisViewModel zerg = build( games( 2, 0 ), tracked( "A", 2 ) );
        assertEquals( LarvaMultiAnalysisViewModelBuilder.HELP_LINE, zerg.getHelpLine() );
        assertEquals( "A", zerg.getPlayers().get( 0 ).getHeading() );
        assertTrue( zerg.getHeader().startsWith( "Averaged larva stats for A" ) );
    }
}
