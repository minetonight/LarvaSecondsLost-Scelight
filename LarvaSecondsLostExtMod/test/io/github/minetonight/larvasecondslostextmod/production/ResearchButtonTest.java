package io.github.minetonight.larvasecondslostextmod.production;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Properties;

import org.junit.Test;

/**
 * 2026-12-19: a research whose button Scelight's balance data does not know (Frenzy on 5.0.14 and later) comes as a command without a name,
 * only its button index; it shows running, cancelled and destroyed like any other research (maintainer: every upgrade of every building
 * shows).
 */
public class ResearchButtonTest {

    private static final int BUILD = 95841;

    private static final int DEN = 7;

    private static final int HYDRA = 99;

    private static final String FRENZY = "Frenzy";

    private static TrainTimeTable table() {
        final Properties p = new Properties();
        p.setProperty( "builds.first", "60321" );
        p.setProperty( "builds.lastMeasured", "97425" );
        p.setProperty( "chrono.loops", "448" );
        p.setProperty( "chrono.factor", "1.5" );
        p.setProperty( "research." + FRENZY, "93272:1440" );
        p.setProperty( "researchAt." + FRENZY, "HydraliskDen" );
        p.setProperty( "researchButton.HydraliskDen.2", "93272:" + FRENZY );
        p.setProperty( "research.DiggingClaws", "60321:1280" );
        p.setProperty( "researchAt.DiggingClaws", "LurkerDenMP" );
        p.setProperty( "research.DarkTemplarBlinkUpgrade", "60321:2240" );
        p.setProperty( "researchAt.DarkTemplarBlinkUpgrade", "DarkShrine" );
        p.setProperty( "researchButton.DarkShrine.0", "93272:DarkTemplarBlinkUpgrade" );
        return TrainTimeTable.parse( p );
    }

    private static List< ResearchStructure > den( final int end ) {
        return Collections.singletonList( new ResearchStructure( DEN, "HydraliskDen", 500, end ) );
    }

    /** @return the orders the collector keeps of these commands (no name, button index), in order */
    private static List< ResearchCommandCollector.Order > orders( final int[]... commands ) {
        final ResearchCommandCollector collector = new ResearchCommandCollector( table() );
        for ( final int[] command : commands )
            if ( command[ 1 ] < 0 )
                collector.onCommand( 1, command[ 0 ], "que5Passive", null, -1, new int[] { DEN } );
            else
                collector.onCommand( 1, command[ 0 ], null, null, command[ 1 ], Arrays.copyOfRange( command, 2, command.length ) );
        return collector.ordersOf( 1 );
    }

    private static List< ResearchInterval > build( final List< ResearchStructure > structures, final int end,
            final List< ResearchEventCollector.Upgrade > upgrades, final List< ResearchCommandCollector.Order > orders ) {
        return ResearchIntervals.build( structures, upgrades, orders, end, table(), BUILD, ChronoWindows.none() ).getIntervals();
    }

    private static List< ResearchEventCollector.Upgrade > none() {
        return Collections.emptyList();
    }

    @Test
    public void onlyAButtonThatStartsAResearchSomewhereIsKept() {
        final List< ResearchCommandCollector.Order > kept = orders( new int[] { 1000, 2, DEN }, new int[] { 1100, 7, DEN } );
        assertEquals( 1, kept.size() );
        assertTrue( kept.get( 0 ).isButton() );
        assertEquals( false, kept.get( 0 ).isCancel() );
    }

    @Test
    public void aButtonResearchRunningAtTheEndShows() {
        final List< ResearchInterval > intervals = build( den( 2000 ), 2000, none(), orders( new int[] { 1000, 2, DEN } ) );
        assertEquals( 1, intervals.size() );
        assertEquals( FRENZY, intervals.get( 0 ).getUpgrade() );
        assertEquals( 1000, intervals.get( 0 ).getStart() );
        assertEquals( 2000, intervals.get( 0 ).getEnd() );
        assertEquals( ResearchInterval.Ending.RUNNING, intervals.get( 0 ).getEnding() );
    }

