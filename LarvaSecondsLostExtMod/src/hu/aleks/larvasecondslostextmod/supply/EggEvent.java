package hu.aleks.larvasecondslostextmod.supply;

/**
 * An egg event of one player (F-1): an egg started ({@code Larva→Egg}), a unit hatched from an egg ({@code UnitBorn} with the egg as
 * creator), or an egg died (with killer and point).
 */
public final class EggEvent {

    private final int loop;

    /** Egg start and death: the larva/egg tag. Birth: the creator (egg) tag. */
    private final int eggTag;

    /** Birth: the hatched unit type; otherwise null. */
    private final String unitType;

    private final Integer killerPlayerId;

    private final int x;

    private final int y;

    private EggEvent( final int loop, final int eggTag, final String unitType, final Integer killerPlayerId, final int x, final int y ) {
        this.loop = loop;
        this.eggTag = eggTag;
        this.unitType = unitType;
        this.killerPlayerId = killerPlayerId;
        this.x = x;
        this.y = y;
    }

    public static EggEvent start( final int loop, final int eggTag ) {
        return new EggEvent( loop, eggTag, null, null, 0, 0 );
    }

    public static EggEvent birth( final int loop, final int creatorEggTag, final String unitType ) {
        return new EggEvent( loop, creatorEggTag, unitType, null, 0, 0 );
    }

    public static EggEvent death( final int loop, final int eggTag, final Integer killerPlayerId, final int x, final int y ) {
        return new EggEvent( loop, eggTag, null, killerPlayerId, x, y );
    }

    public int getLoop() {
        return loop;
    }

    public int getEggTag() {
        return eggTag;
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
