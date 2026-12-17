package io.github.minetonight.larvasecondslostextmod.production;

import java.util.Collections;
import java.util.Map;

/**
 * The skill metrics of one player over one window: a phase, 0:00 to 6:00 or 7:00, or the whole game (epic 23, 3.11; S26). Values in
 * loops or as ratios (0..1), {@code null} when the window has nothing to measure (no townhall, no chrono, no income).
 */
public final class WindowSkillMetrics {

    /** Pause thresholds of P1 in game clock seconds (2 s is the pick; 1 and 5 s for S14). */
    public static final int[] PAUSE_SECONDS = { 1, 2, 5 };

    final int from;

    final int to;

    PhaseUptime uptime;

    Map< ProductionGroup, Double > groupAllIdle = Collections.emptyMap();

    int[] pauseCounts = new int[ PAUSE_SECONDS.length ];

    long[] pauseLoops = new long[ PAUSE_SECONDS.length ];

    ChronoUse chrono;

    Double energyWaitLoops;

    long energyWaitSumLoops;

    int energyWaitCount;

    Double mainAbilityWaitLoops;

    Double mainAbilityShare;

    Double capacity;

    Double capacityArmyOnly;

    Double income;

    Double incomePerMinute;

    Double unspent;

    Double energyMissed;

    long townhallLoops;

    WindowSkillMetrics( final int from, final int to ) {
        this.from = from;
        this.to = to;
    }

    public int getFrom() {
        return from;
    }

    public int getTo() {
        return to;
    }

    /** @return worker, army and reactor uptime and the pooled group all-idle share (P1 in the 6:00 window, P4) */
    public PhaseUptime getUptime() {
        return uptime;
    }

    /** @return P4 per group (townhalls not included): all-idle loops / available loops; groups without an available loop are left out */
    public Map< ProductionGroup, Double > getGroupAllIdle() {
        return groupAllIdle;
    }

    /**
     * @param index an index into {@link #PAUSE_SECONDS}
     * @return idle stretches on any townhall of at least that many seconds inside the window (P1 pauses)
     */
    public int getPauseCount( final int index ) {
        return pauseCounts[ index ];
    }

    /** @return the loops of those stretches inside the window */
    public long getPauseLoops( final int index ) {
        return pauseLoops[ index ];
    }

    /** @return what the chrono-boosted loops did (P2), or null for a Terran player */
    public ChronoUse getChrono() {
        return chrono;
    }

    /** @return the mean energy wait in loops on the orbitals (Terran: MULE gap, P3) or nexuses (Protoss: chrono gap); any cast ends a wait */
    public Double getEnergyWaitLoops() {
        return energyWaitLoops;
    }

    /** @return the summed energy waits in loops (any cast ends a wait), for pooling over games (E23-S23) */
    public long getEnergyWaitSumLoops() {
        return energyWaitSumLoops;
    }

    /** @return the number of energy waits that ended in the window */
    public int getEnergyWaitCount() {
        return energyWaitCount;
    }

    /** @return the same wait when only MULEs (Terran) or chrono boosts (Protoss) end it */
    public Double getMainAbilityWaitLoops() {
        return mainAbilityWaitLoops;
    }

    /** @return the share of MULEs (Terran) or chrono boosts (Protoss) among the townhall casts */
    public Double getMainAbilityShare() {
        return mainAbilityShare;
    }

    /** @return production capacity / income (P5), townhalls included */
    public Double getCapacity() {
        return capacity;
    }

    /** @return production capacity without townhalls / income */
    public Double getCapacityArmyOnly() {
        return capacityArmyOnly;
    }

    /** @return minerals plus gas collected */
    public Double getIncome() {
        return income;
    }

    /** @return minerals plus gas collected per game minute */
    public Double getIncomePerMinute() {
        return incomePerMinute;
    }

    /** @return the energy missed at the cap by the townhalls in the window (3.5), null without an energy analysis */
    public Double getEnergyMissed() {
        return energyMissed;
    }

    /** @return the loops the energy townhalls (orbitals, nexuses) existed in the window, summed over the townhalls */
    public long getTownhallLoops() {
        return townhallLoops;
    }

    /** @return mean minerals plus gas in the bank over the samples */
    public Double getUnspent() {
        return unspent;
    }

    /** @return the spending quotient {@code 35 × (0.00137 × income per minute − ln unspent) + 240}, or null */
    public Double getSpendingQuotient() {
        if ( incomePerMinute == null || unspent == null || unspent.doubleValue() <= 0.0d )
            return null;
        return Double.valueOf( 35.0d * ( 0.00137d * incomePerMinute.doubleValue() - Math.log( unspent.doubleValue() ) ) + 240.0d );
    }
}
