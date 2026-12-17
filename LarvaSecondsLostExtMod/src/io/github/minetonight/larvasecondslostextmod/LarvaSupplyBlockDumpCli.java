package io.github.minetonight.larvasecondslostextmod;

import io.github.minetonight.larvasecondslostextmod.production.TerranProtossPlayerAnalysis;
import io.github.minetonight.larvasecondslostextmod.supply.ProviderLine;
import io.github.minetonight.larvasecondslostextmod.supply.PlayerSupplyAnalysis;
import io.github.minetonight.larvasecondslostextmod.supply.SupplyBlock;
import io.github.minetonight.larvasecondslostextmod.supply.SupplyLoss;
import io.github.minetonight.larvasecondslostextmod.supply.SupplyUnits;
import io.github.minetonight.larvasecondslostextmod.supply.SupplyZone;
import hu.scelightapi.sc2.rep.repproc.IRepProcessor;

import java.io.File;
import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Dev-only dump of the supply rails (Epic 21, S05): the corpus check, the supply bands ({@code ant SUPPLY_BANDS}) and the golden
 * ({@code ant TEST_GOLDEN_SUPPLY}).
 *
 * <pre>
 * java ... io.github.minetonight.larvasecondslostextmod.LarvaSupplyBlockDumpCli --list &lt;tsv&gt; [--scelight-app-dir &lt;path&gt;]
 * java ... io.github.minetonight.larvasecondslostextmod.LarvaSupplyBlockDumpCli --replays &lt;file or folder&gt;... [--scelight-app-dir &lt;path&gt;]
 * java ... io.github.minetonight.larvasecondslostextmod.LarvaSupplyBlockDumpCli --with-terran-protoss --replays ...
 * </pre>
 *
 * <p>{@code --list}: the milestone list format ({@code replay<TAB>player<TAB>cohort<TAB>matchup[<TAB>role]}), one player per line.
 * {@code --replays}: every Zerg player of every replay, sorted by file name. Output on stdout: a {@code player,...} line per player
 * and a {@code zone,...} line per zone, both described by the {@code #} header lines; file names only, loops only.
 * {@code --with-terran-protoss} adds the Terran and Protoss players of TvZ and PvZ games (epic 23, S11): their providers are depots,
 * pylons and supply drops. Without it the output is the Zerg golden's.</p>
 */
public final class LarvaSupplyBlockDumpCli {

    static final String PLAYER_HEADER = "#player,file,cohort,matchup,role,player,replayLoops,lastLiveLoop,ledgerMismatches,blocks,blockedLoops,"
            + "openingLoops,maxedLoops,preventiveProviders,blockEndingProviders,zones,startsPinned";

    static final String ZONE_HEADER = "#zone,file,player,kind,cause,startLoop,endLoop,startEdge,endEdge,endProvider,used,cap,causeLosses,"
            + "lossesDuring,earlierLosses,providers,verdict";

    static final String WITH_TERRAN_PROTOSS = "--with-terran-protoss";

    private LarvaSupplyBlockDumpCli() {
    }

    /** CLI main entry point. */
    public static void main( final String[] args ) {
        try {
            final String appDir = optional( args, "--scelight-app-dir" );
            final PrintStream out = new PrintStream( new FileOutputStream( FileDescriptor.out ), true, "UTF-8" );
            System.setOut( System.err );
            new StandaloneScelightBootstrap().ensureInitialized( appDir == null ? null : Paths.get( appDir ) );
            final ReflectiveScelightRepParserEngine engine = new ReflectiveScelightRepParserEngine();
            final LarvaReplayAnalyzer analyzer = new LarvaReplayAnalyzer( new ReflectiveScelightFactory().createFactory() );
            out.println( PLAYER_HEADER );
            out.println( ZONE_HEADER );
            final boolean terranProtoss = Arrays.asList( args ).contains( WITH_TERRAN_PROTOSS );
            final String list = optional( args, "--list" );
            if ( list != null ) {
                for ( final String line : Files.readAllLines( Paths.get( list ).toAbsolutePath(), StandardCharsets.UTF_8 ) ) {
                    final String[] parts = line.split( "\t" );
                    if ( line.trim().length() == 0 || line.startsWith( "#" ) || parts.length < 4 )
                        continue;
                    final String role = parts.length > 4 && parts[ 4 ].trim().length() > 0 ? parts[ 4 ].trim() : LarvaMilestoneDumpCli.PRIMARY;
                    final boolean terranProtossRow = terranProtoss && parts.length > 5 && !"Zerg".equalsIgnoreCase( parts[ 5 ].trim() );
                    dump( Paths.get( LarvaAnalysisCheckCli.expand( parts[ 0 ], System.getenv() ) ), parts[ 1 ], parts[ 2 ], parts[ 3 ], role, engine,
                            analyzer, terranProtoss, terranProtossRow, out );
                }
            } else
                for ( final Path replay : replays( args ) )
                    dump( replay, null, "-", "-", "-", engine, analyzer, terranProtoss, false, out );
            System.exit( 0 );
        } catch ( final Exception e ) {
            System.err.println( "ERROR: " + e );
            System.exit( 1 );
        }
    }

    static List< Path > replays( final String[] args ) {
        final List< Path > replays = new ArrayList<>();
        boolean on = false;
        for ( final String arg : args ) {
            if ( arg.startsWith( "--" ) ) {
                if ( !WITH_TERRAN_PROTOSS.equals( arg ) )
                    on = "--replays".equals( arg );
                continue;
            }
            if ( !on )
                continue;
            final File file = new File( arg );
            final File[] children = file.isDirectory() ? file.listFiles() : new File[] { file };
            if ( children == null )
                continue;
            Arrays.sort( children );
            for ( final File child : children )
                if ( child.getName().endsWith( ".SC2Replay" ) )
                    replays.add( child.toPath() );
        }
        return replays;
    }

    /**
     * @param player one player, or null for every player
     * @param terranProtoss true to dump the Terran and Protoss players too
     * @param terranProtossOnly true for a list row of the T/P corpus (its race column is Terran or Protoss): a Zerg rail of the same
     *            name is skipped
     */
    private static void dump( final Path replay, final String player, final String cohort, final String matchup, final String role,
            final ReflectiveScelightRepParserEngine engine, final LarvaReplayAnalyzer analyzer, final boolean terranProtoss,
            final boolean terranProtossOnly, final PrintStream out ) {
        final String file = String.valueOf( replay.getFileName() );
        try {
            final IRepProcessor repProc = engine.parseAndWrapReplay( replay );
            if ( repProc == null ) {
                out.println( "# no parse " + file );
                return;
            }
            final LarvaAnalysisReport report = analyzer.analyze( repProc, true );
            boolean any = false;
            for ( final Map.Entry< String, PlayerSupplyAnalysis > entry : supplyOf( report, terranProtoss ).entrySet() ) {
                final boolean zerg = report.getSupplyAnalysisByPlayerName().containsKey( entry.getKey() );
                if ( !matches( player, entry.getKey(), zerg ? LarvaRace.ZERG : report.getRaceByPlayerName().get( entry.getKey() ) ) )
                    continue;
                if ( terranProtossOnly && zerg )
                    continue;
                any = true;
                for ( final String line : lines( file, cohort, matchup, role, entry.getKey(), report.getReplayLengthLoops(), entry.getValue() ) )
                    out.println( line );
            }
            if ( !any )
                out.println( "# no supply for " + ( player == null ? "any Zerg" : player ) + " in " + file );
        } catch ( final RuntimeException e ) {
            out.println( "# ERROR " + file + ": " + e );
        }
    }

    /** @return true for every player, the named one, or with {@code @Terran} / {@code @Protoss} the player of that race */
    static boolean matches( final String wanted, final String name, final LarvaRace race ) {
        if ( wanted == null )
            return true;
        if ( wanted.startsWith( "@" ) )
            return race != null && wanted.substring( 1 ).equalsIgnoreCase( race.name() );
        return wanted.equals( name );
    }

    /** @return the Zerg rails, then (if asked) the Terran and Protoss ones, by player name */
    static Map< String, PlayerSupplyAnalysis > supplyOf( final LarvaAnalysisReport report, final boolean terranProtoss ) {
        final Map< String, PlayerSupplyAnalysis > supply = new LinkedHashMap<>( report.getSupplyAnalysisByPlayerName() );
        if ( terranProtoss )
            for ( final Map.Entry< String, TerranProtossPlayerAnalysis > entry : report.getTerranProtossByPlayerName().entrySet() )
                if ( entry.getValue().getSupply() != null && !supply.containsKey( entry.getKey() ) )
                    supply.put( entry.getKey(), entry.getValue().getSupply() );
        return supply;
    }

    /** @return the player line, then one line per zone */
    static List< String > lines( final String file, final String cohort, final String matchup, final String role, final String player,
            final int replayLoops, final PlayerSupplyAnalysis analysis ) {
        final List< String > lines = new ArrayList<>();
        final String name = player.replace( ",", " " );
        int pinned = 0;
        for ( final SupplyBlock block : analysis.getBlocks() )
            if ( block.getZone().getStartEdge() != SupplyZone.Edge.MIDDLE )
                pinned++;
        lines.add( "player," + file + ',' + cohort + ',' + matchup + ',' + role + ',' + name + ',' + replayLoops + ',' + analysis.getLastLiveLoop() + ','
                + analysis.getLedgerMismatches() + ',' + analysis.getBlockCount() + ',' + analysis.getBlockedLoops() + ',' + analysis.getOpeningLoops()
                + ',' + analysis.getMaxedLoops() + ',' + analysis.getPreventiveProviders() + ',' + analysis.getBlockEndingProviders() + ','
                + analysis.getBlocks().size() + ',' + pinned );
        for ( final SupplyBlock block : analysis.getBlocks() ) {
            final SupplyZone zone = block.getZone();
            lines.add( "zone," + file + ',' + name + ',' + zone.getKind() + ',' + block.getCause() + ',' + zone.getStartLoop() + ',' + zone.getEndLoop()
                    + ',' + zone.getStartEdge() + ',' + zone.getEndEdge() + ',' + ( zone.getEndProvider() == null ? "" : zone.getEndProvider().name() )
                    + ',' + SupplyUnits.format( zone.getFirstSample().getUsed() ) + ',' + SupplyUnits.format( zone.getFirstSample().getCap() ) + ','
                    + losses( block.getCauseLosses() ) + ',' + losses( block.getLossesDuring() ) + ',' + losses( block.getEarlierLosses() ) + ','
                    + providers( block.getProviderLines() ) + ',' + block.getVerdict() );
        }
        return lines;
    }

    private static String losses( final List< SupplyLoss > losses ) {
        final StringBuilder text = new StringBuilder();
        for ( final SupplyLoss loss : losses )
            text.append( text.length() == 0 ? "" : ";" ).append( loss.getKind() ).append( '@' ).append( loss.getSide() ).append( '@' )
                    .append( loss.getLoop() );
        return text.toString();
    }

    /** @return {@code start-end} per provider line, {@code P} preventive or {@code R} reactive, {@code K} killed, {@code D} a supply drop */
    private static String providers( final List< ProviderLine > lines ) {
        final StringBuilder text = new StringBuilder();
        for ( final ProviderLine line : lines )
            text.append( text.length() == 0 ? "" : ";" ).append( line.getStartLoop() ).append( '-' ).append( line.getEndLoop() )
                    .append( line.isPreventive() ? 'P' : 'R' ).append( line.isKilled() ? "K" : "" ).append( line.isSupplyDrop() ? "D" : "" );
        return text.toString();
    }

    static String optional( final String[] args, final String flag ) {
        for ( int i = 0; i + 1 < args.length; i++ )
            if ( flag.equals( args[ i ] ) )
                return args[ i + 1 ];
        return null;
    }
}
