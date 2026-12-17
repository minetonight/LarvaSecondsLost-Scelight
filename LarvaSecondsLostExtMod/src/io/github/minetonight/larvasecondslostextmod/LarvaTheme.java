package io.github.minetonight.larvasecondslostextmod;

/** The two looks of the Larva pages (Epic 25); dark by default. */
enum LarvaTheme {

    DARK( "dark", LarvaPalette.DARK ),

    LIGHT( "light", LarvaPalette.LIGHT );

    /** The theme of a new install and of every unreadable setting. */
    static final LarvaTheme DEFAULT = DARK;

    /** The value in {@code appearance.properties}. */
    final String key;

    /** The colors of the theme. */
    final LarvaPalette palette;

    private LarvaTheme( final String key, final LarvaPalette palette ) {
        this.key = key;
        this.palette = palette;
    }

    /** @return the theme of the stored value; {@link #DEFAULT} for {@code null} or an unknown value */
    static LarvaTheme of( final String key ) {
        if ( key != null )
            for ( final LarvaTheme theme : values() )
                if ( theme.key.equalsIgnoreCase( key.trim() ) )
                    return theme;
        return DEFAULT;
    }
}
