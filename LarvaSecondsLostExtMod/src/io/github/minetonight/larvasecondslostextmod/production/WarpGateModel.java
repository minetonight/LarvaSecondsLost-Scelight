package io.github.minetonight.larvasecondslostextmod.production;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * Warp-ins → warp gate cooldowns (epic 23, 3.4 and OQ-10). A warp-in occupies one warp gate from the cast for the unit's cooldown,
 * shortened by chrono on that warp gate. The replay does not say which warp gate: the module takes the longest-ready one in the
 * selection of the warp-in command of that loop, else the longest-ready of all warp gates. A warp gate on cooldown cannot warp in, so
 * when no warp gate of the selection is ready, the longest-ready of all is taken too (the tracked selection can miss warp gates). A
 * warp-in killed while warping in frees its warp gate at its death (F-20). The group's cooldown loops do not depend on the choice.
 */
public final class WarpGateModel {

    /** The type of a gateway that warps units in. */
    public static final String WARP_GATE = "WarpGate";

    /** The cooldowns and what could not become one. */
    public static final class Result {

        private final Map< Integer, List< WarpGateCooldown > > byWarpGate;

        private final int warpIns;

        private final Map< String, Integer > unknownCooldowns;

        private final int withoutWarpGate;

        private final int withoutCommand;

        private final int outsideSelection;

        Result( final Map< Integer, List< WarpGateCooldown > > byWarpGate, final int warpIns, final Map< String, Integer > unknownCooldowns,
                final int withoutWarpGate, final int withoutCommand, final int outsideSelection ) {
            this.byWarpGate = byWarpGate;
            this.warpIns = warpIns;
            this.unknownCooldowns = unknownCooldowns;
            this.withoutWarpGate = withoutWarpGate;
            this.withoutCommand = withoutCommand;
            this.outsideSelection = outsideSelection;
        }

        /** @return the cooldowns assigned to a warp gate, by start; empty when it warped nothing in */
        public List< WarpGateCooldown > of( final int warpGateTag ) {
            final List< WarpGateCooldown > cooldowns = byWarpGate.get( Integer.valueOf( warpGateTag ) );
            return cooldowns == null ? Collections.< WarpGateCooldown >emptyList() : cooldowns;
        }

        /** @return every cooldown, by warp gate and start */
        public List< WarpGateCooldown > all() {
            final List< WarpGateCooldown > all = new ArrayList<>();
            for ( final List< WarpGateCooldown > cooldowns : byWarpGate.values() )
                all.addAll( cooldowns );
            return all;
        }

        /** @return the warp-ins of the player */
        public int getWarpInCount() {
            return warpIns;
        }

        /** @return warp-ins whose unit has no cooldown for the build, by unit type (counted, no cooldown) */
        public Map< String, Integer > getUnknownCooldowns() {
            return Collections.unmodifiableMap( unknownCooldowns );
        }

        /** @return warp-ins without any warp gate of the player alive at the cast */
        public int getWithoutWarpGate() {
            return withoutWarpGate;
        }

        /** @return warp-ins without a warp-in command naming a warp gate in their loop (assigned among all warp gates) */
        public int getWithoutCommand() {
            return withoutCommand;
        }

        /** @return warp-ins whose command's selection had no ready warp gate: assigned to the longest-ready of all */
        public int getOutsideSelection() {
            return outsideSelection;
        }

        /** @return cooldowns that found no ready warp gate */
        public int getConflictCount() {
            int conflicts = 0;
            for ( final WarpGateCooldown cooldown : all() )
                if ( cooldown.isConflict() )
                    conflicts++;
            return conflicts;
        }

        /** @return the cooldown loops of all warp gates inside {@code [from, to)}: the group's busy loops, whichever warp gate was chosen */
        public long cooldownLoopsIn( final int from, final int to ) {
            long loops = 0;
            for ( final WarpGateCooldown cooldown : all() )
                loops += Math.max( 0, Math.min( to, cooldown.getEnd() ) - Math.max( from, cooldown.getStart() ) );
            return loops;
        }
    }

    private WarpGateModel() {
    }

