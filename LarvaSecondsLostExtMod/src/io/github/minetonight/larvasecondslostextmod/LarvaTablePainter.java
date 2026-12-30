package io.github.minetonight.larvasecondslostextmod;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;

/**
 * Paints a {@link LarvaTableViewModel} as a grid table: header row, zebra body rows, centered phase cells.
 *
 * <p>All colors, paddings, minimum widths and baselines were moved unchanged from the former
 * <code>LarvaTimelinePreviewComp.drawPhaseTable</code>. The caller sets the font and rendering hints.</p>
 *
 * <p>The look is the single-replay look everywhere (one line per cell, CR-1.2): the multi-analysis page uses exactly the same
 * painter. The metric column is as wide as the widest row label (or the corner label), so no label ever wraps; a table
 * that is wider than its space is scrolled by the page, never squeezed.</p>
 *
 * <p>A cell may have a bold part ({@link LarvaTableViewModel#getBold(int, int)}); it is measured and centered with it.</p>
 */
final class LarvaTablePainter {

    /** Header height in pixels. */
    static final int HEADER_HEIGHT = 20;

    /** Body row height in pixels. */
    static final int ROW_HEIGHT = 18;

    /** Height of the optional title line above the table. */
    static final int TITLE_HEIGHT = 18;

    /** Padding left and right of a text in a cell. */
    private static final int CELL_PADDING = 8;

    /** Minimum width of a data column. */
    private static final int MIN_DATA_COLUMN_WIDTH = 58;

    /** The colors to paint with (Epic 25); the light theme until the page sets its own. */
    private LarvaPalette palette = LarvaPalette.LIGHT;

    /** The font size choice (Epic 31): heights, baselines, paddings and minimum widths follow the text; {@link LarvaTextScale#ONE} by default. */
    private LarvaTextScale text = LarvaTextScale.ONE;

    /** Sets the colors of the next paint. */
    void setPalette( final LarvaPalette palette ) {
        this.palette = palette;
    }

    /** Sets the text scale of the next measure and paint (Epic 31). */
    void setTextScale( final LarvaTextScale text ) {
        this.text = text == null ? LarvaTextScale.ONE : text;
    }

    LarvaTextScale getTextScale() {
        return text;
    }

    /** @return the header height at the text scale */
    int headerHeight() {
        return text.px( HEADER_HEIGHT );
    }

    /** @return the body row height at the text scale */
    int rowHeight() {
        return text.px( ROW_HEIGHT );
    }

    /** @return the height of the header and the rows (no title) at the text scale */
    int tableHeight( final LarvaTableViewModel model ) {
        return headerHeight() + rowHeight() * model.getRowCount();
    }

    private static final int MIN_TABLE_WIDTH = 220;

    private static final int HEADER_BASELINE = 14;

    private static final int ROW_BASELINE = 13;

    private static final int TITLE_BASELINE = 13;

    /**
     * Measures the bounding box of the painted table (title included), including the one-pixel grid line right and below.
     *
     * @param fm font metrics of the font used for painting
     * @param model model
     * @return size to reserve; width is the natural width (at least 220), unconstrained by any maximum, or the title's when that is
     *         wider (the title is painted in the same font and is never cut)
     */
    Dimension measure( final FontMetrics fm, final LarvaTableViewModel model ) {
        final int[] columnWidths = resolveColumnWidths( fm, model );
        final int tableWidth = Math.max( text.px( MIN_TABLE_WIDTH ), naturalTableWidth( fm, model, resolveMetricColumnWidth( fm, model ), columnWidths ) ) + 1;
        final int titleWidth = model.hasTitle() ? fm.stringWidth( model.getTitle() ) : 0;
        return new Dimension( Math.max( tableWidth, titleWidth ), titleOffset( model ) + rowTops( model )[ model.getRowCount() ] + 1 );
    }

