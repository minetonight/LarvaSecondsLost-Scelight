package io.github.minetonight.larvasecondslostextmod.zergproduction;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import io.github.minetonight.larvasecondslostextmod.production.TrainTimeTable;

import java.util.List;

import org.junit.Test;

/** E30-S02: egg and morph charges from synthetic tracker facts, in the order the game writes them. */
public class ZergChargeCollectorTest {

    private static final Integer P1 = Integer.valueOf( 1 );

    private static final int BUILD = 95841;

    private static ZergChargeCollector collector() {
        return new ZergChargeCollector( TrainTimeTable.packaged(), BUILD );
    }

    /** A larva of P1 that becomes an egg at {@code loop}. */
    private static void egg( final ZergChargeCollector c, final int tag, final int loop ) {
        c.onStart( tag, P1, "Larva", Integer.valueOf( 900 ), null );
        c.onTypeChange( loop, tag, "Egg" );
    }

    /** The egg hatches: the unit's birth, then the egg turns back to a larva and dies in the same loop. */
    private static void hatch( final ZergChargeCollector c, final int eggTag, final int unitTag, final String type, final int loop ) {
        c.onStart( unitTag, P1, type, Integer.valueOf( eggTag ), "LarvaTrain" );
        c.onTypeChange( loop, eggTag, "Larva" );
        c.onDied( loop, eggTag );
    }

    @Test
    public void hatchedEggIsChargedAtItsStartWithWhatHatched() {
        final ZergChargeCollector c = collector();
        egg( c, 5, 300 );
        hatch( c, 5, 77, "Roach", 700 );
        final List< ZergCharge > charges = c.finish().get( P1 );
        assertEquals( 1, charges.size() );
        assertEquals( 300, charges.get( 0 ).getLoop() );
        assertTrue( charges.get( 0 ).isEgg() );
        assertEquals( "Roach", charges.get( 0 ).getUnitType() );
        assertEquals( Integer.valueOf( 100 ), charges.get( 0 ).getCost() );
    }

    @Test
    public void zerglingEggIsOneChargeForThePair() {
        final ZergChargeCollector c = collector();
        egg( c, 5, 300 );
        c.onStart( 77, P1, "Zergling", Integer.valueOf( 5 ), "LarvaTrain" );
        c.onStart( 78, P1, "Zergling", Integer.valueOf( 5 ), "LarvaTrain" );
        c.onTypeChange( 700, 5, "Larva" );
        c.onDied( 700, 5 );
        final List< ZergCharge > charges = c.finish().get( P1 );
        assertEquals( 1, charges.size() );
        assertEquals( Integer.valueOf( 50 ), charges.get( 0 ).getCost() );
    }

    @Test
    public void cancelledEggIsNoCharge() {
        final ZergChargeCollector c = collector();
        egg( c, 5, 300 );
        c.onTypeChange( 350, 5, "Larva" ); // cancelled: back to a larva without a birth
        assertNull( c.finish().get( P1 ) );
    }

    @Test
    public void killedEggAndOpenEggAreChargedWithAnUnknownCost() {
        final ZergChargeCollector c = collector();
        egg( c, 5, 300 );
        c.onDied( 400, 5 );
        egg( c, 6, 500 );
        final List< ZergCharge > charges = c.finish().get( P1 );
        assertEquals( 2, charges.size() );
        assertNull( charges.get( 0 ).getUnitType() );
        assertNull( charges.get( 0 ).getCost() );
        assertEquals( 500, charges.get( 1 ).getLoop() );
    }

    @Test
    public void finishedMorphIsChargedAtItsStart() {
        final ZergChargeCollector c = collector();
        egg( c, 5, 300 );
        hatch( c, 5, 77, "Zergling", 700 );
        c.onTypeChange( 1000, 77, "BanelingCocoon" );
        c.onTypeChange( 1300, 77, "Baneling" );
        final List< ZergCharge > charges = c.finish().get( P1 );
        assertEquals( 2, charges.size() );
        final ZergCharge morph = charges.get( 1 );
        assertEquals( ZergCharge.Kind.MORPH, morph.getKind() );
        assertEquals( 1000, morph.getLoop() );
        assertEquals( "Baneling", morph.getUnitType() );
        assertEquals( Integer.valueOf( 50 ), morph.getCost() );
    }

    @Test
    public void cancelledMorphIsNoChargeAndKilledCocoonIsCharged() {
        final ZergChargeCollector c = collector();
        c.onStart( 77, P1, "Roach", null, null );
        c.onTypeChange( 1000, 77, "RavagerCocoon" );
        c.onTypeChange( 1100, 77, "Roach" ); // cancelled
        c.onTypeChange( 1200, 77, "RavagerCocoon" );
        c.onDied( 1250, 77 ); // killed during the morph: the money is gone
        final List< ZergCharge > charges = c.finish().get( P1 );
        assertEquals( 1, charges.size() );
        assertEquals( 1200, charges.get( 0 ).getLoop() );
        assertEquals( "Ravager", charges.get( 0 ).getUnitType() );
        assertEquals( Integer.valueOf( 100 ), charges.get( 0 ).getCost() );
    }

    @Test
    public void overseerFromATransportOverlordIsAnOverseerMorph() {
        final ZergChargeCollector c = collector();
        c.onStart( 77, P1, "OverlordTransport", null, null );
        c.onTypeChange( 1000, 77, "OverlordCocoon" );
        c.onTypeChange( 1300, 77, "Overseer" );
        assertEquals( Integer.valueOf( 100 ), c.finish().get( P1 ).get( 0 ).getCost() );
    }

    @Test
    public void otherPlayersAndUnownedUnitsStayApart() {
        final ZergChargeCollector c = collector();
        c.onStart( 5, Integer.valueOf( 2 ), "Larva", null, null );
        c.onTypeChange( 300, 5, "Egg" );
        c.onStart( 77, Integer.valueOf( 2 ), "Drone", Integer.valueOf( 5 ), "LarvaTrain" );
        c.onStart( 6, null, "Larva", null, null );
        c.onTypeChange( 300, 6, "Egg" );
        assertNull( c.finish().get( P1 ) );
    }
}
