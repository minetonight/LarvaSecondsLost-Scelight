package io.github.minetonight.larvasecondslostextmod.energy;

import io.github.minetonight.larvasecondslostextmod.LarvaGameClock;
import io.github.minetonight.larvasecondslostextmod.LarvaRace;

import java.util.ArrayList;
import java.util.List;

/** The townhall energy of one Terran or Protoss player (epic 23, S06): energy townhalls, their casts and the known-casts limit. */
public final class EnergyAnalyzer {

    /**
     * Game events that end this long before the end: Scelight stopped decoding them, so later casts are unknown and the player-game
     * stays out of the energy bands (F-16).
     */
    static final int EARLY_STOP_LOOPS = LarvaGameClock.secondsToLoops( 60 );

    private EnergyAnalyzer() {
    }

    /**
     * @param playerId the tracker player id
     * @param race the player's race
     * @param townhalls the player's townhalls with energy, in display order
     * @param casts the player's MULE births and commands
     * @param baseBuild the replay's base build
     * @param lastGameEventLoop the loop of the last decoded game event
     * @param endLoop the player's leave or the replay end
     * @return the analysis
     */
    public static PlayerEnergyAnalysis analyze( final int playerId, final LarvaRace race, final List< EnergyTownhall > townhalls,
            final TownhallCastCollector casts, final int baseBuild, final int lastGameEventLoop, final int endLoop ) {
        final TownhallCastCollector.Counts counts = casts.resolve( townhalls, baseBuild );
        final boolean stoppedEarly = lastGameEventLoop + EARLY_STOP_LOOPS < endLoop;
        final int knownUntil = stoppedEarly ? lastGameEventLoop + 1 : endLoop;
        return new PlayerEnergyAnalysis( playerId, race, new ArrayList<>( townhalls ), counts, knownUntil, stoppedEarly );
    }
}
