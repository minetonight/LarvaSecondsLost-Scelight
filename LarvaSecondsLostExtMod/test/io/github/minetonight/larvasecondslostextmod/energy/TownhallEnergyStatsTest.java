package io.github.minetonight.larvasecondslostextmod.energy;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import io.github.minetonight.larvasecondslostextmod.LarvaRace;

import java.util.Arrays;

import org.junit.Test;

/** Zones, energy missed and the energy wait (E23-S06). */
public class TownhallEnergyStatsTest {

    private static final double E = 1e-9d;

    private static EnergyTownhall orbitalWithMules( final int start, final int end, final int... muleLoops ) {
        final EnergyTownhall orbital = new EnergyTownhall( 1, LarvaRace.TERRAN, start, end );
        final TownhallCastCollector c = new TownhallCastCollector();
        for ( final int loop : muleLoops )
            c.onMuleBorn( loop, Integer.valueOf( 1 ) );
        c.resolve( Arrays.asList( orbital ), 95841 );
        return orbital;
    }

    @Test
    public void redTimeIsEnergyMissed() {
        final EnergyTownhall orbital = orbitalWithMules( 0, 10_000 );
        final TownhallEnergyStats stats = TownhallEnergyStats.of( orbital, 0, 10_000, 10_000 );
        assertEquals( 4267, stats.getYellowLoops() );
        assertEquals( 10_000 - 4267, stats.getRedLoops() );
        assertEquals( ( 10_000 - 4267 ) * 0.03515625d, stats.getEnergyMissed(), E );
        assertEquals( 0, stats.getCastCount() );
        assertNull( stats.getMeanWaitLoops() );
        assertEquals( 10_000, stats.getPendingWaitLoops() );
    }

    @Test
    public void waitFromReachingFifty() {
        // A MULE at once leaves 0; 50 again after 1,423 loops; the next MULE 577 loops later.
        final EnergyTownhall orbital = orbitalWithMules( 0, 10_000, 0, 2000 );
        final TownhallEnergyStats stats = TownhallEnergyStats.of( orbital, 0, 10_000, 10_000 );
        assertEquals( 2, stats.getCastCount() );
        assertEquals( 2, stats.getCasts( TownhallAbility.MULE ) );
        assertEquals( 100.0d, stats.getEnergySpent(), E );
        assertEquals( 2, stats.getWaits().size() );
        assertEquals( 0, stats.getWaits().get( 0 ).getLoops() );
        assertEquals( 1423, stats.getWaits().get( 1 ).getReadyLoop() );
        assertEquals( 577, stats.getWaits().get( 1 ).getLoops() );
        assertEquals( 288.5d, stats.getMeanWaitLoops().doubleValue(), E );
    }

    @Test
    public void waitFromACastThatLeftFifty() {
        // At 6,000 the orbital is at 200; a MULE leaves 150, so the wait for the next one runs from that MULE.
        final EnergyTownhall orbital = orbitalWithMules( 0, 10_000, 6000, 6100 );
        final TownhallEnergyStats stats = TownhallEnergyStats.of( orbital, 0, 10_000, 10_000 );
        assertEquals( 6000, stats.getWaits().get( 0 ).getLoops() );
        assertEquals( 6000, stats.getWaits().get( 1 ).getReadyLoop() );
        assertEquals( 100, stats.getWaits().get( 1 ).getLoops() );
        assertEquals( 10_000 - 6100, stats.getPendingWaitLoops() );
    }

    @Test
    public void onlyMulesEndTheMuleOnlyWait() {
        // MULE at 0 (wait 0), a scan at 1,500 after reaching 50 at 1,423, a MULE at 3,000: any cast ends a wait (3 waits); only MULEs
        // end the MULE-only wait, so its second wait runs from 1,423 to 3,000 across the scan (E23-S26, P3).
        final EnergyTownhall orbital = new EnergyTownhall( 1, LarvaRace.TERRAN, 0, 10_000 );
        final TownhallCastCollector c = new TownhallCastCollector();
        c.onMuleBorn( 0, Integer.valueOf( 1 ) );
        c.onCommand( 1500, "ScannerSweep", 400, 0, null, Double.NaN, Double.NaN, new int[] { 1 } );
        c.onMuleBorn( 3000, Integer.valueOf( 1 ) );
        c.resolve( Arrays.asList( orbital ), 95841 );
        final TownhallEnergyStats stats = TownhallEnergyStats.of( orbital, 0, 10_000, 10_000 );
        assertEquals( 3, stats.getWaits().size() );
        assertEquals( 77, stats.getWaits().get( 1 ).getLoops() );
        assertEquals( 2, stats.waitsEndedBy( TownhallAbility.MULE ).size() );
        assertEquals( 0, stats.waitsEndedBy( TownhallAbility.MULE ).get( 0 ).getLoops() );
        assertEquals( 1423, stats.waitsEndedBy( TownhallAbility.MULE ).get( 1 ).getReadyLoop() );
        assertEquals( 1577, stats.waitsEndedBy( TownhallAbility.MULE ).get( 1 ).getLoops() );
        assertEquals( 1, stats.waitsEndedBy( TownhallAbility.SCAN ).size() );
        // A window from 2,000 keeps only the MULE at 3,000, still waiting since 1,423.
        assertEquals( 1577, TownhallEnergyStats.of( orbital, 2000, 10_000, 10_000 ).waitsEndedBy( TownhallAbility.MULE ).get( 0 ).getLoops() );
    }

    @Test
    public void decodingStoppingMidGameStopsTheZones() {
        final EnergyTownhall orbital = orbitalWithMules( 0, 10_000 );
        final TownhallEnergyStats stats = TownhallEnergyStats.of( orbital, 0, 10_000, 5000 );
        assertEquals( 5000, stats.getTo() );
        assertEquals( 5000 - 4267, stats.getRedLoops() );
        final PlayerEnergyAnalysis analysis = EnergyAnalyzer.analyze( 1, LarvaRace.TERRAN, Arrays.asList( orbitalWithMules( 0, 20_000 ) ),
                new TownhallCastCollector(), 95841, 5000, 20_000 );
        assertTrue( analysis.isDecodingStoppedEarly() );
        assertEquals( 5001, analysis.getCastsKnownUntilLoop() );
        final PlayerEnergyAnalysis complete = EnergyAnalyzer.analyze( 1, LarvaRace.TERRAN, Arrays.asList( orbitalWithMules( 0, 20_000 ) ),
                new TownhallCastCollector(), 95841, 19_990, 20_000 );
        assertTrue( !complete.isDecodingStoppedEarly() );
        assertEquals( 20_000, complete.getCastsKnownUntilLoop() );
    }

    @Test
    public void windowCutsToThePhase() {
        final EnergyTownhall orbital = orbitalWithMules( 1000, 20_000, 1000, 3000, 9000 );
        final TownhallEnergyStats early = TownhallEnergyStats.of( orbital, 0, 4000, 20_000 );
        assertEquals( 1000, early.getFrom() );
        assertEquals( 2, early.getCastCount() );
        final TownhallEnergyStats mid = TownhallEnergyStats.of( orbital, 4000, 12_000, 20_000 );
        assertEquals( 1, mid.getCastCount() );
        // The MULE at 3,000 leaves 2,000 × 0.03515625 − 50 = 20.3 energy: 50 again 845 loops later.
        assertEquals( 3845, mid.getWaits().get( 0 ).getReadyLoop() );
        assertEquals( 9000 - 3845, mid.getWaits().get( 0 ).getLoops() );
    }
}
