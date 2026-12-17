package io.github.minetonight.larvasecondslostextmod.production;

/** A typed loop span {@code [start, end)} of a structure's life (epic 23, 3.2): busy with something else than training, or flying. */
public final class StructureSpan {

    /** What the structure does in the span. */
    public enum Kind {

        /** CC → Orbital Command or Planetary Fortress: busy-other. */
        MORPHING,

        /** Gateway ↔ WarpGate: busy-other. */
        TRANSFORMING,

        /** Building an add-on: busy-other. */
        BUILDING_ADDON,

        /** Lifted: not available. */
        FLYING;

        /** @return true when the span counts as busy (OQ-4); flying is neither busy nor idle (OQ-3) */
        public boolean isBusy() {
            return this != FLYING;
        }
    }

    private final Kind kind;

    private final int start;

    private final int end;

    /**
     * @param kind what the structure does
     * @param start first loop
     * @param end loop after the last
     */
    public StructureSpan( final Kind kind, final int start, final int end ) {
        if ( kind == null )
            throw new IllegalArgumentException( "kind is null" );
        if ( end < start )
            throw new IllegalArgumentException( "span ends before it starts: " + start + ".." + end );
        this.kind = kind;
        this.start = start;
        this.end = end;
    }

    public Kind getKind() {
        return kind;
    }

    public int getStart() {
        return start;
    }

    /** @return the loop after the span's last loop */
    public int getEnd() {
        return end;
    }

    public int getLoops() {
        return end - start;
    }

    @Override
    public String toString() {
        return kind + "[" + start + "," + end + ")";
    }
}
