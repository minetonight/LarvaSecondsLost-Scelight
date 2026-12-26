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
 * <p>The tiers come from {@value #BANDS_RESOURCE}, written by {@code benchmark-data/tools/benchmark_bands.py} ({@code ant
 * BENCHMARK_BANDS}): per metric and phase, league labels with the value where each tier starts, weakest tier first. Replays are put
 * into leagues by MMR with the MMR-Ranges table; a tier starts halfway between its league median and the median of the league below.
 * A phase without bands shows {@code n/a}.</p>
 *
 * <p>Epic 30 (4.7): the Zerg production capacity is two-sided, as the Terran and Protoss one: it is ranked by the distance of
 * capacity / income left for larva from {@code capacitytarget.<PHASE>}, the pro median per mille, against the tiers of
 * {@code capacitydist.<PHASE>} (lower is better). The band tool writes them only for a phase that passes the rated-set rule.</p>
 */
public class LarvaPhaseBenchmarkRatingFormatter {

    /** Band file next to this class, generated; see {@code benchmark-data/exports/benchmark-bands.md}. */
    static final String BANDS_RESOURCE = "larva-benchmark-bands.properties";

    /** Stable no-data label used by the phase table. */
    private static final String NOT_AVAILABLE = "n/a";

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

    /** Key prefix of the capacity target: the pro median of capacity / income left for larva, per mille (Epic 30). */
    static final String CAPACITY_TARGET = "capacitytarget";

    /** Bands by key {@code <metric>.<PHASE>}. */
    private static final Map< String, Bands > BANDS;

    /** Capacity targets by key {@code capacitytarget.<PHASE>}, per mille (Epic 30). */
    private static final Map< String, Double > TARGETS;

