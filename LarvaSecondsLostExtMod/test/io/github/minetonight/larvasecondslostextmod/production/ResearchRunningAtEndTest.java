package io.github.minetonight.larvasecondslostextmod.production;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Properties;

import org.junit.Test;

/**
 * 2026-12-17: a research still running when the game ends, cancelled or lost with its building has no {@code Upgrade} event; it comes from its command (maintainer's replay: +2
 * ground weapons ordered at 8:38 on a chrono-boosted forge, the game over at 10:17, and the forge rail showed the chrono stripes only).
 */
public class ResearchRunningAtEndTest {

    private static final int BUILD = 95841;

    private static final int END = 13_829;

    private static final int FORGE = 7;

    private static final String PLUS_2 = "ProtossGroundWeaponsLevel2";

    private static final String PLUS_1 = "ProtossGroundWeaponsLevel1";

    private static TrainTimeTable table() {
        final Properties p = new Properties();
        p.setProperty( "builds.first", "60321" );
        p.setProperty( "builds.lastMeasured", "97425" );
        p.setProperty( "chrono.loops", "448" );
        p.setProperty( "chrono.factor", "1.5" );
        p.setProperty( "research." + PLUS_1, "60321:2720" );
        p.setProperty( "researchAt." + PLUS_1, "Forge" );
        p.setProperty( "research." + PLUS_2, "60321:3240" );
        p.setProperty( "researchAt." + PLUS_2, "Forge" );
        return TrainTimeTable.parse( p );
    }

    private static List< ResearchStructure > forge( final int end ) {
        return Collections.singletonList( new ResearchStructure( FORGE, "Forge", 5000, end ) );
    }

    private static ResearchCommandCollector.Order research( final int loop, final String upgrade ) {
        return new ResearchCommandCollector.Order( loop, upgrade, new int[] { 99, FORGE } );
    }

    private static ResearchCommandCollector.Order cancel( final int loop ) {
        return new ResearchCommandCollector.Order( loop, null, new int[] { FORGE } );
    }

    private static List< ResearchInterval > build( final List< ResearchStructure > structures, final List< ResearchEventCollector.Upgrade > upgrades,
            final ResearchCommandCollector.Order... orders ) {
        final ChronoWindows chrono = ChronoWindows.of( Arrays.asList( new int[] { 11_609, FORGE }, new int[] { 12_167, FORGE } ), 448, 1.5 );
        return ResearchIntervals.build( structures, upgrades, Arrays.asList( orders ), END, table(), BUILD, chrono ).getIntervals();
    }

    private static List< ResearchEventCollector.Upgrade > none() {
        return Collections.emptyList();
    }

    @Test
    public void aResearchRunningAtTheEndShowsFromItsCommandToTheEnd() {
        final List< ResearchInterval > intervals = build( forge( END ), none(), research( 11_616, PLUS_2 ) );
        assertEquals( 1, intervals.size() );
        final ResearchInterval plus2 = intervals.get( 0 );
        assertEquals( PLUS_2, plus2.getUpgrade() );
        assertEquals( FORGE, plus2.getStructureTag() );
        assertEquals( 11_616, plus2.getStart() );
        assertEquals( END, plus2.getEnd() );
        assertTrue( plus2.isRunning() );
        assertEquals( false, plus2.isConflict() );
    }

    @Test
    public void aCompletedResearchComesFromItsUpgradeEventOnly() {
        final List< ResearchInterval > intervals = build( forge( END ), Arrays.asList( new ResearchEventCollector.Upgrade( 13_500, PLUS_2 ) ),
                research( 10_000, PLUS_2 ) );
        assertEquals( 1, intervals.size() );
        assertEquals( false, intervals.get( 0 ).isRunning() );
        assertEquals( 13_500, intervals.get( 0 ).getEnd() );
    }

    @Test
    public void aResearchThatFinishesAfterThePlayerLeftRunsToTheLeave() {
        // 2026-12-19: a team game goes on after the player left; the Upgrade event after the player's end hid the research
        final List< ResearchInterval > intervals = build( forge( END ), Arrays.asList( new ResearchEventCollector.Upgrade( END + 500, PLUS_2 ) ),
                research( 12_000, PLUS_2 ) );
        assertEquals( 1, intervals.size() );
        assertEquals( 12_000, intervals.get( 0 ).getStart() );
        assertEquals( END, intervals.get( 0 ).getEnd() );
        assertTrue( intervals.get( 0 ).isRunning() );
    }

