package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.junit.Test;

/** Unit tests for {@link LarvaMilestoneCalculator} (synthetic data only). */
public class LarvaMilestoneCalculatorTest {

    private static final int SCALE = 4096;

    private static LarvaPlayerResourceSnapshot snap( final int loop, final Integer foodUsed, final Integer workers ) {
        return new LarvaPlayerResourceSnapshot( "P", loop, "t", 0, 0, foodUsed, null, workers );
    }

    private static Map< LarvaMilestone, Integer > compute( final List< LarvaPlayerResourceSnapshot > s ) {
        return LarvaMilestoneCalculator.compute( s );
    }

    @Test
    public void supply100IsFirstSnapshotAtOrAboveThreshold() {
        final Map< LarvaMilestone, Integer > m = compute( Arrays.asList( snap( 1000, 99 * SCALE, 10 ), snap( 1160, 100 * SCALE, 10 ),
                snap( 1320, 120 * SCALE, 10 ) ) );
        assertEquals( Integer.valueOf( 1160 ), m.get( LarvaMilestone.SUPPLY_100 ) );
    }

    @Test
    public void fixedPointBoundaryJustBelowThresholdDoesNotQualify() {
        final Map< LarvaMilestone, Integer > m = compute( Arrays.asList( snap( 1000, 100 * SCALE - 1, 10 ) ) );
        assertTrue( m.isEmpty() );
    }

    @Test
    public void supply200NeverReachedIsAbsent() {
        final Map< LarvaMilestone, Integer > m = compute( Arrays.asList( snap( 1000, 150 * SCALE, 10 ), snap( 2000, 199 * SCALE, 10 ) ) );
        assertEquals( Integer.valueOf( 1000 ), m.get( LarvaMilestone.SUPPLY_100 ) );
        assertTrue( !m.containsKey( LarvaMilestone.SUPPLY_200 ) );
    }

    @Test
    public void supply200CountsFrom199AndAHalf() {
        final Map< LarvaMilestone, Integer > m = compute( Arrays.asList( snap( 4000, 199 * SCALE + SCALE / 2 - 1, 10 ),
                snap( 5000, 199 * SCALE + SCALE / 2, 10 ) ) );
        assertEquals( Integer.valueOf( 5000 ), m.get( LarvaMilestone.SUPPLY_200 ) );
    }

    @Test
    public void supply200ReachedExactlyAtThreshold() {
        final Map< LarvaMilestone, Integer > m = compute( Arrays.asList( snap( 5000, 200 * SCALE, 10 ) ) );
        assertEquals( Integer.valueOf( 5000 ), m.get( LarvaMilestone.SUPPLY_200 ) );
    }

    @Test
    public void emptyAndNullListsGiveNoMilestones() {
        assertTrue( compute( Collections.< LarvaPlayerResourceSnapshot >emptyList() ).isEmpty() );
        assertTrue( compute( null ).isEmpty() );
        assertTrue( compute( Arrays.asList( snap( 1, null, null ) ) ).isEmpty() );
    }

    @Test
    public void droneSnapshotScanUsesGreaterOrEqualAndFirstReachWins() {
        final Map< LarvaMilestone, Integer > m = compute( Arrays.asList( snap( 100, 0, 65 ), snap( 200, 0, 66 ), snap( 300, 0, 60 ),
                snap( 400, 0, 70 ), snap( 500, 0, 80 ) ) );
        assertEquals( Integer.valueOf( 200 ), m.get( LarvaMilestone.DRONES_66 ) );
        assertEquals( Integer.valueOf( 500 ), m.get( LarvaMilestone.DRONES_80 ) );
    }

    @Test
    public void droneMilestonesIgnoreTheZeroSamplesAfterAPlayerLeft() {
        final Map< LarvaMilestone, Integer > m = compute( Arrays.asList( snap( 100, 0, 70 ), snap( 260, 0, 0 ), snap( 420, 0, 0 ) ) );
        assertEquals( Integer.valueOf( 100 ), m.get( LarvaMilestone.DRONES_66 ) );
        assertNull( m.get( LarvaMilestone.DRONES_80 ) );
    }

    @Test
    public void unsortedSnapshotsStillGiveEarliestLoop() {
        final Map< LarvaMilestone, Integer > m = compute( Arrays.asList( snap( 900, 100 * SCALE, 0 ), snap( 300, 101 * SCALE, 0 ) ) );
        assertEquals( Integer.valueOf( 300 ), m.get( LarvaMilestone.SUPPLY_100 ) );
    }

