package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import io.github.minetonight.larvasecondslostextmod.resources.ResourceBankLevel;
import io.github.minetonight.larvasecondslostextmod.resources.ResourceKind;
import io.github.minetonight.larvasecondslostextmod.resources.ResourceSample;
import io.github.minetonight.larvasecondslostextmod.resources.SpendingQuotient;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

/** Epic 24 (E24-S06): the lanes of a player: titles, SQ per kind, segment times and the hover text (window time and bank). */
public class LarvaResourceLanesModelBuilderTest {

    private static final LarvaRater PLAT_2 = LarvaRater.ofEuropeMmr( 3450, "this player's 3,450 MMR (Platinum 2, Europe)" );

    /** One sample per game minute (1344 loops): banks 50, 800 (700 + 100), 2,500 (all minerals), then the end. */
    private static final List< ResourceSample > SAMPLES = Arrays.asList( new ResourceSample( 1, 50, 0, 0, 0 ),
            new ResourceSample( 1344, 700, 100, 900, 200 ), new ResourceSample( 2688, 2500, 0, 1000, 300 ), new ResourceSample( 4032, 0, 0, 0, 0 ) );

    @Test
    public void threeLanesInTheMaintainersOrderWithTheirSq() {
        final SpendingQuotient sq = SpendingQuotient.of( SAMPLES, 5000 );
        final LarvaResourceLanesModel model = LarvaResourceLanesModelBuilder.build( "P", SAMPLES, sq, LarvaMatchupBucket.ZVT, 0, PLAT_2 );
        assertEquals( "P", model.playerName );
        assertEquals( 3, model.lanes.size() );
        final String[] titles = { "Resources available", "Minerals available", "Gas available" };
        for ( int i = 0; i < 3; i++ ) {
            final LarvaResourceLanesModel.Lane lane = model.lanes.get( i );
            assertEquals( ResourceKind.values()[ i ], lane.kind );
            assertEquals( titles[ i ], lane.title );
            assertEquals( sq.get( lane.kind ), lane.sq );
            assertFalse( lane.isRanked() ); // a game under 4:00 is not ranked (OQ-5)
            assertEquals( titles[ i ] + " (" + lane.sq + " SQ)", lane.labelText() );
        }
    }

    /**
     * Epic 24 (S09): from 4:00 on, each SQ is ranked against the player's matchup (the tests read larva-sq-bands-fixture.properties);
     * a key that failed the rule (sqgas.ZVZ) leaves its lane with the SQ alone.
     */
    @Test
    public void fromFourMinutesEachSqIsRankedInTheMatchup() {
        final SpendingQuotient sq = SpendingQuotient.of( SAMPLES, 5000 );
        assertEquals( Integer.valueOf( 133 ), sq.get( ResourceKind.GAS ) ); // a small gas bank on a good gas income
        final int fourMinutes = LarvaSqBenchmarkRatingFormatter.RANKED_FROM_LOOP;
        final LarvaResourceLanesModel.Lane gas = LarvaResourceLanesModelBuilder.build( "P", SAMPLES, sq, LarvaMatchupBucket.ZVT, fourMinutes, PLAT_2 ).lanes
                .get( 2 );
        assertTrue( gas.isRanked() );
        assertEquals( LarvaMmrRating.rank( "sq.sqgas.ZVT", Double.valueOf( 133 ), PLAT_2 ).getText(), gas.ranking.getText() );
        assertEquals( LarvaRanking.Direction.UP, gas.ranking.getDirection() );
        assertEquals( "Gas available (133 SQ) " + gas.ranking.getText(), gas.labelText() );
        final LarvaResourceLanesModel zvz = LarvaResourceLanesModelBuilder.build( "P", SAMPLES, sq, LarvaMatchupBucket.ZVZ, fourMinutes, PLAT_2 );
        assertEquals( LarvaMmrRating.rank( "sq.sqminerals.ZVZ", Double.valueOf( zvz.lanes.get( 1 ).sq.intValue() ), PLAT_2 ).getText(),
                zvz.lanes.get( 1 ).ranking.getText() );
        assertFalse( zvz.lanes.get( 2 ).isRanked() );
        assertEquals( "Gas available (133 SQ)", zvz.lanes.get( 2 ).labelText() );
        assertFalse( LarvaResourceLanesModelBuilder.build( "P", SAMPLES, sq, LarvaMatchupBucket.ZVT, fourMinutes - 1, PLAT_2 ).lanes.get( 2 ).isRanked() );
        assertFalse( LarvaResourceLanesModelBuilder.build( "P", SAMPLES, sq, LarvaMatchupBucket.ALL, fourMinutes, PLAT_2 ).lanes.get( 2 ).isRanked() );
    }

    @Test
    public void segmentsCarryTheirGameClockTimesAndAHoverPerSampleWindow() {
        final LarvaResourceLanesModel model = LarvaResourceLanesModelBuilder.build( "P", SAMPLES, null, null, 0, PLAT_2 );
        final List< LarvaResourceLanesModel.Segment > total = model.lanes.get( 0 ).segments;
        assertEquals( 3, total.size() );
        assertEquals( LarvaGameClock.loopToMs( 1 ), total.get( 0 ).startMs );
        assertEquals( 60000L, total.get( 0 ).endMs ); // 1,344 loops: one game clock minute
        assertEquals( ResourceBankLevel.EMPTY, total.get( 0 ).level );
        assertEquals( Collections.singletonList( "<html><b>Resources</b> 0:00–1:00<br/>50 resources: 50 minerals, 0 gas</html>" ),
                tooltips( total.get( 0 ) ) );
        assertEquals( Collections.singletonList( "<html><b>Resources</b> 1:00–2:00<br/>800 resources: 700 minerals, 100 gas</html>" ),
                tooltips( total.get( 1 ) ) );
        assertEquals( Collections.singletonList( "<html><b>Resources</b> 2:00–3:00<br/>2,500 resources: 2,500 minerals, 0 gas</html>" ),
                tooltips( total.get( 2 ) ) );
        // the gas bank stays under 300: one segment, still one hover per sample window with that moment's bank
        final LarvaResourceLanesModel.Segment gas = model.lanes.get( 2 ).segments.get( 0 );
        assertEquals( 1, model.lanes.get( 2 ).segments.size() );
        assertEquals( Arrays.asList( "<html><b>Gas</b> 0:00–1:00<br/>0 gas</html>", "<html><b>Gas</b> 1:00–2:00<br/>100 gas</html>",
                "<html><b>Gas</b> 2:00–3:00<br/>0 gas</html>" ), tooltips( gas ) );
        assertEquals( 60000L, gas.hovers.get( 1 ).startMs );
        assertEquals( 120000L, gas.hovers.get( 1 ).endMs );
        assertEquals( null, model.lanes.get( 0 ).sq ); // no SQ given: the label is the title alone
        assertEquals( "Resources available", model.lanes.get( 0 ).labelText() );
    }

    private static List< String > tooltips( final LarvaResourceLanesModel.Segment segment ) {
        final List< String > tooltips = new ArrayList<>();
        for ( final LarvaResourceLanesModel.Hover hover : segment.hovers )
            tooltips.add( hover.tooltip );
        return tooltips;
    }
}
