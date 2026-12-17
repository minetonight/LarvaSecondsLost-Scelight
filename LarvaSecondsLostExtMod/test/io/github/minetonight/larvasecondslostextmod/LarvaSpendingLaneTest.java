package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import io.github.minetonight.larvasecondslostextmod.rhythm.RoundSnapshot;
import io.github.minetonight.larvasecondslostextmod.rhythm.SpendingGap;
import io.github.minetonight.larvasecondslostextmod.rhythm.SpendingRound;
import io.github.minetonight.larvasecondslostextmod.supply.SupplyUnits;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.Test;

/** E22-S08 tooltips and E22-S09 lane pixels. */
public class LarvaSpendingLaneTest {

    private static LarvaPlayerResourceSnapshot resources( final int loop, final int minerals, final int used, final int made ) {
        return new LarvaPlayerResourceSnapshot( "A", loop, "", Integer.valueOf( minerals ), Integer.valueOf( 120 ), Integer.valueOf( used * SupplyUnits.ONE ),
                Integer.valueOf( made * SupplyUnits.ONE ), Integer.valueOf( 40 ) );
    }

    private static RoundSnapshot snapshot( final int larvaLeft, final boolean couldSpend, final LarvaPlayerResourceSnapshot resources ) {
        final Map< String, Integer > hatched = new LinkedHashMap<>();
        hatched.put( "Drone", Integer.valueOf( 3 ) );
        hatched.put( "Overlord", Integer.valueOf( 1 ) );
        return new RoundSnapshot( larvaLeft, resources, couldSpend, hatched, 0, 0 );
    }

    private static SpendingRound round( final int start, final int end, final int eggs ) {
        final List< Integer > tags = new ArrayList<>();
        for ( int i = 0; i < eggs; i++ )
            tags.add( Integer.valueOf( i ) );
        return new SpendingRound( start, end, tags );
    }

    @Test
    public void tooltipAsInTheEpic() {
        // 7:42 = 10349 loops (game clock), 7:44 = 10394, sample at 7:46 = 10439
        final String html = LarvaSpendingTooltipText.tooltip( round( 10349, 10394, 4 ), snapshot( 3, true, resources( 10439, 325, 70, 90 ) ),
                new SpendingGap( 0, 10035, LarvaGameClock.secondsToLoops( 14 ), 0, 0, 0, SpendingGap.Reason.KEPT, LarvaGamePhase.MID ) );
        assertEquals( "<html><b>Larva spent: 4 eggs</b><br/>Round: 7:42 - 7:44 (3 drones, 1 overlord)<br/>Gap since the last round: 14s<br/>"
                + "Larva left: 3 (minerals and supply allowed more)<br/>Supply: 70/90 at 7:46<br/>40 workers · army supply 30<br/>Resource snapshot: 7:46<br/>Minerals: 325, Gas: 120</html>",
                html );
    }

    /** 2026-12-17: the workers, the drones in eggs and the army supply under the supply, as the T/P townhall rails show them. */
    @Test
    public void tooltipShowsWorkersDronesInEggsAndArmySupply() {
        final List< int[] > droneEggs = Arrays.asList( new int[] { 10_000, 10_300 }, new int[] { 10_349, 10_620 }, new int[] { 10_394, 10_665 } );
        final String html = LarvaSpendingTooltipText.tooltip( round( 10349, 10394, 4 ), snapshot( 3, true, resources( 10439, 325, 70, 90 ) ), null,
                droneEggs );
        // 70 supply used - 40 workers - 2 drones in eggs = 28 army supply
        assertTrue( html, html.contains( "Supply: 70/90 at 7:46<br/>40 workers + 2 in eggs · army supply 28<br/>" ) );
    }

