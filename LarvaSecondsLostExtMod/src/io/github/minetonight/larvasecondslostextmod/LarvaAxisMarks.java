package io.github.minetonight.larvasecondslostextmod;

import io.github.minetonight.larvasecondslostextmod.production.TerranProtossPlayerAnalysis;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * The ticks of one player's time axis (Epic 33): where mid, late and end game start when the player reached them (D-02; early game
 * always starts at 0:00 and has none) and when each milestone was reached
 * (D-03), in time order, phases first at the same loop.
 */
final class LarvaAxisMarks {

    static final String TIMES = "\u00d7";

    private static final Comparator< LarvaAxisMark > IN_TIME_ORDER = new Comparator< LarvaAxisMark >() {
        @Override
        public int compare( final LarvaAxisMark a, final LarvaAxisMark b ) {
            if ( a.loop != b.loop )
                return a.loop < b.loop ? -1 : 1;
            return a.group.ordinal() - b.group.ordinal();
        }
    };

    private LarvaAxisMarks() {
    }

    /** @return the player's marks in time order; empty without a model or data */
    static List< LarvaAxisMark > of( final LarvaTimelineModel model, final String player ) {
        if ( model == null || player == null )
            return Collections.emptyList();
        final List< LarvaAxisMark > marks = new ArrayList<>();
        addPhases( marks, phasesOf( model, player ) );
        addMilestones( marks, model.getPlayerMilestones( player ), raceOf( model, player ) );
        Collections.sort( marks, IN_TIME_ORDER );
        return marks;
    }

    /** @return the player's phase intervals: the Zerg phase table, else the Terran/Protoss analysis; null for none */
    static Map< LarvaGamePhase, LarvaPhaseInterval > phasesOf( final LarvaTimelineModel model, final String player ) {
        final LarvaPlayerPhaseTable table = model.getPlayerPhaseTable( player );
        if ( table != null )
            return table.getPhaseIntervalMap();
        final LarvaAnalysisReport report = model.getLarvaAnalysisReport();
        final TerranProtossPlayerAnalysis analysis = report == null ? null : report.getTerranProtossByPlayerName().get( player );
        return analysis == null ? null : analysis.getPhases();
    }

    private static LarvaRace raceOf( final LarvaTimelineModel model, final String player ) {
        final LarvaAnalysisReport report = model.getLarvaAnalysisReport();
        final LarvaRace race = report == null ? null : report.getRaceByPlayerName().get( player );
        return race == null ? LarvaRace.ZERG : race;
    }

    static void addPhases( final List< LarvaAxisMark > marks, final Map< LarvaGamePhase, LarvaPhaseInterval > phases ) {
        if ( phases == null )
            return;
        for ( final LarvaGamePhase phase : LarvaGamePhase.values() ) {
            if ( phase == LarvaGamePhase.EARLY )
                continue; // always at 0:00, where the axis already says 0:00 (maintainer 2026-12-30)
            final Integer start = LarvaPhaseLinePreset.startIfReached( phases, phase );
            if ( start != null )
                marks.add( new LarvaAxisMark( start.intValue(), LarvaAxisMark.Group.PHASE, phaseLabel( phase ),
                        phase.getDisplayLabel() + " game (" + phaseLabel( phase ) + ") from " + LarvaGameClock.format( start.intValue() ) ) );
        }
    }

    static void addMilestones( final List< LarvaAxisMark > marks, final LarvaPlayerMilestones milestones, final LarvaRace race ) {
        if ( milestones == null )
            return;
        for ( final LarvaMilestone milestone : LarvaMilestone.of( race ) ) {
            final Integer loop = milestones.getLoop( milestone );
            if ( loop != null )
                marks.add( new LarvaAxisMark( loop.intValue(), groupOf( milestone ), labelOf( milestone ),
                        milestone.getLabel( race ) + " at " + LarvaGameClock.format( loop.intValue() ) ) );
        }
    }

    static String phaseLabel( final LarvaGamePhase phase ) {
        switch ( phase ) {
            case MID :
                return "MG";
            case LATE :
                return "LG";
            case END :
            default :
                return "EG"; // early game has no mark, so EG is the end game
        }
    }

    static LarvaAxisMark.Group groupOf( final LarvaMilestone milestone ) {
        switch ( milestone.getKind() ) {
            case DRONES :
                return LarvaAxisMark.Group.WORKERS;
            case QUEENS :
                return LarvaAxisMark.Group.QUEENS;
            case SUPPLY :
            default :
                return LarvaAxisMark.Group.SUPPLY;
        }
    }

    /** @return {@code ×44} (the wrench is painted before it), {@code 100}, {@code 4×Q} */
    static String labelOf( final LarvaMilestone milestone ) {
        switch ( milestone.getKind() ) {
            case DRONES :
                return TIMES + milestone.getThreshold();
            case QUEENS :
                return milestone.getThreshold() + TIMES + "Q";
            case SUPPLY :
            default :
                return String.valueOf( milestone.getThreshold() );
        }
    }
}
