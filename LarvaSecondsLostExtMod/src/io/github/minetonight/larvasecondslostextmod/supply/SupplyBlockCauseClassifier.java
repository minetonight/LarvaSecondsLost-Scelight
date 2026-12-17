package io.github.minetonight.larvasecondslostextmod.supply;

import io.github.minetonight.larvasecondslostextmod.LarvaGameClock;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The cause of a supply block (Epic 21, S03, section 3.1 and 3.2): the enemy's losses in the {@link #WINDOW_LOOPS} before the block,
 * counted only if the player would not have been blocked without them; the color by the most supply lost, ties purple > yellow >
 * orange (OQ-2); the side of a loss by the nearest town hall (OQ-3).
 */
public final class SupplyBlockCauseClassifier {

    /** Who is on whose side. */
    public interface Teams {
        /** @return true for the same player or teammates */
        boolean areAllies( int playerId, int otherPlayerId );
    }

    /** The cause window: one overlord egg (F-10). An overlord replaced at the loss would hatch just as it ends. */
    public static final int WINDOW_LOOPS = LarvaGameClock.OVERLORD_EGG_LOOPS;

    /** Losses this far back are named in a red zone's tooltip (OQ-4). */
    public static final int LOOK_BACK_LOOPS = LarvaGameClock.secondsToLoops( 30 );

    /** The cause of one zone and the losses around it. */
    public static final class Classification {

        private final SupplyBlockCause cause;

        private final List< SupplyLoss > causeLosses;

        private final List< SupplyLoss > lossesDuring;

        private final List< SupplyLoss > earlierLosses;

        Classification( final SupplyBlockCause cause, final List< SupplyLoss > causeLosses, final List< SupplyLoss > lossesDuring,
                final List< SupplyLoss > earlierLosses ) {
            this.cause = cause;
            this.causeLosses = Collections.unmodifiableList( causeLosses );
            this.lossesDuring = Collections.unmodifiableList( lossesDuring );
            this.earlierLosses = Collections.unmodifiableList( earlierLosses );
        }

        public SupplyBlockCause getCause() {
            return cause;
        }

        /** @return the losses in the window that caused the block (empty when red) */
        public List< SupplyLoss > getCauseLosses() {
            return causeLosses;
        }

        /** @return losses while the zone lasted (after its first sample) */
        public List< SupplyLoss > getLossesDuring() {
            return lossesDuring;
        }

        /** @return red zones: losses 18 to 30 s before the start, or in the window but without effect */
        public List< SupplyLoss > getEarlierLosses() {
            return earlierLosses;
        }
    }

    private final int playerId;

    private final List< TownHall > townHalls;

    private final Teams teams;

    private final int windowLoops;

    /**
     * @param playerId the player whose blocks are classified
     * @param townHalls town halls of every player
     * @param teams who is allied
     */
    public SupplyBlockCauseClassifier( final int playerId, final List< TownHall > townHalls, final Teams teams ) {
        this( playerId, townHalls, teams, WINDOW_LOOPS );
    }

    /**
     * @param windowLoops the cause window: an overlord egg, or the build time of a depot or pylon (epic 23, 3.6)
     */
    public SupplyBlockCauseClassifier( final int playerId, final List< TownHall > townHalls, final Teams teams, final int windowLoops ) {
        this.playerId = playerId;
        this.townHalls = townHalls;
        this.teams = teams;
        this.windowLoops = windowLoops;
    }

    /** @return the cause window in loops */
    public int getWindowLoops() {
        return windowLoops;
    }

    /** @return true if an enemy killed it (no killer, the player or an ally: not a loss) */
    public boolean isEnemyKill( final Integer killerPlayerId ) {
        return killerPlayerId != null && !teams.areAllies( playerId, killerPlayerId.intValue() );
    }

    /** @return the side of a point at a loop: nearer an enemy town hall than any own or allied one is the enemy side */
    public SupplyLoss.Side sideOf( final int x, final int y, final int loop ) {
        double own = nearest( x, y, loop, true, true );
        double enemy = nearest( x, y, loop, false, true );
        if ( Double.isInfinite( own ) || Double.isInfinite( enemy ) ) {
            own = nearest( x, y, loop, true, false );
            enemy = nearest( x, y, loop, false, false );
        }
        return enemy < own ? SupplyLoss.Side.ENEMY : SupplyLoss.Side.OWN;
    }

