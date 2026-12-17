package io.github.minetonight.larvasecondslostextmod;

import io.github.minetonight.larvasecondslostextmod.forget.ForgetContextCollector;
import io.github.minetonight.larvasecondslostextmod.forget.ForgetTimelineBinner;
import io.github.minetonight.larvasecondslostextmod.supply.PlayerSupplyAnalysis;
import io.github.minetonight.larvasecondslostextmod.supply.SupplyBlock;
import io.github.minetonight.larvasecondslostextmod.supply.SupplyBlockCause;
import io.github.minetonight.larvasecondslostextmod.supply.SupplyZone;
import hu.scelightapi.sc2.rep.model.IEvent;
import hu.scelightapi.sc2.rep.model.IReplay;
import hu.scelightapi.sc2.rep.model.details.IDetails;
import hu.scelightapi.sc2.rep.model.details.IPlayer;
import hu.scelightapi.sc2.rep.repproc.IRepProcessor;
import hu.scelightapi.sc2.rep.repproc.IUser;

import java.io.File;
import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;
import java.util.TreeMap;

/**
 * Dev-only coaching dump ("when do I forget to spend larva", knowhow/forget-analysis.md): for the given players' ladder 1v1 Zerg games,
 * one {@code game} row with the phase table and supply numbers, then {@code bin} rows that say, slice by slice, how many hatcheries sat
 * at 3 larva and what the player was doing (see {@link ForgetTimelineBinner}). Not part of the module UI.
 *
 * <pre>
 * java ... io.github.minetonight.larvasecondslostextmod.LarvaForgetContextDumpCli
 *     (--list &lt;file with one replay path per line&gt; | --replays &lt;file or folder, searched recursively&gt;...)
 *     (--players &lt;identity keys, comma separated&gt; | --find-players)
 *     [--from yyyy-MM-dd] [--to yyyy-MM-dd] [--scelight-app-dir &lt;path&gt;]
 * </pre>
 *
 * <p>{@code --find-players} lists the Zerg players of the ladder 1v1 games as {@code player,<identity key>,<name>,<games>} instead of
 * dumping. The {@code file} column of the game and bin rows is {@code <running number>|<file name>} (file names repeat across folders).
 * Dates are the game's local date (the replay's UTC time plus its local offset), both ends included. The same game saved
 * twice (same start time and random seed, e.g. a renamed copy) is analysed once. Loops only; times and rates are computed by the reader
 * with {@link LarvaGameClock#LOOPS_PER_SECOND}.</p>
 */
public final class LarvaForgetContextDumpCli {

    static final String GAME_HEADER = "#game,file,utcMs,localOffsetMs,identityKey,name,matchup,result,replayLoops,lastLiveLoop,midStart,lateStart,"
            + "endStart,missedE,missedM,missedL,missedX,eligibleE,eligibleM,eligibleL,eligibleX,blocks,blockedLoops,openingLoops,maxedLoops,"
            + "preventiveOverlords,blockEndingOverlords,forgotBlocks,forgotBlockedLoops";

    private static final int MIN_GAME_LOOPS = LarvaGameClock.secondsToLoops( 4 * 60 );

    private static final LarvaGamePhase[] PHASES = { LarvaGamePhase.EARLY, LarvaGamePhase.MID, LarvaGamePhase.LATE, LarvaGamePhase.END };

    /** Which games to take and what was seen so far. */
    private static final class Selection {
        Set< String > keys;
        String from;
        String to;
        final Set< String > seenGames = new HashSet<>();
        /** Running number of the analysed games: the {@code file} column is {@code <n>|<file name>}, unique although file names repeat. */
        int gameNo;
        final Map< String, int[] > gamesByKey = new TreeMap<>();
        final Map< String, String > nameByKey = new TreeMap<>();
        final SimpleDateFormat day = new SimpleDateFormat( "yyyy-MM-dd", Locale.ROOT );

        Selection() {
            day.setTimeZone( TimeZone.getTimeZone( "UTC" ) );
        }

