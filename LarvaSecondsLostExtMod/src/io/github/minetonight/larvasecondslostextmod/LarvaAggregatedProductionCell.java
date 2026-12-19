package io.github.minetonight.larvasecondslostextmod;

import io.github.minetonight.larvasecondslostextmod.LarvaProductionBenchmarkRatingFormatter.Metric;
import io.github.minetonight.larvasecondslostextmod.production.WindowSums;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

/**
 * One window (a phase, 0:00 to 6:00, the whole game) in one bucket of a tracked Terran or Protoss player (E23-S23; epic 23, 3.9): the
 * sums pooled over the games that have the window, and the rankings of the pooled values against the per-game production bands of the
 * player's matchup. Immutable.
 */
final class LarvaAggregatedProductionCell {

    private final String window;

    private final WindowSums pooled;

    private final int windowGames;

    private final int gameCount;

    private final Map< Metric, LarvaRanking > rankings;

    /**
     * @param window the window's name ({@code EARLY}, {@code TO6MIN}, {@code GAME})
     * @param pooled the pooled sums; null if no game has the window
     * @param windowGames the games that have the window
     * @param gameCount the games of the bucket
     * @param rankings the rankings of the rated metrics; a missing one reads n/a
     */
    LarvaAggregatedProductionCell( final String window, final WindowSums pooled, final int windowGames, final int gameCount,
            final Map< Metric, LarvaRanking > rankings ) {
        this.window = window;
        this.pooled = pooled;
        this.windowGames = windowGames;
        this.gameCount = gameCount;
        this.rankings = Collections.unmodifiableMap( rankings.isEmpty() ? new EnumMap< Metric, LarvaRanking >( Metric.class )
                : new EnumMap<>( rankings ) );
    }

    /** @return the plain value a metric ranks: a share, a wait in loops, or capacity / income; null without data */
    static Double value( final Metric metric, final WindowSums sums ) {
        if ( sums == null )
            return null;
        switch ( metric ) {
            case WORKER_PRODUCTION :
                return sums.getWorkerShare();
            case ARMY_PRODUCTION :
                return sums.getArmyShare();
            case ARMY_GAP :
                return sums.getArmyGapLoops();
            case REACTOR_SLOTS :
                return sums.getReactorShare();
            case MULE_GAP :
            case CHRONO_GAP :
                return sums.getMeanWaitLoops();
            case THIRD_TOWNHALL :
                return sums.getMeanThirdTownhallLoop();
            case ARMY_SUPPLY_8 :
                return sums.getMeanArmySupply8();
            case CAPACITY_DISTANCE :
            default :
                return sums.getCapacityRatio();
        }
    }

    String getWindow() {
        return window;
    }

    /** @return the pooled sums, or null if no game of the bucket has the window */
    WindowSums getPooled() {
        return pooled;
    }

    /** @return the games whose sums are pooled: the games that reached the phase; for 0:00 to 6:00 the games that last until 6:12 */
    int getWindowGames() {
        return windowGames;
    }

    /** @return the games of the bucket */
    int getGameCount() {
        return gameCount;
    }

    /** @return the ranking of a metric's pooled value; never null */
    LarvaRanking getRanking( final Metric metric ) {
        final LarvaRanking ranking = rankings.get( metric );
        return ranking == null ? LarvaRanking.NOT_AVAILABLE : ranking;
    }
}
