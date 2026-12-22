package io.github.minetonight.larvasecondslostextmod.production;

import io.github.minetonight.larvasecondslostextmod.LarvaGamePhase;
import io.github.minetonight.larvasecondslostextmod.LarvaPhaseInterval;
import io.github.minetonight.larvasecondslostextmod.LarvaRace;
import io.github.minetonight.larvasecondslostextmod.energy.PlayerEnergyAnalysis;
import io.github.minetonight.larvasecondslostextmod.supply.PlayerSupplyAnalysis;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Everything the module knows about one Terran or Protoss player of a TvZ or PvZ game (epic 23). */
public final class TerranProtossPlayerAnalysis {

    private final int playerId;

    private final LarvaRace race;

    private final PlayerStructures structures;

    private final PlayerEnergyAnalysis energy;

    private final ProductionIntervalBuilder.Result intervals;

    private final WarpGateModel.Result warpGates;

    private final PlayerProductionAnalysis production;

    private final PlayerSkillMetrics skillMetrics;

    private final PlayerSupplyAnalysis supply;

    private final Map< LarvaGamePhase, LarvaPhaseInterval > phases;

    private final int baseBuild;

    private final boolean trainTimesMeasured;

    private final int endLoop;

    private final ChronoWindows chrono;

    /** the other player's race (a 1v1): with the player's race, the bucket of the rankings (Epic 24: every T/P matchup) */
    private final LarvaRace opponentRace;

    /** the active workers of the player's first {@code PlayerStats} sample (Epic 27, OQ-2: 8 in patch 5.0.16); null when unknown */
    private final Integer startingWorkers;

    TerranProtossPlayerAnalysis( final int playerId, final LarvaRace race, final PlayerStructures structures, final PlayerEnergyAnalysis energy,
            final ProductionIntervalBuilder.Result intervals, final WarpGateModel.Result warpGates, final PlayerProductionAnalysis production,
            final PlayerSkillMetrics skillMetrics, final PlayerSupplyAnalysis supply, final Map< LarvaGamePhase, LarvaPhaseInterval > phases,
            final int baseBuild, final boolean trainTimesMeasured, final int endLoop, final ChronoWindows chrono ) {
        this( playerId, race, structures, energy, intervals, warpGates, production, skillMetrics, supply, phases, baseBuild, trainTimesMeasured,
                endLoop, chrono, LarvaRace.ZERG );
    }

    TerranProtossPlayerAnalysis( final int playerId, final LarvaRace race, final PlayerStructures structures, final PlayerEnergyAnalysis energy,
            final ProductionIntervalBuilder.Result intervals, final WarpGateModel.Result warpGates, final PlayerProductionAnalysis production,
            final PlayerSkillMetrics skillMetrics, final PlayerSupplyAnalysis supply, final Map< LarvaGamePhase, LarvaPhaseInterval > phases,
            final int baseBuild, final boolean trainTimesMeasured, final int endLoop, final ChronoWindows chrono, final LarvaRace opponentRace ) {
        this( playerId, race, structures, energy, intervals, warpGates, production, skillMetrics, supply, phases, baseBuild, trainTimesMeasured,
                endLoop, chrono, opponentRace, null );
    }

    TerranProtossPlayerAnalysis( final int playerId, final LarvaRace race, final PlayerStructures structures, final PlayerEnergyAnalysis energy,
            final ProductionIntervalBuilder.Result intervals, final WarpGateModel.Result warpGates, final PlayerProductionAnalysis production,
            final PlayerSkillMetrics skillMetrics, final PlayerSupplyAnalysis supply, final Map< LarvaGamePhase, LarvaPhaseInterval > phases,
            final int baseBuild, final boolean trainTimesMeasured, final int endLoop, final ChronoWindows chrono, final LarvaRace opponentRace,
            final Integer startingWorkers ) {
        this.startingWorkers = startingWorkers;
        this.opponentRace = opponentRace;
        this.endLoop = endLoop;
        this.chrono = chrono;
        this.playerId = playerId;
        this.race = race;
        this.structures = structures;
        this.energy = energy;
        this.intervals = intervals;
        this.warpGates = warpGates;
        this.production = production;
        this.skillMetrics = skillMetrics;
        this.supply = supply;
        this.phases = Collections.unmodifiableMap( new LinkedHashMap<>( phases ) );
        this.baseBuild = baseBuild;
        this.trainTimesMeasured = trainTimesMeasured;
    }

    /** @return the active workers of the player's first {@code PlayerStats} sample (Epic 27, OQ-2); null when unknown */
    public Integer getStartingWorkers() {
        return startingWorkers;
    }

    /** @return the chrono boost windows on the player's structures (none for a Terran) */
    public ChronoWindows getChrono() {
        return chrono;
    }

    /** @return the skill metrics of 3.11 (S26) */
    public PlayerSkillMetrics getSkillMetrics() {
        return skillMetrics;
    }

    /** @return the supply rail (S11), or null without {@code PlayerStats} samples */
    public PlayerSupplyAnalysis getSupply() {
        return supply;
    }

    /** @return the end of the player's analysis: the player's leave, or the replay end */
    public int getEndLoop() {
        return endLoop;
    }

    /** @return the tracker player id */
    public int getPlayerId() {
        return playerId;
    }

    /** @return the other player's race: {@link LarvaRace#ZERG} in the ranked TvZ and PvZ */
    public LarvaRace getOpponentRace() {
        return opponentRace;
    }

    public LarvaRace getRace() {
        return race;
    }

    /** @return the production structures and add-ons (S05) */
    public PlayerStructures getStructures() {
        return structures;
    }

    /** @return the townhall energy (S06) */
    public PlayerEnergyAnalysis getEnergy() {
        return energy;
    }

    /** @return the production intervals on the slots (S08) */
    public ProductionIntervalBuilder.Result getIntervals() {
        return intervals;
    }

    /** @return the warp gate cooldowns of the warp-ins (S09); empty for a Terran */
    public WarpGateModel.Result getWarpGates() {
        return warpGates;
    }

    /** @return the slot timelines, group bars and uptimes (S10) */
    public PlayerProductionAnalysis getProduction() {
        return production;
    }

    /** @return the player's phases with the Zerg worker thresholds (E23-S12, 3.7); a phase not reached starts and ends at the replay end */
    public Map< LarvaGamePhase, LarvaPhaseInterval > getPhases() {
        return phases;
    }

    /** @return the replay's base build */
    public int getBaseBuild() {
        return baseBuild;
    }

    /** @return false when the replay's build is newer than the last build the train times were measured on (they are kept from it) */
    public boolean isTrainTimesMeasured() {
        return trainTimesMeasured;
    }
}
