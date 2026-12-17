package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import io.github.minetonight.larvasecondslostextmod.resources.ResourceBankLevel;
import io.github.minetonight.larvasecondslostextmod.resources.ResourceKind;
import io.github.minetonight.larvasecondslostextmod.resources.ResourceSample;
import io.github.minetonight.larvasecondslostextmod.resources.SpendingQuotient;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

/** Epic 24 (E24-S08): the line formats of the SQ dump and its check against Scelight's SQ. */
public class LarvaSqDumpCliTest {

    /** Three samples before the last command: U and I are truncated averages (3.5). */
    private static final List< ResourceSample > SAMPLES = Arrays.asList( new ResourceSample( 1, 50, 0, 0, 0 ),
            new ResourceSample( 161, 400, 100, 1000, 200 ), new ResourceSample( 321, 800, 300, 1200, 300 ) );

    @Test
    public void theSqLineHoldsTheAveragesTheThreeSqsAndScelights() {
        final SpendingQuotient sq = SpendingQuotient.of( SAMPLES, 330 );
        assertEquals( LarvaSqDumpCli.SQ_HEADER.substring( 1 ).split( "," ).length,
                LarvaSqDumpCli.sqLine( "a.SC2Replay", "-", "-", "-", "P", LarvaRace.TERRAN, null, 0, 0, sq, null ).split( ",", -1 ).length );
        // total 1650/3 = 550 and 2700/3 = 900 -> 62; minerals 416, 733 -> 64; gas 133, 166 -> 77
        assertEquals( "sq,a.SC2Replay,gold,TvT,primary,Pl ayer,TERRAN,TVT,18000,330,3,550,900,62,416,733,64,133,166,77,62",
                LarvaSqDumpCli.sqLine( "a.SC2Replay", "gold", "TvT", "primary", "Pl,ayer", LarvaRace.TERRAN, LarvaMatchupBucket.TVT, 18000, 330, sq,
                        Integer.valueOf( 62 ) ) );
    }

    @Test
    public void aPlayerWithoutSamplesHasEmptyColumns() {
        assertEquals( "sq,a.SC2Replay,-,-,-,P,,,500,-1,0,,,,,,,,,,0", LarvaSqDumpCli.sqLine( "a.SC2Replay", "-", "-", "-", "P", null, null, 500, -1,
                SpendingQuotient.of( SAMPLES, -1 ), Integer.valueOf( 0 ) ) );
    }

    @Test
    public void theCheckComparesTheTotalSqWithScelights() {
        final SpendingQuotient sq = SpendingQuotient.of( SAMPLES, 330 );
        assertTrue( LarvaSqDumpCli.matchesScelight( sq, Integer.valueOf( 62 ) ) );
        assertFalse( LarvaSqDumpCli.matchesScelight( sq, Integer.valueOf( 61 ) ) );
        assertFalse( LarvaSqDumpCli.matchesScelight( sq, null ) );
        final SpendingQuotient none = SpendingQuotient.of( SAMPLES, 1 ); // no sample before the last command
        assertTrue( LarvaSqDumpCli.matchesScelight( none, Integer.valueOf( 0 ) ) ); // Scelight keeps its default
        assertTrue( LarvaSqDumpCli.matchesScelight( none, null ) );
        assertFalse( LarvaSqDumpCli.matchesScelight( none, Integer.valueOf( 40 ) ) );
    }

    @Test
    public void labelAndSegmentLines() {
        assertEquals( Collections.< String >emptyList(), LarvaSqDumpCli.labelLines( "a.SC2Replay", "P", null ) );
        final LarvaResourceLanesModel model = new LarvaResourceLanesModel( "P", Collections.singletonList( new LarvaResourceLanesModel.Lane(
                ResourceKind.GAS, "Gas available", Integer.valueOf( 77 ), LarvaRanking.withLabel( "top 30% ", "dia", "" ),
                Collections.< LarvaResourceLanesModel.Segment >emptyList() ) ) );
        assertEquals( Collections.singletonList( "label,a.SC2Replay,P,GAS,Gas available (77 SQ) top 30% dia" ),
                LarvaSqDumpCli.labelLines( "a.SC2Replay", "P", model ) );
        // banks 50, 500, 1100 (minerals 50, 400, 800; gas 0, 100, 300): the last sample opens no window
        assertEquals( Arrays.asList( "segment,a.SC2Replay,P,RESOURCES,1,161," + ResourceBankLevel.EMPTY + ",50",
                "segment,a.SC2Replay,P,RESOURCES,161,321," + ResourceBankLevel.YELLOW + ",500",
                "segment,a.SC2Replay,P,MINERALS,1,161,EMPTY,50", "segment,a.SC2Replay,P,MINERALS,161,321,YELLOW,400",
                "segment,a.SC2Replay,P,GAS,1,321,EMPTY,100" ), LarvaSqDumpCli.segmentLines( "a.SC2Replay", "P", SAMPLES ) );
    }
}
