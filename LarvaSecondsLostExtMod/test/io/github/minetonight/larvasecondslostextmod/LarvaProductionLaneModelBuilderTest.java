package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import io.github.minetonight.larvasecondslostextmod.LarvaProductionLaneModel.Fill;
import io.github.minetonight.larvasecondslostextmod.LarvaProductionLaneModel.Row;
import io.github.minetonight.larvasecondslostextmod.LarvaProductionLaneModel.RowKind;
import io.github.minetonight.larvasecondslostextmod.LarvaProductionLaneModel.Span;
import io.github.minetonight.larvasecondslostextmod.energy.TownhallAbility;
import io.github.minetonight.larvasecondslostextmod.production.TerranProtossTestPlayers;

import java.awt.Point;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.Test;

/** The T/P production section's rows and the group accordion (E23-S15, S29). */
public class LarvaProductionLaneModelBuilderTest {

    private static LarvaProductionLaneModel terran() {
        return new LarvaProductionLaneModelBuilder().build( "T", TerranProtossTestPlayers.terran() );
    }

    private static List< RowKind > kinds( final List< Row > rows ) {
        final List< RowKind > kinds = new ArrayList<>();
        for ( final Row row : rows )
            kinds.add( row.kind );
        return kinds;
    }

    @Test
    public void terranRowsTownhallsFirstThenGroupsWithTheirBuildings() {
        final LarvaProductionLaneModel model = terran();
        assertEquals( Arrays.asList( RowKind.TOWNHALL, RowKind.GROUP, RowKind.BUILDING, RowKind.GROUP, RowKind.BUILDING ), kinds( model.getRows() ) );
        final List< Row > rows = model.getRows();
        assertTrue( rows.get( 0 ).label, rows.get( 0 ).label.startsWith( "Orbital Command 1 · SCVs " ) );
        assertEquals( "1 MULE, 1 supply drop", rows.get( 0 ).detail.replaceAll( " · missed.*", "" ) );
        assertEquals( "Barracks ×1 (1 reactor)", rows.get( 1 ).label );
        assertTrue( rows.get( 1 ).detail, rows.get( 1 ).detail.matches( "uptime \\d+% · reactor slots \\d+% · all idle .*" ) );
        assertTrue( rows.get( 2 ).label, rows.get( 2 ).label.startsWith( "Barracks 1 · " ) );
        assertTrue( rows.get( 2 ).detail, rows.get( 2 ).detail.matches( "\\+ Reactor \\d+%" ) );
        assertEquals( "Factory ×1", rows.get( 3 ).label );
        assertEquals( "uptime 0% · all idle " + LarvaSupplyTooltipText.duration( TerranProtossTestPlayers.END - 2500 ), rows.get( 3 ).detail );
        // the add-on lane exists from the reactor's finish; the factory has none
        assertEquals( LarvaGameClock.loopToMs( 2000 ), rows.get( 2 ).lane.trackStartMs );
        assertNull( rows.get( 4 ).lane );
        assertNull( rows.get( 4 ).detail );
    }

    @Test
    public void theEnergyLaneHasZonesAndATickPerCast() {
        final Row townhall = terran().getRows().get( 0 );
        final LarvaProductionLaneModel.Lane energy = townhall.lane;
        assertEquals( 2, energy.ticks.size() );
        assertEquals( TownhallAbility.MULE, energy.ticks.get( 0 ).ability );
        assertEquals( TownhallAbility.SUPPLY_DROP, energy.ticks.get( 1 ).ability );
        assertTrue( energy.ticks.get( 1 ).tooltip, energy.ticks.get( 1 ).tooltip.contains( "A macro error" ) );
        assertFalse( energy.windows.isEmpty() );
        assertTrue( townhall.shortDetail, townhall.shortDetail.matches( "2 casts( · missed \\d+ energy)?" ) );
    }

    @Test
    public void windowsComeInStartOrderUnitsIncluded() {
        for ( final Row row : terran().getRows() ) {
            long previous = Long.MIN_VALUE;
            for ( final Span window : row.rail.windows ) {
                assertTrue( row.label, window.startMs >= previous );
                previous = window.startMs;
            }
        }
        boolean unit = false;
        for ( final Span window : terran().getRows().get( 0 ).rail.windows )
            unit |= window.fill == Fill.PRODUCING && window.tooltip.contains( "SCV" );
        assertTrue( unit );
    }

