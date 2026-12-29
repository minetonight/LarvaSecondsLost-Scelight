package io.github.minetonight.larvasecondslostextmod;

import java.util.ArrayList;
import java.util.List;

/**
 * The font sizes of the replay and multi pages (Epic 31, D-02): the hub's dropdown offers {@link #OPTIONS} plus Scelight's own size;
 * {@link #DEFAULT} stands for Scelight's size, which a new install keeps.
 */
final class LarvaFontSizes {

    /** Scelight's size: nothing chosen, the pages look as in 4.6. */
    static final int DEFAULT = 0;

    /** The sizes of the dropdown, in points (maintainer 2026-12-29: "10 to 20"). */
    static final int[] OPTIONS = { 10, 11, 12, 13, 14, 16, 18, 20 };

    private LarvaFontSizes() {
    }

    /** @return the stored value as a size; {@link #DEFAULT} for {@code null}, a non-number or a size the dropdown does not offer */
    static int parse( final String value ) {
        if ( value == null )
            return DEFAULT;
        try {
            final int size = Integer.parseInt( value.trim() );
            for ( final int option : OPTIONS )
                if ( option == size )
                    return size;
        } catch ( final NumberFormatException e ) {
            // not a size: the default
        }
        return DEFAULT;
    }

    /** @return the dropdown's sizes, ascending: {@link #OPTIONS} with Scelight's size added when it is not one of them */
    static List< Integer > options( final int scelightSize ) {
        final List< Integer > sizes = new ArrayList<>();
        for ( final int option : OPTIONS )
            sizes.add( option );
        if ( !sizes.contains( scelightSize ) && scelightSize > 0 ) {
            int at = 0;
            while ( at < sizes.size() && sizes.get( at ) < scelightSize )
                at++;
            sizes.add( at, scelightSize );
        }
        return sizes;
    }

    /** @return the size the pages show: the chosen one, or Scelight's for {@link #DEFAULT} */
    static int effective( final int chosen, final int scelightSize ) {
        return chosen == DEFAULT ? scelightSize : chosen;
    }

    /** @return the chosen size relative to the font's own size; exactly 1 for {@link #DEFAULT} and for the font's size */
    static float factor( final int chosen, final float fontSize ) {
        if ( chosen == DEFAULT || fontSize <= 0f || chosen == fontSize )
            return 1f;
        return chosen / fontSize;
    }
}
