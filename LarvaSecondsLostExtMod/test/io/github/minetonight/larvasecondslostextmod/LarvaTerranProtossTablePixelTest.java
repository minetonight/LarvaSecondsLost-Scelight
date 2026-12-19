package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assume.assumeTrue;

import io.github.minetonight.larvasecondslostextmod.production.TerranProtossTestPlayers;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.util.EnumMap;
import java.util.Map;

import javax.imageio.ImageIO;

import org.junit.Test;

/**
 * The T/P tables' pixel references (E23-S18): a Terran milestones table with its two uptime columns over a Terran phase table, painted
 * as the replay page paints them, at 1,000 and 420 px. Skipped where the font fingerprint differs, as {@link LarvaPhaseTablePixelParityTest};
 * regenerate with {@code -Dlarva.parity.writeDir=<dir>}. The Zerg references do not change.
 */
public class LarvaTerranProtossTablePixelTest {

    private static final File RESOURCES = new File( "test/resources" );

    @Test
    public void wideRenderingMatchesTheReference() throws IOException {
        assertMatchesReference( 1000, "phase-table-tp-wide.png" );
    }

    @Test
    public void narrowRenderingMatchesTheReference() throws IOException {
        assertMatchesReference( 420, "phase-table-tp-narrow.png" );
    }

    /** A Terran phase table with every kind of cell: spans, the two merged game rows, percents, rankings (bold league), over and under, energy, seconds, n/a. */
    static LarvaTableViewModel terranPhaseTable() {
        final String[] rows = LarvaTerranProtossTableViewModels.phaseRowLabels( LarvaRace.TERRAN );
        final String[][] cells = { { "0:00-4:38", "4:38-7:15", "7:15-21:04", "n/a" }, { "96", "74", "14", "n/a" },
                { "top 30% pro", "top 55% GM", "n/a", "n/a" }, { "6.1s (41 gaps)", "12.4s (63 gaps)", "17.0s (88 gaps)", "n/a" }, { "top 45% GM", "top 5% pro", "top 100% dia", "n/a" },
                { "", "", "", "" }, { "", "", "", "" }, { "73", "76", "51", "n/a" }, { "top 30% GM", "top 35% pro", "n/a", "n/a" }, { "18", "20", "8", "n/a" },
                { "68 (under)", "83 (under)", "125 (over)", "n/a" }, { "top 80% pro", "top 100% plat/dia/masters", "n/a", "n/a" },
                { "2.2", "16.2", "38.3", "n/a" }, { "top 10% pro", "top 60% GM", "top 100% silver", "n/a" } };
        final LarvaTableViewModel.Bold[][] bold = new LarvaTableViewModel.Bold[ cells.length ][ 4 ];
        for ( int row = 0; row < cells.length; row++ )
            for ( int column = 0; column < 3; column++ )
                if ( rows[ row ].endsWith( "ranking" ) && !"n/a".equals( cells[ row ][ column ] ) && !cells[ row ][ column ].contains( "silver" ) ) {
                    final int start = cells[ row ][ column ].indexOf( "% " ) + 2;
                    bold[ row ][ column ] = LarvaTableViewModel.boldLabel( LarvaRanking.withLabel( cells[ row ][ column ].substring( 0, start ),
                            cells[ row ][ column ].substring( start ), "" ) );
                }
        final String[] headers = new String[ LarvaGamePhase.values().length ];
        for ( int column = 0; column < headers.length; column++ )
            headers[ column ] = LarvaPhaseHeaderLabels.resolve( LarvaGamePhase.values()[ column ] );
        return LarvaTerranProtossTableViewModels
                .gameLine( "3:45", LarvaRanking.withLabel( "top 30% ", "GM", "" ), "62", "n/a", LarvaRanking.withLabel( "top 40% ", "dia", "" ) )
                .applyTo( new LarvaTableViewModel( null, LarvaTableViewModel.DEFAULT_CORNER_LABEL, headers, rows, cells, bold ), rows );
    }

    static LarvaTableViewModel terranMilestoneTable() {
        final Map< LarvaMilestone, Integer > loops = new EnumMap<>( LarvaMilestone.class );
        final int[] seconds = { 300, 371, 378, 435, 514, -1, 728 };
        for ( int i = 0; i < LarvaMilestone.of( LarvaRace.TERRAN ).length; i++ )
            if ( seconds[ i ] > 0 )
                loops.put( LarvaMilestone.of( LarvaRace.TERRAN )[ i ], Integer.valueOf( LarvaGameClock.secondsToLoops( seconds[ i ] ) ) );
        return LarvaTerranProtossTableViewModels.milestoneTable( new LarvaPlayerMilestones( LarvaMatchupBucket.TVZ, loops ),
                TerranProtossTestPlayers.terran() );
    }

    static BufferedImage render( final int width ) {
        final LarvaTableViewModel milestones = terranMilestoneTable();
        final LarvaTableViewModel phases = terranPhaseTable();
        final int height = 12 + LarvaTimelinePreviewComp.tableHeight( milestones ) + 24 + LarvaTimelinePreviewComp.tableHeight( phases ) + 12;
        final BufferedImage image = new BufferedImage( width, height, BufferedImage.TYPE_INT_RGB );
        final Graphics2D g = image.createGraphics();
        try {
            g.setColor( Color.WHITE );
            g.fillRect( 0, 0, width, height );
            g.setFont( new Font( LarvaPhaseTableRenderFixture.FIXTURE_FONT_FAMILY, Font.PLAIN, LarvaPhaseTableRenderFixture.FIXTURE_FONT_SIZE ) );
            final LarvaTablePainter painter = new LarvaTablePainter();
            painter.paint( g, g.getFontMetrics(), milestones, 12, 12, width - 24 );
            painter.paint( g, g.getFontMetrics(), phases, 12, 12 + LarvaTimelinePreviewComp.tableHeight( milestones ) + 24, width - 24 );
        }
        finally {
            g.dispose();
        }
        return image;
    }

    private static void assertMatchesReference( final int width, final String referenceName ) throws IOException {
        final File fingerprintFile = new File( RESOURCES, "font-fingerprint.txt" );
        final BufferedImage actual = render( width );
        final String writeDir = System.getProperty( "larva.parity.writeDir" );
        if ( writeDir != null )
            ImageIO.write( actual, "png", new File( writeDir, referenceName ) );
        final File referenceFile = new File( RESOURCES, referenceName );
        assumeTrue( "reference files not found (run from the module folder)", fingerprintFile.isFile() && referenceFile.isFile() );
        final String expectedFingerprint = new String( Files.readAllBytes( fingerprintFile.toPath() ), Charset.forName( "UTF-8" ) );
        assumeTrue( "font metrics differ from the machine that captured the reference",
                expectedFingerprint.equals( LarvaPhaseTableRenderFixture.fontFingerprint() ) );
        final BufferedImage expected = ImageIO.read( referenceFile );
        assertEquals( "width", expected.getWidth(), actual.getWidth() );
        assertEquals( "height", expected.getHeight(), actual.getHeight() );
        for ( int y = 0; y < expected.getHeight(); y++ )
            for ( int x = 0; x < expected.getWidth(); x++ )
                assertEquals( "pixel " + x + "," + y, expected.getRGB( x, y ) & 0xFFFFFF, actual.getRGB( x, y ) & 0xFFFFFF );
    }
}
