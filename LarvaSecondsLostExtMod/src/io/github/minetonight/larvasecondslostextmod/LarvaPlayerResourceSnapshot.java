package io.github.minetonight.larvasecondslostextmod;

/**
 * Immutable player resource snapshot extracted from replay tracker events.
 */
public class LarvaPlayerResourceSnapshot {

    /** Player name owning the snapshot. */
    private final String playerName;

    /** Replay loop of the snapshot. */
    private final int loop;

    /** Formatted replay time. */
    private final String timeLabel;

    /** Minerals available at the snapshot, if known. */
    private final Integer mineralsCurrent;

    /** Gas available at the snapshot, if known. */
    private final Integer gasCurrent;

    /** Food used at the snapshot, in fixed-point tracker units. */
    private final Integer foodUsed;

    /** Food made at the snapshot, in fixed-point tracker units. */
    private final Integer foodMade;

    /** Workers active count at the snapshot, if known. */
    private final Integer workersActiveCount;

    /** Minerals collection rate per game minute at the snapshot, if known (Epic 24: spending quotient). */
    private final Integer mineralsCollectionRate;

    /** Gas collection rate per game minute at the snapshot, if known (Epic 24). */
    private final Integer gasCollectionRate;

    /** Minerals in the standing army at the snapshot, if known (Epic 28: Scelight's Army Resources Current; not in production). */
    private final Integer armyMinerals;

    /** Gas in the standing army at the snapshot, if known (Epic 28). */
    private final Integer armyGas;

    /** Minerals of the army units lost since the start of the game, if known (Epic 36: Scelight's Army Resources Lost). */
    private final Integer armyMineralsLost;

    /** Gas of the army units lost since the start of the game, if known (Epic 36). */
    private final Integer armyGasLost;

    /**
     * Creates a new player resource snapshot.
     *
     * @param playerName player name owning the snapshot
     * @param loop replay loop of the snapshot
     * @param timeLabel formatted replay time
     * @param mineralsCurrent minerals available at the snapshot
     * @param gasCurrent gas available at the snapshot
     */
    public LarvaPlayerResourceSnapshot( final String playerName, final int loop, final String timeLabel, final Integer mineralsCurrent,
            final Integer gasCurrent, final Integer foodUsed, final Integer foodMade, final Integer workersActiveCount ) {
        this( playerName, loop, timeLabel, mineralsCurrent, gasCurrent, foodUsed, foodMade, workersActiveCount, null, null );
    }

    /**
     * Creates a snapshot with the collection rates of the {@code PlayerStats} event (Epic 24).
     *
     * @param mineralsCollectionRate minerals collection rate per game minute
     * @param gasCollectionRate gas collection rate per game minute
     */
    public LarvaPlayerResourceSnapshot( final String playerName, final int loop, final String timeLabel, final Integer mineralsCurrent,
            final Integer gasCurrent, final Integer foodUsed, final Integer foodMade, final Integer workersActiveCount,
            final Integer mineralsCollectionRate, final Integer gasCollectionRate ) {
        this( playerName, loop, timeLabel, mineralsCurrent, gasCurrent, foodUsed, foodMade, workersActiveCount, mineralsCollectionRate,
                gasCollectionRate, null, null );
    }

    /**
     * Creates a snapshot with the standing army's value (Epic 28: the army value difference lane).
     *
     * @param armyMinerals minerals in the standing army ({@code mineralsUsedCurrentArmy}): units in production and eggs not counted
     * @param armyGas gas in the standing army ({@code vespeneUsedCurrentArmy})
     */
    public LarvaPlayerResourceSnapshot( final String playerName, final int loop, final String timeLabel, final Integer mineralsCurrent,
            final Integer gasCurrent, final Integer foodUsed, final Integer foodMade, final Integer workersActiveCount,
            final Integer mineralsCollectionRate, final Integer gasCollectionRate, final Integer armyMinerals, final Integer armyGas ) {
        this( playerName, loop, timeLabel, mineralsCurrent, gasCurrent, foodUsed, foodMade, workersActiveCount, mineralsCollectionRate,
                gasCollectionRate, armyMinerals, armyGas, null, null );
    }

    /**
     * Creates a snapshot with the army lost so far (Epic 36: the army losses difference lane).
     *
     * @param armyMineralsLost minerals of the army units lost since the start of the game ({@code mineralsLostArmy}); the game refunds
     *            a cancelled warp-in through it, so it can fall and even be negative
     * @param armyGasLost gas of the army units lost since the start of the game ({@code vespeneLostArmy})
     */
    public LarvaPlayerResourceSnapshot( final String playerName, final int loop, final String timeLabel, final Integer mineralsCurrent,
            final Integer gasCurrent, final Integer foodUsed, final Integer foodMade, final Integer workersActiveCount,
            final Integer mineralsCollectionRate, final Integer gasCollectionRate, final Integer armyMinerals, final Integer armyGas,
            final Integer armyMineralsLost, final Integer armyGasLost ) {
        this.armyMinerals = armyMinerals;
        this.armyGas = armyGas;
        this.armyMineralsLost = armyMineralsLost;
        this.armyGasLost = armyGasLost;
        this.mineralsCollectionRate = mineralsCollectionRate;
        this.gasCollectionRate = gasCollectionRate;
        this.playerName = playerName;
        this.loop = loop;
        this.timeLabel = timeLabel;
        this.mineralsCurrent = mineralsCurrent;
        this.gasCurrent = gasCurrent;
        this.foodUsed = foodUsed;
        this.foodMade = foodMade;
        this.workersActiveCount = workersActiveCount;
    }

    public String getPlayerName() {
        return playerName;
    }

    public int getLoop() {
        return loop;
    }

    public String getTimeLabel() {
        return timeLabel;
    }

    public Integer getMineralsCurrent() {
        return mineralsCurrent;
    }

    public Integer getGasCurrent() {
        return gasCurrent;
    }

    public Integer getFoodUsed() {
        return foodUsed;
    }

    public Integer getFoodMade() {
        return foodMade;
    }

    public Integer getWorkersActiveCount() {
        return workersActiveCount;
    }

    /** @return the minerals collection rate per game minute, or null */
    public Integer getMineralsCollectionRate() {
        return mineralsCollectionRate;
    }

    /** @return the gas collection rate per game minute, or null */
    public Integer getGasCollectionRate() {
        return gasCollectionRate;
    }

    /** @return the minerals in the standing army, or null */
    public Integer getArmyMinerals() {
        return armyMinerals;
    }

    /** @return the gas in the standing army, or null */
    public Integer getArmyGas() {
        return armyGas;
    }

    /** @return the minerals of the army units lost since the start of the game, or null */
    public Integer getArmyMineralsLost() {
        return armyMineralsLost;
    }

    /** @return the gas of the army units lost since the start of the game, or null */
    public Integer getArmyGasLost() {
        return armyGasLost;
    }

}
