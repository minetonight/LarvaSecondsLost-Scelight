package io.github.minetonight.larvasecondslostextmod;

import hu.scelightapibase.util.IRHtml;

import java.net.URL;

/**
 * A help, legend or tip text that names the colors as the theme shows them (maintainer 2026-12-17, OQ-8 of epic 25: "yes, per theme"): the
 * texts are written for the light theme; in the dark one the ticks that are lighter there are named so ({@code navy} MULE and chrono ticks
 * are light blue). Scelight reads {@link #get()} on every show, so an open page follows a theme switch.
 */
final class LarvaThemedHtml implements IRHtml {

    /** The light theme's color names and the dark theme's, in pairs. Each is a whole phrase, so no other text changes. */
    private static final String[] DARK_NAMES = { "<b>navy</b>", "<b>light blue</b>", "The navy ticks", "The light blue ticks", "<b>dark teal</b>",
            "<b>teal</b>", "<b>dark red-orange</b>", "<b>red-orange</b>" };

    private final IRHtml light;

    private final LarvaThemeManager themes;

    private LarvaThemedHtml( final IRHtml light, final LarvaThemeManager themes ) {
        this.light = light;
        this.themes = themes;
    }

    /** @return the text following the theme; the text itself without a theme manager */
    static IRHtml of( final IRHtml light, final LarvaThemeManager themes ) {
        return themes == null ? light : new LarvaThemedHtml( light, themes );
    }

    /** @return the light theme's text with the colors named as the palette shows them */
    static String forPalette( final String html, final LarvaPalette palette ) {
        if ( html == null || !palette.dark )
            return html;
        String named = html;
        for ( int i = 0; i < DARK_NAMES.length; i += 2 )
            named = named.replace( DARK_NAMES[ i ], DARK_NAMES[ i + 1 ] );
        return named;
    }

    @Override
    public String getTitle() {
        return light.getTitle();
    }

    @Override
    public String get() {
        return forPalette( light.get(), themes.getPalette() );
    }

    @Override
    public URL getResource() {
        return light.getResource();
    }
}
