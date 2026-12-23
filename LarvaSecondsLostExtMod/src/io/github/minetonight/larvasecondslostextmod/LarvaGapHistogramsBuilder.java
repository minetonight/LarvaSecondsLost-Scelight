package io.github.minetonight.larvasecondslostextmod;

import io.github.minetonight.larvasecondslostextmod.energy.PlayerEnergyAnalysis;
import io.github.minetonight.larvasecondslostextmod.energy.TownhallEnergyStats;
import io.github.minetonight.larvasecondslostextmod.gaps.Gap;
import io.github.minetonight.larvasecondslostextmod.gaps.GapKind;
import io.github.minetonight.larvasecondslostextmod.gaps.PlayerGaps;
import io.github.minetonight.larvasecondslostextmod.production.ProductionInterval;
import io.github.minetonight.larvasecondslostextmod.production.StructureTimeline;
import io.github.minetonight.larvasecondslostextmod.production.TerranProtossPlayerAnalysis;
import io.github.minetonight.larvasecondslostextmod.rhythm.PlayerRhythmAnalysis;
import io.github.minetonight.larvasecondslostextmod.rhythm.SpendingGap;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The players' gaps for the histograms (Epic 29) from a replay's analysis: every gap of each kind, unfiltered and uncapped (D-02).
 */
final class LarvaGapHistogramsBuilder {

    private LarvaGapHistogramsBuilder() {
    }

    /** @return each player's gaps by name: the Zerg players with a phase table, then the Terran and Protoss players; empty without a report */
    static Map< String, PlayerGaps > build( final LarvaAnalysisReport report ) {
        if ( report == null )
            return Collections.emptyMap();
        final Map< String, PlayerGaps > result = new LinkedHashMap<>();
        for ( final Map.Entry< String, PlayerRhythmAnalysis > entry : report.getRhythmAnalysisByPlayerName().entrySet() ) {
            final LarvaPlayerPhaseTable table = report.getPlayerPhaseTable( entry.getKey() );
            if ( table == null || entry.getValue() == null )
                continue;
            final Map< GapKind, List< Gap > > gaps = new LinkedHashMap<>();
            gaps.put( GapKind.LARVA, larvaGaps( entry.getValue().getGaps() ) );
            result.put( entry.getKey(), new PlayerGaps( gaps, table.getPhaseIntervalMap() ) );
        }
        for ( final Map.Entry< String, TerranProtossPlayerAnalysis > entry : report.getTerranProtossByPlayerName().entrySet() ) {
            final PlayerGaps gaps = terranProtossGaps( entry.getValue() );
            if ( gaps != null )
                result.put( entry.getKey(), gaps );
        }
        return result;
    }

    /** @return a Terran's or a Protoss' gaps of every kind of the race, in dropdown order; null for another race */
    static PlayerGaps terranProtossGaps( final TerranProtossPlayerAnalysis analysis ) {
        if ( analysis.getRace() != LarvaRace.TERRAN && analysis.getRace() != LarvaRace.PROTOSS )
            return null;
        final Map< GapKind, List< Gap > > gaps = new LinkedHashMap<>();
        for ( final GapKind kind : GapKind.of( analysis.getRace() ) ) {
            if ( kind == GapKind.ARMY_PRODUCTION )
                gaps.put( kind, armyProductionGaps( analysis.getProduction().getTimelines() ) );
            else if ( kind == GapKind.WORKER_PRODUCTION )
                gaps.put( kind, workerPauses( analysis.getProduction().getTimelines() ) );
            else
                gaps.put( kind, energyGaps( analysis.getEnergy(), analysis.getEndLoop() ) );
        }
        return new PlayerGaps( gaps, analysis.getPhases() );
    }

    /** @return every spending gap, whatever ended it */
    static List< Gap > larvaGaps( final List< SpendingGap > spendingGaps ) {
        final List< Gap > gaps = new ArrayList<>();
        for ( final SpendingGap gap : spendingGaps )
            gaps.add( new Gap( gap.getStartLoop() + gap.getLengthLoops(), gap.getLengthLoops() ) );
        return gaps;
    }

    /** @return each idle stretch of the slots that are not a townhall's, uncapped; one still open at the game's end ends there */
    static List< Gap > armyProductionGaps( final List< StructureTimeline > timelines ) {
        final List< Gap > gaps = new ArrayList<>();
        for ( final StructureTimeline timeline : timelines )
            if ( !timeline.getGroup().isTownhalls() )
                for ( final int[] stretch : timeline.idleStretches() )
                    gaps.add( Gap.between( stretch[ 0 ], stretch[ 1 ] ) );
        return gaps;
    }

    /** @return each idle stretch of a townhall's main slot (the milestones line's pauses), uncapped */
    static List< Gap > workerPauses( final List< StructureTimeline > timelines ) {
        final List< Gap > gaps = new ArrayList<>();
        for ( final StructureTimeline timeline : timelines )
            if ( timeline.getGroup().isTownhalls() && timeline.getSlot() == ProductionInterval.MAIN_SLOT )
                for ( final int[] stretch : timeline.idleStretches() )
                    gaps.add( Gap.between( stretch[ 0 ], stretch[ 1 ] ) );
        return gaps;
    }

    /** @return each wait of a townhall from 50 energy to its next cast, ending at the cast; empty without energy */
    static List< Gap > energyGaps( final PlayerEnergyAnalysis energy, final int endLoop ) {
        final List< Gap > gaps = new ArrayList<>();
        if ( energy == null )
            return gaps;
        for ( final TownhallEnergyStats townhall : energy.statsIn( 0, endLoop ) )
            for ( final TownhallEnergyStats.Wait wait : townhall.getWaits() )
                gaps.add( new Gap( wait.getCast().getLoop(), wait.getLoops() ) );
        return gaps;
    }
}
