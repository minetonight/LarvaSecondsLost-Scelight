package io.github.minetonight.larvasecondslostextmod.supply;

import java.util.ArrayList;
import java.util.List;

/**
 * Finds a player's supply blocks and maxed intervals (Epic 21, S02, section 3.1). The samples say whether the player was
 * blocked; the events between two samples pin the edges (F-3):
 * <ul>
 * <li>start: a loss that lowered the cap below what was used, else the last egg that cost supply (nothing that costs supply
 * starts while blocked), else the middle;</li>
 * <li>end: the first overlord or hatchery that lifted the cap above what was used, else the first freed supply, else the middle.</li>
 * </ul>
 * A sample at loop L comes before the events of loop L, so the events between samples P and F are those in {@code [P, F)}.
 */
public final class SupplyBlockDetector {

    /** Opening block: at most this cap at its first sample (14, or 12 in 5.0.16), plus room for the extractor trick. */
    static final int OPENING_MAX_CAP = 15 * SupplyUnits.ONE;

    private enum State {
        NONE, BLOCK, MAXED
    }

    private final List< SupplySample > samples;

    private final SupplyCapLedger ledger;

    private final List< CapChange > capChanges;

    private final int[] costingStarts;

    private final int[] freedSupplyLoops;

    private final int firstProviderLoop;

    private final int lastLiveLoop;

    /**
     * @param samples the player's samples in loop order
     * @param ledger the player's cap ledger
     * @param capChanges the player's cap events, in loop order
     * @param costingStarts loops of unit starts that cost supply, ascending: egg starts but overlord eggs (Zerg), production interval
     *            starts and warp-ins (Terran, Protoss)
     * @param freedSupplyLoops loops where supply was freed, ascending
     * @param firstProviderLoop the first overlord from an egg, or the first depot or pylon finished; {@link Integer#MAX_VALUE} without one
     * @param lastLiveLoop the player's last live sample
     */
    public SupplyBlockDetector( final List< SupplySample > samples, final SupplyCapLedger ledger, final List< CapChange > capChanges,
            final int[] costingStarts, final int[] freedSupplyLoops, final int firstProviderLoop, final int lastLiveLoop ) {
        this.samples = samples;
        this.ledger = ledger;
        this.capChanges = capChanges;
        this.costingStarts = costingStarts;
        this.freedSupplyLoops = freedSupplyLoops;
        this.firstProviderLoop = firstProviderLoop;
        this.lastLiveLoop = lastLiveLoop;
    }

    /** @return true if nothing but a provider can be made: free supply below 1 (65.5/66 is a block) */
    public static boolean isBlocked( final int used, final int cap ) {
        return cap > 0 && cap < SupplyUnits.MAX_CAP && used > cap - SupplyUnits.ONE;
    }

    /** @return true at the 200 cap with 198.5 or more used ({@link SupplyUnits#isMaxed(int, int)}) */
    public static boolean isMaxed( final int used, final int cap ) {
        return SupplyUnits.isMaxed( used, cap );
    }

    /** @return the zones in loop order */
    public List< SupplyZone > detect() {
        final List< SupplyZone > zones = new ArrayList<>();
        State open = State.NONE;
        int openStart = 0;
        SupplyZone.Edge openEdge = SupplyZone.Edge.MIDDLE;
        SupplySample openFirst = null;
        SupplySample previous = null;
        for ( final SupplySample sample : samples ) {
            if ( sample.getLoop() > lastLiveLoop || sample.isEmpty() )
                break;
            final State state = stateOf( sample );
            if ( state != open ) {
                if ( open != State.NONE ) {
                    final int[] end = state == State.NONE ? endOf( open, previous, sample ) : switchOf( previous, sample );
                    zones.add( zone( open, openStart, end[ 0 ], openEdge, SupplyZone.Edge.values()[ end[ 1 ] ], providerOf( end ), openFirst ) );
                    if ( state != State.NONE ) {
                        openStart = end[ 0 ];
                        openEdge = SupplyZone.Edge.CAP_CHANGE;
                    }
                }
                if ( state != State.NONE && open == State.NONE ) {
                    final int[] start = startOf( state, previous, sample );
                    openStart = start[ 0 ];
                    openEdge = SupplyZone.Edge.values()[ start[ 1 ] ];
                }
                if ( state != State.NONE )
                    openFirst = sample;
                open = state;
            }
            previous = sample;
        }
        if ( open != State.NONE && previous != null )
            zones.add( zone( open, openStart, Math.max( previous.getLoop(), lastLiveLoop ), openEdge, SupplyZone.Edge.GAME_END, null, openFirst ) );
        return zones;
    }

    private State stateOf( final SupplySample sample ) {
        if ( isMaxed( sample.getUsed(), sample.getCap() ) )
            return State.MAXED;
        return isBlocked( sample.getUsed(), sample.getCap() ) ? State.BLOCK : State.NONE;
    }

