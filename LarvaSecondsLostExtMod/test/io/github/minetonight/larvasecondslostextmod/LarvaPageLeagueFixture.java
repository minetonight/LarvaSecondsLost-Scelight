package io.github.minetonight.larvasecondslostextmod;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** A small analysis report for the page league tests (Epic 27, S15): Zerg "Alpha" with a full phase table. Not a test class itself. */
final class LarvaPageLeagueFixture {

    static final String PLAYER = "Alpha";

    private LarvaPageLeagueFixture() {
    }

    /** @return a custom game: the player has no MMR */
    static LarvaAnalysisReport customGame() {
        return report( Collections.< String, LarvaPlayerMmr >emptyMap() );
    }

    /** @return a ladder game: the player has a 3,450 MMR on Europe */
    static LarvaAnalysisReport ladderGame() {
        final Map< String, LarvaPlayerMmr > mmr = new LinkedHashMap<>();
        mmr.put( PLAYER, LarvaPlayerMmr.of( Integer.valueOf( 3450 ), Integer.valueOf( 2 ), LarvaLeagueLimits.get() ) );
        return report( mmr );
    }

    /** @return the summary of a report, its timeline model built as the analysis builds it */
    static LarvaReplayPageSummary summaryOf( final LarvaAnalysisReport report ) {
        return new LarvaReplayPageSummary( null, "mode", null, 0L, 0L, report ).rerated();
    }

    /** @return every cell tooltip of the player's phase table in the summary's model */
    static String phaseTooltips( final LarvaReplayPageSummary summary ) {
        final LarvaTableViewModel table = LarvaPhaseTableViewModels.fromPlayerPhaseTable(
                summary.getTimelineModel().getPlayerPhaseTableMap().get( PLAYER ), null, summary.getLarvaAnalysisReport() );
        final StringBuilder all = new StringBuilder();
        for ( int row = 0; row < table.getRowCount(); row++ )
            for ( int column = 0; column < table.getColumnCount(); column++ )
                all.append( table.getCellTooltip( row, column ) ).append( '\n' );
        return all.toString();
    }

    private static LarvaAnalysisReport report( final Map< String, LarvaPlayerMmr > mmr ) {
        final List< HatcheryLarvaTimeline > none = Collections.emptyList();
        final Map< String, LarvaPlayerPhaseTable > tables = new LinkedHashMap<>();
        tables.put( PLAYER, LarvaPhaseTableRenderFixture.fullTable( PLAYER ) );
        final Map< String, LarvaRace > races = new LinkedHashMap<>();
        races.put( PLAYER, LarvaRace.ZERG );
        return new LarvaAnalysisReport( null, none, Collections.< HatcheryInjectTimeline >emptyList(), "",
                Collections.< HatcheryIdleInjectTimeline >emptyList(), "", 0d, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, false, 21000,
                null, tables, null, null, races, null, null, null, null, null, null, mmr );
    }
}
