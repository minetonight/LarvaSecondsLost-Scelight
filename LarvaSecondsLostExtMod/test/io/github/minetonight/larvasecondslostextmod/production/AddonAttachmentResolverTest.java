package io.github.minetonight.larvasecondslostextmod.production;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import io.github.minetonight.larvasecondslostextmod.production.AddonAttachment.EndReason;
import io.github.minetonight.larvasecondslostextmod.production.AddonAttachment.Pairing;
import io.github.minetonight.larvasecondslostextmod.production.ProductionStructureType.AddonKind;

import java.util.List;

import org.junit.Test;

/** Add-on pairing (E23-S05, epic 3.3 and F-12). */
public class AddonAttachmentResolverTest {

    private static final int P = 1;

    private static final int END = 20_000;

    /** A finished barracks at (x, y). */
    private static void barracks( final StructureEventCollector c, final int tag, final int x, final int y ) {
        c.onUnitStart( 100, tag, P, "Barracks", x, y, false );
        c.onUnitDone( 1100, tag );
    }

    @Test
    public void addonBuiltAndFinished() {
        final StructureEventCollector c = new StructureEventCollector();
        barracks( c, 1, 50, 60 );
        barracks( c, 2, 50, 70 );
        c.onUnitStart( 2000, 100, P, "BarracksReactor", 53, 70, false );
        c.onUnitDone( 2806, 100 );
        final PlayerStructures s = c.structuresOf( P, END );
        final AddonAttachment reactor = only( s.getAttachments() );
        assertEquals( 2, reactor.getBuildingTag() );
        assertEquals( Pairing.BUILT, reactor.getPairing() );
        assertEquals( AddonKind.REACTOR, reactor.getKind() );
        assertEquals( 2000, reactor.getStart() );
        assertEquals( 2806, reactor.getReadyLoop() );
        assertEquals( END, reactor.getEnd() );
        assertEquals( EndReason.END, reactor.getEndReason() );
        assertEquals( "[BUILDING_ADDON[2000,2806)]", s.getLife( 2 ).getSpans().toString() );
        assertTrue( s.getLife( 1 ).getSpans().isEmpty() );
    }

    @Test
    public void cancelledAddonEndsTheBusySpanAndNeverGetsReady() {
        final StructureEventCollector c = new StructureEventCollector();
        barracks( c, 1, 50, 60 );
        c.onUnitStart( 2000, 100, P, "BarracksTechLab", 53, 60, false );
        c.onUnitDied( 2100, 100 );
        final PlayerStructures s = c.structuresOf( P, END );
        final AddonAttachment lab = only( s.getAttachments() );
        assertEquals( 2100, lab.getReadyLoop() );
        assertEquals( EndReason.ADDON_DIED, lab.getEndReason() );
        assertEquals( "[BUILDING_ADDON[2000,2100)]", s.getLife( 1 ).getSpans().toString() );
    }

    @Test
    public void liftEndsTheAttachmentAndLandingOnTheAddonStartsANewOne() {
        final StructureEventCollector c = new StructureEventCollector();
        barracks( c, 1, 50, 60 );
        c.onUnitStart( 2000, 100, P, "BarracksReactor", 53, 60, false );
        c.onUnitDone( 2806, 100 );
        c.onTypeChange( 4000, 1, "BarracksFlying" );
        c.onTypeChange( 4001, 100, "Reactor" );
        c.onTypeChange( 4500, 1, "Barracks" );
        c.onTypeChange( 4501, 100, "BarracksReactor" );
        final List< AddonAttachment > attachments = c.structuresOf( P, END ).getAttachments();
        assertEquals( 2, attachments.size() );
        assertEquals( 4000, attachments.get( 0 ).getEnd() );
        assertEquals( EndReason.BUILDING_LIFTED, attachments.get( 0 ).getEndReason() );
        assertEquals( Pairing.TYPE_CHANGE, attachments.get( 1 ).getPairing() );
        assertEquals( 4500, attachments.get( 1 ).getStart() );
        assertEquals( 4500, attachments.get( 1 ).getReadyLoop() );
    }

