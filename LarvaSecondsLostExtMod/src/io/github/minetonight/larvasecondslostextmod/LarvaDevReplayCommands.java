package io.github.minetonight.larvasecondslostextmod;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * E17-S06 dev commands for single-replay pages. They bypass only the file chooser and the mouse and call the same
 * methods as the buttons.
 *
 * <ul>
 * <li>{@code open-replay <path>}: opens a new page, or focuses the page of an already open replay</li>
 * <li>{@code analyze-latest}: the "Analyze Latest Replay" button; FAILs (without the info dialog) if no latest replay resolves</li>
 * <li>{@code refresh <label>}: the "Refresh Current Replay" button of that page</li>
 * <li>{@code page-text <label>}: state, header line and the timeline legend's text of that page (E23-S28)</li>
 * <li>{@code page-snapshot <label> <png> [width]}: paints the whole timeline of that page (not only the visible part) into a PNG
 * (Epic 21), and tells how long the paint took</li>
 * <li>{@code page-groups <label> expand|collapse}: expands or collapses every T/P production group of that page (E23-S15)</li>
 * <li>{@code page-gaps <label> <player> <gap> <phase>}: chooses what a player's gap histogram shows (Epic 29)</li>
 * <li>{@code page-lines <label> <m:ss|-> <m:ss|->}: sets or removes time line 1 and 2 of that page, as a left and a right click do
 * (Epic 31)</li>
 * <li>{@code page-press <label> <x> <y> left|right [ctrl]}: sends a mouse press and release at a point of that page's timeline, as a
 * click there (Epic 31: the time lines' mouse handling without a mouse)</li>
 * <li>{@code page-scroll <label> <y>}: scrolls that page's view to the y, as the scroll bar does (Epic 31: the time boxes follow the
 * visible top)</li>
 * <li>{@code page-marks <label>}: logs each player's axis ticks, their labels, times, label rows and tooltips (Epic 33)</li>
 * <li>{@code page-league <label> [<league> [<tier>]|hub]}: chooses the page's league and tier as its combos do, or makes the page follow
 * the hub again; logs the page's league, whether the combos show, and each player's level (Epic 27, S15)</li>
 * </ul>
 */
final class LarvaDevReplayCommands {

    private final LarvaSecondsLostModule module;

    private LarvaDevReplayCommands( final LarvaSecondsLostModule module ) {
        this.module = module;
    }

    static void registerAll( final LarvaDevCommandRegistry registry, final LarvaSecondsLostModule module ) {
        final LarvaDevReplayCommands c = new LarvaDevReplayCommands( module );
        registry.register( c.openReplay() );
        registry.register( c.analyzeLatest() );
        registry.register( c.refresh() );
        registry.register( c.pageText() );
        registry.register( c.pageSnapshot() );
        registry.register( c.pageGroups() );
        registry.register( c.pageGaps() );
        registry.register( c.pageLines() );
        registry.register( c.pageMarks() );
        registry.register( c.pagePress() );
        registry.register( c.pageScroll() );
        registry.register( c.pageLeague() );
    }

    private LarvaDevCommand pageScroll() {
        return new EdtCommand( "page-scroll" ) {
            @Override
            LarvaDevCommandResult run( final List< String > args ) {
                if ( args.size() != 2 )
                    return LarvaDevCommandResult.fail( "usage: page-scroll <label> <y>" );
                final LarvaReplayPageController controller = controllerOf( args.get( 0 ) );
                if ( controller == null || !( controller.getView() instanceof LarvaReplayPageComp ) )
                    return LarvaDevCommandResult.fail( "no shown single-replay page '" + args.get( 0 ) + "'" );
                final javax.swing.JViewport viewport = (javax.swing.JViewport) javax.swing.SwingUtilities.getAncestorOfClass(
                        javax.swing.JViewport.class, (java.awt.Component) controller.getView() );
                if ( viewport == null )
                    return LarvaDevCommandResult.fail( "the page is in no scroll view" );
                viewport.setViewPosition( new java.awt.Point( viewport.getViewPosition().x, Integer.parseInt( args.get( 1 ) ) ) );
                return LarvaDevCommandResult.ok( "view at y=" + viewport.getViewPosition().y + " of " + viewport.getView().getHeight() );
            }
        };
    }

