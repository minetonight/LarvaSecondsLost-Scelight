package io.github.minetonight.larvasecondslostextmod.gaps;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import io.github.minetonight.larvasecondslostextmod.LarvaGamePhase;
import io.github.minetonight.larvasecondslostextmod.LarvaPhaseInterval;
import io.github.minetonight.larvasecondslostextmod.LarvaRace;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.Test;

/** Epic 29: each gap counts at its whole second (D-05), the median of the exact lengths, and the phase where a gap ends (D-04). */
public class GapHistogramTest {

    /** 22.4 loops are one game clock second. */
    private static Gap seconds( final int endLoop, final double seconds ) {
        return new Gap( endLoop, (int) Math.round( seconds * 22.4d ) );
    }

    @Test
    public void eachGapCountsAtItsRoundedSecond() {
        final GapHistogram histogram = GapHistogram.of( Arrays.asList( seconds( 100, 1 ), seconds( 200, 3 ), seconds( 300, 3.4 ), seconds( 400, 3.6 ),
                seconds( 500, 25 ) ) );
        assertEquals( 5, histogram.getTotal() );
        assertEquals( 25, histogram.getMaxSecond() );
        assertEquals( 1, histogram.getCount( 1 ) );
        assertEquals( 2, histogram.getCount( 3 ) );
        assertEquals( 1, histogram.getCount( 4 ) );
        assertEquals( 1, histogram.getCount( 25 ) );
        assertEquals( 0, histogram.getCount( 2 ) );
        assertEquals( 0, histogram.getCount( 26 ) );
        assertEquals( 0, histogram.getCount( -1 ) );
        assertEquals( 2, histogram.getMaxCount() );
    }

    @Test
    public void aGapUnderHalfASecondStandsAtZero() {
        final GapHistogram histogram = GapHistogram.of( Arrays.asList( new Gap( 10, 0 ), new Gap( 20, 11 ) ) );
        assertEquals( 2, histogram.getCount( 0 ) );
        assertEquals( 0, histogram.getMaxSecond() );
    }

    @Test
    public void theMedianIsOfTheExactLengths() {
        assertEquals( 30.0d, GapHistogram.of( Arrays.asList( new Gap( 1, 10 ), new Gap( 2, 30 ), new Gap( 3, 500 ) ) ).getMedianLoops(), 0.0d );
        assertEquals( 20.0d, GapHistogram.of( Arrays.asList( new Gap( 1, 30 ), new Gap( 2, 10 ) ) ).getMedianLoops(), 0.0d );
    }

    @Test
    public void noGapsMakeAnEmptyHistogram() {
        final GapHistogram histogram = GapHistogram.of( Collections.< Gap > emptyList() );
        assertTrue( histogram.isEmpty() );
        assertEquals( -1, histogram.getMaxSecond() );
        assertEquals( 0, histogram.getMaxCount() );
        assertNull( histogram.getMedianLoops() );
    }

    @Test( expected = IllegalArgumentException.class )
    public void aGapIsNeverNegative() {
        new Gap( 10, -1 );
    }

    @Test
    public void aGapCountsInThePhaseWhereItEnds() {
        final Map< LarvaGamePhase, LarvaPhaseInterval > phases = new EnumMap<>( LarvaGamePhase.class );
        phases.put( LarvaGamePhase.EARLY, new LarvaPhaseInterval( LarvaGamePhase.EARLY, 0, 1000 ) );
        phases.put( LarvaGamePhase.MID, new LarvaPhaseInterval( LarvaGamePhase.MID, 1000, 3000 ) );
        final Map< GapKind, List< Gap > > gaps = new LinkedHashMap<>();
        // starts in Early, ends in Mid: Mid's; the game's last loop is the last phase's
        gaps.put( GapKind.LARVA, new ArrayList<>( Arrays.asList( Gap.between( 900, 1100 ), new Gap( 999, 50 ), new Gap( 3000, 30 ) ) ) );
        final PlayerGaps player = new PlayerGaps( gaps, phases );
        assertEquals( 3, player.histogram( GapKind.LARVA, null ).getTotal() );
        assertEquals( 1, player.histogram( GapKind.LARVA, LarvaGamePhase.EARLY ).getTotal() );
        assertEquals( 2, player.histogram( GapKind.LARVA, LarvaGamePhase.MID ).getTotal() );
        assertTrue( player.histogram( GapKind.LARVA, LarvaGamePhase.LATE ).isEmpty() );
        assertTrue( player.histogram( GapKind.MULE, null ).isEmpty() );
        assertEquals( LarvaGamePhase.EARLY, PlayerGaps.phaseOf( 5, Collections.< LarvaGamePhase, LarvaPhaseInterval > emptyMap() ) );
    }

    @Test
    public void eachRaceHasItsGapsTheDefaultFirst() {
        assertEquals( Arrays.asList( GapKind.LARVA ), GapKind.of( LarvaRace.ZERG ) );
        assertEquals( Arrays.asList( GapKind.ARMY_PRODUCTION, GapKind.MULE, GapKind.WORKER_PRODUCTION ), GapKind.of( LarvaRace.TERRAN ) );
        assertEquals( Arrays.asList( GapKind.CHRONO, GapKind.ARMY_PRODUCTION, GapKind.WORKER_PRODUCTION ), GapKind.of( LarvaRace.PROTOSS ) );
    }
}
