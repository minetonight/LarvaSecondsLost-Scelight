package io.github.minetonight.larvasecondslostextmod.supply;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

/** Terran and Protoss players through the supply analysis (epic 23, 3.6, S11): depots, pylons, command centers and supply drops. */
public class SupplyAnalyzerTerranProtossTest {

    private static final int S = SupplyUnits.ONE;

    private static final SupplyBlockCauseClassifier.Teams ONE_VS_ONE = new SupplyBlockCauseClassifier.Teams() {
        @Override
        public boolean areAllies( final int playerId, final int otherPlayerId ) {
            return playerId == otherPlayerId;
        }
    };

    private static final List< TownHall > HALLS = Arrays.asList( new TownHall( 1, 20, 20, 0, Integer.MAX_VALUE ),
            new TownHall( 2, 180, 180, 0, Integer.MAX_VALUE ) );

    private static final List< int[] > NO_DROPS = Collections.emptyList();

    private static void sample( final PlayerSupplyEvents events, final int loop, final double used, final double made ) {
        events.addSample( new SupplySample( loop, (int) Math.round( used * S ), (int) Math.round( made * S ) ) );
    }

    private static void provider( final PlayerSupplyEvents events, final int tag, final int placed, final int done ) {
        events.addProviderStart( UnitEvent.start( placed, tag ) );
        events.addCapChange( CapChange.gain( done, CapChange.Provider.SUPPLY_STRUCTURE, tag ) );
    }

    private static PlayerSupplyAnalysis terran( final PlayerSupplyEvents events, final int[] costing, final List< int[] > drops ) {
        return SupplyAnalyzer.analyzeTerranProtossPlayer( events, HALLS, costing, drops, SupplyUnits.DEPOT_BUILD_LOOPS, ONE_VS_ONE );
    }

    private static PlayerSupplyAnalysis protoss( final PlayerSupplyEvents events, final int[] costing ) {
        return SupplyAnalyzer.analyzeTerranProtossPlayer( events, HALLS, costing, NO_DROPS, SupplyUnits.PYLON_BUILD_LOOPS, ONE_VS_ONE );
    }

    @Test
    public void aDepotFinishedDuringABlockEndsIt() {
        final PlayerSupplyEvents events = new PlayerSupplyEvents( 1 );
        sample( events, 1, 12, 15 );
        provider( events, 1, 300, 780 );
        sample( events, 160, 13, 15 );
        sample( events, 320, 14, 15 );
        sample( events, 480, 15, 15 );
        sample( events, 640, 15, 15 );
        sample( events, 800, 15, 23 );
        sample( events, 960, 20, 23 );
        sample( events, 1120, 23, 23 );
        provider( events, 2, 1200, 1680 );
        sample( events, 1280, 23, 23 );
        sample( events, 1440, 23, 23 );
        sample( events, 1600, 23, 23 );
        sample( events, 1760, 24, 31 );
        // an SCV at 400 fills the opening; units at 1000 and 1050 fill the cap, the depot placed at 1200 ends the block at 1680
        final PlayerSupplyAnalysis analysis = terran( events, new int[] { 1050, 400, 1000 }, NO_DROPS );
        assertEquals( 0, analysis.getLedgerMismatches() );
        assertEquals( 15 * S, analysis.getTownHallSupply() );
        assertEquals( SupplyUnits.DEPOT_BUILD_LOOPS, analysis.getCauseWindowLoops() );
        assertEquals( 2, analysis.getBlocks().size() );

        final SupplyBlock opening = analysis.getBlocks().get( 0 );
        assertEquals( SupplyBlockCause.OPENING, opening.getCause() );
        assertEquals( 400, opening.getZone().getStartLoop() );
        assertEquals( SupplyZone.Edge.UNIT_START, opening.getZone().getStartEdge() );
        assertEquals( 780, opening.getZone().getEndLoop() );
        assertEquals( ProviderTiming.Verdict.PREVENTIVE, opening.getVerdict() );

        final SupplyBlock forgot = analysis.getBlocks().get( 1 );
        assertEquals( SupplyBlockCause.FORGOT, forgot.getCause() );
        assertEquals( 1050, forgot.getZone().getStartLoop() );
        assertEquals( SupplyZone.Edge.UNIT_START, forgot.getZone().getStartEdge() );
        assertEquals( 1680, forgot.getZone().getEndLoop() );
        assertEquals( CapChange.Provider.SUPPLY_STRUCTURE, forgot.getZone().getEndProvider() );
        assertEquals( 1, forgot.getProviderLines().size() );
        assertEquals( 1200, forgot.getProviderLines().get( 0 ).getStartLoop() );
        assertFalse( forgot.getProviderLines().get( 0 ).isPreventive() );
        assertFalse( forgot.getProviderLines().get( 0 ).isSupplyDrop() );
        assertEquals( 0, analysis.getPreventiveProviders() );
        assertEquals( 1, analysis.getBlockEndingProviders() );
    }