    private LarvaDevCommand pagePress() {
        return new EdtCommand( "page-press" ) {
            @Override
            LarvaDevCommandResult run( final List< String > args ) {
                if ( args.size() < 4 || !( "left".equals( args.get( 3 ) ) || "right".equals( args.get( 3 ) ) ) )
                    return LarvaDevCommandResult.fail( "usage: page-press <label> <x> <y> left|right [ctrl]" );
                final LarvaReplayPageController controller = controllerOf( args.get( 0 ) );
                if ( controller == null || !( controller.getView() instanceof LarvaReplayPageComp ) )
                    return LarvaDevCommandResult.fail( "no shown single-replay page '" + args.get( 0 ) + "'" );
                final LarvaTimelinePreviewComp timeline = ( (LarvaReplayPageComp) controller.getView() ).getTimelinePreviewComp();
                final int x = Integer.parseInt( args.get( 1 ) );
                final int y = Integer.parseInt( args.get( 2 ) );
                final boolean left = "left".equals( args.get( 3 ) );
                final boolean ctrl = args.size() > 4 && "ctrl".equals( args.get( 4 ) );
                final int button = left ? java.awt.event.MouseEvent.BUTTON1 : java.awt.event.MouseEvent.BUTTON3;
                final int modifiers = ( left ? java.awt.event.InputEvent.BUTTON1_DOWN_MASK : java.awt.event.InputEvent.BUTTON3_DOWN_MASK )
                        | ( ctrl ? java.awt.event.InputEvent.CTRL_DOWN_MASK : 0 );
                final long when = System.currentTimeMillis();
                timeline.dispatchEvent( new java.awt.event.MouseEvent( timeline, java.awt.event.MouseEvent.MOUSE_PRESSED, when, modifiers, x, y, 1, !left,
                        button ) );
                timeline.dispatchEvent( new java.awt.event.MouseEvent( timeline, java.awt.event.MouseEvent.MOUSE_RELEASED, when, ctrl
                        ? java.awt.event.InputEvent.CTRL_DOWN_MASK : 0, x, y, 1, false, button ) );
                final LarvaTimeLines lines = timeline.getTimeLines();
                return LarvaDevCommandResult.ok( "lines " + text( lines.get( LarvaTimeLines.FIRST ) ) + " " + text( lines.get( LarvaTimeLines.SECOND ) )
                        + ( lines.spanText() == null ? "" : ", span " + lines.spanText() ) );
            }
        };
    }

    private LarvaDevCommand pageMarks() {
        return new EdtCommand( "page-marks" ) {
            @Override
            LarvaDevCommandResult run( final List< String > args ) {
                if ( args.size() != 1 )
                    return LarvaDevCommandResult.fail( "usage: page-marks <label>" );
                final LarvaReplayPageController controller = controllerOf( args.get( 0 ) );
                if ( controller == null || !( controller.getView() instanceof LarvaReplayPageComp ) )
                    return LarvaDevCommandResult.fail( "no shown single-replay page '" + args.get( 0 ) + "'" );
                final List< String > lines = ( (LarvaReplayPageComp) controller.getView() ).getTimelinePreviewComp().describeAxisMarks();
                return LarvaDevCommandResult.ok( "axis marks of " + args.get( 0 ), lines );
            }
        };
    }

    private LarvaDevCommand pageLines() {
        return new EdtCommand( "page-lines" ) {
            @Override
            LarvaDevCommandResult run( final List< String > args ) {
                if ( args.size() != 3 )
                    return LarvaDevCommandResult.fail( "usage: page-lines <label> <m:ss|-> <m:ss|->" );
                final LarvaReplayPageController controller = controllerOf( args.get( 0 ) );
                if ( controller == null || !( controller.getView() instanceof LarvaReplayPageComp ) )
                    return LarvaDevCommandResult.fail( "no shown single-replay page '" + args.get( 0 ) + "'" );
                final LarvaTimeLines lines = ( (LarvaReplayPageComp) controller.getView() ).getTimelinePreviewComp().getTimeLines();
                final Integer[] loops = new Integer[ 2 ];
                for ( int line = 0; line < 2; line++ ) {
                    final String time = args.get( line + 1 );
                    if ( "-".equals( time ) )
                        continue;
                    final String[] parts = time.split( ":" );
                    try {
                        if ( parts.length != 2 )
                            throw new NumberFormatException( time );
                        loops[ line ] = LarvaGameClock.secondsToLoops( Integer.parseInt( parts[ 0 ] ) * 60 + Double.parseDouble( parts[ 1 ] ) );
                    } catch ( final NumberFormatException e ) {
                        return LarvaDevCommandResult.fail( "not a time m:ss: " + time );
                    }
                }
                lines.set( LarvaTimeLines.FIRST, loops[ 0 ] );
                lines.set( LarvaTimeLines.SECOND, loops[ 1 ] );
                ( (LarvaReplayPageComp) controller.getView() ).getTimelinePreviewComp().repaint();
                return LarvaDevCommandResult.ok( "lines " + text( loops[ 0 ] ) + " " + text( loops[ 1 ] )
                        + ( lines.spanText() == null ? "" : ", span " + lines.spanText() ) );
            }
        };
    }

