package io.github.minetonight.larvasecondslostextmod.rhythm;

import static io.github.minetonight.larvasecondslostextmod.rhythm.RhythmTestData.eggs;
import static io.github.minetonight.larvasecondslostextmod.rhythm.RhythmTestData.life;
import static io.github.minetonight.larvasecondslostextmod.rhythm.RhythmTestData.lives;
import static io.github.minetonight.larvasecondslostextmod.rhythm.RhythmTestData.phases;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import io.github.minetonight.larvasecondslostextmod.LarvaGamePhase;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

/** E22-S03: rounds and gaps. */
public class SpendingRoundsAndGapsTest {

    private static final List< int[] > NO_SUPPLY = Collections.emptyList();

    /** Many larva alive the whole time: no unusable time from larva. */
    private static PlayerLarvaLives plenty() {
        return lives( life( 0, 100000, 'A' ) );
    }

    @Test
    public void mergeWindowIs67Loops() {
        assertEquals( 67, SpendingRoundDetector.ROUND_MERGE_LOOPS );
        assertEquals( 1, SpendingRoundDetector.detect( eggs( 100, 167 ) ).size() );
        assertEquals( 2, SpendingRoundDetector.detect( eggs( 100, 168 ) ).size() );
    }

    @Test
    public void eggsChainIntoOneRound() {
        final List< SpendingRound > rounds = SpendingRoundDetector.detect( eggs( 100, 160, 220 ) );
        assertEquals( 1, rounds.size() );
        assertEquals( 100, rounds.get( 0 ).getStartLoop() );
        assertEquals( 220, rounds.get( 0 ).getEndLoop() );
        assertEquals( 3, rounds.get( 0 ).getEggCount() );
    }

    @Test
    public void oneRoundHasNoGap() {
        final List< SpendingRound > rounds = SpendingRoundDetector.detect( eggs( 100, 110 ) );
        assertEquals( 0, SpendingGapFilter.filter( rounds, plenty(), NO_SUPPLY, phases( 1000, 0 ) ).size() );
        assertEquals( 0, SpendingRoundDetector.detect( eggs() ).size() );
    }

    @Test
    public void gapAcrossAPhaseBorderBelongsToItsFirstRound() {
        final List< SpendingRound > rounds = SpendingRoundDetector.detect( eggs( 900, 1100 ) );
        final List< SpendingGap > gaps = SpendingGapFilter.filter( rounds, plenty(), NO_SUPPLY, phases( 5000, 0, 1000 ) );
        assertEquals( 1, gaps.size() );
        assertEquals( LarvaGamePhase.EARLY, gaps.get( 0 ).getPhase() );
        assertEquals( 200, gaps.get( 0 ).getLengthLoops() );
    }

    @Test
    public void exactlyHalfUnusableIsKeptOneMoreIsLeftOut() {
        // rounds at 1000 and 1200; no larva from 1000 to 1100 (100 of 200 loops) -> kept
        final PlayerLarvaLives half = lives( life( 0, 1000, 'E' ), life( 1100, 1200, 'E' ), life( 1150, 5000, 'A' ) );
        List< SpendingGap > gaps = SpendingGapFilter.filter( SpendingRoundDetector.detect( half.getEggStarts() ), half, NO_SUPPLY, phases( 5000, 0 ) );
        assertEquals( 100, gaps.get( 0 ).getNoLarvaLoops() );
        assertTrue( gaps.get( 0 ).isKept() );
        // no larva from 1000 to 1101 -> left out
        final PlayerLarvaLives more = lives( life( 0, 1000, 'E' ), life( 1101, 1200, 'E' ), life( 1150, 5000, 'A' ) );
        gaps = SpendingGapFilter.filter( SpendingRoundDetector.detect( more.getEggStarts() ), more, NO_SUPPLY, phases( 5000, 0 ) );
        assertFalse( gaps.get( 0 ).isKept() );
        assertEquals( SpendingGap.Reason.NO_LARVA, gaps.get( 0 ).getReason() );
        assertEquals( 99, gaps.get( 0 ).getSubtractedLoops() );
    }

    @Test
    public void supplyBlockAndNoLarvaCountOnce() {
        final List< SpendingRound > rounds = SpendingRoundDetector.detect( eggs( 1000, 1400 ) );
        // supply block 1000-1250 (250 of 400) -> left out for supply
        List< SpendingGap > gaps = SpendingGapFilter.filter( rounds, plenty(), Arrays.asList( new int[] { 1000, 1250 } ), phases( 5000, 0 ) );
        assertEquals( SpendingGap.Reason.SUPPLY, gaps.get( 0 ).getReason() );
        assertEquals( 250, gaps.get( 0 ).getUnusableLoops() );
        // no larva 1000-1150 and a block 1100-1200: union 200 of 400 -> kept
        final PlayerLarvaLives someLarva = lives( life( 1150, 5000, 'A' ) );
        gaps = SpendingGapFilter.filter( rounds, someLarva, Arrays.asList( new int[] { 1100, 1200 } ), phases( 5000, 0 ) );
        assertEquals( 150, gaps.get( 0 ).getNoLarvaLoops() );
        assertEquals( 100, gaps.get( 0 ).getSupplyLoops() );
        assertEquals( 200, gaps.get( 0 ).getUnusableLoops() );
        assertTrue( gaps.get( 0 ).isKept() );
    }

    @Test
    public void phaseOfALoop() {
        assertEquals( LarvaGamePhase.MID, RhythmPhases.phaseOf( phases( 3000, 0, 1000, 2000 ), 1000 ) );
        assertEquals( LarvaGamePhase.LATE, RhythmPhases.phaseOf( phases( 3000, 0, 1000, 2000 ), 9000 ) ); // after the last phase
        assertNull( RhythmPhases.phaseOf( phases( 3000, 500 ), 100 ) );
    }

    @Test
    public void intervalsMergeAndOverlap() {
        final List< int[] > merged = LoopIntervals.merge( Arrays.asList( new int[] { 10, 20 }, new int[] { 15, 30 }, new int[] { 40, 40 },
                new int[] { 50, 60 } ) );
        assertEquals( 2, merged.size() );
        assertEquals( 20, LoopIntervals.overlap( merged, 0, 35 ) );
        assertEquals( 5, LoopIntervals.overlap( merged, 55, 100 ) );
        assertEquals( 0, LoopIntervals.overlap( merged, 30, 50 ) );
    }
}