    @Test
    public void aCancelledResearchShowsFromItsCommandToItsCancel() {
        final List< ResearchInterval > intervals = build( forge( END ), none(), research( 11_616, PLUS_2 ), cancel( 11_700 ) );
        assertEquals( 1, intervals.size() );
        assertEquals( "ProtossGroundWeaponsLevel2@7[11616,11700) cancelled", intervals.get( 0 ).toString() );
        assertTrue( intervals.get( 0 ).isGivenUp() );
    }

    @Test
    public void aResearchCancelledThenOrderedAgainShowsBoth() {
        final List< ResearchEventCollector.Upgrade > upgrades = Arrays.asList( new ResearchEventCollector.Upgrade( 13_000, PLUS_2 ) );
        final List< ResearchInterval > intervals = build( forge( END ), upgrades, research( 8000, PLUS_2 ), cancel( 8500 ), research( 9700, PLUS_2 ) );
        assertEquals( 2, intervals.size() );
        assertEquals( ResearchInterval.Ending.COMPLETED, intervals.get( 0 ).getEnding() );
        assertEquals( "ProtossGroundWeaponsLevel2@7[8000,8500) cancelled", intervals.get( 1 ).toString() );
    }

    @Test
    public void aCancelTakesBackTheLastQueuedResearch() {
        final List< ResearchEventCollector.Upgrade > upgrades = Arrays.asList( new ResearchEventCollector.Upgrade( 11_200, PLUS_1 ) );
        // +2 queued behind +1 and cancelled before it started: the forge was never busy with it
        assertEquals( 1, build( forge( END ), upgrades, research( 8480, PLUS_1 ), research( 8500, PLUS_2 ), cancel( 9000 ) ).size() );
    }

    @Test
    public void aResearchThatHadTimeToFinishButDidNotFailedAndDoesNotShow() {
        // ordered at 5:21, 3240 loops: it would have finished long before the end, so the command failed (not enough resources)
        assertTrue( build( forge( END ), none(), research( 7200, PLUS_2 ) ).isEmpty() );
    }

    @Test
    public void aResearchOnAStructureThatDiedShowsToItsDeath() {
        final List< ResearchInterval > intervals = build( forge( 12_500 ), none(), research( 11_616, PLUS_2 ) );
        assertEquals( 1, intervals.size() );
        assertEquals( "ProtossGroundWeaponsLevel2@7[11616,12500) destroyed", intervals.get( 0 ).toString() );
    }

    @Test
    public void aResearchThatWouldHaveFinishedBeforeItsStructureDiedNeverStarted() {
        assertTrue( build( forge( 12_500 ), none(), research( 7200, PLUS_2 ) ).isEmpty() );
    }

    @Test
    public void aQueuedResearchStartsWhenTheOneBeforeItFinishes() {
        final List< ResearchEventCollector.Upgrade > upgrades = Arrays.asList( new ResearchEventCollector.Upgrade( 11_200, PLUS_1 ) );
        final List< ResearchInterval > intervals = build( forge( END ), upgrades, research( 8480, PLUS_1 ), research( 8500, PLUS_2 ) );
        assertEquals( 2, intervals.size() );
        assertEquals( false, intervals.get( 0 ).isRunning() );
        assertTrue( intervals.get( 1 ).isRunning() );
        assertEquals( 11_200, intervals.get( 1 ).getStart() );
    }

    @Test
    public void aRepeatedCommandCountsOnce() {
        final List< ResearchInterval > intervals = build( forge( END ), none(), research( 11_616, PLUS_2 ), research( 11_630, PLUS_2 ) );
        assertEquals( 1, intervals.size() );
        assertEquals( 11_616, intervals.get( 0 ).getStart() );
    }

    @Test
    public void theCollectorKeepsResearchCommandsAndQueueCancelsOnly() {
        final ResearchCommandCollector collector = new ResearchCommandCollector( table() );
        collector.onCommand( 0, 100, "Forge", PLUS_2, new int[] { FORGE } );
        collector.onCommand( 0, 110, "que5", null, new int[] { FORGE } );
        collector.onCommand( 0, 120, "move", "Move", new int[] { 3 } );
        collector.onCommand( 1, 130, "Forge", PLUS_1, new int[] { FORGE } );
        final List< ResearchCommandCollector.Order > orders = new ArrayList<>( collector.ordersOf( 0 ) );
        assertEquals( 2, orders.size() );
        assertEquals( PLUS_2, orders.get( 0 ).getUpgrade() );
        assertTrue( orders.get( 1 ).isCancel() );
        assertEquals( 1, collector.ordersOf( 1 ).size() );
        assertTrue( collector.ordersOf( 2 ).isEmpty() );
    }
}
