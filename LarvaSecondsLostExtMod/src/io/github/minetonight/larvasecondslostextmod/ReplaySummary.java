package io.github.minetonight.larvasecondslostextmod;

import java.awt.Color;
import java.nio.file.Path;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Immutable core replay metadata summary.
 *
 * <p>This model intentionally contains only replay-level metadata that is independent from
 * module-owned visualization and larva-analysis diagnostics. Page-specific diagnostics are
 * carried separately by {@link LarvaReplayPageSummary}.</p>
 */
public class ReplaySummary {

    /** Replay file that was analyzed. */
    private final Path replayFile;

    /** Description of how this replay was selected. */
    private final String sourceDescription;

    /** Replay map title. */
    private final String mapTitle;

    /** Grouped player string. */
    private final String players;

    /** Winners string. */
    private final String winners;

    /** Replay length. */
    private final String length;

    /** Replay length in milliseconds. */
    private final long lengthMs;

    /** Replay end time. */
    private final String replayEndTime;

    /** Replay version string. */
    private final String replayVersion;

    /** Base build string. */
    private final String baseBuild;

    /** Player colors keyed by player name. */
    private final Map< String, Color > playerColorMap;

    /** Matchup of each Zerg player of a two-player replay (E20-S09). */
    private final Map< String, LarvaMatchupBucket > playerMatchupMap;

    /**
     * Creates a new replay summary.
     *
     * @param replayFile replay file that was analyzed
     * @param sourceDescription request source
     * @param mapTitle replay map title
     * @param players grouped player string
     * @param winners winners string
     * @param length replay length
         * @param lengthMs replay length in milliseconds
     * @param replayEndTime replay end time
     * @param replayVersion replay version string
     * @param baseBuild replay base build string
         * @param playerColorMap player colors keyed by player name
     * @param playerMatchupMap matchup ({@code ZVP}, {@code ZVT}, {@code ZVZ}) of each Zerg player of a two-player replay; may be <code>null</code>
     */
    public ReplaySummary( final Path replayFile, final String sourceDescription, final String mapTitle, final String players, final String winners,
             final String length, final long lengthMs, final String replayEndTime, final String replayVersion, final String baseBuild,
             final Map< String, Color > playerColorMap, final Map< String, LarvaMatchupBucket > playerMatchupMap ) {
        this.replayFile = replayFile;
        this.sourceDescription = sourceDescription;
        this.mapTitle = mapTitle;
        this.players = players;
        this.winners = winners;
        this.length = length;
        this.lengthMs = lengthMs;
        this.replayEndTime = replayEndTime;
        this.replayVersion = replayVersion;
        this.baseBuild = baseBuild;
        this.playerColorMap = playerColorMap == null ? Collections.< String, Color >emptyMap()
            : Collections.unmodifiableMap( new LinkedHashMap<>( playerColorMap ) );
        this.playerMatchupMap = playerMatchupMap == null ? Collections.< String, LarvaMatchupBucket >emptyMap()
            : Collections.unmodifiableMap( new LinkedHashMap<>( playerMatchupMap ) );
    }

    /**
     * @param playerName player name
     * @return the Zerg player's matchup, or <code>null</code> if unknown (not Zerg, or not a two-player replay)
     */
    public LarvaMatchupBucket getPlayerMatchup( final String playerName ) {
        return playerName == null ? null : playerMatchupMap.get( playerName );
    }

    public Path getReplayFile() {
        return replayFile;
    }

    public String getSourceDescription() {
        return sourceDescription;
    }

    public String getMapTitle() {
        return mapTitle;
    }

    public String getPlayers() {
        return players;
    }

    public String getWinners() {
        return winners;
    }

    public String getLength() {
        return length;
    }

    public long getLengthMs() {
        return lengthMs;
    }

    public String getReplayEndTime() {
        return replayEndTime;
    }

    public String getReplayVersion() {
        return replayVersion;
    }

    public String getBaseBuild() {
        return baseBuild;
    }

    public Map< String, Color > getPlayerColorMap() {
        return playerColorMap;
    }

    public Color getPlayerColor( final String playerName ) {
        return playerName == null ? null : playerColorMap.get( playerName );
    }

}