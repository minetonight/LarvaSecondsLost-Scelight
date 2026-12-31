package io.github.minetonight.larvasecondslostextmod;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Golden check of the multi page's view model (E17-S15, criterion 8): every cell string of the view-model text dump must
 * equal the formatted value in the S12 {@code --multi} golden dump. Not a JUnit class (no {@code Test} suffix): the Ant target
 * {@code TEST_GOLDEN_MULTI} runs it with {@code main(goldenDump, viewModelDump)}, and
 * {@code LarvaMultiViewGoldenCheckTest} covers the comparison logic on synthetic data.
 *
 * <p>Mapping, per player and bucket: the golden phase line gives seven rows (phase end with {@code (k/n)}, uptime, spawned,
 * spawned ranking, missed, missed ranking; missed inject after the uptime), the golden rhythm line the three Epic 22 rows (larva spending gap with rounds,
 * its ranking, larva wait), the golden milestone lines give the milestone table cells: per
 * milestone the time row ({@code m:ss (k/n)}) and the ranking row (E20-S06).</p>
 *
 * <p>Epic 23 (E23-S23): a Terran or Protoss player (a {@code race=} line under the player line) is checked by row label: each phase table
 * row against the {@code label=text} pairs of the dump's production line of that phase, the phase end against the dump's phase line,
 * the milestones and the two uptime rows against the milestone and window lines, the supply table as the Zerg one. An empty grid cell
 * ({@code table: (none)}) is skipped.</p>
 *
 * <p>Epic 24 (E24-S10): the rows follow the matchup pairs of every tracked player, so a Zerg beside a Terran or Protoss has empty grid
 * cells after its four tables, and a Terran or Protoss player has a phase table for All and each matchup of the race.</p>
 */
public final class LarvaMultiViewGoldenCheck {

    private static final Pattern PHASE_LINE = Pattern.compile( "^\\s+phase \\w+: .*\\| missed/h/min=(\\S+) missedInject/h/min=(\\S+) "
            + "spawned/h/min=(\\S+) uptime=(\\S+) spawnedRank=(.*?) missedRank=(.*?) end=(\\S+) \\(.*?\\) (\\d+)/(\\d+)$" );
    private static final Pattern MILESTONE_LINE = Pattern.compile( "^\\s+milestone .+?: (\\S+)(?: \\(\\d+ loops\\))? \\((\\d+)/(\\d+)\\) rank=(.*)$" );
    private static final Pattern SUPPLY_LINE = Pattern.compile( "^\\s+supply: preventive=(\\d+)/(\\d+) share=(\\S+) rank=(.*?) blocks=\\d+ games=\\d+ "
            + "blocksPerGame=(\\S+) blocked=(.*)$" );
    private static final int SUPPLY_ROWS = 4;
    /** Epic 22: the pooled spending rhythm of a phase: gap text, gap ranking, wait text; Epic 30: the production capacity. */
    private static final Pattern RHYTHM_LINE = Pattern.compile( "^\\s+rhythm \\w+: .*\\| gap=(.*?) gapRank=(.*?) wait=(\\S+) capacity=(.+)$" );
    private static final Pattern PLAYER_LINE = Pattern.compile( "^player \\d+: name=.*" );
    private static final String RACE_LINE = "  race=";
    private static final Pattern TP_PHASE_LINE = Pattern.compile( "^\\s+phase (\\w+): end=(\\S+) \\(.*?\\) (\\d+)/(\\d+)$" );
    private static final Pattern TP_PRODUCTION_LINE = Pattern.compile( "^\\s+production (\\w+): .*? \\| (.*)$" );
    private static final Pattern TP_UPTIME = Pattern.compile( "^uptime=(.*?); rank=(.*?)(?:; (Third base: .*))?$" );
    private static final Pattern BUCKET_LINE = Pattern.compile( "^\\s+bucket (\\w+) games=(\\d+)$" );
    private static final int BUCKETS = 4;
    private static final int PHASES = 4;
    private static final int PHASE_ROWS = 11;
    private static final int MILESTONES = LarvaMilestone.values().length;

    private LarvaMultiViewGoldenCheck() {
    }

