package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import io.github.minetonight.larvasecondslostextmod.production.ChronoWindows;
import io.github.minetonight.larvasecondslostextmod.production.ProductionStructureType;
import io.github.minetonight.larvasecondslostextmod.production.ResearchEventCollector;
import io.github.minetonight.larvasecondslostextmod.production.ResearchIntervals;
import io.github.minetonight.larvasecondslostextmod.production.ResearchStructure;
import io.github.minetonight.larvasecondslostextmod.production.TrainTimeTable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Properties;

import org.junit.Test;

/** The Research group (maintainer 2026-12-16): research buildings always, tech labs and Zerg townhalls only when they researched. */
public class LarvaResearchGroupBuilderTest {

    private static final int BUILD = 95841;

    private static final int END = 20_000;

    private static TrainTimeTable table() {
        final Properties p = new Properties();
        p.setProperty( "builds.first", "60321" );
        p.setProperty( "builds.lastMeasured", "97425" );
        p.setProperty( "chrono.loops", "448" );
        p.setProperty( "chrono.factor", "1.5" );
        p.setProperty( "research.Stimpack", "60321:2240" );
        p.setProperty( "researchAt.Stimpack", "BarracksTechLab" );
        p.setProperty( "research.ShieldWall", "60321:1680" );
        p.setProperty( "researchAt.ShieldWall", "BarracksTechLab" );
        p.setProperty( "research.BansheeCloak", "60321:1760" );
        p.setProperty( "researchAt.BansheeCloak", "StarportTechLab" );
        p.setProperty( "research.overlordspeed", "60321:960" );
        p.setProperty( "researchAt.overlordspeed", "Hatchery" );
        return TrainTimeTable.parse( p );
    }

    private static List< LarvaProductionLaneModel.Row > rows( final List< ResearchStructure > structures, final String... upgrades ) {
        final List< ResearchEventCollector.Upgrade > events = new ArrayList<>();
        for ( int i = 0; i < upgrades.length; i++ )
            events.add( new ResearchEventCollector.Upgrade( 10_000 + 100 * i, upgrades[ i ] ) );
        final List< LarvaProductionLaneModel.Row > rows = new ArrayList<>();
        LarvaResearchGroupBuilder.addTo( rows, ResearchIntervals.build( structures, events, table(), BUILD, ChronoWindows.none() ), null, END );
        return rows;
    }

    private static List< String > labels( final List< LarvaProductionLaneModel.Row > rows ) {
        final List< String > labels = new ArrayList<>();
        for ( final LarvaProductionLaneModel.Row row : rows )
            labels.add( row.label );
        return labels;
    }

    @Test
    public void terranIdleResearchBuildingsShowIdleTechLabsDoNot() {
        final List< LarvaProductionLaneModel.Row > rows = rows( Arrays.asList( new ResearchStructure( 1, "EngineeringBay", 2000, END ),
                new ResearchStructure( 2, "BarracksTechLab", 1000, END ), new ResearchStructure( 3, "FactoryTechLab", 1500, END ) ), "Stimpack" );
        assertEquals( Arrays.asList( "Research ×2", "Barracks Tech Lab 1", "Engineering Bay 1" ), labels( rows ) );
        assertEquals( LarvaProductionLaneModel.RowKind.GROUP, rows.get( 0 ).kind );
        assertEquals( LarvaResearchGroupBuilder.GROUP_KEY, rows.get( 1 ).groupKey );
        assertEquals( "1 upgrade researched", rows.get( 0 ).detail );
        assertEquals( 1, rows.get( 1 ).rail.windows.size() );
        assertTrue( rows.get( 2 ).rail.windows.isEmpty() );
    }

