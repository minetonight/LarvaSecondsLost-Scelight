package io.github.minetonight.larvasecondslostextmod;

import io.github.minetonight.larvasecondslostextmod.supply.CapChange;
import io.github.minetonight.larvasecondslostextmod.supply.ProviderLine;
import io.github.minetonight.larvasecondslostextmod.supply.SupplyBlock;
import io.github.minetonight.larvasecondslostextmod.supply.SupplyBlockCause;
import io.github.minetonight.larvasecondslostextmod.supply.SupplyBlockCauseClassifier;
import io.github.minetonight.larvasecondslostextmod.supply.SupplyLoss;
import io.github.minetonight.larvasecondslostextmod.supply.SupplyUnits;
import io.github.minetonight.larvasecondslostextmod.supply.SupplyZone;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The hover text of a supply rail zone (Epic 21, section 3.4). Every time goes through {@link LarvaGameClock}. */
final class LarvaSupplyTooltipText {

    static final String OPENING_NOTE = LarvaSupplyVocabulary.ZERG.openingNote;

    private static final String SUPPLY_DROP = "supply drop";

    private static final String SUPPLY_DROPS = "supply drops";

    private LarvaSupplyTooltipText() {
    }

    /** @return the title of a Zerg zone */
    static String title( final SupplyBlockCause cause ) {
        return LarvaSupplyVocabulary.ZERG.title( cause );
    }

    /**
     * @param block the zone
     * @param townHallSupply supply of one finished town hall in this replay, fixed point
     * @param snapshot the resource snapshot at the zone's first sample; may be null
     * @return the tooltip HTML
     */
    static String tooltip( final SupplyBlock block, final int townHallSupply, final LarvaPlayerResourceSnapshot snapshot ) {
        return tooltip( block, townHallSupply, snapshot, LarvaSupplyVocabulary.ZERG, SupplyBlockCauseClassifier.WINDOW_LOOPS );
    }

    /**
     * @param words the race's words
     * @param windowLoops the cause window of the player's rail
     * @return the tooltip HTML
     */
    static String tooltip( final SupplyBlock block, final int townHallSupply, final LarvaPlayerResourceSnapshot snapshot,
            final LarvaSupplyVocabulary words, final int windowLoops ) {
        return tooltip( block, townHallSupply, snapshot, words, windowLoops, null, LarvaProductionReadouts.IN_EGGS );
    }

    /**
     * @param workerWindows {start, end} loops of the player's workers in production (drone eggs, SCVs and probes in training), for the
     *            workers and army supply line (2026-12-17); null: none known
     * @param inProductionWords {@link LarvaProductionReadouts#IN_EGGS} or {@link LarvaProductionReadouts#IN_PRODUCTION}
     */
    static String tooltip( final SupplyBlock block, final int townHallSupply, final LarvaPlayerResourceSnapshot snapshot,
            final LarvaSupplyVocabulary words, final int windowLoops, final List< int[] > workerWindows, final String inProductionWords ) {
        final SupplyZone zone = block.getZone();
        final StringBuilder html = new StringBuilder( "<html><b>" ).append( words.title( block.getCause() ) ).append( "</b><br/>" );
        html.append( zone.getKind() == SupplyZone.Kind.MAXED ? "Maxed: " : "Block: " ).append( LarvaGameClock.format( zone.getStartLoop() ) ).append( " - " )
                .append( LarvaGameClock.format( zone.getEndLoop() ) ).append( " (" ).append( duration( zone.getLengthLoops() ) ).append( ")<br/>" );
        html.append( "Supply: " ).append( SupplyUnits.format( zone.getFirstSample().getUsed() ) ).append( '/' )
                .append( SupplyUnits.format( zone.getFirstSample().getCap() ) ).append( " at " ).append( LarvaGameClock.format( zone.getFirstSample().getLoop() ) )
                .append( "<br/>" );
        if ( snapshot != null )
            html.append( LarvaProductionReadouts.workersAndArmyText( snapshot, LarvaProductionReadouts.inProductionAtLoop( workerWindows, snapshot.getLoop() ),
                    inProductionWords ) ).append( snapshot.getLoop() == zone.getFirstSample().getLoop() ? "" : " at " + LarvaGameClock.format( snapshot.getLoop() ) )
                    .append( "<br/>" );
        if ( block.getCause() == SupplyBlockCause.OPENING )
            html.append( words.openingNote ).append( "<br/>" );
        else if ( block.getCause() != SupplyBlockCause.MAXED )
            html.append( causeLine( block, words, windowLoops ) ).append( "<br/>" );
        if ( !block.getLossesDuring().isEmpty() )
            html.append( "While blocked: " ).append( describe( block.getLossesDuring(), words ) ).append( "<br/>" );
        html.append( "Ended by: " ).append( endedBy( block, townHallSupply, words ) ).append( "<br/>" );
        final String verdict = providerLine( block, words );
        if ( verdict != null )
            html.append( verdict ).append( "<br/>" );
        if ( snapshot != null )
            html.append( "Resource snapshot: " ).append( LarvaGameClock.format( snapshot.getLoop() ) ).append( "<br/>Minerals: " )
                    .append( intText( snapshot.getMineralsCurrent() ) ).append( ", Gas: " ).append( intText( snapshot.getGasCurrent() ) );
        return html.append( "</html>" ).toString();
    }

