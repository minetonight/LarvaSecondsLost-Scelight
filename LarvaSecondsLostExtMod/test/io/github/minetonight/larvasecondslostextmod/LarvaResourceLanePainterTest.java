package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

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

/** Epic 24 (E24-S07): the resource lanes' height, label forms, colors and hotspots (headless BufferedImage graphics). */
public class LarvaResourceLanePainterTest {

    private static final LarvaRanking TOP_30_DIA = LarvaRanking.withLabel( "top 30% ", "dia", "" );

    private static final int RAIL_LEFT = 200;

    private static final int RAIL_WIDTH = 400;

    private static final long LENGTH_MS = 120000L;

    private static final int TOP = 20;

    @Test
    public void heightIsZeroWithoutLanesAndOneRowPerLane() {
        assertEquals( 0, LarvaResourceLanePainter.heightOf( null ) );
        assertEquals( 0, LarvaResourceLanePainter.heightOf( new LarvaResourceLanesModel( "A", Collections.< LarvaResourceLanesModel.Lane >emptyList() ) ) );
        final LarvaResourceLanesModel.Lane lane = lane( ResourceKind.GAS, null, LarvaRanking.NOT_AVAILABLE );
        assertEquals( LarvaResourceLanePainter.TOP_GAP + 3 * LarvaResourceLanePainter.ROW_STEP,
                LarvaResourceLanePainter.heightOf( new LarvaResourceLanesModel( "A", Arrays.asList( lane, lane, lane ) ) ) );
    }

    @Test
    public void theLabelDropsAvailableThenTheRankingThenTheSq() {
        final Graphics2D g = image().createGraphics();
        final FontMetrics fm = g.getFontMetrics();
        final FontMetrics bold = g.getFontMetrics( LarvaFonts.bold( g.getFont() ) );
        final LarvaResourceLanesModel.Lane lane = lane( ResourceKind.RESOURCES, Integer.valueOf( 85 ), TOP_30_DIA );
        final int rankingWidth = fm.stringWidth( "top 30% " ) + bold.stringWidth( "dia" );

        LarvaResourceLanePainter.Label label = LarvaResourceLanePainter.fit( fm, bold, lane, 1000 );
        assertEquals( "Resources available (85 SQ)", label.text );
        assertSame( TOP_30_DIA, label.ranking );

        final int shortWithRanking = fm.stringWidth( "Resources (85 SQ) " ) + rankingWidth;
        label = LarvaResourceLanePainter.fit( fm, bold, lane, shortWithRanking );
        assertEquals( "Resources (85 SQ)", label.text );
        assertSame( TOP_30_DIA, label.ranking );

        label = LarvaResourceLanePainter.fit( fm, bold, lane, fm.stringWidth( "Resources (85 SQ)" ) );
        assertEquals( "Resources (85 SQ)", label.text );
        assertNull( label.ranking );

        label = LarvaResourceLanePainter.fit( fm, bold, lane, 5 );
        assertEquals( "Resources", label.text );
        assertNull( label.ranking );
        g.dispose();
    }

    @Test
    public void anUnrankedLaneShowsItsSqAndALaneWithoutSqItsTitle() {
        final Graphics2D g = image().createGraphics();
        final FontMetrics fm = g.getFontMetrics();
        final FontMetrics bold = g.getFontMetrics( LarvaFonts.bold( g.getFont() ) );
        LarvaResourceLanePainter.Label label = LarvaResourceLanePainter.fit( fm, bold, lane( ResourceKind.MINERALS, Integer.valueOf( 62 ),
                LarvaRanking.NOT_AVAILABLE ), 1000 );
        assertEquals( "Minerals available (62 SQ)", label.text );
        assertNull( label.ranking );
        label = LarvaResourceLanePainter.fit( fm, bold, lane( ResourceKind.GAS, null, LarvaRanking.NOT_AVAILABLE ), 1000 );
        assertEquals( "Gas available", label.text );
        assertNull( label.ranking );
        g.dispose();
    }

