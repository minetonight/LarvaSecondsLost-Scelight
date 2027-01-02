package io.github.minetonight.larvasecondslostextmod;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Picks the tracked players from the eligible games (FR-11, D-5, D-6; epic 23, 3.9, OQ-19, OQ-20). Pure and stateless. Scelight's
 * favored-player setting is deliberately not used (OQ-2).
 *
 * <p>Rules: count player-games per account identity and race, for the target races only (any 1v1 matchup since epic 24); rank by count desc, then most recent game desc, then name (case-insensitive). The first is always tracked. With one race
 * checked, the second is the next player (of that race) with at least {@link #MIN_SECOND_GAMES} games and at least
 * {@link #MIN_SECOND_PERCENT} % of the eligible games. With two races checked, the second is the top player of the other race with at
 * least {@link #MIN_SECOND_GAMES} games, without the percent rule. At most {@link #MAX_TRACKED} players.</p>
 */
public final class LarvaTrackedPlayerSelector {

    static final int MAX_TRACKED = 2;

    static final int MIN_SECOND_GAMES = 3;

    static final int MIN_SECOND_PERCENT = 20;

    private static final int PERCENT = 100;

    /** @return the tracked Zerg players of the default run (Zerg, Ladder) */
    public List< LarvaTrackedPlayer > select( final List< LarvaAggregationGameRecord > eligible ) {
        return select( eligible, LarvaMultiAnalysisOptions.DEFAULT );
    }

    /**
     * @param eligible
     *            the eligible game records
     * @param options
     *            the target races
     * @return tracked players, best first (empty if no player-game of a target race could be counted)
     */
    public List< LarvaTrackedPlayer > select( final List< LarvaAggregationGameRecord > eligible, final LarvaMultiAnalysisOptions options ) {
        final List< LarvaTrackedPlayer > ranked = rank( eligible, options );
        final List< LarvaTrackedPlayer > tracked = new ArrayList<>();
        if ( ranked.isEmpty() )
            return tracked;
        final LarvaTrackedPlayer first = ranked.get( 0 );
        tracked.add( first );
        final boolean twoRaces = options.getRaces().size() > 1;
        for ( final LarvaTrackedPlayer candidate : ranked.subList( 1, ranked.size() ) ) {
            if ( tracked.size() >= MAX_TRACKED )
                break;
            if ( twoRaces ) {
                if ( candidate.getRace() == first.getRace() )
                    continue;
                // the top player of the other race; the ones after have no more games
                if ( candidate.getGameCount() >= MIN_SECOND_GAMES )
                    tracked.add( candidate );
                break;
            }
            if ( qualifiesAsSecond( candidate, eligible.size() ) )
                tracked.add( candidate );
        }
        return tracked;
    }

    /**
     * Lists the player-games left out of the counts because their phase table is missing (OQ-15).
     *
     * @param eligible
     *            the eligible game records
     * @return entries like {@code file.SC2Replay (name)}, in record order
     */
    public List< String > listMissingPhaseTable( final List< LarvaAggregationGameRecord > eligible ) {
        return listMissingPhaseTable( eligible, LarvaMultiAnalysisOptions.DEFAULT );
    }

    /** @return the player-games of the target races left out because their analysis is missing, in record order */
    public List< String > listMissingPhaseTable( final List< LarvaAggregationGameRecord > eligible, final LarvaMultiAnalysisOptions options ) {
        final List< String > result = new ArrayList<>();
        for ( final LarvaAggregationGameRecord game : eligible )
            for ( final LarvaAggregationPlayerRecord player : targetPlayers( game, options ) )
                if ( player.isMissingPhaseTable() )
                    result.add( game.getReplayFile().getFileName() + " (" + player.getName() + ")" );
        return result;
    }

    /**
     * @return the game's players of the target races: its Zerg players if Zerg is a target, then its Terran or Protoss player if a target;
     *         with the Archon filter the teams among them only (Epic 37, D-08)
     */
    static List< LarvaAggregationPlayerRecord > targetPlayers( final LarvaAggregationGameRecord game, final LarvaMultiAnalysisOptions options ) {
        final List< LarvaAggregationPlayerRecord > players = new ArrayList<>();
        if ( options.isTarget( LarvaRace.ZERG ) )
            for ( final LarvaAggregationPlayerRecord player : game.getZergPlayers() )
                if ( isLookedAt( player, options ) )
                    players.add( player );
        for ( final LarvaAggregationPlayerRecord player : game.getTerranProtossPlayers() )
            if ( options.isTarget( terranProtossRace( player ) ) && isLookedAt( player, options ) )
                players.add( player );
        return players;
    }

    /** @return false for a person who plays alone against an archon team, in a run over teams */
    private static boolean isLookedAt( final LarvaAggregationPlayerRecord player, final LarvaMultiAnalysisOptions options ) {
        return player.isTeam() || !options.isArchon();
    }

    /** @return the race of a record's Terran or Protoss player, by its matchup (TvZ, PvZ), which every such record has */
    static LarvaRace terranProtossRace( final LarvaAggregationPlayerRecord player ) {
        return player.getMatchup() == null ? LarvaGameKinds.raceOf( player.getRace() ) : player.getMatchup().getPlayerRace();
    }

    private static boolean qualifiesAsSecond( final LarvaTrackedPlayer candidate, final int eligibleGames ) {
        return candidate.getGameCount() >= MIN_SECOND_GAMES
                && (long) candidate.getGameCount() * PERCENT >= (long) MIN_SECOND_PERCENT * eligibleGames;
    }

    private static List< LarvaTrackedPlayer > rank( final List< LarvaAggregationGameRecord > eligible, final LarvaMultiAnalysisOptions options ) {
        // keyed by race and identity: an off-racer is one player per race
        final Map< String, Accumulator > byIdentity = new LinkedHashMap<>();
        for ( final LarvaAggregationGameRecord game : eligible )
            for ( final LarvaAggregationPlayerRecord player : targetPlayers( game, options ) ) {
                if ( player.isMissingPhaseTable() )
                    continue;
                // a Zerg player is Zerg by the list it is in (the record's race may be unset in synthetic records)
                final LarvaRace race = game.getZergPlayers().contains( player ) ? LarvaRace.ZERG : terranProtossRace( player );
                final String key = race.name() + '|' + player.getIdentityKey();
                Accumulator acc = byIdentity.get( key );
                if ( acc == null )
                    byIdentity.put( key, acc = new Accumulator( player.getIdentityKey(), race ) );
                acc.add( game.getReplayDate(), player.getName() );
            }
        final List< LarvaTrackedPlayer > players = new ArrayList<>();
        for ( final Accumulator acc : byIdentity.values() )
            players.add( acc.toPlayer() );
        Collections.sort( players, RANKING );
        return players;
    }

    private static final Comparator< LarvaTrackedPlayer > RANKING = new Comparator< LarvaTrackedPlayer >() {
        @Override
        public int compare( final LarvaTrackedPlayer a, final LarvaTrackedPlayer b ) {
            if ( a.getGameCount() != b.getGameCount() )
                return a.getGameCount() > b.getGameCount() ? -1 : 1;
            final int byDate = compareDatesDesc( a.getLastGameDate(), b.getLastGameDate() );
            if ( byDate != 0 )
                return byDate;
            final String nameA = a.getDisplayName() == null ? "" : a.getDisplayName();
            final String nameB = b.getDisplayName() == null ? "" : b.getDisplayName();
            final int byName = nameA.compareToIgnoreCase( nameB );
            if ( byName != 0 )
                return byName;
            final int byKey = a.getIdentityKey().compareTo( b.getIdentityKey() );
            return byKey != 0 ? byKey : a.getRace().compareTo( b.getRace() );
        }
    };

    /** Newest first; a missing date counts as the oldest. */
    private static int compareDatesDesc( final Date a, final Date b ) {
        if ( a == null || b == null )
            return a == b ? 0 : ( a == null ? 1 : -1 );
        return b.compareTo( a );
    }

    /** Collects the games of one identity; the name follows the most recent game. */
    private static final class Accumulator {

        private final String identityKey;

        private final LarvaRace race;

        private int count;

        private Date lastDate;

        private String lastName;

        private boolean seen;

        Accumulator( final String identityKey, final LarvaRace race ) {
            this.identityKey = identityKey;
            this.race = race;
        }

        void add( final Date date, final String name ) {
            count++;
            if ( !seen || compareDatesDesc( date, lastDate ) < 0 ) {
                lastDate = date;
                lastName = name;
                seen = true;
            }
        }

        LarvaTrackedPlayer toPlayer() {
            return new LarvaTrackedPlayer( identityKey, lastName, count, lastDate, race );
        }
    }
}