    @Test
    public void zergTownhallsShowOnlyWhenTheyResearchedOrMorphed() {
        final ResearchStructure lair = new ResearchStructure( 10, Arrays.asList( "Hatchery", "Lair" ), Arrays.asList( 0, 3000 ), 0, END );
        final ResearchStructure natural = new ResearchStructure( 11, "Hatchery", 2000, END );
        final ResearchStructure pool = new ResearchStructure( 12, "SpawningPool", 1500, END );
        assertEquals( Arrays.asList( "Research ×2", "Lair 1", "Spawning Pool 1" ), labels( rows( Arrays.asList( lair, natural, pool ), "overlordspeed" ) ) );
        // the lair morphed: listed without research; the natural neither researched nor morphed
        assertEquals( Arrays.asList( "Research ×2", "Lair 1", "Spawning Pool 1" ), labels( rows( Arrays.asList( lair, natural, pool ) ) ) );
        final ResearchStructure hatchery = new ResearchStructure( 10, "Hatchery", 0, END );
        assertEquals( Arrays.asList( "Research ×1", "Spawning Pool 1" ), labels( rows( Arrays.asList( hatchery, natural, pool ) ) ) );
    }

    @Test
    public void lairAndHiveMorphsAreSlateOnTheTownhallRowAndTheHeader() {
        final ResearchStructure hive = new ResearchStructure( 10, Arrays.asList( "Hatchery", "Lair", "Hive" ), Arrays.asList( 0, 3000, 9000 ), 0, END );
        final List< LarvaProductionLaneModel.Row > rows = rows( Arrays.asList( hive ) );
        assertEquals( Arrays.asList( "Research ×1", "Hive 1" ), labels( rows ) );
        assertEquals( "0 researched · 2 morphs", rows.get( 0 ).detail );
        final List< LarvaProductionLaneModel.Span > morphs = rows.get( 1 ).rail.windows;
        assertEquals( 2, morphs.size() );
        assertEquals( LarvaProductionLaneModel.Fill.BUSY_OTHER, morphs.get( 0 ).fill );
        assertEquals( LarvaGameClock.loopToMs( 3000 - ProductionStructureType.LAIR_MORPH_LOOPS ), morphs.get( 0 ).startMs );
        assertEquals( LarvaGameClock.loopToMs( 3000 ), morphs.get( 0 ).endMs );
        assertEquals( "<html><b>Hive 1</b><br/><b>Morphing to Lair</b> " + LarvaProductionTooltipText.range( 3000 - ProductionStructureType.LAIR_MORPH_LOOPS, 3000 )
                + "</html>", morphs.get( 0 ).tooltip );
        assertEquals( LarvaGameClock.loopToMs( 9000 - ProductionStructureType.HIVE_MORPH_LOOPS ), morphs.get( 1 ).startMs );
        final LarvaProductionLaneModel.Span header = rows.get( 0 ).rail.windows.get( 1 );
        assertEquals( LarvaProductionLaneModel.Fill.BUSY_OTHER, header.fill );
        assertTrue( header.tooltip, header.tooltip.startsWith( "<html><b>Morphing</b> " ) && header.tooltip.contains( "<b>Morphing to Hive</b> on Hive 1: " ) );
    }

    @Test
    public void aResearchDuringAMorphMakesTheHeaderPieceGreenAndListsBoth() {
        // overlord speed (960 loops) runs 9040-10 000 on the third; the main morphs to a lair 8220-9500
        final ResearchStructure main = new ResearchStructure( 10, Arrays.asList( "Hatchery", "Lair" ), Arrays.asList( 0, 9500 ), 0, END );
        final ResearchStructure third = new ResearchStructure( 12, "Hatchery", 3000, END );
        final List< LarvaProductionLaneModel.Row > rows = rows( Arrays.asList( third, main ), "overlordspeed" );
        boolean both = false;
        for ( final LarvaProductionLaneModel.Span span : rows.get( 0 ).rail.windows )
            if ( span.tooltip.contains( "Pneumatized Carapace" ) && span.tooltip.contains( "Morphing to Lair" ) ) {
                both = true;
                assertEquals( LarvaProductionLaneModel.Fill.PRODUCING, span.fill );
            }
        assertTrue( both );
    }

    @Test
    public void zergTownhallsKeepTheirRailNumberByCompletion() {
        final ResearchStructure third = new ResearchStructure( 13, "Hatchery", 5000, END );
        final ResearchStructure natural = new ResearchStructure( 11, "Hatchery", 2000, 9000 );
        final ResearchStructure main = new ResearchStructure( 10, Arrays.asList( "Hatchery", "Lair" ), Arrays.asList( 0, 3000 ), 0, 9000 );
        // the others are gone when the third researches: it is the player's third hatchery, though the only researching Hatchery; the
        // main is listed for its lair morph, with its rail number
        assertEquals( Arrays.asList( "Research ×2", "Lair 1", "Hatchery 3" ), labels( rows( Arrays.asList( third, natural, main ), "overlordspeed" ) ) );
    }

