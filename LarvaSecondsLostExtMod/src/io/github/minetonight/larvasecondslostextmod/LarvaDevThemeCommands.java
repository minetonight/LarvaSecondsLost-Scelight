package io.github.minetonight.larvasecondslostextmod;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;

/**
 * Dev commands for the theme of the Larva pages (Epic 25, 3.7).
 *
 * <ul>
 * <li>{@code theme-state}: the theme, its file, the listening pages, the hub switch and the hub's colors</li>
 * <li>{@code theme dark|light}: sets the theme as the hub switch does</li>
 * <li>{@code font-size <points>|default}: sets the font size of the replay and multi pages as the hub dropdown does (Epic 31)</li>
 * <li>{@code window-snapshot <png>}: paints Scelight's window content (the selected page with Scelight's frame around it) into a PNG, to
 * review both themes; nothing outside that window</li>
 * </ul>
 */
final class LarvaDevThemeCommands {

    private final LarvaSecondsLostModule module;

    private LarvaDevThemeCommands( final LarvaSecondsLostModule module ) {
        this.module = module;
    }

    static void registerAll( final LarvaDevCommandRegistry registry, final LarvaSecondsLostModule module ) {
        final LarvaDevThemeCommands c = new LarvaDevThemeCommands( module );
        registry.register( c.state() );
        registry.register( c.set() );
        registry.register( c.fontSize() );
        registry.register( c.windowSnapshot() );
    }

    private LarvaDevCommand state() {
        return new EdtCommand( "theme-state" ) {
            @Override
            public LarvaDevCommandResult execute( final List< String > args ) {
                return LarvaDevCommandResult.ok( "theme=" + manager().getTheme().key, describe() );
            }
        };
    }

    private LarvaDevCommand set() {
        return new EdtCommand( "theme" ) {
            @Override
            public LarvaDevCommandResult execute( final List< String > args ) {
                if ( args.size() != 1 || !( "dark".equals( args.get( 0 ) ) || "light".equals( args.get( 0 ) ) ) )
                    return LarvaDevCommandResult.fail( "usage: theme dark|light" );
                manager().setTheme( LarvaTheme.of( args.get( 0 ) ) );
                return LarvaDevCommandResult.ok( "theme=" + manager().getTheme().key, describe() );
            }
        };
    }

    private LarvaDevCommand fontSize() {
        return new EdtCommand( "font-size" ) {
            @Override
            public LarvaDevCommandResult execute( final List< String > args ) {
                if ( args.size() != 1 )
                    return LarvaDevCommandResult.fail( "usage: font-size <points>|default" );
                final int size = "default".equals( args.get( 0 ) ) ? LarvaFontSizes.DEFAULT : LarvaFontSizes.parse( args.get( 0 ) );
                if ( size == LarvaFontSizes.DEFAULT && !"default".equals( args.get( 0 ) ) )
                    return LarvaDevCommandResult.fail( "not an offered size: " + args.get( 0 ) + " (" + java.util.Arrays.toString( LarvaFontSizes.OPTIONS ) + ")" );
                manager().setFontSize( size );
                return LarvaDevCommandResult.ok( "fontSize=" + fontSizeText(), describe() );
            }
        };
    }

    private String fontSizeText() {
        final int size = manager().getFontSize();
        return size == LarvaFontSizes.DEFAULT ? "default (" + LarvaTextApplier.scelightSize() + ")" : Integer.toString( size );
    }

    private LarvaDevCommand windowSnapshot() {
        return new EdtCommand( "window-snapshot" ) {
            @Override
            public LarvaDevCommandResult execute( final List< String > args ) {
                if ( args.size() != 1 )
                    return LarvaDevCommandResult.fail( "usage: window-snapshot <png>" );
                final java.awt.Window window = SwingUtilities.getWindowAncestor( module.services.getMainFrame().getMultiPageComp().asComponent() );
                if ( !( window instanceof javax.swing.RootPaneContainer ) )
                    return LarvaDevCommandResult.fail( "no Scelight window" );
                final java.awt.Container content = ( (javax.swing.RootPaneContainer) window ).getRootPane();
                final java.awt.image.BufferedImage image = new java.awt.image.BufferedImage( Math.max( 1, content.getWidth() ), Math.max( 1,
                        content.getHeight() ), java.awt.image.BufferedImage.TYPE_INT_RGB );
                final java.awt.Graphics2D g = image.createGraphics();
                try {
                    content.paint( g );
                } finally {
                    g.dispose();
                }
                try {
                    javax.imageio.ImageIO.write( image, "png", new java.io.File( args.get( 0 ) ) );
                } catch ( final java.io.IOException e ) {
                    return LarvaDevCommandResult.fail( "cannot write " + args.get( 0 ) + ": " + e.getMessage() );
                }
                return LarvaDevCommandResult.ok( "wrote " + args.get( 0 ) + " " + image.getWidth() + "x" + image.getHeight() );
            }
        };
    }

    private LarvaThemeManager manager() {
        return module.getThemeManager();
    }

    private List< String > describe() {
        final List< String > lines = new ArrayList< String >();
        final LarvaThemeStore store = manager().getStore();
        lines.add( "file: " + ( store == null || store.getFile() == null ? "none (not remembered)" : store.getFile().getFileName() ) );
        lines.add( "listeners: " + manager().getListenerCount() + " (the hub switch and every displayable page)" );
        lines.add( "font size: " + fontSizeText() + ", listeners: " + manager().getFontSizeListenerCount()
                + " (the hub dropdown and every displayable replay or multi page)" );
        final LarvaHubPageComp hub = module.getHubComp();
        if ( hub == null ) {
            lines.add( "hub: not created yet" );
            return lines;
        }
        lines.add( "hub switch: " + ( hub.getThemeBox() == null ? "none" : hub.getThemeBox().isSelected() ? "checked" : "unchecked" ) );
        lines.add( "hub background: " + rgb( hub.getBackground() ) + ", bound: " + ( LarvaThemeBinding.of( hub ) != null ) );
        final JScrollPane scroll = (JScrollPane) SwingUtilities.getAncestorOfClass( JScrollPane.class, hub );
        lines.add( "hub viewport: " + ( scroll == null ? "none" : rgb( scroll.getViewport().getBackground() ) ) );
        if ( hub.getThemeBox() != null )
            lines.add( "switch text: " + rgb( hub.getThemeBox().getForeground() ) );
        if ( hub.getFontSizeBox() != null )
            lines.add( "font size dropdown: " + hub.getFontSizeBox().getSelectedItem() );
        return lines;
    }

    private static String rgb( final Color color ) {
        return color == null ? "null" : color.getRed() + "," + color.getGreen() + "," + color.getBlue();
    }

    /** A command run on the EDT, as the theme and the pages need. */
    private abstract static class EdtCommand implements LarvaDevCommand {

        private final String name;

        EdtCommand( final String name ) {
            this.name = name;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public boolean runsOnEdt() {
            return true;
        }
    }
}
