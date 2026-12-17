package io.github.minetonight.larvasecondslostextmod;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Normalized presentation model for the module-owned Larva timeline.
 */
public class LarvaTimelineModel {

    /** Chart title. */
    private final String title;

    /** Short chart subtitle. */
    private final String subtitle;

    /** Fallback-mode note shown above the preview. */
    private final String modeLabel;

    /** Per-player overview messages shown with player group headers. */
    private final Map< String, String > groupOverviewLabelMap;

    /** Per-player Epic 12 phase tables keyed by player name. */
    private final Map< String, LarvaPlayerPhaseTable > playerPhaseTableMap;

    /** Per-player milestones of the single-replay page (E20-S09), keyed by player name. */
    private final Map< String, LarvaPlayerMilestones > playerMilestonesMap;

    /** Per-player Supply Management rails (Epic 21), keyed by player name. */
    private final Map< String, LarvaSupplyRailModel > playerSupplyRailMap;

    /** Per-player Larva spent lanes (Epic 22), keyed by player name. */
    private final Map< String, LarvaSpendingLaneModel > playerSpendingLaneMap;

    /** The production sections of the Terran or Protoss player (Epic 23), keyed by player name. */
    private final Map< String, LarvaProductionLaneModel > playerProductionLaneMap;

    /** The Research group of each Zerg player, under the hatchery rails (2026-12-16) */
    private final Map< String, LarvaProductionLaneModel > playerResearchLaneMap;
    /** The resource lanes of each player block, between the phase table and the time axis (Epic 24) */
    private final Map< String, LarvaResourceLanesModel > playerResourceLanesMap;

    /** Per-player display colors keyed by player name. */
    private final Map< String, Color > groupColorMap;

    /** Larva analysis report used for time conversion. */
    private final LarvaAnalysisReport larvaAnalysisReport;

    /** Replay length in milliseconds. */
    private final long replayLengthMs;

    /** Replay length formatted for the axis. */
    private final String replayLengthLabel;

    /** Empty-state message when the model cannot render rows yet. */
    private final String emptyMessage;

    /** Timeline rows. */
    private final List< LarvaTimelineRow > rowList;

    /**
     * Creates a new timeline model.
     *
     * @param title chart title
     * @param subtitle short chart subtitle
     * @param modeLabel fallback mode note
     * @param groupOverviewLabelMap overview messages shown with player group headers
     * @param playerPhaseTableMap per-player Epic 12 phase tables keyed by player name
     * @param playerMilestonesMap per-player milestones keyed by player name (E20-S09)
     * @param groupColorMap per-player display colors keyed by player name
     * @param larvaAnalysisReport analysis report used for time conversion
     * @param replayLengthMs replay length in milliseconds
     * @param replayLengthLabel formatted replay length
     * @param emptyMessage empty-state message
     * @param rowList timeline rows
     */
    public LarvaTimelineModel( final String title, final String subtitle, final String modeLabel, final Map< String, String > groupOverviewLabelMap,
            final Map< String, LarvaPlayerPhaseTable > playerPhaseTableMap, final Map< String, LarvaPlayerMilestones > playerMilestonesMap,
            final Map< String, Color > groupColorMap,
            final LarvaAnalysisReport larvaAnalysisReport, final long replayLengthMs,
            final String replayLengthLabel, final String emptyMessage, final List< LarvaTimelineRow > rowList ) {
        this( title, subtitle, modeLabel, groupOverviewLabelMap, playerPhaseTableMap, playerMilestonesMap,
                java.util.Collections.< String, LarvaSupplyRailModel >emptyMap(), groupColorMap, larvaAnalysisReport, replayLengthMs, replayLengthLabel,
                emptyMessage, rowList );
    }

    /**
     * Creates a new timeline model with Supply Management rails (Epic 21).
     */
    public LarvaTimelineModel( final String title, final String subtitle, final String modeLabel, final Map< String, String > groupOverviewLabelMap,
            final Map< String, LarvaPlayerPhaseTable > playerPhaseTableMap, final Map< String, LarvaPlayerMilestones > playerMilestonesMap,
            final Map< String, LarvaSupplyRailModel > playerSupplyRailMap, final Map< String, Color > groupColorMap,
            final LarvaAnalysisReport larvaAnalysisReport, final long replayLengthMs,
            final String replayLengthLabel, final String emptyMessage, final List< LarvaTimelineRow > rowList ) {
        this( title, subtitle, modeLabel, groupOverviewLabelMap, playerPhaseTableMap, playerMilestonesMap, playerSupplyRailMap,
                java.util.Collections.< String, LarvaSpendingLaneModel >emptyMap(), groupColorMap, larvaAnalysisReport, replayLengthMs, replayLengthLabel,
                emptyMessage, rowList );
    }

