package io.github.minetonight.larvasecondslostextmod;

import java.awt.FlowLayout;

import javax.swing.Box;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * The replay page's league and tier (Epic 27, S15): {@code Players without an MMR:  League: [icon Gold ▾] tier [2 ▾]}. Shown only when a
 * player of the page has no MMR (customs, vs AI, tournaments); it shows the page's own choice, else the Larva hub's league. A complete
 * choice goes to the {@link Listener}, which re-rates the page; the hub's setting never changes here. EDT only.
 */
@SuppressWarnings( "serial" )
final class LarvaPageLeagueBar extends JPanel {

    static final String LABEL = "Players without an MMR:";

    static final String HINT = "Ranks the players without an MMR (customs, vs AI, tournaments) at this league, on this page only. "
            + "The league on the Larva hub stays as it is.";

    /** Told about a complete choice of the page (EDT). */
    interface Listener {
        void pageLeagueChosen( LarvaLeagueTier tier );
    }

    private final LarvaLeaguePicker picker;

    private final JLabel label = new JLabel( LABEL );

    /**
     * @param icons the league icons; {@code null}: names only
     * @param listener told about each complete choice
     */
    LarvaPageLeagueBar( final LarvaLeaguePicker.Icons icons, final Listener listener ) {
        super( new FlowLayout( FlowLayout.LEFT, 0, 0 ) );
        picker = new LarvaLeaguePicker( icons );
        label.setToolTipText( HINT );
        picker.setToolTipText( HINT );
        add( label );
        add( Box.createHorizontalStrut( 10 ) );
        add( picker );
        picker.addListener( new LarvaLeaguePicker.Listener() {
            @Override
            public void leagueChosen( final LarvaLeagueTier tier ) {
                if ( tier != null ) // an incomplete choice (a league whose tier is not picked yet) keeps the page's ranks
                    listener.pageLeagueChosen( tier );
            }
        } );
        setVisible( false );
    }

    /** Shows the bar for a report with a player without an MMR, with the page's league; hides it otherwise. */
    void showFor( final LarvaAnalysisReport report ) {
        final boolean shown = report != null && report.hasPlayerWithoutMmr();
        setVisible( shown );
        picker.setChoice( shown ? shownChoice( report ) : null );
    }

    /** @return the page's own choice, else the hub's league; null without either */
    static LarvaLeagueTier shownChoice( final LarvaAnalysisReport report ) {
        final LarvaLeagueTier chosen = report.getPageLeague().getChosen();
        return chosen != null ? chosen : LarvaHubLeague.get();
    }

    LarvaLeaguePicker getPicker() {
        return picker;
    }
}
