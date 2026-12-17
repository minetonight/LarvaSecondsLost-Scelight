package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import org.junit.Test;

/** E23-S28: the timeline legend resource, its tick thresholds from {@link LarvaGameClock}, impersonal text. */
public class LarvaTimelineLegendTest {

    private static String legend() throws IOException {
        return legend( LarvaTimelineLegend.ZERG );
    }

    private static String legend( final String resource ) throws IOException {
        try ( final InputStream in = LarvaTimelineLegend.class.getResourceAsStream( resource ) ) {
            assertNotNull( "legend resource missing: " + resource, in );
            final ByteArrayOutputStream out = new ByteArrayOutputStream();
            final byte[] buffer = new byte[ 4096 ];
            for ( int n; ( n = in.read( buffer ) ) > 0; )
                out.write( buffer, 0, n );
            return LarvaTimelineLegend.plainText( new String( out.toByteArray(), StandardCharsets.UTF_8 ) );
        }
    }

    @Test
    public void tickThresholdsComeFromTheGameClock() throws IOException {
        assertEquals( "10.7s", LarvaTimelineLegend.larvaTickText() );
        assertEquals( "28.6s", LarvaTimelineLegend.injectTickText() );
        final String text = legend();
        assertTrue( text, text.contains( LarvaTimelineLegend.larvaTickText() ) );
        assertTrue( text, text.contains( LarvaTimelineLegend.injectTickText() ) );
        assertTrue( text, text.contains( LarvaGameClock.LARVA_SPAWN_LOOPS + " game loops" ) );
        assertTrue( text, text.contains( LarvaGameClock.INJECT_CYCLE_LOOPS + " game loops" ) );
        assertFalse( "old thresholds", text.contains( "11s" ) || text.contains( "29s" ) || text.contains( "LARVA_PERIOD" ) );
    }

    @Test
    public void legendIsImpersonalAndCoversTheRails() throws IOException {
        final String text = legend();
        assertFalse( text, text.matches( "(?i).*\\byou(r)?\\b.*" ) );
        for ( final String part : new String[] { "Phase table", "Red bars", "Green lane", "Dark red lane", "Supply Management", "Overlords lane",
                "Larva spent", "Hover" } )
            assertTrue( part, text.contains( part ) );
    }

    @Test
    public void theLegendsShareTheAllPlayersSectionAndKeepToTheirRace() throws IOException {
        final String zerg = legend( LarvaTimelineLegend.ZERG );
        final String terran = legend( LarvaTimelineLegend.TERRAN );
        final String protoss = legend( LarvaTimelineLegend.PROTOSS );
        final String common = zerg.substring( 0, zerg.indexOf( "Zerg :" ) );
        assertTrue( common, common.startsWith( "All players" ) && common.contains( "Phase table" ) );
        assertEquals( common, terran.substring( 0, terran.indexOf( "Terran :" ) ) );
        assertEquals( common, protoss.substring( 0, protoss.indexOf( "Protoss :" ) ) );
        for ( final String text : new String[] { zerg, terran, protoss } )
            assertFalse( text.matches( "(?i).*\\byou(r)?\\b.*" ) );
        for ( final String part : new String[] { "Production capacity", "Group all-idle", "Third base timing", "army supply at 8:00", "Energy lane",
                "Readouts", "Research" } ) {
            assertTrue( part, terran.contains( part ) );
            assertTrue( part, protoss.contains( part ) );
        }
        for ( final String part : new String[] { "MULE gap", "reactor slots", "tech lab", "supply drop" } )
            assertTrue( part, terran.contains( part ) );
        for ( final String part : new String[] { "Chrono boost", "chrono gap", "Chrono efficiency", "warp gate" } )
            assertTrue( part, protoss.contains( part ) || protoss.contains( part.substring( 0, 1 ).toUpperCase() + part.substring( 1 ) ) );
        assertFalse( "no chrono in the Terran legend", terran.toLowerCase().contains( "chrono" ) );
        assertFalse( "no MULE in the Protoss legend", protoss.contains( "MULE" ) );
        assertTrue( "the Zerg research group", zerg.contains( "Research" ) );
        assertFalse( "no T/P items in the Zerg legend", zerg.contains( "Production rails" ) || zerg.contains( "Energy lane" ) );
        for ( final String text : new String[] { terran, protoss } )
            assertFalse( "no larva items in a T/P legend", text.contains( "Red bars" ) || text.contains( "missed inject" ) );
    }

    @Test
    public void theTitleRowShowsTheReplaysRacesInZergTerranProtossOrder() {
        assertEquals( Arrays.asList( LarvaRace.ZERG, LarvaRace.PROTOSS ),
                LarvaTimelineLegend.racesOf( Arrays.asList( LarvaRace.PROTOSS, LarvaRace.ZERG ) ) );
        assertEquals( Arrays.asList( LarvaRace.TERRAN ), LarvaTimelineLegend.racesOf( Arrays.asList( LarvaRace.TERRAN, LarvaRace.TERRAN ) ) );
        assertEquals( Arrays.asList( LarvaRace.TERRAN, LarvaRace.PROTOSS ),
                LarvaTimelineLegend.racesOf( Arrays.asList( LarvaRace.PROTOSS, LarvaRace.OTHER, LarvaRace.TERRAN ) ) );
        assertTrue( LarvaTimelineLegend.racesOf( null ).isEmpty() );
    }

    @Test
    public void plainTextDropsTagsAndEntities() {
        assertEquals( "a b & c", LarvaTimelineLegend.plainText( "<p>a <b>b</b></p>\n &amp; c" ) );
        assertEquals( "", LarvaTimelineLegend.plainText( null ) );
    }
}
