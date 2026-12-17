package io.github.minetonight.larvasecondslostextmod.rhythm;

import io.github.minetonight.larvasecondslostextmod.LarvaGamePhase;
import io.github.minetonight.larvasecondslostextmod.LarvaPhaseInterval;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Gaps between spending rounds and which of them count (Epic 22, S03). A gap is left out when, for more than half of it, the player had
 * no larva on any hatchery or was in a supply zone (maintainer decision, epic 0.1, OQ-1, OQ-2; measured in F-7).
 */
public final class SpendingGapFilter {

    private SpendingGapFilter() {
    }

    /**
     * @param rounds the player's rounds, in order
     * @param lives the player's larva (for the time with no larva)
     * @param supplyIntervals supply zones (opening, block, maxed) as {@code [start, end)} loops
     * @param phases the player's phase intervals
     * @return one gap per pair of consecutive rounds
     */
    public static List< SpendingGap > filter( final List< SpendingRound > rounds, final PlayerLarvaLives lives, final List< int[] > supplyIntervals,
            final Map< LarvaGamePhase, LarvaPhaseInterval > phases ) {
        final List< int[] > supply = LoopIntervals.merge( supplyIntervals );
        final List< int[] > both = new ArrayList<>( supply );
        both.addAll( lives.getNoLarvaIntervals() );
        final List< int[] > unusable = LoopIntervals.merge( both );
        final List< SpendingGap > gaps = new ArrayList<>();
        for ( int i = 0; i + 1 < rounds.size(); i++ ) {
            final int start = rounds.get( i ).getStartLoop();
            final int next = rounds.get( i + 1 ).getStartLoop();
            final int length = next - start;
            final int noLarva = lives.noLarvaLoops( start, next );
            final int inSupply = LoopIntervals.overlap( supply, start, next );
            final int unusableLoops = LoopIntervals.overlap( unusable, start, next );
            final SpendingGap.Reason reason = unusableLoops * 2 <= length ? SpendingGap.Reason.KEPT
                    : noLarva >= inSupply ? SpendingGap.Reason.NO_LARVA : SpendingGap.Reason.SUPPLY;
            gaps.add( new SpendingGap( i, start, length, noLarva, inSupply, unusableLoops, reason, RhythmPhases.phaseOf( phases, start ) ) );
        }
        return gaps;
    }
}
