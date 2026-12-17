package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import io.github.minetonight.larvasecondslostextmod.energy.TownhallAbility;
import io.github.minetonight.larvasecondslostextmod.production.ProductionGroup;
import io.github.minetonight.larvasecondslostextmod.production.StructureSpan;
import io.github.minetonight.larvasecondslostextmod.supply.SupplyUnits;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.junit.Test;

/** Hover texts and labels of the T/P lanes (E23-S16, S17): impersonal, plurals right, times on the game clock (448 loops = 20 s). */
public class LarvaProductionTooltipTextTest {

    @Test
    public void productionTexts() {
        assertEquals( "0:20 – 0:40 (20s)", LarvaProductionTooltipText.range( 448, 896 ) );
        assertEquals( "<html><b>Marine</b><br/>In production 0:20 – 0:40 (20s)<br/>10s of it under chrono boost</html>",
                LarvaProductionTooltipText.unit( "Marine", 448, 896, 224, false ) );
        assertEquals( "<html><b>No Barracks producing</b> 0:20 – 0:40 (20s)</html>", LarvaProductionTooltipText.groupIdle( ProductionGroup.BARRACKS, 448, 896 ) );
        assertEquals( "<html><b>No Gateway or Warp Gate producing</b> 0:20 – 0:40 (20s)</html>",
                LarvaProductionTooltipText.groupIdle( ProductionGroup.GATEWAYS, 448, 896 ) );
        assertEquals( "<html><b>Idle</b> 0:20 – 0:40 (20s)<br/>No worker in production</html>", LarvaProductionTooltipText.idle( 448, 896, true ) );
        assertEquals( "<html><b>Building a reactor</b> 0:20 – 0:40 (20s)<br/>Counts as busy</html>",
                LarvaProductionTooltipText.busyOther( StructureSpan.Kind.BUILDING_ADDON, "Barracks", "Reactor", 448, 896 ) );
        assertEquals( "<html><b>Zealot</b> warped in at 0:20<br/>Warp gate cooling down 0:20 – 0:40 (20s)<br/>Warp gate assigned by the module</html>",
                LarvaProductionTooltipText.warpIn( "Zealot", 448, 896, 0, false ) );
    }

    @Test
    public void aChronoStripeIsOneCastAndSaysWhenTheNextCastRestartedIt() {
        assertEquals( "<html><b>Chrono boost</b> on Gateway 2<br/>Cast at 0:20, boosted 0:20 – 0:40 (20s)<br/>Production and research run 50% faster"
                + " under it</html>", LarvaProductionTooltipText.chrono( "Gateway 2", 448, 896, false ) );
        assertEquals( "<html><b>Chrono boost</b> on Forge 1<br/>Cast at 0:20, boosted 0:20 – 0:30 (10s)<br/>The next chrono boost on it restarted"
                + " the boost at 0:30<br/>Production and research run 50% faster under it</html>",
                LarvaProductionTooltipText.chrono( "Forge 1", 448, 672, true ) );
    }

    @Test
    public void upgradeNamesAreWords() {
        assertEquals( "Ground Weapons Level 1", LarvaProductionTooltipText.upgradeName( "ProtossGroundWeaponsLevel1" ) );
        assertEquals( "Combat Shield", LarvaProductionTooltipText.upgradeName( "ShieldWall" ) );
        assertEquals( "Concussive Shells", LarvaProductionTooltipText.upgradeName( "PunisherGrenades" ) );
        assertEquals( "Vehicle and Ship Plating Level 2", LarvaProductionTooltipText.upgradeName( "TerranVehicleAndShipArmorsLevel2" ) );
        assertEquals( "Metabolic Boost", LarvaProductionTooltipText.upgradeName( "zerglingmovementspeed" ) );
        assertEquals( "Missile Attacks Level 3", LarvaProductionTooltipText.upgradeName( "ZergMissileWeaponsLevel3" ) );
        assertEquals( "Research", LarvaProductionTooltipText.upgradeName( null ) );
        assertEquals( "Warp Gate", LarvaProductionTooltipText.upgradeName( "WarpGateResearch" ) );
        assertEquals( "Charge", LarvaProductionTooltipText.upgradeName( "Charge" ) );
    }

