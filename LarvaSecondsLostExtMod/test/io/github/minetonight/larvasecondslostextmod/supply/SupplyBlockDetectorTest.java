package io.github.minetonight.larvasecondslostextmod.supply;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

public class SupplyBlockDetectorTest {

    private static final int S = SupplyUnits.ONE;

    private static final int NO_OVERLORD = Integer.MAX_VALUE;

    private static SupplySample sample( final int loop, final double used, final double made ) {
        return new SupplySample( loop, (int) Math.round( used * S ), (int) Math.round( made * S ) );
    }

    private static List< SupplyZone > detect( final List< SupplySample > samples, final List< CapChange > changes, final int[] eggs, final int[] freed,
            final int firstOverlord ) {
        final List< SupplySample > live = new ArrayList<>( samples );
        int last = -1;
        for ( final SupplySample sample : live )
            if ( !sample.isEmpty() )
                last = sample.getLoop();
        return new SupplyBlockDetector( samples, SupplyCapLedger.build( samples, changes ), changes, eggs, freed, firstOverlord, last ).detect();
    }

    @Test
    public void freeSupplyBelowOneIsABlock() {
        assertTrue( SupplyBlockDetector.isBlocked( (int) ( 65.5 * S ), 66 * S ) );
        assertTrue( SupplyBlockDetector.isBlocked( 76 * S, 66 * S ) );
        assertFalse( SupplyBlockDetector.isBlocked( 65 * S, 66 * S ) );
        assertFalse( SupplyBlockDetector.isBlocked( 200 * S, 200 * S ) );
        assertTrue( SupplyBlockDetector.isMaxed( (int) ( 199.5 * S ), 200 * S ) );
        assertTrue( SupplyBlockDetector.isMaxed( 199 * S, 200 * S ) );
        assertTrue( SupplyBlockDetector.isMaxed( (int) ( 198.5 * S ), 200 * S ) ); // lenient: 1.5 free at the cap is maxed
        assertFalse( SupplyBlockDetector.isMaxed( 198 * S, 200 * S ) );
        assertFalse( SupplyBlockDetector.isMaxed( (int) ( 198.5 * S ), 198 * S ) ); // below the cap: a block, not maxed
    }

    @Test
    public void anEggStartsTheBlockAndAnOverlordEndsIt() {
        final List< CapChange > changes = Collections.singletonList( CapChange.gain( 4000, CapChange.Provider.OVERLORD, 7 ) );
        final List< SupplyZone > zones = detect( Arrays.asList( sample( 3520, 42, 44 ), sample( 3680, 44, 44 ), sample( 3840, 44, 44 ),
                sample( 4000, 44, 44 ), sample( 4160, 45, 52 ) ), changes, new int[] { 3550, 3600 }, new int[ 0 ], 900 );
        assertEquals( 1, zones.size() );
        final SupplyZone zone = zones.get( 0 );
        assertEquals( SupplyZone.Kind.BLOCK, zone.getKind() );
        assertEquals( 3600, zone.getStartLoop() );
        assertEquals( SupplyZone.Edge.UNIT_START, zone.getStartEdge() );
        assertEquals( 4000, zone.getEndLoop() );
        assertEquals( SupplyZone.Edge.CAP_RAISE, zone.getEndEdge() );
        assertEquals( CapChange.Provider.OVERLORD, zone.getEndProvider() );
        assertEquals( 3680, zone.getFirstSample().getLoop() );
    }

    @Test
    public void aLossStartsTheBlockAndTheSecondOverlordEndsIt() {
        // 82 -> 74 (70 used: still free) -> 66 (blocked: the second loss starts it) -> 58; +8 at 5400 is not enough, +8 at 5500 is
        final List< CapChange > changes = Arrays.asList( CapChange.loss( 5000, CapChange.Provider.OVERLORD, 1, Integer.valueOf( 2 ), 0, 0 ),
                CapChange.loss( 5005, CapChange.Provider.OVERLORD, 2, Integer.valueOf( 2 ), 0, 0 ),
                CapChange.loss( 5010, CapChange.Provider.OVERLORD, 3, Integer.valueOf( 2 ), 0, 0 ),
                CapChange.gain( 5400, CapChange.Provider.OVERLORD, 4 ), CapChange.gain( 5500, CapChange.Provider.OVERLORD, 5 ) );
        final List< SupplyZone > zones = detect( Arrays.asList( sample( 4960, 70, 82 ), sample( 5120, 70, 58 ), sample( 5280, 70, 58 ),
                sample( 5440, 70, 66 ), sample( 5600, 70, 74 ) ), changes, new int[ 0 ], new int[ 0 ], 900 );
        assertEquals( 1, zones.size() );
        assertEquals( 5005, zones.get( 0 ).getStartLoop() );
        assertEquals( SupplyZone.Edge.LOSS, zones.get( 0 ).getStartEdge() );
        assertEquals( 5500, zones.get( 0 ).getEndLoop() );
    }

