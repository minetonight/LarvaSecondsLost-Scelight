package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import javax.swing.JToolTip;
import javax.swing.LookAndFeel;
import javax.swing.UIManager;

import org.junit.Test;

/**
 * Maintainer 2026-12-17: the dark timeline tooltips were yellow with light text. Nimbus (Scelight's look and feel) paints a tooltip's
 * background with its painter and ignores {@code setBackground}; {@link LarvaTimelinePreviewComp.OwnBackgroundToolTip} paints its own.
 */
public class LarvaDarkToolTipTest {

    private static final Color BACKGROUND = LarvaPalette.DARK.tooltipBackground;

    @Test
    public void underNimbusTheDarkTooltipIsDark() throws Exception {
        final LookAndFeel old = UIManager.getLookAndFeel();
        UIManager.setLookAndFeel( "javax.swing.plaf.nimbus.NimbusLookAndFeel" );
        try {
            final Color plain = middleRightPixel( new JToolTip() );
            assertTrue( "Nimbus ignores the background (else this test proves nothing): " + plain, !plain.equals( BACKGROUND ) );
            assertEquals( BACKGROUND, middleRightPixel( new LarvaTimelinePreviewComp.OwnBackgroundToolTip() ) );
        } finally {
            UIManager.setLookAndFeel( old );
        }
    }

    /** @return the pixel inside the border, right of the text, of the tooltip painted in the dark colors */
    private static Color middleRightPixel( final JToolTip tip ) {
        tip.setOpaque( true );
        tip.setBackground( BACKGROUND );
        tip.setForeground( LarvaPalette.DARK.tooltipText );
        tip.setTipText( "<html><b>Supply</b> 44/52</html>" );
        tip.setSize( tip.getPreferredSize().width + 40, tip.getPreferredSize().height );
        final BufferedImage image = new BufferedImage( tip.getWidth(), tip.getHeight(), BufferedImage.TYPE_INT_RGB );
        final Graphics2D g = image.createGraphics();
        try {
            tip.paint( g );
        } finally {
            g.dispose();
        }
        return new Color( image.getRGB( tip.getWidth() - 10, tip.getHeight() / 2 ) );
    }
}
