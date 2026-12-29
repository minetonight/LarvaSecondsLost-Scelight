package io.github.minetonight.larvasecondslostextmod;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * The current theme of the Larva pages (Epic 25, 3.2): the hub's checkbox sets it, every open page listens and repaints. Since Epic 31
 * it also holds the font size of the replay and multi pages, set by the hub's dropdown. One per module.
 * {@link #setTheme(LarvaTheme)}, {@link #setFontSize(int)} and the listeners run on the EDT.
 */
final class LarvaThemeManager {

    /** Told about a new theme (on the EDT). */
    interface Listener {
        void themeChanged( LarvaPalette palette );
    }

    /** Told about a new font size of the replay and multi pages (Epic 31, on the EDT). */
    interface FontSizeListener {
        /** @param size the size in points, {@link LarvaFontSizes#DEFAULT} for Scelight's */
        void fontSizeChanged( int size );
    }

    private final LarvaThemeStore store;

    private final List< Listener > listeners = new CopyOnWriteArrayList<>();

    private final List< FontSizeListener > fontSizeListeners = new CopyOnWriteArrayList<>();

    private volatile LarvaTheme theme;

    /** Epic 31: the font size of the replay and multi pages, {@link LarvaFontSizes#DEFAULT} for Scelight's. */
    private volatile int fontSize;

    /** @param store where the theme is kept; {@code null}: the default theme, not stored */
    LarvaThemeManager( final LarvaThemeStore store ) {
        this.store = store;
        theme = store == null ? LarvaTheme.DEFAULT : store.load();
        fontSize = store == null ? LarvaFontSizes.DEFAULT : store.loadFontSize();
    }

    /** @return the font size of the replay and multi pages, {@link LarvaFontSizes#DEFAULT} for Scelight's */
    int getFontSize() {
        return fontSize;
    }

    /** Stores the font size and tells the listeners, if it differs from the current one (EDT). */
    void setFontSize( final int size ) {
        if ( size == fontSize )
            return;
        fontSize = size;
        if ( store != null )
            store.saveFontSize( size );
        for ( final FontSizeListener listener : fontSizeListeners )
            listener.fontSizeChanged( size );
    }

    void addFontSizeListener( final FontSizeListener listener ) {
        fontSizeListeners.add( listener );
    }

    void removeFontSizeListener( final FontSizeListener listener ) {
        fontSizeListeners.remove( listener );
    }

    int getFontSizeListenerCount() {
        return fontSizeListeners.size();
    }

    LarvaTheme getTheme() {
        return theme;
    }

    LarvaPalette getPalette() {
        return theme.palette;
    }

    /** @return the store, {@code null} without one */
    LarvaThemeStore getStore() {
        return store;
    }

    /** Stores the theme and tells the listeners, if it differs from the current one (EDT). */
    void setTheme( final LarvaTheme newTheme ) {
        if ( newTheme == null || newTheme == theme )
            return;
        theme = newTheme;
        if ( store != null )
            store.save( newTheme );
        for ( final Listener listener : listeners )
            listener.themeChanged( newTheme.palette );
    }

    void addListener( final Listener listener ) {
        listeners.add( listener );
    }

    void removeListener( final Listener listener ) {
        listeners.remove( listener );
    }

    int getListenerCount() {
        return listeners.size();
    }
}
