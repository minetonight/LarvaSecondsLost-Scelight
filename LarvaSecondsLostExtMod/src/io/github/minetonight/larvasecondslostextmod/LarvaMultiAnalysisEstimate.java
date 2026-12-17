package io.github.minetonight.larvasecondslostextmod;

/** Size guard of the multi analysis (E17-S14, OQ-14): above {@link #CONFIRM_THRESHOLD} files the user must confirm. */
final class LarvaMultiAnalysisEstimate {

    /** More selected files than this need a confirmation (OQ-14). */
    static final int CONFIRM_THRESHOLD = 500;

    /** Measured full-analysis cost per replay, S02 (about 17 ms mean, rounded up generously). */
    static final long ESTIMATED_MS_PER_REPLAY = 50L;

    /**
     * Extra cost per replay of the Terran and Protoss analysis (E23-S22), which runs only when Terran or Protoss is a target race. Measured
     * on 50 TvZ and PvZ ladder replays (2026-12-15, headless, full analysis of each): 0.4 to 0.75 s more per run, 8 to 15 ms per replay;
     * rounded up.
     */
    static final long ESTIMATED_TERRAN_PROTOSS_MS_PER_REPLAY = 20L;

    /** Worker threads of the batch runner (S02: one is enough). */
    static final int WORKER_COUNT = 1;

    private static final long MS_PER_MINUTE = 60000L;

    private LarvaMultiAnalysisEstimate() {
    }

    /** @return <code>true</code> if this many files need the confirm dialog */
    static boolean needsConfirmation( final int fileCount ) {
        return fileCount > CONFIRM_THRESHOLD;
    }

    /** @return the estimated run time of the default run (Zerg) in whole minutes, rounded up, at least 1 */
    static long estimatedMinutes( final int fileCount ) {
        return estimatedMinutes( fileCount, LarvaMultiAnalysisOptions.DEFAULT );
    }

    /** @return the estimated run time in whole minutes, rounded up, at least 1; Terran or Protoss targets add their analysis */
    static long estimatedMinutes( final int fileCount, final LarvaMultiAnalysisOptions options ) {
        final long perReplay = ESTIMATED_MS_PER_REPLAY + ( options.hasTerranOrProtoss() ? ESTIMATED_TERRAN_PROTOSS_MS_PER_REPLAY : 0L );
        final long totalMs = fileCount * perReplay / WORKER_COUNT;
        return Math.max( 1L, ( totalMs + MS_PER_MINUTE - 1L ) / MS_PER_MINUTE );
    }

    /** @return the text of the confirm dialog of the default run, e.g. {@code Analyze 501 replays? Estimated time: ~1 min.} */
    static String confirmMessage( final int fileCount ) {
        return confirmMessage( fileCount, LarvaMultiAnalysisOptions.DEFAULT );
    }

    /** @return the text of the confirm dialog, e.g. {@code Analyze 501 replays? Estimated time: ~1 min.} */
    static String confirmMessage( final int fileCount, final LarvaMultiAnalysisOptions options ) {
        return "Analyze " + fileCount + " replays? Estimated time: ~" + estimatedMinutes( fileCount, options ) + " min.";
    }
}
