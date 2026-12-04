package hu.aleks.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import hu.aleks.larvasecondslostextmod.supply.CapChange;
import hu.aleks.larvasecondslostextmod.supply.OverlordEgg;
import hu.aleks.larvasecondslostextmod.supply.SupplyBlock;
import hu.aleks.larvasecondslostextmod.supply.SupplyBlockCause;
import hu.aleks.larvasecondslostextmod.supply.SupplyBlockCauseClassifier;
import hu.aleks.larvasecondslostextmod.supply.SupplyLoss;
import hu.aleks.larvasecondslostextmod.supply.SupplySample;
import hu.aleks.larvasecondslostextmod.supply.SupplyUnits;
import hu.aleks.larvasecondslostextmod.supply.SupplyZone;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

/** Times are built 0.03 s into their second, so the game clock (which truncates) shows that second. */
public class LarvaSupplyTooltipTextTest {

    private static final int S = SupplyUnits.ONE;

    private static final int SIX = 6 * S;

    private static int loop( final int minutes, final int seconds ) {
        return LarvaGameClock.secondsToLoops( minutes * 60 + seconds + 0.03d );
    }

    private static SupplyZone zone( final SupplyZone.Kind kind, final int start, final int end, final SupplyZone.Edge endEdge,
            final CapChange.Provider provider, final double used, final double made ) {
        return new SupplyZone( kind, start, end, SupplyZone.Edge.EGG, endEdge, provider, new SupplySample( start + 40, (int) ( used * S ), (int) ( made * S ) ) );
    }

    /** Builds a block through the classifier with the given losses (player 1 at (20, 20), enemy at (180, 180)). */
    private static SupplyBlock block( final SupplyZone zone, final List< SupplyLoss > losses, final OverlordEgg... eggs ) {
        final SupplyBlockCauseClassifier classifier = new SupplyBlockCauseClassifier( 1, Collections.< hu.aleks.larvasecondslostextmod.supply.TownHall >emptyList(),
                new SupplyBlockCauseClassifier.Teams() {
                    @Override
                    public boolean areAllies( final int playerId, final int otherPlayerId ) {
                        return playerId == otherPlayerId;
                    }
                } );
        return new SupplyBlock( zone, classifier.classify( zone, losses ), new ArrayList<>( Arrays.asList( eggs ) ) );
    }

    @Test
    public void harassBlockWithReactiveOverlords() {
        final int start = loop( 6, 12 );
        final List< SupplyLoss > losses = Arrays.asList(
                new SupplyLoss( loop( 6, 5 ), SupplyLoss.Kind.OVERLORD, SupplyUnits.OVERLORD_SUPPLY, SupplyLoss.Side.OWN ),
                new SupplyLoss( loop( 6, 8 ), SupplyLoss.Kind.OVERLORD, SupplyUnits.OVERLORD_SUPPLY, SupplyLoss.Side.OWN ) );
        final SupplyBlock block = block( zone( SupplyZone.Kind.BLOCK, start, loop( 6, 31 ), SupplyZone.Edge.CAP_RAISE, CapChange.Provider.OVERLORD, 76, 66 ),
                losses, new OverlordEgg( start + loop( 0, 3 ), loop( 6, 29 ), false, false ),
                new OverlordEgg( start + loop( 0, 5 ), loop( 6, 31 ), false, false ) );
        final String html = LarvaSupplyTooltipText.tooltip( block, SIX, null );
        assertTrue( html, html.startsWith( "<html><b>Supply block: overlords lost at home</b><br/>Block: 6:12 - 6:31 (19 s)<br/>Supply: 76/66 at 6:13" ) );
        assertTrue( html, html.contains( "Cause: 2 overlords killed near the player's bases at 6:05 and 6:08 (-16 supply)" ) );
        assertTrue( html, html.contains( "Ended by: 2 overlords hatched at 6:29 and 6:31" ) );
        assertTrue( html, html.contains( "Overlords: look reactive (2 eggs started 3 s to 5 s after the block began)" ) );
        assertFalse( html.contains( "Resource snapshot" ) );
    }

    @Test
    public void titlesOfEveryKind() {
        assertEquals( "Supply block: overlords forgotten", LarvaSupplyTooltipText.title( SupplyBlockCause.FORGOT ) );
        assertEquals( "Supply block: scouting overlord lost", LarvaSupplyTooltipText.title( SupplyBlockCause.SCOUT_OVERLORD_LOST ) );
        assertEquals( "Supply block: hatchery lost", LarvaSupplyTooltipText.title( SupplyBlockCause.HATCHERY_LOST ) );
        assertEquals( "Opening block", LarvaSupplyTooltipText.title( SupplyBlockCause.OPENING ) );
        assertEquals( "Maxed out", LarvaSupplyTooltipText.title( SupplyBlockCause.MAXED ) );
    }

    @Test
    public void aRedBlockNamesEarlierLosses() {
        final int start = loop( 6, 2 );
        final SupplyBlock block = block( zone( SupplyZone.Kind.BLOCK, start, loop( 6, 20 ), SupplyZone.Edge.CAP_RAISE, CapChange.Provider.OVERLORD, 60, 60 ),
                Collections.singletonList( new SupplyLoss( loop( 5, 40 ), SupplyLoss.Kind.OVERLORD, SupplyUnits.OVERLORD_SUPPLY, SupplyLoss.Side.ENEMY ) ) );
        assertEquals( SupplyBlockCause.FORGOT, block.getCause() );
        assertEquals( "Cause: no overlord, egg or hatchery lost in the 18 s before (overlord lost at 5:40, 22 s before)",
                LarvaSupplyTooltipText.causeLine( block ) );
    }