    /**
     * Paints the table.
     *
     * @param g graphics (font and color are changed)
     * @param fm font metrics of the graphics' font
     * @param model model
     * @param left left edge
     * @param top top edge (of the title when there is one)
     * @param maxWidth maximum width the table may fill (the fill is clamped to it, but never below 220)
     * @return the painted layout height (title + header + rows, without the final grid pixel); 146 for the 7-row phase table
     */
    int paint( final Graphics2D g, final FontMetrics fm, final LarvaTableViewModel model, final int left, final int top, final int maxWidth ) {
        final int metricColumnWidth = resolveMetricColumnWidth( fm, model );
        final int[] columnWidths = resolveColumnWidths( fm, model );
        final int tableWidth = Math.min( Math.max( text.px( MIN_TABLE_WIDTH ), naturalTableWidth( fm, model, metricColumnWidth, columnWidths ) ),
                Math.max( text.px( MIN_TABLE_WIDTH ), maxWidth ) );
        final int titleOffset = titleOffset( model );
        final int tableTop = top + titleOffset;
        final int[] rowTops = rowTops( model );
        final int tableHeight = rowTops[ model.getRowCount() ];

        if ( titleOffset > 0 ) {
            g.setColor( palette.tableText );
            g.drawString( model.getTitle(), left, top + text.px( TITLE_BASELINE ) );
        }

        final int[] columnX = new int[ model.getColumnCount() + 2 ];
        columnX[ 0 ] = left;
        columnX[ 1 ] = left + metricColumnWidth;
        for ( int column = 0; column < columnWidths.length; column++ )
            columnX[ column + 2 ] = columnX[ column + 1 ] + columnWidths[ column ];

        paintBackground( g, model, rowTops, left, tableTop, tableWidth );
        paintGrid( g, model, rowTops, columnX, tableTop, tableWidth );
        paintTexts( g, fm, model, rowTops, columnX, columnWidths, left, tableTop );
        return titleOffset + tableHeight;
    }

    /**
     * @return the bounds of each column header as {@link #paint} lays it out (the metric column not included), for header tooltips
     */
    java.util.List< java.awt.Rectangle > headerBounds( final FontMetrics fm, final LarvaTableViewModel model, final int left, final int top ) {
        final int[] columnWidths = resolveColumnWidths( fm, model );
        final java.util.List< java.awt.Rectangle > bounds = new java.util.ArrayList<>();
        int x = left + resolveMetricColumnWidth( fm, model );
        final int tableTop = top + titleOffset( model );
        for ( final int columnWidth : columnWidths ) {
            bounds.add( new java.awt.Rectangle( x, tableTop, columnWidth, text.px( HEADER_HEIGHT ) ) );
            x += columnWidth;
        }
        return bounds;
    }

    /** A cell's bounds and its tooltip. Immutable. */
    static final class CellTooltip {

        final java.awt.Rectangle bounds;

        final String text;

        CellTooltip( final java.awt.Rectangle bounds, final String text ) {
            this.bounds = bounds;
            this.text = text;
        }
    }

    /**
     * @return the bounds and tooltip of every cell with a tooltip (Epic 27, S13: the ranks), as {@link #paint} lays it out
     */
    java.util.List< CellTooltip > cellTooltips( final FontMetrics fm, final LarvaTableViewModel model, final int left, final int top ) {
        final java.util.List< CellTooltip > out = new java.util.ArrayList<>();
        if ( !model.hasCellTooltips() )
            return out;
        final int[] columnWidths = resolveColumnWidths( fm, model );
        final int[] rowTops = rowTops( model );
        final int tableTop = top + titleOffset( model );
        final int cellsLeft = left + resolveMetricColumnWidth( fm, model );
        int cellsWidth = 0;
        for ( final int columnWidth : columnWidths )
            cellsWidth += columnWidth;
        for ( int row = 0; row < model.getRowCount(); row++ ) {
            final int rowTop = tableTop + rowTops[ row ];
            final int rowHeight = rowTops[ row + 1 ] - rowTops[ row ];
            if ( model.isMergedRow( row ) ) {
                if ( model.getMergedTooltip( row ) != null )
                    out.add( new CellTooltip( new java.awt.Rectangle( cellsLeft, rowTop, cellsWidth, rowHeight ), model.getMergedTooltip( row ) ) );
                continue;
            }
            int x = cellsLeft;
            for ( int column = 0; column < columnWidths.length; column++ ) {
                final String tooltip = model.getCellTooltip( row, column );
                if ( tooltip != null )
                    out.add( new CellTooltip( new java.awt.Rectangle( x, rowTop, columnWidths[ column ], rowHeight ), tooltip ) );
                x += columnWidths[ column ];
            }
        }
        return out;
    }

    private void paintBackground( final Graphics2D g, final LarvaTableViewModel model, final int[] rowTops, final int left, final int top,
            final int tableWidth ) {
        g.setColor( palette.tableRow );
        g.fillRect( left, top, tableWidth, rowTops[ model.getRowCount() ] );
        g.setColor( palette.tableHeader );
        g.fillRect( left, top, tableWidth, rowTops[ 0 ] );
        for ( int row = 0; row < model.getRowCount(); row++ ) {
            if ( row % 2 == 1 ) {
                g.setColor( palette.tableAltRow );
                g.fillRect( left, top + rowTops[ row ], tableWidth, rowTops[ row + 1 ] - rowTops[ row ] );
            }
        }
    }

