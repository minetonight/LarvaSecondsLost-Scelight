package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.EnumSet;
import java.util.List;

import org.junit.Test;

/** Tracked-player selection (E17-S10, AC 5-10; E23-S22 race rules, OQ-19, OQ-20). Synthetic records only. */
public class LarvaTrackedPlayerSelectorTest {

    private static final long DAY = 86400000L;

    private final LarvaTrackedPlayerSelector selector = new LarvaTrackedPlayerSelector();

    private static LarvaAggregationGameRecord game( final long day, final String key, final String name ) {
        return gameWith( day, new LarvaAggregationPlayerRecord.Builder().identityKey( key ).name( name ).build() );
    }

    private static LarvaAggregationGameRecord gameWith( final long day, final LarvaAggregationPlayerRecord... players ) {
        final LarvaAggregationGameRecord.Builder b = new LarvaAggregationGameRecord.Builder()
                .replayFile( Paths.get( "r" + day + ".SC2Replay" ) ).replayDate( new Date( day * DAY ) ).oneVsOne( true ).ladder( true )
                .lengthLoops( 10000 ).fullParse( true );
        for ( final LarvaAggregationPlayerRecord p : players )
            b.addZergPlayer( p );
        return b.build();
    }

    private static void addGames( final List< LarvaAggregationGameRecord > list, final int n, final long firstDay, final String key,
            final String name ) {
        for ( int i = 0; i < n; i++ )
            list.add( game( firstDay + i, key, name ) );
    }

    @Test
    public void ac5_onlyTheMainPlayerIsTrackedAgainstOneOffOpponents() {
        final List< LarvaAggregationGameRecord > games = new ArrayList<>();
        addGames( games, 40, 100, "A", "Scorpion" );
        // Opponents (also Zerg in ZvZ), at most twice each.
        for ( int i = 0; i < 20; i++ )
            games.add( gameWith( 200 + i, new LarvaAggregationPlayerRecord.Builder().identityKey( "A" ).name( "Scorpion" ).build(),
                    new LarvaAggregationPlayerRecord.Builder().identityKey( "opp" + ( i / 2 ) ).name( "Opp" + ( i / 2 ) ).build() ) );
        final List< LarvaTrackedPlayer > tracked = selector.select( games );
        assertEquals( 1, tracked.size() );
        assertEquals( "Scorpion", tracked.get( 0 ).getDisplayName() );
        assertEquals( 60, tracked.get( 0 ).getGameCount() );
    }

    @Test
    public void ac6_twoMainAccountsAreBothTracked() {
        final List< LarvaAggregationGameRecord > games = new ArrayList<>();
        addGames( games, 15, 100, "B", "Other" );
        addGames( games, 20, 200, "A", "Main" );
        final List< LarvaTrackedPlayer > tracked = selector.select( games );
        assertEquals( 2, tracked.size() );
        assertEquals( "Main", tracked.get( 0 ).getDisplayName() );
        assertEquals( "Other", tracked.get( 1 ).getDisplayName() );
    }

    @Test
    public void ac7_nonZergGamesOfAnAccountAreNotCounted() {
        // Records list only Zerg players, so A's 5 Terran games contribute no player entry.
        final List< LarvaAggregationGameRecord > games = new ArrayList<>();
        addGames( games, 10, 100, "A", "Main" );
        for ( int i = 0; i < 5; i++ )
            games.add( gameWith( 300 + i, new LarvaAggregationPlayerRecord.Builder().identityKey( "z" ).name( "Z" ).build() ) );
        final List< LarvaTrackedPlayer > tracked = selector.select( games );
        assertEquals( 10, tracked.get( 0 ).getGameCount() );
    }

    @Test
    public void ac8_equalCountsRecencyThenNameDecide() {
        List< LarvaAggregationGameRecord > games = new ArrayList<>();
        addGames( games, 5, 100, "A", "Alpha" );
        addGames( games, 5, 200, "B", "Bravo" );
        assertEquals( "Bravo", selector.select( games ).get( 0 ).getDisplayName() );

        games = new ArrayList<>();
        addGames( games, 5, 100, "A", "zulu" );
        addGames( games, 5, 100, "B", "Alpha" );
        assertEquals( "Alpha", selector.select( games ).get( 0 ).getDisplayName() );
        assertEquals( "zulu", selector.select( games ).get( 1 ).getDisplayName() );
    }

