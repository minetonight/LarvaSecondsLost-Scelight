package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.util.Arrays;
import java.util.Collections;
import java.util.Map;

import org.junit.Test;

/** Hatcheries are numbered by completion, per player, not shown by tag (maintainer 2026-12-16). */
public class LarvaHatcheryNumbersTest {

    private static HatcheryLarvaTimeline hatchery( final int tag, final String player, final boolean completed, final int completionLoop ) {
        return new HatcheryLarvaTimeline( tag, tag + ".1", player, "Hatchery", completed, completionLoop, "", -1, "", -1, "",
                Collections.< HatcheryLarvaTimeline.CountPoint > emptyList(), 0, 0, 0, 0 );
    }

    @Test
    public void numbersFollowCompletionPerPlayerAndSkipUnfinishedOnes() {
        final Map< Integer, Integer > numbers = LarvaHatcheryNumbers.of( Arrays.asList( hatchery( 50, "A", true, 4000 ),
                hatchery( 10, "A", true, 0 ), hatchery( 30, "B", true, 0 ), hatchery( 40, "A", false, -1 ), hatchery( 20, "A", true, 4000 ),
                hatchery( 60, "B", true, 5000 ) ) );
        assertEquals( Integer.valueOf( 1 ), numbers.get( 10 ) );
        assertEquals( Integer.valueOf( 2 ), numbers.get( 20 ) );
        assertEquals( Integer.valueOf( 3 ), numbers.get( 50 ) );
        assertNull( numbers.get( 40 ) );
        assertEquals( Integer.valueOf( 1 ), numbers.get( 30 ) );
        assertEquals( Integer.valueOf( 2 ), numbers.get( 60 ) );
    }

}
