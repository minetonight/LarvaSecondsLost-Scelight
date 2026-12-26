package io.github.minetonight.larvasecondslostextmod;

import io.github.minetonight.larvasecondslostextmod.zergproduction.ZergCapacityLane;
import io.github.minetonight.larvasecondslostextmod.zergproduction.ZergCapacityWindow;
import io.github.minetonight.larvasecondslostextmod.zergproduction.ZergProductionCapacity;
import hu.scelightapi.sc2.rep.repproc.IRepProcessor;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Dev-only dump of the Zerg production capacity (Epic 30, S07) for the golden ({@code ant TEST_GOLDEN_ZERG_CAPACITY}).
 *
 * <pre>
 * java ... io.github.minetonight.larvasecondslostextmod.LarvaZergCapacityDumpCli [--scelight-app-dir &lt;path&gt;] --replays &lt;file or folder&gt;...
 * </pre>
 *
 * <p>Every replay sorted by file name; per Zerg player a {@code phase} line per reached phase (the table row) and the {@code segment}
 * lines of the heat map lane. File names only, loops only.</p>
 */
public final class LarvaZergCapacityDumpCli {

    /** A phase: larva born, eggs, the cost per larva ({@code *}: a fallback), money spent on larva, the bank's change, the ratio. */
    static final String PHASE_HEADER = "#phase,file,player,phase,start,end,natural,injected,eggs,costPerLarva,larvaSpent,bankChange,capacity,moneyForLarva,ratio";

    /** With {@code --windows}: every 7 s lane window on its own, not trailing (dev analysis of the span, not in the golden). */
    static final String WINDOW_HEADER = "#window,file,player,start,end,natural,injected,onHand,eggs,larvaSpent,bankChange,income";

    private static boolean windows;

    /** A lane segment: loops, the shade, the windows in it, the lowest and highest ratio of its windows. */
    static final String SEGMENT_HEADER = "#segment,file,player,start,end,level,windows,minRatio,maxRatio";

    private LarvaZergCapacityDumpCli() {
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
            out.println( PHASE_HEADER );
            out.println( SEGMENT_HEADER );
            windows = java.util.Arrays.asList( args ).contains( "--windows" );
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
            final LarvaAnalysisReport report = analyzer.analyze( repProc, true );
            if ( report.getZergProductionByPlayerName().isEmpty() )
                out.println( "# no Zerg player " + file );
            for ( final Map.Entry< String, ZergProductionCapacity > entry : report.getZergProductionByPlayerName().entrySet() )
                for ( final String line : lines( file, entry.getKey(), entry.getValue(), report.getPlayerPhaseTableByPlayerName().get( entry.getKey() ) ) )
                    out.println( line );
        } catch ( final RuntimeException e ) {
            out.println( "# ERROR " + file + ": " + e );
        }
    }

    /** @return the {@code phase} lines, then the {@code segment} lines */
    static List< String > lines( final String file, final String player, final ZergProductionCapacity capacity, final LarvaPlayerPhaseTable table ) {
        final List< String > lines = new ArrayList<>();
        for ( final LarvaGamePhase phase : LarvaGamePhase.values() ) {
            final LarvaPhaseInterval interval = table == null ? null : table.getPhaseInterval( phase );
            if ( interval == null )
                continue;
            final ZergCapacityWindow w = LarvaZergCapacity.phaseWindow( capacity, interval );
            lines.add( "phase," + file + ',' + player + ',' + phase.name() + ',' + w.getFrom() + ',' + w.getTo() + ',' + w.getNatural() + ','
                    + w.getInjected() + ',' + w.getEggs() + ',' + Math.round( w.getCostPerLarva() ) + ( w.isOwnMix() ? "" : "*" ) + ','
                    + Math.round( w.getLarvaSpent() ) + ',' + Math.round( w.getBankChange() ) + ',' + Math.round( w.getCapacity() ) + ','
                    + Math.round( w.getMoneyForLarva() ) + ',' + percent( w.getRatio() ) );
        }
        final ZergCapacityLane lane = LarvaZergCapacity.lane( capacity, table );
        if ( windows )
            for ( final ZergCapacityLane.Window window : lane.getWindows() ) {
                final ZergCapacityWindow w = capacity.window( window.getStartLoop(), window.getEndLoop(), ZergProductionCapacity.DRONE_COST );
                lines.add( "window," + file + ',' + player + ',' + w.getFrom() + ',' + w.getTo() + ',' + w.getNatural() + ',' + w.getInjected() + ','
                        + w.getOnHand() + ',' + w.getEggs() + ',' + Math.round( w.getLarvaSpent() ) + ',' + Math.round( w.getBankChange() ) + ','
                        + ( w.getIncome() == null ? "-" : Long.toString( Math.round( w.getIncome().doubleValue() ) ) ) );
            }
        for ( final ZergCapacityLane.Segment segment : lane.getSegments() ) {
            double min = Double.MAX_VALUE;
            double max = -Double.MAX_VALUE;
            for ( final ZergCapacityLane.Window window : segment.getWindows() ) {
                final Double ratio = window.getTrailing().getRatio();
                if ( ratio != null ) {
                    min = Math.min( min, ratio.doubleValue() );
                    max = Math.max( max, ratio.doubleValue() );
                }
            }
            lines.add( "segment," + file + ',' + player + ',' + segment.getStartLoop() + ',' + segment.getEndLoop() + ',' + segment.getLevel().name()
                    + ',' + segment.getWindows().size() + ',' + ( min > max ? "-" : percent( Double.valueOf( min ) ) ) + ','
                    + ( min > max ? "-" : percent( Double.valueOf( max ) ) ) );
        }
        return lines;
    }

    private static String percent( final Double ratio ) {
        return ratio == null ? "-" : String.format( Locale.ROOT, "%d%%", Long.valueOf( Math.round( ratio.doubleValue() * 100.0d ) ) );
    }
}
