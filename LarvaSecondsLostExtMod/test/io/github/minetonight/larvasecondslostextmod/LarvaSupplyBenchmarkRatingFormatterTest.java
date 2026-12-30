package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Map;
import java.util.Properties;

import org.junit.Test;

/**
 * The Supply Management rank: since 5.0 (Epic 27, S13) the curve {@code supply.<band key>} of the share per mille at the player's level;
 * the fixture bands (test/resources/larva-supply-bands-fixture.properties) decide the rated buckets.
 */
public class LarvaSupplyBenchmarkRatingFormatterTest {

    private static final LarvaRater PLAT_2 = LarvaRater.ofEuropeMmr( 3450, "this player's 3,450 MMR (Platinum 2, Europe)" );

    private final LarvaSupplyBenchmarkRatingFormatter formatter = new LarvaSupplyBenchmarkRatingFormatter();

    private LarvaRanking rank( final LarvaMatchupBucket bucket, final int preventive, final int blockEnding, final int blocks ) {
        return formatter.rank( bucket, preventive, blockEnding, blocks, PLAT_2 );
    }

    @Test
    public void theShareIsRankedPerMilleOnTheCurveOfItsBucket() {
        assertEquals( LarvaMmrRating.rank( "supply.PREVENTIVE_OVERLORDS.ALL", Double.valueOf( 500 ), PLAT_2 ).getText(),
                rank( LarvaMatchupBucket.ALL, 1, 2, 2 ).getText() );
        assertEquals( LarvaMmrRating.rank( "supply.PREVENTIVE_OVERLORDS.ZVP", Double.valueOf( 650 ), PLAT_2 ).getText(),
                rank( LarvaMatchupBucket.ZVP, 13, 20, 9 ).getText() );
        assertEquals( LarvaRanking.Direction.UP, rank( LarvaMatchupBucket.ALL, 4, 4, 3 ).getDirection() );
        assertEquals( LarvaRanking.Direction.DOWN, rank( LarvaMatchupBucket.ALL, 0, 3, 3 ).getDirection() );
    }

    @Test
    public void noBlocksAndNoOverlordsHaveTheirOwnTexts() {
        assertEquals( LarvaSupplyBenchmarkRatingFormatter.NO_BLOCKS, rank( LarvaMatchupBucket.ALL, 0, 0, 0 ).getText() );
        assertEquals( LarvaStatFormat.NOT_AVAILABLE, rank( LarvaMatchupBucket.ALL, 0, 0, 2 ).getText() );
    }

    @Test
    public void unratedBucketsAndRatersAreNotAvailable() {
        assertEquals( LarvaStatFormat.NOT_AVAILABLE, rank( null, 1, 2, 2 ).getText() );
        assertEquals( LarvaStatFormat.NOT_AVAILABLE, rank( LarvaMatchupBucket.TVZ, 1, 2, 2 ).getText() ); // no TvZ band in the fixture
        assertEquals( LarvaStatFormat.NOT_AVAILABLE, formatter.rank( LarvaMatchupBucket.ALL, 1, 2, 2, LarvaRater.UNRANKED ).getText() );
    }

    @Test
    public void shareText() {
        assertEquals( "67%", LarvaSupplyBenchmarkRatingFormatter.formatShare( 2, 3 ) );
        assertEquals( LarvaStatFormat.NOT_AVAILABLE, LarvaSupplyBenchmarkRatingFormatter.formatShare( 0, 0 ) );
    }

    @Test
    public void terranAndProtossKeysAreRead() {
        final Properties properties = new Properties();
        properties.setProperty( "PREVENTIVE_DEPOTS.TVZ", "silver:200,pro:700" );
        properties.setProperty( "PREVENTIVE_PYLONS.PVZ", "silver:250,pro:650" );
        properties.setProperty( "PREVENTIVE_PYLONS.PVT", "silver:300,pro:600" ); // Epic 24
        final Map< LarvaMatchupBucket, String > bands = LarvaSupplyBenchmarkRatingFormatter.parse( properties );
        assertEquals( 3, bands.size() );
        assertEquals( "PREVENTIVE_PYLONS.PVT", bands.get( LarvaMatchupBucket.PVT ) );
        assertEquals( "PREVENTIVE_DEPOTS.TVZ", bands.get( LarvaMatchupBucket.TVZ ) );
    }

    @Test( expected = IllegalArgumentException.class )
    public void aKeyOfAnotherMetricIsRejected() {
        final Properties properties = new Properties();
        properties.setProperty( "SPAWNED.ALL", "silver:1,gold:2" );
        LarvaSupplyBenchmarkRatingFormatter.parse( properties );
    }

    @Test( expected = IllegalArgumentException.class )
    public void tiersThatDoNotImproveAreRejected() {
        final Properties properties = new Properties();
        properties.setProperty( "PREVENTIVE_OVERLORDS.ALL", "silver:400,gold:300" );
        LarvaSupplyBenchmarkRatingFormatter.parse( properties );
    }

    @Test
    public void theFixtureAndTheGeneratedBandFileLoad() throws Exception {
        assertTrue( LarvaSupplyBenchmarkRatingFormatter.hasBands() );
        final Properties generated = new Properties();
        try ( InputStream in = Files.newInputStream( Paths.get( "src/io/github/minetonight/larvasecondslostextmod/larva-supply-bands.properties" ) ) ) {
            generated.load( in );
        }
        // the four Zerg buckets, TvZ and PvZ (epic 23, E23-S20), and of the new matchups only TvT, which passes the rule (Epic 24, S04)
        final Map< LarvaMatchupBucket, String > bands = LarvaSupplyBenchmarkRatingFormatter.parse( generated );
        assertEquals( 7, bands.size() );
        assertTrue( bands.containsKey( LarvaMatchupBucket.TVZ ) && bands.containsKey( LarvaMatchupBucket.PVZ ) );
        assertTrue( bands.containsKey( LarvaMatchupBucket.TVT ) );
    }
}
