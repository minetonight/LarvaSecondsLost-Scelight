package io.github.minetonight.larvasecondslostextmod.rhythm;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.junit.Test;

/** E22-S02: larva lives from synthetic tracker facts. */
public class LarvaLifeCollectorTest {

    private static final Integer P1 = Integer.valueOf( 1 );

    private static final Integer HATCH = Integer.valueOf( 900 );

    private static int tag( final int index, final int recycle ) {
        return index << 18 | recycle;
    }

    private static void larva( final LarvaLifeCollector c, final int loop, final int tag ) {
        c.onStart( loop, tag, P1, "Larva", HATCH, null, true );
    }

    @Test
    public void birthToEggToHatch() {
        final LarvaLifeCollector c = new LarvaLifeCollector();
        larva( c, 100, 5 );
        c.onTypeChange( 300, 5, "Egg" );
        c.onStart( 572, 77, P1, "Drone", Integer.valueOf( 5 ), "LarvaTrain", true );
        c.onTypeChange( 572, 5, "Larva" ); // the egg tag turns back into a larva when it hatches (Epic 21 F-1)
        final PlayerLarvaLives lives = c.finish( 2000 ).get( P1 );
        assertEquals( 1, lives.getLives().size() );
        final LarvaLife life = lives.getLives().get( 0 );
        assertEquals( LarvaLife.EndKind.EGG, life.getEndKind() );
        assertEquals( 200, life.getWaitLoops() );
        assertEquals( HATCH, life.getCreatorTag() );
        // 2026-12-17: the drone was in production from the egg start to its birth (the supply tooltips' drones in eggs)
        assertEquals( 1, lives.getDroneEggs().size() );
        assertEquals( 300, lives.getDroneEggs().get( 0 )[ 0 ] );
        assertEquals( 572, lives.getDroneEggs().get( 0 )[ 1 ] );
        assertEquals( 1, lives.getEggStarts().size() );
        assertEquals( 300, lives.getEggStarts().get( 0 ).getLoop() );
        assertEquals( Arrays.asList( "Drone" ), lives.getHatchedTypesByEggTag().get( Integer.valueOf( 5 ) ) );
        assertEquals( 0, lives.getEggStartsWithoutBirth() );
    }

    @Test
    public void deathAliveAndOther() {
        final LarvaLifeCollector c = new LarvaLifeCollector();
        larva( c, 10, 1 );
        larva( c, 20, 2 );
        larva( c, 30, 3 );
        c.onDied( 50, 1 );
        c.onTypeChange( 60, 3, "Cocoon" );
        final PlayerLarvaLives lives = c.finish( 500 ).get( P1 );
        assertEquals( LarvaLife.EndKind.DIED, lives.getLives().get( 0 ).getEndKind() );
        assertEquals( 50, lives.getLives().get( 0 ).getEndLoop() );
        assertEquals( LarvaLife.EndKind.ALIVE, lives.getLives().get( 1 ).getEndKind() );
        assertEquals( 500, lives.getLives().get( 1 ).getEndLoop() );
        assertEquals( LarvaLife.EndKind.OTHER, lives.getLives().get( 2 ).getEndKind() );
        assertEquals( 1, lives.getOtherEnds() );
        assertEquals( 0, lives.getEggStarts().size() );
    }

    @Test
    public void recycledTagIndexGivesTwoLives() {
        final LarvaLifeCollector c = new LarvaLifeCollector();
        larva( c, 10, tag( 7, 1 ) );
        c.onTypeChange( 40, tag( 7, 1 ), "Egg" );
        larva( c, 50, tag( 7, 2 ) );
        c.onTypeChange( 90, tag( 7, 2 ), "Egg" );
        final List< LarvaLife > lives = c.finish( 100 ).get( P1 ).getLives();
        assertEquals( 2, lives.size() );
        assertEquals( 30, lives.get( 0 ).getWaitLoops() );
        assertEquals( 40, lives.get( 1 ).getWaitLoops() );
    }

    @Test
    public void eggStartWithoutBirthStillCounts() {
        final LarvaLifeCollector c = new LarvaLifeCollector();
        c.onStart( 0, 8, P1, "Something", null, null, true );
        c.onTypeChange( 70, 8, "Egg" );
        final PlayerLarvaLives lives = c.finish( 100 ).get( P1 );
        assertEquals( 1, lives.getEggStarts().size() );
        assertEquals( 1, lives.getEggStartsWithoutBirth() );
        assertEquals( 0, lives.getLives().size() );
    }

    @Test
    public void killedEggAndZerglingPair() {
        final LarvaLifeCollector c = new LarvaLifeCollector();
        larva( c, 0, 1 );
        larva( c, 0, 2 );
        c.onTypeChange( 100, 1, "Egg" );
        c.onTypeChange( 100, 2, "Egg" );
        c.onDied( 150, 1 );
        c.onStart( 450, 31, P1, "Zergling", Integer.valueOf( 2 ), "LarvaTrain", true );
        c.onStart( 450, 32, P1, "Zergling", Integer.valueOf( 2 ), "LarvaTrain", true );
        final PlayerLarvaLives lives = c.finish( 600 ).get( P1 );
        assertEquals( Integer.valueOf( 150 ), lives.getEggDeathLoopByTag().get( Integer.valueOf( 1 ) ) );
        assertEquals( Arrays.asList( "Zergling", "Zergling" ), lives.getHatchedTypesByEggTag().get( Integer.valueOf( 2 ) ) );
        assertNull( lives.getHatchedTypesByEggTag().get( Integer.valueOf( 1 ) ) );
    }

    @Test
    public void playersAreSeparate() {
        final LarvaLifeCollector c = new LarvaLifeCollector();
        larva( c, 0, 1 );
        c.onStart( 0, 2, Integer.valueOf( 2 ), "Larva", null, null, true );
        c.onTypeChange( 50, 2, "Egg" );
        final Map< Integer, PlayerLarvaLives > byPlayer = c.finish( 100 );
        assertEquals( 0, byPlayer.get( P1 ).getEggStarts().size() );
        assertEquals( 1, byPlayer.get( Integer.valueOf( 2 ) ).getEggStarts().size() );
    }

    @Test
    public void nullEventsGiveNoPlayers() {
        assertEquals( 0, LarvaLifeCollector.collect( null, 100 ).size() );
    }
}