        boolean finding() {
            return keys == null;
        }
    }

    private LarvaForgetContextDumpCli() {
    }

    /** CLI main entry point. */
    public static void main( final String[] args ) {
        try {
            final Selection selection = new Selection();
            final String players = optional( args, "--players" );
            final boolean find = Arrays.asList( args ).contains( "--find-players" );
            if ( players == null && !find )
                throw new IllegalArgumentException( "--players or --find-players is required" );
            selection.keys = find ? null : new HashSet<>( Arrays.asList( players.split( "," ) ) );
            selection.from = optional( args, "--from" );
            selection.to = optional( args, "--to" );
            final List< Path > replays = replays( args );
            if ( replays.isEmpty() )
                throw new IllegalArgumentException( "no replays: give --list <file> or --replays <file or folder>..." );
            final String appDir = optional( args, "--scelight-app-dir" );
            final PrintStream out = new PrintStream( new FileOutputStream( FileDescriptor.out ), true, "UTF-8" );
            System.setOut( System.err );
            new StandaloneScelightBootstrap().ensureInitialized( appDir == null ? null : Paths.get( appDir ) );
            final ReflectiveScelightRepParserEngine engine = new ReflectiveScelightRepParserEngine();
            final LarvaReplayAnalyzer analyzer = new LarvaReplayAnalyzer( new ReflectiveScelightFactory().createFactory() );
            if ( find )
                out.println( "#player,identityKey,name,games" );
            else {
                out.println( GAME_HEADER );
                out.println( ForgetTimelineBinner.HEADER );
            }
            int done = 0;
            for ( final Path replay : replays ) {
                dump( replay, selection, engine, analyzer, out );
                if ( ++done % 200 == 0 )
                    System.err.println( "[forget] " + done + " / " + replays.size() );
            }
            if ( find )
                for ( final Map.Entry< String, int[] > entry : selection.gamesByKey.entrySet() )
                    out.println( "player," + entry.getKey() + ',' + selection.nameByKey.get( entry.getKey() ) + ',' + entry.getValue()[ 0 ] );
            System.exit( 0 );
        } catch ( final Throwable e ) {
            System.err.println( "ERROR: " + e );
            e.printStackTrace( System.err );
            System.exit( 1 );
        }
    }

    /** @return the replays of {@code --list} and {@code --replays} (folders searched recursively), in path order */
    private static List< Path > replays( final String[] args ) throws IOException {
        final List< Path > result = new ArrayList<>();
        final String list = optional( args, "--list" );
        if ( list != null )
            for ( final String line : Files.readAllLines( Paths.get( list ).toAbsolutePath(), StandardCharsets.UTF_8 ) )
                if ( line.trim().length() > 0 && !line.startsWith( "#" ) )
                    result.add( Paths.get( line.trim() ).toAbsolutePath() );
        boolean on = false;
        final List< Path > found = new ArrayList<>();
        for ( final String arg : args ) {
            if ( arg.startsWith( "--" ) ) {
                on = "--replays".equals( arg );
                continue;
            }
            if ( !on )
                continue;
            final File file = new File( arg ).getAbsoluteFile();
            if ( file.isFile() )
                found.add( file.toPath() );
            else if ( file.isDirectory() )
                Files.walkFileTree( file.toPath(), new SimpleFileVisitor< Path >() {
                    @Override
                    public FileVisitResult visitFile( final Path path, final BasicFileAttributes attributes ) {
                        if ( path.getFileName().toString().toLowerCase( Locale.ROOT ).endsWith( ".sc2replay" ) )
                            found.add( path );
                        return FileVisitResult.CONTINUE;
                    }
                } );
        }
        Collections.sort( found );
        result.addAll( found );
        return result;
    }

