package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import org.junit.Test;

/** Clip culling of the rail shapes (E23-S24): a scroll step repaints a strip, and shapes outside it are not rasterized. */
public class LarvaRailStyleTest {

    private static final int WHITE = 0xFFFFFF;

    private static BufferedImage white() {
        final BufferedImage image = new BufferedImage( 100, 100, BufferedImage.TYPE_INT_RGB );
        final Graphics2D g = image.createGraphics();
        g.setColor( Color.WHITE );
        g.fillRect( 0, 0, 100, 100 );
        g.dispose();
        return image;
    }

    @Test
    public void withoutAClipNothingIsOutside() {
        final Graphics2D g = white().createGraphics();
        assertFalse( LarvaRailStyle.outsideClip( g, 500, 500, 10, 10 ) );
        g.dispose();
    }

    @Test
    public void aShapeIsOutsideOnlyWhenItAndItsEdgeMissTheClip() {
        final Graphics2D g = white().createGraphics();
        g.setClip( 0, 40, 100, 20 );
        assertTrue( LarvaRailStyle.outsideClip( g, 10, 70, 30, 16 ) );
        assertTrue( LarvaRailStyle.outsideClip( g, 10, 10, 30, 16 ) ); // ends at 26, its edge at 28
        assertFalse( LarvaRailStyle.outsideClip( g, 10, 30, 30, 16 ) ); // overlaps 40..46
        assertFalse( LarvaRailStyle.outsideClip( g, 10, 60, 30, 16 ) ); // its antialiased edge at 59 touches the clip
        g.dispose();
    }

    @Test
    public void aBarOutsideTheClipPaintsNothingAndInsideItPaints() {
        final BufferedImage image = white();
        final Graphics2D g = image.createGraphics();
        g.setClip( 0, 0, 100, 20 );
        LarvaRailStyle.paintBar( g, LarvaPalette.LIGHT, 10, 50, 40, 16, LarvaRailStyle.BAR_ARC, Color.RED );
        g.setClip( null );
        assertEquals( WHITE, image.getRGB( 30, 58 ) & WHITE );
        LarvaRailStyle.paintBar( g, LarvaPalette.LIGHT, 10, 50, 40, 16, LarvaRailStyle.BAR_ARC, Color.RED );
        assertNotEquals( WHITE, image.getRGB( 30, 58 ) & WHITE );
        g.dispose();
    }
}
