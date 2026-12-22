package io.github.minetonight.larvasecondslostextmod;

import io.github.minetonight.larvasecondslostextmod.resources.IncomeDeltaLane;
import io.github.minetonight.larvasecondslostextmod.resources.IncomeDeltaLaneBuilder;
import io.github.minetonight.larvasecondslostextmod.resources.ResourceKind;
import io.github.minetonight.larvasecondslostextmod.resources.ResourceSample;
import hu.scelightapi.sc2.rep.repproc.IRepProcessor;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Dev-only dump of the income delta lanes (Epic 28, S04) for the golden ({@code ant TEST_GOLDEN_INCOME}).
 *
 * <pre>
 * java ... io.github.minetonight.larvasecondslostextmod.LarvaIncomeDeltaDumpCli [--scelight-app-dir &lt;path&gt;] --replays &lt;file or folder&gt;...
 * </pre>
 *
 * <p>Every replay sorted by file name; for a 1v1 a {@code pair} line per player and the {@code segment} lines of the player's two lanes,
 * otherwise a {@code #} line. File names only, loops only.</p>
 */
public final class LarvaIncomeDeltaDumpCli {

    /** The block's player and the opponent the lanes compare against. */
    static final String PAIR_HEADER = "#pair,file,player,opponent";

    /** A lane's segments: loops, the shade, the windows in it, the lowest and highest difference (player minus opponent, per minute). */
    static final String SEGMENT_HEADER = "#segment,file,player,kind,start,end,level,windows,minDelta,maxDelta";

    private LarvaIncomeDeltaDumpCli() {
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
            final Map< String, List< ResourceSample > > samples = new LinkedHashMap<>();
            for ( final Map.Entry< String, List< LarvaPlayerResourceSnapshot > > entry : analyzer.analyze( repProc, true )
                    .getResourceSnapshotsByPlayerName().entrySet() )
                samples.put( entry.getKey(), ResourceSample.fromSnapshots( entry.getValue() ) );
            final Map< String, LarvaIncomeDeltaLanesModel > models = LarvaIncomeDeltaLanesModelBuilder.build( samples );
            if ( models.isEmpty() ) {
                out.println( "# not a 1v1 " + file + " (" + samples.size() + " players with samples)" );
                return;
            }
            for ( final LarvaIncomeDeltaLanesModel model : models.values() )
                for ( final String line : lines( file, model.playerName, samples.get( model.playerName ), model.opponentName,
                        samples.get( model.opponentName ) ) )
                    out.println( line );
        } catch ( final RuntimeException e ) {
            out.println( "# ERROR " + file + ": " + e );
        }
    }

    /** @return the {@code pair} line, then the {@code segment} lines of both lanes */
    static List< String > lines( final String file, final String player, final List< ResourceSample > own, final String opponent,
            final List< ResourceSample > opponentSamples ) {
        final List< String > lines = new ArrayList<>();
        final String name = player.replace( ",", " " );
        lines.add( "pair," + file + ',' + name + ',' + opponent.replace( ",", " " ) );
        for ( final ResourceKind kind : LarvaIncomeDeltaLanesModelBuilder.KINDS )
            for ( final IncomeDeltaLane.Segment segment : IncomeDeltaLaneBuilder.build( kind, own, opponentSamples ).getSegments() ) {
                int min = Integer.MAX_VALUE;
                int max = Integer.MIN_VALUE;
                for ( final IncomeDeltaLane.Window window : segment.getWindows() ) {
                    min = Math.min( min, window.getDelta() );
                    max = Math.max( max, window.getDelta() );
                }
                lines.add( "segment," + file + ',' + name + ',' + kind.name() + ',' + segment.getStartLoop() + ',' + segment.getEndLoop() + ','
                        + segment.getLevel().name() + ',' + segment.getWindows().size() + ',' + min + ',' + max );
            }
        return lines;
    }
}
