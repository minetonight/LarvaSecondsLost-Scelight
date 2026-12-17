package io.github.minetonight.larvasecondslostextmod.supply;

/**
 * One contiguous supply block or maxed interval, its edges pinned to events where the replay allows it (Epic 21, F-3).
 */
public final class SupplyZone {

    /** The kind of zone. */
    public enum Kind {
        /** The block every game opens with, before the first overlord from an egg, depot or pylon (OQ-1). */
        OPENING,
        /** Free supply below 1 with a cap below 200. */
        BLOCK,
        /**
         * 200 cap and 198.5 or more used ({@link SupplyUnits#isMaxed(int, int)}). It ends at the first own unit death (or drone that
         * became a building) after the last maxed sample, whatever that unit cost: in a fight the zone ends where the fight starts.
         */
        MAXED
    }

    /** How an edge was found. */
    public enum Edge {
        /** A loss lowered the cap below what was used. */
        LOSS,
        /** An overlord hatched, a town hall, depot or pylon finished, or a supply drop landed. */
        CAP_RAISE,
        /** An own unit died or a drone became a building. */
        SUPPLY_FREED,
        /** A cap change turned a block into maxed or back. */
        CAP_CHANGE,
        /** No event: the middle between two samples. */
        MIDDLE,
        /** The player's last live sample. */
        GAME_END,
        /** The last unit start that cost supply: a larva egg (Zerg), a trained unit or a warp-in (Terran, Protoss; epic 23, 3.6). */
        UNIT_START
    }

    private final Kind kind;

    private final int startLoop;

    private final int endLoop;

    private final Edge startEdge;

    private final Edge endEdge;

    private final CapChange.Provider endProvider;

    private final SupplySample firstSample;

    public SupplyZone( final Kind kind, final int startLoop, final int endLoop, final Edge startEdge, final Edge endEdge,
            final CapChange.Provider endProvider, final SupplySample firstSample ) {
        this.kind = kind;
        this.startLoop = startLoop;
        this.endLoop = endLoop;
        this.startEdge = startEdge;
        this.endEdge = endEdge;
        this.endProvider = endProvider;
        this.firstSample = firstSample;
    }

    public Kind getKind() {
        return kind;
    }

    public int getStartLoop() {
        return startLoop;
    }

    public int getEndLoop() {
        return endLoop;
    }

    public int getLengthLoops() {
        return endLoop - startLoop;
    }

    public Edge getStartEdge() {
        return startEdge;
    }

    public Edge getEndEdge() {
        return endEdge;
    }

    /** @return what raised the cap at the end ({@link Edge#CAP_RAISE}), or null */
    public CapChange.Provider getEndProvider() {
        return endProvider;
    }

    /** @return the first sample inside the zone: the used/cap a tooltip shows (76/66) */
    public SupplySample getFirstSample() {
        return firstSample;
    }
}