    /**
     * Creates a new timeline model with Supply Management rails (Epic 21) and Larva spent lanes (Epic 22).
     */
    public LarvaTimelineModel( final String title, final String subtitle, final String modeLabel, final Map< String, String > groupOverviewLabelMap,
            final Map< String, LarvaPlayerPhaseTable > playerPhaseTableMap, final Map< String, LarvaPlayerMilestones > playerMilestonesMap,
            final Map< String, LarvaSupplyRailModel > playerSupplyRailMap, final Map< String, LarvaSpendingLaneModel > playerSpendingLaneMap,
            final Map< String, Color > groupColorMap, final LarvaAnalysisReport larvaAnalysisReport, final long replayLengthMs,
            final String replayLengthLabel, final String emptyMessage, final List< LarvaTimelineRow > rowList ) {
        this( title, subtitle, modeLabel, groupOverviewLabelMap, playerPhaseTableMap, playerMilestonesMap, playerSupplyRailMap, playerSpendingLaneMap,
                java.util.Collections.< String, LarvaProductionLaneModel >emptyMap(), groupColorMap, larvaAnalysisReport, replayLengthMs,
                replayLengthLabel, emptyMessage, rowList );
    }

    /**
     * Creates a new timeline model with Supply Management rails (Epic 21), Larva spent lanes (Epic 22) and the T/P production sections
     * (Epic 23).
     */
    LarvaTimelineModel( final String title, final String subtitle, final String modeLabel, final Map< String, String > groupOverviewLabelMap,
            final Map< String, LarvaPlayerPhaseTable > playerPhaseTableMap, final Map< String, LarvaPlayerMilestones > playerMilestonesMap,
            final Map< String, LarvaSupplyRailModel > playerSupplyRailMap, final Map< String, LarvaSpendingLaneModel > playerSpendingLaneMap,
            final Map< String, LarvaProductionLaneModel > playerProductionLaneMap, final Map< String, Color > groupColorMap,
            final LarvaAnalysisReport larvaAnalysisReport, final long replayLengthMs, final String replayLengthLabel, final String emptyMessage,
            final List< LarvaTimelineRow > rowList ) {
        this( title, subtitle, modeLabel, groupOverviewLabelMap, playerPhaseTableMap, playerMilestonesMap, playerSupplyRailMap, playerSpendingLaneMap,
                playerProductionLaneMap, Collections.< String, LarvaProductionLaneModel >emptyMap(), groupColorMap, larvaAnalysisReport,
                replayLengthMs, replayLengthLabel, emptyMessage, rowList );
    }

    /** Creates a new timeline model with, in addition, the Zerg players' Research groups (2026-12-16). */
    LarvaTimelineModel( final String title, final String subtitle, final String modeLabel, final Map< String, String > groupOverviewLabelMap,
            final Map< String, LarvaPlayerPhaseTable > playerPhaseTableMap, final Map< String, LarvaPlayerMilestones > playerMilestonesMap,
            final Map< String, LarvaSupplyRailModel > playerSupplyRailMap, final Map< String, LarvaSpendingLaneModel > playerSpendingLaneMap,
            final Map< String, LarvaProductionLaneModel > playerProductionLaneMap, final Map< String, LarvaProductionLaneModel > playerResearchLaneMap,
            final Map< String, Color > groupColorMap, final LarvaAnalysisReport larvaAnalysisReport, final long replayLengthMs,
            final String replayLengthLabel, final String emptyMessage, final List< LarvaTimelineRow > rowList ) {
        this( title, subtitle, modeLabel, groupOverviewLabelMap, playerPhaseTableMap, playerMilestonesMap, playerSupplyRailMap, playerSpendingLaneMap,
                playerProductionLaneMap, playerResearchLaneMap, Collections.< String, LarvaResourceLanesModel >emptyMap(), groupColorMap,
                larvaAnalysisReport, replayLengthMs, replayLengthLabel, emptyMessage, rowList );
    }

