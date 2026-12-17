package io.github.minetonight.larvasecondslostextmod.energy;

import io.github.minetonight.larvasecondslostextmod.LarvaRace;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A townhall with energy (epic 23, 3.5): an orbital command from the end of its morph, a nexus from its {@code UnitDone} (the
 * starting nexus from loop 0). Command centers and planetary fortresses have none. Plain values, so the energy model needs no
 * structure model.
 */
public final class EnergyTownhall {

    private final int tag;

    private final LarvaRace race;

    private final EnergyTimeline timeline;

    private final List< TownhallCast > casts = new ArrayList<>();

    /**
     * @param tag the townhall's tag
     * @param race {@link LarvaRace#TERRAN} for an orbital, {@link LarvaRace#PROTOSS} for a nexus
     * @param energyStart the loop it has its first 50 energy
     * @param end the loop after its last loop
     */
    public EnergyTownhall( final int tag, final LarvaRace race, final int energyStart, final int end ) {
        this.tag = tag;
        this.race = race;
        this.timeline = EnergyTimeline.townhall( energyStart, end );
    }

    void addCast( final TownhallCast cast ) {
        casts.add( cast );
    }

    public int getTag() {
        return tag;
    }

    /** @return {@link LarvaRace#TERRAN} for an orbital, {@link LarvaRace#PROTOSS} for a nexus */
    public LarvaRace getRace() {
        return race;
    }

    /** @return the loop the townhall has its first 50 energy */
    public int getEnergyStart() {
        return timeline.getStartLoop();
    }

    public int getEnd() {
        return timeline.getEndLoop();
    }

    public EnergyTimeline getTimeline() {
        return timeline;
    }

    /** @return the casts, in loop order */
    public List< TownhallCast > getCasts() {
        return Collections.unmodifiableList( casts );
    }
}
