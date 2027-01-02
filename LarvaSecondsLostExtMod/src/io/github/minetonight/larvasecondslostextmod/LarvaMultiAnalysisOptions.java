package io.github.minetonight.larvasecondslostextmod;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * The choices of a multi analysis (epic 23, 3.9; E23-S21, S22): one or two target races and the game kind filter. Immutable; the hub
 * captures them when the button is clicked.
 */
public final class LarvaMultiAnalysisOptions {

    /** The hub's start state: Zerg, ladder games (as before version 4.0). */
    public static final LarvaMultiAnalysisOptions DEFAULT = new LarvaMultiAnalysisOptions( EnumSet.of( LarvaRace.ZERG ), LarvaGameKindFilter.LADDER );

    /** At most this many races. */
    public static final int MAX_RACES = 2;

    private final Set< LarvaRace > races;

    private final LarvaGameKindFilter filter;

    /**
     * @param races one or two of Zerg, Terran, Protoss
     * @param filter the game kind filter
     */
    public LarvaMultiAnalysisOptions( final Set< LarvaRace > races, final LarvaGameKindFilter filter ) {
        if ( races == null || races.isEmpty() || races.size() > MAX_RACES || filter == null )
            throw new IllegalArgumentException( "One or two target races and a filter are required." );
        for ( final LarvaRace race : races )
            if ( race != LarvaRace.ZERG && race != LarvaRace.TERRAN && race != LarvaRace.PROTOSS )
                throw new IllegalArgumentException( "Not a target race: " + race );
        this.races = Collections.unmodifiableSet( EnumSet.copyOf( races ) );
        this.filter = filter;
    }

    /** @return the options of the former "Ladder games only" checkbox: Zerg, Ladder or Mixed */
    public static LarvaMultiAnalysisOptions zerg( final boolean ladderOnly ) {
        return ladderOnly ? DEFAULT : new LarvaMultiAnalysisOptions( EnumSet.of( LarvaRace.ZERG ), LarvaGameKindFilter.MIXED );
    }

    /** @return the target races, in the enum's order (Zerg, Terran, Protoss) */
    public Set< LarvaRace > getRaces() {
        return races;
    }

    public boolean isTarget( final LarvaRace race ) {
        return races.contains( race );
    }

    /** @return true if Terran or Protoss is a target: the T/P analysis runs */
    public boolean hasTerranOrProtoss() {
        return races.contains( LarvaRace.TERRAN ) || races.contains( LarvaRace.PROTOSS );
    }

    public LarvaGameKindFilter getFilter() {
        return filter;
    }

    /** @return true if the run looks at archon teams instead of people (Epic 37, D-08) */
    public boolean isArchon() {
        return filter == LarvaGameKindFilter.ARCHON;
    }

    /** @return {@code Zerg}, {@code Zerg or Terran}: the races in a sentence */
    public String racesText() {
        final List< String > names = new ArrayList<>();
        for ( final LarvaRace race : races )
            names.add( race.getDisplayName() );
        return names.size() == 1 ? names.get( 0 ) : names.get( 0 ) + " or " + names.get( 1 );
    }

    /** @return {@code races=zerg,terran filter=ladder}, the dev commands' and the CLI's form */
    @Override
    public String toString() {
        final StringBuilder text = new StringBuilder( "races=" );
        boolean first = true;
        for ( final LarvaRace race : races ) {
            text.append( first ? "" : "," ).append( race.name().toLowerCase( Locale.ROOT ) );
            first = false;
        }
        return text.append( " filter=" ).append( filter.name().toLowerCase( Locale.ROOT ) ).toString();
    }

    /** @return the races of {@code zerg,terran}; null if a name is unknown, none is given, or more than two */
    public static Set< LarvaRace > parseRaces( final String text ) {
        final Set< LarvaRace > races = EnumSet.noneOf( LarvaRace.class );
        for ( final String part : text.split( "," ) ) {
            final String name = part.trim().toUpperCase( Locale.ROOT );
            if ( !"ZERG".equals( name ) && !"TERRAN".equals( name ) && !"PROTOSS".equals( name ) )
                return null;
            races.add( LarvaRace.valueOf( name ) );
        }
        return races.isEmpty() || races.size() > MAX_RACES ? null : races;
    }

    @Override
    public boolean equals( final Object other ) {
        return other instanceof LarvaMultiAnalysisOptions && ( (LarvaMultiAnalysisOptions) other ).races.equals( races )
                && ( (LarvaMultiAnalysisOptions) other ).filter == filter;
    }

    @Override
    public int hashCode() {
        return races.hashCode() * 31 + filter.hashCode();
    }
}
