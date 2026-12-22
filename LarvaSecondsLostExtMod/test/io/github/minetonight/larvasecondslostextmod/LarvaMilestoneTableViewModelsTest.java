package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.util.EnumMap;
import java.util.Map;

import org.junit.Test;

/** Milestone table of the single-replay page (E20-S09): one column per milestone, time and ranking of the game's matchup. */
public class LarvaMilestoneTableViewModelsTest {

    private static Map< LarvaMilestone, Integer > loops() {
        final Map< LarvaMilestone, Integer > loops = new EnumMap<>( LarvaMilestone.class );
        loops.put( LarvaMilestone.DRONES_44, Integer.valueOf( 6720 ) ); // 5:00
        loops.put( LarvaMilestone.SUPPLY_100, Integer.valueOf( 10240 ) ); // 7:37
        return loops;
    }

    @Test
    public void columnsAreTheMilestonesInGameOrder() {
        final LarvaTableViewModel table = LarvaMilestoneTableViewModels.fromPlayerMilestones( new LarvaPlayerMilestones( LarvaMatchupBucket.ZVZ, loops() ) );
        assertNull( table.getTitle() );
        assertEquals( "Milestone", table.getCornerLabel() );
        assertEquals( LarvaMilestone.values().length, table.getColumnCount() );
        assertEquals( "4 queens", table.getColumnHeader( 0 ) );
        assertEquals( "44 drones", table.getColumnHeader( 1 ) );
        assertEquals( "6 queens", table.getColumnHeader( 2 ) );
        assertEquals( "55 drones", table.getColumnHeader( 3 ) );
        assertEquals( "100 supply", table.getColumnHeader( 4 ) );
        assertEquals( "200 supply", table.getColumnHeader( 8 ) );
        assertEquals( LarvaMilestoneTableViewModels.BODY_ROW_COUNT, table.getRowCount() );
        assertEquals( "Reached at", table.getRowLabel( 0 ) );
        assertEquals( "ranking (ZvZ)", table.getRowLabel( 1 ) );
    }

    @Test
    public void timesUseTheGameClockAndRankingsTheMatchupBand() {
        final LarvaTableViewModel table = LarvaMilestoneTableViewModels.fromPlayerMilestones( new LarvaPlayerMilestones( LarvaMatchupBucket.ZVZ, loops() ) );
        assertEquals( "5:00", table.getCell( 0, col( LarvaMilestone.DRONES_44 ) ) );
        assertEquals( "n/a", table.getCell( 0, col( LarvaMilestone.DRONES_55 ) ) ); // 55 drones not reached
        assertEquals( "7:37", table.getCell( 0, col( LarvaMilestone.SUPPLY_100 ) ) );
        // fixture DRONES_44.ZVZ: masters 8280, GM 7280, pro 6840
        assertEquals( "top 75% pro", table.getCell( 1, col( LarvaMilestone.DRONES_44 ) ) );
        assertEquals( "pro", table.getBoldText( 1, col( LarvaMilestone.DRONES_44 ) ) ); // E20-S12: the league is bold, the time row is not
        assertEquals( "", table.getBoldText( 0, col( LarvaMilestone.DRONES_44 ) ) );
        assertEquals( "n/a", table.getCell( 1, col( LarvaMilestone.DRONES_55 ) ) );
        // fixture SUPPLY_100.ZVZ: masters 10600, GM 9880
        assertEquals( "top 55% masters", table.getCell( 1, col( LarvaMilestone.SUPPLY_100 ) ) );
        assertEquals( "n/a", table.getCell( 1, col( LarvaMilestone.DRONES_66 ) ) ); // 66 drones: not reached, and ZvZ has no band
    }

    /** Epic 27, OQ-2: a player who started with 8 workers keeps the times and gets no ranks */
    @Test
    public void fewerStartingWorkersKeepTheTimesWithoutRanks() {
        final LarvaTableViewModel table = LarvaMilestoneTableViewModels
                .fromPlayerMilestones( new LarvaPlayerMilestones( LarvaMatchupBucket.ZVZ, loops(), false ) );
        assertEquals( "ranking (ZvZ)", table.getRowLabel( 1 ) );
        assertEquals( "5:00", table.getCell( 0, col( LarvaMilestone.DRONES_44 ) ) );
        for ( int column = 0; column < table.getColumnCount(); column++ ) {
            assertEquals( "n/a", table.getCell( 1, column ) );
            assertEquals( "", table.getBoldText( 1, column ) );
        }
    }

    @Test
    public void anUnknownMatchupIsRatedAgainstAllGames() {
        final LarvaPlayerMilestones milestones = new LarvaPlayerMilestones( null, loops() );
        assertEquals( LarvaMatchupBucket.ALL, milestones.getRatingBucket() );
        final LarvaTableViewModel table = LarvaMilestoneTableViewModels.fromPlayerMilestones( milestones );
        assertEquals( "ranking (All)", table.getRowLabel( 1 ) );
        // fixture DRONES_44.ALL: masters 6960, GM 6560
        assertEquals( "top 45% masters", table.getCell( 1, col( LarvaMilestone.DRONES_44 ) ) );
    }