    @Test
    public void aCancelledButtonResearchShowsUntilItsCancel() {
        final List< ResearchInterval > intervals = build( den( 5000 ), 5000, none(), orders( new int[] { 1000, 2, DEN }, new int[] { 1500, -1 } ) );
        assertEquals( 1, intervals.size() );
        assertEquals( FRENZY, intervals.get( 0 ).getUpgrade() );
        assertEquals( 1500, intervals.get( 0 ).getEnd() );
        assertEquals( ResearchInterval.Ending.CANCELLED, intervals.get( 0 ).getEnding() );
    }

    @Test
    public void aButtonResearchLostWithItsDenShowsUntilTheDenDies() {
        final List< ResearchInterval > intervals = build( den( 1800 ), 5000, none(), orders( new int[] { 1000, 2, DEN } ) );
        assertEquals( 1, intervals.size() );
        assertEquals( 1800, intervals.get( 0 ).getEnd() );
        assertEquals( ResearchInterval.Ending.DESTROYED, intervals.get( 0 ).getEnding() );
    }

    @Test
    public void aFinishedButtonResearchComesFromItsUpgradeEventOnly() {
        final List< ResearchInterval > intervals = build( den( 5000 ), 5000, Arrays.asList( new ResearchEventCollector.Upgrade( 2440, FRENZY ) ),
                orders( new int[] { 1000, 2, DEN } ) );
        assertEquals( 1, intervals.size() );
        assertEquals( 1000, intervals.get( 0 ).getStart() );
        assertEquals( 2440, intervals.get( 0 ).getEnd() );
        assertEquals( ResearchInterval.Ending.COMPLETED, intervals.get( 0 ).getEnding() );
    }

    @Test
    public void aButtonWithOtherUnitsSelectedIsNotTakenForAResearch() {
        assertNull( ResearchIntervals.resolved( orders( new int[] { 1000, 2, DEN, HYDRA } ).get( 0 ), den( 5000 ), table(), BUILD ) );
        assertEquals( 0, build( den( 2000 ), 2000, none(), orders( new int[] { 1000, 2, DEN, HYDRA } ) ).size() );
    }

    @Test
    public void aButtonOnADenNotYetBuiltIsNotTakenForAResearch() {
        assertNull( ResearchIntervals.resolved( orders( new int[] { 400, 2, DEN } ).get( 0 ), den( 5000 ), table(), BUILD ) );
    }

    @Test
    public void aButtonBeforeItsFirstBuildIsNotTakenForAResearch() {
        assertNull( ResearchIntervals.resolved( orders( new int[] { 1000, 2, DEN } ).get( 0 ), den( 5000 ), table(), 92440 ) );
    }

    @Test
    public void aResearchNamedAfterAnotherStructuresUpgradeIsReadByItsButton() {
        // 5.0.14 on: the dark shrine's Shadow Stride button reads LurkerDenMP/DiggingClaws
        final int shrine = 8;
        final List< ResearchStructure > shrines = Collections.singletonList( new ResearchStructure( shrine, "DarkShrine", 500, 5000 ) );
        final ResearchCommandCollector collector = new ResearchCommandCollector( table() );
        collector.onCommand( 1, 1000, "LurkerDenMP", "DiggingClaws", 0, new int[] { shrine } );
        final ResearchCommandCollector.Order order = ResearchIntervals.resolved( collector.ordersOf( 1 ).get( 0 ), shrines, table(), BUILD );
        assertEquals( "DarkTemplarBlinkUpgrade", order.getUpgrade() );
        final List< ResearchInterval > intervals = build( shrines, 2000, none(), collector.ordersOf( 1 ) );
        assertEquals( 1, intervals.size() );
        assertEquals( "DarkTemplarBlinkUpgrade", intervals.get( 0 ).getUpgrade() );
        assertTrue( intervals.get( 0 ).isRunning() );
    }

    @Test
    public void aResearchNamedRightIsKeptOnAnOldBuild() {
        final int shrine = 8;
        final List< ResearchStructure > shrines = Collections.singletonList( new ResearchStructure( shrine, "DarkShrine", 500, 5000 ) );
        final ResearchCommandCollector collector = new ResearchCommandCollector( table() );
        collector.onCommand( 1, 1000, "DarkShrine", "DarkTemplarBlinkUpgrade", 0, new int[] { shrine } );
        assertEquals( "DarkTemplarBlinkUpgrade", ResearchIntervals.resolved( collector.ordersOf( 1 ).get( 0 ), shrines, table(), 80188 ).getUpgrade() );
    }
}
