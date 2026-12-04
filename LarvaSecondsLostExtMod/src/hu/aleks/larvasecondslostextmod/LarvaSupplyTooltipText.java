package hu.aleks.larvasecondslostextmod;

import hu.aleks.larvasecondslostextmod.supply.CapChange;
import hu.aleks.larvasecondslostextmod.supply.OverlordEgg;
import hu.aleks.larvasecondslostextmod.supply.SupplyBlock;
import hu.aleks.larvasecondslostextmod.supply.SupplyBlockCause;
import hu.aleks.larvasecondslostextmod.supply.SupplyBlockCauseClassifier;
import hu.aleks.larvasecondslostextmod.supply.SupplyLoss;
import hu.aleks.larvasecondslostextmod.supply.SupplyUnits;
import hu.aleks.larvasecondslostextmod.supply.SupplyZone;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The hover text of a supply rail zone (Epic 21, section 3.4). Every time goes through {@link LarvaGameClock}. */
final class LarvaSupplyTooltipText {

    static final String OPENING_NOTE = "Every game has one: masters to pro wait about 14 s here, silver to dia 20-25 s.";

    private LarvaSupplyTooltipText() {
    }

    /** @return the title of a zone */
    static String title( final SupplyBlockCause cause ) {
        switch ( cause ) {
            case OPENING :
                return "Opening block";
            case MAXED :
                return "Maxed out";
            case SCOUT_OVERLORD_LOST :
                return "Supply block: scouting overlord lost";
            case OVERLORD_LOST_AT_HOME :
                return "Supply block: overlords lost at home";
            case HATCHERY_LOST :
                return "Supply block: hatchery lost";
            case FORGOT :
            default :
                return "Supply block: overlords forgotten";
        }
    }

    /**
     * @param block the zone
     * @param townHallSupply supply of one finished town hall in this replay, fixed point
     * @param snapshot the resource snapshot at the zone's first sample; may be null
     * @return the tooltip HTML
     */
    static String tooltip( final SupplyBlock block, final int townHallSupply, final LarvaPlayerResourceSnapshot snapshot ) {
        final SupplyZone zone = block.getZone();
        final StringBuilder html = new StringBuilder( "<html><b>" ).append( title( block.getCause() ) ).append( "</b><br/>" );
        html.append( zone.getKind() == SupplyZone.Kind.MAXED ? "Maxed: " : "Block: " ).append( LarvaGameClock.format( zone.getStartLoop() ) ).append( " - " )
                .append( LarvaGameClock.format( zone.getEndLoop() ) ).append( " (" ).append( duration( zone.getLengthLoops() ) ).append( ")<br/>" );
        html.append( "Supply: " ).append( SupplyUnits.format( zone.getFirstSample().getUsed() ) ).append( '/' )
                .append( SupplyUnits.format( zone.getFirstSample().getCap() ) ).append( " at " ).append( LarvaGameClock.format( zone.getFirstSample().getLoop() ) )
                .append( "<br/>" );
        if ( block.getCause() == SupplyBlockCause.OPENING )
            html.append( OPENING_NOTE ).append( "<br/>" );
        else if ( block.getCause() != SupplyBlockCause.MAXED )
            html.append( causeLine( block ) ).append( "<br/>" );
        if ( !block.getLossesDuring().isEmpty() )
            html.append( "While blocked: " ).append( describe( block.getLossesDuring() ) ).append( "<br/>" );
        html.append( "Ended by: " ).append( endedBy( block, townHallSupply ) ).append( "<br/>" );
        final String overlords = overlordLine( block );
        if ( overlords != null )
            html.append( overlords ).append( "<br/>" );
        if ( snapshot != null )
            html.append( "Resource snapshot: " ).append( LarvaGameClock.format( snapshot.getLoop() ) ).append( "<br/>Minerals: " )
                    .append( intText( snapshot.getMineralsCurrent() ) ).append( ", Gas: " ).append( intText( snapshot.getGasCurrent() ) );
        return html.append( "</html>" ).toString();
    }

