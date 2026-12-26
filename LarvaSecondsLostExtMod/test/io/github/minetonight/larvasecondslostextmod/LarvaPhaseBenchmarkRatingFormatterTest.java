package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Properties;

import org.junit.Test;

/** Band file of the phase table rankings (written by benchmark-data/tools/benchmark_bands.py). */
public class LarvaPhaseBenchmarkRatingFormatterTest {

    private static Map< String, LarvaPhaseBenchmarkRatingFormatter.Bands > parse( final String key, final String value ) {
        final Properties properties = new Properties();
        properties.setProperty( key, value );
        return LarvaPhaseBenchmarkRatingFormatter.parse( properties );
    }

    /** Tests see the fixture bands (test/resources/larva-benchmark-bands-fixture.properties), copied ahead of the generated file. */
    @Test
    public void bandsLoadFromTheClasspath() {
        assertTrue( LarvaPhaseBenchmarkRatingFormatter.hasBands() );
    }

    /** The generated band file in src (packaged into the module) is valid. */
    @Test
    public void theGeneratedBandFileIsValid() throws IOException {
        final Properties properties = new Properties();
        try ( final InputStream in = new FileInputStream( "src/io/github/minetonight/larvasecondslostextmod/" + LarvaPhaseBenchmarkRatingFormatter.BANDS_RESOURCE ) ) {
            properties.load( in );
        }
        assertFalse( LarvaPhaseBenchmarkRatingFormatter.parse( properties ).isEmpty() );
    }

    @Test
    public void tiersAreRatedFromTheWeakestUp() {
        final LarvaPhaseBenchmarkRatingFormatter.Bands bands = parse( "spawned.MID", "gold:4.0,plat:5.0,pro:6.0" ).get( "spawned.MID" );
        final LarvaPhaseBenchmarkRatingFormatter formatter = new LarvaPhaseBenchmarkRatingFormatter();
        assertEquals( "top 100% gold", formatter.formatRanking( bands, Double.valueOf( 3.0d ), true ) );
        assertEquals( "top 55% gold", formatter.formatRanking( bands, Double.valueOf( 4.5d ), true ) );
        assertEquals( "top 100% plat", formatter.formatRanking( bands, Double.valueOf( 5.0d ), true ) );
        assertEquals( "top 5% pro", formatter.formatRanking( bands, Double.valueOf( 9.0d ), true ) );
        assertEquals( "n/a", formatter.formatRanking( null, Double.valueOf( 5.0d ), true ) );
    }

    @Test
    public void lowerIsBetterForMissedLarva() {
        final LarvaPhaseBenchmarkRatingFormatter.Bands bands = parse( "missed.LATE", "silver:3.0,GM:1.0" ).get( "missed.LATE" );
        assertEquals( "top 55% silver", new LarvaPhaseBenchmarkRatingFormatter().formatRanking( bands, Double.valueOf( 2.0d ), false ) );
    }

    /** Epic 30 (4.7): the Zerg production capacity is ranked by its distance from the pro median, over or under alike. */
    @Test
    public void capacityIsRankedByItsDistanceFromTheTarget() {
        final Properties properties = new Properties();
        properties.setProperty( "capacitydist.EARLY", "silver:100,dia:60,pro:30" );
        properties.setProperty( "capacitytarget.EARLY", "990" );
        final Map< String, LarvaPhaseBenchmarkRatingFormatter.Bands > bands = LarvaPhaseBenchmarkRatingFormatter.parse( properties );
        final Map< String, Double > targets = LarvaPhaseBenchmarkRatingFormatter.parseTargets( properties );
        assertTrue( LarvaPhaseBenchmarkRatingFormatter.hasCapacityBands( bands ) );
        final LarvaRanking under = LarvaPhaseBenchmarkRatingFormatter.rankProductionCapacity( bands, targets, LarvaGamePhase.EARLY, Double.valueOf( 0.94d ) );
        final LarvaRanking over = LarvaPhaseBenchmarkRatingFormatter.rankProductionCapacity( bands, targets, LarvaGamePhase.EARLY, Double.valueOf( 1.04d ) );
        assertEquals( under.getText(), over.getText() ); // 50 per mille from the target both
        assertEquals( "top 5% pro", LarvaPhaseBenchmarkRatingFormatter
                .rankProductionCapacity( bands, targets, LarvaGamePhase.EARLY, Double.valueOf( 0.99d ) ).getText() );
        assertEquals( "top 100% silver", LarvaPhaseBenchmarkRatingFormatter
                .rankProductionCapacity( bands, targets, LarvaGamePhase.EARLY, Double.valueOf( 0.70d ) ).getText() );
        assertEquals( "n/a", LarvaPhaseBenchmarkRatingFormatter.rankProductionCapacity( bands, targets, LarvaGamePhase.MID, Double.valueOf( 0.99d ) )
                .getText() );
        assertEquals( "n/a", LarvaPhaseBenchmarkRatingFormatter.rankProductionCapacity( bands, targets, LarvaGamePhase.EARLY, null ).getText() );
        assertFalse( LarvaPhaseBenchmarkRatingFormatter.hasCapacityBands( parse( "gap.MID", "silver:400,pro:200" ) ) );
    }