    private void paintGrid( final Graphics2D g, final LarvaTableViewModel model, final int[] rowTops, final int[] columnX, final int top,
            final int tableWidth ) {
        final int left = columnX[ 0 ];
        final int tableHeight = rowTops[ rowTops.length - 1 ];
        g.setColor( palette.tableGrid );
        g.drawRect( left, top, tableWidth, tableHeight );
        // the line after the label column runs down the whole table; the lines between data columns break over merged rows
        if ( columnX.length > 2 )
            g.drawLine( columnX[ 1 ], top, columnX[ 1 ], top + tableHeight );
        int from = 0;
        for ( int row = 0; row <= model.getRowCount(); row++ ) {
            if ( row < model.getRowCount() && !model.isMergedRow( row ) )
                continue;
            final int to = rowTops[ row ];
            if ( to > from )
                for ( int i = 2; i < columnX.length - 1; i++ )
                    g.drawLine( columnX[ i ], top + from, columnX[ i ], top + to );
            if ( row < model.getRowCount() )
                from = rowTops[ row + 1 ];
        }
        for ( final int rowTop : rowTops )
            g.drawLine( left, top + rowTop, left + tableWidth, top + rowTop );
    }

    private void paintTexts( final Graphics2D g, final FontMetrics fm, final LarvaTableViewModel model, final int[] rowTops, final int[] columnX,
            final int[] columnWidths, final int left, final int top ) {
        g.setColor( palette.tableText );
        g.drawString( model.getCornerLabel(), left + text.px( CELL_PADDING ), top + text.px( HEADER_BASELINE ) );
        for ( int column = 0; column < columnWidths.length; column++ ) {
            final String header = model.getColumnHeader( column );
            if ( header != null )
                g.drawString( header, centeredX( fm, columnX[ column + 1 ], columnWidths[ column ], header ), top + text.px( HEADER_BASELINE ) );
        }

        for ( int row = 0; row < model.getRowCount(); row++ ) {
            final int baseline = top + rowTops[ row ] + text.px( ROW_BASELINE );
            g.setColor( palette.tableText );
            if ( model.getRowLabel( row ) != null )
                g.drawString( model.getRowLabel( row ), left + text.px( CELL_PADDING ), baseline );
            if ( model.isMergedRow( row ) ) {
                drawMerged( g, fm, model.getMergedText( row ), model.getMergedBolds( row ), columnX[ 1 ] + text.px( CELL_PADDING ), baseline );
                continue;
            }
            for ( int column = 0; column < columnWidths.length; column++ ) {
                final String cell = model.getCell( row, column );
                final LarvaTableViewModel.Bold bold = model.getBold( row, column );
                final int x = columnX[ column + 1 ] + columnWidths[ column ] / 2 - textWidth( fm, cell, bold ) / 2;
                drawCell( g, fm, cell, bold, x, baseline, rankColor( bold ) );
                g.setColor( palette.tableText );
            }
        }
    }

    private static int centeredX( final FontMetrics fm, final int columnLeft, final int columnWidth, final String text ) {
        return columnLeft + columnWidth / 2 - fm.stringWidth( text ) / 2;
    }

    /** @return the color of a bold part's direction (Epic 27, S13), or null for the table's text color */
    private Color rankColor( final LarvaTableViewModel.Bold bold ) {
        return bold == null ? null : palette.rankColor( bold.direction );
    }

    /** Draws a cell text, its bold part (if any) in the bold variant of the font, in its color when given. */
    private static void drawCell( final Graphics2D g, final FontMetrics fm, final String text, final LarvaTableViewModel.Bold bold,
            final int x, final int baseline, final Color boldColor ) {
        if ( bold == null ) {
            g.drawString( text, x, baseline );
            return;
        }
        final Font regular = g.getFont();
        final String before = text.substring( 0, bold.start );
        final String boldPart = text.substring( bold.start, bold.end );
        final int boldX = x + fm.stringWidth( before );
        final Color textColor = g.getColor();
        g.drawString( before, x, baseline );
        g.setFont( LarvaFonts.bold( regular ) );
        if ( boldColor != null )
            g.setColor( boldColor );
        g.drawString( boldPart, boldX, baseline );
        g.setColor( textColor );
        g.setFont( regular );
        g.drawString( text.substring( bold.end ), boldX + boldWidth( fm, boldPart ), baseline );
    }

