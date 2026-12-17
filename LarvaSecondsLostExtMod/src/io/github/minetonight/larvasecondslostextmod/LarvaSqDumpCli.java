package io.github.minetonight.larvasecondslostextmod;

import io.github.minetonight.larvasecondslostextmod.resources.ResourceKind;
import io.github.minetonight.larvasecondslostextmod.resources.ResourceLane;
import io.github.minetonight.larvasecondslostextmod.resources.ResourceLaneBuilder;
import io.github.minetonight.larvasecondslostextmod.resources.ResourceSample;
import io.github.minetonight.larvasecondslostextmod.resources.SpendingQuotient;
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
import java.util.Map;

/**
 * Dev-only dump of the spending quotients and resource lanes (Epic 24, S08): the SQ bands ({@code ant SQ_BANDS}) and the golden
 * ({@code ant TEST_GOLDEN_RESOURCES}).
 *
 * <pre>
 * java ... io.github.minetonight.larvasecondslostextmod.LarvaSqDumpCli [--segments] [--check-scelight] [--scelight-app-dir &lt;path&gt;] --list &lt;tsv&gt;
 * java ... io.github.minetonight.larvasecondslostextmod.LarvaSqDumpCli [--segments] [--check-scelight] [--scelight-app-dir &lt;path&gt;] --replays &lt;file or folder&gt;...
 * </pre>
 *
 * <p>{@code --list}: the milestone list or the T/P list ({@code replay<TAB>player<TAB>league<TAB>matchup[<TAB>role…]}); a player
 * {@code @Zerg}, {@code @Terran} or {@code @Protoss} is the replay's player of that race. {@code --replays}: every player of every
 * replay, sorted by file name. Output on stdout: the line kinds the {@code #} header lines describe; file names only, loops only, the
 * bucket of the player's matchup as the module ranks it. {@code --check-scelight}: a last line with the players whose SQ differs from
 * Scelight's ({@code IUser.getSq()}); exit code {@value #MISMATCH_EXIT} when any does.</p>
 */
public final class LarvaSqDumpCli {

    /** U, I and the SQ of each kind (3.5), then Scelight's SQ of the same player. */
    static final String SQ_HEADER = "#sq,file,league,matchup,role,player,race,bucket,replayLoops,lastCmdLoop,samples,uTotal,iTotal,sqTotal,"
            + "uMinerals,iMinerals,sqMinerals,uGas,iGas,sqGas,scelightSq";

    /** The lane labels as the page shows them, ranking included. */
    static final String LABEL_HEADER = "#label,file,player,kind,text";

    /** The heat map's segments (with {@code --segments}): loops, the level, the highest bank in the segment. */
    static final String SEGMENT_HEADER = "#segment,file,player,kind,start,end,level,highest";

    /** Exit code of {@code --check-scelight} when an SQ differs from Scelight's. */
    static final int MISMATCH_EXIT = 3;

    private LarvaSqDumpCli() {
    }

    /** Players dumped and SQ mismatches. */
    private static final class Tally {

        int players;

        int mismatches;
    }

