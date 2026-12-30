package io.github.minetonight.larvasecondslostextmod;

import java.nio.file.Path;

/**
 * What a {@link LarvaReplayPageController} needs from the (lazily created) page component. All methods are called
 * on the EDT only.
 */
interface LarvaReplayPageView {

    /** Shows the busy state while the replay is analyzed. */
    void showBusy( Path replayFile, String sourceDescription );

    /** Shows the finished analysis. */
    void showSummary( LarvaReplayPageSummary summary );

    /**
     * Shows the same analysis with new ranks (Epic 27, S15: the page's or the hub's league changed): the time lines, the gap choices
     * and the open groups stay.
     */
    void showRerated( LarvaReplayPageSummary summary );

    /** Shows the error state of a failed analysis. */
    void showError( Path replayFile, String sourceDescription, String errorMessage );

}
