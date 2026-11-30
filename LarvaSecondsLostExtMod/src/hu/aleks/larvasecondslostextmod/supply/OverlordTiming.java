package hu.aleks.larvasecondslostextmod.supply;

import hu.aleks.larvasecondslostextmod.LarvaGameClock;

import java.util.ArrayList;
import java.util.List;

/**
 * The overlords of a supply block (Epic 21, S04, section 3.3): the ones born inside it ended it; each is preventive if its egg
 * started before the block. Killed overlord eggs that caused the block or died inside it are drawn too, but do not count for the
 * verdict or the benchmark.
 */
public final class OverlordTiming {

    /** How the block-ending overlords look (the tooltip's verdict). */
    public enum Verdict {
        PREVENTIVE, REACTIVE, MIXED, NONE
    }

    /** An overlord from an egg: egg start and birth. */
    public static final class Birth {

        final int eggStartLoop;

        final int bornLoop;

        public Birth( final int eggStartLoop, final int bornLoop ) {
            this.eggStartLoop = eggStartLoop;
            this.bornLoop = bornLoop;
        }

        public int getBornLoop() {
            return bornLoop;
        }
    }

    /** A killed overlord egg: egg start and death. */
    public static final class KilledEgg {

        final int eggStartLoop;

        final int diedLoop;

        public KilledEgg( final int eggStartLoop, final int diedLoop ) {
            this.eggStartLoop = eggStartLoop;
            this.diedLoop = diedLoop;
        }
    }

    private final List< Birth > births;

    private final List< KilledEgg > killedEggs;

    /**
     * @param births the player's overlords from eggs, in birth order
     * @param killedEggs the player's enemy-killed overlord eggs, in death order
     */
    public OverlordTiming( final List< Birth > births, final List< KilledEgg > killedEggs ) {
        this.births = births;
        this.killedEggs = killedEggs;
    }

    /** @return the eggs drawn for a zone: overlords born in {@code (start, end]}, then killed eggs of the window or the zone */
    public List< OverlordEgg > eggsOf( final SupplyZone zone ) {
        final List< OverlordEgg > eggs = new ArrayList<>();
        if ( zone.getKind() == SupplyZone.Kind.MAXED )
            return eggs;
        for ( final Birth birth : births )
            if ( birth.bornLoop > zone.getStartLoop() && birth.bornLoop <= zone.getEndLoop() )
                eggs.add( new OverlordEgg( birth.eggStartLoop, birth.bornLoop, false, birth.eggStartLoop < zone.getStartLoop() ) );
        for ( final KilledEgg egg : killedEggs )
            if ( egg.diedLoop >= zone.getStartLoop() - SupplyBlockCauseClassifier.WINDOW_LOOPS && egg.diedLoop < zone.getEndLoop() )
                eggs.add( new OverlordEgg( egg.eggStartLoop, egg.diedLoop, true, egg.eggStartLoop < zone.getStartLoop() ) );
        return eggs;
    }

    /** @return the verdict over the overlords that ended the block (killed eggs left out) */
    public static Verdict verdictOf( final List< OverlordEgg > eggs ) {
        int preventive = 0;
        int reactive = 0;
        for ( final OverlordEgg egg : eggs ) {
            if ( egg.isKilled() )
                continue;
            if ( egg.isPreventive() )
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
