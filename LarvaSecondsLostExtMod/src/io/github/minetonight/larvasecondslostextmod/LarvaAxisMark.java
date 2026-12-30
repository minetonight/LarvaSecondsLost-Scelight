package io.github.minetonight.larvasecondslostextmod;

/** One tick on a player's time axis (Epic 33): a phase start or a reached milestone, with its short label and its tooltip. */
final class LarvaAxisMark {

    /** The groups the ticks are colored by (D-02, D-03). */
    enum Group {
        PHASE, WORKERS, SUPPLY, QUEENS
    }

    final int loop;

    final Group group;

    /** The text under the tick; a worker label gets the painted wrench before it. */
    final String label;

    /** The full name and the game time, shown on hover (D-04). */
    final String tooltip;

    LarvaAxisMark( final int loop, final Group group, final String label, final String tooltip ) {
        this.loop = loop;
        this.group = group;
        this.label = label;
        this.tooltip = tooltip;
    }

    @Override
    public String toString() {
        return label + " " + LarvaGameClock.format( loop );
    }
}
