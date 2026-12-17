package io.github.minetonight.larvasecondslostextmod.production;

import static org.junit.Assert.assertEquals;

import io.github.minetonight.larvasecondslostextmod.LarvaGamePhase;
import io.github.minetonight.larvasecondslostextmod.LarvaPhaseInterval;
import io.github.minetonight.larvasecondslostextmod.production.StructureTimeline.State;
import io.github.minetonight.larvasecondslostextmod.supply.SupplyUnits;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import org.junit.Test;

/** Slot states, uptime and phases from structures and births (E23-S10). */
public class ProductionAnalyzerTest {

    private static final int P = 1;

    private static final int END = 10_000;

    private static final int BUILD = 95841;

    private static TrainTimeTable table() {
        final Properties p = new Properties();
        p.setProperty( "builds.first", "60321" );
        p.setProperty( "builds.lastMeasured", "97425" );
        p.setProperty( "chrono.loops", "448" );
        p.setProperty( "chrono.factor", "1.5" );
        p.setProperty( "train.Marine", "60321:399" );
        p.setProperty( "train.SCV", "60321:271" );
        return TrainTimeTable.parse( p );
    }

    private static PlayerProductionAnalysis analyze( final StructureEventCollector c, final List< TrainedBirth > births, final List< int[] > samples,
            final Map< LarvaGamePhase, LarvaPhaseInterval > phases ) {
        final PlayerStructures structures = c.structuresOf( P, END );
        final ProductionIntervalBuilder.Result intervals = ProductionIntervalBuilder.build( structures, births, table(), BUILD, ChronoWindows.none() );
        final WarpGateModel.Result warpGates = WarpGateModel.build( structures, Collections.< WarpIn >emptyList(),
                Collections.< Integer, List< int[] > >emptyMap(), table(), BUILD, ChronoWindows.none() );
        return ProductionAnalyzer.analyze( structures, intervals, warpGates, MaxedIntervals.of( samples, END ), phases, END );
    }

    private static StructureEventCollector barracks() {
        final StructureEventCollector c = new StructureEventCollector();
        c.onUnitStart( 100, 1, P, "Barracks", 50, 60, false );
        c.onUnitDone( 1100, 1 );
        return c;
    }

    private static int[] sample( final int loop, final double used, final double made ) {
        return new int[] { loop, (int) ( used * SupplyUnits.ONE ), (int) ( made * SupplyUnits.ONE ) };
    }

    private static Map< LarvaGamePhase, LarvaPhaseInterval > noPhases() {
        return Collections.emptyMap();
    }

    @Test
    public void idleDuringASupplyBlockNotAvailableWhileMaxed() {
        final List< int[] > samples = Arrays.asList( sample( 2880, 30, 30 ), sample( 3040, 31, 38 ), sample( 5840, 150, 200 ), sample( 6000, 199, 200 ),
                sample( 6160, 200, 200 ), sample( 7000, 150, 200 ) );
        final PlayerProductionAnalysis a = analyze( barracks(), Arrays.asList( new TrainedBirth( 2000, 50, "Marine", 1, "BarracksTrain" ) ), samples,
                noPhases() );
        final StructureTimeline main = a.getTimeline( 1, ProductionInterval.MAIN_SLOT );
        assertEquals( State.PRODUCING, main.stateAt( 1700 ) );
        assertEquals( State.IDLE, main.stateAt( 2900 ) );
        assertEquals( State.NOT_AVAILABLE, main.stateAt( 6500 ) );
        assertEquals( State.IDLE, main.stateAt( 7000 ) );
        // Available: the life 1,100-10,000 minus the maxed 6,000-7,000.
        assertEquals( 399d / 7900, a.getGame().getArmyUptime().doubleValue(), 1e-9 );
    }

