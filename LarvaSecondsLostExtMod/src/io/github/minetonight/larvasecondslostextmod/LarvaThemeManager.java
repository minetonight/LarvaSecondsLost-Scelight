package io.github.minetonight.larvasecondslostextmod;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * The current theme of the Larva pages (Epic 25, 3.2): the hub's checkbox sets it, every open page listens and repaints. One per module.
 * {@link #setTheme(LarvaTheme)} and the listeners run on the EDT.
 */
final class LarvaThemeManager {

    /** Told about a new theme (on the EDT). */
    interface Listener {
        void themeChanged( LarvaPalette palette );
    }

    private final LarvaThemeStore store;

    private final List< Listener > listeners = new CopyOnWriteArrayList<>();

    private volatile LarvaTheme theme;

    /** @param store where the theme is kept; {@code null}: the default theme, not stored */
    LarvaThemeManager( final LarvaThemeStore store ) {
        this.store = store;
        theme = store == null ? LarvaTheme.DEFAULT : store.load();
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