    private static void dump( final Path replay, final Selection selection, final ReflectiveScelightRepParserEngine engine,
            final LarvaReplayAnalyzer analyzer, final PrintStream out ) {
        final String file = String.valueOf( replay.getFileName() ).replace( ",", " " );
        try {
            // Cheap metadata parse first (header, details, init data, attributes); the full parse only for the games that pass.
            final IReplay meta = engine.parseReplay( replay );
            if ( meta == null || meta.getDetails() == null ) {
                out.println( "# skip " + file + ": no parse" );
                return;
            }
            // Exactly two players: Archon games (two players sharing one army) also pass Scelight's 1v1 format check, but the other
            // player's clicks would be mixed into the analysed player's.
            final IPlayer[] players = participants( meta.getDetails().getPlayerList() );
            if ( !LarvaGameKinds.isLadder( meta.getAttributesEvents() == null ? null : meta.getAttributesEvents().getGameMode() ) ) {
                out.println( "# skip " + file + ": not ladder 1v1" );
                return;
            }
            if ( players == null || players.length != 2 ) {
                out.println( "# skip " + file + ": ladder but not 2 players (team game or Archon)" );
                return;
            }
            for ( final IPlayer player : players )
                if ( player == null || player.getToon() == null || player.getToon().isZero() ) {
                    // "Versus A.I." matchmaking is recorded as AMM like ladder; the computer has no account (zero toon).
                    out.println( "# skip " + file + ": versus the computer" );
                    return;
                }
            final String day = localDay( meta.getDetails(), selection );
            if ( day == null || selection.from != null && day.compareTo( selection.from ) < 0 || selection.to != null && day.compareTo( selection.to ) > 0 ) {
                out.println( "# skip " + file + ": outside the dates (" + day + ")" );
                return;
            }
            if ( !selection.seenGames.add( gameIdentity( meta ) ) ) {
                out.println( "# skip " + file + ": same game as an earlier file" );
                return;
            }
            if ( selection.finding() ) {
                countZergPlayers( players, selection );
                return;
            }
            IPlayer tracked = null;
            for ( final IPlayer player : players )
                if ( player != null && selection.keys.contains( LarvaAggregationRecordBuilder.buildIdentityKey( player.getToon(), player.getName() ) ) )
                    tracked = player;
            if ( tracked == null ) {
                out.println( "# skip " + file + ": no tracked player" );
                return;
            }
            if ( !isZerg( tracked ) ) {
                out.println( "# skip " + file + ": not Zerg" );
                return;
            }
            final IRepProcessor repProc = engine.parseAndWrapReplay( replay );
            if ( repProc == null || repProc.getReplay() == null || !LarvaGameKinds.isOneVsOne( repProc.getFormat() ) ) {
                out.println( "# skip " + file + ": no full parse or not 1v1" );
                return;
            }
            final IUser[] byPlayer = repProc.getUsersByPlayerId();
            int playerId = -1;
            for ( int p = 0; byPlayer != null && p < byPlayer.length; p++ )
                if ( byPlayer[ p ] != null && selection.keys.contains( identityKey( byPlayer[ p ] ) ) )
                    playerId = p;
            if ( playerId < 0 ) {
                out.println( "# skip " + file + ": tracked player not in the full parse" );
                return;
            }
            final LarvaAnalysisReport report = analyzer.analyze( repProc, true );
            if ( report.getReplayLengthLoops() < MIN_GAME_LOOPS ) {
                out.println( "# skip " + file + ": shorter than 4 min" );
                return;
            }
            writeGame( out, ++selection.gameNo + "|" + file, repProc, byPlayer[ playerId ], playerId, report );
        } catch ( final RuntimeException e ) {
            out.println( "# ERROR " + file + ": " + e );
        }
    }

    /** @return the players without observers (a ladder game can list an observer in its details) */
    private static IPlayer[] participants( final IPlayer[] all ) {
        if ( all == null )
            return null;
        final List< IPlayer > result = new ArrayList<>();
        for ( final IPlayer player : all )
            if ( player != null && ( player.getObserve() == null || player.getObserve().intValue() == 0 ) )
                result.add( player );
        return result.toArray( new IPlayer[ result.size() ] );
    }

