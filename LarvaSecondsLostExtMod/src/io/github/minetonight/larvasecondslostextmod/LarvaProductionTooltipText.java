package io.github.minetonight.larvasecondslostextmod;

import java.util.List;

import io.github.minetonight.larvasecondslostextmod.production.ProductionGroup;
import io.github.minetonight.larvasecondslostextmod.production.ResearchInterval.Ending;
import io.github.minetonight.larvasecondslostextmod.production.StructureSpan;

/**
 * Hover texts of the T/P production lanes (epic 23, 3.8; E23-S16, S17). Impersonal; every time goes through {@link LarvaGameClock}.
 */
final class LarvaProductionTooltipText {

    private LarvaProductionTooltipText() {
    }

    /** @return {@code 3:10 – 3:28 (18 s)} */
    static String range( final int start, final int end ) {
        return LarvaGameClock.format( start ) + " – " + LarvaGameClock.format( end ) + " (" + LarvaSupplyTooltipText.duration( end - start ) + ")";
    }

    /**
     * @param chronoLoops loops of the interval under chrono boost
     * @param conflict the structure had no free slot for it
     * @return a trained unit
     */
    static String unit( final String unitName, final int start, final int end, final int chronoLoops, final boolean conflict ) {
        final StringBuilder html = new StringBuilder( "<html><b>" ).append( unitName ).append( "</b><br/>In production " ).append( range( start, end ) );
        if ( chronoLoops > 0 )
            html.append( "<br/>" ).append( LarvaSupplyTooltipText.duration( chronoLoops ) ).append( " of it under chrono boost" );
        if ( conflict )
            html.append( "<br/>No free slot: kept and counted" );
        return html.append( "</html>" ).toString();
    }

    /**
     * @param fromSelection the warp gate came from the warp-in command's selection
     * @return a warp-in and the warp gate's cooldown
     */
    static String warpIn( final String unitName, final int start, final int end, final int chronoLoops, final boolean fromSelection ) {
        final StringBuilder html = new StringBuilder( "<html><b>" ).append( unitName ).append( "</b> warped in at " )
                .append( LarvaGameClock.format( start ) ).append( "<br/>Warp gate cooling down " ).append( range( start, end ) );
        if ( chronoLoops > 0 )
            html.append( "<br/>" ).append( LarvaSupplyTooltipText.duration( chronoLoops ) ).append( " of it under chrono boost" );
        html.append( fromSelection ? "<br/>Warp gate assigned by the module from the selected ones" : "<br/>Warp gate assigned by the module" );
        return html.append( "</html>" ).toString();
    }

    /**
     * @param target the boosted building ({@code Gateway 2})
     * @param cast the cast's loop: the stripe's start
     * @param end the stripe's end: the boost's end, or the next cast on the building, which restarted it
     * @param restarted true if the next cast ended the stripe
     * @return one chrono boost cast on a building
     */
    static String chrono( final String target, final int cast, final int end, final boolean restarted ) {
        return "<html><b>Chrono boost</b> on " + target + "<br/>Cast at " + LarvaGameClock.format( cast ) + ", boosted " + range( cast, end )
                + ( restarted ? "<br/>The next chrono boost on it restarted the boost at " + LarvaGameClock.format( end ) : "" )
                + "<br/>Production and research run 50% faster under it</html>";
    }

    /**
     * @param upgrade the upgrade's id ({@code ProtossGroundWeaponsLevel1})
     * @param chronoLoops loops of the research under chrono boost
     * @return a research on a research building
     */
    static String research( final String upgrade, final int start, final int end, final int chronoLoops ) {
        return research( upgrade, "", start, end, chronoLoops );
    }

    /**
     * @param note after the name, e.g. {@code  (a Starport Tech Lab then)} for a tech lab that moved; empty for none
     * @return a research on a research building
     */
    static String research( final String upgrade, final String note, final int start, final int end, final int chronoLoops ) {
        return research( upgrade, note, start, end, chronoLoops, false );
    }

    /** A research still running when the player's game ended (2026-12-17): it has no completion, its bar runs to the end. */
    static final String STILL_RESEARCHING = "still in research at the end of the game";

    /** A research the player cancelled (2026-12-17). */
    static final String CANCELLED = "cancelled";

    /** A research lost with its building (2026-12-17). */
    static final String DESTROYED = "its building was destroyed";

    /** @return what a research that did not finish says about its end; null for a completed one */
    static String endingNote( final Ending ending ) {
        switch ( ending ) {
            case RUNNING :
                return STILL_RESEARCHING;
            case CANCELLED :
                return CANCELLED;
            case DESTROYED :
                return DESTROYED;
            case COMPLETED :
            default :
                return null;
        }
    }

