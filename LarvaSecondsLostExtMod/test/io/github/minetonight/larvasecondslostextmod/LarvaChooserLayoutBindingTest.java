package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.awt.GraphicsEnvironment;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import javax.swing.ActionMap;
import javax.swing.JFileChooser;
import javax.swing.JTable;
import javax.swing.SortOrder;
import javax.swing.SwingUtilities;

import org.junit.After;
import org.junit.Assume;
import org.junit.Before;
import org.junit.Test;

/**
 * The remembered layout on a real (not shown) file chooser of the test's look and feel (4.1). The folders are loaded by Swing's
 * background thread, so the tests wait for the rows; every Swing call runs on the EDT. Java 17 clears the sort keys on each load,
 * so a sort that survives a load and a folder change shows that the binding sets it again.
 */
public class LarvaChooserLayoutBindingTest {

    private Path root;
    private Path folderA;
    private Path folderB;
    private JFileChooser chooser;
    private LarvaChooserLayoutBinding binding;

    @Before
    public void setUp() throws IOException {
        Assume.assumeFalse( GraphicsEnvironment.isHeadless() );
        root = Files.createTempDirectory( "larva-layout-test" );
        folderA = Files.createDirectory( root.resolve( "a" ) );
        folderB = Files.createDirectory( root.resolve( "b" ) );
        file( folderA, "old-big.SC2Replay", 3000, 1000 );
        file( folderA, "new-small.SC2Replay", 10, 1600 );
        file( folderA, "mid.SC2Replay", 500, 1300 );
        file( folderB, "zz.SC2Replay", 10, 1000 );
        file( folderB, "aa.SC2Replay", 20, 1600 );
        file( folderB, "mm.SC2Replay", 30, 1300 );
    }

    @After
    public void tearDown() throws IOException {
        if ( root == null )
            return;
        for ( final Path folder : Arrays.asList( folderA, folderB ) ) {
            try ( final java.nio.file.DirectoryStream< Path > files = Files.newDirectoryStream( folder ) ) {
                for ( final Path f : files )
                    Files.delete( f );
            }
            Files.delete( folder );
        }
        Files.delete( root );
    }

    private static void file( final Path folder, final String name, final int size, final long modifiedSeconds ) throws IOException {
        final Path f = Files.write( folder.resolve( name ), new byte[ size ] );
        Files.setLastModifiedTime( f, FileTime.fromMillis( modifiedSeconds * 1_000_000L ) );
    }

    private static LarvaChooserLayout layout( final LarvaChooserLayout.View view, final String column, final SortOrder order ) {
        return new LarvaChooserLayout( view, Arrays.asList( new LarvaChooserLayout.SortColumn( column, order ) ) );
    }

    private void bind( final Path folder, final LarvaChooserLayout layout ) throws Exception {
        edt( new Runnable() {
            @Override
            public void run() {
                chooser = new JFileChooser( folder.toFile() );
                binding = LarvaChooserLayoutBinding.bind( chooser, layout );
            }
        } );
    }

    /** @return the file names in the sorter's order (the List view shows this order too), once the folder's 3 files are loaded */
    private List< String > loadedOrder() throws Exception {
        final AtomicReference< List< String > > order = new AtomicReference< List< String > >();
        for ( int attempt = 0; attempt < 100; attempt++ ) {
            Thread.sleep( 50 );
            edt( new Runnable() {
                @Override
                public void run() {
                    final JTable table = binding.getDetailsTable();
                    if ( table.getRowCount() < 3 || table.getRowSorter().getSortKeys().isEmpty() ) {
                        order.set( null );
                        return;
                    }
                    final List< String > names = new ArrayList< String >();
                    for ( int row = 0; row < table.getRowCount(); row++ )
                        names.add( ( (File) table.getValueAt( row, 0 ) ).getName().replace( ".SC2Replay", "" ) );
                    order.set( names );
                }
            } );
            if ( order.get() != null && attempt > 4 ) // a few rounds more: Java 17 clears late events too
                return order.get();
        }
        throw new AssertionError( "the folder was not loaded and sorted in time" );
    }

    private LarvaChooserLayout current() throws Exception {
        final AtomicReference< LarvaChooserLayout > layout = new AtomicReference< LarvaChooserLayout >();
        edt( new Runnable() {
            @Override
            public void run() {
                layout.set( binding.current() );
            }
        } );
        return layout.get();
    }

