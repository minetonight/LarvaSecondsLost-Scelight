package io.github.minetonight.larvasecondslostextmod;

import java.awt.Component;
import java.awt.Container;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.swing.Action;
import javax.swing.JFileChooser;
import javax.swing.JTable;
import javax.swing.RowSorter;
import javax.swing.SortOrder;
import javax.swing.SwingUtilities;
import javax.swing.event.RowSorterEvent;
import javax.swing.event.RowSorterListener;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;

/**
 * Puts a remembered {@link LarvaChooserLayout} on a replay file chooser before it is shown, and reads the layout back when it
 * closes (version 4.1).
 *
 * <p>Only public Swing API is used: the view actions {@value #ACTION_LIST} and {@value #ACTION_DETAILS}, which the file chooser of
 * Scelight's Nimbus look and feel (and of Metal) puts in the chooser's action map (the List and Details buttons run them), and the
 * row sorter of the Details table. The List view shows the files in the order of that same sorter. A chooser without these
 * actions (another look and feel) is left as it is and reports no layout.</p>
 *
 * <p>The Details table exists only after the Details view was shown once, so binding shows it (the chooser is not on screen yet)
 * and goes back to List if that is the remembered view. Java 17 clears the sort keys whenever the folder's files are loaded (the
 * Details row sorter treats every change of its model as a new structure); Java 8 keeps them. After each clear the binding sets the
 * player's last sort order again, so both behave like Java 8. EDT only.</p>
 */
final class LarvaChooserLayoutBinding {

    static final String ACTION_LIST = "viewTypeList";
    static final String ACTION_DETAILS = "viewTypeDetails";

    private final JFileChooser chooser;
    /** The Details table; <code>null</code> if the chooser has no views. */
    private final JTable table;
    /** The sort order the player chose last (or the remembered one): what is set again after a clear. */
    private List< LarvaChooserLayout.SortColumn > sort;
    private boolean reapplyQueued;

    private LarvaChooserLayoutBinding( final JFileChooser chooser, final JTable table, final List< LarvaChooserLayout.SortColumn > sort ) {
        this.chooser = chooser;
        this.table = table;
        this.sort = sort;
    }

    /**
     * Applies the layout to a chooser that is not shown yet and follows the player's changes from then on.
     *
     * @param chooser a chooser with its start folder set
     * @param layout the remembered layout
     * @return the binding; {@link #current()} reads the layout back
     */
    static LarvaChooserLayoutBinding bind( final JFileChooser chooser, final LarvaChooserLayout layout ) {
        final Action list = chooser.getActionMap().get( ACTION_LIST );
        final Action details = chooser.getActionMap().get( ACTION_DETAILS );
        if ( list == null || details == null )
            return new LarvaChooserLayoutBinding( chooser, null, layout.getSort() );
        perform( details, chooser );
        final JTable table = findDetailsTable( chooser );
        if ( table == null || table.getRowSorter() == null ) {
            perform( list, chooser );
            return new LarvaChooserLayoutBinding( chooser, null, layout.getSort() );
        }
        final LarvaChooserLayoutBinding binding = new LarvaChooserLayoutBinding( chooser, table, layout.getSort() );
        binding.applySort();
        table.getRowSorter().addRowSorterListener( binding.new SortTracker() );
        if ( layout.getView() != LarvaChooserLayout.View.DETAILS )
            perform( list, chooser );
        return binding;
    }

    /** @return whether the chooser offers the List and Details views (Nimbus and Metal do) */
    boolean isSupported() {
        return table != null;
    }

    /**
     * Reads the layout: the view on screen (or on screen when the dialog closed) and the player's last sort order.
     *
     * @return the layout; <code>null</code> if the chooser has no views
     */
    LarvaChooserLayout current() {
        if ( table == null )
            return null;
        final LarvaChooserLayout.View view = SwingUtilities.isDescendingFrom( table, chooser ) ? LarvaChooserLayout.View.DETAILS
                : LarvaChooserLayout.View.LIST;
        return new LarvaChooserLayout( view, sort );
    }

    /** @return the Details table; <code>null</code> if the chooser has no views */
    JTable getDetailsTable() {
        return table;
    }

