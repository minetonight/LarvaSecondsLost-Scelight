package io.github.minetonight.larvasecondslostextmod;

import io.github.minetonight.larvasecondslostextmod.zergproduction.ZergProductionCapacity;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Builds the normalized module-owned timeline model used by the supported Larva chart.
 */
public class LarvaTimelineModelBuilder {

    /** Maximum allowed distance between a hovered point and a resource snapshot: one PlayerStats interval. */
    private static final int SNAPSHOT_MATCH_WINDOW_LOOPS = LarvaGameClock.PLAYER_STATS_INTERVAL_LOOPS;

    /** Dot-column spacing in game clock seconds for 1- and 2-larva rhythm hints. */
    private static final int LARVA_DOT_STEP_SECONDS = 2;

    /** First cumulative label shown inside a 3+ larva window. */
    private static final int ACCUMULATION_LABEL_START = 6;

    /** Step between cumulative labels shown inside a 3+ larva window. */
    private static final int ACCUMULATION_LABEL_STEP = 3;

    /** Minimum width of a placeholder interval so it remains visible on short replays. */
    private static final long MIN_PLACEHOLDER_WINDOW_MS = 10000L;

    /** Timeline title; the replay page shows it in a Swing row with the legend tip (E23-S28), the timeline no longer paints it. */
    static final String TITLE = "Macro timelines";

    /** Empty message used when no rows are available yet. */
    private static final String EMPTY_MESSAGE = "No qualifying Zerg hatcheries were found in this replay.";

    /** Suffix used for per-hatchery totals. */
    private static final String POTENTIAL_LARVA_MISSED_SUFFIX = " potential larva missed";

    /** Suffix used for per-hatchery injected-larva totals. */
    private static final String POTENTIAL_INJECTED_LARVA_MISSED_SUFFIX = " potential injected larva missed";

    /** Larva generated suffix of the player summary line (E20-S13). */
    private static final String LARVA_GENERATED_SUFFIX = " larva generated";

    /** Inject larva missed suffix of the player summary line (E20-S13; the hatchery rows keep "potential injected larva missed"). */
    private static final String INJECT_LARVA_MISSED_SUFFIX = " inject larva missed";

    /** Red (missed-inject) loops represented by one missed inject. */
    private static final int MISSED_INJECT_THRESHOLD_LOOPS = LarvaGameClock.INJECT_CYCLE_LOOPS;

    /** Potential injected larva counted for each missed-inject threshold. */
    private static final int MISSED_INJECT_LARVA_PER_THRESHOLD = 3;

    /** Stable 3+ larva window calculator. */
    private final LarvaSaturationWindowCalculator saturationWindowCalculator = new LarvaSaturationWindowCalculator();

    /** Missed-larva threshold marker calculator. */
    private final LarvaMissedLarvaMarkerCalculator missedLarvaMarkerCalculator = new LarvaMissedLarvaMarkerCalculator();

    /**
     * Builds a timeline model from replay metadata and current larva diagnostics.
     *
     * @param replaySummary replay metadata summary
     * @param integrationMode fallback integration mode label
     * @param larvaAnalysisReport larva analysis report; may be <code>null</code>
     * @param fallbackPreviewStartMs fallback preview interval start
     * @param fallbackPreviewEndMs fallback preview interval end
     * @return normalized timeline model
     */
    public LarvaTimelineModel build( final ReplaySummary replaySummary, final String integrationMode, final LarvaAnalysisReport larvaAnalysisReport,
            final long fallbackPreviewStartMs, final long fallbackPreviewEndMs ) {
        final long replayLengthMs = replaySummary == null ? 0L : replaySummary.getLengthMs();
        final String replayLengthLabel = replaySummary == null ? "0:00" : replaySummary.getLength();

        final List< LarvaTimelineRow > rowList = new ArrayList<>();
        if ( replaySummary != null && replayLengthMs > 0L && larvaAnalysisReport != null && !larvaAnalysisReport.getTimelineList().isEmpty() )
            populateReplayDerivedRows( replayLengthMs, larvaAnalysisReport, rowList );

        // a placeholder only for a replay without any player block: a game without a Zerg shows its Terran and Protoss players (2026-12-16)
        if ( rowList.isEmpty() && replaySummary != null && replayLengthMs > 0L
                && ( larvaAnalysisReport == null || larvaAnalysisReport.getTerranProtossByPlayerName().isEmpty() ) )
            rowList.add( createFallbackRow( replayLengthMs, fallbackPreviewStartMs, fallbackPreviewEndMs ) );

        final Map< String, LarvaPlayerPhaseTable > playerPhaseTableMap = buildPlayerPhaseTableMap( rowList, larvaAnalysisReport );
        final Map< String, LarvaPlayerMilestones > milestonesMap = buildPlayerMilestonesMap( playerPhaseTableMap, replaySummary, larvaAnalysisReport );
        final Map< String, LarvaProductionLaneModel > productionMap = buildPlayerProductionLaneMap( larvaAnalysisReport, milestonesMap );
        // E23-S28 (OQ-29): no painted subtitle or mode label; the legend tip has their content
        return new LarvaTimelineModel( TITLE, "", "", buildGroupOverviewLabelMap( rowList, larvaAnalysisReport ),
            playerPhaseTableMap, milestonesMap,
            buildPlayerSupplyRailMap( playerPhaseTableMap, replaySummary, larvaAnalysisReport ),
            buildPlayerSpendingLaneMap( playerPhaseTableMap, larvaAnalysisReport ), productionMap,
            buildPlayerResearchLaneMap( playerPhaseTableMap, larvaAnalysisReport ),
            LarvaResourceLanesModelBuilder.build( larvaAnalysisReport ), // Epic 24: the resource lanes of every player block
            buildGroupColorMap( replaySummary, rowList, productionMap.keySet() ), larvaAnalysisReport, replayLengthMs, replayLengthLabel,
            EMPTY_MESSAGE, rowList );
    }

    /**
     * Builds replay-derived placeholder rows from per-hatchery timelines.
     *
     * @param replayLengthMs replay length in milliseconds
     * @param larvaAnalysisReport larva analysis report
     * @param rowList target row list
     */
    private void populateReplayDerivedRows( final long replayLengthMs, final LarvaAnalysisReport larvaAnalysisReport,
            final List< LarvaTimelineRow > rowList ) {
        final Map< Integer, Integer > hatcheryNumbers = LarvaHatcheryNumbers.of( larvaAnalysisReport.getTimelineList() );
        for ( final HatcheryLarvaTimeline timeline : larvaAnalysisReport.getTimelineList() ) {
            final Integer number = hatcheryNumbers.get( Integer.valueOf( timeline.getHatcheryTag() ) );
            final LarvaTimelineRow row = number == null ? null
                    : createReplayDerivedRow( replayLengthMs, timeline, number.intValue(), larvaAnalysisReport );
            if ( row != null )
                rowList.add( row );
        }
    }

