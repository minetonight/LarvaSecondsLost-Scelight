package io.github.minetonight.larvasecondslostextmod;

import hu.scelightapi.sc2.rep.model.initdata.userinitdata.ILeague;

import javax.swing.Icon;

/**
 * Scelight's own league icons for the league pickers (Epic 27, S14; maintainer: "use scelight's assets"). Pro has no Scelight league:
 * its name stands alone. Only the module creates this (it needs Scelight's classes); tests pass no icons.
 */
final class LarvaScelightLeagueIcons implements LarvaLeaguePicker.Icons {

    /** The icon height in the combo boxes, about a text line. */
    private static final int HEIGHT = 16;

    @Override
    public Icon of( final LarvaLeague league ) {
        final ILeague scelight = scelightLeague( league );
        return scelight == null || scelight.getRicon() == null ? null : scelight.getRicon().size( HEIGHT );
    }

    private static ILeague scelightLeague( final LarvaLeague league ) {
        switch ( league ) {
            case BRONZE:
                return ILeague.BRONZE;
            case SILVER:
                return ILeague.SILVER;
            case GOLD:
                return ILeague.GOLD;
            case PLATINUM:
                return ILeague.PLATINUM;
            case DIAMOND:
                return ILeague.DIAMOND;
            case MASTER:
                return ILeague.MASTER;
            case GRANDMASTER:
                return ILeague.GRANDMASTER;
            default:
                return null;
        }
    }
}