    @Test
    public void aLossAfterTheLastEggStartsTheBlockWhenTheEggDidNotFillTheCap() {
        // 192 cap; eggs bring 186 to 188 (not blocked); overlords die at 21109 (192 -> 184): blocked from the loss
        final List< CapChange > changes = Collections.singletonList( CapChange.loss( 21109, CapChange.Provider.OVERLORD, 1, Integer.valueOf( 2 ), 0, 0 ) );
        final List< SupplyZone > zones = detect( Arrays.asList( sample( 20800, 180, 192 ), sample( 20960, 186, 192 ), sample( 21120, 188, 184 ),
                sample( 21280, 188, 184 ), sample( 21440, 180, 184 ) ), changes, new int[] { 21016 }, new int[] { 21300 }, 900 );
        assertEquals( 21109, zones.get( 0 ).getStartLoop() );
        assertEquals( SupplyZone.Edge.LOSS, zones.get( 0 ).getStartEdge() );
        // the egg filled the cap before the loss: the egg starts it
        final List< SupplyZone > byEgg = detect( Arrays.asList( sample( 20800, 180, 192 ), sample( 20960, 186, 192 ), sample( 21120, 192, 184 ),
                sample( 21280, 188, 184 ), sample( 21440, 180, 184 ) ), changes, new int[] { 21016 }, new int[] { 21300 }, 900 );
        assertEquals( 21016, byEgg.get( 0 ).getStartLoop() );
    }

    @Test
    public void aHatcheryOrFreedSupplyEndsTheBlock() {
        final List< SupplyZone > byHatchery = detect( Arrays.asList( sample( 2560, 21, 22 ), sample( 2720, 22, 22 ), sample( 2880, 22, 28 ) ),
                Collections.singletonList( CapChange.gain( 2800, CapChange.Provider.TOWN_HALL, 5 ) ), new int[] { 2600 }, new int[ 0 ], 900 );
        assertEquals( CapChange.Provider.TOWN_HALL, byHatchery.get( 0 ).getEndProvider() );
        assertEquals( 2800, byHatchery.get( 0 ).getEndLoop() );
        final List< SupplyZone > byFreed = detect( Arrays.asList( sample( 2560, 21, 22 ), sample( 2720, 22, 22 ), sample( 2880, 21, 22 ) ),
                Collections.< CapChange >emptyList(), new int[] { 2600 }, new int[] { 2700, 2750 }, 900 );
        assertEquals( SupplyZone.Edge.SUPPLY_FREED, byFreed.get( 0 ).getEndEdge() );
        assertEquals( 2750, byFreed.get( 0 ).getEndLoop() );
        assertNull( byFreed.get( 0 ).getEndProvider() );
    }

    @Test
    public void noEventMeansTheMiddleAndTheGameEndClosesAnOpenBlock() {
        final List< SupplyZone > zones = detect( Arrays.asList( sample( 1000, 30, 36 ), sample( 1160, 36, 36 ), sample( 1320, 36, 36 ) ),
                Collections.< CapChange >emptyList(), new int[ 0 ], new int[ 0 ], 900 );
        assertEquals( 1080, zones.get( 0 ).getStartLoop() );
        assertEquals( SupplyZone.Edge.MIDDLE, zones.get( 0 ).getStartEdge() );
        assertEquals( 1320, zones.get( 0 ).getEndLoop() );
        assertEquals( SupplyZone.Edge.GAME_END, zones.get( 0 ).getEndEdge() );
    }

    @Test
    public void theFirstBlockBeforeTheFirstOverlordIsTheOpening() {
        final List< SupplyZone > zones = detect( Arrays.asList( sample( 160, 13, 14 ), sample( 320, 14, 14 ), sample( 480, 15, 14 ), sample( 960, 16, 22 ) ),
                Collections.singletonList( CapChange.gain( 882, CapChange.Provider.OVERLORD, 9 ) ), new int[] { 250 }, new int[ 0 ], 882 );
        assertEquals( SupplyZone.Kind.OPENING, zones.get( 0 ).getKind() );
        assertEquals( 250, zones.get( 0 ).getStartLoop() );
        assertEquals( 882, zones.get( 0 ).getEndLoop() );
        final List< SupplyZone > later = detect( Arrays.asList( sample( 160, 13, 14 ), sample( 320, 14, 14 ), sample( 480, 16, 22 ) ),
                Collections.< CapChange >emptyList(), new int[ 0 ], new int[ 0 ], NO_OVERLORD );
        assertEquals( SupplyZone.Kind.OPENING, later.get( 0 ).getKind() );
    }

    @Test
    public void maxedTurnsIntoABlockAfterALoss() {
        final List< CapChange > changes = Collections.singletonList( CapChange.loss( 20100, CapChange.Provider.OVERLORD, 1, Integer.valueOf( 2 ), 0, 0 ) );
        final List< SupplyZone > zones = detect( Arrays.asList( sample( 19840, 196, 204 ), sample( 20000, 200, 204 ), sample( 20160, 200, 196 ),
                sample( 20320, 190, 196 ) ), changes, new int[] { 19900 }, new int[] { 20200 }, 900 );
        assertEquals( 2, zones.size() );
        assertEquals( SupplyZone.Kind.MAXED, zones.get( 0 ).getKind() );
        assertEquals( 19900, zones.get( 0 ).getStartLoop() );
        assertEquals( 20100, zones.get( 0 ).getEndLoop() );
        assertEquals( SupplyZone.Kind.BLOCK, zones.get( 1 ).getKind() );
        assertEquals( 20100, zones.get( 1 ).getStartLoop() );
        assertEquals( SupplyZone.Edge.CAP_CHANGE, zones.get( 1 ).getStartEdge() );
        assertEquals( 20200, zones.get( 1 ).getEndLoop() );
    }

    @Test
    public void samplesAfterThePlayerLeftAreIgnored() {
        final List< SupplyZone > zones = detect( Arrays.asList( sample( 1000, 30, 36 ), sample( 1160, 36, 36 ), sample( 1320, 0, 0 ),
                sample( 1480, 0, 0 ) ), Collections.< CapChange >emptyList(), new int[ 0 ], new int[ 0 ], 900 );
        assertEquals( 1, zones.size() );
        assertEquals( 1160, zones.get( 0 ).getEndLoop() );
    }
}
