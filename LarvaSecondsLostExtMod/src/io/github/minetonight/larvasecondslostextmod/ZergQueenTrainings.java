package io.github.minetonight.larvasecondslostextmod;

import hu.scelightapi.sc2.rep.model.IEvent;
import hu.scelightapi.sc2.rep.model.trackerevents.ITrackerEvents;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The queens each hatchery trained (2026-12-16: a purple stripe on top of the hatchery rail). A queen's {@code UnitBorn} names the
 * hatchery that trained it ({@code creatorAbilityName} {@code TrainQueen}, the creator tag); the training ran the queen's train time
 * before the birth. A queen cancelled or still in training at the end has no birth and does not show.
 */
final class ZergQueenTrainings {

    /** A queen's train time: 50 s of the game data at normal speed (36 s on the game clock), loops as F-11's morph times. */
    static final int QUEEN_TRAIN_LOOPS = 800;

    private static final String TRAIN_QUEEN = "TrainQueen";

    private final Map< Integer, List< Integer > > birthsByHatcheryTag = new HashMap<>();

    /** @return the birth loops of the queens each hatchery trained, by the hatchery's combined tag, ascending */
    static Map< Integer, List< Integer > > of( final IEvent[] trackerEvents ) {
        final ZergQueenTrainings trainings = new ZergQueenTrainings();
        if ( trackerEvents != null )
            for ( final IEvent event : trackerEvents )
                if ( event.getId() == ITrackerEvents.ID_UNIT_BORN )
                    trainings.onBorn( event.getLoop(), text( event.get( "unitTypeName" ) ), text( event.get( "creatorAbilityName" ) ),
                            event.get( "creatorUnitTagIndex" ), event.get( "creatorUnitTagRecycle" ) );
        return trainings.result();
    }

    /** Records a unit born: a queen trained by a hatchery counts. */
    void onBorn( final int loop, final String type, final String ability, final Object creatorIndex, final Object creatorRecycle ) {
        if ( !"Queen".equals( type ) || !TRAIN_QUEEN.equals( ability ) || !( creatorIndex instanceof Integer )
                || !( creatorRecycle instanceof Integer ) )
            return;
        final Integer tag = Integer.valueOf( ( (Integer) creatorIndex ).intValue() << 18 | ( (Integer) creatorRecycle ).intValue() );
        List< Integer > births = birthsByHatcheryTag.get( tag );
        if ( births == null ) {
            births = new ArrayList<>();
            birthsByHatcheryTag.put( tag, births );
        }
        births.add( Integer.valueOf( loop ) );
    }

    Map< Integer, List< Integer > > result() {
        final Map< Integer, List< Integer > > result = new HashMap<>();
        for ( final Map.Entry< Integer, List< Integer > > entry : birthsByHatcheryTag.entrySet() ) {
            final List< Integer > births = new ArrayList<>( entry.getValue() );
            Collections.sort( births );
            result.put( entry.getKey(), Collections.unmodifiableList( births ) );
        }
        return Collections.unmodifiableMap( result );
    }

    private static String text( final Object value ) {
        return value == null ? null : value.toString();
    }

}
