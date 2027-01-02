package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import io.github.minetonight.larvasecondslostextmod.difference.DifferenceKind;
import io.github.minetonight.larvasecondslostextmod.difference.DifferenceLane;
import io.github.minetonight.larvasecondslostextmod.difference.GameStateSample;
import io.github.minetonight.larvasecondslostextmod.supply.SupplyUnits;

import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.Test;

/** Epic 28, Epic 36: the supply, army value and army losses difference lanes: 1v1 only, tooltips, labels, and their place under the Supply Management rail. */
public class LarvaDifferenceLanesTest {

    private static final int RAIL_LEFT = 200;

    private static final int RAIL_WIDTH = 400;

    private static final long LENGTH_MS = 120000L;

    @Test
    public void onlyA1v1GetsLanes() {
        final Map< String, List< LarvaPlayerResourceSnapshot > > snapshots = new LinkedHashMap<>();
        snapshots.put( "A", Arrays.asList( snapshot( "A", 0, 12, 0, 0 ), snapshot( "A", 160, 30, 800, 200 ) ) );
        assertTrue( LarvaDifferenceLanesModelBuilder.build( snapshots ).isEmpty() );
        snapshots.put( "B", Arrays.asList( snapshot( "B", 0, 12, 0, 0 ), snapshot( "B", 160, 20, 100, 0 ) ) );
        final Map< String, LarvaDifferenceLanesModel > models = LarvaDifferenceLanesModelBuilder.build( snapshots );
        assertEquals( Arrays.asList( "A", "B" ), new ArrayList<>( models.keySet() ) );
        assertEquals( "B", models.get( "A" ).opponentName );
        assertEquals( Arrays.asList( "Supply difference", "Army value difference", "Army losses difference" ), Arrays.asList(
                models.get( "A" ).lanes.get( 0 ).title, models.get( "A" ).lanes.get( 1 ).title, models.get( "A" ).lanes.get( 2 ).title ) );
        snapshots.put( "C", snapshots.get( "B" ) );
        assertTrue( LarvaDifferenceLanesModelBuilder.build( snapshots ).isEmpty() );
    }

    @Test
    public void tooltipsGiveBothPlayersValues() {
        final GameStateSample own = new GameStateSample( 5376, 54 * SupplyUnits.ONE + SupplyUnits.ONE / 2, 62 * SupplyUnits.ONE, 1500, 850, 0, 0 );
        final GameStateSample opponent = new GameStateSample( 5376, 41 * SupplyUnits.ONE, 46 * SupplyUnits.ONE, 900, 300, 0, 0 );
        final GameStateSample end = new GameStateSample( 5536, 0, 0, 0, 0, 0, 0 );
        assertEquals( "<html><b>Supply</b> 4:00–4:07<br/><b>A</b> 54.5/62 supply<br/>B 41/46 supply<br/>difference +13.5 supply</html>",
                LarvaDifferenceLanesModelBuilder.tooltip( DifferenceKind.SUPPLY, new DifferenceLane.Window( DifferenceKind.SUPPLY, own, opponent, end, end ),
                        "A", "B" ) );
        assertEquals( "<html><b>Army value</b> 4:00–4:07<br/><b>B</b> 1,200 army value (900 minerals, 300 gas)<br/>A 2,350 army value (1,500 minerals, 850 gas)"
                + "<br/>difference -1,150 army value</html>", LarvaDifferenceLanesModelBuilder.tooltip( DifferenceKind.ARMY_VALUE,
                        new DifferenceLane.Window( DifferenceKind.ARMY_VALUE, opponent, own, end, end ), "B", "A" ) );
        assertEquals( "0", LarvaDifferenceLanesModelBuilder.signedSupply( 100 ) );
        assertEquals( "-2.5", LarvaDifferenceLanesModelBuilder.signedSupply( -5 * SupplyUnits.ONE / 2 ) );
    }

    /** Epic 36 (D-08, OQ-3): the losses so far, then what each player lost in the window. */
    @Test
    public void lossesTooltipGivesTheTotalsAndTheWindow() {
        final String totals = "<html><b>Army losses</b> 18:12–18:20<br/><b>A</b> 11,600 army lost (8,775 minerals, 2,825 gas)"
                + "<br/>B &lt;x&gt; 7,614 army lost (6,603 minerals, 1,011 gas)<br/>difference +3,986 army lost";
        assertEquals( totals + "<br/>lost in these 7.1 s:<br/><b>A</b> 600 minerals, 100 gas<br/>B &lt;x&gt; 0 minerals, 0 gas</html>",
                lossesTooltip( lost( 24640, 9375, 2925 ), lost( 24640, 6603, 1011 ) ) );
        // a refunded warp-in lowers the total: nothing was lost
        assertEquals( totals + "<br/>nothing lost in these 7.1 s</html>", lossesTooltip( lost( 24640, 8675, 2825 ), lost( 24640, 6603, 1011 ) ) );
        // the window before the player's last sample is shorter
        assertEquals( totals.replace( "18:20", "18:15" ) + "<br/>nothing lost in these 2.5 s</html>",
                lossesTooltip( lost( 24536, 8775, 2825 ), lost( 24536, 6603, 1011 ) ) );
    }