    /**
     * Creates one replay-derived placeholder row from a hatchery timeline.
     *
     * @param replayLengthMs replay length in milliseconds
         * @param timeline hatchery larva timeline
     * @param hatcheryNumber the hatchery's number among the player's, by completion
     * @param larvaAnalysisReport larva analysis report
     * @return timeline row; may be <code>null</code>
     */
    private LarvaTimelineRow createReplayDerivedRow( final long replayLengthMs, final HatcheryLarvaTimeline timeline, final int hatcheryNumber,
            final LarvaAnalysisReport larvaAnalysisReport ) {
        if ( timeline.getCountPointList().isEmpty() || !timeline.isCompleted() || timeline.getCreatedLarvaCount() <= 0 )
            return null;

        final int visibleStartLoop = saturationWindowCalculator.resolveVisibleStartLoop( timeline );
        final int visibleEndLoop = saturationWindowCalculator.resolveVisibleEndLoop( timeline, larvaAnalysisReport.getReplayLengthLoops() );
        if ( visibleStartLoop < 0 || visibleEndLoop <= visibleStartLoop )
            return null;

        final long startMs = clampToReplay( LarvaGameClock.loopToMs( visibleStartLoop ), replayLengthMs );
        final long endMs = clampToReplay( LarvaGameClock.loopToMs( visibleEndLoop ), replayLengthMs );
        if ( endMs <= startMs )
            return null;

        final List< LarvaSaturationWindow > saturationWindowList = saturationWindowCalculator.buildWindows( timeline, larvaAnalysisReport.getReplayLengthLoops() );
        final String playerName = safeText( timeline.getPlayerName(), "Unknown player" );
        final String hatcheryType = safeText( timeline.getHatcheryType(), "Hatchery" );

        final HatcheryInjectTimeline injectTimeline = findInjectTimeline( larvaAnalysisReport, timeline.getHatcheryTag() );
        final HatcheryIdleInjectTimeline idleInjectTimeline = findIdleInjectTimeline( larvaAnalysisReport, timeline.getHatcheryTag() );

        final List< LarvaTimelineMarker > rawMarkerList = new ArrayList<>();
        rawMarkerList.addAll( missedLarvaMarkerCalculator.buildMarkers( saturationWindowList ) );
        rawMarkerList.addAll( buildMissedInjectMarkers( idleInjectTimeline, larvaAnalysisReport ) );
        sortMarkersByLoop( rawMarkerList );

        final List< LarvaTimelineMarker > markerList = attachMarkerHoverData( rawMarkerList, playerName, larvaAnalysisReport );
        final List< LarvaTimelineDecoration > decorationList = buildDecorations( timeline, visibleStartLoop, visibleEndLoop, larvaAnalysisReport );

        final List< LarvaTimelineSegment > segmentList = new ArrayList<>();
        for ( final LarvaSaturationWindow window : saturationWindowList )
            segmentList.add( new LarvaTimelineSegment( LarvaGameClock.loopToMs( window.getStartLoop() ), LarvaGameClock.loopToMs( window.getEndLoop() ),
                "3+ larva " + LarvaGameClock.format( window.getStartLoop() ) + "-" + LarvaGameClock.format( window.getEndLoop() ), LarvaTimelineSegment.Kind.SATURATION_WINDOW,
                buildWindowTooltipText( window, playerName, larvaAnalysisReport ) ) );

        appendInjectSegments( segmentList, injectTimeline, larvaAnalysisReport );
        appendIdleInjectSegments( segmentList, idleInjectTimeline, larvaAnalysisReport );

        final String rowLabel = hatcheryType + " " + hatcheryNumber;
        final int missedLarvaCount = countMarkers( markerList, LarvaTimelineMarker.Kind.MISSED_LARVA );
        final int potentialInjectedLarvaMissedCount = countMarkers( markerList, LarvaTimelineMarker.Kind.MISSED_INJECT_LARVA ) * MISSED_INJECT_LARVA_PER_THRESHOLD;
        final String detailLabel = missedLarvaCount + POTENTIAL_LARVA_MISSED_SUFFIX;
        final String secondaryDetailLabel = potentialInjectedLarvaMissedCount + POTENTIAL_INJECTED_LARVA_MISSED_SUFFIX;
        return new LarvaTimelineRow( playerName, rowLabel, detailLabel, secondaryDetailLabel, startMs, endMs, missedLarvaCount,
            potentialInjectedLarvaMissedCount, segmentList, markerList, decorationList,
            queenTrainings( larvaAnalysisReport.getQueenBirths( timeline.getHatcheryTag() ), visibleStartLoop ) );
    }

    /**
     * @param births the birth loops of the queens the hatchery trained, ascending
     * @param rowStartLoop the rail's first loop: a training is not drawn before it
     * @return one stretch per queen: from its birth back by the queen's train time to the birth (2026-12-16: the purple stripe)
     */
    static List< LarvaTimelineSegment > queenTrainings( final List< Integer > births, final int rowStartLoop ) {
        final List< LarvaTimelineSegment > trainings = new ArrayList<>();
        for ( final Integer birth : births ) {
            final int end = birth.intValue();
            final int start = Math.max( rowStartLoop, end - ZergQueenTrainings.QUEEN_TRAIN_LOOPS );
            if ( end <= start )
                continue;
            trainings.add( new LarvaTimelineSegment( LarvaGameClock.loopToMs( start ), LarvaGameClock.loopToMs( end ), "Queen",
                    LarvaTimelineSegment.Kind.QUEEN_TRAINING, "<html><b>Training a queen</b> " + LarvaProductionTooltipText.range( start, end )
                            + "<br/>The queen was born at " + LarvaGameClock.format( end ) + "</html>" ) );
        }
        return trainings;
    }

    /**
     * Rebuilds gray dot and accumulation-label decorations from hatchery count points.
     *
     * @param timeline hatchery timeline
     * @param larvaAnalysisReport analysis report used for loop-to-time conversion
     * @return immutable-ready decoration list
     */
    private List< LarvaTimelineDecoration > buildDecorations( final HatcheryLarvaTimeline timeline, final int visibleStartLoop,
            final int visibleEndLoop, final LarvaAnalysisReport larvaAnalysisReport ) {
        final List< HatcheryLarvaTimeline.CountPoint > pointList = normalizeCountPoints( timeline, visibleEndLoop );
        if ( pointList.isEmpty() )
            return Collections.emptyList();

        final List< LarvaTimelineDecoration > decorationList = new ArrayList<>();
        int previousLarvaCount = 0;

        for ( int i = 0; i < pointList.size(); i++ ) {
            final HatcheryLarvaTimeline.CountPoint point = pointList.get( i );
            final int intervalStartLoop = Math.max( point.getLoop(), visibleStartLoop );
            final int nextLoop = i + 1 < pointList.size() ? pointList.get( i + 1 ).getLoop() : visibleEndLoop;
            final int intervalEndLoop = Math.min( nextLoop, visibleEndLoop );
            if ( intervalEndLoop <= intervalStartLoop )
                continue;

            final int larvaCount = point.getLarvaCount();
            if ( larvaCount == 1 || larvaCount == 2 )
                addDotDecorations( decorationList, intervalStartLoop, intervalEndLoop, larvaCount, larvaAnalysisReport );
            if ( larvaCount >= 3 )
                addLarvaCountLabels( decorationList, intervalStartLoop, previousLarvaCount, larvaCount, larvaAnalysisReport );
            previousLarvaCount = larvaCount;
        }

        return decorationList;
    }

    /**
     * Adds one- or two-larva dot columns for a visible interval.
     *
     * @param decorationList target decoration list
     * @param startLoop visible interval start loop
     * @param endLoop visible interval end loop
     * @param larvaCount larva count represented by the dots
     * @param larvaAnalysisReport analysis report used for time conversion
     */
    private void addDotDecorations( final List< LarvaTimelineDecoration > decorationList, final int startLoop, final int endLoop,
            final int larvaCount, final LarvaAnalysisReport larvaAnalysisReport ) {
        final int larvaDotStepLoops = LarvaGameClock.secondsToLoops( LARVA_DOT_STEP_SECONDS );
        final int durationLoops = endLoop - startLoop;
        if ( durationLoops <= 0 || larvaDotStepLoops <= 0 )
            return;

        if ( durationLoops <= larvaDotStepLoops ) {
            decorationList.add( new LarvaTimelineDecoration( LarvaTimelineDecoration.Kind.LARVA_DOT_COLUMN,
                    LarvaGameClock.loopToMs( startLoop + durationLoops / 2 ), larvaCount, null ) );
            return;
        }

        for ( int loop = startLoop + larvaDotStepLoops / 2; loop < endLoop; loop += larvaDotStepLoops )
            decorationList.add( new LarvaTimelineDecoration( LarvaTimelineDecoration.Kind.LARVA_DOT_COLUMN,
                    LarvaGameClock.loopToMs( loop ), larvaCount, null ) );
    }

    /**
     * Adds actual 6/9/12... larva-count labels when a hatchery reaches those counts.
     *
     * @param decorationList target decoration list
     * @param loop loop where the current larva count becomes active
     * @param previousLarvaCount previous larva count before the change
     * @param larvaCount current larva count after the change
     * @param larvaAnalysisReport analysis report used for time conversion
     */
    private void addLarvaCountLabels( final List< LarvaTimelineDecoration > decorationList, final int loop, final int previousLarvaCount,
            final int larvaCount, final LarvaAnalysisReport larvaAnalysisReport ) {
        if ( larvaCount < ACCUMULATION_LABEL_START || larvaCount <= previousLarvaCount )
            return;

        for ( int labelValue = ACCUMULATION_LABEL_START; labelValue <= larvaCount; labelValue += ACCUMULATION_LABEL_STEP ) {
            if ( labelValue <= previousLarvaCount )
                continue;

            decorationList.add( new LarvaTimelineDecoration( LarvaTimelineDecoration.Kind.ACCUMULATION_LABEL,
                    LarvaGameClock.loopToMs( loop ), 0, String.valueOf( labelValue ) ) );
        }
    }

