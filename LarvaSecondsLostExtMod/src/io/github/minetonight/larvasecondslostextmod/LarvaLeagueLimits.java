package io.github.minetonight.larvasecondslostextmod;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.TreeMap;

/**
 * The MMR limits of every league tier on every server (Epic 27, S11): {@code larva-league-limits.properties}, written by
 * {@code benchmark-data/tools/mmr_curve_writer.py} from the same MMR-Ranges season as the curves. The curves are drawn on the Europe
 * scale: an MMR of another server is mapped piecewise linearly between the two servers' tier limits, exactly as
 * {@code mmr_curve.europe_scale} does.
 */
final class LarvaLeagueLimits {

    static final String RESOURCE = "larva-league-limits.properties";

    /** The server of the curves' scale. */
    static final String EUROPE = "EUROPE";

    /** Battle.net region id → server name of the limits file (1 Americas, 2 Europe, 3 Korea; China is not in MMR-Ranges). */
    static String serverOfRegion( final Integer regionId ) {
        if ( regionId == null )
            return null;
        switch ( regionId.intValue() ) {
            case 1:
                return "AMERICAS";
            case 2:
                return EUROPE;
            case 3:
                return "KOREA";
            default:
                return null;
        }
    }

    private static final LarvaLeagueLimits INSTANCE = load();

    /** server → tier → {low, high} */
    private final Map< String, Map< LarvaLeagueTier, int[] > > limits;

    private final String season;

    LarvaLeagueLimits( final Map< String, Map< LarvaLeagueTier, int[] > > limits, final String season ) {
        this.limits = limits;
        this.season = season;
    }

    /** @return the limits packaged with the module; empty (every lookup null) when the file is missing */
    static LarvaLeagueLimits get() {
        return INSTANCE;
    }

    /** @return the MMR-Ranges season of the limits, or null */
    String getSeason() {
        return season;
    }

    /** @return true when the server's limits are known */
    boolean knows( final String server ) {
        return server != null && limits.containsKey( server );
    }

    /**
     * @return the league and tier of an MMR on its server (above master 1: GM; below bronze 3: bronze 3); null for an unknown server
     */
    LarvaLeagueTier leagueOf( final double mmr, final String server ) {
        final Map< LarvaLeagueTier, int[] > tiers = server == null ? null : limits.get( server );
        if ( tiers == null || tiers.isEmpty() )
            return null;
        final int[] master1 = tiers.get( LarvaLeagueTier.of( LarvaLeague.MASTER, 1 ) );
        if ( master1 != null && mmr >= master1[ 1 ] )
            return LarvaLeagueTier.of( LarvaLeague.GRANDMASTER, 0 );
        LarvaLeagueTier best = LarvaLeagueTier.of( LarvaLeague.BRONZE, 3 );
        int bestLow = Integer.MIN_VALUE;
        for ( final Map.Entry< LarvaLeagueTier, int[] > e : tiers.entrySet() )
            if ( e.getKey().getLeague().isTiered() && mmr >= e.getValue()[ 0 ] && e.getValue()[ 0 ] > bestLow ) {
                best = e.getKey();
                bestLow = e.getValue()[ 0 ];
            }
        return best;
    }

    /**
     * @return the MMR on the Europe scale: piecewise linear between the server's and Europe's matching limits; beyond the first and
     *         last limit shifted by the end offset; NaN for an unknown server
     */
    double europeScale( final double mmr, final String server ) {
        if ( EUROPE.equals( server ) )
            return mmr;
        final List< double[] > pairs = limitPairs( server );
        if ( pairs.isEmpty() )
            return Double.NaN;
        final double[] first = pairs.get( 0 ), last = pairs.get( pairs.size() - 1 );
        if ( mmr <= first[ 0 ] )
            return mmr + first[ 1 ] - first[ 0 ];
        if ( mmr >= last[ 0 ] )
            return mmr + last[ 1 ] - last[ 0 ];
        for ( int i = 1; i < pairs.size(); i++ ) {
            final double[] a = pairs.get( i - 1 ), b = pairs.get( i );
            if ( mmr <= b[ 0 ] )
                return b[ 0 ] > a[ 0 ] ? a[ 1 ] + ( b[ 1 ] - a[ 1 ] ) * ( mmr - a[ 0 ] ) / ( b[ 0 ] - a[ 0 ] ) : a[ 1 ];
        }
        return mmr + last[ 1 ] - last[ 0 ];
    }

