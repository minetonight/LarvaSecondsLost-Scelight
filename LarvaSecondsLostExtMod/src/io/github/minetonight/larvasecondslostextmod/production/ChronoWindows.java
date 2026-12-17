package io.github.minetonight.larvasecondslostextmod.production;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Chrono boost windows per target structure (epic 23, 3.4 and F-14): {@code [cast, cast + 448)} from each chrono cast on the target;
 * a second chrono on a boosted target restarts the window, so overlapping windows merge. A loop inside a window makes 1.5 loops of
 * progress.
 */
public final class ChronoWindows {

    private static final double EPSILON = 1e-9d;

    private final Map< Integer, List< int[] > > windowsByTag;

    /** The cast loops on each structure, ascending: a merged window may hold several (the hover text names them). */
    private final Map< Integer, List< Integer > > castsByTag;

    private final double factor;

    private ChronoWindows( final Map< Integer, List< int[] > > windowsByTag, final Map< Integer, List< Integer > > castsByTag,
            final double factor ) {
        this.windowsByTag = windowsByTag;
        this.castsByTag = castsByTag;
        this.factor = factor;
    }

    /** @return no chrono at all (Terran) */
    public static ChronoWindows none() {
        return new ChronoWindows( new HashMap< Integer, List< int[] > >(), new HashMap< Integer, List< Integer > >(), 1.0d );
    }

    /**
     * @param casts {loop, target tag} of each chrono cast
     * @param durationLoops a chrono's loops
     * @param factor progress of a boosted loop
     * @return the windows
     */
    public static ChronoWindows of( final List< int[] > casts, final int durationLoops, final double factor ) {
        final Map< Integer, List< int[] > > raw = new HashMap<>();
        for ( final int[] cast : casts ) {
            List< int[] > windows = raw.get( Integer.valueOf( cast[ 1 ] ) );
            if ( windows == null ) {
                windows = new ArrayList<>();
                raw.put( Integer.valueOf( cast[ 1 ] ), windows );
            }
            windows.add( new int[] { cast[ 0 ], cast[ 0 ] + durationLoops } );
        }
        final Map< Integer, List< int[] > > merged = new HashMap<>();
        final Map< Integer, List< Integer > > castLoops = new HashMap<>();
        for ( final Map.Entry< Integer, List< int[] > > entry : raw.entrySet() ) {
            final List< Integer > loops = new ArrayList<>();
            for ( final int[] window : entry.getValue() )
                loops.add( Integer.valueOf( window[ 0 ] ) );
            Collections.sort( loops );
            castLoops.put( entry.getKey(), Collections.unmodifiableList( loops ) );
            merged.put( entry.getKey(), merge( entry.getValue() ) );
        }
        return new ChronoWindows( merged, castLoops, factor );
    }

    private static List< int[] > merge( final List< int[] > windows ) {
        Collections.sort( windows, new Comparator< int[] >() {
            @Override
            public int compare( final int[] a, final int[] b ) {
                return Integer.compare( a[ 0 ], b[ 0 ] );
            }
        } );
        final List< int[] > merged = new ArrayList<>();
        for ( final int[] window : windows ) {
            final int[] last = merged.isEmpty() ? null : merged.get( merged.size() - 1 );
            if ( last != null && window[ 0 ] <= last[ 1 ] )
                last[ 1 ] = Math.max( last[ 1 ], window[ 1 ] );
            else
                merged.add( new int[] { window[ 0 ], window[ 1 ] } );
        }
        return Collections.unmodifiableList( merged );
    }

    /** @return the tags of every boosted structure, ascending */
    public List< Integer > getTargetTags() {
        final List< Integer > tags = new ArrayList<>( windowsByTag.keySet() );
        Collections.sort( tags );
        return tags;
    }

    /** @return the merged windows on the structure, in order */
    public List< int[] > windowsOf( final int tag ) {
        final List< int[] > windows = windowsByTag.get( Integer.valueOf( tag ) );
        return windows == null ? Collections.< int[] >emptyList() : windows;
    }

    /** @return the loops of the chrono casts on the structure within {@code [from, to)}, ascending */
    public List< Integer > castsWithin( final int tag, final int from, final int to ) {
        final List< Integer > loops = castsByTag.get( Integer.valueOf( tag ) );
        final List< Integer > within = new ArrayList<>();
        if ( loops != null )
            for ( final Integer loop : loops )
                if ( loop.intValue() >= from && loop.intValue() < to )
                    within.add( loop );
        return within;
    }

    /** @return the boosted loops of the structure within {@code [from, to)} */
    public int boostedLoops( final int tag, final int from, final int to ) {
        int loops = 0;
        for ( final int[] window : windowsOf( tag ) )
            loops += Math.max( 0, Math.min( to, window[ 1 ] ) - Math.max( from, window[ 0 ] ) );
        return loops;
    }

    /**
     * Walks back from {@code end} until the progress is made (a birth: the training's start).
     *
     * @return the first loop of {@code [start, end)} whose progress reaches {@code progressLoops}
     */
    public int startForProgress( final int tag, final int end, final int progressLoops ) {
        final List< int[] > windows = windowsOf( tag );
        double remaining = progressLoops;
        int t = end;
        int index = windows.size() - 1;
        while ( remaining > EPSILON ) {
            while ( index >= 0 && windows.get( index )[ 0 ] >= t )
                index--;
            final int[] window = index >= 0 ? windows.get( index ) : null;
            if ( window != null && window[ 1 ] >= t ) {
                final int boosted = t - window[ 0 ];
                if ( boosted * factor + EPSILON >= remaining )
                    return t - (int) Math.ceil( remaining / factor - EPSILON );
                remaining -= boosted * factor;
                t = window[ 0 ];
            } else {
                final int plain = window == null ? Integer.MAX_VALUE : t - window[ 1 ];
                if ( plain + EPSILON >= remaining )
                    return t - (int) Math.ceil( remaining - EPSILON );
                remaining -= plain;
                t = window[ 1 ];
            }
        }
        return t;
    }

    /**
     * Walks forward from {@code start} until the progress is made (a warp gate cooldown).
     *
     * @return the loop after {@code [start, end)} whose progress reaches {@code progressLoops}
     */
    public int endForProgress( final int tag, final int start, final int progressLoops ) {
        final List< int[] > windows = windowsOf( tag );
        double remaining = progressLoops;
        int t = start;
        int index = 0;
        while ( remaining > EPSILON ) {
            while ( index < windows.size() && windows.get( index )[ 1 ] <= t )
                index++;
            final int[] window = index < windows.size() ? windows.get( index ) : null;
            if ( window != null && window[ 0 ] <= t ) {
                final int boosted = window[ 1 ] - t;
                if ( boosted * factor + EPSILON >= remaining )
                    return t + (int) Math.ceil( remaining / factor - EPSILON );
                remaining -= boosted * factor;
                t = window[ 1 ];
            } else {
                final int plain = window == null ? Integer.MAX_VALUE : window[ 0 ] - t;
                if ( plain + EPSILON >= remaining )
                    return t + (int) Math.ceil( remaining - EPSILON );
                remaining -= plain;
                t = window[ 0 ];
            }
        }
        return t;
    }
}
