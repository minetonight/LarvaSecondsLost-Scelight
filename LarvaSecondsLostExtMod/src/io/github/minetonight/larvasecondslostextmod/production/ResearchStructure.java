package io.github.minetonight.larvasecondslostextmod.production;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * One finished research structure, from its {@code UnitDone} to its death or the end (epic 23, 3.11 P2; all races since 2026-12-16), with
 * its type changes: a hatchery's morph to lair and hive, a tech lab taken off its building or landed on by another.
 */
public final class ResearchStructure {

    private final int tag;

    private final List< String > types;

    private final List< Integer > typeLoops;

    private final int start;

    private final int end;

    public ResearchStructure( final int tag, final String type, final int start, final int end ) {
        this( tag, Collections.singletonList( type ), Collections.singletonList( Integer.valueOf( start ) ), start, end );
    }

    /**
     * @param types the types in order, the first one from the placement
     * @param typeLoops the loop each type starts
     */
    public ResearchStructure( final int tag, final List< String > types, final List< Integer > typeLoops, final int start, final int end ) {
        if ( types.isEmpty() || types.size() != typeLoops.size() )
            throw new IllegalArgumentException( "one start loop per type is required" );
        this.tag = tag;
        this.types = Collections.unmodifiableList( new ArrayList<>( types ) );
        this.typeLoops = Collections.unmodifiableList( new ArrayList<>( typeLoops ) );
        this.start = start;
        this.end = end;
    }

    public int getTag() {
        return tag;
    }

    /** @return the type it ended with (a lair that became a hive is a hive): the name it is shown with */
    public String getType() {
        return typeAt( end - 1 );
    }

    /** @return the type it had at the loop (its first type before its placement) */
    public String typeAt( final int loop ) {
        String type = types.get( 0 );
        for ( int i = 1; i < types.size(); i++ )
            if ( typeLoops.get( i ).intValue() <= loop )
                type = types.get( i );
        return type;
    }

    /** @return the research family it had at the loop ({@link ResearchEventCollector#familyOf}), or null when it could not research */
    public String familyAt( final int loop ) {
        return ResearchEventCollector.familyOf( typeAt( loop ) );
    }

    /**
     * @return its morphs (a hatchery to a lair, a lair to a hive; 2026-12-16), each from its start (the type change back by the morph
     *         time, not before the structure finished) to the type change, in order
     */
    public List< StructureSpan > getMorphs() {
        final List< StructureSpan > morphs = new java.util.ArrayList<>();
        for ( int i = 1; i < types.size(); i++ ) {
            final String from = types.get( i - 1 );
            final String to = types.get( i );
            final int loop = typeLoops.get( i ).intValue();
            if ( ProductionStructureType.busyKindOf( from, to ) == StructureSpan.Kind.MORPHING && loop > start )
                morphs.add( new StructureSpan( StructureSpan.Kind.MORPHING, Math.max( start, loop - ProductionStructureType.busyLoopsOf( from, to ) ),
                        loop ) );
        }
        return morphs;
    }

    /** @return the loop it finished */
    public int getStart() {
        return start;
    }

    /** @return the loop after its last loop */
    public int getEnd() {
        return end;
    }
}
