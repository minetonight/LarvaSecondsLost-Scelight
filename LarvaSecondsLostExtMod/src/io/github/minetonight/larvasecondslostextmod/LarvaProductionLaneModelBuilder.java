package io.github.minetonight.larvasecondslostextmod;

import io.github.minetonight.larvasecondslostextmod.LarvaProductionLaneModel.Fill;
import io.github.minetonight.larvasecondslostextmod.LarvaProductionLaneModel.Lane;
import io.github.minetonight.larvasecondslostextmod.LarvaProductionLaneModel.Row;
import io.github.minetonight.larvasecondslostextmod.LarvaProductionLaneModel.RowKind;
import io.github.minetonight.larvasecondslostextmod.LarvaProductionLaneModel.Span;
import io.github.minetonight.larvasecondslostextmod.LarvaProductionLaneModel.Tick;
import io.github.minetonight.larvasecondslostextmod.energy.EnergyTownhall;
import io.github.minetonight.larvasecondslostextmod.energy.PlayerEnergyAnalysis;
import io.github.minetonight.larvasecondslostextmod.energy.TownhallAbility;
import io.github.minetonight.larvasecondslostextmod.energy.TownhallCast;
import io.github.minetonight.larvasecondslostextmod.energy.TownhallEnergyStats;
import io.github.minetonight.larvasecondslostextmod.production.AddonAttachment;
import io.github.minetonight.larvasecondslostextmod.production.ChronoWindows;
import io.github.minetonight.larvasecondslostextmod.production.GroupTimeline;
import io.github.minetonight.larvasecondslostextmod.production.PlayerProductionAnalysis;
import io.github.minetonight.larvasecondslostextmod.production.PlayerSkillMetrics;
import io.github.minetonight.larvasecondslostextmod.production.PlayerStructures;
import io.github.minetonight.larvasecondslostextmod.production.ProductionGroup;
import io.github.minetonight.larvasecondslostextmod.production.ProductionInterval;
import io.github.minetonight.larvasecondslostextmod.production.ProductionIntervalBuilder;
import io.github.minetonight.larvasecondslostextmod.production.ProductionStructureType;
import io.github.minetonight.larvasecondslostextmod.production.StructureLife;
import io.github.minetonight.larvasecondslostextmod.production.StructureSpan;
import io.github.minetonight.larvasecondslostextmod.production.StructureTimeline;
import io.github.minetonight.larvasecondslostextmod.production.TerranProtossPlayerAnalysis;
import io.github.minetonight.larvasecondslostextmod.production.WarpGateCooldown;
import io.github.minetonight.larvasecondslostextmod.production.WarpGateModel;
import io.github.minetonight.larvasecondslostextmod.production.WindowSkillMetrics;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Builds the production section of a Terran or Protoss player (epic 23, 3.8; E23-S15 to S17, S29): townhalls first, each with its
 * energy lane; then one header per production group with its text line and, for the accordion, its buildings, each with one add-on
 * lane (reactor and tech lab in turn: a building has one add-on at a time).
 */
final class LarvaProductionLaneModelBuilder {

    /** Index of the 2 s pause threshold in {@link WindowSkillMetrics#PAUSE_SECONDS} (the P1 pick). */
    private static final int PAUSE_INDEX = 1;

    /** An idle stretch shorter than this is not drawn (S29); it still counts in every number. */
    static final int MIN_DRAWN_IDLE_LOOPS = LarvaGameClock.secondsToLoops( 0.4 );

    private TerranProtossPlayerAnalysis analysis;

    private PlayerStructures structures;

    private PlayerProductionAnalysis production;

    private int end;

    /** @return the section of the player */
    LarvaProductionLaneModel build( final String playerName, final TerranProtossPlayerAnalysis playerAnalysis ) {
        return build( playerName, playerAnalysis, LarvaRater.LEVEL_ONLY );
    }