    @Test
    public void addonMovedToAnotherBuildingInOneLoop() {
        final StructureEventCollector c = new StructureEventCollector();
        barracks( c, 1, 50, 60 );
        barracks( c, 2, 80, 60 );
        c.onUnitStart( 2000, 100, P, "BarracksReactor", 53, 60, false );
        c.onUnitDone( 2806, 100 );
        c.onTypeChange( 3000, 2, "BarracksFlying" );
        c.onTypeChange( 4000, 1, "BarracksFlying" );
        c.onTypeChange( 4000, 2, "Barracks" );
        c.onTypeChange( 4001, 100, "Reactor" );
        c.onTypeChange( 4001, 100, "BarracksReactor" );
        final PlayerStructures s = c.structuresOf( P, END );
        final List< AddonAttachment > attachments = s.getAttachments();
        assertEquals( 2, attachments.size() );
        assertEquals( 1, attachments.get( 0 ).getBuildingTag() );
        assertEquals( 4000, attachments.get( 0 ).getEnd() );
        assertEquals( 2, attachments.get( 1 ).getBuildingTag() );
        assertEquals( Pairing.TYPE_CHANGE, attachments.get( 1 ).getPairing() );
        assertEquals( 4000, attachments.get( 1 ).getStart() );
        assertEquals( END, attachments.get( 1 ).getEnd() );
    }

    @Test
    public void twoLiftsAndTwoLandingsInOneLoopArePairedByTheLandingPoints() {
        final StructureEventCollector c = new StructureEventCollector();
        barracks( c, 1, 50, 60 );
        barracks( c, 2, 50, 70 );
        c.onUnitStart( 2000, 100, P, "BarracksReactor", 53, 60, false );
        c.onUnitDone( 2806, 100 );
        c.onUnitStart( 2000, 200, P, "BarracksTechLab", 53, 70, false );
        c.onUnitDone( 2403, 200 );
        c.onTypeChange( 4000, 1, "BarracksFlying" );
        c.onTypeChange( 4000, 2, "BarracksFlying" );
        c.onTypeChange( 4001, 100, "Reactor" );
        c.onTypeChange( 4001, 200, "TechLab" );
        // They swap places: barracks 1 lands next to the tech lab, barracks 2 next to the reactor.
        c.onLandCommand( 4100, new int[] { 1 }, 50.5, 70.5 );
        c.onLandCommand( 4100, new int[] { 2 }, 50.5, 60.5 );
        c.onTypeChange( 4600, 1, "Barracks" );
        c.onTypeChange( 4600, 2, "Barracks" );
        c.onTypeChange( 4601, 100, "BarracksReactor" );
        c.onTypeChange( 4601, 200, "BarracksTechLab" );
        final PlayerStructures s = c.structuresOf( P, END );
        final List< AddonAttachment > ofOne = s.getAttachmentsOf( 1 );
        final List< AddonAttachment > ofTwo = s.getAttachmentsOf( 2 );
        assertEquals( 2, ofOne.size() );
        assertEquals( 100, ofOne.get( 0 ).getAddonTag() );
        assertEquals( EndReason.BUILDING_LIFTED, ofOne.get( 0 ).getEndReason() );
        assertEquals( 200, ofOne.get( 1 ).getAddonTag() );
        assertEquals( Pairing.POSITION, ofOne.get( 1 ).getPairing() );
        assertEquals( 4600, ofOne.get( 1 ).getStart() );
        assertEquals( 100, ofTwo.get( 1 ).getAddonTag() );
        assertEquals( Pairing.POSITION, ofTwo.get( 1 ).getPairing() );
    }

    @Test
    public void reactorKilledUnderALivingBarracks() {
        final StructureEventCollector c = new StructureEventCollector();
        barracks( c, 1, 50, 60 );
        c.onUnitStart( 2000, 100, P, "BarracksReactor", 53, 60, false );
        c.onUnitDone( 2806, 100 );
        c.onUnitDied( 6000, 100 );
        final PlayerStructures s = c.structuresOf( P, END );
        final AddonAttachment reactor = only( s.getAttachments() );
        assertEquals( 6000, reactor.getEnd() );
        assertEquals( EndReason.ADDON_DIED, reactor.getEndReason() );
        assertEquals( END, s.getLife( 1 ).getEnd() );
    }

