package io.github.minetonight.larvasecondslostextmod;

import io.github.minetonight.larvasecondslostextmod.production.TerranProtossPlayerAnalysis;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Where the replay page's two time lines start when a replay opens (Epic 32): line 1 at the start of mid game, line 2 at the start of
 * late game.
 *
 * <p>Phases belong to a player (36 and 66 workers), so the lines follow one player: the Zerg player, in a game without Zerg the first
 * player on the page. A phase that player never reached is taken from the next player who reached it (maintainer 2026-12-30). A phase no
 * player reached leaves its line off.</p>
 */
final class LarvaPhaseLinePreset {

    private LarvaPhaseLinePreset() {
    }

    /** Sets both lines of {@code lines} for {@code model}; without a model, or without phases, both are off. */
    static void apply( final LarvaTimeLines lines, final LarvaTimelineModel model ) {
        final List< Map< LarvaGamePhase, LarvaPhaseInterval > > players = playersByPriority( model );
        lines.set( LarvaTimeLines.FIRST, firstStart( players, LarvaGamePhase.MID ) );
        lines.set( LarvaTimeLines.SECOND, firstStart( players, LarvaGamePhase.LATE ) );
    }

    /**
     * @param players every player's phase intervals, the player the lines follow first
     * @return the loop where the first player who reached {@code phase} reached it, or {@code null} when none did
     */
    static Integer firstStart( final List< Map< LarvaGamePhase, LarvaPhaseInterval > > players, final LarvaGamePhase phase ) {
        for ( final Map< LarvaGamePhase, LarvaPhaseInterval > intervals : players ) {
            final Integer start = startIfReached( intervals, phase );
            if ( start != null )
                return start;
        }
        return null;
    }

    /**
     * A phase never reached starts where the player's game ends ({@link LarvaPhaseIntervalResolver}): it is reached when it starts before
     * that end.
     *
     * @return the start loop of {@code phase}, or {@code null} when the player never reached it
     */
    static Integer startIfReached( final Map< LarvaGamePhase, LarvaPhaseInterval > intervals, final LarvaGamePhase phase ) {
        if ( intervals == null )
            return null;
        final LarvaPhaseInterval interval = intervals.get( phase );
        final LarvaPhaseInterval end = intervals.get( LarvaGamePhase.END );
        if ( interval == null || end == null || interval.getStartLoop() >= end.getEndLoop() )
            return null;
        return Integer.valueOf( interval.getStartLoop() );
    }

    /** @return the players' phase intervals: the Zerg players first, each group in the order of the page */
    static List< Map< LarvaGamePhase, LarvaPhaseInterval > > playersByPriority( final LarvaTimelineModel model ) {
        final List< Map< LarvaGamePhase, LarvaPhaseInterval > > players = new ArrayList<>();
        if ( model == null )
            return players;
        final Set< String > zerg = new LinkedHashSet<>();
        for ( final LarvaTimelineRow row : model.getRowList() )
            if ( model.getPlayerPhaseTable( row.getGroupLabel() ) != null )
                zerg.add( row.getGroupLabel() );
        zerg.addAll( model.getPlayerPhaseTableMap().keySet() );
        for ( final String name : zerg )
            players.add( model.getPlayerPhaseTable( name ).getPhaseIntervalMap() );

        final Map< String, TerranProtossPlayerAnalysis > terranProtoss = model.getLarvaAnalysisReport() == null
                ? null : model.getLarvaAnalysisReport().getTerranProtossByPlayerName();
        if ( terranProtoss == null )
            return players;
        final Set< String > others = new LinkedHashSet<>( model.getPlayerProductionLaneMap().keySet() );
        others.addAll( terranProtoss.keySet() );
        for ( final String name : others )
            if ( !zerg.contains( name ) && terranProtoss.get( name ) != null )
                players.add( terranProtoss.get( name ).getPhases() );
        return players;
    }
}
