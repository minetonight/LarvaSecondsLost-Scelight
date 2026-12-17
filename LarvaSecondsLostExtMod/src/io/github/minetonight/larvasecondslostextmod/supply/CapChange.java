package io.github.minetonight.larvasecondslostextmod.supply;

/**
 * A change of a player's supply cap: an overlord born or a hatchery finished (gain), or one of them died (loss). A death keeps
 * the killer and the point for the cause of a block (Epic 21, 3.1).
 */
public final class CapChange {

    /** What gives the supply; Terran and Protoss (epic 23, 3.6): a supply depot or pylon, and a supply drop on a depot. */
    public enum Provider {
        OVERLORD, TOWN_HALL, SUPPLY_STRUCTURE, SUPPLY_DROP
    }

    private final int loop;

    private final Provider provider;

    private final boolean gain;

    private final int tag;

    private final Integer killerPlayerId;

    private final int x;

    private final int y;

    private CapChange( final int loop, final Provider provider, final boolean gain, final int tag, final Integer killerPlayerId, final int x,
            final int y ) {
        this.loop = loop;
        this.provider = provider;
        this.gain = gain;
        this.tag = tag;
        this.killerPlayerId = killerPlayerId;
        this.x = x;
        this.y = y;
    }

    public static CapChange gain( final int loop, final Provider provider, final int tag ) {
        return new CapChange( loop, provider, true, tag, null, 0, 0 );
    }

    public static CapChange loss( final int loop, final Provider provider, final int tag, final Integer killerPlayerId, final int x, final int y ) {
        return new CapChange( loop, provider, false, tag, killerPlayerId, x, y );
    }

    public int getLoop() {
        return loop;
    }

    public Provider getProvider() {
        return provider;
    }

    public boolean isGain() {
        return gain;
    }

    public int getTag() {
        return tag;
    }

    /** @return the killer's player id, or null (no killer recorded) */
    public Integer getKillerPlayerId() {
        return killerPlayerId;
    }

    /** @return tracker-scale x of a death */
    public int getX() {
        return x;
    }

    /** @return tracker-scale y of a death */
    public int getY() {
        return y;
    }
}
