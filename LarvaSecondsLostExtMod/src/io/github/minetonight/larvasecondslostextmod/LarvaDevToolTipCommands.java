package io.github.minetonight.larvasecondslostextmod;

import java.awt.Component;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JComponent;
import javax.swing.ToolTipManager;

/**
 * Dev command for the tooltips that stay open on the Larva pages (4.1).
 *
 * <ul>
 * <li>{@code tooltip-delay-probe <label>}: sends a mouse enter and exit to the timeline of that single-replay page ({@code Larva}: the
 * hub), then to Scelight's own page area, and reports Swing's dismiss delay after each event, the way a real mouse would change
 * it</li>
 * </ul>
 */
final class LarvaDevToolTipCommands {

    private final LarvaSecondsLostModule module;

    private LarvaDevToolTipCommands( final LarvaSecondsLostModule module ) {
        this.module = module;
    }

    static void registerAll( final LarvaDevCommandRegistry registry, final LarvaSecondsLostModule module ) {
        registry.register( new LarvaDevToolTipCommands( module ).probe() );
    }

    private LarvaDevCommand probe() {
        return new LarvaDevCommand() {
            @Override
            public String getName() {
                return "tooltip-delay-probe";
            }

            @Override
            public boolean runsOnEdt() {
                return true;
            }

            @Override
            public LarvaDevCommandResult execute( final List< String > args ) {
                if ( args.size() != 1 )
                    return LarvaDevCommandResult.fail( "usage: tooltip-delay-probe <label|Larva>" );
                final JComponent larva = larvaComponent( args.get( 0 ) );
                if ( larva == null || !larva.isShowing() )
                    return LarvaDevCommandResult.fail( "no shown page '" + args.get( 0 ) + "' (select it first)" );
                final Component scelight = module.services.getMainFrame().getMultiPageComp().asComponent();
                final List< String > lines = new ArrayList< String >();
                lines.add( "start: " + delay() );
                lines.add( "enter " + larva.getClass().getSimpleName() + " (inside a Larva page: " + LarvaStickyToolTips.isInsideRoot( larva ) + "): "
                        + send( larva, MouseEvent.MOUSE_ENTERED ) );
                lines.add( "exit it: " + send( larva, MouseEvent.MOUSE_EXITED ) );
                lines.add( "enter it again: " + send( larva, MouseEvent.MOUSE_ENTERED ) );
                lines.add( "enter Scelight's " + scelight.getClass().getSimpleName() + " (inside a Larva page: " + LarvaStickyToolTips.isInsideRoot( scelight )
                        + "): " + send( scelight, MouseEvent.MOUSE_ENTERED ) );
                lines.add( "exit it: " + send( scelight, MouseEvent.MOUSE_EXITED ) );
                return LarvaDevCommandResult.ok( "dismiss delay over the Larva page lifted to " + LarvaStickyToolTips.STAY_MS + " ms, elsewhere Scelight's setting",
                        lines );
            }
        };
    }

    private JComponent larvaComponent( final String label ) {
        if ( LarvaHubPage.DISPLAY_NAME.equals( label ) )
            return module.getHubComp();
        final LarvaSubPage page = module.getPageNavigator().findSubPage( label );
        final LarvaReplayPageController controller = page == null ? null : page.getReplayController();
        if ( controller == null || !( controller.getView() instanceof LarvaReplayPageComp ) )
            return null;
        return ( (LarvaReplayPageComp) controller.getView() ).getTimelinePreviewComp();
    }

    /** Dispatches like the AWT dispatcher does for a real mouse, so the AWT event listeners see it. */
    private static String send( final Component target, final int id ) {
        target.dispatchEvent( new MouseEvent( target, id, System.currentTimeMillis(), 0, 5, 5, 0, false ) );
        return delay();
    }

    private static String delay() {
        return ToolTipManager.sharedInstance().getDismissDelay() + " ms";
    }
}