    @Test
    public void aFlyingBarracksIsNotAvailable() {
        final StructureEventCollector c = barracks();
        c.onTypeChange( 3000, 1, "BarracksFlying" );
        c.onTypeChange( 3500, 1, "Barracks" );
        final PlayerProductionAnalysis a = analyze( c, Collections.< TrainedBirth >emptyList(), Collections.< int[] >emptyList(), noPhases() );
        final StructureTimeline main = a.getTimeline( 1, ProductionInterval.MAIN_SLOT );
        assertEquals( State.FLYING, main.stateAt( 3200 ) );
        assertEquals( END - 1100 - 500, main.availableLoopsIn( 0, END ) );
        assertEquals( 0d, a.getGame().getArmyUptime().doubleValue(), 0 );
    }

    @Test
    public void anOrbitalMorphIsBusy() {
        final StructureEventCollector c = new StructureEventCollector();
        c.onUnitStart( 0, 2, P, "CommandCenter", 30, 30, true );
        c.onTypeChange( 3000, 2, "OrbitalCommand" );
        final PlayerProductionAnalysis a = analyze( c, Arrays.asList( new TrainedBirth( 271, 60, "SCV", 2, "CommandCenterTrain" ) ),
                Collections.< int[] >emptyList(), noPhases() );
        final StructureTimeline main = a.getTimeline( 2, ProductionInterval.MAIN_SLOT );
        assertEquals( State.BUSY_OTHER, main.stateAt( 2500 ) );
        assertEquals( ( 271d + 560 ) / END, a.getGame().getWorkerUptime().doubleValue(), 1e-9 );
        assertEquals( null, a.getGame().getArmyUptime() );
    }

    @Test
    public void aPhaseBorderInsideAnIntervalSplitsItsLoops() {
        final Map< LarvaGamePhase, LarvaPhaseInterval > phases = new EnumMap<>( LarvaGamePhase.class );
        phases.put( LarvaGamePhase.EARLY, new LarvaPhaseInterval( LarvaGamePhase.EARLY, 0, 1800 ) );
        phases.put( LarvaGamePhase.MID, new LarvaPhaseInterval( LarvaGamePhase.MID, 1800, END ) );
        phases.put( LarvaGamePhase.LATE, new LarvaPhaseInterval( LarvaGamePhase.LATE, END, END ) );
        final PlayerProductionAnalysis a = analyze( barracks(), Arrays.asList( new TrainedBirth( 2000, 50, "Marine", 1, "BarracksTrain" ) ),
                Collections.< int[] >emptyList(), phases );
        assertEquals( 199, a.getPhases().get( LarvaGamePhase.EARLY ).getArmyBusyLoops() );
        assertEquals( 700, a.getPhases().get( LarvaGamePhase.EARLY ).getArmyAvailableLoops() );
        assertEquals( 200, a.getPhases().get( LarvaGamePhase.MID ).getArmyBusyLoops() );
        assertEquals( false, a.getPhases().containsKey( LarvaGamePhase.LATE ) );
    }

    @Test
    public void reactorSlotCountsInArmyAndReactorUptime() {
        final StructureEventCollector c = barracks();
        c.onUnitStart( 1200, 100, P, "BarracksReactor", 53, 60, false );
        c.onUnitDone( 2000, 100 );
        final PlayerProductionAnalysis a = analyze( c, Arrays.asList( new TrainedBirth( 2500, 50, "Marine", 1, "BarracksTrain" ),
                new TrainedBirth( 2500, 51, "Marine", 1, "BarracksTrain" ) ), Collections.< int[] >emptyList(), noPhases() );
        final StructureTimeline reactor = a.getTimeline( 1, ProductionInterval.REACTOR_SLOT );
        assertEquals( State.PRODUCING, reactor.stateAt( 2200 ) );
        assertEquals( null, reactor.stateAt( 1500 ) );
        final PhaseUptime game = a.getGame();
        assertEquals( 399, game.getReactorBusyLoops() );
        assertEquals( END - 2000, game.getReactorAvailableLoops() );
        // Main: 800 add-on construction + 399 producing; reactor: 399.
        assertEquals( 800 + 399 + 399, game.getArmyBusyLoops() );
        assertEquals( END - 1100 + END - 2000, game.getArmyAvailableLoops() );
    }
}