    @Test
    public void overlappingResearchesSplitTheHeaderRailIntoStretchesThatNameThem() {
        // Stimpack 7760-10000 on the first tech lab, Combat Shield 8420-10100 on the second
        final List< LarvaProductionLaneModel.Row > rows = rows( Arrays.asList( new ResearchStructure( 1, "BarracksTechLab", 1000, END ),
                new ResearchStructure( 2, "BarracksTechLab", 1500, END ) ), "Stimpack", "ShieldWall" );
        final List< LarvaProductionLaneModel.Span > spans = rows.get( 0 ).rail.windows;
        assertEquals( 3, spans.size() );
        assertEquals( "<html><b>Researching</b> " + LarvaProductionTooltipText.range( 7760, 8420 ) + "<br/><b>Stimpack</b> on Barracks Tech Lab 1: "
                + LarvaProductionTooltipText.range( 7760, 10_000 ) + "</html>", spans.get( 0 ).tooltip );
        assertEquals( "<html><b>Researching 2 upgrades at once</b> " + LarvaProductionTooltipText.range( 8420, 10_000 )
                + "<br/><b>Stimpack</b> on Barracks Tech Lab 1: " + LarvaProductionTooltipText.range( 7760, 10_000 )
                + "<br/><b>Combat Shield</b> on Barracks Tech Lab 2: " + LarvaProductionTooltipText.range( 8420, 10_100 ) + "</html>",
                spans.get( 1 ).tooltip );
        assertTrue( spans.get( 2 ).tooltip, spans.get( 2 ).tooltip.contains( "<b>Combat Shield</b> on Barracks Tech Lab 2" )
                && !spans.get( 2 ).tooltip.contains( "Stimpack" ) );
        assertEquals( spans.get( 0 ).endMs, spans.get( 1 ).startMs );
        assertEquals( spans.get( 1 ).endMs, spans.get( 2 ).startMs );
    }

    @Test
    public void researchesApartLeaveTheHeaderRailEmptyBetweenThem() {
        final ResearchStructure lab = new ResearchStructure( 1, "BarracksTechLab", 1000, END );
        final List< ResearchEventCollector.Upgrade > events = Arrays.asList( new ResearchEventCollector.Upgrade( 5000, "Stimpack" ),
                new ResearchEventCollector.Upgrade( 15_000, "ShieldWall" ) );
        final List< LarvaProductionLaneModel.Row > rows = new ArrayList<>();
        LarvaResearchGroupBuilder.addTo( rows, ResearchIntervals.build( Arrays.asList( lab ), events, table(), BUILD, ChronoWindows.none() ), null,
                END );
        assertEquals( 2, rows.get( 0 ).rail.windows.size() );
    }

    @Test
    public void aSwappedTechLabSaysWhatItWasWhenItResearched() {
        // a starport's tech lab researches cloak, then a barracks lands on it and researches stim: the row is named after stim
        final ResearchStructure lab = new ResearchStructure( 1, Arrays.asList( "StarportTechLab", "BarracksTechLab" ), Arrays.asList( 1000, 9000 ),
                1000, END );
        final List< ResearchEventCollector.Upgrade > events = Arrays.asList( new ResearchEventCollector.Upgrade( 8000, "BansheeCloak" ),
                new ResearchEventCollector.Upgrade( 12_000, "Stimpack" ) );
        final List< LarvaProductionLaneModel.Row > rows = new ArrayList<>();
        LarvaResearchGroupBuilder.addTo( rows, ResearchIntervals.build( Arrays.asList( lab ), events, table(), BUILD, ChronoWindows.none() ), null,
                END );
        assertEquals( Arrays.asList( "Research ×1", "Barracks Tech Lab 1" ), labels( rows ) );
        final String cloak = rows.get( 0 ).rail.windows.get( 0 ).tooltip;
        assertTrue( cloak, cloak.contains( "<b>Cloaking Field</b> on Barracks Tech Lab 1 (a Starport Tech Lab then): " ) );
        final String stim = rows.get( 0 ).rail.windows.get( 1 ).tooltip;
        assertTrue( stim, stim.contains( "<b>Stimpack</b> on Barracks Tech Lab 1: " ) );
        assertTrue( rows.get( 1 ).rail.windows.get( 0 ).tooltip.startsWith(
                "<html><b>Barracks Tech Lab 1</b><br/><b>Cloaking Field</b> (a Starport Tech Lab then)<br/>" ) );
    }

