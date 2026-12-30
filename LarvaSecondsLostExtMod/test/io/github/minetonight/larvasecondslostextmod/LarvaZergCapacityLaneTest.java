package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import io.github.minetonight.larvasecondslostextmod.resources.ResourceSample;
import io.github.minetonight.larvasecondslostextmod.rhythm.LarvaLife;
import io.github.minetonight.larvasecondslostextmod.zergproduction.ZergCapacityLane;
import io.github.minetonight.larvasecondslostextmod.zergproduction.ZergCapacityLevel;
import io.github.minetonight.larvasecondslostextmod.zergproduction.ZergCharge;
import io.github.minetonight.larvasecondslostextmod.zergproduction.ZergLarvaBirths;
import io.github.minetonight.larvasecondslostextmod.zergproduction.ZergProductionCapacity;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

/** E30-S05: the Production capacity lane's tooltip and its paint under the Larva spent lane. */
public class LarvaZergCapacityLaneTest {

    private static final Integer HATCH = Integer.valueOf( 900 );

    private static int tag = 1;

    private static LarvaLife larva( final int birth ) {
        return new LarvaLife( tag++, birth, birth + 100, LarvaLife.EndKind.EGG, HATCH );
    }

    /** One minute: 6 natural and 3 injected larva; a drone, a roach, a baneling morph and a killed egg; the bank grows by 100. */
    private static ZergCapacityLane lane() {
        final List< LarvaLife > lives = Arrays.asList( larva( 0 ), larva( 0 ), larva( 0 ), larva( 240 ), larva( 480 ), larva( 720 ), larva( 1000 ),
                larva( 1001 ), larva( 1002 ) );
        final List< ZergCharge > charges = Arrays.asList( new ZergCharge( 300, ZergCharge.Kind.EGG, "Drone", Integer.valueOf( 50 ) ),
                new ZergCharge( 500, ZergCharge.Kind.EGG, "Roach", Integer.valueOf( 100 ) ),
                new ZergCharge( 600, ZergCharge.Kind.MORPH, "Baneling", Integer.valueOf( 50 ) ), new ZergCharge( 700, ZergCharge.Kind.EGG, null, null ) );
        final List< ResourceSample > samples = Arrays.asList( new ResourceSample( 0, 50, 0, 600, 0 ), new ResourceSample( 1344, 120, 30, 600, 0 ) );
        return ZergCapacityLane.build( new ZergProductionCapacity( ZergLarvaBirths.of( lives ), null, charges, samples ),
                Collections.< int[] >emptyList(), Integer.MAX_VALUE );
    }

    @Test
    public void tooltipTellsLarvaCostCapacityAndTheIncomeLeftForLarva() {
        final ZergCapacityLane lane = lane();
        assertEquals( 1, lane.getWindows().size() );
        assertEquals( "<html><b>Production capacity</b> 0:00–1:00<br/>last 60 s: 9 larva born (6 natural, 3 injected), 0 on hand"
                + "<br/>cost per larva 100 (drones, roaches, banelings)"
                + "<br/>capacity 900 per minute, income left for larva 400 per minute: <b>225% (over)</b>"
                + "<br/>income 600 per minute, 200 per minute spent without larva (queens, buildings, tech, upgrades)</html>",
                LarvaZergCapacityLaneModelBuilder.tooltip( lane.getWindows().get( 0 ) ) );
        assertEquals( ZergCapacityLevel.OVER_5, lane.getWindows().get( 0 ).getLevel() );
    }

    @Test
    public void laneIsPaintedOnTheRowBelowLarvaSpentWithAHoverPerWindow() {
        final LarvaZergCapacityLaneModel capacity = LarvaZergCapacityLaneModelBuilder.build( lane() );
        final LarvaSpendingLaneModel model = new LarvaSpendingLaneModel( Collections.< LarvaSpendingLaneModel.Tick >emptyList() ).withCapacity( capacity );
        assertEquals( LarvaSpendingLanePainter.ROW_HEIGHT + LarvaSpendingLanePainter.CAPACITY_ROW_HEIGHT, LarvaSpendingLanePainter.heightOf( model ) );
        final BufferedImage image = new BufferedImage( 1200, 80, BufferedImage.TYPE_INT_RGB );
        final Graphics2D g = image.createGraphics();
        g.setColor( Color.WHITE );
        g.fillRect( 0, 0, 1200, 80 );
        final int railLeft = 180;
        final int y = 20;
        final List< Rectangle > hovers = new ArrayList<>();
        final int height = new LarvaSpendingLanePainter().paint( g, g.getFontMetrics(), model, railLeft, 1000, y, LarvaGameClock.loopToMs( 1344 ),
                new LarvaSpendingLanePainter.Hotspots() {
                    @Override
                    public void add( final Rectangle bounds, final String tooltip ) {
                        if ( tooltip.contains( "Production capacity" ) )
                            hovers.add( bounds );
                    }
                } );
        g.dispose();
        assertEquals( LarvaSpendingLanePainter.heightOf( model ), height );
        assertEquals( 1, hovers.size() );
        final int laneMiddle = y + LarvaSpendingLanePainter.ROW_HEIGHT + LarvaSpendingLanePainter.CAPACITY_LANE_TOP
                + LarvaResourceLanePainter.LANE_HEIGHT / 2;
        assertTrue( hovers.get( 0 ).contains( railLeft + 500, laneMiddle ) );
        assertEquals( LarvaPalette.LIGHT.zergCapacityColor( ZergCapacityLevel.OVER_5 ).getRGB(), image.getRGB( railLeft + 500, laneMiddle ) );
    }
}
