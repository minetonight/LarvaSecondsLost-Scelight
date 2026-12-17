package io.github.minetonight.larvasecondslostextmod.production;

import io.github.minetonight.larvasecondslostextmod.queens.ReplayCommandStream;
import hu.scelightapi.sc2.rep.model.IEvent;
import hu.scelightapi.sc2.rep.model.trackerevents.ITrackerEvents;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * One pass over the tracker events (epic 23, S05): production structures and Terran add-ons of every player, with their start,
 * finish, type changes and death, as {@code supply/SupplyEventCollector} does for supply. Tags are {@code index << 18 | recycle}, so
 * a recycled tag index is another unit. The land commands of the command stream add the landing points the tracker lacks.
 *
 * <p>The {@code on…} callbacks take plain values, so tests need no Scelight runtime; {@link #collect(IEvent[])} adapts the replay's
 * events.</p>
 */
public final class StructureEventCollector {

    /** What the collector knows about one structure or add-on. */
    static final class Record {

        final int tag;

        final int playerId;

        final String initType;

        final int startLoop;

        final boolean born;

        final int x;

        final int y;

        int doneLoop = -1;

        int diedLoop = -1;

        final List< Integer > changeLoops = new ArrayList<>();

        final List< String > changeTypes = new ArrayList<>();

        /** {loop, x, y} of the land commands that selected the structure. */
        final List< double[] > landPoints = new ArrayList<>();

        Record( final int tag, final int playerId, final String initType, final int startLoop, final boolean born, final int x, final int y ) {
            this.tag = tag;
            this.playerId = playerId;
            this.initType = initType;
            this.startLoop = startLoop;
            this.born = born;
            this.x = x;
            this.y = y;
            if ( born )
                doneLoop = startLoop;
        }

        boolean isAddon() {
            return ProductionStructureType.addonKindOf( initType ) != null;
        }

        String typeAt( final int loop ) {
            String type = initType;
            for ( int i = 0; i < changeLoops.size() && changeLoops.get( i ).intValue() <= loop; i++ )
                type = changeTypes.get( i );
            return type;
        }
    }

    private static final String LAND_SUFFIX = "Land";

    private final Map< Integer, Record > recordByTag = new HashMap<>();

    private final List< Record > records = new ArrayList<>();

    /**
     * A unit appears: {@code UnitInit} (a structure placed, an add-on started) or {@code UnitBorn} (the starting townhall).
     *
     * @param born true for {@code UnitBorn}: the unit is finished at once
     */
    public void onUnitStart( final int loop, final int tag, final int playerId, final String type, final int x, final int y, final boolean born ) {
        if ( type == null || ProductionStructureType.groupOf( type ) == null && ProductionStructureType.addonKindOf( type ) == null )
            return;
        final Record record = new Record( tag, playerId, type, loop, born, x, y );
        recordByTag.put( Integer.valueOf( tag ), record );
        records.add( record );
    }

    /** {@code UnitDone}: a structure or add-on finished. */
    public void onUnitDone( final int loop, final int tag ) {
        final Record record = recordByTag.get( Integer.valueOf( tag ) );
        if ( record != null && record.doneLoop < 0 )
            record.doneLoop = loop;
    }

    /** {@code UnitTypeChange}. */
    public void onTypeChange( final int loop, final int tag, final String type ) {
        final Record record = recordByTag.get( Integer.valueOf( tag ) );
        if ( record != null && type != null && record.diedLoop < 0 ) {
            record.changeLoops.add( Integer.valueOf( loop ) );
            record.changeTypes.add( type );
        }
    }

    /** {@code UnitDied}, a cancel included. */
    public void onUnitDied( final int loop, final int tag ) {
        final Record record = recordByTag.get( Integer.valueOf( tag ) );
        if ( record != null && record.diedLoop < 0 )
            record.diedLoop = loop;
    }

    /**
     * A land command ({@code BarracksLand}, {@code CommandCenterLand}, …) with its target point; the selected structures land there.
     *
     * @param selection tags of the selection
     * @param x target point in tracker cells
     * @param y target point in tracker cells
     */
    public void onLandCommand( final int loop, final int[] selection, final double x, final double y ) {
        if ( selection == null || Double.isNaN( x ) || Double.isNaN( y ) )
            return;
        for ( final int tag : selection ) {
            final Record record = recordByTag.get( Integer.valueOf( tag ) );
            if ( record != null && !record.isAddon() )
                record.landPoints.add( new double[] { loop, x, y } );
        }
    }

    /** @return a listener that feeds the land commands of a {@link ReplayCommandStream} into {@link #onLandCommand} */
    public ReplayCommandStream.Listener landCommandListener() {
        return new ReplayCommandStream.Listener() {
            @Override
            public void onCommand( final ReplayCommandStream.Command command ) {
                final String ability = command.getAbilityId();
                if ( ability != null && ability.endsWith( LAND_SUFFIX ) && command.hasTarget() )
                    onLandCommand( command.getLoop(), command.getSelection(), command.getX(), command.getY() );
            }
        };
    }

    /**
     * @param playerId the tracker player id
     * @param endLoop the player's leave or the replay end: lives end there at the latest
     * @return the player's structure lives and add-on attachments
     */
    public PlayerStructures structuresOf( final int playerId, final int endLoop ) {
        final List< Record > own = new ArrayList<>();
        for ( final Record record : records )
            if ( record.playerId == playerId )
                own.add( record );
        return PlayerStructures.build( playerId, own, endLoop );
    }

    /**
     * @param trackerEvents the replay's tracker events; may be null
     * @return the collector after one pass
     */
    public static StructureEventCollector collect( final IEvent[] trackerEvents ) {
        final StructureEventCollector collector = new StructureEventCollector();
        if ( trackerEvents != null )
            for ( final IEvent event : trackerEvents )
                if ( event != null )
                    collector.onEvent( event );
        return collector;
    }

    /** Feeds one tracker event; events of other kinds are ignored. */
    public void onEvent( final IEvent event ) {
        final int id = event.getId();
        if ( id != ITrackerEvents.ID_UNIT_BORN && id != ITrackerEvents.ID_UNIT_INIT && id != ITrackerEvents.ID_UNIT_DONE
                && id != ITrackerEvents.ID_UNIT_TYPE_CHANGE && id != ITrackerEvents.ID_UNIT_DIED )
            return;
        final Integer index = intOrNull( event.get( "unitTagIndex" ) );
        final Integer recycle = intOrNull( event.get( "unitTagRecycle" ) );
        if ( index == null || recycle == null )
            return;
        final int tag = index.intValue() << 18 | recycle.intValue();
        final int loop = event.getLoop();
        switch ( id ) {
            case ITrackerEvents.ID_UNIT_BORN :
            case ITrackerEvents.ID_UNIT_INIT :
                final Integer playerId = playerIdOf( event );
                if ( playerId != null )
                    onUnitStart( loop, tag, playerId.intValue(), text( event.get( "unitTypeName" ) ), intOf( event.get( "x" ) ), intOf( event.get( "y" ) ),
                            id == ITrackerEvents.ID_UNIT_BORN );
                break;
            case ITrackerEvents.ID_UNIT_DONE :
                onUnitDone( loop, tag );
                break;
            case ITrackerEvents.ID_UNIT_TYPE_CHANGE :
                onTypeChange( loop, tag, text( event.get( "unitTypeName" ) ) );
                break;
            default :
                onUnitDied( loop, tag );
                break;
        }
    }

    private static Integer playerIdOf( final IEvent event ) {
        final Integer control = intOrNull( event.get( "controlPlayerId" ) );
        return control != null ? control : intOrNull( event.get( "upkeepPlayerId" ) );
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
