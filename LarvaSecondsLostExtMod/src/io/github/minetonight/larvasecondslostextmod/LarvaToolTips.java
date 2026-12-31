package io.github.minetonight.larvasecondslostextmod;

import java.awt.Graphics;
import java.awt.GraphicsConfiguration;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.MouseEvent;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JToolTip;
import javax.swing.SwingUtilities;

/**
 * One tooltip for the replay and multi pages (Epic 34): its look ({@link #create}) and its place above what it describes
 * ({@link Anchor}). Before 5.0.1 only the replay page's timeline had both; the multi page's tables and the replay page's labels and
 * boxes showed Swing's plain tooltip, light in the dark theme and below the cursor. EDT only.
 */
final class LarvaToolTips {

    /** Space between a tooltip's bottom and the top of the area it describes. */
    static final int GAP = 4;

    private LarvaToolTips() {
    }

    /**
     * @param owner the component the tooltip belongs to
     * @param lookAndFeelTip the owner's {@code super.createToolTip()}: the light theme keeps it
     * @param palette the page's palette
     * @param text the page's text scale
     * @return the tooltip in the palette's colors (the look and feel's in the light theme), its font at the page's scale
     */
    static JToolTip create( final JComponent owner, final JToolTip lookAndFeelTip, final LarvaPalette palette, final LarvaTextScale text ) {
        if ( palette == null || palette.tooltipBackground == null )
            return text.scaleFont( lookAndFeelTip );
        final JToolTip tip = text.scaleFont( new OwnBackgroundToolTip() );
        tip.setComponent( owner );
        tip.setOpaque( true );
        tip.setBackground( palette.tooltipBackground );
        tip.setForeground( palette.tooltipText );
        tip.setBorder( BorderFactory.createCompoundBorder( BorderFactory.createLineBorder( palette.contentBorder ),
                BorderFactory.createEmptyBorder( 2, 4, 2, 4 ) ) );
        return tip;
    }

    /**
     * The tooltip in the theme of the page holding the owner: for plain labels and boxes, which get no palette of their own.
     *
     * @param owner a component inside a bound Larva page
     * @param lookAndFeelTip the owner's {@code super.createToolTip()}
     * @return as {@link #create}; the look and feel's tooltip outside a bound page
     */
    static JToolTip createInPage( final JComponent owner, final JToolTip lookAndFeelTip ) {
        final LarvaThemeBinding binding = LarvaThemeBinding.of( owner );
        if ( binding == null )
            return lookAndFeelTip;
        return create( owner, lookAndFeelTip, binding.palette(), binding.textScale() );
    }

    /**
     * A tooltip that paints its own background (maintainer 2026-12-17: the dark tooltips were yellow with light text): Nimbus paints a
     * tooltip's background with its painter and ignores {@code setBackground}, so this one fills its background and lets the look and
     * feel draw the text only.
     */
    @SuppressWarnings( "serial" )
    static final class OwnBackgroundToolTip extends JToolTip {

        @Override
        protected void paintComponent( final Graphics g ) {
            g.setColor( getBackground() );
            g.fillRect( 0, 0, getWidth(), getHeight() );
            if ( ui != null ) {
                final Graphics text = g.create();
                try {
                    ui.paint( text, this );
                } finally {
                    text.dispose();
                }
            }
        }
    }

    /**
     * Places tooltips above the area under the cursor (maintainer 2026-12-16: below it, the cursor hid their first lines). The tooltip
     * keeps its x while its text stays the same, so it does not follow every pixel of the mouse; near the screen's top it opens below,
     * as Swing does. One per component.
     */
    static final class Anchor {

        /** The tooltip shown last and its anchor x: it stays put while the text stays the same. */
        private String text;

        private int x;

        /** The height of {@link #text}'s tooltip. */
        private int height;

        /**
         * @param owner the component whose {@code getToolTipLocation} asks
         * @param event the mouse event
         * @param tipText the tooltip text at the event; null for none
         * @param area what the tooltip describes, in the owner's coordinates; null for none
         * @return the tooltip's top left in the owner's coordinates; null to let Swing place it (no tooltip, or no room above)
         */
        Point above( final JComponent owner, final MouseEvent event, final String tipText, final Rectangle area ) {
            if ( tipText == null || area == null ) {
                text = null;
                return null;
            }
            if ( !tipText.equals( text ) ) {
                final JToolTip tip = owner.createToolTip();
                tip.setTipText( tipText );
                text = tipText;
                x = event.getX();
                height = tip.getPreferredSize().height;
            }
            final Point location = new Point( x, Math.min( area.y, event.getY() ) - height - GAP );
            final Point onScreen = new Point( location );
            if ( owner.isShowing() )
                SwingUtilities.convertPointToScreen( onScreen, owner );
            final GraphicsConfiguration screen = owner.getGraphicsConfiguration();
            if ( owner.isShowing() && screen != null && onScreen.y < screen.getBounds().y )
                return null;
            return location;
        }
    }
}