    @Test
    public void noResearchStructuresNoGroup() {
        assertTrue( rows( Collections.< ResearchStructure >emptyList(), "Stimpack" ).isEmpty() );
        final List< LarvaProductionLaneModel.Row > rows = new ArrayList<>();
        LarvaResearchGroupBuilder.addTo( rows, null, null, END );
        assertTrue( rows.isEmpty() );
    }

    /** 2026-12-17: a research still running at the end has its bar to the end, a tooltip that says so, and is not counted as researched. */
    @Test
    public void aResearchRunningAtTheEndSaysSo() {
        final List< ResearchStructure > labs = Arrays.asList( new ResearchStructure( 2, "BarracksTechLab", 1000, END ) );
        final List< io.github.minetonight.larvasecondslostextmod.production.ResearchCommandCollector.Order > orders = Arrays.asList(
                new io.github.minetonight.larvasecondslostextmod.production.ResearchCommandCollector.Order( 19_000, "Stimpack", new int[] { 2 } ) );
        final List< LarvaProductionLaneModel.Row > rows = new ArrayList<>();
        LarvaResearchGroupBuilder.addTo( rows, ResearchIntervals.build( labs, Collections.< ResearchEventCollector.Upgrade >emptyList(), orders, END,
                table(), BUILD, ChronoWindows.none() ), null, END );
        assertEquals( "0 researched · 1 unfinished", rows.get( 0 ).detail );
        final String tooltip = rows.get( 1 ).rail.windows.get( 0 ).tooltip;
        assertTrue( tooltip, tooltip.contains( "Researching 14:08 – 14:52" ) );
        assertTrue( tooltip, tooltip.contains( "Still in research at the end of the game (not finished)" ) );
    }

    @Test
    public void aCancelledResearchIsGrayAndSaysSo() {
        final List< ResearchStructure > labs = Arrays.asList( new ResearchStructure( 2, "BarracksTechLab", 1000, END ) );
        final List< io.github.minetonight.larvasecondslostextmod.production.ResearchCommandCollector.Order > orders = Arrays.asList(
                new io.github.minetonight.larvasecondslostextmod.production.ResearchCommandCollector.Order( 19_000, "Stimpack", new int[] { 2 } ),
                new io.github.minetonight.larvasecondslostextmod.production.ResearchCommandCollector.Order( 19_300, null, new int[] { 2 } ) );
        final List< LarvaProductionLaneModel.Row > rows = new ArrayList<>();
        LarvaResearchGroupBuilder.addTo( rows, ResearchIntervals.build( labs, Collections.< ResearchEventCollector.Upgrade >emptyList(), orders, END,
                table(), BUILD, ChronoWindows.none() ), null, END );
        assertEquals( "0 researched · 1 unfinished", rows.get( 0 ).detail );
        assertEquals( LarvaProductionLaneModel.Fill.GIVEN_UP, rows.get( 0 ).rail.windows.get( 0 ).fill );
        assertTrue( rows.get( 0 ).rail.windows.get( 0 ).tooltip, rows.get( 0 ).rail.windows.get( 0 ).tooltip.contains( ", cancelled" ) );
        final LarvaProductionLaneModel.Span bar = rows.get( 1 ).rail.windows.get( 0 );
        assertEquals( LarvaProductionLaneModel.Fill.GIVEN_UP, bar.fill );
        assertTrue( bar.tooltip, bar.tooltip.contains( "<br/>Cancelled (not finished)" ) );
    }
}
