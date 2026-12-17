package io.github.minetonight.larvasecondslostextmod.production;

import io.github.minetonight.larvasecondslostextmod.LarvaRace;

/**
 * The production groups of a Terran or Protoss player, in display order (epic 23, 3.2): townhalls first, then the army groups.
 * Research buildings are no production group.
 */
public enum ProductionGroup {

    TOWNHALLS( LarvaRace.TERRAN, "Townhalls" ),

    BARRACKS( LarvaRace.TERRAN, "Barracks" ),

    FACTORY( LarvaRace.TERRAN, "Factory" ),

    STARPORT( LarvaRace.TERRAN, "Starport" ),

    NEXUSES( LarvaRace.PROTOSS, "Townhalls" ),

    /** Gateways and warp gates in one group. */
    GATEWAYS( LarvaRace.PROTOSS, "Gateways" ),

    ROBOTICS_FACILITY( LarvaRace.PROTOSS, "Robotics Facility" ),

    STARGATE( LarvaRace.PROTOSS, "Stargate" );

    private final LarvaRace race;

    private final String label;

    ProductionGroup( final LarvaRace race, final String label ) {
        this.race = race;
        this.label = label;
    }

    public LarvaRace getRace() {
        return race;
    }

    /** @return the group's name on the page */
    public String getLabel() {
        return label;
    }

    /** @return true for the townhall group: worker production (OQ-14) */
    public boolean isTownhalls() {
        return this == TOWNHALLS || this == NEXUSES;
    }
}
