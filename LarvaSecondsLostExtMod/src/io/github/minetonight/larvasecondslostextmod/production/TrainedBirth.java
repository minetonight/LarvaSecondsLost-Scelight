package io.github.minetonight.larvasecondslostextmod.production;

/** A unit's {@code UnitBorn} with a production structure as creator and a train ability (epic 23, 3.2 and F-10). */
public final class TrainedBirth {

    private final int loop;

    private final int unitTag;

    private final String unitType;

    private final int structureTag;

    private final String ability;

    public TrainedBirth( final int loop, final int unitTag, final String unitType, final int structureTag, final String ability ) {
        this.loop = loop;
        this.unitTag = unitTag;
        this.unitType = unitType;
        this.structureTag = structureTag;
        this.ability = ability;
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

    /** @return the creator: the structure that trained the unit */
    public int getStructureTag() {
        return structureTag;
    }

    /** @return the creator ability, such as {@code BarracksTrain} */
    public String getAbility() {
        return ability;
    }
}
