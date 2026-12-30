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
 * A small settings file of the module cache folder: one value per key, read on demand, written through a temporary file. A missing or
 * unreadable file reads as empty; a save problem is logged, never thrown, and the caller keeps its value for the session. Used by the
 * theme store (Epic 25) and the hub's league (Epic 27, S14).
 */
final class LarvaPropertiesFile {

    private static final Charset UTF8 = Charset.forName( "UTF-8" );

    /** The file; {@code null}: nothing is stored (no cache folder). */
    private final Path file;

    private final ILogger logger;

    /** The log prefix: {@code [larva-theme]}. */
    private final String tag;

    /** The file's header comment. */
    private final String comment;

    LarvaPropertiesFile( final Path file, final ILogger logger, final String tag, final String comment ) {
        this.file = file;
        this.logger = logger;
        this.tag = tag;
        this.comment = comment;
    }

    Path getFile() {
        return file;
    }

    /** @return the stored value, or {@code null} without one, without a file, or when the file cannot be read (logged) */
    String get( final String key ) {
        final Properties values = read();
        return values == null ? null : values.getProperty( key );
    }

    /** @return the stored values; {@code null} without a file or when it cannot be read (logged) */
    Properties read() {
        if ( file == null || !Files.isRegularFile( file ) )
            return null;
        final Properties values = new Properties();
        try ( final InputStream in = Files.newInputStream( file ); final Reader reader = new InputStreamReader( in, UTF8 ) ) {
            values.load( reader );
        } catch ( final IOException | RuntimeException e ) {
            logger.error( tag + " could not read " + file + ", using the defaults", e );
            return null;
        }
        return values;
    }

    /** Sets one value ({@code null} removes it) and keeps the others; problems are logged, never thrown. */
    void set( final String key, final String value ) {
        if ( file == null )
            return;
        final Properties stored = read();
        final Properties values = stored == null ? new Properties() : stored;
        if ( value == null )
            values.remove( key );
        else
            values.setProperty( key, value );
        final Path temp = file.resolveSibling( file.getFileName() + ".tmp" );
        try {
            if ( file.getParent() != null )
                Files.createDirectories( file.getParent() );
            try ( final OutputStream out = Files.newOutputStream( temp ); final Writer writer = new OutputStreamWriter( out, UTF8 ) ) {
                values.store( writer, comment );
            }
            Files.move( temp, file, StandardCopyOption.REPLACE_EXISTING );
        } catch ( final IOException | RuntimeException e ) {
            logger.error( tag + " could not save " + key + " to " + file + " (kept for this session)", e );
        }
    }
}
