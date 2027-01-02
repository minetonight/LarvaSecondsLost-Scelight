package io.github.minetonight.larvasecondslostextmod.archon;

import hu.scelightapi.sc2.rep.factory.IRepParserEngine;
import hu.scelightapi.sc2.rep.model.IReplay;
import hu.scelightapi.sc2.rep.repproc.IRepProcessor;
import hu.scelightapibase.bean.IVersionBean;

import java.nio.file.Path;

/**
 * Scelight's parser engine with archon replays made readable (Epic 37, D-02, D-03): they come back as a game between players
 * ({@link ArchonGame}), also those Scelight's processor crashes on. Every other replay comes back as Scelight returned it.
 */
public final class ArchonAwareParserEngine implements IRepParserEngine {

    private final IRepParserEngine engine;

    /** @param engine Scelight's engine */
    public ArchonAwareParserEngine( final IRepParserEngine engine ) {
        if ( engine == null )
            throw new IllegalArgumentException( "Replay parser engine is required." );
        this.engine = engine;
    }

    @Override
    public IVersionBean getRepParserEngineVersionBean() {
        return engine.getRepParserEngineVersionBean();
    }

    @Override
    public IVersionBean getRepProcessorVersionBean() {
        return engine.getRepProcessorVersionBean();
    }

    @Override
    public IVersionBean getRepProcCacheVersionBean() {
        return engine.getRepProcCacheVersionBean();
    }

    /** @return Scelight's replay, unchanged */
    @Override
    public IReplay parseReplay( final Path file ) {
        return engine.parseReplay( file );
    }

    @Override
    public IRepProcessor parseAndWrapReplay( final Path file ) {
        return adapt( file, engine.parseAndWrapReplay( file ) );
    }

    @Override
    public IRepProcessor getRepProc( final Path file ) {
        return adapt( file, engine.getRepProc( file ) );
    }

    private IRepProcessor adapt( final Path file, final IRepProcessor processor ) {
        if ( processor != null )
            return ArchonGame.isArchon( processor.getReplay() ) ? new ArchonGame( processor.getReplay() ).asProcessor( file, processor ) : processor;
        // no processor: a broken file, or an archon lobby Scelight's processor fails on although the replay can be parsed
        final IReplay replay = engine.parseReplay( file );
        return ArchonGame.isArchon( replay ) ? new ArchonGame( replay ).asProcessor( file, null ) : null;
    }
}
