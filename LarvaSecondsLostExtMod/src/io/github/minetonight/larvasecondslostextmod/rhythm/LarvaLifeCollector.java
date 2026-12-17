package io.github.minetonight.larvasecondslostextmod.rhythm;

import hu.scelightapi.sc2.rep.model.IEvent;
import hu.scelightapi.sc2.rep.model.trackerevents.ITrackerEvents;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * One pass over the tracker events (Epic 22, S02), like {@code supply/SupplyEventCollector}: every larva of every player from its
 * {@code UnitBorn} to its end, the egg starts, the units hatched from each egg and the egg deaths. Independent of the hatchery
 * assignment heuristic of {@code LarvaReplayAnalyzer}: every larva the player owns counts.
 *
 * <p>Facts: a larva's tag becomes the egg's tag at {@code UnitTypeChange Larva → Egg}; a hatched unit's {@code UnitBorn} has the egg as
 * creator with {@code creatorAbilityName = LarvaTrain} (epic F-2, {@code knowhow/replay-tracker-facts.md}).</p>
 */
public final class LarvaLifeCollector {

    static final String LARVA = "Larva";

    static final String EGG = "Egg";
    static final String DRONE = "Drone";

    static final String LARVA_TRAIN = "LarvaTrain";

    private static final class Live {
        final int owner;
        final int birthLoop;
        final Integer creatorTag;

        Live( final int owner, final int birthLoop, final Integer creatorTag ) {
            this.owner = owner;
            this.birthLoop = birthLoop;
            this.creatorTag = creatorTag;
        }
    }

    private static final class PlayerParts {
        final List< LarvaLife > lives = new ArrayList<>();
        final List< EggStart > eggStarts = new ArrayList<>();
        final Map< Integer, List< String > > hatched = new LinkedHashMap<>();
        final Map< Integer, Integer > eggDeaths = new HashMap<>();
        final Map< Integer, Integer > eggStartByTag = new HashMap<>();
        final List< int[] > droneEggs = new ArrayList<>();
        int eggStartsWithoutBirth;
        int otherEnds;
    }

    private final Map< Integer, Live > liveByTag = new HashMap<>();

    private final Map< Integer, String > typeByTag = new HashMap<>();

    private final Map< Integer, Integer > ownerByTag = new HashMap<>();

    private final Map< Integer, PlayerParts > partsByPlayer = new LinkedHashMap<>();

    /**
     * @param trackerEvents the replay's tracker events (null: no players)
     * @param replayEndLoop the replay's last loop; larva still alive end there
     * @return the larva lives of every player that had larva or eggs, by player id
     */
    public static Map< Integer, PlayerLarvaLives > collect( final IEvent[] trackerEvents, final int replayEndLoop ) {
        final LarvaLifeCollector collector = new LarvaLifeCollector();
        if ( trackerEvents != null )
            for ( final IEvent event : trackerEvents )
                if ( event != null )
                    collector.onEvent( event );
        return collector.finish( replayEndLoop );
    }

    private void onEvent( final IEvent event ) {
        final int id = event.getId();
        if ( id != ITrackerEvents.ID_UNIT_BORN && id != ITrackerEvents.ID_UNIT_INIT && id != ITrackerEvents.ID_UNIT_TYPE_CHANGE
                && id != ITrackerEvents.ID_UNIT_DIED )
            return;
        final Integer tag = tagOf( event, "unitTagIndex", "unitTagRecycle" );
        if ( tag == null )
            return;
        final int loop = event.getLoop();
        if ( id == ITrackerEvents.ID_UNIT_DIED ) {
            onDied( loop, tag.intValue() );
            return;
        }
        final String type = text( (Object) event.get( "unitTypeName" ) );
        if ( id == ITrackerEvents.ID_UNIT_TYPE_CHANGE ) {
            onTypeChange( loop, tag.intValue(), type );
            return;
        }
        Integer owner = intOrNull( (Object) event.get( "controlPlayerId" ) );
        if ( owner == null )
            owner = intOrNull( (Object) event.get( "upkeepPlayerId" ) );
        final boolean born = id == ITrackerEvents.ID_UNIT_BORN;
        onStart( loop, tag.intValue(), owner, type, born ? tagOf( event, "creatorUnitTagIndex", "creatorUnitTagRecycle" ) : null,
                born ? text( (Object) event.get( "creatorAbilityName" ) ) : null, born );
    }

