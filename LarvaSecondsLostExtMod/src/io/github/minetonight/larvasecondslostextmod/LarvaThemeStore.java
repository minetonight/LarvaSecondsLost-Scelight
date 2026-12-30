package io.github.minetonight.larvasecondslostextmod;

import hu.scelightapibase.service.log.ILogger;

import java.nio.file.Path;

/**
 * Remembers the theme of the Larva pages and the font size of the replay and multi pages (Epic 31) in {@code appearance.properties} in the module cache folder (Epic 25, 3.2), next to the chooser
 * state. A missing or unreadable file reads the defaults; saving one value keeps the other; a save problem is logged and the theme holds for the session.
 */
final class LarvaThemeStore {

    static final String FILE_NAME = "appearance.properties";

    static final String KEY = "theme";

    /** Epic 31: the font size in points; absent means Scelight's size. */
    static final String FONT_SIZE_KEY = "fontSize";

    private final LarvaPropertiesFile values;

    LarvaThemeStore( final Path file, final ILogger logger ) {
        values = new LarvaPropertiesFile( file, logger, "[larva-theme]",
                "Larva Seconds Lost: the theme of the Larva pages (dark or light) and the font size of the replay and multi pages" );
    }

    Path getFile() {
        return values.getFile();
    }

    /** @return the stored theme, {@link LarvaTheme#DEFAULT} without one */
    LarvaTheme load() {
        return LarvaTheme.of( values.get( KEY ) );
    }

    /**
     * Epic 31: the font size of the replay and multi pages.
     *
     * @return the stored size in points; {@link LarvaFontSizes#DEFAULT} (Scelight's size) without one or for a value out of range
     */
    int loadFontSize() {
        return LarvaFontSizes.parse( values.get( FONT_SIZE_KEY ) );
    }

    /** Stores the theme, keeping the other values; problems are logged, never thrown. */
    void save( final LarvaTheme theme ) {
        values.set( KEY, theme.key );
    }

    /** Stores the font size ({@link LarvaFontSizes#DEFAULT}: Scelight's size), keeping the other values; problems are logged, never thrown. */
    void saveFontSize( final int size ) {
        values.set( FONT_SIZE_KEY, size == LarvaFontSizes.DEFAULT ? null : Integer.toString( size ) );
    }
}
