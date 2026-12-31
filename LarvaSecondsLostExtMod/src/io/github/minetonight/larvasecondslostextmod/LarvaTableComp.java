package io.github.minetonight.larvasecondslostextmod;

import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.MouseEvent;

import javax.swing.JComponent;
import javax.swing.JToolTip;

/** Swing wrapper around {@link LarvaTablePainter} for use in layouts (multi-analysis page). */
@SuppressWarnings("serial")
final class LarvaTableComp extends JComponent {

    private final LarvaTablePainter painter = new LarvaTablePainter();

    private LarvaTableViewModel model;

    /** The palette of the last {@link #setPalette}, for the tooltip (Epic 34). */
    private LarvaPalette palette = LarvaPalette.LIGHT;

    /** Places the rank tooltips above their cell (Epic 34). */
    private final LarvaToolTips.Anchor tipAnchor = new LarvaToolTips.Anchor();

    /** Creates a table in the single-replay look (CR-1.2: the only look). */
    LarvaTableComp( final LarvaTableViewModel model ) {
        setOpaque( false );
        this.model = model;
        updateTooltipRegistration();
    }

    /** Registers with the tooltip manager only while some cell has a rank tooltip (Epic 27). */
    private void updateTooltipRegistration() {
        setToolTipText( model != null && model.hasCellTooltips() ? "" : null );
    }

    /** The rank sentence of the cell under the mouse, if it has one (Epic 27). */
    @Override
    public String getToolTipText( final MouseEvent event ) {
        final LarvaTablePainter.CellTooltip tip = cellTooltipAt( event.getPoint() );
        return tip == null ? null : LarvaRanking.tooltipHtml( tip.text );
    }

    /** The tooltip in the page's colors and font size, as on the replay page (Epic 34). */
    @Override
    public JToolTip createToolTip() {
        return LarvaToolTips.create( this, super.createToolTip(), palette, painter.getTextScale() );
    }

    /** The tooltip opens above its cell, as on the replay page (Epic 34). */
    @Override
    public Point getToolTipLocation( final MouseEvent event ) {
        final LarvaTablePainter.CellTooltip tip = cellTooltipAt( event.getPoint() );
        return tipAnchor.above( this, event, tip == null ? null : LarvaRanking.tooltipHtml( tip.text ), tip == null ? null : tip.bounds );
    }

    /** @return the cell with a tooltip at the point; null for none */
    private LarvaTablePainter.CellTooltip cellTooltipAt( final Point point ) {
        if ( model == null || !model.hasCellTooltips() )
            return null;
        final Insets insets = getInsets();
        for ( final LarvaTablePainter.CellTooltip tip : painter.cellTooltips( getFontMetrics( getFont() ), model, insets.left, insets.top ) )
            if ( tip.bounds.contains( point ) )
                return tip;
        return null;
    }

    /** Paints with the palette from now on (EDT only, Epic 25). */
    void setPalette( final LarvaPalette palette ) {
        this.palette = palette;
        painter.setPalette( palette );
        repaint();
    }

    /** Lays the table out for the font size choice from now on (EDT only, Epic 31); the font itself is set with {@link #setFont}. */
    void setTextScale( final LarvaTextScale text ) {
        if ( text.equals( painter.getTextScale() ) )
            return;
        painter.setTextScale( text );
        revalidate();
        repaint();
    }

    LarvaTextScale getTextScale() {
        return painter.getTextScale();
    }

    /** Replaces the shown model (EDT only). */
    void setModel( final LarvaTableViewModel model ) {
        this.model = model;
        updateTooltipRegistration();
        revalidate();
        repaint();
    }

    LarvaTableViewModel getModel() {
        return model;
    }

    @Override
    public Dimension getPreferredSize() {
        if ( isPreferredSizeSet() )
            return super.getPreferredSize();

        final Insets insets = getInsets();
        final FontMetrics fm = getFontMetrics( getFont() );
        final Dimension size = model == null ? new Dimension() : painter.measure( fm, model );
        return new Dimension( size.width + insets.left + insets.right, size.height + insets.top + insets.bottom );
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    @Override
    protected void paintComponent( final Graphics g_ ) {
        super.paintComponent( g_ );
        if ( model == null )
            return;

        final Graphics2D g = (Graphics2D) g_.create();
        try {
            g.setRenderingHint( RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON );
            g.setFont( getFont() );
            final Insets insets = getInsets();
            painter.paint( g, g.getFontMetrics(), model, insets.left, insets.top, getWidth() - insets.left - insets.right - 1 );
        }
        finally {
            g.dispose();
        }
    }
}
