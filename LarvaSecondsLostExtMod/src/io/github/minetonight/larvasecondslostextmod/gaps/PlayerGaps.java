package io.github.minetonight.larvasecondslostextmod.gaps;

import io.github.minetonight.larvasecondslostextmod.LarvaGamePhase;
import io.github.minetonight.larvasecondslostextmod.LarvaPhaseInterval;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** One player's gaps of every kind of the race and the player's phases (Epic 29): the source of the histograms the dropdowns choose. */
public final class PlayerGaps {

    private final Map< GapKind, List< Gap > > gapsByKind;

    private final Map< LarvaGamePhase, LarvaPhaseInterval > phases;

    /**
     * @param gapsByKind the gaps of each kind, in dropdown order (the default first)
     * @param phases the phases the player reached
     */
    public PlayerGaps( final Map< GapKind, List< Gap > > gapsByKind, final Map< LarvaGamePhase, LarvaPhaseInterval > phases ) {
        if ( gapsByKind.isEmpty() )
            throw new IllegalArgumentException( "no gap kind" );
        this.gapsByKind = Collections.unmodifiableMap( new LinkedHashMap<>( gapsByKind ) );
        this.phases = phases.isEmpty() ? Collections.< LarvaGamePhase, LarvaPhaseInterval > emptyMap()
                : Collections.unmodifiableMap( new EnumMap<>( phases ) );
    }

    /** @return the kinds in dropdown order */
    public List< GapKind > getKinds() {
        return new ArrayList<>( gapsByKind.keySet() );
    }

    /** @return the default kind: the first */
    public GapKind getDefaultKind() {
        return gapsByKind.keySet().iterator().next();
    }

    /** @return the gaps of the kind; empty for a kind the player does not have */
    public List< Gap > getGaps( final GapKind kind ) {
        final List< Gap > gaps = gapsByKind.get( kind );
        return gaps == null ? Collections.< Gap > emptyList() : gaps;
    }

    /**
     * @param kind the gap
     * @param phase the phase, or null for the whole game
     * @return the histogram of the gaps that end in the phase (D-04)
     */
    public GapHistogram histogram( final GapKind kind, final LarvaGamePhase phase ) {
        final List< Gap > gaps = getGaps( kind );
        if ( phase == null )
            return GapHistogram.of( gaps );
        final List< Gap > inPhase = new ArrayList<>();
        for ( final Gap gap : gaps )
            if ( phaseOf( gap.getEndLoop(), phases ) == phase )
                inPhase.add( gap );
        return GapHistogram.of( inPhase );
    }

    /**
     * @return the reached phase the loop falls in: the last that starts at or before it, so the game's last loop belongs to the last phase;
     *         {@link LarvaGamePhase#EARLY} without phases or before the first
     */
    static LarvaGamePhase phaseOf( final int loop, final Map< LarvaGamePhase, LarvaPhaseInterval > phases ) {
        LarvaGamePhase result = LarvaGamePhase.EARLY;
        for ( final LarvaGamePhase phase : LarvaGamePhase.values() ) {
            final LarvaPhaseInterval interval = phases.get( phase );
            if ( interval != null && interval.getStartLoop() <= loop )
                result = phase;
        }
        return result;
    }
}
