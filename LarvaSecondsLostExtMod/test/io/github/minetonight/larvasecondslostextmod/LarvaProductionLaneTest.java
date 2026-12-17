package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import io.github.minetonight.larvasecondslostextmod.LarvaProductionLaneModel.Fill;
import io.github.minetonight.larvasecondslostextmod.LarvaProductionLaneModel.Row;
import io.github.minetonight.larvasecondslostextmod.LarvaProductionLaneModel.RowKind;
import io.github.minetonight.larvasecondslostextmod.LarvaProductionLaneModel.Span;
import io.github.minetonight.larvasecondslostextmod.LarvaProductionLaneModel.Tick;
import io.github.minetonight.larvasecondslostextmod.energy.TownhallAbility;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.Test;

/** Pixels of the T/P production rails, energy and add-on lanes (E23-S16, S17, S29). The rail is 1,000 px for 10 s: 1 ms is 0.1 px. */
public class LarvaProductionLaneTest {

    private static final int RAIL_LEFT = 300;

    private static final int RAIL_WIDTH = 1000;

    private static final long LENGTH_MS = 10_000L;

    private static final int TOP = 20;

    private final List< String > tooltips = new ArrayList<>();

    private final List< Rectangle > readoutBounds = new ArrayList<>();

    private final List< LarvaProductionLanePainter.MouseReadout > readouts = new ArrayList<>();

    private BufferedImage paint( final Row... rows ) {
        final BufferedImage image = new BufferedImage( RAIL_LEFT + RAIL_WIDTH + 20, 200, BufferedImage.TYPE_INT_RGB );
        final Graphics2D g = image.createGraphics();
        g.setColor( Color.WHITE );
        g.fillRect( 0, 0, image.getWidth(), image.getHeight() );
        final LarvaProductionLaneModel model = new LarvaProductionLaneModel( "T", LarvaRace.TERRAN, Arrays.asList( rows ) );
        final LarvaGroupAccordion accordion = new LarvaGroupAccordion();
        accordion.toggle( "T", "BARRACKS" );
        new LarvaProductionLanePainter().paint( g, g.getFontMetrics(), model, accordion, 12, RAIL_LEFT, RAIL_WIDTH, TOP, LENGTH_MS,
                new LarvaProductionLanePainter.Hotspots() {
                    @Override
                    public void add( final Rectangle bounds, final String tooltip ) {
                        tooltips.add( tooltip );
                    }

                    @Override
                    public void readout( final Rectangle bounds, final LarvaProductionLanePainter.MouseReadout readout ) {
                        readoutBounds.add( bounds );
                        readouts.add( readout );
                    }
                } );
        g.dispose();
        return image;
    }

    private static Color at( final BufferedImage image, final int x, final int y ) {
        return new Color( image.getRGB( x, y ) );
    }

    private static int x( final long ms ) {
        return RAIL_LEFT + (int) ( ms * RAIL_WIDTH / LENGTH_MS );
    }

    private static Row building( final String groupKey ) {
        final Row row = new Row( RowKind.BUILDING, "Barracks 1 · 50%", groupKey, 0, LENGTH_MS );
        row.rail.windows.add( new Span( Fill.PRODUCING, 0, 4000, "marine" ) );
        row.rail.windows.add( new Span( Fill.IDLE, 4000, 6000, "idle" ) );
        row.rail.windows.add( new Span( Fill.BUSY_OTHER, 6000, 7000, "morph" ) );
        row.rail.windows.add( new Span( Fill.FLYING, 7000, 8000, "lifted" ) );
        row.rail.windows.add( new Span( Fill.HOVER_ONLY, 8000, 9000, "maxed" ) );
        row.rail.chrono.add( new Span( Fill.HOVER_ONLY, 1000, 2000, "chrono" ) );
        return row;
    }

    /** The middle of a rail's bars. */
    private static final int MIDDLE = TOP + LarvaProductionLanePainter.RAIL / 2;

