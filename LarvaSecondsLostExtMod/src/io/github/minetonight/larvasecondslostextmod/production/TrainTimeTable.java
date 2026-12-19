package io.github.minetonight.larvasecondslostextmod.production;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

/**
 * Train loops, warp gate cooldowns, research loops (all races) and unit costs per base build (epic 23, S07 and S26; F-14, F-21):
 * {@code larva-train-times.properties}, written by {@code LarvaTrainTimeTableCli} from Scelight's balance data and the measured
 * overrides in {@code knowhow/epic23-tp-spike/train-time-overrides.txt}.
 *
 * <p>A value holds from its first build to the next value's first build. Builds before the table's first build are not covered
 * (lookups return null); builds after the last measured build keep the last value and {@link #isMeasured(int)} says so, so the
 * analysis can count them.</p>
 */
public final class TrainTimeTable {

    /** Class path resource next to this module's other tables. */
    public static final String RESOURCE = "/io/github/minetonight/larvasecondslostextmod/larva-train-times.properties";

    /** Key prefixes. */
    public static final String TRAIN = "train.";

    public static final String WARP_GATE = "warpgate.";

    public static final String RESEARCH = "research.";

    /** {@code cost.<Unit>=<firstBuild>:<minerals>/<gas>,…} (S26, P5). */
    public static final String COST = "cost.";

    /** {@code default.<ProductionGroup>=<Unit>}: the cost rate of a building that produced nothing (S26, P5). */
    public static final String DEFAULT_UNIT = "default.";

    /** {@code researchAt.<Upgrade>=<structure type>}: where a Protoss upgrade is researched (S26, P2). */
    public static final String RESEARCH_AT = "researchAt.";

    /**
     * {@code researchButton.<family>.<button>=<firstBuild>:<Upgrade>[,…]} (2026-12-19): the research a button of a research structure
     * starts where Scelight's balance data does not name it: a button it does not know (Frenzy, Hurricane Thrusters, Caduceus Reactor,
     * Interference Matrix, Microbial Shroud) has no name, and from 5.0.14 it names the lurker den's and the dark shrine's buttons after
     * other abilities. Only the button index is right.
     */
    public static final String RESEARCH_BUTTON = "researchButton.";

    static final String FIRST_BUILD = "builds.first";

    static final String LAST_MEASURED_BUILD = "builds.lastMeasured";

    static final String CHRONO_LOOPS = "chrono.loops";

    static final String CHRONO_FACTOR = "chrono.factor";

    /** Unit type names of the tracker that train as another table entry. */
    private static final Map< String, String > ALIASES = new HashMap<>();

    static {
        ALIASES.put( "GhostAlternate", "Ghost" );
        ALIASES.put( "GhostNova", "Ghost" );
    }

    private static TrainTimeTable packaged;

    private final Map< String, int[][] > rangesByKey;

    /** Unit → {firstBuild, minerals, gas} ranges. */
    private final Map< String, int[][] > costRangesByUnit;

    /** {@code default.} and {@code researchAt.} keys → value. */
    private final Map< String, String > names;

    private final int firstBuild;

    private final int lastMeasuredBuild;

    private final int chronoLoops;

    private final double chronoFactor;

    private TrainTimeTable( final Map< String, int[][] > rangesByKey, final Map< String, int[][] > costRangesByUnit, final Map< String, String > names,
            final int firstBuild, final int lastMeasuredBuild, final int chronoLoops, final double chronoFactor ) {
        this.rangesByKey = rangesByKey;
        this.costRangesByUnit = costRangesByUnit;
        this.names = names;
        this.firstBuild = firstBuild;
        this.lastMeasuredBuild = lastMeasuredBuild;
        this.chronoLoops = chronoLoops;
        this.chronoFactor = chronoFactor;
    }

