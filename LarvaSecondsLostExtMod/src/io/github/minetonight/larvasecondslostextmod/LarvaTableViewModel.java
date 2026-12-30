package io.github.minetonight.larvasecondslostextmod;

import java.util.Arrays;

/**
 * Immutable string-matrix view model of a painted table: optional title, corner label, column headers, row labels and cells.
 *
 * <p>The cell matrix is rows x columns. A <code>null</code> cell (or a missing row) reads as {@link LarvaStatFormat#NOT_AVAILABLE}.</p>
 *
 * <p>A cell may have one bold part ({@link Bold}): the milestone times of the multi page (E20-S11) and a ranking with a direction
 * (Epic 27, S13), painted in the direction's color. A cell may have a tooltip: the ranks' level and percentile (S13).</p>
 */
final class LarvaTableViewModel {

    /** Corner label of the single-replay phase table. */
    static final String DEFAULT_CORNER_LABEL = "Metric";

    private final String title;

    private final String cornerLabel;

    private final String[] columnHeaders;

    private final String[] rowLabels;

    private final String[][] cells;

    /** Bold part per cell, rows x columns, null entries for none; null for no bold at all. */
    private final Bold[][] bold;

    /** A plain-text tooltip per cell, rows x columns, null entries for none; null for none at all (Epic 27, S13). */
    private String[][] cellTooltips;

    /** A tooltip per column header (HTML), null entries for none; null for no tooltips (E23-S18). */
    private String[] headerTooltips;

    /**
     * Per row the text of a merged row, null for an ordinary row; null for none. A merged row keeps its label; one cell spans all the
     * columns (maintainer 2026-12-16: the third base and the army supply at 8:00 of the T/P phase table).
     */
    private String[] mergedTexts;

    /** Per merged row its bold parts, in order; null for none. */
    private Bold[][] mergedBolds;

    /** The merged rows' tooltips (Epic 27, S13: their ranks), null entries for none; null for none at all. */
    private String[] mergedTooltips;

    /** The bold part {@code [start, end)} of a cell text, and the direction whose color it is painted in. Immutable. */
    static final class Bold {

        final int start;

        final int end;

        /** {@link LarvaRanking.Direction#NONE}: the table's text color. */
        final LarvaRanking.Direction direction;

        private Bold( final int start, final int end, final LarvaRanking.Direction direction ) {
            if ( start < 0 || end <= start )
                throw new IllegalArgumentException( "Bold part [" + start + ", " + end + ") is empty or negative" );
            this.start = start;
            this.end = end;
            this.direction = direction == null ? LarvaRanking.Direction.NONE : direction;
        }
    }

    /** @return the bold part {@code [start, end)} of a cell text */
    static Bold bold( final int start, final int end ) {
        return new Bold( start, end, LarvaRanking.Direction.NONE );
    }

    /** @return the bold part {@code [start, end)} of a cell text in a direction's color */
    static Bold bold( final int start, final int end, final LarvaRanking.Direction direction ) {
        return new Bold( start, end, direction );
    }

    /** @return the marked part of the ranking as the bold part in its direction's color, or null when it has none (no direction, n/a) */
    static Bold boldLabel( final LarvaRanking ranking ) {
        return ranking == null || !ranking.hasLabel() ? null : new Bold( ranking.getLabelStart(), ranking.getLabelEnd(), ranking.getDirection() );
    }

    /**
     * Creates the view model without bold parts (all arrays are copied).
     *
     * @see #LarvaTableViewModel(String, String, String[], String[], String[][], int[][])
     */
    LarvaTableViewModel( final String title, final String cornerLabel, final String[] columnHeaders, final String[] rowLabels,
            final String[][] cells ) {
        this( title, cornerLabel, columnHeaders, rowLabels, cells, null );
    }

