package io.github.minetonight.larvasecondslostextmod.production;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Production intervals of one player (epic 23, S08): each trained unit's {@code [birth − train loops, birth)} on its structure, walked
 * back under chrono boost, then put on the structure's slots by {@link SlotAssigner}.
 */
public final class ProductionIntervalBuilder {

    /** The intervals and what could not become one. */
    public static final class Result {

        private final Map< Integer, List< ProductionInterval > > byStructure;

        private final Map< String, Integer > unknownTrainTimes;

        private final int withoutStructure;

        Result( final Map< Integer, List< ProductionInterval > > byStructure, final Map< String, Integer > unknownTrainTimes, final int withoutStructure ) {
            this.byStructure = byStructure;
            this.unknownTrainTimes = unknownTrainTimes;
            this.withoutStructure = withoutStructure;
        }

        /** @return the intervals of a structure, by start; empty when it trained nothing */
        public List< ProductionInterval > of( final int structureTag ) {
            final List< ProductionInterval > intervals = byStructure.get( Integer.valueOf( structureTag ) );
            return intervals == null ? Collections.< ProductionInterval >emptyList() : intervals;
        }

        /** @return every interval, by structure and start */
        public List< ProductionInterval > all() {
            final List< ProductionInterval > all = new ArrayList<>();
            for ( final List< ProductionInterval > intervals : byStructure.values() )
                all.addAll( intervals );
            return all;
        }

        /** @return births whose unit has no train time for the build, by unit type (counted, no interval) */
        public Map< String, Integer > getUnknownTrainTimes() {
            return Collections.unmodifiableMap( unknownTrainTimes );
        }

        /** @return births whose creator is no structure life of the player */
        public int getWithoutStructure() {
            return withoutStructure;
        }

        /** @return intervals that found no free slot */
        public int getConflictCount() {
            int conflicts = 0;
            for ( final ProductionInterval interval : all() )
                if ( interval.isConflict() )
                    conflicts++;
            return conflicts;
        }
    }

    private ProductionIntervalBuilder() {
    }

    /**
     * @param structures the player's structures and add-ons
     * @param births the player's trained units
     * @param table train loops per unit and build
     * @param baseBuild the replay's base build
     * @param chrono the chrono windows on the player's structures
     * @return the intervals
     */
    public static Result build( final PlayerStructures structures, final List< TrainedBirth > births, final TrainTimeTable table, final int baseBuild,
            final ChronoWindows chrono ) {
        final Map< Integer, List< ProductionInterval > > raw = new LinkedHashMap<>();
        final Map< String, Integer > unknown = new TreeMap<>();
        int withoutStructure = 0;
        for ( final TrainedBirth birth : births ) {
            final StructureLife life = structures.getLife( birth.getStructureTag() );
            if ( life == null || birth.getLoop() < life.getStart() || birth.getLoop() > life.getEnd() ) {
                withoutStructure++;
                continue;
            }
            final Integer loops = table.trainLoops( birth.getUnitType(), baseBuild );
            if ( loops == null ) {
                final Integer old = unknown.get( birth.getUnitType() );
                unknown.put( birth.getUnitType(), Integer.valueOf( old == null ? 1 : old.intValue() + 1 ) );
                continue;
            }
            final int tag = life.getTag();
            final int start = Math.max( life.getStart(), chrono.startForProgress( tag, birth.getLoop(), loops.intValue() ) );
            List< ProductionInterval > intervals = raw.get( Integer.valueOf( tag ) );
            if ( intervals == null ) {
                intervals = new ArrayList<>();
                raw.put( Integer.valueOf( tag ), intervals );
            }
            intervals.add( new ProductionInterval( birth.getUnitType(), tag, ProductionInterval.MAIN_SLOT, start, birth.getLoop(),
                    chrono.boostedLoops( tag, start, birth.getLoop() ), false ) );
        }
        final Map< Integer, List< ProductionInterval > > byStructure = new LinkedHashMap<>();
        for ( final StructureLife life : structures.getLives() ) {
            final List< ProductionInterval > intervals = raw.get( Integer.valueOf( life.getTag() ) );
            if ( intervals != null )
                byStructure.put( Integer.valueOf( life.getTag() ),
                        Collections.unmodifiableList( SlotAssigner.assign( intervals, structures.getAttachmentsOf( life.getTag() ) ) ) );
        }
        return new Result( byStructure, unknown, withoutStructure );
    }
}