    static String causeLine( final SupplyBlock block ) {
        return causeLine( block, LarvaSupplyVocabulary.ZERG, SupplyBlockCauseClassifier.WINDOW_LOOPS );
    }

    static String causeLine( final SupplyBlock block, final LarvaSupplyVocabulary words, final int windowLoops ) {
        if ( block.getCause() != SupplyBlockCause.FORGOT ) {
            int lost = 0;
            for ( final SupplyLoss loss : block.getCauseLosses() )
                lost += loss.getSupply();
            return "Cause: " + describe( block.getCauseLosses(), words ) + " (-" + SupplyUnits.format( lost ) + " supply)";
        }
        final StringBuilder line = new StringBuilder( "Cause: " ).append( words.nothingLost ).append( " in the " )
                .append( duration( windowLoops ) ).append( " before" );
        final int start = block.getZone().getStartLoop();
        for ( final SupplyLoss loss : block.getEarlierLosses() ) {
            line.append( " (" ).append( words.noun( loss.getKind(), 1 ) ).append( " lost at " ).append( LarvaGameClock.format( loss.getLoop() ) )
                    .append( ", " );
            if ( loss.getLoop() >= start )
                line.append( "as the block began" );
            else
                line.append( duration( start - loss.getLoop() ) ).append( " before" );
            if ( start - loss.getLoop() <= windowLoops )
                line.append( ", blocked even without it" );
            line.append( ')' );
        }
        return line.toString();
    }

    /** @return Zerg losses grouped by kind and side: {@code 2 overlords killed near the player's bases at 6:05 and 6:08} */
    static String describe( final List< SupplyLoss > losses ) {
        return describe( losses, LarvaSupplyVocabulary.ZERG );
    }

