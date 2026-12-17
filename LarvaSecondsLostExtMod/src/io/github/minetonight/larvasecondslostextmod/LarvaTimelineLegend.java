package io.github.minetonight.larvasecondslostextmod;

import hu.scelightapibase.util.IRHtml;

/**
 * The legends of the replay page's timeline (E23-S28; one per race, maintainer 2026-12-16): {@value #ZERG}, {@value #TERRAN} and
 * {@value #PROTOSS}, each behind its own tip icon in the timeline's title row, shown for the races of the replay. All start with the same
 * "All players" section. Their
 * tick thresholds are the game clock's form of {@link LarvaGameClock#LARVA_SPAWN_LOOPS} and {@link LarvaGameClock#INJECT_CYCLE_LOOPS};
 * {@code LarvaTimelineLegendTest} keeps them from drifting again (the old painted legend said 11 s and 29 s).
 */
final class LarvaTimelineLegend {

    /** Resource path of the Zerg legend, relative to the module's package. */
    static final String ZERG = "help/larva-timeline-legend-zerg.html";

    /** Resource path of the Terran legend. */
    static final String TERRAN = "help/larva-timeline-legend-terran.html";

    /** Resource path of the Protoss legend. */
    static final String PROTOSS = "help/larva-timeline-legend-protoss.html";

    /** @return the legend resource of the race, or null for none */
    static String resourceOf( final LarvaRace race ) {
        return race == LarvaRace.ZERG ? ZERG : race == LarvaRace.TERRAN ? TERRAN : race == LarvaRace.PROTOSS ? PROTOSS : null;
    }

    /** @return the races with a legend among the replay's, in the order Zerg, Terran, Protoss; empty for none */
    static java.util.List< LarvaRace > racesOf( final java.util.Collection< LarvaRace > replayRaces ) {
        final java.util.List< LarvaRace > races = new java.util.ArrayList<>();
        for ( final LarvaRace race : new LarvaRace[] { LarvaRace.ZERG, LarvaRace.TERRAN, LarvaRace.PROTOSS } )
            if ( replayRaces != null && replayRaces.contains( race ) )
                races.add( race );
        return races;
    }

    /** @return {@code Zerg}, {@code Terran}, {@code Protoss}: the label beside the race's tip icon */
    static String labelOf( final LarvaRace race ) {
        return race == LarvaRace.ZERG ? "Zerg" : race == LarvaRace.TERRAN ? "Terran" : "Protoss";
    }

    private LarvaTimelineLegend() {
    }

    /** @return the larva tick threshold as the legend writes it, {@code 10.7 s} */
    static String larvaTickText() {
        return LarvaGameClock.formatSecondsTenths( Double.valueOf( LarvaGameClock.LARVA_SPAWN_LOOPS ) ) + "s";
    }

    /** @return the missed inject tick threshold as the legend writes it, {@code 28.6 s} */
    static String injectTickText() {
        return LarvaGameClock.formatSecondsTenths( Double.valueOf( LarvaGameClock.INJECT_CYCLE_LOOPS ) ) + "s";
    }

    /** @return the legend's plain text (dev command {@code page-text}); empty for null */
    static String text( final IRHtml legend ) {
        return legend == null ? "" : plainText( legend.get() );
    }

    /** @return the text of an HTML fragment: tags removed, entities of the legend decoded, whitespace collapsed */
    static String plainText( final String html ) {
        if ( html == null )
            return "";
        return html.replaceAll( "<[^>]*>", " " ).replace( "&nbsp;", " " ).replace( "&lt;", "<" ).replace( "&gt;", ">" ).replace( "&amp;", "&" )
                .replaceAll( "\\s+", " " ).trim();
    }
}