    @Test( expected = IllegalArgumentException.class )
    public void aCapacityBandNeedsItsTarget() {
        parse( "capacitydist.MID", "silver:100,pro:30" );
    }

    /** Without a capacity band the tables keep 11 rows; with one, the capacity ranking follows the capacity row. */
    @Test
    public void capacityRankingRowFollowsTheCapacityRow() {
        assertEquals( 11, LarvaPhaseTableViewModels.rowLabels( false ).length );
        final String[] labels = LarvaPhaseTableViewModels.rowLabels( true );
        assertEquals( 12, labels.length );
        assertEquals( LarvaPhaseTableViewModels.PRODUCTION_CAPACITY, labels[ 10 ] );
        assertEquals( LarvaPhaseTableViewModels.CAPACITY_RANKING, labels[ 11 ] );
        final String[] multi = LarvaMultiAnalysisViewModelBuilder.phaseRowLabels( true );
        assertEquals( "Avg phase end [m:ss]", multi[ 0 ] );
        assertEquals( LarvaPhaseTableViewModels.CAPACITY_RANKING, multi[ 11 ] );
        assertEquals( "Phase span", LarvaPhaseTableViewModels.rowLabels( true )[ 0 ] );
    }

    @Test( expected = IllegalArgumentException.class )
    public void startsOutOfOrderAreRejected() {
        parse( "spawned.LATE", "gold:4.0,plat:3.9" );
    }

    @Test( expected = IllegalArgumentException.class )
    public void oneTierIsNotABand() {
        parse( "missed.MID", "gold:2.0" );
    }

    @Test( expected = IllegalArgumentException.class )
    public void unknownPhasesAreRejected() {
        parse( "missed.LATER", "gold:2.0,plat:1.0" );
    }

    /** Epic 22: the spending gap is rated lower-is-better from the fixture's gap.MID (loops); no band in Early reads n/a. */
    @Test
    public void spendingGapIsLowerIsBetterInLoops() {
        final LarvaPhaseBenchmarkRatingFormatter formatter = new LarvaPhaseBenchmarkRatingFormatter();
        assertEquals( "top 100% silver", formatter.rankSpendingGap( LarvaGamePhase.MID, Double.valueOf( 600 ) ).getText() );
        assertEquals( "top 5% pro", formatter.rankSpendingGap( LarvaGamePhase.MID, Double.valueOf( 100 ) ).getText() );
        assertTrue( formatter.rankSpendingGap( LarvaGamePhase.MID, Double.valueOf( 300 ) ).getText().endsWith( "dia" ) );
        assertEquals( "n/a", formatter.rankSpendingGap( LarvaGamePhase.EARLY, Double.valueOf( 300 ) ).getText() );
        assertEquals( "n/a", formatter.rankSpendingGap( LarvaGamePhase.MID, null ).getText() );
    }

    /** The parser accepts the Epic 22 keys (gap and wait) next to spawned and missed. */
    @Test
    public void gapAndWaitKeysAreAccepted() {
        assertEquals( 1, parse( "gap.LATE", "gold:500,pro:200" ).size() );
        assertEquals( 1, parse( "wait.MID", "gold:500,pro:200" ).size() );
    }

    @Test( expected = IllegalArgumentException.class )
    public void unknownMetricsAreRejected() {
        parse( "rhythm.MID", "gold:2.0,plat:1.0" );
    }
}
