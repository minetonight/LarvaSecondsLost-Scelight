package io.github.minetonight.larvasecondslostextmod.production;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Research intervals of the research structures (epic 23, 3.11 P2; Terran and Zerg since 2026-12-16): each {@code Upgrade} event ends a
 * research whose start is its research loops (S07 table, F-21) earlier, stretched by chrono. The structure is a finished, living one of
 * the researching family at the research's end (a lair researches as a hatchery, a tech lab as the building it sits on) that is free
 * over the interval; among several, a chrono-boosted one decides, then the lower tag. When every candidate is busy, the research is kept
 * as a conflict. A research still running at the end, or cancelled, has no {@code Upgrade} event and is not shown.
 */
public final class ResearchIntervals {

    /** The intervals and what could not be placed. */
    public static final class Result {

        private final List< ResearchInterval > intervals;

        private final Map< Integer, List< int[] > > mergedByTag;

        private final Map< Integer, ResearchStructure > structureByTag;

        private final int withoutStructure;

        private final int conflicts;

        private final Map< String, Integer > unknownTimes;

        Result( final List< ResearchInterval > intervals, final List< ResearchStructure > structures, final int withoutStructure, final int conflicts,
                final Map< String, Integer > unknownTimes ) {
            this.intervals = Collections.unmodifiableList( intervals );
            this.structureByTag = new HashMap<>();
            for ( final ResearchStructure structure : structures )
                structureByTag.put( Integer.valueOf( structure.getTag() ), structure );
            final Map< Integer, List< int[] > > raw = new HashMap<>();
            for ( final ResearchInterval interval : intervals ) {
                List< int[] > list = raw.get( Integer.valueOf( interval.getStructureTag() ) );
                if ( list == null ) {
                    list = new ArrayList<>();
                    raw.put( Integer.valueOf( interval.getStructureTag() ), list );
                }
                list.add( new int[] { interval.getStart(), interval.getEnd() } );
            }
            this.mergedByTag = new HashMap<>();
            for ( final Map.Entry< Integer, List< int[] > > entry : raw.entrySet() )
                mergedByTag.put( entry.getKey(), LoopIntervals.merge( entry.getValue() ) );
            this.withoutStructure = withoutStructure;
            this.conflicts = conflicts;
            this.unknownTimes = Collections.unmodifiableMap( unknownTimes );
        }

        public List< ResearchInterval > getIntervals() {
            return intervals;
        }

        /** @return every research structure, by start then tag */
        public List< ResearchStructure > getStructures() {
            final List< ResearchStructure > all = new ArrayList<>( structureByTag.values() );
            Collections.sort( all, new Comparator< ResearchStructure >() {
                @Override
                public int compare( final ResearchStructure a, final ResearchStructure b ) {
                    return a.getStart() != b.getStart() ? Integer.compare( a.getStart(), b.getStart() ) : Integer.compare( a.getTag(), b.getTag() );
                }
            } );
            return all;
        }

        /** @return the research structure of the tag, or null */
        public ResearchStructure getStructure( final int tag ) {
            return structureByTag.get( Integer.valueOf( tag ) );
        }

        /** @return the loops inside {@code [from, to)} in which the structure researched */
        public long researchingLoopsIn( final int tag, final int from, final int to ) {
            final List< int[] > merged = mergedByTag.get( Integer.valueOf( tag ) );
            return merged == null ? 0L : LoopIntervals.loopsIn( merged, from, to );
        }

        /** @return upgrades of a research structure type for which no such structure was alive */
        public int getWithoutStructure() {
            return withoutStructure;
        }

        public int getConflictCount() {
            return conflicts;
        }

        /** @return upgrades of a known research structure without research loops in the table, by name */
        public Map< String, Integer > getUnknownTimes() {
            return unknownTimes;
        }
    }

    private ResearchIntervals() {
    }

    /** @return no research */
    public static Result none() {
        return new Result( Collections.< ResearchInterval >emptyList(), Collections.< ResearchStructure >emptyList(), 0, 0,
                Collections.< String, Integer >emptyMap() );
    }

    /**
     * @param structures the player's research structures
     * @param upgrades the player's {@code Upgrade} events
     * @param table research loops and structures
     * @param baseBuild the replay's base build
     * @param chrono the player's chrono windows
     * @return the research intervals
     */
    public static Result build( final List< ResearchStructure > structures, final List< ResearchEventCollector.Upgrade > upgrades, final TrainTimeTable table,
            final int baseBuild, final ChronoWindows chrono ) {
        final List< ResearchEventCollector.Upgrade > ordered = new ArrayList<>( upgrades );
        Collections.sort( ordered, new Comparator< ResearchEventCollector.Upgrade >() {
            @Override
            public int compare( final ResearchEventCollector.Upgrade a, final ResearchEventCollector.Upgrade b ) {
                return Integer.compare( a.getLoop(), b.getLoop() );
            }
        } );
        final List< ResearchInterval > intervals = new ArrayList<>();
        final Map< String, Integer > unknown = new TreeMap<>();
        int without = 0;
        int conflicts = 0;
        for ( final ResearchEventCollector.Upgrade upgrade : ordered ) {
            final String type = ResearchEventCollector.familyOf( table.researchStructureOf( upgrade.getName() ) );
            if ( type == null )
                continue; // not a research (sprays, reward dances)
            final Integer loops = table.researchLoops( upgrade.getName(), baseBuild );
            if ( loops == null ) {
                final Integer old = unknown.get( upgrade.getName() );
                unknown.put( upgrade.getName(), Integer.valueOf( old == null ? 1 : old.intValue() + 1 ) );
                continue;
            }
            final ResearchInterval interval = place( upgrade, type, loops.intValue(), structures, intervals, chrono );
            if ( interval == null )
                without++;
            else {
                intervals.add( interval );
                if ( interval.isConflict() )
                    conflicts++;
            }
        }
        return new Result( intervals, structures, without, conflicts, unknown );
    }

    /** @return the research on its structure, or null without a candidate */
    private static ResearchInterval place( final ResearchEventCollector.Upgrade upgrade, final String type, final int loops,
            final List< ResearchStructure > structures, final List< ResearchInterval > placed, final ChronoWindows chrono ) {
        final int end = upgrade.getLoop();
        ResearchInterval best = null;
        int bestRank = Integer.MAX_VALUE;
        for ( final ResearchStructure structure : structures ) {
            if ( !type.equals( structure.familyAt( end - 1 ) ) || structure.getStart() >= end || structure.getEnd() < end )
                continue;
            final int start = Math.max( structure.getStart(), chrono.startForProgress( structure.getTag(), end, loops ) );
            final boolean free = !overlaps( placed, structure.getTag(), start, end );
            final boolean boosted = chrono.boostedLoops( structure.getTag(), start, end ) > 0;
            final int rank = ( free ? 0 : 2 ) + ( boosted ? 0 : 1 );
            if ( rank < bestRank || rank == bestRank && structure.getTag() < best.getStructureTag() ) {
                best = new ResearchInterval( upgrade.getName(), structure.getTag(), start, end, !free );
                bestRank = rank;
            }
        }
        return best;
    }

    private static boolean overlaps( final List< ResearchInterval > placed, final int tag, final int start, final int end ) {
        for ( final ResearchInterval interval : placed )
            if ( interval.getStructureTag() == tag && interval.getStart() < end && start < interval.getEnd() )
                return true;
        return false;
    }
}
