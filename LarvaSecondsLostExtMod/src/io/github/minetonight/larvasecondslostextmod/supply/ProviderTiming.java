package io.github.minetonight.larvasecondslostextmod.supply;

import io.github.minetonight.larvasecondslostextmod.LarvaGameClock;

import java.util.ArrayList;
import java.util.List;

/**
 * The providers of a supply block (Epic 21, S04, section 3.3; epic 23, 3.6): the ones that finished inside it ended it; each is
 * preventive if it started before the block. A provider is an overlord (egg start to birth), a supply depot or pylon (placement to
 * finish) or a supply drop (cast to landing). A supply drop is judged as a depot: preventive when cast outside the block, reactive
 * when cast inside it (maintainer, 2026-12-15; F-22). That it spent a MULE's energy shows on the orbital's energy lane, not here.
 * Providers the enemy killed before they finished, if that caused the block or happened inside it, are drawn too, but do not count
 * for the verdict or the benchmark.
 */
public final class ProviderTiming {

    /** How the block-ending providers look (the tooltip's verdict). */
    public enum Verdict {
        PREVENTIVE, REACTIVE, MIXED, NONE
    }

    /** A provider that gave supply: its start and its finish. */
    public static final class Finished {

        final int startLoop;

        final int doneLoop;

        final boolean supplyDrop;

        public Finished( final int startLoop, final int doneLoop ) {
            this( startLoop, doneLoop, false );
        }

        /** @param supplyDrop true for a supply drop: from the cast to the landing */
        public Finished( final int startLoop, final int doneLoop, final boolean supplyDrop ) {
            this.startLoop = startLoop;
            this.doneLoop = doneLoop;
            this.supplyDrop = supplyDrop;
        }

        public int getDoneLoop() {
            return doneLoop;
        }
    }

    /** A provider the enemy killed before it finished: its start and its death. */
    public static final class Killed {

        final int startLoop;

        final int diedLoop;

        public Killed( final int startLoop, final int diedLoop ) {
            this.startLoop = startLoop;
            this.diedLoop = diedLoop;
        }
    }

    private final List< Finished > finished;

    private final List< Killed > killed;

    private final int windowLoops;

    /**
     * Zerg: the overlord egg's window.
     *
     * @param finished the player's overlords from eggs, in birth order
     * @param killed the player's enemy-killed overlord eggs, in death order
     */
    public ProviderTiming( final List< Finished > finished, final List< Killed > killed ) {
        this( finished, killed, SupplyBlockCauseClassifier.WINDOW_LOOPS );
    }

    /**
     * @param finished the player's providers that gave supply, in finish order
     * @param killed the player's providers the enemy killed before they finished, in death order
     * @param windowLoops the cause window
     */
    public ProviderTiming( final List< Finished > finished, final List< Killed > killed, final int windowLoops ) {
        this.finished = finished;
        this.killed = killed;
        this.windowLoops = windowLoops;
    }

    /** @return the lines drawn for a zone: providers finished in {@code (start, end]}, then killed ones of the window or the zone */
    public List< ProviderLine > linesOf( final SupplyZone zone ) {
        final List< ProviderLine > lines = new ArrayList<>();
        if ( zone.getKind() == SupplyZone.Kind.MAXED )
            return lines;
        for ( final Finished provider : finished )
            if ( provider.doneLoop > zone.getStartLoop() && provider.doneLoop <= zone.getEndLoop() )
                lines.add( new ProviderLine( provider.startLoop, provider.doneLoop, false,
                        provider.startLoop < zone.getStartLoop(), provider.supplyDrop ) );
        for ( final Killed provider : killed )
            if ( provider.diedLoop >= zone.getStartLoop() - windowLoops && provider.diedLoop < zone.getEndLoop() )
                lines.add( new ProviderLine( provider.startLoop, provider.diedLoop, true, provider.startLoop < zone.getStartLoop() ) );
        return lines;
    }

    /** @return the verdict over the providers that ended the block (killed ones left out) */
    public static Verdict verdictOf( final List< ProviderLine > lines ) {
        int preventive = 0;
        int reactive = 0;
        for ( final ProviderLine line : lines ) {
            if ( line.isKilled() )
                continue;
            if ( line.isPreventive() )
                preventive++;
            else
                reactive++;
        }
        if ( preventive + reactive == 0 )
            return Verdict.NONE;
        if ( reactive == 0 )
            return Verdict.PREVENTIVE;
        return preventive == 0 ? Verdict.REACTIVE : Verdict.MIXED;
    }

    /** @return the egg start of an overlord born without a known egg event */
    public static int assumedEggStart( final int bornLoop ) {
        return bornLoop - LarvaGameClock.OVERLORD_EGG_LOOPS;
    }
}
