package io.github.minetonight.larvasecondslostextmod;

import io.github.minetonight.larvasecondslostextmod.LarvaProductionLaneModel.Fill;
import io.github.minetonight.larvasecondslostextmod.LarvaProductionLaneModel.Row;
import io.github.minetonight.larvasecondslostextmod.LarvaProductionLaneModel.RowKind;
import io.github.minetonight.larvasecondslostextmod.LarvaProductionLaneModel.Span;
import io.github.minetonight.larvasecondslostextmod.production.ChronoWindows;
import io.github.minetonight.larvasecondslostextmod.production.ResearchInterval;
import io.github.minetonight.larvasecondslostextmod.production.ResearchIntervals;
import io.github.minetonight.larvasecondslostextmod.production.ResearchStructure;
import io.github.minetonight.larvasecondslostextmod.production.StructureSpan;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

/**
 * The <b>Research</b> group of a player of any race (Protoss 2026-12-16 for the chrono stripes, then Terran and Zerg): a header with the
 * merged research time, then one row per research structure with its researches (and chrono stripes). A research structure is never
 * idle in the module's numbers, so it has no red.
 *
 * <p>The research buildings (forge, engineering bay, evolution chamber, ...) are always listed, idle or not: one built and never used
 * shows. A tech lab or a Zerg townhall is listed only when it researched something (maintainer 2026-12-16: no all-game idle tech labs),
 * a Zerg townhall also when it morphed to a lair or a hive (its morphs are slate, as a Terran townhall's).</p>
 */
final class LarvaResearchGroupBuilder {

    /** The key of the research group in the accordion: not a production group. */
    static final String GROUP_KEY = "RESEARCH";

    private LarvaResearchGroupBuilder() {
    }

    /**
     * @param rows where the header and the building rows go
     * @param research the player's research; null for none
     * @param chrono the player's chrono boosts; null for none
     * @param end the player's last loop
     */
    static void addTo( final List< Row > rows, final ResearchIntervals.Result research, final ChronoWindows chrono, final int end ) {
        if ( research == null )
            return;
        final List< ResearchStructure > buildings = new ArrayList<>();
        for ( final ResearchStructure building : research.getStructures() )
            if ( !listedOnlyWhenResearching( building ) || hasResearch( research, building.getTag() ) || !building.getMorphs().isEmpty() )
                buildings.add( building );
        if ( buildings.isEmpty() )
            return;
        int first = Integer.MAX_VALUE;
        for ( final ResearchStructure building : buildings )
            first = Math.min( first, building.getStart() );
        final Map< Integer, String > labels = labelsOf( research, buildings );
        final Row header = new Row( RowKind.GROUP, "Research ×" + buildings.size(), GROUP_KEY, ms( first ), ms( end ) );
        final List< ResearchInterval > done = new ArrayList<>();
        for ( final ResearchInterval interval : research.getIntervals() )
            if ( !interval.isConflict() )
                done.add( interval );
        final List< Morph > morphs = morphsOf( buildings, end );
        int unfinished = 0;
        for ( final ResearchInterval interval : done )
            if ( interval.getEnding() != ResearchInterval.Ending.COMPLETED )
                unfinished++;
        final int finished = done.size() - unfinished;
        // "12 upgrades researched · 1 unfinished · 2 morphs" was cut in Scelight's label column: with more after it, "12 researched"
        header.detail = finished + ( unfinished > 0 || !morphs.isEmpty() ? " researched" : finished == 1 ? " upgrade researched" : " upgrades researched" )
                + ( unfinished == 0 ? "" : " · " + unfinished + " unfinished" )
                + ( morphs.isEmpty() ? "" : " · " + morphs.size() + ( morphs.size() == 1 ? " morph" : " morphs" ) );
        final Map< ResearchInterval, String > notes = new IdentityHashMap<>();
        for ( final ResearchInterval interval : done )
            notes.put( interval, thenNote( research, buildings, interval ) );
        header.rail.windows.addAll( headerSpans( done, morphs, labels, notes, chrono ) );
        rows.add( header );
        for ( final ResearchStructure building : buildings ) {
            final String label = labels.get( Integer.valueOf( building.getTag() ) );
            final Row row = new Row( RowKind.BUILDING, label, GROUP_KEY, ms( building.getStart() ), ms( Math.min( building.getEnd(), end ) ) );
            final List< Span > windows = new ArrayList<>();
            for ( final ResearchInterval interval : done )
                if ( interval.getStructureTag() == building.getTag() )
                    windows.add( new Span( interval.isGivenUp() ? Fill.GIVEN_UP : Fill.PRODUCING, ms( interval.getStart() ), ms( interval.getEnd() ),
                            LarvaProductionTooltipText.research( interval.getUpgrade(), notes.get( interval ), interval.getStart(), interval.getEnd(),
                                    chronoLoops( chrono, interval ), interval.getEnding() ) ) );
            for ( final Morph morph : morphs )
                if ( morph.tag == building.getTag() )
                    windows.add( new Span( Fill.BUSY_OTHER, ms( morph.start ), ms( morph.end ), "<html><b>Morphing to " + morph.toType + "</b> "
                            + LarvaProductionTooltipText.range( morph.start, morph.end ) + "</html>" ) );
            row.rail.windows.addAll( LarvaProductionLaneModelBuilder.inStartOrder( windows ) );
            LarvaProductionLaneModelBuilder.addChrono( row.rail, chrono, building.getTag(), label );
            LarvaProductionLaneModelBuilder.nameTooltips( row, label );
            rows.add( row );
        }
        LarvaProductionLaneModelBuilder.addGroupChrono( rows, header );
    }

