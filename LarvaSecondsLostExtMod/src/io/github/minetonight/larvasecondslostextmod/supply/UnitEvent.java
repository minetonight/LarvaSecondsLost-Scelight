package io.github.minetonight.larvasecondslostextmod.supply;

/**
 * A unit event of one player: Zerg (F-1) an egg started ({@code Larva→Egg}), a unit hatched from an egg ({@code UnitBorn} with the egg
 * as creator), or an egg died (with killer and point); Terran and Protoss (epic 23, 3.6) a depot or pylon placed ({@code UnitInit}) or
 * killed before it finished.
 */
public final class UnitEvent {

    private final int loop;

    /** Start and death: the unit's tag (a larva/egg, depot or pylon). Birth: the creator (egg) tag. */
    private final int tag;

    /** Birth: the hatched unit type; otherwise null. */
    private final String unitType;

    private final Integer killerPlayerId;

    private final int x;

    private final int y;

    private UnitEvent( final int loop, final int tag, final String unitType, final Integer killerPlayerId, final int x, final int y ) {
        this.loop = loop;
        this.tag = tag;
        this.unitType = unitType;
        this.killerPlayerId = killerPlayerId;
        this.x = x;
        this.y = y;
    }

    public static UnitEvent start( final int loop, final int tag ) {
        return new UnitEvent( loop, tag, null, null, 0, 0 );
    }

    public static UnitEvent birth( final int loop, final int creatorEggTag, final String unitType ) {
        return new UnitEvent( loop, creatorEggTag, unitType, null, 0, 0 );
    }

    public static UnitEvent death( final int loop, final int tag, final Integer killerPlayerId, final int x, final int y ) {
        return new UnitEvent( loop, tag, null, killerPlayerId, x, y );
    }

    public int getLoop() {
        return loop;
    }

    /** @return the unit's tag; for a birth the egg it hatched from */
    public int getTag() {
        return tag;
    }

    public String getUnitType() {
        return unitType;
    }

    public Integer getKillerPlayerId() {
        return killerPlayerId;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }
}
