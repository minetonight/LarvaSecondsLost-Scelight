package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;

import io.github.minetonight.larvasecondslostextmod.resources.IncomeDeltaLevel;
import io.github.minetonight.larvasecondslostextmod.resources.ResourceBankLevel;
import io.github.minetonight.larvasecondslostextmod.resources.ResourceKind;

import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

/** Epic 28 (E28-S03): the delta lanes' height, labels, colors and one hotspot per window, under the resource lanes. */
public class LarvaIncomeDeltaLanePainterTest {

    private static final int RAIL_LEFT = 200;

    private static final int RAIL_WIDTH = 400;

    private static final long LENGTH_MS = 120000L;

    private static final int TOP = 20;

    @Test
    public void heightCountsInTheResourceLanes() {
        assertEquals( 0, LarvaIncomeDeltaLanePainter.heightOf( null ) );
        final LarvaIncomeDeltaLanesModel delta = model();
        assertEquals( LarvaIncomeDeltaLanePainter.TOP_GAP + 2 * LarvaResourceLanePainter.ROW_STEP, LarvaIncomeDeltaLanePainter.heightOf( delta ) );
        final LarvaResourceLanesModel.Lane bank = new LarvaResourceLanesModel.Lane( ResourceKind.GAS, "Gas available", null, null,
                Collections.singletonList( new LarvaResourceLanesModel.Segment( 0L, 30000L, ResourceBankLevel.EMPTY, "low" ) ) );
        final LarvaResourceLanesModel lanes = new LarvaResourceLanesModel( "A", Collections.singletonList( bank ), delta );
        assertEquals( LarvaResourceLanePainter.TOP_GAP + LarvaResourceLanePainter.ROW_STEP + LarvaIncomeDeltaLanePainter.heightOf( delta ),
                LarvaResourceLanePainter.heightOf( lanes ) );
    }

    @Test
    public void labelsShortenToFit() {
        final FontMetrics fm = image().createGraphics().getFontMetrics();
        final LarvaIncomeDeltaLanesModel.Lane lane = model().lanes.get( 0 );
        assertEquals( "Minerals income difference", LarvaIncomeDeltaLanePainter.fit( fm, lane, 1000 ) );
        assertEquals( "Minerals difference", LarvaIncomeDeltaLanePainter.fit( fm, lane, fm.stringWidth( "Minerals difference" ) ) );
        assertEquals( "Minerals", LarvaIncomeDeltaLanePainter.fit( fm, lane, 5 ) );
    }

    /** Green and orange over the track, nothing when even; the delta lanes start under the bank lanes; a hotspot per window. */
    @Test
    public void shadesPaintUnderTheBankLanesWithAHotspotPerWindow() {
        final BufferedImage image = image();
        final Graphics2D g = image.createGraphics();
        final List< Rectangle > bounds = new ArrayList<>();
        final List< String > tooltips = new ArrayList<>();
        final LarvaResourceLanesModel lanes = new LarvaResourceLanesModel( "A", Collections.< LarvaResourceLanesModel.Lane >singletonList(
                new LarvaResourceLanesModel.Lane( ResourceKind.RESOURCES, "Resources available", null, null, Collections
                        .singletonList( new LarvaResourceLanesModel.Segment( 0L, 90000L, ResourceBankLevel.EMPTY, "bank" ) ) ) ), model() );
        final int height = new LarvaResourceLanePainter().paint( g, g.getFontMetrics(), lanes, 0, RAIL_LEFT, RAIL_WIDTH, TOP, LENGTH_MS,
                new LarvaResourceLanePainter.Hotspots() {
                    @Override
                    public void add( final Rectangle area, final String tooltip ) {
                        bounds.add( area );
                        tooltips.add( tooltip );
                    }
                } );
        g.dispose();
        assertEquals( LarvaResourceLanePainter.heightOf( lanes ), height );

        final int firstDeltaRow = TOP + LarvaResourceLanePainter.TOP_GAP + LarvaResourceLanePainter.ROW_STEP + LarvaIncomeDeltaLanePainter.TOP_GAP;
        final int laneY = firstDeltaRow + ( LarvaResourceLanePainter.ROW_STEP - LarvaResourceLanePainter.LANE_HEIGHT ) / 2;
        final int midY = laneY + LarvaResourceLanePainter.LANE_HEIGHT / 2;
        // minerals: 0-30 s even (track), 30-60 s ahead (green), 60-90 s far behind (deep orange); 400 px for 120 s
        assertEquals( rgb( LarvaPalette.LIGHT.lifetimeRail ), image.getRGB( RAIL_LEFT + 50, midY ) & 0xFFFFFF );
        assertEquals( rgb( LarvaPalette.LIGHT.incomeDeltaColor( IncomeDeltaLevel.AHEAD ) ), image.getRGB( RAIL_LEFT + 150, midY ) & 0xFFFFFF );
        assertEquals( rgb( LarvaPalette.LIGHT.incomeDeltaColor( IncomeDeltaLevel.FAR_BEHIND ) ), image.getRGB( RAIL_LEFT + 250, midY ) & 0xFFFFFF );
        assertEquals( 0xFFFFFF, image.getRGB( RAIL_LEFT + 350, midY ) & 0xFFFFFF );
        final int gasMidY = midY + LarvaResourceLanePainter.ROW_STEP;
        assertEquals( rgb( LarvaPalette.LIGHT.incomeDeltaColor( IncomeDeltaLevel.SLIGHTLY_AHEAD ) ), image.getRGB( RAIL_LEFT + 50, gasMidY ) & 0xFFFFFF );

        // the bank lane's segment, then one per window: two in the green segment
        assertEquals( Arrays.asList( "bank", "even", "ahead 1", "ahead 2", "far behind", "gas" ), tooltips );
        assertEquals( new Rectangle( RAIL_LEFT + 100, laneY - 4, 50, 16 ), bounds.get( 2 ) );
        assertEquals( new Rectangle( RAIL_LEFT + 150, laneY - 4, 50, 16 ), bounds.get( 3 ) );
    }

