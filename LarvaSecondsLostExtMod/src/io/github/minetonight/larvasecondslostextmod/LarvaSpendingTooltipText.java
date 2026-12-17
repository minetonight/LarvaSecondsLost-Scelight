package io.github.minetonight.larvasecondslostextmod;

import io.github.minetonight.larvasecondslostextmod.rhythm.RhythmAnalyzer;
import io.github.minetonight.larvasecondslostextmod.rhythm.RoundSnapshot;
import io.github.minetonight.larvasecondslostextmod.rhythm.SpendingGap;
import io.github.minetonight.larvasecondslostextmod.rhythm.SpendingRound;
import io.github.minetonight.larvasecondslostextmod.supply.SupplyUnits;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Tooltip HTML of a Larva spent tick (Epic 22, S08, epic 3.4); times through {@link LarvaGameClock}, like the supply tooltips. */
final class LarvaSpendingTooltipText {

    private LarvaSpendingTooltipText() {
    }

    /**
     * @param round the round
     * @param snapshot what the round left (larva, resources, eggs)
     * @param gapBefore the gap that ends at this round, or null for the first round
     */
    static String tooltip( final SpendingRound round, final RoundSnapshot snapshot, final SpendingGap gapBefore ) {
        return tooltip( round, snapshot, gapBefore, null );
    }

    /** @param droneEggs {egg start, drone birth} loops of the player's drone eggs, for the drones in production; null: none known */
    static String tooltip( final SpendingRound round, final RoundSnapshot snapshot, final SpendingGap gapBefore, final List< int[] > droneEggs ) {
        final StringBuilder html = new StringBuilder( "<html><b>" ).append( title( round ) ).append( "</b><br/>" );
        html.append( roundLine( round, snapshot ) ).append( "<br/>" );
        if ( gapBefore != null )
            html.append( gapLine( gapBefore ) ).append( "<br/>" );
        html.append( larvaLeftLine( snapshot ) ).append( "<br/>" );
        final LarvaPlayerResourceSnapshot resources = snapshot.getSnapshot();
        if ( resources == null )
            html.append( "Supply: unknown" );
        else {
            final String at = LarvaGameClock.format( resources.getLoop() );
            html.append( "Supply: " ).append( supply( resources ) ).append( " at " ).append( at ).append( "<br/>" );
            html.append( LarvaProductionReadouts.workersAndArmyText( resources, LarvaProductionReadouts.inProductionAtLoop( droneEggs, resources.getLoop() ),
                    LarvaProductionReadouts.IN_EGGS ) ).append( "<br/>" );
            html.append( "Resource snapshot: " ).append( at ).append( "<br/>Minerals: " ).append( intText( resources.getMineralsCurrent() ) )
                    .append( ", Gas: " ).append( intText( resources.getGasCurrent() ) );
        }
        return html.append( "</html>" ).toString();
    }

    static String title( final SpendingRound round ) {
        return "Larva spent: " + round.getEggCount() + ( round.getEggCount() == 1 ? " egg" : " eggs" );
    }

    /** @return {@code Round: 7:42 - 7:44 (3 drones, 1 overlord)}; one egg: {@code Round: 7:42 (1 drone)} */
    static String roundLine( final SpendingRound round, final RoundSnapshot snapshot ) {
        final String times = LarvaGameClock.format( round.getStartLoop() ).equals( LarvaGameClock.format( round.getEndLoop() ) )
                ? LarvaGameClock.format( round.getStartLoop() )
                : LarvaGameClock.format( round.getStartLoop() ) + " - " + LarvaGameClock.format( round.getEndLoop() );
        final List< String > parts = new ArrayList<>();
        for ( final Map.Entry< String, Integer > entry : snapshot.getHatchedTypeCounts().entrySet() )
            parts.add( entry.getValue() + " " + unitName( entry.getKey(), entry.getValue().intValue() ) );
        if ( snapshot.getKilledEggs() > 0 )
            parts.add( snapshot.getKilledEggs() + ( snapshot.getKilledEggs() == 1 ? " egg killed" : " eggs killed" ) );
        if ( snapshot.getUnhatchedEggs() > 0 )
            parts.add( snapshot.getUnhatchedEggs() + ( snapshot.getUnhatchedEggs() == 1 ? " still an egg at the end" : " still eggs at the end" ) );
        return "Round: " + times + ( parts.isEmpty() ? "" : " (" + join( parts ) + ")" );
    }

