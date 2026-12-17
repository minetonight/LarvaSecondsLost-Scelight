package io.github.minetonight.larvasecondslostextmod.production;

import io.github.minetonight.larvasecondslostextmod.queens.ReplayCommandStream;
import hu.scelightapi.sc2.rep.model.IEvent;
import hu.scelightapi.sc2.rep.model.trackerevents.ITrackerEvents;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * The warp-ins of every player and the warp-in commands of one user (epic 23, 3.4): the {@code UnitInit} of a gateway unit is a warp-in
 * (units from a gateway come as {@code UnitBorn}); the command is ability {@code WarpGate} in the same loop, with the warp gates
 * selected. A warp-in that dies before its {@code UnitDone} was killed while warping in (F-20).
 */
public final class WarpInCollector {

    /** The units a warp gate warps in. */
    public static final Set< String > WARPABLE = Collections.unmodifiableSet( new HashSet<>( Arrays.asList( "Zealot", "Adept", "Stalker", "Sentry",
            "HighTemplar", "DarkTemplar" ) ) );

    /** The command ability of a warp-in, as {@code ReplayCommandStream} names it. */
    public static final String WARP_GATE_ABILITY = "WarpGate";

    private final Map< Integer, List< WarpIn > > warpInsByPlayerId = new LinkedHashMap<>();

    /** Warp-ins still warping in, by unit tag. */
    private final Map< Integer, WarpIn > warping = new HashMap<>();

    /** The loop a warp-in died while warping in, by unit tag. */
    private final Map< Integer, Integer > killedByTag = new HashMap<>();

    private final Map< Integer, Map< Integer, List< int[] > > > selectionsByUserId = new LinkedHashMap<>();

    /** A {@code UnitInit}; anything but a gateway unit is ignored. */
    public void onUnitInit( final int playerId, final WarpIn warpIn ) {
        if ( !WARPABLE.contains( warpIn.getUnitType() ) )
            return;
        List< WarpIn > warpIns = warpInsByPlayerId.get( Integer.valueOf( playerId ) );
        if ( warpIns == null ) {
            warpIns = new ArrayList<>();
            warpInsByPlayerId.put( Integer.valueOf( playerId ), warpIns );
        }
        warpIns.add( warpIn );
        warping.put( Integer.valueOf( warpIn.getUnitTag() ), warpIn );
    }

    /** A {@code UnitDone}: the warp-in finished. */
    public void onUnitDone( final int unitTag ) {
        warping.remove( Integer.valueOf( unitTag ) );
    }

    /** A {@code UnitDied}: a warp-in still warping in was killed. */
    public void onUnitDied( final int loop, final int unitTag ) {
        if ( warping.remove( Integer.valueOf( unitTag ) ) != null )
            killedByTag.put( Integer.valueOf( unitTag ), Integer.valueOf( loop ) );
    }

    /** Feeds one tracker event; anything but a gateway unit's {@code UnitInit} is ignored. */
    public void onEvent( final IEvent event ) {
        final int id = event.getId();
        if ( id != ITrackerEvents.ID_UNIT_INIT && id != ITrackerEvents.ID_UNIT_DONE && id != ITrackerEvents.ID_UNIT_DIED )
            return;
        final Object index = event.get( "unitTagIndex" );
        final Object recycle = event.get( "unitTagRecycle" );
        if ( !( index instanceof Number ) || !( recycle instanceof Number ) )
            return;
        final int tag = ( (Number) index ).intValue() << 18 | ( (Number) recycle ).intValue();
        if ( id == ITrackerEvents.ID_UNIT_DONE ) {
            onUnitDone( tag );
            return;
        }
        if ( id == ITrackerEvents.ID_UNIT_DIED ) {
            onUnitDied( event.getLoop(), tag );
            return;
        }
        final Object type = event.get( "unitTypeName" );
        final Object player = event.get( "controlPlayerId" );
        if ( type != null && player instanceof Number )
            onUnitInit( ( (Number) player ).intValue(), new WarpIn( event.getLoop(), tag, type.toString() ) );
    }

    /** A warp-in command of a user: the selection at its loop. */
    public void onWarpCommand( final int userId, final int loop, final int[] selection ) {
        Map< Integer, List< int[] > > byLoop = selectionsByUserId.get( Integer.valueOf( userId ) );
        if ( byLoop == null ) {
            byLoop = new TreeMap<>();
            selectionsByUserId.put( Integer.valueOf( userId ), byLoop );
        }
        List< int[] > selections = byLoop.get( Integer.valueOf( loop ) );
        if ( selections == null ) {
            selections = new ArrayList<>();
            byLoop.put( Integer.valueOf( loop ), selections );
        }
        selections.add( selection == null ? new int[ 0 ] : selection.clone() );
    }

    /** @return a listener that keeps the user's warp-in commands */
    public ReplayCommandStream.Listener commandListener( final int userId ) {
        return new ReplayCommandStream.Listener() {
            @Override
            public void onCommand( final ReplayCommandStream.Command command ) {
                if ( command.getUserId() == userId && WARP_GATE_ABILITY.equals( command.getAbilityId() ) )
                    onWarpCommand( userId, command.getLoop(), command.getSelection() );
            }
        };
    }

    /** @return the player's warp-ins in loop order, each with the loop it was killed while warping in */
    public List< WarpIn > warpInsOf( final int playerId ) {
        final List< WarpIn > warpIns = warpInsByPlayerId.get( Integer.valueOf( playerId ) );
        if ( warpIns == null )
            return Collections.emptyList();
        final List< WarpIn > result = new ArrayList<>( warpIns.size() );
        for ( final WarpIn warpIn : warpIns ) {
            final Integer killed = killedByTag.get( Integer.valueOf( warpIn.getUnitTag() ) );
            result.add( killed == null ? warpIn : new WarpIn( warpIn.getLoop(), warpIn.getUnitTag(), warpIn.getUnitType(), killed.intValue() ) );
        }
        return Collections.unmodifiableList( result );
    }

    /** @return the selections of the user's warp-in commands by loop */
    public Map< Integer, List< int[] > > selectionsOf( final int userId ) {
        final Map< Integer, List< int[] > > byLoop = selectionsByUserId.get( Integer.valueOf( userId ) );
        return byLoop == null ? Collections.< Integer, List< int[] > >emptyMap() : Collections.unmodifiableMap( byLoop );
    }
}
