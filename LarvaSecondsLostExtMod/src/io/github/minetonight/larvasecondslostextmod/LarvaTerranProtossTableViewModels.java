package io.github.minetonight.larvasecondslostextmod;

import io.github.minetonight.larvasecondslostextmod.LarvaProductionBenchmarkRatingFormatter.Metric;
import io.github.minetonight.larvasecondslostextmod.energy.PlayerEnergyAnalysis;
import io.github.minetonight.larvasecondslostextmod.production.ChronoUse;
import io.github.minetonight.larvasecondslostextmod.production.PhaseUptime;
import io.github.minetonight.larvasecondslostextmod.production.PlayerSkillMetrics;
import io.github.minetonight.larvasecondslostextmod.production.TerranProtossPlayerAnalysis;
import io.github.minetonight.larvasecondslostextmod.production.WindowSkillMetrics;
import io.github.minetonight.larvasecondslostextmod.production.WindowSums;
import io.github.minetonight.larvasecondslostextmod.supply.SupplyUnits;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The tables of a Terran or Protoss player's section (epic 23, 3.7 and 3.8; E23-S18): the phase table with the race's rows and the
 * milestones table with its two uptime columns. The rated metrics (S14, F-24) have a ranking row below their value row, in every
 * phase, so the table height is fixed; a phase without a band reads {@code n/a} (E23-S20).
 */
final class LarvaTerranProtossTableViewModels {

    static final String PHASE_SPAN = "Phase span";

    static final String WORKER_PRODUCTION = "Worker production [%]";

    static final String ARMY_PRODUCTION = "Army production [%]";

    /**
     * Terran (maintainer 2026-12-19): the army production gap replaces army production, which it repeats (rho -0.80 to -0.92 in every
     * rated window) and ranks better: the mean idle stretch of a barracks, factory or starport slot, each capped at 30 s.
     */
    static final String ARMY_GAP = "Army production gap [s]";

    static final String REACTOR_SLOTS = "Reactor slots [%]";

    static final String GROUP_ALL_IDLE = "Group all-idle [%]";

    static final String CAPACITY = "Production capacity [%]";

    /**
     * The two rows after army production's ranking (maintainer 2026-12-16): the third townhall's time and the army supply at 8:00, one
     * value per game each with its ranking, in one cell merged across the phase columns.
     */
    static final String THIRD_BASE = "Third base timing:";

    static final String ARMY_SUPPLY_8 = "Army supply at 8:00:";

    static final String MULE_GAP = "MULE gap [s]";

    static final String CHRONO_GAP = "Chrono gap [s]";

    static final String CHRONO_EFFICIENCY = "Chrono efficiency [%]";

    /** Ranking rows (E23-S20), lower case as the larva table's. */
    static final String WORKER_RANKING = "worker production ranking";

    static final String ARMY_RANKING = "army production ranking";

    static final String ARMY_GAP_RANKING = "army production gap ranking";

    static final String REACTOR_RANKING = "reactor slots ranking";

    static final String CAPACITY_RANKING = "capacity ranking";

    static final String MULE_GAP_RANKING = "MULE gap ranking";

    static final String CHRONO_GAP_RANKING = "chrono gap ranking";

    private static final LarvaProductionBenchmarkRatingFormatter RATINGS = new LarvaProductionBenchmarkRatingFormatter();

    /** The milestones table's uptime columns. */
    static final String CC_UPTIME = "CC uptime [%]";

    static final String NEXUS_UPTIME = "Nexus uptime [%]";

    static final String ARMY_UPTIME = "Army uptime [%]";

    /** The Terran milestones column (2026-12-19): the army production gap over the game. */
    static final String ARMY_GAP_GAME = "Army gap [s]";

    private LarvaTerranProtossTableViewModels() {
    }

