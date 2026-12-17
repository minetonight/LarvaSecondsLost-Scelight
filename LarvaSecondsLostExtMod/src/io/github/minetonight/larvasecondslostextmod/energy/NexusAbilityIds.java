package io.github.minetonight.larvasecondslostextmod.energy;

/**
 * The nexus spells by raw {@code abilLink} (command index 0) per base build range (epic 23, F-13): Scelight's ability names come
 * from older balance data and shift on recent builds, the raw ids do not shift within a build. Measured on the T/P corpus (S01, S06).
 */
final class NexusAbilityIds {

    /** One build range: from its first base build up to the next range's. */
    private static final class Range {

        final int firstBuild;

        final int chrono;

        final int recall;

        final int batteryOvercharge;

        final int energyRecharge;

        Range( final int firstBuild, final int chrono, final int recall, final int batteryOvercharge, final int energyRecharge ) {
            this.firstBuild = firstBuild;
            this.chrono = chrono;
            this.recall = recall;
            this.batteryOvercharge = batteryOvercharge;
            this.energyRecharge = energyRecharge;
        }
    }

    private static final int NONE = -1;

    /**
     * Ordered by first build; the last range stays open until a later build is measured. A new SC2 patch can move these ids (it did on
     * 4.7, 4.8, 4.11, 4.12, 5.0, 5.0.14 and 5.0.16): measure each new base build with the production dump ({@code #cast} rows and
     * {@code unknownSpellIds}) before trusting it.
     */
    private static final Range[] RANGES = {
            new Range( 60321, 706, NONE, NONE, NONE ), // 4.0
            new Range( 71523, 714, NONE, NONE, NONE ), // 4.7
            new Range( 74456, 716, 717, NONE, NONE ), // 4.8 to 4.10
            new Range( 77379, 717, 718, NONE, NONE ), // 4.11
            new Range( 80188, 718, 719, 695, NONE ), // 4.12
            new Range( 81102, 722, 723, 698, NONE ), // 5.0 to 5.0.13
            new Range( 93272, 723, 724, NONE, 732 ), // 5.0.14 to 5.0.15
            // 5.0.16 onward (measured on 13 Protoss players of 97364 and one each of 98310 and 98745, 2026-12-17): every id moved up by one; until
            // this range existed, 5.0.16+ chrono boosts read as recalls. One 97364 game casts 4 recalls (725).
            new Range( 97364, 724, 725, NONE, 733 ),
    };

    /** Rally: not a spell, never counted as an unknown one. */
    static final int RALLY = 107;

    private NexusAbilityIds() {
    }

    /** @return true when the build lies in a measured range */
    static boolean covers( final int baseBuild ) {
        return baseBuild >= RANGES[ 0 ].firstBuild;
    }

    /**
     * @param baseBuild the replay's base build
     * @param rawAbilLink the command's raw ability link
     * @param rawCmdIndex the command's raw command index
     * @return the nexus spell, or null for anything else or an uncovered build
     */
    static TownhallAbility of( final int baseBuild, final int rawAbilLink, final int rawCmdIndex ) {
        if ( rawCmdIndex != 0 || !covers( baseBuild ) )
            return null;
        Range range = RANGES[ 0 ];
        for ( final Range candidate : RANGES )
            if ( baseBuild >= candidate.firstBuild )
                range = candidate;
        if ( rawAbilLink == range.chrono )
            return TownhallAbility.CHRONO_BOOST;
        if ( rawAbilLink == range.recall )
            return TownhallAbility.STRATEGIC_RECALL;
        if ( rawAbilLink == range.batteryOvercharge )
            return TownhallAbility.BATTERY_OVERCHARGE;
        if ( rawAbilLink == range.energyRecharge )
            return TownhallAbility.ENERGY_RECHARGE;
        return null;
    }
}
