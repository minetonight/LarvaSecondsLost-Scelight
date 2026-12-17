package io.github.minetonight.larvasecondslostextmod;

import io.github.minetonight.larvasecondslostextmod.supply.SupplyAnalyzer;
import hu.scelightapi.sc2.rep.repproc.IRepProcessor;
import hu.scelightapi.sc2.rep.repproc.IUser;

/**
 * Players, users and teams of a replay for the supply analysis (Epic 21): the same user → player mapping as
 * {@code queens/QueenEvidenceCollector}, teams from the lobby slots.
 */
final class LarvaSupplyPlayerInfo implements SupplyAnalyzer.PlayerInfo {

    private final IRepProcessor repProc;

    LarvaSupplyPlayerInfo( final IRepProcessor repProc ) {
        this.repProc = repProc;
    }

    @Override
    public Integer playerIdOfUser( final int userId ) {
        final IUser[] usersByUserId = repProc.getUsersByUserId();
        final IUser[] usersByPlayerId = repProc.getUsersByPlayerId();
        if ( usersByUserId == null || usersByPlayerId == null || userId < 0 || userId >= usersByUserId.length || usersByUserId[ userId ] == null )
            return null;
        for ( int playerId = 0; playerId < usersByPlayerId.length; playerId++ )
            if ( usersByPlayerId[ playerId ] == usersByUserId[ userId ] )
                return Integer.valueOf( playerId );
        return null;
    }

    @Override
    public boolean areAllies( final int playerId, final int otherPlayerId ) {
        if ( playerId == otherPlayerId )
            return true;
        final Integer team = teamOf( playerId );
        return team != null && team.equals( teamOf( otherPlayerId ) );
    }

    private Integer teamOf( final int playerId ) {
        final IUser[] usersByPlayerId = repProc.getUsersByPlayerId();
        if ( usersByPlayerId == null || playerId < 0 || playerId >= usersByPlayerId.length || usersByPlayerId[ playerId ] == null )
            return null;
        final IUser user = usersByPlayerId[ playerId ];
        try {
            return user.getSlot() == null ? null : user.getSlot().getTeamId();
        } catch ( final RuntimeException e ) {
            return null;
        }
    }
}