    /**
     * @param running still running at the end: {@code end} is the game's end for the player, not a completion
     * @return a research on a research building
     */
    static String research( final String upgrade, final String note, final int start, final int end, final int chronoLoops, final boolean running ) {
        return research( upgrade, note, start, end, chronoLoops, running ? Ending.RUNNING : Ending.COMPLETED );
    }

    /**
     * @param ending how it ended: {@code end} is a completion only for {@link Ending#COMPLETED}, else the game's end, the cancel or the
     *            building's death (2026-12-17)
     * @return a research on a research building
     */
    static String research( final String upgrade, final String note, final int start, final int end, final int chronoLoops, final Ending ending ) {
        final StringBuilder html = new StringBuilder( "<html><b>" ).append( upgradeName( upgrade ) ).append( "</b>" )
                .append( note == null ? "" : note ).append( ending == Ending.COMPLETED ? "<br/>Researched " : "<br/>Researching " )
                .append( range( start, end ) );
        if ( ending != Ending.COMPLETED )
            html.append( "<br/>" ).append( Character.toUpperCase( endingNote( ending ).charAt( 0 ) ) ).append( endingNote( ending ).substring( 1 ) )
                    .append( " (not finished)" );
        if ( chronoLoops > 0 )
            html.append( "<br/>" ).append( LarvaSupplyTooltipText.duration( chronoLoops ) ).append( " of it under chrono boost" );
        return html.append( "</html>" ).toString();
    }

    /** @return the popular name of the research: {@code Combat Shield} for {@code ShieldWall}; see {@link LarvaUpgradeNames} */
    static String upgradeName( final String upgrade ) {
        return LarvaUpgradeNames.of( upgrade );
    }

    /** @return an idle stretch of a building or townhall */
    static String idle( final int start, final int end, final boolean townhall ) {
        return "<html><b>Idle</b> " + range( start, end ) + "<br/>" + ( townhall ? "No worker in production" : "Nothing in production" )
                + "</html>";
    }

    /** @return a lifted building */
    static String flying( final int start, final int end ) {
        return "<html><b>Lifted off</b> " + range( start, end ) + "<br/>Not available: neither busy nor idle</html>";
    }

    /** @return a maxed stretch */
    static String maxed( final int start, final int end ) {
        return "<html><b>Maxed out</b> " + range( start, end ) + "<br/>Nothing could be built: not counted</html>";
    }

    /**
     * @param kind the span's kind
     * @param toTypeName the structure's type after the span (the morph's or transform's result)
     * @param addonName the add-on built, for {@link StructureSpan.Kind#BUILDING_ADDON}
     * @return a morph, transform or add-on build: busy
     */
    static String busyOther( final StructureSpan.Kind kind, final String toTypeName, final String addonName, final int start, final int end ) {
        final String what;
        switch ( kind ) {
            case MORPHING :
                what = "Morphing to " + toTypeName;
                break;
            case TRANSFORMING :
                what = "Transforming to " + toTypeName;
                break;
            case BUILDING_ADDON :
                what = "Building " + ( addonName == null ? "an add-on" : "a " + addonName.toLowerCase( java.util.Locale.ROOT ) );
                break;
            default :
                what = "Busy";
        }
        return "<html><b>" + what + "</b> " + range( start, end ) + "<br/>Counts as busy</html>";
    }

    /** @return a stretch where no building of the group produced */
    static String groupIdle( final ProductionGroup group, final int start, final int end ) {
        return "<html><b>No " + singular( group ) + " producing</b> " + range( start, end ) + "</html>";
    }

    /** @return a stretch where at least one building of the group produced */
    static String groupBusy( final ProductionGroup group, final int start, final int end ) {
        return "<html><b>" + group.getLabel() + " producing</b> " + range( start, end ) + "</html>";
    }

    /** @return a tech lab attached to its building */
    static String techLab( final int start, final int end ) {
        return "<html><b>Tech Lab</b> attached " + range( start, end ) + "</html>";
    }

    /** @return an add-on killed */
    static String addonLost( final String addonName, final int loop ) {
        return "<html><b>" + addonName + " destroyed</b> at " + LarvaGameClock.format( loop ) + "</html>";
    }

    /** @return {@code Barracks}, {@code Gateway or Warp Gate} */
    static String singular( final ProductionGroup group ) {
        switch ( group ) {
            case GATEWAYS :
                return "Gateway or Warp Gate";
            case TOWNHALLS :
                return "Command Center";
            case NEXUSES :
                return "Nexus";
            default :
                return group.getLabel();
        }
    }
}
