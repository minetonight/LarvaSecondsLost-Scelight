package io.github.minetonight.larvasecondslostextmod;

import io.github.minetonight.larvasecondslostextmod.resources.ResourceKind;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/**
 * The league rankings of the spending quotients (Epic 24, 3.7): per race and matchup, against league medians
 * ({@code larva-sq-bands.properties}, written by {@code ant SQ_BANDS}). Keys are {@code sq.<bucket>} (minerals and gas),
 * {@code sqminerals.<bucket>} and {@code sqgas.<bucket>}; higher is better. A game shorter than 4:00, a game without a matchup (team
 * games, a random opponent) and a key without a band read {@code n/a} (OQ-5).
 */
class LarvaSqBenchmarkRatingFormatter {

    static final String BANDS_RESOURCE = "larva-sq-bands.properties";

    /** The bands hold games of 4:00 or more; shorter games are not ranked (OQ-5). */
    static final int RANKED_FROM_LOOP = LarvaGameClock.secondsToLoops( 240 );

    private static final Map< String, LarvaBenchmarkTiers > BANDS = loadBands();

    /** @return {@code sq}, {@code sqminerals} or {@code sqgas}: the key prefix of the kind */
    static String keyPrefix( final ResourceKind kind ) {
        switch ( kind ) {
            case MINERALS :
                return "sqminerals";
            case GAS :
                return "sqgas";
            case RESOURCES :
            default :
                return "sq";
        }
    }

    /**
     * @param gameLoops the game's length in loops
     * @return {@code top 30% dia} (bold label), {@code top 100% silver} below the weakest tier, or {@code n/a}
     */
    LarvaRanking rank( final ResourceKind kind, final LarvaMatchupBucket bucket, final Integer sq, final int gameLoops ) {
        return rank( BANDS, kind, bucket, sq, gameLoops );
    }

    static LarvaRanking rank( final Map< String, LarvaBenchmarkTiers > bands, final ResourceKind kind, final LarvaMatchupBucket bucket,
            final Integer sq, final int gameLoops ) {
        if ( kind == null || bucket == null || bucket == LarvaMatchupBucket.ALL || sq == null || gameLoops < RANKED_FROM_LOOP )
            return LarvaRanking.NOT_AVAILABLE;
        final LarvaBenchmarkTiers tiers = bands.get( keyPrefix( kind ) + '.' + bucket.name() );
        return tiers == null ? LarvaRanking.NOT_AVAILABLE : tiers.rankTopPercent( sq.doubleValue(), true );
    }

    static boolean hasBands() {
        return !BANDS.isEmpty();
    }

    private static Map< String, LarvaBenchmarkTiers > loadBands() {
        try ( final InputStream in = LarvaSqBenchmarkRatingFormatter.class.getResourceAsStream( BANDS_RESOURCE ) ) {
            if ( in == null )
                throw new IOException( BANDS_RESOURCE + " is missing from the module" );
            final Properties properties = new Properties();
            properties.load( in );
            return parse( properties );
        } catch ( final IOException | RuntimeException e ) {
            System.err.println( "Larva SQ bands not available, SQ rankings show n/a: " + e.getMessage() );
            return Collections.emptyMap();
        }
    }

    /** @throws IllegalArgumentException if a key names no SQ kind or bucket, or an entry is malformed or out of order */
    static Map< String, LarvaBenchmarkTiers > parse( final Properties properties ) {
        final Map< String, LarvaBenchmarkTiers > bands = new HashMap<>();
        for ( final String key : properties.stringPropertyNames() ) {
            final String[] parts = key.split( "\\." );
            if ( parts.length != 2 || !isKindPrefix( parts[ 0 ] ) )
                throw new IllegalArgumentException( "SQ band key is not sq, sqminerals or sqgas.<bucket>: " + key );
            if ( LarvaMatchupBucket.valueOf( parts[ 1 ] ) == LarvaMatchupBucket.ALL )
                throw new IllegalArgumentException( "SQ bands are per matchup: " + key );
            bands.put( key, LarvaBenchmarkTiers.parse( key, properties.getProperty( key ), true ) );
        }
        return Collections.unmodifiableMap( bands );
    }

    private static boolean isKindPrefix( final String prefix ) {
        for ( final ResourceKind kind : ResourceKind.values() )
            if ( keyPrefix( kind ).equals( prefix ) )
                return true;
        return false;
    }
}