    /** @return the section of the player, the uptime ranked at the player's level (Epic 27, S13) */
    LarvaProductionLaneModel build( final String playerName, final TerranProtossPlayerAnalysis playerAnalysis, final LarvaRater rater ) {
        analysis = playerAnalysis;
        structures = playerAnalysis.getStructures();
        production = playerAnalysis.getProduction();
        end = playerAnalysis.getEndLoop();
        final List< Row > rows = new ArrayList<>();
        final ProductionGroup townhalls = playerAnalysis.getRace() == LarvaRace.TERRAN ? ProductionGroup.TOWNHALLS : ProductionGroup.NEXUSES;
        final List< StructureLife > townhallLives = structures.getLives( townhalls );
        final String uptimeLine = townhallUptimeLine( playerAnalysis.getRace(), playerAnalysis.getSkillMetrics(),
                LarvaTerranProtossTableViewModels.townhallUptimeRanking( playerAnalysis, rater ) );
        if ( uptimeLine != null )
            rows.add( new Row( RowKind.TEXT, uptimeLine, null, 0, 0 ) );
        for ( int i = 0; i < townhallLives.size(); i++ )
            addTownhall( rows, townhallLives.get( i ), i + 1 );
        for ( final ProductionGroup group : structures.getGroups() )
            if ( !group.isTownhalls() )
                addGroup( rows, group );
        LarvaResearchGroupBuilder.addTo( rows, playerAnalysis.getSkillMetrics() == null ? null : playerAnalysis.getSkillMetrics().getResearch(),
                playerAnalysis.getChrono(), end );
        return new LarvaProductionLaneModel( playerName, playerAnalysis.getRace(), rows );
    }

    /**
     * @return {@code 68 SCVs and 151 army units produced, 456 energy missed}: the T/P player's bold line, as the Zerg player's larva
     *         line (the CC uptime until 6:00 and its pauses are the text line above the townhalls and a milestones column)
     */
    static String overviewLine( final TerranProtossPlayerAnalysis analysis ) {
        int workers = 0;
        int army = 0;
        if ( analysis.getIntervals() != null )
            for ( final ProductionInterval interval : analysis.getIntervals().all() )
                if ( "SCV".equals( interval.getUnitType() ) || "Probe".equals( interval.getUnitType() ) )
                    workers++;
                else
                    army++;
        if ( analysis.getWarpGates() != null )
            army += analysis.getWarpGates().all().size();
        final boolean terran = analysis.getRace() == LarvaRace.TERRAN;
        final StringBuilder line = new StringBuilder();
        line.append( workers ).append( terran ? workers == 1 ? " SCV" : " SCVs" : workers == 1 ? " probe" : " probes" );
        line.append( " and " ).append( army ).append( army == 1 ? " army unit produced" : " army units produced" );
        if ( analysis.getEnergy() != null && !analysis.getEnergy().getTownhalls().isEmpty() )
            line.append( ", " ).append( Math.round( analysis.getEnergy().energyMissedIn( 0, analysis.getEndLoop() ) ) ).append( " energy missed" );
        line.append( LarvaStartingWorkers.overviewSuffix( analysis.getStartingWorkers() ) ); // Epic 27, OQ-2
        return line.toString();
    }

    /**
     * @param ranking the uptime's rank, or null / {@code n/a} for none
     * @return {@code CC uptime until 6:00: 93% (▲ like Diamond) · 3 pauses} (P1, 3.8), or null for a game that did not reach 6:00
     */
    static String townhallUptimeLine( final LarvaRace race, final PlayerSkillMetrics skill, final LarvaRanking ranking ) {
        final WindowSkillMetrics window = skill == null ? null : skill.getWindow( PlayerSkillMetrics.TO6MIN );
        if ( window == null || window.getUptime().getWorkerUptime() == null )
            return null;
        final int pauses = window.getPauseCount( PAUSE_INDEX );
        final boolean ranked = ranking != null && !LarvaStatFormat.NOT_AVAILABLE.equals( ranking.getText() );
        return ( race == LarvaRace.TERRAN ? "CC" : "Nexus" ) + " uptime until 6:00: " + percent( window.getUptime().getWorkerUptime().doubleValue() )
                + ( ranked ? " (" + ranking.getText() + ")" : "" ) + " · " + pauses + ( pauses == 1 ? " pause" : " pauses" );
    }

    private void addTownhall( final List< Row > rows, final StructureLife life, final int number ) {
        final StructureTimeline timeline = production.getTimeline( life.getTag(), ProductionInterval.MAIN_SLOT );
        final String workers = analysis.getRace() == LarvaRace.TERRAN ? "SCVs" : "Probes";
        final Row row = new Row( RowKind.TOWNHALL, structureName( life ) + " " + number + uptimeSuffix( timeline, life, workers + " " ), null,
                ms( life.getStart() ), ms( life.getEnd() ) );
        addStates( row.rail, life, timeline, true );
        addUnits( row.rail, life.getTag(), ProductionInterval.MAIN_SLOT );
        addChrono( row.rail, life.getTag(), structureName( life ) + " " + number );
        final PlayerEnergyAnalysis energy = analysis.getEnergy();
        final EnergyTownhall energyTownhall = energy == null ? null : energy.getTownhall( life.getTag() );
        if ( energyTownhall != null )
            addEnergyLane( row, energy, energyTownhall );
        nameTooltips( row, structureName( life ) + " " + number );
        rows.add( row );
    }