    private static String lossesTooltip( final GameStateSample ownEnd, final GameStateSample opponentEnd ) {
        return LarvaDifferenceLanesModelBuilder.tooltip( DifferenceKind.ARMY_LOSSES, new DifferenceLane.Window( DifferenceKind.ARMY_LOSSES,
                lost( 24480, 8775, 2825 ), lost( 24480, 6603, 1011 ), ownEnd, opponentEnd ), "A", "B <x>" );
    }

    private static GameStateSample lost( final int loop, final int minerals, final int gas ) {
        return new GameStateSample( loop, 0, 0, 0, 0, minerals, gas );
    }

    @Test
    public void labelsShortenToFit() {
        final FontMetrics fm = image().createGraphics().getFontMetrics();
        final LarvaDifferenceLanesModel.Lane army = model().lanes.get( 1 );
        assertEquals( "Army value difference", LarvaDifferenceLanePainter.fit( fm, army, 1000 ) );
        assertEquals( "Army difference", LarvaDifferenceLanePainter.fit( fm, army, fm.stringWidth( "Army difference" ) ) );
        assertEquals( "Army", LarvaDifferenceLanePainter.fit( fm, army, 5 ) );
        final LarvaDifferenceLanesModel.Lane losses = model().lanes.get( 2 );
        assertEquals( "Army losses difference", LarvaDifferenceLanePainter.fit( fm, losses, 1000 ) );
        assertEquals( "Losses difference", LarvaDifferenceLanePainter.fit( fm, losses, fm.stringWidth( "Losses difference" ) ) );
        assertEquals( "Losses", LarvaDifferenceLanePainter.fit( fm, losses, 5 ) );
    }

    /** The lanes add to the rail's height and paint under its label lines, a hotspot per window. */
    @Test
    public void lanesPaintUnderTheSupplyRail() {
        final LarvaSupplyRailModel rail = new LarvaSupplyRailModel( LarvaRanking.plain( "Rank: n/a" ), "2 supply blocks (3:20)", "", 90000L,
                Collections.< LarvaSupplyRailModel.Zone >emptyList(), Collections.< LarvaSupplyRailModel.Line >emptyList() );
        final LarvaSupplyRailModel withLanes = rail.withDifference( model() );
        assertNull( rail.difference );
        assertEquals( LarvaSupplyRailPainter.heightOf( rail ) + LarvaDifferenceLanePainter.TOP_GAP + 3 * LarvaResourceLanePainter.ROW_STEP,
                LarvaSupplyRailPainter.heightOf( withLanes ) );

        final BufferedImage image = image();
        final Graphics2D g = image.createGraphics();
        final List< String > tooltips = new ArrayList<>();
        final List< Rectangle > bounds = new ArrayList<>();
        final int y = 20;
        assertEquals( LarvaSupplyRailPainter.heightOf( withLanes ), new LarvaSupplyRailPainter().paint( g, g.getFontMetrics(), withLanes, 0, RAIL_LEFT,
                RAIL_WIDTH, y, LENGTH_MS, new LarvaSupplyRailPainter.Hotspots() {
                    @Override
                    public void add( final Rectangle area, final String tooltip ) {
                        bounds.add( area );
                        tooltips.add( tooltip );
                    }
                } ) );
        g.dispose();
        assertEquals( Arrays.asList( "even", "ahead", "far behind", "army", "lost less", "lost far more" ), tooltips );

        final int firstRow = LarvaSupplyRailPainter.differenceTop( withLanes, y ) + LarvaDifferenceLanePainter.TOP_GAP;
        final int laneY = firstRow + ( LarvaResourceLanePainter.ROW_STEP - LarvaResourceLanePainter.LANE_HEIGHT ) / 2;
        final int midY = laneY + LarvaResourceLanePainter.LANE_HEIGHT / 2;
        assertTrue( "under the rail's last label line", laneY > y + 2 + LarvaSupplyRailPainter.LINE_STEP * 2 );
        // 400 px for 120 s: 0-30 s even, 30-60 s ahead, 60-90 s far behind
        assertEquals( rgb( LarvaPalette.LIGHT.lifetimeRail ), image.getRGB( RAIL_LEFT + 50, midY ) & 0xFFFFFF );
        assertEquals( rgb( LarvaPalette.LIGHT.differenceColor( DifferenceKind.SUPPLY, 2 ) ), image.getRGB( RAIL_LEFT + 150, midY ) & 0xFFFFFF );
        assertEquals( rgb( LarvaPalette.LIGHT.differenceColor( DifferenceKind.SUPPLY, -4 ) ), image.getRGB( RAIL_LEFT + 250, midY ) & 0xFFFFFF );
        assertEquals( rgb( LarvaPalette.LIGHT.differenceColor( DifferenceKind.ARMY_VALUE, 1 ) ),
                image.getRGB( RAIL_LEFT + 50, midY + LarvaResourceLanePainter.ROW_STEP ) & 0xFFFFFF );
        assertEquals( rgb( LarvaPalette.LIGHT.differenceColor( DifferenceKind.ARMY_LOSSES, 3 ) ),
                image.getRGB( RAIL_LEFT + 50, midY + 2 * LarvaResourceLanePainter.ROW_STEP ) & 0xFFFFFF );
        assertEquals( rgb( LarvaPalette.LIGHT.differenceColor( DifferenceKind.ARMY_LOSSES, -10 ) ),
                image.getRGB( RAIL_LEFT + 250, midY + 2 * LarvaResourceLanePainter.ROW_STEP ) & 0xFFFFFF );
        assertEquals( new Rectangle( RAIL_LEFT + 100, laneY - 4, 100, 16 ), bounds.get( 1 ) );
    }