    private SupplyZone zone( final State state, final int start, final int end, final SupplyZone.Edge startEdge, final SupplyZone.Edge endEdge,
            final CapChange.Provider endProvider, final SupplySample first ) {
        final SupplyZone.Kind kind;
        if ( state == State.MAXED )
            kind = SupplyZone.Kind.MAXED;
        else if ( first.getLoop() < firstProviderLoop && first.getCap() <= OPENING_MAX_CAP )
            kind = SupplyZone.Kind.OPENING;
        else
            kind = SupplyZone.Kind.BLOCK;
        return new SupplyZone( kind, start, Math.max( end, start + 1 ), startEdge, endEdge, endProvider, first );
    }

    /**
     * @return {loop, edge ordinal} of a zone start between the unblocked sample {@code before} and {@code first}: the first moment
     *         that is blocked, walking the losses and the last costing start in order. Used supply only grows at egg starts, so before
     *         the last costing start it is taken as the earlier sample's, from it on as the later sample's.
     */
    private int[] startOf( final State state, final SupplySample before, final SupplySample first ) {
        if ( before == null )
            return edge( first.getLoop(), SupplyZone.Edge.MIDDLE );
        final int egg = lastWithin( costingStarts, before, first );
        if ( state == State.BLOCK ) {
            for ( final CapChange change : capChanges ) {
                if ( change.isGain() || !within( change.getLoop(), before, first ) )
                    continue;
                if ( egg >= 0 && egg <= change.getLoop() && isBlockedAt( first.getUsed(), egg ) )
                    return edge( egg, SupplyZone.Edge.UNIT_START );
                final int used = egg >= 0 && egg <= change.getLoop() ? first.getUsed() : before.getUsed();
                if ( isBlockedAt( used, change.getLoop() ) )
                    return edge( change.getLoop(), SupplyZone.Edge.LOSS );
            }
        }
        if ( egg >= 0 )
            return edge( egg, SupplyZone.Edge.UNIT_START );
        return edge( middle( before, first ), SupplyZone.Edge.MIDDLE );
    }

    private boolean isBlockedAt( final int used, final int loop ) {
        return isBlocked( used, Math.min( ledger.capAfter( loop ), SupplyUnits.MAX_CAP ) );
    }

    /** @return {loop, edge ordinal, provider ordinal or -1} of a zone end between the last zone sample and the free sample {@code after} */
    private int[] endOf( final State state, final SupplySample last, final SupplySample after ) {
        if ( state == State.BLOCK )
            for ( final CapChange change : capChanges )
                if ( change.isGain() && within( change.getLoop(), last, after )
                        && !isBlocked( last.getUsed(), Math.min( ledger.capAfter( change.getLoop() ), SupplyUnits.MAX_CAP ) ) )
                    return new int[] { change.getLoop(), SupplyZone.Edge.CAP_RAISE.ordinal(), change.getProvider().ordinal() };
        final int freed = firstWithin( freedSupplyLoops, last, after );
        if ( freed >= 0 )
            return edge( freed, SupplyZone.Edge.SUPPLY_FREED );
        return edge( middle( last, after ), SupplyZone.Edge.MIDDLE );
    }

    /** @return the boundary where a block turns into maxed or back: the first cap change between the two samples */
    private int[] switchOf( final SupplySample last, final SupplySample next ) {
        for ( final CapChange change : capChanges )
            if ( within( change.getLoop(), last, next ) )
                return edge( change.getLoop(), SupplyZone.Edge.CAP_CHANGE );
        return edge( middle( last, next ), SupplyZone.Edge.MIDDLE );
    }

    private static CapChange.Provider providerOf( final int[] end ) {
        return end.length > 2 && end[ 2 ] >= 0 ? CapChange.Provider.values()[ end[ 2 ] ] : null;
    }

    private static int[] edge( final int loop, final SupplyZone.Edge edge ) {
        return new int[] { loop, edge.ordinal(), -1 };
    }

    private static boolean within( final int loop, final SupplySample from, final SupplySample to ) {
        return from.getLoop() <= loop && loop < to.getLoop();
    }

    private static int middle( final SupplySample from, final SupplySample to ) {
        return ( from.getLoop() + to.getLoop() ) / 2;
    }

    private static int lastWithin( final int[] loops, final SupplySample from, final SupplySample to ) {
        int found = -1;
        for ( final int loop : loops ) {
            if ( loop >= to.getLoop() )
                break;
            if ( loop >= from.getLoop() )
                found = loop;
        }
        return found;
    }

    private static int firstWithin( final int[] loops, final SupplySample from, final SupplySample to ) {
        for ( final int loop : loops )
            if ( from.getLoop() <= loop && loop < to.getLoop() )
                return loop;
        return -1;
    }
}