    static {
        final Properties properties = loadProperties();
        Map< String, Bands > bands = Collections.emptyMap();
        Map< String, Double > targets = Collections.emptyMap();
        try {
            bands = parse( properties );
            targets = parseTargets( properties );
        } catch ( final RuntimeException e ) {
            System.err.println( "Larva benchmark bands not available, rankings show n/a: " + e.getMessage() );
            bands = Collections.emptyMap();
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
        return rankSpawnedLarva( phase, value ).getText();
    }

    /** @return the spawned-larva ranking with its league label marked when inside the bands (E20-S12) */
    LarvaRanking rankSpawnedLarva( final LarvaGamePhase phase, final Double value ) {
        return rank( phase == null ? null : BANDS.get( SPAWNED + '.' + phase.name() ), value, true );
    }

    /**
     * Formats the larva-missed ranking for one phase.
     *
     * @param phase phase to rate
     * @param value missed larva per hatch per minute
     * @return compact ranking label
     */
    public String formatMissedLarvaRanking( final LarvaGamePhase phase, final Double value ) {
        return rankMissedLarva( phase, value ).getText();
    }

    /** @return the larva-missed ranking with its league label marked when inside the bands (E20-S12) */
    LarvaRanking rankMissedLarva( final LarvaGamePhase phase, final Double value ) {
        return rank( phase == null ? null : BANDS.get( MISSED + '.' + phase.name() ), value, false );
    }

    /**
     * @param phase phase to rate
     * @param loops the spending gap (mean of the kept gaps) in game loops
     * @return the spending-gap ranking (Epic 22), lower is better; {@code n/a} for a phase without bands
     */
    LarvaRanking rankSpendingGap( final LarvaGamePhase phase, final Double loops ) {
        return rank( phase == null ? null : BANDS.get( GAP + '.' + phase.name() ), loops, false );
    }

    /**
     * @param phase phase to rate
     * @param ratio the Zerg production capacity / income left for larva (1.0 = 100%)
     * @return the ranking of its distance from the phase's target (Epic 30); {@code n/a} for a phase without a capacity band
     */
    LarvaRanking rankProductionCapacity( final LarvaGamePhase phase, final Double ratio ) {
        return rankProductionCapacity( BANDS, TARGETS, phase, ratio );
    }

    static LarvaRanking rankProductionCapacity( final Map< String, Bands > bands, final Map< String, Double > targets, final LarvaGamePhase phase,
            final Double ratio ) {
        final Bands tiers = phase == null ? null : bands.get( CAPACITY_DISTANCE + '.' + phase.name() );
        final Double target = phase == null ? null : targets.get( CAPACITY_TARGET + '.' + phase.name() );
        if ( tiers == null || target == null || ratio == null )
            return LarvaRanking.plain( NOT_AVAILABLE );
        return tiers.rankTopPercent( Math.abs( ratio.doubleValue() * 1000.0d - target.doubleValue() ), false );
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
    private static Properties loadProperties() {
        final Properties properties = new Properties();
        try ( final InputStream in = LarvaPhaseBenchmarkRatingFormatter.class.getResourceAsStream( BANDS_RESOURCE ) ) {
            if ( in == null )
                throw new IOException( BANDS_RESOURCE + " is missing from the module" );
            properties.load( in );
        } catch ( final IOException e ) {
            System.err.println( "Larva benchmark bands not available, rankings show n/a: " + e.getMessage() );
        }
        return properties;
    }

    /**
     * @param properties entries {@code <metric>.<PHASE>=<label>:<start>,...}, weakest tier first
     * @return bands by key
     * @throws IllegalArgumentException if an entry is malformed, has fewer than two tiers or its starts are out of order, or a capacity
     *         band has no target
     */
    static Map< String, Bands > parse( final Properties properties ) {
        final Map< String, Bands > bands = new HashMap<>();
        final Map< String, Double > targets = parseTargets( properties );
        for ( final String key : properties.stringPropertyNames() ) {
            if ( key.startsWith( CAPACITY_TARGET + '.' ) )
                continue;
            final boolean higherIsBetter = key.startsWith( SPAWNED + '.' );
            if ( !higherIsBetter && !key.startsWith( MISSED + '.' ) && !key.startsWith( GAP + '.' ) && !key.startsWith( WAIT + '.' )
                    && !key.startsWith( CAPACITY_DISTANCE + '.' ) )
                throw new IllegalArgumentException( "Unknown band metric: " + key );
            if ( key.startsWith( CAPACITY_DISTANCE + '.' ) && !targets.containsKey( CAPACITY_TARGET + key.substring( CAPACITY_DISTANCE.length() ) ) )
                throw new IllegalArgumentException( "Capacity band without its target: " + key );
            LarvaGamePhase.valueOf( key.substring( key.indexOf( '.' ) + 1 ) );
            final LarvaBenchmarkTiers tiers = LarvaBenchmarkTiers.parse( key, properties.getProperty( key ), higherIsBetter );
            bands.put( key, new Bands( tiers.labels, tiers.starts ) );
        }
        return Collections.unmodifiableMap( bands );
    }

    /**
     * @param properties the band file
     * @return the capacity targets ({@code capacitytarget.<PHASE>=<per mille>}) by key
     * @throws IllegalArgumentException if a target's phase or number is malformed
     */
    static Map< String, Double > parseTargets( final Properties properties ) {
        final Map< String, Double > targets = new HashMap<>();
        for ( final String key : properties.stringPropertyNames() )
            if ( key.startsWith( CAPACITY_TARGET + '.' ) ) {
                LarvaGamePhase.valueOf( key.substring( key.indexOf( '.' ) + 1 ) );
                targets.put( key, Double.valueOf( properties.getProperty( key ).trim() ) );
            }
        return Collections.unmodifiableMap( targets );
    }

    /**
     * Formats one phase benchmark rating: {@code top p% <label>}; a value worse than the weakest tier reads {@code top 100%} of it.
     */
    String formatRanking( final Bands bands, final Double value, final boolean higherIsBetter ) {
        return rank( bands, value, higherIsBetter ).getText();
    }

    /** @return as {@link #formatRanking(Bands, Double, boolean)}, with the league label marked when the value is inside the bands */
    LarvaRanking rank( final Bands bands, final Double value, final boolean higherIsBetter ) {
        if ( bands == null || value == null )
            return LarvaRanking.plain( NOT_AVAILABLE );
        return bands.rankTopPercent( value.doubleValue(), higherIsBetter );
    }

}