    /** Usage: {@code <golden dump> <view-model dump>}; exits 1 and lists the differences if any cell differs. */
    public static void main( final String[] args ) throws IOException {
        if ( args.length != 2 ) {
            System.err.println( "usage: LarvaMultiViewGoldenCheck <golden dump> <view-model dump>" );
            System.exit( 2 );
        }
        final Charset utf8 = Charset.forName( "UTF-8" );
        final List< String > problems = compare( new String( Files.readAllBytes( Paths.get( args[ 0 ] ) ), utf8 ),
                new String( Files.readAllBytes( Paths.get( args[ 1 ] ) ), utf8 ) );
        for ( final String problem : problems )
            System.err.println( problem );
        if ( !problems.isEmpty() ) {
            System.err.println( problems.size() + " view-model cell(s) differ from the golden dump." );
            System.exit( 1 );
        }
        System.out.println( "View-model cells match the golden dump." );
    }

    /**
     * @param goldenDump text of {@link LarvaMultiAnalysisDumpFormatter}
     * @param viewModelDump text of {@link LarvaMultiAnalysisViewModel#toText()}
     * @return one line per difference; empty if every cell matches
     */
    public static List< String > compare( final String goldenDump, final String viewModelDump ) {
        final List< String > problems = new ArrayList<>();
        final List< String[][][] > expected = parseGolden( goldenDump, problems );
        final List< List< List< String > > > actual = parseView( viewModelDump );
        final List< List< String > > titles = parseViewTitles( viewModelDump );
        final List< List< String > > terranProtoss = terranProtossBlocks( goldenDump );
        if ( expected.size() != actual.size() )
            problems.add( "player count: golden " + expected.size() + ", view model " + actual.size() );
        for ( int p = 0; p < Math.min( expected.size(), actual.size() ); p++ ) {
            final String[][][] player = expected.get( p );
            final List< List< String > > tables = actual.get( p );
            if ( player == null ) {
                compareTerranProtoss( problems, p, terranProtoss.get( p ), tables, titles.get( p ) );
                continue;
            }
            if ( tables.size() < BUCKETS + 2 || !emptyFrom( titles.get( p ), BUCKETS + 2 ) ) {
                problems.add( "player " + ( p + 1 ) + ": " + tables.size() + " tables, expected " + ( BUCKETS + 2 ) + " and then empty grid cells" );
                continue;
            }
            // CR-1.3: the milestone table is the first table, then Supply Management (Epic 21), then All / ZvP / ZvT / ZvZ
            compareMilestoneTable( problems, p, player, tables.get( 0 ) );
            compareSupplyTable( problems, p, player, tables.get( 1 ) );
            for ( int b = 0; b < BUCKETS; b++ )
                comparePhaseTable( problems, p, b, player[ b ], player[ 3 * BUCKETS + b ], tables.get( b + 2 ) );
        }
        return problems;
    }

    /** @return true if every table from {@code first} on is an empty grid cell (E24-S10: the rows of the other races' matchups) */
    private static boolean emptyFrom( final List< String > titles, final int first ) {
        for ( int t = first; t < titles.size(); t++ )
            if ( !"(none)".equals( titles.get( t ) ) )
                return false;
        return true;
    }

    private static void comparePhaseTable( final List< String > problems, final int p, final int b, final String[][] golden,
            final String[][] rhythm, final List< String > rows ) {
        // Epic 30: a 12th row, the capacity ranking, exists only when the band file ranks the capacity; the dump has no column for it
        if ( rows.size() != LarvaMultiAnalysisViewModelBuilder.PHASE_ROW_LABELS.length )
            problems.add( "player " + ( p + 1 ) + " table " + b + ": " + rows.size() + " rows" );
        for ( int row = 0; row < Math.min( PHASE_ROWS, rows.size() ); row++ ) {
            final String[] cells = cells( rows.get( row ) );
            for ( int phase = 0; phase < PHASES; phase++ ) {
                final String expectedCell = phase >= golden.length ? null
                        : row >= 7 ? ( phase < rhythm.length ? rhythmCell( rhythm[ phase ], row - 7 ) : null ) : goldenPhaseCell( golden[ phase ], row );
                final String actualCell = phase < cells.length ? cells[ phase ] : null;
                if ( expectedCell == null || !expectedCell.equals( actualCell ) )
                    problems.add( "player " + ( p + 1 ) + " bucket " + b + " row " + row + " phase " + phase + ": golden '" + expectedCell
                            + "', view model '" + actualCell + "'" );
            }
        }
    }

