package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Epic 27, OQ-2: games that start with fewer than 12 workers (patch 5.0.16) keep their analysis and get no ranks. */
public class LarvaStartingWorkersTest {

    @Test
    public void twelveWorkersAndUnknownAreRanked() {
        assertTrue( LarvaStartingWorkers.isRanked( Integer.valueOf( 12 ) ) );
        assertTrue( LarvaStartingWorkers.isRanked( null ) ); // no samples: the rankings stay as before
        assertFalse( LarvaStartingWorkers.isRanked( Integer.valueOf( 8 ) ) );
    }

    @Test
    public void theOverviewNamesTheReasonOnlyForFewerWorkers() {
        assertEquals( "", LarvaStartingWorkers.overviewSuffix( Integer.valueOf( 12 ) ) );
        assertEquals( "", LarvaStartingWorkers.overviewSuffix( null ) );
        assertEquals( ", started with 8 workers, not ranked: the rankings hold games that start with 12 workers",
                LarvaStartingWorkers.overviewSuffix( Integer.valueOf( 8 ) ) );
    }
}
