package io.github.minetonight.larvasecondslostextmod.energy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Energy of one caster over time (epic 23, 3.5; generalized from {@code queens/QueenEnergyTimeline}): a start energy at the start
 * loop, regeneration per loop up to a cap, minus spends added in loop order. A spend the caster cannot afford sets the energy to 0
 * and counts as a conflict.
 */
public final class EnergyTimeline {

    /** Tolerance for energy comparisons. */
    static final double EPSILON = 1e-6d;

    private final int startLoop;

    private final int endLoop;

    private final double startEnergy;

    private final double perLoop;

    private final double cap;

    private final List< Integer > spendLoops = new ArrayList<>();

    private final List< Double > spendCosts = new ArrayList<>();

    private final List< Double > energyAfter = new ArrayList<>();

    private int conflictCount;

    /**
     * @param startLoop the loop the caster has {@code startEnergy}
     * @param endLoop the loop after the caster's last loop
     * @param startEnergy energy at the start loop
     * @param perLoop regeneration per game loop
     * @param cap most energy the caster can hold
     */
    public EnergyTimeline( final int startLoop, final int endLoop, final double startEnergy, final double perLoop, final double cap ) {
        if ( perLoop <= 0.0d || cap <= 0.0d )
            throw new IllegalArgumentException( "regeneration and cap must be positive" );
        this.startLoop = startLoop;
        this.endLoop = Math.max( startLoop, endLoop );
        this.startEnergy = startEnergy;
        this.perLoop = perLoop;
        this.cap = cap;
    }

    /** @return a townhall's timeline: 50 at the start, the queen's regeneration, cap 200 */
    public static EnergyTimeline townhall( final int startLoop, final int endLoop ) {
        return new EnergyTimeline( startLoop, endLoop, TownhallEnergyRules.START, TownhallEnergyRules.PER_LOOP, TownhallEnergyRules.CAP );
    }

    public int getStartLoop() {
        return startLoop;
    }

    public int getEndLoop() {
        return endLoop;
    }

    public double getPerLoop() {
        return perLoop;
    }

    public double getCap() {
        return cap;
    }

    /** @return true while the caster exists at the loop */
    public boolean isAliveAt( final int loop ) {
        return loop >= startLoop && loop < endLoop;
    }

    /** @return spends the caster could not afford; each set the energy to 0 */
    public int getConflictCount() {
        return conflictCount;
    }

    public int getSpendCount() {
        return spendLoops.size();
    }

    /** @return the loops of the spends, in order */
    public List< Integer > getSpendLoops() {
        return Collections.unmodifiableList( spendLoops );
    }

    /** @return the energy after each spend, in order */
    public List< Double > getEnergyAfterSpends() {
        return Collections.unmodifiableList( energyAfter );
    }

    /**
     * @param loop a loop at or after the last added spend
     * @return energy at the loop after all spends added so far
     */
    public double energyNow( final int loop ) {
        if ( spendLoops.isEmpty() )
            return regenerate( startEnergy, startLoop, loop );
        final int last = spendLoops.size() - 1;
        return regenerate( energyAfter.get( last ).doubleValue(), spendLoops.get( last ).intValue(), loop );
    }

    /** @return true if the caster has the energy for the cost at the loop (at or after the last added spend) */
    public boolean canAfford( final int loop, final double cost ) {
        return isAliveAt( loop ) && energyNow( loop ) + EPSILON >= cost;
    }

    /**
     * @param loop a game loop
     * @return energy after the spends at that loop; 0 before the start
     */
    public double energyAt( final int loop ) {
        if ( loop < startLoop )
            return 0.0d;
        int index = -1;
        while ( index + 1 < spendLoops.size() && spendLoops.get( index + 1 ).intValue() <= loop )
            index++;
        return index < 0 ? regenerate( startEnergy, startLoop, loop ) : regenerate( energyAfter.get( index ).doubleValue(), spendLoops.get( index ).intValue(), loop );
    }

    /**
     * Adds a spend at or after the last one.
     *
     * @return the energy before the spend
     */
    public double addSpend( final int loop, final double cost ) {
        if ( !spendLoops.isEmpty() && loop < spendLoops.get( spendLoops.size() - 1 ).intValue() )
            throw new IllegalArgumentException( "Spends must be added in loop order." );
        final double before = energyNow( loop );
        final double after = before - cost;
        if ( after < -EPSILON )
            conflictCount++;
        spendLoops.add( Integer.valueOf( loop ) );
        spendCosts.add( Double.valueOf( cost ) );
        energyAfter.add( Double.valueOf( Math.max( 0.0d, after ) ) );
        return before;
    }

    /** @return the loops needed to regenerate the energy (rounded up) */
    public int loopsToRegenerate( final double energy ) {
        return energy <= EPSILON ? 0 : (int) Math.ceil( energy / perLoop - EPSILON );
    }

    /**
     * @param threshold lowest energy of the zone
     * @param until zones stop at this loop (the end, or the last loop whose casts are known)
     * @return {@code [from, to)} intervals with energy at or above the threshold and below the cap, in order
     */
    public List< int[] > belowCapIntervals( final double threshold, final int until ) {
        final List< int[] > result = new ArrayList<>();
        for ( int segment = 0; segment <= spendLoops.size(); segment++ ) {
            final int[] bounds = segmentBounds( segment, until );
            if ( bounds == null )
                continue;
            final double energy = segmentStartEnergy( segment );
            final int from = bounds[ 0 ] + loopsToRegenerate( threshold - energy );
            final int to = Math.min( bounds[ 1 ], bounds[ 0 ] + loopsToRegenerate( cap - energy ) );
            add( result, from, to );
        }
        return result;
    }

    /**
     * @param until zones stop at this loop
     * @return {@code [from, to)} intervals at the cap, in order: regeneration is lost there
     */
    public List< int[] > capIntervals( final int until ) {
        final List< int[] > result = new ArrayList<>();
        for ( int segment = 0; segment <= spendLoops.size(); segment++ ) {
            final int[] bounds = segmentBounds( segment, until );
            if ( bounds != null )
                add( result, bounds[ 0 ] + loopsToRegenerate( cap - segmentStartEnergy( segment ) ), bounds[ 1 ] );
        }
        return result;
    }

    /**
     * @param segment index of the stretch between two spends (0: from the start to the first spend)
     * @return the loop of the stretch's start, or -1 when it ends before the energy reaches the threshold
     */
    int segmentStart( final int segment ) {
        return segment == 0 ? startLoop : spendLoops.get( segment - 1 ).intValue();
    }

    double segmentStartEnergy( final int segment ) {
        return segment == 0 ? startEnergy : energyAfter.get( segment - 1 ).doubleValue();
    }

    private int[] segmentBounds( final int segment, final int until ) {
        final int from = segmentStart( segment );
        final int to = Math.min( Math.min( until, endLoop ), segment == spendLoops.size() ? endLoop : spendLoops.get( segment ).intValue() );
        return from < to ? new int[] { from, to } : null;
    }

    /** Adds {@code [from, to)} when not empty, merged with a touching previous interval. */
    private static void add( final List< int[] > intervals, final int from, final int to ) {
        if ( from >= to )
            return;
        final int[] last = intervals.isEmpty() ? null : intervals.get( intervals.size() - 1 );
        if ( last != null && last[ 1 ] == from )
            last[ 1 ] = to;
        else
            intervals.add( new int[] { from, to } );
    }

    private double regenerate( final double energy, final int fromLoop, final int toLoop ) {
        return toLoop <= fromLoop ? energy : Math.min( cap, energy + perLoop * ( toLoop - fromLoop ) );
    }
}