    /**
     * Normalizes count points for deterministic row-decoration placement.
     *
     * @param timeline hatchery timeline
     * @param visibleEndLoop visible row end loop
     * @return normalized point list
     */
    private List< HatcheryLarvaTimeline.CountPoint > normalizeCountPoints( final HatcheryLarvaTimeline timeline, final int visibleEndLoop ) {
        if ( timeline == null || timeline.getCountPointList().isEmpty() )
            return Collections.emptyList();

        final List< HatcheryLarvaTimeline.CountPoint > sortedPointList = new ArrayList<>();
        for ( final HatcheryLarvaTimeline.CountPoint point : timeline.getCountPointList() ) {
            if ( point == null || point.getLoop() < 0 || point.getLoop() > visibleEndLoop )
                continue;
            sortedPointList.add( point );
        }

        if ( sortedPointList.isEmpty() )
            return Collections.emptyList();

        Collections.sort( sortedPointList, new Comparator< HatcheryLarvaTimeline.CountPoint >() {
            @Override
            public int compare( final HatcheryLarvaTimeline.CountPoint left, final HatcheryLarvaTimeline.CountPoint right ) {
                return left.getLoop() < right.getLoop() ? -1 : left.getLoop() == right.getLoop() ? 0 : 1;
            }
        } );

        final List< HatcheryLarvaTimeline.CountPoint > normalizedPointList = new ArrayList<>( sortedPointList.size() );
        for ( final HatcheryLarvaTimeline.CountPoint point : sortedPointList ) {
            if ( !normalizedPointList.isEmpty() && normalizedPointList.get( normalizedPointList.size() - 1 ).getLoop() == point.getLoop() )
                normalizedPointList.set( normalizedPointList.size() - 1, point );
            else
                normalizedPointList.add( point );
        }

        return normalizedPointList;
    }

    /**
     * Resolves the inject timeline for a hatchery tag.
     *
     * @param larvaAnalysisReport analysis report
     * @param hatcheryTag hatchery tag to resolve
     * @return matching inject timeline; may be <code>null</code>
     */
    private HatcheryInjectTimeline findInjectTimeline( final LarvaAnalysisReport larvaAnalysisReport, final int hatcheryTag ) {
        if ( larvaAnalysisReport == null || larvaAnalysisReport.getInjectTimelineList() == null )
            return null;

        for ( final HatcheryInjectTimeline injectTimeline : larvaAnalysisReport.getInjectTimelineList() )
            if ( injectTimeline != null && injectTimeline.getHatcheryTag() == hatcheryTag )
                return injectTimeline;

        return null;
    }

    /**
     * Resolves the idle-inject timeline for a hatchery tag.
     *
     * @param larvaAnalysisReport analysis report
     * @param hatcheryTag hatchery tag to resolve
     * @return matching idle-inject timeline; may be <code>null</code>
     */
    private HatcheryIdleInjectTimeline findIdleInjectTimeline( final LarvaAnalysisReport larvaAnalysisReport, final int hatcheryTag ) {
        if ( larvaAnalysisReport == null || larvaAnalysisReport.getIdleInjectTimelineList() == null )
            return null;

        for ( final HatcheryIdleInjectTimeline idleInjectTimeline : larvaAnalysisReport.getIdleInjectTimelineList() )
            if ( idleInjectTimeline != null && idleInjectTimeline.getHatcheryTag() == hatcheryTag )
                return idleInjectTimeline;

        return null;
    }

    /**
     * Appends normalized inject-window segments to a row segment list.
     *
     * @param segmentList target segment list
     * @param injectTimeline inject timeline for the hatchery
     * @param larvaAnalysisReport analysis report used for snapshot lookup
     */
    private void appendInjectSegments( final List< LarvaTimelineSegment > segmentList, final HatcheryInjectTimeline injectTimeline,
            final LarvaAnalysisReport larvaAnalysisReport ) {
        if ( segmentList == null || injectTimeline == null || injectTimeline.getInjectWindowList().isEmpty() )
            return;

        for ( final HatcheryInjectWindow injectWindow : injectTimeline.getInjectWindowList() ) {
            if ( injectWindow == null )
                continue;

            segmentList.add( new LarvaTimelineSegment( injectWindow.getStartMs(), injectWindow.getEndMs(),
                    "Inject " + injectWindow.getStartTimeLabel() + "-" + injectWindow.getEndTimeLabel(), LarvaTimelineSegment.Kind.INJECT_WINDOW,
                    buildInjectTooltipText( injectWindow, injectTimeline, larvaAnalysisReport ) ) );
        }
    }

    /**
     * Appends normalized idle-inject segments to a row segment list.
     *
     * @param segmentList target segment list
     * @param idleInjectTimeline idle-inject timeline for the hatchery
     * @param larvaAnalysisReport analysis report used for snapshot lookup
     */
    private void appendIdleInjectSegments( final List< LarvaTimelineSegment > segmentList,
            final HatcheryIdleInjectTimeline idleInjectTimeline, final LarvaAnalysisReport larvaAnalysisReport ) {
        if ( segmentList == null || idleInjectTimeline == null || idleInjectTimeline.getIdleWindowList().isEmpty() )
            return;

        for ( final HatcheryIdleInjectWindow idleWindow : idleInjectTimeline.getIdleWindowList() ) {
            if ( idleWindow == null )
                continue;

            final long startMs = idleWindow.getStartTimeLabel() == null ? LarvaGameClock.loopToMs( idleWindow.getStartLoop() ) : idleWindow.getStartMs();
            final long endMs = idleWindow.getEndTimeLabel() == null ? LarvaGameClock.loopToMs( idleWindow.getEndLoop() ) : idleWindow.getEndMs();
            final String startTimeLabel = idleWindow.getStartTimeLabel() == null ? LarvaGameClock.format( idleWindow.getStartLoop() ) : idleWindow.getStartTimeLabel();
            final String endTimeLabel = idleWindow.getEndTimeLabel() == null ? LarvaGameClock.format( idleWindow.getEndLoop() ) : idleWindow.getEndTimeLabel();
            segmentList.add( new LarvaTimelineSegment( startMs, endMs,
                    "Idle inject " + startTimeLabel + "-" + endTimeLabel, LarvaTimelineSegment.Kind.IDLE_INJECT_WINDOW,
                    buildIdleInjectTooltipText( idleWindow, idleInjectTimeline, larvaAnalysisReport, startTimeLabel, endTimeLabel ) ) );
        }
    }

    /**
     * Builds black threshold markers for accumulated missed inject windows.
     *
     * @param idleInjectTimeline idle inject timeline
     * @param larvaAnalysisReport analysis report used for timing conversion
     * @return chronological marker list
     */
    private List< LarvaTimelineMarker > buildMissedInjectMarkers( final HatcheryIdleInjectTimeline idleInjectTimeline,
            final LarvaAnalysisReport larvaAnalysisReport ) {
        if ( idleInjectTimeline == null || idleInjectTimeline.getIdleWindowList().isEmpty() )
            return Collections.emptyList();

        final List< HatcheryIdleInjectWindow > sortedWindowList = new ArrayList<>( idleInjectTimeline.getIdleWindowList() );
        Collections.sort( sortedWindowList, new Comparator< HatcheryIdleInjectWindow >() {
            @Override
            public int compare( final HatcheryIdleInjectWindow left, final HatcheryIdleInjectWindow right ) {
                if ( left.getStartLoop() != right.getStartLoop() )
                    return left.getStartLoop() < right.getStartLoop() ? -1 : 1;
                return left.getEndLoop() < right.getEndLoop() ? -1 : left.getEndLoop() == right.getEndLoop() ? 0 : 1;
            }
        } );

        final List< LarvaTimelineMarker > markerList = new ArrayList<>();
        final int thresholdLoops = MISSED_INJECT_THRESHOLD_LOOPS;
        int accumulatedLoops = 0;
        int potentialInjectedLarvaMissedCount = 0;
        int coveredUntilLoop = Integer.MIN_VALUE;

        for ( final HatcheryIdleInjectWindow idleWindow : sortedWindowList ) {
            if ( idleWindow == null )
                continue;

            final int effectiveStartLoop = Math.max( idleWindow.getStartLoop(), coveredUntilLoop );
            final int effectiveEndLoop = idleWindow.getEndLoop();
            if ( effectiveEndLoop <= effectiveStartLoop )
                continue;

            int loopsRemainingInWindow = effectiveEndLoop - effectiveStartLoop;
            int markerLoop = effectiveStartLoop;

            while ( accumulatedLoops + loopsRemainingInWindow >= thresholdLoops ) {
                final int loopsUntilThreshold = thresholdLoops - accumulatedLoops;
                markerLoop += loopsUntilThreshold;
                potentialInjectedLarvaMissedCount += MISSED_INJECT_LARVA_PER_THRESHOLD;
                markerList.add( new LarvaTimelineMarker( markerLoop, LarvaGameClock.loopToMs( markerLoop ),
                        "Potential injected larva missed " + potentialInjectedLarvaMissedCount + " at " + LarvaGameClock.format( markerLoop ),
                        LarvaTimelineMarker.Kind.MISSED_INJECT_LARVA, estimateMissedInjectMarkerEnergyText( idleWindow, markerLoop ) ) );

                loopsRemainingInWindow -= loopsUntilThreshold;
                accumulatedLoops = 0;
            }

            accumulatedLoops += loopsRemainingInWindow;
            coveredUntilLoop = Math.max( coveredUntilLoop, effectiveEndLoop );
        }

        return markerList;
    }

