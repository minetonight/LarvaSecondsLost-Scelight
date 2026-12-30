package io.github.minetonight.larvasecondslostextmod;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/**
 * The Supply Management rank (Epic 21, section 3.7): the share of block-ending overlords whose egg started before the block, against
 * pooled league shares per matchup ({@code larva-supply-bands.properties}, written by {@code ant SUPPLY_BANDS}). Higher is better;
 * band values are per mille. Terran and Protoss (epic 23, 3.6): the same share of supply depots (and supply drops) or pylons, keys
 * {@code PREVENTIVE_DEPOTS.TVZ} and {@code PREVENTIVE_PYLONS.PVZ}. Since 5.0 (Epic 27, S13) the rank is read from the MMR curve of the
 * key ({@link LarvaMmrRating}, curve key {@code supply.<metric>.<bucket>}) against the player's level.
 */
class LarvaSupplyBenchmarkRatingFormatter {

    static final String BANDS_RESOURCE = "larva-supply-bands.properties";

    static final String METRIC = "PREVENTIVE_OVERLORDS";

    /** Terran: block-ending supply depots and supply drops started before the block (epic 23, 3.6); buckets TVZ, TVP, TVT. */
    static final String DEPOTS_METRIC = "PREVENTIVE_DEPOTS";

    /** Protoss: block-ending pylons placed before the block; buckets PVZ, PVT, PVP. */
    static final String PYLONS_METRIC = "PREVENTIVE_PYLONS";

    static final String NO_BLOCKS = "no supply blocks";

    private static final Map< LarvaMatchupBucket, String > BANDS = loadBands();

    /**
     * @param bucket the band: the game's matchup, or ALL
     * @param preventive block-ending overlords whose egg started before the block
     * @param blockEnding overlords born inside supply blocks
     * @param blocks supply blocks of the game(s)
     * @param rater the player's level
     * @return {@code ▲ like Diamond}, {@code no supply blocks} or {@code n/a}
     */
    LarvaRanking rank( final LarvaMatchupBucket bucket, final int preventive, final int blockEnding, final int blocks, final LarvaRater rater ) {
        if ( blockEnding <= 0 )
            return blocks <= 0 ? LarvaRanking.plain( NO_BLOCKS ) : LarvaRanking.NOT_AVAILABLE;
        final String key = bucket == null ? null : BANDS.get( bucket );
        if ( key == null )
            return LarvaRanking.NOT_AVAILABLE;
        return LarvaMmrRating.rank( "supply." + key, Double.valueOf( preventive * 1000.0d / blockEnding ), rater );
    }

    /** @return the share as a whole percent: {@code 65%} */
    static String formatShare( final int preventive, final int blockEnding ) {
        return blockEnding <= 0 ? LarvaStatFormat.NOT_AVAILABLE : Math.round( preventive * 100.0d / blockEnding ) + "%";
    }

    static boolean hasBands() {
        return !BANDS.isEmpty();
    }

    /** @return the band key of every rated bucket: {@code PREVENTIVE_OVERLORDS.ZVP} */
    private static Map< LarvaMatchupBucket, String > loadBands() {
        try ( final InputStream in = LarvaSupplyBenchmarkRatingFormatter.class.getResourceAsStream( BANDS_RESOURCE ) ) {
            if ( in == null )
                throw new IOException( BANDS_RESOURCE + " is missing from the module" );
            final Properties properties = new Properties();
            properties.load( in );
            return parse( properties );
        } catch ( final IOException | RuntimeException e ) {
            System.err.println( "Larva supply bands not available, Supply Management ranks show n/a: " + e.getMessage() );
            return Collections.emptyMap();
        }
    }

    static Map< LarvaMatchupBucket, String > parse( final Properties properties ) {
        final Map< LarvaMatchupBucket, String > bands = new HashMap<>();
        for ( final String key : properties.stringPropertyNames() ) {
            final int dot = key.indexOf( '.' );
            final String metric = dot <= 0 ? "" : key.substring( 0, dot );
            if ( !METRIC.equals( metric ) && !DEPOTS_METRIC.equals( metric ) && !PYLONS_METRIC.equals( metric ) )
                throw new IllegalArgumentException( "Supply band key is not " + METRIC + ", " + DEPOTS_METRIC + " or " + PYLONS_METRIC + ".<bucket>: " + key );
            LarvaBenchmarkTiers.parse( key, properties.getProperty( key ), true );
            bands.put( LarvaMatchupBucket.valueOf( key.substring( dot + 1 ) ), key );
        }
        return Collections.unmodifiableMap( bands );
    }
}
