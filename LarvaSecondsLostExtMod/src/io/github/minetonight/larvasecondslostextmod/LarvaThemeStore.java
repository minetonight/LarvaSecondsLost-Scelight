package io.github.minetonight.larvasecondslostextmod;

import hu.scelightapibase.service.log.ILogger;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Properties;

/**
 * Remembers the theme of the Larva pages and the font size of the replay and multi pages (Epic 31) in {@code appearance.properties} in the module cache folder (Epic 25, 3.2), next to the chooser
 * state. A missing or unreadable file reads the defaults; saving one value keeps the other; a save problem is logged and the theme holds for the session.
 */
final class LarvaThemeStore {

    static final String FILE_NAME = "appearance.properties";

    static final String KEY = "theme";

    /** Epic 31: the font size in points; absent means Scelight's size. */
    static final String FONT_SIZE_KEY = "fontSize";

    private static final Charset UTF8 = Charset.forName( "UTF-8" );

    /** The file; {@code null}: nothing is stored (no cache folder). */
    private final Path file;

    private final ILogger logger;

    LarvaThemeStore( final Path file, final ILogger logger ) {
        this.file = file;
        this.logger = logger;
    }

    Path getFile() {
        return file;
    }

    /** @return the stored theme, {@link LarvaTheme#DEFAULT} without one */
    LarvaTheme load() {
        final Properties values = read();
        return values == null ? LarvaTheme.DEFAULT : LarvaTheme.of( values.getProperty( KEY ) );
    }

    /**
     * Epic 31: the font size of the replay and multi pages.
     *
     * @return the stored size in points; {@link LarvaFontSizes#DEFAULT} (Scelight's size) without one or for a value out of range
     */
    int loadFontSize() {
        final Properties values = read();
        return values == null ? LarvaFontSizes.DEFAULT : LarvaFontSizes.parse( values.getProperty( FONT_SIZE_KEY ) );
    }

    /** Stores the theme, keeping the other values; problems are logged, never thrown. */
    void save( final LarvaTheme theme ) {
        write( KEY, theme.key );
    }

    /** Stores the font size ({@link LarvaFontSizes#DEFAULT}: Scelight's size), keeping the other values; problems are logged, never thrown. */
    void saveFontSize( final int size ) {
        write( FONT_SIZE_KEY, size == LarvaFontSizes.DEFAULT ? null : Integer.toString( size ) );
    }

    /** @return the stored values; {@code null} without a file or when it cannot be read (logged) */
    private Properties read() {
        if ( file == null || !Files.isRegularFile( file ) )
            return null;
        final Properties values = new Properties();
        try ( final InputStream in = Files.newInputStream( file ); final Reader reader = new InputStreamReader( in, UTF8 ) ) {
            values.load( reader );
        } catch ( final IOException | RuntimeException e ) {
            logger.error( "[larva-theme] could not read " + file + ", using the defaults", e );
            return null;
        }
        return values;
    }

    /** Sets one value ({@code null} removes it) and keeps the others. */
    private void write( final String key, final String value ) {
        if ( file == null )
            return;
        final Properties stored = read();
        final Properties values = stored == null ? new Properties() : stored;
        if ( value == null )
            values.remove( key );
        else
            values.setProperty( key, value );
        final Path temp = file.resolveSibling( FILE_NAME + ".tmp" );
        try {
            if ( file.getParent() != null )
                Files.createDirectories( file.getParent() );
            try ( final OutputStream out = Files.newOutputStream( temp ); final Writer writer = new OutputStreamWriter( out, UTF8 ) ) {
                values.store( writer, "Larva Seconds Lost: the theme of the Larva pages (dark or light) and the font size of the replay and multi pages" );
            }
            Files.move( temp, file, StandardCopyOption.REPLACE_EXISTING );
        } catch ( final IOException | RuntimeException e ) {
            logger.error( "[larva-theme] could not save " + key + " to " + file + " (kept for this session)", e );
        }
    }
}
