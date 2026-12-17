package io.github.minetonight.larvasecondslostextmod;

import hu.scelightapi.service.IGuiFactory;
import hu.scelightapibase.gui.comp.IFileChooser;
import hu.scelightapibase.service.log.ILogger;

import java.awt.Component;
import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.swing.JFileChooser;
import javax.swing.filechooser.FileFilter;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * File choosers of the hub and the replay pages (single and multi selection). Each remembers the folder of its last confirmed selection
 * (CR-1.5); both open with the view and sort order they had when one of them last closed (4.1). EDT only.
 */
final class LarvaReplayFileChooser {

    private static final String REPLAY_SUFFIX = ".sc2replay";

    private final IGuiFactory guiFactory;
    private final LarvaChooserMemory memory;
    private final ILogger logger;

    LarvaReplayFileChooser( final IGuiFactory guiFactory, final LarvaChooserMemory memory, final ILogger logger ) {
        this.guiFactory = guiFactory;
        this.memory = memory;
        this.logger = logger;
    }

    /**
     * Creates the single-replay chooser, not shown yet (so a dev command can inspect it). Start folder: the remembered folder
     * of {@code Open Replay...} if it still exists, else the folder of the last detected replay, else Scelight's default.
     *
     * @param lastDetectedReplayPath last replay reported by the monitor; may be <code>null</code>
     */
    IFileChooser newReplayChooser( final Path lastDetectedReplayPath ) {
        final IFileChooser fileChooser = guiFactory.newFileChooser();
        fileChooser.asFileChooser().setFileSelectionMode( JFileChooser.FILES_ONLY );
        fileChooser.asFileChooser().setFileFilter( replayFilter() );
        applyStartFolder( fileChooser, LarvaChooserMemory.Kind.OPEN_REPLAY, lastDetectedReplayPath );
        return fileChooser;
    }

    /**
     * Shows the single-replay chooser and remembers the folder of a confirmed selection (CR-1.5) and the layout (4.1).
     *
     * @param parent dialog parent
     * @param lastDetectedReplayPath last replay reported by the monitor; may be <code>null</code>
     * @return the chosen replay, or <code>null</code> if the user cancelled (the folder memory is untouched)
     */
    Path chooseReplay( final Component parent, final Path lastDetectedReplayPath ) {
        final IFileChooser fileChooser = newReplayChooser( lastDetectedReplayPath );
        if ( JFileChooser.APPROVE_OPTION != showWithLayout( fileChooser.asFileChooser(), parent ) )
            return null;
        final Path selected = fileChooser.getSelectedPath();
        rememberSelection( LarvaChooserMemory.Kind.OPEN_REPLAY, selected );
        return selected;
    }

    /**
     * Creates the multi-selection chooser (E17-S14, FR-5, OQ-9): multi-select, files only, filter {@code *.SC2Replay}.
     * Start folder as in {@link #newReplayChooser(Path)} but with its own memory. Not shown yet, so it can be inspected headlessly.
     *
     * @param lastDetectedReplayPath last replay reported by the monitor; may be <code>null</code>
     */
    IFileChooser newMultiChooser( final Path lastDetectedReplayPath ) {
        final IFileChooser fileChooser = guiFactory.newFileChooser();
        configureMultiChooser( fileChooser.asFileChooser() );
        applyStartFolder( fileChooser, LarvaChooserMemory.Kind.MULTI_ANALYSIS, lastDetectedReplayPath );
        return fileChooser;
    }

    private void applyStartFolder( final IFileChooser fileChooser, final LarvaChooserMemory.Kind kind, final Path lastDetectedReplayPath ) {
        final Path start = memory.resolveStartFolder( kind, lastDetectedReplayPath );
        if ( start != null )
            fileChooser.setCurrentFolder( start );
    }

    /**
     * The one place a confirmed selection reaches the memory; the dev command {@code chooser-folder-confirm} calls it too.
     *
     * @param kind which chooser was confirmed
     * @param selectedFile a selected file (its folder is remembered); null is ignored
     */
    void rememberSelection( final LarvaChooserMemory.Kind kind, final Path selectedFile ) {
        memory.remember( kind, selectedFile );
    }

