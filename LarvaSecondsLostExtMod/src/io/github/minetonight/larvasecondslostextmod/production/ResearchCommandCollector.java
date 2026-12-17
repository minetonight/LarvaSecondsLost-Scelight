package io.github.minetonight.larvasecondslostextmod.production;

import io.github.minetonight.larvasecondslostextmod.queens.ReplayCommandStream;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The research commands and queue cancels of the players (2026-12-17), for the research still running at the end, which has no {@code Upgrade}
 * event. A research command names its upgrade ({@code Forge / ProtossGroundWeaponsLevel2}); a cancel is a queue command ({@code que5},
 * CancelLast) with the structure selected.
 */
public final class ResearchCommandCollector {

    /** A research command or a cancel, with the selected unit tags. */
    public static final class Order {

        private final int loop;

        /** The upgrade; null for a cancel. */
        private final String upgrade;

        private final int[] selection;

        public Order( final int loop, final String upgrade, final int[] selection ) {
            this.loop = loop;
            this.upgrade = upgrade;
            this.selection = selection.clone();
        }

        public int getLoop() {
            return loop;
        }

        /** @return the upgrade, or null for a cancel */
        public String getUpgrade() {
            return upgrade;
        }

        public boolean isCancel() {
            return upgrade == null;
        }

        public boolean selects( final int tag ) {
            for ( final int selected : selection )
                if ( selected == tag )
                    return true;
            return false;
        }
    }

    private final TrainTimeTable table;

    private final Map< Integer, List< Order > > ordersByUserId = new HashMap<>();

    public ResearchCommandCollector( final TrainTimeTable table ) {
        this.table = table;
    }

    /** @return the listener collecting the user's research commands and cancels */
    public ReplayCommandStream.Listener commandListener( final int userId ) {
        return new ReplayCommandStream.Listener() {
            @Override
            public void onCommand( final ReplayCommandStream.Command command ) {
                if ( command.getUserId() == userId )
                    ResearchCommandCollector.this.onCommand( command.getUserId(), command.getLoop(), command.getAbilityId(), command.getCommandId(),
                            command.getSelection() );
            }
        };
    }

    /** Takes one command: a research of a known upgrade, a queue cancel, or nothing. */
    void onCommand( final int userId, final int loop, final String abilityId, final String commandId, final int[] selection ) {
        final boolean research = commandId != null && table.researchStructureOf( commandId ) != null;
        final boolean cancel = !research && abilityId != null && abilityId.toLowerCase().startsWith( "que" );
        if ( !research && !cancel )
            return;
        List< Order > orders = ordersByUserId.get( Integer.valueOf( userId ) );
        if ( orders == null ) {
            orders = new ArrayList<>();
            ordersByUserId.put( Integer.valueOf( userId ), orders );
        }
        orders.add( new Order( loop, research ? commandId : null, selection ) );
    }

    /** @return the user's research commands and cancels, in game order */
    public List< Order > ordersOf( final int userId ) {
        final List< Order > orders = ordersByUserId.get( Integer.valueOf( userId ) );
        return orders == null ? Collections.< Order >emptyList() : Collections.unmodifiableList( orders );
    }
}
