package io.github.minetonight.larvasecondslostextmod.supply;

import java.util.Collections;
import java.util.List;

/** One player's supply rail: the zones and the numbers of the label lines and the benchmark (Epic 21, 3.5, 3.7). */
public final class PlayerSupplyAnalysis {

    private final int playerId;

    private final List< SupplyBlock > blocks;

    private final int ledgerMismatches;

    private final int townHallSupply;

    private final int lastLiveLoop;

    private final int causeWindowLoops;

    public PlayerSupplyAnalysis( final int playerId, final List< SupplyBlock > blocks, final int ledgerMismatches, final int townHallSupply,
            final int lastLiveLoop ) {
        this( playerId, blocks, ledgerMismatches, townHallSupply, lastLiveLoop, SupplyBlockCauseClassifier.WINDOW_LOOPS );
    }

    /** @param causeWindowLoops the cause window: an overlord egg, or a depot's or pylon's build time (epic 23, 3.6) */
    public PlayerSupplyAnalysis( final int playerId, final List< SupplyBlock > blocks, final int ledgerMismatches, final int townHallSupply,
            final int lastLiveLoop, final int causeWindowLoops ) {
        this.causeWindowLoops = causeWindowLoops;
        this.playerId = playerId;
        this.blocks = Collections.unmodifiableList( blocks );
        this.ledgerMismatches = ledgerMismatches;
        this.townHallSupply = townHallSupply;
        this.lastLiveLoop = lastLiveLoop;
    }

    public int getPlayerId() {
        return playerId;
    }

    /** @return every zone in loop order: opening, blocks and maxed intervals */
    public List< SupplyBlock > getBlocks() {
        return blocks;
    }

    /** @return samples whose cap disagreed with the rebuilt one (F-2) */
    public int getLedgerMismatches() {
        return ledgerMismatches;
    }

    /** @return the supply a finished town hall gives in this replay, fixed point */
    public int getTownHallSupply() {
        return townHallSupply;
    }

    public int getLastLiveLoop() {
        return lastLiveLoop;
    }

    /** @return the loops before a block in which a lost provider caused it */
    public int getCauseWindowLoops() {
        return causeWindowLoops;
    }

    /** @return supply blocks, the opening block and maxed intervals not counted */
    public int getBlockCount() {
        int count = 0;
        for ( final SupplyBlock block : blocks )
            if ( block.getZone().getKind() == SupplyZone.Kind.BLOCK )
                count++;
        return count;
    }

    /** @return loops spent in supply blocks (not the opening, not maxed) */
    public int getBlockedLoops() {
        return loopsOf( SupplyZone.Kind.BLOCK );
    }

    public int getOpeningLoops() {
        return loopsOf( SupplyZone.Kind.OPENING );
    }

    public int getMaxedLoops() {
        return loopsOf( SupplyZone.Kind.MAXED );
    }

    /**
     * @return block-ending providers (overlords, depots, pylons, supply drops) that started before the block (the benchmark's
     *         numerator); a supply drop by its cast (F-22). Supply blocks only: whether the opening overlord comes before the 14th drone is the build order, not skill (pro
     *         54% against 84% in blocks, S05).
     */
    public int getPreventiveProviders() {
        int count = 0;
        for ( final SupplyBlock block : blocks )
            if ( block.getZone().getKind() == SupplyZone.Kind.BLOCK )
                count += block.getPreventiveCount();
        return count;
    }

    /** @return providers that finished inside a supply block (the benchmark's denominator; the opening and maxed left out) */
    public int getBlockEndingProviders() {
        int count = 0;
        for ( final SupplyBlock block : blocks )
            if ( block.getZone().getKind() == SupplyZone.Kind.BLOCK )
                count += block.getEndingProviderCount();
        return count;
    }

    private int loopsOf( final SupplyZone.Kind kind ) {
        int loops = 0;
        for ( final SupplyBlock block : blocks )
            if ( block.getZone().getKind() == kind )
                loops += block.getZone().getLengthLoops();
        return loops;
    }
}
