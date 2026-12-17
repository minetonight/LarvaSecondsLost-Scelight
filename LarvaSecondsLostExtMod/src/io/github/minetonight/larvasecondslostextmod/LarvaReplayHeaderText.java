package io.github.minetonight.larvasecondslostextmod;

import java.nio.file.Path;

/**
 * The header line of a replay page (E23-S28, OQ-30): one line with the players, map, winners, length and date, in place of the old
 * "Replay ready:" status and the replay overview of the details pane. Pure text, so tests need no Swing.
 */
final class LarvaReplayHeaderText {

    /** Between two fields of the header line. */
    static final String SEPARATOR = " · ";

    /** Text before a replay is analyzed. */
    static final String READY = "Larva timeline ready.";

    /** Longest error reason shown in the line; the tooltip has the full text. */
    static final int MAX_REASON_CHARS = 120;

    private static final String UNKNOWN = "unknown";

    private LarvaReplayHeaderText() {
    }

    /** @return {@code Players: … · Map: … · Winners: … · Length: … · Played: …}; a missing value reads "unknown" */
    static String header( final String players, final String map, final String winners, final String length, final String played ) {
        return "Players: " + orUnknown( players ) + SEPARATOR + "Map: " + orUnknown( map ) + SEPARATOR + "Winners: " + orUnknown( winners ) + SEPARATOR
                + "Length: " + orUnknown( length ) + SEPARATOR + "Played: " + orUnknown( played );
    }

    /** @return the header line of an analyzed replay */
    static String header( final ReplaySummary summary ) {
        return header( summary.getPlayers(), summary.getMapTitle(), summary.getWinners(), summary.getLength(), summary.getReplayEndTime() );
    }

    /** @return the line while the replay is analyzed */
    static String busy( final Path replayFile ) {
        return "Analyzing " + ( replayFile == null || replayFile.getFileName() == null ? "replay" : replayFile.getFileName().toString() ) + "...";
    }

    /** @return the line after a failed analysis, the reason cut to {@link #MAX_REASON_CHARS} */
    static String error( final String reason ) {
        return "Replay could not be analyzed: " + cut( reason == null || reason.trim().isEmpty() ? "unknown error" : reason.trim(), MAX_REASON_CHARS );
    }

    /** @return the full error text, for the tooltip */
    static String errorTooltip( final Path replayFile, final String reason ) {
        return "Could not analyze " + ( replayFile == null || replayFile.getFileName() == null ? "the selected replay" : replayFile.getFileName().toString() )
                + ". Reason: " + ( reason == null || reason.trim().isEmpty() ? "unknown error" : reason.trim() );
    }

    /** @return the text as label HTML, so it wraps on narrow pages */
    static String html( final String text ) {
        final StringBuilder html = new StringBuilder( "<html>" );
        for ( int i = 0; i < text.length(); i++ ) {
            final char c = text.charAt( i );
            if ( c == '<' )
                html.append( "&lt;" );
            else if ( c == '>' )
                html.append( "&gt;" );
            else if ( c == '&' )
                html.append( "&amp;" );
            else
                html.append( c );
        }
        return html.append( "</html>" ).toString();
    }

    static String cut( final String text, final int maxChars ) {
        return text.length() <= maxChars ? text : text.substring( 0, maxChars - 1 ) + "…";
    }

    private static String orUnknown( final String value ) {
        return value == null || value.trim().isEmpty() ? UNKNOWN : value.trim();
    }
}
