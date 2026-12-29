package io.github.minetonight.larvasecondslostextmod;

import java.awt.Font;

import javax.swing.JToolTip;

/**
 * The font size choice of the replay and multi pages as a factor on the pixel sizes laid out around text (Epic 31, D-01, D-04): line
 * steps, table rows, the rail label column, axis labels. Rails, lanes and markers keep their sizes. At {@link #ONE} every size is the
 * 4.6 value, so the pages look exactly as before.
 */
final class LarvaTextScale {

    /** Scelight's font size: every size unchanged. */
    static final LarvaTextScale ONE = new LarvaTextScale( 1f );

    /** The chosen font size divided by Scelight's. */
    final float factor;

    private LarvaTextScale( final float factor ) {
        this.factor = factor;
    }

    /** @return the scale of the factor; {@link #ONE} for 1 or a value that is not a positive number */
    static LarvaTextScale of( final float factor ) {
        return factor == 1f || !( factor > 0f ) || Float.isInfinite( factor ) ? ONE : new LarvaTextScale( factor );
    }

    /** @return the 4.6 pixel size at this scale, rounded; the size itself at {@link #ONE} */
    int px( final int designPx ) {
        return factor == 1f ? designPx : Math.round( designPx * factor );
    }

    /**
     * @return the size at this scale, but never below the 4.6 size: for a step that also holds rails or lanes of a fixed height, so a
     *         smaller font does not let them overlap
     */
    int atLeast( final int designPx ) {
        return Math.max( designPx, px( designPx ) );
    }

    /** @return the tooltip with its font at this scale (D-01: tooltips follow the font size); unchanged at {@link #ONE} */
    JToolTip scaleFont( final JToolTip tip ) {
        final Font font = tip.getFont();
        if ( !isOne() && font != null )
            tip.setFont( LarvaFonts.scaled( font, font.getStyle(), factor ) );
        return tip;
    }

    boolean isOne() {
        return factor == 1f;
    }

    @Override
    public boolean equals( final Object other ) {
        return other instanceof LarvaTextScale && Float.floatToIntBits( factor ) == Float.floatToIntBits( ( (LarvaTextScale) other ).factor );
    }

    @Override
    public int hashCode() {
        return Float.floatToIntBits( factor );
    }

    @Override
    public String toString() {
        return "x" + factor;
    }
}
