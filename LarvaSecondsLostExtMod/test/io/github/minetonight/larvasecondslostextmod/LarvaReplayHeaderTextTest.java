package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.nio.file.Paths;

import org.junit.Test;

/** E23-S28: the replay page's header line. */
public class LarvaReplayHeaderTextTest {

    @Test
    public void twoPlayersAndAWinner() {
        assertEquals( "Players: Scorpion vs A.I. 1 (Elite) · Map: At Eternity's Edge LE · Winners: Scorpion · Length: 11m 23s"
                + " · Played: 2026-11-26 02:10:47",
                LarvaReplayHeaderText.header( "Scorpion vs A.I. 1 (Elite)", "At Eternity's Edge LE", "Scorpion", "11m 23s", "2026-11-26 02:10:47" ) );
    }

    @Test
    public void noWinnerAndMissingValues() {
        assertEquals( "Players: A vs B · Map: unknown · Winners: Unknown / undecided · Length: 4m 1s · Played: unknown",
                LarvaReplayHeaderText.header( "A vs B", null, "Unknown / undecided", "4m 1s", " " ) );
    }

    @Test
    public void longLineWrapsAsHtmlAndEscapes() {
        final String line = LarvaReplayHeaderText.header( "<Clan>Player & Co vs Other", "Map", "Other", "30m 0s", "2026-12-15 10:00:00" );
        final String html = LarvaReplayHeaderText.html( line );
        assertTrue( html, html.startsWith( "<html>" ) && html.endsWith( "</html>" ) );
        assertTrue( html, html.contains( "&lt;Clan&gt;Player &amp; Co" ) );
    }

    @Test
    public void busyAndErrorStates() {
        assertEquals( "Analyzing game.SC2Replay...", LarvaReplayHeaderText.busy( Paths.get( "/x/game.SC2Replay" ) ) );
        assertEquals( "Analyzing replay...", LarvaReplayHeaderText.busy( null ) );
        final StringBuilder reason = new StringBuilder();
        for ( int i = 0; i < 50; i++ )
            reason.append( "abcde" );
        final String error = LarvaReplayHeaderText.error( reason.toString() );
        assertEquals( "Replay could not be analyzed: ".length() + LarvaReplayHeaderText.MAX_REASON_CHARS, error.length() );
        assertTrue( error.endsWith( "…" ) );
        assertTrue( LarvaReplayHeaderText.errorTooltip( Paths.get( "g.SC2Replay" ), reason.toString() ).endsWith( reason.toString() ) );
        assertEquals( "Replay could not be analyzed: unknown error", LarvaReplayHeaderText.error( null ) );
    }
}
