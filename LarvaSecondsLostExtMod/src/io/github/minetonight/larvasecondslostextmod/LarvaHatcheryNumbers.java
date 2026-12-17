package io.github.minetonight.larvasecondslostextmod;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Numbers a Zerg player's hatcheries by completion, as Terran and Protoss townhalls are: {@code Hatchery 1} is the starting one, a Lair
 * keeps its hatchery's number. Rows show the number, not the replay's unit tag. Ties break by tag; an unfinished hatchery has no number.
 */
final class LarvaHatcheryNumbers {

    private LarvaHatcheryNumbers() {
    }

    /** @return the number of each completed hatchery by tag, counted per player */
    static Map< Integer, Integer > of( final List< HatcheryLarvaTimeline > timelines ) {
        final List< HatcheryLarvaTimeline > completed = new ArrayList<>();
        for ( final HatcheryLarvaTimeline timeline : timelines )
            if ( timeline.isCompleted() )
                completed.add( timeline );
        Collections.sort( completed, new Comparator< HatcheryLarvaTimeline >() {
            @Override
            public int compare( final HatcheryLarvaTimeline left, final HatcheryLarvaTimeline right ) {
                final int byLoop = Integer.compare( left.getCompletionLoop(), right.getCompletionLoop() );
                return byLoop != 0 ? byLoop : Integer.compare( left.getHatcheryTag(), right.getHatcheryTag() );
            }
        } );
        final Map< String, Integer > countByPlayer = new HashMap<>();
        final Map< Integer, Integer > numbers = new HashMap<>();
        for ( final HatcheryLarvaTimeline timeline : completed ) {
            final Integer old = countByPlayer.get( timeline.getPlayerName() );
            final int number = old == null ? 1 : old.intValue() + 1;
            countByPlayer.put( timeline.getPlayerName(), Integer.valueOf( number ) );
            numbers.put( Integer.valueOf( timeline.getHatcheryTag() ), Integer.valueOf( number ) );
        }
        return numbers;
    }

}