    private static String goldenPhaseCell( final String[] g, final int row ) {
        // g = missed, missedInject, spawned, uptime, spawnedRank, missedRank, end, k, n; the inject-missed row follows the uptime (2026-12-16)
        switch ( row ) {
            case 0 :
                return g[ 6 ] + " (" + g[ 7 ] + "/" + g[ 8 ] + ")";
            case 1 :
                return g[ 3 ];
            case 2 :
                return g[ 1 ];
            case 3 :
                return g[ 2 ];
            case 4 :
                return g[ 4 ];
            case 5 :
                return g[ 0 ];
            default :
                return g[ 5 ];
        }
    }

    /**
     * @param r the dump's rhythm values: gap {@code 15.7 (42)}, gap ranking, wait {@code 8.9}, capacity {@code 96% (under)}
     * @param index 0 gap, 1 ranking, 2 wait, 3 production capacity (Epic 30, as the page writes it)
     * @return the page's form: {@code 15.7s (42 rounds)}, the ranking, {@code 8.9s}
     */
    private static String rhythmCell( final String[] r, final int index ) {
        final String value = r[ index ];
        if ( index == 1 || index == 3 || value == null || "n/a".equals( value ) )
            return value;
        if ( index == 2 )
            return value + "s";
        final int open = value.indexOf( " (" );
        final String rounds = value.substring( open + 2, value.length() - 1 );
        return value.substring( 0, open ) + "s (" + rounds + ( "1".equals( rounds ) ? " round)" : " rounds)" );
    }

    private static void compareMilestoneTable( final List< String > problems, final int p, final String[][][] player, final List< String > rows ) {
        if ( rows.size() != 2 * MILESTONES )
            problems.add( "player " + ( p + 1 ) + " milestone table: " + rows.size() + " rows" );
        for ( int row = 0; row < Math.min( 2 * MILESTONES, rows.size() ); row++ ) {
            final String[] cells = cells( rows.get( row ) );
            final int milestone = row / 2;
            for ( int b = 0; b < BUCKETS; b++ ) {
                final String[] m = player[ BUCKETS + b ].length > milestone ? player[ BUCKETS + b ][ milestone ] : null;
                final String expectedCell = m == null ? null : row % 2 == 1 ? m[ 3 ] : m[ 0 ] + " (" + m[ 1 ] + "/" + m[ 2 ] + ")";
                final String actualCell = b < cells.length ? cells[ b ] : null;
                if ( expectedCell == null || !expectedCell.equals( actualCell ) )
                    problems.add( "player " + ( p + 1 ) + " milestone row " + row + " bucket " + b + ": golden '" + expectedCell + "', view model '"
                            + actualCell + "'" );
            }
        }
    }

    /** Epic 21: rows share (k/n), ranking, blocks per game, blocked; one column per bucket. */
    private static void compareSupplyTable( final List< String > problems, final int p, final String[][][] player, final List< String > rows ) {
        if ( rows.size() != SUPPLY_ROWS )
            problems.add( "player " + ( p + 1 ) + " supply table: " + rows.size() + " rows" );
        for ( int row = 0; row < Math.min( SUPPLY_ROWS, rows.size() ); row++ ) {
            final String[] cells = cells( rows.get( row ) );
            for ( int b = 0; b < BUCKETS; b++ ) {
                final String[] g = player[ 2 * BUCKETS + b ].length > 0 ? player[ 2 * BUCKETS + b ][ 0 ] : null;
                final String expectedCell = g == null ? null : row == 0 ? g[ 2 ] + " (" + g[ 0 ] + "/" + g[ 1 ] + ")" : g[ row + 2 ];
                final String actualCell = b < cells.length ? cells[ b ] : null;
                if ( expectedCell == null || !expectedCell.equals( actualCell ) )
                    problems.add( "player " + ( p + 1 ) + " supply row " + row + " bucket " + b + ": golden '" + expectedCell + "', view model '"
                            + actualCell + "'" );
            }
        }
    }

    /** @return the cells of a table row line {@code label | c1 | c2 ...} (label dropped) */
    private static String[] cells( final String rowLine ) {
        final String[] parts = rowLine.trim().split( " \\| ", -1 );
        final String[] cells = new String[ parts.length - 1 ];
        System.arraycopy( parts, 1, cells, 0, cells.length );
        return cells;
    }