    @Test
    public void ac9_secondPlayerNeedsTwentyPercent() {
        List< LarvaAggregationGameRecord > games = new ArrayList<>();
        addGames( games, 17, 100, "A", "Main" );
        addGames( games, 3, 200, "B", "Other" );
        assertEquals( 1, selector.select( games ).size() );

        games = new ArrayList<>();
        addGames( games, 16, 100, "A", "Main" );
        addGames( games, 4, 200, "B", "Other" );
        assertEquals( 2, selector.select( games ).size() );
    }

    @Test
    public void secondPlayerNeedsThreeGamesEvenAbovePercent() {
        final List< LarvaAggregationGameRecord > games = new ArrayList<>();
        addGames( games, 4, 100, "A", "Main" );
        addGames( games, 2, 200, "B", "Other" ); // 33 % but only 2 games
        assertEquals( 1, selector.select( games ).size() );
    }

    @Test
    public void atMostTwoPlayersAreTracked() {
        final List< LarvaAggregationGameRecord > games = new ArrayList<>();
        addGames( games, 5, 100, "A", "A" );
        addGames( games, 5, 200, "B", "B" );
        addGames( games, 5, 300, "C", "C" );
        assertEquals( 2, selector.select( games ).size() );
    }

    @Test
    public void ac10_latestNameIsDisplayedForOneAccount() {
        final List< LarvaAggregationGameRecord > games = new ArrayList<>();
        addGames( games, 4, 100, "A", "OldName" );
        games.add( game( 500, "A", "NewName" ) );
        // Newest game listed first: order of the list must not matter.
        Collections.reverse( games );
        final List< LarvaTrackedPlayer > tracked = selector.select( games );
        assertEquals( 1, tracked.size() );
        assertEquals( "NewName", tracked.get( 0 ).getDisplayName() );
        assertEquals( 5, tracked.get( 0 ).getGameCount() );
        assertEquals( new Date( 500 * DAY ), tracked.get( 0 ).getLastGameDate() );
    }

    @Test
    public void missingPhaseTablePlayerGamesAreNotCountedButListed() {
        final List< LarvaAggregationGameRecord > games = new ArrayList<>();
        addGames( games, 3, 100, "A", "Main" );
        games.add( gameWith( 400, new LarvaAggregationPlayerRecord.Builder().identityKey( "A" ).name( "Main" )
                .missingPhaseTable( true ).build() ) );
        assertEquals( 3, selector.select( games ).get( 0 ).getGameCount() );
        final List< String > missing = selector.listMissingPhaseTable( games );
        assertEquals( 1, missing.size() );
        assertEquals( "r400.SC2Replay (Main)", missing.get( 0 ) );
    }

    @Test
    public void emptyInputGivesNoTrackedPlayers() {
        assertTrue( selector.select( new ArrayList< LarvaAggregationGameRecord >() ).isEmpty() );
        assertTrue( selector.listMissingPhaseTable( new ArrayList< LarvaAggregationGameRecord >() ).isEmpty() );
    }

    @Test
    public void undatedGamesRankAsOldest() {
        final List< LarvaAggregationGameRecord > games = new ArrayList<>();
        games.add( new LarvaAggregationGameRecord.Builder().replayFile( Paths.get( "u.SC2Replay" ) ).oneVsOne( true )
                .lengthLoops( 10000 ).addZergPlayer( new LarvaAggregationPlayerRecord.Builder().identityKey( "U" ).name( "Undated" ).build() )
                .build() );
        games.add( game( 5, "D", "Dated" ) );
        final List< LarvaTrackedPlayer > tracked = selector.select( games );
        assertEquals( "Dated", tracked.get( 0 ).getDisplayName() );
        assertEquals( 1, tracked.size() ); // the undated one has 1 game < 3, so it is not a second tracked player
    }
    // --- Epic 23: target races (3.9) ---

    /** {@code n} TvZ or PvZ games of one Terran or Protoss player against one-off Zerg opponents, from {@code firstDay}. */
    private static void addVersusZerg( final List< LarvaAggregationGameRecord > list, final int n, final long firstDay, final String name,
            final LarvaRace race ) {
        for ( int i = 0; i < n; i++ ) {
            final LarvaAggregationPlayerRecord zerg = new LarvaAggregationPlayerRecord.Builder().identityKey( "z" + firstDay + i )
                    .name( "Z" + firstDay + i ).build();
            list.add( LarvaTestFixtures.versusZerg( firstDay + i, zerg, LarvaTestFixtures.terranProtoss( name, race ).build() ) );
        }
    }

