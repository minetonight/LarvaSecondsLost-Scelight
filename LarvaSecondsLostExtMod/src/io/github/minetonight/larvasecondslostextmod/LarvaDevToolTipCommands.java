package io.github.minetonight.larvasecondslostextmod;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JComponent;
import javax.swing.JToolTip;
import javax.swing.SwingUtilities;
import javax.swing.ToolTipManager;

/**
 * Dev command for the tooltips that stay open on the Larva pages (4.1).
 *
 * <ul>
 * <li>{@code tooltip-delay-probe <label>}: sends a mouse enter and exit to the timeline of that single-replay page ({@code Larva}: the
 * hub), then to Scelight's own page area, and reports Swing's dismiss delay after each event, the way a real mouse would change
 * it</li>
 * <li>{@code tooltip-list <label|multi:index>}: the components of that replay or multi page that have a tooltip, with their class and bounds in
 * page coordinates (Epic 34)</li>
 * <li>{@code tooltip-at <label|multi:index> <x> <y>}: the tooltip at that point of the page, as Swing would show it: its text, class, background,
 * font size and where it opens relative to the point (Epic 34), without moving the mouse</li>
 * </ul>
 */
final class LarvaDevToolTipCommands {

    private final LarvaSecondsLostModule module;

    private LarvaDevToolTipCommands( final LarvaSecondsLostModule module ) {
        this.module = module;
    }

    static void registerAll( final LarvaDevCommandRegistry registry, final LarvaSecondsLostModule module ) {
        final LarvaDevToolTipCommands c = new LarvaDevToolTipCommands( module );
        registry.register( c.probe() );
        registry.register( c.list() );
        registry.register( c.at() );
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

    private LarvaDevCommand list() {
        return new EdtCommand( "tooltip-list" ) {
            @Override
            public LarvaDevCommandResult execute( final List< String > args ) {
                final JComponent page = args.size() == 1 ? pageComponent( args.get( 0 ) ) : null;
                if ( page == null )
                    return LarvaDevCommandResult.fail( "usage: tooltip-list <label> (an open replay or multi page)" );
                final List< String > lines = new ArrayList< String >();
                collect( page, page, lines );
                return LarvaDevCommandResult.ok( lines.size() + " components with a tooltip", lines );
            }
        };
    }

    private static void collect( final JComponent page, final Component c, final List< String > lines ) {
        if ( c instanceof JComponent && ( (JComponent) c ).getClientProperty( "ToolTipText" ) != null && c.isShowing() ) {
            final Rectangle r = SwingUtilities.convertRectangle( c.getParent(), c.getBounds(), page );
            lines.add( c.getClass().getSimpleName() + " at " + r.x + "," + r.y + " " + r.width + "x" + r.height );
        }
        if ( c instanceof Container )
            for ( final Component child : ( (Container) c ).getComponents() )
                collect( page, child, lines );
    }

    private LarvaDevCommand at() {
        return new EdtCommand( "tooltip-at" ) {
            @Override
            public LarvaDevCommandResult execute( final List< String > args ) {
                final JComponent page = args.size() == 3 ? pageComponent( args.get( 0 ) ) : null;
                if ( page == null )
                    return LarvaDevCommandResult.fail( "usage: tooltip-at <label> <x> <y> (an open replay or multi page)" );
                final int x;
                final int y;
                try {
                    x = Integer.parseInt( args.get( 1 ) );
                    y = Integer.parseInt( args.get( 2 ) );
                } catch ( final NumberFormatException e ) {
                    return LarvaDevCommandResult.fail( "usage: tooltip-at <label> <x> <y>" );
                }
                final Component deepest = SwingUtilities.getDeepestComponentAt( page, x, y );
                JComponent owner = null;
                for ( Component c = deepest; c != null && owner == null; c = c == page ? null : c.getParent() )
                    if ( c instanceof JComponent && ( (JComponent) c ).getClientProperty( "ToolTipText" ) != null )
                        owner = (JComponent) c;
                if ( owner == null )
                    return LarvaDevCommandResult.ok( "no tooltip at " + x + "," + y + " (" + ( deepest == null ? "nothing" : deepest.getClass().getSimpleName() ) + ")",
                            new ArrayList< String >() );
                final Point local = SwingUtilities.convertPoint( page, x, y, owner );
                final MouseEvent event = new MouseEvent( owner, MouseEvent.MOUSE_MOVED, System.currentTimeMillis(), 0, local.x, local.y, 0, false );
                final String text = owner.getToolTipText( event );
                final List< String > lines = new ArrayList< String >();
                lines.add( "text: " + text );
                if ( text != null ) {
                    final JToolTip tip = owner.createToolTip();
                    tip.setTipText( text );
                    final Color bg = tip.getBackground();
                    lines.add( "tooltip: " + tip.getClass().getSimpleName() + ", background " + ( bg == null ? "none" : String.format( "#%06x", bg.getRGB() & 0xffffff ) )
                            + ", font " + tip.getFont().getSize2D() + " pt, " + tip.getPreferredSize().width + "x" + tip.getPreferredSize().height );
                    final Point at = owner.getToolTipLocation( event );
                    lines.add( at == null ? "opens where Swing puts it (below the cursor)"
                            : "opens at dx=" + ( at.x - local.x ) + " dy=" + ( at.y - local.y ) + " from the point; its bottom "
                                    + ( local.y - ( at.y + tip.getPreferredSize().height ) ) + " px above the point" );
                }
                return LarvaDevCommandResult.ok( owner.getClass().getSimpleName() + " at " + x + "," + y, lines );
            }
        };
    }

    /** A multi page by its index, as the {@code multi-page-*} commands count them: its label has spaces. */
    private static final String MULTI_PREFIX = "multi:";

    private LarvaSubPage multiPage( final String index ) {
        final List< LarvaSubPage > pages = module.getPageNavigator().getSubPages( LarvaSubPageKind.MULTI_ANALYSIS );
        try {
            final int i = Integer.parseInt( index );
            return i >= 0 && i < pages.size() ? pages.get( i ) : null;
        } catch ( final NumberFormatException e ) {
            return null;
        }
    }

    /** @return the component of the replay page with that label, or of the multi page {@code multi:<index>}; null if there is none */
    private JComponent pageComponent( final String label ) {
        final LarvaSubPage page = label.startsWith( MULTI_PREFIX ) ? multiPage( label.substring( MULTI_PREFIX.length() ) )
                : module.getPageNavigator().findSubPage( label );
        if ( page == null )
            return null;
        final LarvaReplayPageController controller = page.getReplayController();
        if ( controller != null && controller.getView() instanceof JComponent )
            return (JComponent) controller.getView();
        final LarvaMultiAnalysisPageController multi = page.getMultiController();
        if ( multi != null && multi.getView() instanceof JComponent )
            return (JComponent) multi.getView();
        return null;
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

    private abstract static class EdtCommand implements LarvaDevCommand {

        private final String name;

        EdtCommand( final String name ) {
            this.name = name;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public boolean runsOnEdt() {
            return true;
        }
    }
}
