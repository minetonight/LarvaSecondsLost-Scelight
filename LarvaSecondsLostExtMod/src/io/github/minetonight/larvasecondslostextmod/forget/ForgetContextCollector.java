package io.github.minetonight.larvasecondslostextmod.forget;

import io.github.minetonight.larvasecondslostextmod.queens.QueenEvidenceDecoding;
import io.github.minetonight.larvasecondslostextmod.queens.ReplayCommandStream;
import io.github.minetonight.larvasecondslostextmod.supply.SupplyUnits;
import hu.scelightapi.sc2.rep.model.IEvent;
import hu.scelightapi.sc2.rep.model.gameevents.IGameEvents;
import hu.scelightapi.sc2.rep.model.gameevents.camera.ICameraUpdateEvent;
import hu.scelightapi.sc2.rep.model.trackerevents.ITrackerEvents;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Collects, for one player of one replay, the context of the moments a hatchery sits at 3 larva (dev-only coaching analysis):
 * town halls of both sides, larva spent, where units of both sides were seen or died, the player's camera and the player's
 * commands by kind. Coordinates are in tracker scale (map cells).
 */
public final class ForgetContextCollector {

    /** Command kinds. */
    public enum Kind {
        /** Larva morphed into a unit. */
        LARVA,
        /** A drone ordered to build. */
        BUILD,
        /** A creep tumor placed by a queen or spread by a tumor. */
        CREEP,
        /** Spawn Larva. */
        INJECT,
        /** An order to army units: attack, move, right click, abilities. */
        ARMY,
        /** Anything else: research, queens, workers, structures. */
        OTHER
    }

    /** A point event: loop and position. */
    public static final class Spot {
        final int loop;
        final double x;
        final double y;

        Spot( final int loop, final double x, final double y ) {
            this.loop = loop;
            this.x = x;
            this.y = y;
        }
    }

    /** A town hall's life span and position. */
    public static final class Hall {
        final int playerId;
        final int x;
        final int y;
        final int startLoop;
        int endLoop = Integer.MAX_VALUE;

        Hall( final int playerId, final int x, final int y, final int startLoop ) {
            this.playerId = playerId;
            this.x = x;
            this.y = y;
            this.startLoop = startLoop;
        }

        boolean aliveAt( final int loop ) {
            return startLoop <= loop && loop < endLoop;
        }
    }

    /** A classified command. */
    public static final class Order {
        final int loop;
        final Kind kind;
        final double x;
        final double y;

        Order( final int loop, final Kind kind, final double x, final double y ) {
            this.loop = loop;
            this.kind = kind;
            this.x = x;
            this.y = y;
        }
    }

    private static final Set< String > ARMY_BASES = new HashSet<>( Arrays.asList( "Zergling", "Baneling", "Roach", "Ravager", "Hydralisk",
            "Lurker", "Mutalisk", "Corruptor", "BroodLord", "Infestor", "SwarmHost", "Viper", "Ultralisk", "LocustMP", "Broodling" ) );

    private static final Set< String > ARMY_ABILITIES = new HashSet<>( Arrays.asList( "attack", "move", "stop", "HoldPosition", "patrol",
            "MorphToRavager", "RavagerCorrosiveBile", "MorphToBaneling", "MorphToLurker", "MorphToBroodLord", "BurrowLurkerDown", "Explode",
            "FungalGrowth", "NeuralParasite", "ViperConsume", "Abduct", "BlindingCloud", "ParasiticBomb", "SpawnLocusts", "CausticSpray" ) );

    final int playerId;
    final List< Hall > ownHalls = new ArrayList<>();
    final List< Hall > enemyHalls = new ArrayList<>();
    final List< Integer > eggStarts = new ArrayList<>();
    /** Enemy units seen (damaged) or killed, and own units killed by the enemy: where the enemy was. */
    final List< Spot > enemyPresence = new ArrayList<>();
    /** Own army units seen (damaged) or killed: where the army fought. */
    final List< Spot > ownArmyFighting = new ArrayList<>();
    final List< Spot > camera = new ArrayList<>();
    final List< Order > orders = new ArrayList<>();
    /** Loops of every command, selection and control group event of the player (actions). */
    final List< Integer > actions = new ArrayList<>();

