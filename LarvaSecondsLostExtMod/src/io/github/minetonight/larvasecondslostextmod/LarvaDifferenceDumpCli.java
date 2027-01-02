package io.github.minetonight.larvasecondslostextmod;

import io.github.minetonight.larvasecondslostextmod.difference.DifferenceKind;
import io.github.minetonight.larvasecondslostextmod.difference.DifferenceLane;
import io.github.minetonight.larvasecondslostextmod.difference.DifferenceLaneBuilder;
import io.github.minetonight.larvasecondslostextmod.difference.GameStateSample;
import hu.scelightapi.sc2.rep.repproc.IRepProcessor;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Dev-only dump of the supply, army value and army losses difference lanes (Epic 36, S04) for the golden
 * ({@code ant TEST_GOLDEN_DIFFERENCE}).
 *
 * <pre>
 * java ... io.github.minetonight.larvasecondslostextmod.LarvaDifferenceDumpCli [--scelight-app-dir &lt;path&gt;] --replays &lt;file or folder&gt;...
 * </pre>
 *
 * <p>Every replay sorted by file name; for a 1v1 a {@code pair} line per player and the {@code segment} lines of the player's lanes,
 * otherwise a {@code #} line. File names only, loops only.</p>
 */
public final class LarvaDifferenceDumpCli {

    /** The block's player, the opponent the lanes compare against, and the army both have lost by their last samples. */
    static final String PAIR_HEADER = "#pair,file,player,opponent,lost,opponentLost";

    /** A lane's segments: loops, the shade, the windows in it, the lowest and highest gap (player minus opponent; supply in supply). */
    static final String SEGMENT_HEADER = "#segment,file,player,kind,start,end,step,windows,minGap,maxGap";

    private LarvaDifferenceDumpCli() {
    }

    /** CLI main entry point. */
    public static void main( final String[] args ) {
        try {
            final String appDir = LarvaSupplyBlockDumpCli.optional( args, "--scelight-app-dir" );
            final PrintStream out = new PrintStream( new FileOutputStream( FileDescriptor.out ), true, "UTF-8" );
            System.setOut( System.err );
            new StandaloneScelightBootstrap().ensureInitialized( appDir == null ? null : Paths.get( appDir ) );
            final ReflectiveScelightRepParserEngine engine = new ReflectiveScelightRepParserEngine();
            final LarvaReplayAnalyzer analyzer = new LarvaReplayAnalyzer( new ReflectiveScelightFactory().createFactory() );
            out.println( PAIR_HEADER );
            out.println( SEGMENT_HEADER );
            for ( final Path replay : LarvaSupplyBlockDumpCli.replays( args ) )
                dump( replay, engine, analyzer, out );
            System.exit( 0 );
        } catch ( final Exception e ) {
            System.err.println( "ERROR: " + e );
            System.exit( 1 );
        }
    }

    private static void dump( final Path replay, final ReflectiveScelightRepParserEngine engine, final LarvaReplayAnalyzer analyzer,
            final PrintStream out ) {
        final String file = String.valueOf( replay.getFileName() );
        try {
            final IRepProcessor repProc = engine.parseAndWrapReplay( replay );
            if ( repProc == null ) {
                out.println( "# no parse " + file );
                return;
            }
            final Map< String, List< LarvaPlayerResourceSnapshot > > snapshots = analyzer.analyze( repProc, true ).getResourceSnapshotsByPlayerName();
            final Map< String, LarvaDifferenceLanesModel > models = LarvaDifferenceLanesModelBuilder.build( snapshots );
            if ( models.isEmpty() ) {
                out.println( "# not a 1v1 " + file + " (" + snapshots.size() + " players with samples)" );
                return;
            }
            for ( final LarvaDifferenceLanesModel model : models.values() )
                for ( final String line : lines( file, model.playerName, GameStateSample.fromSnapshots( snapshots.get( model.playerName ) ),
                        model.opponentName, GameStateSample.fromSnapshots( snapshots.get( model.opponentName ) ) ) )
                    out.println( line );
        } catch ( final RuntimeException e ) {
            out.println( "# ERROR " + file + ": " + e );
        }
    }

    /** @return the {@code pair} line, then the {@code segment} lines of the lanes in paint order */
    static List< String > lines( final String file, final String player, final List< GameStateSample > own, final String opponent,
            final List< GameStateSample > opponentSamples ) {
        final List< String > lines = new ArrayList<>();
        final String name = player.replace( ",", " " );
        lines.add( "pair," + file + ',' + name + ',' + opponent.replace( ",", " " ) + ',' + own.get( own.size() - 1 ).getArmyLost() + ','
                + opponentSamples.get( opponentSamples.size() - 1 ).getArmyLost() );
        for ( final DifferenceKind kind : LarvaDifferenceLanesModelBuilder.KINDS )
            for ( final DifferenceLane.Segment segment : DifferenceLaneBuilder.build( kind, own, opponentSamples ).getSegments() ) {
                int min = Integer.MAX_VALUE;
                int max = Integer.MIN_VALUE;
                for ( final DifferenceLane.Window window : segment.getWindows() ) {
                    min = Math.min( min, window.getGap() );
                    max = Math.max( max, window.getGap() );
                }
                lines.add( "segment," + file + ',' + name + ',' + kind.name() + ',' + segment.getStartLoop() + ',' + segment.getEndLoop() + ','
                        + segment.getStep() + ',' + segment.getWindows().size() + ',' + gap( kind, min ) + ',' + gap( kind, max ) );
            }
        return lines;
    }

    private static String gap( final DifferenceKind kind, final int gap ) {
        return kind == DifferenceKind.SUPPLY ? LarvaDifferenceLanesModelBuilder.signedSupply( gap ) : String.valueOf( gap );
    }
}