    @Test
    public void aBuildingThatSwapsAddonsHasOneAddonLaneWithAPiecePerAddon() {
        final LarvaProductionLaneModel model = new LarvaProductionLaneModelBuilder().build( "T", TerranProtossTestPlayers.terranSwap() );
        final Row barracks = model.getRows().get( 2 );
        assertEquals( RowKind.BUILDING, barracks.kind );
        assertEquals( Arrays.asList( LarvaGameClock.loopToMs( 2000 ), LarvaGameClock.loopToMs( 4600 ) ), starts( barracks.lane.tracks ) );
        assertEquals( LarvaGameClock.loopToMs( 4000 ), barracks.lane.tracks.get( 0 ).endMs );
        assertTrue( barracks.detail, barracks.detail.matches( "\\+ Reactor \\d+%, Tech Lab" ) );
        int techLabs = 0;
        for ( final Span window : barracks.lane.windows )
            if ( window.fill == Fill.TECH_LAB ) {
                techLabs++;
                assertEquals( LarvaGameClock.loopToMs( 4600 ), window.startMs );
            } else
                assertTrue( window.endMs <= LarvaGameClock.loopToMs( 4000 ) );
        assertEquals( 1, techLabs );
        // the factory: the tech lab first, then the reactor
        final Row factory = model.getRows().get( 4 );
        assertEquals( 2, factory.lane.tracks.size() );
        assertTrue( factory.detail, factory.detail.matches( "\\+ Tech Lab, Reactor \\d+%" ) );
    }

    private static List< Long > starts( final List< Span > spans ) {
        final List< Long > starts = new ArrayList<>();
        for ( final Span span : spans )
            starts.add( Long.valueOf( span.startMs ) );
        return starts;
    }

    @Test
    public void protossRowsNameTheWarpGate() {
        final LarvaProductionLaneModel model = new LarvaProductionLaneModelBuilder().build( "P", TerranProtossTestPlayers.protoss() );
        assertEquals( Arrays.asList( RowKind.TOWNHALL, RowKind.GROUP, RowKind.BUILDING ), kinds( model.getRows() ) );
        assertTrue( model.getRows().get( 0 ).label, model.getRows().get( 0 ).label.startsWith( "Nexus 1 · Probes " ) );
        assertEquals( "Gateways ×1", model.getRows().get( 1 ).label );
        assertTrue( model.getRows().get( 2 ).label, model.getRows().get( 2 ).label.startsWith( "Warp Gate 1 · " ) );
        assertEquals( "no casts", model.getRows().get( 0 ).detail.replaceAll( " · missed.*", "" ) );
    }

    @Test
    public void groupsStartCollapsedAndAToggleChangesTheHeight() {
        final LarvaProductionLaneModel model = terran();
        final LarvaGroupAccordion accordion = new LarvaGroupAccordion();
        assertEquals( Arrays.asList( RowKind.TOWNHALL, RowKind.GROUP, RowKind.GROUP ), kinds( model.visibleRows( accordion ) ) );
        final int collapsed = LarvaProductionLanePainter.heightOf( model, accordion );
        accordion.toggle( "T", "BARRACKS" );
        assertEquals( 4, model.visibleRows( accordion ).size() );
        final int expanded = LarvaProductionLanePainter.heightOf( model, accordion );
        // the barracks: its rail with the add-on lane and the second line, then the row gap
        assertEquals( collapsed + LarvaProductionLanePainter.TWO_LINE_HEIGHT + LarvaProductionLanePainter.ROW_GAP, expanded );
        accordion.toggle( "T", "BARRACKS" );
        assertEquals( collapsed, LarvaProductionLanePainter.heightOf( model, accordion ) );
        assertFalse( accordion.isExpanded( "other player", "BARRACKS" ) );
    }

    @Test
    public void aClickOnAHeaderTogglesAClickBesideItDoesNot() {
        final LarvaGroupAccordion accordion = new LarvaGroupAccordion();
        accordion.addHeader( new Rectangle( 12, 100, 260, 18 ), "T", "BARRACKS" );
        assertFalse( accordion.click( new Point( 50, 99 ) ) );
        assertFalse( accordion.click( new Point( 50, 119 ) ) );
        assertFalse( accordion.isExpanded( "T", "BARRACKS" ) );
        assertTrue( accordion.isOnHeader( new Point( 50, 110 ) ) );
        assertTrue( accordion.click( new Point( 50, 110 ) ) );
        assertTrue( accordion.isExpanded( "T", "BARRACKS" ) );
        accordion.clearHeaders();
        assertFalse( accordion.click( new Point( 50, 110 ) ) );
    }

    @Test
    public void typeNamesAndTheUptimeLine() {
        assertEquals( "Orbital Command", LarvaProductionLaneModelBuilder.typeName( "OrbitalCommand" ) );
        assertEquals( "Viking", LarvaProductionLaneModelBuilder.typeName( "VikingFighter" ) );
        assertEquals( "Liberator", LarvaProductionLaneModelBuilder.typeName( "LiberatorAG" ) );
        assertEquals( "SCV", LarvaProductionLaneModelBuilder.typeName( "SCV" ) );
        assertEquals( "Robotics Facility", LarvaProductionLaneModelBuilder.typeName( "RoboticsFacility" ) );
        assertNull( LarvaProductionLaneModelBuilder.townhallUptimeLine( LarvaRace.TERRAN, null, null ) );
        assertEquals( "74%", LarvaProductionLaneModelBuilder.percent( 0.7449 ) );
    }
}
