package io.github.minetonight.larvasecondslostextmod;

import java.awt.Component;
import java.awt.Container;
import java.awt.Font;

import javax.swing.JComponent;
import javax.swing.UIManager;

/**
 * Sets the font size choice on a replay or multi page (Epic 31, D-01, D-03): every Swing part's font is its own font times the factor
 * (a 1.25 times larger heading stays 1.25 times larger), and the painted parts ({@link LarvaTimelinePreviewComp}, {@link LarvaTableComp})
 * also lay out at the factor. The first change of a component remembers its own font; Scelight's size puts it back, so the page is
 * the 4.6 page exactly. A component without a font of its own keeps showing its parent's. EDT only.
 */
final class LarvaTextApplier {

    /** Client property: the font a component had before the first change. */
    static final String ORIGINAL_KEY = "larva.text.original";

    /** Scelight's size when the look and feel names no label font. */
    private static final int FALLBACK_SIZE = 12;

    private LarvaTextApplier() {
    }

    /** @return Scelight's font size: the look and feel's label font, the hub dropdown's default */
    static int scelightSize() {
        final Font font = UIManager.getFont( "Label.font" );
        return font == null ? FALLBACK_SIZE : font.getSize();
    }

    /**
     * Applies the size to the page under root.
     *
     * @param size the chosen size in points, {@link LarvaFontSizes#DEFAULT} for Scelight's
     */
    static void apply( final Component root, final int size ) {
        apply( root, LarvaFontSizes.factor( size, scelightSize() ) );
    }

    /** Applies the factor to the page under root (tests). */
    static void apply( final Component root, final float factor ) {
        final LarvaTextScale text = LarvaTextScale.of( factor );
        applyTree( root, text );
    }

    private static void applyTree( final Component component, final LarvaTextScale text ) {
        if ( component instanceof JComponent ) {
            final JComponent c = (JComponent) component;
            // a component without a font of its own shows its parent's, which is already scaled: scaling it again would double it
            final Font original = c.isFontSet() ? remember( c ) : null;
            if ( original != null ) {
                final Font font = text.isOne() ? original : LarvaFonts.scaled( original, original.getStyle(), text.factor );
                if ( !font.equals( c.getFont() ) )
                    c.setFont( font );
            }
            if ( c instanceof LarvaTimelinePreviewComp ) {
                ( (LarvaTimelinePreviewComp) c ).setTextScale( text );
                return;
            }
            if ( c instanceof LarvaTableComp ) {
                ( (LarvaTableComp) c ).setTextScale( text );
                return;
            }
        }
        if ( component instanceof Container )
            for ( final Component child : ( (Container) component ).getComponents() )
                applyTree( child, text );
    }

    /** @return the component's font before the first change; {@code null} when it has none */
    private static Font remember( final JComponent c ) {
        final Object stored = c.getClientProperty( ORIGINAL_KEY );
        if ( stored instanceof Font )
            return (Font) stored;
        final Font font = c.getFont();
        if ( font != null )
            c.putClientProperty( ORIGINAL_KEY, font );
        return font;
    }
}
