package io.github.minetonight.larvasecondslostextmod;

import hu.scelightapi.sc2.rep.model.details.IRace;

import java.util.HashMap;
import java.util.Map;

import javax.swing.Icon;

/**
 * Scelight's own race icons (Epic 35, D-01: "use the icons within scelight"), the ones of its replay lists. Random and unknown races
 * have none (D-04). EDT only, like the pages that paint them.
 */
final class LarvaScelightRaceIcons implements LarvaRaceIcons {

    private final Map< String, Icon > cache = new HashMap<>();

    @Override
    public Icon of( final LarvaRace race, final int height ) {
        if ( height < 1 )
            return null;
        final IRace scelight = scelightRace( race );
        if ( scelight == null || scelight.getRicon() == null )
            return null;
        final String key = race.name() + '@' + height;
        Icon icon = cache.get( key );
        if ( icon == null ) {
            icon = scelight.getRicon().size( height );
            cache.put( key, icon );
        }
        return icon;
    }

    private static IRace scelightRace( final LarvaRace race ) {
        if ( race == null )
            return null;
        switch ( race ) {
            case ZERG:
                return IRace.ZERG;
            case TERRAN:
                return IRace.TERRAN;
            case PROTOSS:
                return IRace.PROTOSS;
            default:
                return null;
        }
    }
}
