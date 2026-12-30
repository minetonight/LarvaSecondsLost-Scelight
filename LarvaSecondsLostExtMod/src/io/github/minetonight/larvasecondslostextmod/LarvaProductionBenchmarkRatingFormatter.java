package io.github.minetonight.larvasecondslostextmod;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/**
 * The rankings of the Terran and Protoss tables (epic 23, 3.10; E23-S20): the phase table's ranking rows and the ranks of the two
 * uptime columns of the milestones table, against league medians per matchup ({@code larva-production-bands.properties}, written by
 * {@code ant PRODUCTION_BANDS}). Only the rated set of S14 has bands (F-24); a metric, bucket and window without a band reads
 * {@code n/a}.
 *
 * <p>Keys are {@code <metric>.<bucket>.<window>}: the window is a {@link LarvaGamePhase} name, {@link #TO6MIN} (CC/Nexus uptime until
 * 6:00) or {@link #GAME} (army uptime over the game). Production capacity is two-sided: it is ranked by its distance from
 * {@code capacitytarget.<bucket>.<window>}, the pro median (lower is better).</p>
 *
 * <p>Since 5.0 (Epic 27, S13) the rank is read from the MMR curve of the key ({@link LarvaMmrRating}, curve key
 * {@code production.<band key>}) against the player's level; the band file still decides the rated set and holds the targets.</p>
 */
class LarvaProductionBenchmarkRatingFormatter {

    static final String BANDS_RESOURCE = "larva-production-bands.properties";

    /** The window of the CC/Nexus uptime until 6:00 (P1). */
    static final String TO6MIN = "TO6MIN";

    /** The window of the army uptime over the whole game. */
    static final String GAME = "GAME";

    static final String TARGET = "capacitytarget";

    /**
     * The CC/Nexus uptime until 6:00 is ranked only for a game that lasts to 6:00 plus a worker's train time (12 s): a worker still in
     * training at 6:00 has its birth, as in the bands (S14, F-24).
     */
    static final int TO6MIN_RANKED_FROM_LOOP = LarvaGameClock.secondsToLoops( 372 );

    /** The rated metrics, their key prefix and direction. */
    enum Metric {
        /** Townhall uptime: busy share, per mille in the file. */
        WORKER_PRODUCTION( "workerprod", true, true ),
        /** Army production: busy share. */
        ARMY_PRODUCTION( "armyprod", true, true ),
        /** Terran army production gap (2026-12-19): the mean idle stretch of the non-townhall slots, each capped at 30 s, in loops. */
        ARMY_GAP( "armygap", false, false ),
        /** Reactor slots: busy share (Terran). */
        REACTOR_SLOTS( "reactor", true, true ),
        /** MULE gap in loops (Terran, P3); the band key keeps its first name. */
        MULE_GAP( "mulewait", false, false ),
        /** Chrono gap in loops (Protoss); the band key keeps its first name. */
        CHRONO_GAP( "chronowait", false, false ),
        /** The loop the third townhall was placed, window {@link #GAME} (maintainer 2026-12-16). */
        THIRD_TOWNHALL( "third", false, false ),
        /** Army supply at 8:00 (food used minus workers) in supply, window {@link #GAME} (maintainer 2026-12-16). */
        ARMY_SUPPLY_8( "army8", true, false ),
        /** Production capacity: the distance of capacity / income from the pro median, per mille (P5). */
        CAPACITY_DISTANCE( "capacitydist", false, true );

        final String key;

        final boolean higherIsBetter;

        /** True if the value is a share or ratio stored per mille. */
        final boolean perMille;

        private Metric( final String key, final boolean higherIsBetter, final boolean perMille ) {
            this.key = key;
            this.higherIsBetter = higherIsBetter;
            this.perMille = perMille;
        }

        static Metric ofKey( final String key ) {
            for ( final Metric metric : values() )
                if ( metric.key.equals( key ) )
                    return metric;
            return null;
        }
    }

    private static final Bands BANDS = loadBands();

    /**
     * @param metric the metric
     * @param bucket a Terran or Protoss matchup (TVZ … PVP); null ranks n/a
     * @param window a phase name, {@link #TO6MIN} or {@link #GAME}
     * @param value the plain value: a share 0..1, a gap or the third townhall in loops, army supply, or production capacity / income (not
     *        the distance); null for none
     * @param rater the player's level
     * @return {@code ▲ like Diamond}, or {@code n/a} without a band, a curve or a value
     */
    LarvaRanking rank( final Metric metric, final LarvaMatchupBucket bucket, final String window, final Double value, final LarvaRater rater ) {
        return rank( BANDS, metric, bucket, window, value, rater );
    }