    /** The lowest level shows the track, every other level its color; the track ends with the last segment. */
    @Test
    public void filledSegmentsShowTheirLevelColorOverTheTrack() {
        final BufferedImage image = image();
        final Graphics2D g = image.createGraphics();
        final List< Rectangle > bounds = new ArrayList<>();
        final List< String > tooltips = new ArrayList<>();
        final LarvaResourceLanesModel model = new LarvaResourceLanesModel( "A", Collections.singletonList( lane( ResourceKind.MINERALS, null,
                LarvaRanking.NOT_AVAILABLE ) ) );
        final int height = new LarvaResourceLanePainter().paint( g, g.getFontMetrics(), model, 0, RAIL_LEFT, RAIL_WIDTH, TOP, LENGTH_MS,
                new LarvaResourceLanePainter.Hotspots() {
                    @Override
                    public void add( final Rectangle area, final String tooltip ) {
                        bounds.add( area );
                        tooltips.add( tooltip );
                    }
                } );
        g.dispose();
        assertEquals( LarvaResourceLanePainter.heightOf( model ), height );

        final int laneY = TOP + LarvaResourceLanePainter.TOP_GAP + ( LarvaResourceLanePainter.ROW_STEP - LarvaResourceLanePainter.LANE_HEIGHT ) / 2;
        final int midY = laneY + LarvaResourceLanePainter.LANE_HEIGHT / 2;
        // 0-30 s up to 300 (track), 30-60 s 601 to 900 (orange), 60-90 s over 10,000 (indigo); 400 px for 120 s
        assertEquals( rgb( LarvaPalette.LIGHT.lifetimeRail ), image.getRGB( RAIL_LEFT + 50, midY ) & 0xFFFFFF );
        assertEquals( rgb( LarvaPalette.LIGHT.resourceLevelColor( ResourceBankLevel.ORANGE ) ), image.getRGB( RAIL_LEFT + 150, midY ) & 0xFFFFFF );
        assertEquals( rgb( LarvaPalette.LIGHT.resourceLevelColor( ResourceBankLevel.INDIGO ) ), image.getRGB( RAIL_LEFT + 250, midY ) & 0xFFFFFF );
        assertEquals( rgb( LarvaPalette.LIGHT.outline ), image.getRGB( RAIL_LEFT + 200, midY ) & 0xFFFFFF ); // the border between two levels
        assertEquals( 0xFFFFFF, image.getRGB( RAIL_LEFT + 350, midY ) & 0xFFFFFF ); // after the last sample: nothing

        assertEquals( Arrays.asList( new Rectangle( RAIL_LEFT, laneY - 4, 100, 16 ), new Rectangle( RAIL_LEFT + 100, laneY - 4, 100, 16 ),
                new Rectangle( RAIL_LEFT + 200, laneY - 4, 100, 16 ) ), bounds );
        assertEquals( Arrays.asList( "low", "orange", "indigo" ), tooltips );
    }

    @Test
    public void noModelPaintsNothing() {
        final Graphics2D g = image().createGraphics();
        assertEquals( 0, new LarvaResourceLanePainter().paint( g, g.getFontMetrics(), null, 0, RAIL_LEFT, RAIL_WIDTH, TOP, LENGTH_MS, null ) );
        g.dispose();
    }

    private static LarvaResourceLanesModel.Lane lane( final ResourceKind kind, final Integer sq, final LarvaRanking ranking ) {
        final List< LarvaResourceLanesModel.Segment > segments = Arrays.asList(
                new LarvaResourceLanesModel.Segment( 0L, 30000L, ResourceBankLevel.EMPTY, "low" ),
                new LarvaResourceLanesModel.Segment( 30000L, 60000L, ResourceBankLevel.ORANGE, "orange" ),
                new LarvaResourceLanesModel.Segment( 60000L, 90000L, ResourceBankLevel.INDIGO, "indigo" ) );
        return new LarvaResourceLanesModel.Lane( kind, kind.getTitle() + " available", sq, ranking, segments );
    }

    private static BufferedImage image() {
        final BufferedImage image = new BufferedImage( 700, 80, BufferedImage.TYPE_INT_RGB );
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