    static String causeLine( final SupplyBlock block ) {
        if ( block.getCause() != SupplyBlockCause.FORGOT ) {
            int lost = 0;
            for ( final SupplyLoss loss : block.getCauseLosses() )
                lost += loss.getSupply();
            return "Cause: " + describe( block.getCauseLosses() ) + " (-" + SupplyUnits.format( lost ) + " supply)";
        }
        final StringBuilder line = new StringBuilder( "Cause: no overlord, egg or hatchery lost in the " )
                .append( duration( SupplyBlockCauseClassifier.WINDOW_LOOPS ) ).append( " before" );
        final int start = block.getZone().getStartLoop();
        for ( final SupplyLoss loss : block.getEarlierLosses() ) {
            line.append( " (" ).append( noun( loss.getKind(), 1 ) ).append( " lost at " ).append( LarvaGameClock.format( loss.getLoop() ) ).append( ", " );
            if ( loss.getLoop() >= start )
                line.append( "as the block began" );
            else
                line.append( duration( start - loss.getLoop() ) ).append( " before" );
            if ( start - loss.getLoop() <= SupplyBlockCauseClassifier.WINDOW_LOOPS )
                line.append( ", blocked even without it" );
            line.append( ')' );
        }
        return line.toString();
    }

    /** @return the losses grouped by kind and side: {@code 2 overlords killed near the player's bases at 6:05 and 6:08} */
    static String describe( final List< SupplyLoss > losses ) {
        final Map< String, List< Integer > > groups = new LinkedHashMap<>();
        final Map< String, SupplyLoss > firstOfGroup = new LinkedHashMap<>();
        for ( final SupplyLoss loss : losses ) {
            final String key = loss.getKind() + "/" + ( loss.getKind() == SupplyLoss.Kind.TOWN_HALL ? "" : loss.getSide() );
            if ( !groups.containsKey( key ) ) {
                groups.put( key, new ArrayList< Integer >() );
                firstOfGroup.put( key, loss );
            }
            groups.get( key ).add( Integer.valueOf( loss.getLoop() ) );
        }
        final List< String > parts = new ArrayList<>();
        for ( final Map.Entry< String, List< Integer > > group : groups.entrySet() ) {
            final SupplyLoss first = firstOfGroup.get( group.getKey() );
            final int count = group.getValue().size();
            final StringBuilder part = new StringBuilder().append( count ).append( ' ' ).append( noun( first.getKind(), count ) ).append( " killed" );
            if ( first.getKind() != SupplyLoss.Kind.TOWN_HALL )
                part.append( first.getSide() == SupplyLoss.Side.OWN ? " near the player's bases" : " near the enemy bases" );
            parts.add( part.append( " at " ).append( times( group.getValue() ) ).toString() );
        }
        return join( parts, "; " );
    }

    static String endedBy( final SupplyBlock block, final int townHallSupply ) {
        final SupplyZone zone = block.getZone();
        final String at = LarvaGameClock.format( zone.getEndLoop() );
        switch ( zone.getEndEdge() ) {
            case CAP_RAISE :
                if ( zone.getEndProvider() == CapChange.Provider.TOWN_HALL )
                    return "the hatchery finishing at " + at + " (+" + SupplyUnits.format( townHallSupply ) + ")";
                final List< Integer > hatched = new ArrayList<>();
                for ( final OverlordEgg egg : block.getOverlords() )
                    if ( !egg.isKilled() )
                        hatched.add( Integer.valueOf( egg.getEndLoop() ) );
                if ( hatched.isEmpty() )
                    return "an overlord hatched at " + at;
                return hatched.size() + " " + ( hatched.size() == 1 ? "overlord" : "overlords" ) + " hatched at " + times( hatched );
            case SUPPLY_FREED :
                return "supply freed at " + at + " (units lost or drones became buildings)";
            case GAME_END :
                return "the end of the game";
            case CAP_CHANGE :
                return zone.getKind() == SupplyZone.Kind.MAXED ? "the cap dropping below 200 at " + at : "the cap reaching 200 at " + at;
            case MIDDLE :
            default :
                return "about " + at + " (between two supply samples)";
        }
    }