    /** @return each listed building's row label by tag: its shown type and number, a Zerg townhall with its larva rail's number */
    private static Map< Integer, String > labelsOf( final ResearchIntervals.Result research, final List< ResearchStructure > buildings ) {
        final Map< String, Integer > numbers = new HashMap<>();
        final Map< Integer, Integer > townhallNumbers = zergTownhallNumbers( research.getStructures() );
        final Map< Integer, String > labels = new HashMap<>();
        for ( final ResearchStructure building : buildings ) {
            final String type = LarvaProductionLaneModelBuilder.typeName( shownType( research, building ) );
            final Integer townhall = townhallNumbers.get( Integer.valueOf( building.getTag() ) );
            final Integer old = numbers.get( type );
            final int number = townhall != null ? townhall.intValue() : old == null ? 1 : old.intValue() + 1;
            if ( townhall == null )
                numbers.put( type, Integer.valueOf( number ) );
            labels.put( Integer.valueOf( building.getTag() ), type + " " + number );
        }
        return labels;
    }

    /** A Zerg townhall's morph to a lair or a hive (2026-12-16): drawn slate, as a Terran townhall's morph. */
    private static final class Morph {

        final int tag;

        final int start;

        final int end;

        final String toType;

        Morph( final int tag, final int start, final int end, final String toType ) {
            this.tag = tag;
            this.start = start;
            this.end = end;
            this.toType = toType;
        }

    }

    /** @return the listed buildings' morphs that end by the player's last loop, in start order */
    private static List< Morph > morphsOf( final List< ResearchStructure > buildings, final int end ) {
        final List< Morph > morphs = new ArrayList<>();
        for ( final ResearchStructure building : buildings )
            for ( final StructureSpan span : building.getMorphs() )
                if ( span.getEnd() <= end )
                    morphs.add( new Morph( building.getTag(), span.getStart(), span.getEnd(),
                            LarvaProductionLaneModelBuilder.typeName( building.typeAt( span.getEnd() ) ) ) );
        Collections.sort( morphs, new Comparator< Morph >() {
            @Override
            public int compare( final Morph left, final Morph right ) {
                final int byStart = Integer.compare( left.start, right.start );
                return byStart != 0 ? byStart : Integer.compare( left.tag, right.tag );
            }
        } );
        return morphs;
    }

