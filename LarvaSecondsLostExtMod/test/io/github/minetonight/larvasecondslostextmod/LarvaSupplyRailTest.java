package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import io.github.minetonight.larvasecondslostextmod.supply.PlayerSupplyAnalysis;
import io.github.minetonight.larvasecondslostextmod.supply.SupplyBlock;
import io.github.minetonight.larvasecondslostextmod.supply.SupplyBlockCause;
import io.github.minetonight.larvasecondslostextmod.supply.SupplyUnits;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

/** The rail's label lines (S06, S12) and its pixels (S07). */
public class LarvaSupplyRailTest {

    @Test
    public void labelLines() {
        assertEquals( "3 supply blocks (41s)", LarvaSupplyRailModelBuilder.blocksLabel( 3, LarvaGameClock.secondsToLoops( 41 ) ) );
        assertEquals( "1 supply block (9s)", LarvaSupplyRailModelBuilder.blocksLabel( 1, LarvaGameClock.secondsToLoops( 9 ) ) );
        assertEquals( "no supply blocks", LarvaSupplyRailModelBuilder.blocksLabel( 0, 0 ) );
        assertEquals( "opening 14s, maxed for 1:08",
                LarvaSupplyRailModelBuilder.extraLabel( LarvaGameClock.secondsToLoops( 14 ), LarvaGameClock.secondsToLoops( 68 ) ) );
        assertEquals( "opening 14s", LarvaSupplyRailModelBuilder.extraLabel( LarvaGameClock.secondsToLoops( 14 ), 0 ) );
        assertEquals( "", LarvaSupplyRailModelBuilder.extraLabel( 0, 0 ) );
    }

    @Test
    public void theLaneIsNamedAfterTheProvider() {
        final PlayerSupplyAnalysis empty = new PlayerSupplyAnalysis( 1, Collections.< SupplyBlock >emptyList(), 0, 15 * SupplyUnits.ONE, 1000,
                SupplyUnits.DEPOT_BUILD_LOOPS );
        final LarvaSupplyRailModelBuilder builder = new LarvaSupplyRailModelBuilder();
        assertEquals( "Depots", builder.build( "p", empty, LarvaMatchupBucket.TVZ, null, LarvaRace.TERRAN ).laneLabel );
        assertEquals( "Pylons", builder.build( "p", empty, LarvaMatchupBucket.PVZ, null, LarvaRace.PROTOSS ).laneLabel );
        assertEquals( "Overlords", builder.build( "p", empty, LarvaMatchupBucket.ZVT, null ).laneLabel );
        assertEquals( "Rank: no supply blocks", builder.build( "p", empty, LarvaMatchupBucket.TVZ, null, LarvaRace.TERRAN ).rank.getText() );
    }

    @Test
    public void theRankLineKeepsTheBoldLeague() {
        final LarvaRanking line = LarvaSupplyRailModelBuilder.rankLine( LarvaRanking.withLabel( "top 55% ", "dia", "" ) );
        assertEquals( "Rank: top 55% dia", line.getText() );
        assertEquals( "dia", line.getText().substring( line.getLabelStart(), line.getLabelEnd() ) );
        assertEquals( "Rank: no supply blocks", LarvaSupplyRailModelBuilder.rankLine( LarvaRanking.plain( "no supply blocks" ) ).getText() );
    }

    @Test
    public void theModelListsFourLinesOnlyWithExtras() {
        final LarvaSupplyRailModel withExtra = model( "opening 14s" );
        assertEquals( Arrays.asList( "Supply Management", "Rank: top 55% dia", "3 supply blocks (41s)", "opening 14s" ), withExtra.getTextLines() );
        assertEquals( 3, model( "" ).getTextLines().size() );
        assertEquals( LarvaSupplyRailPainter.LINE_STEP * 3 + LarvaSupplyRailPainter.GAP_BELOW_TEXT, LarvaSupplyRailPainter.heightOf( withExtra ) );
    }