    @Test
    public void barracksKilledWithItsTechLab() {
        final StructureEventCollector c = new StructureEventCollector();
        barracks( c, 1, 50, 60 );
        c.onUnitStart( 2000, 100, P, "BarracksTechLab", 53, 60, false );
        c.onUnitDone( 2403, 100 );
        c.onUnitDied( 7000, 1 );
        c.onUnitDied( 7000, 100 );
        final PlayerStructures s = c.structuresOf( P, END );
        final AddonAttachment lab = only( s.getAttachments() );
        assertEquals( 7000, lab.getEnd() );
        assertEquals( EndReason.BUILDING_DIED, lab.getEndReason() );
        assertEquals( StructureLife.EndReason.DIED, s.getLife( 1 ).getEndReason() );
    }

    @Test
    public void attachWithoutALandingTakesTheNearestFreeBuilding() {
        final StructureEventCollector c = new StructureEventCollector();
        barracks( c, 1, 50, 60 );
        barracks( c, 2, 20, 20 );
        c.onUnitStart( 2000, 100, P, "Reactor", 53, 60, false );
        c.onUnitDone( 2806, 100 );
        c.onTypeChange( 3000, 100, "BarracksReactor" );
        final AddonAttachment reactor = only( c.structuresOf( P, END ).getAttachments() );
        assertEquals( 1, reactor.getBuildingTag() );
        assertEquals( Pairing.POSITION_ONLY, reactor.getPairing() );
    }

    @Test
    public void landAndBuildPairsWithTheBuildingThatJustLanded() {
        // Barracks 1 lifts and lands without a land command (a build-reactor order from the air); barracks 2 stands free elsewhere.
        final StructureEventCollector c = new StructureEventCollector();
        barracks( c, 1, 50, 60 );
        barracks( c, 2, 20, 20 );
        c.onTypeChange( 3000, 1, "BarracksFlying" );
        c.onTypeChange( 3300, 1, "Barracks" );
        c.onUnitStart( 3300, 100, P, "BarracksReactor", 83, 90, false );
        c.onUnitDone( 4100, 100 );
        final PlayerStructures s = c.structuresOf( P, END );
        final AddonAttachment reactor = only( s.getAttachments() );
        assertEquals( 1, reactor.getBuildingTag() );
        assertEquals( Pairing.BUILT, reactor.getPairing() );
        assertEquals( 80, s.getLife( 1 ).positionAt( 5000 )[ 0 ] );
        assertEquals( 90, s.getLife( 1 ).positionAt( 5000 )[ 1 ] );
    }

    @Test
    public void anExactPositionStillBeatsABuildingThatJustLanded() {
        final StructureEventCollector c = new StructureEventCollector();
        barracks( c, 1, 50, 60 );
        barracks( c, 2, 20, 20 );
        c.onTypeChange( 3000, 1, "BarracksFlying" );
        c.onTypeChange( 3300, 1, "Barracks" );
        c.onUnitStart( 3300, 100, P, "BarracksReactor", 23, 20, false );
        final PlayerStructures s = c.structuresOf( P, END );
        assertEquals( 2, only( s.getAttachments() ).getBuildingTag() );
    }

    @Test
    public void addonWithoutAnyBuildingIsCounted() {
        final StructureEventCollector c = new StructureEventCollector();
        c.onUnitStart( 2000, 100, P, "FactoryReactor", 53, 60, false );
        final PlayerStructures s = c.structuresOf( P, END );
        assertTrue( s.getAttachments().isEmpty() );
        assertEquals( 1, s.getUnpairedAddonCount() );
    }

    private static AddonAttachment only( final List< AddonAttachment > attachments ) {
        assertEquals( attachments.toString(), 1, attachments.size() );
        return attachments.get( 0 );
    }
}
