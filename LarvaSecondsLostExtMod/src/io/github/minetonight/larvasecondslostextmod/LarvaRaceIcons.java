package io.github.minetonight.larvasecondslostextmod;

import javax.swing.Icon;

/**
 * The race icon before a player's name on the replay and multi pages (Epic 35). An interface, so tests and headless tools need no
 * Scelight runtime: they pass {@link #NONE}; the pages get {@link LarvaScelightRaceIcons}.
 */
interface LarvaRaceIcons {

    /** No icons: every name stands alone, as before 5.0.2. */
    LarvaRaceIcons NONE = new LarvaRaceIcons() {
        @Override
        public Icon of( final LarvaRace race, final int height ) {
            return null;
        }
    };

    /**
     * @param race the player's race; may be null
     * @param height the icon height in pixels
     * @return the race's icon at that height; null for {@link LarvaRace#OTHER}, a null race or a height below 1
     */
    Icon of( LarvaRace race, int height );
}
