package io.github.minetonight.larvasecondslostextmod.rhythm;

import io.github.minetonight.larvasecondslostextmod.LarvaGamePhase;
import io.github.minetonight.larvasecondslostextmod.LarvaPhaseInterval;

import java.util.Map;

/** Which phase a loop belongs to (Epic 22, OQ-3): the phase whose {@code [start, end)} holds it; else the last phase started before it. */
public final class RhythmPhases {

    private RhythmPhases() {
    }

    /** @return the phase, or null when no phase started at or before {@code loop} */
    public static LarvaGamePhase phaseOf( final Map< LarvaGamePhase, LarvaPhaseInterval > phases, final int loop ) {
        LarvaGamePhase best = null;
        for ( final LarvaGamePhase phase : LarvaGamePhase.values() ) {
            final LarvaPhaseInterval interval = phases == null ? null : phases.get( phase );
            if ( interval == null || interval.getEndLoop() <= interval.getStartLoop() || interval.getStartLoop() > loop )
                continue;
            if ( loop < interval.getEndLoop() )
                return phase;
            best = phase;
        }
        return best;
    }
}
