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

    private static final LarvaRater PLAT_2 = LarvaRater.ofEuropeMmr( 3450, "this player's 3,450 MMR (Platinum 2, Europe)" );

    /** Epic 27, S13: the rank is the curve {@code larva.<metric>.<phase>} at the player's level, where the band file rates the key. */
    @Test
    public void ranksComeFromTheCurveOfTheMetricAndPhase() {
        final LarvaPhaseBenchmarkRatingFormatter formatter = new LarvaPhaseBenchmarkRatingFormatter();
        assertEquals( LarvaMmrRating.rank( "larva.spawned.MID", Double.valueOf( 7.0d ), PLAT_2 ).getText(),
                formatter.rankSpawnedLarva( LarvaGamePhase.MID, Double.valueOf( 7.0d ), PLAT_2 ).getText() );
        assertEquals( LarvaMmrRating.rank( "larva.missed.LATE", Double.valueOf( 2.0d ), PLAT_2 ).getText(),
                formatter.rankMissedLarva( LarvaGamePhase.LATE, Double.valueOf( 2.0d ), PLAT_2 ).getText() );
        assertTrue( formatter.formatSpawnedLarvaRanking( LarvaGamePhase.MID, Double.valueOf( 7.0d ) ).startsWith( "like " ) );
    }

    /** No band for the key (spawned Early in the fixture), no value or no rater: n/a. */
    @Test
    public void withoutBandValueOrRaterTheRankIsNotAvailable() {
        final LarvaPhaseBenchmarkRatingFormatter formatter = new LarvaPhaseBenchmarkRatingFormatter();
        assertEquals( "n/a", formatter.rankSpawnedLarva( LarvaGamePhase.EARLY, Double.valueOf( 7.0d ), PLAT_2 ).getText() );
        assertEquals( "n/a", formatter.rankSpawnedLarva( LarvaGamePhase.MID, null, PLAT_2 ).getText() );
        assertEquals( "n/a", formatter.rankSpawnedLarva( LarvaGamePhase.MID, Double.valueOf( 7.0d ), LarvaRater.UNRANKED ).getText() );
    }

    /** Epic 30: the Zerg production capacity is ranked by its distance from the pros' median, over or under alike. */
    @Test
    public void capacityIsRankedByItsDistanceFromTheTarget() {
        assertEquals( 50.0d, LarvaPhaseBenchmarkRatingFormatter.capacityDistance( 0.94d, 990.0d ), 1e-9 );
        assertEquals( 50.0d, LarvaPhaseBenchmarkRatingFormatter.capacityDistance( 1.04d, 990.0d ), 1e-9 );
        assertEquals( 0.0d, LarvaPhaseBenchmarkRatingFormatter.capacityDistance( 0.99d, 990.0d ), 1e-9 );
        final Properties properties = new Properties();
        properties.setProperty( "capacitydist.EARLY", "silver:100,dia:60,pro:30" );
        properties.setProperty( "capacitytarget.EARLY", "990" );
        assertTrue( LarvaPhaseBenchmarkRatingFormatter.hasCapacityBands( LarvaPhaseBenchmarkRatingFormatter.parse( properties ) ) );
        assertEquals( Double.valueOf( 990.0d ), LarvaPhaseBenchmarkRatingFormatter.parseTargets( properties ).get( "capacitytarget.EARLY" ) );
        assertFalse( LarvaPhaseBenchmarkRatingFormatter.hasCapacityBands( parse( "gap.MID", "silver:400,pro:200" ) ) );
        assertEquals( "n/a", new LarvaPhaseBenchmarkRatingFormatter().rankProductionCapacity( LarvaGamePhase.EARLY, null, LarvaRater.LEVEL_ONLY ).getText() );
    }

    @Test( expected = IllegalArgumentException.class )
    public void aCapacityTargetNeedsItsBand() {
        final Properties properties = new Properties();
        properties.setProperty( "capacitytarget.MID", "960" );
        LarvaPhaseBenchmarkRatingFormatter.parseTargets( properties );
    }

    @Test( expected = IllegalArgumentException.class )
    public void aCapacityBandNeedsItsTarget() {
        final Properties properties = new Properties();
        properties.setProperty( "capacitydist.MID", "silver:100,pro:30" );
        LarvaPhaseBenchmarkRatingFormatter.parseTargets( properties );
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

    /** Epic 22: the spending gap is rated lower-is-better (loops); no band in Early reads n/a. */
    @Test
    public void spendingGapIsLowerIsBetterInLoops() {
        final LarvaPhaseBenchmarkRatingFormatter formatter = new LarvaPhaseBenchmarkRatingFormatter();
        final LarvaMmrCurves.Curve curve = LarvaMmrCurves.get().curve( "larva.gap.MID" );
        assertFalse( curve.higherIsBetter );
        final LarvaRanking fast = formatter.rankSpendingGap( LarvaGamePhase.MID, Double.valueOf( 100 ), PLAT_2 );
        assertEquals( LarvaRanking.Direction.UP, fast.getDirection() );
        assertEquals( LarvaRanking.Direction.DOWN, formatter.rankSpendingGap( LarvaGamePhase.MID, Double.valueOf( 900 ), PLAT_2 ).getDirection() );
        assertEquals( "n/a", formatter.rankSpendingGap( LarvaGamePhase.EARLY, Double.valueOf( 300 ), PLAT_2 ).getText() );
        assertEquals( "n/a", formatter.rankSpendingGap( LarvaGamePhase.MID, null, PLAT_2 ).getText() );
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
