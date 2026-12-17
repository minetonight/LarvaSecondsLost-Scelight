package io.github.minetonight.larvasecondslostextmod.production;

import io.github.minetonight.larvasecondslostextmod.LarvaGamePhase;
import io.github.minetonight.larvasecondslostextmod.LarvaPhaseInterval;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Builds one player's {@link PlayerProductionAnalysis} from the structures, intervals and warp gate cooldowns (epic 23, S10). */
public final class ProductionAnalyzer {

    private ProductionAnalyzer() {
    }

    /**
     * @param structures the player's structures and add-ons
     * @param intervals the production intervals on their slots
     * @param warpGates the warp gate cooldowns
     * @param maxed the player's maxed intervals
     * @param phases the player's phases; may be empty
     * @param endLoop the replay end
     * @return the production analysis
     */
    public static PlayerProductionAnalysis analyze( final PlayerStructures structures, final ProductionIntervalBuilder.Result intervals,
            final WarpGateModel.Result warpGates, final List< int[] > maxed, final Map< LarvaGamePhase, LarvaPhaseInterval > phases,
            final int endLoop ) {
        final List< StructureTimeline > timelines = new ArrayList<>();
        for ( final StructureLife life : structures.getLives() ) {
            timelines.add( mainTimeline( life, intervals, warpGates, maxed ) );
            final StructureTimeline reactor = reactorTimeline( life, structures.getAttachmentsOf( life.getTag() ), intervals, maxed );
            if ( reactor != null )
                timelines.add( reactor );
        }
        final Map< ProductionGroup, GroupTimeline > groups = new LinkedHashMap<>();
        for ( final ProductionGroup group : structures.getGroups() ) {
            final List< StructureTimeline > ofGroup = new ArrayList<>();
            for ( final StructureTimeline timeline : timelines )
                if ( timeline.getGroup() == group )
                    ofGroup.add( timeline );
            groups.put( group, GroupTimeline.of( group, ofGroup ) );
        }
        final Map< LarvaGamePhase, PhaseUptime > byPhase = new EnumMap<>( LarvaGamePhase.class );
        for ( final Map.Entry< LarvaGamePhase, LarvaPhaseInterval > entry : phases.entrySet() )
            if ( entry.getValue().getEndLoop() > entry.getValue().getStartLoop() )
                byPhase.put( entry.getKey(), ProductionUptimeCalculator.window( timelines, groups.values(), entry.getValue().getStartLoop(),
                        entry.getValue().getEndLoop() ) );
        return new PlayerProductionAnalysis( timelines, groups, byPhase, maxed, endLoop );
    }

    private static StructureTimeline mainTimeline( final StructureLife life, final ProductionIntervalBuilder.Result intervals,
            final WarpGateModel.Result warpGates, final List< int[] > maxed ) {
        final List< int[] > producing = new ArrayList<>();
        for ( final ProductionInterval interval : intervals.of( life.getTag() ) )
            if ( interval.getSlot() == ProductionInterval.MAIN_SLOT )
                producing.add( new int[] { interval.getStart(), interval.getEnd() } );
        for ( final WarpGateCooldown cooldown : warpGates.of( life.getTag() ) )
            producing.add( new int[] { cooldown.getStart(), cooldown.getEnd() } );
        final List< int[] > busyOther = new ArrayList<>();
        final List< int[] > flying = new ArrayList<>();
        for ( final StructureSpan span : life.getSpans() )
            ( span.getKind().isBusy() ? busyOther : flying ).add( new int[] { span.getStart(), span.getEnd() } );
        return StructureTimeline.build( life.getTag(), life.getGroup(), ProductionInterval.MAIN_SLOT,
                Collections.singletonList( new int[] { life.getStart(), life.getEnd() } ), producing, busyOther, flying, maxed );
    }

    /** @return the reactor slot while a finished reactor is attached, or null when the structure never had one */
    private static StructureTimeline reactorTimeline( final StructureLife life, final List< AddonAttachment > attachments,
            final ProductionIntervalBuilder.Result intervals, final List< int[] > maxed ) {
        final List< int[] > windows = new ArrayList<>();
        for ( final AddonAttachment attachment : attachments )
            if ( attachment.isReactor() && attachment.getEnd() > attachment.getReadyLoop() )
                windows.add( new int[] { attachment.getReadyLoop(), attachment.getEnd() } );
        if ( windows.isEmpty() )
            return null;
        final List< int[] > producing = new ArrayList<>();
        for ( final ProductionInterval interval : intervals.of( life.getTag() ) )
            if ( interval.getSlot() == ProductionInterval.REACTOR_SLOT )
                producing.add( new int[] { interval.getStart(), interval.getEnd() } );
        return StructureTimeline.build( life.getTag(), life.getGroup(), ProductionInterval.REACTOR_SLOT, windows, producing,
                Collections.< int[] >emptyList(), Collections.< int[] >emptyList(), maxed );
    }
}
