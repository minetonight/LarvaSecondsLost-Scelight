package io.github.minetonight.larvasecondslostextmod;

import hu.scelightapibase.gui.comp.IPopupIcon;

import java.awt.Component;
import java.awt.Container;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPopupMenu;
import javax.swing.SwingUtilities;

/**
 * Scelight's help and tip popups (the module help, the legends, the Multi Analysis tip) in the dark theme (maintainer 2026-12-17, OQ-2 of
 * epic 25: "make it dark"). Scelight builds a new popup on every show, a {@link JPopupMenu} with one HTML label, opened on the icon; this
 * listener runs after Scelight's and paints that popup in the palette's tooltip colors. The light theme leaves it as Scelight draws it.
 */
final class LarvaThemedPopupIcon {

    private LarvaThemedPopupIcon() {
    }

    /** @return the icon's label, whose popup follows the theme; as Scelight draws it without a theme manager */
    static JLabel label( final IPopupIcon icon, final LarvaThemeManager themes ) {
        final JLabel label = icon.asLabel();
        if ( themes == null )
            return label;
        label.addMouseListener( new MouseAdapter() {
            @Override
            public void mousePressed( final MouseEvent event ) {
                later();
            }

            @Override
            public void mouseEntered( final MouseEvent event ) {
                later();
            }

            private void later() {
                SwingUtilities.invokeLater( new Runnable() {
                    @Override
                    public void run() {
                        for ( final JPopupMenu popup : showingPopupsOf( label ) )
                            paint( popup, themes.getPalette() );
                    }
                } );
            }
        } );
        return label;
    }

    /**
     * Paints the popup in the palette's tooltip colors: its label opaque, its border a line in the content border's color padded to the
     * border's old size (so the popup keeps its size). No-op in the light theme.
     */
    static void paint( final JPopupMenu popup, final LarvaPalette palette ) {
        if ( palette.tooltipBackground == null )
            return;
        final Insets insets = popup.getInsets();
        popup.setBackground( palette.tooltipBackground );
        popup.setBorder( BorderFactory.createCompoundBorder( BorderFactory.createLineBorder( palette.contentBorder ),
                BorderFactory.createMatteBorder( Math.max( 0, insets.top - 1 ), Math.max( 0, insets.left - 1 ), Math.max( 0, insets.bottom - 1 ),
                        Math.max( 0, insets.right - 1 ), palette.tooltipBackground ) ) );
        for ( final Component child : popup.getComponents() )
            if ( child instanceof JLabel ) {
                final JLabel text = (JLabel) child;
                text.setOpaque( true );
                text.setBackground( palette.tooltipBackground );
                text.setForeground( palette.tooltipText );
            }
        popup.repaint();
    }

    /** @return the showing popups opened on the component, in every window (a popup can be a window of its own) */
    static List< JPopupMenu > showingPopupsOf( final Component invoker ) {
        final List< JPopupMenu > popups = new ArrayList<>();
        for ( final Window window : Window.getWindows() )
            if ( window.isShowing() )
                collect( window, invoker, popups );
        return popups;
    }

    private static void collect( final Container container, final Component invoker, final List< JPopupMenu > popups ) {
        for ( final Component child : container.getComponents() ) {
            if ( child instanceof JPopupMenu && ( (JPopupMenu) child ).getInvoker() == invoker && child.isShowing() )
                popups.add( (JPopupMenu) child );
            else if ( child instanceof Container )
                collect( (Container) child, invoker, popups );
        }
    }
}
