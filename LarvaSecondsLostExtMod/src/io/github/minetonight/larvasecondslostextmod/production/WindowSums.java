package io.github.minetonight.larvasecondslostextmod.production;

import io.github.minetonight.larvasecondslostextmod.LarvaGameClock;

/**
 * The sums of one window (a phase, 0:00 to 6:00, the whole game) that a multi analysis pools over the games of a Terran or Protoss
 * player (E23-S23; epic 23, 3.9): busy and available loops, energy missed and townhall loops, energy waits, chrono loops, production
 * capacity and income. Immutable; {@link #plus} adds the window of another game. The ratios are the pooled values: Σ busy / Σ available,
 * Σ energy missed / Σ townhall minutes, Σ wait loops / Σ waits, Σ capacity / Σ income; {@code null} where the denominator is 0.
 */
public final class WindowSums {

    /** Nothing: the start of a pool. */
    public static final WindowSums EMPTY = new WindowSums( new long[ Field.values().length ], 0.0d, 0.0d, 0.0d );

    /** The summed loops and counts, by position. */
    private enum Field {
        WORKER_BUSY, WORKER_AVAILABLE, ARMY_BUSY, ARMY_AVAILABLE, REACTOR_BUSY, REACTOR_AVAILABLE, GROUP_ALL_IDLE, GROUP_AVAILABLE,
        TOWNHALL_LOOPS, WAIT_LOOPS, WAITS, CHRONO_BUSY, CHRONO_BOOSTED,
        /** The whole game's window only: the third townhall's loop and army supply at 8:00 (fixed point), and the games that have them. */
        THIRD_LOOPS, THIRDS, ARMY8, ARMY8S,
        /** The army production gap (2026-12-19): capped idle loops and idle stretches of the non-townhall slots. */
        ARMY_GAP_LOOPS, ARMY_GAPS
    }

    private final long[] sums;

    private final double energyMissed;

    /** Production capacity (in resources) of the games that have both capacity and income. */
    private final double capacity;

    private final double income;

    private WindowSums( final long[] sums, final double energyMissed, final double capacity, final double income ) {
        this.sums = sums;
        this.energyMissed = energyMissed;
        this.capacity = capacity;
        this.income = income;
    }

    /** @return the sums of one game's window */
    public static WindowSums of( final WindowSkillMetrics m ) {
        final long[] sums = new long[ Field.values().length ];
        final PhaseUptime uptime = m.getUptime();
        if ( uptime != null ) {
            sums[ Field.WORKER_BUSY.ordinal() ] = uptime.getWorkerBusyLoops();
            sums[ Field.WORKER_AVAILABLE.ordinal() ] = uptime.getWorkerAvailableLoops();
            sums[ Field.ARMY_BUSY.ordinal() ] = uptime.getArmyBusyLoops();
            sums[ Field.ARMY_AVAILABLE.ordinal() ] = uptime.getArmyAvailableLoops();
            sums[ Field.REACTOR_BUSY.ordinal() ] = uptime.getReactorBusyLoops();
            sums[ Field.REACTOR_AVAILABLE.ordinal() ] = uptime.getReactorAvailableLoops();
            sums[ Field.GROUP_ALL_IDLE.ordinal() ] = uptime.getGroupAllIdleLoops();
            sums[ Field.GROUP_AVAILABLE.ordinal() ] = uptime.getGroupAvailableLoops();
            sums[ Field.ARMY_GAP_LOOPS.ordinal() ] = uptime.getArmyGapSumLoops();
            sums[ Field.ARMY_GAPS.ordinal() ] = uptime.getArmyGapCount();
        }
        sums[ Field.TOWNHALL_LOOPS.ordinal() ] = m.getTownhallLoops();
        sums[ Field.WAIT_LOOPS.ordinal() ] = m.getEnergyWaitSumLoops();
        sums[ Field.WAITS.ordinal() ] = m.getEnergyWaitCount();
        final ChronoUse chrono = m.getChrono();
        if ( chrono != null ) {
            sums[ Field.CHRONO_BUSY.ordinal() ] = chrono.getWorkerLoops() + chrono.getArmyLoops() + chrono.getResearchLoops();
            sums[ Field.CHRONO_BOOSTED.ordinal() ] = chrono.getBoostedLoops();
        }
        final boolean capacityKnown = m.getCapacity() != null && m.getIncome() != null;
        final double income = capacityKnown ? m.getIncome().doubleValue() : 0.0d;
        return new WindowSums( sums, m.getEnergyMissed() == null ? 0.0d : m.getEnergyMissed().doubleValue(),
                capacityKnown ? m.getCapacity().doubleValue() * income : 0.0d, income );
    }

    /**
     * @param thirdTownhallLoop the loop the third townhall was placed, or null for none
     * @param armySupply8 the army supply at 8:00 in fixed point ({@link io.github.minetonight.larvasecondslostextmod.supply.SupplyUnits#ONE}), or null
     * @return these sums with the game's one-value metrics (the whole game's window)
     */
    public WindowSums withGameValues( final Integer thirdTownhallLoop, final Integer armySupply8 ) {
        final long[] with = sums.clone();
        with[ Field.THIRD_LOOPS.ordinal() ] = thirdTownhallLoop == null ? 0 : thirdTownhallLoop.intValue();
        with[ Field.THIRDS.ordinal() ] = thirdTownhallLoop == null ? 0 : 1;
        with[ Field.ARMY8.ordinal() ] = armySupply8 == null ? 0 : armySupply8.intValue();
        with[ Field.ARMY8S.ordinal() ] = armySupply8 == null ? 0 : 1;
        return new WindowSums( with, energyMissed, capacity, income );
    }

