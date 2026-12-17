package io.github.minetonight.larvasecondslostextmod.production;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import io.github.minetonight.larvasecondslostextmod.LarvaGamePhase;
import io.github.minetonight.larvasecondslostextmod.LarvaPhaseInterval;
import io.github.minetonight.larvasecondslostextmod.LarvaRace;
import io.github.minetonight.larvasecondslostextmod.energy.EnergyAnalyzer;
import io.github.minetonight.larvasecondslostextmod.energy.EnergyTownhall;
import io.github.minetonight.larvasecondslostextmod.energy.PlayerEnergyAnalysis;
import io.github.minetonight.larvasecondslostextmod.energy.TownhallAbility;
import io.github.minetonight.larvasecondslostextmod.energy.TownhallCastCollector;
import io.github.minetonight.larvasecondslostextmod.energy.TownhallEnergyStats;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import org.junit.Test;

/** The picks P1 to P5, the army uptime and the unpicked candidates on synthetic games (E23-S26). */
public class PickedMetricsCalculatorTest {

    private static final double E = 1e-9d;

    private static final int P = 1;

    private static final int END = 10_000;

    private static final int BUILD = 95841;

    private static TrainTimeTable table() {
        final Properties p = new Properties();
        p.setProperty( "builds.first", "60321" );
        p.setProperty( "builds.lastMeasured", "97425" );
        p.setProperty( "chrono.loops", "448" );
        p.setProperty( "chrono.factor", "1.5" );
        p.setProperty( "train.SCV", "60321:271" );
        p.setProperty( "train.Probe", "60321:271" );
        p.setProperty( "train.Marine", "60321:399" );
        p.setProperty( "train.Reaper", "60321:511" );
        p.setProperty( "train.Hellion", "60321:479" );
        p.setProperty( "cost.SCV", "60321:50/0" );
        p.setProperty( "cost.Probe", "60321:50/0" );
        p.setProperty( "cost.Marine", "60321:50/0" );
        p.setProperty( "cost.Hellion", "60321:100/0" );
        p.setProperty( "default.TOWNHALLS", "SCV" );
        p.setProperty( "default.BARRACKS", "Marine" );
        p.setProperty( "default.FACTORY", "Hellion" );
        p.setProperty( "research.ProtossGroundWeaponsLevel1", "60321:2720" );
        p.setProperty( "researchAt.ProtossGroundWeaponsLevel1", "Forge" );
        return TrainTimeTable.parse( p );
    }

    /** One player's structures and production, built as the analyzer does. */
    private static final class Game {

        final PlayerStructures structures;

        final ProductionIntervalBuilder.Result intervals;

        final WarpGateModel.Result warpGates;

        final PlayerProductionAnalysis production;

        Game( final StructureEventCollector c, final List< TrainedBirth > births, final ChronoWindows chrono, final int end ) {
            structures = c.structuresOf( P, end );
            intervals = ProductionIntervalBuilder.build( structures, births, table(), BUILD, chrono );
            warpGates = WarpGateModel.build( structures, Collections.< WarpIn >emptyList(), Collections.< Integer, List< int[] > >emptyMap(), table(),
                    BUILD, chrono );
            production = ProductionAnalyzer.analyze( structures, intervals, warpGates, Collections.< int[] >emptyList(),
                    Collections.< LarvaGamePhase, LarvaPhaseInterval >emptyMap(), end );
        }

        PickedMetricsCalculator.Inputs inputs( final LarvaRace race, final int end ) {
            return new PickedMetricsCalculator.Inputs( race, structures, production, end );
        }

        ProductionCapacity capacity() {
            return ProductionCapacity.build( structures, intervals, warpGates, production, table(), BUILD );
        }
    }

    private static Map< LarvaGamePhase, LarvaPhaseInterval > phases( final int earlyEnd, final int end ) {
        final Map< LarvaGamePhase, LarvaPhaseInterval > phases = new EnumMap<>( LarvaGamePhase.class );
        phases.put( LarvaGamePhase.EARLY, new LarvaPhaseInterval( LarvaGamePhase.EARLY, 0, earlyEnd ) );
        phases.put( LarvaGamePhase.MID, new LarvaPhaseInterval( LarvaGamePhase.MID, earlyEnd, end ) );
        return phases;
    }

    private static PlayerStatsSamples.Sample sample( final int loop, final int minerals, final int gas, final int rate, final int food, final int workers ) {
        return new PlayerStatsSamples.Sample( loop, minerals, gas, rate, 0, food * 4096, workers );
    }

