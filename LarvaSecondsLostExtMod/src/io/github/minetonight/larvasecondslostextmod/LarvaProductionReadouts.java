package io.github.minetonight.larvasecondslostextmod;

import io.github.minetonight.larvasecondslostextmod.LarvaProductionLaneModel.Readout;
import io.github.minetonight.larvasecondslostextmod.supply.SupplyUnits;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The hover readouts of the T/P production rails (maintainer 2026-12-16): a production group's rail shows the supply used out of the cap
 * and the bank, a townhall's worker rail the workers and the army supply. Both read the player's last {@code PlayerStats} sample at or
 * before the hovered time (one every {@link LarvaGameClock#PLAYER_STATS_INTERVAL_LOOPS} loops). The army supply is food used minus the
 * workers and minus the workers in production (the game counts a worker's supply from its start, its workers only from its birth); army
 * units in production still count. The skill metrics' army supply (S26) does not take out the workers in production. Impersonal; times
 * through {@link LarvaGameClock}.
 */
final class LarvaProductionReadouts {

    private LarvaProductionReadouts() {
    }

    /** @return supply used / cap, minerals and gas at the hovered time; null without samples */
    static Readout supplyAndBank( final List< LarvaPlayerResourceSnapshot > snapshots ) {
        if ( snapshots == null || snapshots.isEmpty() )
            return null;
        return new SampleReadout( snapshots ) {
            @Override
            String text( final LarvaPlayerResourceSnapshot sample ) {
                return "Supply " + LarvaSpendingTooltipText.supply( sample ) + " · " + count( sample.getMineralsCurrent(), "mineral", "minerals" )
                        + " · " + count( sample.getGasCurrent(), "gas", "gas" );
            }
        };
    }

    /**
     * @param workerWindowsMs the townhalls' worker productions, {start, end} in game clock ms: a worker is in production inside one
     * @return the workers, those in production and the army supply at the hovered time; null without samples
     */
    static Readout workersAndArmy( final List< LarvaPlayerResourceSnapshot > snapshots, final List< long[] > workerWindowsMs ) {
        if ( snapshots == null || snapshots.isEmpty() )
            return null;
        return new SampleReadout( snapshots ) {
            @Override
            String text( final LarvaPlayerResourceSnapshot sample ) {
                final int inProduction = inProductionAt( workerWindowsMs, LarvaGameClock.loopToMs( sample.getLoop() ) );
                return workersAndArmyText( sample, inProduction, IN_PRODUCTION );
            }
        };
    }

    /** Words of the workers in production: Terran and Protoss. */
    static final String IN_PRODUCTION = "in production";

    /** Words of the drones in production: Zerg (2026-12-17). */
    static final String IN_EGGS = "in eggs";

    /**
     * @param inProduction the workers in production at the sample (drone eggs, workers in training)
     * @param inProductionWords {@link #IN_PRODUCTION} or {@link #IN_EGGS}
     * @return {@code 44 workers + 3 in eggs · army supply 13}: the line of every supply tooltip and townhall readout
     */
    static String workersAndArmyText( final LarvaPlayerResourceSnapshot sample, final int inProduction, final String inProductionWords ) {
        return count( sample.getWorkersActiveCount(), "worker", "workers" ) + ( inProduction > 0 ? " + " + inProduction + " " + inProductionWords : "" )
                + " · army supply " + armySupply( sample, inProduction );
    }

    /** @return the {start, end} loop windows that hold the loop: {@code start <= loop < end} */
    static int inProductionAtLoop( final List< int[] > windows, final int loop ) {
        int count = 0;
        if ( windows != null )
            for ( final int[] window : windows )
                if ( window[ 0 ] <= loop && loop < window[ 1 ] )
                    count++;
        return count;
    }

    /** @return the windows that hold the time: {@code start <= ms < end} */
    static int inProductionAt( final List< long[] > windowsMs, final long ms ) {
        int count = 0;
        for ( final long[] window : windowsMs )
            if ( window[ 0 ] <= ms && ms < window[ 1 ] )
                count++;
        return count;
    }

    /** @return food used minus the workers alive and in production, such as {@code 18} or {@code 18.5}; {@code unknown} without both */
    static String armySupply( final LarvaPlayerResourceSnapshot sample, final int workersInProduction ) {
        if ( sample.getFoodUsed() == null || sample.getWorkersActiveCount() == null )
            return "unknown";
        final int workers = sample.getWorkersActiveCount().intValue() + workersInProduction;
        return SupplyUnits.format( Math.max( 0, sample.getFoodUsed().intValue() - workers * SupplyUnits.ONE ) );
    }

    private static String count( final Integer value, final String one, final String many ) {
        if ( value == null )
            return "unknown " + many;
        return value + " " + ( value.intValue() == 1 ? one : many );
    }

    /** Finds the last sample at or before the hovered time and words it under its sample time. */
    private abstract static class SampleReadout implements Readout {

        private final List< LarvaPlayerResourceSnapshot > snapshots;

        private final List< Integer > loops = new ArrayList<>();

        SampleReadout( final List< LarvaPlayerResourceSnapshot > snapshots ) {
            this.snapshots = snapshots;
            for ( final LarvaPlayerResourceSnapshot snapshot : snapshots )
                loops.add( Integer.valueOf( snapshot.getLoop() ) );
        }

        abstract String text( LarvaPlayerResourceSnapshot sample );

        @Override
        public String at( final long ms ) {
            final int found = Collections.binarySearch( loops, Integer.valueOf( LarvaGameClock.msToLoop( ms ) ) );
            final int index = found >= 0 ? found : -found - 2;
            if ( index < 0 )
                return null;
            final LarvaPlayerResourceSnapshot sample = snapshots.get( index );
            return "<b>At " + LarvaGameClock.format( sample.getLoop() ) + "</b>: " + text( sample );
        }
    }
}
