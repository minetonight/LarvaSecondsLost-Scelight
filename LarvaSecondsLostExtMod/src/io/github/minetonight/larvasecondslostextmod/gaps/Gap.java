package io.github.minetonight.larvasecondslostextmod.gaps;

/** One gap of a histogram (Epic 29): where it ends, which places it in a phase (D-04), and how long it is. */
public final class Gap {

    private final int endLoop;

    private final int lengthLoops;

    /**
     * @param endLoop the loop the gap ends
     * @param lengthLoops its length in loops, 0 or more
     */
    public Gap( final int endLoop, final int lengthLoops ) {
        if ( lengthLoops < 0 )
            throw new IllegalArgumentException( "negative gap length: " + lengthLoops );
        this.endLoop = endLoop;
        this.lengthLoops = lengthLoops;
    }

    /** @return a gap given by its start and end loop */
    public static Gap between( final int startLoop, final int endLoop ) {
        return new Gap( endLoop, endLoop - startLoop );
    }

    public int getEndLoop() {
        return endLoop;
    }

    public int getLengthLoops() {
        return lengthLoops;
    }

    @Override
    public String toString() {
        return "Gap[end " + endLoop + ", " + lengthLoops + " loops]";
    }
}
