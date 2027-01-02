package io.github.minetonight.larvasecondslostextmod;

import io.github.minetonight.larvasecondslostextmod.difference.DifferenceKind;
import io.github.minetonight.larvasecondslostextmod.zergproduction.ZergCapacityLevel;
import io.github.minetonight.larvasecondslostextmod.resources.IncomeDeltaLevel;
import io.github.minetonight.larvasecondslostextmod.resources.ResourceBankLevel;

import java.awt.Color;

/**
 * Every color the Larva pages paint, by meaning (Epic 25). {@link #LIGHT} holds the 4.1.1 colors unchanged; {@link #DARK} the dark theme
 * (epic 3.6). Painters take a palette instead of reading constants, so one switch repaints a page in the other theme.
 *
 * <p>The data colors keep their hue in both themes: red is lost time, green is production, and so on. The dark palette lightens only the
 * ones that disappear on a dark track, each checked with {@code benchmark-data/tools/color/tick_contrast.py} (CIEDE2000 of at least 20
 * against the dark track).
 */
final class LarvaPalette {

    /** The 4.1.1 colors: Nimbus's light page, a white timeline. */
    static final LarvaPalette LIGHT = new LarvaPalette( false );

    /** The dark theme (epic 3.6). */
    static final LarvaPalette DARK = new LarvaPalette( true );

    /** True for {@link #DARK}. */
    final boolean dark;

    // ---- page and text

    /** Background of the Swing panels of a page; {@code null}: Nimbus's own (the light theme leaves the panels alone). */
    final Color pageBackground;

    /** Text of the Swing labels and check boxes; {@code null}: Nimbus's own. */
    final Color pageText;

    /** Background of the painted timeline. */
    final Color contentBackground;

    /** Line around the painted timeline. */
    final Color contentBorder;

    /** Secondary text: lane details, text lines, rail labels. */
    final Color subtleText;

    /** Group names without a player color (Research, Supply Management). */
    final Color groupText;

    /** Overview lines under a player name. */
    final Color overviewText;

    /** The larva-spending gap's hint text. */
    final Color hintText;

    /** Tooltip background on the painted timeline; {@code null}: the look and feel's. */
    final Color tooltipBackground;

    /** Tooltip text on the painted timeline; {@code null}: the look and feel's. */
    final Color tooltipText;

    /** Warning red inside tooltip HTML, as {@code #rrggbb}. */
    final String tooltipWarningHex;

    /** The replay page's two time lines and their time boxes' text (Epic 31, D-08). */
    final Color timeLine;

    /** The background of a time line's time box (Epic 31, D-08). */
    final Color timeLineBox;

    /** The arrow between the two time lines and its time (maintainer 2026-12-29: apart from the lines, so it reads as a span). */
    final Color timeSpan;

    /** The time axes' phase ticks and labels, MG, LG and EG (Epic 33, D-06). */
    final Color axisPhase;

    /** The time axes' worker milestone ticks and labels (Epic 33, D-06). */
    final Color axisWorkers;

    /** The time axes' supply milestone ticks and labels (Epic 33, D-06). */
    final Color axisSupply;

    /** The time axes' queen milestone ticks and labels (Epic 33, D-06). */
    final Color axisQueens;

    // ---- tables

    final Color tableRow;

    final Color tableAltRow;

    final Color tableHeader;

    final Color tableGrid;

    final Color tableText;

    /** A rank that beats 70 % of the games at the player's level: green ▲ (Epic 27, S13); text contrast 5.2 (light), 7.7 (dark). */
    final Color rankUp;

    /** A rank that beats 30 % or fewer: red ▼; text contrast 5.6 (light), 5.9 (dark). */
    final Color rankDown;

    // ---- rails

    /** Outer fill of a track. */
    final Color rail;

    /** Inner fill of a track (the time the rail covers). */
    final Color lifetimeRail;

    /** Outline of tracks and bars. */
    final Color outline;

