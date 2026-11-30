package hu.aleks.larvasecondslostextmod;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/**
 * The Supply Management rank (Epic 21, section 3.7): the share of block-ending overlords whose egg started before the block, against
 * pooled league shares per matchup ({@code larva-supply-bands.properties}, written by {@code ant SUPPLY_BANDS}). Higher is better;
 * band values are per mille.
 */
class LarvaSupplyBenchmarkRatingFormatter {

    static final String BANDS_RESOURCE = "larva-supply-bands.properties";

    static final String METRIC = "PREVENTIVE_OVERLORDS";

    static final String NO_BLOCKS = "no supply blocks";

    static final String AIM_FOR = "aim for ";

    private static final Map< LarvaMatchupBucket, LarvaBenchmarkTiers > BANDS = loadBands();

    /**
     * @param bucket the band: the game's matchup, or ALL
     * @param preventive block-ending overlords whose egg started before the block
     * @param blockEnding overlords born inside supply blocks
     * @param blocks supply blocks of the game(s)
     * @return {@code top p% <label>} (bold label), {@code aim for 40%}, {@code no supply blocks} or {@code n/a}
     */
    LarvaRanking rank( final LarvaMatchupBucket bucket, final int preventive, final int blockEnding, final int blocks ) {
        if ( blockEnding <= 0 )
            return blocks <= 0 ? LarvaRanking.plain( NO_BLOCKS ) : LarvaRanking.NOT_AVAILABLE;
        return rankShare( bucket == null ? null : BANDS.get( bucket ), preventive * 1000.0d / blockEnding );
    }

    static LarvaRanking rankShare( final LarvaBenchmarkTiers tiers, final double perMille ) {
        if ( tiers == null )
            return LarvaRanking.NOT_AVAILABLE;
        if ( tiers.isWorseThanWeakest( perMille, true ) )
            return LarvaRanking.plain( AIM_FOR + Math.round( tiers.weakestStart() / 10.0d ) + "%" );
        return tiers.rankTopPercent( perMille, true );
    }

    /** @return the share as a whole percent: {@code 65%} */
    static String formatShare( final int preventive, final int blockEnding ) {
        return blockEnding <= 0 ? LarvaStatFormat.NOT_AVAILABLE : Math.round( preventive * 100.0d / blockEnding ) + "%";
    }

    static boolean hasBands() {
        return !BANDS.isEmpty();
    }

    private static Map< LarvaMatchupBucket, LarvaBenchmarkTiers > loadBands() {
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

    static Map< LarvaMatchupBucket, LarvaBenchmarkTiers > parse( final Properties properties ) {
        final Map< LarvaMatchupBucket, LarvaBenchmarkTiers > bands = new HashMap<>();
        for ( final String key : properties.stringPropertyNames() ) {
            final int dot = key.indexOf( '.' );
            if ( dot <= 0 || !METRIC.equals( key.substring( 0, dot ) ) )
                throw new IllegalArgumentException( "Supply band key is not " + METRIC + ".<bucket>: " + key );
            bands.put( LarvaMatchupBucket.valueOf( key.substring( dot + 1 ) ), LarvaBenchmarkTiers.parse( key, properties.getProperty( key ), true ) );
        }
        return Collections.unmodifiableMap( bands );
    }
}