    private void addEnergyLane( final Row row, final PlayerEnergyAnalysis energy, final EnergyTownhall townhall ) {
        final int knownUntil = Math.min( townhall.getEnd(), energy.getCastsKnownUntilLoop() );
        final TownhallEnergyStats stats = TownhallEnergyStats.of( townhall, 0, townhall.getEnd(), knownUntil );
        final Map< TownhallAbility, Integer > casts = new EnumMap<>( TownhallAbility.class );
        for ( final TownhallAbility ability : TownhallAbility.values() )
            if ( ability.getRace() == townhall.getRace() )
                casts.put( ability, Integer.valueOf( stats.getCasts( ability ) ) );
        row.detail = LarvaEnergyTooltipText.label( casts, stats.getEnergyMissed() );
        row.shortDetail = LarvaEnergyTooltipText.shortLabel( stats.getCastCount(), stats.getEnergyMissed() );
        final Lane lane = new Lane( ms( townhall.getTimeline().getStartLoop() ), ms( townhall.getEnd() ) );
        final double perLoop = townhall.getTimeline().getPerLoop();
        final List< Span > zones = new ArrayList<>();
        for ( final int[] zone : stats.getYellow() )
            zones.add( new Span( Fill.ENERGY_READY, ms( zone[ 0 ] ), ms( zone[ 1 ] ), LarvaEnergyTooltipText.ready( zone[ 0 ], zone[ 1 ] ) ) );
        for ( final int[] zone : stats.getRed() )
            zones.add( new Span( Fill.ENERGY_CAPPED, ms( zone[ 0 ] ), ms( zone[ 1 ] ),
                    LarvaEnergyTooltipText.capped( zone[ 0 ], zone[ 1 ], ( zone[ 1 ] - zone[ 0 ] ) * perLoop ) ) );
        if ( knownUntil < townhall.getEnd() )
            zones.add( new Span( Fill.HOVER_ONLY, ms( knownUntil ), ms( townhall.getEnd() ), LarvaEnergyTooltipText.unknown( knownUntil ) ) );
        lane.windows.addAll( inStartOrder( zones ) );
        for ( final TownhallCast cast : townhall.getCasts() )
            lane.ticks.add( new Tick( cast.getAbility(), ms( cast.getLoop() ), LarvaEnergyTooltipText.cast( cast, targetName( cast ) ) ) );
        row.lane = lane;
    }

    private String targetName( final TownhallCast cast ) {
        if ( cast.getAbility() == TownhallAbility.SUPPLY_DROP )
            return "a supply depot";
        if ( cast.getTargetTag() == null )
            return null;
        final StructureLife target = structures.getLife( cast.getTargetTag().intValue() );
        return target == null ? null : "the " + typeName( target.typeAt( cast.getLoop() ) );
    }

    private void addGroup( final List< Row > rows, final ProductionGroup group ) {
        final List< StructureLife > lives = structures.getLives( group );
        if ( lives.isEmpty() )
            return;
        final GroupTimeline bar = production.getGroups().get( group );
        int first = Integer.MAX_VALUE;
        for ( final StructureLife life : lives )
            first = Math.min( first, life.getStart() );
        final Row header = new Row( RowKind.GROUP, headerLabel( group, lives ), group.name(), ms( first ), ms( end ) );
        header.detail = groupTextLine( group, bar );
        if ( bar != null ) {
            final List< Span > windows = new ArrayList<>();
            for ( final int[] span : bar.getBusySpans() )
                windows.add( new Span( Fill.PRODUCING, ms( span[ 0 ] ), ms( span[ 1 ] ), LarvaProductionTooltipText.groupBusy( group, span[ 0 ], span[ 1 ] ) ) );
            for ( final int[] span : bar.getAllIdleSpans() )
                if ( span[ 1 ] - span[ 0 ] >= MIN_DRAWN_IDLE_LOOPS )
                    windows.add( new Span( Fill.IDLE, ms( span[ 0 ] ), ms( span[ 1 ] ), LarvaProductionTooltipText.groupIdle( group, span[ 0 ], span[ 1 ] ) ) );
            header.rail.windows.addAll( inStartOrder( windows ) );
        }
        rows.add( header );
        for ( int i = 0; i < lives.size(); i++ )
            addBuilding( rows, group, lives.get( i ), i + 1 );
        addGroupChrono( rows, header );
    }