    private final Map< Integer, Integer > ownerByTag = new HashMap<>();
    private final Map< Integer, String > typeByTag = new HashMap<>();
    private final Map< Integer, Integer > tagByIndex = new HashMap<>();
    private final Map< Integer, Hall > hallByTag = new HashMap<>();
    private final List< int[] > deaths = new ArrayList<>();

    private ForgetContextCollector( final int playerId ) {
        this.playerId = playerId;
    }

    /**
     * @param trackerEvents the replay's tracker events
     * @param gameEvents the replay's game events
     * @param playerId the analysed player's tracker id
     * @param userId the analysed player's user id (game events)
     * @return the collected context
     */
    public static ForgetContextCollector collect( final IEvent[] trackerEvents, final IEvent[] gameEvents, final int playerId, final int userId ) {
        final ForgetContextCollector collector = new ForgetContextCollector( playerId );
        if ( trackerEvents != null )
            for ( final IEvent event : trackerEvents )
                if ( event != null )
                    collector.onTracker( event );
        if ( gameEvents != null )
            collector.readGameEvents( gameEvents, userId );
        return collector;
    }

    private void onTracker( final IEvent event ) {
        switch ( event.getId() ) {
            case ITrackerEvents.ID_UNIT_BORN :
            case ITrackerEvents.ID_UNIT_INIT :
                onUnitStart( event );
                break;
            case ITrackerEvents.ID_UNIT_TYPE_CHANGE :
                onTypeChange( event );
                break;
            case ITrackerEvents.ID_UNIT_DIED :
                onUnitDied( event );
                break;
            case ITrackerEvents.ID_UNIT_POSITIONS :
                onUnitPositions( event );
                break;
            default :
                break;
        }
    }

    private void onUnitStart( final IEvent event ) {
        final Integer tag = tagOf( event, "unitTagIndex", "unitTagRecycle" );
        final Integer owner = intOrNull( event.get( "controlPlayerId" ) );
        final String type = text( event.get( "unitTypeName" ) );
        if ( tag == null || owner == null || type == null )
            return;
        ownerByTag.put( tag, owner );
        typeByTag.put( tag, type );
        tagByIndex.put( Integer.valueOf( tag.intValue() >>> 18 ), tag );
        if ( SupplyUnits.isTownHall( type ) && owner.intValue() > 0 ) {
            final Hall hall = new Hall( owner.intValue(), intOf( event.get( "x" ) ), intOf( event.get( "y" ) ), event.getLoop() );
            hallByTag.put( tag, hall );
            ( owner.intValue() == playerId ? ownHalls : enemyHalls ).add( hall );
        }
    }

    private void onTypeChange( final IEvent event ) {
        final Integer tag = tagOf( event, "unitTagIndex", "unitTagRecycle" );
        final String type = text( event.get( "unitTypeName" ) );
        if ( tag == null || type == null )
            return;
        final String previous = typeByTag.put( tag, type );
        final Integer owner = ownerByTag.get( tag );
        if ( owner != null && owner.intValue() == playerId && "Egg".equals( type ) && "Larva".equals( previous ) )
            eggStarts.add( Integer.valueOf( event.getLoop() ) );
    }

    private void onUnitDied( final IEvent event ) {
        final Integer tag = tagOf( event, "unitTagIndex", "unitTagRecycle" );
        if ( tag == null )
            return;
        final int loop = event.getLoop();
        deaths.add( new int[] { loop, tag.intValue() } );
        final Hall hall = hallByTag.remove( tag );
        if ( hall != null )
            hall.endLoop = loop;
        final Integer owner = ownerByTag.get( tag );
        final Integer killer = intOrNull( event.get( "killerPlayerId" ) );
        if ( owner == null || killer == null || killer.intValue() == owner.intValue() || killer.intValue() <= 0 )
            return;
        final Spot spot = new Spot( loop, intOf( event.get( "x" ) ), intOf( event.get( "y" ) ) );
        if ( owner.intValue() == playerId ) {
            enemyPresence.add( spot );
            if ( isArmy( typeByTag.get( tag ) ) )
                ownArmyFighting.add( spot );
        } else if ( killer.intValue() == playerId )
            enemyPresence.add( spot );
    }

