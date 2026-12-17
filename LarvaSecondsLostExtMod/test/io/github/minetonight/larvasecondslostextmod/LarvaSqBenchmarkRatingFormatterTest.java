package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import io.github.minetonight.larvasecondslostextmod.resources.ResourceKind;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Properties;

import org.junit.Test;

/** Epic 24 (E24-S09): the SQ band keys, the ranking and its n/a cases (OQ-5). */
public class LarvaSqBenchmarkRatingFormatterTest {

    private static final int LONG_GAME = LarvaSqBenchmarkRatingFormatter.RANKED_FROM_LOOP;

    @Test
    public void everyKindHasItsKeyPrefix() {
        assertEquals( "sq", LarvaSqBenchmarkRatingFormatter.keyPrefix( ResourceKind.RESOURCES ) );
        assertEquals( "sqminerals", LarvaSqBenchmarkRatingFormatter.keyPrefix( ResourceKind.MINERALS ) );
        assertEquals( "sqgas", LarvaSqBenchmarkRatingFormatter.keyPrefix( ResourceKind.GAS ) );
    }

    @Test
    public void aValueInsideTheTiersIsRankedWithItsLeagueMarked() {
        final Map< String, LarvaBenchmarkTiers > bands = bands( "sq.ZVT", "silver:60,gold:70,plat:80" );
        final LarvaRanking ranking = LarvaSqBenchmarkRatingFormatter.rank( bands, ResourceKind.RESOURCES, LarvaMatchupBucket.ZVT, 75, LONG_GAME );
        assertEquals( LarvaBenchmarkTiers.parse( "sq.ZVT", "silver:60,gold:70,plat:80", true ).rankTopPercent( 75, true ).getText(), ranking.getText() );
        assertTrue( ranking.hasLabel() );
        assertEquals( "gold", ranking.getText().substring( ranking.getLabelStart(), ranking.getLabelEnd() ) );
    }

    @Test
    public void eachKindAndMatchupHasItsOwnBand() {
        final Map< String, LarvaBenchmarkTiers > bands = bands( "sqminerals.TVP", "silver:50,gold:60", "sqgas.PVP", "gold:40,dia:50" );
        assertEquals( LarvaStatFormat.NOT_AVAILABLE,
                LarvaSqBenchmarkRatingFormatter.rank( bands, ResourceKind.RESOURCES, LarvaMatchupBucket.TVP, 55, LONG_GAME ).getText() );
        assertTrue( LarvaSqBenchmarkRatingFormatter.rank( bands, ResourceKind.MINERALS, LarvaMatchupBucket.TVP, 55, LONG_GAME ).hasLabel() );
        assertEquals( LarvaStatFormat.NOT_AVAILABLE,
                LarvaSqBenchmarkRatingFormatter.rank( bands, ResourceKind.MINERALS, LarvaMatchupBucket.TVT, 55, LONG_GAME ).getText() );
        assertTrue( LarvaSqBenchmarkRatingFormatter.rank( bands, ResourceKind.GAS, LarvaMatchupBucket.PVP, 45, LONG_GAME ).hasLabel() );
    }

    /** OQ-5: no kind, no matchup (team games, random), the All bucket, no SQ, or a game under 4:00 read n/a. */
    @Test
    public void missingInputsAndShortGamesReadNotAvailable() {
        final Map< String, LarvaBenchmarkTiers > bands = bands( "sq.ZVT", "silver:60,gold:70" );
        assertSame( LarvaRanking.NOT_AVAILABLE, LarvaSqBenchmarkRatingFormatter.rank( bands, null, LarvaMatchupBucket.ZVT, 75, LONG_GAME ) );
        assertSame( LarvaRanking.NOT_AVAILABLE, LarvaSqBenchmarkRatingFormatter.rank( bands, ResourceKind.RESOURCES, null, 75, LONG_GAME ) );
        assertSame( LarvaRanking.NOT_AVAILABLE,
                LarvaSqBenchmarkRatingFormatter.rank( bands, ResourceKind.RESOURCES, LarvaMatchupBucket.ALL, 75, LONG_GAME ) );
        assertSame( LarvaRanking.NOT_AVAILABLE,
                LarvaSqBenchmarkRatingFormatter.rank( bands, ResourceKind.RESOURCES, LarvaMatchupBucket.ZVT, null, LONG_GAME ) );
        assertSame( LarvaRanking.NOT_AVAILABLE,
                LarvaSqBenchmarkRatingFormatter.rank( bands, ResourceKind.RESOURCES, LarvaMatchupBucket.ZVT, 75, LONG_GAME - 1 ) );
        assertTrue( LarvaSqBenchmarkRatingFormatter.rank( bands, ResourceKind.RESOURCES, LarvaMatchupBucket.ZVT, 75, LONG_GAME ).hasLabel() );
    }

    @Test
    public void malformedKeysAreRejected() {
        rejects( "sq.ALL", "silver:60,gold:70" );
        rejects( "spending.ZVT", "silver:60,gold:70" );
        rejects( "sq.ZVT.EARLY", "silver:60,gold:70" );
        rejects( "sq.XVX", "silver:60,gold:70" );
    }

    /** The packaged file loads: every key it holds is valid (an empty file ranks nothing). */
    @Test
    public void thePackagedBandFileLoads() throws IOException {
        final Properties properties = new Properties();
        try ( final InputStream in = new FileInputStream( "src/io/github/minetonight/larvasecondslostextmod/" + LarvaSqBenchmarkRatingFormatter.BANDS_RESOURCE ) ) {
            properties.load( in );
        }
        assertEquals( properties.size(), LarvaSqBenchmarkRatingFormatter.parse( properties ).size() );
    }

    private static void rejects( final String key, final String value ) {
        try {
            bands( key, value );
            fail( key + " should be rejected" );
        } catch ( final IllegalArgumentException expected ) {
            // the key names no SQ kind or no matchup
        }
    }

    private static Map< String, LarvaBenchmarkTiers > bands( final String... keysAndValues ) {
        final Properties properties = new Properties();
        for ( int i = 0; i + 1 < keysAndValues.length; i += 2 )
            properties.setProperty( keysAndValues[ i ], keysAndValues[ i + 1 ] );
        return LarvaSqBenchmarkRatingFormatter.parse( properties );
    }
}