    /** E20-S01: 44 and 55 drones and 150 supply use the same rule (first sample at or above the threshold). */
    @Test
    public void newMilestonesUseTheSameRule() {
        final Map< LarvaMilestone, Integer > m = compute( Arrays.asList( snap( 6080, 120 * SCALE, 43 ), snap( 6240, 149 * SCALE, 44 ),
                snap( 6400, 150 * SCALE, 54 ), snap( 6560, 150 * SCALE, 55 ) ) );
        assertEquals( Integer.valueOf( 6240 ), m.get( LarvaMilestone.DRONES_44 ) );
        assertEquals( Integer.valueOf( 6560 ), m.get( LarvaMilestone.DRONES_55 ) );
        assertEquals( Integer.valueOf( 6400 ), m.get( LarvaMilestone.SUPPLY_150 ) );
        assertEquals( Integer.valueOf( 6080 ), m.get( LarvaMilestone.SUPPLY_100 ) );
        assertNull( m.get( LarvaMilestone.DRONES_66 ) );
    }

    @Test
    public void resultIsInDisplayOrder() {
        final List< LarvaMilestone > order = new ArrayList<>( Arrays.asList( LarvaMilestone.values() ) );
        assertEquals( Arrays.asList( LarvaMilestone.QUEENS_4, LarvaMilestone.DRONES_44, LarvaMilestone.QUEENS_6, LarvaMilestone.DRONES_55,
                LarvaMilestone.SUPPLY_100, LarvaMilestone.DRONES_66,
                LarvaMilestone.SUPPLY_150, LarvaMilestone.DRONES_80, LarvaMilestone.SUPPLY_200 ), order );
        final Map< LarvaMilestone, Integer > m = LarvaMilestoneCalculator.compute( Arrays.asList( snap( 1, 200 * SCALE, 80 ) ),
                Arrays.asList( 1, 2, 3, 4, 5, 6 ) );
        assertEquals( order, new ArrayList<>( m.keySet() ) );
    }

    /** 2026-12-19: the Nth queen milestone is the Nth queen birth, in any input order; fewer queens leave it out. */
    @Test
    public void queenMilestonesAreTheNthQueenBirth() {
        final Map< LarvaMilestone, Integer > m = LarvaMilestoneCalculator.compute( null, Arrays.asList( 5000, 1200, 3000, 1300, 4100, null ) );
        assertEquals( Integer.valueOf( 4100 ), m.get( LarvaMilestone.QUEENS_4 ) );
        assertNull( m.get( LarvaMilestone.QUEENS_6 ) );
        final Map< LarvaMilestone, Integer > six = LarvaMilestoneCalculator.compute( null, Arrays.asList( 5000, 1200, 3000, 1300, 4100, 6000, 7000 ) );
        assertEquals( Integer.valueOf( 6000 ), six.get( LarvaMilestone.QUEENS_6 ) );
        assertNull( LarvaMilestoneCalculator.compute( null ).get( LarvaMilestone.QUEENS_4 ) );
    }

    /** 2026-12-19: a Terran or Protoss player has no queen milestones. */
    @Test
    public void terranAndProtossHaveNoQueenMilestones() {
        assertEquals( LarvaMilestone.values().length, LarvaMilestone.of( LarvaRace.ZERG ).length );
        assertEquals( LarvaMilestone.values().length, LarvaMilestone.of( null ).length );
        for ( final LarvaMilestone milestone : LarvaMilestone.of( LarvaRace.TERRAN ) )
            assertNotEquals( LarvaMilestone.Kind.QUEENS, milestone.getKind() );
        assertEquals( LarvaMilestone.values().length - 2, LarvaMilestone.of( LarvaRace.PROTOSS ).length );
    }

    /** E23-S12: the same milestones for a Terran or Protoss player, with race labels. */
    @Test
    public void workerMilestonesNameTheRacesWorkers() {
        assertEquals( "44 SCVs", LarvaMilestone.DRONES_44.getLabel( LarvaRace.TERRAN ) );
        assertEquals( "44 probes", LarvaMilestone.DRONES_44.getLabel( LarvaRace.PROTOSS ) );
        assertEquals( "44 drones", LarvaMilestone.DRONES_44.getLabel( LarvaRace.ZERG ) );
        assertEquals( "150 supply", LarvaMilestone.SUPPLY_150.getLabel( LarvaRace.TERRAN ) );
        assertEquals( "66 drones", LarvaMilestone.DRONES_66.getLabel( null ) );
    }
}
