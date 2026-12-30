package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import io.github.minetonight.larvasecondslostextmod.production.TerranProtossTestPlayers;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map;

import org.junit.Test;

/** The T/P phase table and the milestones table's two uptime columns (E23-S18). */
public class LarvaTerranProtossTableViewModelsTest {

    private static String[] rows( final LarvaTableViewModel table ) {
        final String[] labels = new String[ table.getRowCount() ];
        for ( int row = 0; row < labels.length; row++ )
            labels[ row ] = table.getRowLabel( row );
        return labels;
    }

    @Test
    public void terranRowsHaveReactorSlotsAndTheMuleWait() {
        final LarvaTableViewModel table = LarvaTerranProtossTableViewModels.phaseTable( TerranProtossTestPlayers.terran(), LarvaRater.LEVEL_ONLY );
        // 2026-12-19: a Terran's army production gap replaces army production, which it repeats and ranks better
        assertEquals( Arrays.asList( "Phase span", "Worker production [%]", "worker production ranking", "Army production gap [s]",
                "army production gap ranking", "Third base timing:", "Army supply at 8:00:", "Reactor slots [%]", "reactor slots ranking",
                "Group all-idle [%]", "Production capacity [%]", "capacity ranking", "MULE gap [s]", "MULE gap ranking" ), Arrays.asList( rows( table ) ) );
        assertEquals( LarvaGamePhase.values().length, table.getColumnCount() );
        // the synthetic player has no phases and no skill metrics: every cell n/a; the two game rows have one merged cell each
        for ( int row = 0; row < table.getRowCount(); row++ )
            for ( int column = 0; column < table.getColumnCount(); column++ )
                assertEquals( LarvaStatFormat.NOT_AVAILABLE, table.getCell( row, column ) );
        assertEquals( "none", table.getMergedText( 5 ) );
        assertEquals( "n/a (the game ended before 8:00)", table.getMergedText( 6 ) );
        assertFalse( table.isMergedRow( 4 ) || table.isMergedRow( 7 ) );
    }

    @Test
    public void protossRowsHaveTheChronoWaitAndEfficiency() {
        assertEquals( Arrays.asList( "Phase span", "Worker production [%]", "worker production ranking", "Army production [%]",
                "army production ranking", "Third base timing:", "Army supply at 8:00:", "Group all-idle [%]", "Production capacity [%]",
                "capacity ranking", "Chrono gap [s]", "chrono gap ranking", "Chrono efficiency [%]" ),
                Arrays.asList( LarvaTerranProtossTableViewModels.phaseRowLabels( LarvaRace.PROTOSS ) ) );
    }

    @Test
    public void theGameLineBoldsBothLeagueLabels() {
        final LarvaTerranProtossTableViewModels.GameLine line = LarvaTerranProtossTableViewModels.gameLine( "3:45", LarvaRanking.withLabel( "top 30% ", "GM", "" ),
                "62", "n/a", LarvaRanking.withLabel( "top 40% ", "dia", "" ) );
        assertEquals( "Third base: 3:45, top 30% GM  ·  Army supply at 8:00: 62, top 40% dia", line.text );
        assertEquals( "3:45, top 30% GM", line.third );
        assertEquals( "62, top 40% dia", line.army );
        assertEquals( 1, line.thirdBold.length );
        assertEquals( 1, line.armyBold.length );
        assertEquals( "GM", line.third.substring( line.thirdBold[ 0 ].start, line.thirdBold[ 0 ].end ) );
        assertEquals( "dia", line.army.substring( line.armyBold[ 0 ].start, line.armyBold[ 0 ].end ) );
    }

    @Test
    public void rankingRowsRankTheirValueRowsMetric() {
        assertEquals( LarvaProductionBenchmarkRatingFormatter.Metric.WORKER_PRODUCTION,
                LarvaTerranProtossTableViewModels.rankedMetric( LarvaTerranProtossTableViewModels.WORKER_RANKING ) );
        assertEquals( LarvaProductionBenchmarkRatingFormatter.Metric.CAPACITY_DISTANCE,
                LarvaTerranProtossTableViewModels.rankedMetric( LarvaTerranProtossTableViewModels.CAPACITY_RANKING ) );
        assertEquals( LarvaProductionBenchmarkRatingFormatter.Metric.CHRONO_GAP,
                LarvaTerranProtossTableViewModels.rankedMetric( LarvaTerranProtossTableViewModels.CHRONO_GAP_RANKING ) );
        assertEquals( null, LarvaTerranProtossTableViewModels.rankedMetric( LarvaTerranProtossTableViewModels.GROUP_ALL_IDLE ) );
        assertEquals( LarvaMatchupBucket.TVZ, LarvaTerranProtossTableViewModels.bucket( TerranProtossTestPlayers.terran() ) );
    }