    /** @return the table packaged with the module (read once) */
    public static synchronized TrainTimeTable packaged() {
        if ( packaged == null ) {
            try ( InputStream in = TrainTimeTable.class.getResourceAsStream( RESOURCE ) ) {
                if ( in == null )
                    throw new IllegalStateException( "Missing resource " + RESOURCE );
                final Properties properties = new Properties();
                properties.load( new InputStreamReader( in, StandardCharsets.UTF_8 ) );
                packaged = parse( properties );
            } catch ( final IOException e ) {
                throw new IllegalStateException( "Cannot read " + RESOURCE, e );
            }
        }
        return packaged;
    }

    /**
     * @param properties {@code train.<Unit>=<firstBuild>:<loops>[,<firstBuild>:<loops>…]}, the same for {@code warpgate.} and
     *            {@code research.}, {@code cost.<Unit>=<firstBuild>:<minerals>/<gas>[,…]}, {@code default.<Group>=<Unit>},
     *            {@code researchAt.<Upgrade>=<structure>}, plus {@code builds.first}, {@code builds.lastMeasured}, {@code chrono.loops},
     *            {@code chrono.factor}
     * @return the table
     * @throws IllegalArgumentException on a malformed entry
     */
    public static TrainTimeTable parse( final Properties properties ) {
        final Map< String, int[][] > ranges = new HashMap<>();
        final Map< String, int[][] > costs = new HashMap<>();
        final Map< String, String > names = new HashMap<>();
        for ( final String key : properties.stringPropertyNames() ) {
            final String value = properties.getProperty( key );
            if ( key.startsWith( TRAIN ) || key.startsWith( WARP_GATE ) || key.startsWith( RESEARCH ) )
                ranges.put( key, parseRanges( key, value, 1 ) );
            else if ( key.startsWith( COST ) )
                costs.put( key.substring( COST.length() ), parseRanges( key, value, 2 ) );
            else if ( key.startsWith( DEFAULT_UNIT ) || key.startsWith( RESEARCH_AT ) || key.startsWith( RESEARCH_BUTTON ) )
                names.put( key, value.trim() );
        }
        return new TrainTimeTable( ranges, costs, names, intOf( properties, FIRST_BUILD ), intOf( properties, LAST_MEASURED_BUILD ),
                intOf( properties, CHRONO_LOOPS ), Double.parseDouble( required( properties, CHRONO_FACTOR ) ) );
    }

    /** @param values 1 ({@code build:loops}) or 2 ({@code build:minerals/gas}) */
    private static int[][] parseRanges( final String key, final String value, final int values ) {
        final List< int[] > ranges = new ArrayList<>();
        for ( final String part : value.split( "," ) ) {
            final String[] pair = part.trim().split( ":" );
            final String[] amounts = pair.length == 2 ? pair[ 1 ].trim().split( "/" ) : new String[ 0 ];
            if ( pair.length != 2 || amounts.length != values )
                throw new IllegalArgumentException( "Malformed range '" + part + "' of " + key );
            final int[] range = new int[ 1 + values ];
            range[ 0 ] = Integer.parseInt( pair[ 0 ].trim() );
            for ( int i = 0; i < values; i++ )
                range[ 1 + i ] = Integer.parseInt( amounts[ i ].trim() );
            if ( !ranges.isEmpty() && range[ 0 ] <= ranges.get( ranges.size() - 1 )[ 0 ] )
                throw new IllegalArgumentException( "Ranges of " + key + " must ascend" );
            ranges.add( range );
        }
        return ranges.toArray( new int[ ranges.size() ][] );
    }

    private static String required( final Properties properties, final String key ) {
        final String value = properties.getProperty( key );
        if ( value == null )
            throw new IllegalArgumentException( "Missing " + key );
        return value.trim();
    }

    private static int intOf( final Properties properties, final String key ) {
        return Integer.parseInt( required( properties, key ) );
    }

    /**
     * @param unit the tracker unit type name of a trained unit
     * @param baseBuild the replay's base build
     * @return the loops from the start of training to the birth (the spacing of back-to-back births), or null when unknown
     */
    public Integer trainLoops( final String unit, final int baseBuild ) {
        final String name = ALIASES.containsKey( unit ) ? ALIASES.get( unit ) : unit;
        return lookup( TRAIN + name, baseBuild );
    }

