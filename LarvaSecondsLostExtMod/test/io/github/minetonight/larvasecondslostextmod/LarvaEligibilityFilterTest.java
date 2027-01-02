package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;

import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Date;
import java.util.EnumSet;
import java.util.List;

import org.junit.Test;

/** Eligibility filter and summary (E17-S10, AC 1-4; E23-S22 target races and filters). Synthetic records only; no Scelight runtime. */
public class LarvaEligibilityFilterTest {

    private static final int LONG = 10000;

    private static final LarvaMultiAnalysisOptions ZERG_LADDER = LarvaMultiAnalysisOptions.DEFAULT;

    private static final LarvaMultiAnalysisOptions ZERG_MIXED = LarvaMultiAnalysisOptions.zerg( false );

    private final LarvaEligibilityFilter filter = new LarvaEligibilityFilter();

    static LarvaAggregationPlayerRecord player( final String key, final String name ) {
        return new LarvaAggregationPlayerRecord.Builder().identityKey( key ).name( name ).build();
    }

    static LarvaAggregationGameRecord.Builder game( final boolean oneVsOne, final boolean ladder, final int loops ) {
        return new LarvaAggregationGameRecord.Builder().replayFile( Paths.get( "g.SC2Replay" ) ).replayDate( new Date( 1000L ) )
                .oneVsOne( oneVsOne ).ladder( ladder ).lengthLoops( loops ).fullParse( true );
    }

    private static LarvaAggregationGameRecord zerg( final boolean ladder, final int loops ) {
        return game( true, ladder, loops ).addZergPlayer( player( "k", "A" ) ).build();
    }

    /** A TvZ or PvZ game: the Zerg player and the Terran or Protoss player. */
    private static LarvaAggregationGameRecord versus( final LarvaRace race, final boolean ladder ) {
        return game( true, ladder, LONG ).addZergPlayer( player( "z", "Z" ) )
                .addTerranProtossPlayer( LarvaTestFixtures.terranProtoss( "X", race ).build() ).build();
    }

    private static LarvaMultiAnalysisOptions options( final LarvaGameKindFilter filter, final LarvaRace first, final LarvaRace... more ) {
        return new LarvaMultiAnalysisOptions( EnumSet.of( first, more ), filter );
    }

    private LarvaFilterSummary summarize( final List< LarvaAggregationGameRecord > records, final LarvaMultiAnalysisOptions options ) {
        final LarvaFilterSummary.Builder summary = new LarvaFilterSummary.Builder( options );
        for ( final LarvaAggregationGameRecord r : records )
            summary.add( filter.evaluate( r, options ) );
        return summary.build();
    }

    @Test
    public void ac1_ladderOnlyTogglesPrivateGames() {
        final List< LarvaAggregationGameRecord > records = new ArrayList<>();
        for ( int i = 0; i < 3; i++ )
            records.add( zerg( true, LONG ) );
        for ( int i = 0; i < 2; i++ )
            records.add( zerg( false, LONG ) );
        records.add( zerg( true, 4000 ) );
        assertEquals( 3, summarize( records, ZERG_LADDER ).getEligible() );
        assertEquals( 5, summarize( records, ZERG_MIXED ).getEligible() );
        assertEquals( 2, summarize( records, options( LarvaGameKindFilter.CUSTOMS, LarvaRace.ZERG ) ).getEligible() );
    }

    @Test
    public void ac2_lengthBoundary() {
        assertEquals( LarvaEligibility.TOO_SHORT, filter.evaluate( zerg( true, 5375 ), ZERG_MIXED ) );
        assertEquals( LarvaEligibility.ELIGIBLE, filter.evaluate( zerg( true, 5376 ), ZERG_MIXED ) );
        assertEquals( 5376, LarvaAggregationConstants.MIN_GAME_LENGTH_LOOPS );
    }

    @Test
    public void ac3_nullOrUnknownModeIsNonLadder() {
        // A record built without a game mode has ladder == false.
        final LarvaAggregationGameRecord noMode = new LarvaAggregationGameRecord.Builder().replayFile( Paths.get( "g.SC2Replay" ) )
                .oneVsOne( true ).lengthLoops( LONG ).addZergPlayer( player( "k", "A" ) ).build();
        assertEquals( LarvaEligibility.NON_LADDER, filter.evaluate( noMode, ZERG_LADDER ) );
        assertEquals( LarvaEligibility.ELIGIBLE, filter.evaluate( noMode, ZERG_MIXED ) );
        assertEquals( LarvaEligibility.ELIGIBLE, filter.evaluate( noMode, options( LarvaGameKindFilter.CUSTOMS, LarvaRace.ZERG ) ) );
    }