    /**
     * Creates the view model (all arrays are copied).
     *
     * @param title optional title painted above the table; <code>null</code> or empty for none
     * @param cornerLabel label of the top-left header cell; <code>null</code> reads as empty
     * @param columnHeaders column headers, at least one
     * @param rowLabels row labels (may be empty)
     * @param cells rows x columns; must have exactly <code>rowLabels.length</code> rows of at most <code>columnHeaders.length</code> cells
     * @param bold per cell the bold part or null, same shape as <code>cells</code>; <code>null</code> for none
     * @throws IllegalArgumentException if the shapes do not fit or a bold part is outside its cell text
     */
    LarvaTableViewModel( final String title, final String cornerLabel, final String[] columnHeaders, final String[] rowLabels,
            final String[][] cells, final Bold[][] bold ) {
        if ( columnHeaders == null || columnHeaders.length < 1 )
            throw new IllegalArgumentException( "At least one column header is required" );
        if ( rowLabels == null || cells == null || cells.length != rowLabels.length )
            throw new IllegalArgumentException( "cells must have one row per row label" );

        this.title = title;
        this.cornerLabel = cornerLabel == null ? "" : cornerLabel;
        this.columnHeaders = columnHeaders.clone();
        this.rowLabels = rowLabels.clone();
        this.cells = new String[ cells.length ][];
        for ( int row = 0; row < cells.length; row++ ) {
            if ( cells[ row ] == null || cells[ row ].length > columnHeaders.length )
                throw new IllegalArgumentException( "Row " + row + " has more cells than columns" );
            this.cells[ row ] = cells[ row ].clone();
        }
        this.bold = bold == null ? null : copyBold( bold );
    }

    private Bold[][] copyBold( final Bold[][] parts ) {
        if ( parts.length != cells.length )
            throw new IllegalArgumentException( "bold must have one row per row label" );
        final Bold[][] copy = new Bold[ parts.length ][];
        for ( int row = 0; row < parts.length; row++ ) {
            if ( parts[ row ] == null || parts[ row ].length != cells[ row ].length )
                throw new IllegalArgumentException( "Row " + row + " of bold does not match its cells" );
            copy[ row ] = parts[ row ].clone();
            for ( int column = 0; column < copy[ row ].length; column++ )
                if ( copy[ row ][ column ] != null && copy[ row ][ column ].end > getCell( row, column ).length() )
                    throw new IllegalArgumentException( "Bold part ends after the text of cell " + row + "," + column );
        }
        return copy;
    }

    /**
     * @param tooltips a tooltip per column header, null entries for none
     * @return this model, its headers with the tooltips
     */
    LarvaTableViewModel withHeaderTooltips( final String[] tooltips ) {
        if ( tooltips != null && tooltips.length != columnHeaders.length )
            throw new IllegalArgumentException( "One tooltip per column header is required" );
        headerTooltips = tooltips == null ? null : tooltips.clone();
        return this;
    }

    /**
     * Makes a row a merged row: its label, then one cell across all the columns instead of its cells.
     *
     * @param row the row
     * @param text the merged cell's text
     * @param parts the bold parts of the text, in order and not overlapping
     * @return this model
     */
    LarvaTableViewModel withMergedRow( final int row, final String text, final Bold... parts ) {
        if ( text == null )
            throw new IllegalArgumentException( "A merged row needs a text" );
        int end = 0;
        for ( final Bold part : parts ) {
            if ( part.start < end || part.end > text.length() )
                throw new IllegalArgumentException( "Bold parts of a merged row must be in order and inside its text" );
            end = part.end;
        }
        if ( mergedTexts == null ) {
            mergedTexts = new String[ rowLabels.length ];
            mergedBolds = new Bold[ rowLabels.length ][];
        }
        mergedTexts[ row ] = text;
        mergedBolds[ row ] = parts.clone();
        return this;
    }

    /**
     * @param row a merged row (see {@link #withMergedRow})
     * @param tooltip its plain-text tooltip, or null for none
     * @return this model, the merged row with the tooltip
     */
    LarvaTableViewModel withMergedRowTooltip( final int row, final String tooltip ) {
        if ( !isMergedRow( row ) )
            throw new IllegalArgumentException( "Row " + row + " is not a merged row" );
        if ( mergedTooltips == null )
            mergedTooltips = new String[ rowLabels.length ];
        mergedTooltips[ row ] = tooltip;
        return this;
    }

