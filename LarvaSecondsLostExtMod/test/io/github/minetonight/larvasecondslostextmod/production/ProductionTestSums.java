package io.github.minetonight.larvasecondslostextmod.production;

import java.util.LinkedHashMap;
import java.util.Map;

/** Synthetic production sums of Terran or Protoss player-games for the multi analysis tests (E23-S23). Not a test class itself. */
public final class ProductionTestSums {

    private ProductionTestSums() {
    }

    /**
     * @return the sums of one window: worker and army busy / available loops, energy waits (sum of loops, count), production capacity as a
     *         ratio of the income
     */
    public static WindowSums window( final long workerBusy, final long workerAvailable, final long armyBusy, final long armyAvailable,
            final long waitLoops, final int waits, final double capacityRatio, final double income ) {
        final WindowSkillMetrics m = new WindowSkillMetrics( 0, 1 );
        m.uptime = new PhaseUptime( 0, 1, workerBusy, workerAvailable, armyBusy, armyAvailable, 0L, 0L, 0L, 0L, 0L, 0L );
        m.energyWaitSumLoops = waitLoops;
        m.energyWaitCount = waits;
        m.capacity = Double.valueOf( capacityRatio );
        m.income = Double.valueOf( income );
        m.energyMissed = Double.valueOf( 0.0d );
        return WindowSums.of( m );
    }

    /** @return a game whose every window (the phases, 0:00 to 6:00 and the game) has the same sums */
    public static ProductionGameSums game( final int endLoop, final WindowSums sums ) {
        final Map< String, WindowSums > windows = new LinkedHashMap<>();
        for ( final String window : ProductionGameSums.WINDOWS )
            windows.put( window, sums );
        return new ProductionGameSums( windows, endLoop );
    }

    /** @return a game with the given windows only */
    public static ProductionGameSums game( final int endLoop, final Map< String, WindowSums > windows ) {
        return new ProductionGameSums( new LinkedHashMap<>( windows ), endLoop );
    }
}