    private static void countZergPlayers( final IPlayer[] players, final Selection selection ) {
        for ( final IPlayer player : players ) {
            if ( player == null || !isZerg( player ) )
                continue;
            final String key = LarvaAggregationRecordBuilder.buildIdentityKey( player.getToon(), player.getName() );
            int[] count = selection.gamesByKey.get( key );
            if ( count == null ) {
                count = new int[ 1 ];
                selection.gamesByKey.put( key, count );
            }
            count[ 0 ]++;
            selection.nameByKey.put( key, String.valueOf( player.getName() ).replace( ",", " " ) );
        }
    }

    private static boolean isZerg( final IPlayer player ) {
        final String race = player.getRaceString();
        return race != null && race.startsWith( "Z" );
    }

    private static String identityKey( final IUser user ) {
        return LarvaAggregationRecordBuilder.buildIdentityKey( user.getToon(), user.getName() );
    }

    /** @return the game's local date as yyyy-MM-dd, or null without a recorded time */
    private static String localDay( final IDetails details, final Selection selection ) {
        if ( details == null || details.getTime() == null )
            return null;
        final long offset = details.getTimeLocalOffsetMs() == null ? 0 : details.getTimeLocalOffsetMs().longValue();
        return selection.day.format( new Date( details.getTime().getTime() + offset ) );
    }

    /** @return start time and random seed: equal for copies of the same game, different for different games */
    private static String gameIdentity( final IReplay rep ) {
        final Object time = rep.getDetails() == null ? null : rep.getDetails().getTimeUtc();
        final Object seed = rep.getInitData() == null || rep.getInitData().getGameDescription() == null ? null
                : rep.getInitData().getGameDescription().getRandomValue();
        return time + "/" + seed;
    }

