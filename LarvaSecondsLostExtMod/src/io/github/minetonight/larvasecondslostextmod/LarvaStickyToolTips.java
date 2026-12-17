package io.github.minetonight.larvasecondslostextmod;

import hu.scelightapibase.service.log.ILogger;

import java.awt.AWTEvent;
import java.awt.Component;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.event.AWTEventListener;
import java.awt.event.MouseEvent;

import javax.swing.JComponent;
import javax.swing.ToolTipManager;

/**
 * Keeps the tooltips of the Larva pages open while the mouse stays on them (version 4.1). Scelight's dismiss delay (Settings, user
 * interface, 5 s by default, at most 60 s) is one value for the whole application, so it is lifted only while the mouse is over a
 * component inside a Larva page and set back when the mouse leaves it: Scelight's own tooltips keep the player's setting.
 *
 * <p>Pages mark their root component with {@link #markRoot(JComponent)}. One AWT event listener sees every mouse enter and exit of
 * the application, so components a page creates later (the tables of a new analysis) are covered without registering them. The
 * listener only reads the component tree; it never consumes an event. If Scelight's setting changes while a Larva tooltip is
 * lifted, the new value wins.</p>
 *
 * <p>The delay is set before Swing shows the tooltip: AWT event listeners run before the component's own mouse listeners, and the
 * tooltip opens only after the initial delay. EDT only.</p>
 */
final class LarvaStickyToolTips implements AWTEventListener {

    /** Client property that marks the root component of a Larva page. */
    static final String ROOT_PROPERTY = "larva.stickyToolTips.root";

    /** Dismiss delay over a Larva page: the tooltip stays until the mouse leaves. */
    static final int STAY_MS = Integer.MAX_VALUE;

    /** The application-wide dismiss delay; a seam for tests. */
    interface DismissDelay {
        int get();

        void set( int ms );
    }

    /** Swing's shared tooltip manager, the one Scelight's setting writes to. */
    static final DismissDelay TOOL_TIP_MANAGER = new DismissDelay() {
        @Override
        public int get() {
            return ToolTipManager.sharedInstance().getDismissDelay();
        }

        @Override
        public void set( final int ms ) {
            ToolTipManager.sharedInstance().setDismissDelay( ms );
        }
    };

    private final DismissDelay delay;
    private final ILogger logger;
    /** Whether this class lifted the delay and owes the restore. */
    private boolean lifted;
    /** The delay to restore: Scelight's setting when it was lifted. */
    private int restoreMs;
    private boolean failureLogged;

    LarvaStickyToolTips( final DismissDelay delay, final ILogger logger ) {
        this.delay = delay;
        this.logger = logger;
    }

    /**
     * Marks the root component of a Larva page: tooltips inside it stay open.
     *
     * @return the same component
     */
    static < T extends JComponent > T markRoot( final T root ) {
        if ( root != null )
            root.putClientProperty( ROOT_PROPERTY, Boolean.TRUE );
        return root;
    }

    /** @return whether the component is inside (or is) a marked Larva page root of its window */
    static boolean isInsideRoot( final Component component ) {
        for ( Component c = component; c != null && !( c instanceof Window ); c = c.getParent() )
            if ( c instanceof JComponent && Boolean.TRUE.equals( ( (JComponent) c ).getClientProperty( ROOT_PROPERTY ) ) )
                return true;
        return false;
    }

    /** Starts listening to the application's mouse enter and exit events. */
    void install() {
        Toolkit.getDefaultToolkit().addAWTEventListener( this, AWTEvent.MOUSE_EVENT_MASK );
    }

    /** Stops listening and gives back Scelight's delay if it is lifted. EDT. */
    void uninstall() {
        Toolkit.getDefaultToolkit().removeAWTEventListener( this );
        release();
    }

    @Override
    public void eventDispatched( final AWTEvent event ) {
        try {
            if ( event.getID() == MouseEvent.MOUSE_ENTERED ) {
                if ( event.getSource() instanceof Component && isInsideRoot( (Component) event.getSource() ) )
                    lift();
                else
                    release();
            } else if ( event.getID() == MouseEvent.MOUSE_EXITED )
                release();
        } catch ( final RuntimeException e ) {
            // This listener runs inside every mouse event of Scelight: never let it break one, log the first failure only.
            if ( !failureLogged ) {
                failureLogged = true;
                logger.error( "[larva-tooltips] tooltip delay switch failed, Larva tooltips may close early", e );
            }
        }
    }

    /** Lifts the delay; a lift that is already on, or someone else's, is left alone. */
    void lift() {
        final int current = delay.get();
        if ( current == STAY_MS )
            return;
        restoreMs = current;
        delay.set( STAY_MS );
        lifted = true;
    }

    /** Sets Scelight's delay back if this class lifted it and nobody changed it since. */
    void release() {
        if ( !lifted )
            return;
        lifted = false;
        if ( delay.get() == STAY_MS )
            delay.set( restoreMs );
    }

    /** @return whether the delay is lifted by this class now */
    boolean isLifted() {
        return lifted;
    }
}
