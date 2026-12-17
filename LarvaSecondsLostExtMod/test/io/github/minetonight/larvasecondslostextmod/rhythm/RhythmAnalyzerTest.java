package io.github.minetonight.larvasecondslostextmod.rhythm;

import static io.github.minetonight.larvasecondslostextmod.rhythm.RhythmTestData.phases;
import static io.github.minetonight.larvasecondslostextmod.rhythm.RhythmTestData.snapshot;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import io.github.minetonight.larvasecondslostextmod.LarvaGamePhase;
import io.github.minetonight.larvasecondslostextmod.LarvaPlayerResourceSnapshot;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

/** E22-S05: could-spend, round content, and one player through the facade. */
public class RhythmAnalyzerTest {

    @Test
    public void couldSpend() {
        assertFalse( RhythmAnalyzer.couldSpend( 0, snapshot( 0, 500, 20, 30 ) ) ); // no larva left
        assertFalse( RhythmAnalyzer.couldSpend( 2, snapshot( 0, 49, 20, 30 ) ) );
        assertTrue( RhythmAnalyzer.couldSpend( 2, snapshot( 0, 50, 29, 30 ) ) ); // one free supply
        assertFalse( RhythmAnalyzer.couldSpend( 2, snapshot( 0, 50, 29.5, 30 ) ) ); // blocked
        assertTrue( RhythmAnalyzer.couldSpend( 2, snapshot( 0, 100, 30, 30 ) ) ); // blocked, but an overlord is possible
        assertFalse( RhythmAnalyzer.couldSpend( 2, snapshot( 0, 60, 199.5, 210 ) ) ); // cap counts only up to 200
        assertFalse( RhythmAnalyzer.couldSpend( 2, null ) ); // no snapshot after the round
        assertFalse( RhythmAnalyzer.couldSpend( 11, snapshot( 0, 720, 200, 200 ) ) ); // maxed: an overlord adds nothing at the 200 cap
        assertFalse( RhythmAnalyzer.couldSpend( 3, snapshot( 0, 900, 199.5, 216 ) ) );
        assertTrue( RhythmAnalyzer.couldSpend( 3, snapshot( 0, 60, 198, 216 ) ) ); // two free supply below 200
        assertFalse( RhythmAnalyzer.couldSpend( 3, snapshot( 0, 900, 198.5, 216 ) ) ); // maxed from 198.5: 1.5 free does not count
        assertFalse( RhythmAnalyzer.couldSpend( 3, snapshot( 0, 900, 199, 200 ) ) );
        assertTrue( RhythmAnalyzer.couldSpend( 3, snapshot( 0, 100, 198.5, 198 ) ) ); // below the cap: not maxed, an overlord helps
        assertTrue( RhythmAnalyzer.couldSpend( 3, snapshot( 0, 100, 190, 192 ) ) ); // blocked below the cap: an overlord helps
    }

    @Test
    public void maxed() {
        assertTrue( RhythmAnalyzer.isMaxed( snapshot( 0, 720, 200, 200 ) ) );
        assertTrue( RhythmAnalyzer.isMaxed( snapshot( 0, 720, 199.5, 208 ) ) );
        assertTrue( RhythmAnalyzer.isMaxed( snapshot( 0, 720, 199, 200 ) ) ); // one free supply still counts as maxed
        assertTrue( RhythmAnalyzer.isMaxed( snapshot( 0, 720, 198.5, 200 ) ) );
        assertFalse( RhythmAnalyzer.isMaxed( snapshot( 0, 720, 198, 200 ) ) ); // two free supply
        assertFalse( RhythmAnalyzer.isMaxed( snapshot( 0, 720, 192, 192 ) ) ); // blocked, not maxed
        assertFalse( RhythmAnalyzer.isMaxed( null ) );
    }

    @Test
    public void firstSnapshotAtOrAfter() {
        final List< LarvaPlayerResourceSnapshot > snaps = Arrays.asList( snapshot( 160, 0, 1, 2 ), snapshot( 320, 0, 1, 2 ) );
        assertEquals( 160, RhythmAnalyzer.firstAtOrAfter( snaps, 160 ).getLoop() );
        assertEquals( 320, RhythmAnalyzer.firstAtOrAfter( snaps, 161 ).getLoop() );
        assertNull( RhythmAnalyzer.firstAtOrAfter( snaps, 321 ) );
    }

