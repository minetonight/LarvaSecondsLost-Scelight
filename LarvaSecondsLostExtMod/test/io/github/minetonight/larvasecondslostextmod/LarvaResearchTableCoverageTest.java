package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import io.github.minetonight.larvasecondslostextmod.production.ResearchEventCollector;
import io.github.minetonight.larvasecondslostextmod.production.TrainTimeTable;

import java.io.InputStream;
import java.util.Properties;

import org.junit.Test;

/**
 * 2026-12-19 (maintainer: every upgrade of every building must show, researching, finished, cancelled or unfinished): every research of the
 * packaged table has a research structure, a time at the last measured build and a popular name, and every button without a name in
 * Scelight names a research of the family it is on.
 */
public class LarvaResearchTableCoverageTest {

    private static Properties packaged() throws Exception {
        final Properties p = new Properties();
        try ( InputStream in = TrainTimeTable.class.getResourceAsStream( TrainTimeTable.RESOURCE ) ) {
            p.load( in );
        }
        return p;
    }

    @Test
    public void everyResearchHasAStructureATimeAndAName() throws Exception {
        final TrainTimeTable table = TrainTimeTable.packaged();
        int researches = 0;
        for ( final String key : packaged().stringPropertyNames() ) {
            if ( !key.startsWith( TrainTimeTable.RESEARCH_AT ) )
                continue;
            final String upgrade = key.substring( TrainTimeTable.RESEARCH_AT.length() );
            assertNotNull( upgrade, ResearchEventCollector.familyOf( table.researchStructureOf( upgrade ) ) );
            assertNotNull( upgrade, table.researchLoops( upgrade, table.getLastMeasuredBuild() ) );
            assertTrue( upgrade, LarvaUpgradeNames.isKnown( upgrade ) );
            researches++;
        }
        assertTrue( researches >= 97 );
    }

    @Test
    public void everyUnnamedButtonNamesAResearchOfItsFamily() throws Exception {
        final TrainTimeTable table = TrainTimeTable.packaged();
        int buttons = 0;
        for ( final String key : packaged().stringPropertyNames() ) {
            if ( !key.startsWith( TrainTimeTable.RESEARCH_BUTTON ) )
                continue;
            final String[] parts = key.substring( TrainTimeTable.RESEARCH_BUTTON.length() ).split( "\\." );
            final String upgrade = table.researchOfButton( parts[ 0 ], Integer.parseInt( parts[ 1 ] ), table.getLastMeasuredBuild() );
            assertEquals( key, parts[ 0 ], ResearchEventCollector.familyOf( table.researchStructureOf( upgrade ) ) );
            assertTrue( key, table.isResearchButton( Integer.parseInt( parts[ 1 ] ) ) );
            buttons++;
        }
        assertEquals( 8, buttons );
    }
}
