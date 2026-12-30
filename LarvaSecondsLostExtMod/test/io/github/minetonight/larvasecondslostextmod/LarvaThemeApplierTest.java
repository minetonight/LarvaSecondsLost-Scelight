package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.lang.reflect.InvocationTargetException;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;

import org.junit.Test;

/** Epic 25 (S04, S05, S03 dark spots): the Swing chrome follows the theme, light puts back the 4.1.1 colors, pages repaint on a change. */
public class LarvaThemeApplierTest {

    /** A small page: a panel with a label, a button, a link-like button, a check box and a timeline, inside a scroll pane. */
    private static final class Page {

        final JPanel root = new JPanel( new BorderLayout() );
        final JLabel label = new JLabel( "Larva" );
        final JButton button = new JButton( "Open Replay..." );
        final JButton link = new JButton( "▸ Multi replay analysis" );
        final JCheckBox box = new JCheckBox( "Zerg" );
        final LarvaTimelinePreviewComp timeline = new LarvaTimelinePreviewComp();
        final JScrollPane scroll = new JScrollPane( root );

        Page() {
            link.setContentAreaFilled( false );
            final JPanel north = new JPanel();
            north.add( label );
            north.add( button );
            north.add( link );
            north.add( box );
            root.add( north, BorderLayout.NORTH );
            root.add( timeline, BorderLayout.CENTER );
        }
    }

    private static void onEdt( final Runnable r ) throws InterruptedException, InvocationTargetException {
        SwingUtilities.invokeAndWait( r );
    }

    @Test
    public void darkColorsTheChromeAndLeavesTheButtons() throws Exception {
        onEdt( new Runnable() {
            @Override
            public void run() {
                final Page page = new Page();
                final Color buttonFg = page.button.getForeground();
                final Color buttonBg = page.button.getBackground();
                LarvaThemeApplier.apply( page.root, LarvaPalette.DARK );
                assertEquals( LarvaPalette.DARK.pageBackground, page.root.getBackground() );
                assertEquals( LarvaPalette.DARK.pageBackground, page.label.getParent().getBackground() );
                assertEquals( LarvaPalette.DARK.pageBackground, page.scroll.getViewport().getBackground() );
                assertEquals( LarvaPalette.DARK.pageText, page.label.getForeground() );
                assertEquals( LarvaPalette.DARK.pageText, page.link.getForeground() );
                assertEquals( LarvaPalette.DARK.pageText, page.box.getForeground() );
                assertEquals( "a real button keeps Scelight's look", buttonFg, page.button.getForeground() );
                assertEquals( buttonBg, page.button.getBackground() );
                assertSame( LarvaPalette.DARK, page.timeline.getPalette() );
                assertEquals( LarvaPalette.DARK.contentBackground, page.timeline.getBackground() );
            }
        } );
    }

    @Test
    public void lightPutsBackTheOriginalColors() throws Exception {
        onEdt( new Runnable() {
            @Override
            public void run() {
                final Page page = new Page();
                final Color rootBg = page.root.getBackground();
                final Color labelFg = page.label.getForeground();
                final Color linkFg = page.link.getForeground();
                final Color viewportBg = page.scroll.getViewport().getBackground();
                LarvaThemeApplier.apply( page.root, LarvaPalette.DARK );
                LarvaThemeApplier.apply( page.root, LarvaPalette.LIGHT );
                assertEquals( rootBg, page.root.getBackground() );
                assertEquals( labelFg, page.label.getForeground() );
                assertEquals( linkFg, page.link.getForeground() );
                assertEquals( viewportBg, page.scroll.getViewport().getBackground() );
                assertSame( LarvaPalette.LIGHT, page.timeline.getPalette() );
                assertEquals( LarvaPalette.LIGHT.contentBackground, page.timeline.getBackground() );
            }
        } );
    }

    @Test
    public void aBoundPageFollowsTheThemeWhileDisplayableOnly() throws Exception {
        onEdt( new Runnable() {
            @Override
            public void run() {
                final LarvaThemeManager manager = new LarvaThemeManager( null );
                final Page page = new Page();
                LarvaThemeBinding.bind( page.root, manager );
                assertEquals( "themed when bound", LarvaPalette.DARK.pageText, page.label.getForeground() );
                assertFalse( LarvaThemeBinding.of( page.label ).isListening() );

                final JFrame frame = new JFrame();
                try {
                    frame.add( page.scroll );
                    frame.pack(); // displayable, not shown
                    assertTrue( LarvaThemeBinding.of( page.root ).isListening() );
                    assertEquals( 1, manager.getListenerCount() );
                    manager.setTheme( LarvaTheme.LIGHT );
                    assertSame( LarvaPalette.LIGHT, page.timeline.getPalette() );
                    assertEquals( "the scroll pane Scelight wraps around a page", page.scroll.getViewport().getBackground(),
                            page.label.getParent().getBackground() );
                } finally {
                    frame.dispose();
                }
                assertEquals( "a closed page is not held", 0, manager.getListenerCount() );
                manager.setTheme( LarvaTheme.DARK );
                assertSame( "no repaint while closed", LarvaPalette.LIGHT, page.timeline.getPalette() );
                frame.pack();
                assertSame( "caught up when shown again", LarvaPalette.DARK, page.timeline.getPalette() );
                frame.dispose();
            }
        } );
    }