    /** @return the middle of a tier on the Europe scale; NaN for GM, pro or an unknown tier */
    double europeMiddle( final LarvaLeagueTier tier ) {
        final Map< LarvaLeagueTier, int[] > europe = limits.get( EUROPE );
        final int[] range = europe == null || tier == null || !tier.getLeague().isTiered() ? null : europe.get( tier );
        return range == null ? Double.NaN : ( range[ 0 ] + range[ 1 ] ) / 2.0d;
    }

    /** @return the lowest MMR of a league on the Europe scale (its tier 3; GM: the top of master 1); NaN for pro or unknown */
    double europeStart( final LarvaLeague league ) {
        final Map< LarvaLeagueTier, int[] > europe = limits.get( EUROPE );
        if ( europe == null || league == LarvaLeague.PRO )
            return Double.NaN;
        final int[] range = league == LarvaLeague.GRANDMASTER ? europe.get( LarvaLeagueTier.of( LarvaLeague.MASTER, 1 ) )
                : europe.get( LarvaLeagueTier.of( league, 3 ) );
        return range == null ? Double.NaN : league == LarvaLeague.GRANDMASTER ? range[ 1 ] : range[ 0 ];
    }

    /**
     * @return [server limit, Europe limit] of every tier's low and high, sorted by the server limit; GM gives only its top (its lowest MMR
     *         lies inside master and would fold the scale back on itself), as {@code mmr_curve.zip_limits}
     */
    private List< double[] > limitPairs( final String server ) {
        final Map< LarvaLeagueTier, int[] > own = server == null ? null : limits.get( server );
        final Map< LarvaLeagueTier, int[] > europe = limits.get( EUROPE );
        final List< double[] > pairs = new ArrayList<>();
        if ( own == null || europe == null )
            return pairs;
        final TreeMap< Double, Double > sorted = new TreeMap<>();
        for ( final Map.Entry< LarvaLeagueTier, int[] > e : own.entrySet() ) {
            final int[] eu = europe.get( e.getKey() );
            if ( eu == null )
                continue;
            for ( int i = e.getKey().getLeague().isTiered() ? 0 : 1; i < 2; i++ )
                sorted.put( Double.valueOf( e.getValue()[ i ] ), Double.valueOf( eu[ i ] ) );
        }
        for ( final Map.Entry< Double, Double > e : sorted.entrySet() )
            pairs.add( new double[] { e.getKey().doubleValue(), e.getValue().doubleValue() } );
        return pairs;
    }

    /** @return the limits of a properties file: {@code DIAMOND_3.EUROPE=3280,3613}; unknown keys are skipped */
    static LarvaLeagueLimits parse( final Properties properties ) {
        final Map< String, Map< LarvaLeagueTier, int[] > > limits = new TreeMap<>();
        for ( final String key : properties.stringPropertyNames() ) {
            final int dot = key.indexOf( '.' ), underscore = key.indexOf( '_' );
            if ( dot < 0 )
                continue;
            final boolean tiered = underscore > 0 && underscore < dot;
            final LarvaLeague league = LarvaLeague.ofKey( key.substring( 0, tiered ? underscore : dot ) );
            final String[] parts = properties.getProperty( key ).split( "," );
            if ( league == null || league == LarvaLeague.PRO || league.isTiered() != tiered || parts.length != 2 )
                continue;
            final LarvaLeagueTier tier = LarvaLeagueTier.of( league, tiered ? Integer.parseInt( key.substring( underscore + 1, dot ) ) : 0 );
            Map< LarvaLeagueTier, int[] > tiers = limits.get( key.substring( dot + 1 ) );
            if ( tiers == null )
                limits.put( key.substring( dot + 1 ), tiers = new LinkedHashMap<>() );
            tiers.put( tier, new int[] { Integer.parseInt( parts[ 0 ].trim() ), Integer.parseInt( parts[ 1 ].trim() ) } );
        }
        return new LarvaLeagueLimits( Collections.unmodifiableMap( limits ), properties.getProperty( "season" ) );
    }

    private static LarvaLeagueLimits load() {
        try ( final InputStream in = LarvaLeagueLimits.class.getResourceAsStream( RESOURCE ) ) {
            if ( in == null )
                throw new IOException( RESOURCE + " is missing from the module" );
            final Properties properties = new Properties();
            properties.load( in );
            return parse( properties );
        } catch ( final IOException | RuntimeException e ) {
            System.err.println( "Larva league limits not available, MMR leagues show n/a: " + e.getMessage() );
            return new LarvaLeagueLimits( Collections.< String, Map< LarvaLeagueTier, int[] > >emptyMap(), null );
        }
    }
}
