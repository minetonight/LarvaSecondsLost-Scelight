package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import io.github.minetonight.larvasecondslostextmod.resources.IncomeDeltaLane;
import io.github.minetonight.larvasecondslostextmod.resources.IncomeDeltaLevel;
import io.github.minetonight.larvasecondslostextmod.resources.ResourceKind;
import io.github.minetonight.larvasecondslostextmod.resources.ResourceSample;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.Test;

/** Epic 28 (E28-S02): both players of a 1v1 get two lanes against each other; tooltips give both players' income and workers. */
public class LarvaIncomeDeltaLanesModelBuilderTest {

    private static final List< ResourceSample > AHEAD = Arrays.asList( sample( 0, 1000, 300, 30 ), sample( 1344, 1000, 300, 30 ),
            sample( 2688, 0, 0, 30 ) );

    private static final List< ResourceSample > BEHIND = Arrays.asList( sample( 0, 700, 300, 24 ), sample( 1344, 700, 300, 24 ),
            sample( 2688, 0, 0, 24 ) );

    @Test
    public void bothPlayersOfA1v1GetMirroredLanes() {
        final Map< String, LarvaIncomeDeltaLanesModel > models = LarvaIncomeDeltaLanesModelBuilder.build( samples( "A", AHEAD, "B", BEHIND ) );
        assertEquals( Arrays.asList( "A", "B" ), Arrays.asList( models.keySet().toArray() ) );
        final LarvaIncomeDeltaLanesModel a = models.get( "A" );
        assertEquals( "A", a.playerName );
        assertEquals( "B", a.opponentName );
        assertEquals( 2, a.lanes.size() );
        assertEquals( ResourceKind.MINERALS, a.lanes.get( 0 ).kind );
        assertEquals( "Minerals income difference", a.lanes.get( 0 ).title );
        assertEquals( "Gas income difference", a.lanes.get( 1 ).title );

        final LarvaIncomeDeltaLanesModel.Segment minerals = a.lanes.get( 0 ).segments.get( 0 );
        assertEquals( IncomeDeltaLevel.AHEAD, minerals.level ); // 300 of 1,000
        assertEquals( 0L, minerals.startMs );
        assertEquals( LarvaGameClock.loopToMs( 2688 ), minerals.endMs );
        assertEquals( 2, minerals.hovers.size() );
        assertEquals( LarvaGameClock.loopToMs( 1344 ), minerals.hovers.get( 1 ).startMs );
        assertEquals( IncomeDeltaLevel.BEHIND, models.get( "B" ).lanes.get( 0 ).segments.get( 0 ).level );
        assertEquals( IncomeDeltaLevel.EVEN, a.lanes.get( 1 ).segments.get( 0 ).level );
    }

    @Test
    public void onlyAGameOfTwoPlayersWithSamplesHasLanes() {
        final Map< String, List< ResourceSample > > three = samples( "A", AHEAD, "B", BEHIND );
        three.put( "C", AHEAD );
        assertTrue( LarvaIncomeDeltaLanesModelBuilder.build( three ).isEmpty() );
        assertTrue( LarvaIncomeDeltaLanesModelBuilder.build( samples( "A", AHEAD, "B", AHEAD.subList( 0, 1 ) ) ).isEmpty() );
        final Map< String, List< ResourceSample > > one = new LinkedHashMap<>();
        one.put( "A", AHEAD );
        assertTrue( LarvaIncomeDeltaLanesModelBuilder.build( one ).isEmpty() );
        assertTrue( LarvaIncomeDeltaLanesModelBuilder.build( null ).isEmpty() );
    }

    @Test
    public void theTooltipGivesBothPlayersIncomeAndWorkersThePlayerFirst() {
        final IncomeDeltaLane.Window window = new IncomeDeltaLane.Window( 5376, 5536, 2410, 2090, Integer.valueOf( 44 ), Integer.valueOf( 38 ) );
        assertEquals( "<html><b>Minerals income</b> 4:00–4:07<br/><b>A&lt;1&gt;</b> 2,410 minerals per minute, 44 workers<br/>B 2,090 minerals per minute, "
                + "38 workers<br/>difference +320 minerals per minute (+15%)</html>", LarvaIncomeDeltaLanesModelBuilder.tooltip( ResourceKind.MINERALS, window,
                        "A<1>", "B" ) );
        final IncomeDeltaLane.Window behind = new IncomeDeltaLane.Window( 0, 160, 0, 114, null, Integer.valueOf( 1 ) );
        assertEquals( "<html><b>Gas income</b> 0:00–0:07<br/><b>A</b> 0 gas per minute<br/>B 114 gas per minute, 1 worker<br/>difference "
                + "-114 gas per minute (-100%)</html>", LarvaIncomeDeltaLanesModelBuilder.tooltip( ResourceKind.GAS, behind, "A", "B" ) );
        final IncomeDeltaLane.Window aheadOfNothing = new IncomeDeltaLane.Window( 0, 160, 114, 0, Integer.valueOf( 1 ), null );
        assertEquals( "<html><b>Gas income</b> 0:00–0:07<br/><b>A</b> 114 gas per minute, 1 worker<br/>B 0 gas per minute<br/>difference "
                + "+114 gas per minute</html>", LarvaIncomeDeltaLanesModelBuilder.tooltip( ResourceKind.GAS, aheadOfNothing, "A", "B" ) );
    }

    @Test
    public void signedNumbersHaveTheirSign() {
        assertEquals( "+1,200", LarvaIncomeDeltaLanesModelBuilder.signed( 1200 ) );
        assertEquals( "-45", LarvaIncomeDeltaLanesModelBuilder.signed( -45 ) );
        assertEquals( "0", LarvaIncomeDeltaLanesModelBuilder.signed( 0 ) );
    }

    @Test
    public void theResourceLanesOfA1v1CarryTheDeltaLanes() {
        final LarvaResourceLanesModel lanes = new LarvaResourceLanesModel( "A", Collections.< LarvaResourceLanesModel.Lane >emptyList() );
        assertNull( lanes.incomeDelta );
        final LarvaIncomeDeltaLanesModel delta = LarvaIncomeDeltaLanesModelBuilder.build( "A", AHEAD, "B", BEHIND );
        assertEquals( delta, lanes.withIncomeDelta( delta ).incomeDelta );
    }

    private static Map< String, List< ResourceSample > > samples( final String a, final List< ResourceSample > aSamples, final String b,
            final List< ResourceSample > bSamples ) {
        final Map< String, List< ResourceSample > > samples = new LinkedHashMap<>();
        samples.put( a, aSamples );
        samples.put( b, bSamples );
        return samples;
    }

    private static ResourceSample sample( final int loop, final int mineralsRate, final int gasRate, final int workers ) {
        return new ResourceSample( loop, 0, 0, mineralsRate, gasRate, Integer.valueOf( workers ) );
    }
}