    /** E20-S10: a one-tier band reads as a pace on the single-replay page too. */
    @Test
    public void aOneTierBandReadsAsAPace() {
        final Map< LarvaMilestone, Integer > loops = loops();
        loops.put( LarvaMilestone.SUPPLY_200, Integer.valueOf( 12800 ) ); // 9:31
        final LarvaTableViewModel table = LarvaMilestoneTableViewModels.fromPlayerMilestones( new LarvaPlayerMilestones( LarvaMatchupBucket.ZVZ, loops ) );
        // fixture SUPPLY_200.ZVZ: GM/pro pace 13120
        assertEquals( "GM/pro pace 9:45", table.getCell( 1, col( LarvaMilestone.SUPPLY_200 ) ) );
        assertEquals( "GM/pro", table.getBoldText( 1, col( LarvaMilestone.SUPPLY_200 ) ) );
        loops.put( LarvaMilestone.SUPPLY_200, Integer.valueOf( 13280 ) );
        final LarvaTableViewModel slower = LarvaMilestoneTableViewModels.fromPlayerMilestones( new LarvaPlayerMilestones( LarvaMatchupBucket.ZVZ, loops ) );
        assertEquals( "aim for 9:45", slower.getCell( 1, col( LarvaMilestone.SUPPLY_200 ) ) );
        assertEquals( "", slower.getBoldText( 1, col( LarvaMilestone.SUPPLY_200 ) ) );
    }

    @Test( expected = IllegalArgumentException.class )
    public void allIsNotAMatchup() {
        new LarvaPlayerMilestones( LarvaMatchupBucket.ALL, loops() );
    }

    @Test
    public void terranAndProtossHeadersNameTheirWorkers() {
        final LarvaTableViewModel tvz = LarvaMilestoneTableViewModels.fromPlayerMilestones( new LarvaPlayerMilestones( LarvaMatchupBucket.TVZ, loops() ) );
        assertEquals( LarvaMilestone.values().length - 2, tvz.getColumnCount() ); // 2026-12-19: no queens for a Terran or a Protoss
        assertEquals( "44 SCVs", tvz.getColumnHeader( 0 ) );
        assertEquals( "100 supply", tvz.getColumnHeader( 2 ) );
        assertEquals( "ranking (TvZ)", tvz.getRowLabel( 1 ) );
        final LarvaTableViewModel pvz = LarvaMilestoneTableViewModels.fromPlayerMilestones( new LarvaPlayerMilestones( LarvaMatchupBucket.PVZ, loops() ) );
        assertEquals( "80 probes", pvz.getColumnHeader( 5 ) );
        final LarvaTableViewModel zvt = LarvaMilestoneTableViewModels.fromPlayerMilestones( new LarvaPlayerMilestones( LarvaMatchupBucket.ZVT, loops() ) );
        assertEquals( "4 queens", zvt.getColumnHeader( 0 ) );
        assertEquals( "44 drones", zvt.getColumnHeader( 1 ) );
    }

    /** 2026-12-19: the queens are ranked in ZvT and ZvP; ZvZ has no queen band, so its time shows without a ranking. */
    @Test
    public void queensAreRankedInZvtAndNotInZvz() {
        final Map< LarvaMilestone, Integer > loops = loops();
        loops.put( LarvaMilestone.QUEENS_4, Integer.valueOf( 5600 ) ); // 4:10
        final LarvaTableViewModel zvt = LarvaMilestoneTableViewModels.fromPlayerMilestones( new LarvaPlayerMilestones( LarvaMatchupBucket.ZVT, loops ) );
        assertEquals( "4:10", zvt.getCell( 0, col( LarvaMilestone.QUEENS_4 ) ) );
        // fixture QUEENS_4.ZVT: dia 6000, masters 5640, GM 5400
        assertEquals( "masters", zvt.getBoldText( 1, col( LarvaMilestone.QUEENS_4 ) ) );
        final LarvaTableViewModel zvz = LarvaMilestoneTableViewModels.fromPlayerMilestones( new LarvaPlayerMilestones( LarvaMatchupBucket.ZVZ, loops ) );
        assertEquals( "4:10", zvz.getCell( 0, col( LarvaMilestone.QUEENS_4 ) ) );
        assertEquals( "n/a", zvz.getCell( 1, col( LarvaMilestone.QUEENS_4 ) ) );
    }

    /** @return the Zerg table's column of a milestone */
    private static int col( final LarvaMilestone milestone ) {
        return milestone.ordinal();
    }
}
