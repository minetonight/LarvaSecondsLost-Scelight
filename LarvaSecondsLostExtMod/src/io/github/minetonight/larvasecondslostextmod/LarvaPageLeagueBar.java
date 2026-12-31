package io.github.minetonight.larvasecondslostextmod;

import java.awt.FlowLayout;
import java.util.List;
import java.util.Locale;

import javax.swing.Box;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * The replay page's league and tier (Epic 27, S15): {@code Players without an MMR:  League: [icon Gold ▾] tier [2 ▾]} when a player of
 * the page has no MMR (customs, vs AI, tournaments); it shows the page's own choice, else the Larva hub's league. A complete choice goes
 * to the {@link Listener}, which re-rates the page; the hub's setting never changes here. When every player has an MMR (ladder games,
 * S18) the boxes are locked and show the league and tier of the page's first player's MMR: {@code 3,121 MMR:  League: [Platinum] tier [2]}.
 * EDT only.
 */
@SuppressWarnings( "serial" )
final class LarvaPageLeagueBar extends JPanel {

    static final String LABEL = "Players without an MMR:";

    static final String HINT = "Ranks the players without an MMR (customs, vs AI, tournaments) at this league, on this page only. "
            + "The league on the Larva hub stays as it is.";

    static final String MMR_HINT = "The league and tier of the MMR in this replay; the rankings compare with players at that MMR.";

    /** Told about a complete choice of the page (EDT). */
    interface Listener {
        void pageLeagueChosen( LarvaLeagueTier tier );
    }

    private final LarvaLeaguePicker picker;

    private final JLabel label = new LarvaToolTipLabel( LABEL );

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

    /**
     * Shows the page's league: changeable for a report with a player without an MMR; locked at the MMR's league when every player has
     * one; hidden without a report.
     */
    void showFor( final LarvaAnalysisReport report ) {
        if ( report == null || report.getRaceByPlayerName().isEmpty() ) {
            setVisible( false );
            picker.setLocked( false );
            picker.setChoice( null );
            return;
        }
        setVisible( true );
        if ( report.hasPlayerWithoutMmr() ) {
            label.setText( LABEL );
            setHint( HINT );
            picker.setLocked( false );
            picker.setChoice( shownChoice( report ) );
            return;
        }
        final LarvaPlayerMmr mmr = report.getPlayerMmr( firstPlayer( report ) );
        label.setText( String.format( Locale.ROOT, "%,d MMR:", Integer.valueOf( mmr.getMmr() ) ) );
        setHint( mmrHint( report ) );
        picker.setChoice( mmr.getLeagueTier() );
        picker.setLocked( true );
    }

    private void setHint( final String hint ) {
        label.setToolTipText( hint );
        picker.setToolTipText( hint );
    }

    /** @return the page's first player: its first Zerg, else its first player */
    static String firstPlayer( final LarvaAnalysisReport report ) {
        final List< String > zerg = report.getPlayerNamesOfRace( LarvaRace.ZERG );
        return zerg.isEmpty() ? report.getRaceByPlayerName().keySet().iterator().next() : zerg.get( 0 );
    }

    /** @return {@link #MMR_HINT} and every player's MMR, as {@code Alpha: 3,450 MMR (Platinum 2, Europe).} */
    static String mmrHint( final LarvaAnalysisReport report ) {
        final StringBuilder hint = new StringBuilder( "<html>" ).append( MMR_HINT );
        for ( final String name : report.getRaceByPlayerName().keySet() ) {
            final LarvaPlayerMmr mmr = report.getPlayerMmr( name );
            hint.append( "<br>" ).append( LarvaTimelineModelBuilder.escapeTooltipText( name ) ).append( ": " ).append( String.format( Locale.ROOT, "%,d MMR (%s, %s).",
                    Integer.valueOf( mmr.getMmr() ), mmr.getLeagueTier(), mmr.getServerText() ) );
        }
        return hint.append( "</html>" ).toString();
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
