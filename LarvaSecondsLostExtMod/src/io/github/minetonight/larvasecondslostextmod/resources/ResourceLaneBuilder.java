package io.github.minetonight.larvasecondslostextmod.resources;

import java.util.ArrayList;
import java.util.List;

/**
 * Builds a heat-map lane from a player's samples (Epic 24, 3.6, OQ-9): each sample's bank holds from its loop to the next sample's;
 * neighboring windows of the same level merge into one segment. The last sample opens no window (the game writes it at the end, F-8),
 * and a window of no length is skipped. Pure and stateless.
 */
public final class ResourceLaneBuilder {

    private ResourceLaneBuilder() {
    }

    /**
     * @param kind the lane's resource
     * @param samples the player's samples in loop order
     * @return the lane; without segments when fewer than two samples have different loops
     */
    public static ResourceLane build( final ResourceKind kind, final List< ResourceSample > samples ) {
        final List< ResourceLane.Segment > segments = new ArrayList<>();
        int start = -1;
        int end = -1;
        ResourceBankLevel level = null;
        int highest = 0;
        for ( int i = 0; i + 1 < samples.size(); i++ ) {
            final ResourceSample sample = samples.get( i );
            final int windowEnd = samples.get( i + 1 ).getLoop();
            if ( windowEnd <= sample.getLoop() )
                continue;
            final int bank = kind.bank( sample );
            final ResourceBankLevel windowLevel = ResourceBankLevel.of( bank );
            if ( level == windowLevel && end == sample.getLoop() ) {
                end = windowEnd;
                highest = Math.max( highest, bank );
                continue;
            }
            if ( level != null )
                segments.add( new ResourceLane.Segment( start, end, level, highest ) );
            start = sample.getLoop();
            end = windowEnd;
            level = windowLevel;
            highest = bank;
        }
        if ( level != null )
            segments.add( new ResourceLane.Segment( start, end, level, highest ) );
        return new ResourceLane( kind, segments );
    }
}