    @Test
    public void readoutsNameTheLastSampleAtOrBeforeTheHoveredTime() {
        final int one = SupplyUnits.ONE;
        final List< LarvaPlayerResourceSnapshot > samples = Arrays.asList(
                new LarvaPlayerResourceSnapshot( "P", 160, "0:07", Integer.valueOf( 1 ), Integer.valueOf( 0 ), Integer.valueOf( 13 * one ),
                        Integer.valueOf( 15 * one ), Integer.valueOf( 12 ) ),
                new LarvaPlayerResourceSnapshot( "P", 8064, "6:00", Integer.valueOf( 320 ), Integer.valueOf( 150 ), Integer.valueOf( 54 * one + one / 2 ),
                        Integer.valueOf( 230 * one ), Integer.valueOf( 1 ) ) );
        final LarvaProductionLaneModel.Readout supply = LarvaProductionReadouts.supplyAndBank( samples );
        // a worker in production 0:05 – 0:17: the game counts its supply, not the worker
        final List< long[] > workerWindows = Arrays.asList( new long[] { LarvaGameClock.loopToMs( 112 ), LarvaGameClock.loopToMs( 384 ) } );
        final LarvaProductionLaneModel.Readout workers = LarvaProductionReadouts.workersAndArmy( samples, workerWindows );
        // before the first sample: nothing
        assertNull( supply.at( 0L ) );
        assertEquals( "<b>At 0:07</b>: Supply 13/15 · 1 mineral · 0 gas", supply.at( LarvaGameClock.loopToMs( 160 ) ) );
        assertEquals( "<b>At 0:07</b>: 12 workers + 1 in production · army supply 0", workers.at( LarvaGameClock.loopToMs( 8063 ) ) );
        // the cap counts up to 200; army supply is food used minus the workers
        assertEquals( "<b>At 6:00</b>: Supply 54.5/200 · 320 minerals · 150 gas", supply.at( LarvaGameClock.loopToMs( 9000 ) ) );
        assertEquals( "<b>At 6:00</b>: 1 worker · army supply 53.5", workers.at( LarvaGameClock.loopToMs( 8064 ) ) );
        assertNull( LarvaProductionReadouts.supplyAndBank( Collections.< LarvaPlayerResourceSnapshot >emptyList() ) );
    }

    @Test
    public void aReadoutJoinsTheTooltipAsItsLastLine() {
        assertEquals( "<html><b>Idle</b> 0:20<br/><b>At 0:07</b>: x</html>",
                LarvaTimelinePreviewComp.withReadout( "<html><b>Idle</b> 0:20</html>", "<b>At 0:07</b>: x" ) );
        assertEquals( "<html><b>At 0:07</b>: x</html>", LarvaTimelinePreviewComp.withReadout( null, "<b>At 0:07</b>: x" ) );
        assertEquals( "plain", LarvaTimelinePreviewComp.withReadout( "plain", null ) );
    }

    @Test
    public void msToLoopInvertsLoopToMs() {
        for ( final int loop : new int[] { 0, 1, 2, 160, 448, 8064, 123457 } ) {
            assertEquals( loop, LarvaGameClock.msToLoop( LarvaGameClock.loopToMs( loop ) ) );
            assertEquals( loop, LarvaGameClock.msToLoop( LarvaGameClock.loopToMs( loop + 1 ) - 1 ) );
        }
        assertEquals( 0, LarvaGameClock.msToLoop( -5L ) );
    }

    @Test
    public void energyLabelAndZones() {
        final Map< TownhallAbility, Integer > casts = new EnumMap<>( TownhallAbility.class );
        casts.put( TownhallAbility.MULE, Integer.valueOf( 9 ) );
        casts.put( TownhallAbility.SCAN, Integer.valueOf( 2 ) );
        casts.put( TownhallAbility.SUPPLY_DROP, Integer.valueOf( 0 ) );
        assertEquals( "9 MULEs, 2 scans · missed 75 energy (1.5 casts)", LarvaEnergyTooltipText.label( casts, 75 ) );
        casts.put( TownhallAbility.MULE, Integer.valueOf( 1 ) );
        casts.put( TownhallAbility.SCAN, Integer.valueOf( 0 ) );
        casts.put( TownhallAbility.SUPPLY_DROP, Integer.valueOf( 1 ) );
        assertEquals( "1 MULE, 1 supply drop", LarvaEnergyTooltipText.label( casts, 0.2 ) );
        casts.put( TownhallAbility.MULE, Integer.valueOf( 0 ) );
        casts.put( TownhallAbility.SUPPLY_DROP, Integer.valueOf( 0 ) );
        assertEquals( "no casts · missed 50 energy (1.0 cast)", LarvaEnergyTooltipText.label( casts, 50 ) );
        assertEquals( "<html><b>Energy at 200</b> 0:20 – 0:40 (20s)<br/>16 energy missed (0.3 casts)</html>",
                LarvaEnergyTooltipText.capped( 448, 896, 448 * 0.03515625 ) );
        assertEquals( "<html><b>Casts unknown after 0:20</b><br/>The replay's game events stop here</html>", LarvaEnergyTooltipText.unknown( 448 ) );
    }
}
