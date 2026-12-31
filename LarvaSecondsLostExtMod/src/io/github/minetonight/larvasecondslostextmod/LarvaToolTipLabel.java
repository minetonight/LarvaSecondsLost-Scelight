package io.github.minetonight.larvasecondslostextmod;

import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.MouseEvent;

import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JToolTip;

/**
 * A label whose tooltip has the page's look and opens above the label (Epic 34), as the timeline's do: the replay page's header line
 * and league labels. Outside a bound Larva page it is a plain label. EDT only.
 */
@SuppressWarnings( "serial" )
final class LarvaToolTipLabel extends JLabel {

    private final LarvaToolTips.Anchor tipAnchor = new LarvaToolTips.Anchor();

    LarvaToolTipLabel( final String text ) {
        super( text );
    }

    LarvaToolTipLabel( final String text, final Icon icon, final int horizontalAlignment ) {
        super( text, icon, horizontalAlignment );
    }

    @Override
    public JToolTip createToolTip() {
        return LarvaToolTips.createInPage( this, super.createToolTip() );
    }

    @Override
    public Point getToolTipLocation( final MouseEvent event ) {
        return tipAnchor.above( this, event, getToolTipText( event ), new Rectangle( 0, 0, getWidth(), getHeight() ) );
    }
}
