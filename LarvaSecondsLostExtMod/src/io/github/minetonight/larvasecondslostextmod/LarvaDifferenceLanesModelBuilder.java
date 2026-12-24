package io.github.minetonight.larvasecondslostextmod;

import io.github.minetonight.larvasecondslostextmod.difference.DifferenceKind;
import io.github.minetonight.larvasecondslostextmod.difference.DifferenceLane;
import io.github.minetonight.larvasecondslostextmod.difference.DifferenceLaneBuilder;
import io.github.minetonight.larvasecondslostextmod.difference.GameStateSample;
import io.github.minetonight.larvasecondslostextmod.resources.ResourceBankLevel;
import io.github.minetonight.larvasecondslostextmod.supply.SupplyUnits;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Builds the supply and army value difference lanes of both players of a 1v1 (Epic 28), with a tooltip per sample window that gives both
 * players' values. Pure and stateless.
 */
final class LarvaDifferenceLanesModelBuilder {

    /** The two lanes, in paint order. */
    static final DifferenceKind[] KINDS = { DifferenceKind.SUPPLY, DifferenceKind.ARMY_VALUE };

    private LarvaDifferenceLanesModelBuilder() {
    }

    /**
     * @param snapshotsByPlayerName every player's {@code PlayerStats} snapshots in loop order
     * @return the lanes of both players, by player name, when exactly two players have at least two samples each (D-6); empty otherwise
     */
    static Map< String, LarvaDifferenceLanesModel > build( final Map< String, List< LarvaPlayerResourceSnapshot > > snapshotsByPlayerName ) {
        final Map< String, LarvaDifferenceLanesModel > models = new LinkedHashMap<>();
        if ( snapshotsByPlayerName == null || snapshotsByPlayerName.size() != 2 )
            return models;
        final List< String > names = new ArrayList<>( snapshotsByPlayerName.keySet() );
        final List< List< GameStateSample > > samples = new ArrayList<>();
        for ( final String name : names ) {
            final List< GameStateSample > playerSamples = GameStateSample.fromSnapshots( snapshotsByPlayerName.get( name ) );
            if ( playerSamples.size() < 2 )
                return models;
            samples.add( playerSamples );
        }
        for ( int i = 0; i < 2; i++ )
            models.put( names.get( i ), build( names.get( i ), samples.get( i ), names.get( 1 - i ), samples.get( 1 - i ) ) );
        return models;
    }

    /** @return the player's two lanes against the opponent */
    static LarvaDifferenceLanesModel build( final String player, final List< GameStateSample > own, final String opponent,
            final List< GameStateSample > opponentSamples ) {
        final List< LarvaDifferenceLanesModel.Lane > lanes = new ArrayList<>();
        for ( final DifferenceKind kind : KINDS ) {
            final List< LarvaDifferenceLanesModel.Segment > segments = new ArrayList<>();
            for ( final DifferenceLane.Segment segment : DifferenceLaneBuilder.build( kind, own, opponentSamples ).getSegments() ) {
                final List< LarvaDifferenceLanesModel.Hover > hovers = new ArrayList<>();
                for ( final DifferenceLane.Window window : segment.getWindows() )
                    hovers.add( new LarvaDifferenceLanesModel.Hover( LarvaGameClock.loopToMs( window.getStartLoop() ),
                            LarvaGameClock.loopToMs( window.getEndLoop() ), tooltip( kind, window, player, opponent ) ) );
                segments.add( new LarvaDifferenceLanesModel.Segment( LarvaGameClock.loopToMs( segment.getStartLoop() ),
                        LarvaGameClock.loopToMs( segment.getEndLoop() ), segment.getLevel(), hovers ) );
            }
            lanes.add( new LarvaDifferenceLanesModel.Lane( kind, title( kind ), segments ) );
        }
        return new LarvaDifferenceLanesModel( player, opponent, lanes );
    }

    /** @return {@code Supply difference}, {@code Army value difference} */
    static String title( final DifferenceKind kind ) {
        return kind.getTitle() + " difference";
    }

    /**
     * @return D-13: {@code <b>Supply</b> 4:00–4:07}, both players' values (the player first, bold), then the difference:
     *         {@code difference +13 supply}, or for the army {@code A 2,350 army value (1,500 minerals, 850 gas)} and
     *         {@code difference +1,150 army value}
     */
    static String tooltip( final DifferenceKind kind, final DifferenceLane.Window window, final String player, final String opponent ) {
        final String gap = kind == DifferenceKind.SUPPLY ? signedSupply( window.getGap() ) + " supply"
                : LarvaIncomeDeltaLanesModelBuilder.signed( window.getGap() ) + " army value";
        return "<html><b>" + kind.getTitle() + "</b> " + LarvaGameClock.format( window.getStartLoop() ) + "–"
                + LarvaGameClock.format( window.getEndLoop() ) + "<br/><b>" + LarvaTimelineModelBuilder.escapeTooltipText( player ) + "</b> "
                + value( kind, window.getOwn() ) + "<br/>" + LarvaTimelineModelBuilder.escapeTooltipText( opponent ) + " "
                + value( kind, window.getOpponent() ) + "<br/>difference " + gap + "</html>";
    }

    /** @return {@code 54/62 supply}, or {@code 2,350 army value (1,500 minerals, 850 gas)} */
    static String value( final DifferenceKind kind, final GameStateSample sample ) {
        if ( kind == DifferenceKind.SUPPLY )
            return SupplyUnits.format( sample.getFoodUsed() ) + "/" + SupplyUnits.format( Math.min( sample.getFoodMade(), SupplyUnits.MAX_CAP ) )
                    + " supply";
        return ResourceBankLevel.number( sample.getArmyValue() ) + " army value (" + ResourceBankLevel.number( sample.getArmyMinerals() ) + " minerals, "
                + ResourceBankLevel.number( sample.getArmyGas() ) + " gas)";
    }

    /** @return {@code +13}, {@code -2.5} (a hyphen-minus, as typed), {@code 0} */
    static String signedSupply( final int fixedPoint ) {
        final String size = SupplyUnits.format( Math.abs( fixedPoint ) );
        if ( "0".equals( size ) )
            return "0";
        return ( fixedPoint > 0 ? "+" : "-" ) + size;
    }
}
