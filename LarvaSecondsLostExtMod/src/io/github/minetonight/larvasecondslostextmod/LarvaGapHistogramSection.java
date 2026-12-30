package io.github.minetonight.larvasecondslostextmod;

import io.github.minetonight.larvasecondslostextmod.gaps.GapKind;
import io.github.minetonight.larvasecondslostextmod.gaps.PlayerGaps;

import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The gap histograms of a replay page (Epic 29): where each player's histogram goes (right of the metrics table, or below it when the
 * page is too narrow, D-06), what its two dropdowns chose, and their clicks. The page paints through it and forwards the mouse.
 */
final class LarvaGapHistogramSection {

    /** Space between the table's right edge and the histogram. */
    static final int TABLE_GAP = 16;

    /** Space between the table and a histogram below it. */
    static final int BELOW_GAP = 10;

    private final LarvaGapHistogramPainter painter = new LarvaGapHistogramPainter();

    private Map< String, PlayerGaps > gapsByPlayer = Collections.emptyMap();

    private final Map< String, GapKind > kindByPlayer = new HashMap<>();

    /** The chosen phase; a player without an entry shows all phases. */
    private final Map< String, LarvaGamePhase > phaseByPlayer = new HashMap<>();

    /** The dropdowns of the last paint. */
    private final List< Combo > combos = new ArrayList<>();

    /** The open dropdown, or null; it stays open across paints. */
    private Combo open;

    /** The open dropdown's options as last painted. */
    private List< Rectangle > optionBounds = Collections.emptyList();

    /** A painted dropdown: whose and which. */
    private static final class Combo {

        final String player;

        final boolean kindCombo;

        final Rectangle bounds;

        Combo( final String player, final boolean kindCombo, final Rectangle bounds ) {
            this.player = player;
            this.kindCombo = kindCombo;
            this.bounds = bounds;
        }

        boolean sameAs( final Combo other ) {
            return other != null && player.equals( other.player ) && kindCombo == other.kindCombo;
        }
    }

    void setPalette( final LarvaPalette palette ) {
        painter.setPalette( palette );
    }

    /** Sets the text scale of the next paint (Epic 31): the histogram's width and its height below a table grow with the text. */
    void setTextScale( final LarvaTextScale text ) {
        painter.setTextScale( text );
    }

    private int histogramWidth() {
        return painter.getTextScale().px( LarvaGapHistogramPainter.WIDTH );
    }

    private int heightBelowTable() {
        final LarvaTextScale text = painter.getTextScale();
        return text.px( BELOW_GAP ) + text.px( LarvaGapHistogramPainter.HEIGHT_BELOW );
    }

    /** Shows a new replay's gaps: every player starts at the race's main gap and all phases, every dropdown closed. */
    void setGaps( final Map< String, PlayerGaps > gapsByPlayer ) {
        this.gapsByPlayer = gapsByPlayer == null ? Collections.< String, PlayerGaps > emptyMap() : gapsByPlayer;
        kindByPlayer.clear();
        phaseByPlayer.clear();
        open = null;
        optionBounds = Collections.emptyList();
    }

    /** @return true when the player has a histogram */
    boolean has( final String player ) {
        return gapsByPlayer.containsKey( player );
    }

    /** @return the player's chosen gap; null without a histogram */
    GapKind kindOf( final String player ) {
        final PlayerGaps gaps = gapsByPlayer.get( player );
        if ( gaps == null )
            return null;
        final GapKind kind = kindByPlayer.get( player );
        return kind == null ? gaps.getDefaultKind() : kind;
    }

    /** @return the player's chosen phase; null for all phases */
    LarvaGamePhase phaseOf( final String player ) {
        return phaseByPlayer.get( player );
    }

    /**
     * Chooses what a player's histogram shows (the dropdowns, dev commands, tests).
     *
     * @param phase null for all phases
     * @return false when the player has no histogram or not that gap
     */
    boolean select( final String player, final GapKind kind, final LarvaGamePhase phase ) {
        final PlayerGaps gaps = gapsByPlayer.get( player );
        if ( gaps == null || !gaps.getKinds().contains( kind ) )
            return false;
        kindByPlayer.put( player, kind );
        if ( phase == null )
            phaseByPlayer.remove( player );
        else
            phaseByPlayer.put( player, phase );
        return true;
    }

    /**
     * @param rightEdge the rightmost x the page paints to
     * @return the histogram's left beside the table; -1 when it does not fit there
     */
    int besideLeft( final FontMetrics fm, final LarvaTablePainter tablePainter, final LarvaTableViewModel table, final int tableLeft,
            final int rightEdge ) {
        final int left = tableLeft + tablePainter.measure( fm, table ).width + painter.getTextScale().px( TABLE_GAP );
        return left + histogramWidth() <= rightEdge ? left : -1;
    }

    /** @return the height the player's histogram adds below the table: 0 beside it or without one */
    int heightBelow( final String player, final FontMetrics fm, final LarvaTablePainter tablePainter, final LarvaTableViewModel table,
            final int tableLeft, final int rightEdge ) {
        if ( !has( player ) || besideLeft( fm, tablePainter, table, tableLeft, rightEdge ) >= 0 )
            return 0;
        return heightBelowTable();
    }