    /** Sets {@link #sort} on the row sorter; columns not in this folder's table are left out. */
    private void applySort() {
        final List< RowSorter.SortKey > keys = new ArrayList< RowSorter.SortKey >();
        for ( final LarvaChooserLayout.SortColumn column : sort ) {
            final int modelIndex = modelIndexOf( table, column.getColumn() );
            if ( modelIndex >= 0 )
                keys.add( new RowSorter.SortKey( modelIndex, column.getOrder() ) );
        }
        if ( !keys.isEmpty() && !keys.equals( table.getRowSorter().getSortKeys() ) )
            table.getRowSorter().setSortKeys( keys );
    }

    /** Keeps {@link #sort} equal to what the player chose, and sets it again after the sorter cleared it. */
    private final class SortTracker implements RowSorterListener {
        @Override
        public void sorterChanged( final RowSorterEvent event ) {
            if ( event.getType() != RowSorterEvent.Type.SORT_ORDER_CHANGED )
                return;
            final List< ? extends RowSorter.SortKey > keys = table.getRowSorter().getSortKeys();
            if ( !keys.isEmpty() ) {
                final List< LarvaChooserLayout.SortColumn > named = sortColumnsOf( table, keys );
                if ( !named.isEmpty() )
                    sort = named;
            } else if ( !sort.isEmpty() && !reapplyQueued ) {
                // Later, not now: the sorter is in the middle of its own reset (Java 17 sets its comparators after this event).
                reapplyQueued = true;
                SwingUtilities.invokeLater( new Runnable() {
                    @Override
                    public void run() {
                        reapplyQueued = false;
                        if ( table.getRowSorter().getSortKeys().isEmpty() )
                            applySort();
                    }
                } );
            }
        }
    }

    private static void perform( final Action action, final JFileChooser chooser ) {
        action.actionPerformed( new ActionEvent( chooser, ActionEvent.ACTION_PERFORMED, String.valueOf( action.getValue( Action.ACTION_COMMAND_KEY ) ) ) );
    }

    /** @return the Details table inside the chooser; <code>null</code> if the Details view is not on (or does not exist) */
    static JTable findDetailsTable( final Container container ) {
        for ( final Component child : container.getComponents() ) {
            if ( child instanceof JTable )
                return (JTable) child;
            if ( child instanceof Container ) {
                final JTable table = findDetailsTable( (Container) child );
                if ( table != null )
                    return table;
            }
        }
        return null;
    }

    /** @return the model index of the column with this header text; -1 if this table has no such column */
    static int modelIndexOf( final JTable table, final String header ) {
        final TableColumnModel columns = table.getColumnModel();
        for ( int i = 0; i < columns.getColumnCount(); i++ ) {
            final TableColumn column = columns.getColumn( i );
            if ( header.equals( String.valueOf( column.getHeaderValue() ) ) )
                return column.getModelIndex();
        }
        return -1;
    }

    /** @return the header text of the column with this model index; <code>null</code> if no column shows it */
    static String headerOf( final JTable table, final int modelIndex ) {
        final TableColumnModel columns = table.getColumnModel();
        for ( int i = 0; i < columns.getColumnCount(); i++ ) {
            final TableColumn column = columns.getColumn( i );
            if ( column.getModelIndex() == modelIndex && column.getHeaderValue() != null )
                return String.valueOf( column.getHeaderValue() );
        }
        return null;
    }

    /** @return the sort keys by header text, primary first; keys of unknown columns or without an order are left out */
    static List< LarvaChooserLayout.SortColumn > sortColumnsOf( final JTable table, final List< ? extends RowSorter.SortKey > keys ) {
        final List< LarvaChooserLayout.SortColumn > columns = new ArrayList< LarvaChooserLayout.SortColumn >();
        for ( final RowSorter.SortKey key : keys ) {
            final String header = headerOf( table, key.getColumn() );
            if ( header != null && header.length() > 0 && key.getSortOrder() != SortOrder.UNSORTED )
                columns.add( new LarvaChooserLayout.SortColumn( header, key.getSortOrder() ) );
        }
        return Collections.unmodifiableList( columns );
    }
}
