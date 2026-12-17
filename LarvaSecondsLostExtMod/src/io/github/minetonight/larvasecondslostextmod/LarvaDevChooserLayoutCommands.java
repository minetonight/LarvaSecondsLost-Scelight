package io.github.minetonight.larvasecondslostextmod;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dialog;
import java.awt.Graphics2D;
import java.awt.Window;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.imageio.ImageIO;
import javax.swing.Action;
import javax.swing.JFileChooser;
import javax.swing.JList;
import javax.swing.JTable;
import javax.swing.ListModel;
import javax.swing.RootPaneContainer;
import javax.swing.SwingUtilities;

/**
 * Dev commands for the remembered file chooser layout (4.1): view (List or Details) and sort order.
 *
 * <ul>
 * <li>{@code chooser-layout-state}: the remembered layout, and the view and sort order of freshly built and bound (not shown)
 * choosers of both kinds</li>
 * <li>{@code chooser-dialog open|multi}: clicks the real Open Replay or Multi Analyze button (later on the EDT, so the command returns
 * while the modal dialog is open; the next commands run inside its event loop)</li>
 * <li>{@code chooser-dialog state|details|list|sort <column>|cd <folder>|snapshot <png>|cancel}: reads or works the open dialog like
 * the player: a view button, a click on a column header, a folder change, a picture, Cancel. Closing goes through the real code,
 * which remembers the layout.</li>
 * </ul>
 */
final class LarvaDevChooserLayoutCommands {

    private static final int SHOWN_FILES = 8;

    private final LarvaSecondsLostModule module;

    private LarvaDevChooserLayoutCommands( final LarvaSecondsLostModule module ) {
        this.module = module;
    }

    static void registerAll( final LarvaDevCommandRegistry registry, final LarvaSecondsLostModule module ) {
        final LarvaDevChooserLayoutCommands c = new LarvaDevChooserLayoutCommands( module );
        registry.register( c.layoutState() );
        registry.register( c.dialog() );
    }

    private LarvaDevCommand layoutState() {
        return new Cmd( "chooser-layout-state" ) {
            @Override
            LarvaDevCommandResult run( final List< String > args ) {
                final LarvaReplayFileChooser chooser = module.getHubActions().getFileChooser();
                final List< String > lines = new ArrayList< String >();
                lines.add( "open: " + describeBound( chooser, chooser.newReplayChooser( module.getLastDetectedReplayPath() ).asFileChooser() ) );
                lines.add( "multi: " + describeBound( chooser, chooser.newMultiChooser( module.getLastDetectedReplayPath() ).asFileChooser() ) );
                return LarvaDevCommandResult.ok( "remembered=" + chooser.getMemory().getLayout() + " file=" + chooser.getMemory().getFile(), lines );
            }
        };
    }

    private static String describeBound( final LarvaReplayFileChooser chooser, final JFileChooser fileChooser ) {
        final LarvaChooserLayoutBinding binding = chooser.bindLayout( fileChooser );
        if ( binding == null )
            return "binding failed (see log)";
        if ( !binding.isSupported() )
            return "no List/Details views";
        final JTable table = binding.getDetailsTable();
        return "current=" + binding.current() + " sorterKeys=" + LarvaChooserLayoutBinding.sortColumnsOf( table, table.getRowSorter().getSortKeys() )
                + " headers=" + headers( table );
    }

    private LarvaDevCommand dialog() {
        return new Cmd( "chooser-dialog" ) {
            @Override
            LarvaDevCommandResult run( final List< String > args ) {
                if ( args.isEmpty() )
                    return LarvaDevCommandResult.fail( "usage: chooser-dialog open|multi|state|details|list|sort <column>|cd <folder>|snapshot <png>|cancel" );
                final String action = args.get( 0 );
                if ( "open".equals( action ) || "multi".equals( action ) )
                    return clickButton( action );
                final JFileChooser chooser = findShownChooser();
                if ( chooser == null )
                    return LarvaDevCommandResult.fail( "no file chooser dialog is shown" );
                if ( "state".equals( action ) )
                    return LarvaDevCommandResult.ok( describeShown( chooser ), shownFiles( chooser ) );
                if ( "details".equals( action ) || "list".equals( action ) )
                    return view( chooser, "details".equals( action ) ? LarvaChooserLayoutBinding.ACTION_DETAILS : LarvaChooserLayoutBinding.ACTION_LIST );
                if ( "sort".equals( action ) && args.size() == 2 )
                    return clickHeader( chooser, args.get( 1 ) );
                if ( "cd".equals( action ) && args.size() == 2 ) {
                    chooser.setCurrentDirectory( new File( args.get( 1 ) ) );
                    return LarvaDevCommandResult.ok( "folder " + chooser.getCurrentDirectory() );
                }
                if ( "snapshot".equals( action ) && args.size() == 2 )
                    return snapshot( chooser, args.get( 1 ) );
                if ( "cancel".equals( action ) ) {
                    chooser.cancelSelection();
                    return LarvaDevCommandResult.ok( "cancelled; the chooser's code remembers the layout after this event" );
                }
                return LarvaDevCommandResult.fail( "unknown or incomplete action: " + args );
            }
        };
    }

    /** Runs the button's action later, so the modal dialog's own event loop serves the next commands. */
    private LarvaDevCommandResult clickButton( final String which ) {
        final Component parent = module.getHubComp();
        SwingUtilities.invokeLater( new Runnable() {
            @Override
            public void run() {
                if ( "open".equals( which ) )
                    module.getHubActions().openReplay( parent );
                else
                    module.getHubActions().startMultiAnalysis( parent, module.getMultiOptions() );
            }
        } );
        return LarvaDevCommandResult.ok( "opening the " + which + " chooser (remembered layout " + module.getHubActions().getFileChooser().getMemory().getLayout()
                + ")" );
    }