    private static void writeGame( final PrintStream out, final String file, final IRepProcessor repProc, final IUser me, final int playerId,
            final LarvaAnalysisReport report ) {
        final String name = me.getName();
        final LarvaPlayerPhaseTable table = report.getPlayerPhaseTable( name );
        final PlayerSupplyAnalysis supply = report.getSupplyAnalysisByPlayerName().get( name );
        if ( table == null || supply == null ) {
            out.println( "# skip " + file + ": no phase table or supply analysis" );
            return;
        }
        final int replayEnd = report.getReplayLengthLoops();
        final int endLoop = supply.getLastLiveLoop() > 0 ? supply.getLastLiveLoop() : replayEnd;
        final int[] phaseStarts = new int[ PHASES.length ];
        final StringBuilder missed = new StringBuilder();
        final StringBuilder eligible = new StringBuilder();
        for ( int i = 0; i < PHASES.length; i++ ) {
            final LarvaPhaseInterval interval = table.getPhaseInterval( PHASES[ i ] );
            phaseStarts[ i ] = interval == null ? -1 : interval.getStartLoop();
            final LarvaPhaseStats stats = table.getPhaseStats( PHASES[ i ] );
            missed.append( stats == null ? 0 : stats.getMissedLarvaCount() ).append( ',' );
            eligible.append( stats == null ? 0 : stats.getHatchEligibleLoops() ).append( ',' );
        }
        int forgotBlocks = 0;
        int forgotLoops = 0;
        final List< ForgetTimelineBinner.SupplySpan > spans = new ArrayList<>();
        for ( final SupplyBlock block : supply.getBlocks() ) {
            final SupplyZone zone = block.getZone();
            final char kind = zone.getKind() == SupplyZone.Kind.OPENING ? 'O'
                    : zone.getKind() == SupplyZone.Kind.MAXED ? 'M' : block.getCause() == SupplyBlockCause.FORGOT ? 'F' : 'L';
            if ( kind == 'F' ) {
                forgotBlocks++;
                forgotLoops += zone.getEndLoop() - zone.getStartLoop();
            }
            spans.add( new ForgetTimelineBinner.SupplySpan( zone.getStartLoop(), zone.getEndLoop(), kind ) );
        }
        final IDetails details = repProc.getReplay().getDetails();
        out.println( "game," + file + ',' + ( details == null || details.getTime() == null ? 0 : details.getTime().getTime() ) + ','
                + ( details == null || details.getTimeLocalOffsetMs() == null ? 0 : details.getTimeLocalOffsetMs() ) + ','
                + LarvaAggregationRecordBuilder.buildIdentityKey( me.getToon(), name ) + ',' + name.replace( ",", " " ) + ',' + matchup( repProc, playerId )
                + ',' + ( me.getPlayer() == null || me.getPlayer().getResult() == null ? "" : me.getPlayer().getResult() ) + ',' + replayEnd + ','
                + endLoop + ',' + phaseStarts[ 1 ] + ',' + phaseStarts[ 2 ] + ',' + phaseStarts[ 3 ] + ',' + missed + eligible + supply.getBlockCount()
                + ',' + supply.getBlockedLoops() + ',' + supply.getOpeningLoops() + ',' + supply.getMaxedLoops() + ',' + supply.getPreventiveProviders()
                + ',' + supply.getBlockEndingProviders() + ',' + forgotBlocks + ',' + forgotLoops );

        final IReplay rep = repProc.getReplay();
        final IEvent[] tracker = rep.getTrackerEvents() == null ? null : rep.getTrackerEvents().getEvents();
        final IEvent[] game = rep.getGameEvents() == null ? null : rep.getGameEvents().getEvents();
        final ForgetContextCollector context = ForgetContextCollector.collect( tracker, game, playerId, userIdOf( repProc, me ) );
        final List< ForgetTimelineBinner.HatchSpan > hatches = new ArrayList<>();
        final LarvaSaturationWindowCalculator windows = new LarvaSaturationWindowCalculator();
        for ( final HatcheryLarvaTimeline timeline : report.getTimelineList() ) {
            if ( !name.equals( timeline.getPlayerName() ) || !timeline.isCompleted() )
                continue;
            final List< int[] > saturated = new ArrayList<>();
            for ( final LarvaSaturationWindow window : windows.buildWindows( timeline, replayEnd ) )
                saturated.add( new int[] { window.getStartLoop(), window.getEndLoop() } );
            hatches.add( new ForgetTimelineBinner.HatchSpan( Math.max( 0, timeline.getCompletionLoop() ),
                    timeline.getDestroyedLoop() > 0 ? timeline.getDestroyedLoop() : replayEnd, saturated ) );
        }
        for ( final String row : ForgetTimelineBinner.rows( file, context, hatches, phaseStarts, spans, new ForgetTimelineBinner.Minerals() {
            @Override
            public int at( final int loop ) {
                final LarvaPlayerResourceSnapshot snapshot = report.findLatestResourceSnapshot( name, loop );
                return snapshot == null || snapshot.getMineralsCurrent() == null ? -1 : snapshot.getMineralsCurrent().intValue();
            }
        }, endLoop ) )
            out.println( row );
    }

    private static String matchup( final IRepProcessor repProc, final int playerId ) {
        final IUser[] byPlayer = repProc.getUsersByPlayerId();
        for ( int p = 0; p < byPlayer.length; p++ )
            if ( p != playerId && byPlayer[ p ] != null && byPlayer[ p ].getPlayer() != null && byPlayer[ p ].getPlayer().getRaceString() != null )
                return "Zv" + byPlayer[ p ].getPlayer().getRaceString().substring( 0, 1 );
        return "Zv?";
    }

    private static int userIdOf( final IRepProcessor repProc, final IUser me ) {
        final IUser[] byUser = repProc.getUsersByUserId();
        for ( int u = 0; byUser != null && u < byUser.length; u++ )
            if ( byUser[ u ] == me )
                return u;
        return -1;
    }

    private static String optional( final String[] args, final String flag ) {
        for ( int i = 0; i + 1 < args.length; i++ )
            if ( flag.equals( args[ i ] ) )
                return args[ i + 1 ];
        return null;
    }
}