    @Test
    public void tooltipVariants() {
        final SpendingRound one = round( 10349, 10349, 1 );
        final RoundSnapshot single = new RoundSnapshot( 0, null, false, Collections.singletonMap( "Zergling", Integer.valueOf( 2 ) ), 1, 1 );
        assertEquals( "Larva spent: 1 egg", LarvaSpendingTooltipText.title( one ) );
        assertEquals( "Round: 7:42 (2 zerglings, 1 egg killed, 1 still an egg at the end)", LarvaSpendingTooltipText.roundLine( one, single ) );
        assertEquals( "Larva left: 0", LarvaSpendingTooltipText.larvaLeftLine( single ) );
        assertEquals( "Larva left: 2 (not enough minerals or supply at 7:46)",
                LarvaSpendingTooltipText.larvaLeftLine( snapshot( 2, false, resources( 10439, 20, 70, 90 ) ) ) );
        assertEquals( "Larva left: 2", LarvaSpendingTooltipText.larvaLeftLine( snapshot( 2, false, null ) ) );
        assertTrue( LarvaSpendingTooltipText.tooltip( one, single, null ).contains( "Supply: unknown" ) );
        assertEquals( "Gap since the last round: 1:05 (left out: no larva for most of it)", LarvaSpendingTooltipText.gapLine(
                new SpendingGap( 0, 0, LarvaGameClock.secondsToLoops( 65 ), 900, 0, 900, SpendingGap.Reason.NO_LARVA, LarvaGamePhase.EARLY ) ) );
        assertEquals( "Gap since the last round: 20s (left out: supply blocked for most of it)", LarvaSpendingTooltipText.gapLine(
                new SpendingGap( 0, 0, LarvaGameClock.secondsToLoops( 20 ), 0, 300, 300, SpendingGap.Reason.SUPPLY, LarvaGamePhase.MID ) ) );
        assertEquals( "200/200", LarvaSpendingTooltipText.supply( resources( 0, 0, 200, 214 ) ) ); // the cap counts up to 200
        assertEquals( "swarm hosts", LarvaSpendingTooltipText.unitName( "SwarmHostMP", 2 ) );
        assertEquals( "roaches", LarvaSpendingTooltipText.unitName( "Roach", 3 ) );
        assertEquals( "roach", LarvaSpendingTooltipText.unitName( "Roach", 1 ) );
        assertEquals( "zerglings", LarvaSpendingTooltipText.unitName( "Zergling", 10 ) );
        assertEquals( "corruptors", LarvaSpendingTooltipText.unitName( "Corruptor", 2 ) );
        assertEquals( "brood lords", LarvaSpendingTooltipText.unitName( "BroodLord", 2 ) );
        assertEquals( "boxes", LarvaSpendingTooltipText.plural( "box" ) );
        assertEquals( "flies", LarvaSpendingTooltipText.plural( "fly" ) );
        assertEquals( "days", LarvaSpendingTooltipText.plural( "day" ) );
        assertEquals( "Larva left: 9 (maxed out)", LarvaSpendingTooltipText.larvaLeftLine(
                new RoundSnapshot( 9, resources( 17117, 720, 190, 200 ), false, Collections.< String, Integer >emptyMap(), 0, 0, true ) ) );
        assertEquals( "Larva left: 11 (maxed out at 12:44)", LarvaSpendingTooltipText.larvaLeftLine( snapshot( 11, false, resources( 17117, 720, 200, 200 ) ) ) );
        assertEquals( "Larva left: 2 (not enough minerals or supply at 7:46)",
                LarvaSpendingTooltipText.larvaLeftLine( snapshot( 2, false, resources( 10439, 20, 190, 200 ) ) ) ); // free supply, no minerals
        assertEquals( "drone", LarvaSpendingTooltipText.unitName( "Drone", 1 ) );
    }