    @Test
    public void ac4_failedFileIsCountedAndBatchContinues() {
        final List< LarvaAggregationGameRecord > records = new ArrayList<>();
        records.add( zerg( true, LONG ) );
        records.add( null );
        records.add( zerg( true, LONG ) );
        records.add( game( false, true, LONG ).addZergPlayer( player( "k", "A" ) ).build() );
        records.add( game( true, true, LONG ).build() );
        records.add( zerg( true, 100 ) );
        records.add( zerg( false, LONG ) );
        final LarvaFilterSummary s = summarize( records, ZERG_LADDER );
        assertEquals( 7, s.getSelected() );
        assertEquals( 2, s.getEligible() );
        assertEquals( 1, s.getCount( LarvaEligibility.FAILED_TO_PARSE ) );
        assertEquals( 1, s.getCount( LarvaEligibility.NOT_1V1 ) );
        assertEquals( 1, s.getCount( LarvaEligibility.NON_LADDER ) );
        assertEquals( 1, s.getCount( LarvaEligibility.TOO_SHORT ) );
        assertEquals( 1, s.getCount( LarvaEligibility.NO_TARGET_RACE ) );
        assertEquals( s.getSelected(), s.getEligible() + s.getExcludedTotal() );
        // the default run's text is the one before epic 23 (the multi golden stays byte-equal)
        assertEquals( "selected 7 · eligible 2 · excluded: not 1v1 1, non-ladder 1, < 4 min 1, no Zerg 1, failed to parse 1",
                s.toText() );
        assertEquals( s.toText(), s.toString() );
    }

    @Test
    public void reasonOrderIsFixed() {
        // Not 1v1 AND too short AND no Zerg -> NOT_1V1 wins.
        assertEquals( LarvaEligibility.NOT_1V1, filter.evaluate( game( false, false, 10 ).build(), ZERG_LADDER ) );
        // Non-ladder AND too short AND no Zerg -> NON_LADDER wins.
        assertEquals( LarvaEligibility.NON_LADDER, filter.evaluate( game( true, false, 10 ).build(), ZERG_LADDER ) );
        // Ladder (with Customs) AND too short -> LADDER_GAME wins.
        assertEquals( LarvaEligibility.LADDER_GAME, filter.evaluate( game( true, true, 10 ).build(), options( LarvaGameKindFilter.CUSTOMS,
                LarvaRace.ZERG ) ) );
        // Too short AND no Zerg -> TOO_SHORT wins.
        assertEquals( LarvaEligibility.TOO_SHORT, filter.evaluate( game( true, true, 10 ).build(), ZERG_LADDER ) );
        assertEquals( LarvaEligibility.NO_TARGET_RACE, filter.evaluate( game( true, true, LONG ).build(), ZERG_LADDER ) );
    }

    @Test
    public void everyFilterExcludesItsOwnGameKind() {
        final LarvaAggregationGameRecord ladder = zerg( true, LONG );
        final LarvaAggregationGameRecord custom = zerg( false, LONG );
        final LarvaMultiAnalysisOptions customs = options( LarvaGameKindFilter.CUSTOMS, LarvaRace.ZERG );
        assertEquals( LarvaEligibility.ELIGIBLE, filter.evaluate( ladder, ZERG_LADDER ) );
        assertEquals( LarvaEligibility.NON_LADDER, filter.evaluate( custom, ZERG_LADDER ) );
        assertEquals( LarvaEligibility.LADDER_GAME, filter.evaluate( ladder, customs ) );
        assertEquals( LarvaEligibility.ELIGIBLE, filter.evaluate( custom, customs ) );
        assertEquals( LarvaEligibility.ELIGIBLE, filter.evaluate( ladder, ZERG_MIXED ) );
        assertEquals( LarvaEligibility.ELIGIBLE, filter.evaluate( custom, ZERG_MIXED ) );
    }

