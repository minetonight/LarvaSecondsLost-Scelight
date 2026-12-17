package io.github.minetonight.larvasecondslostextmod.rhythm;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** A spending round (Epic 22, epic 3.1): egg starts chained at most {@code ROUND_MERGE_LOOPS} apart. Loops only. */
public final class SpendingRound {

    private final int startLoop;

    private final int endLoop;

    private final List< Integer > eggTags;

    public SpendingRound( final int startLoop, final int endLoop, final List< Integer > eggTags ) {
        this.startLoop = startLoop;
        this.endLoop = endLoop;
        this.eggTags = Collections.unmodifiableList( new ArrayList<>( eggTags ) );
    }

    /** @return the loop of the round's first egg */
    public int getStartLoop() {
        return startLoop;
    }

    /** @return the loop of the round's last egg */
    public int getEndLoop() {
        return endLoop;
    }

    public List< Integer > getEggTags() {
        return eggTags;
    }

    public int getEggCount() {
        return eggTags.size();
    }
}
