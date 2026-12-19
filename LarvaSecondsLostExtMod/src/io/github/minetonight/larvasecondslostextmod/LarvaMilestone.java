package io.github.minetonight.larvasecondslostextmod;

/**
 * Macro milestones of the multi-replay analysis (E17-S08, FR-13) and the single-replay page (E20-S09). Declaration order is the
 * display order: the order in which a typical game reaches them (league medians of the benchmark corpus, E20).
 */
public enum LarvaMilestone {

    /** The player's 4th queen is born (2026-12-19: Zerg only; ranked in ZvT and ZvP, where queens follow MMR). */
    QUEENS_4( "4 queens", Kind.QUEENS, 4 ),

    /** First time the player has 44 alive drones (two bases saturated, E20-S01). */
    DRONES_44( "44 drones", Kind.DRONES, 44 ),

    /** The player's 6th queen is born (2026-12-19: Zerg only, as {@link #QUEENS_4}). */
    QUEENS_6( "6 queens", Kind.QUEENS, 6 ),

    /** First time the player has 55 alive drones (E20-S01). */
    DRONES_55( "55 drones", Kind.DRONES, 55 ),

    /** First time the player has 100 supply used. */
    SUPPLY_100( "100 supply", Kind.SUPPLY, 100 ),

    /** First time the player has 66 alive drones. */
    DRONES_66( "66 drones", Kind.DRONES, 66 ),

    /** First time the player has 150 supply used (E20-S01). */
    SUPPLY_150( "150 supply", Kind.SUPPLY, 150 ),

    /** First time the player has 80 alive drones. */
    DRONES_80( "80 drones", Kind.DRONES, 80 ),

    /** First time the player has 200 supply used; 199.5 counts (2026-12-18, {@link LarvaMilestoneCalculator}). */
    SUPPLY_200( "200 supply", Kind.SUPPLY, 200 );

    /** What a milestone counts. */
    public enum Kind {
        /** Supply used, from tracker {@code foodUsed} (fixed-point x4096, OQ-11). */
        SUPPLY,
        /** Alive drones. */
        DRONES,
        /** Queens born, counted from the first: a queen that died and was trained again counts twice (Zerg only). */
        QUEENS
    }

    /** Display label. */
    private final String label;

    /** Counted quantity. */
    private final Kind kind;

    /** Threshold, reached when the count is greater than or equal to it (D-4). */
    private final int threshold;

    private LarvaMilestone( final String label, final Kind kind, final int threshold ) {
        this.label = label;
        this.kind = kind;
        this.threshold = threshold;
    }

    public String getLabel() {
        return label;
    }

    /**
     * @param race the player's race; may be null
     * @return the label for a player of the race (E23-S12): {@code 44 SCVs} for a Terran, {@code 44 probes} for a Protoss; supply
     *         milestones and Zerg (or an unknown race) keep {@link #getLabel()}
     */
    public String getLabel( final LarvaRace race ) {
        if ( kind != Kind.DRONES || race == null )
            return label;
        switch ( race ) {
            case TERRAN :
                return threshold + " SCVs";
            case PROTOSS :
                return threshold + " probes";
            default :
                return label;
        }
    }

    /**
     * @param race the player's race; may be null
     * @return the milestones of a player of the race in display order: every milestone for a Zerg or an unknown race, all but the queens
     *         for a Terran or a Protoss
     */
    public static LarvaMilestone[] of( final LarvaRace race ) {
        if ( race == null || race == LarvaRace.ZERG )
            return values();
        final java.util.List< LarvaMilestone > list = new java.util.ArrayList<>();
        for ( final LarvaMilestone milestone : values() )
            if ( milestone.kind != Kind.QUEENS )
                list.add( milestone );
        return list.toArray( new LarvaMilestone[ list.size() ] );
    }

    public Kind getKind() {
        return kind;
    }

    public int getThreshold() {
        return threshold;
    }
}