    @Test
    public void anUptimeWithoutSkillMetricsIsNotRanked() {
        // the synthetic player has no skill metrics (and the rank waits for 6:12 anyway: TO6MIN_RANKED_FROM_LOOP)
        assertEquals( 8333, LarvaProductionBenchmarkRatingFormatter.TO6MIN_RANKED_FROM_LOOP );
        assertEquals( LarvaStatFormat.NOT_AVAILABLE, LarvaTerranProtossTableViewModels.townhallUptimeRanking( TerranProtossTestPlayers.terran(), LarvaRater.LEVEL_ONLY ).getText() );
    }

    @Test
    public void cellsArePercentsAndTheCapacitySaysOverOrUnder() {
        assertEquals( "92%", LarvaTerranProtossTableViewModels.percent( Double.valueOf( 0.9249 ) ) );
        assertEquals( "n/a", LarvaTerranProtossTableViewModels.percent( null ) );
        assertEquals( "118% (over)", LarvaTerranProtossTableViewModels.capacity( Double.valueOf( 1.18 ) ) );
        assertEquals( "84% (under)", LarvaTerranProtossTableViewModels.capacity( Double.valueOf( 0.84 ) ) );
        assertEquals( "100%", LarvaTerranProtossTableViewModels.capacity( Double.valueOf( 1.001 ) ) );
        assertEquals( "n/a", LarvaTerranProtossTableViewModels.capacity( null ) );
    }

    @Test
    public void theMilestonesTableEndsWithTheTwoUptimeColumnsAndTheirTooltips() {
        final Map< LarvaMilestone, Integer > loops = new EnumMap<>( LarvaMilestone.class );
        loops.put( LarvaMilestone.of( LarvaRace.TERRAN )[ 0 ], Integer.valueOf( 6720 ) );
        final LarvaTableViewModel terran = LarvaTerranProtossTableViewModels.milestoneTable( new LarvaPlayerMilestones( LarvaMatchupBucket.TVZ, loops ),
                TerranProtossTestPlayers.terran() );
        final int count = LarvaMilestone.of( LarvaRace.TERRAN ).length;
        assertEquals( count + 2, terran.getColumnCount() );
        assertEquals( "44 SCVs", terran.getColumnHeader( 0 ) );
        assertEquals( "5:00", terran.getCell( 0, 0 ) );
        assertEquals( "CC uptime [%]", terran.getColumnHeader( count ) );
        assertEquals( "Army gap [s]", terran.getColumnHeader( count + 1 ) );
        // no skill metrics in the synthetic player: n/a, and no ranking yet
        assertEquals( "n/a", terran.getCell( 0, count ) );
        assertEquals( "n/a", terran.getCell( 1, count + 1 ) );
        assertNull( terran.getHeaderTooltip( 0 ) );
        assertTrue( terran.getHeaderTooltip( count ), terran.getHeaderTooltip( count ).contains( "from 0:00 to 6:00" ) );
        assertTrue( terran.getHeaderTooltip( count + 1 ), terran.getHeaderTooltip( count + 1 ).contains( "over the whole game" ) );
        final LarvaTableViewModel protoss = LarvaTerranProtossTableViewModels.milestoneTable(
                new LarvaPlayerMilestones( LarvaMatchupBucket.PVZ, loops ), TerranProtossTestPlayers.protoss() );
        assertEquals( "44 probes", protoss.getColumnHeader( 0 ) );
        assertEquals( "Nexus uptime [%]", protoss.getColumnHeader( count ) );
        assertTrue( protoss.getHeaderTooltip( count ).contains( "nexuses trained probes" ) );
        assertEquals( "Army uptime [%]", protoss.getColumnHeader( count + 1 ) );
        assertTrue( terran.getHeaderTooltip( count + 1 ), terran.getHeaderTooltip( count + 1 ).contains( "Lower is better" ) );
    }

    @Test
    public void theOverviewLineCountsUnitsAndIsImpersonal() {
        final String terran = LarvaProductionLaneModelBuilder.overviewLine( TerranProtossTestPlayers.terran() );
        assertTrue( terran, terran.matches( "1 SCV and 2 army units produced, \\d+ energy missed" ) );
        final String protoss = LarvaProductionLaneModelBuilder.overviewLine( TerranProtossTestPlayers.protoss() );
        assertTrue( protoss, protoss.matches( "1 probe and 0 army units produced, \\d+ energy missed" ) );
    }

