package io.github.minetonight.larvasecondslostextmod;

import java.awt.Point;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Which production groups of the T/P section are expanded (epic 23, 3.8, OQ-12; E23-S15). Groups start collapsed; the state lives
 * while the page is open, across refreshes, not per replay. The painter records each header's area so a click can be hit-tested.
 */
final class LarvaGroupAccordion {

    /** A painted group header. */
    private static final class Header {

        final Rectangle bounds;

        final String playerName;

        final String groupKey;

        Header( final Rectangle bounds, final String playerName, final String groupKey ) {
            this.bounds = bounds;
            this.playerName = playerName;
            this.groupKey = groupKey;
        }
    }

    private final Set< String > expanded = new HashSet<>();

    private final List< Header > headers = new ArrayList<>();

    private static String keyOf( final String playerName, final String groupKey ) {
        return playerName + '\u0000' + groupKey;
    }

    boolean isExpanded( final String playerName, final String groupKey ) {
        return groupKey != null && expanded.contains( keyOf( playerName, groupKey ) );
    }

    void toggle( final String playerName, final String groupKey ) {
        final String key = keyOf( playerName, groupKey );
        if ( !expanded.remove( key ) )
            expanded.add( key );
    }

    void setExpanded( final String playerName, final String groupKey, final boolean expand ) {
        if ( expand )
            expanded.add( keyOf( playerName, groupKey ) );
        else
            expanded.remove( keyOf( playerName, groupKey ) );
    }

    /** Forgets the painted headers; called at the start of every paint pass. */
    void clearHeaders() {
        headers.clear();
    }

    void addHeader( final Rectangle bounds, final String playerName, final String groupKey ) {
        headers.add( new Header( bounds, playerName, groupKey ) );
    }

    /** @return true if the point is on a group header */
    boolean isOnHeader( final Point point ) {
        return headerAt( point ) != null;
    }

    /**
     * Toggles the group whose header is at the point.
     *
     * @return true if a group was toggled; false for a click beside every header (between rows, on a lane)
     */
    boolean click( final Point point ) {
        final Header header = headerAt( point );
        if ( header == null )
            return false;
        toggle( header.playerName, header.groupKey );
        return true;
    }

    private Header headerAt( final Point point ) {
        for ( final Header header : headers )
            if ( header.bounds.contains( point ) )
                return header;
        return null;
    }
}