    /**
     * Sorts markers chronologically, keeping main-rail markers before dark-red-lane markers on ties.
     *
     * @param markerList marker list to sort in place
     */
    private void sortMarkersByLoop( final List< LarvaTimelineMarker > markerList ) {
        Collections.sort( markerList, new Comparator< LarvaTimelineMarker >() {
            @Override
            public int compare( final LarvaTimelineMarker left, final LarvaTimelineMarker right ) {
                if ( left.getLoop() != right.getLoop() )
                    return left.getLoop() < right.getLoop() ? -1 : 1;
                if ( left.getKind() == right.getKind() )
                    return 0;
                return left.getKind() == LarvaTimelineMarker.Kind.MISSED_LARVA ? -1 : 1;
            }
        } );
    }

    /**
     * Counts markers of the specified kind.
     *
     * @param markerList marker list
     * @param kind marker kind
     * @return marker count
     */
    private int countMarkers( final List< LarvaTimelineMarker > markerList, final LarvaTimelineMarker.Kind kind ) {
        int count = 0;
        for ( final LarvaTimelineMarker marker : markerList )
            if ( marker != null && marker.getKind() == kind )
                count++;
        return count;
    }

    /**
     * Builds the tooltip text for a replay-derived idle-inject window.
     */
    private String buildIdleInjectTooltipText( final HatcheryIdleInjectWindow idleWindow, final HatcheryIdleInjectTimeline idleInjectTimeline,
            final LarvaAnalysisReport larvaAnalysisReport, final String startTimeLabel, final String endTimeLabel ) {
        final SnapshotSelection snapshotSelection = larvaAnalysisReport == null || idleInjectTimeline == null ? SnapshotSelection.NONE
            : selectSnapshot( larvaAnalysisReport, idleInjectTimeline.getPlayerName(), idleWindow.getStartLoop() );

        final StringBuilder builder = new StringBuilder( "<html><b>Missed inject window</b><br/>" );
        builder.append( "Window: " ).append( safeText( startTimeLabel, "n/a" ) ).append( " - " ).append( safeText( endTimeLabel, "n/a" ) ).append( "<br/>" );
        builder.append( "Estimated queen energy: " ).append( probableQueenEnergyText( idleWindow ) ).append( "<br/>" );
        builder.append( "Why: " ).append( escapeTooltipText( shortenWhy( idleWindow.getDiagnosticNote() ) ) ).append( "<br/>" );
        builder.append( "Potential loss after 29s: 3 larva<br/>" );
        builder.append( buildSnapshotTooltipLines( "Window start", safeText( startTimeLabel, "n/a" ), snapshotSelection ) );
        builder.append( "</html>" );
        return builder.toString();
    }

    /** Longest "Why" text in the red-window tooltip. */
    private static final int WHY_MAX_CHARS = 160;

    /**
     * The first reason of a red window (E19-S10: which queen and which evidence put her at the hatchery), shortened for a tooltip.
     */
    static String shortenWhy( final String note ) {
        if ( note == null || note.length() == 0 )
            return "n/a";
        final int separator = note.indexOf( "; " );
        String first = separator < 0 ? note : note.substring( 0, separator );
        if ( first.length() > WHY_MAX_CHARS )
            first = first.substring( 0, WHY_MAX_CHARS - 3 ) + "...";
        return separator < 0 ? first : first + " (and more)";
    }

    /** Escapes text for Swing HTML tooltips. */
    static String escapeTooltipText( final String text ) {
        return text.replace( "&", "&amp;" ).replace( "<", "&lt;" ).replace( ">", "&gt;" );
    }

    /**
     * Attaches immutable hover metadata to marker models without leaking replay parser objects into Swing.
     *
     * @param markerList base marker list
     * @param playerName player owning the markers
     * @param larvaAnalysisReport replay analysis report containing tracker-based resource snapshots
     * @return marker list enriched with hover metadata
     */
    private List< LarvaTimelineMarker > attachMarkerHoverData( final List< LarvaTimelineMarker > markerList, final String playerName,
            final LarvaAnalysisReport larvaAnalysisReport ) {
        if ( markerList == null || markerList.isEmpty() || larvaAnalysisReport == null )
            return markerList;

        final List< LarvaTimelineMarker > enrichedMarkerList = new ArrayList<>( markerList.size() );
        for ( final LarvaTimelineMarker marker : markerList ) {
            final SnapshotSelection snapshotSelection = selectSnapshot( larvaAnalysisReport, playerName, marker.getLoop() );
            final LarvaPlayerResourceSnapshot snapshot = snapshotSelection.snapshot;
            final LarvaMarkerHoverData hoverData = snapshot == null ? null
                : new LarvaMarkerHoverData( playerName, snapshot.getLoop(), snapshot.getTimeLabel(), snapshot.getMineralsCurrent(), snapshot.getGasCurrent(),
                    snapshot.getFoodUsed(), snapshot.getFoodMade(), snapshotSelection.futureSnapshot );
            final String markerLabel = buildMarkerLabel( marker, larvaAnalysisReport );
            enrichedMarkerList.add( new LarvaTimelineMarker( marker.getLoop(), LarvaGameClock.loopToMs( marker.getLoop() ), markerLabel, marker.getKind(),
                marker.getDetailText(), hoverData, buildMarkerTooltipText( marker, markerLabel, hoverData ) ) );
        }

        return enrichedMarkerList;
    }

    /**
     * Builds the tooltip text for a replay-derived 3+ larva window.
     *
     * @param window saturation window
     * @param playerName player owning the window
     * @param larvaAnalysisReport analysis report containing resource snapshots
     * @return tooltip text
     */
    private String buildWindowTooltipText( final LarvaSaturationWindow window, final String playerName, final LarvaAnalysisReport larvaAnalysisReport ) {
        if ( window == null )
            return null;

        final SnapshotSelection snapshotSelection = larvaAnalysisReport == null ? SnapshotSelection.NONE : selectSnapshot( larvaAnalysisReport, playerName,
                window.getStartLoop() );

        final StringBuilder builder = new StringBuilder( "<html><b>3+ larva window</b><br/>" );
        builder.append( "Window: " ).append( LarvaGameClock.format( window.getStartLoop() ) ).append( " - " )
            .append( LarvaGameClock.format( window.getEndLoop() ) ).append( "<br/>" );
        builder.append( buildSnapshotTooltipLines( "Window start", LarvaGameClock.format( window.getStartLoop() ), snapshotSelection ) );
        builder.append( "</html>" );
        return builder.toString();
    }

