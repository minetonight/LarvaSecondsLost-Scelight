package io.github.minetonight.larvasecondslostextmod;

import io.github.minetonight.larvasecondslostextmod.energy.TownhallAbility;
import io.github.minetonight.larvasecondslostextmod.energy.TownhallCast;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Hover texts and the label line of an orbital's or nexus's energy lane (epic 23, 3.5; E23-S16). Impersonal, plurals right; times
 * through {@link LarvaGameClock}.
 */
final class LarvaEnergyTooltipText {

    /** Energy one cast costs (F-13). */
    static final double CAST_ENERGY = 50d;

    private LarvaEnergyTooltipText() {
    }

    /** @return a stretch with 50 energy or more, below 200 */
    static String ready( final int start, final int end ) {
        return "<html><b>Energy 50 or more</b> " + LarvaProductionTooltipText.range( start, end ) + "<br/>A cast was possible</html>";
    }

    /** @return a stretch at 200 energy, with the regeneration lost there */
    static String capped( final int start, final int end, final double energyMissed ) {
        return "<html><b>Energy at 200</b> " + LarvaProductionTooltipText.range( start, end ) + "<br/>" + missed( energyMissed ) + "</html>";
    }

    /** @return {@code 75 energy missed (1.5 casts)}; {@code 2 energy missed} under a tenth of a cast */
    static String missed( final double energyMissed ) {
        final double casts = energyMissed / CAST_ENERGY;
        if ( casts < 0.05d )
            return Math.round( energyMissed ) + " energy missed";
        return Math.round( energyMissed ) + " energy missed (" + String.format( Locale.ROOT, "%.1f", Double.valueOf( casts ) )
                + ( Math.abs( casts - 1d ) < 0.05 ? " cast)" : " casts)" );
    }

    /** @return the part of the lane after the last decoded game event */
    static String unknown( final int fromLoop ) {
        return "<html><b>Casts unknown after " + LarvaGameClock.format( fromLoop ) + "</b><br/>The replay's game events stop here</html>";
    }

    /**
     * @param targetName the chrono boost's or supply drop's target structure, or null
     * @return a cast: the ability, the time, the energy before and after, the target, a modeled caster, and for a supply drop the
     *         macro error (epic 3.5, F-22)
     */
    static String cast( final TownhallCast cast, final String targetName ) {
        final TownhallAbility ability = cast.getAbility();
        final double before = cast.getEnergyBefore();
        final StringBuilder html = new StringBuilder( "<html><b>" ).append( capitalized( ability.getName() ) ).append( "</b> at " )
                .append( LarvaGameClock.format( cast.getLoop() ) ).append( "<br/>Energy " ).append( Math.round( before ) ).append( " → " )
                .append( Math.round( Math.max( 0d, before - CAST_ENERGY ) ) );
        if ( targetName != null )
            html.append( "<br/>On " ).append( targetName );
        else if ( !Double.isNaN( cast.getX() ) )
            html.append( "<br/>At map point " ).append( Math.round( cast.getX() ) ).append( ", " ).append( Math.round( cast.getY() ) );
        if ( !cast.isExact() )
            html.append( "<br/>Several selected townhalls could cast it: the one with the most energy is taken" );
        if ( ability == TownhallAbility.SUPPLY_DROP )
            html.append( "<br/>A macro error: the energy of a MULE for a missing supply depot" );
        return html.append( "</html>" ).toString();
    }

    /**
     * @param castsByAbility the townhall's casts per ability, in the abilities' order
     * @param energyMissed regeneration lost at 200
     * @return {@code 9 MULEs, 2 scans · missed 75 energy (1.5 casts)}; {@code no casts} without any
     */
    static String label( final Map< TownhallAbility, Integer > castsByAbility, final double energyMissed ) {
        final List< String > parts = new ArrayList<>();
        for ( final Map.Entry< TownhallAbility, Integer > entry : castsByAbility.entrySet() )
            if ( entry.getValue().intValue() > 0 )
                parts.add( entry.getKey().count( entry.getValue().intValue() ) );
        final StringBuilder text = new StringBuilder();
        for ( final String part : parts )
            text.append( text.length() == 0 ? "" : ", " ).append( part );
        if ( text.length() == 0 )
            text.append( "no casts" );
        if ( Math.round( energyMissed ) > 0 )
            text.append( " · missed " ).append( missed( energyMissed ).replace( " energy missed", " energy" ) );
        return text.toString();
    }

    /** @return {@code 16 casts · missed 145 energy}: the label when the casts per ability do not fit */
    static String shortLabel( final int casts, final double energyMissed ) {
        final String text = casts + ( casts == 1 ? " cast" : " casts" );
        return Math.round( energyMissed ) > 0 ? text + " · missed " + Math.round( energyMissed ) + " energy" : text;
    }

    private static String capitalized( final String text ) {
        return text.isEmpty() ? text : Character.toUpperCase( text.charAt( 0 ) ) + text.substring( 1 );
    }
}
