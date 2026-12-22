package io.github.minetonight.larvasecondslostextmod.production;

import io.github.minetonight.larvasecondslostextmod.LarvaGamePhase;
import io.github.minetonight.larvasecondslostextmod.LarvaPhaseInterval;
import io.github.minetonight.larvasecondslostextmod.LarvaRace;
import io.github.minetonight.larvasecondslostextmod.energy.EnergyAnalyzer;
import io.github.minetonight.larvasecondslostextmod.energy.EnergyTownhall;
import io.github.minetonight.larvasecondslostextmod.energy.PlayerEnergyAnalysis;
import io.github.minetonight.larvasecondslostextmod.energy.TownhallCastCollector;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Properties;

/** Synthetic Terran and Protoss players for the replay page's tests (E23-S15 to S17); no replay. */
public final class TerranProtossTestPlayers {

    public static final int P = 1;

    public static final int END = 10_000;

    private static final int BUILD = 95841;

    /** Tags: the orbital, the barracks, its reactor, the factory, the depot of the supply drop. */
    public static final int ORBITAL = 2;

    public static final int BARRACKS = 1;

    public static final int REACTOR = 100;

    public static final int FACTORY = 3;

    public static final int NEXUS = 5;

    public static final int WARP_GATE = 6;

    private TerranProtossTestPlayers() {
    }

    private static TrainTimeTable table() {
        final Properties p = new Properties();
        p.setProperty( "builds.first", "60321" );
        p.setProperty( "builds.lastMeasured", "97425" );
        p.setProperty( "chrono.loops", "448" );
        p.setProperty( "chrono.factor", "1.5" );
        p.setProperty( "train.Marine", "60321:399" );
        p.setProperty( "train.SCV", "60321:271" );
        p.setProperty( "train.Probe", "60321:271" );
        return TrainTimeTable.parse( p );
    }

    /**
     * A Terran: a command center from loop 0 that becomes an orbital at 3,000 (a MULE at 3,002, a supply drop at 6,000); a barracks
     * finished at 1,100 with a reactor built 1,200–2,000 and two marines born at 2,500; a factory finished at 2,500 that never trains.
     */
    public static TerranProtossPlayerAnalysis terran() {
        return terranVs( LarvaRace.ZERG );
    }

    /** {@link #terran()} against another race (Epic 24: TvT and TvP have their own buckets). */
    public static TerranProtossPlayerAnalysis terranVs( final LarvaRace opponent ) {
        final StructureEventCollector c = new StructureEventCollector();
        c.onUnitStart( 0, ORBITAL, P, "CommandCenter", 30, 30, true );
        c.onTypeChange( 3000, ORBITAL, "OrbitalCommand" );
        c.onUnitStart( 100, BARRACKS, P, "Barracks", 50, 60, false );
        c.onUnitDone( 1100, BARRACKS );
        c.onUnitStart( 1200, REACTOR, P, "BarracksReactor", 53, 60, false );
        c.onUnitDone( 2000, REACTOR );
        c.onUnitStart( 1500, FACTORY, P, "Factory", 70, 60, false );
        c.onUnitDone( 2500, FACTORY );
        final List< TrainedBirth > births = Arrays.asList( new TrainedBirth( 271, 60, "SCV", ORBITAL, "CommandCenterTrain" ),
                new TrainedBirth( 2500, 50, "Marine", BARRACKS, "BarracksTrain" ), new TrainedBirth( 2500, 51, "Marine", BARRACKS, "BarracksTrain" ) );
        final TownhallCastCollector casts = new TownhallCastCollector();
        casts.onMuleBorn( 3002, Integer.valueOf( ORBITAL ) );
        casts.onCommand( 6000, "SupplyDrop", 0, 0, Integer.valueOf( 200 ), Double.NaN, Double.NaN, new int[] { ORBITAL } );
        return analysis( LarvaRace.TERRAN, c, births, Arrays.asList( new EnergyTownhall( ORBITAL, LarvaRace.TERRAN, 3000, END ) ), casts,
                opponent );
    }

    /** The tech lab of {@link #terranSwap()}'s factory. */
    public static final int TECH_LAB = 200;