    /**
     * Builds the tooltip text for a replay-derived inject-active window.
     *
     * @param injectWindow inject window
     * @param injectTimeline timeline owning the window
     * @param larvaAnalysisReport analysis report containing resource snapshots
     * @return tooltip text
     */
    private String buildInjectTooltipText( final HatcheryInjectWindow injectWindow, final HatcheryInjectTimeline injectTimeline,
            final LarvaAnalysisReport larvaAnalysisReport ) {
        if ( injectWindow == null )
            return null;

        final SnapshotSelection snapshotSelection = larvaAnalysisReport == null || injectTimeline == null ? SnapshotSelection.NONE
                : selectSnapshot( larvaAnalysisReport, injectTimeline.getPlayerName(), injectWindow.getStartLoop() );

        final StringBuilder builder = new StringBuilder( "<html><b>Inject active</b><br/>" );
        builder.append( "Window: " ).append( safeText( injectWindow.getStartTimeLabel(), "n/a" ) ).append( " - " )
                .append( safeText( injectWindow.getEndTimeLabel(), "n/a" ) ).append( "<br/>" );
        builder.append( "Inference: " ).append( safeText( injectWindow.getEvidenceKind(), "n/a" ) ).append( " at " )
            .append( safeText( injectWindow.getEvidenceTimeLabel(), "n/a" ) ).append( "<br/>" );
        builder.append( buildSnapshotTooltipLines( "Inject start", safeText( injectWindow.getStartTimeLabel(), "n/a" ), snapshotSelection ) );
        builder.append( "</html>" );
        return builder.toString();
    }

    /**
     * Builds the tooltip text for a missed-larva marker.
     *
     * @param marker missed-larva marker
     * @param hoverData attached hover metadata; may be <code>null</code>
     * @return tooltip text
     */
    private String buildMarkerTooltipText( final LarvaTimelineMarker marker, final String markerLabel, final LarvaMarkerHoverData hoverData ) {
        if ( markerLabel == null )
            return null;

        if ( marker != null && marker.getKind() == LarvaTimelineMarker.Kind.MISSED_INJECT_LARVA ) {
            final StringBuilder injectBuilder = new StringBuilder( "<html><b>Potential injected larva missed</b><br/>" );
            injectBuilder.append( "Threshold reached: " ).append( extractTimeFromMarkerLabel( markerLabel ) ).append( "<br/>" );
            injectBuilder.append( "Value of this tick: 3 larva<br/>" );
            injectBuilder.append( "Estimated queen energy: " ).append( safeText( marker.getDetailText(), "n/a" ) ).append( "<br/>" );
            injectBuilder.append( buildSnapshotTooltipLines( "Replay moment", extractTimeFromMarkerLabel( markerLabel ), hoverData ) );
            injectBuilder.append( "</html>" );
            return injectBuilder.toString();
        }

        final StringBuilder builder = new StringBuilder( "<html><b>" );
        builder.append( marker != null && marker.getKind() == LarvaTimelineMarker.Kind.MISSED_INJECT_LARVA ? "Potential injected larva missed"
                : "Potential larva missed" );
        builder.append( "</b><br/>" );
        builder.append( markerLabel ).append( "<br/>" );
        builder.append( buildSnapshotTooltipLines( "Missed moment", extractTimeFromMarkerLabel( markerLabel ), hoverData ) );
        builder.append( "</html>" );
        return builder.toString();
    }

    /**
     * Builds the snapshot lines for HTML tooltips.
     *
     * @param pointLabel label describing the relevant replay point
     * @param pointTimeLabel formatted replay time of the relevant point
     * @param snapshot snapshot to render; may be <code>null</code>
     * @return HTML snippet without surrounding html/body tags
     */
    private String buildSnapshotTooltipLines( final String pointLabel, final String pointTimeLabel, final SnapshotSelection snapshotSelection ) {
        final StringBuilder builder = new StringBuilder();
        builder.append( pointLabel ).append( ": " ).append( safeText( pointTimeLabel, "n/a" ) ).append( "<br/>" );

        final LarvaPlayerResourceSnapshot snapshot = snapshotSelection == null ? null : snapshotSelection.snapshot;
        if ( snapshot == null ) {
            builder.append( "Unknown at this timestamp" );
            return builder.toString();
        }

        if ( snapshotSelection.futureSnapshot )
            builder.append( "<font color='" + LarvaPalette.LIGHT.tooltipWarningHex + "'>" );
        builder.append( snapshotSelection.futureSnapshot ? "Near-future snapshot: " : "Resource snapshot: " )
                .append( safeText( snapshot.getTimeLabel(), "n/a" ) ).append( "<br/>" );
        builder.append( snapshotSelection.futureSnapshot ? "Minerals: " : "Minerals: " ).append( formatInt( snapshot.getMineralsCurrent() ) )
                .append( ", Gas: " ).append( formatInt( snapshot.getGasCurrent() ) ).append( "<br/>" );
        builder.append( "Supply: " ).append( formatSupply( snapshot.getFoodUsed(), snapshot.getFoodMade() ) );
        if ( snapshotSelection.futureSnapshot )
            builder.append( "</font>" );
        return builder.toString();
    }

    /**
     * Builds the snapshot lines for HTML tooltips.
     *
     * @param pointLabel label describing the relevant replay point
     * @param pointTimeLabel formatted replay time of the relevant point
     * @param hoverData hover metadata to render; may be <code>null</code>
     * @return HTML snippet without surrounding html/body tags
     */
    private String buildSnapshotTooltipLines( final String pointLabel, final String pointTimeLabel, final LarvaMarkerHoverData hoverData ) {
        final StringBuilder builder = new StringBuilder();
        builder.append( pointLabel ).append( ": " ).append( safeText( pointTimeLabel, "n/a" ) ).append( "<br/>" );
        if ( hoverData == null ) {
            builder.append( "Unknown at this timestamp" );
            return builder.toString();
        }

        if ( hoverData.isFutureSnapshot() )
            builder.append( "<font color='" + LarvaPalette.LIGHT.tooltipWarningHex + "'>" );
        builder.append( hoverData.isFutureSnapshot() ? "Near-future snapshot: " : "Resource snapshot: " )
                .append( safeText( hoverData.getSnapshotTimeLabel(), "n/a" ) ).append( "<br/>" );
        builder.append( "Minerals: " ).append( formatInt( hoverData.getMineralsCurrent() ) )
                .append( ", Gas: " ).append( formatInt( hoverData.getGasCurrent() ) ).append( "<br/>" );
        builder.append( "Supply: " ).append( formatSupply( hoverData.getFoodUsed(), hoverData.getFoodMade() ) );
        if ( hoverData.isFutureSnapshot() )
            builder.append( "</font>" );
        return builder.toString();
    }

    /**
     * Formats how old the resource snapshot is compared to the event point.
     *
     * @param pointTimeLabel formatted event time
     * @param snapshotTimeLabel formatted snapshot time
     * @param snapshotLoop snapshot loop if available; negative if unknown
     * @return readable age text
     */
    /**
     * Selects the best snapshot for a hovered point.
     *
     * <p>If a future snapshot is within 10 seconds, it is preferred over an older past snapshot.
     * Otherwise the latest past snapshot is used only if it is within 10 seconds. Anything older
     * is treated as unknown at this timestamp.</p>
     *
     * @param larvaAnalysisReport analysis report holding resource snapshots
     * @param playerName player name
     * @param pointLoop hovered point loop
     * @return selected snapshot description
     */
    private SnapshotSelection selectSnapshot( final LarvaAnalysisReport larvaAnalysisReport, final String playerName, final int pointLoop ) {
        if ( larvaAnalysisReport == null || playerName == null || playerName.length() == 0 )
            return SnapshotSelection.NONE;

        final LarvaPlayerResourceSnapshot futureSnapshot = larvaAnalysisReport.findEarliestFutureResourceSnapshot( playerName, pointLoop );
        if ( futureSnapshot != null && futureSnapshot.getLoop() - pointLoop <= SNAPSHOT_MATCH_WINDOW_LOOPS )
            return new SnapshotSelection( futureSnapshot, true );

        final LarvaPlayerResourceSnapshot latestSnapshot = larvaAnalysisReport.findLatestResourceSnapshot( playerName, pointLoop );
        if ( latestSnapshot != null && pointLoop - latestSnapshot.getLoop() <= SNAPSHOT_MATCH_WINDOW_LOOPS )
            return new SnapshotSelection( latestSnapshot, false );

        return SnapshotSelection.NONE;
    }

    /** Selected snapshot plus its relative position to the hovered point. */
    private static class SnapshotSelection {

