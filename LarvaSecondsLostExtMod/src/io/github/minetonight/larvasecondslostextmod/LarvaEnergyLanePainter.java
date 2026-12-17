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

    /*
     * The tick colors come from the palette (Epic 25). MULE: dark navy, as chrono on a nexus (both a townhall's main ability), measured
     * against the purple-pink zone (CIEDE2000 37, 29 under protanopia), the red zone and the gray track; lighter on the dark track. Scan:
     * light yellow, the lightest tick (ΔE 74 and 55 on the purple-pink and the red zone); recall as scan. Supply drop: dark red-orange
     * (epic 3.5), red-orange on the dark track. Battery overcharge and energy recharge: dark teal, lighter on the dark track.
     */

    /** The colors to paint with (Epic 25); the light theme until the page sets its own. */
    private LarvaPalette palette = LarvaPalette.LIGHT;

    /** Sets the colors of the next paint. */
    void setPalette( final LarvaPalette palette ) {
        this.palette = palette;
    }

    /** Receives a tick's hover area. */
    interface Hotspots {
        void add( Rectangle bounds, String tooltip );
    }

    /** @return the tick color of the ability */
    Color colorOf( final TownhallAbility ability ) {
        switch ( ability ) {
            case MULE :
                return palette.mule;
            case SCAN :
                return palette.scan;
            case SUPPLY_DROP :
                return palette.supplyDrop;
            case CHRONO_BOOST :
                return palette.mule;
            case STRATEGIC_RECALL :
                return palette.scan;
            case BATTERY_OVERCHARGE :
                return palette.batteryOvercharge;
            case ENERGY_RECHARGE :
            default :
                return palette.batteryOvercharge;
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