    @Test
    public void aPylonKilledWhileBuildingIsAnAttempt() {
        final PlayerSupplyEvents events = new PlayerSupplyEvents( 1 );
        sample( events, 1, 12, 15 );
        provider( events, 1, 100, 500 );
        sample( events, 160, 13, 15 );
        sample( events, 640, 16, 23 );
        sample( events, 960, 20, 23 );
        events.addProviderStart( UnitEvent.start( 800, 2 ) );
        events.addProviderDeath( UnitEvent.death( 1000, 2, Integer.valueOf( 2 ), 25, 25 ) );
        sample( events, 1120, 23, 23 );
        provider( events, 3, 1150, 1550 );
        sample( events, 1280, 23, 23 );
        sample( events, 1440, 23, 23 );
        sample( events, 1600, 23, 31 );
        final PlayerSupplyAnalysis analysis = protoss( events, new int[] { 1100 } );
        assertEquals( 0, analysis.getLedgerMismatches() );
        assertEquals( 1, analysis.getBlockCount() );
        final SupplyBlock block = analysis.getBlocks().get( 0 );
        assertEquals( SupplyBlockCause.PROVIDER_LOST_AT_HOME, block.getCause() );
        assertEquals( SupplyLoss.Kind.PROVIDER_BUILDING, block.getCauseLosses().get( 0 ).getKind() );
        assertEquals( 1100, block.getZone().getStartLoop() );
        assertEquals( 1550, block.getZone().getEndLoop() );
        assertEquals( 2, block.getProviderLines().size() );
        final ProviderLine killed = block.getProviderLines().get( 1 );
        assertTrue( killed.isKilled() );
        assertTrue( killed.isPreventive() );
        assertEquals( 800, killed.getStartLoop() );
        assertEquals( 1000, killed.getEndLoop() );
        assertEquals( ProviderTiming.Verdict.REACTIVE, block.getVerdict() );
        assertEquals( 1, analysis.getBlockEndingProviders() );
    }

    @Test
    public void aCancelledPylonIsNoLoss() {
        final PlayerSupplyEvents events = new PlayerSupplyEvents( 1 );
        sample( events, 1, 12, 15 );
        provider( events, 1, 100, 500 );
        sample( events, 640, 16, 23 );
        sample( events, 960, 20, 23 );
        events.addProviderStart( UnitEvent.start( 800, 2 ) );
        events.addProviderDeath( UnitEvent.death( 1000, 2, null, 25, 25 ) );
        sample( events, 1120, 23, 23 );
        provider( events, 3, 1150, 1550 );
        sample( events, 1600, 23, 31 );
        final SupplyBlock block = protoss( events, new int[] { 1100 } ).getBlocks().get( 0 );
        assertEquals( SupplyBlockCause.FORGOT, block.getCause() );
        assertEquals( 1, block.getProviderLines().size() );
    }

