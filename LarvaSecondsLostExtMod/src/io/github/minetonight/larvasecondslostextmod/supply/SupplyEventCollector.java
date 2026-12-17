package io.github.minetonight.larvasecondslostextmod.supply;

import hu.scelightapi.sc2.rep.model.IEvent;
import hu.scelightapi.sc2.rep.model.trackerevents.IPlayerStatsEvent;
import hu.scelightapi.sc2.rep.model.trackerevents.ITrackerEvents;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * One pass over the tracker events: per player what {@link PlayerSupplyEvents} holds, the town halls of all players, and every
 * death as {loop, tag} for the command stream (Epic 21, S01). Facts: {@code knowhow/replay-tracker-facts.md}, epic F-1.
 */
public final class SupplyEventCollector {

    /** The collected events. */
    public static final class Result {

        private final Map< Integer, PlayerSupplyEvents > eventsByPlayerId;

        private final List< TownHall > townHalls;

        private final List< int[] > deaths;

        private final List< Integer > zergPlayerIds;

        Result( final Map< Integer, PlayerSupplyEvents > eventsByPlayerId, final List< TownHall > townHalls, final List< int[] > deaths,
                final List< Integer > zergPlayerIds ) {
            this.eventsByPlayerId = Collections.unmodifiableMap( eventsByPlayerId );
            this.townHalls = Collections.unmodifiableList( townHalls );
            this.deaths = Collections.unmodifiableList( deaths );
            this.zergPlayerIds = Collections.unmodifiableList( zergPlayerIds );
        }

        /** @return players that start with a hatchery, in player order */
        public List< Integer > getZergPlayerIds() {
            return zergPlayerIds;
        }

        /** @return events per tracker player id, for every player with samples */
        public Map< Integer, PlayerSupplyEvents > getEventsByPlayerId() {
            return eventsByPlayerId;
        }

        public List< TownHall > getTownHalls() {
            return townHalls;
        }

        /** @return {loop, tag} of every death, in order (for {@code queens/ReplayCommandStream}) */
        public List< int[] > getDeaths() {
            return deaths;
        }
    }

    /** What the collector knows about a living unit. */
    private static final class Unit {

        final int playerId;

        String type;

        boolean finished;

        Unit( final int playerId, final String type, final boolean finished ) {
            this.playerId = playerId;
            this.type = type;
            this.finished = finished;
        }
    }

    private static final String EGG = "Egg";

    private static final String LARVA_TRAIN = "LarvaTrain";

    private final Map< Integer, PlayerSupplyEvents > eventsByPlayerId = new LinkedHashMap<>();

    private final Map< Integer, Unit > unitByTag = new HashMap<>();

    private final Map< Integer, TownHall > townHallByTag = new LinkedHashMap<>();

    private final List< TownHall > deadTownHalls = new ArrayList<>();

    private final List< int[] > deaths = new ArrayList<>();

    private final java.util.Set< Integer > zergPlayerIds = new java.util.TreeSet<>();

    private SupplyEventCollector() {
    }

    /**
     * @param trackerEvents the replay's tracker events; may be null
     * @return the collected events
     */
    public static Result collect( final IEvent[] trackerEvents ) {
        final SupplyEventCollector collector = new SupplyEventCollector();
        if ( trackerEvents != null )
            for ( final IEvent event : trackerEvents )
                if ( event != null )
                    collector.onEvent( event );
        final List< TownHall > townHalls = new ArrayList<>( collector.deadTownHalls );
        townHalls.addAll( collector.townHallByTag.values() );
        return new Result( collector.eventsByPlayerId, townHalls, collector.deaths, new ArrayList<>( collector.zergPlayerIds ) );
    }

