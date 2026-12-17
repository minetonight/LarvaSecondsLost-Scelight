package io.github.minetonight.larvasecondslostextmod;

import java.util.Date;

/** Immutable tracked player of a multi-replay analysis (E17-S10, D-5, D-6): an account playing one race (epic 23). */
public final class LarvaTrackedPlayer {

    private final String identityKey;

    private final String displayName;

    private final int gameCount;

    private final Date lastGameDate;

    private final LarvaRace race;

    /**
     * @param identityKey
     *            account identity key (S09), never null
     * @param displayName
     *            name in the most recent eligible game
     * @param gameCount
     *            number of eligible player-games of the race
     * @param lastGameDate
     *            date of the most recent counted game, may be null
     */
    LarvaTrackedPlayer( final String identityKey, final String displayName, final int gameCount, final Date lastGameDate ) {
        this( identityKey, displayName, gameCount, lastGameDate, LarvaRace.ZERG );
    }

    /**
     * @param race
     *            the race of the counted games: Zerg, or Terran or Protoss (epic 23)
     */
    LarvaTrackedPlayer( final String identityKey, final String displayName, final int gameCount, final Date lastGameDate, final LarvaRace race ) {
        if ( identityKey == null || race == null )
            throw new IllegalArgumentException( "Identity key and race are required." );
        this.race = race;
        this.identityKey = identityKey;
        this.displayName = displayName;
        this.gameCount = gameCount;
        this.lastGameDate = lastGameDate == null ? null : new Date( lastGameDate.getTime() );
    }

    /** @return account identity key */
    public String getIdentityKey() {
        return identityKey;
    }

    /** @return name used in the most recent eligible game (D-5) */
    public String getDisplayName() {
        return displayName;
    }

    /** @return the race of the counted games */
    public LarvaRace getRace() {
        return race;
    }

    /** @return true for a Zerg player; false for the Terran or Protoss player of TvZ or PvZ games */
    public boolean isZerg() {
        return race == LarvaRace.ZERG;
    }

    /** @return number of eligible games of this account with {@link #getRace()} */
    public int getGameCount() {
        return gameCount;
    }

    /** @return copy of the date of the most recent counted game, or null */
    public Date getLastGameDate() {
        return lastGameDate == null ? null : new Date( lastGameDate.getTime() );
    }
}