    /** @return the warp gate cooldown after a warp-in of the unit, or null when unknown */
    public Integer warpGateCooldownLoops( final String unit, final int baseBuild ) {
        return lookup( WARP_GATE + unit, baseBuild );
    }

    /** @return the research loops of an upgrade ({@code Upgrade} event name), or null when unknown */
    public Integer researchLoops( final String upgrade, final int baseBuild ) {
        return lookup( RESEARCH + upgrade, baseBuild );
    }

    /**
     * @param unit the tracker unit type name of a trained or warped-in unit
     * @param baseBuild the replay's base build
     * @return {minerals, gas}, or null when unknown
     */
    public int[] costOf( final String unit, final int baseBuild ) {
        final int[][] ranges = costRangesByUnit.get( ALIASES.containsKey( unit ) ? ALIASES.get( unit ) : unit );
        if ( ranges == null || !covers( baseBuild ) )
            return null;
        int[] cost = null;
        for ( final int[] range : ranges )
            if ( range[ 0 ] <= baseBuild )
                cost = new int[] { range[ 1 ], range[ 2 ] };
        return cost;
    }

    /** @return the group's most produced unit (the cost rate of a building that produced nothing), or null */
    public String defaultUnitOf( final ProductionGroup group ) {
        return names.get( DEFAULT_UNIT + group.name() );
    }

    /** @return the research ability (structure family) of the upgrade ({@code Upgrade} event name), or null */
    public String researchStructureOf( final String upgrade ) {
        return names.get( RESEARCH_AT + upgrade );
    }

    /** @return the upgrade the button of the research family starts at the build, or null */
    public String researchOfButton( final String family, final int button, final int baseBuild ) {
        final String value = names.get( RESEARCH_BUTTON + family + '.' + button );
        if ( value == null )
            return null;
        String upgrade = null;
        for ( final String range : value.split( "," ) ) {
            final int colon = range.indexOf( ':' );
            if ( colon > 0 && Integer.parseInt( range.substring( 0, colon ).trim() ) <= baseBuild )
                upgrade = range.substring( colon + 1 ).trim();
        }
        return upgrade;
    }

    /** @return whether a button with this index starts a research on some research family at some build */
    public boolean isResearchButton( final int button ) {
        final String suffix = "." + button;
        for ( final String key : names.keySet() )
            if ( key.startsWith( RESEARCH_BUTTON ) && key.endsWith( suffix ) )
                return true;
        return false;
    }

    /** @return the value of the key at the build, or null for an unknown key or a build before the table */
    public Integer lookup( final String key, final int baseBuild ) {
        final int[][] ranges = rangesByKey.get( key );
        if ( ranges == null || !covers( baseBuild ) )
            return null;
        Integer value = null;
        for ( final int[] range : ranges )
            if ( range[ 0 ] <= baseBuild )
                value = Integer.valueOf( range[ 1 ] );
        return value;
    }

    /** @return true from the table's first build on */
    public boolean covers( final int baseBuild ) {
        return baseBuild >= firstBuild;
    }

    /** @return true for a covered build up to the last build whose times were measured */
    public boolean isMeasured( final int baseBuild ) {
        return covers( baseBuild ) && baseBuild <= lastMeasuredBuild;
    }

    public int getFirstBuild() {
        return firstBuild;
    }

    public int getLastMeasuredBuild() {
        return lastMeasuredBuild;
    }

    /** @return a chrono boost's loops from the cast (F-14: 448) */
    public int getChronoLoops() {
        return chronoLoops;
    }

    /** @return the progress of a boosted loop (1.5) */
    public double getChronoFactor() {
        return chronoFactor;
    }

    /** @return every key, sorted */
    public List< String > getKeys() {
        final List< String > keys = new ArrayList<>( rangesByKey.keySet() );
        Collections.sort( keys );
        return keys;
    }

    /** @return the {firstBuild, value} ranges of the key, or null */
    public int[][] getRanges( final String key ) {
        final int[][] ranges = rangesByKey.get( key );
        return ranges == null ? null : ranges.clone();
    }
}
