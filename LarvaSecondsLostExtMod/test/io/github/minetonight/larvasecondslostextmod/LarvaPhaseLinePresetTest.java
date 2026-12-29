package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.awt.Color;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.Test;

/** Epic 32: the time lines open at the starts of mid and late game. */
public class LarvaPhaseLinePresetTest {

    private static final int GAME_END = 20000;

    /** Phase intervals as {@link LarvaPhaseIntervalResolver} gives them: a phase never reached starts at the game's end. */
    private static Map< LarvaGamePhase, LarvaPhaseInterval > phases( final int midStart, final int lateStart ) {
        final int mid = midStart < 0 ? GAME_END : midStart;
        final int late = lateStart < 0 ? GAME_END : lateStart;
        final Map< LarvaGamePhase, LarvaPhaseInterval > map = new LinkedHashMap<>();
        map.put( LarvaGamePhase.EARLY, new LarvaPhaseInterval( LarvaGamePhase.EARLY, 0, mid ) );
        map.put( LarvaGamePhase.MID, new LarvaPhaseInterval( LarvaGamePhase.MID, mid, late ) );
        map.put( LarvaGamePhase.LATE, new LarvaPhaseInterval( LarvaGamePhase.LATE, late, GAME_END ) );
        map.put( LarvaGamePhase.END, new LarvaPhaseInterval( LarvaGamePhase.END, GAME_END, GAME_END ) );
        return map;
    }

    @Test
    public void aPhaseIsReachedWhenItStartsBeforeTheGameEnds() {
        assertEquals( Integer.valueOf( 8000 ), LarvaPhaseLinePreset.startIfReached( phases( 8000, 14000 ), LarvaGamePhase.MID ) );
        assertEquals( Integer.valueOf( 14000 ), LarvaPhaseLinePreset.startIfReached( phases( 8000, 14000 ), LarvaGamePhase.LATE ) );
        assertNull( LarvaPhaseLinePreset.startIfReached( phases( 8000, -1 ), LarvaGamePhase.LATE ) );
        assertNull( LarvaPhaseLinePreset.startIfReached( phases( -1, -1 ), LarvaGamePhase.MID ) );
        assertNull( LarvaPhaseLinePreset.startIfReached( null, LarvaGamePhase.MID ) );
    }

    @Test
    public void theFirstPlayerWinsAndAMissingPhaseComesFromTheNext() {
        final List< Map< LarvaGamePhase, LarvaPhaseInterval > > players = Arrays.asList( phases( 8000, -1 ), phases( 9000, 15000 ) );
        assertEquals( Integer.valueOf( 8000 ), LarvaPhaseLinePreset.firstStart( players, LarvaGamePhase.MID ) );
        assertEquals( "late game from the other player", Integer.valueOf( 15000 ), LarvaPhaseLinePreset.firstStart( players, LarvaGamePhase.LATE ) );
    }

    @Test
    public void noPlayerInAPhaseLeavesItsLineOff() {
        final LarvaTimeLines lines = new LarvaTimeLines();
        lines.set( LarvaTimeLines.SECOND, Integer.valueOf( 123 ) );
        LarvaPhaseLinePreset.apply( lines, model( "Zerg", phases( 8000, -1 ) ) );
        assertEquals( Integer.valueOf( 8000 ), lines.get( LarvaTimeLines.FIRST ) );
        assertNull( "no late game: line 2 off", lines.get( LarvaTimeLines.SECOND ) );
    }

    @Test
    public void bothLinesOpenAtTheZergPlayersPhases() {
        final LarvaTimeLines lines = new LarvaTimeLines();
        LarvaPhaseLinePreset.apply( lines, model( "Zerg", phases( 8000, 14000 ) ) );
        assertEquals( Integer.valueOf( 8000 ), lines.get( LarvaTimeLines.FIRST ) );
        assertEquals( Integer.valueOf( 14000 ), lines.get( LarvaTimeLines.SECOND ) );
    }

    @Test
    public void withoutAModelBothLinesAreOff() {
        final LarvaTimeLines lines = new LarvaTimeLines();
        lines.set( LarvaTimeLines.FIRST, Integer.valueOf( 1 ) );
        LarvaPhaseLinePreset.apply( lines, null );
        assertNull( lines.get( LarvaTimeLines.FIRST ) );
        assertNull( lines.get( LarvaTimeLines.SECOND ) );
    }

    private static LarvaTimelineModel model( final String player, final Map< LarvaGamePhase, LarvaPhaseInterval > phases ) {
        final Map< String, LarvaPlayerPhaseTable > tables = new LinkedHashMap<>();
        tables.put( player, new LarvaPlayerPhaseTable( player, phases, new EnumMap< LarvaGamePhase, LarvaPhaseStats >( LarvaGamePhase.class ) ) );
        return new LarvaTimelineModel( "t", "s", "m", Collections.< String, String >emptyMap(), tables,
                Collections.< String, LarvaPlayerMilestones >emptyMap(), Collections.< String, Color >emptyMap(), null, 900000L, "15:00", "",
                Collections.< LarvaTimelineRow >emptyList() );
    }
}
