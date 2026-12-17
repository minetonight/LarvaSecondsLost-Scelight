package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.InputStream;
import java.util.Properties;

import org.junit.Test;

public class LarvaUpgradeNamesTest {

    @Test
    public void everyResearchOfTheTrainTableHasAPopularName() throws Exception {
        final Properties table = new Properties();
        try ( InputStream in = LarvaUpgradeNamesTest.class.getResourceAsStream( "larva-train-times.properties" ) ) {
            table.load( in );
        }
        int researches = 0;
        for ( final String key : table.stringPropertyNames() ) {
            if ( !key.startsWith( "research." ) )
                continue;
            researches++;
            final String id = key.substring( "research.".length() );
            assertTrue( id, LarvaUpgradeNames.isKnown( id ) );
        }
        assertTrue( researches > 50 );
    }

    @Test
    public void unknownIdsFallBackToTheirWords() {
        assertFalse( LarvaUpgradeNames.isKnown( "ProtossSomeNewUpgradeLevel2" ) );
        assertEquals( "Some New Upgrade 2", LarvaUpgradeNames.of( "ProtossSomeNewUpgradeLevel2" ) );
        assertEquals( "Fancy", LarvaUpgradeNames.of( "FancyResearch" ) );
    }

}
