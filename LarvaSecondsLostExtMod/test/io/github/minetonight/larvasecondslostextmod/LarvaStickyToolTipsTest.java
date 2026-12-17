package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.awt.Component;
import java.awt.event.MouseEvent;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;

import org.junit.Before;
import org.junit.Test;

/** Tooltips of the Larva pages stay open (4.1): the dismiss delay is lifted over a marked page and given back elsewhere. */
public class LarvaStickyToolTipsTest {

    private static final int SCELIGHT_MS = 5000;

    /** Stands in for Swing's shared tooltip manager. */
    private static final class FakeDelay implements LarvaStickyToolTips.DismissDelay {
        int ms = SCELIGHT_MS;
        int writes;

        @Override
        public int get() {
            return ms;
        }

        @Override
        public void set( final int ms ) {
            this.ms = ms;
            writes++;
        }
    }

    private FakeDelay delay;
    private LarvaStickyToolTips tips;
    private JPanel page;
    private JTable insideTable;
    private JLabel outside;

    @Before
    public void setUp() {
        delay = new FakeDelay();
        tips = new LarvaStickyToolTips( delay, new StdErrLogger( false, false ) );
        page = LarvaStickyToolTips.markRoot( new JPanel() );
        final JPanel section = new JPanel();
        insideTable = new JTable( 2, 2 );
        section.add( insideTable );
        page.add( section );
        final JPanel scelight = new JPanel();
        outside = new JLabel( "Scelight" );
        scelight.add( outside );
        scelight.add( page );
    }

    private void event( final Component source, final int id ) {
        tips.eventDispatched( new MouseEvent( source, id, 0L, 0, 1, 1, 0, false ) );
    }

    @Test
    public void markRootReturnsTheComponentAndDescendantsAreInside() {
        assertTrue( LarvaStickyToolTips.isInsideRoot( page ) );
        assertTrue( LarvaStickyToolTips.isInsideRoot( insideTable ) );
        assertFalse( LarvaStickyToolTips.isInsideRoot( outside ) );
        assertFalse( LarvaStickyToolTips.isInsideRoot( outside.getParent() ) );
        assertFalse( LarvaStickyToolTips.isInsideRoot( null ) );
    }

    @Test
    public void enteringALarvaComponentLiftsAndLeavingGivesScelightsDelayBack() {
        event( insideTable, MouseEvent.MOUSE_ENTERED );
        assertEquals( LarvaStickyToolTips.STAY_MS, delay.ms );
        assertTrue( tips.isLifted() );
        event( insideTable, MouseEvent.MOUSE_EXITED );
        assertEquals( SCELIGHT_MS, delay.ms );
        assertFalse( tips.isLifted() );
    }

    /** Swing sends the exit of the old component before the enter of the new one. */
    @Test
    public void movingBetweenLarvaComponentsStaysLiftedAndScelightComponentsKeepTheSetting() {
        event( insideTable, MouseEvent.MOUSE_ENTERED );
        event( insideTable, MouseEvent.MOUSE_EXITED );
        event( page, MouseEvent.MOUSE_ENTERED );
        assertEquals( LarvaStickyToolTips.STAY_MS, delay.ms );
        event( page, MouseEvent.MOUSE_EXITED );
        event( outside, MouseEvent.MOUSE_ENTERED );
        assertEquals( SCELIGHT_MS, delay.ms );
        event( outside, MouseEvent.MOUSE_EXITED );
        assertEquals( SCELIGHT_MS, delay.ms );
    }

    /** A missed exit (the component was removed under the mouse) is healed by the next enter elsewhere. */
    @Test
    public void enteringAScelightComponentReleasesALeftOverLift() {
        event( insideTable, MouseEvent.MOUSE_ENTERED );
        event( outside, MouseEvent.MOUSE_ENTERED );
        assertEquals( SCELIGHT_MS, delay.ms );
    }

    @Test
    public void scelightsSettingChangedWhileLiftedWins() {
        event( insideTable, MouseEvent.MOUSE_ENTERED );
        delay.ms = 12000; // the player saves a new delay in Scelight's settings
        event( insideTable, MouseEvent.MOUSE_EXITED );
        assertEquals( 12000, delay.ms );
        event( insideTable, MouseEvent.MOUSE_ENTERED );
        event( insideTable, MouseEvent.MOUSE_EXITED );
        assertEquals( 12000, delay.ms );
    }

    /** If someone else made all tooltips stay, entering and leaving a Larva page does not undo it. */
    @Test
    public void someoneElsesLiftIsLeftAlone() {
        delay.ms = LarvaStickyToolTips.STAY_MS;
        event( insideTable, MouseEvent.MOUSE_ENTERED );
        event( insideTable, MouseEvent.MOUSE_EXITED );
        assertEquals( LarvaStickyToolTips.STAY_MS, delay.ms );
        assertEquals( 0, delay.writes );
    }

    @Test
    public void otherMouseEventsChangeNothing() {
        event( insideTable, MouseEvent.MOUSE_PRESSED );
        event( insideTable, MouseEvent.MOUSE_CLICKED );
        assertEquals( 0, delay.writes );
    }

    @Test
    public void uninstallGivesTheDelayBack() {
        tips.install();
        event( insideTable, MouseEvent.MOUSE_ENTERED );
        tips.uninstall();
        assertEquals( SCELIGHT_MS, delay.ms );
    }

    /** The real path: a dispatched event reaches the listener through AWT's event listeners. */
    @Test
    public void installedListenerSeesDispatchedEvents() {
        tips.install();
        try {
            insideTable.dispatchEvent( new MouseEvent( insideTable, MouseEvent.MOUSE_ENTERED, 0L, 0, 1, 1, 0, false ) );
            assertEquals( LarvaStickyToolTips.STAY_MS, delay.ms );
            insideTable.dispatchEvent( new MouseEvent( insideTable, MouseEvent.MOUSE_EXITED, 0L, 0, 1, 1, 0, false ) );
            assertEquals( SCELIGHT_MS, delay.ms );
        } finally {
            tips.uninstall();
        }
        insideTable.dispatchEvent( new MouseEvent( insideTable, MouseEvent.MOUSE_ENTERED, 0L, 0, 1, 1, 0, false ) );
        assertEquals( "no longer listening", SCELIGHT_MS, delay.ms );
    }

    @Test
    public void markRootAcceptsNull() {
        assertSame( null, LarvaStickyToolTips.markRoot( null ) );
    }
}
