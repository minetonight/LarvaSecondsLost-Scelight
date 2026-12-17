package io.github.minetonight.larvasecondslostextmod.rhythm;

import io.github.minetonight.larvasecondslostextmod.LarvaGamePhase;
import io.github.minetonight.larvasecondslostextmod.LarvaPhaseInterval;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Larva waits per phase (Epic 22, S04): egg start minus birth for every larva that became an egg, in the phase of its birth (OQ-3).
 * Larva that died or were alive at the end are counted as unused, not waited (OQ-4).
 */
public final class LarvaWaitCalculator {

    /** Waits and unused larva of one phase. */
    public static final class PhaseWaits {
        final List< Integer > waits = new ArrayList<>();
        int unused;

        public List< Integer > getWaits() {
            return waits;
        }

        public int getUnused() {
            return unused;
        }
    }

    private LarvaWaitCalculator() {
    }

    /** @return per phase that has larva: the waits (loops) and the unused count */
    public static Map< LarvaGamePhase, PhaseWaits > waitsByPhase( final List< LarvaLife > lives,
            final Map< LarvaGamePhase, LarvaPhaseInterval > phases ) {
        final Map< LarvaGamePhase, PhaseWaits > byPhase = new EnumMap<>( LarvaGamePhase.class );
        for ( final LarvaLife life : lives ) {
            final LarvaGamePhase phase = RhythmPhases.phaseOf( phases, life.getBirthLoop() );
            if ( phase == null )
                continue;
            PhaseWaits waits = byPhase.get( phase );
            if ( waits == null ) {
                waits = new PhaseWaits();
                byPhase.put( phase, waits );
            }
            if ( life.isSpent() )
                waits.waits.add( Integer.valueOf( life.getWaitLoops() ) );
            else if ( life.getEndKind() != LarvaLife.EndKind.OTHER )
                waits.unused++;
        }
        return byPhase;
    }
}
