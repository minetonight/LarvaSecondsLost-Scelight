package io.github.minetonight.larvasecondslostextmod.zergproduction;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import io.github.minetonight.larvasecondslostextmod.resources.ResourceSample;
import io.github.minetonight.larvasecondslostextmod.rhythm.EggStart;
import io.github.minetonight.larvasecondslostextmod.rhythm.LarvaLife;
import io.github.minetonight.larvasecondslostextmod.rhythm.PlayerLarvaLives;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

import org.junit.Test;

/** E30-S03 and S04: larva born, natural and injected, and the capacity of a window, from hand-made timelines. */
public class ZergProductionCapacityTest {

    private static final Integer HATCH = Integer.valueOf( 900 );

    private static final Integer HATCH_2 = Integer.valueOf( 901 );

    private static int nextTag = 1;

    private static LarvaLife larva( final Integer hatchery, final int birth, final int end ) {
        return new LarvaLife( nextTag++, birth, end, LarvaLife.EndKind.EGG, hatchery );
    }

    /** 3 start larva, 2 natural, one inject (3 larva in 2 loops), and one natural larva of a second hatchery during the inject. */
    private static List< LarvaLife > lives() {
        return Arrays.asList( larva( HATCH, 0, 300 ), larva( HATCH, 0, 500 ), larva( HATCH, 0, 700 ), larva( HATCH, 240, 2000 ),
                larva( HATCH, 480, 2000 ), larva( HATCH, 1000, 2000 ), larva( HATCH, 1001, 2000 ), larva( HATCH, 1002, 2000 ),
                larva( HATCH_2, 1001, 2000 ) );
    }

    private static ZergProductionCapacity capacity() {
        final List< ZergCharge > charges = Arrays.asList( new ZergCharge( 300, ZergCharge.Kind.EGG, "Drone", Integer.valueOf( 50 ) ),
                new ZergCharge( 500, ZergCharge.Kind.EGG, "Roach", Integer.valueOf( 100 ) ),
                new ZergCharge( 600, ZergCharge.Kind.MORPH, "Baneling", Integer.valueOf( 50 ) ), new ZergCharge( 700, ZergCharge.Kind.EGG, null, null ) );
        final List< ResourceSample > samples = Arrays.asList( new ResourceSample( 0, 50, 0, 600, 0 ), new ResourceSample( 1344, 120, 30, 600, 0 ) );
        final PlayerLarvaLives lives = new PlayerLarvaLives( 1, lives(), Collections.< EggStart >emptyList(),
                new HashMap< Integer, List< String > >(), new HashMap< Integer, Integer >(), 0, 0 );
        return new ZergProductionCapacity( ZergLarvaBirths.of( lives() ), lives, charges, samples );
    }

    @Test
    public void injectBurstGivesThreeInjectedLarvaAndTheStartLarvaAreNatural() {
        final ZergLarvaBirths births = ZergLarvaBirths.of( lives() );
        assertEquals( 6, births.naturalIn( 0, 2000 ) );
        assertEquals( 3, births.injectedIn( 0, 2000 ) );
        assertEquals( 3, births.injectedIn( 1000, 1003 ) );
        assertEquals( 0, births.injectedIn( 1003, 2000 ) );
        assertEquals( 1, births.naturalIn( 1000, 1003 ) );
    }

    @Test
    public void burstOfFourGivesThreeInjectedAndOneNatural() {
        final List< LarvaLife > lives = new ArrayList<>();
        for ( final int loop : new int[] { 1000, 1001, 1002, 1005 } )
            lives.add( larva( HATCH, loop, 2000 ) );
        final ZergLarvaBirths births = ZergLarvaBirths.of( lives );
        assertEquals( 3, births.injectedIn( 0, 2000 ) );
        assertEquals( 1, births.naturalIn( 0, 2000 ) );
    }

    @Test
    public void windowComparesCapacityWithTheMoneyForLarva() {
        final ZergCapacityWindow w = capacity().window( 0, 1344, ZergProductionCapacity.DRONE_COST );
        assertEquals( 6, w.getNatural() ); // the start larva, 2 natural, and the second hatchery's
        assertEquals( 3, w.getInjected() );
        assertEquals( 3, w.getEggs() );
        assertTrue( w.isOwnMix() );
        assertEquals( 100.0d, w.getCostPerLarva(), 1e-9 ); // (50 + 100 + 50 bane) over the 2 eggs of a known unit
        assertEquals( 300.0d, w.getLarvaSpent(), 1e-9 ); // the killed egg at the cost per larva
        assertEquals( 100.0d, w.getBankChange(), 1e-9 );
        assertEquals( 900.0d, w.getCapacity(), 1e-9 );
        assertEquals( 400.0d, w.getMoneyForLarva(), 1e-9 );
        assertEquals( 2.25d, w.getRatio().doubleValue(), 1e-9 );
        assertEquals( 600.0d, w.getIncome().doubleValue(), 1e-9 );
        assertEquals( Arrays.asList( "Drone", "Roach", "Baneling" ), new ArrayList<>( w.getMix().keySet() ) );
        assertEquals( 6, w.getOnHand() ); // 3 of the 9 became eggs before 1343
    }

    @Test
    public void windowWithoutEggsUsesTheFallbackCost() {
        final ZergCapacityWindow w = capacity().window( 1000, 1344, 75.0d );
        assertFalse( w.isOwnMix() );
        assertEquals( 75.0d, w.getCostPerLarva(), 1e-9 );
        assertEquals( 4, w.getLarvaBorn() );
        assertEquals( 300.0d, w.getCapacity(), 1e-9 );
    }

    @Test
    public void noMoneyForLarvaHasNoRatio() {
        final List< ResourceSample > samples = Arrays.asList( new ResourceSample( 0, 500, 0, 600, 0 ), new ResourceSample( 1344, 100, 0, 600, 0 ) );
        final ZergProductionCapacity c = new ZergProductionCapacity( ZergLarvaBirths.of( lives() ), null, Collections.< ZergCharge >emptyList(),
                samples );
        final ZergCapacityWindow w = c.window( 0, 1344, ZergProductionCapacity.DRONE_COST );
        assertEquals( -400.0d, w.getMoneyForLarva(), 1e-9 );
        assertNull( w.getRatio() );
        assertEquals( 0, w.getOnHand() );
    }

    @Test
    public void bankIsLinearBetweenSamples() {
        assertEquals( 100.0d, capacity().bankAt( 672 ), 1e-9 );
        assertEquals( 50.0d, capacity().bankAt( -5 ), 1e-9 );
        assertEquals( 150.0d, capacity().bankAt( 5000 ), 1e-9 );
    }
}