    private void onUnitPositions( final IEvent event ) {
        final Integer first = intOrNull( event.get( "firstUnitIndex" ) );
        final Object items = event.get( "items" );
        if ( first == null || !( items instanceof Object[] ) )
            return;
        for ( final int[] item : QueenEvidenceDecoding.decodeUnitPositions( first.intValue(), (Object[]) items ) ) {
            final Integer tag = tagByIndex.get( Integer.valueOf( item[ 0 ] ) );
            final Integer owner = tag == null ? null : ownerByTag.get( tag );
            if ( owner == null || owner.intValue() <= 0 )
                continue;
            final Spot spot = new Spot( event.getLoop(), item[ 1 ], item[ 2 ] );
            if ( owner.intValue() != playerId )
                enemyPresence.add( spot );
            else if ( isArmy( typeByTag.get( tag ) ) )
                ownArmyFighting.add( spot );
        }
    }

    private void readGameEvents( final IEvent[] gameEvents, final int userId ) {
        for ( final IEvent event : gameEvents ) {
            if ( event == null || event.getUserId() != userId )
                continue;
            final int id = event.getId();
            if ( id == IGameEvents.ID_CAMERA_UPDATE && event instanceof ICameraUpdateEvent ) {
                final ICameraUpdateEvent cam = (ICameraUpdateEvent) event;
                if ( cam.getTargetPoint() != null && cam.getTargetPoint().getX() != null && cam.getTargetPoint().getY() != null )
                    camera.add( new Spot( event.getLoop(), cam.getTargetPoint().getX().intValue() / 256.0, cam.getTargetPoint().getY().intValue() / 256.0 ) );
            } else if ( id == IGameEvents.ID_CMD || id == IGameEvents.ID_SELECTION_DELTA || id == IGameEvents.ID_CONTROL_GROUP_UPDATE )
                actions.add( Integer.valueOf( event.getLoop() ) );
        }
        ReplayCommandStream.read( gameEvents, deaths, new ReplayCommandStream.Listener() {
            @Override
            public void onCommand( final ReplayCommandStream.Command command ) {
                if ( command.getUserId() == userId )
                    orders.add( new Order( command.getLoop(), kindOf( command ), command.getX(), command.getY() ) );
            }
        } );
    }

    Kind kindOf( final ReplayCommandStream.Command command ) {
        final String ability = command.getAbilityId();
        final String cmd = command.getCommandId();
        if ( "Larva".equals( ability ) )
            return Kind.LARVA;
        if ( "Drone".equals( ability ) )
            return Kind.BUILD;
        if ( "CreepTumorQueen".equals( cmd ) || "CreepTumorBurrowed".equals( ability ) || "CreepTumor".equals( cmd ) )
            return Kind.CREEP;
        if ( "SpawnLarva".equals( ability ) )
            return Kind.INJECT;
        if ( ability != null && ARMY_ABILITIES.contains( ability ) || ability == null )
            return selectionHasArmy( command.getSelection() ) ? Kind.ARMY : Kind.OTHER;
        return Kind.OTHER;
    }

    private boolean selectionHasArmy( final int[] selection ) {
        if ( selection == null )
            return false;
        for ( final int tag : selection ) {
            final Integer owner = ownerByTag.get( Integer.valueOf( tag ) );
            if ( owner != null && owner.intValue() == playerId && isArmy( typeByTag.get( Integer.valueOf( tag ) ) ) )
                return true;
        }
        return false;
    }

    static boolean isArmy( final String type ) {
        if ( type == null )
            return false;
        for ( final String base : ARMY_BASES )
            if ( type.startsWith( base ) )
                return true;
        return false;
    }

    private static Integer tagOf( final IEvent event, final String indexField, final String recycleField ) {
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
