package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.Icon;
import javax.swing.JLabel;

import org.junit.Test;

/** Epic 35: the race icon before the player's name on the replay and multi pages. */
public class LarvaRaceIconsTest {

    /** Icons that record every request and every paint; each is a filled square of the asked height. */
    private static final class RecordingIcons implements LarvaRaceIcons {

        final List< String > requests = new ArrayList<>();
        final List< int[] > paints = new ArrayList<>();

        @Override
        public Icon of( final LarvaRace race, final int height ) {
            requests.add( race + "@" + height );
            if ( race == null || race == LarvaRace.OTHER )
                return null;
            return new Icon() {
                @Override
                public void paintIcon( final Component c, final Graphics g, final int x, final int y ) {
                    paints.add( new int[] { x, y } );
                    g.setColor( Color.MAGENTA );
                    g.fillRect( x, y, height, height );
                }

                @Override
                public int getIconWidth() {
                    return height;
                }

                @Override
                public int getIconHeight() {
                    return height;
                }
            };
        }
    }

    @Test
    public void noneGivesNoIcon() {
        assertNull( LarvaRaceIcons.NONE.of( LarvaRace.ZERG, 16 ) );
    }

    /**
     * Scelight's icons need Scelight's app classes, which the tests do not have: the three races are checked in Scelight (dev command
     * {@code page-snapshot}). Here only the cases that never reach Scelight.
     */
    @Test
    public void scelightIconsGiveNoneForUnknownRacesAndNoHeight() {
        final LarvaScelightRaceIcons icons = new LarvaScelightRaceIcons();
        assertNull( icons.of( LarvaRace.OTHER, 15 ) );
        assertNull( icons.of( null, 15 ) );
        assertNull( icons.of( LarvaRace.ZERG, 0 ) );
    }

    /** The replay page: Alpha (Zerg) gets the icon at the name font's ascent, at the left pad; Beta (no race) none. */
    @Test
    public void timelinePaintsTheIconBeforeAKnownRace() {
        final RecordingIcons icons = new RecordingIcons();
        final BufferedImage with = render( icons );
        final BufferedImage without = render( LarvaRaceIcons.NONE );
        final Font nameFont = LarvaFonts.scaled( new Font( LarvaPhaseTableRenderFixture.FIXTURE_FONT_FAMILY, Font.PLAIN,
                LarvaPhaseTableRenderFixture.FIXTURE_FONT_SIZE ), Font.BOLD, LarvaTimelinePreviewComp.PLAYER_NAME_SCALE );
        final int ascent = new JLabel().getFontMetrics( nameFont ).getAscent();
        assertTrue( icons.requests.toString(), icons.requests.contains( "ZERG@" + ascent ) );
        assertTrue( icons.requests.toString(), icons.requests.contains( "null@" + ascent ) );
        assertEquals( 1, icons.paints.size() );
        assertEquals( 12, icons.paints.get( 0 )[ 0 ] );
        assertEquals( Color.MAGENTA.getRGB(), with.getRGB( 13, icons.paints.get( 0 )[ 1 ] + 1 ) );
        assertFalse( Color.MAGENTA.getRGB() == without.getRGB( 13, icons.paints.get( 0 )[ 1 ] + 1 ) );
    }

    /** The multi page: each heading has its player's race icon, which follows a font change; without icons none. */
    @Test
    public void multiHeadingsCarryTheRaceIconAndFollowTheFont() {
        final LarvaTableViewModel table = new LarvaTableViewModel( "All games", "Metric", new String[] { "Early" }, new String[] { "Row" },
                new String[][] { { "x" } } );
        final List< LarvaTableViewModel > tables = Arrays.asList( table );
        final LarvaMultiAnalysisViewModel model = new LarvaMultiAnalysisViewModel( "h", "s", "help", null, Arrays.asList(
                new LarvaMultiAnalysisViewModel.PlayerSection( "Zed", LarvaRace.ZERG, tables ),
                new LarvaMultiAnalysisViewModel.PlayerSection( "Tess", LarvaRace.TERRAN, tables ) ), Arrays.< String >asList() );

        final LarvaMultiAnalysisResultsPanel panel = new LarvaMultiAnalysisResultsPanel( model, new RecordingIcons() );
        final JLabel zed = panel.getHeadingLabel( 0 );
        assertEquals( "Zed", zed.getText() );
        assertNotNull( zed.getIcon() );
        assertEquals( zed.getFontMetrics( zed.getFont() ).getAscent(), zed.getIcon().getIconHeight() );
        assertNotNull( panel.getHeadingLabel( 1 ).getIcon() );

        zed.setFont( zed.getFont().deriveFont( zed.getFont().getSize2D() * 2f ) );
        assertEquals( zed.getFontMetrics( zed.getFont() ).getAscent(), zed.getIcon().getIconHeight() );

        assertNull( new LarvaMultiAnalysisResultsPanel( model ).getHeadingLabel( 0 ).getIcon() );
    }

    private static BufferedImage render( final LarvaRaceIcons icons ) {
        final LarvaTimelineModel fixture = LarvaPhaseTableRenderFixture.twoPlayerModel();
        final Map< String, Color > colors = new LinkedHashMap<>( fixture.getGroupColorMap() );
        final LarvaTimelineModel model = new LarvaTimelineModel( "Fixture title", "Fixture subtitle", "Fixture mode",
                fixture.getGroupOverviewLabelMap(), fixture.getPlayerPhaseTableMap(), Collections.< String, LarvaPlayerMilestones >emptyMap(),
                colors, LarvaPageLeagueFixture.customGame(), 900000L, "15:00", "empty", fixture.getRowList() );
        final LarvaTimelinePreviewComp comp = new LarvaTimelinePreviewComp();
        comp.setRaceIcons( icons );
        comp.setFont( new Font( LarvaPhaseTableRenderFixture.FIXTURE_FONT_FAMILY, Font.PLAIN, LarvaPhaseTableRenderFixture.FIXTURE_FONT_SIZE ) );
        comp.setSize( 1000, 1 );
        comp.setTimelineModel( model );
        comp.getTimeLines().clear();
        comp.setSize( 1000, comp.getPreferredSize().height );
        final BufferedImage image = new BufferedImage( 1000, comp.getHeight(), BufferedImage.TYPE_INT_RGB );
        final Graphics2D g = image.createGraphics();
        try {
            comp.paint( g );
        }
        finally {
            g.dispose();
        }
        return image;
    }
}
