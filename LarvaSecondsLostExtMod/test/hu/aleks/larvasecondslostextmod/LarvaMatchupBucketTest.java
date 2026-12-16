package hu.aleks.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;

import org.junit.Test;

/** E23-S04: races and matchups of every player, and the Zerg tables keep their four buckets. */
public class LarvaMatchupBucketTest {

    @Test
    public void raceNamesInAnyCase() {
        assertEquals( LarvaRace.ZERG, LarvaRace.fromName( "ZERG" ) );
        assertEquals( LarvaRace.TERRAN, LarvaRace.fromName( "Terran" ) );
        assertEquals( LarvaRace.PROTOSS, LarvaRace.fromName( " protoss " ) );
        assertEquals( LarvaRace.OTHER, LarvaRace.fromName( "RANDOM" ) );
        assertEquals( LarvaRace.OTHER, LarvaRace.fromName( null ) );
        assertTrue( LarvaRace.TERRAN.isTerranOrProtoss() );
        assertFalse( LarvaRace.ZERG.isTerranOrProtoss() );
    }

    @Test
    public void zvtSeenFromBothPlayers() {
        assertEquals( LarvaMatchupBucket.ZVT, LarvaMatchupBucket.of( LarvaRace.ZERG, LarvaRace.TERRAN ) );
        assertEquals( LarvaMatchupBucket.TVZ, LarvaMatchupBucket.of( LarvaRace.TERRAN, LarvaRace.ZERG ) );
        assertEquals( LarvaMatchupBucket.ZVP, LarvaMatchupBucket.of( LarvaRace.ZERG, LarvaRace.PROTOSS ) );
        assertEquals( LarvaMatchupBucket.PVZ, LarvaMatchupBucket.of( LarvaRace.PROTOSS, LarvaRace.ZERG ) );
        assertEquals( "TvZ", LarvaMatchupBucket.TVZ.getLabel() );
    }

    @Test
    public void zvzUnchangedAndOtherPairingsHaveNoMatchup() {
        assertEquals( LarvaMatchupBucket.ZVZ, LarvaMatchupBucket.of( LarvaRace.ZERG, LarvaRace.ZERG ) );
        assertNull( LarvaMatchupBucket.of( LarvaRace.TERRAN, LarvaRace.PROTOSS ) );
        assertNull( LarvaMatchupBucket.of( LarvaRace.PROTOSS, LarvaRace.PROTOSS ) );
        assertNull( LarvaMatchupBucket.of( LarvaRace.ZERG, LarvaRace.OTHER ) );
        assertNull( LarvaMatchupBucket.of( null, LarvaRace.ZERG ) );
    }

    @Test
    public void zergTablesKeepTheirFourBuckets() {
        assertEquals( Arrays.asList( LarvaMatchupBucket.ALL, LarvaMatchupBucket.ZVP, LarvaMatchupBucket.ZVT, LarvaMatchupBucket.ZVZ ),
                LarvaMatchupBucket.ZERG_BUCKETS );
    }
}
