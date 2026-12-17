package io.github.minetonight.larvasecondslostextmod;

import java.awt.Font;
import java.util.HashMap;
import java.util.Map;

/**
 * Derived fonts, made once per base font and style (2026-12-16). On Java 8, {@link Font#deriveFont(int)} of a look-and-feel font (a
 * composite font) builds a new {@code sun.font.CompositeFont} with its own glyph caches on every call; the caches are only softly
 * reachable, so deriving a bold font on every paint filled Scelight's heap (89 000 composite fonts, 550 MB) until full GCs made the page
 * lag. Paint code takes its styled fonts from here instead.
 */
final class LarvaFonts {

    /** More distinct fonts than this is not the painters' few: clear and start over rather than grow. */
    private static final int MAX_ENTRIES = 64;

    private static final Map< Key, Font > CACHE = new HashMap<>();

    private LarvaFonts() {
    }

    /** @return the base font in bold */
    static Font bold( final Font base ) {
        return styled( base, Font.BOLD );
    }

    /** @return the base font in the style; the same instance for equal fonts and style */
    static Font styled( final Font base, final int style ) {
        return base.getStyle() == style ? base : derived( base, style, 1.0f );
    }

    /**
     * @param scale the size relative to the base font's
     * @return the base font in the style and scaled size; the same instance for equal fonts, style and scale
     */
    static Font scaled( final Font base, final int style, final float scale ) {
        return derived( base, style, scale );
    }

    private static synchronized Font derived( final Font base, final int style, final float scale ) {
        final Key key = new Key( base, style, scale );
        Font derived = CACHE.get( key );
        if ( derived == null ) {
            if ( CACHE.size() >= MAX_ENTRIES )
                CACHE.clear();
            derived = scale == 1.0f ? base.deriveFont( style ) : base.deriveFont( style, base.getSize2D() * scale );
            CACHE.put( key, derived );
        }
        return derived;
    }

    /** @return the number of cached fonts, for tests */
    static synchronized int size() {
        return CACHE.size();
    }

    private static final class Key {

        private final Font base;

        private final int style;

        private final float scale;

        Key( final Font base, final int style, final float scale ) {
            this.base = base;
            this.style = style;
            this.scale = scale;
        }

        @Override
        public boolean equals( final Object other ) {
            if ( !( other instanceof Key ) )
                return false;
            final Key key = (Key) other;
            return style == key.style && Float.floatToIntBits( scale ) == Float.floatToIntBits( key.scale ) && base.equals( key.base );
        }

        @Override
        public int hashCode() {
            return ( base.hashCode() * 31 + style ) * 31 + Float.floatToIntBits( scale );
        }

    }

}