    /** A CC that morphs to an orbital at 3,000 and a second CC that lifts from 4,000 to 4,500. */
    private static StructureEventCollector orbitalAndLiftedCommandCenter() {
        final StructureEventCollector c = new StructureEventCollector();
        c.onUnitStart( 0, 2, P, "CommandCenter", 30, 30, true );
        c.onTypeChange( 3000, 2, "OrbitalCommand" );
        c.onUnitStart( 200, 3, P, "CommandCenter", 60, 30, false );
        c.onUnitDone( 1800, 3 );
        c.onTypeChange( 4000, 3, "CommandCenterFlying" );
        c.onTypeChange( 4500, 3, "CommandCenter" );
        return c;
    }

    @Test
    public void p1WithAnOrbitalMorphAndALiftedCommandCenter() {
        // SCVs [0, 271) and [301, 572), the morph [2,440, 3,000) busy; the second CC flies 500 loops (not available).
        final Game game = new Game( orbitalAndLiftedCommandCenter(), Arrays.asList( new TrainedBirth( 271, 60, "SCV", 2, "CommandCenterTrain" ),
                new TrainedBirth( 572, 61, "SCV", 2, "CommandCenterTrain" ) ), ChronoWindows.none(), END );
        final PlayerSkillMetrics m = PickedMetricsCalculator.compute( game.inputs( LarvaRace.TERRAN, END ) );
        assertEquals( 1102d / ( 8064 + 8064 - 1800 - 500 ), m.getTownhallUptimeTo6Min().doubleValue(), E );
        assertEquals( 1102d / ( 9408 + 9408 - 1800 - 500 ), m.getWindow( PlayerSkillMetrics.TO7MIN ).getUptime().getWorkerUptime().doubleValue(), E );
        // Idle stretches to 6:00: 30, 1,868 and 5,064 on the orbital; 2,200 and 3,564 on the other CC (flying splits them).
        final WindowSkillMetrics to6 = m.getWindow( PlayerSkillMetrics.TO6MIN );
        assertEquals( 5, to6.getPauseCount( 0 ) );
        assertEquals( 4, to6.getPauseCount( 1 ) );
        assertEquals( 4, to6.getPauseCount( 2 ) );
        assertEquals( 1868 + 5064 + 2200 + 3564, to6.getPauseLoops( 1 ) );
        assertEquals( 30 + 1868 + 5064 + 2200 + 3564, to6.getPauseLoops( 0 ) );
        assertNull( m.getArmyUptimeGame() );
        assertNull( to6.getChrono() );
    }

    @Test
    public void p1IsNullWithoutAnAvailableTownhall() {
        final StructureEventCollector c = new StructureEventCollector();
        c.onUnitStart( 0, 2, P, "CommandCenter", 30, 30, true );
        c.onTypeChange( 100, 2, "CommandCenterFlying" );
        c.onTypeChange( 9000, 2, "CommandCenter" );
        final Game game = new Game( c, Collections.< TrainedBirth >emptyList(), ChronoWindows.none(), END );
        final PlayerSkillMetrics m = PickedMetricsCalculator.compute( game.inputs( LarvaRace.TERRAN, END ).phases( phases( 200, 8000 ) ) );
        // The CC flies over the whole of 200-8,000: no available townhall loop.
        assertNull( m.getPhase( LarvaGamePhase.MID ).getUptime().getWorkerUptime() );
        assertEquals( 0, m.getPhase( LarvaGamePhase.MID ).getPauseCount( 0 ) );
        assertNull( m.getPhase( LarvaGamePhase.MID ).getEnergyWaitLoops() );
        assertNull( m.getPhase( LarvaGamePhase.MID ).getIncome() );
        assertNull( m.getPhase( LarvaGamePhase.MID ).getCapacity() );
        assertNull( m.getPhase( LarvaGamePhase.MID ).getSpendingQuotient() );
    }

