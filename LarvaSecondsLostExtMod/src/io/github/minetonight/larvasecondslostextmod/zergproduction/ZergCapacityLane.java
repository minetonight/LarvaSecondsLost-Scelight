package io.github.minetonight.larvasecondslostextmod.zergproduction;

import io.github.minetonight.larvasecondslostextmod.LarvaGameClock;
import io.github.minetonight.larvasecondslostextmod.resources.ResourceSample;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The production capacity heat map lane of a Zerg player (Epic 30, S05): one window per {@code PlayerStats} sample, from a sample's loop
 * to the next one's (7.1 s; the last sample opens none), as the resource lanes. Each window shows the trailing 60 s up to its end
 * (OQ-4), shorter in the first minute. Windows of one shade merge into segments; every window keeps its own values. Immutable.
 */
public final class ZergCapacityLane {

    /** The trailing span of every window (OQ-4). */
    public static final int TRAILING_LOOPS = LarvaGameClock.secondsToLoops( 60.0d );

    /** One sample window {@code [startLoop, endLoop)} and the trailing span it shows. */
    public static final class Window {

        private final int startLoop;

        private final int endLoop;

        private final ZergCapacityWindow trailing;

        Window( final int startLoop, final int endLoop, final ZergCapacityWindow trailing ) {
            this.startLoop = startLoop;
            this.endLoop = endLoop;
            this.trailing = trailing;
        }

        public int getStartLoop() {
            return startLoop;
        }

        /** @return the end loop, exclusive; also the trailing span's end */
        public int getEndLoop() {
            return endLoop;
        }

        /** @return the values of the trailing span */
        public ZergCapacityWindow getTrailing() {
            return trailing;
        }

        public ZergCapacityLevel getLevel() {
            return ZergCapacityLevel.of( trailing.getRatio() );
        }
    }

    /** A run of windows of one shade, in loop order, without gaps between them. */
    public static final class Segment {

        private final ZergCapacityLevel level;

        private final List< Window > windows;

        Segment( final ZergCapacityLevel level, final List< Window > windows ) {
            this.level = level;
            this.windows = Collections.unmodifiableList( new ArrayList<>( windows ) );
        }

        public ZergCapacityLevel getLevel() {
            return level;
        }

        public List< Window > getWindows() {
            return windows;
        }

        public int getStartLoop() {
            return windows.get( 0 ).getStartLoop();
        }

        public int getEndLoop() {
            return windows.get( windows.size() - 1 ).getEndLoop();
        }
    }

    private final List< Window > windows;

    private final List< Segment > segments;

    private ZergCapacityLane( final List< Window > windows ) {
        this.windows = Collections.unmodifiableList( new ArrayList<>( windows ) );
        final List< Segment > merged = new ArrayList<>();
        List< Window > run = new ArrayList<>();
        for ( final Window window : windows ) {
            if ( !run.isEmpty() && ( run.get( 0 ).getLevel() != window.getLevel() || run.get( run.size() - 1 ).getEndLoop() != window.getStartLoop() ) ) {
                merged.add( new Segment( run.get( 0 ).getLevel(), run ) );
                run = new ArrayList<>();
            }
            run.add( window );
        }
        if ( !run.isEmpty() )
            merged.add( new Segment( run.get( 0 ).getLevel(), run ) );
        this.segments = Collections.unmodifiableList( merged );
    }

    /**
     * @param capacity the player's production capacity
     * @param phaseSpans {start, end} of the player's phases; a window without eggs of a known unit takes the cost per larva of the phase
     *            its end lies in, then the game's, then a drone's
     * @param endLoop the player's last loop (the game's end or the player's leave): no window starts at or after it
     * @return the lane
     */
    public static ZergCapacityLane build( final ZergProductionCapacity capacity, final List< int[] > phaseSpans, final int endLoop ) {
        final List< ResourceSample > samples = capacity.getSamples();
        final Double game = capacity.costPerLarvaIn( 0, Integer.MAX_VALUE );
        final List< Window > windows = new ArrayList<>();
        for ( int i = 0; i + 1 < samples.size(); i++ ) {
            final int start = samples.get( i ).getLoop();
            final int end = samples.get( i + 1 ).getLoop();
            if ( end <= start || start >= endLoop )
                continue;
            final double fallback = fallbackCostPerLarva( capacity, phaseSpans, end - 1, game );
            windows.add( new Window( start, end, capacity.window( Math.max( 0, end - TRAILING_LOOPS ), end, fallback ) ) );
        }
        return new ZergCapacityLane( windows );
    }

    /** @return the cost per larva of the phase {@code loop} lies in, else the game's, else a drone's */
    static double fallbackCostPerLarva( final ZergProductionCapacity capacity, final List< int[] > phaseSpans, final int loop, final Double game ) {
        for ( final int[] span : phaseSpans )
            if ( loop >= span[ 0 ] && loop < span[ 1 ] ) {
                final Double phase = capacity.costPerLarvaIn( span[ 0 ], span[ 1 ] );
                if ( phase != null )
                    return phase.doubleValue();
            }
        return game != null ? game.doubleValue() : ZergProductionCapacity.DRONE_COST;
    }

    public List< Window > getWindows() {
        return windows;
    }

    public List< Segment > getSegments() {
        return segments;
    }
}
