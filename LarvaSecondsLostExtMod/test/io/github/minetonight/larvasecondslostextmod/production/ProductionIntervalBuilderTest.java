package io.github.minetonight.larvasecondslostextmod.production;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.List;
import java.util.Properties;

import org.junit.Test;

/** Intervals from births, chrono and slots (E23-S08). */
public class ProductionIntervalBuilderTest {

    private static final int BUILD = 95841;

    private static TrainTimeTable table() {
        final Properties p = new Properties();
        p.setProperty( "builds.first", "60321" );
        p.setProperty( "builds.lastMeasured", "97425" );
        p.setProperty( "chrono.loops", "448" );
        p.setProperty( "chrono.factor", "1.5" );
        p.setProperty( "train.Marine", "60321:399" );
        p.setProperty( "train.Probe", "60321:271" );
        return TrainTimeTable.parse( p );
    }

    private static PlayerStructures barracksAndNexus() {
        final StructureEventCollector c = new StructureEventCollector();
        c.onUnitStart( 100, 1, 1, "Barracks", 50, 60, false );
        c.onUnitDone( 1100, 1 );
        c.onUnitStart( 0, 2, 1, "Nexus", 20, 20, true );
        return c.structuresOf( 1, 20_000 );
    }

    @Test
    public void plainMarine() {
        final ProductionIntervalBuilder.Result r = ProductionIntervalBuilder.build( barracksAndNexus(),
                Arrays.asList( new TrainedBirth( 2000, 50, "Marine", 1, "BarracksTrain" ) ), table(), BUILD, ChronoWindows.none() );
        final ProductionInterval marine = r.of( 1 ).get( 0 );
        assertEquals( 1601, marine.getStart() );
        assertEquals( 2000, marine.getEnd() );
        assertEquals( 0, marine.getChronoLoops() );
        assertEquals( 0, r.getConflictCount() );
    }

    @Test
    public void probeUnderChronoForPartOfItsTime() {
        // Chrono from 1,000 to 1,448; the probe is born at 1,200: 200 boosted loops make 300 of its 271 → 181 loops would do.
        final ChronoWindows chrono = ChronoWindows.of( Arrays.asList( new int[] { 1000, 2 } ), 448, 1.5d );
        final List< ProductionInterval > probes = ProductionIntervalBuilder.build( barracksAndNexus(),
                Arrays.asList( new TrainedBirth( 1200, 60, "Probe", 2, "NexusTrain" ), new TrainedBirth( 1600, 61, "Probe", 2, "NexusTrain" ) ),
                table(), BUILD, chrono ).of( 2 );
        assertEquals( 1200 - 181, probes.get( 0 ).getStart() );
        assertEquals( 181, probes.get( 0 ).getChronoLoops() );
        // The second, walked back from 1,600: 152 plain loops (1,448–1,600), then 119 progress left = 80 boosted loops: start 1,368.
        assertEquals( 1368, probes.get( 1 ).getStart() );
        assertEquals( 80, probes.get( 1 ).getChronoLoops() );
    }

    @Test
    public void birthWithUnknownTrainTimeIsCounted() {
        final ProductionIntervalBuilder.Result r = ProductionIntervalBuilder.build( barracksAndNexus(),
                Arrays.asList( new TrainedBirth( 2000, 50, "Reaper", 1, "BarracksTrain" ), new TrainedBirth( 2000, 51, "Marine", 9, "BarracksTrain" ) ),
                table(), BUILD, ChronoWindows.none() );
        assertEquals( Integer.valueOf( 1 ), r.getUnknownTrainTimes().get( "Reaper" ) );
        assertEquals( 1, r.getWithoutStructure() );
        assertTrue( r.all().isEmpty() );
    }

    @Test
    public void trainingStartsNoEarlierThanTheStructureFinished() {
        final ProductionInterval marine = ProductionIntervalBuilder.build( barracksAndNexus(),
                Arrays.asList( new TrainedBirth( 1300, 50, "Marine", 1, "BarracksTrain" ) ), table(), BUILD, ChronoWindows.none() ).of( 1 ).get( 0 );
        assertEquals( 1100, marine.getStart() );
    }

    @Test
    public void chronoWindowsMergeAndWalkForward() {
        final ChronoWindows chrono = ChronoWindows.of( Arrays.asList( new int[] { 1000, 7 }, new int[] { 1200, 7 } ), 448, 1.5d );
        assertEquals( 1, chrono.windowsOf( 7 ).size() );
        assertEquals( 1648, chrono.windowsOf( 7 ).get( 0 )[ 1 ] );
        // A 512-loop cooldown from 1,000 under chrono to 1,648: 648 boosted loops make 972 ≥ 512 → 342 loops.
        assertEquals( 1342, chrono.endForProgress( 7, 1000, 512 ) );
        // From 1,500: 148 boosted loops make 222, then 290 plain loops.
        assertEquals( 1648 + 290, chrono.endForProgress( 7, 1500, 512 ) );
        assertEquals( 2512, chrono.endForProgress( 8, 2000, 512 ) );
    }
}
