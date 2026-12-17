package io.github.minetonight.larvasecondslostextmod.energy;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import io.github.minetonight.larvasecondslostextmod.LarvaRace;

import java.util.Arrays;
import java.util.List;

import org.junit.Test;

/** MULEs from births, other casts from commands (E23-S06, F-13). */
public class TownhallCastCollectorTest {

    private static final double E = 1e-9d;

    private static final int NAN_TARGET = -1;

    private static void command( final TownhallCastCollector c, final int loop, final String name, final int raw, final Integer target,
            final int... selection ) {
        c.onCommand( loop, name, raw, raw == NAN_TARGET ? -1 : 0, target, Double.NaN, Double.NaN, selection );
    }

    @Test
    public void muleWithItsCreatorIsExactEvenWhenAnotherOrbitalHasMoreEnergy() {
        final EnergyTownhall a = new EnergyTownhall( 1, LarvaRace.TERRAN, 0, 20_000 );
        final EnergyTownhall b = new EnergyTownhall( 2, LarvaRace.TERRAN, 2000, 20_000 );
        final TownhallCastCollector c = new TownhallCastCollector();
        c.onMuleBorn( 3000, Integer.valueOf( 2 ) );
        c.resolve( Arrays.asList( a, b ), 95841 );
        assertTrue( a.getCasts().isEmpty() );
        final TownhallCast mule = b.getCasts().get( 0 );
        assertEquals( TownhallAbility.MULE, mule.getAbility() );
        assertTrue( mule.isExact() );
        assertEquals( 50.0d + 1000 * TownhallEnergyRules.PER_LOOP, mule.getEnergyBefore(), E );
    }

    @Test
    public void muleWithoutCreatorAndAScanWithTwoOrbitalsSelectedTakeTheMostEnergyThenTheLowerTag() {
        final EnergyTownhall a = new EnergyTownhall( 7, LarvaRace.TERRAN, 0, 20_000 );
        final EnergyTownhall b = new EnergyTownhall( 4, LarvaRace.TERRAN, 0, 20_000 );
        final TownhallCastCollector c = new TownhallCastCollector();
        c.onMuleBorn( 3000, null );
        command( c, 3000, "ScannerSweep", 400, null, 7, 4 );
        c.resolve( Arrays.asList( a, b ), 95841 );
        assertEquals( 1, b.getCasts().size() );
        assertEquals( TownhallAbility.MULE, b.getCasts().get( 0 ).getAbility() );
        assertTrue( !b.getCasts().get( 0 ).isExact() );
        assertEquals( TownhallAbility.SCAN, a.getCasts().get( 0 ).getAbility() );
        assertTrue( !a.getCasts().get( 0 ).isExact() );
    }

    @Test
    public void aCastIsExactWhenOnlyOneSelectedTownhallCouldAffordIt() {
        final EnergyTownhall a = new EnergyTownhall( 7, LarvaRace.TERRAN, 2950, 20_000 );
        final EnergyTownhall b = new EnergyTownhall( 4, LarvaRace.TERRAN, 2990, 20_000 );
        final TownhallCastCollector c = new TownhallCastCollector();
        // both can afford the first scan: the rule takes a (more energy), not exact
        command( c, 3000, "ScannerSweep", 400, null, 7, 4 );
        // a is near 0 now: only b can afford the second one, exact
        command( c, 3010, "ScannerSweep", 400, null, 7, 4 );
        c.resolve( Arrays.asList( a, b ), 95841 );
        assertEquals( 1, a.getCasts().size() );
        assertTrue( !a.getCasts().get( 0 ).isExact() );
        assertEquals( 1, b.getCasts().size() );
        assertTrue( b.getCasts().get( 0 ).isExact() );
    }

    @Test
    public void unaffordableCommandIsCountedAndNotCast() {
        final EnergyTownhall a = new EnergyTownhall( 1, LarvaRace.TERRAN, 0, 20_000 );
        final TownhallCastCollector c = new TownhallCastCollector();
        c.onMuleBorn( 10, Integer.valueOf( 1 ) );
        command( c, 500, "SupplyDrop", 401, Integer.valueOf( 55 ), 1 );
        final TownhallCastCollector.Counts counts = c.resolve( Arrays.asList( a ), 95841 );
        assertEquals( 1, counts.getUnaffordable() );
        assertEquals( 1, a.getCasts().size() );
        assertEquals( 0, a.getTimeline().getConflictCount() );
    }