    /**
     * @return the rows of the race's phase table, in display order: a rated metric's ranking row follows its value row;
     *         {@link #THIRD_BASE} and {@link #ARMY_SUPPLY_8} follow army production's. Group all-idle and chrono efficiency are shown without a ranking (S14, F-24). The energy missed
     *         row was dropped (maintainer 2026-12-16); the energy lane's line still names it.
     */
    static String[] phaseRowLabels( final LarvaRace race ) {
        final List< String > rows = new ArrayList<>();
        rows.add( PHASE_SPAN );
        rows.add( WORKER_PRODUCTION );
        rows.add( WORKER_RANKING );
        rows.add( race == LarvaRace.TERRAN ? ARMY_GAP : ARMY_PRODUCTION );
        rows.add( race == LarvaRace.TERRAN ? ARMY_GAP_RANKING : ARMY_RANKING );
        rows.add( THIRD_BASE );
        rows.add( ARMY_SUPPLY_8 );
        if ( race == LarvaRace.TERRAN ) {
            rows.add( REACTOR_SLOTS );
            rows.add( REACTOR_RANKING );
        }
        rows.add( GROUP_ALL_IDLE );
        rows.add( CAPACITY );
        rows.add( CAPACITY_RANKING );
        if ( race == LarvaRace.TERRAN ) {
            rows.add( MULE_GAP );
            rows.add( MULE_GAP_RANKING );
        } else {
            rows.add( CHRONO_GAP );
            rows.add( CHRONO_GAP_RANKING );
            rows.add( CHRONO_EFFICIENCY );
        }
        return rows.toArray( new String[ rows.size() ] );
    }

    /** @return the metric a ranking row ranks, or null for a value row */
    static Metric rankedMetric( final String row ) {
        if ( WORKER_RANKING.equals( row ) )
            return Metric.WORKER_PRODUCTION;
        if ( ARMY_RANKING.equals( row ) )
            return Metric.ARMY_PRODUCTION;
        if ( ARMY_GAP_RANKING.equals( row ) )
            return Metric.ARMY_GAP;
        if ( REACTOR_RANKING.equals( row ) )
            return Metric.REACTOR_SLOTS;
        if ( CAPACITY_RANKING.equals( row ) )
            return Metric.CAPACITY_DISTANCE;
        if ( MULE_GAP_RANKING.equals( row ) )
            return Metric.MULE_GAP;
        if ( CHRONO_GAP_RANKING.equals( row ) )
            return Metric.CHRONO_GAP;
        return null;
    }

    /** @return the plain value the metric ranks in a window: a share, a wait in loops, or capacity / income */
    static Double rankedValue( final Metric metric, final WindowSkillMetrics window ) {
        final PhaseUptime uptime = window.getUptime();
        switch ( metric ) {
            case WORKER_PRODUCTION :
                return uptime == null ? null : uptime.getWorkerUptime();
            case ARMY_PRODUCTION :
                return uptime == null ? null : uptime.getArmyUptime();
            case ARMY_GAP :
                return uptime == null ? null : uptime.getArmyGapLoops();
            case REACTOR_SLOTS :
                return uptime == null ? null : uptime.getReactorUptime();
            case MULE_GAP :
            case CHRONO_GAP :
                return window.getEnergyWaitLoops();
            case CAPACITY_DISTANCE :
            default :
                return window.getCapacity();
        }
    }

    /** @return {@code TvP}: the player's race first */
    static String matchupLabel( final TerranProtossPlayerAnalysis analysis ) {
        return initial( analysis.getRace() ) + "v" + initial( analysis.getOpponentRace() );
    }

    private static String initial( final LarvaRace race ) {
        return race == LarvaRace.TERRAN ? "T" : race == LarvaRace.PROTOSS ? "P" : race == LarvaRace.ZERG ? "Z" : "?";
    }

    /**
     * @return the bands' bucket of the player's game: its matchup (Epic 24: TvP, TvT, PvT and PvP too); null against a random race and for a
     *         player who started with fewer workers than the bands' games (Epic 27, OQ-2): no ranks
     */
    static LarvaMatchupBucket bucket( final TerranProtossPlayerAnalysis analysis ) {
        if ( !LarvaStartingWorkers.isRanked( analysis.getStartingWorkers() ) )
            return null;
        return LarvaMatchupBucket.of( analysis.getRace(), analysis.getOpponentRace() );
    }