    @Test
    public void aCommandCenterFinishingGivesFifteen() {
        final PlayerSupplyEvents events = new PlayerSupplyEvents( 1 );
        sample( events, 1, 12, 15 );
        provider( events, 1, 100, 580 );
        sample( events, 640, 15, 23 );
        sample( events, 960, 20, 23 );
        sample( events, 1120, 23, 23 );
        events.addCapChange( CapChange.gain( 1500, CapChange.Provider.TOWN_HALL, 50 ) );
        sample( events, 1280, 23, 23 );
        sample( events, 1440, 23, 23 );
        sample( events, 1600, 24, 38 );
        final PlayerSupplyAnalysis analysis = terran( events, new int[] { 1000 }, NO_DROPS );
        assertEquals( 0, analysis.getLedgerMismatches() );
        final SupplyBlock block = analysis.getBlocks().get( 0 );
        assertEquals( SupplyBlockCause.FORGOT, block.getCause() );
        assertEquals( 1500, block.getZone().getEndLoop() );
        assertEquals( CapChange.Provider.TOWN_HALL, block.getZone().getEndProvider() );
        assertTrue( block.getProviderLines().isEmpty() );
    }

    @Test
    public void aSupplyDropLandsAfterItsDelayAndIsLostWithItsDepot() {
        final PlayerSupplyEvents events = new PlayerSupplyEvents( 1 );
        sample( events, 1, 12, 15 );
        provider( events, 7, 100, 580 );
        sample( events, 640, 15, 23 );
        sample( events, 960, 20, 23 );
        sample( events, 1120, 23, 23 );
        sample( events, 1280, 24, 31 );
        sample( events, 1920, 24, 31 );
        events.addCapChange( CapChange.loss( 2000, CapChange.Provider.SUPPLY_STRUCTURE, 7, Integer.valueOf( 2 ), 25, 25 ) );
        sample( events, 2080, 24, 15 );
        sample( events, 2240, 24, 15 );
        // the drop on depot 7 at 1200 lands at 1260; the one on tag 99 hits no depot and is left out
        final List< int[] > drops = Arrays.asList( new int[] { 1200, 7 }, new int[] { 1500, 99 } );
        final PlayerSupplyAnalysis analysis = terran( events, new int[] { 1000 }, drops );
        assertEquals( 0, analysis.getLedgerMismatches() );
        assertEquals( 2, analysis.getBlockCount() );

        final SupplyBlock dropped = analysis.getBlocks().get( 0 );
        assertEquals( 1000, dropped.getZone().getStartLoop() );
        assertEquals( 1200 + SupplyUnits.SUPPLY_DROP_DELAY_LOOPS, dropped.getZone().getEndLoop() );
        assertEquals( CapChange.Provider.SUPPLY_DROP, dropped.getZone().getEndProvider() );
        assertEquals( 1, dropped.getProviderLines().size() );
        assertTrue( dropped.getProviderLines().get( 0 ).isSupplyDrop() );
        assertFalse( dropped.getProviderLines().get( 0 ).isPreventive() );

        final SupplyBlock lost = analysis.getBlocks().get( 1 );
        assertEquals( SupplyBlockCause.PROVIDER_LOST_AT_HOME, lost.getCause() );
        assertEquals( 2000, lost.getZone().getStartLoop() );
        assertEquals( SupplyZone.Edge.LOSS, lost.getZone().getStartEdge() );
        assertEquals( SupplyLoss.Kind.PROVIDER, lost.getCauseLosses().get( 0 ).getKind() );
        assertEquals( 16 * S, lost.getCauseLosses().get( 0 ).getSupply() );
    }

