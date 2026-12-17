package io.github.minetonight.larvasecondslostextmod.supply;

import io.github.minetonight.larvasecondslostextmod.queens.ReplayCommandStream;
import hu.scelightapi.sc2.rep.model.IEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Which eggs were overlord eggs, from the players' larva commands (Epic 21, F-12). The tracker names an egg's unit only when it
 * hatches; a killed egg is known from the {@code Larva/<unit>} command of its player 0 to {@link #MATCH_LOOPS} loops before the
 * egg started, whose selection holds that larva. Checked on the corpus: 99.1% precision, 92.7% recall for overlord eggs.
 */
public final class OverlordEggCommands {

    /** Maps a game-event user to the tracker player id. */
    public interface PlayerIds {
        /** @return the player id of the user, or null (observer, unknown) */
        Integer playerIdOfUser( int userId );
    }

    /** One larva command: its loop, the unit it trains and the selected units. */
    public static final class LarvaCommand {

        private final int loop;

        private final String unit;

        private final int[] selection;

        public LarvaCommand( final int loop, final String unit, final int[] selection ) {
            this.loop = loop;
            this.unit = unit;
            this.selection = selection == null ? new int[ 0 ] : selection.clone();
        }

        public int getLoop() {
            return loop;
        }

        public String getUnit() {
            return unit;
        }

        boolean selects( final int tag ) {
            for ( final int selected : selection )
                if ( selected == tag )
                    return true;
            return false;
        }
    }

    /** An egg starts at most this many loops after its command (one command starts eggs over 0 to 3 loops; F-12). */
    static final int MATCH_LOOPS = 8;

    private static final String OVERLORD = "Overlord";

    private static final OverlordEggCommands NONE = new OverlordEggCommands( Collections.< Integer, List< LarvaCommand > >emptyMap(), -1 );

    private final Map< Integer, List< LarvaCommand > > commandsByPlayerId;

    private final int commandsEndLoop;

    private OverlordEggCommands( final Map< Integer, List< LarvaCommand > > commandsByPlayerId, final int commandsEndLoop ) {
        this.commandsByPlayerId = commandsByPlayerId;
        this.commandsEndLoop = commandsEndLoop;
    }

    /** @return commands that know no egg (no game events) */
    public static OverlordEggCommands none() {
        return NONE;
    }

    /**
     * @param commandsByPlayerId larva commands per player id, in loop order
     * @param commandsEndLoop loop of the last command of any player
     */
    public static OverlordEggCommands of( final Map< Integer, List< LarvaCommand > > commandsByPlayerId, final int commandsEndLoop ) {
        return new OverlordEggCommands( new HashMap<>( commandsByPlayerId ), commandsEndLoop );
    }

    /**
     * @param gameEvents the replay's game events; may be null
     * @param deaths {loop, tag} of every death, in order (control groups lose dead units)
     * @param playerIds user to player mapping
     */
    public static OverlordEggCommands collect( final IEvent[] gameEvents, final List< int[] > deaths, final PlayerIds playerIds ) {
        if ( gameEvents == null )
            return NONE;
        final Map< Integer, List< LarvaCommand > > byPlayer = new HashMap<>();
        final int[] endLoop = { -1 };
        ReplayCommandStream.read( gameEvents, deaths, new ReplayCommandStream.Listener() {
            @Override
            public void onCommand( final ReplayCommandStream.Command command ) {
                endLoop[ 0 ] = Math.max( endLoop[ 0 ], command.getLoop() );
                final String ability = command.getAbilityId();
                if ( ability == null || !ability.startsWith( "Larva" ) )
                    return;
                final Integer playerId = playerIds.playerIdOfUser( command.getUserId() );
                if ( playerId == null )
                    return;
                List< LarvaCommand > commands = byPlayer.get( playerId );
                if ( commands == null ) {
                    commands = new ArrayList<>();
                    byPlayer.put( playerId, commands );
                }
                commands.add( new LarvaCommand( command.getLoop(), command.getCommandId(), command.getSelection() ) );
            }
        } );
        return new OverlordEggCommands( byPlayer, endLoop[ 0 ] );
    }

    /**
     * @return true if the latest larva command of the player at most {@link #MATCH_LOOPS} loops before the egg start, whose
     *         selection holds the larva, trains an overlord
     */
    public boolean isOverlordEgg( final int playerId, final int larvaTag, final int eggStartLoop ) {
        final List< LarvaCommand > commands = commandsByPlayerId.get( Integer.valueOf( playerId ) );
        if ( commands == null )
            return false;
        LarvaCommand match = null;
        for ( final LarvaCommand command : commands ) {
            if ( command.getLoop() > eggStartLoop )
                break;
            if ( command.getLoop() >= eggStartLoop - MATCH_LOOPS && command.selects( larvaTag ) )
                match = command;
        }
        return match != null && OVERLORD.equals( match.getUnit() );
    }

    /** @return the loop of the last command of any player, or -1 without game events */
    public int getCommandsEndLoop() {
        return commandsEndLoop;
    }
}
