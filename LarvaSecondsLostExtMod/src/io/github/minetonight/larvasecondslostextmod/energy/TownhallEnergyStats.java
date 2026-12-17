package io.github.minetonight.larvasecondslostextmod.energy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * One energy townhall's numbers over a window of loops (epic 23, 3.5): the yellow and red zones, the energy missed at the cap, the
 * casts per ability, the energy spent and left, and the energy wait. The window is cut to the townhall's energy life and to the loop
 * up to which casts are known.
 */
public final class TownhallEnergyStats {

    /** One wait: from the loop the townhall had 50 energy to its next cast. */
    public static final class Wait {

        private final int readyLoop;

        private final TownhallCast cast;

        Wait( final int readyLoop, final TownhallCast cast ) {
            this.readyLoop = readyLoop;
            this.cast = cast;
        }

        public int getReadyLoop() {
            return readyLoop;
        }

        /** @return the cast that ended the wait */
        public TownhallCast getCast() {
            return cast;
        }

        public int getLoops() {
            return cast.getLoop() - readyLoop;
        }
    }

    private final EnergyTownhall townhall;

    private final int from;

    private final int to;

    private final List< int[] > yellow;

    private final List< int[] > red;

    private final Map< TownhallAbility, Integer > castsByAbility;

    private final int castCount;

    private final double energyLeft;

    private final List< Wait > waits;

    private final int pendingWaitLoops;

    private TownhallEnergyStats( final EnergyTownhall townhall, final int from, final int to, final List< int[] > yellow, final List< int[] > red,
            final Map< TownhallAbility, Integer > castsByAbility, final int castCount, final double energyLeft, final List< Wait > waits,
            final int pendingWaitLoops ) {
        this.townhall = townhall;
        this.from = from;
        this.to = to;
        this.yellow = yellow;
        this.red = red;
        this.castsByAbility = castsByAbility;
        this.castCount = castCount;
        this.energyLeft = energyLeft;
        this.waits = waits;
        this.pendingWaitLoops = pendingWaitLoops;
    }

    /**
     * @param townhall the townhall, its casts resolved
     * @param windowFrom first loop of the window (a phase start, or 0)
     * @param windowTo loop after the window
     * @param knownUntil casts are known before this loop (the last decoded game event); zones stop there
     * @return the numbers over the window
     */
    public static TownhallEnergyStats of( final EnergyTownhall townhall, final int windowFrom, final int windowTo, final int knownUntil ) {
        final EnergyTimeline timeline = townhall.getTimeline();
        final int from = Math.max( windowFrom, timeline.getStartLoop() );
        final int to = Math.max( from, Math.min( Math.min( windowTo, timeline.getEndLoop() ), knownUntil ) );
        final List< int[] > yellow = clip( timeline.belowCapIntervals( TownhallEnergyRules.CAST_COST, to ), from, to );
        final List< int[] > red = clip( timeline.capIntervals( to ), from, to );
        final Map< TownhallAbility, Integer > byAbility = new EnumMap<>( TownhallAbility.class );
        final List< Wait > waits = new ArrayList<>();
        int count = 0;
        int readyLoop = readyAfter( timeline, 0 );
        int spendIndex = 0;
        for ( final TownhallCast cast : townhall.getCasts() ) {
            if ( cast.getLoop() >= to )
                break;
            spendIndex++;
            if ( cast.getLoop() >= from ) {
                count++;
                final Integer old = byAbility.get( cast.getAbility() );
                byAbility.put( cast.getAbility(), Integer.valueOf( old == null ? 1 : old.intValue() + 1 ) );
                if ( readyLoop <= cast.getLoop() )
                    waits.add( new Wait( readyLoop, cast ) );
            }
            readyLoop = readyAfter( timeline, spendIndex );
        }
        final int pending = readyLoop < to ? to - Math.max( readyLoop, from ) : 0;
        return new TownhallEnergyStats( townhall, from, to, yellow, red, byAbility, count, timeline.energyAt( Math.max( from, to - 1 ) ), waits,
                Math.max( 0, pending ) );
    }

