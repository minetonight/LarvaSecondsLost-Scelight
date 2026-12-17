package io.github.minetonight.larvasecondslostextmod.production;

import io.github.minetonight.larvasecondslostextmod.production.AddonAttachment.EndReason;
import io.github.minetonight.larvasecondslostextmod.production.AddonAttachment.Pairing;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Pairs Terran add-ons with their buildings over time (epic 23, 3.3 and F-12).
 *
 * <ul>
 * <li>An add-on's {@code UnitInit} is built by the building 3 cells to its left, else by the nearest free building of its host type.</li>
 * <li>A building's lift or death ends its attachment; so does the add-on's death.</li>
 * <li>A detached add-on that turns attached again ({@code Reactor → BarracksReactor}) 0 or 1 loop after a landing belongs to that
 * building; several landings in the window are told apart by the landing point; without a landing, the nearest free building.</li>
 * </ul>
 */
final class AddonAttachmentResolver {

    /** The attachments and the add-ons no building could take. */
    static final class Result {

        private final List< AddonAttachment > attachments;

        private final int unpairedCount;

        Result( final List< AddonAttachment > attachments, final int unpairedCount ) {
            this.attachments = attachments;
            this.unpairedCount = unpairedCount;
        }

        List< AddonAttachment > getAttachments() {
            return attachments;
        }

        int getUnpairedCount() {
            return unpairedCount;
        }
    }

    /** Distance of a building whose position is unknown: any known position is nearer. */
    private static final int UNKNOWN_DISTANCE = 1_000_000;

    /** An add-on attaches 0 or 1 loop after its building lands (F-12). */
    private static final int LANDING_WINDOW_LOOPS = 1;

    private enum EventKind {
        // Building events come first in a loop, so a lift or landing is known when the add-on's type change of the same loop comes.
        LIFT, LAND, BUILDING_DIED, ADDON_INIT, ADDON_DONE, ADDON_CHANGE, ADDON_DIED
    }

    private static final class Event {

        final int loop;

        final EventKind kind;

        final int sequence;

        final StructureLife life;

        final StructureEventCollector.Record addon;

        final String type;

        Event( final int loop, final EventKind kind, final int sequence, final StructureLife life, final StructureEventCollector.Record addon,
                final String type ) {
            this.loop = loop;
            this.kind = kind;
            this.sequence = sequence;
            this.life = life;
            this.addon = addon;
            this.type = type;
        }
    }

    private static final Comparator< Event > EVENT_ORDER = new Comparator< Event >() {
        @Override
        public int compare( final Event a, final Event b ) {
            if ( a.loop != b.loop )
                return Integer.compare( a.loop, b.loop );
            if ( a.kind != b.kind )
                return a.kind.compareTo( b.kind );
            return Integer.compare( a.sequence, b.sequence );
        }
    };

    /** An attachment that has not ended yet. */
    private static final class Open {

        final StructureEventCollector.Record addon;

        final StructureLife life;

        final Pairing pairing;

        final int start;

        boolean constructing;

        Open( final StructureEventCollector.Record addon, final StructureLife life, final Pairing pairing, final int start ) {
            this.addon = addon;
            this.life = life;
            this.pairing = pairing;
            this.start = start;
            this.constructing = pairing == Pairing.BUILT;
        }
    }

    private final List< StructureLife > lives;

    private final Map< Integer, Open > openByBuilding = new HashMap<>();

    private final Map< Integer, Open > openByAddon = new HashMap<>();

    /** {loop, index into lives} of each landing. */
    private final List< int[] > landings = new ArrayList<>();

    private final List< AddonAttachment > attachments = new ArrayList<>();

    private int unpairedCount;

    private AddonAttachmentResolver( final List< StructureLife > lives ) {
        this.lives = lives;
    }

    /**
     * Adds a {@link StructureSpan.Kind#BUILDING_ADDON} span to each building that builds an add-on.
     *
     * @param lives the player's structure lives
     * @param addons the player's add-on records
     * @param endLoop the player's leave or the replay end
     */
    static Result resolve( final List< StructureLife > lives, final List< StructureEventCollector.Record > addons, final int endLoop ) {
        final AddonAttachmentResolver resolver = new AddonAttachmentResolver( lives );
        for ( final Event event : events( lives, addons, endLoop ) )
            resolver.on( event );
        for ( final Open open : new ArrayList<>( resolver.openByAddon.values() ) )
            resolver.close( open, open.life.getEnd(), open.life.getEndReason() == StructureLife.EndReason.DIED ? EndReason.BUILDING_DIED : EndReason.END );
        Collections.sort( resolver.attachments, new Comparator< AddonAttachment >() {
            @Override
            public int compare( final AddonAttachment a, final AddonAttachment b ) {
                return a.getStart() != b.getStart() ? Integer.compare( a.getStart(), b.getStart() ) : Integer.compare( a.getAddonTag(), b.getAddonTag() );
            }
        } );
        return new Result( Collections.unmodifiableList( resolver.attachments ), resolver.unpairedCount );
    }