    /**
     * The header rail (maintainer 2026-12-16): one span per stretch in which the same upgrades are researched and the same townhalls
     * morph, so two overlapping researches read [Stimpack][Stimpack; Combat Shield][Combat Shield], each with a tooltip that lists the
     * upgrades and morphs of that stretch. A stretch with a research is green, one with only a morph slate.
     *
     * @param done the researches that are drawn (no conflicts)
     * @param morphs the Zerg townhalls' morphs
     * @param labels the building rows' labels by tag
     * @param notes per research, what its building was then if the row is named otherwise; empty for none
     */
    private static List< Span > headerSpans( final List< ResearchInterval > done, final List< Morph > morphs, final Map< Integer, String > labels,
            final Map< ResearchInterval, String > notes, final ChronoWindows chrono ) {
        final TreeSet< Integer > cuts = new TreeSet<>();
        for ( final ResearchInterval interval : done ) {
            cuts.add( Integer.valueOf( interval.getStart() ) );
            cuts.add( Integer.valueOf( interval.getEnd() ) );
        }
        for ( final Morph morph : morphs ) {
            cuts.add( Integer.valueOf( morph.start ) );
            cuts.add( Integer.valueOf( morph.end ) );
        }
        final List< Span > spans = new ArrayList<>();
        Integer from = null;
        for ( final Integer cut : cuts ) {
            if ( from != null ) {
                final List< ResearchInterval > active = new ArrayList<>();
                for ( final ResearchInterval interval : done )
                    if ( interval.getStart() <= from.intValue() && interval.getEnd() >= cut.intValue() )
                        active.add( interval );
                final List< Morph > morphing = new ArrayList<>();
                for ( final Morph morph : morphs )
                    if ( morph.start <= from.intValue() && morph.end >= cut.intValue() )
                        morphing.add( morph );
                if ( !active.isEmpty() || !morphing.isEmpty() )
                    spans.add( new Span( headerFill( active ), ms( from.intValue() ), ms( cut.intValue() ),
                            headerTooltip( from.intValue(), cut.intValue(), inStartOrder( active ), morphing, labels, notes, chrono ) ) );
            }
            from = cut;
        }
        return spans;
    }

    /** @return green with a research that went on, gray with only researches given up, slate with only morphs */
    private static Fill headerFill( final List< ResearchInterval > active ) {
        if ( active.isEmpty() )
            return Fill.BUSY_OTHER;
        for ( final ResearchInterval interval : active )
            if ( !interval.isGivenUp() )
                return Fill.PRODUCING;
        return Fill.GIVEN_UP;
    }

    /**
     * @return {@code Researching 2 upgrades at once 3:10 – 3:40 (30 s)} ({@code Morphing} without research), then one line per upgrade:
     *         its name, the building row it is on, its whole research time and its chrono boost; then one line per morph
     */
    private static String headerTooltip( final int from, final int to, final List< ResearchInterval > active, final List< Morph > morphing,
            final Map< Integer, String > labels, final Map< ResearchInterval, String > notes, final ChronoWindows chrono ) {
        final StringBuilder html = new StringBuilder( active.isEmpty() ? "<html><b>Morphing" : "<html><b>Researching" );
        if ( active.size() > 1 )
            html.append( ' ' ).append( active.size() ).append( " upgrades at once" );
        html.append( "</b> " ).append( LarvaProductionTooltipText.range( from, to ) );
        for ( final ResearchInterval interval : active ) {
            final String label = labels.get( Integer.valueOf( interval.getStructureTag() ) );
            html.append( "<br/><b>" ).append( LarvaProductionTooltipText.upgradeName( interval.getUpgrade() ) ).append( "</b>" );
            if ( label != null )
                html.append( " on " ).append( label );
            final String note = notes.get( interval );
            if ( note != null )
                html.append( note );
            html.append( ": " ).append( LarvaProductionTooltipText.range( interval.getStart(), interval.getEnd() ) );
            if ( interval.getEnding() != ResearchInterval.Ending.COMPLETED )
                html.append( ", " ).append( LarvaProductionTooltipText.endingNote( interval.getEnding() ) );
            final int boosted = chronoLoops( chrono, interval );
            if ( boosted > 0 )
                html.append( ", " ).append( LarvaSupplyTooltipText.duration( boosted ) ).append( " under chrono boost" );
        }
        for ( final Morph morph : morphing ) {
            final String label = labels.get( Integer.valueOf( morph.tag ) );
            html.append( "<br/><b>Morphing to " ).append( morph.toType ).append( "</b>" );
            if ( label != null )
                html.append( " on " ).append( label );
            html.append( ": " ).append( LarvaProductionTooltipText.range( morph.start, morph.end ) );
        }
        return html.append( "</html>" ).toString();
    }