    @Test
    public void p2ChronoOnAnIdleGatewayAForgeResearchingAndAProbe() {
        final StructureEventCollector c = new StructureEventCollector();
        c.onUnitStart( 0, 10, P, "Nexus", 30, 30, true );
        c.onUnitStart( 500, 20, P, "Gateway", 50, 30, false );
        c.onUnitDone( 1500, 20 );
        final ChronoWindows chrono = ChronoWindows.of( Arrays.asList( new int[] { 3000, 20 }, new int[] { 4000, 30 }, new int[] { 6000, 10 } ), 448, 1.5d );
        // The probe takes 181 boosted loops from 6,000; the nexus is idle for the rest of its chrono.
        final Game game = new Game( c, Arrays.asList( new TrainedBirth( 6181, 60, "Probe", 10, "NexusTrain" ) ), chrono, END );
        // The forge researches [2,000, 4,496): 2,720 progress with the chrono of 4,000 inside.
        final ResearchIntervals.Result research = ResearchIntervals.build( Arrays.asList( new ResearchStructure( 30, "Forge", 2000, END ) ),
                Arrays.asList( new ResearchEventCollector.Upgrade( 4496, "ProtossGroundWeaponsLevel1" ) ), table(), BUILD, chrono );
        assertEquals( 2000, research.getIntervals().get( 0 ).getStart() );
        final PlayerSkillMetrics m = PickedMetricsCalculator.compute( game.inputs( LarvaRace.PROTOSS, END ).chrono( chrono ).research( research )
                .phases( phases( 2500, END ) ) );
        final ChronoUse use = m.getWindow( PlayerSkillMetrics.GAME ).getChrono();
        assertEquals( 181, use.getWorkerLoops() );
        assertEquals( 0, use.getArmyLoops() );
        assertEquals( 448, use.getResearchLoops() );
        assertEquals( 448 + 267, use.getIdleLoops() );
        assertEquals( ( 181d + 448 ) / ( 3 * 448 ), use.getEfficiency().doubleValue(), E );
        assertEquals( 181d / ( 2 * 448 ), use.getEfficiencyWithoutResearch().doubleValue(), E );
        // No chrono before 2,500.
        assertNull( m.getPhase( LarvaGamePhase.EARLY ).getChrono().getEfficiency() );
    }

    @Test
    public void p3MuleWaitTheMuleOnlyVariantAndTheMuleShare() {
        final Game game = new Game( orbitalAndLiftedCommandCenter(), Collections.< TrainedBirth >emptyList(), ChronoWindows.none(), END );
        final EnergyTownhall orbital = new EnergyTownhall( 2, LarvaRace.TERRAN, 3000, END );
        final TownhallCastCollector casts = new TownhallCastCollector();
        casts.onMuleBorn( 3002, Integer.valueOf( 2 ) );
        casts.onCommand( 4500, "ScannerSweep", 400, 0, null, Double.NaN, Double.NaN, new int[] { 2 } );
        casts.onMuleBorn( 6000, Integer.valueOf( 2 ) );
        final PlayerEnergyAnalysis energy = EnergyAnalyzer.analyze( P, LarvaRace.TERRAN, Arrays.asList( orbital ), casts, BUILD, END, END );
        final PlayerSkillMetrics m = PickedMetricsCalculator.compute( game.inputs( LarvaRace.TERRAN, END ).energy( energy ).phases( phases( 2500, END ) ) );
        final TownhallEnergyStats stats = TownhallEnergyStats.of( orbital, 0, END, END );
        final List< TownhallEnergyStats.Wait > waits = stats.getWaits();
        assertEquals( 3, waits.size() );
        final WindowSkillMetrics game1 = m.getWindow( PlayerSkillMetrics.GAME );
        assertEquals( ( waits.get( 0 ).getLoops() + waits.get( 1 ).getLoops() + waits.get( 2 ).getLoops() ) / 3d, game1.getEnergyWaitLoops().doubleValue(), E );
        // Only MULEs end it: the second wait runs from the same ready loop across the scan to 6,000.
        assertEquals( ( waits.get( 0 ).getLoops() + 6000 - waits.get( 1 ).getReadyLoop() ) / 2d, game1.getMainAbilityWaitLoops().doubleValue(), E );
        assertEquals( 2d / 3, game1.getMainAbilityShare().doubleValue(), E );
        assertEquals( TownhallAbility.SCAN, waits.get( 1 ).getCast().getAbility() );
        // No orbital before 3,000.
        assertNull( m.getPhase( LarvaGamePhase.EARLY ).getEnergyWaitLoops() );
    }