    /**
     * A Terran that swaps add-ons (the E23-S29 bug): the barracks builds a reactor (ready at 2,000), the factory a tech lab (ready at
     * 3,000); the barracks lifts at 4,000 and lands on the tech lab at 4,600, the factory lifts at 4,100 and lands on the reactor at 4,700.
     */
    public static TerranProtossPlayerAnalysis terranSwap() {
        final StructureEventCollector c = new StructureEventCollector();
        c.onUnitStart( 0, ORBITAL, P, "CommandCenter", 30, 30, true );
        c.onUnitStart( 100, BARRACKS, P, "Barracks", 50, 60, false );
        c.onUnitDone( 1100, BARRACKS );
        c.onUnitStart( 1200, REACTOR, P, "BarracksReactor", 53, 60, false );
        c.onUnitDone( 2000, REACTOR );
        c.onUnitStart( 1500, FACTORY, P, "Factory", 70, 60, false );
        c.onUnitDone( 2500, FACTORY );
        c.onUnitStart( 2600, TECH_LAB, P, "FactoryTechLab", 73, 60, false );
        c.onUnitDone( 3000, TECH_LAB );
        c.onTypeChange( 4000, BARRACKS, "BarracksFlying" );
        c.onTypeChange( 4001, REACTOR, "Reactor" );
        c.onTypeChange( 4100, FACTORY, "FactoryFlying" );
        c.onTypeChange( 4101, TECH_LAB, "TechLab" );
        c.onTypeChange( 4600, BARRACKS, "Barracks" );
        c.onTypeChange( 4601, TECH_LAB, "BarracksTechLab" );
        c.onTypeChange( 4700, FACTORY, "Factory" );
        c.onTypeChange( 4701, REACTOR, "FactoryReactor" );
        final List< TrainedBirth > births = Arrays.asList( new TrainedBirth( 2500, 50, "Marine", BARRACKS, "BarracksTrain" ),
                new TrainedBirth( 2500, 51, "Marine", BARRACKS, "BarracksTrain" ) );
        return analysis( LarvaRace.TERRAN, c, births, Collections.< EnergyTownhall >emptyList(), new TownhallCastCollector(), LarvaRace.ZERG );
    }

    /** {@link #terran()} that started with the given workers (Epic 27, OQ-2: 8 in patch 5.0.16) */
    public static TerranProtossPlayerAnalysis terranStartingWith( final int workers ) {
        final TerranProtossPlayerAnalysis t = terran();
        return new TerranProtossPlayerAnalysis( t.getPlayerId(), t.getRace(), t.getStructures(), t.getEnergy(), t.getIntervals(), t.getWarpGates(),
                t.getProduction(), t.getSkillMetrics(), t.getSupply(), t.getPhases(), BUILD, true, END, ChronoWindows.none(), t.getOpponentRace(),
                Integer.valueOf( workers ) );
    }

    /** A Protoss: a nexus from loop 0 and a gateway finished at 1,200 that becomes a warp gate at 3,000. */
    public static TerranProtossPlayerAnalysis protoss() {
        return protossVs( LarvaRace.ZERG );
    }

    /** {@link #protoss()} against another race (Epic 24: PvT and PvP have their own buckets). */
    public static TerranProtossPlayerAnalysis protossVs( final LarvaRace opponent ) {
        final StructureEventCollector c = new StructureEventCollector();
        c.onUnitStart( 0, NEXUS, P, "Nexus", 30, 30, true );
        c.onUnitStart( 200, WARP_GATE, P, "Gateway", 50, 60, false );
        c.onUnitDone( 1200, WARP_GATE );
        c.onTypeChange( 3000, WARP_GATE, "WarpGate" );
        final List< TrainedBirth > births = Arrays.asList( new TrainedBirth( 271, 60, "Probe", NEXUS, "NexusTrain" ) );
        return analysis( LarvaRace.PROTOSS, c, births, Arrays.asList( new EnergyTownhall( NEXUS, LarvaRace.PROTOSS, 0, END ) ),
                new TownhallCastCollector(), opponent );
    }

    private static TerranProtossPlayerAnalysis analysis( final LarvaRace race, final StructureEventCollector c, final List< TrainedBirth > births,
            final List< EnergyTownhall > townhalls, final TownhallCastCollector casts, final LarvaRace opponent ) {
        final PlayerStructures structures = c.structuresOf( P, END );
        final ProductionIntervalBuilder.Result intervals = ProductionIntervalBuilder.build( structures, births, table(), BUILD, ChronoWindows.none() );
        final WarpGateModel.Result warpGates = WarpGateModel.build( structures, Collections.< WarpIn >emptyList(),
                Collections.< Integer, List< int[] > >emptyMap(), table(), BUILD, ChronoWindows.none() );
        final Map< LarvaGamePhase, LarvaPhaseInterval > phases = Collections.emptyMap();
        final PlayerProductionAnalysis production = ProductionAnalyzer.analyze( structures, intervals, warpGates, Collections.< int[] >emptyList(),
                phases, END );
        final PlayerEnergyAnalysis energy = EnergyAnalyzer.analyze( P, race, townhalls, casts, BUILD, END, END );
        return new TerranProtossPlayerAnalysis( P, race, structures, energy, intervals, warpGates, production, null, null, phases, BUILD, true, END,
                ChronoWindows.none(), opponent );
    }
}