    /** The boosts of a group's buildings, also on its rail: the painter shows them there while the group is collapsed. */
    static void addGroupChrono( final List< Row > rows, final Row header ) {
        final List< Span > all = new ArrayList<>();
        for ( final Row row : rows )
            if ( row.kind == RowKind.BUILDING && header.groupKey.equals( row.groupKey ) )
                all.addAll( row.rail.chrono );
        header.rail.chrono.addAll( inStartOrder( all ) );
    }

    /** @return {@code Barracks ×5 (2 reactors, 2 tech labs)} */
    private String headerLabel( final ProductionGroup group, final List< StructureLife > lives ) {
        final Set< Integer > buildingTags = new HashSet<>();
        for ( final StructureLife life : lives )
            buildingTags.add( Integer.valueOf( life.getTag() ) );
        final Set< Integer > reactors = new HashSet<>();
        final Set< Integer > techLabs = new HashSet<>();
        for ( final AddonAttachment attachment : structures.getAttachments() )
            if ( buildingTags.contains( Integer.valueOf( attachment.getBuildingTag() ) ) )
                ( attachment.isReactor() ? reactors : techLabs ).add( Integer.valueOf( attachment.getAddonTag() ) );
        final StringBuilder label = new StringBuilder( group.getLabel() ).append( " ×" ).append( lives.size() );
        if ( !reactors.isEmpty() || !techLabs.isEmpty() ) {
            label.append( " (" );
            if ( !reactors.isEmpty() )
                label.append( reactors.size() ).append( reactors.size() == 1 ? " reactor" : " reactors" );
            if ( !techLabs.isEmpty() )
                label.append( reactors.isEmpty() ? "" : ", " ).append( techLabs.size() ).append( techLabs.size() == 1 ? " tech lab" : " tech labs" );
            label.append( ')' );
        }
        return label.toString();
    }

    /** @return {@code uptime 74% · reactor slots 58% · all idle 1:12} */
    private String groupTextLine( final ProductionGroup group, final GroupTimeline bar ) {
        long busy = 0;
        long available = 0;
        long reactorBusy = 0;
        long reactorAvailable = 0;
        for ( final StructureTimeline timeline : production.getTimelines() ) {
            if ( timeline.getGroup() != group )
                continue;
            busy += timeline.busyLoopsIn( 0, end );
            available += timeline.availableLoopsIn( 0, end );
            if ( timeline.getSlot() == ProductionInterval.REACTOR_SLOT ) {
                reactorBusy += timeline.busyLoopsIn( 0, end );
                reactorAvailable += timeline.availableLoopsIn( 0, end );
            }
        }
        final List< String > parts = new ArrayList<>();
        if ( available > 0 )
            parts.add( "uptime " + percent( (double) busy / available ) );
        if ( reactorAvailable > 0 )
            parts.add( "reactor slots " + percent( (double) reactorBusy / reactorAvailable ) );
        if ( bar != null )
            parts.add( "all idle " + LarvaSupplyTooltipText.duration( (int) bar.allIdleLoopsIn( 0, end ) ) );
        final StringBuilder text = new StringBuilder();
        for ( final String part : parts )
            text.append( text.length() == 0 ? "" : " · " ).append( part );
        return text.toString();
    }

    private void addBuilding( final List< Row > rows, final ProductionGroup group, final StructureLife life, final int number ) {
        final StructureTimeline main = production.getTimeline( life.getTag(), ProductionInterval.MAIN_SLOT );
        final Row row = new Row( RowKind.BUILDING, structureName( life ) + " " + number + uptimeSuffix( main, life, "" ), group.name(),
                ms( life.getStart() ), ms( life.getEnd() ) );
        addStates( row.rail, life, main, false );
        addUnits( row.rail, life.getTag(), ProductionInterval.MAIN_SLOT );
        addWarpIns( row.rail, life.getTag() );
        addChrono( row.rail, life.getTag(), structureName( life ) + " " + number );
        addAddonLane( row, life );
        nameTooltips( row, structureName( life ) + " " + number );
        rows.add( row );
    }

