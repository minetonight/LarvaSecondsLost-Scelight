package io.github.minetonight.larvasecondslostextmod;

import hu.scelightapibase.gui.comp.multipage.IPageDisposedListener;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.nio.file.Path;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.SwingConstants;

/**
 * Content of one single-replay sub-page, bound to exactly one replay through its {@link LarvaReplayPageController}.
 * It only renders what the controller tells it (EDT only); it never starts an analysis by itself (no auto-latest).
 */
@SuppressWarnings("serial")
public class LarvaReplayPageComp extends JPanel implements LarvaReplayPageView, IPageDisposedListener {

    /** Owning external module. */
    private final LarvaSecondsLostModule module;

    /** State holder of this page. */
    private final LarvaReplayPageController controller;

    /** Behavior of the Open Replay and Analyze Latest buttons (same as on the hub). */
    private final LarvaHubActions actions;

    /** Header line: the replay's players, map, winners, length and date, or the busy and error states (E23-S28). */
    private final JLabel statusLabel;

    /** Plain text of the header line, for the dev command {@code page-text}. */
    private String statusText = LarvaReplayHeaderText.READY;

    /** Timeline preview component. */
    private final LarvaTimelinePreviewComp timelinePreviewComp;

    /** The timeline's title and the legend icons of the replay's races. */
    private final JPanel titleRow = new JPanel( new FlowLayout( FlowLayout.LEFT, 6, 0 ) );

    private java.util.List< LarvaRace > legendRaces = java.util.Collections.emptyList();

    /** The page's league and tier for the players without an MMR (Epic 27, S15); hidden for a ladder game. */
    private final LarvaPageLeagueBar leagueBar;


    /**
     * Creates the component and renders the controller's current state (the component is created lazily, so the
     * analysis may already be finished).
     *
     * @param module owning external module
     * @param controller state holder of this page
     * @param actions behavior of the Open Replay and Analyze Latest buttons
     */
    LarvaReplayPageComp( final LarvaSecondsLostModule module, final LarvaReplayPageController controller, final LarvaHubActions actions ) {
        super( new BorderLayout( 10, 10 ) );

        this.module = module;
        this.controller = controller;
        this.actions = actions;

        statusLabel = new LarvaToolTipLabel( LarvaReplayHeaderText.READY, module.getLarvaIcon().get(), SwingConstants.LEADING );
        timelinePreviewComp = new LarvaTimelinePreviewComp();
        timelinePreviewComp.setRaceIcons( new LarvaScelightRaceIcons() ); // Epic 35
        leagueBar = new LarvaPageLeagueBar( new LarvaScelightLeagueIcons(), new LarvaPageLeagueBar.Listener() {
            @Override
            public void pageLeagueChosen( final LarvaLeagueTier tier ) {
                controller.choosePageLeague( tier );
            }
        } );

        buildGui();
        controller.attach( this );
    }

    /** Closing the page: pending results of this page are dropped from now on. */
    @Override
    public void pageDisposed() {
        controller.dispose();
    }

    /** @return the header line text, for the dev command {@code page-text} */
    String getStatusText() {
        return statusText;
    }

    /** Sets the header line (wrapping HTML) and its tooltip. */
    private void setStatus( final String text, final String tooltip ) {
        statusText = text;
        statusLabel.setText( LarvaReplayHeaderText.html( text ) );
        statusLabel.setToolTipText( tooltip );
    }

    /**
     * Builds the page UI.
     */
    private void buildGui() {
        setBorder( BorderFactory.createEmptyBorder( 12, 12, 12, 12 ) );

        final JLabel helpLabel = LarvaThemedPopupIcon.label(
                module.guiFactory.newHelpIcon( LarvaThemedHtml.of( module.getHelpContent(), module.getThemeManager() ) ), module.getThemeManager() );
        final JPanel headerPanel = new JPanel( new BorderLayout( 10, 10 ) );
        headerPanel.add( statusLabel, BorderLayout.CENTER );
        headerPanel.add( helpLabel, BorderLayout.EAST );

        // one row (maintainer, 2026-12-30): the buttons, the page's league (Epic 27, S15: only for a game with a player without an MMR),
        // then the timelines' title and a legend per race of the replay behind its tip icon (E23-S28)
        final JPanel buttonRow = new JPanel( new FlowLayout( FlowLayout.LEFT, 8, 0 ) );
        buttonRow.add( createOpenReplayButton() );
        buttonRow.add( createAnalyzeLatestReplayButton() );
        buttonRow.add( createRefreshButton() );
        buttonRow.add( Box.createHorizontalStrut( 16 ) );
        buttonRow.add( leagueBar );
        buttonRow.add( Box.createHorizontalStrut( 16 ) );
        buttonRow.add( titleRow );
        setLegendRaces( java.util.Collections.< LarvaRace >emptyList() );

        final JPanel northPanel = new JPanel( new BorderLayout( 0, 8 ) );
        northPanel.add( headerPanel, BorderLayout.NORTH );
        northPanel.add( buttonRow, BorderLayout.CENTER );

        final JPanel timelinePanel = new JPanel( new BorderLayout( 0, 4 ) );
        timelinePanel.add( timelinePreviewComp, BorderLayout.CENTER );

        add( northPanel, BorderLayout.NORTH );
        add( timelinePanel, BorderLayout.CENTER );
    }