    /**
     * @param rater the player's level (Epic 27, S13)
     * @return the phase table: a column per phase, {@code n/a} where the player did not reach a phase or a value is not defined
     */
    static LarvaTableViewModel phaseTable( final TerranProtossPlayerAnalysis analysis, final LarvaRater rater ) {
        final LarvaGamePhase[] phases = LarvaGamePhase.values();
        final String[] labels = phaseRowLabels( analysis.getRace() );
        final String[] headers = new String[ phases.length ];
        final String[][] cells = new String[ labels.length ][ phases.length ];
        final LarvaTableViewModel.Bold[][] bold = new LarvaTableViewModel.Bold[ labels.length ][ phases.length ];
        final String[][] tooltips = new String[ labels.length ][ phases.length ];
        final PlayerSkillMetrics skill = analysis.getSkillMetrics();
        final LarvaMatchupBucket bucket = bucket( analysis );
        for ( int column = 0; column < phases.length; column++ ) {
            headers[ column ] = LarvaPhaseHeaderLabels.resolve( phases[ column ] );
            final LarvaPhaseInterval interval = analysis.getPhases().get( phases[ column ] );
            final WindowSkillMetrics window = skill == null ? null : skill.getPhase( phases[ column ] );
            for ( int row = 0; row < labels.length; row++ ) {
                final Metric metric = rankedMetric( labels[ row ] );
                if ( metric == null ) {
                    cells[ row ][ column ] = cell( labels[ row ], interval, window, analysis.getEnergy() );
                    continue;
                }
                final LarvaRanking ranking = window == null ? LarvaRanking.NOT_AVAILABLE
                        : RATINGS.rank( metric, bucket, phases[ column ].name(), rankedValue( metric, window ), rater );
                LarvaPhaseTableViewModels.setRanking( cells, bold, tooltips, row, column, ranking ); // as for larva (S13)
            }
        }
        return gameLine( analysis, rater ).applyTo( new LarvaTableViewModel( null, LarvaTableViewModel.DEFAULT_CORNER_LABEL, headers, labels, cells,
                bold ).withCellTooltips( tooltips ), labels );
    }

    private static String cell( final String row, final LarvaPhaseInterval interval, final WindowSkillMetrics window, final PlayerEnergyAnalysis energy ) {
        if ( PHASE_SPAN.equals( row ) )
            return interval == null || interval.getEndLoop() <= interval.getStartLoop() ? LarvaStatFormat.NOT_AVAILABLE
                    : LarvaGameClock.format( interval.getStartLoop() ) + "-" + LarvaGameClock.format( interval.getEndLoop() );
        if ( window == null )
            return LarvaStatFormat.NOT_AVAILABLE;
        final PhaseUptime uptime = window.getUptime();
        if ( WORKER_PRODUCTION.equals( row ) )
            return percent( uptime == null ? null : uptime.getWorkerUptime() );
        if ( ARMY_PRODUCTION.equals( row ) )
            return percent( uptime == null ? null : uptime.getArmyUptime() );
        if ( ARMY_GAP.equals( row ) )
            return uptime == null ? LarvaStatFormat.NOT_AVAILABLE : LarvaStatFormat.formatGapCount( uptime.getArmyGapLoops(), uptime.getArmyGapCount() );
        if ( REACTOR_SLOTS.equals( row ) )
            return percent( uptime == null ? null : uptime.getReactorUptime() );
        if ( GROUP_ALL_IDLE.equals( row ) )
            return percent( uptime == null ? null : uptime.getGroupAllIdle() );
        if ( CAPACITY.equals( row ) )
            return capacity( window.getCapacity() );
        if ( MULE_GAP.equals( row ) || CHRONO_GAP.equals( row ) )
            return LarvaStatFormat.formatGap( window.getEnergyWaitLoops(), window.getEnergyWaitCount() );
        if ( CHRONO_EFFICIENCY.equals( row ) ) {
            final ChronoUse chrono = window.getChrono();
            return percent( chrono == null ? null : chrono.getEfficiency() );
        }
        return LarvaStatFormat.NOT_AVAILABLE;
    }