    private static LarvaDevCommandResult view( final JFileChooser chooser, final String actionName ) {
        final Action action = chooser.getActionMap().get( actionName );
        if ( action == null )
            return LarvaDevCommandResult.fail( "the chooser has no action " + actionName );
        action.actionPerformed( new java.awt.event.ActionEvent( chooser, java.awt.event.ActionEvent.ACTION_PERFORMED, actionName ) );
        return LarvaDevCommandResult.ok( describeShown( chooser ) );
    }

    /** What a click on the header does: {@code toggleSortOrder} of the column's model index. */
    private static LarvaDevCommandResult clickHeader( final JFileChooser chooser, final String header ) {
        final JTable table = LarvaChooserLayoutBinding.findDetailsTable( chooser );
        if ( table == null )
            return LarvaDevCommandResult.fail( "the Details view is not on" );
        final int modelIndex = LarvaChooserLayoutBinding.modelIndexOf( table, header );
        if ( modelIndex < 0 )
            return LarvaDevCommandResult.fail( "no column '" + header + "' in " + headers( table ) );
        table.getRowSorter().toggleSortOrder( modelIndex );
        return LarvaDevCommandResult.ok( describeShown( chooser ) );
    }

    private static LarvaDevCommandResult snapshot( final JFileChooser chooser, final String png ) {
        final Window window = SwingUtilities.getWindowAncestor( chooser );
        if ( !( window instanceof RootPaneContainer ) )
            return LarvaDevCommandResult.fail( "the chooser is not in a dialog" );
        final Component content = ( (RootPaneContainer) window ).getRootPane();
        final BufferedImage image = new BufferedImage( content.getWidth(), content.getHeight(), BufferedImage.TYPE_INT_RGB );
        final Graphics2D g = image.createGraphics();
        try {
            content.paint( g );
        } finally {
            g.dispose();
        }
        try {
            ImageIO.write( image, "png", new File( png ) );
        } catch ( final IOException e ) {
            return LarvaDevCommandResult.fail( "cannot write " + png + ": " + e.getMessage() );
        }
        return LarvaDevCommandResult.ok( "wrote " + png + " " + image.getWidth() + "x" + image.getHeight() );
    }

    /** @return the file chooser of a shown dialog; <code>null</code> if none is shown */
    static JFileChooser findShownChooser() {
        for ( final Window window : Window.getWindows() )
            if ( window.isShowing() && window instanceof Dialog ) {
                final JFileChooser chooser = find( window, JFileChooser.class );
                if ( chooser != null )
                    return chooser;
            }
        return null;
    }

    private static String describeShown( final JFileChooser chooser ) {
        final Window window = SwingUtilities.getWindowAncestor( chooser );
        final JTable table = LarvaChooserLayoutBinding.findDetailsTable( chooser );
        final String sort = table == null ? "(List view)" : String.valueOf( LarvaChooserLayoutBinding.sortColumnsOf( table, table.getRowSorter().getSortKeys() ) );
        return "title='" + ( window instanceof Dialog ? ( (Dialog) window ).getTitle() : "?" ) + "' view=" + ( table == null ? "LIST" : "DETAILS" ) + " sort="
                + sort + " folder=" + chooser.getCurrentDirectory();
    }

    /** @return the first files in the order on screen */
    private static List< String > shownFiles( final JFileChooser chooser ) {
        final List< String > names = new ArrayList< String >();
        final JTable table = LarvaChooserLayoutBinding.findDetailsTable( chooser );
        if ( table != null ) {
            for ( int row = 0; row < table.getRowCount() && names.size() < SHOWN_FILES; row++ )
                names.add( "row " + row + ": " + fileName( table.getValueAt( row, 0 ) ) + " | " + cells( table, row ) );
            return names;
        }
        final JList< ? > list = find( chooser, JList.class );
        if ( list != null ) {
            final ListModel< ? > model = list.getModel();
            for ( int i = 0; i < model.getSize() && names.size() < SHOWN_FILES; i++ )
                names.add( "item " + i + ": " + fileName( model.getElementAt( i ) ) );
        }
        return names;
    }

    private static String cells( final JTable table, final int row ) {
        final List< String > cells = new ArrayList< String >();
        for ( int column = 1; column < table.getColumnCount(); column++ )
            cells.add( String.valueOf( table.getValueAt( row, column ) ) );
        return String.valueOf( cells );
    }

    private static String fileName( final Object value ) {
        return value instanceof File ? ( (File) value ).getName() : String.valueOf( value );
    }

    private static List< String > headers( final JTable table ) {
        final String[] headers = new String[ table.getColumnModel().getColumnCount() ];
        for ( int i = 0; i < headers.length; i++ )
            headers[ i ] = String.valueOf( table.getColumnModel().getColumn( i ).getHeaderValue() );
        return Arrays.asList( headers );
    }

    private static < T > T find( final Container container, final Class< T > type ) {
        for ( final Component child : container.getComponents() ) {
            if ( type.isInstance( child ) )
                return type.cast( child );
            if ( child instanceof Container ) {
                final T found = find( (Container) child, type );
                if ( found != null )
                    return found;
            }
        }
        return null;
    }

    private abstract static class Cmd implements LarvaDevCommand {
        private final String name;

        Cmd( final String name ) {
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
        public LarvaDevCommandResult execute( final List< String > args ) throws Exception {
            return run( args );
        }
    }
}
