package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import io.github.minetonight.larvasecondslostextmod.gaps.Gap;
import io.github.minetonight.larvasecondslostextmod.gaps.GapHistogram;
import io.github.minetonight.larvasecondslostextmod.gaps.GapKind;
import io.github.minetonight.larvasecondslostextmod.gaps.PlayerGaps;
import io.github.minetonight.larvasecondslostextmod.production.ProductionGroup;
import io.github.minetonight.larvasecondslostextmod.production.StructureTimeline;
import io.github.minetonight.larvasecondslostextmod.production.StructureTimelineFixtures;
import io.github.minetonight.larvasecondslostextmod.rhythm.SpendingGap;

import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.Test;

/** Epic 29: the gap histogram's painting, texts and dropdowns, and where it stands beside the metrics table. */
public class LarvaGapHistogramTest {

    private static final int LEFT = 10;

    private static final int TOP = 10;

    private static final int HEIGHT = 200;

    /** A Terran: army production gaps of 2, 2, 5 and 30 s; MULE gaps of 1 s; two phases. */
    private static PlayerGaps terran() {
        final Map< LarvaGamePhase, LarvaPhaseInterval > phases = new EnumMap<>( LarvaGamePhase.class );
        phases.put( LarvaGamePhase.EARLY, new LarvaPhaseInterval( LarvaGamePhase.EARLY, 0, 5000 ) );
        phases.put( LarvaGamePhase.MID, new LarvaPhaseInterval( LarvaGamePhase.MID, 5000, 20000 ) );
        final Map< GapKind, List< Gap > > gaps = new LinkedHashMap<>();
        gaps.put( GapKind.ARMY_PRODUCTION, Arrays.asList( new Gap( 1000, 45 ), new Gap( 2000, 45 ), new Gap( 6000, 112 ), new Gap( 9000, 672 ) ) );
        gaps.put( GapKind.MULE, Arrays.asList( new Gap( 3000, 22 ) ) );
        return new PlayerGaps( gaps, phases );
    }

    private static final class Recorded implements LarvaGapHistogramPainter.Hotspots {

        final List< Rectangle > bounds = new ArrayList<>();

        final List< String > tooltips = new ArrayList<>();

        final List< Rectangle > combos = new ArrayList<>();

        @Override
        public void add( final Rectangle area, final String tooltip ) {
            bounds.add( area );
            tooltips.add( tooltip );
        }

        @Override
        public void combo( final Rectangle area, final boolean kindCombo ) {
            combos.add( area );
        }
    }

    private static Graphics2D graphics( final BufferedImage image ) {
        final Graphics2D g = image.createGraphics();
        g.setFont( new Font( Font.SANS_SERIF, Font.PLAIN, 12 ) );
        return g;
    }

    @Test
    public void eachSecondWithGapsIsOneLineWithItsTooltip() {
        final BufferedImage image = new BufferedImage( 400, 240, BufferedImage.TYPE_INT_RGB );
        final Graphics2D g = graphics( image );
        final Recorded hotspots = new Recorded();
        final GapHistogram histogram = new LarvaGapHistogramPainter().paint( g, g.getFontMetrics(), terran(), GapKind.ARMY_PRODUCTION, null, LEFT,
                TOP, LarvaGapHistogramPainter.WIDTH, HEIGHT, hotspots );
        g.dispose();
        assertEquals( 4, histogram.getTotal() );
        assertEquals( 2, hotspots.combos.size() );
        // the median first, then the lines at 2, 5 and 30 s
        assertEquals( 4, hotspots.tooltips.size() );
        assertTrue( hotspots.tooltips.get( 0 ), hotspots.tooltips.get( 0 ).contains( "median <b>3.5 s</b>" ) );
        assertEquals( "<html><b>2 s</b>: 2 of 4 army production gaps</html>", hotspots.tooltips.get( 1 ) );
        assertEquals( "<html><b>30 s</b>: 1 of 4 army production gaps</html>", hotspots.tooltips.get( 3 ) );
        // the 30 s line stands right of the 2 s line, the 2 s line is the tallest: its column is red at the top of the plot
        final Rectangle two = hotspots.bounds.get( 1 );
        final Rectangle thirty = hotspots.bounds.get( 3 );
        assertTrue( thirty.x > two.x + 200 );
        final int lineX = two.x + two.width / 2;
        assertEquals( LarvaPalette.LIGHT.lostTime.getRGB(), image.getRGB( lineX, two.y + 2 ) );
        assertEquals( LarvaPalette.LIGHT.lostTime.getRGB(), image.getRGB( thirty.x + thirty.width / 2, two.y + two.height - 3 ) );
    }