        /** Empty selection instance. */
        private static final SnapshotSelection NONE = new SnapshotSelection( null, false );

        /** Selected snapshot. */
        private final LarvaPlayerResourceSnapshot snapshot;

        /** Tells if the snapshot is from shortly after the hovered point. */
        private final boolean futureSnapshot;

        /**
         * Creates a new snapshot selection.
         *
         * @param snapshot selected snapshot
         * @param futureSnapshot tells if the snapshot is from shortly after the hovered point
         */
        private SnapshotSelection( final LarvaPlayerResourceSnapshot snapshot, final boolean futureSnapshot ) {
            this.snapshot = snapshot;
            this.futureSnapshot = futureSnapshot;
        }

    }

    /**
     * Extracts the trailing time portion from a marker label.
     *
     * @param label marker label
     * @return extracted time text
     */
    private String extractTimeFromMarkerLabel( final String label ) {
        if ( label == null )
            return "n/a";

        final int atIndex = label.lastIndexOf( " at " );
        return atIndex < 0 ? label : label.substring( atIndex + 4 );
    }

    /**
     * Builds the visible marker label using Scelight-consistent time formatting.
     *
     * @param marker marker to label
     * @return formatted marker label
     */
    private String buildMarkerLabel( final LarvaTimelineMarker marker, final LarvaAnalysisReport larvaAnalysisReport ) {
        if ( marker == null )
            return null;

        final String prefix = marker.getLabel() == null ? "Missed larva" : marker.getLabel();
        final int atIndex = prefix.lastIndexOf( " at " );
        final String countPrefix = atIndex < 0 ? prefix : prefix.substring( 0, atIndex );
        return countPrefix + " at " + LarvaGameClock.format( marker.getLoop() );
    }

    /**
     * Formats an integer value or a fallback when unknown.
     *
     * @param value value to format
     * @return formatted text
     */
    private String formatInt( final Integer value ) {
        return value == null ? "unknown" : String.valueOf( value.intValue() );
    }

    /**
     * Formats fixed-point supply values as used/made.
     *
     * @param foodUsed fixed-point food used
     * @param foodMade fixed-point food made
     * @return formatted supply text
     */
    private String formatSupply( final Integer foodUsed, final Integer foodMade ) {
        if ( foodUsed == null || foodMade == null )
            return "unknown";

        return formatFixedPointSupply( foodUsed.intValue() ) + "/" + formatFixedPointSupply( foodMade.intValue() );
    }

    /**
     * Formats a fixed-point supply value.
     *
     * @param fixedPointValue raw tracker value
     * @return formatted supply component
     */
    private String formatFixedPointSupply( final int fixedPointValue ) {
        final int whole = fixedPointValue / 4096;
        final int remainder = Math.abs( fixedPointValue % 4096 );
        if ( remainder == 0 )
            return String.valueOf( whole );
        if ( remainder == 2048 )
            return whole + ".5";
        return String.valueOf( Math.round( fixedPointValue / 4096.0d * 10.0d ) / 10.0d );
    }

    /**
     * Returns a non-empty string.
     *
     * @param value value to sanitize
     * @param fallback fallback text
     * @return sanitized text
     */
    private String safeText( final String value, final String fallback ) {
        return value == null || value.length() == 0 ? fallback : value;
    }

    /**
     * Returns a compact probable queen energy text for missed-inject windows.
     */
    private String probableQueenEnergyText( final HatcheryIdleInjectWindow idleWindow ) {
        if ( idleWindow == null )
            return "n/a";

        final String startEnergyText = formatEnergyRange( idleWindow.getMinEstimatedStartEnergy(), idleWindow.getMaxEstimatedStartEnergy() );
        final String endEnergyText = formatEnergyRange( idleWindow.getMinEstimatedEndEnergy(), idleWindow.getMaxEstimatedEndEnergy() );
        return startEnergyText.equals( endEnergyText ) ? startEnergyText : startEnergyText + " → " + endEnergyText;
    }

    /**
     * Estimates queen energy text for a missed-inject threshold marker.
     */
    private String estimateMissedInjectMarkerEnergyText( final HatcheryIdleInjectWindow idleWindow, final int markerLoop ) {
        if ( idleWindow == null )
            return "n/a";

        final int windowDurationLoops = Math.max( 1, idleWindow.getEndLoop() - idleWindow.getStartLoop() );
        final double progress = Math.max( 0.0d, Math.min( 1.0d, ( markerLoop - idleWindow.getStartLoop() ) / (double) windowDurationLoops ) );
        final double minEnergy = idleWindow.getMinEstimatedStartEnergy()
                + ( idleWindow.getMinEstimatedEndEnergy() - idleWindow.getMinEstimatedStartEnergy() ) * progress;
        final double maxEnergy = idleWindow.getMaxEstimatedStartEnergy()
                + ( idleWindow.getMaxEstimatedEndEnergy() - idleWindow.getMaxEstimatedStartEnergy() ) * progress;
        return formatEnergyRange( minEnergy, maxEnergy );
    }

    /**
     * Formats an estimated queen energy range.
     */
    private String formatEnergyRange( final double minEnergy, final double maxEnergy ) {
        final double roundedMin = roundToOneDecimal( minEnergy );
        final double roundedMax = roundToOneDecimal( maxEnergy );
        return roundedMin == roundedMax ? String.valueOf( roundedMin ) : roundedMin + "-" + roundedMax;
    }

    /**
     * Rounds a value to one decimal place.
     */
    private double roundToOneDecimal( final double value ) {
        return Math.round( value * 10.0d ) / 10.0d;
    }

    /**
     * Creates the length-derived single-row fallback interval used before replay-derived rows exist.
     *
     * @param replayLengthMs replay length in milliseconds
     * @param previewStartMs fallback preview start
     * @param previewEndMs fallback preview end
     * @return fallback row
     */
    private LarvaTimelineRow createFallbackRow( final long replayLengthMs, final long previewStartMs, final long previewEndMs ) {
        final long startMs = clampToReplay( previewStartMs, replayLengthMs );
        final long endMs = ensureVisibleWindow( startMs, clampToReplay( previewEndMs, replayLengthMs ), replayLengthMs );
        final List< LarvaTimelineSegment > segmentList = new ArrayList<>();
        segmentList.add( new LarvaTimelineSegment( startMs, endMs, "Replay-length-derived placeholder interval",
                LarvaTimelineSegment.Kind.PREVIEW_INTERVAL ) );
        return new LarvaTimelineRow( "Replay context", "Replay overview", "No 3+ larva windows reached the warning threshold",
            0L, replayLengthMs, 0, segmentList, new ArrayList< LarvaTimelineMarker >() );
    }

    /**
     * Builds the per-player overview messages from visible hatchery rows.
     *
     * @param rowList visible timeline rows
     * @param larvaAnalysisReport larva analysis report
     * @return per-player overview messages keyed by player name
     */
    private Map< String, String > buildGroupOverviewLabelMap( final List< LarvaTimelineRow > rowList, final LarvaAnalysisReport larvaAnalysisReport ) {
        final Map< String, Integer > playerTotals = new LinkedHashMap<>();
        final Map< String, Integer > playerInjectedTotals = new LinkedHashMap<>();
        final Map< String, Integer > playerLarvaGeneratedTotals = new LinkedHashMap<>();

        for ( final LarvaTimelineRow row : rowList ) {
            if ( row.getMissedLarvaCount() < 0 )
                continue;

            final String playerName = row.getGroupLabel();
            if ( playerName == null || playerName.length() == 0 || "Replay context".equals( playerName ) )
                continue;

            final Integer currentTotal = playerTotals.get( playerName );
            playerTotals.put( playerName, Integer.valueOf( ( currentTotal == null ? 0 : currentTotal.intValue() ) + row.getMissedLarvaCount() ) );

            final Integer currentInjectedTotal = playerInjectedTotals.get( playerName );
            playerInjectedTotals.put( playerName,
                Integer.valueOf( ( currentInjectedTotal == null ? 0 : currentInjectedTotal.intValue() ) + row.getPotentialInjectedLarvaMissedCount() ) );
        }

        // Calculate total larva generated per player
        if ( larvaAnalysisReport != null ) {
            for ( final HatcheryLarvaTimeline timeline : larvaAnalysisReport.getTimelineList() ) {
                if ( timeline.getCreatedLarvaCount() <= 0 )
                    continue;

                final String playerName = timeline.getPlayerName();
                if ( playerName == null || playerName.length() == 0 )
                    continue;

                final Integer currentGeneratedTotal = playerLarvaGeneratedTotals.get( playerName );
                playerLarvaGeneratedTotals.put( playerName,
                    Integer.valueOf( ( currentGeneratedTotal == null ? 0 : currentGeneratedTotal.intValue() ) + timeline.getCreatedLarvaCount() ) );
            }
        }

        // E20-S13: every player, "x larva generated, y potential larva missed, z inject larva missed" (was: ZvZ only)
        final Map< String, String > groupOverviewLabelMap = new LinkedHashMap<>();
        for ( final Map.Entry< String, Integer > entry : playerTotals.entrySet() ) {
            final String playerName = entry.getKey();
            final Integer injectedTotal = playerInjectedTotals.get( playerName );
            final Integer generatedTotal = playerLarvaGeneratedTotals.get( playerName );
            groupOverviewLabelMap.put( playerName, overviewLabel( generatedTotal == null ? 0 : generatedTotal.intValue(), entry.getValue().intValue(),
                    injectedTotal == null ? 0 : injectedTotal.intValue() )
                    + LarvaPlayerMmr.overviewSuffix( larvaAnalysisReport == null ? null : larvaAnalysisReport.getPlayerMmr( playerName ) )
                    + LarvaStartingWorkers.overviewSuffix( larvaAnalysisReport == null ? null : larvaAnalysisReport.getStartingWorkers( playerName ) ) );
        }
        return groupOverviewLabelMap;
    }

