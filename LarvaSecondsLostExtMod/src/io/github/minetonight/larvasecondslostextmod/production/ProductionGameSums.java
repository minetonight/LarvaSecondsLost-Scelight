package io.github.minetonight.larvasecondslostextmod.production;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import io.github.minetonight.larvasecondslostextmod.LarvaGamePhase;

/**
 * What a multi analysis keeps of one Terran or Protoss player-game (E23-S23): the {@link WindowSums} of each phase the player reached,
 * of 0:00 to 6:00 and of the whole game, and the player's end loop. Small and free of the analysis it comes from.
 */
public final class ProductionGameSums {

    /** The windows, in display order: the four phases by name, then 0:00 to 6:00 and the whole game. */
    public static final List< String > WINDOWS = Collections.unmodifiableList( Arrays.asList( LarvaGamePhase.EARLY.name(), LarvaGamePhase.MID.name(),
            LarvaGamePhase.LATE.name(), LarvaGamePhase.END.name(), PlayerSkillMetrics.TO6MIN, PlayerSkillMetrics.GAME ) );

    private final Map< String, WindowSums > windows;

    private final int endLoop;

    ProductionGameSums( final Map< String, WindowSums > windows, final int endLoop ) {
        this.windows = Collections.unmodifiableMap( windows );
        this.endLoop = endLoop;
    }

    /** @return the sums of the analysis; null if it has no skill metrics */
    public static ProductionGameSums of( final TerranProtossPlayerAnalysis analysis ) {
        final PlayerSkillMetrics skill = analysis == null ? null : analysis.getSkillMetrics();
        if ( skill == null )
            return null;
        final Map< String, WindowSums > windows = new LinkedHashMap<>();
        for ( final String window : WINDOWS ) {
            final WindowSkillMetrics metrics = skill.getWindow( window );
            if ( metrics == null )
                continue;
            final WindowSums sums = WindowSums.of( metrics );
            windows.put( window, PlayerSkillMetrics.GAME.equals( window ) ? sums.withGameValues( skill.getThirdTownhallLoop(), skill.getArmySupply( 1 ) )
                    : sums );
        }
        return new ProductionGameSums( windows, analysis.getEndLoop() );
    }

    /** @return the sums of a window, or null if the player did not reach it (a phase) */
    public WindowSums get( final String window ) {
        return windows.get( window );
    }

    /** @return the loop at which the game ended for the player */
    public int getEndLoop() {
        return endLoop;
    }
}
