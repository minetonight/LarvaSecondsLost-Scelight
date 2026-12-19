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
 * CancelLast) with the structure selected. Every other command whose button index starts a research on some structure
 * ({@link TrainTimeTable#isResearchButton}) is kept as a button order (2026-12-19): Scelight names some research buttons wrongly or not at
 * all; {@link ResearchIntervals} resolves the button by the structures selected.
 */
public final class ResearchCommandCollector {

    /** A research command or a cancel, with the selected unit tags. */
    public static final class Order {

        private final int loop;

        /** The upgrade; null for a cancel or a button order. */
        private final String upgrade;

        /** The command's button index; -1 when unknown. */
        private final int button;

        private final int[] selection;

        public Order( final int loop, final String upgrade, final int[] selection ) {
            this( loop, upgrade, -1, selection );
        }

        /** @param button the command's button index, -1 when unknown */
        public Order( final int loop, final String upgrade, final int button, final int[] selection ) {
            this.loop = loop;
            this.upgrade = upgrade;
            this.button = button;
            this.selection = selection.clone();
        }

        /** @return a command that names no research, by its button index */
        public static Order button( final int loop, final int button, final int[] selection ) {
            return new Order( loop, null, button, selection );
        }

        /** @return the same command, naming the upgrade its button starts */
        public Order named( final String research ) {
            return new Order( loop, research, button, selection );
        }

        public int getLoop() {
            return loop;
        }

        /** @return the upgrade, or null for a cancel or a button order */
        public String getUpgrade() {
            return upgrade;
        }

        public boolean isCancel() {
            return upgrade == null && button < 0;
        }

        /** @return true for a command that names no research, only its button */
        public boolean isButton() {
            return upgrade == null && button >= 0;
        }

        public int getButton() {
            return button;
        }

        /** @return the selected unit tags */
        public int[] getSelection() {
            return selection.clone();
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
                            command.getRawCmdIndex(), command.getSelection() );
            }
        };
    }

    /** Takes one command: a research of a known upgrade, a queue cancel, or nothing. */
    void onCommand( final int userId, final int loop, final String abilityId, final String commandId, final int[] selection ) {
        onCommand( userId, loop, abilityId, commandId, -1, selection );
    }

    /** Takes one command: a research of a known upgrade, a queue cancel, a research button without a name, or nothing. */
    void onCommand( final int userId, final int loop, final String abilityId, final String commandId, final int rawCmdIndex,
            final int[] selection ) {
        final boolean research = commandId != null && table.researchStructureOf( commandId ) != null;
        final boolean cancel = !research && abilityId != null && abilityId.toLowerCase().startsWith( "que" );
        final boolean button = !research && !cancel && rawCmdIndex >= 0 && table.isResearchButton( rawCmdIndex );
        if ( !research && !cancel && !button )
            return;
        List< Order > orders = ordersByUserId.get( Integer.valueOf( userId ) );
        if ( orders == null ) {
            orders = new ArrayList<>();
            ordersByUserId.put( Integer.valueOf( userId ), orders );
        }
        orders.add( button ? Order.button( loop, rawCmdIndex, selection )
                : new Order( loop, research ? commandId : null, research ? rawCmdIndex : -1, selection ) );
    }

    /** @return the user's research commands and cancels, in game order */
    public List< Order > ordersOf( final int userId ) {
        final List< Order > orders = ordersByUserId.get( Integer.valueOf( userId ) );
        return orders == null ? Collections.< Order >emptyList() : Collections.unmodifiableList( orders );
    }
}
