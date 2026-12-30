package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

import org.junit.Test;

/**
 * The MMR curves (Epic 27, S12/S13): the packaged file loads, and Java reads a curve as {@code mmr_curve.py} does. The reference values
 * are Python's {@code level_mmr} and {@code beaten_share} on the test fixture (a frozen copy of the S12 curves).
 */
public class LarvaMmrCurvesTest {

    private static final double EPS = 1e-6d;

    private static LarvaMmrCurves.Curve curve( final String key ) {
        final LarvaMmrCurves.Curve curve = LarvaMmrCurves.get().curve( key );
        assertNotNull( key, curve );
        return curve;
    }

    @Test
    public void thePackagedCurveFileLoads() throws IOException {
        final Properties properties = new Properties();
        try ( final InputStream in = new FileInputStream( "src/io/github/minetonight/larvasecondslostextmod/" + LarvaMmrCurves.RESOURCE ) ) {
            properties.load( in );
        }
        final LarvaMmrCurves curves = LarvaMmrCurves.parse( properties );
        assertTrue( curves.hasCurves() );
        // the five tools each have curves; a file without them is broken
        for ( final String key : new String[] { "larva.spawned.EARLY", "milestone.DRONES_44.ALL", "supply.PREVENTIVE_OVERLORDS.ALL", "sq.sq.ZVP",
            "production.workerprod.TVZ.EARLY" } )
            assertNotNull( key, curves.curve( key ) );
    }

    @Test
    public void theFixtureIsOnTheTestClasspath() {
        assertTrue( LarvaMmrCurves.get().hasCurves() );
        assertNull( LarvaMmrCurves.get().curve( "milestone.NO_SUCH.ALL" ) );
    }

    /** Lower is better: an earlier 100 supply is reached at a higher MMR. */
    @Test
    public void theMedianReadBackwardsMatchesPython() {
        final LarvaMmrCurves.Curve supply = curve( "milestone.SUPPLY_100.ALL" );
        assertFalse( supply.higherIsBetter );
        assertEquals( 5175.0d, supply.level( 9000 ).mmr, EPS );
        assertEquals( 3725.0d, supply.level( 10000 ).mmr, EPS );
        assertEquals( 2769.299408962666d, supply.level( 10800 ).mmr, EPS );
        assertEquals( -1, supply.level( 11500 ).side );
        assertTrue( Double.isNaN( supply.level( 11500 ).mmr ) );
        final LarvaMmrCurves.Curve spawned = curve( "larva.spawned.EARLY" );
        assertTrue( spawned.higherIsBetter );
        assertEquals( 2428.239608801956d, spawned.level( 6.5 ).mmr, EPS );
        assertEquals( 4335.987261146497d, spawned.level( 7.2 ).mmr, EPS );
        assertEquals( -1, spawned.level( 5.0 ).side );
        assertEquals( 1, spawned.level( 8.5 ).side );
    }

    @Test
    public void theBeatenShareMatchesPython() {
        final LarvaMmrCurves.Curve supply = curve( "milestone.SUPPLY_100.ALL" );
        assertEquals( 0.85d, supply.beatenShare( 3450, 9000 ).doubleValue(), EPS );
        assertEquals( 0.65d, supply.beatenShare( 3450, 10000 ).doubleValue(), EPS );
        assertEquals( 0.294231d, supply.beatenShare( 3450, 11500 ).doubleValue(), EPS );
        assertEquals( 0.127778d, supply.beatenShare( 3450, 13000 ).doubleValue(), EPS );
        assertEquals( 0.26782d, supply.beatenShare( 4600, 10000 ).doubleValue(), 1e-5d );
        final LarvaMmrCurves.Curve spawned = curve( "larva.spawned.EARLY" );
        assertEquals( 0.274831d, spawned.beatenShare( 3450, 6.5 ).doubleValue(), EPS );
        assertEquals( 0.730127d, spawned.beatenShare( 3450, 7.2 ).doubleValue(), EPS );
        assertEquals( 0.0d, spawned.beatenShare( 3450, 5.0 ).doubleValue(), 0.0d );
        assertEquals( 1.0d, spawned.beatenShare( 3450, 8.5 ).doubleValue(), 0.0d );
    }

    @Test
    public void outsideTheGridThereIsNoShare() {
        final LarvaMmrCurves.Curve supply = curve( "milestone.SUPPLY_100.ALL" );
        assertNull( supply.beatenShare( supply.xs[ 0 ] - 1, 10000 ) );
        assertNull( supply.beatenShare( supply.xs[ supply.xs.length - 1 ] + 1, 10000 ) );
        assertNull( supply.valuesAt( 100 ) );
        assertNotNull( supply.beatenShare( supply.xs[ 0 ], 10000 ) );
    }

    /** S12: the curves never cross; the better share has the better (or equal) value at every MMR of every key. */
    @Test
    public void theCurvesNeverCross() throws IOException {
        final Properties properties = new Properties();
        try ( final InputStream in = new FileInputStream( "test/resources/larva-mmr-curves-fixture.properties" ) ) {
            properties.load( in );
        }
        for ( final String name : properties.stringPropertyNames() ) {
            if ( !name.endsWith( ".higher" ) )
                continue;
            final LarvaMmrCurves.Curve curve = curve( name.substring( 0, name.length() - ".higher".length() ) );
            for ( int x = 0; x < curve.xs.length; x++ )
                for ( int q = 1; q < LarvaMmrCurves.SHARES.length; q++ )
                    assertFalse( name + " at " + curve.xs[ x ], curve.better( curve.values[ q - 1 ][ x ], curve.values[ q ][ x ] ) );
        }
    }

    @Test
    public void theProTierStartsAtProStart() {
        final LarvaMmrCurves.Curve spawned = curve( "larva.spawned.EARLY" );
        assertEquals( 7.5296d, spawned.proStart, EPS );
        assertTrue( spawned.reachesPro( 7.5296 ) );
        assertTrue( spawned.reachesPro( 7.6 ) );
        assertFalse( spawned.reachesPro( 7.5 ) );
        assertNotNull( spawned.proBeatenShare( 7.6 ) );
    }

    @Test( expected = IllegalArgumentException.class )
    public void aShortRowIsRejected() {
        final Properties properties = minimal();
        properties.setProperty( "k.p50", "1,2" );
        LarvaMmrCurves.parse( properties );
    }

    @Test( expected = IllegalArgumentException.class )
    public void aMissingRowIsRejected() {
        final Properties properties = minimal();
        properties.remove( "k.medianWorse" );
        LarvaMmrCurves.parse( properties );
    }

    @Test
    public void aMinimalCurveParses() {
        final LarvaMmrCurves.Curve curve = LarvaMmrCurves.parse( minimal() ).curve( "k" );
        assertTrue( curve.higherIsBetter );
        assertNull( curve.pro );
        assertTrue( Double.isNaN( curve.proStart ) );
        assertFalse( curve.reachesPro( 1000 ) );
    }

    private static Properties minimal() {
        final Properties properties = new Properties();
        properties.setProperty( "k.higher", "true" );
        properties.setProperty( "k.x", "2000,3000,4000" );
        for ( final double share : LarvaMmrCurves.SHARES )
            properties.setProperty( "k.p" + Math.round( share * 100 ), "1,2,3" );
        properties.setProperty( "k.medianWorse", "1,2,3" );
        properties.setProperty( "k.medianBetter", "1,2,3" );
        return properties;
    }
}