    @Test
    public void thePhaseChoosesTheGapsThatEndInIt() {
        final BufferedImage image = new BufferedImage( 400, 240, BufferedImage.TYPE_INT_RGB );
        final Graphics2D g = graphics( image );
        final Recorded hotspots = new Recorded();
        final GapHistogram histogram = new LarvaGapHistogramPainter().paint( g, g.getFontMetrics(), terran(), GapKind.ARMY_PRODUCTION,
                LarvaGamePhase.MID, LEFT, TOP, LarvaGapHistogramPainter.WIDTH, HEIGHT, hotspots );
        g.dispose();
        assertEquals( 2, histogram.getTotal() );
        assertEquals( "<html><b>5 s</b>: 1 of 2 army production gaps in the Mid phase</html>", hotspots.tooltips.get( 1 ) );
    }

    @Test
    public void anEmptyHistogramSaysSo() {
        final BufferedImage image = new BufferedImage( 400, 240, BufferedImage.TYPE_INT_RGB );
        final Graphics2D g = graphics( image );
        final Recorded hotspots = new Recorded();
        new LarvaGapHistogramPainter().paint( g, g.getFontMetrics(), terran(), GapKind.MULE, LarvaGamePhase.LATE, LEFT, TOP,
                LarvaGapHistogramPainter.WIDTH, HEIGHT, hotspots );
        g.dispose();
        assertTrue( hotspots.tooltips.isEmpty() );
        assertEquals( 2, hotspots.combos.size() );
        assertEquals( "No MULE gaps end in the Late phase.", LarvaGapHistogramPainter.emptyText( GapKind.MULE, LarvaGamePhase.LATE ) );
        assertEquals( "No larva spending gaps.", LarvaGapHistogramPainter.emptyText( GapKind.LARVA, null ) );
    }

    @Test
    public void textsAreImpersonalWithPlurals() {
        final GapHistogram one = GapHistogram.of( Arrays.asList( new Gap( 10, 22 ) ) );
        assertEquals( "1 gap, median 1.0 s", LarvaGapHistogramPainter.summary( one ) );
        assertEquals( "4 gaps, median 3.5 s", LarvaGapHistogramPainter.summary( terran().histogram( GapKind.ARMY_PRODUCTION, null ) ) );
        assertNull( LarvaGapHistogramPainter.summary( GapHistogram.of( Collections.< Gap > emptyList() ) ) );
        assertTrue( LarvaGapHistogramPainter.lineTooltip( 0, 3, one, GapKind.LARVA, null ).contains( "under half a second" ) );
        assertEquals( Arrays.asList( "All phases", "Early", "Mid", "Late", "End" ), LarvaGapHistogramPainter.phaseOptions() );
        assertEquals( Arrays.asList( "Army production gap", "MULE gap" ), LarvaGapHistogramPainter.kindOptions( terran() ) );
    }

    @Test
    public void theAxisEndsAtTheLongestGapRoundedUpToATick() {
        assertEquals( 30, LarvaGapHistogramPainter.axisMax( 30, 5 ) );
        assertEquals( 35, LarvaGapHistogramPainter.axisMax( 31, 5 ) );
        assertEquals( 1, LarvaGapHistogramPainter.axisMax( 0, 1 ) );
        assertEquals( 1, LarvaGapHistogramPainter.step( 6, 300, null ) );
        assertEquals( 5, LarvaGapHistogramPainter.step( 30, 300, null ) );
        assertEquals( 30, LarvaGapHistogramPainter.step( 200, 300, null ) );
    }

    @Test
    public void theDropdownsChooseTheGapAndThePhase() {
        final LarvaGapHistogramSection section = new LarvaGapHistogramSection();
        final Map< String, PlayerGaps > gaps = new LinkedHashMap<>();
        gaps.put( "T", terran() );
        section.setGaps( gaps );
        assertEquals( GapKind.ARMY_PRODUCTION, section.kindOf( "T" ) );
        assertNull( section.phaseOf( "T" ) );
        assertNull( section.kindOf( "Z" ) );

        final BufferedImage image = new BufferedImage( 900, 300, BufferedImage.TYPE_INT_RGB );
        final Graphics2D g = graphics( image );
        final FontMetrics fm = g.getFontMetrics();
        final List< Rectangle > tooltips = new ArrayList<>();
        final LarvaSupplyRailPainter.Hotspots sink = new LarvaSupplyRailPainter.Hotspots() {
            @Override
            public void add( final Rectangle bounds, final String tooltip ) {
                tooltips.add( bounds );
            }
        };
        final LarvaTableViewModel table = new LarvaTableViewModel( null, "Metric", new String[] { "Early" }, new String[] { "Gap" }, new String[][] { { "3.0" } } );
        final LarvaTablePainter tablePainter = new LarvaTablePainter();
        section.startPaint();
        assertEquals( 0, section.paint( g, fm, "T", tablePainter, table, 12, 20, 200, 888, sink ) );
        final int histogramLeft = new LarvaGapHistogramSection().besideLeft( fm, tablePainter, table, 12, 888 );
        assertTrue( histogramLeft > 12 );

        // open the phase dropdown and choose Mid
        final Point phaseCombo = new Point( histogramLeft + new LarvaGapHistogramPainter().comboWidth( fm, LarvaGapHistogramPainter.kindOptions( terran() ) ) + 10,
                25 );
        assertTrue( section.isClickable( phaseCombo ) );
        assertTrue( section.click( phaseCombo ) );
        assertTrue( section.isOpen() );
        section.paintOpenOptions( g, fm, sink );
        final Point mid = new Point( phaseCombo.x, 20 + LarvaGapHistogramPainter.COMBO_HEIGHT + 2 * LarvaGapHistogramPainter.OPTION_HEIGHT + 5 );
        assertTrue( section.click( mid ) );
        assertFalse( section.isOpen() );
        assertEquals( LarvaGamePhase.MID, section.phaseOf( "T" ) );
        assertEquals( GapKind.ARMY_PRODUCTION, section.kindOf( "T" ) );

        // a click elsewhere is not the histogram's
        assertFalse( section.click( new Point( 5, 290 ) ) );
        g.dispose();

        assertTrue( section.select( "T", GapKind.MULE, null ) );
        assertFalse( section.select( "T", GapKind.LARVA, null ) );
        assertEquals( GapKind.MULE, section.kindOf( "T" ) );
        assertNull( section.phaseOf( "T" ) );
    }

