package io.github.minetonight.larvasecondslostextmod;

import io.github.minetonight.larvasecondslostextmod.rhythm.RhythmPhaseStats;

import hu.scelightapi.sc2.rep.model.details.IRace;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

/**
 * Immutable per-player slice of a {@link LarvaAggregationGameRecord} (E17-S09, FR-9..FR-11).
 *
 * <p>Holds only plain values and the existing immutable {@link LarvaPhaseStats} objects. It keeps no reference to the
 * analysis report, the replay processor or the timeline model, so those can be garbage collected right after extraction.
 * Phase end times are converted to milliseconds at build time (C-9); milestones stay in loops (E20-S04).</p>
 */
public final class LarvaAggregationPlayerRecord {

    private final String identityKey;

    private final String toonString;

    private final String name;

    /** Epic 37: the player is an archon team. */
    private final boolean team;

    private final IRace race;

    private final IRace opponentRace;

    private final LarvaMatchupBucket matchup;

    private final Map< LarvaGamePhase, LarvaPhaseStats > phaseStats;

    private final Map< LarvaGamePhase, Integer > phaseEndLoops;

    private final Map< LarvaGamePhase, Long > phaseEndDisplayMs;

    private final Map< LarvaMilestone, Integer > milestoneLoops;

    private final boolean missingPhaseTable;

    /** Epic 21: supply numbers of the game, or -1 when the analysis had none for the player. */
    private final int supplyBlocks;

    private final int blockedLoops;

    private final int preventiveProviders;

    private final int blockEndingProviders;

    /** Epic 22: the spending rhythm per phase (immutable value objects); empty without a rhythm analysis. */
    private final Map< LarvaGamePhase, RhythmPhaseStats > rhythmStats;

    /** Epic 30: the Zerg production capacity per reached phase, {capacity, money for larva} in minerals plus gas; empty without it. */
    private final Map< LarvaGamePhase, double[] > zergCapacity;

    /** Epic 23 (E23-S23): the production, energy and capacity sums of a Terran or Protoss player-game; null for a Zerg player. */
    private final io.github.minetonight.larvasecondslostextmod.production.ProductionGameSums production;

    /** Epic 27, OQ-2: the active workers of the player's first {@code PlayerStats} sample; null when unknown. */
    private final Integer startingWorkers;

    /** Epic 27, S13: the player's MMR on the Europe scale of the curves in this game; null without one (custom games). */
    private final Double europeMmr;

    private LarvaAggregationPlayerRecord( final Builder b ) {
        startingWorkers = b.startingWorkers;
        europeMmr = b.europeMmr;
        production = b.production;
        identityKey = b.identityKey;
        toonString = b.toonString;
        name = b.name;
        team = b.team;
        race = b.race;
        opponentRace = b.opponentRace;
        matchup = b.matchup;
        phaseStats = Collections.unmodifiableMap( copy( LarvaGamePhase.class, b.phaseStats ) );
        phaseEndLoops = Collections.unmodifiableMap( copy( LarvaGamePhase.class, b.phaseEndLoops ) );
        phaseEndDisplayMs = Collections.unmodifiableMap( copy( LarvaGamePhase.class, b.phaseEndDisplayMs ) );
        milestoneLoops = Collections.unmodifiableMap( copy( LarvaMilestone.class, b.milestoneLoops ) );
        supplyBlocks = b.supplyBlocks;
        blockedLoops = b.blockedLoops;
        preventiveProviders = b.preventiveProviders;
        blockEndingProviders = b.blockEndingProviders;
        rhythmStats = Collections.unmodifiableMap( copy( LarvaGamePhase.class, b.rhythmStats ) );
        zergCapacity = Collections.unmodifiableMap( copy( LarvaGamePhase.class, b.zergCapacity ) );
        missingPhaseTable = b.missingPhaseTable;
    }

    private static < K extends Enum< K >, V > EnumMap< K, V > copy( final Class< K > keyType, final Map< K, V > source ) {
        final EnumMap< K, V > copy = new EnumMap<>( keyType );
        copy.putAll( source );
        return copy;
    }

    /** @return toon-based identity key (D-5, C-10), never <code>null</code> */
    public String getIdentityKey() {
        return identityKey;
    }

    /** @return display form of the toon (may be <code>null</code>) */
    public String getToonString() {
        return toonString;
    }

    /** @return player name in this replay */
    public String getName() {
        return name;
    }

    /** @return true if more than one person plays the player (Epic 37); the identity key is then that of all partners */
    public boolean isTeam() {
        return team;
    }

    /** @return player race (Zerg for every record built from a replay) */
    public IRace getRace() {
        return race;
    }

