package io.github.minetonight.larvasecondslostextmod;

import java.nio.file.Path;

/** {@link LarvaAggregationSource} on top of one {@link ReplaySummaryService} (not thread-safe: one instance per worker). */
final class LarvaServiceAggregationSource implements LarvaAggregationSource {

    static final String SOURCE_DESCRIPTION = "Multi analysis";

    private final ReplaySummaryService service;

    LarvaServiceAggregationSource( final ReplaySummaryService service ) {
        this( service, LarvaMultiAnalysisOptions.DEFAULT );
    }

    /**
     * @param service the worker's own service
     * @param options the run's target races: the Terran and Protoss analysis runs only if one of them is a target (E23-S22)
     */
    LarvaServiceAggregationSource( final ReplaySummaryService service, final LarvaMultiAnalysisOptions options ) {
        this.service = service;
        service.setTerranProtossAnalysis( options.hasTerranOrProtoss() );
    }

    @Override
    public LarvaAggregationGameRecord readMetadata( final Path replayFile ) {
        return service.readMetadataForAggregation( replayFile );
    }

    @Override
    public LarvaAggregationGameRecord analyze( final Path replayFile ) {
        return service.analyzeForAggregation( replayFile, SOURCE_DESCRIPTION );
    }
}