    /** CLI main entry point. */
    public static void main( final String[] args ) {
        try {
            final String appDir = LarvaSupplyBlockDumpCli.optional( args, "--scelight-app-dir" );
            final boolean segments = has( args, "--segments" );
            final boolean check = has( args, "--check-scelight" );
            final PrintStream out = new PrintStream( new FileOutputStream( FileDescriptor.out ), true, "UTF-8" );
            System.setOut( System.err );
            new StandaloneScelightBootstrap().ensureInitialized( appDir == null ? null : Paths.get( appDir ) );
            final ReflectiveScelightRepParserEngine engine = new ReflectiveScelightRepParserEngine();
            final LarvaReplayAnalyzer analyzer = new LarvaReplayAnalyzer( new ReflectiveScelightFactory().createFactory() );
            out.println( SQ_HEADER );
            out.println( LABEL_HEADER );
            if ( segments )
                out.println( SEGMENT_HEADER );
            final Tally tally = new Tally();
            final String list = LarvaSupplyBlockDumpCli.optional( args, "--list" );
            if ( list != null ) {
                for ( final String line : Files.readAllLines( Paths.get( list ).toAbsolutePath(), StandardCharsets.UTF_8 ) ) {
                    final String[] parts = line.split( "\t" );
                    if ( line.trim().length() == 0 || line.startsWith( "#" ) || parts.length < 4 )
                        continue;
                    final String role = parts.length > 4 && parts[ 4 ].trim().length() > 0 ? parts[ 4 ].trim() : LarvaMilestoneDumpCli.PRIMARY;
                    dump( Paths.get( LarvaAnalysisCheckCli.expand( parts[ 0 ], System.getenv() ) ), parts[ 1 ], parts[ 2 ], parts[ 3 ], role, segments,
                            engine, analyzer, out, tally );
                }
            } else
                for ( final Path replay : LarvaSupplyBlockDumpCli.replays( args ) )
                    dump( replay, null, "-", "-", "-", segments, engine, analyzer, out, tally );
            if ( check )
                out.println( "# scelight check: " + tally.players + " players, " + tally.mismatches + " SQ mismatches" );
            System.exit( check && tally.mismatches > 0 ? MISMATCH_EXIT : 0 );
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

    /** @param player one player, {@code @Race} for the replay's player of that race, or null for every player */
    private static void dump( final Path replay, final String player, final String league, final String matchup, final String role,
            final boolean segments, final ReflectiveScelightRepParserEngine engine, final LarvaReplayAnalyzer analyzer, final PrintStream out,
            final Tally tally ) {
        final String file = String.valueOf( replay.getFileName() );
        try {
            final IRepProcessor repProc = engine.parseAndWrapReplay( replay );
            if ( repProc == null ) {
                out.println( "# no parse " + file );
                return;
            }
            final LarvaAnalysisReport report = analyzer.analyze( repProc, true );
            final Map< String, LarvaResourceLanesModel > lanes = LarvaResourceLanesModelBuilder.build( report );
            boolean any = false;
            for ( final String name : report.getResourceSnapshotsByPlayerName().keySet() ) {
                final LarvaRace race = report.getRaceByPlayerName().get( name );
                if ( !matches( player, name, race ) )
                    continue;
                any = true;
                final SpendingQuotient sq = report.getSpendingQuotient( name );
                final Integer scelightSq = report.getScelightSq( name );
                final LarvaMatchupBucket bucket = LarvaResourceLanesModelBuilder.matchupOf( report, name );
                out.println( sqLine( file, league, matchup, role, name, race, bucket, report.getReplayLengthLoops(), report.getLastCommandLoop( name ), sq,
                        scelightSq ) );
                for ( final String line : labelLines( file, name, lanes.get( name ) ) )
                    out.println( line );
                if ( segments )
                    for ( final String line : segmentLines( file, name,
                            ResourceSample.fromSnapshots( report.getResourceSnapshotsByPlayerName().get( name ) ) ) )
                        out.println( line );
                tally.players++;
                if ( !matchesScelight( sq, scelightSq ) )
                    tally.mismatches++;
            }
            if ( !any )
                out.println( "# no player " + ( player == null ? "" : player ) + " in " + file );
        } catch ( final RuntimeException e ) {
            out.println( "# ERROR " + file + ": " + e );
        }
    }

    private static boolean matches( final String wanted, final String name, final LarvaRace race ) {
        if ( wanted == null )
            return true;
        if ( wanted.startsWith( "@" ) )
            return race != null && wanted.substring( 1 ).equalsIgnoreCase( race.name() );
        return wanted.equals( name );
    }

    /**
     * @return true if the total SQ equals Scelight's; a player without samples before the last command has no SQ, and Scelight keeps
     *         its default (0) there
     */
    static boolean matchesScelight( final SpendingQuotient sq, final Integer scelightSq ) {
        final Integer total = sq == null ? null : sq.get( ResourceKind.RESOURCES );
        if ( total == null )
            return scelightSq == null || scelightSq.intValue() == 0;
        return scelightSq != null && total.intValue() == scelightSq.intValue();
    }

    /** @return the {@code sq} line; empty columns for missing values, player names without commas */
    static String sqLine( final String file, final String league, final String matchup, final String role, final String player, final LarvaRace race,
            final LarvaMatchupBucket bucket, final int replayLoops, final int lastCmdLoop, final SpendingQuotient sq, final Integer scelightSq ) {
        final StringBuilder line = new StringBuilder( "sq," );
        line.append( file ).append( ',' ).append( league ).append( ',' ).append( matchup ).append( ',' ).append( role ).append( ',' )
                .append( player.replace( ",", " " ) ).append( ',' ).append( race == null ? "" : race.name() ).append( ',' )
                .append( bucket == null ? "" : bucket.name() ).append( ',' ).append( replayLoops ).append( ',' ).append( lastCmdLoop ).append( ',' )
                .append( sq == null ? 0 : sq.getSampleCount() );
        for ( final ResourceKind kind : ResourceKind.values() ) {
            final SpendingQuotient.Value value = sq == null ? null : sq.getValue( kind );
            line.append( ',' ).append( value == null ? "" : String.valueOf( value.getUnspent() ) );
            line.append( ',' ).append( value == null ? "" : String.valueOf( value.getIncome() ) );
            line.append( ',' ).append( value == null || value.getSq() == null ? "" : value.getSq().toString() );
        }
        return line.append( ',' ).append( scelightSq == null ? "" : scelightSq.toString() ).toString();
    }

    /** @return one {@code label} line per lane, none without lanes */
    static List< String > labelLines( final String file, final String player, final LarvaResourceLanesModel model ) {
        final List< String > lines = new ArrayList<>();
        if ( model == null )
            return lines;
        for ( final LarvaResourceLanesModel.Lane lane : model.lanes )
            lines.add( "label," + file + ',' + player.replace( ",", " " ) + ',' + lane.kind.name() + ',' + lane.labelText() );
        return lines;
    }

    /** @return the {@code segment} lines of the three lanes */
    static List< String > segmentLines( final String file, final String player, final List< ResourceSample > samples ) {
        final List< String > lines = new ArrayList<>();
        for ( final ResourceKind kind : ResourceKind.values() )
            for ( final ResourceLane.Segment segment : ResourceLaneBuilder.build( kind, samples ).getSegments() )
                lines.add( "segment," + file + ',' + player.replace( ",", " " ) + ',' + kind.name() + ',' + segment.getStartLoop() + ','
                        + segment.getEndLoop() + ',' + segment.getLevel().name() + ',' + segment.getHighest() );
        return lines;
    }
}