    /** Ticks for lost larva and lost overlord eggs: black on the light track, near-white on the dark one. */
    final Color marker;

    /** The hatchery rail's 3-larva red; idle time and energy at 200 on the T/P lanes. */
    final Color lostTime;

    /** A unit in production; the inject lane's green. */
    final Color producing;

    /**
     * The T/P production and research rails' green, red and energy purple (maintainer 2026-12-17, 4.2.2): the plain green and red were too
     * bright next to the rest of the page, in both themes; about 18% darker. The hatchery rails keep {@link #producing} and
     * {@link #lostTime}.
     */
    final Color buildingProducing;

    /** Idle time; energy at 200 on the energy lanes. */
    final Color buildingIdle;

    /** Energy lanes: 50 energy or more, below 200. */
    final Color buildingEnergy;

    /** A morph, transform or add-on build. */
    final Color busyOther;

    /** The hatching of a lifted building. */
    final Color flyingHatch;

    /** A tech lab attached. */
    final Color techLab;

    /** A research given up (2026-12-17): cancelled, or lost with its building, which was busy for it all the same. */
    final Color givenUp;

    /** The chrono boost stripe. */
    final Color chrono;

    /** The stripe of a queen in training. */
    final Color queenTraining;

    /** Hatchery rail: a missed-inject window on the idle inject lane. */
    final Color idleInjectWindow;

    /** Hatchery rail: a 1-2 larva preview interval. */
    final Color previewInterval;

    /** Hatchery rail: an orange marker segment. */
    final Color timelineMarker;

    // ---- supply rail

    final Color supplyRailOutline;

    final Color supplyForgot;

    final Color supplyScout;

    final Color supplyHome;

    final Color supplyHatchery;

    /** Maxed out: near-black in both themes, as the help says. */
    final Color supplyMaxed;

    final Color supplyOpening;

    final Color supplyPreventiveLine;

    final Color supplyReactiveLine;

    // ---- larva spending lane

    final Color spendingTick;

    final Color spendingRedTick;

    final Color spendingLeftover;

    final Color spendingLeftoverText;

    // ---- energy lane ticks

    /** MULE, and chrono on the energy lane. */
    final Color mule;

    final Color scan;

    final Color supplyDrop;

    final Color batteryOvercharge;

    // ---- resource heat map

    private final Color[] resourceLevels;

    // ---- income delta lanes (Epic 28)

    private final Color[] incomeDeltaLevels;

    // ---- supply and army value difference lanes (Epic 28), army losses lane (Epic 36): per side, from the lightest shade

    private final Color[] differenceAhead;

    private final Color[] differenceBehind;

    private final Color[] lossesAhead;

    private final Color[] lossesBehind;

    // ---- Zerg production capacity lane (Epic 30)

    private final Color[] zergCapacityLevels;