    @Test
    public void detailsByNewestOpensInDetailsSortedAndKeepsItAcrossFolders() throws Exception {
        bind( folderA, layout( LarvaChooserLayout.View.DETAILS, "Modified", SortOrder.DESCENDING ) );
        assertEquals( Arrays.asList( "new-small", "mid", "old-big" ), loadedOrder() );
        assertEquals( layout( LarvaChooserLayout.View.DETAILS, "Modified", SortOrder.DESCENDING ), current() );
        edt( new Runnable() {
            @Override
            public void run() {
                assertNotNull( LarvaChooserLayoutBinding.findDetailsTable( chooser ) );
                chooser.setCurrentDirectory( folderB.toFile() );
            }
        } );
        assertEquals( Arrays.asList( "aa", "mm", "zz" ), loadedOrder() );
    }

    @Test
    public void listBySizeOpensInListViewWithTheSortedOrder() throws Exception {
        bind( folderA, layout( LarvaChooserLayout.View.LIST, "Size", SortOrder.ASCENDING ) );
        assertEquals( Arrays.asList( "new-small", "mid", "old-big" ), loadedOrder() );
        edt( new Runnable() {
            @Override
            public void run() {
                assertNull( "the Details table is not on screen in the List view", LarvaChooserLayoutBinding.findDetailsTable( chooser ) );
            }
        } );
        assertEquals( layout( LarvaChooserLayout.View.LIST, "Size", SortOrder.ASCENDING ), current() );
    }

    /** A header click is {@code toggleSortOrder}; switching views runs the chooser's own actions. Both reach {@link LarvaChooserLayoutBinding#current()}. */
    @Test
    public void thePlayersHeaderClickAndViewChangeAreReadBack() throws Exception {
        bind( folderB, LarvaChooserLayout.DEFAULT );
        edt( new Runnable() {
            @Override
            public void run() {
                final JTable table = binding.getDetailsTable();
                table.getRowSorter().toggleSortOrder( LarvaChooserLayoutBinding.modelIndexOf( table, "Name" ) );
                table.getRowSorter().toggleSortOrder( LarvaChooserLayoutBinding.modelIndexOf( table, "Name" ) );
                chooser.getActionMap().get( LarvaChooserLayoutBinding.ACTION_DETAILS ).actionPerformed( null );
            }
        } );
        assertEquals( Arrays.asList( "zz", "mm", "aa" ), loadedOrder() );
        assertEquals( layout( LarvaChooserLayout.View.DETAILS, "Name", SortOrder.DESCENDING ), current() );
    }

    /** Another locale's header text: nothing is sorted, nothing fails, and the remembered column is kept for later. */
    @Test
    public void anUnknownColumnLeavesTheFolderOrder() throws Exception {
        final LarvaChooserLayout german = layout( LarvaChooserLayout.View.DETAILS, "Geändert", SortOrder.ASCENDING );
        bind( folderA, german );
        edt( new Runnable() {
            @Override
            public void run() {
                assertTrue( binding.isSupported() );
                assertTrue( binding.getDetailsTable().getRowSorter().getSortKeys().isEmpty() );
            }
        } );
        assertEquals( german, current() );
    }

    @Test
    public void aChooserWithoutViewsIsLeftAloneAndReportsNoLayout() throws Exception {
        edt( new Runnable() {
            @Override
            public void run() {
                chooser = new JFileChooser( folderA.toFile() );
                chooser.setActionMap( new ActionMap() );
                binding = LarvaChooserLayoutBinding.bind( chooser, layout( LarvaChooserLayout.View.DETAILS, "Name", SortOrder.ASCENDING ) );
                assertFalse( binding.isSupported() );
                assertNull( binding.current() );
                assertNull( LarvaChooserLayoutBinding.findDetailsTable( chooser ) );
            }
        } );
    }

    private static void edt( final Runnable task ) throws Exception {
        try {
            SwingUtilities.invokeAndWait( task );
        } catch ( final java.lang.reflect.InvocationTargetException e ) {
            if ( e.getCause() instanceof Error )
                throw (Error) e.getCause();
            throw e;
        }
    }
}