    /**
     * The multi page's form of a value row (E23-S23): the same text as the replay page, from sums pooled over the games.
     *
     * @param row a value row of {@link #phaseRowLabels} other than the phase span
     * @param sums the pooled sums; null without a game that has the window
     * @param windowGames the games pooled in the sums: the MULE and chrono gaps show their casts per game
     * @return the cell text, {@code n/a} without data
     */
    static String pooledCell( final String row, final WindowSums sums, final int windowGames ) {
        if ( sums == null )
            return LarvaStatFormat.NOT_AVAILABLE;
        if ( WORKER_PRODUCTION.equals( row ) )
            return percent( sums.getWorkerShare() );
        if ( ARMY_PRODUCTION.equals( row ) )
            return percent( sums.getArmyShare() );
        if ( ARMY_GAP.equals( row ) )
            return LarvaStatFormat.formatGapCount( sums.getArmyGapLoops(), windowGames <= 0 ? 0L : Math.round( (double) sums.getArmyGapCount() / windowGames ) );
        if ( REACTOR_SLOTS.equals( row ) )
            return percent( sums.getReactorShare() );
        if ( GROUP_ALL_IDLE.equals( row ) )
            return percent( sums.getGroupAllIdleShare() );
        if ( CAPACITY.equals( row ) )
            return capacity( sums.getCapacityRatio() );
        if ( MULE_GAP.equals( row ) || CHRONO_GAP.equals( row ) )
            return LarvaStatFormat.formatGap( sums.getMeanWaitLoops(), windowGames <= 0 ? 0L : Math.round( (double) sums.getWaitCount() / windowGames ) );
        if ( CHRONO_EFFICIENCY.equals( row ) )
            return percent( sums.getChronoEfficiency() );
        return LarvaStatFormat.NOT_AVAILABLE;
    }

    /** @return {@code 92%} for 0.92; {@code n/a} for null */
    static String percent( final Double share ) {
        return share == null ? LarvaStatFormat.NOT_AVAILABLE
                : String.format( Locale.ROOT, "%d%%", Long.valueOf( Math.round( share.doubleValue() * 100d ) ) );
    }

    /** @return {@code 118% (over)}, {@code 84% (under)} or {@code 100%}: production capacity against income (P5, two-sided) */
    static String capacity( final Double ratio ) {
        if ( ratio == null )
            return LarvaStatFormat.NOT_AVAILABLE;
        final long value = Math.round( ratio.doubleValue() * 100d );
        return value + "%" + ( value > 100 ? " (over)" : value < 100 ? " (under)" : "" );
    }

    /** The merged cells of {@link #THIRD_BASE} and {@link #ARMY_SUPPLY_8}, with their rank marks (Epic 27: a direction, bold in its color). */
    static final class GameLine {

        /** both on one line, for the dumps: {@code Third base: 3:45, like GM  ·  Army supply at 8:00: 62, ▲ like Diamond} */
        final String text;

        final String third;

        final LarvaTableViewModel.Bold[] thirdBold;

        final String army;

        final LarvaTableViewModel.Bold[] armyBold;

        /** the two rankings' tooltips, or null for none (Epic 27, S13) */
        final String thirdTooltip;

        final String armyTooltip;

        private GameLine( final String third, final List< LarvaTableViewModel.Bold > thirdBold, final String army,
                final List< LarvaTableViewModel.Bold > armyBold, final String thirdTooltip, final String armyTooltip ) {
            this.thirdTooltip = thirdTooltip;
            this.armyTooltip = armyTooltip;
            this.text = "Third base: " + third + "  ·  Army supply at 8:00: " + army;
            this.third = third;
            this.thirdBold = thirdBold.toArray( new LarvaTableViewModel.Bold[ thirdBold.size() ] );
            this.army = army;
            this.armyBold = armyBold.toArray( new LarvaTableViewModel.Bold[ armyBold.size() ] );
        }

        /** Puts the two values on their rows of the table. */
        LarvaTableViewModel applyTo( final LarvaTableViewModel table, final String[] rowLabels ) {
            for ( int row = 0; row < rowLabels.length; row++ )
                if ( THIRD_BASE.equals( rowLabels[ row ] ) )
                    table.withMergedRow( row, third, thirdBold ).withMergedRowTooltip( row, thirdTooltip );
                else if ( ARMY_SUPPLY_8.equals( rowLabels[ row ] ) )
                    table.withMergedRow( row, army, armyBold ).withMergedRowTooltip( row, armyTooltip );
            return table;
        }
    }

    /** @return true for a row with one cell merged across the phase columns */
    static boolean isGameRow( final String rowLabel ) {
        return THIRD_BASE.equals( rowLabel ) || ARMY_SUPPLY_8.equals( rowLabel );
    }