    @Test
    public void aNarrowPageHasTheHistogramBelowTheTable() {
        final LarvaGapHistogramSection section = new LarvaGapHistogramSection();
        section.setGaps( Collections.singletonMap( "T", terran() ) );
        final BufferedImage image = new BufferedImage( 10, 10, BufferedImage.TYPE_INT_RGB );
        final Graphics2D g = graphics( image );
        final FontMetrics fm = g.getFontMetrics();
        g.dispose();
        final LarvaTableViewModel table = new LarvaTableViewModel( null, "Metric", new String[] { "Early" }, new String[] { "Gap" }, new String[][] { { "3.0" } } );
        final LarvaTablePainter tablePainter = new LarvaTablePainter();
        assertEquals( 0, section.heightBelow( "T", fm, tablePainter, table, 12, 1200 ) );
        assertEquals( LarvaGapHistogramSection.BELOW_GAP + LarvaGapHistogramPainter.HEIGHT_BELOW, section.heightBelow( "T", fm, tablePainter, table, 12, 400 ) );
        assertEquals( 0, section.heightBelow( "Z", fm, tablePainter, table, 12, 400 ) );
    }

    @Test
    public void everyLarvaGapCountsEndingWhereItsNextRoundStarts() {
        final List< Gap > gaps = LarvaGapHistogramsBuilder.larvaGaps( Arrays.asList(
                new SpendingGap( 0, 100, 50, 0, 0, 0, SpendingGap.Reason.KEPT, LarvaGamePhase.EARLY ),
                new SpendingGap( 1, 300, 600, 600, 0, 600, SpendingGap.Reason.NO_LARVA, LarvaGamePhase.EARLY ) ) );
        assertEquals( 2, gaps.size() );
        assertEquals( 150, gaps.get( 0 ).getEndLoop() );
        assertEquals( 900, gaps.get( 1 ).getEndLoop() );
        assertEquals( 600, gaps.get( 1 ).getLengthLoops() );
        assertTrue( LarvaGapHistogramsBuilder.energyGaps( null, 1000 ).isEmpty() );
        assertNotNull( LarvaGapHistogramsBuilder.build( null ) );
    }

    /** The maintainer's follow-up (2026-12-23): worker pauses are the townhalls' idle stretches, army gaps every other slot's, both uncapped. */
    @Test
    public void townhallsGiveWorkerPausesAndTheOtherSlotsArmyGaps() {
        final StructureTimeline nexus = StructureTimelineFixtures.mainSlot( ProductionGroup.NEXUSES, new int[] { 0, 3000 },
                Arrays.asList( new int[] { 0, 270 }, new int[] { 400, 2000 } ) );
        final StructureTimeline gateway = StructureTimelineFixtures.mainSlot( ProductionGroup.GATEWAYS, new int[] { 1000, 3000 },
                Arrays.asList( new int[] { 1100, 1500 } ) );
        final List< StructureTimeline > timelines = Arrays.asList( nexus, gateway );
        final List< Gap > pauses = LarvaGapHistogramsBuilder.workerPauses( timelines );
        assertEquals( 2, pauses.size() );
        assertEquals( 400, pauses.get( 0 ).getEndLoop() );
        assertEquals( 130, pauses.get( 0 ).getLengthLoops() );
        assertEquals( 1000, pauses.get( 1 ).getLengthLoops() );
        final List< Gap > army = LarvaGapHistogramsBuilder.armyProductionGaps( timelines );
        assertEquals( 2, army.size() );
        assertEquals( 100, army.get( 0 ).getLengthLoops() );
        assertEquals( 1500, army.get( 1 ).getLengthLoops() );
    }
}
