package io.github.minetonight.larvasecondslostextmod.production;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import io.github.minetonight.larvasecondslostextmod.production.ProductionStructureType.AddonKind;

import org.junit.Test;

/** The tracker pass and the structure type table (E23-S05). */
public class StructureEventCollectorTest {

    private static final int END = 20_000;

    @Test
    public void onlyProductionStructuresAndAddonsAreKept() {
        final StructureEventCollector c = new StructureEventCollector();
        c.onUnitStart( 0, 1, 1, "CommandCenter", 30, 40, true );
        c.onUnitStart( 0, 2, 1, "SCV", 30, 40, true );
        c.onUnitStart( 500, 3, 1, "SupplyDepot", 30, 40, false );
        c.onUnitDone( 980, 3 );
        c.onUnitStart( 800, 4, 1, "EngineeringBay", 30, 40, false );
        c.onUnitDone( 1300, 4 );
        assertEquals( 1, c.structuresOf( 1, END ).getLives().size() );
    }

    @Test
    public void playersAreKeptApart() {
        final StructureEventCollector c = new StructureEventCollector();
        c.onUnitStart( 0, 1, 1, "CommandCenter", 30, 40, true );
        c.onUnitStart( 0, 2, 2, "Nexus", 130, 140, true );
        assertEquals( ProductionGroup.TOWNHALLS, c.structuresOf( 1, END ).getLives().get( 0 ).getGroup() );
        assertEquals( ProductionGroup.NEXUSES, c.structuresOf( 2, END ).getLives().get( 0 ).getGroup() );
        assertTrue( c.structuresOf( 3, END ).getLives().isEmpty() );
    }

    @Test
    public void eventsAfterDeathAndUnknownTagsAreIgnored() {
        final StructureEventCollector c = new StructureEventCollector();
        c.onUnitStart( 100, 1, 1, "Barracks", 30, 40, false );
        c.onUnitDone( 1100, 1 );
        c.onUnitDone( 1200, 1 );
        c.onUnitDied( 3000, 1 );
        c.onTypeChange( 3100, 1, "BarracksFlying" );
        c.onUnitDied( 3200, 1 );
        c.onTypeChange( 500, 99, "BarracksFlying" );
        c.onUnitDone( 500, 99 );
        final StructureLife rax = c.structuresOf( 1, END ).getLife( 1 );
        assertEquals( 1100, rax.getStart() );
        assertEquals( 3000, rax.getEnd() );
        assertTrue( rax.getSpans().isEmpty() );
    }

    @Test
    public void landCommandsOnlyMoveSelectedStructures() {
        final StructureEventCollector c = new StructureEventCollector();
        c.onUnitStart( 0, 1, 1, "CommandCenter", 30, 40, true );
        c.onTypeChange( 1000, 1, "CommandCenterFlying" );
        c.onLandCommand( 1100, new int[] { 77, 1 }, 60.5, 41.5 );
        c.onLandCommand( 1150, new int[] { 1 }, Double.NaN, Double.NaN );
        c.onTypeChange( 1500, 1, "CommandCenter" );
        assertArrayEquals( new int[] { 60, 41 }, c.structuresOf( 1, END ).getLife( 1 ).positionAt( 1500 ) );
    }

    @Test
    public void structureTypeTable() {
        assertEquals( ProductionGroup.TOWNHALLS, ProductionStructureType.groupOf( "OrbitalCommandFlying" ) );
        assertEquals( ProductionGroup.GATEWAYS, ProductionStructureType.groupOf( "WarpGate" ) );
        assertEquals( ProductionGroup.STARGATE, ProductionStructureType.groupOf( "Stargate" ) );
        assertNull( ProductionStructureType.groupOf( "Forge" ) );
        assertNull( ProductionStructureType.groupOf( "BarracksReactor" ) );
        assertTrue( ProductionStructureType.isFlying( "StarportFlying" ) );
        assertTrue( !ProductionStructureType.isFlying( "VikingFighter" ) );
        assertEquals( AddonKind.REACTOR, ProductionStructureType.addonKindOf( "Reactor" ) );
        assertEquals( AddonKind.TECH_LAB, ProductionStructureType.addonKindOf( "StarportTechLab" ) );
        assertNull( ProductionStructureType.addonKindOf( "CommandCenterReactor" ) );
        assertEquals( "Factory", ProductionStructureType.addonHostOf( "FactoryReactor" ) );
        assertNull( ProductionStructureType.addonHostOf( "TechLab" ) );
        assertEquals( StructureSpan.Kind.MORPHING, ProductionStructureType.busyKindOf( "CommandCenter", "PlanetaryFortress" ) );
        assertEquals( StructureSpan.Kind.TRANSFORMING, ProductionStructureType.busyKindOf( "WarpGate", "Gateway" ) );
        assertNull( ProductionStructureType.busyKindOf( "CommandCenter", "CommandCenterFlying" ) );
        assertEquals( 0, ProductionStructureType.busyLoopsOf( "Barracks", "BarracksFlying" ) );
    }
}
