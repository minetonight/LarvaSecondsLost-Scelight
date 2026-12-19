package io.github.minetonight.larvasecondslostextmod.production;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Properties;

import org.junit.Test;

/** Research intervals from upgrade events, research loops and chrono (E23-S26, P2). */
public class ResearchIntervalsTest {

    private static final int BUILD = 95841;

    private static final int END = 10_000;

    private static TrainTimeTable table() {
        final Properties p = new Properties();
        p.setProperty( "builds.first", "60321" );
        p.setProperty( "builds.lastMeasured", "97425" );
        p.setProperty( "chrono.loops", "448" );
        p.setProperty( "chrono.factor", "1.5" );
        for ( final String upgrade : new String[] { "ProtossGroundWeaponsLevel1", "ProtossGroundArmorsLevel1", "ProtossShieldsLevel1" } ) {
            p.setProperty( "research." + upgrade, "60321:2720" );
            p.setProperty( "researchAt." + upgrade, "Forge" );
        }
        p.setProperty( "research.WarpGateResearch", "60321:2240" );
        p.setProperty( "researchAt.WarpGateResearch", "CyberneticsCore" );
        p.setProperty( "researchAt.Charge", "TwilightCouncil" );
        // Terran and Zerg (2026-12-16): the balance data's research abilities
        p.setProperty( "research.Stimpack", "60321:2240" );
        p.setProperty( "researchAt.Stimpack", "BarracksTechLab" );
        p.setProperty( "research.overlordspeed", "60321:960" );
        p.setProperty( "researchAt.overlordspeed", "Hatchery" );
        p.setProperty( "research.ZergFlyerWeaponsLevel1", "60321:2560" );
        p.setProperty( "researchAt.ZergFlyerWeaponsLevel1", "GreaterSpire" );
        return TrainTimeTable.parse( p );
    }

    private static ResearchEventCollector.Upgrade upgrade( final int loop, final String name ) {
        return new ResearchEventCollector.Upgrade( loop, name );
    }

    private static List< ResearchStructure > twoForges() {
        return Arrays.asList( new ResearchStructure( 30, "Forge", 1000, END ), new ResearchStructure( 31, "Forge", 1000, END ) );
    }

    @Test
    public void theChronoTargetDecidesAmongTwoForges() {
        final ChronoWindows chrono = ChronoWindows.of( Collections.singletonList( new int[] { 4000, 31 } ), 448, 1.5d );
        final ResearchIntervals.Result r = ResearchIntervals.build( twoForges(), Arrays.asList( upgrade( 5000, "ProtossGroundWeaponsLevel1" ) ), table(),
                BUILD, chrono );
        final ResearchInterval interval = r.getIntervals().get( 0 );
        assertEquals( 31, interval.getStructureTag() );
        // Back from 5,000: 552 plain, 448 boosted (672 progress), 1,496 plain: 2,720 in 2,496 loops.
        assertEquals( 2504, interval.getStart() );
        assertEquals( 5000, interval.getEnd() );
        assertEquals( 448, r.researchingLoopsIn( 31, 4000, 4448 ) );
        assertEquals( 0, r.researchingLoopsIn( 30, 0, END ) );
    }

    @Test
    public void aFreeForgeBeforeABusyOneAndAConflictWhenBothAreBusy() {
        final ResearchIntervals.Result r = ResearchIntervals.build( twoForges(), Arrays.asList( upgrade( 5000, "ProtossGroundWeaponsLevel1" ),
                upgrade( 5100, "ProtossGroundArmorsLevel1" ), upgrade( 5200, "ProtossShieldsLevel1" ) ), table(), BUILD, ChronoWindows.none() );
        assertEquals( 30, r.getIntervals().get( 0 ).getStructureTag() );
        assertEquals( 31, r.getIntervals().get( 1 ).getStructureTag() );
        assertEquals( 2380, r.getIntervals().get( 1 ).getStart() );
        assertTrue( r.getIntervals().get( 2 ).isConflict() );
        assertEquals( 30, r.getIntervals().get( 2 ).getStructureTag() );
        assertEquals( 1, r.getConflictCount() );
    }

