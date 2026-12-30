package io.github.minetonight.larvasecondslostextmod.zergproduction;

import io.github.minetonight.larvasecondslostextmod.InferredInjectDetector;
import io.github.minetonight.larvasecondslostextmod.rhythm.LarvaLife;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The larva a Zerg player's hatcheries actually gave (Epic 30, S03, OQ-1): every larva born, split into natural and injected. Each
 * inject burst of a hatchery ({@link InferredInjectDetector}: 3 births within 8 loops) gives 3 injected larva; the rest of the burst and
 * every other birth is natural. The 3 larva of the game start are born together at loop 0 and count as natural. Immutable.
 */
public final class ZergLarvaBirths {

    /** Larva one inject gives. */
    static final int LARVA_PER_INJECT = InferredInjectDetector.REQUIRED_BIRTH_COUNT;

    private final int[] natural;

    private final int[] injected;

    private ZergLarvaBirths( final int[] natural, final int[] injected ) {
        this.natural = natural;
        this.injected = injected;
    }

    /**
     * @param lives the player's larva, each with its birth loop and the hatchery that made it
     * @return the births split into natural and injected
     */
    public static ZergLarvaBirths of( final List< LarvaLife > lives ) {
        final Map< Integer, List< Integer > > loopsByHatchery = new LinkedHashMap<>();
        final List< Integer > natural = new ArrayList<>();
        final List< Integer > injected = new ArrayList<>();
        for ( final LarvaLife life : lives ) {
            if ( life.getCreatorTag() == null ) {
                natural.add( Integer.valueOf( life.getBirthLoop() ) );
                continue;
            }
            List< Integer > loops = loopsByHatchery.get( life.getCreatorTag() );
            if ( loops == null ) {
                loops = new ArrayList<>();
                loopsByHatchery.put( life.getCreatorTag(), loops );
            }
            loops.add( Integer.valueOf( life.getBirthLoop() ) );
        }
        final InferredInjectDetector detector = new InferredInjectDetector();
        for ( final List< Integer > loops : loopsByHatchery.values() ) {
            Collections.sort( loops );
            final boolean[] isInjected = new boolean[ loops.size() ];
            for ( final InferredInjectDetector.BurstEvidence burst : detector.detect( loops ) ) {
                if ( burst.getFirstBirthLoop() <= 0 )
                    continue; // the start larva
                int marked = 0;
                for ( int i = 0; i < loops.size() && marked < LARVA_PER_INJECT; i++ ) {
                    final int loop = loops.get( i ).intValue();
                    if ( !isInjected[ i ] && loop >= burst.getFirstBirthLoop()
                            && loop - burst.getFirstBirthLoop() <= InferredInjectDetector.MAX_BURST_SPAN_LOOPS ) {
                        isInjected[ i ] = true;
                        marked++;
                    }
                }
            }
            for ( int i = 0; i < loops.size(); i++ )
                ( isInjected[ i ] ? injected : natural ).add( loops.get( i ) );
        }
        return new ZergLarvaBirths( sorted( natural ), sorted( injected ) );
    }

    private static int[] sorted( final List< Integer > loops ) {
        final int[] array = new int[ loops.size() ];
        for ( int i = 0; i < array.length; i++ )
            array[ i ] = loops.get( i ).intValue();
        Arrays.sort( array );
        return array;
    }

    /** @return natural larva born in {@code [from, to)} */
    public int naturalIn( final int from, final int to ) {
        return countIn( natural, from, to );
    }

    /** @return injected larva born in {@code [from, to)} */
    public int injectedIn( final int from, final int to ) {
        return countIn( injected, from, to );
    }

    /** @return the count of loops in {@code [from, to)} of a sorted array */
    private static int countIn( final int[] loops, final int from, final int to ) {
        return to <= from ? 0 : firstAtOrAfter( loops, to ) - firstAtOrAfter( loops, from );
    }

    private static int firstAtOrAfter( final int[] loops, final int loop ) {
        int low = 0;
        int high = loops.length;
        while ( low < high ) {
            final int mid = ( low + high ) >>> 1;
            if ( loops[ mid ] < loop )
                low = mid + 1;
            else
                high = mid;
        }
        return low;
    }
}