    /** @return the overlord verdict line, or null when no overlord ended the zone */
    static String overlordLine( final SupplyBlock block ) {
        final int start = block.getZone().getStartLoop();
        final List< Integer > before = new ArrayList<>();
        final List< Integer > after = new ArrayList<>();
        int bornLoop = -1;
        for ( final OverlordEgg egg : block.getOverlords() ) {
            if ( egg.isKilled() )
                continue;
            if ( egg.isPreventive() )
                before.add( Integer.valueOf( start - egg.getEggStartLoop() ) );
            else
                after.add( Integer.valueOf( egg.getEggStartLoop() - start ) );
            bornLoop = Math.max( bornLoop, egg.getEndLoop() );
        }
        if ( before.isEmpty() && after.isEmpty() )
            return null;
        if ( after.isEmpty() ) {
            if ( before.size() == 1 )
                return "Overlords: look preventive (the egg started " + duration( before.get( 0 ).intValue() ) + " before the block and hatched "
                        + duration( bornLoop - start ) + " into it)";
            return "Overlords: look preventive (" + before.size() + " eggs started " + range( before ) + " before the block)";
        }
        if ( before.isEmpty() ) {
            if ( after.size() == 1 )
                return "Overlords: look reactive (the egg started " + duration( after.get( 0 ).intValue() ) + " after the block began)";
            return "Overlords: look reactive (" + after.size() + " eggs started " + range( after ) + " after the block began)";
        }
        return "Overlords: mixed (" + before.size() + " started before the block, " + after.size() + " after it)";
    }

    /** @return {@code 19 s} under a minute, else {@code m:ss} */
    static String duration( final int loops ) {
        final long ms = LarvaGameClock.loopToMs( Math.max( 0, loops ) );
        if ( ms < 59500L )
            return ( ms + 500L ) / 1000L + " s";
        return LarvaGameClock.formatMs( ms + 500L, false );
    }

    private static String range( final List< Integer > loops ) {
        int min = Integer.MAX_VALUE;
        int max = Integer.MIN_VALUE;
        for ( final Integer loop : loops ) {
            min = Math.min( min, loop.intValue() );
            max = Math.max( max, loop.intValue() );
        }
        final String low = duration( min );
        final String high = duration( max );
        return low.equals( high ) ? low : low + " to " + high;
    }

    private static String noun( final SupplyLoss.Kind kind, final int count ) {
        switch ( kind ) {
            case TOWN_HALL :
                return count == 1 ? "hatchery" : "hatcheries";
            case OVERLORD_EGG :
                return count == 1 ? "overlord egg" : "overlord eggs";
            case OVERLORD :
            default :
                return count == 1 ? "overlord" : "overlords";
        }
    }

    /** @return {@code 6:05}, {@code 6:05 and 6:08}, {@code 6:05, 6:08 and 6:12} */
    static String times( final List< Integer > loops ) {
        final List< String > texts = new ArrayList<>();
        for ( final Integer loop : loops )
            texts.add( LarvaGameClock.format( loop.intValue() ) );
        if ( texts.size() <= 1 )
            return join( texts, "" );
        return join( texts.subList( 0, texts.size() - 1 ), ", " ) + " and " + texts.get( texts.size() - 1 );
    }

    private static String join( final List< String > parts, final String separator ) {
        final StringBuilder text = new StringBuilder();
        for ( final String part : parts )
            text.append( text.length() == 0 ? "" : separator ).append( part );
        return text.toString();
    }

    private static String intText( final Integer value ) {
        return value == null ? "unknown" : value.toString();
    }
}
