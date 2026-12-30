package io.github.minetonight.larvasecondslostextmod.resources;

import io.github.minetonight.larvasecondslostextmod.LarvaPlayerResourceSnapshot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * One {@code PlayerStats} sample of a player (Epic 24): the bank and the collection rates. The game writes one every 160 loops, plus
 * one or two at the end (F-8). Immutable.
 */
public final class ResourceSample {

    private final int loop;

    private final int minerals;

    private final int gas;

    private final int mineralsRate;

    private final int gasRate;

    /** the active workers of the sample (Epic 28), or null when unknown */
    private final Integer workers;

    /**
     * @param loop the sample's loop
     * @param minerals minerals in the bank
     * @param gas gas in the bank
     * @param mineralsRate minerals collection rate per game minute
     * @param gasRate gas collection rate per game minute
     */
    public ResourceSample( final int loop, final int minerals, final int gas, final int mineralsRate, final int gasRate ) {
        this( loop, minerals, gas, mineralsRate, gasRate, null );
    }

    /**
     * @param workers the active workers of the sample, or null when unknown (Epic 28: the income delta tooltips)
     */
    public ResourceSample( final int loop, final int minerals, final int gas, final int mineralsRate, final int gasRate, final Integer workers ) {
        this.workers = workers;
        this.loop = loop;
        this.minerals = minerals;
        this.gas = gas;
        this.mineralsRate = mineralsRate;
        this.gasRate = gasRate;
    }

    /**
     * @param snapshots a player's snapshots in loop order; may be null
     * @return the samples; a missing value counts as 0
     */
    public static List< ResourceSample > fromSnapshots( final List< LarvaPlayerResourceSnapshot > snapshots ) {
        if ( snapshots == null || snapshots.isEmpty() )
            return Collections.emptyList();
        final List< ResourceSample > samples = new ArrayList<>( snapshots.size() );
        for ( final LarvaPlayerResourceSnapshot snapshot : snapshots )
            samples.add( new ResourceSample( snapshot.getLoop(), zero( snapshot.getMineralsCurrent() ), zero( snapshot.getGasCurrent() ),
                    zero( snapshot.getMineralsCollectionRate() ), zero( snapshot.getGasCollectionRate() ), snapshot.getWorkersActiveCount() ) );
        return Collections.unmodifiableList( samples );
    }

    private static int zero( final Integer value ) {
        return value == null ? 0 : value.intValue();
    }

    public int getLoop() {
        return loop;
    }

    public int getMinerals() {
        return minerals;
    }

    public int getGas() {
        return gas;
    }

    /** @return minerals collection rate per game minute */
    public int getMineralsRate() {
        return mineralsRate;
    }

    /** @return gas collection rate per game minute */
    public int getGasRate() {
        return gasRate;
    }

    /** @return the active workers of the sample, or null when unknown */
    public Integer getWorkers() {
        return workers;
    }
}
