package io.github.minetonight.larvasecondslostextmod.production;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import org.junit.Test;

/** Warp-ins → warp gate cooldowns and the assignment (E23-S09, epic 3.4 and OQ-10). */
public class WarpGateModelTest {

    private static final int P = 1;

    private static final int BUILD = 95841;

    private static TrainTimeTable table() {
        final Properties p = new Properties();
        p.setProperty( "builds.first", "60321" );
        p.setProperty( "builds.lastMeasured", "97425" );
        p.setProperty( "chrono.loops", "448" );
        p.setProperty( "chrono.factor", "1.5" );
        p.setProperty( "warpgate.Zealot", "60321:448" );
        p.setProperty( "warpgate.Stalker", "60321:512" );
        return TrainTimeTable.parse( p );
    }

    /** Gateways 1 to n, finished at 1,100, warp gates from 3,000. */
    private static StructureEventCollector warpGates( final int n ) {
        final StructureEventCollector c = new StructureEventCollector();
        for ( int tag = 1; tag <= n; tag++ ) {
            c.onUnitStart( 100, tag, P, "Gateway", 10 * tag, 10, false );
            c.onUnitDone( 1100, tag );
            c.onTypeChange( 3000, tag, "WarpGate" );
        }
        return c;
    }

    private static List< WarpIn > zealots( final int loop, final int count ) {
        final List< WarpIn > warpIns = new ArrayList<>();
        for ( int i = 0; i < count; i++ )
            warpIns.add( new WarpIn( loop, 100 + loop + i, "Zealot" ) );
        return warpIns;
    }

    private static Map< Integer, List< int[] > > command( final int loop, final int... selection ) {
        final Map< Integer, List< int[] > > selections = new HashMap<>();
        selections.put( Integer.valueOf( loop ), Collections.singletonList( selection ) );
        return selections;
    }

    @Test
    public void fourWarpGatesFourWarpInsOneEach() {
        final WarpGateModel.Result r = WarpGateModel.build( warpGates( 4 ).structuresOf( P, 20_000 ), zealots( 4000, 4 ), command( 4000, 1, 2, 3, 4 ),
                table(), BUILD, ChronoWindows.none() );
        for ( int tag = 1; tag <= 4; tag++ ) {
            assertEquals( 1, r.of( tag ).size() );
            final WarpGateCooldown cooldown = r.of( tag ).get( 0 );
            assertEquals( 4000, cooldown.getStart() );
            assertEquals( 4448, cooldown.getEnd() );
            assertTrue( cooldown.isFromSelection() );
            assertFalse( cooldown.isConflict() );
        }
        assertEquals( 0, r.getConflictCount() );
        assertEquals( 4L * 448, r.cooldownLoopsIn( 0, 20_000 ) );
    }

    @Test
    public void fiveWarpInsOnFourWarpGatesIsAConflict() {
        final WarpGateModel.Result r = WarpGateModel.build( warpGates( 4 ).structuresOf( P, 20_000 ), zealots( 4000, 5 ), command( 4000, 1, 2, 3, 4 ),
                table(), BUILD, ChronoWindows.none() );
        assertEquals( 1, r.getConflictCount() );
        assertEquals( 5, r.all().size() );
        // The group's cooldown loops count every warp-in, whichever warp gate the module chose.
        assertEquals( 5L * 448, r.cooldownLoopsIn( 0, 20_000 ) );
    }

    @Test
    public void withoutACommandTheLongestReadyOfAllWarpGatesIsChosen() {
        final List< WarpIn > warpIns = new ArrayList<>( zealots( 4000, 1 ) );
        warpIns.add( new WarpIn( 4100, 900, "Stalker" ) );
        final WarpGateModel.Result r = WarpGateModel.build( warpGates( 2 ).structuresOf( P, 20_000 ), warpIns,
                Collections.< Integer, List< int[] > >emptyMap(), table(), BUILD, ChronoWindows.none() );
        assertEquals( 2, r.getWithoutCommand() );
        assertEquals( "Zealot", r.of( 1 ).get( 0 ).getUnitType() );
        assertEquals( "Stalker", r.of( 2 ).get( 0 ).getUnitType() );
        assertFalse( r.of( 2 ).get( 0 ).isFromSelection() );
        assertEquals( 4612, r.of( 2 ).get( 0 ).getEnd() );
    }

    @Test
    public void theSelectionBeatsALongerReadyWarpGateOutsideIt() {
        final WarpGateModel.Result r = WarpGateModel.build( warpGates( 2 ).structuresOf( P, 20_000 ), zealots( 4000, 1 ), command( 4000, 2 ), table(),
                BUILD, ChronoWindows.none() );
        assertTrue( r.of( 1 ).isEmpty() );
        assertEquals( 1, r.of( 2 ).size() );
    }

    @Test
    public void whenTheSelectionHasNoReadyWarpGateTheLongestReadyOfAllIsTaken() {
        final List< WarpIn > warpIns = new ArrayList<>( zealots( 4000, 1 ) );
        warpIns.add( new WarpIn( 4100, 900, "Zealot" ) );
        final Map< Integer, List< int[] > > selections = new HashMap<>( command( 4000, 2 ) );
        selections.putAll( command( 4100, 2 ) );
        final WarpGateModel.Result r = WarpGateModel.build( warpGates( 2 ).structuresOf( P, 20_000 ), warpIns, selections, table(), BUILD,
                ChronoWindows.none() );
        assertEquals( 0, r.getConflictCount() );
        assertEquals( 1, r.getOutsideSelection() );
        assertFalse( r.of( 1 ).get( 0 ).isFromSelection() );
        assertTrue( r.of( 2 ).get( 0 ).isFromSelection() );
    }

