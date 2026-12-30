package io.github.minetonight.larvasecondslostextmod.production;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Properties;

import org.junit.Test;

/** Lookups by unit and base build (E23-S07), costs, default units and research structures (S26). */
public class TrainTimeTableTest {

    private static TrainTimeTable table() {
        final Properties p = new Properties();
        p.setProperty( "builds.first", "60321" );
        p.setProperty( "builds.lastMeasured", "97425" );
        p.setProperty( "chrono.loops", "448" );
        p.setProperty( "chrono.factor", "1.5" );
        p.setProperty( "train.VoidRay", "60321:959,81102:831,87702:963" );
        p.setProperty( "train.Ghost", "60321:639" );
        p.setProperty( "warpgate.Stalker", "60321:512" );
        p.setProperty( "research.WarpGateResearch", "60321:2560,71523:2240" );
        p.setProperty( "cost.Cyclone", "60321:150/100,91115:125/50,93272:150/100" );
        p.setProperty( "cost.Ghost", "60321:150/125" );
        p.setProperty( "default.GATEWAYS", "Zealot" );
        p.setProperty( "researchAt.WarpGateResearch", "CyberneticsCore" );
        return TrainTimeTable.parse( p );
    }

    @Test
    public void lookupInEachRangeAndAtTheEdges() {
        final TrainTimeTable t = table();
        assertEquals( Integer.valueOf( 959 ), t.trainLoops( "VoidRay", 60321 ) );
        assertEquals( Integer.valueOf( 959 ), t.trainLoops( "VoidRay", 81101 ) );
        assertEquals( Integer.valueOf( 831 ), t.trainLoops( "VoidRay", 81102 ) );
        assertEquals( Integer.valueOf( 831 ), t.trainLoops( "VoidRay", 87701 ) );
        assertEquals( Integer.valueOf( 963 ), t.trainLoops( "VoidRay", 87702 ) );
        assertEquals( Integer.valueOf( 512 ), t.warpGateCooldownLoops( "Stalker", 95841 ) );
        assertEquals( Integer.valueOf( 2240 ), t.researchLoops( "WarpGateResearch", 95841 ) );
        assertEquals( 448, t.getChronoLoops() );
        assertEquals( 1.5d, t.getChronoFactor(), 0.0d );
    }

    @Test
    public void unknownUnitAndUncoveredBuild() {
        final TrainTimeTable t = table();
        assertNull( t.trainLoops( "Interceptor", 95841 ) );
        assertNull( t.trainLoops( "VoidRay", 60320 ) );
        assertTrue( !t.covers( 59000 ) );
        assertTrue( !t.isMeasured( 59000 ) );
    }

    @Test
    public void laterBuildsKeepTheLastValueButAreNotMeasured() {
        final TrainTimeTable t = table();
        assertEquals( Integer.valueOf( 963 ), t.trainLoops( "VoidRay", 99999 ) );
        assertTrue( t.isMeasured( 97425 ) );
        assertTrue( !t.isMeasured( 97426 ) );
    }

    @Test
    public void aliasesTrainAsTheirUnit() {
        assertEquals( Integer.valueOf( 639 ), table().trainLoops( "GhostAlternate", 95841 ) );
    }

    @Test
    public void costsPerBuildRangeAndAlias() {
        final TrainTimeTable t = table();
        assertArrayEquals( new int[] { 150, 100 }, t.costOf( "Cyclone", 91114 ) );
        assertArrayEquals( new int[] { 125, 50 }, t.costOf( "Cyclone", 91115 ) );
        assertArrayEquals( new int[] { 150, 100 }, t.costOf( "Cyclone", 95841 ) );
        assertArrayEquals( new int[] { 150, 125 }, t.costOf( "GhostAlternate", 95841 ) );
        assertNull( t.costOf( "Interceptor", 95841 ) );
        assertNull( t.costOf( "Cyclone", 60320 ) );
    }

    @Test
    public void defaultUnitAndResearchStructure() {
        final TrainTimeTable t = table();
        assertEquals( "Zealot", t.defaultUnitOf( ProductionGroup.GATEWAYS ) );
        assertNull( t.defaultUnitOf( ProductionGroup.STARGATE ) );
        assertEquals( "CyberneticsCore", t.researchStructureOf( "WarpGateResearch" ) );
        assertNull( t.researchStructureOf( "SprayProtoss" ) );
    }

