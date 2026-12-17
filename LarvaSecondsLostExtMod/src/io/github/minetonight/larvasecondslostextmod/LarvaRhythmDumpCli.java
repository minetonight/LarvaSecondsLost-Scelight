package io.github.minetonight.larvasecondslostextmod;

import io.github.minetonight.larvasecondslostextmod.rhythm.PlayerRhythmAnalysis;
import io.github.minetonight.larvasecondslostextmod.rhythm.RhythmPhaseStats;
import io.github.minetonight.larvasecondslostextmod.rhythm.RoundSnapshot;
import io.github.minetonight.larvasecondslostextmod.rhythm.SpendingGap;
import io.github.minetonight.larvasecondslostextmod.rhythm.SpendingRound;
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
 * Dev-only dump of the spending rhythm (Epic 22, S06): the corpus check and the golden ({@code ant TEST_GOLDEN_RHYTHM}).
 *
 * <pre>
 * java ... io.github.minetonight.larvasecondslostextmod.LarvaRhythmDumpCli --list &lt;tsv&gt; [--summary] [--scelight-app-dir &lt;path&gt;]
 * java ... io.github.minetonight.larvasecondslostextmod.LarvaRhythmDumpCli --replays &lt;file or folder&gt;... [--summary] [--scelight-app-dir &lt;path&gt;]
 * </pre>
 *
 * <p>{@code --list}: the milestone list format ({@code replay<TAB>player<TAB>cohort<TAB>matchup[<TAB>role]}). {@code --replays}: every
 * player with a rhythm analysis, sorted by file name. Output: a {@code player,...} line per player and phase, then (unless
 * {@code --summary}) a {@code round,...} line per round and a {@code gap,...} line per gap, as the {@code #} header lines describe; file
 * names only, loops only.</p>
 */
public final class LarvaRhythmDumpCli {

    static final String PLAYER_HEADER = "#player,file,cohort,matchup,role,player,phase,rounds,keptGaps,keptGapLoops,allGaps,allGapLoops,"
            + "allGapMedianLoops,subtractedGapLoops,waitedLarva,waitLoops,waitMedianLoops,waitedOver5s,waitedOver10s,waitedOver15s,unusedLarva,"
            + "eggStartsWithoutBirth,otherEnds";

    static final String ROUND_HEADER = "#round,file,player,startLoop,endLoop,eggs,larvaLeft,couldSpend,snapshotLoop,hatched,killedEggs,unhatchedEggs";

    static final String GAP_HEADER = "#gap,file,player,phase,startLoop,length,noLarva,supply,unusable,reason";

    private LarvaRhythmDumpCli() {
    }

    /** CLI main entry point. */
    public static void main( final String[] args ) {
        try {
            final String appDir = LarvaSupplyBlockDumpCli.optional( args, "--scelight-app-dir" );
            final boolean summary = contains( args, "--summary" );
            final PrintStream out = new PrintStream( new FileOutputStream( FileDescriptor.out ), true, "UTF-8" );
            System.setOut( System.err );
            new StandaloneScelightBootstrap().ensureInitialized( appDir == null ? null : Paths.get( appDir ) );
            final ReflectiveScelightRepParserEngine engine = new ReflectiveScelightRepParserEngine();
            final LarvaReplayAnalyzer analyzer = new LarvaReplayAnalyzer( new ReflectiveScelightFactory().createFactory() );
            out.println( PLAYER_HEADER );
            if ( !summary ) {
                out.println( ROUND_HEADER );
                out.println( GAP_HEADER );
            }
            final String list = LarvaSupplyBlockDumpCli.optional( args, "--list" );
            if ( list != null ) {
                for ( final String line : Files.readAllLines( Paths.get( list ).toAbsolutePath(), StandardCharsets.UTF_8 ) ) {
                    final String[] parts = line.split( "\t" );
                    if ( line.trim().length() == 0 || line.startsWith( "#" ) || parts.length < 4 )
                        continue;
                    final String role = parts.length > 4 && parts[ 4 ].trim().length() > 0 ? parts[ 4 ].trim() : LarvaMilestoneDumpCli.PRIMARY;
                    dump( Paths.get( LarvaAnalysisCheckCli.expand( parts[ 0 ], System.getenv() ) ), parts[ 1 ], parts[ 2 ], parts[ 3 ], role, summary,
                            engine, analyzer, out );
                }
            } else
                for ( final Path replay : LarvaSupplyBlockDumpCli.replays( args ) )
                    dump( replay, null, "-", "-", "-", summary, engine, analyzer, out );
            System.exit( 0 );
        } catch ( final Exception e ) {
            System.err.println( "ERROR: " + e );
            System.exit( 1 );
        }
    }

    private static boolean contains( final String[] args, final String flag ) {
        for ( final String arg : args )
            if ( flag.equals( arg ) )
                return true;
        return false;
    }

    /** @param player one player, or null for every player with a rhythm analysis */
    private static void dump( final Path replay, final String player, final String cohort, final String matchup, final String role,
            final boolean summary, final ReflectiveScelightRepParserEngine engine, final LarvaReplayAnalyzer analyzer, final PrintStream out ) {
        final String file = String.valueOf( replay.getFileName() );
        try {
            final IRepProcessor repProc = engine.parseAndWrapReplay( replay );
            if ( repProc == null ) {
                out.println( "# no parse " + file );
                return;
            }
            final LarvaAnalysisReport report = analyzer.analyze( repProc, true );
            boolean any = false;
            for ( final Map.Entry< String, PlayerRhythmAnalysis > entry : report.getRhythmAnalysisByPlayerName().entrySet() ) {
                if ( player != null && !player.equals( entry.getKey() ) )
                    continue;
                any = true;
                for ( final String line : lines( file, cohort, matchup, role, entry.getKey(), entry.getValue(), summary ) )
                    out.println( line );
            }
            if ( !any )
                out.println( "# no rhythm for " + ( player == null ? "any player" : player ) + " in " + file );
        } catch ( final RuntimeException e ) {
            out.println( "# ERROR " + file + ": " + e );
        }
    }

    /** @return the player lines (one per phase), then, unless {@code summary}, one line per round and one per gap */
    static List< String > lines( final String file, final String cohort, final String matchup, final String role, final String player,
            final PlayerRhythmAnalysis analysis, final boolean summary ) {
        final List< String > lines = new ArrayList<>();
        final String name = player.replace( ",", " " );
        for ( final RhythmPhaseStats stats : analysis.getStatsByPhase().values() )
            lines.add( "player," + file + ',' + cohort + ',' + matchup + ',' + role + ',' + name + ',' + stats.getPhase() + ',' + stats.getRounds() + ','
                    + stats.getKeptGaps() + ',' + stats.getKeptGapLoops() + ',' + stats.getAllGaps() + ',' + stats.getAllGapLoops() + ','
                    + half( stats.getAllGapMedianLoops() ) + ',' + stats.getSubtractedGapLoops() + ',' + stats.getWaitedLarva() + ','
                    + stats.getWaitLoops() + ',' + half( stats.getWaitMedianLoops() ) + ',' + stats.getWaitedOver( 0 ) + ',' + stats.getWaitedOver( 1 )
                    + ',' + stats.getWaitedOver( 2 ) + ',' + stats.getUnusedLarva() + ',' + analysis.getEggStartsWithoutBirth() + ','
                    + analysis.getOtherEnds() );
        if ( summary )
            return lines;
        for ( int i = 0; i < analysis.getRounds().size(); i++ ) {
            final SpendingRound round = analysis.getRounds().get( i );
            final RoundSnapshot snap = analysis.getSnapshots().get( i );
            final StringBuilder hatched = new StringBuilder();
            for ( final Map.Entry< String, Integer > type : snap.getHatchedTypeCounts().entrySet() )
                hatched.append( hatched.length() == 0 ? "" : ";" ).append( type.getKey() ).append( '=' ).append( type.getValue() );
            lines.add( "round," + file + ',' + name + ',' + round.getStartLoop() + ',' + round.getEndLoop() + ',' + round.getEggCount() + ','
                    + snap.getLarvaLeft() + ',' + snap.isCouldSpend() + ',' + ( snap.getSnapshot() == null ? "" : String.valueOf( snap.getSnapshot().getLoop() ) )
                    + ',' + hatched + ',' + snap.getKilledEggs() + ',' + snap.getUnhatchedEggs() );
        }
        for ( final SpendingGap gap : analysis.getGaps() )
            lines.add( "gap," + file + ',' + name + ',' + gap.getPhase() + ',' + gap.getStartLoop() + ',' + gap.getLengthLoops() + ','
                    + gap.getNoLarvaLoops() + ',' + gap.getSupplyLoops() + ',' + gap.getUnusableLoops() + ',' + gap.getReason() );
        return lines;
    }

    /** @return a median in loops: an integer, or {@code n.5}; {@code -1} stays {@code -1} */
    static String half( final double loops ) {
        return loops == Math.floor( loops ) ? String.valueOf( (long) loops ) : String.valueOf( loops );
    }
}
