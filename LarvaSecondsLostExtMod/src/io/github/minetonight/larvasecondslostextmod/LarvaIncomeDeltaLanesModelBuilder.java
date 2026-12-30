package io.github.minetonight.larvasecondslostextmod;

import io.github.minetonight.larvasecondslostextmod.resources.IncomeDeltaLane;
import io.github.minetonight.larvasecondslostextmod.resources.IncomeDeltaLaneBuilder;
import io.github.minetonight.larvasecondslostextmod.resources.IncomeDeltaLevel;
import io.github.minetonight.larvasecondslostextmod.resources.ResourceBankLevel;
import io.github.minetonight.larvasecondslostextmod.resources.ResourceKind;
import io.github.minetonight.larvasecondslostextmod.resources.ResourceSample;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Builds the income delta lanes of both players of a 1v1 (Epic 28): minerals and gas, each player's collection rate against the
 * opponent's, with a tooltip per sample window that gives both players' income and workers. Pure and stateless.
 */
final class LarvaIncomeDeltaLanesModelBuilder {

    /** The two lanes, in paint order. */
    static final ResourceKind[] KINDS = { ResourceKind.MINERALS, ResourceKind.GAS };

    private LarvaIncomeDeltaLanesModelBuilder() {
    }

    /**
     * @param samplesByPlayerName every player's samples in loop order
     * @return the lanes of both players, by player name, when exactly two players have at least two samples each (D-6); empty otherwise
     */
    static Map< String, LarvaIncomeDeltaLanesModel > build( final Map< String, List< ResourceSample > > samplesByPlayerName ) {
        final Map< String, LarvaIncomeDeltaLanesModel > models = new LinkedHashMap<>();
        if ( samplesByPlayerName == null || samplesByPlayerName.size() != 2 )
            return models;
        final List< String > names = new ArrayList<>( samplesByPlayerName.keySet() );
        for ( final String name : names )
            if ( samplesByPlayerName.get( name ) == null || samplesByPlayerName.get( name ).size() < 2 )
                return models;
        for ( int i = 0; i < 2; i++ ) {
            final String player = names.get( i );
            final String opponent = names.get( 1 - i );
            models.put( player, build( player, samplesByPlayerName.get( player ), opponent, samplesByPlayerName.get( opponent ) ) );
        }
        return models;
    }

    /** @return the player's two lanes against the opponent */
    static LarvaIncomeDeltaLanesModel build( final String player, final List< ResourceSample > own, final String opponent,
            final List< ResourceSample > opponentSamples ) {
        final List< LarvaIncomeDeltaLanesModel.Lane > lanes = new ArrayList<>();
        for ( final ResourceKind kind : KINDS ) {
            final List< LarvaIncomeDeltaLanesModel.Segment > segments = new ArrayList<>();
            for ( final IncomeDeltaLane.Segment segment : IncomeDeltaLaneBuilder.build( kind, own, opponentSamples ).getSegments() ) {
                final List< LarvaIncomeDeltaLanesModel.Hover > hovers = new ArrayList<>();
                for ( final IncomeDeltaLane.Window window : segment.getWindows() )
                    hovers.add( new LarvaIncomeDeltaLanesModel.Hover( LarvaGameClock.loopToMs( window.getStartLoop() ),
                            LarvaGameClock.loopToMs( window.getEndLoop() ), tooltip( kind, window, player, opponent ) ) );
                segments.add( new LarvaIncomeDeltaLanesModel.Segment( LarvaGameClock.loopToMs( segment.getStartLoop() ),
                        LarvaGameClock.loopToMs( segment.getEndLoop() ), segment.getLevel(), hovers ) );
            }
            lanes.add( new LarvaIncomeDeltaLanesModel.Lane( kind, title( kind ), segments ) );
        }
        return new LarvaIncomeDeltaLanesModel( player, opponent, lanes );
    }

    /** @return {@code Minerals income difference}, {@code Gas income difference} (D-7) */
    static String title( final ResourceKind kind ) {
        return kind.getTitle() + " income difference";
    }

    /**
     * @return D-5: {@code <b>Minerals income</b> 4:00–4:07}, the player's and the opponent's income and workers (the player first, bold),
     *         then {@code difference +320 minerals per minute (+15%)}, the percent of the opponent's income
     */
    static String tooltip( final ResourceKind kind, final IncomeDeltaLane.Window window, final String player, final String opponent ) {
        return "<html><b>" + kind.getTitle() + " income</b> " + LarvaGameClock.format( window.getStartLoop() ) + "–"
                + LarvaGameClock.format( window.getEndLoop() ) + "<br/><b>" + LarvaTimelineModelBuilder.escapeTooltipText( player ) + "</b> "
                + income( kind, window.getOwnRate(), window.getOwnWorkers() ) + "<br/>" + LarvaTimelineModelBuilder.escapeTooltipText( opponent ) + " "
                + income( kind, window.getOpponentRate(), window.getOpponentWorkers() ) + "<br/>difference " + signed( window.getDelta() )
                + " " + kind.getUnit() + " per minute" + percent( window.getOwnRate(), window.getOpponentRate() ) + "</html>";
    }

    /** @return {@code  (+15%)}: the player's income against the opponent's; empty when the opponent collects nothing */
    static String percent( final int own, final int opponent ) {
        final Integer percent = IncomeDeltaLevel.percentOfOpponent( own, opponent );
        return percent == null ? "" : " (" + signed( percent.intValue() ) + "%)";
    }

    /** @return {@code 2,410 minerals per minute, 44 workers}; without the workers when unknown */
    static String income( final ResourceKind kind, final int rate, final Integer workers ) {
        final String text = ResourceBankLevel.number( rate ) + " " + kind.getUnit() + " per minute";
        if ( workers == null )
            return text;
        return text + ", " + workers + ( workers.intValue() == 1 ? " worker" : " workers" );
    }

    /** @return {@code +320}, {@code -1,200} (a hyphen-minus, as typed), {@code 0} */
    static String signed( final int delta ) {
        if ( delta > 0 )
            return "+" + ResourceBankLevel.number( delta );
        if ( delta < 0 )
            return "-" + ResourceBankLevel.number( -delta );
        return "0";
    }
}