    /** @return race of the other player in a 1v1, otherwise <code>null</code> (D-7) */
    public IRace getOpponentRace() {
        return opponentRace;
    }

    /**
     * @return matchup derived from the opponent race at extraction time (E17-S11): {@code ZVP}, {@code ZVT} or {@code ZVZ};
     *         <code>null</code> if unknown (counts in the All bucket only)
     */
    public LarvaMatchupBucket getMatchup() {
        return matchup;
    }

    /** @return unmodifiable raw phase stats per phase present in the phase table (empty if the table is missing) */
    public Map< LarvaGamePhase, LarvaPhaseStats > getPhaseStats() {
        return phaseStats;
    }

    /** @return unmodifiable loop at which each phase ended (CR-1.1); a phase that was not reached (missing interval or duration 0) is absent (D-9) */
    public Map< LarvaGamePhase, Integer > getPhaseEndLoops() {
        return phaseEndLoops;
    }

    /** @return unmodifiable game time in display milliseconds at which each phase ended (D-11, CR-1.1); same keys as the loop map */
    public Map< LarvaGamePhase, Long > getPhaseEndDisplayMs() {
        return phaseEndDisplayMs;
    }

    /** @return unmodifiable loop at which each milestone was first reached; absent = not reached (D-10). Loops, not ms (E20-S04). */
    public Map< LarvaMilestone, Integer > getMilestoneLoops() {
        return milestoneLoops;
    }

    /** @return <code>true</code> if the analysis produced no phase table for this player (OQ-15) */
    public boolean isMissingPhaseTable() {
        return missingPhaseTable;
    }

    /** @return true if the game has a supply analysis for the player (Epic 21) */
    public boolean hasSupply() {
        return supplyBlocks >= 0;
    }

    /** @return supply blocks of the game (opening and maxed not counted), or -1 */
    public int getSupplyBlocks() {
        return supplyBlocks;
    }

    /** @return loops spent in supply blocks, or -1 */
    public int getBlockedLoops() {
        return blockedLoops;
    }

    /** @return block-ending overlords started before their block, or -1 */
    public int getPreventiveProviders() {
        return preventiveProviders;
    }

    /** @return overlords born inside supply blocks, or -1 */
    public int getBlockEndingProviders() {
        return blockEndingProviders;
    }

    /** @return the spending rhythm per phase (Epic 22); empty without a rhythm analysis */
    public Map< LarvaGamePhase, RhythmPhaseStats > getRhythmStats() {
        return rhythmStats;
    }

    /** @return false if the player started with fewer workers than the bands' games (Epic 27, OQ-2): the game gets no ranks */
    public boolean isRanked() {
        return LarvaStartingWorkers.isRanked( startingWorkers );
    }

    /** @return the player's MMR on the Europe scale in this game (Epic 27, S13), or null without one */
    public Double getEuropeMmr() {
        return europeMmr;
    }

    /** @return the Zerg production capacity per reached phase (Epic 30): {capacity, money for larva}; empty without it */
    public Map< LarvaGamePhase, double[] > getZergCapacity() {
        return zergCapacity;
    }

    /** @return the production sums of a Terran or Protoss player-game (E23-S23); null for a Zerg player or without an analysis */
    public io.github.minetonight.larvasecondslostextmod.production.ProductionGameSums getProduction() {
        return production;
    }

    /** Mutable builder (Java 7 style). Inputs are copied on {@link #build()}. */
    public static final class Builder {

        private String identityKey;

        private String toonString;

        private String name;

        private IRace race;

        private IRace opponentRace;

        private LarvaMatchupBucket matchup;

        private final Map< LarvaGamePhase, LarvaPhaseStats > phaseStats = new EnumMap<>( LarvaGamePhase.class );

        private final Map< LarvaGamePhase, Integer > phaseEndLoops = new EnumMap<>( LarvaGamePhase.class );

        private final Map< LarvaGamePhase, Long > phaseEndDisplayMs = new EnumMap<>( LarvaGamePhase.class );

        private final Map< LarvaMilestone, Integer > milestoneLoops = new EnumMap<>( LarvaMilestone.class );

        private int supplyBlocks = -1;

        private int blockedLoops = -1;

        private int preventiveProviders = -1;

        private int blockEndingProviders = -1;

        private final Map< LarvaGamePhase, RhythmPhaseStats > rhythmStats = new EnumMap<>( LarvaGamePhase.class );

        private io.github.minetonight.larvasecondslostextmod.production.ProductionGameSums production;

        private Integer startingWorkers;

        private Double europeMmr;

