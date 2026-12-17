package io.github.minetonight.larvasecondslostextmod.energy;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import io.github.minetonight.larvasecondslostextmod.LarvaRace;

import java.util.Arrays;

import org.junit.Test;

/** Most energy, then the lower tag (OQ-9). */
public class CasterRuleTest {

    @Test
    public void mostEnergyWins() {
        final EnergyTownhall older = new EnergyTownhall( 9, LarvaRace.TERRAN, 0, 20_000 );
        final EnergyTownhall younger = new EnergyTownhall( 3, LarvaRace.TERRAN, 1000, 20_000 );
        assertEquals( 9, CasterRule.choose( Arrays.asList( younger, older ), 1500, 50.0d ).getTag() );
    }

    @Test
    public void equalEnergyTakesTheLowerTag() {
        final EnergyTownhall a = new EnergyTownhall( 9, LarvaRace.TERRAN, 0, 20_000 );
        final EnergyTownhall b = new EnergyTownhall( 3, LarvaRace.TERRAN, 0, 20_000 );
        assertEquals( 3, CasterRule.choose( Arrays.asList( a, b ), 6000, 50.0d ).getTag() );
    }

    @Test
    public void nobodyCanAfford() {
        final EnergyTownhall a = new EnergyTownhall( 9, LarvaRace.TERRAN, 0, 20_000 );
        a.getTimeline().addSpend( 0, 50.0d );
        final EnergyTownhall dead = new EnergyTownhall( 3, LarvaRace.TERRAN, 0, 100 );
        assertNull( CasterRule.choose( Arrays.asList( a, dead ), 200, 50.0d ) );
    }
}