    private LarvaPalette( final boolean dark ) {
        this.dark = dark;

        pageBackground = dark ? new Color( 40, 43, 48 ) : null;
        pageText = dark ? new Color( 222, 226, 232 ) : null;
        contentBackground = dark ? new Color( 30, 32, 36 ) : Color.WHITE;
        contentBorder = dark ? new Color( 70, 74, 80 ) : new Color( 212, 212, 212 );
        subtleText = dark ? new Color( 150, 160, 172 ) : new Color( 92, 104, 117 );
        groupText = dark ? new Color( 176, 196, 216 ) : new Color( 54, 72, 92 );
        overviewText = dark ? new Color( 208, 216, 226 ) : new Color( 36, 48, 64 );
        hintText = dark ? new Color( 118, 126, 134 ) : new Color( 132, 140, 148 );
        tooltipBackground = dark ? new Color( 48, 52, 58 ) : null;
        tooltipText = dark ? new Color( 226, 230, 236 ) : null;
        tooltipWarningHex = dark ? "#ef6c6c" : "#c62828";
        timeLine = dark ? new Color( 150, 170, 255 ) : new Color( 40, 70, 200 );
        timeLineBox = dark ? new Color( 48, 52, 58 ) : new Color( 238, 242, 252 );
        timeSpan = dark ? new Color( 255, 196, 64 ) : new Color( 176, 96, 0 );
        axisPhase = dark ? new Color( 200, 150, 255 ) : new Color( 120, 60, 190 );
        axisWorkers = dark ? new Color( 110, 215, 130 ) : new Color( 20, 125, 50 );
        axisSupply = dark ? new Color( 255, 140, 90 ) : new Color( 200, 70, 20 );
        axisQueens = dark ? new Color( 255, 125, 200 ) : new Color( 185, 30, 120 );

        tableRow = dark ? new Color( 30, 32, 36 ) : Color.WHITE;
        tableAltRow = dark ? new Color( 36, 39, 44 ) : new Color( 248, 250, 252 );
        tableHeader = dark ? new Color( 48, 55, 66 ) : new Color( 235, 241, 248 );
        tableGrid = dark ? new Color( 66, 72, 80 ) : new Color( 207, 214, 222 );
        tableText = dark ? new Color( 214, 219, 225 ) : new Color( 90, 90, 90 );
        rankUp = dark ? new Color( 108, 206, 128 ) : new Color( 27, 122, 52 );
        rankDown = dark ? new Color( 255, 122, 122 ) : new Color( 192, 40, 40 );

        rail = dark ? new Color( 64, 69, 77 ) : new Color( 214, 219, 226 );
        lifetimeRail = dark ? new Color( 80, 86, 95 ) : new Color( 194, 201, 210 );
        outline = dark ? new Color( 140, 146, 154 ) : new Color( 90, 90, 90 );
        marker = dark ? new Color( 236, 236, 236 ) : Color.BLACK;
        lostTime = new Color( 220, 70, 70 );
        producing = new Color( 67, 160, 71 );
        buildingProducing = new Color( 55, 131, 58 );
        buildingIdle = new Color( 180, 57, 57 );
        buildingEnergy = new Color( 161, 69, 175 );
        busyOther = dark ? new Color( 130, 160, 176 ) : new Color( 96, 125, 139 );
        flyingHatch = dark ? new Color( 146, 154, 164 ) : new Color( 120, 128, 138 );
        techLab = dark ? new Color( 176, 184, 194 ) : new Color( 154, 163, 173 );
        givenUp = dark ? new Color( 158, 158, 158 ) : new Color( 140, 140, 140 );
        chrono = new Color( 0, 200, 210 );
        queenTraining = new Color( 170, 0, 255 );
        idleInjectWindow = new Color( 196, 40, 40 );
        previewInterval = new Color( 239, 170, 170 );
        timelineMarker = new Color( 246, 156, 63 );

        supplyRailOutline = dark ? new Color( 160, 130, 210 ) : new Color( 106, 76, 147 );
        supplyForgot = new Color( 216, 67, 67 );
        supplyScout = new Color( 240, 140, 46 );
        supplyHome = new Color( 232, 194, 26 );
        supplyHatchery = dark ? new Color( 170, 100, 205 ) : new Color( 142, 68, 173 );
        supplyMaxed = dark ? new Color( 16, 16, 16 ) : new Color( 32, 32, 32 );
        supplyOpening = dark ? new Color( 176, 184, 194 ) : new Color( 154, 163, 173 );
        supplyPreventiveLine = new Color( 67, 160, 71 );
        supplyReactiveLine = new Color( 198, 40, 40 );

        spendingTick = new Color( 67, 160, 71 );
        spendingRedTick = new Color( 198, 40, 40 );
        spendingLeftover = new Color( 236, 64, 122 );
        spendingLeftoverText = Color.WHITE;

        mule = dark ? new Color( 170, 215, 255 ) : new Color( 16, 36, 94 ); // dark: light sky blue, ΔE 37 on the energy purple (navy vanishes on the dark track)
        scan = new Color( 250, 235, 120 );
        supplyDrop = dark ? new Color( 230, 90, 50 ) : new Color( 160, 40, 10 );
        batteryOvercharge = dark ? new Color( 0, 170, 150 ) : new Color( 0, 96, 88 );

        // Epic 24 (3.6, OQ-13): up to 300 the track (no fill), then yellow, orange, red-orange, deep red, purple, blue, indigo. The fills are
        // areas, not ticks, so they keep their hues on the dark track too.
        resourceLevels = new Color[] { rail, new Color( 247, 214, 64 ), new Color( 245, 146, 35 ), new Color( 214, 87, 32 ),
                new Color( 183, 28, 28 ), new Color( 142, 68, 173 ), new Color( 30, 110, 220 ), new Color( 63, 33, 140 ) };
        // Epic 28 (D-9): deep, medium and light orange for less income, the track when even, then light, medium and deep green; areas, so
        // the same hues on both themes
        incomeDeltaLevels = new Color[] { new Color( 230, 81, 0 ), new Color( 255, 152, 0 ), new Color( 255, 204, 128 ), rail,
                new Color( 165, 214, 167 ), new Color( 102, 187, 106 ), new Color( 46, 125, 50 ) };
        // Epic 28 (D-14): four greens for more supply or army, four oranges for less; areas, the same on both themes
        differenceAhead = new Color[] { new Color( 190, 225, 192 ), new Color( 129, 199, 132 ), new Color( 56, 142, 60 ), new Color( 27, 94, 32 ) };
        differenceBehind = new Color[] { new Color( 255, 214, 153 ), new Color( 255, 167, 38 ), new Color( 245, 124, 0 ), new Color( 191, 54, 12 ) };
        // Epic 36 (D-06): ten shades per side; the hue shifts (green, teal, blue, indigo; orange, red, purple) so that neighbours stay at
        // least 7 apart (CIEDE2000; ten shades of one hue are 5 to 9 apart); the same on both themes
        lossesAhead = new Color[] { new Color( 196, 230, 191 ), new Color( 147, 202, 146 ), new Color( 94, 175, 105 ), new Color( 24, 156, 113 ),
                new Color( 0, 138, 129 ), new Color( 0, 122, 142 ), new Color( 0, 105, 159 ), new Color( 0, 84, 158 ), new Color( 0, 63, 138 ),
                new Color( 16, 42, 116 ) };
        lossesBehind = new Color[] { new Color( 255, 217, 164 ), new Color( 251, 185, 105 ), new Color( 245, 150, 46 ), new Color( 233, 115, 25 ),
                new Color( 217, 80, 26 ), new Color( 200, 47, 41 ), new Color( 179, 22, 58 ), new Color( 153, 4, 70 ), new Color( 124, 0, 81 ),
                new Color( 90, 7, 86 ) };
        // Epic 30: no fill without income left for larva, five oranges from deep (under 40%) to light (85% to 95%), the track when even,
        // then five greens from light to deep (over 200%); the difference lanes' hues with one more shade per side, the same on both themes
        zergCapacityLevels = new Color[] { rail, new Color( 191, 54, 12 ), new Color( 230, 81, 0 ), new Color( 245, 124, 0 ),
                new Color( 255, 167, 38 ), new Color( 255, 214, 153 ), rail, new Color( 200, 230, 201 ), new Color( 165, 214, 167 ),
                new Color( 102, 187, 106 ), new Color( 56, 142, 60 ), new Color( 27, 94, 32 ) };
    }