    @Test
    public void theDarkThemeKeepsTheHues() {
        for ( final IncomeDeltaLevel level : IncomeDeltaLevel.values() )
            if ( level.isFilled() )
                assertEquals( LarvaPalette.LIGHT.incomeDeltaColor( level ), LarvaPalette.DARK.incomeDeltaColor( level ) );
        assertEquals( LarvaPalette.DARK.rail, LarvaPalette.DARK.incomeDeltaColor( IncomeDeltaLevel.EVEN ) );
    }

    private static LarvaIncomeDeltaLanesModel model() {
        final LarvaIncomeDeltaLanesModel.Lane minerals = new LarvaIncomeDeltaLanesModel.Lane( ResourceKind.MINERALS, "Minerals income difference",
                Arrays.asList( segment( 0L, 30000L, IncomeDeltaLevel.EVEN, hover( 0L, 30000L, "even" ) ),
                        segment( 30000L, 60000L, IncomeDeltaLevel.AHEAD, hover( 30000L, 45000L, "ahead 1" ), hover( 45000L, 60000L, "ahead 2" ) ),
                        segment( 60000L, 90000L, IncomeDeltaLevel.FAR_BEHIND, hover( 60000L, 90000L, "far behind" ) ) ) );
        final LarvaIncomeDeltaLanesModel.Lane gas = new LarvaIncomeDeltaLanesModel.Lane( ResourceKind.GAS, "Gas income difference",
                Collections.singletonList( segment( 0L, 90000L, IncomeDeltaLevel.SLIGHTLY_AHEAD, hover( 0L, 90000L, "gas" ) ) ) );
        return new LarvaIncomeDeltaLanesModel( "A", "B", Arrays.asList( minerals, gas ) );
    }

    private static LarvaIncomeDeltaLanesModel.Segment segment( final long start, final long end, final IncomeDeltaLevel level,
            final LarvaIncomeDeltaLanesModel.Hover... hovers ) {
        return new LarvaIncomeDeltaLanesModel.Segment( start, end, level, Arrays.asList( hovers ) );
    }

    private static LarvaIncomeDeltaLanesModel.Hover hover( final long start, final long end, final String tooltip ) {
        return new LarvaIncomeDeltaLanesModel.Hover( start, end, tooltip );
    }

    private static BufferedImage image() {
        final BufferedImage image = new BufferedImage( 700, 120, BufferedImage.TYPE_INT_RGB );
        final Graphics2D g = image.createGraphics();
        g.setColor( Color.WHITE );
        g.fillRect( 0, 0, image.getWidth(), image.getHeight() );
        g.dispose();
        return image;
    }

    private static int rgb( final Color color ) {
        return color.getRGB() & 0xFFFFFF;
    }
}
