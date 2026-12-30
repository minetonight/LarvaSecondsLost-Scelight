package io.github.minetonight.larvasecondslostextmod.zergproduction;

import hu.scelightapi.sc2.rep.model.IEvent;
import hu.scelightapi.sc2.rep.model.trackerevents.ITrackerEvents;
import io.github.minetonight.larvasecondslostextmod.production.TrainTimeTable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * One pass over the tracker events (Epic 30, S02): the money every Zerg player put into eggs and morphs, by player id.
 *
 * <p>Facts (the Zerg probe over the TvZ and PvZ corpus, 2026-12-26): a larva's tag becomes the egg's at {@code UnitTypeChange
 * Larva → Egg}. A hatched unit is a new {@code UnitBorn} with the egg as creator and {@code creatorAbilityName = LarvaTrain}, a zergling
 * egg gives two; then the egg turns back to {@code Larva} and dies in the same loop. A cancelled egg turns back to {@code Larva} without
 * a birth and is refunded. A morph keeps the unit's tag: {@code Zergling → BanelingCocoon → Baneling}; a cancelled one turns back to the
 * unit it started from (17% of the baneling cocoons in the corpus).</p>
 *
 * <p>An egg is charged at its start with the cost of what hatched; an egg killed before it hatched is charged with an unknown cost. A
 * morph is charged at its start with the cost of what it became, also when the cocoon was killed; a cancelled one is not charged.</p>
 */
public final class ZergChargeCollector {

    static final String LARVA = "Larva";

    static final String EGG = "Egg";

    static final String LARVA_TRAIN = "LarvaTrain";

    /** Cocoon type → the unit it becomes. */
    static final Map< String, String > MORPH_RESULT;

    static {
        final Map< String, String > m = new HashMap<>();
        m.put( "BanelingCocoon", "Baneling" );
        m.put( "RavagerCocoon", "Ravager" );
        m.put( "LurkerMPEgg", "LurkerMP" );
        m.put( "BroodLordCocoon", "BroodLord" );
        m.put( "OverlordCocoon", "Overseer" );
        m.put( "TransportOverlordCocoon", "OverlordTransport" );
        MORPH_RESULT = Collections.unmodifiableMap( m );
    }

    /** An egg or a cocoon not yet resolved. */
    private static final class Open {
        final int owner;
        final int startLoop;
        /** the morph's unit before the cocoon; null for an egg */
        final String fromType;

        Open( final int owner, final int startLoop, final String fromType ) {
            this.owner = owner;
            this.startLoop = startLoop;
            this.fromType = fromType;
        }
    }

    private final TrainTimeTable table;

    private final int baseBuild;

    private final Map< Integer, String > typeByTag = new HashMap<>();

    private final Map< Integer, Integer > ownerByTag = new HashMap<>();

    private final Map< Integer, Open > openEggs = new HashMap<>();

    private final Map< Integer, Open > openMorphs = new HashMap<>();

    private final Map< Integer, List< ZergCharge > > chargesByPlayer = new LinkedHashMap<>();

    ZergChargeCollector( final TrainTimeTable table, final int baseBuild ) {
        this.table = table;
        this.baseBuild = baseBuild;
    }

    /**
     * @param trackerEvents the replay's tracker events (null: no players)
     * @param table unit costs
     * @param baseBuild the replay's base build
     * @return the charges of every player with an egg or a morph, sorted by loop, by player id
     */
    public static Map< Integer, List< ZergCharge > > collect( final IEvent[] trackerEvents, final TrainTimeTable table, final int baseBuild ) {
        final ZergChargeCollector collector = new ZergChargeCollector( table, baseBuild );
        if ( trackerEvents != null )
            for ( final IEvent event : trackerEvents )
                if ( event != null )
                    collector.onEvent( event );
        return collector.finish();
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
        onStart( tag.intValue(), owner, type, born ? tagOf( event, "creatorUnitTagIndex", "creatorUnitTagRecycle" ) : null,
                born ? text( (Object) event.get( "creatorAbilityName" ) ) : null );
    }

    /** A unit appeared; a {@code LarvaTrain} birth resolves its egg (the first birth of a zergling egg). */
    void onStart( final int tag, final Integer owner, final String type, final Integer creatorTag, final String creatorAbility ) {
        if ( type != null )
            typeByTag.put( Integer.valueOf( tag ), type );
        if ( owner != null )
            ownerByTag.put( Integer.valueOf( tag ), owner );
        if ( creatorTag == null || !LARVA_TRAIN.equals( creatorAbility ) )
            return;
        final Open egg = openEggs.remove( creatorTag );
        if ( egg != null )
            charge( egg.owner, new ZergCharge( egg.startLoop, ZergCharge.Kind.EGG, type, costOf( type ) ) );
    }

