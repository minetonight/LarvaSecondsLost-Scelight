package io.github.minetonight.larvasecondslostextmod;

import io.github.minetonight.larvasecondslostextmod.energy.PlayerEnergyAnalysis;
import io.github.minetonight.larvasecondslostextmod.energy.TownhallCast;
import io.github.minetonight.larvasecondslostextmod.production.AddonAttachment;
import io.github.minetonight.larvasecondslostextmod.production.ChronoUse;
import io.github.minetonight.larvasecondslostextmod.production.PhaseUptime;
import io.github.minetonight.larvasecondslostextmod.production.PlayerProductionAnalysis;
import io.github.minetonight.larvasecondslostextmod.production.PlayerSkillMetrics;
import io.github.minetonight.larvasecondslostextmod.production.ProductionGroup;
import io.github.minetonight.larvasecondslostextmod.production.PlayerStructures;
import io.github.minetonight.larvasecondslostextmod.production.ProductionInterval;
import io.github.minetonight.larvasecondslostextmod.production.ProductionIntervalBuilder;
import io.github.minetonight.larvasecondslostextmod.production.StructureLife;
import io.github.minetonight.larvasecondslostextmod.production.StructureSpan;
import io.github.minetonight.larvasecondslostextmod.production.TerranProtossPlayerAnalysis;
import io.github.minetonight.larvasecondslostextmod.production.WarpGateCooldown;
import io.github.minetonight.larvasecondslostextmod.production.WarpGateModel;
import io.github.minetonight.larvasecondslostextmod.production.WindowSkillMetrics;
import io.github.minetonight.larvasecondslostextmod.supply.SupplyUnits;
import hu.scelightapi.sc2.rep.repproc.IRepProcessor;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Dev-only dump of the Terran and Protoss analysis (Epic 23, S13): the corpus check, the production bands and the golden.
 *
 * <pre>
 * java ... io.github.minetonight.larvasecondslostextmod.LarvaProductionDumpCli --list &lt;tsv&gt; [--players-only] [--scelight-app-dir &lt;path&gt;]
 * java ... io.github.minetonight.larvasecondslostextmod.LarvaProductionDumpCli --replays &lt;file or folder&gt;... [--players-only] [--scelight-app-dir &lt;path&gt;]
 * </pre>
 *
 * <p>{@code --list}: the T/P list of {@code production_bands.py list} ({@code replay<TAB>player<TAB>league<TAB>matchup<TAB>role…}); a
 * player {@code @Terran} or {@code @Protoss} is the replay's player of that race. {@code --replays}: the T/P player of every TvZ or PvZ
 * replay, sorted by file name. Output on stdout: the line kinds the {@code #} header lines describe; file names only, loops only.</p>
 */
public final class LarvaProductionDumpCli {

    static final String PLAYER_HEADER = "#player,file,league,matchup,role,player,race,replayLoops,lives,addons,unpairedAddons,energyTownhalls,casts,"
            + "unaffordable,unknownSpells,mulesWithoutCaster,mulesReassigned,energyConflicts,castsKnownUntil,decodingStoppedEarly,unknownSpellIds,"
            + "intervals,intervalConflicts,birthsWithoutStructure,trainTimesMeasured,unknownTrainTimes,baseBuild,"
            + "warpIns,warpConflicts,warpWithoutCommand,warpWithoutWarpGate,unknownCooldowns,warpOutsideSelection,endLoop";

    static final String LIFE_HEADER = "#life,file,player,tag,group,startType,endType,start,end,endReason,spans";

    static final String ADDON_HEADER = "#addon,file,player,addonTag,buildingTag,kind,pairing,start,ready,end,endReason";

    static final String CAST_HEADER = "#cast,file,player,ability,loop,caster,exact,energyBefore,target";

    static final String INTERVAL_HEADER = "#interval,file,player,structureTag,slot,unit,start,end,chronoLoops,conflict";

    static final String WARP_HEADER = "#warp,file,player,warpGateTag,unit,start,end,chronoLoops,conflict,fromSelection";

    static final String UPTIME_HEADER = "#uptime,file,player,window,from,to,workerBusy,workerAvailable,armyBusy,armyAvailable,reactorBusy,"
            + "reactorAvailable,groupAllIdle,groupAvailable,armyGapLoops,armyGaps";

    /** Skill metrics per window (S26, 3.11): P1 pauses, P2 chrono, P3 waits in loops, P5 capacity, SQ; ratios 0..1, empty when null. */
    static final String SKILL_HEADER = "#skill,file,player,window,from,to,pauses1s,pauseLoops1s,pauses2s,pauseLoops2s,pauses5s,pauseLoops5s,"
            + "chronoBoosted,chronoWorkers,chronoArmy,chronoResearch,chronoIdle,chronoEfficiency,chronoEfficiencyNoResearch,energyWait,"
            + "mainAbilityWait,mainAbilityShare,capacity,capacityArmyOnly,income,incomePerMinute,unspent,spendingQuotient,groupAllIdleByGroup,energyMissed,townhallLoops";

    /** Skill values once per game (S26): P1, the army uptime column, the candidates, research and cost diagnostics. */
    static final String SKILL_GAME_HEADER = "#skillgame,file,player,townhallUptimeTo6Min,armyUptimeGame,thirdTownhallLoop,townhallsAt6Min,"
            + "armySupply6,armySupply8,armySupply10,researchIntervals,researchConflicts,researchWithoutStructure,unknownResearchTimes,unknownCosts";

    /** The milestone windows from 0:00 (F-18: 6:00 decided, 7:00 for comparison). */
    private static final int[] MILESTONE_WINDOW_SECONDS = { 360, 420 };

    private LarvaProductionDumpCli() {
    }

    /** CLI main entry point. */
    public static void main( final String[] args ) {
        try {
            final String appDir = LarvaSupplyBlockDumpCli.optional( args, "--scelight-app-dir" );
            final boolean playersOnly = has( args, "--players-only" );
            final PrintStream out = new PrintStream( new FileOutputStream( FileDescriptor.out ), true, "UTF-8" );
            System.setOut( System.err );
            new StandaloneScelightBootstrap().ensureInitialized( appDir == null ? null : Paths.get( appDir ) );
            final ReflectiveScelightRepParserEngine engine = new ReflectiveScelightRepParserEngine();
            final LarvaReplayAnalyzer analyzer = new LarvaReplayAnalyzer( new ReflectiveScelightFactory().createFactory() );
            out.println( PLAYER_HEADER );
            out.println( UPTIME_HEADER );
            out.println( SKILL_HEADER );
            out.println( SKILL_GAME_HEADER );
            if ( !playersOnly ) {
                out.println( LIFE_HEADER );
                out.println( ADDON_HEADER );
                out.println( CAST_HEADER );
                out.println( INTERVAL_HEADER );
                out.println( WARP_HEADER );
            }
            final String list = LarvaSupplyBlockDumpCli.optional( args, "--list" );
            if ( list != null ) {
                for ( final String line : Files.readAllLines( Paths.get( list ).toAbsolutePath(), StandardCharsets.UTF_8 ) ) {
                    final String[] parts = line.split( "\t" );
                    if ( line.trim().length() == 0 || line.startsWith( "#" ) || parts.length < 5 )
                        continue;
                    dump( Paths.get( LarvaAnalysisCheckCli.expand( parts[ 0 ], System.getenv() ) ), parts[ 1 ], parts[ 2 ], parts[ 3 ], parts[ 4 ], playersOnly,
                            engine, analyzer, out );
                }
            } else
                for ( final Path replay : LarvaSupplyBlockDumpCli.replays( args ) )
                    dump( replay, null, "-", "-", "-", playersOnly, engine, analyzer, out );
            System.exit( 0 );
        } catch ( final Exception e ) {
            System.err.println( "ERROR: " + e );
            System.exit( 1 );
        }
    }

    private static boolean has( final String[] args, final String flag ) {
        for ( final String arg : args )
            if ( flag.equals( arg ) )
                return true;
        return false;
    }

    /** @param player one player, {@code @Terran} / {@code @Protoss} for the player of that race, or null for the T/P player */
    private static void dump( final Path replay, final String player, final String league, final String matchup, final String role,
            final boolean playersOnly, final ReflectiveScelightRepParserEngine engine, final LarvaReplayAnalyzer analyzer, final PrintStream out ) {
        final String file = String.valueOf( replay.getFileName() );
        try {
            final IRepProcessor repProc = engine.parseAndWrapReplay( replay );
            if ( repProc == null ) {
                out.println( "# no parse " + file );
                return;
            }
            final LarvaAnalysisReport report = analyzer.analyze( repProc, true );
            boolean any = false;
            for ( final Map.Entry< String, TerranProtossPlayerAnalysis > entry : report.getTerranProtossByPlayerName().entrySet() ) {
                if ( !matches( player, entry.getKey(), entry.getValue() ) )
                    continue;
                any = true;
                for ( final String line : lines( file, league, matchup, role, entry.getKey(), report.getReplayLengthLoops(), entry.getValue(),
                        playersOnly ) )
                    out.println( line );
            }
            if ( !any )
                out.println( "# no T/P analysis for " + ( player == null ? "any player" : player ) + " in " + file );
        } catch ( final RuntimeException e ) {
            out.println( "# ERROR " + file + ": " + e );
        }
    }

    private static boolean matches( final String wanted, final String name, final TerranProtossPlayerAnalysis analysis ) {
        if ( wanted == null )
            return true;
        if ( wanted.startsWith( "@" ) )
            return wanted.substring( 1 ).equalsIgnoreCase( analysis.getRace().name() );
        return wanted.equals( name );
    }

    /** @return the player line, its uptime and skill lines, then the lives, add-ons, casts, production intervals and warp gate cooldowns */
    static List< String > lines( final String file, final String league, final String matchup, final String role, final String player,
            final int replayLoops, final TerranProtossPlayerAnalysis analysis, final boolean playersOnly ) {
        final List< String > lines = new ArrayList<>();
        final String name = player.replace( ",", " " );
        final PlayerStructures structures = analysis.getStructures();
        final PlayerEnergyAnalysis energy = analysis.getEnergy();
        final ProductionIntervalBuilder.Result intervals = analysis.getIntervals();
        final WarpGateModel.Result warpGates = analysis.getWarpGates();
        lines.add( "player," + file + ',' + league + ',' + matchup + ',' + role + ',' + name + ',' + analysis.getRace() + ',' + replayLoops + ','
                + structures.getLives().size() + ',' + structures.getAttachments().size() + ',' + structures.getUnpairedAddonCount() + ','
                + energy.getTownhalls().size() + ',' + energy.getCasts().size() + ',' + energy.getCounts().getUnaffordable() + ','
                + energy.getCounts().getUnknownSpells() + ',' + energy.getCounts().getMulesWithoutCaster() + ',' + energy.getCounts().getMulesReassigned()
                + ',' + energy.getConflictCount() + ','
                + energy.getCastsKnownUntilLoop() + ',' + energy.isDecodingStoppedEarly() + ',' + ids( energy.getCounts().getUnknownSpellIds() ) + ','
                + intervals.all().size() + ',' + intervals.getConflictCount() + ',' + intervals.getWithoutStructure() + ',' + analysis.isTrainTimesMeasured()
                + ',' + ids( intervals.getUnknownTrainTimes() ) + ',' + analysis.getBaseBuild() + ',' + warpGates.getWarpInCount() + ','
                + warpGates.getConflictCount() + ',' + warpGates.getWithoutCommand() + ',' + warpGates.getWithoutWarpGate() + ','
                + ids( warpGates.getUnknownCooldowns() ) + ',' + warpGates.getOutsideSelection() + ',' + analysis.getEndLoop() );
        addUptimeLines( lines, file, name, analysis.getProduction() );
        addSkillLines( lines, file, name, analysis.getSkillMetrics() );
        if ( playersOnly )
            return lines;
        for ( final StructureLife life : structures.getLives() )
            lines.add( "life," + file + ',' + name + ',' + life.getTag() + ',' + life.getGroup() + ',' + life.getStartType() + ',' + life.getEndType() + ','
                    + life.getStart() + ',' + life.getEnd() + ',' + life.getEndReason() + ',' + spans( life.getSpans() ) );
        for ( final AddonAttachment addon : structures.getAttachments() )
            lines.add( "addon," + file + ',' + name + ',' + addon.getAddonTag() + ',' + addon.getBuildingTag() + ',' + addon.getKind() + ','
                    + addon.getPairing() + ',' + addon.getStart() + ',' + addon.getReadyLoop() + ',' + addon.getEnd() + ',' + addon.getEndReason() );
        for ( final TownhallCast cast : energy.getCasts() )
            lines.add( "cast," + file + ',' + name + ',' + cast.getAbility() + ',' + cast.getLoop() + ',' + cast.getCasterTag() + ',' + cast.isExact() + ','
                    + String.format( Locale.ROOT, "%.2f", Double.valueOf( cast.getEnergyBefore() ) ) + ','
                    + ( cast.getTargetTag() == null ? "" : cast.getTargetTag().toString() ) );
        for ( final ProductionInterval interval : intervals.all() )
            lines.add( "interval," + file + ',' + name + ',' + interval.getStructureTag() + ',' + interval.getSlot() + ',' + interval.getUnitType() + ','
                    + interval.getStart() + ',' + interval.getEnd() + ',' + interval.getChronoLoops() + ',' + interval.isConflict() );
        for ( final WarpGateCooldown cooldown : warpGates.all() )
            lines.add( "warp," + file + ',' + name + ',' + cooldown.getWarpGateTag() + ',' + cooldown.getUnitType() + ',' + cooldown.getStart() + ','
                    + cooldown.getEnd() + ',' + cooldown.getChronoLoops() + ',' + cooldown.isConflict() + ',' + cooldown.isFromSelection() );
        return lines;
    }

    /** The uptime loop sums per phase, from 0:00 to 6:00 and 7:00, and over the game. */
    private static void addUptimeLines( final List< String > lines, final String file, final String name, final PlayerProductionAnalysis production ) {
        for ( final Map.Entry< LarvaGamePhase, PhaseUptime > entry : production.getPhases().entrySet() )
            lines.add( uptimeLine( file, name, entry.getKey().name(), entry.getValue() ) );
        for ( final int seconds : MILESTONE_WINDOW_SECONDS )
            lines.add( uptimeLine( file, name, "TO" + seconds / 60 + "MIN", production.window( 0, LarvaGameClock.secondsToLoops( seconds ) ) ) );
        lines.add( uptimeLine( file, name, "GAME", production.getGame() ) );
    }

    private static void addSkillLines( final List< String > lines, final String file, final String name, final PlayerSkillMetrics skill ) {
        for ( final Map.Entry< String, WindowSkillMetrics > entry : skill.getWindows().entrySet() )
            lines.add( skillLine( file, name, entry.getKey(), entry.getValue() ) );
        final StringBuilder game = new StringBuilder( "skillgame," + file + ',' + name );
        game.append( ',' ).append( number( skill.getTownhallUptimeTo6Min() ) ).append( ',' ).append( number( skill.getArmyUptimeGame() ) );
        game.append( ',' ).append( skill.getThirdTownhallLoop() == null ? "" : skill.getThirdTownhallLoop().toString() );
        game.append( ',' ).append( skill.getTownhallsAt6Min() );
        for ( int i = 0; i < PlayerSkillMetrics.ARMY_SUPPLY_MINUTES.length; i++ )
            game.append( ',' ).append( skill.getArmySupply( i ) == null ? "" : SupplyUnits.format( skill.getArmySupply( i ).intValue() ) );
        game.append( ',' ).append( skill.getResearch().getIntervals().size() ).append( ',' ).append( skill.getResearch().getConflictCount() );
        game.append( ',' ).append( skill.getResearch().getWithoutStructure() ).append( ',' ).append( ids( skill.getResearch().getUnknownTimes() ) );
        game.append( ',' ).append( skill.getCapacity() == null ? "" : ids( skill.getCapacity().getUnknownCosts() ) );
        lines.add( game.toString() );
    }

    private static String skillLine( final String file, final String name, final String window, final WindowSkillMetrics m ) {
        final StringBuilder line = new StringBuilder( "skill," + file + ',' + name + ',' + window + ',' + m.getFrom() + ',' + m.getTo() );
        for ( int i = 0; i < WindowSkillMetrics.PAUSE_SECONDS.length; i++ )
            line.append( ',' ).append( m.getPauseCount( i ) ).append( ',' ).append( m.getPauseLoops( i ) );
        final ChronoUse chrono = m.getChrono();
        if ( chrono == null )
            line.append( ",,,,,,," );
        else
            line.append( ',' ).append( chrono.getBoostedLoops() ).append( ',' ).append( chrono.getWorkerLoops() ).append( ',' ).append( chrono.getArmyLoops() )
                    .append( ',' ).append( chrono.getResearchLoops() ).append( ',' ).append( chrono.getIdleLoops() ).append( ',' )
                    .append( number( chrono.getEfficiency() ) ).append( ',' ).append( number( chrono.getEfficiencyWithoutResearch() ) );
        for ( final Double value : new Double[] { m.getEnergyWaitLoops(), m.getMainAbilityWaitLoops(), m.getMainAbilityShare(), m.getCapacity(),
                m.getCapacityArmyOnly(), m.getIncome(), m.getIncomePerMinute(), m.getUnspent(), m.getSpendingQuotient() } )
            line.append( ',' ).append( number( value ) );
        final StringBuilder groups = new StringBuilder();
        for ( final Map.Entry< ProductionGroup, Double > entry : m.getGroupAllIdle().entrySet() )
            groups.append( groups.length() == 0 ? "" : ";" ).append( entry.getKey() ).append( '=' ).append( number( entry.getValue() ) );
        line.append( ',' ).append( groups ).append( ',' ).append( number( m.getEnergyMissed() ) );
        return line.append( ',' ).append( m.getEnergyMissed() == null ? "" : String.valueOf( m.getTownhallLoops() ) ).toString();
    }

    private static String number( final Double value ) {
        return value == null ? "" : String.format( Locale.ROOT, "%.4f", value );
    }

    private static String uptimeLine( final String file, final String name, final String window, final PhaseUptime uptime ) {
        return "uptime," + file + ',' + name + ',' + window + ',' + uptime.getFrom() + ',' + uptime.getTo() + ',' + uptime.getWorkerBusyLoops() + ','
                + uptime.getWorkerAvailableLoops() + ',' + uptime.getArmyBusyLoops() + ',' + uptime.getArmyAvailableLoops() + ','
                + uptime.getReactorBusyLoops() + ',' + uptime.getReactorAvailableLoops() + ',' + uptime.getGroupAllIdleLoops() + ','
                + uptime.getGroupAvailableLoops() + ',' + uptime.getArmyGapSumLoops() + ',' + uptime.getArmyGapCount();
    }

    private static String ids( final Map< String, Integer > counts ) {
        final StringBuilder text = new StringBuilder();
        for ( final Map.Entry< String, Integer > entry : counts.entrySet() )
            text.append( text.length() == 0 ? "" : ";" ).append( entry.getKey() ).append( '=' ).append( entry.getValue() );
        return text.toString();
    }

    private static String spans( final List< StructureSpan > spans ) {
        final StringBuilder text = new StringBuilder();
        for ( final StructureSpan span : spans )
            text.append( text.length() == 0 ? "" : ";" ).append( span.getKind() ).append( '@' ).append( span.getStart() ).append( '-' ).append( span.getEnd() );
        return text.toString();
    }
}
