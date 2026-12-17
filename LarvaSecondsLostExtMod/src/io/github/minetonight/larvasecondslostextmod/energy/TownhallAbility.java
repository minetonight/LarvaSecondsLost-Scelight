package io.github.minetonight.larvasecondslostextmod.energy;

import io.github.minetonight.larvasecondslostextmod.LarvaRace;

/** The energy abilities of orbital commands and nexuses (epic 23, 3.5 and F-13); each costs 50 energy. */
public enum TownhallAbility {

    MULE( LarvaRace.TERRAN, "MULE", "MULEs" ),

    SCAN( LarvaRace.TERRAN, "scan", "scans" ),

    SUPPLY_DROP( LarvaRace.TERRAN, "supply drop", "supply drops" ),

    CHRONO_BOOST( LarvaRace.PROTOSS, "chrono boost", "chrono boosts" ),

    STRATEGIC_RECALL( LarvaRace.PROTOSS, "recall", "recalls" ),

    BATTERY_OVERCHARGE( LarvaRace.PROTOSS, "battery overcharge", "battery overcharges" ),

    ENERGY_RECHARGE( LarvaRace.PROTOSS, "energy recharge", "energy recharges" );

    /** Scelight's names of the Terran abilities: stable on every build (F-13). */
    static final String SCAN_NAME = "ScannerSweep";

    static final String SUPPLY_DROP_NAME = "SupplyDrop";

    private final LarvaRace race;

    private final String singular;

    private final String plural;

    TownhallAbility( final LarvaRace race, final String singular, final String plural ) {
        this.race = race;
        this.singular = singular;
        this.plural = plural;
    }

    public LarvaRace getRace() {
        return race;
    }

    /** @return {@code 1 MULE}, {@code 2 MULEs}, {@code 0 scans} */
    public String count( final int count ) {
        return count + " " + ( count == 1 ? singular : plural );
    }

    /** @return the singular name, as in a tooltip */
    public String getName() {
        return singular;
    }

    /**
     * @param abilityName Scelight's ability name of a command
     * @return the Terran townhall ability other than the MULE (MULEs come from their births), or null
     */
    static TownhallAbility terranOf( final String abilityName ) {
        if ( SCAN_NAME.equals( abilityName ) )
            return SCAN;
        if ( SUPPLY_DROP_NAME.equals( abilityName ) )
            return SUPPLY_DROP;
        return null;
    }
}