    private void onEvent( final IEvent event ) {
        switch ( event.getId() ) {
            case ITrackerEvents.ID_PLAYER_STATS :
                onPlayerStats( (IPlayerStatsEvent) event );
                break;
            case ITrackerEvents.ID_UNIT_BORN :
                onUnitStart( event, true );
                break;
            case ITrackerEvents.ID_UNIT_INIT :
                onUnitStart( event, false );
                break;
            case ITrackerEvents.ID_UNIT_DONE :
                onUnitDone( event );
                break;
            case ITrackerEvents.ID_UNIT_TYPE_CHANGE :
                onTypeChange( event );
                break;
            case ITrackerEvents.ID_UNIT_DIED :
                onUnitDied( event );
                break;
            default :
                break;
        }
    }

    private void onPlayerStats( final IPlayerStatsEvent event ) {
        final Integer playerId = event.getPlayerId();
        final Integer used = event.getFoodUsed();
        final Integer made = event.getFoodMade();
        if ( playerId == null || used == null || made == null )
            return;
        playerEvents( playerId.intValue() ).addSample( new SupplySample( event.getLoop(), used.intValue(), made.intValue() ) );
    }

    private void onUnitStart( final IEvent event, final boolean born ) {
        final Integer tag = tagOf( event, "unitTagIndex", "unitTagRecycle" );
        final Integer playerId = playerIdOf( event );
        final String type = text( event.get( "unitTypeName" ) );
        if ( tag == null || playerId == null || type == null )
            return;
        unitByTag.put( tag, new Unit( playerId.intValue(), type, born ) );
        final int loop = event.getLoop();
        if ( born && loop == 0 && "Hatchery".equals( type ) )
            zergPlayerIds.add( playerId );
        if ( SupplyUnits.isTownHall( type ) )
            townHallByTag.put( tag, new TownHall( playerId.intValue(), intOf( event.get( "x" ) ), intOf( event.get( "y" ) ), loop, Integer.MAX_VALUE ) );
        if ( !born ) {
            if ( SupplyUnits.isDroneBuilding( type ) )
                playerEvents( playerId.intValue() ).addFreedSupply( loop );
            else if ( SupplyUnits.isSupplyStructure( type ) )
                playerEvents( playerId.intValue() ).addProviderStart( UnitEvent.start( loop, tag.intValue() ) );
            return;
        }
        if ( loop > 0 && SupplyUnits.isOverlordFamily( type ) )
            playerEvents( playerId.intValue() ).addCapChange( CapChange.gain( loop, CapChange.Provider.OVERLORD, tag.intValue() ) );
        final Integer creatorTag = tagOf( event, "creatorUnitTagIndex", "creatorUnitTagRecycle" );
        if ( creatorTag != null && LARVA_TRAIN.equals( text( event.get( "creatorAbilityName" ) ) ) )
            playerEvents( playerId.intValue() ).addBirth( UnitEvent.birth( loop, creatorTag.intValue(), type ) );
    }

    private void onUnitDone( final IEvent event ) {
        final Integer tag = tagOf( event, "unitTagIndex", "unitTagRecycle" );
        final Unit unit = tag == null ? null : unitByTag.get( tag );
        if ( unit == null || unit.finished )
            return;
        unit.finished = true;
        if ( SupplyUnits.isZergTownHall( unit.type ) || SupplyUnits.isTerranProtossTownHall( unit.type ) )
            playerEvents( unit.playerId ).addCapChange( CapChange.gain( event.getLoop(), CapChange.Provider.TOWN_HALL, tag.intValue() ) );
        else if ( SupplyUnits.isSupplyStructure( unit.type ) )
            playerEvents( unit.playerId ).addCapChange( CapChange.gain( event.getLoop(), CapChange.Provider.SUPPLY_STRUCTURE, tag.intValue() ) );
    }

