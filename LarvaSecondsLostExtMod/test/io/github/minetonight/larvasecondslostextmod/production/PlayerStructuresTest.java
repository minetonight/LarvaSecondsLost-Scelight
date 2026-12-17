package io.github.minetonight.larvasecondslostextmod.production;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.List;

import org.junit.Test;

/** Lives and spans of production structures (E23-S05). */
public class PlayerStructuresTest {

    private static final int P = 1;

    private static final int END = 20_000;

    @Test
    public void startingCommandCenterLivesFromLoopZeroToTheEnd() {
        final StructureEventCollector c = new StructureEventCollector();
        c.onUnitStart( 0, 10, P, "CommandCenter", 30, 40, true );
        final PlayerStructures s = c.structuresOf( P, END );
        assertEquals( 1, s.getLives().size() );
        final StructureLife cc = s.getLives().get( 0 );
        assertEquals( ProductionGroup.TOWNHALLS, cc.getGroup() );
        assertEquals( 0, cc.getStart() );
        assertEquals( END, cc.getEnd() );
        assertEquals( StructureLife.EndReason.END, cc.getEndReason() );
        assertTrue( cc.getSpans().isEmpty() );
    }

    @Test
    public void orbitalMorphIsBusyForItsLastLoopsBeforeTheTypeChange() {
        final StructureEventCollector c = new StructureEventCollector();
        c.onUnitStart( 0, 10, P, "CommandCenter", 30, 40, true );
        c.onTypeChange( 3000, 10, "OrbitalCommand" );
        c.onUnitStart( 2000, 11, P, "CommandCenter", 60, 40, false );
        c.onUnitDone( 3600, 11 );
        c.onTypeChange( 4000, 11, "PlanetaryFortress" );
        final PlayerStructures s = c.structuresOf( P, END );
        final StructureLife main = s.getLife( 10 );
        assertEquals( Arrays.asList( span( StructureSpan.Kind.MORPHING, 2440, 3000 ) ).toString(), main.getSpans().toString() );
        assertEquals( "CommandCenter", main.typeAt( 2999 ) );
        assertEquals( "OrbitalCommand", main.typeAt( 3000 ) );
        // A fortress morph started at once is clamped to the life's start.
        assertEquals( "[MORPHING[3600,4000)]", s.getLife( 11 ).getSpans().toString() );
    }

    @Test
    public void liftAndLandingMakeAFlyingSpanAndMoveTheBuilding() {
        final StructureEventCollector c = new StructureEventCollector();
        c.onUnitStart( 1000, 20, P, "Barracks", 50, 60, false );
        c.onUnitDone( 2000, 20 );
        c.onTypeChange( 3000, 20, "BarracksFlying" );
        c.onLandCommand( 3100, new int[] { 20 }, 70.5, 64.5 );
        c.onTypeChange( 3400, 20, "Barracks" );
        final StructureLife rax = c.structuresOf( P, END ).getLife( 20 );
        assertEquals( "[FLYING[3000,3400)]", rax.getSpans().toString() );
        assertTrue( rax.isFlyingAt( 3000 ) );
        assertTrue( !rax.isFlyingAt( 3400 ) );
        assertArrayEquals( new int[] { 50, 60 }, rax.positionAt( 3399 ) );
        assertArrayEquals( new int[] { 70, 64 }, rax.positionAt( 3400 ) );
    }

    @Test
    public void landingWithoutALandCommandHasNoKnownPosition() {
        final StructureEventCollector c = new StructureEventCollector();
        c.onUnitStart( 0, 10, P, "CommandCenter", 30, 40, true );
        c.onTypeChange( 1000, 10, "CommandCenterFlying" );
        c.onTypeChange( 1500, 10, "CommandCenter" );
        assertNull( c.structuresOf( P, END ).getLife( 10 ).positionAt( 1500 ) );
    }

    @Test
    public void flyingUntilTheEndEndsWithTheLife() {
        final StructureEventCollector c = new StructureEventCollector();
        c.onUnitStart( 0, 10, P, "CommandCenter", 30, 40, true );
        c.onTypeChange( 1000, 10, "CommandCenterFlying" );
        c.onUnitDied( 1800, 10 );
        final StructureLife cc = c.structuresOf( P, END ).getLife( 10 );
        assertEquals( "[FLYING[1000,1800)]", cc.getSpans().toString() );
        assertEquals( StructureLife.EndReason.DIED, cc.getEndReason() );
        assertEquals( 1800, cc.getEnd() );
    }