    @Test
    public void targetRacesNeedTheirPlayerInASupportedMatchup() {
        final LarvaAggregationGameRecord tvz = versus( LarvaRace.TERRAN, true );
        final LarvaAggregationGameRecord pvz = versus( LarvaRace.PROTOSS, true );
        final LarvaAggregationGameRecord zvz = zerg( true, LONG );
        final LarvaMultiAnalysisOptions terran = options( LarvaGameKindFilter.LADDER, LarvaRace.TERRAN );
        final LarvaMultiAnalysisOptions protoss = options( LarvaGameKindFilter.LADDER, LarvaRace.PROTOSS );
        final LarvaMultiAnalysisOptions terranProtoss = options( LarvaGameKindFilter.LADDER, LarvaRace.TERRAN, LarvaRace.PROTOSS );
        // Zerg in any matchup
        assertEquals( LarvaEligibility.ELIGIBLE, filter.evaluate( tvz, ZERG_LADDER ) );
        assertEquals( LarvaEligibility.ELIGIBLE, filter.evaluate( pvz, ZERG_LADDER ) );
        // Terran in TvZ only, Protoss in PvZ only
        assertEquals( LarvaEligibility.ELIGIBLE, filter.evaluate( tvz, terran ) );
        assertEquals( LarvaEligibility.NO_TARGET_RACE, filter.evaluate( pvz, terran ) );
        assertEquals( LarvaEligibility.NO_TARGET_RACE, filter.evaluate( zvz, terran ) );
        assertEquals( LarvaEligibility.ELIGIBLE, filter.evaluate( pvz, protoss ) );
        assertEquals( LarvaEligibility.NO_TARGET_RACE, filter.evaluate( tvz, protoss ) );
        assertEquals( LarvaEligibility.ELIGIBLE, filter.evaluate( tvz, terranProtoss ) );
        assertEquals( LarvaEligibility.ELIGIBLE, filter.evaluate( pvz, terranProtoss ) );
        assertEquals( LarvaEligibility.NO_TARGET_RACE, filter.evaluate( zvz, terranProtoss ) );
        // the filter comes before the race
        assertEquals( LarvaEligibility.NON_LADDER, filter.evaluate( versus( LarvaRace.PROTOSS, false ), terran ) );
    }

    /** Epic 24 (3.5): a TvP or TvT game, without a Zerg, counts for Terran and Protoss targets. */
    @Test
    public void gamesWithoutZergCountForTerranAndProtoss() {
        final LarvaAggregationGameRecord tvp = game( true, true, LONG )
                .addTerranProtossPlayer( LarvaTestFixtures.terranProtoss( "T", LarvaRace.TERRAN ).matchup( LarvaMatchupBucket.TVP ).build() )
                .addTerranProtossPlayer( LarvaTestFixtures.terranProtoss( "P", LarvaRace.PROTOSS ).matchup( LarvaMatchupBucket.PVT ).build() ).build();
        final LarvaAggregationGameRecord tvt = game( true, true, LONG )
                .addTerranProtossPlayer( LarvaTestFixtures.terranProtoss( "T1", LarvaRace.TERRAN ).matchup( LarvaMatchupBucket.TVT ).build() )
                .addTerranProtossPlayer( LarvaTestFixtures.terranProtoss( "T2", LarvaRace.TERRAN ).matchup( LarvaMatchupBucket.TVT ).build() ).build();
        assertEquals( LarvaEligibility.ELIGIBLE, filter.evaluate( tvp, options( LarvaGameKindFilter.LADDER, LarvaRace.TERRAN ) ) );
        assertEquals( LarvaEligibility.ELIGIBLE, filter.evaluate( tvp, options( LarvaGameKindFilter.LADDER, LarvaRace.PROTOSS ) ) );
        assertEquals( LarvaEligibility.ELIGIBLE, filter.evaluate( tvt, options( LarvaGameKindFilter.LADDER, LarvaRace.TERRAN ) ) );
        assertEquals( LarvaEligibility.NO_TARGET_RACE, filter.evaluate( tvt, options( LarvaGameKindFilter.LADDER, LarvaRace.PROTOSS ) ) );
        assertEquals( LarvaEligibility.NO_TARGET_RACE, filter.evaluate( tvp, ZERG_LADDER ) );
    }

    @Test
    public void summaryNamesTheFilterAndTheRaces() {
        final List< LarvaAggregationGameRecord > records = new ArrayList<>();
        records.add( versus( LarvaRace.TERRAN, false ) );
        records.add( versus( LarvaRace.TERRAN, true ) );
        records.add( zerg( false, LONG ) );
        final LarvaMultiAnalysisOptions customs = options( LarvaGameKindFilter.CUSTOMS, LarvaRace.TERRAN, LarvaRace.PROTOSS );
        assertEquals( "selected 3 · eligible 1 · excluded: not 1v1 0, ladder 1, < 4 min 0, no Terran or Protoss 1, failed to parse 0",
                summarize( records, customs ).toText() );
        assertEquals( "selected 3 · eligible 3 · excluded: not 1v1 0, non-ladder 0, < 4 min 0, no Zerg or Terran 0, failed to parse 0",
                summarize( records, options( LarvaGameKindFilter.MIXED, LarvaRace.ZERG, LarvaRace.TERRAN ) ).toText() );
    }

