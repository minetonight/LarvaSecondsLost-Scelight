package io.github.minetonight.larvasecondslostextmod.production;

/** A warped-in unit (epic 23, 3.4): its {@code UnitInit}, which comes in the loop of the warp-in command (F-11, offset 0). */
public final class WarpIn {

    private final int loop;

    private final int unitTag;

    private final String unitType;

    private final int killedLoop;

    /**
     * @param loop the {@code UnitInit} loop, which is the cast
     * @param unitTag the unit's tag
     * @param unitType the unit type
     */
    public WarpIn( final int loop, final int unitTag, final String unitType ) {
        this( loop, unitTag, unitType, -1 );
    }

    /**
     * @param loop the {@code UnitInit} loop, which is the cast
     * @param unitTag the unit's tag
     * @param unitType the unit type
     * @param killedLoop the loop the unit died while still warping in (before its {@code UnitDone}), or -1
     */
    public WarpIn( final int loop, final int unitTag, final String unitType, final int killedLoop ) {
        this.loop = loop;
        this.unitTag = unitTag;
        this.unitType = unitType;
        this.killedLoop = killedLoop;
    }

    public int getLoop() {
        return loop;
    }

    public int getUnitTag() {
        return unitTag;
    }

    public String getUnitType() {
        return unitType;
    }

    /** @return the loop the unit died while still warping in, or -1: its warp gate is free from then on (F-20) */
    public int getKilledLoop() {
        return killedLoop;
    }

    @Override
    public String toString() {
        return unitType + '@' + loop;
    }
}
