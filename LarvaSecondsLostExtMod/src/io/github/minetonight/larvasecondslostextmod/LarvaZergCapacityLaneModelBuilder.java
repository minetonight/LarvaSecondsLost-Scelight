package io.github.minetonight.larvasecondslostextmod;

import io.github.minetonight.larvasecondslostextmod.resources.ResourceBankLevel;
import io.github.minetonight.larvasecondslostextmod.zergproduction.ZergCapacityLane;
import io.github.minetonight.larvasecondslostextmod.zergproduction.ZergCapacityWindow;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Builds the Production capacity lane of a Zerg player (Epic 30, S05) and its tooltips. Pure and stateless. */
final class LarvaZergCapacityLaneModelBuilder {

    /** Units named in the tooltip's mix, most first. */
    static final int MIX_NAMES = 3;

    /** The unit names of the mix, plural, as players say them. */
    private static final Map< String, String > NAMES;

    static {
        final Map< String, String > m = new HashMap<>();
        m.put( "Drone", "drones" );
        m.put( "Zergling", "zerglings" );
        m.put( "Overlord", "overlords" );
        m.put( "Roach", "roaches" );
        m.put( "Hydralisk", "hydralisks" );
        m.put( "Mutalisk", "mutalisks" );
        m.put( "Corruptor", "corruptors" );
        m.put( "Infestor", "infestors" );
        m.put( "SwarmHostMP", "swarm hosts" );
        m.put( "Viper", "vipers" );
        m.put( "Ultralisk", "ultralisks" );
        m.put( "Baneling", "banelings" );
        m.put( "Ravager", "ravagers" );
        m.put( "LurkerMP", "lurkers" );
        m.put( "BroodLord", "brood lords" );
        m.put( "Overseer", "overseers" );
        m.put( "OverlordTransport", "transport overlords" );
        NAMES = Collections.unmodifiableMap( m );
    }

    private LarvaZergCapacityLaneModelBuilder() {
    }

    /** @return the page model of the lane: its segments, a hover per sample window */
    static LarvaZergCapacityLaneModel build( final ZergCapacityLane lane ) {
        final List< LarvaZergCapacityLaneModel.Segment > segments = new ArrayList<>();
        for ( final ZergCapacityLane.Segment segment : lane.getSegments() ) {
            final List< LarvaZergCapacityLaneModel.Hover > hovers = new ArrayList<>();
            for ( final ZergCapacityLane.Window window : segment.getWindows() )
                hovers.add( new LarvaZergCapacityLaneModel.Hover( LarvaGameClock.loopToMs( window.getStartLoop() ),
                        LarvaGameClock.loopToMs( window.getEndLoop() ), tooltip( window ) ) );
            segments.add( new LarvaZergCapacityLaneModel.Segment( LarvaGameClock.loopToMs( segment.getStartLoop() ),
                    LarvaGameClock.loopToMs( segment.getEndLoop() ), segment.getLevel(), hovers ) );
        }
        return new LarvaZergCapacityLaneModel( segments );
    }

    /**
     * @return the window's tooltip:
     *
     *         <pre>
     * Production capacity 8:00–8:07
     * last 60 s: 15 larva born (9 natural, 6 injected), 2 on hand
     * cost per larva 92 (drones, roaches, overlords)
     * capacity 1,380 per minute, income left for larva 1,640 per minute: 84% (under)
     * income 1,890 per minute, 250 per minute spent without larva (queens, buildings, tech, upgrades)
     *         </pre>
     */
    static String tooltip( final ZergCapacityLane.Window window ) {
        final ZergCapacityWindow w = window.getTrailing();
        final double minutes = LarvaGameClock.loopsToMinutes( w.getTo() - w.getFrom() );
        final StringBuilder text = new StringBuilder( "<html><b>" ).append( LarvaZergCapacityLaneModel.TITLE ).append( "</b> " )
                .append( LarvaGameClock.format( window.getStartLoop() ) ).append( '–' ).append( LarvaGameClock.format( window.getEndLoop() ) );
        text.append( "<br/>last " ).append( LarvaGameClock.roundSeconds( w.getTo() - w.getFrom() ) ).append( " s: " ).append( w.getLarvaBorn() )
                .append( " larva born (" ).append( w.getNatural() ).append( " natural, " ).append( w.getInjected() ).append( " injected), " )
                .append( w.getOnHand() ).append( " on hand" );
        text.append( "<br/>cost per larva " ).append( Math.round( w.getCostPerLarva() ) ).append( " (" ).append( mix( w ) ).append( ')' );
        text.append( "<br/>capacity " ).append( perMinute( w.getCapacity(), minutes ) );
        final Double ratio = w.getRatio();
        if ( ratio == null )
            text.append( ", no income left for larva" );
        else
            text.append( ", income left for larva " ).append( perMinute( w.getMoneyForLarva(), minutes ) ).append( ": <b>" )
                    .append( LarvaTerranProtossTableViewModels.capacity( ratio ) ).append( "</b>" );
        if ( w.getIncome() != null )
            text.append( "<br/>income " ).append( perMinute( w.getIncome().doubleValue(), minutes ) ).append( ", " )
                    .append( perMinute( Math.max( 0.0d, w.getIncome().doubleValue() - w.getMoneyForLarva() ), minutes ) )
                    .append( " spent without larva (queens, buildings, tech, upgrades)" );
        return text.append( "</html>" ).toString();
    }

    /** @return {@code drones, roaches, overlords}: the most made units first; or why the cost is borrowed */
    static String mix( final ZergCapacityWindow w ) {
        if ( !w.isOwnMix() )
            return "no eggs in the span: the phase's or the game's units";
        final StringBuilder names = new StringBuilder();
        int count = 0;
        for ( final String type : w.getMix().keySet() ) {
            if ( count == MIX_NAMES )
                break;
            if ( count > 0 )
                names.append( ", " );
            final String name = NAMES.get( type );
            names.append( name == null ? type : name );
            count++;
        }
        return names.toString();
    }

    /** @return {@code 1,380 per minute} */
    private static String perMinute( final double amount, final double minutes ) {
        return ResourceBankLevel.number( (int) Math.round( minutes <= 0.0d ? 0.0d : amount / minutes ) ) + " per minute";
    }
}
