package io.github.minetonight.larvasecondslostextmod.rhythm;

import static io.github.minetonight.larvasecondslostextmod.rhythm.RhythmTestData.life;
import static io.github.minetonight.larvasecondslostextmod.rhythm.RhythmTestData.lives;
import static org.junit.Assert.assertEquals;

import java.util.Arrays;

import org.junit.Test;

/** E22-S02: the larva count step function. */
public class PlayerLarvaLivesTest {

    @Test
    public void countAtBirthAndEggLoops() {
        final PlayerLarvaLives lives = lives( life( 100, 300, 'E' ), life( 100, 400, 'E' ), life( 200, 300, 'E' ) );
        assertEquals( 0, lives.larvaCountAt( 99 ) );
        assertEquals( 2, lives.larvaCountAt( 100 ) ); // two born at the same loop
        assertEquals( 3, lives.larvaCountAt( 299 ) );
        assertEquals( 1, lives.larvaCountAt( 300 ) ); // an egg at L no longer counts at L
        assertEquals( 0, lives.larvaCountAt( 400 ) );
    }

    @Test
    public void noLarvaLoops() {
        final PlayerLarvaLives lives = lives( life( 100, 200, 'E' ), life( 300, 500, 'E' ) );
        assertEquals( 200, lives.noLarvaLoops( 0, 400 ) ); // none in 0-100 and in 200-300
    }

    @Test
    public void noLarvaIntervalsAndEdges() {
        final PlayerLarvaLives lives = lives( life( 100, 200, 'E' ), life( 300, 500, 'E' ) );
        assertEquals( 3, lives.getNoLarvaIntervals().size() );
        assertEquals( Arrays.toString( new int[] { 0, 100 } ), Arrays.toString( lives.getNoLarvaIntervals().get( 0 ) ) );
        assertEquals( 100, lives.noLarvaLoops( 200, 300 ) );
        assertEquals( 50, lives.noLarvaLoops( 250, 350 ) );
        assertEquals( 0, lives.noLarvaLoops( 100, 200 ) );
        assertEquals( 70, lives.noLarvaLoops( 500, 570 ) ); // open-ended after the last larva
    }

    @Test
    public void noLarvaWithoutAnyLarva() {
        final PlayerLarvaLives lives = lives();
        assertEquals( 0, lives.larvaCountAt( 50 ) );
        assertEquals( 100, lives.noLarvaLoops( 0, 100 ) );
    }
}
