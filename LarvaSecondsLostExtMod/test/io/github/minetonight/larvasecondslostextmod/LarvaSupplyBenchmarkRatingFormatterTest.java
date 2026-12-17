package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Map;
import java.util.Properties;

import org.junit.Test;

/** The fixture bands (test/resources/larva-supply-bands-fixture.properties): ALL silver 220, gold 330, ..., GM 630, pro 750. */
public class LarvaSupplyBenchmarkRatingFormatterTest {

    private final LarvaSupplyBenchmarkRatingFormatter formatter = new LarvaSupplyBenchmarkRatingFormatter();

    @Test
    public void aShareInsideTheBandsGetsATopPercentAndABoldLeague() {
        final LarvaRanking ranking = formatter.rank( LarvaMatchupBucket.ALL, 1, 2, 2 );
        // 500 per mille in dia (480 to 570): 22% of the way, top 80%
        assertEquals( "top 80% dia", ranking.getText() );
        assertTrue( ranking.hasLabel() );
        assertEquals( "dia", ranking.getText().substring( ranking.getLabelStart(), ranking.getLabelEnd() ) );
    }

    @Test
    public void theBestTierIsCappedAtTopFivePercent() {
        assertEquals( "top 5% pro", formatter.rank( LarvaMatchupBucket.ALL, 4, 4, 3 ).getText() );
    }

    @Test
    public void belowTheWeakestTierGivesAGoal() {
        final LarvaRanking ranking = formatter.rank( LarvaMatchupBucket.ALL, 0, 3, 3 );
        assertEquals( "aim for 22%", ranking.getText() );
        assertFalse( ranking.hasLabel() );
    }

    @Test
    public void noBlocksAndNoOverlordsHaveTheirOwnTexts() {
        assertEquals( LarvaSupplyBenchmarkRatingFormatter.NO_BLOCKS, formatter.rank( LarvaMatchupBucket.ALL, 0, 0, 0 ).getText() );
        assertEquals( LarvaStatFormat.NOT_AVAILABLE, formatter.rank( LarvaMatchupBucket.ALL, 0, 0, 2 ).getText() );
    }

    @Test
    public void mergedLabelsAndMatchupBuckets() {
        assertEquals( "top 50% masters/GM", formatter.rank( LarvaMatchupBucket.ZVP, 13, 20, 9 ).getText() );
        assertEquals( LarvaStatFormat.NOT_AVAILABLE, formatter.rank( null, 1, 2, 2 ).getText() );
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
        final java.util.Map< LarvaMatchupBucket, LarvaBenchmarkTiers > bands = LarvaSupplyBenchmarkRatingFormatter.parse( properties );
        assertEquals( 3, bands.size() );
        assertTrue( bands.containsKey( LarvaMatchupBucket.PVT ) );
        final LarvaRanking best = LarvaSupplyBenchmarkRatingFormatter.rankShare( bands.get( LarvaMatchupBucket.TVZ ), 1000 );
        assertEquals( "pro", best.getText().substring( best.getLabelStart(), best.getLabelEnd() ) );
        assertEquals( "aim for 25%", LarvaSupplyBenchmarkRatingFormatter.rankShare( bands.get( LarvaMatchupBucket.PVZ ), 100 ).getText() );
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
        final Map< LarvaMatchupBucket, LarvaBenchmarkTiers > bands = LarvaSupplyBenchmarkRatingFormatter.parse( generated );
        assertEquals( 7, bands.size() );
        assertTrue( bands.containsKey( LarvaMatchupBucket.TVZ ) && bands.containsKey( LarvaMatchupBucket.PVZ ) );
        assertTrue( bands.containsKey( LarvaMatchupBucket.TVT ) );
    }
}