    /**
     * @param structures the player's structures
     * @param warpIns the player's warp-ins
     * @param selections the selections of the player's warp-in commands by loop
     * @param table the warp gate cooldowns per unit and build
     * @param baseBuild the replay's base build
     * @param chrono the chrono windows on the player's structures
     * @return the cooldowns
     */
    public static Result build( final PlayerStructures structures, final List< WarpIn > warpIns, final Map< Integer, List< int[] > > selections,
            final TrainTimeTable table, final int baseBuild, final ChronoWindows chrono ) {
        final List< WarpIn > ordered = new ArrayList<>( warpIns );
        Collections.sort( ordered, new Comparator< WarpIn >() {
            @Override
            public int compare( final WarpIn a, final WarpIn b ) {
                return a.getLoop() != b.getLoop() ? Integer.compare( a.getLoop(), b.getLoop() ) : Integer.compare( a.getUnitTag(), b.getUnitTag() );
            }
        } );
        final List< StructureLife > gates = structures.getLives( ProductionGroup.GATEWAYS );
        final Map< Integer, Integer > readyAt = new HashMap<>();
        final Map< Integer, List< WarpGateCooldown > > raw = new HashMap<>();
        final Map< String, Integer > unknown = new TreeMap<>();
        int withoutWarpGate = 0;
        int withoutCommand = 0;
        int outsideSelection = 0;
        for ( final WarpIn warpIn : ordered ) {
            final Integer cooldownLoops = table.warpGateCooldownLoops( warpIn.getUnitType(), baseBuild );
            if ( cooldownLoops == null ) {
                final Integer old = unknown.get( warpIn.getUnitType() );
                unknown.put( warpIn.getUnitType(), Integer.valueOf( old == null ? 1 : old.intValue() + 1 ) );
                continue;
            }
            final int cast = warpIn.getLoop();
            final List< StructureLife > available = availableAt( gates, cast );
            if ( available.isEmpty() ) {
                withoutWarpGate++;
                continue;
            }
            final List< StructureLife > inSelection = selected( available, selections.get( Integer.valueOf( cast ) ) );
            if ( inSelection.isEmpty() )
                withoutCommand++;
            StructureLife gate = longestReady( inSelection, readyAt, cast );
            final boolean fromSelection = gate != null && isReady( gate, readyAt, cast );
            if ( !fromSelection ) {
                // No ready warp gate in the selection: the longest-ready of all; when none is ready either, a conflict on the one that frees first.
                final StructureLife ofAll = longestReady( available, readyAt, cast );
                if ( isReady( ofAll, readyAt, cast ) ) {
                    if ( !inSelection.isEmpty() )
                        outsideSelection++;
                    gate = ofAll;
                } else if ( gate == null )
                    gate = ofAll;
            }
            final int ready = readyOf( gate, readyAt, cast );
            final boolean conflict = !isReady( gate, readyAt, cast );
            final int tag = gate.getTag();
            final int cooled = chrono.endForProgress( tag, cast, cooldownLoops.intValue() );
            final int end = warpIn.getKilledLoop() >= cast ? Math.min( cooled, Math.max( cast + 1, warpIn.getKilledLoop() ) ) : cooled;
            final int start = conflict ? cast : Math.min( end, Math.max( cast, ready ) );
            List< WarpGateCooldown > list = raw.get( Integer.valueOf( tag ) );
            if ( list == null ) {
                list = new ArrayList<>();
                raw.put( Integer.valueOf( tag ), list );
            }
            list.add( new WarpGateCooldown( warpIn.getUnitType(), tag, start, end, chrono.boostedLoops( tag, start, end ), conflict, fromSelection ) );
            readyAt.put( Integer.valueOf( tag ), Integer.valueOf( Math.max( ready, end ) ) );
        }
        final Map< Integer, List< WarpGateCooldown > > byWarpGate = new LinkedHashMap<>();
        for ( final StructureLife gate : gates ) {
            final List< WarpGateCooldown > list = raw.get( Integer.valueOf( gate.getTag() ) );
            if ( list != null )
                byWarpGate.put( Integer.valueOf( gate.getTag() ), Collections.unmodifiableList( list ) );
        }
        return new Result( byWarpGate, ordered.size(), unknown, withoutWarpGate, withoutCommand, outsideSelection );
    }

    /** @return the warp gates that can warp in at the loop: alive, a warp gate, not transforming */
    static List< StructureLife > availableAt( final List< StructureLife > gates, final int loop ) {
        final List< StructureLife > available = new ArrayList<>();
        for ( final StructureLife gate : gates )
            if ( gate.isAliveAt( loop ) && WARP_GATE.equals( gate.typeAt( loop ) ) && !isTransforming( gate, loop ) )
                available.add( gate );
        return available;
    }

    private static boolean isTransforming( final StructureLife gate, final int loop ) {
        for ( final StructureSpan span : gate.getSpans( StructureSpan.Kind.TRANSFORMING ) )
            if ( span.getStart() <= loop && loop < span.getEnd() )
                return true;
        return false;
    }

    private static List< StructureLife > selected( final List< StructureLife > available, final List< int[] > selections ) {
        final List< StructureLife > result = new ArrayList<>();
        if ( selections == null )
            return result;
        final Set< Integer > tags = new HashSet<>();
        for ( final int[] selection : selections )
            for ( final int tag : selection )
                tags.add( Integer.valueOf( tag ) );
        for ( final StructureLife gate : available )
            if ( tags.contains( Integer.valueOf( gate.getTag() ) ) )
                result.add( gate );
        return result;
    }

    /** @return the warp gate ready for the longest time (ready earliest), then the lower tag; when none is ready, the one that frees first */
    private static StructureLife longestReady( final List< StructureLife > candidates, final Map< Integer, Integer > readyAt, final int loop ) {
        StructureLife best = null;
        int bestReady = Integer.MAX_VALUE;
        for ( final StructureLife gate : candidates ) {
            final int ready = readyOf( gate, readyAt, loop );
            if ( ready < bestReady || ready == bestReady && gate.getTag() < best.getTag() ) {
                best = gate;
                bestReady = ready;
            }
        }
        return best;
    }

    private static boolean isReady( final StructureLife gate, final Map< Integer, Integer > readyAt, final int loop ) {
        return readyOf( gate, readyAt, loop ) <= loop + SlotAssigner.TOLERANCE_LOOPS;
    }

    /** @return the loop the warp gate is ready: the end of its last cooldown or the loop it last became a warp gate, whichever is later */
    private static int readyOf( final StructureLife gate, final Map< Integer, Integer > readyAt, final int loop ) {
        final Integer ready = readyAt.get( Integer.valueOf( gate.getTag() ) );
        final int became = becameWarpGate( gate, loop );
        return ready == null ? became : Math.max( ready.intValue(), became );
    }

    private static int becameWarpGate( final StructureLife gate, final int loop ) {
        int since = gate.getStart();
        for ( final Integer change : gate.getTypeChangeLoops() )
            if ( change.intValue() <= loop && WARP_GATE.equals( gate.typeAt( change.intValue() ) ) )
                since = change.intValue();
        return since;
    }
}
