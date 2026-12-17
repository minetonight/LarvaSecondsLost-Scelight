package io.github.minetonight.larvasecondslostextmod;

import io.github.minetonight.larvasecondslostextmod.LarvaProductionLaneModel.Tick;
import io.github.minetonight.larvasecondslostextmod.energy.TownhallAbility;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

/**
 * The casts on an orbital's or nexus's energy lane (epic 23, 3.5; E23-S16): one 2 px tick per cast, colored by ability, inside the 6 px
 * lane. The supply drop's tick is the only warm one, dark red-orange, and stands 2 px above and below the lane: a drop is suboptimal
 * play, and no red or orange stands out from the red zone by color alone (maintainer, 2026-12-15). The zones are painted by
 * {@link LarvaProductionLanePainter} as any lane's spans.
 */
final class LarvaEnergyLanePainter {

    static final int TICK_WIDTH = 2;

    /** How far the supply drop's tick stands out above and below the lane. */
    static final int DROP_OVERHANG = 2;

    /**
     * MULE: dark navy, as chrono on a nexus (both a townhall's main ability). Measured against the purple-pink zone (CIEDE2000 37, 29
     * under protanopia), the red zone and the gray track (maintainer, 2026-12-16: the energy in the game's purple-pink).
     */
    static final Color MULE_COLOR = new Color( 16, 36, 94 );

    /** Scan: light yellow, the lightest tick, so it stands out on the purple-pink and the red zone (ΔE 74 and 55). */
    static final Color SCAN_COLOR = new Color( 250, 235, 120 );

    /** The supply drop: dark red-orange, measured against the lane's colors (epic 3.5). */
    static final Color SUPPLY_DROP_COLOR = new Color( 160, 40, 10 );

    static final Color CHRONO_COLOR = MULE_COLOR;

    static final Color RECALL_COLOR = SCAN_COLOR;

    /** The other nexus casts: dark teal. */
    static final Color BATTERY_OVERCHARGE_COLOR = new Color( 0, 96, 88 );

    static final Color ENERGY_RECHARGE_COLOR = BATTERY_OVERCHARGE_COLOR;

    /** Receives a tick's hover area. */
    interface Hotspots {
        void add( Rectangle bounds, String tooltip );
    }

    static Color colorOf( final TownhallAbility ability ) {
        switch ( ability ) {
            case MULE :
                return MULE_COLOR;
            case SCAN :
                return SCAN_COLOR;
            case SUPPLY_DROP :
                return SUPPLY_DROP_COLOR;
            case CHRONO_BOOST :
                return CHRONO_COLOR;
            case STRATEGIC_RECALL :
                return RECALL_COLOR;
            case BATTERY_OVERCHARGE :
                return BATTERY_OVERCHARGE_COLOR;
            case ENERGY_RECHARGE :
            default :
                return ENERGY_RECHARGE_COLOR;
        }
    }

    /** @return the tick's area: the lane's height, and for a supply drop 2 px more above and below */
    static Rectangle tickBounds( final TownhallAbility ability, final int x, final int laneY, final int laneHeight ) {
        final int overhang = ability == TownhallAbility.SUPPLY_DROP ? DROP_OVERHANG : 0;
        return new Rectangle( x - TICK_WIDTH / 2, laneY - overhang, TICK_WIDTH, laneHeight + 2 * overhang );
    }

    /**
     * Paints the ticks; supply drops last, so they stay on top where casts crowd.
     *
     * @param x0 the rail's left
     */
    void paintTicks( final Graphics2D g, final Iterable< Tick > ticks, final int x0, final int railWidth, final long replayLengthMs, final int laneY,
            final int laneHeight, final Hotspots hotspots ) {
        for ( int pass = 0; pass < 2; pass++ )
            for ( final Tick tick : ticks ) {
                final boolean drop = tick.ability == TownhallAbility.SUPPLY_DROP;
                if ( drop != ( pass == 1 ) )
                    continue;
                final int x = x0 + LarvaSupplyRailPainter.scale( tick.ms, replayLengthMs, railWidth );
                final Rectangle bounds = tickBounds( tick.ability, x, laneY, laneHeight );
                g.setColor( colorOf( tick.ability ) );
                g.fillRect( bounds.x, bounds.y, bounds.width, bounds.height );
                if ( hotspots != null && tick.tooltip != null ) // a little wider than the tick, so it can be found with the mouse
                    hotspots.add( new Rectangle( bounds.x - 1, bounds.y, bounds.width + 2, bounds.height ), tick.tooltip );
            }
    }
}
