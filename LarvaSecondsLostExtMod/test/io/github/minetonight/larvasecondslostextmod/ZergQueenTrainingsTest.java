package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.junit.Test;

/** Queens trained by hatcheries (2026-12-16): the purple stripe on top of the hatchery rail. */
public class ZergQueenTrainingsTest {

    private static final int HATCH = 2 << 18 | 1;

    @Test
    public void queensTrainedByAHatcheryAreKeptByItsCombinedTagInBirthOrder() {
        final ZergQueenTrainings trainings = new ZergQueenTrainings();
        trainings.onBorn( 4615, "Queen", "TrainQueen", Integer.valueOf( 2 ), Integer.valueOf( 1 ) );
        trainings.onBorn( 3522, "Queen", "TrainQueen", Integer.valueOf( 2 ), Integer.valueOf( 1 ) );
        trainings.onBorn( 3600, "Zergling", "LarvaTrain", Integer.valueOf( 2 ), Integer.valueOf( 1 ) );
        trainings.onBorn( 3700, "Queen", null, null, null );
        final Map< Integer, List< Integer > > births = trainings.result();
        assertEquals( Collections.singleton( Integer.valueOf( HATCH ) ), births.keySet() );
        assertEquals( Arrays.asList( 3522, 4615 ), births.get( HATCH ) );
    }

    @Test
    public void aTrainingRunsTheQueenTrainTimeBeforeTheBirthNotBeforeTheRail() {
        final List< LarvaTimelineSegment > stripes = LarvaTimelineModelBuilder.queenTrainings( Arrays.asList( 3522, 4400 ), 0 );
        assertEquals( 2, stripes.size() );
        assertEquals( LarvaGameClock.loopToMs( 3522 - ZergQueenTrainings.QUEEN_TRAIN_LOOPS ), stripes.get( 0 ).getStartMs() );
        assertEquals( LarvaGameClock.loopToMs( 3522 ), stripes.get( 0 ).getEndMs() );
        assertEquals( LarvaGameClock.loopToMs( 4400 - ZergQueenTrainings.QUEEN_TRAIN_LOOPS ), stripes.get( 1 ).getStartMs() );
        assertEquals( LarvaTimelineSegment.Kind.QUEEN_TRAINING, stripes.get( 0 ).getKind() );
        assertTrue( stripes.get( 0 ).getTooltipText(), stripes.get( 0 ).getTooltipText().startsWith( "<html><b>Training a queen</b> " ) );
        // the rail starts at 3000: an earlier start is cut there
        final List< LarvaTimelineSegment > clipped = LarvaTimelineModelBuilder.queenTrainings( Arrays.asList( 3200 ), 3000 );
        assertEquals( LarvaGameClock.loopToMs( 3000 ), clipped.get( 0 ).getStartMs() );
    }

}
