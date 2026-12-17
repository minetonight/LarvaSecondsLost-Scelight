package io.github.minetonight.larvasecondslostextmod.rhythm;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Every larva of one player, the egg starts, and what each egg became (Epic 22, S02). Answers "how many larva did the player have at
 * loop L" from a step function built once: a birth at L counts from L, an end at L stops counting at L.
 */
public final class PlayerLarvaLives {

    private final int playerId;

    private final List< LarvaLife > lives;

    private final List< EggStart > eggStarts;

    private final Map< Integer, List< String > > hatchedTypesByEggTag;

    private final Map< Integer, Integer > eggDeathLoopByTag;

    private final int eggStartsWithoutBirth;

    private final int otherEnds;

    private final List< int[] > droneEggs;

    /** Loops where the larva count changes, ascending. */
    private final int[] changeLoops;

    /** Larva count from {@code changeLoops[i]} until the next change. */
    private final int[] countFrom;

    /** Intervals with no larva, sorted and disjoint; the last one is open-ended. */
    private final List< int[] > noLarvaIntervals;

    public PlayerLarvaLives( final int playerId, final List< LarvaLife > lives, final List< EggStart > eggStarts,
            final Map< Integer, List< String > > hatchedTypesByEggTag, final Map< Integer, Integer > eggDeathLoopByTag,
            final int eggStartsWithoutBirth, final int otherEnds ) {
        this( playerId, lives, eggStarts, hatchedTypesByEggTag, eggDeathLoopByTag, eggStartsWithoutBirth, otherEnds, Collections.< int[] >emptyList() );
    }

    /** @param droneEggs {egg start, drone birth} of every egg that hatched a drone: the drones in production (2026-12-17) */
    public PlayerLarvaLives( final int playerId, final List< LarvaLife > lives, final List< EggStart > eggStarts,
            final Map< Integer, List< String > > hatchedTypesByEggTag, final Map< Integer, Integer > eggDeathLoopByTag,
            final int eggStartsWithoutBirth, final int otherEnds, final List< int[] > droneEggs ) {
        this.droneEggs = Collections.unmodifiableList( new ArrayList<>( droneEggs ) );
        this.playerId = playerId;
        final List< LarvaLife > sortedLives = new ArrayList<>( lives );
        Collections.sort( sortedLives, new Comparator< LarvaLife >() {
            @Override
            public int compare( final LarvaLife left, final LarvaLife right ) {
                return left.getBirthLoop() != right.getBirthLoop() ? Integer.compare( left.getBirthLoop(), right.getBirthLoop() )
                        : Integer.compare( left.getTag(), right.getTag() );
            }
        } );
        this.lives = Collections.unmodifiableList( sortedLives );
        final List< EggStart > sortedEggs = new ArrayList<>( eggStarts );
        Collections.sort( sortedEggs, new Comparator< EggStart >() {
            @Override
            public int compare( final EggStart left, final EggStart right ) {
                return left.getLoop() != right.getLoop() ? Integer.compare( left.getLoop(), right.getLoop() )
                        : Integer.compare( left.getTag(), right.getTag() );
            }
        } );
        this.eggStarts = Collections.unmodifiableList( sortedEggs );
        this.hatchedTypesByEggTag = Collections.unmodifiableMap( new LinkedHashMap<>( hatchedTypesByEggTag ) );
        this.eggDeathLoopByTag = Collections.unmodifiableMap( new HashMap<>( eggDeathLoopByTag ) );
        this.eggStartsWithoutBirth = eggStartsWithoutBirth;
        this.otherEnds = otherEnds;

        final TreeMap< Integer, Integer > delta = new TreeMap<>();
        for ( final LarvaLife life : sortedLives ) {
            add( delta, life.getBirthLoop(), 1 );
            add( delta, life.getEndLoop(), -1 );
        }
        changeLoops = new int[ delta.size() ];
        countFrom = new int[ delta.size() ];
        final List< int[] > zero = new ArrayList<>();
        int count = 0;
        int zeroStart = 0;
        int i = 0;
        for ( final Map.Entry< Integer, Integer > entry : delta.entrySet() ) {
            final int loop = entry.getKey().intValue();
            if ( count == 0 && loop > zeroStart )
                zero.add( new int[] { zeroStart, loop } );
            count += entry.getValue().intValue();
            changeLoops[ i ] = loop;
            countFrom[ i ] = count;
            i++;
            if ( count == 0 )
                zeroStart = loop;
        }
        if ( count == 0 )
            zero.add( new int[] { zeroStart, Integer.MAX_VALUE } );
        noLarvaIntervals = Collections.unmodifiableList( zero );
    }

    private static void add( final TreeMap< Integer, Integer > delta, final int loop, final int change ) {
        final Integer old = delta.get( Integer.valueOf( loop ) );
        delta.put( Integer.valueOf( loop ), Integer.valueOf( ( old == null ? 0 : old.intValue() ) + change ) );
    }

    public int getPlayerId() {
        return playerId;
    }

    /** @return every larva, sorted by birth */
    public List< LarvaLife > getLives() {
        return lives;
    }

    /** @return every egg start, sorted by loop (also the ones whose larva birth was not seen) */
    /** @return {egg start, drone birth} loops of every egg that hatched a drone */
    public List< int[] > getDroneEggs() {
        return droneEggs;
    }

    public List< EggStart > getEggStarts() {
        return eggStarts;
    }

    /** @return the unit types hatched from each egg tag, in birth order (a zergling egg gives two) */
    public Map< Integer, List< String > > getHatchedTypesByEggTag() {
        return hatchedTypesByEggTag;
    }

    /** @return the death loop of each egg that died */
    public Map< Integer, Integer > getEggDeathLoopByTag() {
        return eggDeathLoopByTag;
    }

    public int getEggStartsWithoutBirth() {
        return eggStartsWithoutBirth;
    }

    public int getOtherEnds() {
        return otherEnds;
    }

    /** @return the player's larva at {@code loop} */
    public int larvaCountAt( final int loop ) {
        int low = 0;
        int high = changeLoops.length - 1;
        int found = -1;
        while ( low <= high ) {
            final int mid = ( low + high ) >>> 1;
            if ( changeLoops[ mid ] <= loop ) {
                found = mid;
                low = mid + 1;
            } else
                high = mid - 1;
        }
        return found < 0 ? 0 : countFrom[ found ];
    }

    /** @return the loops of {@code [from, to)} in which the player had no larva */
    public int noLarvaLoops( final int from, final int to ) {
        return LoopIntervals.overlap( noLarvaIntervals, from, to );
    }

    /** @return the intervals with no larva, sorted and disjoint (the last one ends at {@code Integer.MAX_VALUE}) */
    public List< int[] > getNoLarvaIntervals() {
        return noLarvaIntervals;
    }
}
