package io.github.minetonight.larvasecondslostextmod.rhythm;

import io.github.minetonight.larvasecondslostextmod.LarvaGameClock;

import java.util.ArrayList;
import java.util.List;

/**
 * Spending rounds from egg starts (Epic 22, S03): a new round starts when an egg comes more than {@link #ROUND_MERGE_LOOPS} after the
 * previous egg (chaining, as the larva leaks analysis's {@code extras.py}). 3 s measured best with 2 s (epic F-7).
 */
public final class SpendingRoundDetector {

    /** Eggs at most 3 s (67 loops) after the previous egg belong to the same round (epic OQ-9, F-7). */
    public static final int ROUND_MERGE_LOOPS = LarvaGameClock.secondsToLoops( 3 );

    private SpendingRoundDetector() {
    }

    /** @param eggStarts the player's egg starts, sorted by loop */
    public static List< SpendingRound > detect( final List< EggStart > eggStarts ) {
        final List< SpendingRound > rounds = new ArrayList<>();
        int start = -1;
        int last = -1;
        List< Integer > tags = new ArrayList<>();
        for ( final EggStart egg : eggStarts ) {
            if ( start >= 0 && egg.getLoop() - last > ROUND_MERGE_LOOPS ) {
                rounds.add( new SpendingRound( start, last, tags ) );
                start = -1;
                tags = new ArrayList<>();
            }
            if ( start < 0 )
                start = egg.getLoop();
            last = egg.getLoop();
            tags.add( Integer.valueOf( egg.getTag() ) );
        }
        if ( start >= 0 )
            rounds.add( new SpendingRound( start, last, tags ) );
        return rounds;
    }
}
