package io.github.minetonight.larvasecondslostextmod.production;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * One production structure from its {@code UnitDone} (loop 0 for the starting townhall) to its death, the player's leave or the replay
 * end (epic 23, 3.2), with its type changes, positions and busy or flying spans. A structure that never finished has no life.
 */
public final class StructureLife {

    /** Why the life ended. */
    public enum EndReason {
        DIED, END
    }

    private static final Comparator< StructureSpan > BY_START = new Comparator< StructureSpan >() {
        @Override
        public int compare( final StructureSpan a, final StructureSpan b ) {
            return a.getStart() != b.getStart() ? Integer.compare( a.getStart(), b.getStart() ) : a.getKind().compareTo( b.getKind() );
        }
    };

    private final int tag;

    private final int playerId;

    private final ProductionGroup group;

    private final int start;

    private final int end;

    private final EndReason endReason;

    private final String startType;

    private final List< Integer > changeLoops = new ArrayList<>();

    private final List< String > changeTypes = new ArrayList<>();

    /** {loop, x, y}; x is {@link Integer#MIN_VALUE} when the position after a landing is unknown. */
    private final List< int[] > positions = new ArrayList<>();

    private final List< StructureSpan > spans = new ArrayList<>();

    private int placedLoop = -1;

    StructureLife( final int tag, final int playerId, final ProductionGroup group, final int start, final int end, final EndReason endReason,
            final String startType ) {
        this.tag = tag;
        this.playerId = playerId;
        this.group = group;
        this.start = start;
        this.end = end;
        this.endReason = endReason;
        this.startType = startType;
    }

    /** The {@code UnitInit} loop (0 for the starting townhall); set when the life is built. */
    void setPlacedLoop( final int loop ) {
        placedLoop = loop;
    }

    void addTypeChange( final int loop, final String type ) {
        changeLoops.add( Integer.valueOf( loop ) );
        changeTypes.add( type );
    }

    void addPosition( final int loop, final int x, final int y ) {
        positions.add( new int[] { loop, x, y } );
    }

    /** Fills the position in force at the loop when it is unknown (a landing without a land command). */
    void learnPosition( final int loop, final int x, final int y ) {
        int[] found = null;
        for ( final int[] position : positions )
            if ( position[ 0 ] <= loop )
                found = position;
        if ( found != null && found[ 1 ] == Integer.MIN_VALUE ) {
            found[ 1 ] = x;
            found[ 2 ] = y;
        }
    }

    void addSpan( final StructureSpan span ) {
        spans.add( span );
        Collections.sort( spans, BY_START );
    }

    public int getTag() {
        return tag;
    }

    /** @return the tracker player id */
    public int getPlayerId() {
        return playerId;
    }

    public ProductionGroup getGroup() {
        return group;
    }

    /** @return the loop the structure was placed ({@code UnitInit}), or its first loop when unknown */
    public int getPlacedLoop() {
        return placedLoop < 0 ? start : placedLoop;
    }

    /** @return the first loop of the life */
    public int getStart() {
        return start;
    }

    /** @return the loop after the last loop of the life */
    public int getEnd() {
        return end;
    }

    public EndReason getEndReason() {
        return endReason;
    }

    /** @return the type at the life's start */
    public String getStartType() {
        return startType;
    }

    /**
     * @param loop a game loop
     * @return the type at that loop (a type change counts from its own loop on)
     */
    public String typeAt( final int loop ) {
        String type = startType;
        for ( int i = 0; i < changeLoops.size() && changeLoops.get( i ).intValue() <= loop; i++ )
            type = changeTypes.get( i );
        return type;
    }

    /** @return the type at the life's end */
    public String getEndType() {
        return changeTypes.isEmpty() ? startType : changeTypes.get( changeTypes.size() - 1 );
    }

    /** @return the loops of the type changes, in order */
    public List< Integer > getTypeChangeLoops() {
        return Collections.unmodifiableList( changeLoops );
    }

    /**
     * @param loop a game loop
     * @return {x, y} in tracker cells at that loop, or null when unknown (a landing without a land command)
     */
    public int[] positionAt( final int loop ) {
        int[] found = null;
        for ( final int[] position : positions )
            if ( position[ 0 ] <= loop )
                found = position;
        return found == null || found[ 1 ] == Integer.MIN_VALUE ? null : new int[] { found[ 1 ], found[ 2 ] };
    }

    /** @return the spans, ordered by start */
    public List< StructureSpan > getSpans() {
        return Collections.unmodifiableList( spans );
    }

    /** @return the spans of one kind, ordered by start */
    public List< StructureSpan > getSpans( final StructureSpan.Kind kind ) {
        final List< StructureSpan > result = new ArrayList<>();
        for ( final StructureSpan span : spans )
            if ( span.getKind() == kind )
                result.add( span );
        return result;
    }

    /** @return true while the structure is alive at the loop */
    public boolean isAliveAt( final int loop ) {
        return loop >= start && loop < end;
    }

    /** @return true while the structure is lifted at the loop */
    public boolean isFlyingAt( final int loop ) {
        return ProductionStructureType.isFlying( typeAt( loop ) );
    }

    @Override
    public String toString() {
        return startType + " " + tag + " [" + start + "," + end + ") " + endReason + " " + spans;
    }
}