    @Test
    public void howBlocksEnd() {
        final int start = loop( 2, 0 );
        assertEquals( "the hatchery finishing at 2:13 (+6)", LarvaSupplyTooltipText.endedBy( block( zone( SupplyZone.Kind.BLOCK, start, loop( 2, 13 ),
                SupplyZone.Edge.CAP_RAISE, CapChange.Provider.TOWN_HALL, 22, 22 ), Collections.< SupplyLoss >emptyList() ), SIX ) );
        assertEquals( "the hatchery finishing at 2:13 (+4)", LarvaSupplyTooltipText.endedBy( block( zone( SupplyZone.Kind.BLOCK, start, loop( 2, 13 ),
                SupplyZone.Edge.CAP_RAISE, CapChange.Provider.TOWN_HALL, 22, 22 ), Collections.< SupplyLoss >emptyList() ), 4 * S ) );
        assertEquals( "supply freed at 2:13 (units lost or drones became buildings)", LarvaSupplyTooltipText.endedBy( block( zone( SupplyZone.Kind.BLOCK,
                start, loop( 2, 13 ), SupplyZone.Edge.SUPPLY_FREED, null, 22, 22 ), Collections.< SupplyLoss >emptyList() ), SIX ) );
        assertEquals( "the end of the game", LarvaSupplyTooltipText.endedBy( block( zone( SupplyZone.Kind.BLOCK, start, loop( 2, 13 ),
                SupplyZone.Edge.GAME_END, null, 22, 22 ), Collections.< SupplyLoss >emptyList() ), SIX ) );
    }

    @Test
    public void overlordVerdicts() {
        final int start = loop( 6, 0 );
        final SupplyZone zone = zone( SupplyZone.Kind.BLOCK, start, loop( 6, 14 ), SupplyZone.Edge.CAP_RAISE, CapChange.Provider.OVERLORD, 60, 60 );
        final List< SupplyLoss > none = Collections.emptyList();
        assertEquals( "Overlords: look preventive (the egg started 4 s before the block and hatched 14 s into it)", LarvaSupplyTooltipText.overlordLine(
                block( zone, none, new OverlordEgg( start - loop( 0, 4 ), loop( 6, 14 ), false, true ) ) ) );
        assertEquals( "Overlords: look reactive (the egg started 6 s after the block began)", LarvaSupplyTooltipText.overlordLine(
                block( zone, none, new OverlordEgg( start + loop( 0, 6 ), loop( 6, 24 ), false, false ) ) ) );
        assertEquals( "Overlords: mixed (1 started before the block, 1 after it)", LarvaSupplyTooltipText.overlordLine( block( zone, none,
                new OverlordEgg( start - 10, start + 390, false, true ), new OverlordEgg( start + 10, start + 410, false, false ) ) ) );
        assertNull( LarvaSupplyTooltipText.overlordLine( block( zone, none ) ) );
        assertNull( LarvaSupplyTooltipText.overlordLine( block( zone, none, new OverlordEgg( start - 100, start - 10, true, true ) ) ) );
    }

    @Test
    public void openingAndMaxedTooltips() {
        final String opening = LarvaSupplyTooltipText.tooltip( block( zone( SupplyZone.Kind.OPENING, loop( 0, 17 ), loop( 0, 39 ), SupplyZone.Edge.CAP_RAISE,
                CapChange.Provider.OVERLORD, 14, 14 ), Collections.< SupplyLoss >emptyList() ), SIX, null );
        assertTrue( opening, opening.contains( "<b>Opening block</b>" ) );
        assertTrue( opening, opening.contains( LarvaSupplyTooltipText.OPENING_NOTE ) );
        final String maxed = LarvaSupplyTooltipText.tooltip( block( zone( SupplyZone.Kind.MAXED, loop( 14, 2 ), loop( 15, 10 ), SupplyZone.Edge.SUPPLY_FREED,
                null, 200, 204 ), Collections.< SupplyLoss >emptyList() ), SIX, null );
        assertTrue( maxed, maxed.contains( "Maxed: 14:02 - 15:10 (1:08)" ) );
        assertTrue( maxed, maxed.contains( "Supply: 200/200" ) );
        assertFalse( maxed, maxed.contains( "Cause" ) );
    }

    @Test
    public void durationsAndTimes() {
        assertEquals( "19 s", LarvaSupplyTooltipText.duration( loop( 0, 19 ) ) );
        assertEquals( "18 s", LarvaSupplyTooltipText.duration( LarvaGameClock.OVERLORD_EGG_LOOPS ) );
        assertEquals( "1:08", LarvaSupplyTooltipText.duration( loop( 1, 8 ) ) );
        assertEquals( "6:05, 6:08 and 6:12", LarvaSupplyTooltipText.times( Arrays.asList( loop( 6, 5 ), loop( 6, 8 ), loop( 6, 12 ) ) ) );
        assertEquals( "65.5", SupplyUnits.format( (int) ( 65.5 * S ) ) );
    }
}