    @Test
    public void p4GroupAllIdlePooledAndPerGroup() {
        final StructureEventCollector c = new StructureEventCollector();
        c.onUnitStart( 0, 2, P, "CommandCenter", 30, 30, true );
        c.onUnitStart( 100, 1, P, "Barracks", 50, 60, false );
        c.onUnitDone( 1100, 1 );
        c.onUnitStart( 100, 5, P, "Factory", 80, 60, false );
        c.onUnitDone( 5100, 5 );
        final Game game = new Game( c, Arrays.asList( new TrainedBirth( 2000, 50, "Marine", 1, "BarracksTrain" ) ), ChronoWindows.none(), END );
        final WindowSkillMetrics w = PickedMetricsCalculator.compute( game.inputs( LarvaRace.TERRAN, END ) ).getWindow( PlayerSkillMetrics.GAME );
        assertEquals( ( 8900d - 399 ) / 8900, w.getGroupAllIdle().get( ProductionGroup.BARRACKS ).doubleValue(), E );
        assertEquals( 1d, w.getGroupAllIdle().get( ProductionGroup.FACTORY ).doubleValue(), E );
        assertTrue( !w.getGroupAllIdle().containsKey( ProductionGroup.TOWNHALLS ) );
        assertEquals( ( 8900d - 399 + 4900 ) / ( 8900 + 4900 ), w.getUptime().getGroupAllIdle().doubleValue(), E );
    }

    /** A barracks with a reactor that trained two marines, an idle factory and an idle CC. */
    private static StructureEventCollector capacityGame() {
        final StructureEventCollector c = new StructureEventCollector();
        c.onUnitStart( 0, 2, P, "CommandCenter", 30, 30, true );
        c.onUnitStart( 100, 1, P, "Barracks", 50, 60, false );
        c.onUnitDone( 1100, 1 );
        c.onUnitStart( 1200, 100, P, "BarracksReactor", 53, 60, false );
        c.onUnitDone( 2000, 100 );
        c.onUnitStart( 100, 5, P, "Factory", 80, 60, false );
        c.onUnitDone( 1100, 5 );
        return c;
    }

    private static double armyCapacity() {
        // Barracks: 2 marines in 2 x 399 loops over 8,900 main and 8,000 reactor loops; factory: a hellion per 479 loops over 8,900.
        return ( 8900 + 8000 ) * 50d / 399 + 8900 * 100d / 479;
    }

    @Test
    public void p5OverAndUnderTheIncomeWithAReactor() {
        final Game game = new Game( capacityGame(), Arrays.asList( new TrainedBirth( 2500, 50, "Marine", 1, "BarracksTrain" ),
                new TrainedBirth( 2500, 51, "Marine", 1, "BarracksTrain" ) ), ChronoWindows.none(), END );
        final ProductionCapacity capacity = game.capacity();
        assertEquals( 50d / 399, capacity.rateOf( 1 ).doubleValue(), E );
        assertEquals( 100d / 479, capacity.rateOf( 5 ).doubleValue(), E );
        assertEquals( 50d / 271, capacity.rateOf( 2 ).doubleValue(), E );
        final double townhall = END * 50d / 271;
        // 134.4 per game minute over 10,000 loops: 1,000 income; ten times that: 10,000.
        final double[] rates = { 134.4d, 1344d };
        final double[] incomes = { 1000d, 10_000d };
        for ( int i = 0; i < rates.length; i++ ) {
            final PlayerStatsSamples samples = new PlayerStatsSamples( Arrays.asList( new PlayerStatsSamples.Sample( 0, 0, 0, (int) rates[ i ], 0, 0, 0 ),
                    new PlayerStatsSamples.Sample( END, 0, 0, (int) rates[ i ], 0, 0, 0 ) ) );
            final WindowSkillMetrics w = PickedMetricsCalculator.compute( game.inputs( LarvaRace.TERRAN, END ).capacity( capacity ).samples( samples ) )
                    .getWindow( PlayerSkillMetrics.GAME );
            final double income = (int) rates[ i ] * END / 1344d;
            assertEquals( incomes[ i ], income, 10 );
            assertEquals( ( armyCapacity() + townhall ) / income, w.getCapacity().doubleValue(), E );
            assertEquals( armyCapacity() / income, w.getCapacityArmyOnly().doubleValue(), E );
        }
        final PlayerStatsSamples low = new PlayerStatsSamples( Arrays.asList( new PlayerStatsSamples.Sample( 0, 0, 0, 134, 0, 0, 0 ),
                new PlayerStatsSamples.Sample( END, 0, 0, 134, 0, 0, 0 ) ) );
        assertTrue( PickedMetricsCalculator.compute( game.inputs( LarvaRace.TERRAN, END ).capacity( capacity ).samples( low ) )
                .getWindow( PlayerSkillMetrics.GAME ).getCapacity().doubleValue() > 1.0d );
        final PlayerStatsSamples high = new PlayerStatsSamples( Arrays.asList( new PlayerStatsSamples.Sample( 0, 0, 0, 13_440, 0, 0, 0 ),
                new PlayerStatsSamples.Sample( END, 0, 0, 13_440, 0, 0, 0 ) ) );
        assertTrue( PickedMetricsCalculator.compute( game.inputs( LarvaRace.TERRAN, END ).capacity( capacity ).samples( high ) )
                .getWindow( PlayerSkillMetrics.GAME ).getCapacity().doubleValue() < 1.0d );
        // Without income there is no capacity share.
        assertNull( PickedMetricsCalculator.compute( game.inputs( LarvaRace.TERRAN, END ).capacity( capacity ) ).getWindow( PlayerSkillMetrics.GAME )
                .getCapacity() );
    }