    private static String text( final Integer loop ) {
        return loop == null ? "-" : LarvaGameClock.format( loop );
    }

    private LarvaDevCommand pageGaps() {
        return new EdtCommand( "page-gaps" ) {
            @Override
            LarvaDevCommandResult run( final List< String > args ) {
                if ( args.size() != 4 )
                    return LarvaDevCommandResult.fail( "usage: page-gaps <label> <player> <LARVA|ARMY_PRODUCTION|MULE|CHRONO|WORKER_PRODUCTION> <ALL|EARLY|MID|LATE|END>" );
                final LarvaReplayPageController controller = controllerOf( args.get( 0 ) );
                if ( controller == null || !( controller.getView() instanceof LarvaReplayPageComp ) )
                    return LarvaDevCommandResult.fail( "no shown single-replay page '" + args.get( 0 ) + "'" );
                final io.github.minetonight.larvasecondslostextmod.gaps.GapKind kind;
                final LarvaGamePhase phase;
                try {
                    kind = io.github.minetonight.larvasecondslostextmod.gaps.GapKind.valueOf( args.get( 2 ) );
                    phase = "ALL".equals( args.get( 3 ) ) ? null : LarvaGamePhase.valueOf( args.get( 3 ) );
                } catch ( final IllegalArgumentException e ) {
                    return LarvaDevCommandResult.fail( "unknown gap or phase: " + args.get( 2 ) + " " + args.get( 3 ) );
                }
                final LarvaTimelinePreviewComp timeline = ( (LarvaReplayPageComp) controller.getView() ).getTimelinePreviewComp();
                if ( !timeline.getGapHistograms().select( args.get( 1 ), kind, phase ) )
                    return LarvaDevCommandResult.fail( "no " + kind + " histogram for player '" + args.get( 1 ) + "'" );
                timeline.repaint();
                return LarvaDevCommandResult.ok( "showing " + kind + " " + args.get( 3 ) + " for " + args.get( 1 ) );
            }
        };
    }

    private LarvaDevCommand pageSnapshot() {
        return new EdtCommand( "page-snapshot" ) {
            @Override
            LarvaDevCommandResult run( final List< String > args ) {
                if ( args.size() < 2 )
                    return LarvaDevCommandResult.fail( "usage: page-snapshot <label> <png> [width]" );
                final LarvaReplayPageController controller = controllerOf( args.get( 0 ) );
                if ( controller == null || !( controller.getView() instanceof LarvaReplayPageComp ) )
                    return LarvaDevCommandResult.fail( "no shown single-replay page '" + args.get( 0 ) + "'" );
                final LarvaTimelinePreviewComp timeline = ( (LarvaReplayPageComp) controller.getView() ).getTimelinePreviewComp();
                final int width = args.size() > 2 ? Integer.parseInt( args.get( 2 ) ) : Math.max( 800, timeline.getWidth() );
                final java.awt.Dimension oldSize = timeline.getSize();
                final int height = Math.max( 1, timeline.layOutForWidth( width ) );
                timeline.setSize( width, height );
                final java.awt.image.BufferedImage image = new java.awt.image.BufferedImage( width, height, java.awt.image.BufferedImage.TYPE_INT_RGB );
                final java.awt.Graphics2D g = image.createGraphics();
                final long paintStart = System.nanoTime();
                long paintMs;
                try {
                    timeline.paint( g );
                } finally {
                    paintMs = ( System.nanoTime() - paintStart ) / 1_000_000L;
                    g.dispose();
                    timeline.layOutForWidth( oldSize.width );
                    timeline.setSize( oldSize );
                }
                try {
                    javax.imageio.ImageIO.write( image, "png", new java.io.File( args.get( 1 ) ) );
                } catch ( final java.io.IOException e ) {
                    return LarvaDevCommandResult.fail( "cannot write " + args.get( 1 ) + ": " + e.getMessage() );
                }
                return LarvaDevCommandResult.ok( "wrote " + args.get( 1 ) + " " + width + "x" + height + " painted in " + paintMs + " ms" );
            }
        };
    }