    /**
     * Every tooltip of a building's or townhall's own row starts with the building's name and number on a line of its own (maintainer
     * 2026-12-17: a late robotics facility sits far right of its label, so the tooltip must say which one it is): {@code Robotics Facility 2},
     * then {@code Idle} or the unit. The chrono stripes name their building already. Call it when the row is complete.
     */
    static void nameTooltips( final Row row, final String name ) {
        nameTooltips( row.rail, name );
        if ( row.lane != null )
            nameTooltips( row.lane, name );
    }

    private static void nameTooltips( final Lane lane, final String name ) {
        for ( final List< Span > spans : java.util.Arrays.asList( lane.windows, lane.tracks, lane.losses ) )
            for ( int i = 0; i < spans.size(); i++ ) {
                final Span span = spans.get( i );
                if ( span.tooltip != null )
                    spans.set( i, new Span( span.fill, span.startMs, span.endMs, named( name, span.tooltip ) ) );
            }
        for ( int i = 0; i < lane.ticks.size(); i++ ) {
            final Tick tick = lane.ticks.get( i );
            if ( tick.tooltip != null )
                lane.ticks.set( i, new Tick( tick.ability, tick.ms, named( name, tick.tooltip ) ) );
        }
    }

    /** @return the tooltip with {@code <b>name</b>} on its first line */
    static String named( final String name, final String tooltip ) {
        final String head = "<html><b>" + name + "</b><br/>";
        if ( tooltip.startsWith( head ) )
            return tooltip;
        return tooltip.startsWith( "<html>" ) ? head + tooltip.substring( "<html>".length() ) : head + tooltip + "</html>";
    }

    /**
     * The building's add-on lane: a piece of track per add-on attached, from its finish to its detach; the reactor slot's units and idle
     * time on a reactor's piece, the gray of a tech lab on a tech lab's piece. One lane, since a building has one add-on at a time.
     */
    private void addAddonLane( final Row row, final StructureLife life ) {
        final List< AddonAttachment > attachments = new ArrayList<>();
        for ( final AddonAttachment attachment : structures.getAttachments() )
            if ( attachment.getBuildingTag() == life.getTag() && attachment.getEnd() > attachment.getReadyLoop() )
                attachments.add( attachment );
        if ( attachments.isEmpty() )
            return;
        int first = Integer.MAX_VALUE;
        int last = Integer.MIN_VALUE;
        boolean reactor = false;
        boolean techLab = false;
        for ( final AddonAttachment attachment : attachments ) {
            first = Math.min( first, attachment.getReadyLoop() );
            last = Math.max( last, attachment.getEnd() );
        }
        final Lane lane = new Lane( ms( first ), ms( last ) );
        final List< Span > windows = new ArrayList<>();
        for ( final AddonAttachment attachment : attachments ) {
            lane.tracks.add( new Span( Fill.HOVER_ONLY, ms( attachment.getReadyLoop() ), ms( attachment.getEnd() ), null ) );
            if ( attachment.isReactor() )
                reactor = true;
            else {
                techLab = true;
                windows.add( new Span( Fill.TECH_LAB, ms( attachment.getReadyLoop() ), ms( attachment.getEnd() ),
                        LarvaProductionTooltipText.techLab( attachment.getReadyLoop(), attachment.getEnd() ) ) );
            }
            if ( attachment.getEndReason() == AddonAttachment.EndReason.ADDON_DIED )
                lane.losses.add( new Span( Fill.HOVER_ONLY, ms( attachment.getEnd() ), ms( attachment.getEnd() ),
                        LarvaProductionTooltipText.addonLost( attachment.isReactor() ? "Reactor" : "Tech Lab", attachment.getEnd() ) ) );
        }
        final List< Span > pieces = inStartOrder( lane.tracks );
        lane.tracks.clear();
        lane.tracks.addAll( pieces );
        final StructureTimeline reactorSlot = production.getTimeline( life.getTag(), ProductionInterval.REACTOR_SLOT );
        final Lane slot = new Lane( 0, 0 );
        addStates( slot, life, reactorSlot, false );
        addUnits( slot, life.getTag(), ProductionInterval.REACTOR_SLOT );
        windows.addAll( slot.windows );
        lane.windows.addAll( inStartOrder( windows ) );
        row.lane = lane;
        final List< String > names = new ArrayList<>();
        final AddonAttachment firstAttached = Collections.min( attachments, new java.util.Comparator< AddonAttachment >() {
            @Override
            public int compare( final AddonAttachment a, final AddonAttachment b ) {
                return Integer.compare( a.getReadyLoop(), b.getReadyLoop() );
            }
        } );
        final String reactorName = "Reactor" + uptimeSuffix( reactorSlot, null, "" ).replace( " · ", " " );
        if ( reactor && ( firstAttached.isReactor() || !techLab ) )
            names.add( reactorName );
        if ( techLab )
            names.add( "Tech Lab" );
        if ( reactor && !firstAttached.isReactor() && techLab )
            names.add( reactorName );
        row.detail = "+ " + ( names.size() == 1 ? names.get( 0 ) : names.get( 0 ) + ", " + names.get( 1 ) );
    }

