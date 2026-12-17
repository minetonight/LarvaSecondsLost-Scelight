package io.github.minetonight.larvasecondslostextmod;

import java.awt.Component;

/**
 * The actions behind the three hub buttons. The hub component depends only on this interface; the page navigator
 * provides the implementation (placeholder until E17-S06 and E17-S14 land).
 */
interface LarvaHubActions {

    /** "Open Replay...": choose one replay and open it on its own sub-page. */
    void openReplay( Component parent );

    /** "Analyze Latest Replay": open the most recent replay on its own sub-page. */
    void analyzeLatestReplay();

    /** "Multi Analyze Replays...": choose several replays and aggregate them for the target races, with the game kind filter (E23-S21). */
    void startMultiAnalysis( Component parent, LarvaMultiAnalysisOptions options );

}