    @Test
    public void nexusSpellsAreDecodedByRawIdPerBuild() {
        final EnergyTownhall nexus = new EnergyTownhall( 1, LarvaRace.PROTOSS, 0, 40_000 );
        final TownhallCastCollector c = new TownhallCastCollector();
        // 5.0.14+: chrono 723 (Scelight names it NexusMassRecall), recall 724, energy recharge 732.
        command( c, 12, "NexusMassRecall", 723, Integer.valueOf( 99 ), 1 );
        command( c, 5000, "", 724, null, 1 );
        command( c, 10_000, "", 732, Integer.valueOf( 98 ), 1 );
        command( c, 15_000, "RallyNexus", NexusAbilityIds.RALLY, Integer.valueOf( 97 ), 1 );
        command( c, 16_000, "", 999, Integer.valueOf( 96 ), 1 );
        final TownhallCastCollector.Counts counts = c.resolve( Arrays.asList( nexus ), 95841 );
        final List< TownhallCast > casts = nexus.getCasts();
        assertEquals( 3, casts.size() );
        assertEquals( TownhallAbility.CHRONO_BOOST, casts.get( 0 ).getAbility() );
        assertEquals( Integer.valueOf( 99 ), casts.get( 0 ).getTargetTag() );
        assertEquals( TownhallAbility.STRATEGIC_RECALL, casts.get( 1 ).getAbility() );
        assertEquals( TownhallAbility.ENERGY_RECHARGE, casts.get( 2 ).getAbility() );
        assertEquals( 1, counts.getUnknownSpells() );
    }

    @Test
    public void abilityIdsShiftBetweenBuilds() {
        assertEquals( TownhallAbility.CHRONO_BOOST, NexusAbilityIds.of( 60321, 706, 0 ) );
        assertEquals( TownhallAbility.CHRONO_BOOST, NexusAbilityIds.of( 71523, 714, 0 ) );
        assertEquals( TownhallAbility.CHRONO_BOOST, NexusAbilityIds.of( 76811, 716, 0 ) );
        assertEquals( TownhallAbility.STRATEGIC_RECALL, NexusAbilityIds.of( 76811, 717, 0 ) );
        assertEquals( TownhallAbility.CHRONO_BOOST, NexusAbilityIds.of( 77379, 717, 0 ) );
        assertEquals( TownhallAbility.CHRONO_BOOST, NexusAbilityIds.of( 80188, 718, 0 ) );
        assertEquals( TownhallAbility.BATTERY_OVERCHARGE, NexusAbilityIds.of( 80188, 695, 0 ) );
        assertEquals( TownhallAbility.CHRONO_BOOST, NexusAbilityIds.of( 92440, 722, 0 ) );
        assertEquals( TownhallAbility.BATTERY_OVERCHARGE, NexusAbilityIds.of( 84643, 698, 0 ) );
        assertEquals( TownhallAbility.CHRONO_BOOST, NexusAbilityIds.of( 93272, 723, 0 ) );
        assertNull( NexusAbilityIds.of( 93272, 723, 1 ) );
        assertNull( NexusAbilityIds.of( 59000, 706, 0 ) );
    }

    /** 5.0.16 moved every nexus id up by one: before the fix its chrono boosts (724) read as recalls (bug report 2026-12-17, 5.0.17). */
    @Test
    public void patch5016MovedTheIdsUpByOne() {
        assertEquals( TownhallAbility.STRATEGIC_RECALL, NexusAbilityIds.of( 96883, 724, 0 ) );
        assertEquals( TownhallAbility.CHRONO_BOOST, NexusAbilityIds.of( 97364, 724, 0 ) );
        assertEquals( TownhallAbility.CHRONO_BOOST, NexusAbilityIds.of( 98310, 724, 0 ) );
        assertEquals( TownhallAbility.STRATEGIC_RECALL, NexusAbilityIds.of( 98310, 725, 0 ) );
        assertEquals( TownhallAbility.ENERGY_RECHARGE, NexusAbilityIds.of( 98310, 733, 0 ) );
        assertNull( NexusAbilityIds.of( 98310, 723, 0 ) );
        assertNull( NexusAbilityIds.of( 98310, 732, 0 ) );
    }

    @Test
    public void commandsWithoutASelectedTownhallAreIgnored() {
        final EnergyTownhall a = new EnergyTownhall( 1, LarvaRace.TERRAN, 0, 20_000 );
        final TownhallCastCollector c = new TownhallCastCollector();
        command( c, 500, "ScannerSweep", 400, null, 42 );
        final TownhallCastCollector.Counts counts = c.resolve( Arrays.asList( a ), 95841 );
        assertTrue( a.getCasts().isEmpty() );
        assertEquals( 0, counts.getUnaffordable() );
    }
}
