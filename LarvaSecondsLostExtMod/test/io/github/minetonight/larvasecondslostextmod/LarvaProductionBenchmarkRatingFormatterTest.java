package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assume.assumeTrue;

import io.github.minetonight.larvasecondslostextmod.LarvaProductionBenchmarkRatingFormatter.Bands;
import io.github.minetonight.larvasecondslostextmod.LarvaProductionBenchmarkRatingFormatter.Metric;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

import org.junit.Test;

/** E23-S20: the T/P rankings from synthetic bands and the packaged file. */
public class LarvaProductionBenchmarkRatingFormatterTest {

    private static Bands bands() {
        final Properties properties = new Properties();
        properties.setProperty( "workerprod.TVZ.EARLY", "silver:600,dia:750,pro:900" );
        properties.setProperty( "mulewait.TVZ.MID", "silver:1000.0,dia:700.0,pro:400.0" );
        properties.setProperty( "capacitydist.PVZ.MID", "gold:800,dia:350,pro:150" );
        properties.setProperty( "capacitytarget.PVZ.MID", "1000" );
        properties.setProperty( "third.TVZ.GAME", "silver:8400.0,masters:6070.0,pro:4380.0" );
        properties.setProperty( "army8.PVZ.GAME", "silver:14.5,plat:36.0,pro:50.0" );
        properties.setProperty( "workerprod.TVT.EARLY", "silver:500,dia:700,pro:850" ); // Epic 24: every T/P matchup
        properties.setProperty( "chronowait.PVP.MID", "silver:900.0,pro:300.0" );
        return LarvaProductionBenchmarkRatingFormatter.parse( properties );
    }

    /** Epic 24 (3.2): keys of the new matchups are read and rank their own bucket only. */
    @Test
    public void everyTerranAndProtossMatchupHasItsOwnBands() {
        assertEquals( "top 100% dia", rank( Metric.WORKER_PRODUCTION, LarvaMatchupBucket.TVT, "EARLY", 0.70 ) );
        assertEquals( "n/a", rank( Metric.WORKER_PRODUCTION, LarvaMatchupBucket.TVP, "EARLY", 0.70 ) );
        assertTrue( rank( Metric.CHRONO_GAP, LarvaMatchupBucket.PVP, "MID", 300.0 ).endsWith( "pro" ) );
        assertEquals( "n/a", rank( Metric.CHRONO_GAP, LarvaMatchupBucket.PVT, "MID", 300.0 ) );
        assertEquals( "n/a", rank( Metric.CHRONO_GAP, null, "MID", 300.0 ) );
    }

    private static String rank( final Metric metric, final LarvaMatchupBucket bucket, final String window, final Double value ) {
        return LarvaProductionBenchmarkRatingFormatter.rank( bands(), metric, bucket, window, value ).getText();
    }

    @Test
    public void higherIsBetterSharesArePerMille() {
        assertEquals( "top 100% dia", rank( Metric.WORKER_PRODUCTION, LarvaMatchupBucket.TVZ, "EARLY", 0.75 ) );
        assertEquals( "top 45% pro", rank( Metric.WORKER_PRODUCTION, LarvaMatchupBucket.TVZ, "EARLY", 0.99 ) );
    }

    @Test
    public void lowerIsBetterWaitsAreLoops() {
        assertEquals( "top 100% dia", rank( Metric.MULE_GAP, LarvaMatchupBucket.TVZ, "MID", 700.0 ) );
        assertEquals( "top 100% pro", rank( Metric.MULE_GAP, LarvaMatchupBucket.TVZ, "MID", 400.0 ) );
    }

    @Test
    public void theThirdBaseIsLowerIsBetterLoopsTheArmySupplyHigherIsBetterSupply() {
        // pro starts at 4380 loops (3:15), masters at 6070 (4:31)
        assertTrue( rank( Metric.THIRD_TOWNHALL, LarvaMatchupBucket.TVZ, "GAME", 4300.0 ).endsWith( "pro" ) );
        assertTrue( rank( Metric.THIRD_TOWNHALL, LarvaMatchupBucket.TVZ, "GAME", 6000.0 ).endsWith( "masters" ) );
        assertTrue( rank( Metric.ARMY_SUPPLY_8, LarvaMatchupBucket.PVZ, "GAME", 50.5 ).endsWith( "pro" ) );
        assertTrue( rank( Metric.ARMY_SUPPLY_8, LarvaMatchupBucket.PVZ, "GAME", 37.0 ).endsWith( "plat" ) );
        assertEquals( "n/a", rank( Metric.ARMY_SUPPLY_8, LarvaMatchupBucket.PVZ, "EARLY", 37.0 ) );
    }

    @Test
    public void belowTheWeakestTierCountsAsIt() {
        final LarvaRanking ranking = LarvaProductionBenchmarkRatingFormatter.rank( bands(), Metric.MULE_GAP, LarvaMatchupBucket.TVZ, "MID", 2000.0 );
        assertEquals( "top 100% silver", ranking.getText() );
        assertFalse( ranking.hasLabel() );
    }

