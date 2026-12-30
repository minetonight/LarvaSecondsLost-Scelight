package io.github.minetonight.larvasecondslostextmod;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/**
 * Formats player-facing benchmark rankings for phase-table metrics.
 *
 * <p>The rated metrics and phases are those of {@value #BANDS_RESOURCE}, written by {@code benchmark-data/tools/benchmark_bands.py}
 * ({@code ant BENCHMARK_BANDS}); since 5.0 (Epic 27, S13) the rank is read from the MMR curve of the key ({@link LarvaMmrRating},
 * curve key {@code larva.<metric>.<PHASE>}) against the player's level ({@link LarvaRater}). A phase without a band or a curve shows
 * {@code n/a}.</p>
 */
public class LarvaPhaseBenchmarkRatingFormatter {

    /** Band file next to this class, generated; see {@code benchmark-data/exports/benchmark-bands.md}. */
    static final String BANDS_RESOURCE = "larva-benchmark-bands.properties";

    /** Band key prefix of larva generated per hatchery per minute (higher is better). */
    static final String SPAWNED = "spawned";

    /** Band key prefix of larva missed per hatchery per minute (lower is better). */
    static final String MISSED = "missed";

    /** Band key prefix of the spending gap in game loops (Epic 22; lower is better). */
    static final String GAP = "gap";

    /** Band key prefix of the larva wait in game loops (Epic 22; accepted, but not rated: OQ-10). */
    static final String WAIT = "wait";

    /** Bands by key {@code <metric>.<PHASE>}. */
    private static final Map< String, Bands > BANDS = loadBands();

    /** Tiers of one metric and phase, weakest first (the shared tier logic is {@link LarvaBenchmarkTiers}, E20-S05). */
    static final class Bands extends LarvaBenchmarkTiers {

        Bands( final String[] labels, final double[] starts ) {
            super( labels, starts );
        }
    }

    /**
     * Formats the spawned-larva ranking for one phase.
     *
     * @param phase phase to rate
     * @param value spawned larva per hatch per minute
     * @return compact ranking label
     */
    public String formatSpawnedLarvaRanking( final LarvaGamePhase phase, final Double value ) {
        return rankSpawnedLarva( phase, value, LarvaRater.LEVEL_ONLY ).getText();
    }

    /** @return the spawned-larva ranking at the player's level */
    LarvaRanking rankSpawnedLarva( final LarvaGamePhase phase, final Double value, final LarvaRater rater ) {
        return rank( SPAWNED, phase, value, rater );
    }

    /**
     * Formats the larva-missed ranking for one phase.
     *
     * @param phase phase to rate
     * @param value missed larva per hatch per minute
     * @return compact ranking label
     */
    public String formatMissedLarvaRanking( final LarvaGamePhase phase, final Double value ) {
        return rankMissedLarva( phase, value, LarvaRater.LEVEL_ONLY ).getText();
    }

    /** @return the larva-missed ranking at the player's level */
    LarvaRanking rankMissedLarva( final LarvaGamePhase phase, final Double value, final LarvaRater rater ) {
        return rank( MISSED, phase, value, rater );
    }

    /**
     * @param phase phase to rate
     * @param loops the spending gap (mean of the kept gaps) in game loops
     * @return the spending-gap ranking (Epic 22), lower is better; {@code n/a} for a phase without bands
     */
    LarvaRanking rankSpendingGap( final LarvaGamePhase phase, final Double loops, final LarvaRater rater ) {
        return rank( GAP, phase, loops, rater );
    }

    /** @return the rank of a metric's value in a phase: n/a without a band of the key, else from its MMR curve */
    private static LarvaRanking rank( final String metric, final LarvaGamePhase phase, final Double value, final LarvaRater rater ) {
        if ( phase == null || !BANDS.containsKey( metric + '.' + phase.name() ) )
            return LarvaRanking.NOT_AVAILABLE;
        return LarvaMmrRating.rank( "larva." + metric + '.' + phase.name(), value, rater );
    }

    /** @return true if the packaged band file was read and holds at least one band */
    static boolean hasBands() {
        return !BANDS.isEmpty();
    }

    /**
     * Reads the band file. A missing or malformed file leaves the rankings at {@code n/a} and is reported on stderr (a unit test
     * guards the packaged file).
     */
    private static Map< String, Bands > loadBands() {
        try ( final InputStream in = LarvaPhaseBenchmarkRatingFormatter.class.getResourceAsStream( BANDS_RESOURCE ) ) {
            if ( in == null )
                throw new IOException( BANDS_RESOURCE + " is missing from the module" );
            final Properties properties = new Properties();
            properties.load( in );
            return parse( properties );
        } catch ( final IOException | RuntimeException e ) {
            System.err.println( "Larva benchmark bands not available, rankings show n/a: " + e.getMessage() );
            return Collections.emptyMap();
        }
    }

    /**
     * @param properties entries {@code <metric>.<PHASE>=<label>:<start>,...}, weakest tier first
     * @return bands by key
     * @throws IllegalArgumentException if an entry is malformed, has fewer than two tiers or its starts are out of order
     */
    static Map< String, Bands > parse( final Properties properties ) {
        final Map< String, Bands > bands = new HashMap<>();
        for ( final String key : properties.stringPropertyNames() ) {
            final boolean higherIsBetter = key.startsWith( SPAWNED + '.' );
            if ( !higherIsBetter && !key.startsWith( MISSED + '.' ) && !key.startsWith( GAP + '.' ) && !key.startsWith( WAIT + '.' ) )
                throw new IllegalArgumentException( "Unknown band metric: " + key );
            LarvaGamePhase.valueOf( key.substring( key.indexOf( '.' ) + 1 ) );
            final LarvaBenchmarkTiers tiers = LarvaBenchmarkTiers.parse( key, properties.getProperty( key ), higherIsBetter );
            bands.put( key, new Bands( tiers.labels, tiers.starts ) );
        }
        return Collections.unmodifiableMap( bands );
    }


}
