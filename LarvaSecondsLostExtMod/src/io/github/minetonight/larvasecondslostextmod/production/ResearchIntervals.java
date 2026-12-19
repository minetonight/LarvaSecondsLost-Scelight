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
 * over the interval; among several, the one its last command selected (2026-12-19), then a free one, then a chrono-boosted one, then the
 * lower tag. When every candidate is busy, the research is kept as a conflict (not drawn). A research cancelled, lost with its structure or still running at the end has no {@code Upgrade} event: since 2026-12-17
 * it comes from its command ({@link #unfinished}), from the command (or the end of the research before it on the structure) to its cancel,
 * its structure's death or the player's end.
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
        return build( structures, upgrades, Collections.< ResearchCommandCollector.Order >emptyList(), Integer.MAX_VALUE, table, baseBuild, chrono );
    }

    /**
     * @param orders the player's research commands and cancels, in game order (2026-12-17)
     * @param endLoop the player's end: a research still running there is shown up to it
     * @return the research intervals, with the research cancelled, destroyed or still running at the end
     */
    public static Result build( final List< ResearchStructure > structures, final List< ResearchEventCollector.Upgrade > upgrades,
            final List< ResearchCommandCollector.Order > orders, final int endLoop, final TrainTimeTable table, final int baseBuild,
            final ChronoWindows chrono ) {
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
        final List< ResearchCommandCollector.Order > commands = new ArrayList<>();
        for ( final ResearchCommandCollector.Order order : orders ) {
            final ResearchCommandCollector.Order named = resolved( order, structures, table, baseBuild );
            if ( named != null && !named.isCancel() )
                commands.add( named );
        }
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
            final ResearchInterval interval = place( upgrade, type, loops.intValue(), structures, intervals, chrono,
                    lastCommandOf( commands, upgrade ) );
            if ( interval == null )
                without++;
            else {
                intervals.add( interval );
                if ( interval.isConflict() )
                    conflicts++;
            }
        }
        intervals.addAll( unfinished( structures, upgrades, orders, endLoop, intervals, table, baseBuild, chrono ) );
        return new Result( intervals, structures, without, conflicts, unknown );
    }

    /**
     * The research without an {@code Upgrade} event (2026-12-17): its commands replayed as the structures' queues. A command enters the
     * queue unless its upgrade is already in it (a repeated or failed command); its {@code Upgrade} event takes it out; a queue cancel
     * takes back the last one on a selected structure. What a cancel took back is cancelled; what is left at the end is still running, or
     * destroyed when its structure died first. Each starts at its command, or behind the research already on the structure, and ends at
     * its cancel, its structure's death or the player's end. One that would have finished before that (with its chrono boosts) never
     * started (not enough resources) and is not shown.
     */
    static List< ResearchInterval > unfinished( final List< ResearchStructure > structures, final List< ResearchEventCollector.Upgrade > upgrades,
            final List< ResearchCommandCollector.Order > orders, final int endLoop, final List< ResearchInterval > placed, final TrainTimeTable table,
            final int baseBuild, final ChronoWindows chrono ) {
        // An Upgrade event after the player's end (a team game going on after the player left, 2026-12-19) does not take its research
        // out of the queue: up to the player's end it was running.
        final List< ResearchEventCollector.Upgrade > events = new ArrayList<>();
        for ( final ResearchEventCollector.Upgrade upgrade : upgrades )
            if ( upgrade.getLoop() < endLoop )
                events.add( upgrade );
        Collections.sort( events, new Comparator< ResearchEventCollector.Upgrade >() {
            @Override
            public int compare( final ResearchEventCollector.Upgrade a, final ResearchEventCollector.Upgrade b ) {
                return Integer.compare( a.getLoop(), b.getLoop() );
            }
        } );
        final List< ResearchCommandCollector.Order > queue = new ArrayList<>();
        final List< Stopped > stopped = new ArrayList<>();
        int next = 0;
        for ( final ResearchCommandCollector.Order given : orders ) {
            if ( given.getLoop() >= endLoop )
                break;
            final ResearchCommandCollector.Order order = resolved( given, structures, table, baseBuild );
            if ( order == null )
                continue;
            for ( ; next < events.size() && events.get( next ).getLoop() <= order.getLoop(); next++ )
                removeUpgrade( queue, events.get( next ).getName() );
            if ( order.isCancel() ) {
                final int index = lastOnSelected( queue, order, structures );
                if ( index >= 0 )
                    stopped.add( new Stopped( queue.remove( index ), order ) );
            } else if ( !inQueue( queue, order.getUpgrade() ) )
                queue.add( order );
        }
        for ( ; next < events.size(); next++ )
            removeUpgrade( queue, events.get( next ).getName() );
        for ( final ResearchCommandCollector.Order order : queue )
            stopped.add( new Stopped( order, null ) );
        Collections.sort( stopped, new Comparator< Stopped >() {
            @Override
            public int compare( final Stopped a, final Stopped b ) {
                return Integer.compare( a.order.getLoop(), b.order.getLoop() );
            }
        } );
        final List< ResearchInterval > unfinished = new ArrayList<>();
        final List< ResearchInterval > busy = new ArrayList<>( placed );
        for ( final Stopped entry : stopped ) {
            final ResearchInterval best = placeUnfinished( entry, structures, endLoop, busy, table, baseBuild, chrono );
            if ( best != null ) {
                unfinished.add( best );
                busy.add( best );
            }
        }
        return unfinished;
    }

    /**
     * The research a command starts (2026-12-19). When every selected unit is a living structure of one research family, a command that
     * names no research of that family is read by its button ({@code researchButton.}): Scelight does not name some buttons and names
     * others after other abilities (the lurker den and the dark shrine from 5.0.14). A selection with other units may have used another
     * unit's button: there only a named research counts.
     *
     * @return the order naming its research, a cancel as it is, or null when it starts no research
     */
    static ResearchCommandCollector.Order resolved( final ResearchCommandCollector.Order order, final List< ResearchStructure > structures,
            final TrainTimeTable table, final int baseBuild ) {
        if ( order.isCancel() )
            return order;
        final String family = selectedFamily( order, structures );
        if ( order.getUpgrade() != null && ( family == null
                || family.equals( ResearchEventCollector.familyOf( table.researchStructureOf( order.getUpgrade() ) ) ) ) )
            return order;
        final String upgrade = family == null || order.getButton() < 0 ? null : table.researchOfButton( family, order.getButton(), baseBuild );
        return upgrade == null ? null : order.named( upgrade );
    }

    /** @return the research family all selected units have (living structures at the order), or null */
    private static String selectedFamily( final ResearchCommandCollector.Order order, final List< ResearchStructure > structures ) {
        String family = null;
        for ( final int tag : order.getSelection() ) {
            final String own = familyOf( structures, tag, order.getLoop() );
            if ( own == null || family != null && !family.equals( own ) )
                return null;
            family = own;
        }
        return family;
    }

    /** @return the research family of the structure with the tag alive at the loop, or null */
    private static String familyOf( final List< ResearchStructure > structures, final int tag, final int loop ) {
        for ( final ResearchStructure structure : structures )
            if ( structure.getTag() == tag && structure.getStart() <= loop && structure.getEnd() > loop )
                return structure.familyAt( loop );
        return null;
    }

    /** A research command without an {@code Upgrade} event, with the cancel that took it back (null for none). */
    private static final class Stopped {

        final ResearchCommandCollector.Order order;

        final ResearchCommandCollector.Order cancel;

        Stopped( final ResearchCommandCollector.Order order, final ResearchCommandCollector.Order cancel ) {
            this.order = order;
            this.cancel = cancel;
        }
    }

    /** @return the research on the selected structure where it starts first (then the lower tag), or null when it never started */
    private static ResearchInterval placeUnfinished( final Stopped entry, final List< ResearchStructure > structures, final int endLoop,
            final List< ResearchInterval > busy, final TrainTimeTable table, final int baseBuild, final ChronoWindows chrono ) {
        final ResearchCommandCollector.Order order = entry.order;
        final String family = ResearchEventCollector.familyOf( table.researchStructureOf( order.getUpgrade() ) );
        final Integer loops = table.researchLoops( order.getUpgrade(), baseBuild );
        if ( family == null || loops == null )
            return null;
        ResearchInterval best = null;
        for ( final ResearchStructure structure : structures ) {
            if ( !order.selects( structure.getTag() ) || entry.cancel != null && !entry.cancel.selects( structure.getTag() )
                    || structure.getStart() > order.getLoop() || structure.getEnd() <= order.getLoop()
                    || !family.equals( structure.familyAt( order.getLoop() ) ) )
                continue;
            if ( entry.cancel != null && structure.getEnd() < entry.cancel.getLoop() )
                continue; // gone before the cancel: not the one cancelled
            final boolean dies = structure.getEnd() < endLoop;
            final int stop = entry.cancel != null ? entry.cancel.getLoop() : dies ? structure.getEnd() : endLoop;
            final int start = Math.max( order.getLoop(), busyUntil( busy, structure.getTag(), order.getLoop() ) );
            if ( start >= stop || chrono.endForProgress( structure.getTag(), start, loops.intValue() ) <= stop )
                continue;
            final ResearchInterval.Ending ending = entry.cancel != null ? ResearchInterval.Ending.CANCELLED
                    : dies ? ResearchInterval.Ending.DESTROYED : ResearchInterval.Ending.RUNNING;
            if ( best == null || start < best.getStart() || start == best.getStart() && structure.getTag() < best.getStructureTag() )
                best = new ResearchInterval( order.getUpgrade(), structure.getTag(), start, stop, false, ending );
        }
        return best;
    }

    /** @return the index of the last queued research on a structure the cancel selects (CancelLast), or -1 */
    private static int lastOnSelected( final List< ResearchCommandCollector.Order > queue, final ResearchCommandCollector.Order cancel,
            final List< ResearchStructure > structures ) {
        for ( int i = queue.size() - 1; i >= 0; i-- )
            for ( final ResearchStructure structure : structures )
                if ( cancel.selects( structure.getTag() ) && queue.get( i ).selects( structure.getTag() ) )
                    return i;
        return -1;
    }

    private static void removeUpgrade( final List< ResearchCommandCollector.Order > queue, final String upgrade ) {
        for ( int i = 0; i < queue.size(); i++ )
            if ( queue.get( i ).getUpgrade().equals( upgrade ) ) {
                queue.remove( i );
                return;
            }
    }

    private static boolean inQueue( final List< ResearchCommandCollector.Order > queue, final String upgrade ) {
        for ( final ResearchCommandCollector.Order order : queue )
            if ( order.getUpgrade().equals( upgrade ) )
                return true;
        return false;
    }

    /** @return the end of the research on the structure that runs at the loop, or the loop when it is free */
    private static int busyUntil( final List< ResearchInterval > busy, final int tag, final int loop ) {
        int until = loop;
        for ( final ResearchInterval interval : busy )
            if ( interval.getStructureTag() == tag && interval.getStart() <= until && interval.getEnd() > until )
                until = interval.getEnd();
        return until;
    }

    /** @return the research on its structure, or null without a candidate */
    /** @return the last command of the upgrade before its {@code Upgrade} event, or null */
    private static ResearchCommandCollector.Order lastCommandOf( final List< ResearchCommandCollector.Order > commands,
            final ResearchEventCollector.Upgrade upgrade ) {
        ResearchCommandCollector.Order last = null;
        for ( final ResearchCommandCollector.Order command : commands )
            if ( command.getLoop() < upgrade.getLoop() && upgrade.getName().equals( command.getUpgrade() ) )
                last = command;
        return last;
    }

    /** @param command the upgrade's last command (null for none): a structure it selected did the research */
    private static ResearchInterval place( final ResearchEventCollector.Upgrade upgrade, final String type, final int loops,
            final List< ResearchStructure > structures, final List< ResearchInterval > placed, final ChronoWindows chrono,
            final ResearchCommandCollector.Order command ) {
        final int end = upgrade.getLoop();
        ResearchInterval best = null;
        int bestRank = Integer.MAX_VALUE;
        for ( final ResearchStructure structure : structures ) {
            if ( !type.equals( structure.familyAt( end - 1 ) ) || structure.getStart() >= end || structure.getEnd() < end )
                continue;
            final int placedStart = Math.max( structure.getStart(), chrono.startForProgress( structure.getTag(), end, loops ) );
            final boolean free = !overlaps( placed, structure.getTag(), placedStart, end );
            // Busy with the research before it (maintainer 2026-12-18: a hydralisk den's second upgrade never showed): a structure
            // researches one upgrade at a time, so this one started when that one ended. The next Upgrade event comes a loop early,
            // and a research time the table has too long (a patch that shortened it) overlaps more; neither is a conflict. Less than
            // half the research time left is: no patch halved one.
            final int clipped = free ? placedStart : endOfEarlier( placed, structure.getTag(), placedStart, end );
            final boolean conflict = end - clipped < loops / 2;
            final int start = conflict ? placedStart : clipped;
            final boolean boosted = chrono.boostedLoops( structure.getTag(), start, end ) > 0;
            // A conflict ranks last even on a free structure (2026-12-19): one finished too late to hold the research is free, and it
            // won over the structure that did the research by its lower tag (a hatchery done 339 loops before the end of an overlord speed).
            // Next the structure the research was ordered on: by the timing alone, +3 armor went to the other engineering bay, busy
            // with +3 weapons, and was hidden as a conflict.
            final boolean ordered = command != null && command.selects( structure.getTag() );
            final int rank = ( conflict ? 8 : 0 ) + ( ordered ? 0 : 4 ) + ( free ? 0 : 2 ) + ( boosted ? 0 : 1 );
            if ( rank < bestRank || rank == bestRank && structure.getTag() < best.getStructureTag() ) {
                best = new ResearchInterval( upgrade.getName(), structure.getTag(), start, end, conflict );
                bestRank = rank;
            }
        }
        return best;
    }

    /** @return the latest end of the researches on the structure that overlap {@code [start, end)} and end before {@code end} */
    private static int endOfEarlier( final List< ResearchInterval > placed, final int tag, final int start, final int end ) {
        int latest = start;
        for ( final ResearchInterval interval : placed )
            if ( interval.getStructureTag() == tag && interval.getStart() < end && start < interval.getEnd() )
                latest = Math.max( latest, interval.getEnd() < end ? interval.getEnd() : end );
        return latest;
    }

    private static boolean overlaps( final List< ResearchInterval > placed, final int tag, final int start, final int end ) {
        for ( final ResearchInterval interval : placed )
            if ( interval.getStructureTag() == tag && interval.getStart() < end && start < interval.getEnd() )
                return true;
        return false;
    }
}
