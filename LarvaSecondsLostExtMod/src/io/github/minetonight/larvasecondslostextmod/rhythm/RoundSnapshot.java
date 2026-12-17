package io.github.minetonight.larvasecondslostextmod.rhythm;

import io.github.minetonight.larvasecondslostextmod.LarvaPlayerResourceSnapshot;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * What the Larva spent lane shows for one round (Epic 22, S05): the larva left after its last egg, the first PlayerStats snapshot at or
 * after it, whether the player could have spent more (OQ-6), and what the eggs became.
 */
public final class RoundSnapshot {

    private final int larvaLeft;

    private final LarvaPlayerResourceSnapshot snapshot;

    private final boolean couldSpend;

    private final Map< String, Integer > hatchedTypeCounts;

    private final int killedEggs;

    private final int unhatchedEggs;

    private final boolean maxedAtEnd;

    public RoundSnapshot( final int larvaLeft, final LarvaPlayerResourceSnapshot snapshot, final boolean couldSpend,
            final Map< String, Integer > hatchedTypeCounts, final int killedEggs, final int unhatchedEggs ) {
        this( larvaLeft, snapshot, couldSpend, hatchedTypeCounts, killedEggs, unhatchedEggs, false );
    }

    /** @param maxedAtEnd the round ended inside a maxed-out zone (198.5 or more of 200) */
    public RoundSnapshot( final int larvaLeft, final LarvaPlayerResourceSnapshot snapshot, final boolean couldSpend,
            final Map< String, Integer > hatchedTypeCounts, final int killedEggs, final int unhatchedEggs, final boolean maxedAtEnd ) {
        this.maxedAtEnd = maxedAtEnd;
        this.larvaLeft = larvaLeft;
        this.snapshot = snapshot;
        this.couldSpend = couldSpend;
        this.hatchedTypeCounts = Collections.unmodifiableMap( new LinkedHashMap<>( hatchedTypeCounts ) );
        this.killedEggs = killedEggs;
        this.unhatchedEggs = unhatchedEggs;
    }

    public int getLarvaLeft() {
        return larvaLeft;
    }

    /** @return the first resource snapshot at or after the round's last egg, or null */
    public LarvaPlayerResourceSnapshot getSnapshot() {
        return snapshot;
    }

    /** @return true if larva was left and minerals and supply allowed another egg (OQ-6) */
    public boolean isCouldSpend() {
        return couldSpend;
    }

    /** @return hatched unit type → count, in first-hatch order (a zergling egg counts two zerglings) */
    public Map< String, Integer > getHatchedTypeCounts() {
        return hatchedTypeCounts;
    }

    public int getKilledEggs() {
        return killedEggs;
    }

    /** @return eggs that neither hatched nor died before the replay ended */
    public int getUnhatchedEggs() {
        return unhatchedEggs;
    }

    /** @return true if the round ended inside a maxed-out zone (198.5 or more of 200): nothing more is counted as possible */
    public boolean isMaxedAtEnd() {
        return maxedAtEnd;
    }
}