    @Test
    public void refreshThemesComponentsAddedLater() throws Exception {
        onEdt( new Runnable() {
            @Override
            public void run() {
                final Page page = new Page();
                LarvaThemeBinding.bind( page.root, new LarvaThemeManager( null ) );
                final JLabel later = new JLabel( "result" );
                page.root.add( later, BorderLayout.SOUTH );
                LarvaThemeBinding.refresh( later );
                assertEquals( LarvaPalette.DARK.pageText, later.getForeground() );
                LarvaThemeBinding.refresh( new JLabel( "not on a page" ) ); // no-op
            }
        } );
    }

    @Test
    public void theHubSwitchAndTheThemeMoveTogether() throws Exception {
        onEdt( new Runnable() {
            @Override
            public void run() {
                final LarvaThemeManager manager = new LarvaThemeManager( null );
                final LarvaHubPageComp hub = new LarvaHubPageComp( new LarvaHubPageCompTest.FakeActions(), new JLabel( "?" ), null, null,
                        manager );
                final JCheckBox box = hub.getThemeBox();
                assertNotNull( box );
                assertEquals( LarvaHubPageComp.DARK_THEME_LABEL, box.getText() );
                assertTrue( "dark by default", box.isSelected() );
                box.setSelected( false );
                assertSame( LarvaTheme.LIGHT, manager.getTheme() );
                manager.setTheme( LarvaTheme.DARK );
                assertTrue( "a theme set elsewhere moves the switch", box.isSelected() );
                assertEquals( null, new LarvaHubPageComp( new LarvaHubPageCompTest.FakeActions(), new JLabel( "?" ), null ).getThemeBox() );
            }
        } );
    }

    @Test
    public void theHubFontSizeAndTheSettingMoveTogether() throws Exception {
        onEdt( new Runnable() {
            @Override
            public void run() {
                final LarvaThemeManager manager = new LarvaThemeManager( null );
                final LarvaHubPageComp hub = new LarvaHubPageComp( new LarvaHubPageCompTest.FakeActions(), new JLabel( "?" ), null, null,
                        manager );
                final javax.swing.JComboBox< Integer > box = hub.getFontSizeBox();
                assertNotNull( box );
                final int scelight = hub.scelightFontSize();
                assertEquals( "Scelight's size by default", Integer.valueOf( scelight ), box.getSelectedItem() );
                box.setSelectedItem( 18 );
                assertEquals( 18, manager.getFontSize() );
                box.setSelectedItem( scelight );
                assertEquals( "Scelight's size is stored as the default", LarvaFontSizes.DEFAULT, manager.getFontSize() );
                manager.setFontSize( 14 );
                assertEquals( "a size set elsewhere moves the dropdown", Integer.valueOf( 14 ), box.getSelectedItem() );
                assertEquals( null, new LarvaHubPageComp( new LarvaHubPageCompTest.FakeActions(), new JLabel( "?" ), null ).getFontSizeBox() );
            }
        } );
    }

    @Test
    public void darkPaintsDarkTablesAndRails() throws Exception {
        onEdt( new Runnable() {
            @Override
            public void run() {
                final LarvaTableComp table = new LarvaTableComp( LarvaPhaseTableViewModels.fromPlayerPhaseTable( LarvaPhaseTableRenderFixture.fullTable(
                        "A" ), null ) );
                table.setPalette( LarvaPalette.DARK );
                table.setFont( new java.awt.Font( java.awt.Font.SANS_SERIF, java.awt.Font.PLAIN, 12 ) ); // no parent gives one
                final Dimension size = table.getPreferredSize();
                table.setSize( size );
                final BufferedImage image = new BufferedImage( size.width, size.height, BufferedImage.TYPE_INT_RGB );
                final Graphics2D g = image.createGraphics();
                table.paint( g );
                g.dispose();
                assertTrue( "dark header cells", count( image, LarvaPalette.DARK.tableHeader ) > 100 );
                assertTrue( "dark rows", count( image, LarvaPalette.DARK.tableRow ) + count( image, LarvaPalette.DARK.tableAltRow ) > 1000 );
                assertEquals( "no light header left", 0, count( image, LarvaPalette.LIGHT.tableHeader ) );
                assertEquals( 0, count( image, LarvaPalette.LIGHT.tableAltRow ) );
            }
        } );
        final BufferedImage rail = new BufferedImage( 100, 40, BufferedImage.TYPE_INT_RGB );
        final Graphics2D g = rail.createGraphics();
        LarvaRailStyle.paintTrack( g, LarvaPalette.DARK, 10, 10, 80, 16, LarvaRailStyle.BAR_ARC, LarvaPalette.DARK.outline );
        g.dispose();
        assertEquals( "dark rail track", LarvaPalette.DARK.lifetimeRail.getRGB() & 0xFFFFFF, rail.getRGB( 50, 18 ) & 0xFFFFFF );
    }

    private static int count( final BufferedImage image, final Color color ) {
        final int rgb = color.getRGB() & 0xFFFFFF;
        int n = 0;
        for ( int y = 0; y < image.getHeight(); y++ )
            for ( int x = 0; x < image.getWidth(); x++ )
                if ( ( image.getRGB( x, y ) & 0xFFFFFF ) == rgb )
                    n++;
        return n;
    }
}