    @Test
    public void railsHaveTheHatcheryRailsHeightEachStateItsColorAndChronoAStripe() {
        final BufferedImage image = paint( building( "BARRACKS" ) );
        assertEquals( LarvaRailStyle.RAIL_HEIGHT, LarvaProductionLanePainter.RAIL );
        assertEquals( LarvaPalette.LIGHT.buildingProducing, at( image, x( 500 ), MIDDLE ) );
        assertEquals( LarvaPalette.LIGHT.buildingIdle, at( image, x( 5000 ), MIDDLE ) );
        assertEquals( LarvaPalette.LIGHT.busyOther, at( image, x( 6500 ), MIDDLE ) );
        // maxed: the empty track
        assertEquals( LarvaPalette.LIGHT.lifetimeRail, at( image, x( 8500 ), MIDDLE ) );
        // the bars are inset in the track, outlined
        assertEquals( LarvaPalette.LIGHT.outline, at( image, x( 500 ), TOP + LarvaRailStyle.BAR_INSET ) );
        assertEquals( LarvaPalette.LIGHT.lifetimeRail, at( image, x( 500 ), TOP + 1 ) );
        // chrono: a stripe on the bar's top, the green below it
        assertEquals( LarvaPalette.LIGHT.chrono, at( image, x( 1500 ), TOP + LarvaRailStyle.BAR_INSET + 2 ) );
        assertEquals( LarvaPalette.LIGHT.buildingProducing, at( image, x( 1500 ), MIDDLE + 2 ) );
        assertEquals( LarvaPalette.LIGHT.buildingProducing, at( image, x( 2500 ), TOP + LarvaRailStyle.BAR_INSET + 2 ) );
        // the chrono stripe's hover area comes after the windows, so it wins over the unit under it
        assertEquals( Arrays.asList( "marine", "idle", "morph", "lifted", "maxed", "chrono" ), tooltips );
        assertEquals( 0, readouts.size() );
    }

    @Test
    public void unitsHaveABorderAShortIdleGapIsCutFromThePreviousUnitsTail() {
        final Row row = new Row( RowKind.BUILDING, "Barracks 1", "BARRACKS", 0, LENGTH_MS );
        row.rail.windows.add( new Span( Fill.PRODUCING, 0, 2000, "first" ) );
        row.rail.windows.add( new Span( Fill.PRODUCING, 2000, 4000, "second" ) );
        // 0.3 px of idle: drawn 5 px wide, ending where the third unit starts
        row.rail.windows.add( new Span( Fill.IDLE, 4000, 4003, "gap" ) );
        row.rail.windows.add( new Span( Fill.PRODUCING, 4003, 6000, "third" ) );
        final BufferedImage image = paint( row );
        assertEquals( LarvaPalette.LIGHT.buildingProducing, at( image, x( 1000 ), MIDDLE ) );
        // the second unit's start: its outline
        assertEquals( LarvaPalette.LIGHT.outline, at( image, x( 2000 ), MIDDLE ) );
        assertEquals( LarvaPalette.LIGHT.buildingProducing, at( image, x( 2000 ) + 2, MIDDLE ) );
        // the gap: red over the second unit's tail, the third unit from its exact start
        final int third = x( 4003 );
        assertEquals( LarvaPalette.LIGHT.buildingIdle, at( image, third - 2, MIDDLE ) );
        assertEquals( LarvaPalette.LIGHT.outline, at( image, third, MIDDLE ) );
        assertEquals( LarvaPalette.LIGHT.buildingProducing, at( image, third + 2, MIDDLE ) );
        assertEquals( LarvaPalette.LIGHT.buildingProducing, at( image, third - LarvaProductionLanePainter.MIN_IDLE_WIDTH - 2, MIDDLE ) );
    }

