package io.github.minetonight.larvasecondslostextmod.production;

import hu.scelightapi.sc2.rep.model.IEvent;
import hu.scelightapi.sc2.rep.model.trackerevents.ITrackerEvents;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The trained units of every player (epic 23, F-10): {@code UnitBorn} events whose creator ability is a train ability of a
 * production structure. MULEs, interceptors, phase shifts, hallucinations and the units at loop 0 have other or no creator abilities
 * and are no production.
 */
public final class TrainedBirthCollector {

    /** The train abilities of the production structures (F-10). */
    public static final Set< String > TRAIN_ABILITIES = Collections.unmodifiableSet( new HashSet<>( Arrays.asList( "CommandCenterTrain",
            "BarracksTrain", "FactoryTrain", "StarportTrain", "NexusTrain", "NexusTrainMothership", "GatewayTrain", "RoboticsFacilityTrain",
            "StargateTrain" ) ) );

    private final Map< Integer, List< TrainedBirth > > birthsByPlayerId = new LinkedHashMap<>();

    /** A {@code UnitBorn}; anything but a trained unit is ignored. */
    public void onBirth( final int playerId, final TrainedBirth birth ) {
        if ( birth.getAbility() == null || !TRAIN_ABILITIES.contains( birth.getAbility() ) )
            return;
        List< TrainedBirth > births = birthsByPlayerId.get( Integer.valueOf( playerId ) );
        if ( births == null ) {
            births = new ArrayList<>();
            birthsByPlayerId.put( Integer.valueOf( playerId ), births );
        }
        births.add( birth );
    }

    /** Feeds one tracker event; anything but a trained unit's {@code UnitBorn} is ignored. */
    public void onEvent( final IEvent event ) {
        if ( event.getId() != ITrackerEvents.ID_UNIT_BORN )
            return;
        final Object ability = event.get( "creatorAbilityName" );
        if ( ability == null || !TRAIN_ABILITIES.contains( ability.toString() ) )
            return;
        final Integer tag = tagOf( event, "unitTagIndex", "unitTagRecycle" );
        final Integer creator = tagOf( event, "creatorUnitTagIndex", "creatorUnitTagRecycle" );
        final Object player = event.get( "controlPlayerId" );
        final Object type = event.get( "unitTypeName" );
        if ( tag == null || creator == null || !( player instanceof Number ) || type == null )
            return;
        onBirth( ( (Number) player ).intValue(), new TrainedBirth( event.getLoop(), tag.intValue(), type.toString(), creator.intValue(), ability.toString() ) );
    }

    /** @return the player's trained units in loop order */
    public List< TrainedBirth > birthsOf( final int playerId ) {
        final List< TrainedBirth > births = birthsByPlayerId.get( Integer.valueOf( playerId ) );
        return births == null ? Collections.< TrainedBirth >emptyList() : Collections.unmodifiableList( births );
    }

    private static Integer tagOf( final IEvent event, final String indexField, final String recycleField ) {
        final Object index = event.get( indexField );
        final Object recycle = event.get( recycleField );
        return index instanceof Number && recycle instanceof Number
                ? Integer.valueOf( ( (Number) index ).intValue() << 18 | ( (Number) recycle ).intValue() ) : null;
    }
}
