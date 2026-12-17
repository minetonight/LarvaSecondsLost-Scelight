package io.github.minetonight.larvasecondslostextmod.energy;

import io.github.minetonight.larvasecondslostextmod.LarvaRace;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/** The townhall energy of one Terran or Protoss player (epic 23, S06). */
public final class PlayerEnergyAnalysis {

    private final int playerId;

    private final LarvaRace race;

    private final List< EnergyTownhall > townhalls;

    private final TownhallCastCollector.Counts counts;

    private final int castsKnownUntilLoop;

    private final boolean decodingStoppedEarly;

    PlayerEnergyAnalysis( final int playerId, final LarvaRace race, final List< EnergyTownhall > townhalls, final TownhallCastCollector.Counts counts,
            final int castsKnownUntilLoop, final boolean decodingStoppedEarly ) {
        this.playerId = playerId;
        this.race = race;
        this.townhalls = Collections.unmodifiableList( townhalls );
        this.counts = counts;
        this.castsKnownUntilLoop = castsKnownUntilLoop;
        this.decodingStoppedEarly = decodingStoppedEarly;
    }

    /** @return the tracker player id */
    public int getPlayerId() {
        return playerId;
    }

    public LarvaRace getRace() {
        return race;
    }

    /** @return the energy townhalls, in the order of the production structures */
    public List< EnergyTownhall > getTownhalls() {
        return townhalls;
    }

    /** @return the townhall with the tag, or null */
    public EnergyTownhall getTownhall( final int tag ) {
        for ( final EnergyTownhall townhall : townhalls )
            if ( townhall.getTag() == tag )
                return townhall;
        return null;
    }

    /** @return every cast of every townhall, in loop order */
    public List< TownhallCast > getCasts() {
        final List< TownhallCast > casts = new ArrayList<>();
        for ( final EnergyTownhall townhall : townhalls )
            casts.addAll( townhall.getCasts() );
        Collections.sort( casts, new Comparator< TownhallCast >() {
            @Override
            public int compare( final TownhallCast a, final TownhallCast b ) {
                return Integer.compare( a.getLoop(), b.getLoop() );
            }
        } );
        return casts;
    }

    /** @return the casts of one ability, in loop order */
    public List< TownhallCast > getCasts( final TownhallAbility ability ) {
        final List< TownhallCast > result = new ArrayList<>();
        for ( final TownhallCast cast : getCasts() )
            if ( cast.getAbility() == ability )
                result.add( cast );
        return result;
    }

    /** @return the counted commands and MULEs that are not casts */
    public TownhallCastCollector.Counts getCounts() {
        return counts;
    }

    /** @return spends a caster could not afford, over all timelines */
    public int getConflictCount() {
        int conflicts = 0;
        for ( final EnergyTownhall townhall : townhalls )
            conflicts += townhall.getTimeline().getConflictCount();
        return conflicts;
    }

    /** @return casts are known before this loop: the last decoded game event, or the end */
    public int getCastsKnownUntilLoop() {
        return castsKnownUntilLoop;
    }

    /** @return true when the game events stop well before the end: the player-game is left out of the energy bands */
    public boolean isDecodingStoppedEarly() {
        return decodingStoppedEarly;
    }

    /** @return the numbers of every townhall over the window */
    public List< TownhallEnergyStats > statsIn( final int from, final int to ) {
        final List< TownhallEnergyStats > stats = new ArrayList<>();
        for ( final EnergyTownhall townhall : townhalls )
            stats.add( TownhallEnergyStats.of( townhall, from, to, castsKnownUntilLoop ) );
        return stats;
    }

    /** @return the loops the townhalls with energy existed in the window, summed (the townhall-minutes of the energy-missed rate) */
    public long townhallLoopsIn( final int from, final int to ) {
        long loops = 0;
        for ( final TownhallEnergyStats stats : statsIn( from, to ) )
            loops += stats.getTo() - stats.getFrom();
        return loops;
    }

    /** @return energy missed at the cap by all townhalls over the window */
    public double energyMissedIn( final int from, final int to ) {
        double missed = 0.0d;
        for ( final TownhallEnergyStats stats : statsIn( from, to ) )
            missed += stats.getEnergyMissed();
        return missed;
    }
}