    @Test
    public void aResearchRightAfterAnotherOnTheSameStructureStartsWhereThatOneEnds() {
        // maintainer 2026-12-18: the next Upgrade event comes 2719 loops after the first, not 2720; it was hidden as a conflict
        final ResearchIntervals.Result r = ResearchIntervals.build( Arrays.asList( new ResearchStructure( 30, "Forge", 1000, END ) ),
                Arrays.asList( upgrade( 5000, "ProtossGroundWeaponsLevel1" ), upgrade( 7719, "ProtossGroundArmorsLevel1" ) ), table(), BUILD,
                ChronoWindows.none() );
        assertEquals( 0, r.getConflictCount() );
        assertEquals( 5000, r.getIntervals().get( 1 ).getStart() );
        assertEquals( 7719, r.getIntervals().get( 1 ).getEnd() );
    }

    @Test
    public void aFreeStructureThatOnlyFinishedNearTheEndDoesNotTakeTheResearch() {
        // 2026-12-19: a forge done 339 loops before the end (lower tag) won over the forge that did the research and hid it as a conflict
        final ResearchIntervals.Result r = ResearchIntervals.build( Arrays.asList( new ResearchStructure( 40, "Forge", 0, END ),
                new ResearchStructure( 30, "Forge", 9561, END ) ), Arrays.asList( upgrade( 9900, "ProtossGroundWeaponsLevel1" ) ), table(),
                BUILD, ChronoWindows.none() );
        assertEquals( 0, r.getConflictCount() );
        assertEquals( 40, r.getIntervals().get( 0 ).getStructureTag() );
        assertEquals( 7180, r.getIntervals().get( 0 ).getStart() );
    }

    @Test
    public void aFinishedResearchGoesToTheStructureItWasOrderedOn() {
        // 2026-12-19: +3 armor ordered on the second engineering bay went to the first by its lower tag, busy there, and was hidden
        final ResearchIntervals.Result r = ResearchIntervals.build( Arrays.asList( new ResearchStructure( 30, "Forge", 0, END ),
                new ResearchStructure( 40, "Forge", 0, END ) ), Arrays.asList( upgrade( 3000, "ProtossGroundWeaponsLevel1" ),
                upgrade( 6000, "ProtossGroundArmorsLevel1" ) ), Arrays.asList( new ResearchCommandCollector.Order( 280, "ProtossGroundWeaponsLevel1",
                new int[] { 40 } ), new ResearchCommandCollector.Order( 3280, "ProtossGroundArmorsLevel1", new int[] { 30 } ) ), END, table(), BUILD,
                ChronoWindows.none() );
        assertEquals( 40, r.getIntervals().get( 0 ).getStructureTag() );
        assertEquals( 30, r.getIntervals().get( 1 ).getStructureTag() );
        assertEquals( 0, r.getConflictCount() );
    }

    @Test
    public void aResearchStartsNoEarlierThanItsStructureFinished() {
        final ResearchIntervals.Result r = ResearchIntervals.build( Arrays.asList( new ResearchStructure( 30, "Forge", 3000, END ) ),
                Arrays.asList( upgrade( 4000, "ProtossGroundWeaponsLevel1" ) ), table(), BUILD, ChronoWindows.none() );
        assertEquals( 3000, r.getIntervals().get( 0 ).getStart() );
    }

    @Test
    public void missingStructureUnknownTimeAndOtherUpgradesAreCounted() {
        final ResearchIntervals.Result r = ResearchIntervals.build( twoForges(), Arrays.asList( upgrade( 3000, "WarpGateResearch" ),
                upgrade( 4000, "Charge" ), upgrade( 0, "SprayProtoss" ) ), table(), BUILD, ChronoWindows.none() );
        assertEquals( 0, r.getIntervals().size() );
        assertEquals( 1, r.getWithoutStructure() );
        assertEquals( Integer.valueOf( 1 ), r.getUnknownTimes().get( "Charge" ) );
        assertEquals( 1, r.getUnknownTimes().size() );
    }