    /** @return {@code 412 larva generated, 85 potential larva missed, 72 inject larva missed} (E20-S13) */
    static String overviewLabel( final int generated, final int missed, final int injectMissed ) {
        return generated + LARVA_GENERATED_SUFFIX + ", " + missed + POTENTIAL_LARVA_MISSED_SUFFIX + ", " + injectMissed + INJECT_LARVA_MISSED_SUFFIX;
    }

    /**
     * Builds the visible per-player phase-table map.
     *
     * @param rowList visible timeline rows
     * @param larvaAnalysisReport source analysis report
     * @return per-player phase-table map keyed by player name
     */
    private Map< String, LarvaPlayerPhaseTable > buildPlayerPhaseTableMap( final List< LarvaTimelineRow > rowList,
            final LarvaAnalysisReport larvaAnalysisReport ) {
        final Map< String, LarvaPlayerPhaseTable > playerPhaseTableMap = new LinkedHashMap<>();
        if ( larvaAnalysisReport == null || larvaAnalysisReport.getPlayerPhaseTableByPlayerName().isEmpty() )
            return playerPhaseTableMap;

        for ( final LarvaTimelineRow row : rowList ) {
            final String playerName = row.getGroupLabel();
            if ( playerName == null || playerName.length() == 0 || playerPhaseTableMap.containsKey( playerName ) )
                continue;

            final LarvaPlayerPhaseTable playerPhaseTable = larvaAnalysisReport.getPlayerPhaseTable( playerName );
            if ( playerPhaseTable != null )
                playerPhaseTableMap.put( playerName, playerPhaseTable );
        }

        for ( final Map.Entry< String, LarvaPlayerPhaseTable > entry : larvaAnalysisReport.getPlayerPhaseTableByPlayerName().entrySet() )
            if ( !playerPhaseTableMap.containsKey( entry.getKey() ) )
                playerPhaseTableMap.put( entry.getKey(), entry.getValue() );

        return playerPhaseTableMap;
    }

    /**
     * Builds the milestones of every player with a phase table (the Zerg players), E20-S09.
     *
     * @param playerPhaseTableMap phase tables by player name
     * @param replaySummary replay summary holding the matchups; may be <code>null</code>
     * @param larvaAnalysisReport source analysis report; may be <code>null</code>
     * @return milestones keyed by player name, same order as the phase tables
     */
    /**
     * The Supply Management rail of every player with rails (Epic 21), rated against the band of the player's matchup (All when unknown).
     */
    static Map< String, LarvaSupplyRailModel > buildPlayerSupplyRailMap( final Map< String, LarvaPlayerPhaseTable > playerPhaseTableMap,
            final ReplaySummary replaySummary, final LarvaAnalysisReport larvaAnalysisReport ) {
        final Map< String, LarvaSupplyRailModel > railMap = new LinkedHashMap<>();
        if ( larvaAnalysisReport == null )
            return railMap;
        final LarvaSupplyRailModelBuilder railBuilder = new LarvaSupplyRailModelBuilder();
        for ( final String playerName : playerPhaseTableMap.keySet() ) {
            final io.github.minetonight.larvasecondslostextmod.supply.PlayerSupplyAnalysis analysis = larvaAnalysisReport.getSupplyAnalysisByPlayerName().get( playerName );
            if ( analysis == null )
                continue;
            final LarvaMatchupBucket matchup = replaySummary == null ? null : replaySummary.getPlayerMatchup( playerName );
            final io.github.minetonight.larvasecondslostextmod.rhythm.PlayerRhythmAnalysis rhythm = larvaAnalysisReport.getRhythmAnalysisByPlayerName()
                    .get( playerName );
            railMap.put( playerName, railBuilder.build( playerName, analysis, matchup == null ? LarvaMatchupBucket.ALL : matchup, larvaAnalysisReport,
                    LarvaRace.ZERG, rhythm == null ? null : rhythm.getDroneEggs() ) );
        }
        // E23-S18: the Terran or Protoss player's rail, with the race's words and the TvZ or PvZ band
        for ( final Map.Entry< String, io.github.minetonight.larvasecondslostextmod.production.TerranProtossPlayerAnalysis > entry : larvaAnalysisReport
                .getTerranProtossByPlayerName().entrySet() ) {
            if ( railMap.containsKey( entry.getKey() ) || entry.getValue().getSupply() == null )
                continue;
            final LarvaRace race = entry.getValue().getRace();
            // TvZ or PvZ bands; none for a game without (TvP, TvT, PvP: 2026-12-16)
            final LarvaMatchupBucket matchup = LarvaTerranProtossTableViewModels.bucket( entry.getValue() );
            railMap.put( entry.getKey(), railBuilder.build( entry.getKey(), entry.getValue().getSupply(), matchup, larvaAnalysisReport, race,
                    workerWindowsOf( entry.getValue() ) ) );
        }
        // Epic 28, Epic 36: in a 1v1, the supply, army value and army losses difference lanes under each rail
        final Map< String, LarvaDifferenceLanesModel > difference = LarvaDifferenceLanesModelBuilder
                .build( larvaAnalysisReport.getResourceSnapshotsByPlayerName() );
        for ( final Map.Entry< String, LarvaSupplyRailModel > entry : railMap.entrySet() )
            entry.setValue( entry.getValue().withDifference( difference.get( entry.getKey() ) ) );
        return railMap;
    }

    /** @return {start, end} loops of the player's SCVs or probes in training (2026-12-17: the supply tooltips' workers in production) */
    static List< int[] > workerWindowsOf( final io.github.minetonight.larvasecondslostextmod.production.TerranProtossPlayerAnalysis analysis ) {
        final List< int[] > windows = new ArrayList<>();
        for ( final io.github.minetonight.larvasecondslostextmod.production.ProductionInterval interval : analysis.getIntervals().all() )
            if ( "SCV".equals( interval.getUnitType() ) || "Probe".equals( interval.getUnitType() ) )
                windows.add( new int[] { interval.getStart(), interval.getEnd() } );
        return windows;
    }