    @Test
    public void capacityIsRankedByItsDistanceFromTheProMedian() {
        // target 1000 per mille: 0.9 and 1.1 are both 100 away, inside the pro tier; 1.5 is 500 away, between gold and dia
        assertEquals( rank( Metric.CAPACITY_DISTANCE, LarvaMatchupBucket.PVZ, "MID", 0.9 ), rank( Metric.CAPACITY_DISTANCE, LarvaMatchupBucket.PVZ,
                "MID", 1.1 ) );
        assertTrue( rank( Metric.CAPACITY_DISTANCE, LarvaMatchupBucket.PVZ, "MID", 0.9 ).endsWith( "pro" ) );
        assertTrue( rank( Metric.CAPACITY_DISTANCE, LarvaMatchupBucket.PVZ, "MID", 1.5 ).endsWith( "gold" ) );
    }

    @Test
    public void missingBandOrValueIsNotAvailable() {
        assertEquals( "n/a", rank( Metric.WORKER_PRODUCTION, LarvaMatchupBucket.TVZ, "LATE", 0.5 ) );
        assertEquals( "n/a", rank( Metric.WORKER_PRODUCTION, LarvaMatchupBucket.PVZ, "EARLY", 0.5 ) );
        assertEquals( "n/a", rank( Metric.WORKER_PRODUCTION, LarvaMatchupBucket.TVZ, "EARLY", null ) );
        assertEquals( "n/a", rank( Metric.WORKER_PRODUCTION, null, "EARLY", 0.5 ) );
    }

    @Test( expected = IllegalArgumentException.class )
    public void unknownMetricIsRejected() {
        final Properties properties = new Properties();
        properties.setProperty( "larvagen.TVZ.EARLY", "silver:1,pro:2" );
        LarvaProductionBenchmarkRatingFormatter.parse( properties );
    }

    @Test( expected = IllegalArgumentException.class )
    public void capacityWithoutTargetIsRejected() {
        final Properties properties = new Properties();
        properties.setProperty( "capacitydist.TVZ.EARLY", "silver:200,pro:50" );
        LarvaProductionBenchmarkRatingFormatter.parse( properties );
    }

    @Test
    public void bandFileHoldsTheRatedSet() {
        // the tests read test/resources/larva-production-bands-fixture.properties, which has the keys of the packaged file
        assertTrue( LarvaProductionBenchmarkRatingFormatter.hasBands() );
        final LarvaProductionBenchmarkRatingFormatter formatter = new LarvaProductionBenchmarkRatingFormatter();
        assertTrue( formatter.isRated( Metric.WORKER_PRODUCTION, LarvaMatchupBucket.TVZ, LarvaProductionBenchmarkRatingFormatter.TO6MIN ) );
        assertTrue( formatter.isRated( Metric.ARMY_PRODUCTION, LarvaMatchupBucket.PVZ, LarvaProductionBenchmarkRatingFormatter.GAME ) );
        assertTrue( formatter.isRated( Metric.MULE_GAP, LarvaMatchupBucket.TVZ, "EARLY" ) );
        assertTrue( formatter.isRated( Metric.CHRONO_GAP, LarvaMatchupBucket.PVZ, "MID" ) );
        assertFalse( formatter.isRated( Metric.WORKER_PRODUCTION, LarvaMatchupBucket.TVZ, "LATE" ) );
        assertFalse( formatter.isRated( Metric.MULE_GAP, LarvaMatchupBucket.PVZ, "EARLY" ) );
        assertTrue( formatter.isRatedInAnyPhase( Metric.CAPACITY_DISTANCE, LarvaMatchupBucket.PVZ ) );
        assertFalse( formatter.isRatedInAnyPhase( Metric.REACTOR_SLOTS, LarvaMatchupBucket.PVZ ) );
    }

    @Test
    public void packagedFileParsesAndHasTheFixturesKeys() throws IOException {
        final File packaged = new File( "src/io/github/minetonight/larvasecondslostextmod/" + LarvaProductionBenchmarkRatingFormatter.BANDS_RESOURCE );
        final File fixture = new File( "test/resources/larva-production-bands-fixture.properties" );
        assumeTrue( "run from the module folder", packaged.isFile() && fixture.isFile() );
        final Properties packagedProperties = load( packaged );
        LarvaProductionBenchmarkRatingFormatter.parse( packagedProperties );
        assertEquals( load( fixture ).stringPropertyNames(), packagedProperties.stringPropertyNames() );
    }

    private static Properties load( final File file ) throws IOException {
        final Properties properties = new Properties();
        try ( final InputStream in = new FileInputStream( file ) ) {
            properties.load( in );
        }
        return properties;
    }
}