    @Test
    public void aSupplyDropIsJudgedByItsCast() {
        // cast 10 loops before the unit start that blocks: outside the block, so preventive; it lands at 1150 (F-22)
        final SupplyBlock ahead = dropBlock( 1090 );
        assertEquals( 1100, ahead.getZone().getStartLoop() );
        assertEquals( 1090 + SupplyUnits.SUPPLY_DROP_DELAY_LOOPS, ahead.getZone().getEndLoop() );
        assertTrue( ahead.getProviderLines().get( 0 ).isSupplyDrop() );
        assertTrue( ahead.getProviderLines().get( 0 ).isPreventive() );
        assertEquals( ProviderTiming.Verdict.PREVENTIVE, ahead.getVerdict() );
        // cast 10 loops into the block: reactive
        final SupplyBlock inside = dropBlock( 1110 );
        assertEquals( 1110 + SupplyUnits.SUPPLY_DROP_DELAY_LOOPS, inside.getZone().getEndLoop() );
        assertFalse( inside.getProviderLines().get( 0 ).isPreventive() );
        assertEquals( ProviderTiming.Verdict.REACTIVE, inside.getVerdict() );
    }

    /** A block from 1100 ended by a supply drop cast at {@code castLoop} on depot 7; the share counts the drop like a depot. */
    private static SupplyBlock dropBlock( final int castLoop ) {
        final PlayerSupplyEvents events = new PlayerSupplyEvents( 1 );
        sample( events, 1, 12, 15 );
        provider( events, 7, 100, 580 );
        sample( events, 640, 15, 23 );
        sample( events, 960, 20, 23 );
        sample( events, 1120, 23, 23 );
        sample( events, 1280, 24, 31 );
        final PlayerSupplyAnalysis analysis = terran( events, new int[] { 1100 }, Arrays.asList( new int[] { castLoop, 7 } ) );
        assertEquals( 0, analysis.getLedgerMismatches() );
        final SupplyBlock block = analysis.getBlocks().get( 0 );
        assertEquals( block.getProviderLines().get( 0 ).isPreventive() ? 1 : 0, analysis.getPreventiveProviders() );
        assertEquals( 1, analysis.getBlockEndingProviders() );
        return block;
    }

    @Test
    public void aFarPylonLostIsOrange() {
        final PlayerSupplyEvents events = new PlayerSupplyEvents( 1 );
        sample( events, 1, 12, 15 );
        provider( events, 1, 100, 500 );
        provider( events, 2, 600, 1000 );
        sample( events, 640, 16, 23 );
        sample( events, 1120, 20, 31 );
        events.addCapChange( CapChange.loss( 1200, CapChange.Provider.SUPPLY_STRUCTURE, 2, Integer.valueOf( 2 ), 170, 170 ) );
        sample( events, 1280, 23, 23 );
        provider( events, 3, 1300, 1700 );
        sample( events, 1440, 23, 23 );
        sample( events, 1600, 23, 23 );
        sample( events, 1760, 23, 31 );
        final PlayerSupplyAnalysis analysis = protoss( events, new int[] { 1250 } );
        assertEquals( 0, analysis.getLedgerMismatches() );
        final SupplyBlock block = analysis.getBlocks().get( 0 );
        assertEquals( SupplyBlockCause.PROVIDER_LOST_FAR, block.getCause() );
        assertEquals( SupplyLoss.Side.ENEMY, block.getCauseLosses().get( 0 ).getSide() );
        assertEquals( 1250, block.getZone().getStartLoop() );
        assertEquals( 1700, block.getZone().getEndLoop() );
    }

    @Test
    public void theTerranProtossLedgerTakesTheTownHallFromTheFirstSample() {
        final PlayerSupplyEvents events = new PlayerSupplyEvents( 1 );
        sample( events, 1, 12, 13 );
        events.addCapChange( CapChange.gain( 500, CapChange.Provider.TOWN_HALL, 50 ) );
        sample( events, 640, 14, 26 );
        final SupplyCapLedger ledger = SupplyCapLedger.buildTerranProtoss( events.getSamples(), events.getCapChanges() );
        assertEquals( 13 * S, ledger.getTownHallSupply() );
        assertEquals( 0, ledger.getMismatches() );
        assertEquals( 26 * S, ledger.capAfter( 500 ) );
    }
}
