package io.github.minetonight.larvasecondslostextmod;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;

import javax.swing.AbstractButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JViewport;
import javax.swing.SwingUtilities;

/**
 * Colors the Swing chrome of a Larva page with a palette (Epic 25, 3.4): panel and viewport backgrounds, label, check box, radio and text
 * area texts, link-like buttons (no content area). Real buttons, progress bars and other Nimbus widgets keep Scelight's look (OQ-1). The
 * painted parts get the palette itself ({@link LarvaTimelinePreviewComp}, {@link LarvaTableComp}).
 *
 * <p>The first change of a component remembers its own colors; the light theme puts those back, so light is the 4.1.1 page exactly. The
 * page's own scroll pane, which Scelight wraps around every page, is colored too. EDT only.</p>
 */
final class LarvaThemeApplier {

    /** Client property: the colors a component had before the first themed change. */
    static final String ORIGINAL_KEY = "larva.theme.original";

    private LarvaThemeApplier() {
    }

    /** Applies the palette to the page under root and to the scroll pane around it. */
    static void apply( final JComponent root, final LarvaPalette palette ) {
        applyTree( root, palette );
        final JScrollPane scroll = (JScrollPane) SwingUtilities.getAncestorOfClass( JScrollPane.class, root );
        if ( scroll != null ) {
            paintBackground( scroll, palette );
            paintBackground( scroll.getViewport(), palette );
        }
    }

    private static void applyTree( final Component component, final LarvaPalette palette ) {
        if ( component instanceof LarvaTimelinePreviewComp ) {
            ( (LarvaTimelinePreviewComp) component ).setPalette( palette );
            return;
        }
        if ( component instanceof LarvaTableComp ) {
            ( (LarvaTableComp) component ).setPalette( palette );
            return;
        }
        if ( !( component instanceof JComponent ) )
            return;
        final JComponent c = (JComponent) component;
        if ( c instanceof JPanel || c instanceof JViewport || c instanceof JScrollPane )
            paintBackground( c, palette );
        else if ( isText( c ) )
            paintText( c, palette );
        else
            return; // Nimbus widget (button, progress bar, ...): left as Scelight draws it, children too
        if ( c instanceof Container )
            for ( final Component child : ( (Container) c ).getComponents() )
                applyTree( child, palette );
    }

    /** Text-only components; a button without a content area reads as a link (the hub's section toggle). */
    private static boolean isText( final JComponent c ) {
        if ( c instanceof JLabel || c instanceof JCheckBox || c instanceof JRadioButton || c instanceof JTextArea )
            return true;
        return c instanceof AbstractButton && !( (AbstractButton) c ).isContentAreaFilled();
    }

    private static void paintBackground( final JComponent c, final LarvaPalette palette ) {
        final Original original = remember( c );
        c.setBackground( palette.pageBackground == null ? original.background : palette.pageBackground );
    }

    private static void paintText( final JComponent c, final LarvaPalette palette ) {
        final Original original = remember( c );
        c.setForeground( palette.pageText == null ? original.foreground : palette.pageText );
        if ( c instanceof JCheckBox || c instanceof JRadioButton )
            c.setBackground( palette.pageBackground == null ? original.background : palette.pageBackground );
        if ( c instanceof JTextArea )
            ( (JTextArea) c ).setCaretColor( palette.pageText == null ? original.foreground : palette.pageText );
    }

    private static Original remember( final JComponent c ) {
        Object stored = c.getClientProperty( ORIGINAL_KEY );
        if ( !( stored instanceof Original ) ) {
            stored = new Original( c.getBackground(), c.getForeground() );
            c.putClientProperty( ORIGINAL_KEY, stored );
        }
        return (Original) stored;
    }

    /** The colors before the first themed change ({@code null}: inherited from the parent). */
    private static final class Original {

        final Color background;

        final Color foreground;

        Original( final Color background, final Color foreground ) {
            this.background = background;
            this.foreground = foreground;
        }
    }
}
