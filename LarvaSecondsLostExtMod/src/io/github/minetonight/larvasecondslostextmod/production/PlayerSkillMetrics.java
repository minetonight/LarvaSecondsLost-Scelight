package io.github.minetonight.larvasecondslostextmod.production;

import io.github.minetonight.larvasecondslostextmod.LarvaGamePhase;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The skill metrics of one Terran or Protoss player (epic 23, 3.11; S26): the five picks and the unpicked candidates that S14
 * compares, per window, plus the values that exist once per game.
 */
public final class PlayerSkillMetrics {

    /** Window names besides the phases. */
    public static final String TO6MIN = "TO6MIN";

    public static final String TO7MIN = "TO7MIN";

    public static final String GAME = "GAME";

    /** The loops at which army supply is taken: 6:00, 8:00 and 10:00. */
    public static final int[] ARMY_SUPPLY_MINUTES = { 6, 8, 10 };

    private final Map< String, WindowSkillMetrics > windows;

    private final Integer thirdTownhallLoop;

    private final int townhallsAt6Min;

    private final Integer[] armySupply;

    private final ResearchIntervals.Result research;

    private final ProductionCapacity capacity;

    PlayerSkillMetrics( final Map< String, WindowSkillMetrics > windows, final Integer thirdTownhallLoop, final int townhallsAt6Min, final Integer[] armySupply,
            final ResearchIntervals.Result research, final ProductionCapacity capacity ) {
        this.windows = Collections.unmodifiableMap( new LinkedHashMap<>( windows ) );
        this.thirdTownhallLoop = thirdTownhallLoop;
        this.townhallsAt6Min = townhallsAt6Min;
        this.armySupply = armySupply.clone();
        this.research = research;
        this.capacity = capacity;
    }

    /** @return the windows in order: the phases the player reached, {@link #TO6MIN}, {@link #TO7MIN}, {@link #GAME} */
    public Map< String, WindowSkillMetrics > getWindows() {
        return windows;
    }

    /** @return the window, or null when the player did not reach the phase */
    public WindowSkillMetrics getWindow( final String name ) {
        return windows.get( name );
    }

    public WindowSkillMetrics getPhase( final LarvaGamePhase phase ) {
        return windows.get( phase.name() );
    }

    /** @return P1: townhall uptime from 0:00 to 6:00, or null without an available townhall loop */
    public Double getTownhallUptimeTo6Min() {
        return windows.get( TO6MIN ).getUptime().getWorkerUptime();
    }

    /** @return the second milestones column: army uptime over the game, or null without army production */
    public Double getArmyUptimeGame() {
        return windows.get( GAME ).getUptime().getArmyUptime();
    }

    /** @return the Terran milestones column (2026-12-19): the army production gap over the game in loops, or null without army production */
    public Double getArmyGapGame() {
        return windows.get( GAME ).getUptime().getArmyGapLoops();
    }

    /** @return the loop the third townhall was placed, or null with fewer than three finished townhalls */
    public Integer getThirdTownhallLoop() {
        return thirdTownhallLoop;
    }

    /** @return finished townhalls alive at 6:00 */
    public int getTownhallsAt6Min() {
        return townhallsAt6Min;
    }

    /**
     * @param index an index into {@link #ARMY_SUPPLY_MINUTES}
     * @return food used minus active workers at that minute, fixed point (× 4096), or null when the game ended before
     */
    public Integer getArmySupply( final int index ) {
        return armySupply[ index ];
    }

    /** @return the research intervals behind P2 */
    public ResearchIntervals.Result getResearch() {
        return research;
    }

    /** @return the cost rates behind P5 */
    public ProductionCapacity getCapacity() {
        return capacity;
    }
}
