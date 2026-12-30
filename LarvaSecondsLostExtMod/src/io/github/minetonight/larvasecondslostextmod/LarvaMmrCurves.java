package io.github.minetonight.larvasecondslostextmod;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/**
 * The percentile curves over MMR of every rated key (Epic 27, S12/S13): {@code larva-mmr-curves.properties}, written by
 * {@code benchmark-data/tools/mmr_curve_writer.py curves} ({@code ant MMR_CURVES}). Keys carry their band tool's prefix:
 * {@code larva.spawned.EARLY}, {@code milestone.DRONES_44.ALL}, {@code supply.PREVENTIVE_OVERLORDS.ZVP},
 * {@code production.workerprod.TVZ.EARLY}, {@code sq.sq.ZVP}. Values are in the band file's unit. The reading rules are those of
 * {@code mmr_curve.level_mmr}, {@code values_at} and {@code beaten_share}; {@code LarvaMmrCurvesTest} holds them to the Python results.
 */
final class LarvaMmrCurves {

    static final String RESOURCE = "larva-mmr-curves.properties";

    /** The shares of the percentile curves: curve i holds the value that beats {@code SHARES[i]} of the games. */
    static final double[] SHARES = { 0.1d, 0.2d, 0.3d, 0.4d, 0.5d, 0.6d, 0.7d, 0.8d, 0.9d };

    private static final int MEDIAN = 4;

    private static final LarvaMmrCurves INSTANCE = load();

    private final Map< String, Curve > curves;

    LarvaMmrCurves( final Map< String, Curve > curves ) {
        this.curves = curves;
    }

    /** @return the curves packaged with the module; empty when the file is missing (every rank n/a) */
    static LarvaMmrCurves get() {
        return INSTANCE;
    }

    /** @return the curve of a key, or null when the key is not rated */
    Curve curve( final String key ) {
        return key == null ? null : curves.get( key );
    }

    /** @return true if the file was read and holds a curve */
    boolean hasCurves() {
        return !curves.isEmpty();
    }

    /** Where a value lies on the median curve: its MMR, or worse than the curve's weakest point (-1), or better than its best (+1). */
    static final class Level {

        /** The Europe-scale MMR where the curve reaches the value; NaN when {@link #side} is not 0. */
        final double mmr;

        final int side;

        Level( final double mmr, final int side ) {
            this.mmr = mmr;
            this.side = side;
        }
    }

    /** One key's curves. Immutable. */
    static final class Curve {

        final boolean higherIsBetter;

        /** Grid MMR, Europe scale, ascending. */
        final double[] xs;

        /** values[i][j]: the value that beats SHARES[i] of the games at xs[j]. */
        final double[][] values;

        /** The median's 95 % range: its worse and its better bound at each grid point. */
        final double[] medianWorse;

        final double[] medianBetter;

        /** The pros' p10..p90, or null. */
        final double[] pro;

        /** The pro tier start, or NaN. */
        final double proStart;

        Curve( final boolean higherIsBetter, final double[] xs, final double[][] values, final double[] medianWorse, final double[] medianBetter,
                final double[] pro, final double proStart ) {
            this.higherIsBetter = higherIsBetter;
            this.xs = xs;
            this.values = values;
            this.medianWorse = medianWorse;
            this.medianBetter = medianBetter;
            this.pro = pro;
            this.proStart = proStart;
        }

        /** @return true if a is better than b in this curve's direction */
        boolean better( final double a, final double b ) {
            return higherIsBetter ? a > b : a < b;
        }

        /** @return true if the value is at or beyond the pro tier start */
        boolean reachesPro( final double value ) {
            return !Double.isNaN( proStart ) && !better( proStart, value );
        }

        /** @return where the median curve reaches the value */
        Level level( final double value ) {
            return levelOn( values[ MEDIAN ], value );
        }

        /**
         * @return where the median's better bound (betterBound: it reaches the value at the lower MMR) or worse bound (at the higher MMR)
         *         reaches the value
         */
        Level levelOnBound( final boolean betterBound, final double value ) {
            return levelOn( betterBound ? medianBetter : medianWorse, value );
        }

        /** The curve read backwards: the middle of a flat stretch at the value, linear between grid points (mmr_curve.level_mmr). */
        private Level levelOn( final double[] ys, final double value ) {
            if ( better( ys[ 0 ], value ) )
                return new Level( Double.NaN, -1 );
            if ( better( value, ys[ ys.length - 1 ] ) )
                return new Level( Double.NaN, 1 );
            int first = -1;
            int last = -1;
            for ( int i = 0; i < ys.length; i++ )
                if ( ys[ i ] == value ) {
                    if ( first < 0 )
                        first = i;
                    last = i;
                }
            if ( first >= 0 )
                return new Level( ( xs[ first ] + xs[ last ] ) / 2.0d, 0 );
            for ( int i = 1; i < ys.length; i++ )
                if ( !better( value, ys[ i ] ) )
                    return new Level( xs[ i - 1 ] + ( xs[ i ] - xs[ i - 1 ] ) * ( value - ys[ i - 1 ] ) / ( ys[ i ] - ys[ i - 1 ] ), 0 );
            return new Level( xs[ xs.length - 1 ], 0 );
        }