    private static List< Event > events( final List< StructureLife > lives, final List< StructureEventCollector.Record > addons, final int endLoop ) {
        final List< Event > events = new ArrayList<>();
        int sequence = 0;
        for ( final StructureLife life : lives ) {
            String type = life.getStartType();
            for ( final Integer loop : life.getTypeChangeLoops() ) {
                final String next = life.typeAt( loop.intValue() );
                if ( !ProductionStructureType.isFlying( type ) && ProductionStructureType.isFlying( next ) )
                    events.add( new Event( loop.intValue(), EventKind.LIFT, sequence++, life, null, next ) );
                else if ( ProductionStructureType.isFlying( type ) && !ProductionStructureType.isFlying( next ) )
                    events.add( new Event( loop.intValue(), EventKind.LAND, sequence++, life, null, next ) );
                type = next;
            }
            if ( life.getEndReason() == StructureLife.EndReason.DIED )
                events.add( new Event( life.getEnd(), EventKind.BUILDING_DIED, sequence++, life, null, null ) );
        }
        for ( final StructureEventCollector.Record addon : addons ) {
            if ( addon.startLoop >= endLoop )
                continue;
            events.add( new Event( addon.startLoop, EventKind.ADDON_INIT, sequence++, null, addon, addon.initType ) );
            if ( addon.doneLoop >= 0 && addon.doneLoop < endLoop )
                events.add( new Event( addon.doneLoop, EventKind.ADDON_DONE, sequence++, null, addon, null ) );
            for ( int i = 0; i < addon.changeLoops.size(); i++ )
                if ( addon.changeLoops.get( i ).intValue() < endLoop )
                    events.add( new Event( addon.changeLoops.get( i ).intValue(), EventKind.ADDON_CHANGE, sequence++, null, addon, addon.changeTypes.get( i ) ) );
            if ( addon.diedLoop >= 0 && addon.diedLoop < endLoop )
                events.add( new Event( addon.diedLoop, EventKind.ADDON_DIED, sequence++, null, addon, null ) );
        }
        Collections.sort( events, EVENT_ORDER );
        return events;
    }

    private void on( final Event event ) {
        switch ( event.kind ) {
            case LIFT :
                closeBuilding( event.life, event.loop, EndReason.BUILDING_LIFTED );
                break;
            case BUILDING_DIED :
                closeBuilding( event.life, event.loop, EndReason.BUILDING_DIED );
                break;
            case LAND :
                landings.add( new int[] { event.loop, lives.indexOf( event.life ) } );
                break;
            case ADDON_INIT :
                onAddonInit( event );
                break;
            case ADDON_DONE :
                onAddonDone( event );
                break;
            case ADDON_CHANGE :
                onAddonChange( event );
                break;
            default :
                final Open open = openByAddon.get( Integer.valueOf( event.addon.tag ) );
                if ( open != null )
                    close( open, event.loop, EndReason.ADDON_DIED );
                break;
        }
    }

    private void onAddonInit( final Event event ) {
        final String host = ProductionStructureType.addonHostOf( event.type );
        if ( host == null )
            return;
        final StructureLife building = nearestFree( freeLanded( host, event.loop ), event.addon, event.loop );
        if ( building == null ) {
            unpairedCount++;
            return;
        }
        building.learnPosition( event.loop, event.addon.x - ProductionStructureType.ADDON_OFFSET_X, event.addon.y );
        open( new Open( event.addon, building, Pairing.BUILT, event.loop ) );
    }

    private void onAddonDone( final Event event ) {
        final Open open = openByAddon.get( Integer.valueOf( event.addon.tag ) );
        if ( open != null && open.constructing ) {
            open.life.addSpan( new StructureSpan( StructureSpan.Kind.BUILDING_ADDON, open.start, event.loop ) );
            open.constructing = false;
        }
    }

