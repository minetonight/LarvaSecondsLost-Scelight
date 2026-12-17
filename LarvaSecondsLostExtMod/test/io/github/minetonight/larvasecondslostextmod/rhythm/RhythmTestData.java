package io.github.minetonight.larvasecondslostextmod.rhythm;

import io.github.minetonight.larvasecondslostextmod.LarvaGamePhase;
import io.github.minetonight.larvasecondslostextmod.LarvaPhaseInterval;
import io.github.minetonight.larvasecondslostextmod.LarvaPlayerResourceSnapshot;
import io.github.minetonight.larvasecondslostextmod.supply.SupplyUnits;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Builders for the rhythm tests (Epic 22). */
final class RhythmTestData {

    private RhythmTestData() {
    }

    /** Lives from {@code {birth, end, kind}} triples; kind 'E' adds an egg start with the life's tag. */
    static PlayerLarvaLives lives( final int[]... triples ) {
        final List< LarvaLife > lives = new ArrayList<>();
        final List< EggStart > eggs = new ArrayList<>();
        int tag = 1;
        for ( final int[] t : triples ) {
            final LarvaLife.EndKind kind = t[ 2 ] == 'E' ? LarvaLife.EndKind.EGG : t[ 2 ] == 'D' ? LarvaLife.EndKind.DIED : LarvaLife.EndKind.ALIVE;
            lives.add( new LarvaLife( tag, t[ 0 ], t[ 1 ], kind, null ) );
            if ( kind == LarvaLife.EndKind.EGG )
                eggs.add( new EggStart( t[ 1 ], tag ) );
            tag++;
        }
        return new PlayerLarvaLives( 1, lives, eggs, Collections.< Integer, List< String > >emptyMap(), Collections.< Integer, Integer >emptyMap(),
                0, 0 );
    }

    static int[] life( final int birth, final int end, final char kind ) {
        return new int[] { birth, end, kind };
    }

    static List< EggStart > eggs( final int... loops ) {
        final List< EggStart > eggs = new ArrayList<>();
        for ( int i = 0; i < loops.length; i++ )
            eggs.add( new EggStart( loops[ i ], i + 1 ) );
        return eggs;
    }

    /** Phases from {@code EARLY} on, each starting at the given loop; the last ends at {@code end}. */
    static Map< LarvaGamePhase, LarvaPhaseInterval > phases( final int end, final int... starts ) {
        final Map< LarvaGamePhase, LarvaPhaseInterval > phases = new EnumMap<>( LarvaGamePhase.class );
        final LarvaGamePhase[] all = LarvaGamePhase.values();
        for ( int i = 0; i < starts.length; i++ )
            phases.put( all[ i ], new LarvaPhaseInterval( all[ i ], starts[ i ], i + 1 < starts.length ? starts[ i + 1 ] : end ) );
        return phases;
    }

    static LarvaPlayerResourceSnapshot snapshot( final int loop, final int minerals, final double used, final double made ) {
        return new LarvaPlayerResourceSnapshot( "A", loop, "", Integer.valueOf( minerals ), Integer.valueOf( 0 ),
                Integer.valueOf( (int) Math.round( used * SupplyUnits.ONE ) ), Integer.valueOf( (int) Math.round( made * SupplyUnits.ONE ) ),
                Integer.valueOf( 20 ) );
    }
}
