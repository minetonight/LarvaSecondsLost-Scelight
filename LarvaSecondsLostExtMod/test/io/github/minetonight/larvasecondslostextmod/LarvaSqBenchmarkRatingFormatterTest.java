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

    private static final LarvaRater PLAT_2 = LarvaRater.ofEuropeMmr( 3450, "this player's 3,450 MMR (Platinum 2, Europe)" );

    private static final LarvaSqBenchmarkRatingFormatter FORMATTER = new LarvaSqBenchmarkRatingFormatter();

    private static LarvaRanking rank( final ResourceKind kind, final LarvaMatchupBucket bucket, final Integer sq, final int gameLoops ) {
        return FORMATTER.rank( kind, bucket, sq, gameLoops, PLAT_2 );
    }

    /** Epic 27, S13: the rank is the curve {@code sq.<kind prefix>.<matchup>} at the player's level (fixture bands and curves). */
    @Test
    public void aValueIsRankedOnTheCurveOfItsKindAndMatchup() {
        assertEquals( LarvaMmrRating.rank( "sq.sq.ZVT", Double.valueOf( 75 ), PLAT_2 ).getText(),
                rank( ResourceKind.RESOURCES, LarvaMatchupBucket.ZVT, Integer.valueOf( 75 ), LONG_GAME ).getText() );
        assertEquals( LarvaRanking.Direction.UP, rank( ResourceKind.RESOURCES, LarvaMatchupBucket.ZVT, Integer.valueOf( 130 ), LONG_GAME )
                .getDirection() );
        assertEquals( LarvaRanking.Direction.DOWN, rank( ResourceKind.RESOURCES, LarvaMatchupBucket.ZVT, Integer.valueOf( 50 ), LONG_GAME )
                .getDirection() );
    }

    @Test
    public void eachKindAndMatchupHasItsOwnBand() {
        assertEquals( LarvaStatFormat.NOT_AVAILABLE, rank( ResourceKind.RESOURCES, LarvaMatchupBucket.PVP, Integer.valueOf( 55 ), LONG_GAME ).getText() );
        assertEquals( LarvaStatFormat.NOT_AVAILABLE, rank( ResourceKind.GAS, LarvaMatchupBucket.ZVZ, Integer.valueOf( 55 ), LONG_GAME ).getText() );
        assertEquals( LarvaMmrRating.rank( "sq.sqminerals.PVP", Double.valueOf( 100 ), PLAT_2 ).getText(),
                rank( ResourceKind.MINERALS, LarvaMatchupBucket.PVP, Integer.valueOf( 100 ), LONG_GAME ).getText() );
        assertEquals( LarvaMmrRating.rank( "sq.sqgas.PVP", Double.valueOf( 60 ), PLAT_2 ).getText(),
                rank( ResourceKind.GAS, LarvaMatchupBucket.PVP, Integer.valueOf( 60 ), LONG_GAME ).getText() );
    }

    /** OQ-5: no kind, no matchup (team games, random), the All bucket, no SQ, or a game under 4:00 read n/a. */
    @Test
    public void missingInputsAndShortGamesReadNotAvailable() {
        final Integer sq = Integer.valueOf( 75 );
        assertSame( LarvaRanking.NOT_AVAILABLE, rank( null, LarvaMatchupBucket.ZVT, sq, LONG_GAME ) );
        assertSame( LarvaRanking.NOT_AVAILABLE, rank( ResourceKind.RESOURCES, null, sq, LONG_GAME ) );
        assertSame( LarvaRanking.NOT_AVAILABLE, rank( ResourceKind.RESOURCES, LarvaMatchupBucket.ALL, sq, LONG_GAME ) );
        assertSame( LarvaRanking.NOT_AVAILABLE, rank( ResourceKind.RESOURCES, LarvaMatchupBucket.ZVT, null, LONG_GAME ) );
        assertSame( LarvaRanking.NOT_AVAILABLE, rank( ResourceKind.RESOURCES, LarvaMatchupBucket.ZVT, sq, LONG_GAME - 1 ) );
        assertTrue( rank( ResourceKind.RESOURCES, LarvaMatchupBucket.ZVT, sq, LONG_GAME ) != LarvaRanking.NOT_AVAILABLE );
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