    /** Epic 24 (S03): TvT, TvP, PvT and PvP are ranked in their own buckets, like TvZ and PvZ; only an unknown opponent race has none. */
    @Test
    public void everyTerranAndProtossMatchupHasItsOwnBucket() {
        assertEquals( LarvaMatchupBucket.TVT, LarvaTerranProtossTableViewModels.bucket( TerranProtossTestPlayers.terranVs( LarvaRace.TERRAN ) ) );
        assertEquals( LarvaMatchupBucket.TVP, LarvaTerranProtossTableViewModels.bucket( TerranProtossTestPlayers.terranVs( LarvaRace.PROTOSS ) ) );
        assertEquals( LarvaMatchupBucket.PVT, LarvaTerranProtossTableViewModels.bucket( TerranProtossTestPlayers.protossVs( LarvaRace.TERRAN ) ) );
        assertEquals( LarvaMatchupBucket.PVP, LarvaTerranProtossTableViewModels.bucket( TerranProtossTestPlayers.protossVs( LarvaRace.PROTOSS ) ) );
        assertNull( LarvaTerranProtossTableViewModels.bucket( TerranProtossTestPlayers.terranVs( LarvaRace.OTHER ) ) );
        // a TvT game's milestones are ranked against the TVT keys of the band file, as a TvZ game's against the TVZ keys
        final Map< LarvaMilestone, Integer > loops = new EnumMap<>( LarvaMilestone.class );
        final Integer loop = Integer.valueOf( LarvaGameClock.secondsToLoops( 300 ) );
        loops.put( LarvaMilestone.of( LarvaRace.TERRAN )[ 0 ], loop );
        final LarvaTableViewModel table = LarvaTerranProtossTableViewModels.milestoneTable( new LarvaPlayerMilestones( LarvaMatchupBucket.TVT, loops ),
                TerranProtossTestPlayers.terranVs( LarvaRace.TERRAN ) );
        assertEquals( "44 SCVs", table.getColumnHeader( 0 ) );
        assertEquals( "ranking (TvT)", table.getRowLabel( 1 ) );
        assertEquals( new LarvaMilestoneBenchmarkRatingFormatter().rank( LarvaMilestone.of( LarvaRace.TERRAN )[ 0 ], LarvaMatchupBucket.TVT, loop,
                LarvaRater.LEVEL_ONLY ).getText(),
                table.getCell( 1, 0 ) );
    }

    @Test
    public void aGameWithoutBandsShowsTheRacesWordsAndNoRanking() {
        final java.util.Map< LarvaMilestone, Integer > loops = new java.util.EnumMap<>( LarvaMilestone.class );
        loops.put( LarvaMilestone.of( LarvaRace.TERRAN )[ 0 ], Integer.valueOf( LarvaGameClock.secondsToLoops( 300 ) ) );
        final LarvaTableViewModel table = LarvaMilestoneTableViewModels.unranked( new LarvaPlayerMilestones( null, loops ), LarvaRace.TERRAN, "TvP" );
        assertEquals( "44 SCVs", table.getColumnHeader( 0 ) );
        assertEquals( "5:00", table.getCell( 0, 0 ) );
        assertEquals( "ranking (TvP)", table.getRowLabel( 1 ) );
        for ( int column = 0; column < table.getColumnCount(); column++ )
            assertEquals( LarvaStatFormat.NOT_AVAILABLE, table.getCell( 1, column ) );
    }

    /** Epic 27, OQ-2: a player who started with 8 workers has no bucket, so every rank of the T/P tables reads n/a */
    @Test
    public void fewerStartingWorkersHaveNoBucket() {
        assertEquals( LarvaMatchupBucket.TVZ, LarvaTerranProtossTableViewModels.bucket( TerranProtossTestPlayers.terranStartingWith( 12 ) ) );
        assertNull( LarvaTerranProtossTableViewModels.bucket( TerranProtossTestPlayers.terranStartingWith( 8 ) ) );
        assertTrue( LarvaProductionLaneModelBuilder.overviewLine( TerranProtossTestPlayers.terranStartingWith( 8 ) )
                .endsWith( ", started with 8 workers, " + LarvaStartingWorkers.NOT_RANKED_NOTE ) );
        assertEquals( LarvaProductionLaneModelBuilder.overviewLine( TerranProtossTestPlayers.terran() ),
                LarvaProductionLaneModelBuilder.overviewLine( TerranProtossTestPlayers.terranStartingWith( 12 ) ) );
    }
}