    @Test
    public void paintsInTheHatcheryRailStyleWithAPurpleOutline() {
        final List< LarvaSupplyRailModel.Zone > zones = Arrays.asList( new LarvaSupplyRailModel.Zone( 100000L, 200000L, SupplyBlockCause.FORGOT, "red" ),
                new LarvaSupplyRailModel.Zone( 400000L, 500000L, SupplyBlockCause.PROVIDER_LOST_FAR, "orange" ) );
        final List< LarvaSupplyRailModel.Line > lines = Arrays.asList( new LarvaSupplyRailModel.Line( 80000L, 98000L, true, false ),
                new LarvaSupplyRailModel.Line( 600000L, 610000L, false, true ) );
        final LarvaSupplyRailModel model = new LarvaSupplyRailModel( LarvaRanking.plain( "Rank: n/a" ), "2 supply blocks (3:20)", "", 1000000L, zones, lines );
        final BufferedImage image = new BufferedImage( 1200, 100, BufferedImage.TYPE_INT_RGB );
        final Graphics2D g = image.createGraphics();
        g.setColor( Color.WHITE );
        g.fillRect( 0, 0, image.getWidth(), image.getHeight() );
        final List< String > tooltips = new ArrayList<>();
        final List< Rectangle > bounds = new ArrayList<>();
        final int railLeft = 200;
        final int railWidth = 1000;
        final int y = 20;
        new LarvaSupplyRailPainter().paint( g, g.getFontMetrics(), model, 10, railLeft, railWidth, y, 1000000L, new LarvaSupplyRailPainter.Hotspots() {
            @Override
            public void add( final Rectangle area, final String tooltip ) {
                bounds.add( area );
                tooltips.add( tooltip );
            }
        } );
        g.dispose();
        final int railY = y + LarvaSupplyRailPainter.RAIL_TOP;
        final int railMiddle = railY + LarvaSupplyRailPainter.RAIL_HEIGHT / 2;
        final int laneY = y + LarvaSupplyRailPainter.LANE_TOP;
        final int laneMiddle = laneY + LarvaSupplyRailPainter.LANE_HEIGHT / 2;

        // the rail: zones as bars on the gray track, the track outlined purple
        assertEquals( LarvaSupplyRailPainter.FORGOT_COLOR.getRGB(), image.getRGB( railLeft + 150, railMiddle ) );
        assertEquals( LarvaSupplyRailPainter.SCOUT_COLOR.getRGB(), image.getRGB( railLeft + 450, railMiddle ) );
        assertEquals( LarvaRailStyle.LIFETIME_RAIL_COLOR.getRGB(), image.getRGB( railLeft + 300, railMiddle ) );
        assertEquals( "purple outline on the rail's top edge", LarvaSupplyRailPainter.RAIL_OUTLINE_COLOR.getRGB(), image.getRGB( railLeft + 300, railY ) );
        assertEquals( "zone bars have the dark outline", LarvaRailStyle.OUTLINE_COLOR.getRGB(),
                image.getRGB( railLeft + 150, railY + LarvaRailStyle.BAR_INSET ) );

        // the overlord lane above it: a thin track outlined purple, green and red bars in it, a tick where an egg was killed
        assertTrue( "the lane is above the rail", laneY + LarvaSupplyRailPainter.LANE_HEIGHT < railY );
        assertEquals( "purple outline on the lane's top edge", LarvaSupplyRailPainter.RAIL_OUTLINE_COLOR.getRGB(), image.getRGB( railLeft + 300, laneY ) );
        assertEquals( LarvaSupplyRailPainter.PREVENTIVE_LINE_COLOR.getRGB(), image.getRGB( railLeft + 89, laneMiddle ) );
        assertEquals( LarvaRailStyle.LIFETIME_RAIL_COLOR.getRGB(), image.getRGB( railLeft + 150, laneMiddle ) );
        assertEquals( LarvaSupplyRailPainter.REACTIVE_LINE_COLOR.getRGB(), image.getRGB( railLeft + 604, laneMiddle ) );
        assertEquals( "killed egg tick", LarvaRailStyle.MARKER_COLOR.getRGB(), image.getRGB( railLeft + 610, laneMiddle ) );
        assertTrue( "lane name in purple left of the rail", hasPixel( image, LarvaSupplyRailPainter.RAIL_OUTLINE_COLOR, railLeft - 80, laneY - 10, railLeft - 1,
                laneY + LarvaSupplyRailPainter.LANE_HEIGHT ) );

        // hotspots: the zone bars only, nothing below the rail
        assertEquals( Arrays.asList( "red", "orange" ), tooltips );
        assertEquals( new Rectangle( railLeft + 100, railY + LarvaRailStyle.BAR_INSET, 100, LarvaSupplyRailPainter.RAIL_HEIGHT - 2 * LarvaRailStyle.BAR_INSET ),
                bounds.get( 0 ) );
        assertEquals( Color.WHITE.getRGB(), image.getRGB( railLeft + 150, railY + LarvaSupplyRailPainter.RAIL_HEIGHT + 4 ) );
    }

    private static boolean hasPixel( final BufferedImage image, final Color color, final int x0, final int y0, final int x1, final int y1 ) {
        for ( int x = x0; x <= x1; x++ )
            for ( int y = Math.max( 0, y0 ); y <= y1; y++ )
                if ( image.getRGB( x, y ) == color.getRGB() )
                    return true;
        return false;
    }

    private static LarvaSupplyRailModel model( final String extra ) {
        return new LarvaSupplyRailModel( LarvaSupplyRailModelBuilder.rankLine( LarvaRanking.withLabel( "top 55% ", "dia", "" ) ), "3 supply blocks (41s)",
                extra, 1000L, Collections.< LarvaSupplyRailModel.Zone >emptyList(), Collections.< LarvaSupplyRailModel.Line >emptyList() );
    }
}
