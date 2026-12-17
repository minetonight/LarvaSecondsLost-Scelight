package io.github.minetonight.larvasecondslostextmod.supply;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

/** One synthetic player through the whole supply analysis: opening, a forgotten block, a harass block, maxed. */
public class SupplyAnalyzerTest {

    private static final int S = SupplyUnits.ONE;

    private static final SupplyBlockCauseClassifier.Teams ONE_VS_ONE = new SupplyBlockCauseClassifier.Teams() {
        @Override
        public boolean areAllies( final int playerId, final int otherPlayerId ) {
            return playerId == otherPlayerId;
        }
    };

    private static final List< TownHall > HALLS = Arrays.asList( new TownHall( 1, 20, 20, 0, Integer.MAX_VALUE ),
            new TownHall( 2, 180, 180, 0, Integer.MAX_VALUE ) );

    private static void sample( final PlayerSupplyEvents events, final int loop, final double used, final double made ) {
        events.addSample( new SupplySample( loop, (int) Math.round( used * S ), (int) Math.round( made * S ) ) );
    }

    private static void overlord( final PlayerSupplyEvents events, final int eggTag, final int eggStart ) {
        events.addEggStart( UnitEvent.start( eggStart, eggTag ) );
        events.addBirth( UnitEvent.birth( eggStart + 400, eggTag, "Overlord" ) );
        events.addCapChange( CapChange.gain( eggStart + 400, CapChange.Provider.OVERLORD, 1000 + eggTag ) );
    }

    private static PlayerSupplyEvents game() {
        final PlayerSupplyEvents events = new PlayerSupplyEvents( 1 );
        sample( events, 1, 12, 14 );
        sample( events, 160, 13, 14 );
        events.addEggStart( UnitEvent.start( 200, 1 ) );
        sample( events, 320, 14, 14 );
        overlord( events, 2, 250 ); // born 650: ends the opening, egg before the opening began? no: it started at 250 > 200
        sample( events, 480, 14, 14 );
        sample( events, 640, 14, 14 );
        sample( events, 800, 16, 22 );
        // a forgotten block at 22: the drone egg at 900 fills it, the overlord started at 950 ends it at 1350
        events.addEggStart( UnitEvent.start( 900, 3 ) );
        sample( events, 960, 22, 22 );
        overlord( events, 4, 950 );
        sample( events, 1120, 22, 22 );
        sample( events, 1280, 22, 22 );
        sample( events, 1440, 23, 30 );
        // harass: an overlord killed near home at 2000 (30 -> 22 with 25 used), a preventive overlord (egg 1900) ends it at 2300
        events.addCapChange( CapChange.loss( 2000, CapChange.Provider.OVERLORD, 7, Integer.valueOf( 2 ), 25, 25 ) );
        overlord( events, 5, 1900 );
        sample( events, 1920, 25, 30 );
        sample( events, 2080, 25, 22 );
        sample( events, 2240, 25, 22 );
        sample( events, 2400, 25, 30 );
        return events;
    }

    @Test
    public void theRailOfOneGame() {
        final PlayerSupplyAnalysis analysis = SupplyAnalyzer.analyzeZergPlayer( game(), HALLS, OverlordEggCommands.none(), ONE_VS_ONE );
        assertEquals( 0, analysis.getLedgerMismatches() );
        final List< SupplyBlock > blocks = analysis.getBlocks();
        assertEquals( 3, blocks.size() );

        final SupplyBlock opening = blocks.get( 0 );
        assertEquals( SupplyBlockCause.OPENING, opening.getCause() );
        assertEquals( 200, opening.getZone().getStartLoop() );
        assertEquals( 650, opening.getZone().getEndLoop() );
        assertEquals( ProviderTiming.Verdict.REACTIVE, opening.getVerdict() );

        final SupplyBlock forgot = blocks.get( 1 );
        assertEquals( SupplyBlockCause.FORGOT, forgot.getCause() );
        assertEquals( 900, forgot.getZone().getStartLoop() );
        assertEquals( 1350, forgot.getZone().getEndLoop() );
        assertEquals( ProviderTiming.Verdict.REACTIVE, forgot.getVerdict() );
        assertFalse( forgot.getProviderLines().get( 0 ).isPreventive() );

        final SupplyBlock harass = blocks.get( 2 );
        assertEquals( SupplyBlockCause.PROVIDER_LOST_AT_HOME, harass.getCause() );
        assertEquals( 2000, harass.getZone().getStartLoop() );
        assertEquals( SupplyZone.Edge.LOSS, harass.getZone().getStartEdge() );
        assertEquals( 2300, harass.getZone().getEndLoop() );
        assertEquals( ProviderTiming.Verdict.PREVENTIVE, harass.getVerdict() );

        assertEquals( 2, analysis.getBlockCount() );
        assertEquals( 450 + 300, analysis.getBlockedLoops() );
        assertEquals( 450, analysis.getOpeningLoops() );
        assertEquals( 1, analysis.getPreventiveProviders() );
        assertEquals( 2, analysis.getBlockEndingProviders() );
    }

    @Test
    public void aKilledOverlordEggIsALossAndALine() {
        final PlayerSupplyEvents events = new PlayerSupplyEvents( 1 );
        sample( events, 1, 12, 14 );
        overlord( events, 2, 100 );
        sample( events, 960, 20, 22 );
        events.addEggStart( UnitEvent.start( 1000, 9 ) );
        events.addEggDeath( UnitEvent.death( 1200, 9, Integer.valueOf( 2 ), 22, 22 ) );
        events.addEggStart( UnitEvent.start( 1250, 10 ) );
        sample( events, 1280, 22, 22 );
        overlord( events, 11, 1300 );
        sample( events, 1440, 22, 22 );
        sample( events, 1600, 22, 22 );
        sample( events, 1760, 22, 30 );
        final OverlordEggCommands commands = OverlordEggCommands.of( Collections.singletonMap( Integer.valueOf( 1 ),
                Collections.singletonList( new OverlordEggCommands.LarvaCommand( 998, "Overlord", new int[] { 9 } ) ) ), 5000 );
        final PlayerSupplyAnalysis analysis = SupplyAnalyzer.analyzeZergPlayer( events, HALLS, commands, ONE_VS_ONE );
        final SupplyBlock block = analysis.getBlocks().get( 0 );
        assertEquals( SupplyBlockCause.PROVIDER_LOST_AT_HOME, block.getCause() );
        assertEquals( 1250, block.getZone().getStartLoop() );
        assertEquals( 2, block.getProviderLines().size() );
        assertTrue( block.getProviderLines().get( 1 ).isKilled() );
        assertTrue( block.getProviderLines().get( 1 ).isPreventive() );
        assertEquals( 1200, block.getProviderLines().get( 1 ).getEndLoop() );
        assertEquals( ProviderTiming.Verdict.REACTIVE, block.getVerdict() );
        assertEquals( 1, analysis.getBlockEndingProviders() );
    }
}