    @Test
    public void shadesDifferAndTheDarkThemeKeepsTheHues() {
        for ( final DifferenceKind kind : DifferenceKind.values() ) {
            final Set< Color > colors = new HashSet<>();
            for ( int step = -kind.getSteps(); step <= kind.getSteps(); step++ ) {
                assertTrue( kind + " " + step, colors.add( LarvaPalette.LIGHT.differenceColor( kind, step ) ) );
                if ( step != 0 )
                    assertEquals( LarvaPalette.LIGHT.differenceColor( kind, step ), LarvaPalette.DARK.differenceColor( kind, step ) );
            }
            assertEquals( LarvaPalette.DARK.rail, LarvaPalette.DARK.differenceColor( kind, 0 ) );
        }
    }

    /** Epic 28's colors, unchanged by Epic 36. */
    @Test
    public void supplyAndArmyValueKeepTheirColors() {
        for ( final DifferenceKind kind : new DifferenceKind[] { DifferenceKind.SUPPLY, DifferenceKind.ARMY_VALUE } ) {
            assertEquals( new Color( 190, 225, 192 ), LarvaPalette.LIGHT.differenceColor( kind, 1 ) );
            assertEquals( new Color( 27, 94, 32 ), LarvaPalette.LIGHT.differenceColor( kind, 4 ) );
            assertEquals( new Color( 255, 214, 153 ), LarvaPalette.LIGHT.differenceColor( kind, -1 ) );
            assertEquals( new Color( 191, 54, 12 ), LarvaPalette.LIGHT.differenceColor( kind, -4 ) );
        }
    }

    @Test( expected = IllegalArgumentException.class )
    public void aShadeBeyondTheKindsStepsIsRejected() {
        LarvaPalette.LIGHT.differenceColor( DifferenceKind.ARMY_VALUE, 5 );
    }

    private static LarvaDifferenceLanesModel model() {
        final LarvaDifferenceLanesModel.Lane supply = new LarvaDifferenceLanesModel.Lane( DifferenceKind.SUPPLY, "Supply difference",
                Arrays.asList( segment( 0L, 30000L, 0, "even" ), segment( 30000L, 60000L, 2, "ahead" ),
                        segment( 60000L, 90000L, -4, "far behind" ) ) );
        final LarvaDifferenceLanesModel.Lane army = new LarvaDifferenceLanesModel.Lane( DifferenceKind.ARMY_VALUE, "Army value difference",
                Collections.singletonList( segment( 0L, 90000L, 1, "army" ) ) );
        final LarvaDifferenceLanesModel.Lane losses = new LarvaDifferenceLanesModel.Lane( DifferenceKind.ARMY_LOSSES, "Army losses difference",
                Arrays.asList( segment( 0L, 60000L, 3, "lost less" ), segment( 60000L, 90000L, -10, "lost far more" ) ) );
        return new LarvaDifferenceLanesModel( "A", "B", Arrays.asList( supply, army, losses ) );
    }

    private static LarvaDifferenceLanesModel.Segment segment( final long start, final long end, final int step, final String tooltip ) {
        return new LarvaDifferenceLanesModel.Segment( start, end, step,
                Collections.singletonList( new LarvaDifferenceLanesModel.Hover( start, end, tooltip ) ) );
    }

    private static LarvaPlayerResourceSnapshot snapshot( final String player, final int loop, final int supply, final int armyMinerals,
            final int armyGas ) {
        return new LarvaPlayerResourceSnapshot( player, loop, "", 50, 0, supply * SupplyUnits.ONE, ( supply + 8 ) * SupplyUnits.ONE, 12, 0, 0,
                armyMinerals, armyGas );
    }

    private static BufferedImage image() {
        final BufferedImage image = new BufferedImage( 700, 200, BufferedImage.TYPE_INT_RGB );
        final Graphics2D g = image.createGraphics();
        g.setColor( Color.WHITE );
        g.fillRect( 0, 0, image.getWidth(), image.getHeight() );
        g.dispose();
        return image;
    }

    private static int rgb( final Color color ) {
        return color.getRGB() & 0xFFFFFF;
    }
}
