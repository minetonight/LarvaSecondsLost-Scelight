package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import javax.swing.JLabel;
import javax.swing.JPopupMenu;

import org.junit.Test;

/**
 * Epic 25 follow-ups (maintainer 2026-12-17): the help, legend and tip popups are dark in the dark theme (OQ-2), and their texts name the
 * colors as the theme shows them (OQ-8).
 */
public class LarvaThemedHelpTest {

    private static final String[] TEXTS = { "help/larva-module-help.html", LarvaTimelineLegend.ZERG, LarvaTimelineLegend.TERRAN,
            LarvaTimelineLegend.PROTOSS };

    private static String resource( final String path ) {
        try ( InputStream in = LarvaSecondsLostModule.class.getResourceAsStream( path );
                Scanner scanner = new Scanner( in, StandardCharsets.UTF_8.name() ) ) {
            return scanner.useDelimiter( "\\A" ).next();
        } catch ( final java.io.IOException e ) {
            throw new IllegalStateException( e );
        }
    }

    @Test
    public void theLightThemeKeepsTheTexts() {
        for ( final String path : TEXTS )
            assertEquals( path, resource( path ), LarvaThemedHtml.forPalette( resource( path ), LarvaPalette.LIGHT ) );
    }

    @Test
    public void theDarkThemeNamesTheLighterTicks() {
        for ( final String path : TEXTS ) {
            final String dark = LarvaThemedHtml.forPalette( resource( path ), LarvaPalette.DARK );
            assertFalse( path + " still says navy", dark.toLowerCase().contains( "navy" ) );
            assertFalse( path + " still says dark teal", dark.contains( "dark teal" ) );
            assertFalse( path + " still says dark red-orange", dark.contains( "dark red-orange" ) );
        }
        assertTrue( LarvaThemedHtml.forPalette( resource( TEXTS[ 0 ] ), LarvaPalette.DARK ).contains( "<b>light blue</b> MULE or chrono boost" ) );
    }

    @Test
    public void aPopupIsPaintedInTheTooltipColorsInTheDarkThemeOnly() {
        final JPopupMenu light = popup();
        final JLabel lightText = (JLabel) light.getComponent( 0 );
        final java.awt.Color before = lightText.getBackground();
        LarvaThemedPopupIcon.paint( light, LarvaPalette.LIGHT );
        assertFalse( lightText.isOpaque() );
        assertEquals( before, lightText.getBackground() );

        final JPopupMenu dark = popup();
        final java.awt.Insets insets = dark.getInsets();
        LarvaThemedPopupIcon.paint( dark, LarvaPalette.DARK );
        final JLabel darkText = (JLabel) dark.getComponent( 0 );
        assertTrue( darkText.isOpaque() );
        assertEquals( LarvaPalette.DARK.tooltipBackground, darkText.getBackground() );
        assertEquals( LarvaPalette.DARK.tooltipText, darkText.getForeground() );
        assertEquals( "the popup keeps its size", Math.max( 1, insets.top ), dark.getInsets().top );
    }

    private static JPopupMenu popup() {
        final JPopupMenu popup = new JPopupMenu();
        final JLabel text = new JLabel( "<html><h2>Larva Module Help</h2>help</html>" );
        text.setOpaque( false );
        popup.add( text );
        return popup;
    }
}
