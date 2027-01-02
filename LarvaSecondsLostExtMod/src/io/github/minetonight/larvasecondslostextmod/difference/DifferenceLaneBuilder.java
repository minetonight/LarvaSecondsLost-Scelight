package io.github.minetonight.larvasecondslostextmod.difference;

import java.util.ArrayList;
import java.util.List;

/**
 * Builds a difference lane from the samples of a player and of the opponent (Epic 28), on the time grid of the
 * income difference lanes: one window per sample of the player, from its loop to the next sample's; the last sample opens no window and
 * a window of no length is skipped. The opponent's sample is the one at the window's loop (the game writes both at once), else its
 * latest earlier one; a window before the opponent's first sample is skipped. Neighbouring windows of one shade merge into a segment.
 * Pure and stateless.
 */
public final class DifferenceLaneBuilder {

    private DifferenceLaneBuilder() {
    }

    /**
     * @param own the player's samples in loop order
     * @param opponent the opponent's samples in loop order
     * @return the lane; without segments when no window pairs
     */
    public static DifferenceLane build( final DifferenceKind kind, final List< GameStateSample > own, final List< GameStateSample > opponent ) {
        final List< DifferenceLane.Segment > segments = new ArrayList<>();
        final List< DifferenceLane.Window > run = new ArrayList<>();
        int runStep = 0;
        int next = 0; // the first opponent sample after the window's start
        for ( int i = 0; i + 1 < own.size(); i++ ) {
            final GameStateSample sample = own.get( i );
            final GameStateSample endSample = own.get( i + 1 );
            if ( endSample.getLoop() <= sample.getLoop() )
                continue;
            next = firstAfter( opponent, sample.getLoop(), next );
            if ( next == 0 )
                continue;
            final DifferenceLane.Window window = new DifferenceLane.Window( kind, sample, opponent.get( next - 1 ), endSample,
                    opponent.get( firstAfter( opponent, endSample.getLoop(), next ) - 1 ) );
            final int step = window.getStep();
            final boolean joins = step == runStep && !run.isEmpty() && run.get( run.size() - 1 ).getEndLoop() == window.getStartLoop();
            if ( !joins && !run.isEmpty() ) {
                segments.add( new DifferenceLane.Segment( runStep, run ) );
                run.clear();
            }
            run.add( window );
            runStep = step;
        }
        if ( !run.isEmpty() )
            segments.add( new DifferenceLane.Segment( runStep, run ) );
        return new DifferenceLane( kind, segments );
    }

    /** @return the index of the first sample after the loop, searched from {@code from}; the list's size when there is none */
    private static int firstAfter( final List< GameStateSample > samples, final int loop, final int from ) {
        int index = from;
        while ( index < samples.size() && samples.get( index ).getLoop() <= loop )
            index++;
        return index;
    }
}
