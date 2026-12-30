package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

import java.awt.BorderLayout;
import java.awt.Font;
import java.lang.reflect.InvocationTargetException;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import org.junit.Test;

/** Epic 31 (S03, S04): the font size choice on the Swing and painted parts of a page; Scelight's size restores the 4.6 page. */
public class LarvaTextApplierTest {

    private static void onEdt( final Runnable r ) throws InterruptedException, InvocationTargetException {
        SwingUtilities.invokeAndWait( r );
    }

    @Test
    public void everyPartScalesFromItsOwnFontAndScelightsSizeRestoresIt() throws Exception {
        onEdt( new Runnable() {
            @Override
            public void run() {
                final JPanel page = new JPanel( new BorderLayout() );
                page.setFont( new Font( Font.SANS_SERIF, Font.PLAIN, 12 ) );
                final JLabel label = new JLabel( "text" );
                label.setFont( new Font( Font.SANS_SERIF, Font.PLAIN, 12 ) );
                final JLabel heading = new JLabel( "Player" );
                heading.setFont( new Font( Font.SANS_SERIF, Font.BOLD, 15 ) );
                final LarvaTableComp table = new LarvaTableComp( null );
                final LarvaTimelinePreviewComp timeline = new LarvaTimelinePreviewComp();
                timeline.setFont( new Font( Font.SANS_SERIF, Font.PLAIN, 12 ) );
                page.add( label, BorderLayout.NORTH );
                page.add( heading, BorderLayout.WEST );
                page.add( table, BorderLayout.EAST );
                page.add( timeline, BorderLayout.CENTER );

                LarvaTextApplier.apply( page, 1.5f );
                LarvaTextApplier.apply( page, 1.5f ); // twice: not 2.25
                assertEquals( 18f, label.getFont().getSize2D(), 0.01f );
                assertEquals( "a heading stays larger", 22.5f, heading.getFont().getSize2D(), 0.01f );
                assertEquals( Font.BOLD, heading.getFont().getStyle() );
                assertEquals( "the table shows the page's font", 18f, table.getFont().getSize2D(), 0.01f );
                assertEquals( 1.5f, table.getTextScale().factor, 0f );
                assertEquals( 18f, timeline.getFont().getSize2D(), 0.01f );
                assertEquals( 1.5f, timeline.getTextScale().factor, 0f );

                final JLabel later = new JLabel( "result" );
                later.setFont( new Font( Font.SANS_SERIF, Font.PLAIN, 12 ) );
                page.add( later, BorderLayout.SOUTH );
                LarvaTextApplier.apply( page, 1.5f );
                assertEquals( "a part added later", 18f, later.getFont().getSize2D(), 0.01f );

                LarvaTextApplier.apply( page, 1f );
                assertEquals( 12f, label.getFont().getSize2D(), 0f );
                assertEquals( 15f, heading.getFont().getSize2D(), 0f );
                assertSame( LarvaTextScale.ONE, timeline.getTextScale() );
                assertSame( LarvaTextScale.ONE, table.getTextScale() );
            }
        } );
    }

    @Test
    public void tooltipsFollowTheSize() throws Exception {
        onEdt( new Runnable() {
            @Override
            public void run() {
                final LarvaTimelinePreviewComp timeline = new LarvaTimelinePreviewComp();
                final float plain = timeline.createToolTip().getFont().getSize2D();
                timeline.setTextScale( LarvaTextScale.of( 1.5f ) );
                assertEquals( plain * 1.5f, timeline.createToolTip().getFont().getSize2D(), 0.01f );
                timeline.setPalette( LarvaPalette.DARK );
                assertEquals( "the dark tooltip too", plain * 1.5f, timeline.createToolTip().getFont().getSize2D(), 0.01f );
            }
        } );
    }

    @Test
    public void tableRowsGrowWithTheText() {
        final LarvaTablePainter painter = new LarvaTablePainter();
        assertEquals( LarvaTablePainter.ROW_HEIGHT, painter.rowHeight() );
        painter.setTextScale( LarvaTextScale.of( 1.5f ) );
        assertEquals( 27, painter.rowHeight() );
        assertEquals( 30, painter.headerHeight() );
    }

    @Test
    public void railsStepsNeverShrinkBelowTheirRails() {
        final LarvaTextScale small = LarvaTextScale.of( 10f / 12f );
        assertEquals( 15, small.px( 18 ) );
        assertEquals( "a step holding rails keeps its 4.6 size", 24, small.atLeast( 24 ) );
        assertSame( LarvaTextScale.ONE, LarvaTextScale.of( 1f ) );
        assertSame( LarvaTextScale.ONE, LarvaTextScale.of( Float.NaN ) );
    }
}
