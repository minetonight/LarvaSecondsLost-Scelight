package io.github.minetonight.larvasecondslostextmod.energy;

import io.github.minetonight.larvasecondslostextmod.LarvaGameClock;

/** Energy rules of orbital commands and nexuses (epic 23, F-4 and F-13). */
public final class TownhallEnergyRules {

    /** Energy when the orbital's morph ends or the nexus finishes (the starting nexus at loop 0). */
    public static final double START = 50.0d;

    /** Most energy a townhall can hold. */
    public static final double CAP = 200.0d;

    /** 0.5625 per Normal-speed second of the game data, as the queen: 0.03515625 per loop, 50 energy in about 1,422 loops. */
    public static final double PER_LOOP = 0.5625d / LarvaGameClock.LOOPS_PER_GAME_DATA_SECOND;

    /** Every townhall ability costs 50 energy. */
    public static final double CAST_COST = 50.0d;

    private TownhallEnergyRules() {
    }
}