    /** Draws a merged cell's text, left-aligned, its bold parts in the bold variant of the font. */
    private static void drawMerged( final Graphics2D g, final FontMetrics fm, final String text, final LarvaTableViewModel.Bold[] parts, final int x,
            final int baseline ) {
        final Font regular = g.getFont();
        int at = 0;
        int drawX = x;
        for ( final LarvaTableViewModel.Bold part : parts ) {
            final String before = text.substring( at, part.start );
            g.drawString( before, drawX, baseline );
            drawX += fm.stringWidth( before );
            final String boldPart = text.substring( part.start, part.end );
            g.setFont( LarvaFonts.bold( regular ) );
            g.drawString( boldPart, drawX, baseline );
            g.setFont( regular );
            drawX += boldWidth( fm, boldPart );
            at = part.end;
        }
        g.drawString( text.substring( at ), drawX, baseline );
    }

    /** @return width of a merged cell's text with its bold parts */
    private static int mergedWidth( final FontMetrics fm, final String text, final LarvaTableViewModel.Bold[] parts ) {
        int width = 0;
        int at = 0;
        for ( final LarvaTableViewModel.Bold part : parts ) {
            width += fm.stringWidth( text.substring( at, part.start ) ) + boldWidth( fm, text.substring( part.start, part.end ) );
            at = part.end;
        }
        return width + fm.stringWidth( text.substring( at ) );
    }

    /** @return width of a cell text with its bold part (if any) */
    private static int textWidth( final FontMetrics fm, final String text, final LarvaTableViewModel.Bold bold ) {
        if ( bold == null )
            return fm.stringWidth( text );
        return fm.stringWidth( text.substring( 0, bold.start ) ) + boldWidth( fm, text.substring( bold.start, bold.end ) )
                + fm.stringWidth( text.substring( bold.end ) );
    }

    /** @return width of the text in the bold variant of the metrics' font, measured as the metrics measure */
    private static int boldWidth( final FontMetrics fm, final String text ) {
        final Font bold = LarvaFonts.bold( fm.getFont() );
        return (int) Math.ceil( bold.getStringBounds( text, fm.getFontRenderContext() ).getWidth() );
    }

    private int titleOffset( final LarvaTableViewModel model ) {
        return model.hasTitle() ? text.px( TITLE_HEIGHT ) : 0;
    }

    /**
     * @return {@code tops[i]} = top of row i relative to the table top (so {@code tops[0]} is the header height), and
     *         {@code tops[rowCount]} = the table height
     */
    private int[] rowTops( final LarvaTableViewModel model ) {
        final int[] tops = new int[ model.getRowCount() + 1 ];
        tops[ 0 ] = text.px( HEADER_HEIGHT );
        for ( int row = 0; row < model.getRowCount(); row++ )
            tops[ row + 1 ] = tops[ row ] + text.px( ROW_HEIGHT );
        return tops;
    }

    /** @return the columns' width, or the label column and a merged cell's text when that is wider */
    private int naturalTableWidth( final FontMetrics fm, final LarvaTableViewModel model, final int metricColumnWidth, final int[] columnWidths ) {
        int tableWidth = metricColumnWidth + 1;
        for ( final int columnWidth : columnWidths )
            tableWidth += columnWidth;
        for ( int row = 0; row < model.getRowCount(); row++ )
            if ( model.isMergedRow( row ) )
                tableWidth = Math.max( tableWidth, metricColumnWidth + 1
                        + mergedWidth( fm, model.getMergedText( row ), model.getMergedBolds( row ) ) + 2 * text.px( CELL_PADDING ) );
        return tableWidth;
    }

    /** Widest of the corner label and every row label, so a label never wraps (CR-1.2). */
    private int resolveMetricColumnWidth( final FontMetrics fm, final LarvaTableViewModel model ) {
        int width = fm.stringWidth( model.getCornerLabel() ) + 2 * text.px( CELL_PADDING );
        for ( int row = 0; row < model.getRowCount(); row++ )
            if ( model.getRowLabel( row ) != null )
                width = Math.max( width, fm.stringWidth( model.getRowLabel( row ) ) + 2 * text.px( CELL_PADDING ) );
        return width;
    }

    private int[] resolveColumnWidths( final FontMetrics fm, final LarvaTableViewModel model ) {
        final int[] widths = new int[ model.getColumnCount() ];
        for ( int column = 0; column < widths.length; column++ ) {
            final String header = model.getColumnHeader( column );
            int width = text.px( MIN_DATA_COLUMN_WIDTH );
            if ( header != null )
                width = Math.max( width, fm.stringWidth( header ) + 2 * text.px( CELL_PADDING ) );
            for ( int row = 0; row < model.getRowCount(); row++ )
                if ( !model.isMergedRow( row ) )
                    width = Math.max( width, textWidth( fm, model.getCell( row, column ), model.getBold( row, column ) ) + 2 * text.px( CELL_PADDING ) );
            widths[ column ] = width;
        }
        return widths;
    }
}
