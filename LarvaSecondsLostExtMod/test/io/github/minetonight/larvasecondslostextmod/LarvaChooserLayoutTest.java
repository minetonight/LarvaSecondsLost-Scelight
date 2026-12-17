package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.util.Arrays;
import java.util.Properties;

import javax.swing.SortOrder;

import org.junit.Test;

/** The remembered chooser layout (4.1): its stored form, and tolerant reading of hand-edited or older files. */
public class LarvaChooserLayoutTest {

    private static LarvaChooserLayout.SortColumn column( final String name, final SortOrder order ) {
        return new LarvaChooserLayout.SortColumn( name, order );
    }

    @Test
    public void storeAndLoadRoundTripWithSpacesInColumnNames() {
        final LarvaChooserLayout layout = new LarvaChooserLayout( LarvaChooserLayout.View.DETAILS,
                Arrays.asList( column( "Date Modified", SortOrder.DESCENDING ), column( "Name", SortOrder.ASCENDING ) ) );
        final Properties properties = new Properties();
        layout.store( properties );
        assertEquals( "DETAILS", properties.getProperty( "layout.view" ) );
        assertEquals( "DESCENDING Date Modified", properties.getProperty( "layout.sort.1" ) );
        assertEquals( "ASCENDING Name", properties.getProperty( "layout.sort.2" ) );
        assertEquals( layout, LarvaChooserLayout.load( properties ) );
    }

    @Test
    public void storingAShorterSortRemovesTheOldEntries() {
        final Properties properties = new Properties();
        new LarvaChooserLayout( LarvaChooserLayout.View.DETAILS, Arrays.asList( column( "Size", SortOrder.ASCENDING ), column( "Name",
                SortOrder.ASCENDING ) ) ).store( properties );
        LarvaChooserLayout.DEFAULT.store( properties );
        assertNull( properties.getProperty( "layout.sort.1" ) );
        assertNull( properties.getProperty( "layout.sort.2" ) );
        assertEquals( LarvaChooserLayout.DEFAULT, LarvaChooserLayout.load( properties ) );
    }

    @Test
    public void nothingStoredIsTheDefaultListViewInFolderOrder() {
        assertEquals( LarvaChooserLayout.DEFAULT, LarvaChooserLayout.load( new Properties() ) );
        assertEquals( LarvaChooserLayout.View.LIST, LarvaChooserLayout.DEFAULT.getView() );
        assertEquals( 0, LarvaChooserLayout.DEFAULT.getSort().size() );
    }

    @Test
    public void unknownViewIsListAndMalformedSortEntriesAreSkipped() {
        final Properties properties = new Properties();
        properties.setProperty( "layout.view", "GRID" );
        properties.setProperty( "layout.sort.1", "SIDEWAYS Name" );
        properties.setProperty( "layout.sort.2", "DESCENDING Modified" );
        properties.setProperty( "layout.sort.3", "ASCENDING" );
        final LarvaChooserLayout layout = LarvaChooserLayout.load( properties );
        assertEquals( LarvaChooserLayout.View.LIST, layout.getView() );
        assertEquals( Arrays.asList( column( "Modified", SortOrder.DESCENDING ) ), layout.getSort() );
    }

    @Test
    public void theSortEndsAtTheFirstMissingNumber() {
        final Properties properties = new Properties();
        properties.setProperty( "layout.sort.1", "ASCENDING Name" );
        properties.setProperty( "layout.sort.3", "ASCENDING Size" );
        assertEquals( Arrays.asList( column( "Name", SortOrder.ASCENDING ) ), LarvaChooserLayout.load( properties ).getSort() );
    }

    @Test
    public void atMostThreeSortColumnsAreKept() {
        final LarvaChooserLayout layout = new LarvaChooserLayout( null, Arrays.asList( column( "A", SortOrder.ASCENDING ), null, column( "B",
                SortOrder.ASCENDING ), column( "C", SortOrder.DESCENDING ), column( "D", SortOrder.DESCENDING ) ) );
        assertEquals( LarvaChooserLayout.View.LIST, layout.getView() );
        assertEquals( Arrays.asList( column( "A", SortOrder.ASCENDING ), column( "B", SortOrder.ASCENDING ), column( "C", SortOrder.DESCENDING ) ),
                layout.getSort() );
    }

    @Test( expected = IllegalArgumentException.class )
    public void unsortedIsNotASortColumn() {
        column( "Name", SortOrder.UNSORTED );
    }

    @Test
    public void parseNeedsAnOrderAndAColumn() {
        assertNull( LarvaChooserLayout.parseSortColumn( "" ) );
        assertNull( LarvaChooserLayout.parseSortColumn( " Name" ) );
        assertNull( LarvaChooserLayout.parseSortColumn( "ASCENDING " ) );
        assertEquals( column( "Name", SortOrder.ASCENDING ), LarvaChooserLayout.parseSortColumn( "ASCENDING Name" ) );
    }
}
