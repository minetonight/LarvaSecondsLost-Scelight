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
 * Remembers the theme of the Larva pages in {@code appearance.properties} in the module cache folder (Epic 25, 3.2), next to the chooser
 * state. A missing or unreadable file reads {@link LarvaTheme#DEFAULT}; a save problem is logged and the theme holds for the session.
 */
final class LarvaThemeStore {

    static final String FILE_NAME = "appearance.properties";

    static final String KEY = "theme";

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
        if ( file == null || !Files.isRegularFile( file ) )
            return LarvaTheme.DEFAULT;
        final Properties values = new Properties();
        try ( final InputStream in = Files.newInputStream( file ); final Reader reader = new InputStreamReader( in, UTF8 ) ) {
            values.load( reader );
        } catch ( final IOException | RuntimeException e ) {
            logger.error( "[larva-theme] could not read " + file + ", using the " + LarvaTheme.DEFAULT.key + " theme", e );
            return LarvaTheme.DEFAULT;
        }
        return LarvaTheme.of( values.getProperty( KEY ) );
    }

    /** Stores the theme; problems are logged, never thrown. */
    void save( final LarvaTheme theme ) {
        if ( file == null )
            return;
        final Properties values = new Properties();
        values.setProperty( KEY, theme.key );
        final Path temp = file.resolveSibling( FILE_NAME + ".tmp" );
        try {
            if ( file.getParent() != null )
                Files.createDirectories( file.getParent() );
            try ( final OutputStream out = Files.newOutputStream( temp ); final Writer writer = new OutputStreamWriter( out, UTF8 ) ) {
                values.store( writer, "Larva Seconds Lost: the theme of the Larva pages (dark or light)" );
            }
            Files.move( temp, file, StandardCopyOption.REPLACE_EXISTING );
        } catch ( final IOException | RuntimeException e ) {
            logger.error( "[larva-theme] could not save the theme to " + file + " (kept for this session)", e );
        }
    }
}