    @Test
    public void gatewayTransformsToWarpGateInOneGroup() {
        final StructureEventCollector c = new StructureEventCollector();
        c.onUnitStart( 500, 30, P, "Gateway", 40, 40, false );
        c.onUnitDone( 1500, 30 );
        c.onTypeChange( 5000, 30, "WarpGate" );
        final PlayerStructures s = c.structuresOf( P, END );
        final StructureLife gate = s.getLife( 30 );
        assertEquals( ProductionGroup.GATEWAYS, gate.getGroup() );
        assertEquals( "[TRANSFORMING[4840,5000)]", gate.getSpans().toString() );
        assertEquals( "WarpGate", gate.getEndType() );
    }

    @Test
    public void recycledTagIndexIsAnotherStructure() {
        final int first = 7 << 18 | 1;
        final int second = 7 << 18 | 2;
        final StructureEventCollector c = new StructureEventCollector();
        c.onUnitStart( 100, first, P, "Barracks", 50, 60, false );
        c.onUnitDone( 1100, first );
        c.onUnitDied( 2000, first );
        c.onUnitStart( 2500, second, P, "Barracks", 50, 60, false );
        c.onUnitDone( 3500, second );
        final List< StructureLife > lives = c.structuresOf( P, END ).getLives();
        assertEquals( 2, lives.size() );
        assertEquals( first, lives.get( 0 ).getTag() );
        assertEquals( 2000, lives.get( 0 ).getEnd() );
        assertEquals( second, lives.get( 1 ).getTag() );
        assertEquals( 3500, lives.get( 1 ).getStart() );
    }

    @Test
    public void unfinishedStructureHasNoLife() {
        final StructureEventCollector c = new StructureEventCollector();
        c.onUnitStart( 100, 40, P, "Factory", 50, 60, false );
        c.onUnitDied( 600, 40 );
        c.onUnitStart( 200, 41, P, "Starport", 50, 60, false );
        c.onUnitDone( END + 10, 41 );
        assertTrue( c.structuresOf( P, END ).getLives().isEmpty() );
    }

    @Test
    public void livesAreOrderedByGroupThenCompletion() {
        final StructureEventCollector c = new StructureEventCollector();
        c.onUnitStart( 100, 3, P, "Factory", 0, 0, false );
        c.onUnitDone( 1000, 3 );
        c.onUnitStart( 200, 2, P, "Barracks", 0, 0, false );
        c.onUnitDone( 1200, 2 );
        c.onUnitStart( 50, 4, P, "Barracks", 0, 0, false );
        c.onUnitDone( 1100, 4 );
        c.onUnitStart( 0, 1, P, "CommandCenter", 0, 0, true );
        c.onUnitStart( 0, 9, 2, "Nexus", 0, 0, true );
        final PlayerStructures s = c.structuresOf( P, END );
        assertEquals( Arrays.asList( ProductionGroup.TOWNHALLS, ProductionGroup.BARRACKS, ProductionGroup.FACTORY ), s.getGroups() );
        assertEquals( 4, s.getLives().get( 1 ).getTag() );
        assertEquals( 2, s.getLives().get( 2 ).getTag() );
        assertEquals( 2, s.getLives( ProductionGroup.BARRACKS ).size() );
    }

    @Test
    public void lifeEndsAtThePlayersLeave() {
        final StructureEventCollector c = new StructureEventCollector();
        c.onUnitStart( 0, 1, P, "Nexus", 0, 0, true );
        c.onUnitDied( 9000, 1 );
        final StructureLife nexus = c.structuresOf( P, 8000 ).getLife( 1 );
        assertEquals( 8000, nexus.getEnd() );
        assertEquals( StructureLife.EndReason.END, nexus.getEndReason() );
    }

    private static StructureSpan span( final StructureSpan.Kind kind, final int start, final int end ) {
        return new StructureSpan( kind, start, end );
    }
}