    /**
     * Creates the button used to pick a replay file manually; the replay opens on a new page (or focuses its page).
     *
     * @return the configured button
     */
    private JButton createOpenReplayButton() {
        final JButton button = new JButton( "Open Replay..." );
        button.addActionListener( new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed( final java.awt.event.ActionEvent event ) {
                actions.openReplay( LarvaReplayPageComp.this );
            }
        } );

        return button;
    }

    /**
     * Creates the button used to analyze the latest replay that Scelight would consider current, on a new page.
     *
     * @return the configured button
     */
    private JButton createAnalyzeLatestReplayButton() {
        final JButton button = new JButton( "Analyze Latest Replay" );
        button.addActionListener( new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed( final java.awt.event.ActionEvent event ) {
                actions.analyzeLatestReplay();
            }
        } );

        return button;
    }

    /**
     * Creates the button used to re-analyze this page's replay in place.
     *
     * @return the configured button
     */
    private JButton createRefreshButton() {
        final JButton button = new JButton( "Refresh Current Replay" );
        button.addActionListener( new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed( final java.awt.event.ActionEvent event ) {
                controller.requestAnalysis( LarvaModuleHubActions.SOURCE_REFRESH );
            }
        } );

        return button;
    }

    /**
     * Shows a busy state while replay analysis is running.
     *
     * @param replayFile replay being analyzed
     * @param sourceDescription source of the request
     */
    @Override
    public void showBusy( final Path replayFile, final String sourceDescription ) {
        if ( !requireEdt( "showBusy" ) )
            return;
        setStatus( LarvaReplayHeaderText.busy( replayFile ), null );
        timelinePreviewComp.setTimelineModel( null );
        leagueBar.showFor( null );
    }

    /**
     * Displays a replay summary on the page.
     *
     * @param summary replay summary to display
     */
    @Override
    public void showSummary( final LarvaReplayPageSummary summary ) {
        if ( !requireEdt( "showSummary" ) )
            return;
        setStatus( LarvaReplayHeaderText.header( summary.getReplaySummary() ), String.valueOf( summary.getReplaySummary().getReplayFile() ) );
        timelinePreviewComp.setTimelineModel( summary.getTimelineModel() );
        final LarvaAnalysisReport report = summary.getTimelineModel() == null ? null : summary.getTimelineModel().getLarvaAnalysisReport();
        setLegendRaces( LarvaTimelineLegend.racesOf( report == null ? null : report.getRaceByPlayerName().values() ) );
        leagueBar.showFor( summary.getLarvaAnalysisReport() );
    }

    /**
     * Shows the same replay with new ranks (Epic 27, S15): the page's or the hub's league changed.
     *
     * @param summary the re-rated summary
     */
    @Override
    public void showRerated( final LarvaReplayPageSummary summary ) {
        if ( !requireEdt( "showRerated" ) )
            return;
        timelinePreviewComp.setReratedTimelineModel( summary.getTimelineModel() );
        leagueBar.showFor( summary.getLarvaAnalysisReport() );
    }

    /** Shows the title, then a legend tip icon and the race's name for each race (Zerg, Terran, Protoss order). */
    private void setLegendRaces( final java.util.List< LarvaRace > races ) {
        legendRaces = races;
        titleRow.removeAll();
        titleRow.add( new JLabel( LarvaTimelineModelBuilder.TITLE ) );
        for ( int i = 0; i < races.size(); i++ ) {
            titleRow.add( Box.createHorizontalStrut( i == 0 ? 12 : 6 ) );
            titleRow.add( LarvaThemedPopupIcon.label(
                    module.guiFactory.newTipIcon( LarvaThemedHtml.of( module.getLegendContent( races.get( i ) ), module.getThemeManager() ) ),
                    module.getThemeManager() ) );
            titleRow.add( new JLabel( LarvaTimelineLegend.labelOf( races.get( i ) ) ) );
        }
        LarvaThemeBinding.refresh( titleRow ); // Epic 25: the new labels in the page's theme
        titleRow.revalidate();
        titleRow.repaint();
    }

    /** @return the races whose legend icons the title row shows; for dev commands */
    java.util.List< LarvaRace > getLegendRaces() {
        return legendRaces;
    }

    /**
     * Displays an error state on the page.
     *
     * @param replayFile replay file that failed to analyze
     * @param sourceDescription source of the request
     * @param errorMessage error message to show
     */
    @Override
    public void showError( final Path replayFile, final String sourceDescription, final String errorMessage ) {
        if ( !requireEdt( "showError" ) )
            return;
        // the details pane was the error's only place: the line shows the reason cut short, the tooltip all of it
        setStatus( LarvaReplayHeaderText.error( errorMessage ), LarvaReplayHeaderText.errorTooltip( replayFile, errorMessage ) );
        timelinePreviewComp.setTimelineModel( null );
        leagueBar.showFor( null );
    }

    /** Component methods must only run on the EDT (AC-9); a violation is logged and the update skipped. */
    private boolean requireEdt( final String operation ) {
        if ( SwingUtilities.isEventDispatchThread() )
            return true;
        module.logger.error( "[larva-replay] " + operation + " called off the EDT on thread '" + Thread.currentThread().getName() + "'; ignored" );
        return false;
    }

    /** @return the page's league bar (dev command {@code page-league}, Epic 27) */
    LarvaPageLeagueBar getLeagueBar() {
        return leagueBar;
    }

    /** @return the timeline component (dev snapshots, Epic 21) */
    LarvaTimelinePreviewComp getTimelinePreviewComp() {
        return timelinePreviewComp;
    }
}
