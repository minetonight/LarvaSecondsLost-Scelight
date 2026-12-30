package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.Test;

/** Epic 33, S01: the ticks of a player's time axis. */
public class LarvaAxisMarksTest {

    private static final int GAME_END = 20000;

    private static Map< LarvaGamePhase, LarvaPhaseInterval > phases( final int midStart, final int lateStart ) {
        final int mid = midStart < 0 ? GAME_END : midStart;
        final int late = lateStart < 0 ? GAME_END : lateStart;
        final Map< LarvaGamePhase, LarvaPhaseInterval > map = new EnumMap<>( LarvaGamePhase.class );
        map.put( LarvaGamePhase.EARLY, new LarvaPhaseInterval( LarvaGamePhase.EARLY, 0, mid ) );
        map.put( LarvaGamePhase.MID, new LarvaPhaseInterval( LarvaGamePhase.MID, mid, late ) );
        map.put( LarvaGamePhase.LATE, new LarvaPhaseInterval( LarvaGamePhase.LATE, late, GAME_END ) );
        map.put( LarvaGamePhase.END, new LarvaPhaseInterval( LarvaGamePhase.END, GAME_END, GAME_END ) );
        return map;
    }

    private static String describe( final List< LarvaAxisMark > marks ) {
        final List< String > texts = new ArrayList<>();
        for ( final LarvaAxisMark mark : marks )
            texts.add( mark.group + " " + mark.label + " " + mark.loop );
        return texts.toString();
    }

    @Test
    public void reachedPhasesGetTicksEarlyGameNone() {
        final List< LarvaAxisMark > marks = new ArrayList<>();
        LarvaAxisMarks.addPhases( marks, phases( 5600, -1 ) );
        assertEquals( "[PHASE MG 5600]", describe( marks ) );
        assertEquals( "Mid game (MG) from " + LarvaGameClock.format( 5600 ), marks.get( 0 ).tooltip );
    }

    @Test
    public void allFourPhasesWhenTheGameReachedThem() {
        final Map< LarvaGamePhase, LarvaPhaseInterval > map = phases( 5600, 9000 );
        map.put( LarvaGamePhase.LATE, new LarvaPhaseInterval( LarvaGamePhase.LATE, 9000, 15000 ) );
        map.put( LarvaGamePhase.END, new LarvaPhaseInterval( LarvaGamePhase.END, 15000, GAME_END ) );
        final List< LarvaAxisMark > marks = new ArrayList<>();
        LarvaAxisMarks.addPhases( marks, map );
        assertEquals( "[PHASE MG 5600, PHASE LG 9000, PHASE EG 15000]", describe( marks ) );
    }

    @Test
    public void milestoneLabelsAreShortAndTooltipsNameThem() {
        final Map< LarvaMilestone, Integer > loops = new EnumMap<>( LarvaMilestone.class );
        loops.put( LarvaMilestone.DRONES_44, Integer.valueOf( 7000 ) );
        loops.put( LarvaMilestone.QUEENS_4, Integer.valueOf( 7400 ) );
        loops.put( LarvaMilestone.SUPPLY_100, Integer.valueOf( 9800 ) );
        final List< LarvaAxisMark > marks = new ArrayList<>();
        LarvaAxisMarks.addMilestones( marks, new LarvaPlayerMilestones( LarvaMatchupBucket.ZVT, loops ), LarvaRace.ZERG );
        assertEquals( "[QUEENS 4\u00d7Q 7400, WORKERS \u00d744 7000, SUPPLY 100 9800]", describe( marks ) );
        assertEquals( "44 drones at " + LarvaGameClock.format( 7000 ), marks.get( 1 ).tooltip );
        assertEquals( "100 supply at " + LarvaGameClock.format( 9800 ), marks.get( 2 ).tooltip );
        assertEquals( "4 queens at " + LarvaGameClock.format( 7400 ), marks.get( 0 ).tooltip );
    }

    @Test
    public void terranWorkersAreScvsAndQueensNeverShow() {
        final Map< LarvaMilestone, Integer > loops = new EnumMap<>( LarvaMilestone.class );
        loops.put( LarvaMilestone.DRONES_55, Integer.valueOf( 8000 ) );
        loops.put( LarvaMilestone.QUEENS_4, Integer.valueOf( 7400 ) );
        final List< LarvaAxisMark > marks = new ArrayList<>();
        LarvaAxisMarks.addMilestones( marks, new LarvaPlayerMilestones( LarvaMatchupBucket.TVZ, loops ), LarvaRace.TERRAN );
        assertEquals( "[WORKERS \u00d755 8000]", describe( marks ) );
        assertEquals( "55 SCVs at " + LarvaGameClock.format( 8000 ), marks.get( 0 ).tooltip );
    }

    @Test
    public void aPlayersMarksComeInTimeOrderPhasesFirstOnATie() {
        final Map< LarvaMilestone, Integer > loops = new EnumMap<>( LarvaMilestone.class );
        loops.put( LarvaMilestone.DRONES_44, Integer.valueOf( 5600 ) );
        loops.put( LarvaMilestone.SUPPLY_100, Integer.valueOf( 4000 ) );
        final Map< String, LarvaPlayerPhaseTable > tables = new LinkedHashMap<>();
        tables.put( "Zerg", new LarvaPlayerPhaseTable( "Zerg", phases( 5600, -1 ), new EnumMap< LarvaGamePhase, LarvaPhaseStats >( LarvaGamePhase.class ) ) );
        final Map< String, LarvaPlayerMilestones > milestones = new LinkedHashMap<>();
        milestones.put( "Zerg", new LarvaPlayerMilestones( LarvaMatchupBucket.ZVZ, loops ) );
        final LarvaTimelineModel model = new LarvaTimelineModel( "t", "s", "m", Collections.< String, String >emptyMap(), tables, milestones,
                Collections.< String, Color >emptyMap(), null, 900000L, "15:00", "", Collections.< LarvaTimelineRow >emptyList() );
        assertEquals( "[SUPPLY 100 4000, PHASE MG 5600, WORKERS \u00d744 5600]", describe( LarvaAxisMarks.of( model, "Zerg" ) ) );
        assertTrue( "no data, no marks", LarvaAxisMarks.of( model, "Other" ).isEmpty() );
        assertTrue( LarvaAxisMarks.of( null, "Zerg" ).isEmpty() );
    }
}