    /** A unit appeared ({@code UnitBorn}, or {@code UnitInit} for buildings). */
    void onStart( final int loop, final int tag, final Integer owner, final String type, final Integer creatorTag, final String creatorAbility,
            final boolean born ) {
        if ( type != null )
            typeByTag.put( Integer.valueOf( tag ), type );
        if ( owner == null )
            return;
        ownerByTag.put( Integer.valueOf( tag ), owner );
        if ( born && LARVA.equals( type ) )
            liveByTag.put( Integer.valueOf( tag ), new Live( owner.intValue(), loop, creatorTag ) );
        if ( born && creatorTag != null && LARVA_TRAIN.equals( creatorAbility ) ) {
            final PlayerParts parts = parts( owner.intValue() );
            List< String > types = parts.hatched.get( creatorTag );
            if ( types == null ) {
                types = new ArrayList<>();
                parts.hatched.put( creatorTag, types );
            }
            types.add( type );
            final Integer eggStart = parts.eggStartByTag.get( creatorTag );
            if ( DRONE.equals( type ) && eggStart != null )
                parts.droneEggs.add( new int[] { eggStart.intValue(), loop } );
        }
    }

    /** {@code UnitTypeChange}: a larva becoming an egg is a spend. */
    void onTypeChange( final int loop, final int tag, final String type ) {
        final Integer key = Integer.valueOf( tag );
        final String before = type == null ? typeByTag.get( key ) : typeByTag.put( key, type );
        final Live live = liveByTag.remove( key );
        if ( live != null ) {
            final PlayerParts parts = parts( live.owner );
            if ( EGG.equals( type ) ) {
                parts.lives.add( new LarvaLife( tag, live.birthLoop, loop, LarvaLife.EndKind.EGG, live.creatorTag ) );
                parts.eggStarts.add( new EggStart( loop, tag ) );
                parts.eggStartByTag.put( key, Integer.valueOf( loop ) );
            } else {
                parts.lives.add( new LarvaLife( tag, live.birthLoop, loop, LarvaLife.EndKind.OTHER, live.creatorTag ) );
                parts.otherEnds++;
            }
            return;
        }
        final Integer owner = ownerByTag.get( key );
        if ( EGG.equals( type ) && !EGG.equals( before ) && owner != null ) { // an egg whose larva birth was not seen
            final PlayerParts parts = parts( owner.intValue() );
            parts.eggStarts.add( new EggStart( loop, tag ) );
            parts.eggStartByTag.put( key, Integer.valueOf( loop ) );
            parts.eggStartsWithoutBirth++;
        }
    }

    /** {@code UnitDied}: a larva dies, or an egg dies before it hatched. */
    void onDied( final int loop, final int tag ) {
        final Integer key = Integer.valueOf( tag );
        final Live live = liveByTag.remove( key );
        if ( live != null )
            parts( live.owner ).lives.add( new LarvaLife( tag, live.birthLoop, loop, LarvaLife.EndKind.DIED, live.creatorTag ) );
        else if ( EGG.equals( typeByTag.get( key ) ) && ownerByTag.containsKey( key ) )
            parts( ownerByTag.get( key ).intValue() ).eggDeaths.put( key, Integer.valueOf( loop ) );
        typeByTag.remove( key );
        ownerByTag.remove( key );
    }

    /** Ends the larva still alive at {@code replayEndLoop} and builds the per-player results. */
    Map< Integer, PlayerLarvaLives > finish( final int replayEndLoop ) {
        for ( final Map.Entry< Integer, Live > entry : liveByTag.entrySet() ) {
            final Live live = entry.getValue();
            parts( live.owner ).lives.add( new LarvaLife( entry.getKey().intValue(), live.birthLoop, Math.max( replayEndLoop, live.birthLoop ),
                    LarvaLife.EndKind.ALIVE, live.creatorTag ) );
        }
        liveByTag.clear();
        final Map< Integer, PlayerLarvaLives > result = new LinkedHashMap<>();
        for ( final Map.Entry< Integer, PlayerParts > entry : partsByPlayer.entrySet() ) {
            final PlayerParts parts = entry.getValue();
            result.put( entry.getKey(), new PlayerLarvaLives( entry.getKey().intValue(), parts.lives, parts.eggStarts, parts.hatched,
                    parts.eggDeaths, parts.eggStartsWithoutBirth, parts.otherEnds, parts.droneEggs ) );
        }
        return result;
    }

    private PlayerParts parts( final int playerId ) {
        PlayerParts parts = partsByPlayer.get( Integer.valueOf( playerId ) );
        if ( parts == null ) {
            parts = new PlayerParts();
            partsByPlayer.put( Integer.valueOf( playerId ), parts );
        }
        return parts;
    }

    /** @return {@code index << 18 | recycle}, as the analyzer and the supply collector build tags, or null */
    private static Integer tagOf( final IEvent event, final String indexField, final String recycleField ) {
        final Integer index = intOrNull( (Object) event.get( indexField ) );
        final Integer recycle = intOrNull( (Object) event.get( recycleField ) );
        if ( index == null || recycle == null )
            return null;
        return Integer.valueOf( index.intValue() << 18 | recycle.intValue() );
    }

    private static Integer intOrNull( final Object value ) {
        return value instanceof Number ? Integer.valueOf( ( (Number) value ).intValue() ) : null;
    }

    private static String text( final Object value ) {
        return value == null ? null : value.toString();
    }
}
