package io.github.minetonight.larvasecondslostextmod;

import io.github.minetonight.larvasecondslostextmod.supply.SupplyBlockCause;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** What the replay page paints for one player's Supply Management rail (Epic 21, sections 3.2 to 3.5); times in ms of the game clock. */
final class LarvaSupplyRailModel {

    static final String TITLE = "Supply Management";

    /** A colored zone with its tooltip. */
    static final class Zone {

        final long startMs;

        final long endMs;

        final SupplyBlockCause cause;

        final String tooltip;

        Zone( final long startMs, final long endMs, final SupplyBlockCause cause, final String tooltip ) {
            this.startMs = startMs;
            this.endMs = endMs;
            this.cause = cause;
            this.tooltip = tooltip;
        }
    }

    /** A provider line above the rail: an overlord egg, a supply depot or pylon from placement to finish, a supply drop (no tooltip). */
    static final class Line {

        final long startMs;

        final long endMs;

        final boolean preventive;

        final boolean killed;

        Line( final long startMs, final long endMs, final boolean preventive, final boolean killed ) {
            this.startMs = startMs;
            this.endMs = endMs;
            this.preventive = preventive;
            this.killed = killed;
        }
    }

    final LarvaRanking rank;

    final String blocksLabel;

    final String extraLabel;

    final long railEndMs;

    final List< Zone > zones;

    final List< Line > lines;

    /** The lane's name: {@code Overlords}, {@code Depots} or {@code Pylons} (epic 23, 3.6). */
    final String laneLabel;

    /** The supply and army value difference lanes under the rail in a 1v1 (Epic 28), or null. */
    final LarvaDifferenceLanesModel difference;

    LarvaSupplyRailModel( final LarvaRanking rank, final String blocksLabel, final String extraLabel, final long railEndMs, final List< Zone > zones,
            final List< Line > lines ) {
        this( rank, blocksLabel, extraLabel, railEndMs, zones, lines, LarvaSupplyVocabulary.ZERG.laneLabel );
    }

    LarvaSupplyRailModel( final LarvaRanking rank, final String blocksLabel, final String extraLabel, final long railEndMs, final List< Zone > zones,
            final List< Line > lines, final String laneLabel ) {
        this( rank, blocksLabel, extraLabel, railEndMs, zones, lines, laneLabel, null );
    }

    private LarvaSupplyRailModel( final LarvaRanking rank, final String blocksLabel, final String extraLabel, final long railEndMs,
            final List< Zone > zones, final List< Line > lines, final String laneLabel, final LarvaDifferenceLanesModel difference ) {
        this.difference = difference;
        this.laneLabel = laneLabel;
        this.rank = rank;
        this.blocksLabel = blocksLabel;
        this.extraLabel = extraLabel;
        this.railEndMs = railEndMs;
        this.zones = Collections.unmodifiableList( new ArrayList<>( zones ) );
        this.lines = Collections.unmodifiableList( new ArrayList<>( lines ) );
    }

    /** @return this rail with the difference lanes under it (Epic 28); null keeps none */
    LarvaSupplyRailModel withDifference( final LarvaDifferenceLanesModel lanes ) {
        return new LarvaSupplyRailModel( rank, blocksLabel, extraLabel, railEndMs, zones, lines, laneLabel, lanes );
    }

    /** @return the label lines under the title: the rank line is painted with its mark bold, in its direction's color */
    List< String > getTextLines() {
        final List< String > texts = new ArrayList<>();
        texts.add( TITLE );
        texts.add( rank.getText() );
        texts.add( blocksLabel );
        if ( extraLabel != null && extraLabel.length() > 0 )
            texts.add( extraLabel );
        return texts;
    }
}