    /** {@code UnitTypeChange}: an egg or a morph starts, a morph ends, or an egg is cancelled. */
    void onTypeChange( final int loop, final int tag, final String type ) {
        final Integer key = Integer.valueOf( tag );
        final String before = type == null ? typeByTag.get( key ) : typeByTag.put( key, type );
        final Integer owner = ownerByTag.get( key );
        if ( type == null || owner == null )
            return;
        if ( EGG.equals( type ) ) {
            if ( LARVA.equals( before ) )
                openEggs.put( key, new Open( owner.intValue(), loop, null ) );
            return;
        }
        if ( EGG.equals( before ) ) {
            openEggs.remove( key ); // hatched eggs are resolved by their birth; this one was cancelled
            return;
        }
        final Open morph = openMorphs.remove( key );
        if ( morph != null && !type.equals( morph.fromType ) )
            charge( morph.owner, new ZergCharge( morph.startLoop, ZergCharge.Kind.MORPH, type, costOf( type ) ) );
        if ( MORPH_RESULT.containsKey( type ) && before != null )
            openMorphs.put( key, new Open( owner.intValue(), loop, before ) );
    }

    /** {@code UnitDied}: an egg killed before it hatched, or a cocoon killed during its morph, keeps its charge. */
    void onDied( final int loop, final int tag ) {
        final Integer key = Integer.valueOf( tag );
        final Open egg = openEggs.remove( key );
        if ( egg != null )
            charge( egg.owner, new ZergCharge( egg.startLoop, ZergCharge.Kind.EGG, null, null ) );
        final Open morph = openMorphs.remove( key );
        if ( morph != null ) {
            final String result = MORPH_RESULT.get( typeByTag.get( key ) );
            if ( result != null )
                charge( morph.owner, new ZergCharge( morph.startLoop, ZergCharge.Kind.MORPH, result, costOf( result ) ) );
        }
        typeByTag.remove( key );
        ownerByTag.remove( key );
    }

    /** Eggs and cocoons still open at the end are still in production: their money is spent. */
    Map< Integer, List< ZergCharge > > finish() {
        for ( final Open egg : openEggs.values() )
            charge( egg.owner, new ZergCharge( egg.startLoop, ZergCharge.Kind.EGG, null, null ) );
        openEggs.clear();
        for ( final Map.Entry< Integer, Open > entry : openMorphs.entrySet() ) {
            final String result = MORPH_RESULT.get( typeByTag.get( entry.getKey() ) );
            if ( result != null )
                charge( entry.getValue().owner, new ZergCharge( entry.getValue().startLoop, ZergCharge.Kind.MORPH, result, costOf( result ) ) );
        }
        openMorphs.clear();
        final Map< Integer, List< ZergCharge > > result = new LinkedHashMap<>();
        for ( final Map.Entry< Integer, List< ZergCharge > > entry : chargesByPlayer.entrySet() ) {
            final List< ZergCharge > sorted = new ArrayList<>( entry.getValue() );
            Collections.sort( sorted, new Comparator< ZergCharge >() {
                @Override
                public int compare( final ZergCharge left, final ZergCharge right ) {
                    return Integer.compare( left.getLoop(), right.getLoop() );
                }
            } );
            result.put( entry.getKey(), Collections.unmodifiableList( sorted ) );
        }
        return result;
    }

    private void charge( final int owner, final ZergCharge charge ) {
        List< ZergCharge > list = chargesByPlayer.get( Integer.valueOf( owner ) );
        if ( list == null ) {
            list = new ArrayList<>();
            chargesByPlayer.put( Integer.valueOf( owner ), list );
        }
        list.add( charge );
    }

    /** @return minerals plus gas of the unit, or null when the table has no cost for it */
    private Integer costOf( final String unitType ) {
        if ( unitType == null || table == null )
            return null;
        final int[] cost = table.costOf( unitType, baseBuild );
        return cost == null ? null : Integer.valueOf( cost[ 0 ] + cost[ 1 ] );
    }

    /** @return {@code index << 18 | recycle}, as the analyzer and the larva collector build tags, or null */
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
