package io.github.minetonight.larvasecondslostextmod.archon;

import hu.scelightapi.sc2.rep.model.details.IPlayer;

import java.util.List;

/**
 * Further interface of the {@link IPlayer} that stands for an archon team (Epic 37): the people behind it. A player without this interface is
 * one person, in an archon game too.
 */
public interface ArchonTeamPlayer {

    /** @return the partners' own entries of the replay details, in lobby order; at least two */
    List< IPlayer > getPartners();
}
