package io.github.minetonight.larvasecondslostextmod;

import io.github.minetonight.larvasecondslostextmod.archon.ArchonAwareParserEngine;
import io.github.minetonight.larvasecondslostextmod.archon.ArchonTeamPlayer;
import io.github.minetonight.larvasecondslostextmod.energy.TownhallAbility;
import io.github.minetonight.larvasecondslostextmod.production.ResearchIntervals;
import io.github.minetonight.larvasecondslostextmod.production.TerranProtossPlayerAnalysis;
import io.github.minetonight.larvasecondslostextmod.supply.PlayerSupplyAnalysis;

import hu.scelightapi.sc2.rep.repproc.IRepProcessor;
import hu.scelightapi.sc2.rep.repproc.IUser;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Dev-only dump of archon games read through {@link ArchonAwareParserEngine} (Epic 37, S06) for the golden ({@code ant TEST_GOLDEN_ARCHON}):
 * what each player of the game did, whichever partner did it.
 *
 * <pre>
 * java ... io.github.minetonight.larvasecondslostextmod.LarvaArchonDumpCli [--scelight-app-dir &lt;path&gt;] --replays &lt;file or folder&gt;...
 * </pre>
 *
 * <p>Every replay sorted by file name, a line per player of the game. File names, player ids and loops only: no player names.</p>
 */
public final class LarvaArchonDumpCli {

    /** The counts a player of the other races has no use for are empty. */
    static final String PLAYER_HEADER = "#player,file,playerId,race,people,opponentRace,end,mmr,hatcheries,injects,casts,trained,warpIns,"
            + "research,supplyBlocks";

    private LarvaArchonDumpCli() {
    }

    /** CLI main entry point. */
    public static void main( final String[] args ) {
        try {
            final String appDir = LarvaSupplyBlockDumpCli.optional( args, "--scelight-app-dir" );
            final PrintStream out = new PrintStream( new FileOutputStream( FileDescriptor.out ), true, "UTF-8" );
            System.setOut( System.err );
            new StandaloneScelightBootstrap().ensureInitialized( appDir == null ? null : Paths.get( appDir ) );
            final ArchonAwareParserEngine engine = new ArchonAwareParserEngine( new ReflectiveScelightRepParserEngine() );
            final LarvaReplayAnalyzer analyzer = new LarvaReplayAnalyzer( new ReflectiveScelightFactory().createFactory() );
            out.println( PLAYER_HEADER );
            for ( final Path replay : LarvaSupplyBlockDumpCli.replays( args ) )
                dump( replay, engine, analyzer, out );
            System.exit( 0 );
        } catch ( final Exception e ) {
            System.err.println( "ERROR: " + e );
            System.exit( 1 );
        }
    }

    private static void dump( final Path replay, final ArchonAwareParserEngine engine, final LarvaReplayAnalyzer analyzer, final PrintStream out ) {
        final String file = String.valueOf( replay.getFileName() );
        try {
            final IRepProcessor repProc = engine.parseAndWrapReplay( replay );
            if ( repProc == null ) {
                out.println( "# no parse " + file );
                return;
            }
            final LarvaAnalysisReport report = analyzer.analyze( repProc, true );
            final IUser[] users = repProc.getUsersByPlayerId();
            for ( int playerId = 0; playerId < users.length; playerId++ )
                if ( users[ playerId ] != null )
                    out.println( line( file, playerId, users, report ) );
        } catch ( final RuntimeException e ) {
            out.println( "# ERROR " + file + ": " + e );
        }
    }

    private static String line( final String file, final int playerId, final IUser[] users, final LarvaAnalysisReport report ) {
        final IUser user = users[ playerId ];
        final String name = user.getName();
        final LarvaRace race = report.getRaceByPlayerName().get( name );
        final TerranProtossPlayerAnalysis terranProtoss = report.getTerranProtossByPlayerName().get( name );
        final PlayerSupplyAnalysis supply = terranProtoss == null ? report.getSupplyAnalysisByPlayerName().get( name ) : terranProtoss.getSupply();
        final ResearchIntervals.Result research = terranProtoss == null ? report.getZergResearchByPlayerName().get( name )
                : terranProtoss.getSkillMetrics().getResearch();
        final LarvaPlayerMmr mmr = report.getPlayerMmr( name );
        final StringBuilder sb = new StringBuilder( "player," ).append( file ).append( ',' ).append( playerId ).append( ',' ).append( race );
        sb.append( ',' ).append( user.getPlayer() instanceof ArchonTeamPlayer ? ( (ArchonTeamPlayer) user.getPlayer() ).getPartners().size() : 1 );
        sb.append( ',' ).append( opponentRace( playerId, users, report ) );
        sb.append( ',' ).append( terranProtoss == null ? report.getReplayLengthLoops() : terranProtoss.getEndLoop() );
        sb.append( ',' ).append( mmr == null ? "" : String.valueOf( Math.round( mmr.getEuropeMmr() ) ) );
        sb.append( ',' ).append( race == LarvaRace.ZERG ? hatcheriesAndInjects( name, report ) : "," );
        sb.append( ',' ).append( terranProtoss == null ? "" : casts( terranProtoss ) );
        sb.append( ',' ).append( terranProtoss == null ? "" : String.valueOf( terranProtoss.getIntervals().all().size() ) );
        sb.append( ',' ).append( terranProtoss == null ? "" : String.valueOf( terranProtoss.getWarpGates().getWarpInCount() ) );
        sb.append( ',' ).append( research == null ? "" : String.valueOf( research.getIntervals().size() ) );
        return sb.append( ',' ).append( supply == null ? "" : String.valueOf( supply.getBlockCount() ) ).toString();
    }

    private static LarvaRace opponentRace( final int playerId, final IUser[] users, final LarvaAnalysisReport report ) {
        LarvaRace race = null;
        for ( int other = 0; other < users.length; other++ )
            if ( other != playerId && users[ other ] != null )
                race = race == null ? report.getRaceByPlayerName().get( users[ other ].getName() ) : LarvaRace.OTHER;
        return race;
    }

    private static String hatcheriesAndInjects( final String name, final LarvaAnalysisReport report ) {
        int hatcheries = 0;
        for ( final HatcheryLarvaTimeline timeline : report.getTimelineList() )
            if ( name.equals( timeline.getPlayerName() ) )
                hatcheries++;
        int injects = 0;
        for ( final HatcheryInjectTimeline timeline : report.getInjectTimelineList() )
            if ( name.equals( timeline.getPlayerName() ) )
                injects += timeline.getRawInjectCommandCount();
        return hatcheries + "," + injects;
    }

    /** @return {@code CHRONO_BOOST=45}, {@code MULE=12;SCAN=3}: the abilities cast at least once */
    private static String casts( final TerranProtossPlayerAnalysis analysis ) {
        final StringBuilder sb = new StringBuilder();
        for ( final TownhallAbility ability : TownhallAbility.values() ) {
            final int count = analysis.getEnergy().getCasts( ability ).size();
            if ( count > 0 )
                sb.append( sb.length() == 0 ? "" : ";" ).append( ability ).append( '=' ).append( count );
        }
        return sb.toString();
    }
}
