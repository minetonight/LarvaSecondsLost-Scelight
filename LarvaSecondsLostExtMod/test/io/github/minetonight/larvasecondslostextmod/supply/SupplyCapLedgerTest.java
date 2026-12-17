package io.github.minetonight.larvasecondslostextmod.supply;

import static org.junit.Assert.assertEquals;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

public class SupplyCapLedgerTest {

    private static final int S = SupplyUnits.ONE;

    private static SupplySample sample( final int loop, final double used, final double made ) {
        return new SupplySample( loop, (int) Math.round( used * S ), (int) Math.round( made * S ) );
    }

    @Test
    public void overlordBornAndHatcheryDoneRaiseTheCap() {
        final List< CapChange > changes = Arrays.asList( CapChange.gain( 400, CapChange.Provider.OVERLORD, 1 ),
                CapChange.gain( 900, CapChange.Provider.TOWN_HALL, 2 ) );
        final SupplyCapLedger ledger = SupplyCapLedger.build( Arrays.asList( sample( 0, 12, 14 ), sample( 480, 14, 22 ), sample( 960, 20, 28 ) ),
                changes );
        assertEquals( 14 * S, ledger.capBefore( 400 ) );
        assertEquals( 22 * S, ledger.capAfter( 400 ) );
        assertEquals( 28 * S, ledger.capAfter( 900 ) );
        assertEquals( 6 * S, ledger.getTownHallSupply() );
        assertEquals( 0, ledger.getMismatches() );
    }

    @Test
    public void deathsLowerTheCapOnlyForFinishedProviders() {
        final List< CapChange > changes = Arrays.asList( CapChange.gain( 100, CapChange.Provider.OVERLORD, 1 ),
                CapChange.loss( 300, CapChange.Provider.OVERLORD, 1, Integer.valueOf( 2 ), 10, 10 ),
                CapChange.loss( 500, CapChange.Provider.TOWN_HALL, 3, Integer.valueOf( 2 ), 10, 10 ) );
        final SupplyCapLedger ledger = SupplyCapLedger.build( Arrays.asList( sample( 0, 12, 14 ), sample( 640, 10, 8 ) ), changes );
        assertEquals( 22 * S, ledger.capAfter( 299 ) );
        assertEquals( 14 * S, ledger.capAfter( 300 ) );
        assertEquals( 8 * S, ledger.capAfter( 500 ) );
        assertEquals( 0, ledger.getMismatches() );
    }

    @Test
    public void aSampleComesBeforeTheEventsOfItsLoop() {
        final SupplyCapLedger ledger = SupplyCapLedger.build( Arrays.asList( sample( 0, 12, 14 ), sample( 160, 14, 14 ), sample( 320, 14, 22 ) ),
                Collections.singletonList( CapChange.gain( 160, CapChange.Provider.OVERLORD, 1 ) ) );
        assertEquals( 0, ledger.getMismatches() );
        assertEquals( 14 * S, ledger.capBefore( 160 ) );
        assertEquals( 22 * S, ledger.capAfter( 160 ) );
    }

    @Test
    public void townHallValueComesFromTheFirstSample() {
        final SupplyCapLedger ledger = SupplyCapLedger.build( Arrays.asList( sample( 0, 8, 12 ), sample( 3000, 20, 24 ) ),
                Arrays.asList( CapChange.gain( 2451, CapChange.Provider.OVERLORD, 1 ), CapChange.gain( 2986, CapChange.Provider.TOWN_HALL, 2 ) ) );
        assertEquals( 4 * S, ledger.getTownHallSupply() );
        assertEquals( 24 * S, ledger.capAfter( 2986 ) );
        assertEquals( 0, ledger.getMismatches() );
        assertEquals( 6 * S, SupplyCapLedger.townHallSupplyOf( 30 * S ) );
    }

    @Test
    public void aDisagreeingSampleResyncsTheLedger() {
        final SupplyCapLedger ledger = SupplyCapLedger.build( Arrays.asList( sample( 0, 12, 14 ), sample( 160, 12, 22 ), sample( 320, 12, 22 ) ),
                Collections.< CapChange >emptyList() );
        assertEquals( 1, ledger.getMismatches() );
        assertEquals( 14 * S, ledger.capBefore( 160 ) );
        assertEquals( 22 * S, ledger.capAfter( 160 ) );
        assertEquals( 22 * S, ledger.capAfter( 5000 ) );
    }

    @Test
    public void emptySamplesAfterLeavingAreNotMismatches() {
        final SupplyCapLedger ledger = SupplyCapLedger.build( Arrays.asList( sample( 0, 12, 14 ), sample( 160, 0, 0 ) ),
                Collections.< CapChange >emptyList() );
        assertEquals( 0, ledger.getMismatches() );
    }
}
