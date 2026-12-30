package io.github.minetonight.larvasecondslostextmod.zergproduction;

import io.github.minetonight.larvasecondslostextmod.LarvaGameClock;
import io.github.minetonight.larvasecondslostextmod.resources.ResourceSample;
import io.github.minetonight.larvasecondslostextmod.rhythm.PlayerLarvaLives;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Zerg production capacity of one player (Epic 30, S04): for any window, whether the larva the player's hatcheries gave, spent on the
 * player's own unit mix, could spend the income left for larva. See {@link ZergCapacityWindow}.
 *
 * <p>Money for larva follows from the replay's exact numbers: income − spending without larva = spending on eggs and morphs + the bank's
 * change. So no building, queen or upgrade cost is needed (the game books a drone's building at its cost; some, as the lurker den, it does
 * not book at all).</p>
 */
public final class ZergProductionCapacity {

    /** The cost per larva without any egg of a known unit: a drone's. */
    public static final double DRONE_COST = 50.0d;

    private final ZergLarvaBirths births;

    private final PlayerLarvaLives lives;

    private final List< ZergCharge > charges;

    private final List< ResourceSample > samples;

    /**
     * @param births the larva born
     * @param lives the larva lives (for the larva on hand), or null
     * @param charges the eggs and morphs, sorted by loop
     * @param samples the {@code PlayerStats} samples (bank and collection rates), sorted by loop
     */
    public ZergProductionCapacity( final ZergLarvaBirths births, final PlayerLarvaLives lives, final List< ZergCharge > charges,
            final List< ResourceSample > samples ) {
        this.births = births;
        this.lives = lives;
        this.charges = Collections.unmodifiableList( new ArrayList<>( charges ) );
        this.samples = Collections.unmodifiableList( new ArrayList<>( samples ) );
    }

    /** @return the {@code PlayerStats} samples, sorted by loop */
    public List< ResourceSample > getSamples() {
        return samples;
    }

    /**
     * @return the cost per larva of the eggs started in {@code [from, to)}: what eggs with a known unit and the morphs cost, over those
     *         eggs; null without such eggs
     */
    public Double costPerLarvaIn( final int from, final int to ) {
        double spent = 0.0d;
        int known = 0;
        for ( final ZergCharge charge : chargesIn( from, to ) )
            if ( charge.getCost() != null ) {
                spent += charge.getCost().intValue();
                if ( charge.isEgg() )
                    known++;
            }
        return known == 0 ? null : Double.valueOf( spent / known );
    }

    /**
     * @param from first loop of the window
     * @param to loop after the window
     * @param fallbackCostPerLarva the cost per larva when the window has no egg of a known unit (the phase's, the game's or
     *            {@link #DRONE_COST})
     * @return the window's capacity
     */
    public ZergCapacityWindow window( final int from, final int to, final double fallbackCostPerLarva ) {
        final Double own = costPerLarvaIn( from, to );
        final double costPerLarva = own == null ? fallbackCostPerLarva : own.doubleValue();
        double spent = 0.0d;
        int eggs = 0;
        final Map< String, Integer > counts = new LinkedHashMap<>();
        for ( final ZergCharge charge : chargesIn( from, to ) ) {
            if ( charge.isEgg() )
                eggs++;
            spent += charge.getCost() != null ? charge.getCost().intValue() : charge.isEgg() ? costPerLarva : 0.0d;
            if ( charge.getUnitType() != null ) {
                final Integer old = counts.get( charge.getUnitType() );
                counts.put( charge.getUnitType(), Integer.valueOf( old == null ? 1 : old.intValue() + 1 ) );
            }
        }
        return new ZergCapacityWindow( from, to, births.naturalIn( from, to ), births.injectedIn( from, to ),
                lives == null || to <= from ? 0 : lives.larvaCountAt( to - 1 ), eggs, costPerLarva, own != null, mostFirst( counts ), spent,
                bankAt( to ) - bankAt( from ), incomeIn( from, to ) );
    }

    private List< ZergCharge > chargesIn( final int from, final int to ) {
        final List< ZergCharge > inside = new ArrayList<>();
        for ( final ZergCharge charge : charges )
            if ( charge.getLoop() >= from && charge.getLoop() < to )
                inside.add( charge );
        return inside;
    }

    private static Map< String, Integer > mostFirst( final Map< String, Integer > counts ) {
        final List< Map.Entry< String, Integer > > entries = new ArrayList<>( counts.entrySet() );
        Collections.sort( entries, new Comparator< Map.Entry< String, Integer > >() {
            @Override
            public int compare( final Map.Entry< String, Integer > left, final Map.Entry< String, Integer > right ) {
                return right.getValue().compareTo( left.getValue() );
            }
        } );
        final Map< String, Integer > sorted = new LinkedHashMap<>();
        for ( final Map.Entry< String, Integer > entry : entries )
            sorted.put( entry.getKey(), entry.getValue() );
        return sorted;
    }

    /** @return minerals plus gas in the bank at {@code loop}: linear between samples, the first or last sample outside them */
    double bankAt( final int loop ) {
        if ( samples.isEmpty() )
            return 0.0d;
        ResourceSample before = samples.get( 0 );
        if ( loop <= before.getLoop() )
            return bank( before );
        for ( final ResourceSample sample : samples ) {
            if ( sample.getLoop() >= loop )
                return sample.getLoop() == before.getLoop() ? bank( sample )
                        : bank( before ) + ( bank( sample ) - bank( before ) ) * ( loop - before.getLoop() ) / (double) ( sample.getLoop() - before.getLoop() );
            before = sample;
        }
        return bank( before );
    }

    private static double bank( final ResourceSample sample ) {
        return sample.getMinerals() + sample.getGas();
    }

    /** @return minerals plus gas collected in {@code [from, to)}: the collection rates (per game minute), linear between samples */
    Double incomeIn( final int from, final int to ) {
        if ( samples.size() < 2 || to <= from )
            return null;
        double income = 0.0d;
        for ( int i = 1; i < samples.size(); i++ ) {
            final ResourceSample a = samples.get( i - 1 );
            final ResourceSample b = samples.get( i );
            final int start = Math.max( from, a.getLoop() );
            final int end = Math.min( to, b.getLoop() );
            if ( end <= start || b.getLoop() <= a.getLoop() )
                continue;
            final double rateAtStart = rateBetween( a, b, start );
            final double rateAtEnd = rateBetween( a, b, end );
            income += ( rateAtStart + rateAtEnd ) / 2.0d * LarvaGameClock.loopsToMinutes( end - start );
        }
        return Double.valueOf( income );
    }

    private static double rateBetween( final ResourceSample a, final ResourceSample b, final int loop ) {
        final double rateA = a.getMineralsRate() + a.getGasRate();
        final double rateB = b.getMineralsRate() + b.getGasRate();
        return rateA + ( rateB - rateA ) * ( loop - a.getLoop() ) / (double) ( b.getLoop() - a.getLoop() );
    }
}