    static LarvaRanking rank( final Bands bands, final Metric metric, final LarvaMatchupBucket bucket, final String window, final Double value,
            final LarvaRater rater ) {
        if ( metric == null || bucket == null || window == null || value == null )
            return LarvaRanking.NOT_AVAILABLE;
        final String suffix = '.' + bucket.name() + '.' + window;
        final LarvaBenchmarkTiers tiers = bands.tiers.get( metric.key + suffix );
        if ( tiers == null )
            return LarvaRanking.NOT_AVAILABLE;
        double banded = metric.perMille ? value.doubleValue() * 1000.0d : value.doubleValue();
        if ( metric == Metric.CAPACITY_DISTANCE ) {
            final Double target = bands.targets.get( TARGET + suffix );
            if ( target == null )
                return LarvaRanking.NOT_AVAILABLE;
            banded = Math.abs( banded - target.doubleValue() );
        }
        return LarvaMmrRating.rank( "production." + metric.key + suffix, Double.valueOf( banded ), rater );
    }

    /** @return true if the metric has a band in the bucket and window: the phase table shows a ranking there */
    boolean isRated( final Metric metric, final LarvaMatchupBucket bucket, final String window ) {
        return bucket != null && BANDS.tiers.containsKey( metric.key + '.' + bucket.name() + '.' + window );
    }

    /** @return true if the metric has a band in the bucket in any phase: the phase table has its ranking row */
    boolean isRatedInAnyPhase( final Metric metric, final LarvaMatchupBucket bucket ) {
        for ( final LarvaGamePhase phase : LarvaGamePhase.values() )
            if ( isRated( metric, bucket, phase.name() ) )
                return true;
        return false;
    }

    static boolean hasBands() {
        return !BANDS.tiers.isEmpty();
    }

    /** The parsed band file: tiers per key, capacity targets per key. */
    static final class Bands {

        final Map< String, LarvaBenchmarkTiers > tiers;

        final Map< String, Double > targets;

        Bands( final Map< String, LarvaBenchmarkTiers > tiers, final Map< String, Double > targets ) {
            this.tiers = Collections.unmodifiableMap( tiers );
            this.targets = Collections.unmodifiableMap( targets );
        }
    }

    private static Bands loadBands() {
        try ( final InputStream in = LarvaProductionBenchmarkRatingFormatter.class.getResourceAsStream( BANDS_RESOURCE ) ) {
            if ( in == null )
                throw new IOException( BANDS_RESOURCE + " is missing from the module" );
            final Properties properties = new Properties();
            properties.load( in );
            return parse( properties );
        } catch ( final IOException | RuntimeException e ) {
            System.err.println( "Larva production bands not available, Terran and Protoss rankings show n/a: " + e.getMessage() );
            return new Bands( new HashMap< String, LarvaBenchmarkTiers >(), new HashMap< String, Double >() );
        }
    }

    /**
     * @throws IllegalArgumentException if a key names no metric, bucket or window, or an entry is malformed or out of order
     */
    static Bands parse( final Properties properties ) {
        final Map< String, LarvaBenchmarkTiers > tiers = new HashMap<>();
        final Map< String, Double > targets = new HashMap<>();
        for ( final String key : properties.stringPropertyNames() ) {
            final String[] parts = key.split( "\\." );
            if ( parts.length != 3 )
                throw new IllegalArgumentException( "Production band key is not <metric>.<bucket>.<window>: " + key );
            LarvaMatchupBucket.valueOf( parts[ 1 ] );
            if ( !TO6MIN.equals( parts[ 2 ] ) && !GAME.equals( parts[ 2 ] ) )
                LarvaGamePhase.valueOf( parts[ 2 ] );
            final String value = properties.getProperty( key );
            if ( TARGET.equals( parts[ 0 ] ) ) {
                targets.put( key, Double.valueOf( value.trim() ) );
                continue;
            }
            final Metric metric = Metric.ofKey( parts[ 0 ] );
            if ( metric == null )
                throw new IllegalArgumentException( "Production band key names no metric: " + key );
            tiers.put( key, LarvaBenchmarkTiers.parse( key, value, metric.higherIsBetter ) );
        }
        for ( final String key : tiers.keySet() )
            if ( key.startsWith( Metric.CAPACITY_DISTANCE.key + '.' ) && !targets.containsKey( TARGET + key.substring( key.indexOf( '.' ) ) ) )
                throw new IllegalArgumentException( key + " has no " + TARGET );
        return new Bands( tiers, targets );
    }
}