    private void onAddonChange( final Event event ) {
        final Open current = openByAddon.get( Integer.valueOf( event.addon.tag ) );
        if ( current != null )
            close( current, event.loop, EndReason.DETACHED );
        final String host = ProductionStructureType.addonHostOf( event.type );
        if ( host == null )
            return;
        // Every landing of the host type in the window decides between the pairings; only free buildings can take the add-on.
        int landedCount = 0;
        final List< StructureLife > landed = new ArrayList<>();
        for ( final int[] landing : landings ) {
            final StructureLife life = lives.get( landing[ 1 ] );
            if ( landing[ 0 ] < event.loop - LANDING_WINDOW_LOOPS || landing[ 0 ] > event.loop || !host.equals( life.typeAt( event.loop ) ) )
                continue;
            landedCount++;
            if ( isFreeLanded( life, host, event.loop ) && !landed.contains( life ) )
                landed.add( life );
        }
        if ( landedCount == 1 && landed.size() == 1 ) {
            open( new Open( event.addon, landed.get( 0 ), Pairing.TYPE_CHANGE, landingLoopOf( landed.get( 0 ), event.loop ) ) );
            return;
        }
        if ( !landed.isEmpty() ) {
            final StructureLife building = nearestFree( landed, event.addon, event.loop );
            open( new Open( event.addon, building, Pairing.POSITION, landingLoopOf( building, event.loop ) ) );
            return;
        }
        final StructureLife building = nearestFree( freeLanded( host, event.loop ), event.addon, event.loop );
        if ( building == null )
            unpairedCount++;
        else
            open( new Open( event.addon, building, Pairing.POSITION_ONLY, event.loop ) );
    }

    private int landingLoopOf( final StructureLife life, final int addonChangeLoop ) {
        int result = addonChangeLoop;
        for ( final int[] landing : landings )
            if ( lives.get( landing[ 1 ] ) == life && landing[ 0 ] >= addonChangeLoop - LANDING_WINDOW_LOOPS && landing[ 0 ] <= addonChangeLoop )
                result = Math.min( result, landing[ 0 ] );
        return result;
    }

    private List< StructureLife > freeLanded( final String host, final int loop ) {
        final List< StructureLife > result = new ArrayList<>();
        for ( final StructureLife life : lives )
            if ( isFreeLanded( life, host, loop ) )
                result.add( life );
        return result;
    }

    private boolean isFreeLanded( final StructureLife life, final String host, final int loop ) {
        return life.isAliveAt( loop ) && host.equals( life.typeAt( loop ) ) && !openByBuilding.containsKey( Integer.valueOf( life.getTag() ) );
    }

    /**
     * @return the candidate whose position is nearest to 3 cells left of the add-on, then the earliest finished; null for none. A building
     *         that just landed without a land command (a land-and-build order) counts as one cell away: only an exact match beats it.
     */
    private StructureLife nearestFree( final List< StructureLife > candidates, final StructureEventCollector.Record addon, final int loop ) {
        StructureLife best = null;
        int bestDistance = Integer.MAX_VALUE;
        for ( final StructureLife life : candidates ) {
            final int[] position = life.positionAt( loop );
            final int distance = position == null ? ( landedWithin( life, loop ) ? 1 : UNKNOWN_DISTANCE )
                    : Math.abs( position[ 0 ] - ( addon.x - ProductionStructureType.ADDON_OFFSET_X ) ) + Math.abs( position[ 1 ] - addon.y );
            if ( distance < bestDistance ) {
                best = life;
                bestDistance = distance;
            }
        }
        return best;
    }

    private boolean landedWithin( final StructureLife life, final int loop ) {
        for ( final int[] landing : landings )
            if ( lives.get( landing[ 1 ] ) == life && landing[ 0 ] >= loop - LANDING_WINDOW_LOOPS && landing[ 0 ] <= loop )
                return true;
        return false;
    }

    private void open( final Open open ) {
        openByAddon.put( Integer.valueOf( open.addon.tag ), open );
        openByBuilding.put( Integer.valueOf( open.life.getTag() ), open );
    }

    private void closeBuilding( final StructureLife life, final int loop, final EndReason reason ) {
        final Open open = openByBuilding.get( Integer.valueOf( life.getTag() ) );
        if ( open != null )
            close( open, loop, reason );
    }

    private void close( final Open open, final int loop, final EndReason reason ) {
        openByAddon.remove( Integer.valueOf( open.addon.tag ) );
        openByBuilding.remove( Integer.valueOf( open.life.getTag() ) );
        if ( open.constructing && loop > open.start )
            open.life.addSpan( new StructureSpan( StructureSpan.Kind.BUILDING_ADDON, open.start, loop ) );
        final int done = open.addon.doneLoop;
        final int ready = done >= 0 && done < loop ? Math.max( open.start, done ) : loop;
        attachments.add( new AddonAttachment( open.addon.tag, open.life.getTag(), ProductionStructureType.addonKindOf( open.addon.initType ), open.pairing,
                open.start, ready, loop, reason ) );
    }
}