    /** @return the loop the townhall has 50 energy again after the spend (0: from its start) */
    private static int readyAfter( final EnergyTimeline timeline, final int segment ) {
        return timeline.segmentStart( segment ) + timeline.loopsToRegenerate( TownhallEnergyRules.CAST_COST - timeline.segmentStartEnergy( segment ) );
    }

    private static List< int[] > clip( final List< int[] > intervals, final int from, final int to ) {
        final List< int[] > result = new ArrayList<>();
        for ( final int[] interval : intervals ) {
            final int a = Math.max( from, interval[ 0 ] );
            final int b = Math.min( to, interval[ 1 ] );
            if ( a < b )
                result.add( new int[] { a, b } );
        }
        return Collections.unmodifiableList( result );
    }

    private static int loopsOf( final List< int[] > intervals ) {
        int loops = 0;
        for ( final int[] interval : intervals )
            loops += interval[ 1 ] - interval[ 0 ];
        return loops;
    }

    public EnergyTownhall getTownhall() {
        return townhall;
    }

    /** @return the window's first loop, cut to the energy life */
    public int getFrom() {
        return from;
    }

    /** @return the loop after the window, cut to the energy life and the known casts */
    public int getTo() {
        return to;
    }

    /** @return {@code [from, to)} with 50 energy or more and below 200 */
    public List< int[] > getYellow() {
        return yellow;
    }

    /** @return {@code [from, to)} at 200 energy */
    public List< int[] > getRed() {
        return red;
    }

    public int getYellowLoops() {
        return loopsOf( yellow );
    }

    public int getRedLoops() {
        return loopsOf( red );
    }

    /** @return regeneration lost at the cap: red loops × 0.03515625 (OQ-8) */
    public double getEnergyMissed() {
        return getRedLoops() * townhall.getTimeline().getPerLoop();
    }

    /** @return casts of the ability in the window */
    public int getCasts( final TownhallAbility ability ) {
        final Integer count = castsByAbility.get( ability );
        return count == null ? 0 : count.intValue();
    }

    public int getCastCount() {
        return castCount;
    }

    public double getEnergySpent() {
        return castCount * TownhallEnergyRules.CAST_COST;
    }

    /** @return the energy at the window's last loop */
    public double getEnergyLeft() {
        return energyLeft;
    }

    /** @return the waits that ended with a cast in the window */
    public List< Wait > getWaits() {
        return Collections.unmodifiableList( waits );
    }

    /** @return the mean wait in loops, or null without a wait */
    public Double getMeanWaitLoops() {
        if ( waits.isEmpty() )
            return null;
        long sum = 0;
        for ( final Wait wait : waits )
            sum += wait.getLoops();
        return Double.valueOf( (double) sum / waits.size() );
    }

    /**
     * The waits that only casts of one ability end (S26, P3's MULE-only variant): from the loop the townhall had 50 energy after its
     * previous cast of the ability to the next one; other casts in between do not end the wait.
     *
     * @param ability the ability whose casts end a wait
     * @return the waits that ended with a cast of the ability in the window
     */
    public List< Wait > waitsEndedBy( final TownhallAbility ability ) {
        final EnergyTimeline timeline = townhall.getTimeline();
        final List< Wait > result = new ArrayList<>();
        int readyLoop = readyAfter( timeline, 0 );
        int spendIndex = 0;
        for ( final TownhallCast cast : townhall.getCasts() ) {
            if ( cast.getLoop() >= to )
                break;
            spendIndex++;
            if ( cast.getAbility() != ability )
                continue;
            if ( cast.getLoop() >= from && readyLoop <= cast.getLoop() )
                result.add( new Wait( readyLoop, cast ) );
            readyLoop = readyAfter( timeline, spendIndex );
        }
        return Collections.unmodifiableList( result );
    }

    /** @return loops from the last time the townhall had 50 energy to the window's end without a cast */
    public int getPendingWaitLoops() {
        return pendingWaitLoops;
    }
}