    /**
     * @return per player: index 0..3 = phase lines of bucket ALL..ZVZ (each String[] of the 9 groups), index 4..7 = milestone lines of
     *         the bucket (each String[] of time, k, n, ranking), index 8..11 = the supply line of the bucket (preventive, overlords,
     *         share, ranking, blocks per game, blocked; Epic 21), index 12..15 = the rhythm lines of the bucket (gap, gap ranking, wait;
     *         Epic 22); stored as {@code [slot][line][group]}
     */
    private static List< String[][][] > parseGolden( final String golden, final List< String > problems ) {
        final List< List< List< String[] > > > all = new ArrayList<>();
        List< List< String[] > > slots = null;
        int bucket = -1;
        for ( final String line : golden.split( "\n" ) ) {
            if ( PLAYER_LINE.matcher( line ).matches() ) {
                slots = newSlots();
                all.add( slots );
                bucket = -1;
            } else if ( line.startsWith( RACE_LINE ) ) {
                all.set( all.size() - 1, null ); // a Terran or Protoss player: checked by compareTerranProtoss
                slots = null;
            } else if ( BUCKET_LINE.matcher( line ).matches() )
                bucket++;
            else if ( slots != null && bucket >= 0 )
                parsePhaseOrMilestone( line, slots, bucket, problems );
        }
        final List< String[][][] > players = new ArrayList<>();
        for ( final List< List< String[] > > player : all )
            players.add( player == null ? null : toArray( player ) );
        return players;
    }

    /** @return per player the dump lines of a Terran or Protoss player (from its race line), null for a Zerg player */
    private static List< List< String > > terranProtossBlocks( final String golden ) {
        final List< List< String > > blocks = new ArrayList<>();
        List< String > block = null;
        for ( final String line : golden.split( "\n" ) ) {
            if ( PLAYER_LINE.matcher( line ).matches() ) {
                blocks.add( null );
                block = null;
            } else if ( line.startsWith( RACE_LINE ) ) {
                block = new ArrayList<>();
                blocks.set( blocks.size() - 1, block );
            } else if ( block != null )
                block.add( line );
        }
        return blocks;
    }

    /** @return per player the table titles, in order ({@code (none)} for an empty grid cell) */
    private static List< List< String > > parseViewTitles( final String view ) {
        final List< List< String > > players = new ArrayList<>();
        for ( final String line : view.split( "\n" ) ) {
            if ( line.startsWith( "player " ) )
                players.add( new ArrayList< String >() );
            else if ( line.startsWith( "table: " ) && !players.isEmpty() )
                players.get( players.size() - 1 ).add( line.substring( "table: ".length() ) );
        }
        return players;
    }

    /** The dump values of one bucket of a Terran or Protoss player. */
    private static final class TerranProtossBucket {
        final Map< String, String > phaseEnds = new HashMap<>();
        final Map< String, Map< String, String > > production = new HashMap<>();
        final Map< String, String[] > uptimes = new HashMap<>();
        final List< String[] > milestones = new ArrayList<>();
        String[] supply;
        /** the GAME window's third base and army supply at 8:00 line, the phase table's span row */
        String gameLine;
    }

    private static Map< String, TerranProtossBucket > parseTerranProtoss( final List< String > lines, final List< String > order,
            final List< String > problems ) {
        final Map< String, TerranProtossBucket > buckets = new HashMap<>();
        TerranProtossBucket bucket = null;
        for ( final String line : lines ) {
            final Matcher b = BUCKET_LINE.matcher( line );
            final Matcher phase = TP_PHASE_LINE.matcher( line );
            final Matcher production = TP_PRODUCTION_LINE.matcher( line );
            final Matcher milestone = MILESTONE_LINE.matcher( line );
            final Matcher supply = SUPPLY_LINE.matcher( line );
            if ( b.matches() ) {
                bucket = new TerranProtossBucket();
                buckets.put( b.group( 1 ), bucket );
                order.add( b.group( 1 ) );
            } else if ( bucket == null )
                problems.add( "golden line outside a bucket: " + line );
            else if ( phase.matches() )
                bucket.phaseEnds.put( phase.group( 1 ), phase.group( 2 ) + " (" + phase.group( 3 ) + "/" + phase.group( 4 ) + ")" );
            else if ( production.matches() ) {
                final Matcher uptime = TP_UPTIME.matcher( production.group( 2 ) );
                if ( uptime.matches() ) {
                    bucket.uptimes.put( production.group( 1 ), new String[] { uptime.group( 1 ), uptime.group( 2 ) } );
                    if ( uptime.group( 3 ) != null )
                        bucket.gameLine = uptime.group( 3 );
                } else {
                    final Map< String, String > values = new HashMap<>();
                    for ( final String pair : production.group( 2 ).split( "; " ) )
                        values.put( pair.substring( 0, pair.indexOf( '=' ) ), pair.substring( pair.indexOf( '=' ) + 1 ) );
                    bucket.production.put( production.group( 1 ), values );
                }
            } else if ( milestone.matches() )
                bucket.milestones.add( groups( milestone, 4 ) );
            else if ( supply.matches() )
                bucket.supply = groups( supply, 6 );
            else
                problems.add( "unparsable golden line: " + line );
        }
        return buckets;
    }

