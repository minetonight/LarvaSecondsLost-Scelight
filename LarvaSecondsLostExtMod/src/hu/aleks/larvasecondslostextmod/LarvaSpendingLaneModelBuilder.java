package hu.aleks.larvasecondslostextmod;

import hu.aleks.larvasecondslostextmod.rhythm.PlayerRhythmAnalysis;
import hu.aleks.larvasecondslostextmod.rhythm.RoundSnapshot;
import hu.aleks.larvasecondslostextmod.rhythm.SpendingGap;
import hu.aleks.larvasecondslostextmod.rhythm.SpendingRound;

import java.util.ArrayList;
import java.util.List;

/** Builds a player's Larva spent lane from the spending rhythm (Epic 22, S08). */
final class LarvaSpendingLaneModelBuilder {

    LarvaSpendingLaneModel build( final PlayerRhythmAnalysis analysis ) {
        final List< LarvaSpendingLaneModel.Tick > ticks = new ArrayList<>();
        for ( int i = 0; i < analysis.getRounds().size(); i++ ) {
            final SpendingRound round = analysis.getRounds().get( i );
            final RoundSnapshot snapshot = analysis.getSnapshots().get( i );
            final SpendingGap gapBefore = i == 0 ? null : analysis.getGaps().get( i - 1 );
            ticks.add( new LarvaSpendingLaneModel.Tick( LarvaGameClock.loopToMs( round.getStartLoop() ), snapshot.getLarvaLeft(), snapshot.isCouldSpend(),
                    LarvaSpendingTooltipText.tooltip( round, snapshot, gapBefore ) ) );
        }
        return new LarvaSpendingLaneModel( ticks );
    }
}