    /**
     * The section of the Terran or Protoss player of a TvZ or PvZ game (Epic 23, S15 to S18): the production lanes, the milestones table
     * with its two uptime columns, the bold line and the phase table.
     */
    static Map< String, LarvaProductionLaneModel > buildPlayerProductionLaneMap( final LarvaAnalysisReport larvaAnalysisReport,
            final Map< String, LarvaPlayerMilestones > milestonesMap ) {
        final Map< String, LarvaProductionLaneModel > laneMap = new LinkedHashMap<>();
        if ( larvaAnalysisReport == null )
            return laneMap;
        for ( final Map.Entry< String, io.github.minetonight.larvasecondslostextmod.production.TerranProtossPlayerAnalysis > entry : larvaAnalysisReport
                .getTerranProtossByPlayerName().entrySet() ) {
            final LarvaProductionLaneModel section = new LarvaProductionLaneModelBuilder().build( entry.getKey(), entry.getValue(),
                    larvaAnalysisReport.getRater( entry.getKey() ) );
            final LarvaPlayerMilestones milestones = milestonesMap == null ? null : milestonesMap.get( entry.getKey() );
            if ( milestones != null )
                section.milestoneTable = LarvaTerranProtossTableViewModels.milestoneTable( milestones, entry.getValue() );
            section.overview = LarvaProductionLaneModelBuilder.overviewLine( entry.getValue() )
                    + LarvaPlayerMmr.overviewSuffix( larvaAnalysisReport.getPlayerMmr( entry.getKey() ) ); // Epic 27, S11
            section.phaseTable = LarvaTerranProtossTableViewModels.phaseTable( entry.getValue(), larvaAnalysisReport.getRater( entry.getKey() ) );
            addReadouts( section, larvaAnalysisReport.getResourceSnapshotsByPlayerName().get( entry.getKey() ) );
            laneMap.put( entry.getKey(), section );
        }
        return laneMap;
    }

    /** The Research group of each Zerg player with a phase table and research structures (2026-12-16), in the same order. */
    static Map< String, LarvaProductionLaneModel > buildPlayerResearchLaneMap( final Map< String, LarvaPlayerPhaseTable > playerPhaseTableMap,
            final LarvaAnalysisReport larvaAnalysisReport ) {
        final Map< String, LarvaProductionLaneModel > laneMap = new LinkedHashMap<>();
        if ( larvaAnalysisReport == null )
            return laneMap;
        for ( final String playerName : playerPhaseTableMap.keySet() ) {
            final List< LarvaProductionLaneModel.Row > rows = new ArrayList<>();
            LarvaResearchGroupBuilder.addTo( rows, larvaAnalysisReport.getZergResearchByPlayerName().get( playerName ), null,
                    larvaAnalysisReport.getReplayLengthLoops() );
            if ( !rows.isEmpty() )
                laneMap.put( playerName, new LarvaProductionLaneModel( playerName, LarvaRace.ZERG, rows ) );
        }
        return laneMap;
    }

    /** The hover readouts: supply and bank on the group rails, workers and army supply on the townhall rails. */
    private static void addReadouts( final LarvaProductionLaneModel section, final List< LarvaPlayerResourceSnapshot > snapshots ) {
        final LarvaProductionLaneModel.Readout supply = LarvaProductionReadouts.supplyAndBank( snapshots );
        final List< long[] > workerWindows = new ArrayList<>();
        for ( final LarvaProductionLaneModel.Row row : section.getRows() )
            if ( row.kind == LarvaProductionLaneModel.RowKind.TOWNHALL )
                for ( final LarvaProductionLaneModel.Span window : row.rail.windows )
                    if ( window.fill == LarvaProductionLaneModel.Fill.PRODUCING )
                        workerWindows.add( new long[] { window.startMs, window.endMs } );
        final LarvaProductionLaneModel.Readout workers = LarvaProductionReadouts.workersAndArmy( snapshots, workerWindows );
        for ( final LarvaProductionLaneModel.Row row : section.getRows() )
            if ( row.kind == LarvaProductionLaneModel.RowKind.GROUP )
                row.readout = supply;
            else if ( row.kind == LarvaProductionLaneModel.RowKind.TOWNHALL )
                row.readout = workers;
    }

    /**
     * The Larva spent lane of every player with a spending rhythm (Epic 22), same order as the phase tables, with the Production capacity
     * lane under it (Epic 30).
     */
    static Map< String, LarvaSpendingLaneModel > buildPlayerSpendingLaneMap( final Map< String, LarvaPlayerPhaseTable > playerPhaseTableMap,
            final LarvaAnalysisReport larvaAnalysisReport ) {
        final Map< String, LarvaSpendingLaneModel > laneMap = new LinkedHashMap<>();
        if ( larvaAnalysisReport == null )
            return laneMap;
        final LarvaSpendingLaneModelBuilder laneBuilder = new LarvaSpendingLaneModelBuilder();
        for ( final String playerName : playerPhaseTableMap.keySet() ) {
            final io.github.minetonight.larvasecondslostextmod.rhythm.PlayerRhythmAnalysis rhythm = larvaAnalysisReport.getRhythmAnalysisByPlayerName().get( playerName );
            if ( rhythm == null || rhythm.getRounds().isEmpty() )
                continue;
            final ZergProductionCapacity capacity = larvaAnalysisReport.getZergProductionByPlayerName().get( playerName );
            final LarvaSpendingLaneModel lane = laneBuilder.build( rhythm );
            laneMap.put( playerName, capacity == null ? lane
                    : lane.withCapacity( LarvaZergCapacityLaneModelBuilder.build( LarvaZergCapacity.lane( capacity, playerPhaseTableMap.get( playerName ) ) ) ) );
        }
        return laneMap;
    }

    static Map< String, LarvaPlayerMilestones > buildPlayerMilestonesMap( final Map< String, LarvaPlayerPhaseTable > playerPhaseTableMap,
            final ReplaySummary replaySummary, final LarvaAnalysisReport larvaAnalysisReport ) {
        final Map< String, LarvaPlayerMilestones > milestonesMap = new LinkedHashMap<>();
        if ( larvaAnalysisReport == null )
            return milestonesMap;
        for ( final String playerName : playerPhaseTableMap.keySet() ) {
            final List< LarvaPlayerResourceSnapshot > snapshots = larvaAnalysisReport.getResourceSnapshotsByPlayerName().get( playerName );
            final LarvaMatchupBucket matchup = replaySummary == null ? null : replaySummary.getPlayerMatchup( playerName );
            milestonesMap.put( playerName, new LarvaPlayerMilestones( matchup, LarvaMilestoneCalculator.compute( snapshots,
                    larvaAnalysisReport.getQueenBirthLoopsByPlayerName().get( playerName ) ), larvaAnalysisReport.getRater( playerName ) ) );
        }
        return milestonesMap;
    }

    /**
     * Builds player display colors for the visible group labels.
     *
     * @param replaySummary replay summary holding player colors
     * @param rowList visible timeline rows
     * @return group color map keyed by player name
     */
    private Map< String, Color > buildGroupColorMap( final ReplaySummary replaySummary, final List< LarvaTimelineRow > rowList,
            final java.util.Collection< String > terranProtossPlayers ) {
        final Map< String, Color > groupColorMap = new LinkedHashMap<>();
        if ( replaySummary == null || rowList == null || rowList.isEmpty() )
            return groupColorMap;
        // E23-S18: the Terran or Protoss player's name in the player's color too
        for ( final String playerName : terranProtossPlayers ) {
            final Color playerColor = replaySummary.getPlayerColor( playerName );
            if ( playerColor != null )
                groupColorMap.put( playerName, playerColor );
        }

        for ( final LarvaTimelineRow row : rowList ) {
            final String playerName = row.getGroupLabel();
            if ( playerName == null || playerName.length() == 0 || groupColorMap.containsKey( playerName ) )
                continue;

            final Color playerColor = replaySummary.getPlayerColor( playerName );
            if ( playerColor != null )
                groupColorMap.put( playerName, playerColor );
        }

        return groupColorMap;
    }

    /**
     * Clamps a replay time to the replay length.
     *
     * @param valueMs value to clamp
     * @param replayLengthMs replay length
     * @return clamped value
     */
    private long clampToReplay( final long valueMs, final long replayLengthMs ) {
        if ( replayLengthMs <= 0L )
            return 0L;
        if ( valueMs < 0L )
            return 0L;
        if ( valueMs > replayLengthMs )
            return replayLengthMs;
        return valueMs;
    }

    /**
     * Ensures a placeholder interval stays visible.
     *
     * @param startMs interval start
     * @param endMs interval end
     * @param replayLengthMs replay length
     * @return adjusted end time
     */
    private long ensureVisibleWindow( final long startMs, final long endMs, final long replayLengthMs ) {
        final long clampedEndMs = clampToReplay( endMs, replayLengthMs );
        if ( clampedEndMs > startMs )
            return clampedEndMs;
        return clampToReplay( startMs + MIN_PLACEHOLDER_WINDOW_MS, replayLengthMs );
    }

}