        /** Epic 27, S13: the player's MMR on the Europe scale in this game; null without one. */
        public Builder europeMmr( final Double europeMmr ) {
            this.europeMmr = europeMmr;
            return this;
        }

        /** Epic 27, OQ-2: the active workers of the player's first {@code PlayerStats} sample; null when unknown. */
        public Builder startingWorkers( final Integer startingWorkers ) {
            this.startingWorkers = startingWorkers;
            return this;
        }

        private final Map< LarvaGamePhase, double[] > zergCapacity = new EnumMap<>( LarvaGamePhase.class );

        /** Epic 30: the phase's Zerg production capacity and money for larva. */
        public Builder zergCapacity( final LarvaGamePhase phase, final double capacity, final double moneyForLarva ) {
            this.zergCapacity.put( phase, new double[] { capacity, moneyForLarva } );
            return this;
        }

        /** Epic 23: the production sums of a Terran or Protoss player-game. */
        public Builder production( final io.github.minetonight.larvasecondslostextmod.production.ProductionGameSums production ) {
            this.production = production;
            return this;
        }

        /** Epic 22: the game's spending rhythm per phase. */
        public Builder rhythmStats( final Map< LarvaGamePhase, RhythmPhaseStats > rhythmStats ) {
            this.rhythmStats.clear();
            if ( rhythmStats != null )
                this.rhythmStats.putAll( rhythmStats );
            return this;
        }

        /** Epic 21: the game's supply numbers (all zero or more). */
        public Builder supply( final int supplyBlocks, final int blockedLoops, final int preventiveProviders, final int blockEndingProviders ) {
            this.supplyBlocks = supplyBlocks;
            this.blockedLoops = blockedLoops;
            this.preventiveProviders = preventiveProviders;
            this.blockEndingProviders = blockEndingProviders;
            return this;
        }

        private boolean missingPhaseTable;

        private boolean team;

        public Builder identityKey( final String identityKey ) {
            this.identityKey = identityKey;
            return this;
        }

        public Builder toonString( final String toonString ) {
            this.toonString = toonString;
            return this;
        }

        /** Epic 37: the player is an archon team. */
        public Builder team( final boolean team ) {
            this.team = team;
            return this;
        }

        public Builder name( final String name ) {
            this.name = name;
            return this;
        }

        public Builder race( final IRace race ) {
            this.race = race;
            return this;
        }

        public Builder opponentRace( final IRace opponentRace ) {
            this.opponentRace = opponentRace;
            return this;
        }

        /**
         * @param matchup
         *            a matchup ({@code ZVP} … {@code PVP}) or null for unknown; {@code ALL} is rejected
         * @return this builder
         */
        public Builder matchup( final LarvaMatchupBucket matchup ) {
            if ( matchup == LarvaMatchupBucket.ALL )
                throw new IllegalArgumentException( "ALL is not a matchup." );
            this.matchup = matchup;
            return this;
        }

        public Builder phaseStats( final Map< LarvaGamePhase, LarvaPhaseStats > phaseStats ) {
            this.phaseStats.clear();
            if ( phaseStats != null )
                this.phaseStats.putAll( phaseStats );
            return this;
        }

        public Builder phaseEndLoops( final Map< LarvaGamePhase, Integer > phaseEndLoops ) {
            this.phaseEndLoops.clear();
            if ( phaseEndLoops != null )
                this.phaseEndLoops.putAll( phaseEndLoops );
            return this;
        }

        public Builder phaseEndDisplayMs( final Map< LarvaGamePhase, Long > phaseEndDisplayMs ) {
            this.phaseEndDisplayMs.clear();
            if ( phaseEndDisplayMs != null )
                this.phaseEndDisplayMs.putAll( phaseEndDisplayMs );
            return this;
        }

        public Builder milestoneLoops( final Map< LarvaMilestone, Integer > milestoneLoops ) {
            this.milestoneLoops.clear();
            if ( milestoneLoops != null )
                this.milestoneLoops.putAll( milestoneLoops );
            return this;
        }

        public Builder missingPhaseTable( final boolean missingPhaseTable ) {
            this.missingPhaseTable = missingPhaseTable;
            return this;
        }

        /**
         * @return the immutable record
         * @throws IllegalStateException if identity key or name is missing
         */
        public LarvaAggregationPlayerRecord build() {
            if ( identityKey == null || identityKey.length() == 0 )
                throw new IllegalStateException( "Identity key is required." );
            if ( name == null )
                throw new IllegalStateException( "Player name is required." );
            return new LarvaAggregationPlayerRecord( this );
        }
    }
}
