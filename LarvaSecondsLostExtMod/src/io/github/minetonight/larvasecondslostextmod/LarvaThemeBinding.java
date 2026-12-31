package io.github.minetonight.larvasecondslostextmod;

import java.awt.Component;
import java.awt.event.HierarchyEvent;
import java.awt.event.HierarchyListener;

import javax.swing.JComponent;
import javax.swing.SwingUtilities;

/**
 * Keeps one Larva page in the current theme (Epic 25, 3.4, 3.5). While the page is displayable it listens to the theme manager and
 * repaints on a change; once Scelight drops it (page closed) it stops listening, so a closed page is never held. Each time the page
 * becomes displayable it is themed again, which also colors the scroll pane Scelight wraps around it. Pages that add components later
 * call {@link #refresh(Component)}. The replay and multi pages, bound with {@link #bindWithFontSize}, also follow the font size (Epic 31).
 * EDT only, as the theme changes.
 */
final class LarvaThemeBinding implements LarvaThemeManager.Listener, LarvaThemeManager.FontSizeListener, HierarchyListener {

    /** Client property of a bound page root: its binding. */
    static final String KEY = "larva.theme.binding";

    private final JComponent root;

    private final LarvaThemeManager manager;

    /** Epic 31: the replay and multi pages also follow the font size; the hub does not. */
    private final boolean followsFontSize;

    private boolean listening;

    private LarvaThemeBinding( final JComponent root, final LarvaThemeManager manager, final boolean followsFontSize ) {
        this.root = root;
        this.manager = manager;
        this.followsFontSize = followsFontSize;
    }

    /**
     * Themes the page now and keeps it themed.
     *
     * @return the root, for chaining in the page creators
     */
    static < T extends JComponent > T bind( final T root, final LarvaThemeManager manager ) {
        return bind( root, manager, false );
    }

    /**
     * Themes the page now and keeps it themed and in the chosen font size (Epic 31: the replay and multi pages).
     *
     * @return the root, for chaining in the page creators
     */
    static < T extends JComponent > T bindWithFontSize( final T root, final LarvaThemeManager manager ) {
        return bind( root, manager, true );
    }

    private static < T extends JComponent > T bind( final T root, final LarvaThemeManager manager, final boolean followsFontSize ) {
        if ( root == null || manager == null )
            return root;
        final LarvaThemeBinding binding = new LarvaThemeBinding( root, manager, followsFontSize );
        root.putClientProperty( KEY, binding );
        root.addHierarchyListener( binding );
        binding.update();
        return root;
    }

    /** Themes the components added below a bound page since (a result table, a legend row); no-op outside a bound page. */
    static void refresh( final Component component ) {
        final LarvaThemeBinding binding = of( component );
        if ( binding != null )
            binding.apply();
    }

    /** @return the binding of the page holding the component; {@code null} if none */
    static LarvaThemeBinding of( final Component component ) {
        for ( Component c = component; c != null; c = c.getParent() )
            if ( c instanceof JComponent && ( (JComponent) c ).getClientProperty( KEY ) instanceof LarvaThemeBinding )
                return (LarvaThemeBinding) ( (JComponent) c ).getClientProperty( KEY );
        return null;
    }

    /** @return the page's palette now (Epic 34: the tooltips of its labels and boxes) */
    LarvaPalette palette() {
        return manager.getPalette();
    }

    /** @return the page's text scale now: the chosen font size on the replay and multi pages, {@link LarvaTextScale#ONE} on the hub */
    LarvaTextScale textScale() {
        if ( !followsFontSize )
            return LarvaTextScale.ONE;
        return LarvaTextScale.of( LarvaFontSizes.factor( manager.getFontSize(), LarvaTextApplier.scelightSize() ) );
    }

    boolean isListening() {
        return listening;
    }

    @Override
    public void themeChanged( final LarvaPalette palette ) {
        if ( SwingUtilities.isEventDispatchThread() )
            apply();
        else
            SwingUtilities.invokeLater( new Runnable() {
                @Override
                public void run() {
                    apply();
                }
            } );
    }

    @Override
    public void fontSizeChanged( final int size ) {
        themeChanged( manager.getPalette() );
    }

    @Override
    public void hierarchyChanged( final HierarchyEvent e ) {
        if ( ( e.getChangeFlags() & ( HierarchyEvent.DISPLAYABILITY_CHANGED | HierarchyEvent.PARENT_CHANGED ) ) != 0 )
            update();
    }

    /** Listens while the page is displayable and themes it again (a change made meanwhile is caught up here). */
    private void update() {
        final boolean shouldListen = root.isDisplayable();
        if ( shouldListen && !listening ) {
            manager.addListener( this );
            if ( followsFontSize )
                manager.addFontSizeListener( this );
        } else if ( !shouldListen && listening ) {
            manager.removeListener( this );
            manager.removeFontSizeListener( this );
        }
        listening = shouldListen;
        apply();
    }

    private void apply() {
        LarvaThemeApplier.apply( root, manager.getPalette() );
        if ( followsFontSize )
            LarvaTextApplier.apply( root, manager.getFontSize() );
        root.repaint();
    }
}