    /**
     * @param third the third base's time ({@code 3:45}, {@code 4:12 (9/12)}), or null for none
     * @param army the army supply at 8:00 ({@code 62}, {@code 54 (11/12)}), or null for none
     * @param armyMissing what stands for a missing army supply
     * @return {@code 3:45, like GM} and {@code 62, ▲ like Diamond}, a rank with a direction in its color
     */
    static GameLine gameLine( final String third, final LarvaRanking thirdRanking, final String army, final String armyMissing,
            final LarvaRanking armyRanking ) {
        final StringBuilder thirdText = new StringBuilder();
        final List< LarvaTableViewModel.Bold > thirdBold = new ArrayList<>();
        appendValue( thirdText, thirdBold, third, "none", thirdRanking );
        final StringBuilder armyText = new StringBuilder();
        final List< LarvaTableViewModel.Bold > armyBold = new ArrayList<>();
        appendValue( armyText, armyBold, army, armyMissing, armyRanking );
        return new GameLine( thirdText.toString(), thirdBold, armyText.toString(), armyBold, third == null ? null : thirdRanking.getTooltip(),
                army == null ? null : armyRanking.getTooltip() );
    }

    private static void appendValue( final StringBuilder text, final List< LarvaTableViewModel.Bold > bold, final String value, final String missing,
            final LarvaRanking ranking ) {
        if ( value == null ) {
            text.append( missing );
            return;
        }
        text.append( value );
        if ( LarvaStatFormat.NOT_AVAILABLE.equals( ranking.getText() ) )
            return; // no bands (TvP, TvT, PvP) or no value to rank: the value alone
        text.append( ", " );
        if ( ranking.hasLabel() )
            bold.add( LarvaTableViewModel.bold( text.length() + ranking.getLabelStart(), text.length() + ranking.getLabelEnd(), ranking.getDirection() ) );
        text.append( ranking.getText() );
    }

    /** @return the replay page's {@link #THIRD_BASE} and {@link #ARMY_SUPPLY_8}: the player's third townhall and army supply at 8:00, ranked */
    static GameLine gameLine( final TerranProtossPlayerAnalysis analysis, final LarvaRater rater ) {
        final PlayerSkillMetrics skill = analysis.getSkillMetrics();
        final Integer third = skill == null ? null : skill.getThirdTownhallLoop();
        final Integer army = skill == null ? null : skill.getArmySupply( 1 );
        final LarvaMatchupBucket bucket = bucket( analysis );
        final LarvaRanking thirdRanking = third == null ? LarvaRanking.NOT_AVAILABLE
                : RATINGS.rank( Metric.THIRD_TOWNHALL, bucket, LarvaProductionBenchmarkRatingFormatter.GAME, Double.valueOf( third.doubleValue() ),
                        rater );
        final LarvaRanking armyRanking = army == null ? LarvaRanking.NOT_AVAILABLE
                : RATINGS.rank( Metric.ARMY_SUPPLY_8, bucket, LarvaProductionBenchmarkRatingFormatter.GAME,
                        Double.valueOf( army.doubleValue() / SupplyUnits.ONE ), rater );
        return gameLine( third == null ? null : LarvaGameClock.format( third.intValue() ), thirdRanking,
                army == null ? null : SupplyUnits.format( army.intValue() ), "n/a (the game ended before 8:00)", armyRanking );
    }