    @Test
    public void roundContentLarvaLeftAndStats() {
        final LarvaLifeCollector c = new LarvaLifeCollector();
        final Integer p = Integer.valueOf( 1 );
        for ( int tag = 1; tag <= 6; tag++ )
            c.onStart( 0, tag, p, "Larva", null, null, true );
        c.onTypeChange( 100, 1, "Egg" );
        c.onTypeChange( 110, 2, "Egg" );
        c.onTypeChange( 120, 3, "Egg" );
        c.onTypeChange( 130, 4, "Egg" ); // round 1: 4 eggs, 2 larva left
        c.onStart( 372, 21, p, "Drone", Integer.valueOf( 1 ), "LarvaTrain", true );
        c.onStart( 372, 22, p, "Drone", Integer.valueOf( 2 ), "LarvaTrain", true );
        c.onStart( 372, 23, p, "Zergling", Integer.valueOf( 3 ), "LarvaTrain", true );
        c.onStart( 372, 24, p, "Zergling", Integer.valueOf( 3 ), "LarvaTrain", true );
        c.onDied( 200, 4 ); // a killed egg
        c.onTypeChange( 600, 5, "Egg" ); // round 2, still an egg at the end
        final PlayerLarvaLives lives = c.finish( 700 ).get( p );
        final PlayerRhythmAnalysis analysis = RhythmAnalyzer.analyzePlayer( lives, Collections.< int[] >emptyList(), phases( 700, 0 ),
                Arrays.asList( snapshot( 160, 120, 10, 14 ), snapshot( 640, 20, 13, 14 ) ) );
        assertEquals( 2, analysis.getRounds().size() );
        final RoundSnapshot first = analysis.getSnapshots().get( 0 );
        assertEquals( 2, first.getLarvaLeft() );
        assertTrue( first.isCouldSpend() );
        assertEquals( 160, first.getSnapshot().getLoop() );
        assertEquals( Integer.valueOf( 2 ), first.getHatchedTypeCounts().get( "Drone" ) );
        assertEquals( Integer.valueOf( 2 ), first.getHatchedTypeCounts().get( "Zergling" ) );
        assertEquals( 1, first.getKilledEggs() );
        final RoundSnapshot second = analysis.getSnapshots().get( 1 );
        assertEquals( 1, second.getLarvaLeft() );
        assertFalse( second.isCouldSpend() ); // 20 minerals
        assertEquals( 1, second.getUnhatchedEggs() );
        final RhythmPhaseStats early = analysis.getPhaseStats( LarvaGamePhase.EARLY );
        assertEquals( 2, early.getRounds() );
        assertEquals( 1, early.getKeptGaps() );
        assertEquals( 500.0, early.getSpendingGapLoops().doubleValue(), 1e-9 );
        assertEquals( 5, early.getWaitedLarva() );
        assertEquals( 1, early.getUnusedLarva() );
        assertNull( analysis.getPhaseStats( LarvaGamePhase.MID ) );
    }

    @Test
    public void roundEndingInAMaxedZoneCouldNotSpend() {
        final LarvaLifeCollector c = new LarvaLifeCollector();
        final Integer p = Integer.valueOf( 1 );
        for ( int tag = 1; tag <= 5; tag++ )
            c.onStart( 0, tag, p, "Larva", null, null, true );
        c.onTypeChange( 100, 1, "Egg" );
        c.onTypeChange( 110, 2, "Egg" ); // the round's last egg maxes the player out; 3 larva left
        final PlayerLarvaLives lives = c.finish( 700 ).get( p );
        // units died before the snapshot: it shows free supply and minerals, but at the round end the player was maxed
        final List< LarvaPlayerResourceSnapshot > snaps = Arrays.asList( snapshot( 160, 900, 190, 200 ) );
        final List< int[] > maxed = Collections.singletonList( new int[] { 110, 150 } );
        final RoundSnapshot inZone = RhythmAnalyzer.analyzePlayer( lives, maxed, maxed, phases( 700, 0 ), snaps ).getSnapshots().get( 0 );
        assertFalse( inZone.isCouldSpend() );
        assertTrue( inZone.isMaxedAtEnd() );
        final RoundSnapshot noZones = RhythmAnalyzer.analyzePlayer( lives, Collections.< int[] >emptyList(), phases( 700, 0 ), snaps ).getSnapshots()
                .get( 0 );
        assertTrue( noZones.isCouldSpend() );
        assertFalse( noZones.isMaxedAtEnd() );
        final RoundSnapshot afterZone = RhythmAnalyzer.analyzePlayer( lives, Collections.< int[] >emptyList(),
                Collections.singletonList( new int[] { 50, 110 } ), phases( 700, 0 ), snaps ).getSnapshots().get( 0 ); // [start, end)
        assertTrue( afterZone.isCouldSpend() );
    }
}
