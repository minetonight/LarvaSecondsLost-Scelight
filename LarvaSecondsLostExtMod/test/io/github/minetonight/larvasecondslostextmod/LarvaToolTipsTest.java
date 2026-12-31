package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.MouseEvent;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToolTip;

import org.junit.Test;

/** Epic 34: one tooltip look and place for the replay and multi pages. */
public class LarvaToolTipsTest {

    private static final LarvaTextScale BIGGER = LarvaTextScale.of( 1.5f );

    @Test
    public void theLightThemeKeepsTheLookAndFeelsTooltipAtThePagesFontSize() {
        final JLabel owner = new JLabel( "x" );
        final JToolTip plain = new JToolTip();
        final float size = plain.getFont().getSize2D();
        final JToolTip tip = LarvaToolTips.create( owner, plain, LarvaPalette.LIGHT, BIGGER );
        assertSame( plain, tip );
        assertEquals( size * 1.5f, tip.getFont().getSize2D(), 0.01f );
    }

    @Test
    public void theDarkThemePaintsThePalettesColors() {
        final JLabel owner = new JLabel( "x" );
        final JToolTip plain = new JToolTip();
        final float size = plain.getFont().getSize2D();
        final JToolTip tip = LarvaToolTips.create( owner, plain, LarvaPalette.DARK, BIGGER );
        assertTrue( tip instanceof LarvaToolTips.OwnBackgroundToolTip );
        assertEquals( LarvaPalette.DARK.tooltipBackground, tip.getBackground() );
        assertEquals( LarvaPalette.DARK.tooltipText, tip.getForeground() );
        assertSame( owner, tip.getComponent() );
        assertEquals( size * 1.5f, tip.getFont().getSize2D(), 0.01f );
    }

    @Test
    public void theTooltipOpensAboveTheAreaAndKeepsItsXWhileItsTextStays() {
        final JLabel owner = new JLabel( "x" );
        final LarvaToolTips.Anchor anchor = new LarvaToolTips.Anchor();
        final Rectangle area = new Rectangle( 0, 40, 200, 20 );
        final JToolTip probe = owner.createToolTip();
        probe.setTipText( "<html>like Diamond</html>" );
        final int height = probe.getPreferredSize().height;

        final Point first = anchor.above( owner, move( owner, 30, 50 ), "<html>like Diamond</html>", area );
        assertEquals( new Point( 30, 40 - height - LarvaToolTips.GAP ), first );
        assertEquals( "the same text stays put", first, anchor.above( owner, move( owner, 90, 55 ), "<html>like Diamond</html>", area ) );
        assertEquals( "a new text starts at the mouse", 90, anchor.above( owner, move( owner, 90, 55 ), "<html>like GM</html>", area ).x );
    }

    @Test
    public void noTextNoPlace() {
        final JLabel owner = new JLabel( "x" );
        assertNull( new LarvaToolTips.Anchor().above( owner, move( owner, 1, 1 ), null, new Rectangle( 0, 0, 5, 5 ) ) );
    }

    @Test
    public void aDarkTablesRankTooltipIsDarkAndAboveItsCell() {
        final LarvaTableComp table = new LarvaTableComp( new LarvaTableViewModel( null, "Metric", new String[] { "Early game" },
                new String[] { "larva gen ranking" }, new String[][] { { "like GM" } } )
                        .withCellTooltips( new String[][] { { "At 4,000 MMR. Better than 80 %." } } ) );
        table.setFont( new JLabel().getFont() );
        table.setPalette( LarvaPalette.DARK );
        table.setSize( table.getPreferredSize() );
        final Rectangle cell = cellWithTooltip( table );
        final MouseEvent event = move( table, cell.x + 3, cell.y + cell.height / 2 );

        assertTrue( table.getToolTipText( event ).contains( "Better than 80 %." ) );
        assertEquals( LarvaPalette.DARK.tooltipBackground, table.createToolTip().getBackground() );
        final Point location = table.getToolTipLocation( event );
        assertNotNull( location );
        assertTrue( "above the cell: " + location + " cell " + cell, location.y < cell.y );
        assertNull( "no tooltip outside the cells", table.getToolTipLocation( move( table, 1, 1 ) ) );
    }

    @Test
    public void aLabelOutsideAPageKeepsSwingsTooltipButOpensAboveItself() {
        final LarvaToolTipLabel label = new LarvaToolTipLabel( "3,132 MMR:" );
        label.setToolTipText( "hint" );
        label.setSize( 80, 20 );
        final JPanel holder = new JPanel();
        holder.add( label );
        assertTrue( !( label.createToolTip() instanceof LarvaToolTips.OwnBackgroundToolTip ) );
        assertTrue( label.getToolTipLocation( move( label, 10, 10 ) ).y < 0 );
    }

    /** @return the bounds of the first cell with a tooltip, found by probing the table */
    private static Rectangle cellWithTooltip( final LarvaTableComp table ) {
        for ( int y = 0; y < table.getHeight(); y++ )
            for ( int x = 0; x < table.getWidth(); x++ )
                if ( table.getToolTipText( move( table, x, y ) ) != null ) {
                    int bottom = y;
                    while ( bottom + 1 < table.getHeight() && table.getToolTipText( move( table, x, bottom + 1 ) ) != null )
                        bottom++;
                    return new Rectangle( x, y, 1, bottom - y + 1 );
                }
        throw new AssertionError( "no cell with a tooltip" );
    }

    private static MouseEvent move( final java.awt.Component c, final int x, final int y ) {
        return new MouseEvent( c, MouseEvent.MOUSE_MOVED, 0L, 0, x, y, 0, false );
    }
}