    private LarvaDevCommand pageGroups() {
        return new EdtCommand( "page-groups" ) {
            @Override
            LarvaDevCommandResult run( final List< String > args ) {
                if ( args.size() != 2 || !"expand".equals( args.get( 1 ) ) && !"collapse".equals( args.get( 1 ) ) )
                    return LarvaDevCommandResult.fail( "usage: page-groups <label> expand|collapse" );
                final LarvaReplayPageController controller = controllerOf( args.get( 0 ) );
                if ( controller == null || !( controller.getView() instanceof LarvaReplayPageComp ) )
                    return LarvaDevCommandResult.fail( "no shown single-replay page '" + args.get( 0 ) + "'" );
                final int groups = ( (LarvaReplayPageComp) controller.getView() ).getTimelinePreviewComp().setAllGroupsExpanded( "expand".equals( args.get( 1 ) ) );
                return LarvaDevCommandResult.ok( ( "expand".equals( args.get( 1 ) ) ? "expanded " : "collapsed " ) + groups + " groups" );
            }
        };
    }

    private LarvaDevCommand openReplay() {
        return new EdtCommand( "open-replay" ) {
            @Override
            LarvaDevCommandResult run( final List< String > args ) {
                if ( args.size() != 1 )
                    return LarvaDevCommandResult.fail( "usage: open-replay <path>" );
                final Path file = Paths.get( args.get( 0 ) );
                if ( !Files.isRegularFile( file ) )
                    return LarvaDevCommandResult.fail( "not a file: " + file );
                final boolean alreadyOpen = module.getPageNavigator().findSingleReplayPage( file ) != null;
                return describeOpen( module.getHubActions().openChosenReplay( file ), alreadyOpen );
            }
        };
    }

    private LarvaDevCommand analyzeLatest() {
        return new EdtCommand( "analyze-latest" ) {
            @Override
            LarvaDevCommandResult run( final List< String > args ) {
                final Path file = module.resolveLatestReplayPath();
                if ( file == null )
                    return LarvaDevCommandResult.fail( "no latest replay resolvable (the button shows an info message and creates no page)" );
                final boolean alreadyOpen = module.getPageNavigator().findSingleReplayPage( file ) != null;
                return describeOpen( module.getHubActions().openLatestReplay( file ), alreadyOpen );
            }
        };
    }

    private LarvaDevCommandResult describeOpen( final LarvaReplayPageController controller, final boolean alreadyOpen ) {
        if ( controller == null )
            return LarvaDevCommandResult.fail( "page not opened (navigator not ready)" );
        final LarvaSubPage page = module.getPageNavigator().findSingleReplayPage( controller.getReplayFile() );
        return LarvaDevCommandResult.ok( ( alreadyOpen ? "focused existing page" : "opened new page" ) + " '" + ( page == null ? "?" : page.getDisplayName() )
                + "' state=" + controller.getState() + " replay=" + controller.getReplayFile() );
    }

    private LarvaDevCommand refresh() {
        return new EdtCommand( "refresh" ) {
            @Override
            LarvaDevCommandResult run( final List< String > args ) {
                if ( args.size() != 1 )
                    return LarvaDevCommandResult.fail( "usage: refresh <label>" );
                final LarvaReplayPageController controller = controllerOf( args.get( 0 ) );
                if ( controller == null )
                    return LarvaDevCommandResult.fail( "no single-replay page '" + args.get( 0 ) + "'" );
                controller.requestAnalysis( LarvaModuleHubActions.SOURCE_REFRESH );
                return LarvaDevCommandResult.ok( "refresh requested for '" + args.get( 0 ) + "' state=" + controller.getState() );
            }
        };
    }

