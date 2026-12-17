package io.github.minetonight.larvasecondslostextmod.supply;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

public class SupplyBlockCauseClassifierTest {

    private static final int S = SupplyUnits.ONE;

    private static final SupplyBlockCauseClassifier.Teams ONE_VS_ONE = new SupplyBlockCauseClassifier.Teams() {
        @Override
        public boolean areAllies( final int playerId, final int otherPlayerId ) {
            return playerId == otherPlayerId;
        }
    };

    /** Player 1 at (20, 20), natural (40, 20); player 2 at (180, 180), natural (160, 180). */
    private static final List< TownHall > HALLS = Arrays.asList( new TownHall( 1, 20, 20, 0, Integer.MAX_VALUE ),
            new TownHall( 1, 40, 20, 2000, Integer.MAX_VALUE ), new TownHall( 2, 180, 180, 0, Integer.MAX_VALUE ),
            new TownHall( 2, 160, 180, 2000, Integer.MAX_VALUE ), new TownHall( 1, 110, 120, 9000, Integer.MAX_VALUE ) );

    private static final SupplyBlockCauseClassifier CLASSIFIER = new SupplyBlockCauseClassifier( 1, HALLS, ONE_VS_ONE );

    private static SupplyZone block( final int start, final int firstLoop, final double used, final double made, final int end ) {
        return new SupplyZone( SupplyZone.Kind.BLOCK, start, end, SupplyZone.Edge.UNIT_START, SupplyZone.Edge.CAP_RAISE, CapChange.Provider.OVERLORD,
                new SupplySample( firstLoop, (int) ( used * S ), (int) ( made * S ) ) );
    }

    private static SupplyLoss overlord( final int loop, final SupplyLoss.Side side ) {
        return new SupplyLoss( loop, SupplyLoss.Kind.PROVIDER, SupplyUnits.OVERLORD_SUPPLY, side );
    }

    private static SupplyLoss hatchery( final int loop ) {
        return new SupplyLoss( loop, SupplyLoss.Kind.TOWN_HALL, 6 * S, SupplyLoss.Side.OWN );
    }

    @Test
    public void nothingLostIsRed() {
        assertEquals( SupplyBlockCause.FORGOT, CLASSIFIER.classify( block( 5000, 5040, 60, 60, 5300 ), Collections.< SupplyLoss >emptyList() ).getCause() );
    }

    @Test
    public void eachKindOfLossHasItsColor() {
        assertEquals( SupplyBlockCause.PROVIDER_LOST_FAR,
                CLASSIFIER.classify( block( 5000, 5040, 60, 60, 5300 ), Collections.singletonList( overlord( 4800, SupplyLoss.Side.ENEMY ) ) ).getCause() );
        assertEquals( SupplyBlockCause.PROVIDER_LOST_AT_HOME,
                CLASSIFIER.classify( block( 5000, 5040, 60, 60, 5300 ), Collections.singletonList( overlord( 4800, SupplyLoss.Side.OWN ) ) ).getCause() );
        assertEquals( SupplyBlockCause.TOWN_HALL_LOST,
                CLASSIFIER.classify( block( 5000, 5040, 60, 60, 5300 ), Collections.singletonList( hatchery( 4990 ) ) ).getCause() );
        final SupplyLoss egg = new SupplyLoss( 4900, SupplyLoss.Kind.PROVIDER_BUILDING, SupplyUnits.OVERLORD_SUPPLY, SupplyLoss.Side.OWN );
        assertEquals( SupplyBlockCause.PROVIDER_LOST_AT_HOME,
                CLASSIFIER.classify( block( 5000, 5040, 60, 60, 5300 ), Collections.singletonList( egg ) ).getCause() );
    }

    @Test
    public void aLossThatDidNotMatterIsRedAndNamed() {
        // 70/60: 8 more supply would still be blocked (70 > 67)
        final SupplyBlockCauseClassifier.Classification red = CLASSIFIER.classify( block( 5000, 5040, 70, 60, 5300 ),
                Collections.singletonList( overlord( 4800, SupplyLoss.Side.OWN ) ) );
        assertEquals( SupplyBlockCause.FORGOT, red.getCause() );
        assertEquals( 1, red.getEarlierLosses().size() );
        assertTrue( red.getCauseLosses().isEmpty() );
    }