    /** @return the merged row's tooltip, or null */
    String getMergedTooltip( final int row ) {
        return mergedTooltips == null ? null : mergedTooltips[ row ];
    }

    /** @return the ranking's tooltip (its level and percentile sentences), or null for none */
    static String tooltipOf( final LarvaRanking ranking ) {
        return ranking == null ? null : ranking.getTooltip();
    }

    /**
     * @param tooltips a plain-text tooltip per cell, the shape of the cells, null entries for none
     * @return this model, its cells with the tooltips
     */
    LarvaTableViewModel withCellTooltips( final String[][] tooltips ) {
        if ( tooltips != null && tooltips.length != cells.length )
            throw new IllegalArgumentException( "One tooltip row per row label is required" );
        if ( tooltips == null ) {
            cellTooltips = null;
            return this;
        }
        cellTooltips = new String[ tooltips.length ][];
        for ( int row = 0; row < tooltips.length; row++ )
            cellTooltips[ row ] = tooltips[ row ] == null ? new String[ 0 ] : tooltips[ row ].clone();
        return this;
    }

    /** @return the cell's tooltip, or null */
    String getCellTooltip( final int row, final int column ) {
        if ( cellTooltips == null || row >= cellTooltips.length || column >= cellTooltips[ row ].length )
            return null;
        return cellTooltips[ row ][ column ];
    }

    /** @return true if a cell has a tooltip */
    boolean hasCellTooltips() {
        if ( mergedTooltips != null )
            for ( final String tooltip : mergedTooltips )
                if ( tooltip != null )
                    return true;
        if ( cellTooltips != null )
            for ( final String[] row : cellTooltips )
                for ( final String tooltip : row )
                    if ( tooltip != null )
                        return true;
        return false;
    }

    /** @return true if the row is a merged row */
    boolean isMergedRow( final int row ) {
        return mergedTexts != null && mergedTexts[ row ] != null;
    }

    /** @return the merged cell's text, or null for an ordinary row */
    String getMergedText( final int row ) {
        return mergedTexts == null ? null : mergedTexts[ row ];
    }

    /** @return the merged cell's bold parts, empty for none */
    Bold[] getMergedBolds( final int row ) {
        return mergedBolds == null || mergedBolds[ row ] == null ? new Bold[ 0 ] : mergedBolds[ row ].clone();
    }

    /** @return the tooltip of the column's header, or null */
    String getHeaderTooltip( final int column ) {
        return headerTooltips == null ? null : headerTooltips[ column ];
    }

    String getTitle() {
        return title;
    }

    boolean hasTitle() {
        return title != null && title.length() > 0;
    }

    String getCornerLabel() {
        return cornerLabel;
    }

    int getColumnCount() {
        return columnHeaders.length;
    }

    int getRowCount() {
        return rowLabels.length;
    }

    /** @return header of the column, may be <code>null</code> */
    String getColumnHeader( final int column ) {
        return columnHeaders[ column ];
    }

    /** @return label of the row, may be <code>null</code> */
    String getRowLabel( final int row ) {
        return rowLabels[ row ];
    }

    /** @return the cell text; {@link LarvaStatFormat#NOT_AVAILABLE} for a <code>null</code> or missing cell */
    String getCell( final int row, final int column ) {
        if ( column >= cells[ row ].length || cells[ row ][ column ] == null )
            return LarvaStatFormat.NOT_AVAILABLE;
        return cells[ row ][ column ];
    }

    /** @return the bold part of the cell text, or null for none */
    Bold getBold( final int row, final int column ) {
        if ( bold == null || column >= bold[ row ].length )
            return null;
        return bold[ row ][ column ];
    }

    /** @return the bold characters of the cell text, or {@code ""} for none */
    String getBoldText( final int row, final int column ) {
        final Bold part = getBold( row, column );
        return part == null ? "" : getCell( row, column ).substring( part.start, part.end );
    }

    @Override
    public String toString() {
        return "LarvaTableViewModel[title=" + title + ", corner=" + cornerLabel + ", columns=" + Arrays.toString( columnHeaders ) + ", rows="
                + Arrays.toString( rowLabels ) + "]";
    }
}