    /**
     * Adds the slot's states but producing (the units are the windows there): busy-other, idle (not under
     * {@link #MIN_DRAWN_IDLE_LOOPS}), lifted; maxed as a hover area only. Then the windows are sorted by their start.
     */
    private void addStates( final Lane lane, final StructureLife life, final StructureTimeline timeline, final boolean townhall ) {
        if ( timeline == null )
            return;
        for ( final StructureTimeline.Span span : timeline.getSpans() ) {
            final int from = span.getStart();
            final int to = span.getEnd();
            switch ( span.getState() ) {
                case PRODUCING :
                    break;
                case BUSY_OTHER :
                    lane.windows.add( new Span( Fill.BUSY_OTHER, ms( from ), ms( to ), busyOtherTooltip( life, from, to ) ) );
                    break;
                case IDLE :
                    if ( to - from >= MIN_DRAWN_IDLE_LOOPS )
                        lane.windows.add( new Span( Fill.IDLE, ms( from ), ms( to ), LarvaProductionTooltipText.idle( from, to, townhall ) ) );
                    break;
                case FLYING :
                    lane.windows.add( new Span( Fill.FLYING, ms( from ), ms( to ), LarvaProductionTooltipText.flying( from, to ) ) );
                    break;
                case NOT_AVAILABLE :
                default :
                    lane.windows.add( new Span( Fill.HOVER_ONLY, ms( from ), ms( to ), LarvaProductionTooltipText.maxed( from, to ) ) );
            }
        }
    }

    /** @return the windows sorted by start; at the same start a hover-only window first, so a painted one wins the hover */
    static List< Span > inStartOrder( final List< Span > windows ) {
        final List< Span > sorted = new ArrayList<>( windows );
        Collections.sort( sorted, new java.util.Comparator< Span >() {
            @Override
            public int compare( final Span a, final Span b ) {
                final int byStart = Long.compare( a.startMs, b.startMs );
                if ( byStart != 0 )
                    return byStart;
                return Boolean.compare( a.fill != Fill.HOVER_ONLY, b.fill != Fill.HOVER_ONLY );
            }
        } );
        return sorted;
    }

    private String busyOtherTooltip( final StructureLife life, final int from, final int to ) {
        for ( final StructureSpan span : life.getSpans() )
            if ( span.getKind() != StructureSpan.Kind.FLYING && span.getStart() < to && from < span.getEnd() ) {
                final String addon = span.getKind() == StructureSpan.Kind.BUILDING_ADDON ? addonBuiltAt( life.getTag(), span.getStart() ) : null;
                return LarvaProductionTooltipText.busyOther( span.getKind(), typeName( life.typeAt( span.getEnd() ) ), addon, from, to );
            }
        return LarvaProductionTooltipText.busyOther( StructureSpan.Kind.MORPHING, typeName( life.typeAt( to ) ), null, from, to );
    }

    private String addonBuiltAt( final int buildingTag, final int loop ) {
        for ( final AddonAttachment attachment : structures.getAttachments() )
            if ( attachment.getBuildingTag() == buildingTag && Math.abs( attachment.getStart() - loop ) <= 1 )
                return attachment.isReactor() ? "Reactor" : "Tech Lab";
        return null;
    }

    private void addUnits( final Lane lane, final int structureTag, final int slot ) {
        final ProductionIntervalBuilder.Result intervals = analysis.getIntervals();
        if ( intervals == null )
            return;
        for ( final ProductionInterval interval : intervals.of( structureTag ) )
            if ( interval.getSlot() == slot )
                lane.windows.add( new Span( Fill.PRODUCING, ms( interval.getStart() ), ms( interval.getEnd() ), LarvaProductionTooltipText.unit(
                        typeName( interval.getUnitType() ), interval.getStart(), interval.getEnd(), interval.getChronoLoops(), interval.isConflict() ) ) );
        final List< Span > sorted = inStartOrder( lane.windows );
        lane.windows.clear();
        lane.windows.addAll( sorted );
    }

