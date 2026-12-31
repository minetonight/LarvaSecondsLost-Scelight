package io.github.minetonight.larvasecondslostextmod.gaps;

import io.github.minetonight.larvasecondslostextmod.LarvaRace;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * The gaps a histogram can show (Epic 29): the gaps of the metrics tables (D-01) and, since the maintainer's 2026-12-23 follow-up, the
 * Protoss army production gaps and every townhall's worker pauses. A histogram counts every gap, not only the ones a table's mean keeps
 * (D-02).
 */
public enum GapKind {

    /** Zerg: the time between two spending rounds of larva, whatever ended it (kept, no larva, supply blocked). */
    LARVA( "Larva spending gap", "larva spending gaps" ),

    /**
     * Terran and Protoss: each idle stretch of a production slot that is not a townhall's (barracks, factory, starport with their reactor
     * slots; gateway, warp gate, robotics facility, stargate), not capped at 30 s as in the Terran table.
     */
    ARMY_PRODUCTION( "Army production gap", "army production gaps" ),

    /** Terran: from the loop an orbital command has 50 energy to its next cast (any cast ends the wait). */
    MULE( "MULE gap", "MULE gaps" ),

    /** Protoss: from the loop a nexus has 50 energy to its next cast (any cast ends the wait). */
    CHRONO( "Chrono gap", "chrono gaps" ),

    /** Terran and Protoss: each idle stretch of a townhall, the pauses of the milestones line ("12 pauses"), uncapped. */
    WORKER_PRODUCTION( "Worker pause", "worker pauses" );

    private final String title;

    private final String plural;

    private GapKind( final String title, final String plural ) {
        this.title = title;
        this.plural = plural;
    }

    /** @return the name in the dropdown: {@code Larva spending gap} */
    public String getTitle() {
        return title;
    }

    /** @return the plural in a sentence: {@code larva spending gaps} */
    public String getPlural() {
        return plural;
    }

    /**
     * @return the race's kinds in dropdown order, the default first: Zerg larva; Terran army production, MULE, worker pauses; Protoss chrono,
     *         army production, worker pauses; empty for an unknown race
     */
    public static List< GapKind > of( final LarvaRace race ) {
        if ( race == LarvaRace.ZERG )
            return Arrays.asList( LARVA );
        if ( race == LarvaRace.TERRAN )
            return Arrays.asList( ARMY_PRODUCTION, MULE, WORKER_PRODUCTION );
        if ( race == LarvaRace.PROTOSS )
            return Arrays.asList( CHRONO, ARMY_PRODUCTION, WORKER_PRODUCTION );
        return Collections.emptyList();
    }
}