    private static void compareTerranProtoss( final List< String > problems, final int p, final List< String > lines,
            final List< List< String > > tables, final List< String > titles ) {
        final List< String > order = new ArrayList<>();
        final Map< String, TerranProtossBucket > buckets = parseTerranProtoss( lines, order, problems );
        final String who = "player " + ( p + 1 ) + " (T/P) ";
        if ( tables.size() < 4 || order.size() < 2 ) {
            problems.add( who + tables.size() + " tables, " + order.size() + " buckets" );
            return;
        }
        final List< String > milestoneRows = tables.get( 0 );
        for ( int row = 0; row < milestoneRows.size(); row++ ) {
            final String[] cells = cells( milestoneRows.get( row ) );
            for ( int column = 0; column < order.size(); column++ ) {
                final TerranProtossBucket bucket = buckets.get( order.get( column ) );
                final int milestone = row / 2;
                final String expectedCell;
                if ( milestone < bucket.milestones.size() ) {
                    final String[] m = bucket.milestones.get( milestone );
                    expectedCell = row % 2 == 1 ? m[ 3 ] : m[ 0 ] + " (" + m[ 1 ] + "/" + m[ 2 ] + ")";
                } else {
                    final String[] uptime = bucket.uptimes.get( row - 2 * bucket.milestones.size() < 2 ? "TO6MIN" : "GAME" );
                    expectedCell = uptime == null ? null : uptime[ row % 2 ];
                }
                check( problems, who + "milestone row " + row + " bucket " + order.get( column ), expectedCell, column < cells.length ? cells[ column ] : null );
            }
        }
        final List< String > supplyRows = tables.get( 1 );
        for ( int row = 0; row < supplyRows.size(); row++ ) {
            final String[] cells = cells( supplyRows.get( row ) );
            for ( int column = 0; column < order.size(); column++ ) {
                final String[] g = buckets.get( order.get( column ) ).supply;
                final String expectedCell = g == null ? null : row == 0 ? g[ 2 ] + " (" + g[ 0 ] + "/" + g[ 1 ] + ")" : g[ row + 2 ];
                check( problems, who + "supply row " + row + " bucket " + order.get( column ), expectedCell, column < cells.length ? cells[ column ] : null );
            }
        }
        int phaseTables = 0;
        for ( int t = 2; t < tables.size(); t++ ) {
            if ( "(none)".equals( titles.get( t ) ) )
                continue;
            final String title = titles.get( t );
            final String bucketName = title.startsWith( "All games" ) ? "ALL" : title.substring( 0, title.indexOf( ' ' ) ).toUpperCase( java.util.Locale.ROOT );
            final TerranProtossBucket bucket = buckets.get( bucketName );
            if ( bucket == null ) {
                problems.add( who + "table '" + title + "' has no bucket in the golden" );
                continue;
            }
            phaseTables++;
            comparePhaseRows( problems, who + bucketName, bucket, tables.get( t ) );
        }
        if ( phaseTables != order.size() ) // one phase table per bucket: All and every matchup of the race (E24-S10)
            problems.add( who + phaseTables + " phase tables, expected " + order.size() );
    }