    /** @return the mean loop of the third townhall over the games that placed one, or null */
    public Double getMeanThirdTownhallLoop() {
        return ratio( Field.THIRD_LOOPS, Field.THIRDS );
    }

    /** @return the games that placed a third townhall */
    public int getThirdTownhallGames() {
        return (int) get( Field.THIRDS );
    }

    /** @return the mean army supply at 8:00 (in supply, not fixed point) over the games that lasted until 8:00, or null */
    public Double getMeanArmySupply8() {
        final Double fixed = ratio( Field.ARMY8, Field.ARMY8S );
        return fixed == null ? null : Double.valueOf( fixed.doubleValue() / io.github.minetonight.larvasecondslostextmod.supply.SupplyUnits.ONE );
    }

    /** @return the games with an army supply at 8:00 */
    public int getArmySupply8Games() {
        return (int) get( Field.ARMY8S );
    }

    /** @return the sums of both windows */
    public WindowSums plus( final WindowSums other ) {
        final long[] added = new long[ sums.length ];
        for ( int i = 0; i < added.length; i++ )
            added[ i ] = sums[ i ] + other.sums[ i ];
        return new WindowSums( added, energyMissed + other.energyMissed, capacity + other.capacity, income + other.income );
    }

    /** @return worker production: Σ busy / Σ available townhall loops */
    public Double getWorkerShare() {
        return ratio( Field.WORKER_BUSY, Field.WORKER_AVAILABLE );
    }

    /** @return army production: Σ busy / Σ available loops of the other production buildings */
    public Double getArmyShare() {
        return ratio( Field.ARMY_BUSY, Field.ARMY_AVAILABLE );
    }

    /** @return the army production gap: Σ capped idle loops / Σ idle stretches; 0 without a stretch, null without an available slot */
    public Double getArmyGapLoops() {
        if ( get( Field.ARMY_AVAILABLE ) <= 0 )
            return null;
        return get( Field.ARMY_GAPS ) == 0 ? Double.valueOf( 0.0d ) : ratio( Field.ARMY_GAP_LOOPS, Field.ARMY_GAPS );
    }

    /** @return Σ idle stretches of the army production gap over the pooled games */
    public long getArmyGapCount() {
        return get( Field.ARMY_GAPS );
    }

    /** @return the reactor slots' Σ busy / Σ available loops (Terran) */
    public Double getReactorShare() {
        return ratio( Field.REACTOR_BUSY, Field.REACTOR_AVAILABLE );
    }

    /** @return the groups' Σ all-idle / Σ available loops */
    public Double getGroupAllIdleShare() {
        return ratio( Field.GROUP_ALL_IDLE, Field.GROUP_AVAILABLE );
    }

    /** @return Σ energy missed at the cap / Σ townhall minutes (energy per townhall per game minute) */
    public Double getEnergyMissedRate() {
        final long loops = get( Field.TOWNHALL_LOOPS );
        return loops <= 0 ? null : Double.valueOf( energyMissed / LarvaGameClock.loopsToMinutes( loops ) );
    }

    /** @return Σ wait loops / Σ waits: the MULE gap (Terran) or chrono gap (Protoss) in loops */
    public Double getMeanWaitLoops() {
        return ratio( Field.WAIT_LOOPS, Field.WAITS );
    }

    /** @return Σ waits: the MULE or chrono casts that ended a wait, over the pooled games */
    public long getWaitCount() {
        return get( Field.WAITS );
    }

    /** @return Σ busy boosted loops / Σ boosted loops (Protoss) */
    public Double getChronoEfficiency() {
        return ratio( Field.CHRONO_BUSY, Field.CHRONO_BOOSTED );
    }

    /** @return Σ production capacity / Σ income, townhalls included (P5) */
    public Double getCapacityRatio() {
        return income <= 0.0d ? null : Double.valueOf( capacity / income );
    }

    /** @return the sums for a dump: {@code worker=1200/1500 army=...} */
    public String describe() {
        return "worker=" + get( Field.WORKER_BUSY ) + "/" + get( Field.WORKER_AVAILABLE ) + " army=" + get( Field.ARMY_BUSY ) + "/"
                + get( Field.ARMY_AVAILABLE ) + " armyGap=" + get( Field.ARMY_GAP_LOOPS ) + "/" + get( Field.ARMY_GAPS ) + " reactor=" + get( Field.REACTOR_BUSY ) + "/" + get( Field.REACTOR_AVAILABLE ) + " allIdle="
                + get( Field.GROUP_ALL_IDLE ) + "/" + get( Field.GROUP_AVAILABLE ) + " energyMissed=" + Math.round( energyMissed ) + "/"
                + get( Field.TOWNHALL_LOOPS ) + " wait=" + get( Field.WAIT_LOOPS ) + "/" + get( Field.WAITS ) + " chrono=" + get( Field.CHRONO_BUSY )
                + "/" + get( Field.CHRONO_BOOSTED ) + " capacity=" + Math.round( capacity ) + "/" + Math.round( income )
                + ( get( Field.THIRDS ) + get( Field.ARMY8S ) > 0 ? " third=" + get( Field.THIRD_LOOPS ) + "/" + get( Field.THIRDS ) + " army8="
                        + get( Field.ARMY8 ) + "/" + get( Field.ARMY8S ) : "" );
    }

    private long get( final Field field ) {
        return sums[ field.ordinal() ];
    }

    private Double ratio( final Field part, final Field whole ) {
        final long denominator = get( whole );
        return denominator <= 0 ? null : Double.valueOf( (double) get( part ) / denominator );
    }
}
