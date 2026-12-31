package io.github.minetonight.larvasecondslostextmod;

import java.awt.Component;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.MouseEvent;

import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JToolTip;

/**
 * A combo box whose tooltip has the page's look and opens above the box (Epic 34): the league and tier boxes of the replay page. The
 * look and feel copies a box's tooltip to its arrow button, a plain button that would show Swing's own tooltip; this box keeps the
 * tooltip to itself. Outside a bound Larva page it is a plain combo box. EDT only.
 *
 * @param <E> the item type
 */
@SuppressWarnings( "serial" )
final class LarvaToolTipComboBox< E > extends JComboBox< E > {

    private final LarvaToolTips.Anchor tipAnchor = new LarvaToolTips.Anchor();

    LarvaToolTipComboBox( final E[] items ) {
        super( items );
    }

    @Override
    public void setToolTipText( final String text ) {
        super.setToolTipText( text );
        for ( final Component child : getComponents() )
            if ( child instanceof JComponent )
                ( (JComponent) child ).setToolTipText( null );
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
