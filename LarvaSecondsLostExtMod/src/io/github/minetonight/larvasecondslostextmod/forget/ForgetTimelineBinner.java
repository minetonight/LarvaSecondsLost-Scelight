package io.github.minetonight.larvasecondslostextmod.forget;

import io.github.minetonight.larvasecondslostextmod.LarvaGameClock;
import io.github.minetonight.larvasecondslostextmod.forget.ForgetContextCollector.Hall;
import io.github.minetonight.larvasecondslostextmod.forget.ForgetContextCollector.Kind;
import io.github.minetonight.larvasecondslostextmod.forget.ForgetContextCollector.Order;
import io.github.minetonight.larvasecondslostextmod.forget.ForgetContextCollector.Spot;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Cuts one player's game into slices of {@link #BIN_LOOPS} loops and writes, per slice, how many hatcheries sat at 3 larva and
 * what was going on: phase, minerals, supply, camera, enemy near the bases, army out on the map, recent actions by kind
 * (dev-only coaching analysis). One CSV row per slice, header {@link #HEADER}.
 */
public final class ForgetTimelineBinner {

    /** Slice length: 32 loops, about 1.4 s on the game clock. */
    public static final int BIN_LOOPS = 32;

    /** A spot within this many cells of an own town hall is "at home". */
    static final double HOME_RADIUS = 20;

    /** Header of the slice rows. */
    public static final String HEADER = "#bin,file,loop,phase,hatcheries,saturated,minerals,supply,loopsSinceBlockEnd,lastBlockKind,camOwnDist,"
            + "camEnemyDist,enemyAtHome,armyFightingAway,armyOrdersAway,larvaOrders,buildOrders,creepOrders,injectOrders,armyOrders,"
            + "otherOrders,actions,loopsSinceEgg,eggs";

    /** A completed hatchery's alive span and its 3+ larva windows ({start, end} loop pairs). */
    public static final class HatchSpan {
        final int start;
        final int end;
        final List< int[] > saturated;

        /**
         * @param start completion loop
         * @param end destruction loop or the game end
         * @param saturated 3+ larva windows as {start, end}
         */
        public HatchSpan( final int start, final int end, final List< int[] > saturated ) {
            this.start = start;
            this.end = end;
            this.saturated = saturated;
        }

        boolean alive( final int loop ) {
            return start <= loop && loop < end;
        }

        boolean saturatedAt( final int loop ) {
            for ( final int[] w : saturated )
                if ( w[ 0 ] <= loop && loop < w[ 1 ] )
                    return true;
            return false;
        }
    }

    /** A supply zone: {@code kind} O opening, F forgot, L caused by a loss, M maxed. */
    public static final class SupplySpan {
        final int start;
        final int end;
        final char kind;

        /**
         * @param start start loop
         * @param end end loop
         * @param kind O, F, L or M
         */
        public SupplySpan( final int start, final int end, final char kind ) {
            this.start = start;
            this.end = end;
            this.kind = kind;
        }
    }

    /** Minerals on hand at a loop. */
    public interface Minerals {
        /**
         * @param loop the loop
         * @return minerals of the latest sample at or before the loop, or -1
         */
        int at( int loop );
    }

    private static final int PRESENCE_WINDOW = LarvaGameClock.secondsToLoops( 10 );

    private static final int ACTION_WINDOW = LarvaGameClock.secondsToLoops( 8 );

    private ForgetTimelineBinner() {
    }

    /**
     * @param file replay file name
     * @param context the player's collected context
     * @param hatches the player's completed hatcheries
     * @param phaseStarts start loop of Early, Mid, Late, End (-1 when not reached)
     * @param supply the player's supply zones in loop order
     * @param minerals minerals lookup
     * @param endLoop last loop to cover
     * @return one row per slice with at least one hatchery
     */
    public static List< String > rows( final String file, final ForgetContextCollector context, final List< HatchSpan > hatches,
            final int[] phaseStarts, final List< SupplySpan > supply, final Minerals minerals, final int endLoop ) {
        final int[] enemyAtHome = loops( spotsNearHome( context.enemyPresence, context.ownHalls, true ) );
        final int[] armyAway = loops( spotsNearHome( context.ownArmyFighting, context.ownHalls, false ) );
        final int[] armyOrdersAway = loops( ordersAway( context.orders, context.ownHalls ) );
        final int[][] byKind = new int[ Kind.values().length ][];
        for ( final Kind kind : Kind.values() )
            byKind[ kind.ordinal() ] = loops( ordersOf( context.orders, kind ) );
        final int[] actions = toArray( context.actions );
        final int[] eggs = toArray( context.eggStarts );

        final List< String > rows = new ArrayList<>();
        int cameraIndex = -1;
        for ( int binStart = 0; binStart < endLoop; binStart += BIN_LOOPS ) {
            final int t = binStart + BIN_LOOPS / 2;
            int alive = 0;
            int saturated = 0;
            for ( final HatchSpan hatch : hatches )
                if ( hatch.alive( t ) ) {
                    alive++;
                    if ( hatch.saturatedAt( t ) )
                        saturated++;
                }
            if ( alive == 0 )
                continue;
            while ( cameraIndex + 1 < context.camera.size() && context.camera.get( cameraIndex + 1 ).loop <= t )
                cameraIndex++;
            final Spot cam = cameraIndex < 0 ? null : context.camera.get( cameraIndex );
            final StringBuilder row = new StringBuilder( "bin," ).append( file ).append( ',' ).append( binStart ).append( ',' )
                    .append( phaseAt( phaseStarts, t ) ).append( ',' ).append( alive ).append( ',' ).append( saturated ).append( ',' )
                    .append( minerals.at( t ) ).append( ',' );
            appendSupply( row, supply, t );
            row.append( cam == null ? -1 : Math.round( nearest( context.ownHalls, cam.x, cam.y, t ) ) ).append( ',' )
                    .append( cam == null ? -1 : Math.round( nearest( context.enemyHalls, cam.x, cam.y, t ) ) ).append( ',' )
                    .append( count( enemyAtHome, t - PRESENCE_WINDOW, t ) ).append( ',' ).append( count( armyAway, t - PRESENCE_WINDOW, t ) )
                    .append( ',' ).append( count( armyOrdersAway, t - PRESENCE_WINDOW, t ) );
            for ( final Kind kind : Kind.values() )
                row.append( ',' ).append( count( byKind[ kind.ordinal() ], t - ACTION_WINDOW, t ) );
            row.append( ',' ).append( count( actions, t - ACTION_WINDOW, t ) ).append( ',' ).append( loopsSinceLast( eggs, t ) ).append( ',' )
                    .append( count( eggs, binStart, binStart + BIN_LOOPS - 1 ) );
            rows.add( row.toString() );
        }
        return rows;
    }

    private static void appendSupply( final StringBuilder row, final List< SupplySpan > supply, final int t ) {
        char now = '-';
        int sinceEnd = -1;
        char lastKind = '-';
        for ( final SupplySpan span : supply ) {
            if ( span.start <= t && t < span.end )
                now = span.kind;
            if ( span.end <= t && ( span.kind == 'F' || span.kind == 'L' ) ) {
                sinceEnd = t - span.end;
                lastKind = span.kind;
            }
        }
        row.append( now ).append( ',' ).append( sinceEnd ).append( ',' ).append( lastKind ).append( ',' );
    }

    private static int phaseAt( final int[] phaseStarts, final int t ) {
        int phase = 0;
        for ( int i = 1; i < phaseStarts.length; i++ )
            if ( phaseStarts[ i ] >= 0 && phaseStarts[ i ] <= t )
                phase = i;
        return phase;
    }

    private static List< Integer > spotsNearHome( final List< Spot > spots, final List< Hall > halls, final boolean wantHome ) {
        final List< Integer > result = new ArrayList<>();
        for ( final Spot spot : spots ) {
            final double d = nearest( halls, spot.x, spot.y, spot.loop );
            if ( wantHome == ( d <= HOME_RADIUS ) )
                result.add( Integer.valueOf( spot.loop ) );
        }
        return result;
    }

    private static List< Integer > ordersAway( final List< Order > orders, final List< Hall > halls ) {
        final List< Integer > result = new ArrayList<>();
        for ( final Order order : orders )
            if ( order.kind == Kind.ARMY && !Double.isNaN( order.x ) && nearest( halls, order.x, order.y, order.loop ) > HOME_RADIUS )
                result.add( Integer.valueOf( order.loop ) );
        return result;
    }

    private static List< Integer > ordersOf( final List< Order > orders, final Kind kind ) {
        final List< Integer > result = new ArrayList<>();
        for ( final Order order : orders )
            if ( order.kind == kind )
                result.add( Integer.valueOf( order.loop ) );
        return result;
    }

    /** @return distance in cells to the nearest town hall alive at the loop, or 999 when none */
    static double nearest( final List< Hall > halls, final double x, final double y, final int loop ) {
        double best = 999;
        for ( final Hall hall : halls )
            if ( hall.aliveAt( loop ) )
                best = Math.min( best, Math.hypot( hall.x - x, hall.y - y ) );
        return best;
    }

    private static int[] loops( final List< Integer > list ) {
        final int[] array = toArray( list );
        Arrays.sort( array );
        return array;
    }

    private static int[] toArray( final List< Integer > list ) {
        final int[] array = new int[ list.size() ];
        for ( int i = 0; i < array.length; i++ )
            array[ i ] = list.get( i ).intValue();
        Arrays.sort( array );
        return array;
    }

    /** @return how many values lie in [from, to] */
    static int count( final int[] sorted, final int from, final int to ) {
        return upperBound( sorted, to ) - upperBound( sorted, from - 1 );
    }

    private static int loopsSinceLast( final int[] sorted, final int t ) {
        final int i = upperBound( sorted, t ) - 1;
        return i < 0 ? -1 : t - sorted[ i ];
    }

    /** @return index of the first value greater than {@code value} */
    private static int upperBound( final int[] sorted, final int value ) {
        int lo = 0;
        int hi = sorted.length;
        while ( lo < hi ) {
            final int mid = ( lo + hi ) >>> 1;
            if ( sorted[ mid ] <= value )
                lo = mid + 1;
            else
                hi = mid;
        }
        return lo;
    }
}