    /** Forgets the dropdowns of the last paint; called before each paint. */
    void startPaint() {
        combos.clear();
    }

    /**
     * Paints the player's histogram beside the table, or below it.
     *
     * @return the height it adds below the table, as {@link #heightBelow}
     */
    int paint( final Graphics2D g, final FontMetrics fm, final String player, final LarvaTablePainter tablePainter, final LarvaTableViewModel table,
            final int tableLeft, final int tableTop, final int tableHeight, final int rightEdge, final LarvaSupplyRailPainter.Hotspots hotspots ) {
        final PlayerGaps gaps = gapsByPlayer.get( player );
        if ( gaps == null )
            return 0;
        final int besideLeft = besideLeft( fm, tablePainter, table, tableLeft, rightEdge );
        final boolean beside = besideLeft >= 0;
        final int left = beside ? besideLeft : tableLeft;
        final int top = beside ? tableTop : tableTop + tableHeight + painter.getTextScale().px( BELOW_GAP );
        final int width = beside ? histogramWidth() : Math.min( histogramWidth(), rightEdge - tableLeft );
        final int height = beside ? tableHeight : painter.getTextScale().px( LarvaGapHistogramPainter.HEIGHT_BELOW );
        painter.paint( g, fm, gaps, kindOf( player ), phaseOf( player ), left, top, width, height, new LarvaGapHistogramPainter.Hotspots() {
            @Override
            public void add( final Rectangle bounds, final String tooltip ) {
                hotspots.add( bounds, tooltip );
            }

            @Override
            public void combo( final Rectangle bounds, final boolean kindCombo ) {
                combos.add( new Combo( player, kindCombo, bounds ) );
            }
        } );
        return beside ? 0 : heightBelowTable();
    }

    /** Paints the open dropdown's options over the page, last; their area shows no tooltip of what lies under it. */
    void paintOpenOptions( final Graphics2D g, final FontMetrics fm, final LarvaSupplyRailPainter.Hotspots hotspots ) {
        final Combo painted = paintedOpen();
        if ( painted == null ) {
            optionBounds = Collections.emptyList();
            return;
        }
        optionBounds = painter.paintOptions( g, fm, painted.bounds, options( painted ), selectedIndex( painted ) );
        if ( !optionBounds.isEmpty() ) {
            final Rectangle first = optionBounds.get( 0 );
            final Rectangle last = optionBounds.get( optionBounds.size() - 1 );
            hotspots.add( new Rectangle( first.x, first.y, first.width, last.y + last.height - first.y ), null );
        }
    }

    /** @return true while a dropdown is open */
    boolean isOpen() {
        return open != null;
    }

    /**
     * Handles a click: an option of the open dropdown chooses it; a click elsewhere closes the dropdown; a click on a dropdown opens it.
     *
     * @return true when the click was the histogram's (the page repaints and does nothing else with it)
     */
    boolean click( final Point point ) {
        if ( open != null ) {
            final Combo painted = paintedOpen();
            if ( painted != null )
                for ( int i = 0; i < optionBounds.size(); i++ )
                    if ( optionBounds.get( i ).contains( point ) )
                        choose( painted, i );
            final Combo clicked = comboAt( point );
            open = clicked != null && !clicked.sameAs( open ) && optionIndexAt( point ) < 0 ? clicked : null;
            return true;
        }
        open = comboAt( point );
        return open != null;
    }

    /** @return true over a dropdown or an open option, where the cursor is a hand */
    boolean isClickable( final Point point ) {
        return comboAt( point ) != null || optionIndexAt( point ) >= 0;
    }

    private int optionIndexAt( final Point point ) {
        if ( open == null )
            return -1;
        for ( int i = 0; i < optionBounds.size(); i++ )
            if ( optionBounds.get( i ).contains( point ) )
                return i;
        return -1;
    }

    private void choose( final Combo combo, final int index ) {
        final PlayerGaps gaps = gapsByPlayer.get( combo.player );
        if ( gaps == null )
            return;
        if ( combo.kindCombo )
            select( combo.player, gaps.getKinds().get( index ), phaseOf( combo.player ) );
        else
            select( combo.player, kindOf( combo.player ), index == 0 ? null : LarvaGamePhase.values()[ index - 1 ] );
    }

    private List< String > options( final Combo combo ) {
        return combo.kindCombo ? LarvaGapHistogramPainter.kindOptions( gapsByPlayer.get( combo.player ) ) : LarvaGapHistogramPainter.phaseOptions();
    }

    private int selectedIndex( final Combo combo ) {
        if ( combo.kindCombo )
            return gapsByPlayer.get( combo.player ).getKinds().indexOf( kindOf( combo.player ) );
        final LarvaGamePhase phase = phaseOf( combo.player );
        return phase == null ? 0 : phase.ordinal() + 1;
    }

    /** @return the open dropdown as painted last; null when closed or not painted */
    private Combo paintedOpen() {
        if ( open == null )
            return null;
        for ( final Combo combo : combos )
            if ( combo.sameAs( open ) )
                return combo;
        return null;
    }

    private Combo comboAt( final Point point ) {
        for ( final Combo combo : combos )
            if ( combo.bounds.contains( point ) )
                return combo;
        return null;
    }
}
