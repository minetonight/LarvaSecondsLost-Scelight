package io.github.minetonight.larvasecondslostextmod;

import io.github.minetonight.larvasecondslostextmod.energy.TownhallAbility;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The production section of a Terran or Protoss player on the replay page (epic 23, 3.8; E23-S15 to S17, S29): the townhalls with
 * their worker rails and energy lanes, then a header per production group with its group rail and, when expanded, its buildings with
 * their add-on lanes. Rails are the hatchery rail's size; the energy and add-on lanes are thin lanes under them. Times are game-clock
 * milliseconds, converted by {@link LarvaGameClock}; tooltips are ready HTML.
 */
final class LarvaProductionLaneModel {

    /** What a row shows. */
    enum RowKind {
        /** A text line without a rail, across the labels and the timeline: the CC/Nexus uptime until 6:00 above the townhalls (3.8). */
        TEXT,
        /** A townhall: its worker rail, its energy lane below. */
        TOWNHALL,
        /** A production group's header: toggle, name and count, the text line, the group rail. */
        GROUP,
        /** One building of an expanded group: its rail, its add-on lane below. */
        BUILDING
    }

    /** How a window is filled. */
    enum Fill {
        PRODUCING, BUSY_OTHER, IDLE, FLYING, TECH_LAB, ENERGY_READY, ENERGY_CAPPED,
        /** A research cancelled or lost with its building: gray, the building was busy (2026-12-17). */
        GIVEN_UP,
        /** Not painted: only a hover area (maxed, casts unknown). */
        HOVER_ONLY
    }

    /** A stretch of a rail or lane. */
    static final class Span {

        final Fill fill;

        final long startMs;

        final long endMs;

        final String tooltip;

        Span( final Fill fill, final long startMs, final long endMs, final String tooltip ) {
            this.fill = fill;
            this.startMs = startMs;
            this.endMs = endMs;
            this.tooltip = tooltip;
        }
    }

    /** A cast on an energy lane. */
    static final class Tick {

        final TownhallAbility ability;

        final long ms;

        final String tooltip;

        Tick( final TownhallAbility ability, final long ms, final String tooltip ) {
            this.ability = ability;
            this.ms = ms;
            this.tooltip = tooltip;
        }
    }

    /** A rail or a thin lane: its track, the windows on it, chrono stripes, cast ticks and loss ticks. */
    static final class Lane {

        /** The track's extent; {@code trackEndMs <= trackStartMs} for no track. */
        final long trackStartMs;

        final long trackEndMs;

        /** Pieces of the track where the lane exists only in parts (an add-on lane: one per add-on attached); empty: the whole extent. */
        final List< Span > tracks = new ArrayList<>();

        /**
         * Windows: a unit each (trained or warped in), idle, busy-other, lifted, a tech lab attached, energy zones, maxed (hover only). The
         * painter draws them in start order, each from its exact start: a window's end may be covered by the next one.
         */
        final List< Span > windows = new ArrayList<>();

        /** Chrono boost windows: a stripe on the rail. */
        final List< Span > chrono = new ArrayList<>();

        /** Casts on an energy lane. */
        final List< Tick > ticks = new ArrayList<>();

        /** Black loss ticks: an add-on killed ({@code startMs} is the death; {@code endMs} unused). */
        final List< Span > losses = new ArrayList<>();

        Lane( final long trackStartMs, final long trackEndMs ) {
            this.trackStartMs = trackStartMs;
            this.trackEndMs = trackEndMs;
        }

        boolean exists() {
            return trackEndMs > trackStartMs;
        }

        /** @return the track's pieces: {@link #tracks}, or the whole extent */
        List< Span > trackPieces() {
            if ( !tracks.isEmpty() )
                return tracks;
            final List< Span > whole = new ArrayList<>();
            whole.add( new Span( Fill.HOVER_ONLY, trackStartMs, trackEndMs, null ) );
            return whole;
        }
    }

    /**
     * A hover readout of a rail at the hovered time (maintainer 2026-12-16): a group rail shows the supply and the bank, a townhall rail
     * the workers and the army supply.
     */
    interface Readout {
        /** @return an HTML fragment (no {@code <html>}) for the game time, or null for none */
        String at( long ms );
    }

    /** One row of the section: a label of one or two lines, a rail, and for townhalls and buildings a thin lane under the rail. */
    static final class Row {

        final RowKind kind;

        /** The first line, beside the rail. */
        final String label;

        /** The second line, beside the thin lane (energy, add-ons) or under a group's name; may be null. */
        String detail;

        /** A shorter second line for when {@link #detail} does not fit; may be null. */
        String shortDetail;

        /** The production group's key for the accordion; null for townhalls. */
        final String groupKey;

        /** The rail. */
        final Lane rail;

        /** The thin lane under the rail: a townhall's energy, a building's add-ons; null for none. */
        Lane lane;

        /** The rail's hover readout; null for none. */
        Readout readout;

        Row( final RowKind kind, final String label, final String groupKey, final long trackStartMs, final long trackEndMs ) {
            this.kind = kind;
            this.label = label;
            this.groupKey = groupKey;
            this.rail = new Lane( trackStartMs, trackEndMs );
        }

        /** @return true for a row hidden while its group is collapsed */
        boolean isInGroupBody() {
            return kind == RowKind.BUILDING;
        }

        boolean hasLane() {
            return lane != null && lane.exists();
        }
    }

    final String playerName;

    final LarvaRace race;

    private final List< Row > rows;

    /** The milestones table with its two uptime columns (E23-S18); null for none. */
    LarvaTableViewModel milestoneTable;

    /** The bold line under the milestones table: units produced, energy missed, the townhall uptime until 6:00; null for none. */
    String overview;

    /** The phase table with the race's rows (E23-S18); null for none. */
    LarvaTableViewModel phaseTable;

    LarvaProductionLaneModel( final String playerName, final LarvaRace race, final List< Row > rows ) {
        this.playerName = playerName;
        this.race = race;
        this.rows = Collections.unmodifiableList( new ArrayList<>( rows ) );
    }

    /** @return every row, collapsed groups' buildings included */
    List< Row > getRows() {
        return rows;
    }

    /** @return the rows shown: a group's buildings only while the group is expanded */
    List< Row > visibleRows( final LarvaGroupAccordion accordion ) {
        final List< Row > visible = new ArrayList<>();
        for ( final Row row : rows )
            if ( !row.isInGroupBody() || accordion != null && accordion.isExpanded( playerName, row.groupKey ) )
                visible.add( row );
        return visible;
    }
}