    private void addWarpIns( final Lane lane, final int warpGateTag ) {
        final WarpGateModel.Result warpGates = analysis.getWarpGates();
        if ( warpGates == null )
            return;
        for ( final WarpGateCooldown cooldown : warpGates.of( warpGateTag ) )
            lane.windows.add( new Span( Fill.PRODUCING, ms( cooldown.getStart() ), ms( cooldown.getEnd() ), LarvaProductionTooltipText.warpIn(
                    typeName( cooldown.getUnitType() ), cooldown.getStart(), cooldown.getEnd(), cooldown.getChronoLoops(), cooldown.isFromSelection() ) ) );
        final List< Span > sorted = inStartOrder( lane.windows );
        lane.windows.clear();
        lane.windows.addAll( sorted );
    }

    /**
     * One stripe per chrono cast on the building (maintainer 2026-12-16: the casts counted and the stripes seen match): from the cast to
     * the boost's end, or to the next cast on the building, which restarted the boost; the painter leaves a pixel between them.
     */
    private void addChrono( final Lane lane, final int structureTag, final String targetName ) {
        addChrono( lane, analysis.getChrono(), structureTag, targetName );
    }

    /** One stripe per chrono cast on the structure: to the next cast on it (which restarts the boost) or to the boost's end. */
    static void addChrono( final Lane lane, final ChronoWindows chrono, final int structureTag, final String targetName ) {
        if ( chrono == null )
            return;
        for ( final int[] window : chrono.windowsOf( structureTag ) ) {
            List< Integer > casts = chrono.castsWithin( structureTag, window[ 0 ], window[ 1 ] );
            if ( casts.isEmpty() )
                casts = Collections.singletonList( Integer.valueOf( window[ 0 ] ) );
            for ( int i = 0; i < casts.size(); i++ ) {
                final int start = casts.get( i ).intValue();
                final boolean restarted = i + 1 < casts.size();
                final int stop = restarted ? casts.get( i + 1 ).intValue() : window[ 1 ];
                if ( stop > start )
                    lane.chrono.add( new Span( Fill.HOVER_ONLY, ms( start ), ms( stop ), LarvaProductionTooltipText.chrono( targetName, start, stop, restarted ) ) );
            }
        }
    }

    /** @return {@code  · 81%}, {@code  · SCVs 88%}; empty without an available loop */
    private String uptimeSuffix( final StructureTimeline timeline, final StructureLife life, final String prefix ) {
        if ( timeline == null )
            return "";
        final int from = life == null ? 0 : life.getStart();
        final int to = life == null ? end : life.getEnd();
        final long available = timeline.availableLoopsIn( from, to );
        return available <= 0 ? "" : " · " + prefix + percent( (double) timeline.busyLoopsIn( from, to ) / available );
    }

    private String structureName( final StructureLife life ) {
        return typeName( ProductionStructureType.groundTypeOf( life.typeAt( Math.max( life.getStart(), life.getEnd() - 1 ) ) ) );
    }

    /** @return {@code Orbital Command} for {@code OrbitalCommand}, {@code Viking} for {@code VikingFighter} */
    static String typeName( final String type ) {
        if ( type == null )
            return "unknown";
        final String base = type.endsWith( "Fighter" ) || type.endsWith( "Assault" ) ? type.substring( 0, type.length() - 7 )
                : type.endsWith( "AG" ) || type.endsWith( "AA" ) ? type.substring( 0, type.length() - 2 ) : type;
        final StringBuilder name = new StringBuilder();
        for ( int i = 0; i < base.length(); i++ ) {
            final char c = base.charAt( i );
            if ( i > 0 && Character.isUpperCase( c ) && Character.isLowerCase( base.charAt( i - 1 ) ) )
                name.append( ' ' );
            name.append( c );
        }
        return name.toString();
    }

    static String percent( final double share ) {
        return String.format( Locale.ROOT, "%d%%", Long.valueOf( Math.round( share * 100d ) ) );
    }

    private static long ms( final int loop ) {
        return LarvaGameClock.loopToMs( loop );
    }
}