    @Test(expected = IllegalArgumentException.class)
    public void costWithoutGasIsRejected() {
        final Properties p = new Properties();
        p.setProperty( "builds.first", "1" );
        p.setProperty( "builds.lastMeasured", "1" );
        p.setProperty( "chrono.loops", "448" );
        p.setProperty( "chrono.factor", "1.5" );
        p.setProperty( "cost.Marine", "60321:50" );
        TrainTimeTable.parse( p );
    }

    @Test(expected = IllegalArgumentException.class)
    public void descendingRangesAreRejected() {
        final Properties p = new Properties();
        p.setProperty( "builds.first", "1" );
        p.setProperty( "builds.lastMeasured", "1" );
        p.setProperty( "chrono.loops", "448" );
        p.setProperty( "chrono.factor", "1.5" );
        p.setProperty( "train.Marine", "81102:399,60321:399" );
        TrainTimeTable.parse( p );
    }

    @Test
    public void packagedTableReads() {
        final TrainTimeTable t = TrainTimeTable.packaged();
        assertEquals( Integer.valueOf( 271 ), t.trainLoops( "SCV", 95841 ) );
        assertEquals( Integer.valueOf( 271 ), t.trainLoops( "Probe", 60321 ) );
        assertEquals( Integer.valueOf( 399 ), t.trainLoops( "Marine", 97425 ) );
        assertEquals( Integer.valueOf( 963 ), t.trainLoops( "VoidRay", 95841 ) );
        assertEquals( Integer.valueOf( 399 ), t.trainLoops( "Observer", 95841 ) );
        assertEquals( Integer.valueOf( 448 ), t.warpGateCooldownLoops( "Zealot", 95841 ) );
        assertEquals( 448, t.getChronoLoops() );
        assertTrue( t.isMeasured( 95841 ) );
        assertEquals( Integer.valueOf( 2720 ), t.researchLoops( "ProtossGroundWeaponsLevel1", 89634 ) );
        assertEquals( Integer.valueOf( 2880 ), t.researchLoops( "ProtossAirWeaponsLevel1", 95841 ) );
        assertEquals( "Forge", t.researchStructureOf( "ProtossShieldsLevel1" ) );
        assertArrayEquals( new int[] { 250, 100 }, t.costOf( "Immortal", 95841 ) );
        for ( final ProductionGroup group : ProductionGroup.values() ) {
            final String unit = t.defaultUnitOf( group );
            assertTrue( group.name(), unit != null && t.costOf( unit, 95841 ) != null && t.trainLoops( unit, 95841 ) != null );
        }
    }

    /** Epic 30, S01: Zerg costs are what an egg or a morph costs when it starts (a zergling egg is the pair). */
    @Test
    public void packagedTableHasZergEggAndMorphCosts() {
        final TrainTimeTable t = TrainTimeTable.packaged();
        assertArrayEquals( new int[] { 50, 0 }, t.costOf( "Drone", 60321 ) );
        assertArrayEquals( new int[] { 50, 0 }, t.costOf( "Zergling", 95841 ) );
        assertArrayEquals( new int[] { 100, 0 }, t.costOf( "Overlord", 95841 ) );
        assertArrayEquals( new int[] { 75, 25 }, t.costOf( "Roach", 95841 ) );
        assertArrayEquals( new int[] { 25, 25 }, t.costOf( "Baneling", 95841 ) );
        assertArrayEquals( new int[] { 25, 75 }, t.costOf( "Ravager", 95841 ) );
        assertArrayEquals( new int[] { 50, 100 }, t.costOf( "LurkerMP", 95841 ) );
        assertArrayEquals( new int[] { 300, 200 }, t.costOf( "Ultralisk", 91114 ) );
        assertArrayEquals( new int[] { 275, 200 }, t.costOf( "Ultralisk", 91115 ) );
        assertEquals( "HydraliskDen", t.researchStructureOf( "Frenzy" ) );
    }
}
