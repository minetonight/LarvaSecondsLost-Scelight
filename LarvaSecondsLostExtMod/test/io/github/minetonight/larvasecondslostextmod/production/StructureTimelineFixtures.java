package io.github.minetonight.larvasecondslostextmod.production;

import java.util.Collections;
import java.util.List;

/** Builds structure timelines for tests outside this package (Epic 29's gap histograms). */
public final class StructureTimelineFixtures {

    private StructureTimelineFixtures() {
    }

    /** @return the main slot of a structure of the group that lives over the window and produces in the intervals */
    public static StructureTimeline mainSlot( final ProductionGroup group, final int[] life, final List< int[] > producing ) {
        final List< int[] > none = Collections.emptyList();
        return StructureTimeline.build( 1, group, ProductionInterval.MAIN_SLOT, Collections.singletonList( life ), producing, none, none, none );
    }
}
