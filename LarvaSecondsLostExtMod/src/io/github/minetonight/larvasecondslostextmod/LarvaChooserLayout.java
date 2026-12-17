package io.github.minetonight.larvasecondslostextmod;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Properties;

import javax.swing.SortOrder;

/**
 * How the replay file choosers show the files: the view (List or Details) and the sort order of the Details columns (version
 * 4.1). Both choosers share one layout: it is how the player likes to browse replays, not something tied to one button.
 *
 * <p>A column is kept by its header text ("Modified"), not by its index: the columns depend on the platform and on the folder.
 * The first sort column is the primary one. Immutable.</p>
 */
final class LarvaChooserLayout {

    /** The chooser's two views: names in columns, or a table with a row per file. */
    enum View {
        LIST,
        DETAILS
    }

    /** One sort key: a Details column by its header text, and its order. Immutable. */
    static final class SortColumn {

        private final String column;
        private final SortOrder order;

        SortColumn( final String column, final SortOrder order ) {
            if ( column == null || column.length() == 0 )
                throw new IllegalArgumentException( "column must not be empty" );
            if ( order != SortOrder.ASCENDING && order != SortOrder.DESCENDING )
                throw new IllegalArgumentException( "order must be ASCENDING or DESCENDING: " + order );
            this.column = column;
            this.order = order;
        }

        String getColumn() {
            return column;
        }

        SortOrder getOrder() {
            return order;
        }

        @Override
        public boolean equals( final Object other ) {
            if ( !( other instanceof SortColumn ) )
                return false;
            final SortColumn that = (SortColumn) other;
            return column.equals( that.column ) && order == that.order;
        }

        @Override
        public int hashCode() {
            return column.hashCode() * 31 + order.hashCode();
        }

        /** @return {@code DESCENDING Modified}, the stored form */
        @Override
        public String toString() {
            return order.name() + ' ' + column;
        }
    }

    /** At most this many sort columns are kept (Swing's row sorter keeps 3). */
    static final int MAX_SORT_COLUMNS = 3;

    /** The choosers' own start: List view, files in the folder's order. */
    static final LarvaChooserLayout DEFAULT = new LarvaChooserLayout( View.LIST, Collections.< SortColumn > emptyList() );

    static final String KEY_VIEW = "layout.view";
    /** Followed by 1, 2, 3: {@code layout.sort.1=DESCENDING Modified}. */
    static final String KEY_SORT_PREFIX = "layout.sort.";

    private final View view;
    private final List< SortColumn > sort;

    /**
     * @param view the view; <code>null</code> means List
     * @param sort the sort columns, primary first; <code>null</code> means none; only the first {@link #MAX_SORT_COLUMNS} are kept
     */
    LarvaChooserLayout( final View view, final List< SortColumn > sort ) {
        this.view = view == null ? View.LIST : view;
        final List< SortColumn > copy = new ArrayList< SortColumn >();
        if ( sort != null )
            for ( final SortColumn column : sort )
                if ( column != null && copy.size() < MAX_SORT_COLUMNS )
                    copy.add( column );
        this.sort = Collections.unmodifiableList( copy );
    }

    View getView() {
        return view;
    }

    /** @return the sort columns, primary first; empty if the files are in the folder's order */
    List< SortColumn > getSort() {
        return sort;
    }

    /** Writes the layout into the properties, replacing an earlier layout there. */
    void store( final Properties properties ) {
        for ( int i = 1; i <= MAX_SORT_COLUMNS; i++ )
            properties.remove( KEY_SORT_PREFIX + i );
        properties.setProperty( KEY_VIEW, view.name() );
        for ( int i = 0; i < sort.size(); i++ )
            properties.setProperty( KEY_SORT_PREFIX + ( i + 1 ), sort.get( i ).toString() );
    }

    /**
     * Reads a layout written by {@link #store(Properties)}. Tolerant: an unknown view means List, a malformed sort entry is skipped,
     * and the sort ends at the first missing number.
     *
     * @return the stored layout; {@link #DEFAULT} if none is stored
     */
    static LarvaChooserLayout load( final Properties properties ) {
        final View view = parseView( properties.getProperty( KEY_VIEW ) );
        final List< SortColumn > sort = new ArrayList< SortColumn >();
        for ( int i = 1; i <= MAX_SORT_COLUMNS; i++ ) {
            final String value = properties.getProperty( KEY_SORT_PREFIX + i );
            if ( value == null )
                break;
            final SortColumn column = parseSortColumn( value );
            if ( column != null )
                sort.add( column );
        }
        return new LarvaChooserLayout( view, sort );
    }

    private static View parseView( final String value ) {
        return View.DETAILS.name().equals( value ) ? View.DETAILS : View.LIST;
    }

    /** @return the column of {@code DESCENDING Modified}; <code>null</code> if the text is not of that form */
    static SortColumn parseSortColumn( final String value ) {
        final int space = value.indexOf( ' ' );
        if ( space <= 0 || space == value.length() - 1 )
            return null;
        final String order = value.substring( 0, space );
        final String column = value.substring( space + 1 );
        if ( SortOrder.ASCENDING.name().equals( order ) )
            return new SortColumn( column, SortOrder.ASCENDING );
        if ( SortOrder.DESCENDING.name().equals( order ) )
            return new SortColumn( column, SortOrder.DESCENDING );
        return null;
    }

    @Override
    public boolean equals( final Object other ) {
        if ( !( other instanceof LarvaChooserLayout ) )
            return false;
        final LarvaChooserLayout that = (LarvaChooserLayout) other;
        return view == that.view && sort.equals( that.sort );
    }

    @Override
    public int hashCode() {
        return view.hashCode() * 31 + sort.hashCode();
    }

    /** @return {@code DETAILS [DESCENDING Modified, ASCENDING Name]} */
    @Override
    public String toString() {
        return view.name() + ' ' + sort;
    }
}