    private LarvaDevCommand pageText() {
        return new EdtCommand( "page-text" ) {
            @Override
            LarvaDevCommandResult run( final List< String > args ) {
                if ( args.size() != 1 )
                    return LarvaDevCommandResult.fail( "usage: page-text <label>" );
                final LarvaReplayPageController controller = controllerOf( args.get( 0 ) );
                if ( controller == null )
                    return LarvaDevCommandResult.fail( "no single-replay page '" + args.get( 0 ) + "'" );
                final LarvaReplayPageView view = controller.getView();
                if ( !( view instanceof LarvaReplayPageComp ) )
                    return LarvaDevCommandResult.fail( "page component not created yet (select the page first); state=" + controller.getState() );
                final LarvaReplayPageComp comp = (LarvaReplayPageComp) view;
                final List< String > lines = new ArrayList< String >();
                lines.add( "header: " + comp.getStatusText() );
                lines.add( "legend icons: " + comp.getLegendRaces() );
                for ( final LarvaRace race : comp.getLegendRaces() )
                    lines.add( "legend " + LarvaTimelineLegend.labelOf( race ).toLowerCase( java.util.Locale.ROOT ) + ": "
                            + LarvaTimelineLegend.text( module.getLegendContent( race ) ) );
                return LarvaDevCommandResult.ok( "state=" + controller.getState() + " replay=" + controller.getReplayFile() + " lines=" + lines.size(), lines );
            }
        };
    }

    private LarvaDevCommand pageLeague() {
        return new EdtCommand( "page-league" ) {
            @Override
            LarvaDevCommandResult run( final List< String > args ) {
                if ( args.isEmpty() )
                    return LarvaDevCommandResult.fail( "usage: page-league <label> [bronze..master 1-3 | gm | pro | hub]" );
                final LarvaReplayPageController controller = controllerOf( args.get( 0 ) );
                if ( controller == null || !( controller.getView() instanceof LarvaReplayPageComp ) )
                    return LarvaDevCommandResult.fail( "no shown single-replay page '" + args.get( 0 ) + "'" );
                final LarvaPageLeagueBar bar = ( (LarvaReplayPageComp) controller.getView() ).getLeagueBar();
                final List< String > choice = args.subList( 1, args.size() );
                if ( choice.size() == 1 && "hub".equals( choice.get( 0 ) ) ) {
                    controller.choosePageLeague( null );
                } else if ( !choice.isEmpty() ) {
                    final LarvaLeagueTier tier = LarvaDevHubCommands.parseLeague( choice );
                    if ( tier == null )
                        return LarvaDevCommandResult.fail( "usage: page-league <label> [bronze..master 1-3 | gm | pro | hub]" );
                    bar.getPicker().setChoice( tier ); // the combos show it, then the page re-rates as after a pick
                    controller.choosePageLeague( tier );
                }
                final LarvaReplayPageSummary summary = controller.getSummary();
                final LarvaAnalysisReport report = summary == null ? null : summary.getLarvaAnalysisReport();
                final List< String > lines = new ArrayList< String >();
                if ( report != null )
                    for ( final String player : report.getRaceByPlayerName().keySet() ) {
                        final LarvaRater rater = report.getRater( player );
                        lines.add( player + ": " + ( !rater.isRanked() ? "not ranked" : rater.hasLevel() ? rater.getDescription() : "level only" ) );
                    }
                return LarvaDevCommandResult.ok( "page=" + controller.getPageLeague() + " hub=" + LarvaHubLeague.get() + " combos="
                        + ( bar.isVisible() ? "shown '" + bar.getPicker().getChoice() + "'" + ( bar.getPicker().isLocked() ? " locked" : "" ) : "hidden" ), lines );
            }
        };
    }

    private LarvaReplayPageController controllerOf( final String label ) {
        final LarvaSubPage page = module.getPageNavigator().findSubPage( label );
        return page == null ? null : page.getReplayController();
    }

    private abstract static class EdtCommand implements LarvaDevCommand {
        private final String name;

        EdtCommand( final String name ) {
            this.name = name;
        }

        abstract LarvaDevCommandResult run( List< String > args );

        @Override
        public String getName() {
            return name;
        }

        @Override
        public boolean runsOnEdt() {
            return true;
        }

        @Override
        public LarvaDevCommandResult execute( final List< String > args ) {
            return run( args );
        }
    }

}
