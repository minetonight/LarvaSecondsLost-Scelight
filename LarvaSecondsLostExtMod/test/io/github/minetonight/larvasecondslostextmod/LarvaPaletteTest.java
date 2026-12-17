package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import io.github.minetonight.larvasecondslostextmod.resources.ResourceBankLevel;

import java.awt.Color;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;

import org.junit.Test;

/** Epic 25 (S01): the light palette is 4.1.1's, the dark one is readable, and no color is defined outside the palette. */
public class LarvaPaletteTest {

    @Test
    public void lightIsTheColorsOf411() {
        final LarvaPalette p = LarvaPalette.LIGHT;
        assertNull( "the light theme leaves Nimbus's panels alone", p.pageBackground );
        assertNull( p.pageText );
        assertNull( p.tooltipBackground );
        assertEquals( Color.WHITE, p.contentBackground );
        assertEquals( new Color( 212, 212, 212 ), p.contentBorder );
        assertEquals( new Color( 214, 219, 226 ), p.rail );
        assertEquals( new Color( 194, 201, 210 ), p.lifetimeRail );
        assertEquals( new Color( 90, 90, 90 ), p.outline );
        assertEquals( Color.BLACK, p.marker );
        assertEquals( new Color( 235, 241, 248 ), p.tableHeader );
        assertEquals( new Color( 248, 250, 252 ), p.tableAltRow );
        assertEquals( new Color( 207, 214, 222 ), p.tableGrid );
        assertEquals( new Color( 90, 90, 90 ), p.tableText );
        assertEquals( new Color( 96, 125, 139 ), p.busyOther );
        assertEquals( new Color( 16, 36, 94 ), p.mule );
        assertEquals( new Color( 106, 76, 147 ), p.supplyRailOutline );
        assertEquals( "#c62828", p.tooltipWarningHex );
        assertEquals( p.rail, p.resourceLevelColor( ResourceBankLevel.values()[ 0 ] ) );
        assertEquals( new Color( 63, 33, 140 ), p.resourceLevelColor( ResourceBankLevel.INDIGO ) );
    }

    @Test
    public void lightPlayerNamesDarkenBrightColorsAs411() {
        final LarvaPalette p = LarvaPalette.LIGHT;
        assertEquals( new Color( 0, 66, 255 ), p.playerNameColor( new Color( 0, 66, 255 ) ) );
        assertEquals( new Color( 250, 250, 20 ).darker(), p.playerNameColor( new Color( 250, 250, 20 ) ) );
        assertEquals( Color.WHITE.darker().darker(), p.playerNameColor( Color.WHITE ) );
        assertNull( p.playerNameColor( null ) );
    }

    @Test
    public void darkTextsAreReadable() {
        final LarvaPalette p = LarvaPalette.DARK;
        assertReadable( "page text", p.pageText, p.pageBackground, 4.5 );
        assertReadable( "subtle text", p.subtleText, p.contentBackground, 4.5 );
        assertReadable( "group text", p.groupText, p.contentBackground, 4.5 );
        assertReadable( "overview text", p.overviewText, p.contentBackground, 4.5 );
        assertReadable( "table text on rows", p.tableText, p.tableRow, 4.5 );
        assertReadable( "table text on alternate rows", p.tableText, p.tableAltRow, 4.5 );
        assertReadable( "table text on the header", p.tableText, p.tableHeader, 4.5 );
        assertReadable( "tooltip", p.tooltipText, p.tooltipBackground, 4.5 );
        assertReadable( "the outline, drawn as label text too", p.outline, p.contentBackground, 4.5 );
        assertReadable( "the warning red in tooltips", Color.decode( p.tooltipWarningHex ), p.tooltipBackground, 3.0 );
        assertReadable( "the hint stays subtle but visible", p.hintText, p.contentBackground, 3.0 );
        assertReadable( "markers on the track", p.marker, p.lifetimeRail, 4.5 );
    }

    @Test
    public void darkPlayerNamesAreLightened() {
        final LarvaPalette p = LarvaPalette.DARK;
        for ( final Color player : new Color[] { new Color( 0, 66, 255 ), new Color( 180, 20, 30 ), new Color( 84, 0, 129 ),
                new Color( 22, 128, 0 ), Color.BLACK } )
            assertTrue( player + " is readable", LarvaPalette.relativeLuminance( p.playerNameColor( player ) ) >= LarvaPalette.MIN_DARK_NAME_LUMINANCE );
        final Color light = new Color( 235, 225, 41 );
        assertEquals( "a light color stays", light, p.playerNameColor( light ) );
    }

    @Test
    public void darkKeepsTheDataHues() {
        assertEquals( LarvaPalette.LIGHT.lostTime, LarvaPalette.DARK.lostTime );
        assertEquals( LarvaPalette.LIGHT.producing, LarvaPalette.DARK.producing );
        assertEquals( LarvaPalette.LIGHT.chrono, LarvaPalette.DARK.chrono );
        assertEquals( LarvaPalette.LIGHT.queenTraining, LarvaPalette.DARK.queenTraining );
        assertEquals( LarvaPalette.LIGHT.resourceLevelColor( ResourceBankLevel.INDIGO ), LarvaPalette.DARK.resourceLevelColor( ResourceBankLevel.INDIGO ) );
        assertEquals( "the empty level is the dark track", LarvaPalette.DARK.rail, LarvaPalette.DARK.resourceLevelColor( ResourceBankLevel.values()[ 0 ] ) );
    }

    /** Every painted color comes from the palette; only the player colors of the replay are made elsewhere. */
    @Test
    public void noColorIsDefinedOutsideThePalette() throws IOException {
        final List< String > hits = new ArrayList<>();
        Files.walkFileTree( Paths.get( "src" ), new SimpleFileVisitor< Path >() {
            @Override
            public FileVisitResult visitFile( final Path file, final BasicFileAttributes attributes ) throws IOException {
                final String name = file.getFileName().toString();
                if ( !name.endsWith( ".java" ) || name.equals( "LarvaPalette.java" ) || name.equals( "ReplaySummaryService.java" ) )
                    return FileVisitResult.CONTINUE;
                int line = 0;
                for ( final String text : Files.readAllLines( file, StandardCharsets.UTF_8 ) ) {
                    line++;
                    if ( text.contains( "new Color(" ) || text.matches( ".*Color\\.(WHITE|BLACK|GRAY|LIGHT_GRAY|DARK_GRAY|RED|GREEN|BLUE)\\b.*" )
                            || text.matches( ".*#[0-9a-fA-F]{6}\\b.*" ) )
                        hits.add( file + ":" + line + ": " + text.trim() );
                }
                return FileVisitResult.CONTINUE;
            }
        } );
        assertTrue( "colors outside LarvaPalette: " + hits, hits.isEmpty() );
    }

    private static void assertReadable( final String what, final Color text, final Color background, final double minimum ) {
        final double contrast = LarvaPalette.contrast( text, background );
        assertTrue( what + ": contrast " + String.format( "%.2f", contrast ) + " < " + minimum, contrast >= minimum );
    }
}
