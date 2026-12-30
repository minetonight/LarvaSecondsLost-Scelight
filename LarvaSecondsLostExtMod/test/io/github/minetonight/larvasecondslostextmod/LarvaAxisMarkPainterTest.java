package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.Test;

/** Epic 33, S03: ticks in their group's color, labels below, a hotspot with the full name. */
public class LarvaAxisMarkPainterTest {

    private static final long LENGTH_MS = 600000L;

    @Test
    public void eachGroupsTickHasItsColorAndItsLabelTellsTheFullName() {
        final BufferedImage image = new BufferedImage( 1000, 120, BufferedImage.TYPE_INT_RGB );
        final Graphics2D g = image.createGraphics();
        g.setFont( new Font( Font.SANS_SERIF, Font.PLAIN, 12 ) );
        final FontMetrics fm = g.getFontMetrics();
        final LarvaAxisMarkPainter painter = new LarvaAxisMarkPainter();
        painter.setPalette( LarvaPalette.DARK );
        final List< LarvaAxisMark > marks = Arrays.asList(
                new LarvaAxisMark( LarvaGameClock.secondsToLoops( 120 ), LarvaAxisMark.Group.PHASE, "MG", "Mid game (MG) from 2:00" ),
                new LarvaAxisMark( LarvaGameClock.secondsToLoops( 240 ), LarvaAxisMark.Group.WORKERS, "\u00d744", "44 drones at 4:00" ),
                new LarvaAxisMark( LarvaGameClock.secondsToLoops( 360 ), LarvaAxisMark.Group.SUPPLY, "100", "100 supply at 6:00" ),
                new LarvaAxisMark( LarvaGameClock.secondsToLoops( 480 ), LarvaAxisMark.Group.QUEENS, "4\u00d7Q", "4 queens at 8:00" ) );
        final List< String > tooltips = new ArrayList<>();
        final List< Rectangle > bounds = new ArrayList<>();
        final int axisY = 20;
        painter.paint( g, fm, marks, 100, 800, LENGTH_MS, "10:00", axisY, axisY + 16, new LarvaSupplyRailPainter.Hotspots() {
            @Override
            public void add( final Rectangle rectangle, final String tooltip ) {
                bounds.add( rectangle );
                tooltips.add( tooltip );
            }
        } );
        g.dispose();

        final int[] xs = { 260, 420, 580, 740 };
        final java.awt.Color[] colors = { LarvaPalette.DARK.axisPhase, LarvaPalette.DARK.axisWorkers, LarvaPalette.DARK.axisSupply,
                LarvaPalette.DARK.axisQueens };
        for ( int i = 0; i < xs.length; i++ )
            assertEquals( "tick " + i, colors[ i ].getRGB() & 0xFFFFFF, image.getRGB( xs[ i ], axisY - 3 ) & 0xFFFFFF );
        assertEquals( "a label and a tick hotspot per mark", 8, tooltips.size() );
        assertEquals( "<html>44 drones at 4:00</html>", tooltips.get( 2 ) );
        assertTrue( "the label's hotspot is below the axis", bounds.get( 2 ).y > axisY );
        assertTrue( "the worker label is wider by the wrench", bounds.get( 2 ).width > fm.stringWidth( "\u00d744" ) );
        assertEquals( "apart, all in one row", 0, painter.extraRows( fm, marks, 100, 800, LENGTH_MS, "10:00" ) );
    }

    @Test
    public void closeMarksAddRowsAndHeight() {
        final BufferedImage image = new BufferedImage( 10, 10, BufferedImage.TYPE_INT_RGB );
        final Graphics2D g = image.createGraphics();
        g.setFont( new Font( Font.SANS_SERIF, Font.PLAIN, 12 ) );
        final FontMetrics fm = g.getFontMetrics();
        g.dispose();
        final LarvaAxisMarkPainter painter = new LarvaAxisMarkPainter();
        final List< LarvaAxisMark > marks = Arrays.asList(
                new LarvaAxisMark( LarvaGameClock.secondsToLoops( 300 ), LarvaAxisMark.Group.PHASE, "MG", "" ),
                new LarvaAxisMark( LarvaGameClock.secondsToLoops( 301 ), LarvaAxisMark.Group.SUPPLY, "100", "" ) );
        assertEquals( 1, painter.extraRows( fm, marks, 100, 800, LENGTH_MS, "10:00" ) );
        assertEquals( LarvaAxisMarkPainter.ROW_STEP, painter.extraHeight( fm, marks, 100, 800, LENGTH_MS, "10:00" ) );
        assertEquals( 0, painter.extraHeight( fm, new ArrayList< LarvaAxisMark >(), 100, 800, LENGTH_MS, "10:00" ) );
    }
}
