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
 *
 * <p>Epic 30: the Zerg production capacity is two-sided, as the Terran and Protoss one: its value is the distance of capacity / income
 * left for larva from {@code capacitytarget.<PHASE>}, the pros' median per mille, read from the curve {@code larva.capacitydist.<PHASE>}
 * (lower is better). The band tool writes both keys only for a phase that passes the rated-set rule (Epic 30, §9).</p>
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

    /** Band key prefix of the Zerg production capacity's distance from the target, per mille (Epic 30; lower is better). */
    static final String CAPACITY_DISTANCE = "capacitydist";

    /** Key prefix of the capacity target: the pros' median of capacity / income left for larva, per mille (Epic 30). */
    static final String CAPACITY_TARGET = "capacitytarget";

    /** Bands by key {@code <metric>.<PHASE>}. */
    private static final Map< String, Bands > BANDS;

    /** Capacity targets by key {@code capacitytarget.<PHASE>}, per mille (Epic 30). */
    private static final Map< String, Double > TARGETS;

    static {
        Map< String, Bands > bands = Collections.emptyMap();
        Map< String, Double > targets = Collections.emptyMap();
        try {
            final Properties properties = loadProperties();
            bands = parse( properties );
            targets = parseTargets( properties );
        } catch ( final IOException | RuntimeException e ) {
            System.err.println( "Larva benchmark bands not available, rankings show n/a: " + e.getMessage() );
            bands = Collections.emptyMap();
            targets = Collections.emptyMap();
        }
        BANDS = bands;
        TARGETS = targets;
    }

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

    /**
     * @param phase phase to rate
     * @param ratio the Zerg production capacity / income left for larva (1.0 = 100%)
     * @param rater the player's level
     * @return the ranking of its distance from the phase's target (Epic 30); {@code n/a} for a phase without a capacity band
     */
    LarvaRanking rankProductionCapacity( final LarvaGamePhase phase, final Double ratio, final LarvaRater rater ) {
        final Double target = phase == null ? null : TARGETS.get( CAPACITY_TARGET + '.' + phase.name() );
        if ( target == null || ratio == null )
            return LarvaRanking.NOT_AVAILABLE;
        return rank( CAPACITY_DISTANCE, phase, Double.valueOf( capacityDistance( ratio.doubleValue(), target.doubleValue() ) ), rater );
    }

    /** @return the capacity's distance from the target, per mille: the value its curve is read at */
    static double capacityDistance( final double ratio, final double targetPerMille ) {
        return Math.abs( ratio * 1000.0d - targetPerMille );
    }

    /** @return true if the packaged band file ranks the Zerg production capacity in a phase: the tables get its ranking row */
    static boolean hasCapacityBands() {
        return hasCapacityBands( BANDS );
    }

    static boolean hasCapacityBands( final Map< String, Bands > bands ) {
        for ( final String key : bands.keySet() )
            if ( key.startsWith( CAPACITY_DISTANCE + '.' ) )
                return true;
        return false;
    }

    /** @return true if the packaged band file was read and holds at least one band */
    static boolean hasBands() {
        return !BANDS.isEmpty();
    }

    /**
     * Reads the band file. A missing or malformed file leaves the rankings at {@code n/a} and is reported on stderr (a unit test
     * guards the packaged file).
     */
    private static Properties loadProperties() throws IOException {
        try ( final InputStream in = LarvaPhaseBenchmarkRatingFormatter.class.getResourceAsStream( BANDS_RESOURCE ) ) {
            if ( in == null )
                throw new IOException( BANDS_RESOURCE + " is missing from the module" );
            final Properties properties = new Properties();
            properties.load( in );
            return properties;
        }
    }

    /**
     * @param properties entries {@code <metric>.<PHASE>=<label>:<start>,...}, weakest tier first; the capacity targets are skipped
     * @return bands by key
     * @throws IllegalArgumentException if an entry is malformed, has fewer than two tiers or its starts are out of order
     */
    static Map< String, Bands > parse( final Properties properties ) {
        final Map< String, Bands > bands = new HashMap<>();
        for ( final String key : properties.stringPropertyNames() ) {
            if ( key.startsWith( CAPACITY_TARGET + '.' ) )
                continue;
            final boolean higherIsBetter = key.startsWith( SPAWNED + '.' );
            if ( !higherIsBetter && !key.startsWith( MISSED + '.' ) && !key.startsWith( GAP + '.' ) && !key.startsWith( WAIT + '.' )
                    && !key.startsWith( CAPACITY_DISTANCE + '.' ) )
                throw new IllegalArgumentException( "Unknown band metric: " + key );
            LarvaGamePhase.valueOf( key.substring( key.indexOf( '.' ) + 1 ) );
            final LarvaBenchmarkTiers tiers = LarvaBenchmarkTiers.parse( key, properties.getProperty( key ), higherIsBetter );
            bands.put( key, new Bands( tiers.labels, tiers.starts ) );
        }
        return Collections.unmodifiableMap( bands );
    }

    /**
     * @param properties the band file
     * @return the capacity targets ({@code capacitytarget.<PHASE>=<per mille>}) by key; a capacity band without its target, or a target
     *         without its band, is rejected (Epic 30)
     * @throws IllegalArgumentException if a target is malformed or unpaired
     */
    static Map< String, Double > parseTargets( final Properties properties ) {
        final Map< String, Double > targets = new HashMap<>();
        for ( final String key : properties.stringPropertyNames() )
            if ( key.startsWith( CAPACITY_TARGET + '.' ) ) {
                final String phase = key.substring( key.indexOf( '.' ) + 1 );
                LarvaGamePhase.valueOf( phase );
                if ( properties.getProperty( CAPACITY_DISTANCE + '.' + phase ) == null )
                    throw new IllegalArgumentException( "Capacity target without its band: " + key );
                targets.put( key, Double.valueOf( properties.getProperty( key ).trim() ) );
            }
        for ( final String key : properties.stringPropertyNames() )
            if ( key.startsWith( CAPACITY_DISTANCE + '.' ) && !targets.containsKey( CAPACITY_TARGET + key.substring( key.indexOf( '.' ) ) ) )
                throw new IllegalArgumentException( "Capacity band without its target: " + key );
        return Collections.unmodifiableMap( targets );
    }


}