    private static LarvaMultiAnalysisOptions races( final LarvaRace first, final LarvaRace... more ) {
        return new LarvaMultiAnalysisOptions( EnumSet.of( first, more ), LarvaGameKindFilter.LADDER );
    }

    @Test
    public void zergOnlyCountsNoTerranOrProtoss() {
        final List< LarvaAggregationGameRecord > games = new ArrayList<>();
        addVersusZerg( games, 30, 100, "Clem", LarvaRace.TERRAN );
        addGames( games, 4, 300, "S", "Serral" );
        final List< LarvaTrackedPlayer > tracked = selector.select( games, races( LarvaRace.ZERG ) );
        assertEquals( "Serral", tracked.get( 0 ).getDisplayName() );
        assertEquals( LarvaRace.ZERG, tracked.get( 0 ).getRace() );
        // the one-off Zerg opponents of the TvZ games have 1 game each
        assertEquals( 1, tracked.size() );
    }

    @Test
    public void zergAndTerranWithMoreTerranGamesTracksTheTerranFirst() {
        final List< LarvaAggregationGameRecord > games = new ArrayList<>();
        addVersusZerg( games, 30, 100, "Clem", LarvaRace.TERRAN );
        addGames( games, 3, 300, "S", "Serral" ); // 3 of 33 games: below 20 %, but the percent rule does not apply to the other race
        final List< LarvaTrackedPlayer > tracked = selector.select( games, races( LarvaRace.ZERG, LarvaRace.TERRAN ) );
        assertEquals( 2, tracked.size() );
        assertEquals( "Clem", tracked.get( 0 ).getDisplayName() );
        assertEquals( LarvaRace.TERRAN, tracked.get( 0 ).getRace() );
        assertEquals( 30, tracked.get( 0 ).getGameCount() );
        assertEquals( "Serral", tracked.get( 1 ).getDisplayName() );
        assertTrue( tracked.get( 1 ).isZerg() );
    }

    @Test
    public void twoRacesNeedThreeGamesOfTheOtherRace() {
        final List< LarvaAggregationGameRecord > games = new ArrayList<>();
        addVersusZerg( games, 10, 100, "Clem", LarvaRace.TERRAN );
        addVersusZerg( games, 8, 200, "Maru", LarvaRace.TERRAN ); // same race as the first: not the second with two races checked
        addVersusZerg( games, 2, 300, "Stats", LarvaRace.PROTOSS );
        final List< LarvaTrackedPlayer > tracked = selector.select( games, races( LarvaRace.TERRAN, LarvaRace.PROTOSS ) );
        assertEquals( 1, tracked.size() );
        assertEquals( "Clem", tracked.get( 0 ).getDisplayName() );
        addVersusZerg( games, 1, 400, "Stats", LarvaRace.PROTOSS );
        final List< LarvaTrackedPlayer > withThird = selector.select( games, races( LarvaRace.TERRAN, LarvaRace.PROTOSS ) );
        assertEquals( 2, withThird.size() );
        assertEquals( "Stats", withThird.get( 1 ).getDisplayName() );
        assertEquals( LarvaRace.PROTOSS, withThird.get( 1 ).getRace() );
    }

    @Test
    public void oneRaceTracksASecondPlayerOfThatRace() {
        final List< LarvaAggregationGameRecord > games = new ArrayList<>();
        addVersusZerg( games, 10, 100, "Clem", LarvaRace.TERRAN );
        addVersusZerg( games, 5, 200, "Maru", LarvaRace.TERRAN );
        addGames( games, 40, 300, "S", "Serral" ); // eligible, but Zerg is not a target
        // 5 of 55 eligible games is below 20 %
        assertEquals( 1, selector.select( games, races( LarvaRace.TERRAN ) ).size() );
        final List< LarvaAggregationGameRecord > terranOnly = new ArrayList<>();
        addVersusZerg( terranOnly, 10, 100, "Clem", LarvaRace.TERRAN );
        addVersusZerg( terranOnly, 5, 200, "Maru", LarvaRace.TERRAN );
        final List< LarvaTrackedPlayer > tracked = selector.select( terranOnly, races( LarvaRace.TERRAN ) );
        assertEquals( 2, tracked.size() );
        assertEquals( "Maru", tracked.get( 1 ).getDisplayName() );
    }