    @Test
    public void paintsTicksBoxesAndRedTicks() {
        final List< LarvaSpendingLaneModel.Tick > ticks = Arrays.asList(
                new LarvaSpendingLaneModel.Tick( 100000L, 3, true, "box" ), // a box fits before the next tick
                new LarvaSpendingLaneModel.Tick( 300000L, 2, true, "red" ), // the next tick is 5 px later: red tick, no box
                new LarvaSpendingLaneModel.Tick( 305000L, 0, false, "plain" ),
                new LarvaSpendingLaneModel.Tick( 600000L, 4, false, "no money" ) ); // larva left, no money: plain green tick
        final LarvaSpendingLaneModel model = new LarvaSpendingLaneModel( ticks );
        final BufferedImage image = new BufferedImage( 1200, 60, BufferedImage.TYPE_INT_RGB );
        final Graphics2D g = image.createGraphics();
        g.setColor( Color.WHITE );
        g.fillRect( 0, 0, image.getWidth(), image.getHeight() );
        final List< String > tooltips = new ArrayList<>();
        final List< Rectangle > bounds = new ArrayList<>();
        final int railLeft = 200;
        final int y = 20;
        final int height = new LarvaSpendingLanePainter().paint( g, g.getFontMetrics(), model, railLeft, 1000, y, 1000000L,
                new LarvaSpendingLanePainter.Hotspots() {
                    @Override
                    public void add( final Rectangle area, final String tooltip ) {
                        bounds.add( area );
                        tooltips.add( tooltip );
                    }
                } );
        final int boxWidth = LarvaSpendingLanePainter.boxWidth( g.getFontMetrics() );
        g.dispose();
        assertEquals( LarvaSpendingLanePainter.ROW_HEIGHT, height );
        final int bandTop = y + LarvaSpendingLanePainter.BAND_TOP;
        final int bandBottom = bandTop + LarvaSpendingLanePainter.BAND_HEIGHT - 1;
        final int middle = bandTop + LarvaSpendingLanePainter.BAND_HEIGHT / 2;

        assertEquals( LarvaPalette.LIGHT.spendingTick.getRGB(), image.getRGB( railLeft + 100, bandTop ) ); // the tick fills the band
        assertEquals( LarvaPalette.LIGHT.spendingTick.getRGB(), image.getRGB( railLeft + 100, bandBottom ) );
        assertEquals( LarvaPalette.LIGHT.spendingLeftover.getRGB(), image.getRGB( railLeft + 100 + 2 + boxWidth - 2, middle ) ); // box, right edge
        assertEquals( LarvaPalette.LIGHT.spendingRedTick.getRGB(), image.getRGB( railLeft + 300, middle ) );
        assertNotEquals( LarvaPalette.LIGHT.spendingLeftover.getRGB(), image.getRGB( railLeft + 302 + boxWidth / 2, middle ) ); // no box there
        assertEquals( LarvaPalette.LIGHT.spendingTick.getRGB(), image.getRGB( railLeft + 305, middle ) );
        assertEquals( LarvaPalette.LIGHT.spendingTick.getRGB(), image.getRGB( railLeft + 600, middle ) );
        assertNotEquals( LarvaPalette.LIGHT.spendingLeftover.getRGB(), image.getRGB( railLeft + 604, middle ) );
        assertEquals( Color.WHITE.getRGB(), image.getRGB( railLeft + 100, bandTop - 1 ) ); // nothing above the band
        assertEquals( Color.WHITE.getRGB(), image.getRGB( railLeft + 100, bandBottom + 1 ) ); // nothing below it

        assertEquals( Arrays.asList( "box", "box", "red", "plain", "no money" ), tooltips ); // the box and its tick share the tooltip
        assertTrue( bounds.get( 0 ).contains( railLeft + 104, middle ) );
        int textPixels = 0; // the lane name, left of the track
        for ( int x = 0; x < railLeft; x++ )
            for ( int row = bandTop; row <= bandBottom; row++ )
                if ( image.getRGB( x, row ) != Color.WHITE.getRGB() )
                    textPixels++;
        assertTrue( textPixels > 20 );
    }
}
