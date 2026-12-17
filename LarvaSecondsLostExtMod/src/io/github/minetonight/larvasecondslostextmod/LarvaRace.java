package io.github.minetonight.larvasecondslostextmod;

import java.util.Locale;

/**
 * A player's race as the module sees it (E23-S04). Plain values, so tests need no Scelight runtime: {@link LarvaGameKinds#raceOf}
 * converts Scelight's race once per replay.
 */
public enum LarvaRace {

    ZERG,

    TERRAN,

    PROTOSS,

    /** Random before the game, unknown or anything else. */
    OTHER;

    /**
     * @param name a race name in any case, such as Scelight's {@code ZERG} or a replay's {@code Terran}; may be null
     * @return the race, {@link #OTHER} for null or an unknown name
     */
    public static LarvaRace fromName( final String name ) {
        if ( name == null )
            return OTHER;
        final String upper = name.trim().toUpperCase( Locale.ROOT );
        for ( final LarvaRace race : values() )
            if ( race.name().equals( upper ) )
                return race;
        return OTHER;
    }

    /** @return {@code Zerg}, {@code Terran}, {@code Protoss}, {@code Other} */
    public String getDisplayName() {
        return name().charAt( 0 ) + name().substring( 1 ).toLowerCase( Locale.ROOT );
    }

    /** @return true for Terran and Protoss, the races of the production analysis (Epic 23) */
    public boolean isTerranOrProtoss() {
        return this == TERRAN || this == PROTOSS;
    }
}