    /**
     * @return {@code  (a Starport Tech Lab then)} when the research's building was another type than its row is named after (a tech lab
     *         swapped between buildings), else empty
     */
    private static String thenNote( final ResearchIntervals.Result research, final List< ResearchStructure > buildings,
            final ResearchInterval interval ) {
        for ( final ResearchStructure building : buildings )
            if ( building.getTag() == interval.getStructureTag() ) {
                final String then = LarvaProductionLaneModelBuilder.typeName( building.typeAt( interval.getEnd() - 1 ) );
                final String shown = LarvaProductionLaneModelBuilder.typeName( shownType( research, building ) );
                return then.equals( shown ) ? "" : " (a " + then + " then)";
            }
        return "";
    }

    private static List< ResearchInterval > inStartOrder( final List< ResearchInterval > intervals ) {
        final List< ResearchInterval > sorted = new ArrayList<>( intervals );
        Collections.sort( sorted, new Comparator< ResearchInterval >() {
            @Override
            public int compare( final ResearchInterval left, final ResearchInterval right ) {
                final int byStart = Integer.compare( left.getStart(), right.getStart() );
                return byStart != 0 ? byStart : Integer.compare( left.getStructureTag(), right.getStructureTag() );
            }
        } );
        return sorted;
    }

    private static int chronoLoops( final ChronoWindows chrono, final ResearchInterval interval ) {
        return chrono == null ? 0 : chrono.boostedLoops( interval.getStructureTag(), interval.getStart(), interval.getEnd() );
    }

    /**
     * @return the number of each Zerg townhall by tag: by completion, ties by tag, the same as its larva rail ({@link LarvaHatcheryNumbers})
     */
    static Map< Integer, Integer > zergTownhallNumbers( final List< ResearchStructure > structures ) {
        final List< ResearchStructure > townhalls = new ArrayList<>();
        for ( final ResearchStructure structure : structures )
            if ( "Hatchery".equals( structure.familyAt( structure.getStart() ) ) )
                townhalls.add( structure );
        Collections.sort( townhalls, new Comparator< ResearchStructure >() {
            @Override
            public int compare( final ResearchStructure left, final ResearchStructure right ) {
                final int byLoop = Integer.compare( left.getStart(), right.getStart() );
                return byLoop != 0 ? byLoop : Integer.compare( left.getTag(), right.getTag() );
            }
        } );
        final Map< Integer, Integer > numbers = new HashMap<>();
        for ( int i = 0; i < townhalls.size(); i++ )
            numbers.put( Integer.valueOf( townhalls.get( i ).getTag() ), Integer.valueOf( i + 1 ) );
        return numbers;
    }

    /** @return true for a tech lab or a Zerg townhall: structures that do other things than research */
    static boolean listedOnlyWhenResearching( final ResearchStructure building ) {
        final String family = building.familyAt( building.getStart() );
        return family == null || family.endsWith( "TechLab" ) || "Hatchery".equals( family );
    }

    /**
     * @return the type at the end of its last research (a tech lab is named after the building it researched on), else its last type; a
     *         Zerg townhall always by its last type, as its larva rail
     */
    private static String shownType( final ResearchIntervals.Result research, final ResearchStructure building ) {
        if ( "Hatchery".equals( building.familyAt( building.getStart() ) ) )
            return building.getType();
        int last = -1;
        for ( final ResearchInterval interval : research.getIntervals() )
            if ( interval.getStructureTag() == building.getTag() && !interval.isConflict() )
                last = Math.max( last, interval.getEnd() );
        return last < 0 ? building.getType() : building.typeAt( last - 1 );
    }

    private static boolean hasResearch( final ResearchIntervals.Result research, final int tag ) {
        for ( final ResearchInterval interval : research.getIntervals() )
            if ( interval.getStructureTag() == tag && !interval.isConflict() )
                return true;
        return false;
    }

    private static long ms( final int loop ) {
        return LarvaGameClock.loopToMs( loop );
    }
}
