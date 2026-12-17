package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/** Epic 25 (S02): the theme is dark by default, remembered, and its listeners hear only real changes. */
public class LarvaThemeManagerTest {

    private Path root;

    private Path file;

    @Before
    public void setUp() throws IOException {
        root = Files.createTempDirectory( "larva-theme-test" );
        file = root.resolve( "cache" ).resolve( LarvaThemeStore.FILE_NAME );
    }

    @After
    public void tearDown() throws IOException {
        deleteTree( root );
    }

    private static void deleteTree( final Path path ) throws IOException {
        if ( Files.isDirectory( path ) )
            try ( final java.nio.file.DirectoryStream< Path > children = Files.newDirectoryStream( path ) ) {
                for ( final Path child : children )
                    deleteTree( child );
            }
        Files.deleteIfExists( path );
    }

    private LarvaThemeStore store() {
        return new LarvaThemeStore( file, new StdErrLogger( false, false ) );
    }

    @Test
    public void darkWithoutAFile() {
        assertSame( LarvaTheme.DARK, store().load() );
        assertSame( LarvaPalette.DARK, new LarvaThemeManager( store() ).getPalette() );
        assertSame( LarvaTheme.DARK, new LarvaThemeManager( null ).getTheme() );
    }

    @Test
    public void theChoiceSurvivesARestart() {
        new LarvaThemeManager( store() ).setTheme( LarvaTheme.LIGHT );
        assertSame( LarvaTheme.LIGHT, new LarvaThemeManager( store() ).getTheme() );
        new LarvaThemeManager( store() ).setTheme( LarvaTheme.DARK );
        assertSame( LarvaTheme.DARK, new LarvaThemeManager( store() ).getTheme() );
    }

    @Test
    public void unknownOrBrokenValuesReadDark() throws IOException {
        Files.createDirectories( file.getParent() );
        Files.write( file, Arrays.asList( "theme=solarized" ), StandardCharsets.UTF_8 );
        assertSame( LarvaTheme.DARK, store().load() );
        Files.write( file, Arrays.asList( "theme= Light " ), StandardCharsets.UTF_8 );
        assertSame( "case and spaces do not matter", LarvaTheme.LIGHT, store().load() );
        Files.write( file, Arrays.asList( "something=else" ), StandardCharsets.UTF_8 );
        assertSame( LarvaTheme.DARK, store().load() );
    }

    @Test
    public void listenersHearOnlyChanges() {
        final LarvaThemeManager manager = new LarvaThemeManager( store() );
        final List< LarvaPalette > heard = new ArrayList<>();
        final LarvaThemeManager.Listener listener = new LarvaThemeManager.Listener() {
            @Override
            public void themeChanged( final LarvaPalette palette ) {
                heard.add( palette );
            }
        };
        manager.addListener( listener );
        manager.setTheme( LarvaTheme.DARK );
        manager.setTheme( null );
        assertEquals( "no change, no call", 0, heard.size() );
        manager.setTheme( LarvaTheme.LIGHT );
        assertEquals( Arrays.asList( LarvaPalette.LIGHT ), heard );
        manager.removeListener( listener );
        assertEquals( 0, manager.getListenerCount() );
        manager.setTheme( LarvaTheme.DARK );
        assertEquals( 1, heard.size() );
    }
}
