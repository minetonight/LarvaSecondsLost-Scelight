package io.github.minetonight.larvasecondslostextmod.supply;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * A player's supply cap as a step function in loops, rebuilt from the cap events (Epic 21, F-2): the first sample's
 * {@code foodMade}, plus an overlord's or a finished town hall's supply on its birth, minus it on its death. Not capped at 200, like
 * the tracker. A sample that disagrees resyncs the ledger from its loop on; the count of those is the check of the rebuild.
 *
 * <p>A PlayerStats sample at loop L comes before the unit events of loop L, so it is compared with {@link #capBefore(int)}.</p>
 */
public final class SupplyCapLedger {

    /** A command center's or nexus's supply when the first sample does not tell. */
    static final int TERRAN_PROTOSS_TOWN_HALL_SUPPLY = 15 * SupplyUnits.ONE;

    private final int townHallSupply;

    /** Loops where the cap changes, ascending. */
    private final int[] stepLoops;

    /** Cap from {@code stepLoops[i]} on (inclusive). */
    private final int[] stepCaps;

    private final int initialCap;

    private final int mismatches;

    private SupplyCapLedger( final int townHallSupply, final int initialCap, final int[] stepLoops, final int[] stepCaps, final int mismatches ) {
        this.townHallSupply = townHallSupply;
        this.initialCap = initialCap;
        this.stepLoops = stepLoops;
        this.stepCaps = stepCaps;
        this.mismatches = mismatches;
    }

    /**
     * @param samples the player's PlayerStats samples in loop order; the first sets the start cap and the town hall value
     * @param capChanges the player's cap events
     * @return the ledger, resynced at every sample that disagrees
     */
    public static SupplyCapLedger build( final List< SupplySample > samples, final List< CapChange > capChanges ) {
        if ( samples.isEmpty() )
            return new SupplyCapLedger( SupplyUnits.DEFAULT_TOWN_HALL_SUPPLY, 0, new int[ 0 ], new int[ 0 ], 0 );
        return build( samples, capChanges, townHallSupplyOf( samples.get( 0 ).getMade() ) );
    }

    /**
     * The Terran and Protoss ledger (epic 23, 3.6, F-15): the first sample is one command center or nexus alone (15; 13 on 5.0.16,
     * F-8); depots, pylons and supply drops give 8.
     *
     * @param samples the player's PlayerStats samples in loop order
     * @param capChanges the player's cap events, supply drops included
     * @return the ledger, resynced at every sample that disagrees
     */
    public static SupplyCapLedger buildTerranProtoss( final List< SupplySample > samples, final List< CapChange > capChanges ) {
        if ( samples.isEmpty() )
            return new SupplyCapLedger( TERRAN_PROTOSS_TOWN_HALL_SUPPLY, 0, new int[ 0 ], new int[ 0 ], 0 );
        final int initialCap = samples.get( 0 ).getMade();
        return build( samples, capChanges, initialCap > 0 && initialCap <= TERRAN_PROTOSS_TOWN_HALL_SUPPLY ? initialCap
                : TERRAN_PROTOSS_TOWN_HALL_SUPPLY );
    }

    private static SupplyCapLedger build( final List< SupplySample > samples, final List< CapChange > capChanges, final int townHallSupply ) {
        final int initialCap = samples.get( 0 ).getMade();
        final List< CapChange > changes = new ArrayList<>( capChanges );
        Collections.sort( changes, new Comparator< CapChange >() {
            @Override
            public int compare( final CapChange left, final CapChange right ) {
                return Integer.compare( left.getLoop(), right.getLoop() );
            }
        } );
        final List< int[] > steps = new ArrayList<>();
        int cap = initialCap;
        int next = 0;
        int mismatches = 0;
        for ( final SupplySample sample : samples ) {
            while ( next < changes.size() && changes.get( next ).getLoop() < sample.getLoop() ) {
                final CapChange change = changes.get( next++ );
                cap += signedSupply( change, townHallSupply );
                addStep( steps, change.getLoop(), cap );
            }
            if ( sample.isEmpty() || sample.getMade() == cap )
                continue;
            mismatches++;
            cap = sample.getMade();
            addStep( steps, sample.getLoop(), cap );
        }
        while ( next < changes.size() ) {
            final CapChange change = changes.get( next++ );
            cap += signedSupply( change, townHallSupply );
            addStep( steps, change.getLoop(), cap );
        }
        final int[] loops = new int[ steps.size() ];
        final int[] caps = new int[ steps.size() ];
        for ( int i = 0; i < loops.length; i++ ) {
            loops[ i ] = steps.get( i )[ 0 ];
            caps[ i ] = steps.get( i )[ 1 ];
        }
        return new SupplyCapLedger( townHallSupply, initialCap, loops, caps, mismatches );
    }

    /**
     * The town hall value of this replay: the first sample is one town hall and one overlord (F-2: 14 − 8 = 6; the 5.0.16 fixture
     * 12 − 8 = 4). Anything else (a custom start) falls back to 6.
     */
    static int townHallSupplyOf( final int initialCap ) {
        final int value = initialCap - SupplyUnits.OVERLORD_SUPPLY;
        return value > 0 && value <= SupplyUnits.DEFAULT_TOWN_HALL_SUPPLY ? value : SupplyUnits.DEFAULT_TOWN_HALL_SUPPLY;
    }

    /** @return the supply a change adds (negative for a death); depots, pylons and supply drops give as much as an overlord */
    public static int signedSupply( final CapChange change, final int townHallSupply ) {
        final int supply = change.getProvider() == CapChange.Provider.TOWN_HALL ? townHallSupply : SupplyUnits.OVERLORD_SUPPLY;
        return change.isGain() ? supply : -supply;
    }

    private static void addStep( final List< int[] > steps, final int loop, final int cap ) {
        if ( !steps.isEmpty() && steps.get( steps.size() - 1 )[ 0 ] == loop )
            steps.get( steps.size() - 1 )[ 1 ] = cap;
        else
            steps.add( new int[] { loop, cap } );
    }

    /** @return the supply one finished town hall gives in this replay */
    public int getTownHallSupply() {
        return townHallSupply;
    }

    /** @return the number of samples that disagreed with the rebuilt cap (F-2: almost always 0) */
    public int getMismatches() {
        return mismatches;
    }

    /** @return the cap with every change before {@code loop} (what a sample at that loop shows) */
    public int capBefore( final int loop ) {
        return capThrough( loop - 1 );
    }

    /** @return the cap with every change up to and including {@code loop} */
    public int capAfter( final int loop ) {
        return capThrough( loop );
    }

    private int capThrough( final int loop ) {
        int low = 0;
        int high = stepLoops.length - 1;
        int found = -1;
        while ( low <= high ) {
            final int middle = ( low + high ) >>> 1;
            if ( stepLoops[ middle ] <= loop ) {
                found = middle;
                low = middle + 1;
            } else
                high = middle - 1;
        }
        return found < 0 ? initialCap : stepCaps[ found ];
    }
}
