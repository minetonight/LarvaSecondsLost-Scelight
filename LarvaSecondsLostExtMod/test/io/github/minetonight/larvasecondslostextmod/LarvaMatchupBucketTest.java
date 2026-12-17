package io.github.minetonight.larvasecondslostextmod;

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
        assertNull( LarvaMatchupBucket.of( LarvaRace.ZERG, LarvaRace.OTHER ) );
        assertNull( LarvaMatchupBucket.of( LarvaRace.TERRAN, LarvaRace.OTHER ) );
        assertNull( LarvaMatchupBucket.of( LarvaRace.OTHER, LarvaRace.TERRAN ) );
        assertNull( LarvaMatchupBucket.of( null, LarvaRace.ZERG ) );
        assertNull( LarvaMatchupBucket.of( LarvaRace.PROTOSS, null ) );
    }

    /** Epic 24 (3.1): Terran and Protoss have a matchup against every race. */
    @Test
    public void terranAndProtossInEveryMatchup() {
        assertEquals( LarvaMatchupBucket.TVP, LarvaMatchupBucket.of( LarvaRace.TERRAN, LarvaRace.PROTOSS ) );
        assertEquals( LarvaMatchupBucket.TVT, LarvaMatchupBucket.of( LarvaRace.TERRAN, LarvaRace.TERRAN ) );
        assertEquals( LarvaMatchupBucket.PVT, LarvaMatchupBucket.of( LarvaRace.PROTOSS, LarvaRace.TERRAN ) );
        assertEquals( LarvaMatchupBucket.PVP, LarvaMatchupBucket.of( LarvaRace.PROTOSS, LarvaRace.PROTOSS ) );
        assertEquals( "PvT", LarvaMatchupBucket.PVT.getLabel() );
        assertEquals( LarvaRace.TERRAN, LarvaMatchupBucket.TVP.getPlayerRace() );
        assertEquals( LarvaRace.PROTOSS, LarvaMatchupBucket.PVP.getPlayerRace() );
        assertNull( LarvaMatchupBucket.ALL.getPlayerRace() );
    }

    /** Each race's table buckets: All first, then the matchup against Zerg, then the others (3.1). */
    @Test
    public void bucketsPerRace() {
        assertEquals( LarvaMatchupBucket.ZERG_BUCKETS, LarvaMatchupBucket.bucketsOf( LarvaRace.ZERG ) );
        assertEquals( Arrays.asList( LarvaMatchupBucket.ALL, LarvaMatchupBucket.TVZ, LarvaMatchupBucket.TVP, LarvaMatchupBucket.TVT ),
                LarvaMatchupBucket.bucketsOf( LarvaRace.TERRAN ) );
        assertEquals( Arrays.asList( LarvaMatchupBucket.ALL, LarvaMatchupBucket.PVZ, LarvaMatchupBucket.PVT, LarvaMatchupBucket.PVP ),
                LarvaMatchupBucket.bucketsOf( LarvaRace.PROTOSS ) );
        assertEquals( Arrays.asList( LarvaMatchupBucket.ALL ), LarvaMatchupBucket.bucketsOf( LarvaRace.OTHER ) );
    }

    @Test
    public void zergTablesKeepTheirFourBuckets() {
        assertEquals( Arrays.asList( LarvaMatchupBucket.ALL, LarvaMatchupBucket.ZVP, LarvaMatchupBucket.ZVT, LarvaMatchupBucket.ZVZ ),
                LarvaMatchupBucket.ZERG_BUCKETS );
    }
}
