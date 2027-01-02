package io.github.minetonight.larvasecondslostextmod.difference;

import io.github.minetonight.larvasecondslostextmod.LarvaPlayerResourceSnapshot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * One {@code PlayerStats} sample of a player for the difference lanes (Epic 28, Epic 36): supply, the standing army's value and the army
 * lost so far. The game writes one every 160 loops, plus one or two at the end. Immutable.
 */
public final class GameStateSample {

    private final int loop;

    private final int foodUsed;

    private final int foodMade;

    private final int armyMinerals;

    private final int armyGas;

    private final int armyMineralsLost;

    private final int armyGasLost;

    /**
     * @param loop the sample's loop
     * @param foodUsed supply used in fixed point ({@code SupplyUnits.ONE} per supply), units in production included, as the game counts it
     * @param foodMade supply cap in fixed point
     * @param armyMinerals minerals in the standing army (units in production and eggs not counted)
     * @param armyGas gas in the standing army
     * @param armyMineralsLost minerals of the army units lost since the start of the game; below 0 counts as 0 (Epic 36, D-10: the game
     *            refunds a cancelled warp-in through this value)
     * @param armyGasLost gas of the army units lost since the start of the game; below 0 counts as 0
     */
    public GameStateSample( final int loop, final int foodUsed, final int foodMade, final int armyMinerals, final int armyGas,
            final int armyMineralsLost, final int armyGasLost ) {
        this.loop = loop;
        this.foodUsed = foodUsed;
        this.foodMade = foodMade;
        this.armyMinerals = armyMinerals;
        this.armyGas = armyGas;
        this.armyMineralsLost = Math.max( 0, armyMineralsLost );
        this.armyGasLost = Math.max( 0, armyGasLost );
    }

    /**
     * @param snapshots a player's snapshots in loop order; may be null
     * @return the samples; a missing value counts as 0
     */
    public static List< GameStateSample > fromSnapshots( final List< LarvaPlayerResourceSnapshot > snapshots ) {
        if ( snapshots == null || snapshots.isEmpty() )
            return Collections.emptyList();
        final List< GameStateSample > samples = new ArrayList<>( snapshots.size() );
        for ( final LarvaPlayerResourceSnapshot snapshot : snapshots )
            samples.add( new GameStateSample( snapshot.getLoop(), zero( snapshot.getFoodUsed() ), zero( snapshot.getFoodMade() ),
                    zero( snapshot.getArmyMinerals() ), zero( snapshot.getArmyGas() ), zero( snapshot.getArmyMineralsLost() ),
                    zero( snapshot.getArmyGasLost() ) ) );
        return Collections.unmodifiableList( samples );
    }

    private static int zero( final Integer value ) {
        return value == null ? 0 : value.intValue();
    }

    public int getLoop() {
        return loop;
    }

    /** @return supply used in fixed point */
    public int getFoodUsed() {
        return foodUsed;
    }

    /** @return supply cap in fixed point */
    public int getFoodMade() {
        return foodMade;
    }

    /** @return minerals in the standing army */
    public int getArmyMinerals() {
        return armyMinerals;
    }

    /** @return gas in the standing army */
    public int getArmyGas() {
        return armyGas;
    }

    /** @return minerals and gas in the standing army */
    public int getArmyValue() {
        return armyMinerals + armyGas;
    }

    /** @return minerals of the army units lost since the start of the game */
    public int getArmyMineralsLost() {
        return armyMineralsLost;
    }

    /** @return gas of the army units lost since the start of the game */
    public int getArmyGasLost() {
        return armyGasLost;
    }

    /** @return minerals and gas of the army units lost since the start of the game */
    public int getArmyLost() {
        return armyMineralsLost + armyGasLost;
    }
}
