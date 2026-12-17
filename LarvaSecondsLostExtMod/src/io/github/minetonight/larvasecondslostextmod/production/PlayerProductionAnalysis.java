package io.github.minetonight.larvasecondslostextmod.production;

import io.github.minetonight.larvasecondslostextmod.LarvaGamePhase;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/** The production of one Terran or Protoss player (epic 23, S10): slot timelines, group bars and uptime per phase. */
public final class PlayerProductionAnalysis {

    private final List< StructureTimeline > timelines;

    private final Map< ProductionGroup, GroupTimeline > groups;

    private final Map< LarvaGamePhase, PhaseUptime > phases;

    private final List< int[] > maxed;

    private final int endLoop;

    PlayerProductionAnalysis( final List< StructureTimeline > timelines, final Map< ProductionGroup, GroupTimeline > groups,
            final Map< LarvaGamePhase, PhaseUptime > phases, final List< int[] > maxed, final int endLoop ) {
        this.timelines = Collections.unmodifiableList( timelines );
        this.groups = Collections.unmodifiableMap( groups );
        this.phases = Collections.unmodifiableMap( phases );
        this.maxed = maxed;
        this.endLoop = endLoop;
    }

    /** @return every slot timeline: per structure in display order, the main slot, then the reactor slot when it ever had one */
    public List< StructureTimeline > getTimelines() {
        return timelines;
    }

    /** @return the timeline of a structure's slot, or null */
    public StructureTimeline getTimeline( final int structureTag, final int slot ) {
        for ( final StructureTimeline timeline : timelines )
            if ( timeline.getStructureTag() == structureTag && timeline.getSlot() == slot )
                return timeline;
        return null;
    }

    /** @return the main slots of a group, in display order */
    public List< StructureTimeline > getMainTimelines( final ProductionGroup group ) {
        final List< StructureTimeline > result = new ArrayList<>();
        for ( final StructureTimeline timeline : timelines )
            if ( timeline.getGroup() == group && timeline.getSlot() == ProductionInterval.MAIN_SLOT )
                result.add( timeline );
        return result;
    }

    /** @return the group bars in display order */
    public Map< ProductionGroup, GroupTimeline > getGroups() {
        return groups;
    }

    /** @return the uptimes per phase the player reached (a building-loop belongs to the player's phase at that loop) */
    public Map< LarvaGamePhase, PhaseUptime > getPhases() {
        return phases;
    }

    /** @return the uptimes over any window, e.g. 0:00 to 6:00 for the CC/Nexus uptime milestone column */
    public PhaseUptime window( final int from, final int to ) {
        return ProductionUptimeCalculator.window( timelines, groups.values(), from, to );
    }

    /** @return the uptimes over the whole game, e.g. the army uptime milestone column */
    public PhaseUptime getGame() {
        return window( 0, endLoop );
    }

    /** @return the maxed intervals that made loops not available */
    public List< int[] > getMaxedIntervals() {
        return maxed;
    }
}