    private void onTypeChange( final IEvent event ) {
        final Integer tag = tagOf( event, "unitTagIndex", "unitTagRecycle" );
        final String type = text( event.get( "unitTypeName" ) );
        final Unit unit = tag == null ? null : unitByTag.get( tag );
        if ( unit == null || type == null )
            return;
        if ( EGG.equals( type ) && !EGG.equals( unit.type ) )
            playerEvents( unit.playerId ).addEggStart( UnitEvent.start( event.getLoop(), tag.intValue() ) );
        unit.type = type;
    }

    private void onUnitDied( final IEvent event ) {
        final Integer tag = tagOf( event, "unitTagIndex", "unitTagRecycle" );
        if ( tag == null )
            return;
        final int loop = event.getLoop();
        deaths.add( new int[] { loop, tag.intValue() } );
        final TownHall townHall = townHallByTag.remove( tag );
        if ( townHall != null )
            deadTownHalls.add( townHall.diedAt( loop ) );
        final Unit unit = unitByTag.remove( tag );
        if ( unit == null )
            return;
        final Integer killer = intOrNull( event.get( "killerPlayerId" ) );
        final int x = intOf( event.get( "x" ) );
        final int y = intOf( event.get( "y" ) );
        final PlayerSupplyEvents events = playerEvents( unit.playerId );
        if ( SupplyUnits.isOverlordFamily( unit.type ) && unit.finished )
            events.addCapChange( CapChange.loss( loop, CapChange.Provider.OVERLORD, tag.intValue(), killer, x, y ) );
        else if ( SupplyUnits.isZergTownHall( unit.type ) && unit.finished )
            events.addCapChange( CapChange.loss( loop, CapChange.Provider.TOWN_HALL, tag.intValue(), killer, x, y ) );
        else if ( EGG.equals( unit.type ) )
            events.addEggDeath( UnitEvent.death( loop, tag.intValue(), killer, x, y ) );
        else if ( SupplyUnits.costsSupply( unit.type ) || SupplyUnits.costsTerranProtossSupply( unit.type ) )
            events.addFreedSupply( loop );
        else if ( SupplyUnits.isTerranProtossTownHall( unit.type ) && unit.finished )
            events.addCapChange( CapChange.loss( loop, CapChange.Provider.TOWN_HALL, tag.intValue(), killer, x, y ) );
        else if ( SupplyUnits.isSupplyStructure( unit.type ) && unit.finished )
            events.addCapChange( CapChange.loss( loop, CapChange.Provider.SUPPLY_STRUCTURE, tag.intValue(), killer, x, y ) );
        else if ( SupplyUnits.isSupplyStructure( unit.type ) )
            events.addProviderDeath( UnitEvent.death( loop, tag.intValue(), killer, x, y ) );
    }

    private PlayerSupplyEvents playerEvents( final int playerId ) {
        PlayerSupplyEvents events = eventsByPlayerId.get( Integer.valueOf( playerId ) );
        if ( events == null ) {
            events = new PlayerSupplyEvents( playerId );
            eventsByPlayerId.put( Integer.valueOf( playerId ), events );
        }
        return events;
    }

    private static Integer playerIdOf( final IEvent event ) {
        final Integer control = intOrNull( event.get( "controlPlayerId" ) );
        return control != null ? control : intOrNull( event.get( "upkeepPlayerId" ) );
    }

    /** @return {@code index << 18 | recycle}, the tag commands and selections use, or null */
    static Integer tagOf( final IEvent event, final String indexField, final String recycleField ) {
        final Integer index = intOrNull( event.get( indexField ) );
        final Integer recycle = intOrNull( event.get( recycleField ) );
        if ( index == null || recycle == null )
            return null;
        return Integer.valueOf( index.intValue() << 18 | recycle.intValue() );
    }

    private static Integer intOrNull( final Object value ) {
        return value instanceof Number ? Integer.valueOf( ( (Number) value ).intValue() ) : null;
    }

    private static int intOf( final Object value ) {
        return value instanceof Number ? ( (Number) value ).intValue() : 0;
    }

    private static String text( final Object value ) {
        return value == null ? null : value.toString();
    }
}