    /** @return the palette of the theme */
    static LarvaPalette of( final boolean dark ) {
        return dark ? DARK : LIGHT;
    }

    /** The hatchery rail's red larva window. */
    Color larvaWindow() {
        return lostTime;
    }

    /** The inject lane's green. */
    Color injectWindow() {
        return producing;
    }

    /** @return the income delta lane's color of the shade (the track when even) */
    Color incomeDeltaColor( final IncomeDeltaLevel level ) {
        return incomeDeltaLevels[ level.ordinal() ];
    }

    /**
     * @param step the shade, see {@link DifferenceKind#step(long)}
     * @return the difference lane's color of the shade (the track when even)
     */
    Color differenceColor( final DifferenceKind kind, final int step ) {
        if ( Math.abs( step ) > kind.getSteps() )
            throw new IllegalArgumentException( kind + " has " + kind.getSteps() + " shades per side, not " + step );
        if ( step == 0 )
            return rail;
        final boolean losses = kind == DifferenceKind.ARMY_LOSSES;
        final Color[] shades = step > 0 ? ( losses ? lossesAhead : differenceAhead ) : losses ? lossesBehind : differenceBehind;
        return shades[ Math.abs( step ) - 1 ];
    }

    /** @return the Production capacity lane's color of the shade (the track when even or without income left for larva) */
    Color zergCapacityColor( final ZergCapacityLevel level ) {
        return zergCapacityLevels[ level.ordinal() ];
    }

