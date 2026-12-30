package io.github.minetonight.larvasecondslostextmod.resources;

import java.util.ArrayList;
import java.util.List;

/**
 * Builds an income delta lane from the samples of a player and of the opponent (Epic 28, D-2 and D-4): one window per sample of the
 * player, from its loop to the next sample's, as the bank lanes; the last sample opens no window and a window of no length is skipped.
 * The opponent's values are those of its sample at the window's loop (the game writes both at once), else of its latest earlier sample;
 * a window before the opponent's first sample is skipped. Neighbouring windows of one shade merge into a segment. Pure and stateless.
 */
public final class IncomeDeltaLaneBuilder {

    private IncomeDeltaLaneBuilder() {
    }

    /**
     * @param kind {@link ResourceKind#MINERALS} or {@link ResourceKind#GAS} ({@link ResourceKind#RESOURCES} compares both together)
     * @param own the player's samples in loop order
     * @param opponent the opponent's samples in loop order
     * @return the lane; without segments when no window pairs
     */
    public static IncomeDeltaLane build( final ResourceKind kind, final List< ResourceSample > own, final List< ResourceSample > opponent ) {
        final List< IncomeDeltaLane.Segment > segments = new ArrayList<>();
        final List< IncomeDeltaLane.Window > run = new ArrayList<>();
        IncomeDeltaLevel runLevel = null;
        int next = 0; // the first opponent sample after the window's loop
        for ( int i = 0; i + 1 < own.size(); i++ ) {
            final ResourceSample sample = own.get( i );
            final int windowEnd = own.get( i + 1 ).getLoop();
            if ( windowEnd <= sample.getLoop() )
                continue;
            while ( next < opponent.size() && opponent.get( next ).getLoop() <= sample.getLoop() )
                next++;
            if ( next == 0 )
                continue;
            final ResourceSample paired = opponent.get( next - 1 );
            final IncomeDeltaLane.Window window = new IncomeDeltaLane.Window( sample.getLoop(), windowEnd, kind.rate( sample ), kind.rate( paired ),
                    sample.getWorkers(), paired.getWorkers() );
            final IncomeDeltaLevel level = window.getLevel();
            final boolean joins = level == runLevel && !run.isEmpty() && run.get( run.size() - 1 ).getEndLoop() == window.getStartLoop();
            if ( !joins && !run.isEmpty() ) {
                segments.add( new IncomeDeltaLane.Segment( runLevel, run ) );
                run.clear();
            }
            run.add( window );
            runLevel = level;
        }
        if ( !run.isEmpty() )
            segments.add( new IncomeDeltaLane.Segment( runLevel, run ) );
        return new IncomeDeltaLane( kind, segments );
    }
}