    private static void comparePhaseRows( final List< String > problems, final String where, final TerranProtossBucket bucket, final List< String > rows ) {
        final String[] phases = { "EARLY", "MID", "LATE", "END" };
        for ( int row = 0; row < rows.size(); row++ ) {
            final String label = rows.get( row ).trim().split( " \\| ", -1 )[ 0 ];
            if ( LarvaTerranProtossTableViewModels.isGameRow( label ) ) { // one cell merged across the phases
                final String[] parts = bucket.gameLine == null ? null : bucket.gameLine.split( "  ·  Army supply at 8:00: " );
                final String expected = parts == null || parts.length != 2 ? null
                        : LarvaTerranProtossTableViewModels.THIRD_BASE.equals( label ) ? parts[ 0 ].substring( "Third base: ".length() ) : parts[ 1 ];
                final String[] cells = cells( rows.get( row ) );
                check( problems, where + " row '" + label + "'", expected, cells.length == 1 ? cells[ 0 ] : null );
                continue;
            }
            final String[] cells = cells( rows.get( row ) );
            for ( int phase = 0; phase < phases.length; phase++ ) {
                final Map< String, String > values = bucket.production.get( phases[ phase ] );
                final String expectedCell = row == 0 ? bucket.phaseEnds.get( phases[ phase ] ) : values == null ? null : values.get( label );
                check( problems, where + " row '" + label + "' phase " + phases[ phase ], expectedCell, phase < cells.length ? cells[ phase ] : null );
            }
        }
    }

    private static void check( final List< String > problems, final String where, final String expected, final String actual ) {
        if ( expected == null || !expected.equals( actual ) )
            problems.add( where + ": golden '" + expected + "', view model '" + actual + "'" );
    }

    private static void parsePhaseOrMilestone( final String line, final List< List< String[] > > slots, final int bucket,
            final List< String > problems ) {
        final Matcher phase = PHASE_LINE.matcher( line );
        final Matcher milestone = MILESTONE_LINE.matcher( line );
        final Matcher supply = SUPPLY_LINE.matcher( line );
        final Matcher rhythm = RHYTHM_LINE.matcher( line );
        if ( phase.matches() )
            slots.get( bucket ).add( groups( phase, 9 ) );
        else if ( milestone.matches() )
            slots.get( BUCKETS + bucket ).add( groups( milestone, 4 ) );
        else if ( supply.matches() )
            slots.get( 2 * BUCKETS + bucket ).add( groups( supply, 6 ) );
        else if ( rhythm.matches() )
            slots.get( 3 * BUCKETS + bucket ).add( groups( rhythm, 4 ) );
        else if ( line.trim().startsWith( "phase " ) || line.trim().startsWith( "milestone " ) || line.trim().startsWith( "supply: " )
                || line.trim().startsWith( "rhythm " ) )
            problems.add( "unparsable golden line: " + line );
    }

    private static List< List< String[] > > newSlots() {
        final List< List< String[] > > slots = new ArrayList<>();
        for ( int i = 0; i < 4 * BUCKETS; i++ )
            slots.add( new ArrayList< String[] >() );
        return slots;
    }

    private static String[][][] toArray( final List< List< String[] > > slots ) {
        final String[][][] result = new String[ slots.size() ][][];
        for ( int i = 0; i < result.length; i++ )
            result[ i ] = slots.get( i ).toArray( new String[ 0 ][] );
        return result;
    }

    private static String[] groups( final Matcher matcher, final int count ) {
        final String[] groups = new String[ count ];
        for ( int i = 0; i < count; i++ )
            groups[ i ] = matcher.group( i + 1 );
        return groups;
    }

    /** @return per player the row lines of each table, in order: tables of the player, then the rows of each */
    private static List< List< List< String > > > parseView( final String view ) {
        final List< List< List< String > > > players = new ArrayList<>();
        List< List< String > > tables = null;
        List< String > rows = null;
        boolean headerSeen = false;
        for ( final String line : view.split( "\n" ) ) {
            if ( line.startsWith( "player " ) ) {
                tables = new ArrayList<>();
                players.add( tables );
            } else if ( line.startsWith( "table: " ) && tables != null ) {
                rows = new ArrayList<>();
                tables.add( rows );
                headerSeen = false;
            } else if ( line.startsWith( "skipped (" ) ) {
                tables = null;
                rows = null;
            } else if ( rows != null && line.startsWith( "  " ) ) {
                if ( headerSeen )
                    rows.add( line );
                else
                    headerSeen = true; // first indented line of a table is the header row
            }
        }
        return players;
    }
}
