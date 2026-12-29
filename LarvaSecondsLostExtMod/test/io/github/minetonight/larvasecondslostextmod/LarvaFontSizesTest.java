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

/** Epic 31 (S01): the font size of the replay and multi pages, its options and how it is remembered next to the theme. */
public class LarvaFontSizesTest {

    private Path root;

    private Path file;

    @Before
    public void setUp() throws IOException {
        root = Files.createTempDirectory( "larva-font-size-test" );
        file = root.resolve( "cache" ).resolve( LarvaThemeStore.FILE_NAME );
    }

    @After
    public void tearDown() throws IOException {
        if ( Files.exists( file ) )
            Files.delete( file );
        Files.deleteIfExists( file.resolveSibling( LarvaThemeStore.FILE_NAME + ".tmp" ) );
        Files.deleteIfExists( file.getParent() );
        Files.deleteIfExists( root );
    }

    private LarvaThemeStore store() {
        return new LarvaThemeStore( file, new StdErrLogger( false, false ) );
    }

    @Test
    public void parseAcceptsOnlyTheOfferedSizes() {
        assertEquals( 14, LarvaFontSizes.parse( " 14 " ) );
        assertEquals( LarvaFontSizes.DEFAULT, LarvaFontSizes.parse( null ) );
        assertEquals( LarvaFontSizes.DEFAULT, LarvaFontSizes.parse( "15" ) );
        assertEquals( LarvaFontSizes.DEFAULT, LarvaFontSizes.parse( "big" ) );
    }

    @Test
    public void optionsAddScelightsSizeWhenMissing() {
        assertEquals( Arrays.asList( 10, 11, 12, 13, 14, 16, 18, 20 ), LarvaFontSizes.options( 12 ) );
        assertEquals( Arrays.asList( 10, 11, 12, 13, 14, 15, 16, 18, 20 ), LarvaFontSizes.options( 15 ) );
        assertEquals( Arrays.asList( 9, 10, 11, 12, 13, 14, 16, 18, 20 ), LarvaFontSizes.options( 9 ) );
    }

    @Test
    public void factorIsExactlyOneForTheDefault() {
        assertEquals( 1f, LarvaFontSizes.factor( LarvaFontSizes.DEFAULT, 12f ), 0f );
        assertEquals( 1f, LarvaFontSizes.factor( 12, 12f ), 0f );
        assertEquals( 1.5f, LarvaFontSizes.factor( 18, 12f ), 1e-6f );
        assertEquals( 12, LarvaFontSizes.effective( LarvaFontSizes.DEFAULT, 12 ) );
        assertEquals( 16, LarvaFontSizes.effective( 16, 12 ) );
    }

    @Test
    public void sizeAndThemeAreKeptTogether() throws IOException {
        final LarvaThemeManager manager = new LarvaThemeManager( store() );
        assertEquals( LarvaFontSizes.DEFAULT, manager.getFontSize() );
        manager.setTheme( LarvaTheme.LIGHT );
        manager.setFontSize( 16 );
        final LarvaThemeManager restarted = new LarvaThemeManager( store() );
        assertEquals( 16, restarted.getFontSize() );
        assertSame( "saving the size keeps the theme", LarvaTheme.LIGHT, restarted.getTheme() );
        restarted.setTheme( LarvaTheme.DARK );
        assertEquals( "saving the theme keeps the size", 16, new LarvaThemeManager( store() ).getFontSize() );
        new LarvaThemeManager( store() ).setFontSize( LarvaFontSizes.DEFAULT );
        assertEquals( LarvaFontSizes.DEFAULT, new LarvaThemeManager( store() ).getFontSize() );
        assertEquals( "the default is not written", false,
                new String( Files.readAllBytes( file ), StandardCharsets.UTF_8 ).contains( LarvaThemeStore.FONT_SIZE_KEY ) );
    }

    @Test
    public void unknownStoredSizeReadsTheDefault() throws IOException {
        Files.createDirectories( file.getParent() );
        Files.write( file, Arrays.asList( "theme=light", "fontSize=99" ), StandardCharsets.UTF_8 );
        assertEquals( LarvaFontSizes.DEFAULT, store().loadFontSize() );
        assertSame( LarvaTheme.LIGHT, store().load() );
    }

    @Test
    public void listenersHearOnlyChanges() {
        final LarvaThemeManager manager = new LarvaThemeManager( null );
        final List< Integer > heard = new ArrayList<>();
        final LarvaThemeManager.FontSizeListener listener = new LarvaThemeManager.FontSizeListener() {
            @Override
            public void fontSizeChanged( final int size ) {
                heard.add( size );
            }
        };
        manager.addFontSizeListener( listener );
        manager.setFontSize( LarvaFontSizes.DEFAULT );
        manager.setFontSize( 14 );
        manager.setFontSize( 14 );
        manager.setFontSize( 10 );
        manager.removeFontSizeListener( listener );
        manager.setFontSize( 20 );
        assertEquals( Arrays.asList( 14, 10 ), heard );
        assertEquals( 0, manager.getFontSizeListenerCount() );
    }
}