    /**
     * @param milestones the player's milestones (times of the seven milestones and the rating bucket)
     * @return the milestones table with the two uptime columns (CC or Nexus until 6:00, army over the game), whose header tooltips
     *         name their windows, and their rankings (E23-S20)
     */
    static LarvaTableViewModel milestoneTable( final LarvaPlayerMilestones milestones, final TerranProtossPlayerAnalysis analysis ) {
        final LarvaTableViewModel base = bucket( analysis ) == null
                ? LarvaMilestoneTableViewModels.unranked( milestones, analysis.getRace(), matchupLabel( analysis ) )
                : LarvaMilestoneTableViewModels.fromPlayerMilestones( milestones );
        final int count = base.getColumnCount();
        final String[] headers = new String[ count + 2 ];
        final String[][] cells = new String[ base.getRowCount() ][ count + 2 ];
        final LarvaTableViewModel.Bold[][] bold = new LarvaTableViewModel.Bold[ base.getRowCount() ][ count + 2 ];
        final String[][] cellTooltips = new String[ base.getRowCount() ][ count + 2 ];
        for ( int column = 0; column < count; column++ ) {
            headers[ column ] = base.getColumnHeader( column );
            for ( int row = 0; row < base.getRowCount(); row++ ) {
                cells[ row ][ column ] = base.getCell( row, column );
                bold[ row ][ column ] = base.getBold( row, column );
                cellTooltips[ row ][ column ] = base.getCellTooltip( row, column );
            }
        }
        final LarvaRater rater = milestones.getRater();
        final boolean terran = analysis.getRace() == LarvaRace.TERRAN;
        final PlayerSkillMetrics skill = analysis.getSkillMetrics();
        headers[ count ] = terran ? CC_UPTIME : NEXUS_UPTIME;
        headers[ count + 1 ] = terran ? ARMY_GAP_GAME : ARMY_UPTIME;
        cells[ 0 ][ count ] = percent( skill == null ? null : skill.getTownhallUptimeTo6Min() );
        final Double armyGame = skill == null ? null : terran ? skill.getArmyGapGame() : skill.getArmyUptimeGame();
        cells[ 0 ][ count + 1 ] = terran ? LarvaStatFormat.formatSeconds( armyGame ) : percent( armyGame );
        final LarvaRanking townhallRanking = townhallUptimeRanking( analysis, rater );
        final LarvaRanking armyRanking = RATINGS.rank( terran ? Metric.ARMY_GAP : Metric.ARMY_PRODUCTION, bucket( analysis ),
                LarvaProductionBenchmarkRatingFormatter.GAME, armyGame, rater );
        LarvaPhaseTableViewModels.setRanking( cells, bold, cellTooltips, 1, count, townhallRanking );
        LarvaPhaseTableViewModels.setRanking( cells, bold, cellTooltips, 1, count + 1, armyRanking );
        for ( int row = 2; row < base.getRowCount(); row++ ) {
            cells[ row ][ count ] = LarvaStatFormat.NOT_AVAILABLE;
            cells[ row ][ count + 1 ] = LarvaStatFormat.NOT_AVAILABLE;
        }
        final String[] rowLabels = new String[ base.getRowCount() ];
        for ( int row = 0; row < rowLabels.length; row++ )
            rowLabels[ row ] = base.getRowLabel( row );
        final String[] tooltips = new String[ count + 2 ];
        tooltips[ count ] = townhallUptimeTooltip( terran );
        tooltips[ count + 1 ] = terran ? ARMY_GAP_TOOLTIP : ARMY_UPTIME_TOOLTIP;
        return new LarvaTableViewModel( null, base.getCornerLabel(), headers, rowLabels, cells, bold ).withHeaderTooltips( tooltips )
                .withCellTooltips( cellTooltips );
    }

    /**
     * @return the rank of the CC/Nexus uptime until 6:00 (P1); {@code n/a} for a game that ends before 6:12, where a worker in training
     *         at 6:00 has no birth (as in the bands, S14)
     */
    static LarvaRanking townhallUptimeRanking( final TerranProtossPlayerAnalysis analysis, final LarvaRater rater ) {
        final PlayerSkillMetrics skill = analysis.getSkillMetrics();
        if ( skill == null || analysis.getEndLoop() < LarvaProductionBenchmarkRatingFormatter.TO6MIN_RANKED_FROM_LOOP )
            return LarvaRanking.NOT_AVAILABLE;
        return RATINGS.rank( Metric.WORKER_PRODUCTION, bucket( analysis ), LarvaProductionBenchmarkRatingFormatter.TO6MIN,
                skill.getTownhallUptimeTo6Min(), rater );
    }

    static final String ARMY_UPTIME_TOOLTIP = "<html><b>Army uptime</b> over the whole game<br/>The production buildings' busy time (units, morphs,"
            + " add-ons; reactor slots and warp gates included)<br/>over the time they could produce. Maxed time is not counted. Higher is better.</html>";

    static final String ARMY_GAP_TOOLTIP = "<html><b>Army production gap</b> over the whole game<br/>How long a barracks, factory or starport"
            + " slot (reactor slots included)<br/>stood idle each time before it produced again, on average; each gap counts up to 30 s."
            + "<br/>Maxed and flying time are not counted. Lower is better.</html>";

    static String townhallUptimeTooltip( final boolean terran ) {
        return "<html><b>" + ( terran ? "CC" : "Nexus" ) + " uptime</b> from 0:00 to 6:00<br/>The share of the time the "
                + ( terran ? "command centers trained SCVs" : "nexuses trained probes" ) + " (or morphed). Higher is better.</html>";
    }
}
