package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/** The player's league of the hub (Epic 27, S14): its stored form, the file that keeps it over a restart, the listeners. */
public class LarvaHubLeagueTest {

    private Path root;

    private final List< LarvaLeagueTier > heard = new ArrayList<>();

    private final LarvaHubLeague.Listener listener = new LarvaHubLeague.Listener() {
        @Override
        public void hubLeagueChanged( final LarvaLeagueTier tier ) {
            heard.add( tier );
        }
    };

    @Before
    public void setUp() throws IOException {
        root = Files.createTempDirectory( "larva-league-test" );
        LarvaHubLeague.load( null );
        LarvaHubLeague.addListener( listener );
    }

    @After
    public void tearDown() throws IOException {
        LarvaHubLeague.removeListener( listener );
        LarvaHubLeague.load( null );
        try ( java.nio.file.DirectoryStream< Path > files = Files.newDirectoryStream( root ) ) {
            for ( final Path path : files )
                Files.deleteIfExists( path );
        }
        Files.deleteIfExists( root );
    }

    private LarvaPropertiesFile file() {
        return new LarvaPropertiesFile( root.resolve( LarvaHubLeague.FILE_NAME ), new StdErrLogger( false, false ), "[larva-league]", "test" );
    }

    @Test
    public void everyLeagueAndTierHasAStoredForm() {
        for ( final LarvaLeague league : LarvaLeague.values() )
            for ( int tier = 1; tier <= 3; tier++ ) {
                final LarvaLeagueTier value = LarvaLeagueTier.of( league, tier );
                assertEquals( value, LarvaLeagueTier.ofKey( value.key() ) );
            }
        assertEquals( "PLATINUM 2", LarvaLeagueTier.of( LarvaLeague.PLATINUM, 2 ).key() );
        assertEquals( "GRANDMASTER", LarvaLeagueTier.of( LarvaLeague.GRANDMASTER, 0 ).key() );
    }

    @Test
    public void aMalformedStoredFormReadsAsNotSet() {
        for ( final String key : new String[] { null, "", "PLATINUM", "PLATINUM 4", "PLATINUM x", "GRANDMASTER 1", "PLAT 2" } )
            assertNull( key, LarvaLeagueTier.ofKey( key ) );
    }

    @Test
    public void theSettingSurvivesARestart() {
        LarvaHubLeague.load( file() );
        assertNull( LarvaHubLeague.get() );
        LarvaHubLeague.set( LarvaLeagueTier.of( LarvaLeague.DIAMOND, 1 ) );
        LarvaHubLeague.load( null ); // the module stops
        assertNull( LarvaHubLeague.get() );
        LarvaHubLeague.load( file() ); // and starts again
        assertEquals( LarvaLeagueTier.of( LarvaLeague.DIAMOND, 1 ), LarvaHubLeague.get() );
        LarvaHubLeague.set( null );
        LarvaHubLeague.load( file() );
        assertNull( LarvaHubLeague.get() );
    }

    @Test
    public void listenersHearAChangeOnce() {
        LarvaHubLeague.set( LarvaLeagueTier.of( LarvaLeague.GOLD, 3 ) );
        LarvaHubLeague.set( LarvaLeagueTier.of( LarvaLeague.GOLD, 3 ) );
        LarvaHubLeague.set( LarvaLeagueTier.of( LarvaLeague.PRO, 0 ) );
        assertEquals( "[Gold 3, pro]", heard.toString() );
    }

    /** Without a cache folder the setting lives for the session. */
    @Test
    public void withoutAFileTheSettingIsKeptForTheSession() {
        LarvaHubLeague.set( LarvaLeagueTier.of( LarvaLeague.MASTER, 2 ) );
        assertEquals( LarvaLeagueTier.of( LarvaLeague.MASTER, 2 ), LarvaHubLeague.get() );
        assertTrue( heard.size() == 1 );
    }

    /** The dev command's words: {@code plat 2}, {@code gm}, {@code pro}. */
    @Test
    public void theDevCommandReadsLeagueWords() {
        assertEquals( LarvaLeagueTier.of( LarvaLeague.PLATINUM, 2 ), LarvaDevHubCommands.parseLeague( java.util.Arrays.asList( "plat", "2" ) ) );
        assertEquals( LarvaLeagueTier.of( LarvaLeague.GRANDMASTER, 0 ), LarvaDevHubCommands.parseLeague( java.util.Arrays.asList( "gm" ) ) );
        assertEquals( LarvaLeagueTier.of( LarvaLeague.PRO, 0 ), LarvaDevHubCommands.parseLeague( java.util.Arrays.asList( "pro" ) ) );
        assertNull( LarvaDevHubCommands.parseLeague( java.util.Arrays.asList( "plat" ) ) );
        assertNull( LarvaDevHubCommands.parseLeague( java.util.Arrays.asList( "plat", "4" ) ) );
        assertNull( LarvaDevHubCommands.parseLeague( java.util.Arrays.asList( "gm", "1" ) ) );
    }
}