    /** @return the heat map's color of the level (the track for the lowest) */
    Color resourceLevelColor( final ResourceBankLevel level ) {
        return resourceLevels[ level.ordinal() ];
    }

    /**
     * Keeps a player's color readable on the timeline's background: on white, very bright colors get darker (as in 4.1.1); on the dark
     * background, dark colors are mixed with white until they are light enough.
     *
     * @param color the player's color, may be {@code null}
     * @return the color to draw the player's name in, {@code null} for {@code null}
     */
    Color playerNameColor( final Color color ) {
        if ( color == null )
            return null;
        if ( !dark ) {
            final int brightness = color.getRed() + color.getGreen() + color.getBlue();
            if ( brightness > 540 )
                return color.darker().darker();
            if ( brightness > 440 )
                return color.darker();
            return color;
        }
        Color c = color;
        for ( int i = 0; i < 8 && relativeLuminance( c ) < MIN_DARK_NAME_LUMINANCE; i++ )
            c = mix( c, Color.WHITE, 0.2 );
        return c;
    }

    /** A player name on the dark background is at least this light (WCAG relative luminance; about 5:1 against the background). */
    static final double MIN_DARK_NAME_LUMINANCE = 0.22;

    /** @return {@code a} moved by {@code share} towards {@code b} */
    /** @return the color of a ranking's direction (Epic 27, S13): green up, red down; null for none (the text's own color) */
    Color rankColor( final LarvaRanking.Direction direction ) {
        if ( direction == LarvaRanking.Direction.UP )
            return rankUp;
        return direction == LarvaRanking.Direction.DOWN ? rankDown : null;
    }

    static Color mix( final Color a, final Color b, final double share ) {
        return new Color( (int) Math.round( a.getRed() + ( b.getRed() - a.getRed() ) * share ),
                (int) Math.round( a.getGreen() + ( b.getGreen() - a.getGreen() ) * share ),
                (int) Math.round( a.getBlue() + ( b.getBlue() - a.getBlue() ) * share ) );
    }

    /** @return the WCAG 2 relative luminance of the color, 0 to 1 */
    static double relativeLuminance( final Color c ) {
        return 0.2126 * linear( c.getRed() ) + 0.7152 * linear( c.getGreen() ) + 0.0722 * linear( c.getBlue() );
    }

    /** @return the WCAG 2 contrast ratio of the two colors, 1 to 21 */
    static double contrast( final Color a, final Color b ) {
        final double la = relativeLuminance( a );
        final double lb = relativeLuminance( b );
        return ( Math.max( la, lb ) + 0.05 ) / ( Math.min( la, lb ) + 0.05 );
    }

    private static double linear( final int channel ) {
        final double c = channel / 255.0;
        return c <= 0.04045 ? c / 12.92 : Math.pow( ( c + 0.055 ) / 1.055, 2.4 );
    }

    /** @return the color as {@code #rrggbb} */
    static String hex( final Color c ) {
        return String.format( "#%02x%02x%02x", c.getRed(), c.getGreen(), c.getBlue() );
    }
}