    @Test
    public void mostSupplyWinsAndTiesGoPurpleYellowOrange() {
        // two scouting overlords (16) beat a hatchery (6)
        assertEquals( SupplyBlockCause.PROVIDER_LOST_FAR, CLASSIFIER.classify( block( 5000, 5040, 60, 60, 5300 ),
                Arrays.asList( hatchery( 4900 ), overlord( 4910, SupplyLoss.Side.ENEMY ), overlord( 4920, SupplyLoss.Side.ENEMY ) ) ).getCause() );
        assertEquals( SupplyBlockCause.PROVIDER_LOST_AT_HOME, CLASSIFIER.classify( block( 5000, 5040, 60, 60, 5300 ),
                Arrays.asList( overlord( 4910, SupplyLoss.Side.ENEMY ), overlord( 4920, SupplyLoss.Side.OWN ) ) ).getCause() );
        final SupplyLoss eightSupplyHall = new SupplyLoss( 4900, SupplyLoss.Kind.TOWN_HALL, 8 * S, SupplyLoss.Side.ENEMY );
        assertEquals( SupplyBlockCause.TOWN_HALL_LOST, SupplyBlockCauseClassifier.colorOf( Arrays.asList( eightSupplyHall, overlord( 4910,
                SupplyLoss.Side.OWN ) ) ) );
    }

    @Test
    public void theWindowIsOneOverlordEgg() {
        final int start = 5000;
        final SupplyBlockCauseClassifier.Classification inside = CLASSIFIER.classify( block( start, 5040, 60, 60, 5300 ),
                Collections.singletonList( overlord( start - SupplyBlockCauseClassifier.WINDOW_LOOPS, SupplyLoss.Side.OWN ) ) );
        assertEquals( SupplyBlockCause.PROVIDER_LOST_AT_HOME, inside.getCause() );
        final SupplyBlockCauseClassifier.Classification outside = CLASSIFIER.classify( block( start, 5040, 60, 60, 5300 ),
                Collections.singletonList( overlord( start - SupplyBlockCauseClassifier.WINDOW_LOOPS - 1, SupplyLoss.Side.OWN ) ) );
        assertEquals( SupplyBlockCause.FORGOT, outside.getCause() );
        assertEquals( 1, outside.getEarlierLosses().size() );
        final SupplyBlockCauseClassifier.Classification tooEarly = CLASSIFIER.classify( block( start, 5040, 60, 60, 5300 ),
                Collections.singletonList( overlord( start - SupplyBlockCauseClassifier.LOOK_BACK_LOOPS - 1, SupplyLoss.Side.OWN ) ) );
        assertTrue( tooEarly.getEarlierLosses().isEmpty() );
    }

    @Test
    public void lossesDuringTheZoneAreKeptSeparately() {
        final SupplyBlockCauseClassifier.Classification red = CLASSIFIER.classify( block( 5000, 5040, 60, 60, 5300 ),
                Collections.singletonList( overlord( 5100, SupplyLoss.Side.OWN ) ) );
        assertEquals( SupplyBlockCause.FORGOT, red.getCause() );
        assertEquals( 1, red.getLossesDuring().size() );
    }

    @Test
    public void theSideIsTheNearestTownHallAtThatMoment() {
        assertEquals( SupplyLoss.Side.ENEMY, CLASSIFIER.sideOf( 150, 170, 3000 ) );
        assertEquals( SupplyLoss.Side.OWN, CLASSIFIER.sideOf( 60, 40, 3000 ) );
        // the own far base at (110, 120) exists from 9000 on: before it the point is nearer the enemy natural
        assertEquals( SupplyLoss.Side.ENEMY, CLASSIFIER.sideOf( 120, 130, 8000 ) );
        assertEquals( SupplyLoss.Side.OWN, CLASSIFIER.sideOf( 120, 130, 9500 ) );
    }

    @Test
    public void killsByNobodyOrByTheOwnTeamAreNotLosses() {
        assertTrue( CLASSIFIER.isEnemyKill( Integer.valueOf( 2 ) ) );
        assertFalse( CLASSIFIER.isEnemyKill( Integer.valueOf( 1 ) ) );
        assertFalse( CLASSIFIER.isEnemyKill( null ) );
    }
}