    /** Creates a new timeline model with, in addition, every player block's resource lanes (Epic 24). */
    LarvaTimelineModel( final String title, final String subtitle, final String modeLabel, final Map< String, String > groupOverviewLabelMap,
            final Map< String, LarvaPlayerPhaseTable > playerPhaseTableMap, final Map< String, LarvaPlayerMilestones > playerMilestonesMap,
            final Map< String, LarvaSupplyRailModel > playerSupplyRailMap, final Map< String, LarvaSpendingLaneModel > playerSpendingLaneMap,
            final Map< String, LarvaProductionLaneModel > playerProductionLaneMap, final Map< String, LarvaProductionLaneModel > playerResearchLaneMap,
            final Map< String, LarvaResourceLanesModel > playerResourceLanesMap, final Map< String, Color > groupColorMap,
            final LarvaAnalysisReport larvaAnalysisReport, final long replayLengthMs, final String replayLengthLabel, final String emptyMessage,
            final List< LarvaTimelineRow > rowList ) {
        this.playerResourceLanesMap = Collections.unmodifiableMap( new LinkedHashMap<>( playerResourceLanesMap ) );
        this.playerProductionLaneMap = Collections.unmodifiableMap( new LinkedHashMap<>( playerProductionLaneMap ) );
        this.playerResearchLaneMap = Collections.unmodifiableMap( new LinkedHashMap<>( playerResearchLaneMap ) );
        this.playerSupplyRailMap = Collections.unmodifiableMap( new LinkedHashMap<>( playerSupplyRailMap ) );
        this.playerSpendingLaneMap = Collections.unmodifiableMap( new LinkedHashMap<>( playerSpendingLaneMap ) );
        this.title = title;
        this.subtitle = subtitle;
        this.modeLabel = modeLabel;
        this.groupOverviewLabelMap = Collections.unmodifiableMap( new LinkedHashMap<>( groupOverviewLabelMap ) );
        this.playerPhaseTableMap = Collections.unmodifiableMap( new LinkedHashMap<>( playerPhaseTableMap ) );
        this.playerMilestonesMap = Collections.unmodifiableMap( new LinkedHashMap<>( playerMilestonesMap ) );
        this.groupColorMap = Collections.unmodifiableMap( new LinkedHashMap<>( groupColorMap ) );
        this.larvaAnalysisReport = larvaAnalysisReport;
        this.replayLengthMs = replayLengthMs;
        this.replayLengthLabel = replayLengthLabel;
        this.emptyMessage = emptyMessage;
        this.rowList = Collections.unmodifiableList( new ArrayList<>( rowList ) );
    }

    public String getTitle() {
        return title;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public String getModeLabel() {
        return modeLabel;
    }

    public Map< String, String > getGroupOverviewLabelMap() {
        return groupOverviewLabelMap;
    }

    public Map< String, LarvaPlayerPhaseTable > getPlayerPhaseTableMap() {
        return playerPhaseTableMap;
    }

    public LarvaPlayerPhaseTable getPlayerPhaseTable( final String playerName ) {
        return playerName == null ? null : playerPhaseTableMap.get( playerName );
    }

    public Map< String, LarvaPlayerMilestones > getPlayerMilestonesMap() {
        return playerMilestonesMap;
    }

    /** @return the player's milestones, or <code>null</code> if none were built for that name */
    public LarvaPlayerMilestones getPlayerMilestones( final String playerName ) {
        return playerName == null ? null : playerMilestonesMap.get( playerName );
    }

    /** @return the player's Supply Management rail, or <code>null</code> (not a Zerg player, no analysis) */
    LarvaSupplyRailModel getPlayerSupplyRail( final String playerName ) {
        return playerName == null ? null : playerSupplyRailMap.get( playerName );
    }

    Map< String, LarvaSupplyRailModel > getPlayerSupplyRailMap() {
        return playerSupplyRailMap;
    }

    /** @return the player's Larva spent lane, or <code>null</code> (no spending rhythm) */
    LarvaSpendingLaneModel getPlayerSpendingLane( final String playerName ) {
        return playerName == null ? null : playerSpendingLaneMap.get( playerName );
    }

    Map< String, LarvaSpendingLaneModel > getPlayerSpendingLaneMap() {
        return playerSpendingLaneMap;
    }

    /** @return the player's resource lanes (Epic 24), or <code>null</code> (no samples) */
    LarvaResourceLanesModel getPlayerResourceLanes( final String playerName ) {
        return playerName == null ? null : playerResourceLanesMap.get( playerName );
    }

    Map< String, LarvaResourceLanesModel > getPlayerResourceLanesMap() {
        return playerResourceLanesMap;
    }

    /** @return the Research group of each Zerg player that has one, under the player's hatchery rails */
    Map< String, LarvaProductionLaneModel > getPlayerResearchLaneMap() {
        return playerResearchLaneMap;
    }

    /** @return the production sections of the Terran or Protoss players, in page order */
    Map< String, LarvaProductionLaneModel > getPlayerProductionLaneMap() {
        return playerProductionLaneMap;
    }

    public Map< String, Color > getGroupColorMap() {
        return groupColorMap;
    }

    public LarvaAnalysisReport getLarvaAnalysisReport() {
        return larvaAnalysisReport;
    }

    public long getReplayLengthMs() {
        return replayLengthMs;
    }

    public String getReplayLengthLabel() {
        return replayLengthLabel;
    }

    public String getEmptyMessage() {
        return emptyMessage;
    }

    public List< LarvaTimelineRow > getRowList() {
        return rowList;
    }

}