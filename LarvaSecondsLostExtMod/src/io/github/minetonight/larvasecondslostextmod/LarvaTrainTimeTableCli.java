package io.github.minetonight.larvasecondslostextmod;

import io.github.minetonight.larvasecondslostextmod.production.TrainTimeTable;
import hu.scelightapi.sc2.balancedata.IBalanceData;
import hu.scelightapi.sc2.balancedata.model.IAbility;
import hu.scelightapi.sc2.balancedata.model.ICommand;
import hu.scelightapi.sc2.balancedata.model.ITrainAbility;
import hu.scelightapi.sc2.balancedata.model.IUpgradeAbility;
import hu.scelightapi.sc2.rep.repproc.IRepProcessor;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * Dev-only writer and checker of {@code larva-train-times.properties} (Epic 23, S07).
 *
 * <pre>
 * java ... LarvaTrainTimeTableCli --write &lt;list tsv&gt; --overrides &lt;file&gt; [--scelight-app-dir &lt;path&gt;]  (the table on stdout)
 * java ... LarvaTrainTimeTableCli --check &lt;list tsv&gt; --overrides &lt;file&gt; [--scelight-app-dir &lt;path&gt;]  (exit 1 on a difference)
 * </pre>
 *
 * <p>Reads one replay per base build of the list ({@code production_bands.py list} format) and its balance data: train times of the
 * production structures (Normal-speed seconds × 16 − 1 loop, the spacing of back-to-back births, F-14) and the research times and
 * structures of the research buildings of all three races (× 16). Scelight has three balance data versions (4.0, 4.7, 5.0), so changes within 5.0.x and the warp
 * gate cooldowns and unit costs (not in the balance data reader) come from the overrides file: {@code <key> <firstBuild> <value> # evidence}
 * lines, also {@code builds.lastMeasured}, {@code chrono.loops}, {@code chrono.factor} and {@code default.<Group>}.</p>
 */
public final class LarvaTrainTimeTableCli {

    private static final Set< String > TRAIN_ABILITIES = new HashSet<>( Arrays.asList( "CommandCenter", "Barracks", "Factory", "Starport", "Nexus",
            "Gateway", "RoboticsFacility", "Stargate" ) );

    /**
     * Upgrade abilities of the research structures of all three races (Protoss for chrono, S26; Terran and Zerg for the Research group,
     * 2026-12-16). Hatchery covers the lair and the hive, GreaterSpire the spire; Spire, Lair and Hive are listed for builds that name them.
     */
    private static final Set< String > RESEARCH_ABILITIES = new HashSet<>( Arrays.asList( "Forge", "CyberneticsCore", "TwilightCouncil",
            "RoboticsBay", "FleetBeacon", "TemplarArchive", "DarkShrine", "EngineeringBay", "BarracksTechLab", "FactoryTechLab", "StarportTechLab",
            "GhostAcademy", "Armory", "FusionCore", "EvolutionChamber", "Hatchery", "Lair", "Hive", "SpawningPool", "RoachWarren", "HydraliskDen",
            "BanelingNest", "InfestationPit", "Spire", "GreaterSpire", "UltraliskCavern", "LurkerDenMP" ) );

    /** Abilities of the balance data are looked up by index; no build has more. */
    private static final int MAX_ABILITY_INDEX = 2000;

    private static final int MAX_COMMAND_INDEX = 32;

    private LarvaTrainTimeTableCli() {
    }

    /** CLI main entry point. */
    public static void main( final String[] args ) {
        try {
            final String appDir = LarvaSupplyBlockDumpCli.optional( args, "--scelight-app-dir" );
            final String write = LarvaSupplyBlockDumpCli.optional( args, "--write" );
            final String check = LarvaSupplyBlockDumpCli.optional( args, "--check" );
            final String overrides = LarvaSupplyBlockDumpCli.optional( args, "--overrides" );
            if ( write == null && check == null || overrides == null ) {
                System.err.println( "Usage: --write|--check <list tsv> --overrides <file> [--scelight-app-dir <path>]" );
                System.exit( 2 );
            }
            final PrintStream out = new PrintStream( new FileOutputStream( FileDescriptor.out ), true, "UTF-8" );
            System.setOut( System.err );
            new StandaloneScelightBootstrap().ensureInitialized( appDir == null ? null : Paths.get( appDir ) );
            final Map< Integer, Map< String, String > > balance = balanceByBuild( Paths.get( write != null ? write : check ) );
            final List< String[] > overrideLines = readOverrides( Paths.get( overrides ) );
            final String table = table( balance, overrideLines );
            if ( write != null ) {
                out.print( table );
                System.exit( 0 );
            }
            final List< String > differences = differences( table );
            for ( final String difference : differences )
                out.println( difference );
            out.println( differences.isEmpty() ? "The packaged table matches the balance data and the overrides." : differences.size() + " differences." );
            System.exit( differences.isEmpty() ? 0 : 1 );
        } catch ( final Exception e ) {
            System.err.println( "ERROR: " + e );
            System.exit( 1 );
        }
    }

    /** @return per base build of the list (one replay each): key → loops (or research structure) from its balance data */
    private static Map< Integer, Map< String, String > > balanceByBuild( final Path list ) throws Exception {
        final Map< Integer, Path > replayByBuild = new TreeMap<>();
        for ( final String line : Files.readAllLines( list.toAbsolutePath(), StandardCharsets.UTF_8 ) ) {
            final String[] parts = line.split( "\t" );
            if ( line.startsWith( "#" ) || parts.length < 8 || !parts[ 7 ].trim().matches( "\\d+" ) )
                continue;
            final Integer build = Integer.valueOf( parts[ 7 ].trim() );
            if ( !replayByBuild.containsKey( build ) )
                replayByBuild.put( build, Paths.get( LarvaAnalysisCheckCli.expand( parts[ 0 ], System.getenv() ) ) );
        }
        final ReflectiveScelightRepParserEngine engine = new ReflectiveScelightRepParserEngine();
        final Map< Integer, Map< String, String > > byBuild = new TreeMap<>();
        for ( final Map.Entry< Integer, Path > entry : replayByBuild.entrySet() ) {
            final IRepProcessor repProc = engine.parseAndWrapReplay( entry.getValue() );
            if ( repProc == null || repProc.getReplay().getBalanceData() == null ) {
                System.err.println( "No balance data for build " + entry.getKey() );
                continue;
            }
            byBuild.put( entry.getKey(), valuesOf( repProc.getReplay().getBalanceData() ) );
        }
        return byBuild;
    }

    private static Map< String, String > valuesOf( final IBalanceData data ) {
        final Map< String, String > values = new TreeMap<>();
        for ( int index = 0; index < MAX_ABILITY_INDEX; index++ ) {
            final IAbility ability;
            try {
                ability = data.getAbility( Integer.valueOf( index ) );
            } catch ( final RuntimeException e ) {
                continue;
            }
            if ( ability == null )
                continue;
            final boolean train = ability instanceof ITrainAbility && TRAIN_ABILITIES.contains( ability.getId() );
            final boolean research = ability instanceof IUpgradeAbility && RESEARCH_ABILITIES.contains( ability.getId() );
            if ( !train && !research )
                continue;
            for ( int c = 0; c < MAX_COMMAND_INDEX; c++ ) {
                final ICommand command;
                try {
                    command = ability.getCommand( Integer.valueOf( c ) );
                } catch ( final RuntimeException e ) {
                    continue;
                }
                if ( command == null || command.getId() == null )
                    continue;
                final int loops = Math.round( command.getCostTime() * LarvaGameClock.LOOPS_PER_GAME_DATA_SECOND );
                if ( train )
                    values.put( TrainTimeTable.TRAIN + command.getId(), String.valueOf( loops - 1 ) );
                else {
                    values.put( TrainTimeTable.RESEARCH + command.getId(), String.valueOf( loops ) );
                    values.put( TrainTimeTable.RESEARCH_AT + command.getId(), ability.getId() );
                }
            }
        }
        return values;
    }

    /** @return {key, firstBuild, value} of each override line (comments and blank lines skipped) */
    static List< String[] > readOverrides( final Path file ) throws Exception {
        final List< String[] > lines = new ArrayList<>();
        for ( final String raw : Files.readAllLines( file, StandardCharsets.UTF_8 ) ) {
            final String line = raw.contains( "#" ) ? raw.substring( 0, raw.indexOf( '#' ) ).trim() : raw.trim();
            if ( line.isEmpty() )
                continue;
            final String[] parts = line.split( "\\s+" );
            if ( parts.length != 3 )
                throw new IllegalArgumentException( "Malformed override: " + raw );
            lines.add( parts );
        }
        return lines;
    }

    /** @return true for a key whose value holds per build range */
    private static boolean isRanged( final String key ) {
        return key.startsWith( TrainTimeTable.TRAIN ) || key.startsWith( TrainTimeTable.WARP_GATE ) || key.startsWith( TrainTimeTable.RESEARCH )
                || key.startsWith( TrainTimeTable.COST );
    }

    /**
     * @param balance per build: key → value from the balance data (a research structure is build-independent: the last build's holds)
     * @param overrides {key, firstBuild, value}: from that build on, the value replaces the balance data's; keys without ranges
     *            ({@code default.}, {@code chrono.}, {@code builds.}) ignore the build
     * @return the properties text
     */
    static String table( final Map< Integer, Map< String, String > > balance, final List< String[] > overrides ) {
        final TreeMap< String, TreeMap< Integer, String > > valuesByKey = new TreeMap<>();
        final Map< String, String > scalars = new TreeMap<>();
        for ( final Map.Entry< Integer, Map< String, String > > build : balance.entrySet() )
            for ( final Map.Entry< String, String > value : build.getValue().entrySet() )
                if ( isRanged( value.getKey() ) )
                    put( valuesByKey, value.getKey(), build.getKey(), value.getValue() );
                else
                    scalars.put( value.getKey(), value.getValue() );
        for ( final String[] override : overrides ) {
            if ( !isRanged( override[ 0 ] ) ) {
                scalars.put( override[ 0 ], override[ 2 ] );
                continue;
            }
            final int from = Integer.parseInt( override[ 1 ] );
            final TreeMap< Integer, String > values = valuesByKey.containsKey( override[ 0 ] ) ? valuesByKey.get( override[ 0 ] ) : new TreeMap< Integer, String >();
            for ( final Integer build : new ArrayList<>( values.keySet() ) )
                if ( build.intValue() >= from )
                    values.remove( build );
            values.put( Integer.valueOf( from ), override[ 2 ] );
            valuesByKey.put( override[ 0 ], values );
        }
        final StringBuilder text = new StringBuilder();
        text.append( "# Train loops (spacing of back-to-back births), warp gate cooldowns, research loops (Epic 23, S07; all races 2026-12-16) and unit costs,\n" );
        text.append( "# default units per group and research structures (S26) per base build.\n" );
        text.append( "# Written by LarvaTrainTimeTableCli from Scelight's balance data and knowhow/epic23-tp-spike/train-time-overrides.txt; do not edit.\n" );
        text.append( "# <key>=<firstBuild>:<value>[,<firstBuild>:<value>...]: a value holds until the next one's first build. Costs: minerals/gas.\n" );
        int first = Integer.MAX_VALUE;
        for ( final Integer build : balance.keySet() )
            first = Math.min( first, build.intValue() );
        if ( !scalars.containsKey( "builds.first" ) && first < Integer.MAX_VALUE )
            scalars.put( "builds.first", String.valueOf( first ) );
        for ( final Map.Entry< String, String > scalar : scalars.entrySet() )
            text.append( scalar.getKey() ).append( '=' ).append( scalar.getValue() ).append( '\n' );
        for ( final Map.Entry< String, TreeMap< Integer, String > > entry : valuesByKey.entrySet() ) {
            final StringBuilder ranges = new StringBuilder();
            String last = null;
            for ( final Map.Entry< Integer, String > value : entry.getValue().entrySet() ) {
                if ( value.getValue().equals( last ) )
                    continue;
                ranges.append( ranges.length() == 0 ? "" : "," ).append( value.getKey() ).append( ':' ).append( value.getValue() );
                last = value.getValue();
            }
            text.append( entry.getKey() ).append( '=' ).append( ranges ).append( '\n' );
        }
        return text.toString();
    }

    private static void put( final Map< String, TreeMap< Integer, String > > valuesByKey, final String key, final Integer build, final String value ) {
        TreeMap< Integer, String > values = valuesByKey.get( key );
        if ( values == null ) {
            values = new TreeMap<>();
            valuesByKey.put( key, values );
        }
        values.put( build, value );
    }

    /** @return the lines where the packaged table differs from the expected text */
    private static List< String > differences( final String expected ) throws Exception {
        final List< String > packaged = new ArrayList<>();
        try ( java.io.InputStream in = TrainTimeTable.class.getResourceAsStream( TrainTimeTable.RESOURCE ) ) {
            if ( in == null )
                return Arrays.asList( "missing " + TrainTimeTable.RESOURCE );
            for ( final String line : new String( readAll( in ), StandardCharsets.UTF_8 ).split( "\n" ) )
                if ( !line.startsWith( "#" ) && !line.trim().isEmpty() )
                    packaged.add( line.trim() );
        }
        final List< String > wanted = new ArrayList<>();
        for ( final String line : expected.split( "\n" ) )
            if ( !line.startsWith( "#" ) && !line.trim().isEmpty() )
                wanted.add( line.trim() );
        final List< String > differences = new ArrayList<>();
        for ( final String line : wanted )
            if ( !packaged.contains( line ) )
                differences.add( String.format( Locale.ROOT, "expected: %s", line ) );
        for ( final String line : packaged )
            if ( !wanted.contains( line ) )
                differences.add( String.format( Locale.ROOT, "packaged: %s", line ) );
        return differences;
    }

    private static byte[] readAll( final java.io.InputStream in ) throws java.io.IOException {
        final java.io.ByteArrayOutputStream bytes = new java.io.ByteArrayOutputStream();
        final byte[] buffer = new byte[ 8192 ];
        int read;
        while ( ( read = in.read( buffer ) ) > 0 )
            bytes.write( buffer, 0, read );
        return bytes.toByteArray();
    }
}
