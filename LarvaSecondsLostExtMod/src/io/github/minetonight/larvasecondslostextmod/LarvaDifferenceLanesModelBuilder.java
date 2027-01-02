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
 * Builds the supply, army value and army losses difference lanes of both players of a 1v1 (Epic 28, Epic 36), with a tooltip per sample
 * window that gives both players' values. Pure and stateless.
 */
final class LarvaDifferenceLanesModelBuilder {

    /** The lanes, in paint order. */
    static final DifferenceKind[] KINDS = { DifferenceKind.SUPPLY, DifferenceKind.ARMY_VALUE, DifferenceKind.ARMY_LOSSES };

    private static final String NOTHING_LOST = minerals( 0, 0 );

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

    /** @return the player's lanes against the opponent */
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
                        LarvaGameClock.loopToMs( segment.getEndLoop() ), segment.getStep(), hovers ) );
            }
            lanes.add( new LarvaDifferenceLanesModel.Lane( kind, title( kind ), segments ) );
        }
        return new LarvaDifferenceLanesModel( player, opponent, lanes );
    }

    /** @return {@code Supply difference}, {@code Army value difference}, {@code Army losses difference} */
    static String title( final DifferenceKind kind ) {
        return kind.getTitle() + " difference";
    }

    /**
     * @return D-13: {@code <b>Supply</b> 4:00–4:07}, both players' values (the player first, bold), then the difference:
     *         {@code difference +13 supply}, or for the army {@code A 2,350 army value (1,500 minerals, 850 gas)} and
     *         {@code difference +1,150 army value}; the losses lane adds what each player lost in the window ({@link #lostInWindow}, Epic 36)
     */
    static String tooltip( final DifferenceKind kind, final DifferenceLane.Window window, final String player, final String opponent ) {
        final String gap = kind == DifferenceKind.SUPPLY ? signedSupply( window.getGap() ) + " supply"
                : LarvaIncomeDeltaLanesModelBuilder.signed( window.getGap() ) + unit( kind );
        return "<html><b>" + kind.getTitle() + "</b> " + LarvaGameClock.format( window.getStartLoop() ) + "–"
                + LarvaGameClock.format( window.getEndLoop() ) + "<br/><b>" + LarvaTimelineModelBuilder.escapeTooltipText( player ) + "</b> "
                + value( kind, window.getOwn() ) + "<br/>" + LarvaTimelineModelBuilder.escapeTooltipText( opponent ) + " "
                + value( kind, window.getOpponent() ) + "<br/>difference " + gap
                + ( kind == DifferenceKind.ARMY_LOSSES ? lostInWindow( window, player, opponent ) : "" ) + "</html>";
    }

    /**
     * @return Epic 36 (OQ-3): what each player lost between the window's two samples, {@code lost in these 7.1 s:}, then
     *         {@code <b>A</b> 600 minerals, 100 gas} and {@code B 0 minerals, 0 gas}; one line when neither lost anything
     */
    private static String lostInWindow( final DifferenceLane.Window window, final String player, final String opponent ) {
        final String seconds = LarvaGameClock.formatSecondsTenths( Double.valueOf( window.getEndLoop() - window.getStartLoop() ) ) + " s";
        final String own = lost( window.getOwn(), window.getOwnEnd() );
        final String other = lost( window.getOpponent(), window.getOpponentEnd() );
        if ( NOTHING_LOST.equals( own ) && NOTHING_LOST.equals( other ) )
            return "<br/>nothing lost in these " + seconds;
        return "<br/>lost in these " + seconds + ":<br/><b>" + LarvaTimelineModelBuilder.escapeTooltipText( player ) + "</b> " + own + "<br/>"
                + LarvaTimelineModelBuilder.escapeTooltipText( opponent ) + " " + other;
    }

    /** @return {@code 600 minerals, 100 gas}; a refund (a cancelled warp-in) counts as nothing */
    private static String lost( final GameStateSample from, final GameStateSample to ) {
        return minerals( Math.max( 0, to.getArmyMineralsLost() - from.getArmyMineralsLost() ),
                Math.max( 0, to.getArmyGasLost() - from.getArmyGasLost() ) );
    }

    private static String minerals( final int minerals, final int gas ) {
        return ResourceBankLevel.number( minerals ) + " minerals, " + ResourceBankLevel.number( gas ) + " gas";
    }

    /** @return the army lanes' unit with its space: {@code  army value}, {@code  army lost} */
    private static String unit( final DifferenceKind kind ) {
        return kind == DifferenceKind.ARMY_LOSSES ? " army lost" : " army value";
    }

    /**
     * @return {@code 54/62 supply}, {@code 2,350 army value (1,500 minerals, 850 gas)} or
     *         {@code 11,600 army lost (8,775 minerals, 2,825 gas)}
     */
    static String value( final DifferenceKind kind, final GameStateSample sample ) {
        if ( kind == DifferenceKind.SUPPLY )
            return SupplyUnits.format( sample.getFoodUsed() ) + "/" + SupplyUnits.format( Math.min( sample.getFoodMade(), SupplyUnits.MAX_CAP ) )
                    + " supply";
        final boolean losses = kind == DifferenceKind.ARMY_LOSSES;
        return ResourceBankLevel.number( kind.value( sample ) ) + unit( kind ) + " ("
                + minerals( losses ? sample.getArmyMineralsLost() : sample.getArmyMinerals(), losses ? sample.getArmyGasLost() : sample.getArmyGas() )
                + ")";
    }

    /** @return {@code +13}, {@code -2.5} (a hyphen-minus, as typed), {@code 0} */
    static String signedSupply( final int fixedPoint ) {
        final String size = SupplyUnits.format( Math.abs( fixedPoint ) );
        if ( "0".equals( size ) )
            return "0";
        return ( fixedPoint > 0 ? "+" : "-" ) + size;
    }
}