    /**
     * Shows a chooser in the remembered layout and remembers its layout when it closes, confirmed or cancelled (4.1).
     *
     * @return the chooser's answer, as {@link JFileChooser#showOpenDialog(Component)}
     */
    private int showWithLayout( final JFileChooser chooser, final Component parent ) {
        final LarvaChooserLayoutBinding layout = bindLayout( chooser );
        final int answer = chooser.showOpenDialog( parent );
        rememberLayout( layout );
        return answer;
    }

    /**
     * Puts the remembered layout on a chooser that is not shown yet. The layout is an extra: if Swing refuses it, the chooser opens
     * as Swing makes it and the failure is logged.
     *
     * @return the binding; <code>null</code> if binding failed
     */
    LarvaChooserLayoutBinding bindLayout( final JFileChooser chooser ) {
        try {
            final LarvaChooserLayoutBinding binding = LarvaChooserLayoutBinding.bind( chooser, memory.getLayout() );
            if ( !binding.isSupported() )
                logger.debug( "[larva-hub] this file chooser has no List and Details views; its layout is not remembered" );
            return binding;
        } catch ( final RuntimeException e ) {
            logger.error( "[larva-hub] could not apply the remembered file chooser layout; the chooser opens in its default layout", e );
            return null;
        }
    }

    /**
     * The one place a closed chooser's layout reaches the memory; the dev command {@code chooser-dialog} uses the real dialogs.
     *
     * @param layout the chooser's binding; <code>null</code> (binding failed) is ignored
     */
    void rememberLayout( final LarvaChooserLayoutBinding layout ) {
        if ( layout != null )
            memory.rememberLayout( layout.current() );
    }

    /** @return the memory of folders and layout (dev commands {@code chooser-folder-state}, {@code chooser-layout-state}) */
    LarvaChooserMemory getMemory() {
        return memory;
    }

    /** Applies the multi-selection settings to a chooser. */
    static void configureMultiChooser( final JFileChooser chooser ) {
        chooser.setMultiSelectionEnabled( true );
        chooser.setFileSelectionMode( JFileChooser.FILES_ONLY );
        chooser.setFileFilter( replayFilter() );
    }

    /**
     * Shows the multi-selection chooser and remembers the folder of a confirmed selection (CR-1.5) and the layout (4.1).
     *
     * @param parent dialog parent
     * @param lastDetectedReplayPath last replay reported by the monitor; may be <code>null</code>
     * @return the chosen replay files in chooser order; empty if the user cancelled or chose no replay (AC-5.2)
     */
    List< Path > chooseReplays( final Component parent, final Path lastDetectedReplayPath ) {
        final JFileChooser chooser = newMultiChooser( lastDetectedReplayPath ).asFileChooser();
        if ( JFileChooser.APPROVE_OPTION != showWithLayout( chooser, parent ) )
            return new ArrayList< Path >();
        final List< Path > paths = replayPaths( chooser.getSelectedFiles() );
        if ( !paths.isEmpty() )
            rememberSelection( LarvaChooserMemory.Kind.MULTI_ANALYSIS, paths.get( 0 ) );
        return paths;
    }

    /** @return the selected files that really are replays (a typed name can bypass the filter), as absolute paths, in order */
    static List< Path > replayPaths( final File[] selected ) {
        final List< Path > paths = new ArrayList< Path >();
        if ( selected == null )
            return paths;
        for ( final File file : selected )
            if ( file != null && file.getName().toLowerCase( Locale.ROOT ).endsWith( REPLAY_SUFFIX ) )
                paths.add( file.toPath().toAbsolutePath() );
        return paths;
    }

    private static FileFilter replayFilter() {
        return new FileNameExtensionFilter( "StarCraft II Replay (*.SC2Replay)", "SC2Replay", "sc2replay" );
    }

}