    /** @return {@code Gap since the last round: 14 s}, with why it was left out of the spending gap */
    static String gapLine( final SpendingGap gap ) {
        final String text = "Gap since the last round: " + LarvaSupplyTooltipText.duration( gap.getLengthLoops() );
        switch ( gap.getReason() ) {
            case NO_LARVA :
                return text + " (left out: no larva for most of it)";
            case SUPPLY :
                return text + " (left out: supply blocked for most of it)";
            case KEPT :
            default :
                return text;
        }
    }

    static String larvaLeftLine( final RoundSnapshot snapshot ) {
        final String text = "Larva left: " + snapshot.getLarvaLeft();
        if ( snapshot.getLarvaLeft() == 0 )
            return text;
        if ( snapshot.isCouldSpend() )
            return text + " (minerals and supply allowed more)";
        if ( snapshot.isMaxedAtEnd() )
            return text + " (maxed out)";
        if ( snapshot.getSnapshot() == null )
            return text;
        final String at = LarvaGameClock.format( snapshot.getSnapshot().getLoop() );
        if ( RhythmAnalyzer.isMaxed( snapshot.getSnapshot() ) )
            return text + " (maxed out at " + at + ")";
        return text + " (not enough minerals or supply at " + at + ")";
    }

    /** @return {@code 70/90}; the cap counts up to 200 */
    static String supply( final LarvaPlayerResourceSnapshot resources ) {
        if ( resources.getFoodUsed() == null || resources.getFoodMade() == null )
            return "unknown";
        return SupplyUnits.format( resources.getFoodUsed().intValue() ) + "/"
                + SupplyUnits.format( Math.min( resources.getFoodMade().intValue(), SupplyUnits.MAX_CAP ) );
    }

    /** @return a unit type as words: {@code Drone} → {@code drone(s)}, {@code SwarmHostMP} → {@code swarm host(s)} */
    static String unitName( final String type, final int count ) {
        String name = type == null ? "unit" : type;
        if ( name.endsWith( "MP" ) )
            name = name.substring( 0, name.length() - 2 );
        final StringBuilder words = new StringBuilder();
        for ( int i = 0; i < name.length(); i++ ) {
            final char c = name.charAt( i );
            if ( Character.isUpperCase( c ) && i > 0 )
                words.append( ' ' );
            words.append( Character.toLowerCase( c ) );
        }
        return count == 1 ? words.toString() : plural( words.toString() );
    }

    /** @return the English plural: {@code roach} → {@code roaches}, {@code lurker} → {@code lurkers}, {@code fly} → {@code flies} */
    static String plural( final String noun ) {
        if ( noun.endsWith( "s" ) || noun.endsWith( "x" ) || noun.endsWith( "z" ) || noun.endsWith( "ch" ) || noun.endsWith( "sh" ) )
            return noun + "es";
        if ( noun.length() > 1 && noun.endsWith( "y" ) && "aeiou".indexOf( noun.charAt( noun.length() - 2 ) ) < 0 )
            return noun.substring( 0, noun.length() - 1 ) + "ies";
        return noun + "s";
    }

    private static String join( final List< String > parts ) {
        final StringBuilder text = new StringBuilder();
        for ( final String part : parts )
            text.append( text.length() == 0 ? "" : ", " ).append( part );
        return text.toString();
    }

    private static String intText( final Integer value ) {
        return value == null ? "n/a" : value.toString();
    }
}