    @Test
    public void unitsWithoutACostAreCountedAndLeftOut() {
        final StructureEventCollector c = new StructureEventCollector();
        c.onUnitStart( 100, 1, P, "Barracks", 50, 60, false );
        c.onUnitDone( 1100, 1 );
        final Game game = new Game( c, Arrays.asList( new TrainedBirth( 2000, 50, "Reaper", 1, "BarracksTrain" ) ), ChronoWindows.none(), END );
        final ProductionCapacity capacity = game.capacity();
        assertEquals( Integer.valueOf( 1 ), capacity.getUnknownCosts().get( "Reaper" ) );
        assertEquals( 50d / 399, capacity.rateOf( 1 ).doubleValue(), E );
    }

    @Test
    public void candidatesSpendingQuotientTownhallsAndArmySupply() {
        final int end = 14_000;
        final StructureEventCollector c = new StructureEventCollector();
        c.onUnitStart( 0, 2, P, "CommandCenter", 30, 30, true );
        c.onUnitStart( 200, 3, P, "CommandCenter", 60, 30, false );
        c.onUnitDone( 1800, 3 );
        c.onUnitStart( 5000, 4, P, "CommandCenter", 90, 30, false );
        c.onUnitDone( 6600, 4 );
        c.onUnitStart( 7000, 6, P, "CommandCenter", 120, 30, false );
        c.onUnitDone( 8600, 6 );
        final Game game = new Game( c, Collections.< TrainedBirth >emptyList(), ChronoWindows.none(), end );
        // Every 2 minutes (2,688 loops); rates 0, 600, 1,000, 1,500, 1,900, 2,100 per minute.
        final PlayerStatsSamples samples = new PlayerStatsSamples( Arrays.asList( sample( 0, 50, 0, 0, 12, 12 ), sample( 2688, 300, 0, 600, 20, 18 ),
                sample( 5376, 500, 100, 1000, 40, 30 ), sample( 8064, 400, 200, 1500, 60, 44 ), sample( 10_752, 800, 400, 1900, 90, 60 ),
                sample( 13_440, 1000, 500, 2100, 120, 66 ) ) );
        final PlayerSkillMetrics m = PickedMetricsCalculator.compute( game.inputs( LarvaRace.TERRAN, end ).samples( samples ) );
        assertEquals( Integer.valueOf( 5000 ), m.getThirdTownhallLoop() );
        assertEquals( 3, m.getTownhallsAt6Min() );
        assertEquals( Integer.valueOf( 16 * 4096 ), m.getArmySupply( 0 ) );
        assertEquals( Integer.valueOf( 30 * 4096 ), m.getArmySupply( 1 ) );
        assertEquals( Integer.valueOf( 54 * 4096 ), m.getArmySupply( 2 ) );
        final WindowSkillMetrics w = m.getWindow( PlayerSkillMetrics.GAME );
        assertEquals( 2 * ( 300d + 800 + 1250 + 1700 + 2000 ), w.getIncome().doubleValue(), E );
        assertEquals( 1210d, w.getIncomePerMinute().doubleValue(), E );
        assertEquals( 4250d / 6, w.getUnspent().doubleValue(), E );
        assertEquals( 35 * ( 0.00137d * 1210 - Math.log( 4250d / 6 ) ) + 240, w.getSpendingQuotient().doubleValue(), E );
        // A game that ends before 8:00 has no army supply there.
        final Game short1 = new Game( c, Collections.< TrainedBirth >emptyList(), ChronoWindows.none(), 9000 );
        assertNull( PickedMetricsCalculator.compute( short1.inputs( LarvaRace.TERRAN, 9000 ).samples( samples ) ).getArmySupply( 1 ) );
        assertNull( PickedMetricsCalculator.compute( new Game( c, Collections.< TrainedBirth >emptyList(), ChronoWindows.none(), 6000 )
                .inputs( LarvaRace.TERRAN, 6000 ) ).getThirdTownhallLoop() );
    }
}
