package io.github.minetonight.larvasecondslostextmod;

import io.github.minetonight.larvasecondslostextmod.supply.SupplyBlockCause;
import io.github.minetonight.larvasecondslostextmod.supply.SupplyLoss;

/**
 * The words of a Supply Management rail per race (epic 23, 3.6): Zerg overlords and hatcheries, Terran supply depots, supply drops
 * and command centers, Protoss pylons and nexuses. The Zerg words are the ones of Epic 21.
 */
enum LarvaSupplyVocabulary {

    ZERG( "Overlords", "overlord", "overlords", "overlord egg", "overlord eggs", "hatchery", "hatcheries", "egg", "eggs", "started", "hatched",
            "no overlord, egg or hatchery lost", "units lost or drones became buildings",
            "Every game has one: masters to pro wait about 14s here, silver to dia 20-25s." ),

    TERRAN( "Depots", "supply depot", "supply depots", "supply depot under construction", "supply depots under construction", "command center",
            "command centers", "supply depot", "supply depots", "was placed", "finished", "no supply depot or command center lost", "units lost",
            "Most games have one: every league waits about 14s here." ),

    PROTOSS( "Pylons", "pylon", "pylons", "pylon under construction", "pylons under construction", "nexus", "nexuses", "pylon", "pylons",
            "was placed", "finished", "no pylon or nexus lost", "units lost", "Most games have one: every league waits 12-14s here." );

    /** The lane label and the verdict line's prefix. */
    final String laneLabel;

    private final String provider;

    private final String providers;

    private final String providerBuilding;

    private final String providersBuilding;

    private final String townHall;

    private final String townHalls;

    /** What the lane line stands for: the egg, or the structure. */
    final String lineNoun;

    final String lineNouns;

    /** {@code the egg started}, {@code the supply depot was placed} */
    final String startVerb;

    /** {@code hatched}, {@code finished} */
    final String doneVerb;

    /** The red cause line: what was not lost in the window. */
    final String nothingLost;

    /** Why supply was freed. */
    final String freedReason;

    final String openingNote;

    LarvaSupplyVocabulary( final String laneLabel, final String provider, final String providers, final String providerBuilding,
            final String providersBuilding, final String townHall, final String townHalls, final String lineNoun, final String lineNouns,
            final String startVerb, final String doneVerb, final String nothingLost, final String freedReason, final String openingNote ) {
        this.laneLabel = laneLabel;
        this.provider = provider;
        this.providers = providers;
        this.providerBuilding = providerBuilding;
        this.providersBuilding = providersBuilding;
        this.townHall = townHall;
        this.townHalls = townHalls;
        this.lineNoun = lineNoun;
        this.lineNouns = lineNouns;
        this.startVerb = startVerb;
        this.doneVerb = doneVerb;
        this.nothingLost = nothingLost;
        this.freedReason = freedReason;
        this.openingNote = openingNote;
    }

    /** @return the words for a race; anything but Terran and Protoss gets the Zerg words */
    static LarvaSupplyVocabulary of( final LarvaRace race ) {
        if ( race == LarvaRace.TERRAN )
            return TERRAN;
        return race == LarvaRace.PROTOSS ? PROTOSS : ZERG;
    }

    /** @return the provider: {@code overlord}, {@code supply depot}, {@code pylon} */
    String provider( final int count ) {
        return count == 1 ? provider : providers;
    }

    /** @return a lost thing by kind, singular or plural */
    String noun( final SupplyLoss.Kind kind, final int count ) {
        switch ( kind ) {
            case TOWN_HALL :
                return count == 1 ? townHall : townHalls;
            case PROVIDER_BUILDING :
                return count == 1 ? providerBuilding : providersBuilding;
            case PROVIDER :
            default :
                return provider( count );
        }
    }

    /** @return the title of a zone */
    String title( final SupplyBlockCause cause ) {
        switch ( cause ) {
            case OPENING :
                return "Opening block";
            case MAXED :
                return "Maxed out";
            case PROVIDER_LOST_FAR :
                return this == ZERG ? "Supply block: scouting overlord lost" : "Supply block: " + provider + " lost far from home";
            case PROVIDER_LOST_AT_HOME :
                return "Supply block: " + providers + " lost at home";
            case TOWN_HALL_LOST :
                return "Supply block: " + townHall + " lost";
            case FORGOT :
            default :
                return "Supply block: " + providers + " forgotten";
        }
    }
}
