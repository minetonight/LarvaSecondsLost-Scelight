package io.github.minetonight.larvasecondslostextmod;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * The league and tier set on the Larva hub (Epic 27, S14): the level of the player's games without an MMR, on every page that has no
 * choice of its own. Kept in {@value #FILE_NAME} in the module cache folder; the module loads it at start. Null until set.
 *
 * <p>One per module, so static; {@link #set} and the listeners run on the EDT, {@link #get} on any thread.</p>
 */
final class LarvaHubLeague {

    /** Where the setting came from, in the rank tooltips. */
    static final String SOURCE = "the league set on the Larva hub";

    static final String FILE_NAME = "player-league.properties";

    static final String KEY = "league";

    /** Told about a new hub league (EDT). */
    interface Listener {
        /** @param tier the new league and tier, or null when cleared */
        void hubLeagueChanged( LarvaLeagueTier tier );
    }

    private static volatile LarvaLeagueTier tier;

    /** Where the setting is kept; {@code null}: the session only. */
    private static volatile LarvaPropertiesFile file;

    private static final List< Listener > LISTENERS = new CopyOnWriteArrayList<>();

    private LarvaHubLeague() {
    }

    /** Reads the stored setting (module start); {@code null}: nothing stored, the setting lives for the session. */
    static void load( final LarvaPropertiesFile store ) {
        file = store;
        tier = store == null ? null : LarvaLeagueTier.ofKey( store.get( KEY ) );
    }

    /** @return the hub's league and tier, or null when not set */
    static LarvaLeagueTier get() {
        return tier;
    }

    /** Stores the league and tier ({@code null} clears it) and tells the listeners, if it differs from the current one (EDT). */
    static void set( final LarvaLeagueTier value ) {
        if ( value == null ? tier == null : value.equals( tier ) )
            return;
        tier = value;
        final LarvaPropertiesFile store = file;
        if ( store != null )
            store.set( KEY, value == null ? null : value.key() );
        for ( final Listener listener : LISTENERS )
            listener.hubLeagueChanged( value );
    }

    static void addListener( final Listener listener ) {
        LISTENERS.add( listener );
    }

    static void removeListener( final Listener listener ) {
        LISTENERS.remove( listener );
    }
}