    /** An archon game between two players; not a 1v1 for the other filters. */
    private static LarvaAggregationGameRecord archon( final boolean ladder, final int loops, final LarvaAggregationPlayerRecord zerg,
            final LarvaAggregationPlayerRecord terranProtoss ) {
        final LarvaAggregationGameRecord.Builder game = game( false, ladder, loops ).archon( true );
        if ( zerg != null )
            game.addZergPlayer( zerg );
        if ( terranProtoss != null )
            game.addTerranProtossPlayer( terranProtoss );
        return game.build();
    }

    private static LarvaAggregationPlayerRecord team( final String key, final String name ) {
        return new LarvaAggregationPlayerRecord.Builder().identityKey( key ).name( name ).team( true ).build();
    }

    @Test
    public void archonGamesHaveTheirOwnFilter() {
        final LarvaAggregationGameRecord ladder = archon( true, LONG, team( "1+2", "A + B" ), null );
        final LarvaAggregationGameRecord custom = archon( false, LONG, team( "1+2", "A + B" ), null );
        for ( final LarvaGameKindFilter kind : LarvaGameKindFilter.values() ) {
            final LarvaEligibility expected = kind == LarvaGameKindFilter.ARCHON ? LarvaEligibility.ELIGIBLE : LarvaEligibility.ARCHON;
            assertEquals( kind.name(), expected, filter.evaluate( ladder, options( kind, LarvaRace.ZERG ) ) );
            assertEquals( kind.name(), expected, filter.evaluate( custom, options( kind, LarvaRace.ZERG ) ) );
        }
        final LarvaMultiAnalysisOptions archon = options( LarvaGameKindFilter.ARCHON, LarvaRace.ZERG );
        assertEquals( LarvaEligibility.NOT_ARCHON, filter.evaluate( zerg( true, LONG ), archon ) );
        assertEquals( "a team game", LarvaEligibility.NOT_ARCHON, filter.evaluate( game( false, true, LONG ).build(), archon ) );
        assertEquals( LarvaEligibility.TOO_SHORT, filter.evaluate( archon( true, 100, team( "1+2", "A + B" ), null ), archon ) );
        assertEquals( LarvaEligibility.FAILED_TO_PARSE, filter.evaluate( null, archon ) );
    }

    @Test
    public void onlyTeamsOfATargetRaceMakeAnArchonGameEligible() {
        final LarvaAggregationPlayerRecord protossTeam = LarvaTestFixtures.terranProtoss( "P + Q", LarvaRace.PROTOSS ).team( true ).build();
        final LarvaAggregationGameRecord soloZerg = archon( false, LONG, player( "z", "Z" ), protossTeam );
        assertEquals( LarvaEligibility.NO_TARGET_RACE, filter.evaluate( soloZerg, options( LarvaGameKindFilter.ARCHON, LarvaRace.ZERG ) ) );
        assertEquals( LarvaEligibility.NO_TARGET_RACE, filter.evaluate( soloZerg, options( LarvaGameKindFilter.ARCHON, LarvaRace.TERRAN ) ) );
        assertEquals( LarvaEligibility.ELIGIBLE, filter.evaluate( soloZerg, options( LarvaGameKindFilter.ARCHON, LarvaRace.PROTOSS ) ) );
    }

    @Test
    public void theSummaryNamesArchonGamesOnlyIfThereAreSome() {
        final List< LarvaAggregationGameRecord > records = new ArrayList<>();
        records.add( zerg( true, LONG ) );
        records.add( archon( true, LONG, team( "1+2", "A + B" ), null ) );
        records.add( archon( false, LONG, player( "z", "Z" ), null ) );
        assertEquals( "selected 3 · eligible 1 · excluded: archon 2, not 1v1 0, non-ladder 0, < 4 min 0, no Zerg 0, failed to parse 0",
                summarize( records, ZERG_LADDER ).toText() );
        assertEquals( "selected 3 · eligible 1 · excluded: not archon 1, < 4 min 0, no Zerg team 1, failed to parse 0",
                summarize( records, options( LarvaGameKindFilter.ARCHON, LarvaRace.ZERG ) ).toText() );
    }

    @Test
    public void emptySummaryIsAllZero() {
        final LarvaFilterSummary s = new LarvaFilterSummary.Builder().build();
        assertEquals( 0, s.getSelected() );
        assertEquals( "selected 0 · eligible 0 · excluded: not 1v1 0, non-ladder 0, < 4 min 0, no Zerg 0, failed to parse 0",
                s.toText() );
    }

    @Test( expected = IllegalArgumentException.class )
    public void summaryRejectsNullResult() {
        new LarvaFilterSummary.Builder().add( null );
    }

    @Test
    public void labelsAreDefined() {
        for ( final LarvaEligibility e : LarvaEligibility.values() )
            assertEquals( true, e.getLabel().length() > 0 );
        assertEquals( "no player of the target races", LarvaEligibility.NO_TARGET_RACE.getLabel() );
    }
}
