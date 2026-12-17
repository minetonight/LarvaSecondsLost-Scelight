package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import io.github.minetonight.larvasecondslostextmod.supply.CapChange;
import io.github.minetonight.larvasecondslostextmod.supply.ProviderLine;
import io.github.minetonight.larvasecondslostextmod.supply.SupplyBlock;
import io.github.minetonight.larvasecondslostextmod.supply.SupplyBlockCause;
import io.github.minetonight.larvasecondslostextmod.supply.SupplyBlockCauseClassifier;
import io.github.minetonight.larvasecondslostextmod.supply.SupplyLoss;
import io.github.minetonight.larvasecondslostextmod.supply.SupplySample;
import io.github.minetonight.larvasecondslostextmod.supply.SupplyUnits;
import io.github.minetonight.larvasecondslostextmod.supply.SupplyZone;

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
        return new SupplyZone( kind, start, end, SupplyZone.Edge.UNIT_START, endEdge, provider, new SupplySample( start + 40, (int) ( used * S ), (int) ( made * S ) ) );
    }

    /** Builds a block through the classifier with the given losses (player 1 at (20, 20), enemy at (180, 180)). */
    private static SupplyBlock block( final SupplyZone zone, final List< SupplyLoss > losses, final ProviderLine... eggs ) {
        final SupplyBlockCauseClassifier classifier = new SupplyBlockCauseClassifier( 1, Collections.< io.github.minetonight.larvasecondslostextmod.supply.TownHall >emptyList(),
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
                new SupplyLoss( loop( 6, 5 ), SupplyLoss.Kind.PROVIDER, SupplyUnits.OVERLORD_SUPPLY, SupplyLoss.Side.OWN ),
                new SupplyLoss( loop( 6, 8 ), SupplyLoss.Kind.PROVIDER, SupplyUnits.OVERLORD_SUPPLY, SupplyLoss.Side.OWN ) );
        final SupplyBlock block = block( zone( SupplyZone.Kind.BLOCK, start, loop( 6, 31 ), SupplyZone.Edge.CAP_RAISE, CapChange.Provider.OVERLORD, 76, 66 ),
                losses, new ProviderLine( start + loop( 0, 3 ), loop( 6, 29 ), false, false ),
                new ProviderLine( start + loop( 0, 5 ), loop( 6, 31 ), false, false ) );
        final String html = LarvaSupplyTooltipText.tooltip( block, SIX, null );
        assertTrue( html, html.startsWith( "<html><b>Supply block: overlords lost at home</b><br/>Block: 6:12 - 6:31 (19s)<br/>Supply: 76/66 at 6:13" ) );
        assertTrue( html, html.contains( "Cause: 2 overlords killed near the player's bases at 6:05 and 6:08 (-16 supply)" ) );
        assertTrue( html, html.contains( "Ended by: 2 overlords hatched at 6:29 and 6:31" ) );
        assertTrue( html, html.contains( "Overlords: look reactive (2 eggs started 3s to 5s after the block began)" ) );
        assertFalse( html.contains( "Resource snapshot" ) );
    }

    /** 2026-12-17: the workers, the drones in eggs and the army supply under the supply line, as the T/P townhall rails show them. */
    @Test
    public void blockShowsWorkersDronesInEggsAndArmySupply() {
        final int start = loop( 6, 12 );
        final SupplyBlock block = block( zone( SupplyZone.Kind.BLOCK, start, loop( 6, 31 ), SupplyZone.Edge.CAP_RAISE, CapChange.Provider.OVERLORD, 76, 66 ),
                Collections.< SupplyLoss >emptyList(), new ProviderLine( start + loop( 0, 3 ), loop( 6, 29 ), false, false ) );
        final int at = block.getZone().getFirstSample().getLoop();
        final LarvaPlayerResourceSnapshot snapshot = new LarvaPlayerResourceSnapshot( "Z", at, "", Integer.valueOf( 400 ), Integer.valueOf( 100 ),
                Integer.valueOf( 66 * SupplyUnits.ONE ), Integer.valueOf( 66 * SupplyUnits.ONE ), Integer.valueOf( 38 ) );
        final List< int[] > droneEggs = Arrays.asList( new int[] { at - 100, at + 100 }, new int[] { at - 300, at - 10 } );
        final String html = LarvaSupplyTooltipText.tooltip( block, SIX, snapshot, LarvaSupplyVocabulary.ZERG, SupplyBlockCauseClassifier.WINDOW_LOOPS,
                droneEggs, LarvaProductionReadouts.IN_EGGS );
        // 66 used - 38 drones - 1 drone in an egg = 27 army supply
        assertTrue( html, html.contains( "Supply: 76/66 at 6:13<br/>38 workers + 1 in eggs · army supply 27<br/>" ) );
    }

    @Test
    public void titlesOfEveryKind() {
        assertEquals( "Supply block: overlords forgotten", LarvaSupplyTooltipText.title( SupplyBlockCause.FORGOT ) );
        assertEquals( "Supply block: scouting overlord lost", LarvaSupplyTooltipText.title( SupplyBlockCause.PROVIDER_LOST_FAR ) );
        assertEquals( "Supply block: hatchery lost", LarvaSupplyTooltipText.title( SupplyBlockCause.TOWN_HALL_LOST ) );
        assertEquals( "Opening block", LarvaSupplyTooltipText.title( SupplyBlockCause.OPENING ) );
        assertEquals( "Maxed out", LarvaSupplyTooltipText.title( SupplyBlockCause.MAXED ) );
    }

    @Test
    public void aRedBlockNamesEarlierLosses() {
        final int start = loop( 6, 2 );
        final SupplyBlock block = block( zone( SupplyZone.Kind.BLOCK, start, loop( 6, 20 ), SupplyZone.Edge.CAP_RAISE, CapChange.Provider.OVERLORD, 60, 60 ),
                Collections.singletonList( new SupplyLoss( loop( 5, 40 ), SupplyLoss.Kind.PROVIDER, SupplyUnits.OVERLORD_SUPPLY, SupplyLoss.Side.ENEMY ) ) );
        assertEquals( SupplyBlockCause.FORGOT, block.getCause() );
        assertEquals( "Cause: no overlord, egg or hatchery lost in the 18s before (overlord lost at 5:40, 22s before)",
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
        assertEquals( "Overlords: look preventive (the egg started 4s before the block and hatched 14s into it)", LarvaSupplyTooltipText.providerLine(
                block( zone, none, new ProviderLine( start - loop( 0, 4 ), loop( 6, 14 ), false, true ) ) ) );
        assertEquals( "Overlords: look reactive (the egg started 6s after the block began)", LarvaSupplyTooltipText.providerLine(
                block( zone, none, new ProviderLine( start + loop( 0, 6 ), loop( 6, 24 ), false, false ) ) ) );
        assertEquals( "Overlords: mixed (1 started before the block, 1 after it)", LarvaSupplyTooltipText.providerLine( block( zone, none,
                new ProviderLine( start - 10, start + 390, false, true ), new ProviderLine( start + 10, start + 410, false, false ) ) ) );
        assertNull( LarvaSupplyTooltipText.providerLine( block( zone, none ) ) );
        assertNull( LarvaSupplyTooltipText.providerLine( block( zone, none, new ProviderLine( start - 100, start - 10, true, true ) ) ) );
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
    public void terranWordsAndTheDepotWindow() {
        final int start = loop( 6, 12 );
        final List< SupplyLoss > none = Collections.emptyList();
        final SupplyBlock forgot = block( zone( SupplyZone.Kind.BLOCK, start, loop( 6, 31 ), SupplyZone.Edge.CAP_RAISE, CapChange.Provider.SUPPLY_STRUCTURE,
                76, 76 ), none, new ProviderLine( start + loop( 0, 4 ), loop( 6, 31 ), false, false ) );
        final String tooltip = LarvaSupplyTooltipText.tooltip( forgot, 15 * S, null, LarvaSupplyVocabulary.TERRAN, SupplyUnits.DEPOT_BUILD_LOOPS );
        assertTrue( tooltip, tooltip.contains( "<b>Supply block: supply depots forgotten</b>" ) );
        assertTrue( tooltip, tooltip.contains( "Cause: no supply depot or command center lost in the 21s before" ) );
        assertTrue( tooltip, tooltip.contains( "Ended by: 1 supply depot finished at 6:31" ) );
        assertTrue( tooltip, tooltip.contains( "Depots: look reactive (the supply depot was placed 4s after the block began)" ) );
        assertFalse( tooltip, tooltip.contains( "overlord" ) );
    }

    @Test
    public void supplyDropsAndCommandCenters() {
        final int start = loop( 6, 12 );
        final List< SupplyLoss > none = Collections.emptyList();
        final SupplyBlock dropped = block( zone( SupplyZone.Kind.BLOCK, start, loop( 6, 20 ), SupplyZone.Edge.CAP_RAISE, CapChange.Provider.SUPPLY_DROP,
                76, 76 ), none, new ProviderLine( start + loop( 0, 3 ), loop( 6, 20 ), false, false, true ) );
        assertEquals( "1 supply drop landed at 6:20", LarvaSupplyTooltipText.endedBy( dropped, 15 * S, LarvaSupplyVocabulary.TERRAN ) );
        assertEquals( "Depots: look reactive (the supply drop was cast 3s after the block began); the drop is a macro error: the energy of a MULE",
                LarvaSupplyTooltipText.providerLine( dropped, LarvaSupplyVocabulary.TERRAN ) );
        final SupplyBlock droppedAhead = block( zone( SupplyZone.Kind.BLOCK, start, loop( 6, 13 ), SupplyZone.Edge.CAP_RAISE,
                CapChange.Provider.SUPPLY_DROP, 76, 76 ), none, new ProviderLine( start - loop( 0, 2 ), loop( 6, 13 ), false, true, true ) );
        assertEquals( "Depots: look preventive (the supply drop was cast 2s before the block and landed 1s into it); "
                + "the drop is a macro error: the energy of a MULE", LarvaSupplyTooltipText.providerLine( droppedAhead, LarvaSupplyVocabulary.TERRAN ) );
        final SupplyBlock both = block( zone( SupplyZone.Kind.BLOCK, start, loop( 6, 31 ), SupplyZone.Edge.CAP_RAISE,
                CapChange.Provider.SUPPLY_STRUCTURE, 76, 76 ), none, new ProviderLine( start - loop( 0, 9 ), loop( 6, 31 ), false, true ),
                new ProviderLine( start - loop( 0, 2 ), loop( 6, 20 ), false, true, true ) );
        assertEquals( "1 supply depot finished at 6:31 and 1 supply drop landed at 6:20",
                LarvaSupplyTooltipText.endedBy( both, 15 * S, LarvaSupplyVocabulary.TERRAN ) );
        assertEquals( "Depots: look preventive (1 supply depot and 1 supply drop started 2s to 9s before the block); "
                + "the drop is a macro error: the energy of a MULE", LarvaSupplyTooltipText.providerLine( both, LarvaSupplyVocabulary.TERRAN ) );
        final SupplyBlock twoDrops = block( zone( SupplyZone.Kind.BLOCK, start, loop( 6, 20 ), SupplyZone.Edge.CAP_RAISE,
                CapChange.Provider.SUPPLY_DROP, 76, 76 ), none, new ProviderLine( start + loop( 0, 1 ), loop( 6, 20 ), false, false, true ),
                new ProviderLine( start + loop( 0, 4 ), loop( 6, 20 ), false, false, true ) );
        assertEquals( "Depots: look reactive (2 supply drops were cast 1s to 4s after the block began); "
                + "the drops are macro errors: the energy of 2 MULEs",
                LarvaSupplyTooltipText.providerLine( twoDrops, LarvaSupplyVocabulary.TERRAN ) );
        final SupplyBlock commandCenter = block( zone( SupplyZone.Kind.BLOCK, start, loop( 6, 31 ), SupplyZone.Edge.CAP_RAISE,
                CapChange.Provider.TOWN_HALL, 76, 76 ), none );
        assertEquals( "the command center finishing at 6:31 (+15)",
                LarvaSupplyTooltipText.endedBy( commandCenter, 15 * S, LarvaSupplyVocabulary.TERRAN ) );
        assertEquals( "the nexus finishing at 6:31 (+15)", LarvaSupplyTooltipText.endedBy( commandCenter, 15 * S, LarvaSupplyVocabulary.PROTOSS ) );
    }

    @Test
    public void aFarPylonLostReadsAsProtoss() {
        final int start = loop( 6, 12 );
        final List< SupplyLoss > far = Arrays.asList( new SupplyLoss( loop( 6, 5 ), SupplyLoss.Kind.PROVIDER, SupplyUnits.OVERLORD_SUPPLY,
                SupplyLoss.Side.ENEMY ) );
        final SupplyBlock block = block( zone( SupplyZone.Kind.BLOCK, start, loop( 6, 31 ), SupplyZone.Edge.CAP_RAISE, CapChange.Provider.SUPPLY_STRUCTURE,
                70, 68 ), far, new ProviderLine( start + loop( 0, 2 ), loop( 6, 30 ), false, false ) );
        assertEquals( SupplyBlockCause.PROVIDER_LOST_FAR, block.getCause() );
        final String tooltip = LarvaSupplyTooltipText.tooltip( block, 15 * S, null, LarvaSupplyVocabulary.PROTOSS, SupplyUnits.PYLON_BUILD_LOOPS );
        assertTrue( tooltip, tooltip.contains( "<b>Supply block: pylon lost far from home</b>" ) );
        assertTrue( tooltip, tooltip.contains( "Cause: 1 pylon killed near the enemy bases at 6:05 (-8 supply)" ) );
        assertTrue( tooltip, tooltip.contains( "Ended by: 1 pylon finished at 6:30" ) );
        assertTrue( tooltip, tooltip.contains( "Pylons: look reactive (the pylon was placed 2s after the block began)" ) );
        assertEquals( "2 pylons under construction killed near the player's bases at 6:05 and 6:08", LarvaSupplyTooltipText.describe( Arrays.asList(
                new SupplyLoss( loop( 6, 5 ), SupplyLoss.Kind.PROVIDER_BUILDING, SupplyUnits.OVERLORD_SUPPLY, SupplyLoss.Side.OWN ),
                new SupplyLoss( loop( 6, 8 ), SupplyLoss.Kind.PROVIDER_BUILDING, SupplyUnits.OVERLORD_SUPPLY, SupplyLoss.Side.OWN ) ),
                LarvaSupplyVocabulary.PROTOSS ) );
        assertEquals( "Supply block: nexus lost", LarvaSupplyVocabulary.PROTOSS.title( SupplyBlockCause.TOWN_HALL_LOST ) );
        assertEquals( "Supply block: supply depots lost at home", LarvaSupplyVocabulary.TERRAN.title( SupplyBlockCause.PROVIDER_LOST_AT_HOME ) );
    }

    @Test
    public void theTerranOpeningHasItsOwnNote() {
        final String opening = LarvaSupplyTooltipText.tooltip( block( zone( SupplyZone.Kind.OPENING, loop( 0, 17 ), loop( 0, 31 ), SupplyZone.Edge.CAP_RAISE,
                CapChange.Provider.SUPPLY_STRUCTURE, 15, 15 ), Collections.< SupplyLoss >emptyList() ), 15 * S, null, LarvaSupplyVocabulary.TERRAN,
                SupplyUnits.DEPOT_BUILD_LOOPS );
        assertTrue( opening, opening.contains( LarvaSupplyVocabulary.TERRAN.openingNote ) );
        assertFalse( opening, opening.contains( LarvaSupplyTooltipText.OPENING_NOTE ) );
    }

    @Test
    public void durationsAndTimes() {
        assertEquals( "19s", LarvaSupplyTooltipText.duration( loop( 0, 19 ) ) );
        assertEquals( "18s", LarvaSupplyTooltipText.duration( LarvaGameClock.OVERLORD_EGG_LOOPS ) );
        assertEquals( "1:08", LarvaSupplyTooltipText.duration( loop( 1, 8 ) ) );
        assertEquals( "6:05, 6:08 and 6:12", LarvaSupplyTooltipText.times( Arrays.asList( loop( 6, 5 ), loop( 6, 8 ), loop( 6, 12 ) ) ) );
        assertEquals( "65.5", SupplyUnits.format( (int) ( 65.5 * S ) ) );
    }
}