    /** @param aliveOnly false: the starting town halls (built at loop 0), whatever happened to them */
    private double nearest( final int x, final int y, final int loop, final boolean ownSide, final boolean aliveOnly ) {
        double best = Double.POSITIVE_INFINITY;
        for ( final TownHall townHall : townHalls ) {
            if ( teams.areAllies( playerId, townHall.getOwnerPlayerId() ) != ownSide )
                continue;
            if ( aliveOnly ? !townHall.isAliveAt( loop ) : townHall.getFromLoop() > 0 )
                continue;
            final double dx = townHall.getX() - x;
            final double dy = townHall.getY() - y;
            best = Math.min( best, dx * dx + dy * dy );
        }
        return best;
    }

    /** @return the zone's cause; MAXED and OPENING zones keep their kind */
    public Classification classify( final SupplyZone zone, final List< SupplyLoss > losses ) {
        final int firstLoop = zone.getFirstSample().getLoop();
        final List< SupplyLoss > window = new ArrayList<>();
        final List< SupplyLoss > during = new ArrayList<>();
        final List< SupplyLoss > earlier = new ArrayList<>();
        for ( final SupplyLoss loss : losses ) {
            if ( loss.getLoop() >= zone.getStartLoop() - windowLoops && loss.getLoop() < firstLoop )
                window.add( loss );
            else if ( loss.getLoop() >= firstLoop && loss.getLoop() < zone.getEndLoop() )
                during.add( loss );
            else if ( loss.getLoop() >= zone.getStartLoop() - LOOK_BACK_LOOPS && loss.getLoop() < zone.getStartLoop() - windowLoops )
                earlier.add( loss );
        }
        if ( zone.getKind() == SupplyZone.Kind.MAXED )
            return new Classification( SupplyBlockCause.MAXED, Collections.< SupplyLoss >emptyList(), during, Collections.< SupplyLoss >emptyList() );
        if ( zone.getKind() == SupplyZone.Kind.OPENING )
            return new Classification( SupplyBlockCause.OPENING, Collections.< SupplyLoss >emptyList(), during, Collections.< SupplyLoss >emptyList() );
        if ( window.isEmpty() || !mattered( zone.getFirstSample(), window ) ) {
            final List< SupplyLoss > named = new ArrayList<>( window );
            named.addAll( earlier );
            return new Classification( SupplyBlockCause.FORGOT, Collections.< SupplyLoss >emptyList(), during, named );
        }
        return new Classification( colorOf( window ), window, during, Collections.< SupplyLoss >emptyList() );
    }

    /** @return true if the player would not be blocked at the first sample without these losses */
    static boolean mattered( final SupplySample first, final List< SupplyLoss > window ) {
        int lost = 0;
        for ( final SupplyLoss loss : window )
            lost += loss.getSupply();
        return !SupplyBlockDetector.isBlocked( first.getUsed(), Math.min( first.getMade() + lost, SupplyUnits.MAX_CAP ) );
    }

    /** @return the color with the most lost supply; ties purple, then yellow, then orange */
    static SupplyBlockCause colorOf( final List< SupplyLoss > window ) {
        int townHalls = 0;
        int home = 0;
        int enemySide = 0;
        for ( final SupplyLoss loss : window ) {
            if ( loss.getKind() == SupplyLoss.Kind.TOWN_HALL )
                townHalls += loss.getSupply();
            else if ( loss.getSide() == SupplyLoss.Side.OWN )
                home += loss.getSupply();
            else
                enemySide += loss.getSupply();
        }
        if ( townHalls >= home && townHalls >= enemySide )
            return SupplyBlockCause.TOWN_HALL_LOST;
        return home >= enemySide ? SupplyBlockCause.PROVIDER_LOST_AT_HOME : SupplyBlockCause.PROVIDER_LOST_FAR;
    }
}