        /** @return the share of the games at the MMR the value beats (0 to 1), or null outside the curve's MMR range */
        Double beatenShare( final double mmr, final double value ) {
            final double[] at = valuesAt( mmr );
            return at == null ? null : Double.valueOf( beaten( at, value ) );
        }

        /** @return the share of the pros' games the value beats, or null without pro percentiles */
        Double proBeatenShare( final double value ) {
            return pro == null ? null : Double.valueOf( beaten( pro, value ) );
        }

        /** @return the percentile values at the MMR, linear between grid points; null outside the grid (mmr_curve.values_at) */
        double[] valuesAt( final double mmr ) {
            if ( xs.length == 0 || mmr < xs[ 0 ] || mmr > xs[ xs.length - 1 ] )
                return null;
            final double[] at = new double[ SHARES.length ];
            int i = 0;
            while ( xs[ i ] < mmr )
                i++;
            for ( int q = 0; q < SHARES.length; q++ )
                at[ q ] = xs[ i ] == mmr ? values[ q ][ i ]
                        : values[ q ][ i - 1 ] + ( mmr - xs[ i - 1 ] ) / ( xs[ i ] - xs[ i - 1 ] ) * ( values[ q ][ i ] - values[ q ][ i - 1 ] );
            return at;
        }

        /** mmr_curve.beaten_share: linear between two percentiles, the middle of a run of equal ones; 0 or 1 outside them. */
        private double beaten( final double[] at, final double value ) {
            if ( better( at[ 0 ], value ) )
                return 0.0d;
            if ( better( value, at[ at.length - 1 ] ) )
                return 1.0d;
            int first = -1;
            int last = -1;
            for ( int q = 0; q < at.length; q++ )
                if ( at[ q ] == value ) {
                    if ( first < 0 )
                        first = q;
                    last = q;
                }
            if ( first >= 0 )
                return ( SHARES[ first ] + SHARES[ last ] ) / 2.0d;
            for ( int q = 1; q < at.length; q++ )
                if ( better( at[ q ], value ) )
                    return SHARES[ q - 1 ] + ( SHARES[ q ] - SHARES[ q - 1 ] ) * ( value - at[ q - 1 ] ) / ( at[ q ] - at[ q - 1 ] );
            return SHARES[ SHARES.length - 1 ];
        }
    }

    // ---------------------------------------------------------------------------------------------------------------- the file

    /**
     * @param properties {@code <key>.higher}, {@code .x}, {@code .p10} .. {@code .p90}, {@code .medianWorse}, {@code .medianBetter},
     *            optional {@code .pro} and {@code .proStart}
     * @return the curves by key
     * @throws IllegalArgumentException if a curve is incomplete or its rows differ in length
     */
    static LarvaMmrCurves parse( final Properties properties ) {
        final Map< String, Curve > curves = new HashMap<>();
        for ( final String name : properties.stringPropertyNames() ) {
            if ( !name.endsWith( ".higher" ) )
                continue;
            final String key = name.substring( 0, name.length() - ".higher".length() );
            final double[] xs = numbers( properties, key, "x" );
            final double[][] values = new double[ SHARES.length ][];
            for ( int q = 0; q < SHARES.length; q++ )
                values[ q ] = sameLength( key, numbers( properties, key, "p" + Math.round( SHARES[ q ] * 100 ) ), xs.length );
            final String pro = properties.getProperty( key + ".pro" );
            final String proStart = properties.getProperty( key + ".proStart" );
            curves.put( key, new Curve( Boolean.parseBoolean( properties.getProperty( name ).trim() ), xs, values,
                    sameLength( key, numbers( properties, key, "medianWorse" ), xs.length ),
                    sameLength( key, numbers( properties, key, "medianBetter" ), xs.length ),
                    pro == null ? null : sameLength( key, split( pro ), SHARES.length ),
                    proStart == null ? Double.NaN : Double.parseDouble( proStart.trim() ) ) );
        }
        return new LarvaMmrCurves( Collections.unmodifiableMap( curves ) );
    }

    private static double[] numbers( final Properties properties, final String key, final String part ) {
        final String text = properties.getProperty( key + '.' + part );
        if ( text == null )
            throw new IllegalArgumentException( key + " has no ." + part );
        return split( text );
    }

    private static double[] split( final String text ) {
        final String[] parts = text.split( "," );
        final double[] out = new double[ parts.length ];
        for ( int i = 0; i < parts.length; i++ )
            out[ i ] = Double.parseDouble( parts[ i ].trim() );
        return out;
    }

    private static double[] sameLength( final String key, final double[] row, final int length ) {
        if ( row.length != length )
            throw new IllegalArgumentException( key + ": a row has " + row.length + " values, " + length + " expected" );
        return row;
    }

    private static LarvaMmrCurves load() {
        try ( final InputStream in = LarvaMmrCurves.class.getResourceAsStream( RESOURCE ) ) {
            if ( in == null )
                throw new IOException( RESOURCE + " is missing from the module" );
            final Properties properties = new Properties();
            properties.load( in );
            return parse( properties );
        } catch ( final IOException | RuntimeException e ) {
            System.err.println( "Larva MMR curves not available, rankings show n/a: " + e.getMessage() );
            return new LarvaMmrCurves( Collections.< String, Curve >emptyMap() );
        }
    }
}
