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

/**
 * Milestone rankings: since 5.0 (Epic 27, S13) from the MMR curve {@code milestone.<milestone>.<bucket>}, lower loops better; the band
 * file still decides which keys are rated (n/a without a band, a curve or a time). The band file is still validated as it loads.
 */
public class LarvaMilestoneBenchmarkRatingFormatterTest {

    private static LarvaBenchmarkTiers tiers( final String key, final String value ) {
        final Properties properties = new Properties();
        properties.setProperty( key, value );
        return LarvaMilestoneBenchmarkRatingFormatter.parse( properties ).get( key );
    }

    private static final LarvaRater PLAT_2 = LarvaRater.ofEuropeMmr( 3450, "this player's 3,450 MMR (Platinum 2, Europe)" );

    private static final LarvaMilestoneBenchmarkRatingFormatter FORMATTER = new LarvaMilestoneBenchmarkRatingFormatter();

    /** The test classpath has the fixture bands and curves (COMPILE_TESTS), so this does not change with ant MILESTONE_BANDS or MMR_CURVES. */
    @Test
    public void formatGivesTheLevelOfTheMilestoneAndBucket() {
        assertTrue( LarvaMilestoneBenchmarkRatingFormatter.hasBands() );
        assertEquals( "like Diamond", FORMATTER.format( LarvaMilestone.SUPPLY_100, LarvaMatchupBucket.ALL, Integer.valueOf( 10000 ) ) );
        assertEquals( "like GM", FORMATTER.format( LarvaMilestone.SUPPLY_100, LarvaMatchupBucket.ALL, Integer.valueOf( 9000 ) ) );
    }

    @Test
    public void rankUsesTheCurveOfTheKeyAndThePlayersLevel() {
        final LarvaRanking ranking = FORMATTER.rank( LarvaMilestone.SUPPLY_100, LarvaMatchupBucket.ALL, Integer.valueOf( 9000 ), PLAT_2 );
        assertEquals( "▲ like GM", ranking.getText() );
        assertEquals( LarvaRanking.Direction.UP, ranking.getDirection() );
        assertEquals( LarvaMmrRating.rank( "milestone.SUPPLY_100.ZVT", Double.valueOf( 10000 ), PLAT_2 ).getText(),
                FORMATTER.rank( LarvaMilestone.SUPPLY_100, LarvaMatchupBucket.ZVT, Integer.valueOf( 10000 ), PLAT_2 ).getText() );
    }

    @Test
    public void noBandNoCurveOrNoTimeIsNotAvailable() {
        assertEquals( "n/a", FORMATTER.format( LarvaMilestone.DRONES_80, LarvaMatchupBucket.ZVZ, Integer.valueOf( 9000 ) ) ); // no band
        assertEquals( "n/a", FORMATTER.format( null, LarvaMatchupBucket.ALL, Integer.valueOf( 9000 ) ) );
        assertEquals( "n/a", FORMATTER.format( LarvaMilestone.SUPPLY_100, LarvaMatchupBucket.ALL, null ) );
        // S12 dropped the curve of 200 supply ZvZ (too few league starts); its band alone does not rate
        assertEquals( "n/a", FORMATTER.format( LarvaMilestone.SUPPLY_200, LarvaMatchupBucket.ZVZ, Integer.valueOf( 12800 ) ) );
        assertEquals( "n/a", FORMATTER.rank( LarvaMilestone.SUPPLY_100, LarvaMatchupBucket.ALL, Integer.valueOf( 9000 ), LarvaRater.UNRANKED )
                .getText() );
    }

    @Test
    public void thePackagedBandFileLoads() throws IOException {
        final Properties properties = new Properties();
        try ( final InputStream in = new FileInputStream( "src/io/github/minetonight/larvasecondslostextmod/" + LarvaMilestoneBenchmarkRatingFormatter.BANDS_RESOURCE ) ) {
            properties.load( in );
        }
        final Map< String, LarvaBenchmarkTiers > bands = LarvaMilestoneBenchmarkRatingFormatter.parse( properties );
        assertFalse( bands.isEmpty() );
        // 44 drones is rated in every league overall (F-2); a band file without it is broken
        assertTrue( bands.containsKey( "DRONES_44.ALL" ) );
    }

    @Test( expected = IllegalArgumentException.class )
    public void aLaterTierIsRejected() {
        tiers( "SUPPLY_100.ALL", "gold:9000,plat:9100" );
    }

    /** E20-S10: a milestone band may have one tier. */
    @Test
    public void oneTierIsAValidMilestoneBand() {
        assertEquals( 1, tiers( "DRONES_66.ZVZ", "GM/pro:9120" ).labels.length );
    }

    @Test( expected = IllegalArgumentException.class )
    public void anEmptyBandIsRejected() {
        tiers( "SUPPLY_100.ALL", "" );
    }

    @Test( expected = IllegalArgumentException.class )
    public void anUnknownMilestoneIsRejected() {
        tiers( "SUPPLY_120.ALL", "gold:9000,plat:8000" );
    }

    @Test( expected = IllegalArgumentException.class )
    public void anUnknownBucketIsRejected() {
        tiers( "SUPPLY_100.ZVX", "gold:9000,plat:8000" );
    }

    @Test( expected = IllegalArgumentException.class )
    public void aKeyWithoutBucketIsRejected() {
        tiers( "SUPPLY_100", "gold:9000,plat:8000" );
    }

    @Test( expected = IllegalArgumentException.class )
    public void aMalformedTierIsRejected() {
        tiers( "SUPPLY_100.ALL", "gold9000,plat:8000" );
    }

    /** E23-S12: the T/P band keys; the fixture bands have none, so a T/P milestone has no ranking here. */
    @Test
    public void terranAndProtossBandKeys() {
        assertEquals( "DRONES_44.TVZ", LarvaMilestoneBenchmarkRatingFormatter.key( LarvaMilestone.DRONES_44, LarvaMatchupBucket.TVZ ) );
        assertEquals( "DRONES_44.PVT", LarvaMilestoneBenchmarkRatingFormatter.key( LarvaMilestone.DRONES_44, LarvaMatchupBucket.PVT ) ); // Epic 24
        assertTrue( tiers( "SUPPLY_100.TVT", "dia:9000,pro:8000" ) != null );
        assertEquals( "SUPPLY_200.PVZ", LarvaMilestoneBenchmarkRatingFormatter.key( LarvaMilestone.SUPPLY_200, LarvaMatchupBucket.PVZ ) );
        assertTrue( tiers( "DRONES_44.PVZ", "dia:10800,pro:8720" ) != null );
        assertEquals( LarvaRanking.NOT_AVAILABLE.getText(), FORMATTER.format( LarvaMilestone.DRONES_44, LarvaMatchupBucket.TVZ, Integer.valueOf( 9000 ) ) );
    }
}
