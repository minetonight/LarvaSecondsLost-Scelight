package io.github.minetonight.larvasecondslostextmod.production;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

/**
 * Production capacity (epic 23, 3.11 P5): for every available slot-loop, the building's cost rate in minerals plus gas per loop, what
 * the slot could spend if it never stopped. A building's rate is the cost of what it produced (trained units and warp-ins) over the
 * loops that took; a building that produced nothing takes its group's default unit from the S07 table, per cooldown on a warp gate.
 * A reactor slot has its building's rate, so reactors double capacity.
 */
public final class ProductionCapacity {

    private static final String WARP_GATE = "WarpGate";

    private final PlayerProductionAnalysis production;

    private final Map< Integer, Double > rateByTag;

    private final Map< String, Integer > unknownCosts;

    private ProductionCapacity( final PlayerProductionAnalysis production, final Map< Integer, Double > rateByTag, final Map< String, Integer > unknownCosts ) {
        this.production = production;
        this.rateByTag = rateByTag;
        this.unknownCosts = Collections.unmodifiableMap( unknownCosts );
    }

    /**
     * @param structures the player's structure lives
     * @param intervals the player's production intervals
     * @param warpGates the player's warp gate cooldowns
     * @param production the player's slot timelines
     * @param table unit costs, train loops, warp gate cooldowns, default units
     * @param baseBuild the replay's base build
     * @return the capacity model
     */
    public static ProductionCapacity build( final PlayerStructures structures, final ProductionIntervalBuilder.Result intervals,
            final WarpGateModel.Result warpGates, final PlayerProductionAnalysis production, final TrainTimeTable table, final int baseBuild ) {
        final Map< Integer, double[] > sums = new HashMap<>();
        final Map< String, Integer > unknown = new TreeMap<>();
        for ( final ProductionInterval interval : intervals.all() )
            add( sums, unknown, table, baseBuild, interval.getStructureTag(), interval.getUnitType(), interval.getEnd() - interval.getStart() );
        for ( final WarpGateCooldown cooldown : warpGates.all() )
            add( sums, unknown, table, baseBuild, cooldown.getWarpGateTag(), cooldown.getUnitType(), cooldown.getEnd() - cooldown.getStart() );
        final Map< Integer, Double > rates = new HashMap<>();
        for ( final StructureLife life : structures.getLives() ) {
            final double[] sum = sums.get( Integer.valueOf( life.getTag() ) );
            final Double rate = sum != null && sum[ 1 ] > 0 ? Double.valueOf( sum[ 0 ] / sum[ 1 ] ) : defaultRate( life, table, baseBuild );
            if ( rate != null )
                rates.put( Integer.valueOf( life.getTag() ), rate );
        }
        return new ProductionCapacity( production, rates, unknown );
    }

    private static void add( final Map< Integer, double[] > sums, final Map< String, Integer > unknown, final TrainTimeTable table, final int baseBuild,
            final int tag, final String unit, final int loops ) {
        final int[] cost = table.costOf( unit, baseBuild );
        if ( cost == null ) {
            final Integer old = unknown.get( unit );
            unknown.put( unit, Integer.valueOf( old == null ? 1 : old.intValue() + 1 ) );
            return;
        }
        if ( loops <= 0 )
            return;
        double[] sum = sums.get( Integer.valueOf( tag ) );
        if ( sum == null ) {
            sum = new double[ 2 ];
            sums.put( Integer.valueOf( tag ), sum );
        }
        sum[ 0 ] += cost[ 0 ] + cost[ 1 ];
        sum[ 1 ] += loops;
    }

    /** @return the cost rate of the group's default unit (per cooldown for a warp gate), or null when unknown */
    private static Double defaultRate( final StructureLife life, final TrainTimeTable table, final int baseBuild ) {
        final String unit = table.defaultUnitOf( life.getGroup() );
        if ( unit == null )
            return null;
        final int[] cost = table.costOf( unit, baseBuild );
        final Integer loops = WARP_GATE.equals( life.getEndType() ) ? table.warpGateCooldownLoops( unit, baseBuild ) : table.trainLoops( unit, baseBuild );
        return cost == null || loops == null || loops.intValue() <= 0 ? null : Double.valueOf( (double) ( cost[ 0 ] + cost[ 1 ] ) / loops.intValue() );
    }

    /** @return the building's cost rate in minerals plus gas per loop, or null when unknown */
    public Double rateOf( final int structureTag ) {
        return rateByTag.get( Integer.valueOf( structureTag ) );
    }

    /**
     * @param from first loop of the window
     * @param to loop after the window
     * @param includeTownhalls false for the army-only variant
     * @return minerals plus gas the available slots could spend inside the window
     */
    public double capacityIn( final int from, final int to, final boolean includeTownhalls ) {
        double capacity = 0.0d;
        for ( final StructureTimeline timeline : production.getTimelines() ) {
            if ( !includeTownhalls && timeline.getGroup().isTownhalls() )
                continue;
            final Double rate = rateOf( timeline.getStructureTag() );
            if ( rate != null )
                capacity += timeline.availableLoopsIn( from, to ) * rate.doubleValue();
        }
        return capacity;
    }

    /** @return produced units without a cost in the table, by name */
    public Map< String, Integer > getUnknownCosts() {
        return unknownCosts;
    }
}