    @Test
    public void chronoShortensTheCooldown() {
        final ChronoWindows chrono = ChronoWindows.of( Arrays.asList( new int[] { 4000, 1 } ), 448, 1.5d );
        final WarpGateCooldown cooldown = WarpGateModel.build( warpGates( 1 ).structuresOf( P, 20_000 ), zealots( 4000, 1 ), command( 4000, 1 ), table(),
                BUILD, chrono ).of( 1 ).get( 0 );
        // 448 loops of progress at 1.5 per boosted loop: 299 loops.
        assertEquals( 4299, cooldown.getEnd() );
        assertEquals( 299, cooldown.getChronoLoops() );
    }

    @Test
    public void aGatewayTransformedHalfwayWarpsInOnlyAfterTheChange() {
        final StructureEventCollector c = new StructureEventCollector();
        c.onUnitStart( 100, 1, P, "Gateway", 10, 10, false );
        c.onUnitDone( 1100, 1 );
        c.onTypeChange( 5000, 1, "WarpGate" );
        c.onUnitStart( 100, 2, P, "Gateway", 20, 10, false );
        c.onUnitDone( 1100, 2 );
        c.onTypeChange( 3000, 2, "WarpGate" );
        final List< WarpIn > warpIns = new ArrayList<>( zealots( 4000, 2 ) );
        warpIns.addAll( zealots( 5100, 2 ) );
        final Map< Integer, List< int[] > > selections = new HashMap<>( command( 4000, 1, 2 ) );
        selections.putAll( command( 5100, 1, 2 ) );
        final WarpGateModel.Result r = WarpGateModel.build( c.structuresOf( P, 20_000 ), warpIns, selections, table(), BUILD, ChronoWindows.none() );
        // At 4,000 gateway 1 is still a gateway: both zealots go to warp gate 2, the second one a conflict.
        assertEquals( 3, r.of( 2 ).size() );
        assertTrue( r.of( 2 ).get( 1 ).isConflict() );
        // At 5,100 warp gate 2 has been ready since 4,448 and gate 1 since 5,000: the longest-ready is gate 2, then gate 1.
        assertEquals( 1, r.of( 1 ).size() );
        assertEquals( 5100, r.of( 1 ).get( 0 ).getStart() );
        assertEquals( 1, r.getConflictCount() );
    }

    @Test
    public void unknownCooldownsAndWarpInsWithoutAWarpGateAreCounted() {
        final List< WarpIn > warpIns = Arrays.asList( new WarpIn( 2000, 50, "Zealot" ), new WarpIn( 4000, 51, "DarkTemplar" ) );
        final WarpGateModel.Result r = WarpGateModel.build( warpGates( 1 ).structuresOf( P, 20_000 ), warpIns,
                Collections.< Integer, List< int[] > >emptyMap(), table(), BUILD, ChronoWindows.none() );
        assertEquals( 1, r.getWithoutWarpGate() );
        assertEquals( Integer.valueOf( 1 ), r.getUnknownCooldowns().get( "DarkTemplar" ) );
        assertTrue( r.all().isEmpty() );
    }

    @Test
    public void aWarpInKilledWhileWarpingFreesItsWarpGate() {
        // Four zealots at 4,000 die at 4,040 before their warp ends; four high templar follow at 4,100 on the same four warp gates.
        final WarpInCollector collector = new WarpInCollector();
        for ( int i = 0; i < 4; i++ )
            collector.onUnitInit( P, new WarpIn( 4000, 50 + i, "Zealot" ) );
        collector.onUnitDone( 50 );
        for ( int i = 0; i < 4; i++ )
            collector.onUnitDied( 4040, 50 + i );
        for ( int i = 0; i < 3; i++ )
            collector.onUnitInit( P, new WarpIn( 4100, 60 + i, "Stalker" ) );
        final WarpGateModel.Result r = WarpGateModel.build( warpGates( 4 ).structuresOf( P, 20_000 ), collector.warpInsOf( P ),
                Collections.< Integer, List< int[] > >emptyMap(), table(), BUILD, ChronoWindows.none() );
        assertEquals( 0, r.getConflictCount() );
        // Zealot 50 finished its warp and keeps its full cooldown; the other three end at their death.
        assertEquals( 3L * 40 + 448 + 3L * 512, r.cooldownLoopsIn( 0, 20_000 ) );
    }

    @Test
    public void collectorKeepsGatewayUnitsAndTheUsersWarpCommands() {
        final WarpInCollector collector = new WarpInCollector();
        collector.onUnitInit( P, new WarpIn( 4000, 50, "Zealot" ) );
        collector.onUnitInit( P, new WarpIn( 4000, 51, "Pylon" ) );
        collector.onWarpCommand( 7, 4000, new int[] { 1, 2 } );
        assertEquals( 1, collector.warpInsOf( P ).size() );
        assertEquals( 1, collector.selectionsOf( 7 ).get( Integer.valueOf( 4000 ) ).size() );
        assertTrue( collector.selectionsOf( 8 ).isEmpty() );
    }
}