    @Test
    public void collectorKeepsFinishedResearchStructuresAndUpgradesPerPlayer() {
        final ResearchEventCollector c = new ResearchEventCollector();
        c.onUnitInit( 30, 1, "Forge" );
        c.onUnitDone( 1000, 30 );
        c.onUnitDied( 6000, 30 );
        c.onUnitInit( 31, 1, "Forge" ); // never finished
        c.onUnitInit( 32, 1, "Gateway" ); // not a research structure
        c.onUnitDone( 1000, 32 );
        c.onUpgrade( 5000, 1, "ProtossGroundWeaponsLevel1" );
        c.onUpgrade( 5000, 2, "ProtossGroundWeaponsLevel1" );
        final List< ResearchStructure > structures = c.structuresOf( 1, END );
        assertEquals( 1, structures.size() );
        assertEquals( 1000, structures.get( 0 ).getStart() );
        assertEquals( 6000, structures.get( 0 ).getEnd() );
        assertEquals( 1, c.upgradesOf( 1 ).size() );
        assertEquals( 0, c.upgradesOf( 3 ).size() );
    }

    @Test
    public void aLairResearchesAsAHatcheryAndASpireAsAGreaterSpire() {
        final ResearchStructure lair = new ResearchStructure( 40, Arrays.asList( "Hatchery", "Lair" ), Arrays.asList( 0, 3000 ), 0, END );
        final ResearchStructure spire = new ResearchStructure( 41, "Spire", 4000, END );
        final ResearchIntervals.Result r = ResearchIntervals.build( Arrays.asList( lair, spire ),
                Arrays.asList( upgrade( 5000, "overlordspeed" ), upgrade( 8000, "ZergFlyerWeaponsLevel1" ) ), table(), BUILD, ChronoWindows.none() );
        assertEquals( 2, r.getIntervals().size() );
        assertEquals( 40, r.getIntervals().get( 0 ).getStructureTag() );
        assertEquals( 4040, r.getIntervals().get( 0 ).getStart() );
        assertEquals( 41, r.getIntervals().get( 1 ).getStructureTag() );
        assertEquals( "Lair", lair.getType() );
        assertEquals( "Hatchery", lair.typeAt( 2999 ) );
    }

    @Test
    public void aTechLabResearchesAsTheBuildingItSitsOnAndNotWhileOff() {
        // lifted off at 3000 (TechLab), a barracks landed on it at 3500
        final ResearchStructure techLab = new ResearchStructure( 50, Arrays.asList( "BarracksTechLab", "TechLab", "BarracksTechLab" ),
                Arrays.asList( 1000, 3000, 3500 ), 1000, END );
        assertEquals( null, techLab.familyAt( 3200 ) );
        assertEquals( "BarracksTechLab", techLab.familyAt( 3600 ) );
        final ResearchIntervals.Result r = ResearchIntervals.build( Arrays.asList( techLab ), Arrays.asList( upgrade( 3200, "Stimpack" ),
                upgrade( 7000, "Stimpack" ) ), table(), BUILD, ChronoWindows.none() );
        assertEquals( 1, r.getIntervals().size() );
        assertEquals( 7000 - 2240, r.getIntervals().get( 0 ).getStart() );
        assertEquals( 1, r.getWithoutStructure() );
    }

    @Test
    public void collectorFollowsTypeChangesAndStartingHatcheries() {
        final ResearchEventCollector c = new ResearchEventCollector();
        c.onUnitBorn( 0, 60, 1, "Hatchery" );
        c.onUnitTypeChange( 3000, 60, "Lair" );
        c.onUnitTypeChange( 3100, 60, "Lair" ); // no change
        c.onUnitInit( 1000, 61, 1, "EvolutionChamber" );
        c.onUnitDone( 1500, 61 );
        c.onUnitTypeChange( 2000, 62, "Lair" ); // not a recorded structure
        final List< ResearchStructure > structures = c.structuresOf( 1, END );
        assertEquals( 2, structures.size() );
        assertEquals( 0, structures.get( 0 ).getStart() );
        assertEquals( "Lair", structures.get( 0 ).getType() );
        assertEquals( "Hatchery", structures.get( 0 ).familyAt( 5000 ) );
        assertEquals( "EvolutionChamber", structures.get( 1 ).getType() );
        assertEquals( null, ResearchEventCollector.familyOf( "TechLab" ) );
        assertEquals( "GreaterSpire", ResearchEventCollector.familyOf( "Spire" ) );
    }
}