    @Test
    public void anAddonLaneHasAPieceOfTrackPerAddonAndALossTick() {
        final Row row = building( "BARRACKS" );
        row.detail = "+ Reactor 50%, Tech Lab";
        final LarvaProductionLaneModel.Lane lane = new LarvaProductionLaneModel.Lane( 2000, LENGTH_MS );
        lane.tracks.add( new Span( Fill.HOVER_ONLY, 2000, 4000, null ) );
        lane.tracks.add( new Span( Fill.HOVER_ONLY, 5000, LENGTH_MS, null ) );
        lane.windows.add( new Span( Fill.PRODUCING, 2000, 3000, "reactor marine" ) );
        lane.windows.add( new Span( Fill.IDLE, 3000, 4000, "reactor idle" ) );
        lane.windows.add( new Span( Fill.TECH_LAB, 5000, LENGTH_MS, "tech lab" ) );
        lane.losses.add( new Span( Fill.HOVER_ONLY, 4000, 4000, "lost" ) );
        row.lane = lane;
        final BufferedImage image = paint( row );
        final int laneMiddle = TOP + LarvaProductionLanePainter.LANE_TOP + LarvaProductionLanePainter.LANE / 2;
        assertEquals( TOP + LarvaRailStyle.RAIL_HEIGHT + LarvaRailStyle.LANE_GAP, TOP + LarvaProductionLanePainter.LANE_TOP );
        assertEquals( LarvaPalette.LIGHT.buildingProducing, at( image, x( 2500 ), laneMiddle ) );
        assertEquals( LarvaPalette.LIGHT.buildingIdle, at( image, x( 3500 ), laneMiddle ) );
        assertEquals( Color.BLACK, at( image, x( 4000 ), laneMiddle ) );
        // no add-on between the two: no track
        assertEquals( Color.WHITE, at( image, x( 4500 ), laneMiddle ) );
        assertEquals( LarvaPalette.LIGHT.techLab, at( image, x( 7000 ), laneMiddle ) );
        // the gap between the rail and its lane
        assertEquals( Color.WHITE, at( image, x( 2500 ), TOP + LarvaRailStyle.RAIL_HEIGHT + 2 ) );
    }

    @Test
    public void theSupplyDropTickStandsOutOfTheLaneTheOtherTicksDoNot() {
        final Row townhall = new Row( RowKind.TOWNHALL, "Orbital Command 1", null, 0, LENGTH_MS );
        townhall.detail = "1 MULE, 1 supply drop";
        final LarvaProductionLaneModel.Lane energy = new LarvaProductionLaneModel.Lane( 0, LENGTH_MS );
        energy.windows.add( new Span( Fill.ENERGY_READY, 1000, 3000, "ready" ) );
        energy.windows.add( new Span( Fill.ENERGY_CAPPED, 3000, 5000, "capped" ) );
        energy.ticks.add( new Tick( TownhallAbility.MULE, 2000, "mule" ) );
        energy.ticks.add( new Tick( TownhallAbility.SUPPLY_DROP, 5000, "drop" ) );
        townhall.lane = energy;
        final BufferedImage image = paint( townhall );
        final int laneY = TOP + LarvaProductionLanePainter.LANE_TOP;
        assertEquals( LarvaPalette.LIGHT.buildingEnergy, at( image, x( 1500 ), laneY + 3 ) );
        assertEquals( LarvaPalette.LIGHT.buildingIdle, at( image, x( 4000 ), laneY + 3 ) );
        assertEquals( LarvaPalette.LIGHT.mule, at( image, x( 2000 ), laneY + 3 ) );
        assertEquals( Color.WHITE, at( image, x( 2000 ), laneY - 2 ) );
        assertEquals( LarvaPalette.LIGHT.supplyDrop, at( image, x( 5000 ), laneY + 3 ) );
        assertEquals( LarvaPalette.LIGHT.supplyDrop, at( image, x( 5000 ), laneY - 2 ) );
        assertEquals( LarvaPalette.LIGHT.supplyDrop, at( image, x( 5000 ), laneY + LarvaProductionLanePainter.LANE + 1 ) );
        assertEquals( Color.WHITE, at( image, x( 5000 ), laneY - 3 ) );
    }

