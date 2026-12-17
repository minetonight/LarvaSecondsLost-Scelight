package io.github.minetonight.larvasecondslostextmod.supply;

/** A town hall of any player, alive from its start to its death: decides which side of the map a loss was on (OQ-3). */
public final class TownHall {

    private final int ownerPlayerId;

    private final int x;

    private final int y;

    private final int fromLoop;

    private final int toLoop;

    public TownHall( final int ownerPlayerId, final int x, final int y, final int fromLoop, final int toLoop ) {
        this.ownerPlayerId = ownerPlayerId;
        this.x = x;
        this.y = y;
        this.fromLoop = fromLoop;
        this.toLoop = toLoop;
    }

    public int getOwnerPlayerId() {
        return ownerPlayerId;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getFromLoop() {
        return fromLoop;
    }

    /** @return the loop of its death, or {@link Integer#MAX_VALUE} while it lives */
    public int getToLoop() {
        return toLoop;
    }

    /** @return true if it stood at that loop (a town hall that dies at the loop does not count) */
    public boolean isAliveAt( final int loop ) {
        return fromLoop <= loop && loop < toLoop;
    }

    /** @return the same town hall, dead from that loop on */
    public TownHall diedAt( final int loop ) {
        return new TownHall( ownerPlayerId, x, y, fromLoop, loop );
    }
}
