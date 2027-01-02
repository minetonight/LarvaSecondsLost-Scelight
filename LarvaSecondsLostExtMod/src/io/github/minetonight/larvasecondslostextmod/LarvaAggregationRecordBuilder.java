package io.github.minetonight.larvasecondslostextmod;

import io.github.minetonight.larvasecondslostextmod.production.ProductionGameSums;
import io.github.minetonight.larvasecondslostextmod.production.TerranProtossPlayerAnalysis;
import io.github.minetonight.larvasecondslostextmod.supply.PlayerSupplyAnalysis;

import hu.scelightapi.sc2.rep.model.IReplay;
import hu.scelightapi.sc2.rep.model.attributesevents.IGameMode;
import hu.scelightapi.sc2.rep.model.details.IDetails;
import hu.scelightapi.sc2.rep.model.details.IPlayer;
import hu.scelightapi.sc2.rep.model.details.IRace;
import hu.scelightapi.sc2.rep.model.details.IToon;
import hu.scelightapi.sc2.rep.repproc.IRepProcessor;

import io.github.minetonight.larvasecondslostextmod.archon.ArchonTeamPlayer;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Builds {@link LarvaAggregationGameRecord}s (E17-S09). Kept out of {@code ReplaySummaryService} on purpose.
 *
 * <p>The core ({@link #buildPlayerRecord}, {@link #buildIdentityKey}) works on plain values so unit tests need no Scelight
 * runtime. The replay-facing entry points ({@link #buildFull}, {@link #buildMetadataOnly}) adapt Scelight types to it.
 * Nothing built here retains the analysis report, the replay processor or the timeline model.</p>
 */
final class LarvaAggregationRecordBuilder {

    /** Flag set on records built without a full analysis. */
    static final String FLAG_METADATA_ONLY = "metadata-only";

    private static final String NAME_KEY_PREFIX = "name:";

    private static final String TEAM_KEY_SEPARATOR = "+";

    private LarvaAggregationRecordBuilder() {
    }

    /** Converts a replay loop to display milliseconds (Scelight real-time setting, game speed). */
    interface LoopTimeConverter {
        long loopToTimeMs( int loop );
    }

    /** Plain per-player input for {@link #buildPlayerRecord}. */
    static final class PlayerInput {

        String identityKey;

        String toonString;

        String name;

        /** Epic 37: an archon team. */
        boolean team;

        IRace race;

        IRace opponentRace;

        /** Epic 27, S13: the player's MMR on the Europe scale; null without one. */
        Double europeMmr;

        /** <code>null</code> if the analysis produced no phase table for the player. */
        LarvaPlayerPhaseTable phaseTable;

        /** Resource snapshots; only meaningful for Zerg players (non-Zerg worker counts are SCV/probe counts). */
        List< LarvaPlayerResourceSnapshot > snapshots;

        /** The birth loops of the player's queens (2026-12-19: the queen milestones); may be null. */
        List< Integer > queenBirthLoops;

        /** Epic 21: the player's supply rail; <code>null</code> if the analysis has none. */
        io.github.minetonight.larvasecondslostextmod.supply.PlayerSupplyAnalysis supply;

        /** Epic 22: the player's spending rhythm; <code>null</code> if the analysis has none. */
        io.github.minetonight.larvasecondslostextmod.rhythm.PlayerRhythmAnalysis rhythm;

        /** Epic 30: the player's production capacity; <code>null</code> if the analysis has none. */
        io.github.minetonight.larvasecondslostextmod.zergproduction.ZergProductionCapacity zergProduction;
    }

    /**
     * Derives the identity key from toon fields (D-5, C-10): {@code region-program-realm-id}. Never uses
     * {@code IToon.toString()}, which appends the player name. A null or zero toon falls back to {@code "name:" + name}.
     */
    static String buildIdentityKey( final IToon toon, final String name ) {
        if ( toon == null )
            return buildIdentityKey( null, null, null, null, true, name );
        return buildIdentityKey( toon.getRegionId(), toon.getProgramId(), toon.getRealmId(), toon.getId(), toon.isZero(), name );
    }

    /** Plain-value variant of {@link #buildIdentityKey(IToon, String)}; any missing field also selects the name fallback. */
    static String buildIdentityKey( final Integer regionId, final String programId, final Integer realmId, final Integer id, final boolean zero,
            final String name ) {
        if ( zero || regionId == null || programId == null || realmId == null || id == null )
            return NAME_KEY_PREFIX + name;
        return regionId + "-" + programId + "-" + realmId + "-" + id;
    }

    /**
     * @param partnerKeys the identity keys of an archon team's partners (Epic 37, D-08)
     * @return the team's identity: the same for the same people in any lobby order; the first key's region is the team's
     */
    static String buildTeamIdentityKey( final List< String > partnerKeys ) {
        final List< String > sorted = new ArrayList<>( partnerKeys );
        Collections.sort( sorted );
        final StringBuilder key = new StringBuilder();
        for ( final String partnerKey : sorted )
            key.append( key.length() == 0 ? "" : TEAM_KEY_SEPARATOR ).append( partnerKey );
        return key.toString();
    }

    private static String identityKeyOf( final IPlayer player ) {
        if ( !( player instanceof ArchonTeamPlayer ) )
            return buildIdentityKey( player.getToon(), player.getName() );
        final List< String > partnerKeys = new ArrayList<>();
        for ( final IPlayer partner : ( (ArchonTeamPlayer) player ).getPartners() )
            partnerKeys.add( buildIdentityKey( partner.getToon(), partner.getName() ) );
        return buildTeamIdentityKey( partnerKeys );
    }

    /** @return true for a game between two players of which at least one is an archon team */
    private static boolean isArchonGame( final IDetails details ) {
        final IPlayer[] players = details == null ? null : details.getPlayerList();
        return players != null && players.length == 2 && ( players[ 0 ] instanceof ArchonTeamPlayer || players[ 1 ] instanceof ArchonTeamPlayer );
    }

    /** @return the player's MMR on the Europe scale (Epic 27, S13), or null without one */
    static Double europeMmr( final LarvaAnalysisReport report, final String name ) {
        final LarvaPlayerMmr mmr = report == null ? null : report.getPlayerMmr( name );
        return mmr == null ? null : Double.valueOf( mmr.getEuropeMmr() );
    }

    /**
     * Builds one player record. Phases with duration 0 or a missing interval count as "not reached" (D-9); reached phases carry their end time (CR-1.1). Milestones
     * keep the calculator's loops unconverted (E20-S04): the aggregator takes their median and the band file is in loops.
     */
    static LarvaAggregationPlayerRecord buildPlayerRecord( final PlayerInput input, final LoopTimeConverter converter ) {
        final LarvaAggregationPlayerRecord.Builder builder = new LarvaAggregationPlayerRecord.Builder().identityKey( input.identityKey )
                .toonString( input.toonString ).name( input.name ).team( input.team ).race( input.race ).opponentRace( input.opponentRace )
                .matchup( LarvaGameKinds.matchupOf( input.opponentRace ) );
        if ( input.phaseTable == null )
            builder.missingPhaseTable( true );
        else
            addPhaseData( builder, input.phaseTable, converter );
        builder.milestoneLoops( LarvaMilestoneCalculator.compute( input.snapshots, input.queenBirthLoops ) );
        builder.startingWorkers( input.snapshots == null || input.snapshots.isEmpty() ? null : input.snapshots.get( 0 ).getWorkersActiveCount() );
        builder.europeMmr( input.europeMmr );
        if ( input.supply != null )
            builder.supply( input.supply.getBlockCount(), input.supply.getBlockedLoops(), input.supply.getPreventiveProviders(),
                    input.supply.getBlockEndingProviders() );
        if ( input.rhythm != null )
            builder.rhythmStats( input.rhythm.getStatsByPhase() );
        if ( input.zergProduction != null && input.phaseTable != null )
            for ( final LarvaGamePhase phase : LarvaGamePhase.values() ) {
                final LarvaPhaseInterval interval = input.phaseTable.getPhaseInterval( phase );
                if ( interval == null || interval.getDurationLoops() <= 0 )
                    continue;
                final io.github.minetonight.larvasecondslostextmod.zergproduction.ZergCapacityWindow window = LarvaZergCapacity.phaseWindow(
                        input.zergProduction, interval );
                builder.zergCapacity( phase, window.getCapacity(), window.getMoneyForLarva() );
            }
        return builder.build();
    }

    private static void addPhaseData( final LarvaAggregationPlayerRecord.Builder builder, final LarvaPlayerPhaseTable table,
            final LoopTimeConverter converter ) {
        final Map< LarvaGamePhase, Integer > endLoops = new EnumMap<>( LarvaGamePhase.class );
        final Map< LarvaGamePhase, Long > endMs = new EnumMap<>( LarvaGamePhase.class );
        for ( final LarvaGamePhase phase : LarvaGamePhase.values() ) {
            final LarvaPhaseInterval interval = table.getPhaseInterval( phase );
            // A phase with duration 0 (or no interval) was not reached: it has no end time (D-9, CR-1.1).
            if ( interval == null || interval.getDurationLoops() <= 0 )
                continue;
            endLoops.put( phase, Integer.valueOf( interval.getEndLoop() ) );
            endMs.put( phase, Long.valueOf( converter.loopToTimeMs( interval.getEndLoop() ) ) );
        }
        builder.phaseStats( table.getPhaseStatsMap() ).phaseEndLoops( endLoops ).phaseEndDisplayMs( endMs );
    }

    /**
     * Builds the record for a fully analyzed replay. Only Zerg players (race from {@code IDetails}, never from map
     * membership) are included. The report is only read here and not retained.
     */
    static LarvaAggregationGameRecord buildFull( final Path replayFile, final IDetails details, final IGameMode gameMode,
            final hu.scelightapi.sc2.rep.repproc.IFormat format, final LarvaAnalysisReport report ) {
        final LoopTimeConverter converter = new LoopTimeConverter() {
            @Override
            public long loopToTimeMs( final int loop ) {
                return report.loopToTimeMs( loop );
            }
        };
        final LarvaAggregationGameRecord.Builder game = new LarvaAggregationGameRecord.Builder().replayFile( replayFile )
                .replayDate( details == null ? null : details.getTime() ).gameMode( gameMode ).format( format )
                .oneVsOne( LarvaGameKinds.isOneVsOne( format ) ).archon( isArchonGame( details ) ).ladder( LarvaGameKinds.isLadder( gameMode ) )
                .lengthLoops( report.getReplayLengthLoops() ).fullParse( report.isFullReplayParseUsed() )
                .diagnosticFlags( ReplaySummaryService.buildReplayDiagnosticFlagList( report, details ) );
        for ( final IPlayer player : zergPlayersOf( details ) ) {
            final PlayerInput input = newPlayerInput( details, player );
            final String name = player.getName();
            input.phaseTable = report.getPlayerPhaseTable( name );
            input.snapshots = report.getResourceSnapshotsByPlayerName().get( name );
            input.queenBirthLoops = report.getQueenBirthLoopsByPlayerName().get( name );
            input.supply = report.getSupplyAnalysisByPlayerName().get( name );
            input.rhythm = report.getRhythmAnalysisByPlayerName().get( name );
            input.zergProduction = report.getZergProductionByPlayerName().get( name );
            input.europeMmr = europeMmr( report, name );
            game.addZergPlayer( buildPlayerRecord( input, converter ) );
        }
        addTerranProtossPlayers( game, details, report, converter );
        return game.build();
    }

    /**
     * Epic 23: the Terran or Protoss player of a 1v1 against Zerg. With a report (S23) the record carries the player's production sums,
     * phase ends, milestones and supply; without one, or when the report has no analysis of the player (the run does not target the race),
     * identity and matchup only, flagged as missing its analysis.
     */
    private static void addTerranProtossPlayers( final LarvaAggregationGameRecord.Builder game, final IDetails details, final LarvaAnalysisReport report,
            final LoopTimeConverter converter ) {
        if ( details == null || details.getPlayerList() == null )
            return;
        for ( final IPlayer player : details.getPlayerList() ) {
            if ( player == null || player.getName() == null || player.getName().length() == 0
                    || !LarvaGameKinds.raceOf( player.getRace() ).isTerranOrProtoss() )
                continue;
            final PlayerInput input = newPlayerInput( details, player );
            final LarvaMatchupBucket matchup = LarvaGameKinds.matchupOf( input.race, input.opponentRace );
            if ( matchup == null )
                continue;
            final LarvaAggregationPlayerRecord.Builder builder = new LarvaAggregationPlayerRecord.Builder().identityKey( input.identityKey )
                    .toonString( input.toonString ).name( input.name ).team( input.team ).race( input.race ).opponentRace( input.opponentRace ).matchup( matchup )
                    .europeMmr( europeMmr( report, input.name ) );
            final TerranProtossPlayerAnalysis analysis = report == null ? null : report.getTerranProtossByPlayerName().get( input.name );
            final ProductionGameSums production = ProductionGameSums.of( analysis );
            if ( production == null )
                builder.missingPhaseTable( true );
            else
                addTerranProtossValues( builder.production( production ).startingWorkers( analysis.getStartingWorkers() ), analysis,
                        report.getResourceSnapshotsByPlayerName().get( input.name ), converter );
            game.addTerranProtossPlayer( builder.build() );
        }
    }

    /** E23-S23: phase ends (as the Zerg ones, D-9), milestones on the player's own samples (E23-S12) and the supply numbers. */
    private static void addTerranProtossValues( final LarvaAggregationPlayerRecord.Builder builder, final TerranProtossPlayerAnalysis analysis,
            final List< LarvaPlayerResourceSnapshot > snapshots, final LoopTimeConverter converter ) {
        final Map< LarvaGamePhase, Integer > endLoops = new EnumMap<>( LarvaGamePhase.class );
        final Map< LarvaGamePhase, Long > endMs = new EnumMap<>( LarvaGamePhase.class );
        for ( final Map.Entry< LarvaGamePhase, LarvaPhaseInterval > entry : analysis.getPhases().entrySet() ) {
            final LarvaPhaseInterval interval = entry.getValue();
            if ( interval == null || interval.getDurationLoops() <= 0 )
                continue;
            endLoops.put( entry.getKey(), Integer.valueOf( interval.getEndLoop() ) );
            endMs.put( entry.getKey(), Long.valueOf( converter.loopToTimeMs( interval.getEndLoop() ) ) );
        }
        builder.phaseEndLoops( endLoops ).phaseEndDisplayMs( endMs ).milestoneLoops( LarvaMilestoneCalculator.compute( snapshots ) );
        final PlayerSupplyAnalysis supply = analysis.getSupply();
        if ( supply != null )
            builder.supply( supply.getBlockCount(), supply.getBlockedLoops(), supply.getPreventiveProviders(), supply.getBlockEndingProviders() );
    }

    /**
     * Builds a record from replay metadata only, for the S02 pre-filter. Works on a cache-only processor (no events): format,
     * mode, date, header length and player races/toons are all available there and identical to a full parse. Zerg players
     * carry identity and races but no phase or milestone data, and the record is flagged {@value #FLAG_METADATA_ONLY}.
     */
    static LarvaAggregationGameRecord buildMetadataOnly( final IRepProcessor repProc ) {
        if ( repProc == null || repProc.getFile() == null )
            throw new IllegalArgumentException( "Replay processor with a file is required." );
        final IReplay replay = repProc.getReplay();
        final IDetails details = replay == null ? null : replay.getDetails();
        final Integer loops = replay == null || replay.getHeader() == null ? null : replay.getHeader().getElapsedGameLoops();
        final LarvaAggregationGameRecord.Builder game = new LarvaAggregationGameRecord.Builder().replayFile( repProc.getFile() )
                .replayDate( details == null ? null : details.getTime() )
                .gameMode( replay == null || replay.getAttributesEvents() == null ? null : replay.getAttributesEvents().getGameMode() )
                .format( repProc.getFormat() )
                .oneVsOne( LarvaGameKinds.isOneVsOne( repProc.getFormat() ) ).archon( isArchonGame( details ) )
                .ladder( LarvaGameKinds.isLadder( replay == null || replay.getAttributesEvents() == null ? null : replay.getAttributesEvents().getGameMode() ) )
                .lengthLoops( loops == null ? 0 : loops.intValue() ).fullParse( false )
                .diagnosticFlags( Collections.singletonList( FLAG_METADATA_ONLY ) );
        for ( final IPlayer player : zergPlayersOf( details ) ) {
            final PlayerInput input = newPlayerInput( details, player );
            game.addZergPlayer( new LarvaAggregationPlayerRecord.Builder().identityKey( input.identityKey ).toonString( input.toonString )
                    .name( input.name ).team( input.team ).race( input.race ).opponentRace( input.opponentRace )
                .matchup( LarvaGameKinds.matchupOf( input.opponentRace ) ).build() );
        }
        addTerranProtossPlayers( game, details, null, null );
        return game.build();
    }

    private static List< IPlayer > zergPlayersOf( final IDetails details ) {
        final List< IPlayer > result = new ArrayList<>();
        if ( details == null || details.getPlayerList() == null )
            return result;
        for ( final IPlayer player : details.getPlayerList() )
            if ( player != null && player.getName() != null && player.getName().length() > 0 && IRace.ZERG.equals( player.getRace() ) )
                result.add( player );
        return result;
    }

    private static PlayerInput newPlayerInput( final IDetails details, final IPlayer player ) {
        final PlayerInput input = new PlayerInput();
        input.name = player.getName();
        input.race = player.getRace();
        input.identityKey = identityKeyOf( player );
        input.team = player instanceof ArchonTeamPlayer;
        input.toonString = player.getToon() == null ? null : player.getToon().toString();
        input.opponentRace = findOneVsOneOpponentRace( details, player );
        return input;
    }

    /** D-7: race of the other player in a two-player replay, otherwise <code>null</code>. */
    static IRace findOneVsOneOpponentRace( final IDetails details, final IPlayer player ) {
        final IPlayer[] players = details.getPlayerList();
        if ( players.length != 2 )
            return null;
        for ( final IPlayer other : players )
            if ( other != null && other != player )
                return other.getRace();
        return null;
    }
}