    @Test
    public void aCollapsedGroupHidesItsBuildingsTheGroupRailShowsBusyAndAllIdle() {
        final Row header = new Row( RowKind.GROUP, "Factory ×1", "FACTORY", 0, LENGTH_MS );
        header.detail = "uptime 50%";
        header.rail.windows.add( new Span( Fill.PRODUCING, 0, 5000, "busy" ) );
        header.rail.windows.add( new Span( Fill.IDLE, 5000, LENGTH_MS, "all idle" ) );
        final BufferedImage image = paint( header, building( "FACTORY" ) );
        assertEquals( LarvaPalette.LIGHT.buildingProducing, at( image, x( 2000 ), MIDDLE ) );
        assertEquals( LarvaPalette.LIGHT.buildingIdle, at( image, x( 7000 ), MIDDLE ) );
        // the factory is collapsed (only the barracks group is expanded): nothing below the header
        final int below = TOP + LarvaProductionLanePainter.heightOf( header ) + LarvaProductionLanePainter.ROW_GAP + LarvaProductionLanePainter.RAIL / 2;
        assertEquals( Color.WHITE, at( image, x( 500 ), below ) );
        assertEquals( Arrays.asList( "busy", "all idle" ), tooltips );
    }

    @Test
    public void aRailWithAReadoutGetsAReadoutAreaOverItsTrackThatReadsTheHoveredTime() {
        final Row header = new Row( RowKind.GROUP, "Factory ×1", "FACTORY", 2000, LENGTH_MS );
        header.rail.windows.add( new Span( Fill.PRODUCING, 2000, 5000, "busy" ) );
        header.readout = new LarvaProductionLaneModel.Readout() {
            @Override
            public String at( final long ms ) {
                return "at " + ms;
            }
        };
        paint( header );
        assertEquals( 1, readouts.size() );
        assertEquals( new Rectangle( x( 2000 ), TOP - 1, RAIL_WIDTH * 8 / 10, LarvaProductionLanePainter.RAIL + 2 ), readoutBounds.get( 0 ) );
        assertEquals( "at 3000", readouts.get( 0 ).at( x( 3000 ) ) );
        // clamped to the replay
        assertEquals( "at 0", readouts.get( 0 ).at( RAIL_LEFT - 50 ) );
        assertEquals( "at " + LENGTH_MS, readouts.get( 0 ).at( RAIL_LEFT + RAIL_WIDTH + 50 ) );
    }

    @Test
    public void everyTooltipOfABuildingRowStartsWithItsNameAndNumber() {
        final LarvaProductionLaneModel.Row row = new LarvaProductionLaneModel.Row( LarvaProductionLaneModel.RowKind.BUILDING,
                "Robotics Facility 2 · 43%", "ROBOTICS_FACILITY", 0, 10_000 );
        row.rail.windows.add( new LarvaProductionLaneModel.Span( LarvaProductionLaneModel.Fill.IDLE, 0, 1000, LarvaProductionTooltipText.idle( 0, 22, false ) ) );
        row.rail.windows.add( new LarvaProductionLaneModel.Span( LarvaProductionLaneModel.Fill.PRODUCING, 1000, 2000, "<html><b>Observer</b> 0:01</html>" ) );
        LarvaProductionLaneModelBuilder.nameTooltips( row, "Robotics Facility 2" );
        assertTrue( row.rail.windows.get( 0 ).tooltip, row.rail.windows.get( 0 ).tooltip.startsWith( "<html><b>Robotics Facility 2</b><br/><b>Idle</b>" ) );
        assertEquals( "<html><b>Robotics Facility 2</b><br/><b>Observer</b> 0:01</html>", row.rail.windows.get( 1 ).tooltip );
        LarvaProductionLaneModelBuilder.nameTooltips( row, "Robotics Facility 2" );
        assertEquals( "named once", "<html><b>Robotics Facility 2</b><br/><b>Observer</b> 0:01</html>", row.rail.windows.get( 1 ).tooltip );
    }
}