    static String describe( final List< SupplyLoss > losses, final LarvaSupplyVocabulary words ) {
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
            final StringBuilder part = new StringBuilder().append( count ).append( ' ' ).append( words.noun( first.getKind(), count ) ).append( " killed" );
            if ( first.getKind() != SupplyLoss.Kind.TOWN_HALL )
                part.append( first.getSide() == SupplyLoss.Side.OWN ? " near the player's bases" : " near the enemy bases" );
            parts.add( part.append( " at " ).append( times( group.getValue() ) ).toString() );
        }
        return join( parts, "; " );
    }

    static String endedBy( final SupplyBlock block, final int townHallSupply ) {
        return endedBy( block, townHallSupply, LarvaSupplyVocabulary.ZERG );
    }

    static String endedBy( final SupplyBlock block, final int townHallSupply, final LarvaSupplyVocabulary words ) {
        final SupplyZone zone = block.getZone();
        final String at = LarvaGameClock.format( zone.getEndLoop() );
        switch ( zone.getEndEdge() ) {
            case CAP_RAISE :
                if ( zone.getEndProvider() == CapChange.Provider.TOWN_HALL )
                    return "the " + words.noun( SupplyLoss.Kind.TOWN_HALL, 1 ) + " finishing at " + at + " (+" + SupplyUnits.format( townHallSupply ) + ")";
                final List< Integer > done = new ArrayList<>();
                final List< Integer > drops = new ArrayList<>();
                for ( final ProviderLine line : block.getProviderLines() )
                    if ( !line.isKilled() )
                        ( line.isSupplyDrop() ? drops : done ).add( Integer.valueOf( line.getEndLoop() ) );
                if ( done.isEmpty() && drops.isEmpty() ) {
                    if ( zone.getEndProvider() == CapChange.Provider.SUPPLY_DROP )
                        return "a " + SUPPLY_DROP + " landed at " + at;
                    return ( words == LarvaSupplyVocabulary.ZERG ? "an " : "a " ) + words.provider( 1 ) + " " + words.doneVerb + " at " + at;
                }
                final List< String > parts = new ArrayList<>();
                if ( !done.isEmpty() )
                    parts.add( done.size() + " " + words.provider( done.size() ) + " " + words.doneVerb + " at " + times( done ) );
                if ( !drops.isEmpty() )
                    parts.add( drops.size() + " " + ( drops.size() == 1 ? SUPPLY_DROP : SUPPLY_DROPS ) + " landed at " + times( drops ) );
                return join( parts, " and " );
            case SUPPLY_FREED :
                return "supply freed at " + at + " (" + words.freedReason + ")";
            case GAME_END :
                return "the end of the game";
            case CAP_CHANGE :
                return zone.getKind() == SupplyZone.Kind.MAXED ? "the cap dropping below 200 at " + at : "the cap reaching 200 at " + at;
            case MIDDLE :
            default :
                return "about " + at + " (between two supply samples)";
        }
    }

    /** @return the Zerg verdict line, or null when no overlord ended the zone */
    static String providerLine( final SupplyBlock block ) {
        return providerLine( block, LarvaSupplyVocabulary.ZERG );
    }

    /**
     * @return the provider verdict line, or null when no provider ended the zone. A supply drop is judged as a depot, by its cast; a
     *         note adds that it is a macro error, the energy of a MULE spent on a missing depot (F-22).
     */
    static String providerLine( final SupplyBlock block, final LarvaSupplyVocabulary words ) {
        final int start = block.getZone().getStartLoop();
        final List< ProviderLine > before = new ArrayList<>();
        final List< ProviderLine > after = new ArrayList<>();
        int bornLoop = -1;
        int drops = 0;
        for ( final ProviderLine line : block.getProviderLines() ) {
            if ( line.isKilled() )
                continue;
            ( line.isPreventive() ? before : after ).add( line );
            bornLoop = Math.max( bornLoop, line.getEndLoop() );
            if ( line.isSupplyDrop() )
                drops++;
        }
        final String verdict = verdict( before, after, start, bornLoop - start, words );
        if ( verdict == null )
            return null;
        return words.laneLabel + ": " + verdict + ( drops == 0 ? "" : "; " + dropNote( drops ) );
    }

    /** @return the verdict over the overlords, depots, pylons and supply drops, or null without one */
    private static String verdict( final List< ProviderLine > before, final List< ProviderLine > after, final int start,
            final int doneIntoBlock, final LarvaSupplyVocabulary words ) {
        if ( after.isEmpty() ) {
            if ( before.isEmpty() )
                return null;
            if ( before.size() == 1 )
                return "look preventive (" + theLine( before.get( 0 ), words ) + " " + duration( start - before.get( 0 ).getStartLoop() )
                        + " before the block and " + doneVerb( before.get( 0 ), words ) + " " + duration( doneIntoBlock ) + " into it)";
            return "look preventive (" + lines( before, words ) + " " + range( before, start ) + " before the block)";
        }
        if ( before.isEmpty() ) {
            if ( after.size() == 1 )
                return "look reactive (" + theLine( after.get( 0 ), words ) + " " + duration( after.get( 0 ).getStartLoop() - start )
                        + " after the block began)";
            return "look reactive (" + lines( after, words ) + " " + range( after, start ) + " after the block began)";
        }
        return "mixed (" + before.size() + " started before the block, " + after.size() + " after it)";
    }

    /** @return {@code the supply depot was placed}, {@code the supply drop was cast} */
    private static String theLine( final ProviderLine line, final LarvaSupplyVocabulary words ) {
        return line.isSupplyDrop() ? "the " + SUPPLY_DROP + " was cast" : "the " + words.lineNoun + " " + words.startVerb;
    }

    private static String doneVerb( final ProviderLine line, final LarvaSupplyVocabulary words ) {
        return line.isSupplyDrop() ? "landed" : words.doneVerb;
    }

    /** @return {@code 2 supply depots started}, {@code 2 supply drops were cast}, {@code 1 supply depot and 1 supply drop started} */
    private static String lines( final List< ProviderLine > lines, final LarvaSupplyVocabulary words ) {
        int drops = 0;
        for ( final ProviderLine line : lines )
            if ( line.isSupplyDrop() )
                drops++;
        final int others = lines.size() - drops;
        final String dropsText = drops + " " + ( drops == 1 ? SUPPLY_DROP : SUPPLY_DROPS );
        if ( others == 0 )
            return dropsText + " were cast";
        final String othersText = others + " " + ( others == 1 ? words.lineNoun : words.lineNouns );
        return ( drops == 0 ? othersText : othersText + " and " + dropsText ) + " started";
    }

    /** @return {@code the drop is a macro error: the energy of a MULE} */
    private static String dropNote( final int drops ) {
        if ( drops == 1 )
            return "the drop is a macro error: the energy of a MULE";
        return "the drops are macro errors: the energy of " + drops + " MULEs";
    }

    /** @return {@code 19 s} under a minute, else {@code m:ss} */
    static String duration( final int loops ) {
        final long ms = LarvaGameClock.loopToMs( Math.max( 0, loops ) );
        if ( ms < 59500L )
            return ( ms + 500L ) / 1000L + "s"; // the unit right after the number, everywhere (2026-12-16)
        return LarvaGameClock.formatMs( ms + 500L, false );
    }

    /** @return the range of the lines' starts from the block's start, e.g. {@code 2 s to 9 s} */
    private static String range( final List< ProviderLine > lines, final int start ) {
        int min = Integer.MAX_VALUE;
        int max = Integer.MIN_VALUE;
        for ( final ProviderLine line : lines ) {
            final int offset = Math.abs( line.getStartLoop() - start );
            min = Math.min( min, offset );
            max = Math.max( max, offset );
        }
        final String low = duration( min );
        final String high = duration( max );
        return low.equals( high ) ? low : low + " to " + high;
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