    @Test
    public void terranProtossTiesGoToTheMostRecentGame() {
        final List< LarvaAggregationGameRecord > games = new ArrayList<>();
        addVersusZerg( games, 5, 100, "Clem", LarvaRace.TERRAN );
        addVersusZerg( games, 5, 200, "Stats", LarvaRace.PROTOSS );
        final List< LarvaTrackedPlayer > tracked = selector.select( games, races( LarvaRace.TERRAN, LarvaRace.PROTOSS ) );
        assertEquals( "Stats", tracked.get( 0 ).getDisplayName() );
        assertEquals( "Clem", tracked.get( 1 ).getDisplayName() );
    }

    @Test
    public void anOffRacerCountsOncePerRace() {
        final List< LarvaAggregationGameRecord > games = new ArrayList<>();
        addGames( games, 6, 100, "A", "Main" );
        addVersusZerg( games, 4, 200, "A", LarvaRace.TERRAN );
        final List< LarvaTrackedPlayer > tracked = selector.select( games, races( LarvaRace.ZERG, LarvaRace.TERRAN ) );
        assertEquals( 2, tracked.size() );
        assertEquals( LarvaRace.ZERG, tracked.get( 0 ).getRace() );
        assertEquals( 6, tracked.get( 0 ).getGameCount() );
        assertEquals( LarvaRace.TERRAN, tracked.get( 1 ).getRace() );
        assertEquals( 4, tracked.get( 1 ).getGameCount() );
    }

    @Test
    public void terranPlayersWithoutAnalysisAreNotCountedButListed() {
        final List< LarvaAggregationGameRecord > games = new ArrayList<>();
        addVersusZerg( games, 3, 100, "Clem", LarvaRace.TERRAN );
        games.add( LarvaTestFixtures.versusZerg( 400, null, LarvaTestFixtures.terranProtoss( "Clem", LarvaRace.TERRAN ).missingPhaseTable( true )
                .build() ) );
        assertEquals( 3, selector.select( games, races( LarvaRace.TERRAN ) ).get( 0 ).getGameCount() );
        assertEquals( Collections.singletonList( "x400.SC2Replay (Clem)" ), selector.listMissingPhaseTable( games, races( LarvaRace.TERRAN ) ) );
        assertTrue( selector.listMissingPhaseTable( games, races( LarvaRace.ZERG ) ).isEmpty() );
    }

    private static LarvaAggregationPlayerRecord team( final String name, final String... accounts ) {
        return new LarvaAggregationPlayerRecord.Builder().identityKey( LarvaAggregationRecordBuilder.buildTeamIdentityKey( Arrays.asList( accounts ) ) )
                .name( name ).team( true ).build();
    }

    @Test
    public void anArchonRunTracksTeamsByTheirPeople() {
        final LarvaAggregationPlayerRecord solo = new LarvaAggregationPlayerRecord.Builder().identityKey( "2-S2-1-9" ).name( "Solo" ).build();
        final List< LarvaAggregationGameRecord > games = new ArrayList<>();
        for ( int i = 0; i < 3; i++ )
            games.add( gameWith( 100 + i, team( "Ann + Bo", "2-S2-1-1", "2-S2-1-2" ), solo ) );
        games.add( gameWith( 200, team( "Bo2 + Ann", "2-S2-1-2", "2-S2-1-1" ), solo ) ); // renamed, other lobby order
        games.add( gameWith( 300, team( "Ann + Cy", "2-S2-1-1", "2-S2-1-3" ), solo ) ); // another partner
        final List< LarvaTrackedPlayer > tracked = selector.select( games, new LarvaMultiAnalysisOptions( EnumSet.of( LarvaRace.ZERG ),
                LarvaGameKindFilter.ARCHON ) );
        assertEquals( 1, tracked.size() );
        assertEquals( "the newest name", "Bo2 + Ann", tracked.get( 0 ).getDisplayName() );
        assertEquals( 4, tracked.get( 0 ).getGameCount() );
        assertEquals( "Bo2 + Ann (EU)", LarvaRegionNames.withRegionSuffix( "Bo2 + Ann", tracked.get( 0 ).getIdentityKey() ) );
    }
}
