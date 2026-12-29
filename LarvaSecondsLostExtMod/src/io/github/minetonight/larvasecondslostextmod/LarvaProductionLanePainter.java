package io.github.minetonight.larvasecondslostextmod;

import io.github.minetonight.larvasecondslostextmod.LarvaProductionLaneModel.Fill;
import io.github.minetonight.larvasecondslostextmod.LarvaProductionLaneModel.Lane;
import io.github.minetonight.larvasecondslostextmod.LarvaProductionLaneModel.Row;
import io.github.minetonight.larvasecondslostextmod.LarvaProductionLaneModel.RowKind;
import io.github.minetonight.larvasecondslostextmod.LarvaProductionLaneModel.Span;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.Shape;
import java.util.List;

/**
 * Paints a Terran or Protoss player's production section (epic 23, 3.8; E23-S15 to S17, S29) in the hatchery rails' look: a rail of the
 * hatchery rail's height per townhall, group and building, its windows as outlined bars (a unit each, so one unit's start and the
 * next one's show); the energy lane and the add-on lane thin under their rail, as the inject lane under a hatchery. Producing green,
 * busy-other slate, idle red (the 3-larva red: lost time), lifted hatched, maxed the empty track; chrono a teal stripe on the rail.
 *
 * <p>Every window is drawn from its exact start, in start order, so the next window may cover a window's end (a short window is drawn
 * {@link LarvaRailStyle#MIN_BAR_WIDTH} wide). An idle window is drawn at least {@link #MIN_IDLE_WIDTH} wide, cut from the tail of the
 * window before it, so it ends where the next unit starts; the model leaves out idle time under 0.4 s.</p>
 *
 * <p>Labels: the first line beside the rail, the second beside the thin lane (a townhall's energy, a building's add-ons) or under a
 * group's name.</p>
 */
final class LarvaProductionLanePainter {

    /** Receives a hover area. */
    interface Hotspots {
        void add( Rectangle bounds, String tooltip );

        /** A rail's readout area: its text at the hovered x joins whatever tooltip the point has. */
        void readout( Rectangle bounds, MouseReadout readout );
    }

    /** A rail's readout by the hovered x. */
    interface MouseReadout {
        /** @return an HTML fragment (no {@code <html>}), or null */
        String at( int x );
    }

    static final int RAIL = LarvaRailStyle.RAIL_HEIGHT;

    static final int LANE = LarvaRailStyle.LANE_HEIGHT;

    /** Space between a rail and its thin lane (the inject lane's gap). */
    static final int LANE_GAP = LarvaRailStyle.LANE_GAP;

    /** The thin lane's top, relative to the row's top (the rail's top). */
    static final int LANE_TOP = RAIL + LANE_GAP;

    /** Height of a row with a second line or a thin lane: the second line's descent below the lane. */
    static final int TWO_LINE_HEIGHT = LANE_TOP + LANE + 3;

    /** Space after a row. */
    static final int ROW_GAP = 8;

    /** Extra space before a group's header. */
    static final int GROUP_GAP = 6;

    /** Indent of a group's name and text line; buildings are indented twice. */
    static final int INDENT = 14;

    /** An idle window is never drawn narrower than this: red stays visible between two units. */
    static final int MIN_IDLE_WIDTH = 5;

    /** Height of the chrono stripe on a rail. */
    static final int CHRONO_STRIPE = 3;

    private final LarvaEnergyLanePainter energyPainter = new LarvaEnergyLanePainter();

    /** The colors to paint with (Epic 25); the light theme until the page sets its own. */
    private LarvaPalette palette = LarvaPalette.LIGHT;

    /** The font size choice (Epic 31): the label baselines, the indent and the rows grow with the text; {@link LarvaTextScale#ONE} by default. */
    private LarvaTextScale text = LarvaTextScale.ONE;

    /** Sets the colors of the next paint, for the energy ticks too. */
    void setPalette( final LarvaPalette palette ) {
        this.palette = palette;
        energyPainter.setPalette( palette );
    }

    /** Sets the text scale of the next paint (Epic 31). */
    void setTextScale( final LarvaTextScale text ) {
        this.text = text;
    }

    /** @return the row's height, without the space after it */
    static int heightOf( final Row row ) {
        return heightOf( row, LarvaTextScale.ONE );
    }

    /** @return {@link #heightOf(Row)} at the text scale (Epic 31): a row is never lower than its labels */
    static int heightOf( final Row row, final LarvaTextScale text ) {
        if ( row.hasLane() || row.detail != null )
            return Math.max( TWO_LINE_HEIGHT, secondBaseline( text ) + text.px( 3 ) );
        return Math.max( RAIL, firstBaseline( text ) + text.px( 4 ) );
    }

    /** @return the first label line's baseline below the row top */
    private static int firstBaseline( final LarvaTextScale text ) {
        return text.px( 12 );
    }

    /** @return the second label line's baseline below the row top: beside the thin lane, or lower when the text needs it */
    private static int secondBaseline( final LarvaTextScale text ) {
        return Math.max( LANE_TOP + LANE, firstBaseline( text ) + text.px( 14 ) );
    }

    /** @return the space after a row */
    static int gapAfter( final Row next ) {
        return next != null && next.kind == RowKind.GROUP ? ROW_GAP + GROUP_GAP : ROW_GAP;
    }

    /** @return the height of the visible rows */
    static int heightOf( final LarvaProductionLaneModel model, final LarvaGroupAccordion accordion ) {
        return heightOf( model, accordion, LarvaTextScale.ONE );
    }

    /** @return {@link #heightOf(LarvaProductionLaneModel, LarvaGroupAccordion)} at the text scale (Epic 31) */
    static int heightOf( final LarvaProductionLaneModel model, final LarvaGroupAccordion accordion, final LarvaTextScale text ) {
        final List< Row > rows = model.visibleRows( accordion );
        int height = 0;
        for ( int i = 0; i < rows.size(); i++ )
            height += heightOf( rows.get( i ), text ) + ( i + 1 < rows.size() ? gapAfter( rows.get( i + 1 ) ) : 0 );
        return height;
    }

    /**
     * @param labelLeft left of the labels
     * @param railLeft left of the rails
     * @param y top of the section
     * @return the height used
     */
    int paint( final Graphics2D g, final FontMetrics fm, final LarvaProductionLaneModel model, final LarvaGroupAccordion accordion,
            final int labelLeft, final int railLeft, final int railWidth, final int y, final long replayLengthMs, final Hotspots hotspots ) {
        final List< Row > rows = model.visibleRows( accordion );
        final Scale scale = new Scale( railLeft, railWidth, replayLengthMs );
        final int labelRight = railLeft - LarvaRailStyle.STATUS_LABEL_GAP;
        int top = y;
        for ( int i = 0; i < rows.size(); i++ ) {
            final Row row = rows.get( i );
            paintLabels( g, fm, model, row, accordion, labelLeft, row.kind == RowKind.TEXT ? railLeft + railWidth : labelRight, top );
            if ( row.rail.exists() ) {
                // a group rail carries its buildings' boosts: shown while the buildings are hidden
                final boolean chrono = row.kind != RowKind.GROUP || accordion == null || !accordion.isExpanded( model.playerName, row.groupKey );
                paintRail( g, row.rail, chrono, scale, top, hotspots );
                addReadout( hotspots, row, scale, top );
            }
            if ( row.hasLane() )
                paintLane( g, row.lane, row.kind == RowKind.TOWNHALL, scale, top + LANE_TOP, hotspots );
            top += heightOf( row, text ) + ( i + 1 < rows.size() ? gapAfter( rows.get( i + 1 ) ) : 0 );
        }
        return top - y;
    }

    private void paintLabels( final Graphics2D g, final FontMetrics fm, final LarvaProductionLaneModel model, final Row row,
            final LarvaGroupAccordion accordion, final int labelLeft, final int labelRight, final int top ) {
        final int firstBaseline = top + firstBaseline( text );
        final int secondBaseline = top + secondBaseline( text );
        final int indent = text.px( INDENT );
        final int left;
        switch ( row.kind ) {
            case GROUP :
                left = labelLeft + indent;
                final boolean expanded = accordion != null && accordion.isExpanded( model.playerName, row.groupKey );
                paintToggle( g, labelLeft, top + Math.max( RAIL / 2, firstBaseline( text ) - text.px( 4 ) ), expanded );
                final Font font = g.getFont();
                g.setFont( LarvaFonts.bold( font ) );
                drawLabel( g, g.getFontMetrics(), row.label, left, labelRight, firstBaseline, palette.outline );
                g.setFont( font );
                if ( accordion != null )
                    accordion.addHeader( new Rectangle( labelLeft, top, labelRight - labelLeft, heightOf( row, text ) ), model.playerName, row.groupKey );
                break;
            case BUILDING :
                left = labelLeft + 2 * indent;
                drawLabel( g, fm, row.label, left, labelRight, firstBaseline, palette.outline );
                break;
            case TEXT :
                left = labelLeft;
                drawLabel( g, fm, row.label, left, labelRight, firstBaseline, palette.subtleText );
                break;
            case TOWNHALL :
            default :
                left = labelLeft;
                drawLabel( g, fm, row.label, left, labelRight, firstBaseline, palette.outline );
        }
        if ( row.detail != null ) {
            final String detail = fits( fm, row.detail, labelRight - left ) || row.shortDetail == null ? row.detail : row.shortDetail;
            drawLabel( g, fm, detail, left, labelRight, secondBaseline, palette.subtleText );
        }
    }

    /** A rail: the track, the windows as outlined bars inset in it, the chrono stripes over them. */
    private void paintRail( final Graphics2D g, final Lane rail, final boolean chrono, final Scale scale, final int railY,
            final Hotspots hotspots ) {
        for ( final Span piece : rail.trackPieces() ) {
            final int x0 = scale.x( piece.startMs );
            LarvaRailStyle.paintTrack( g, palette, x0, railY, Math.max( 6, scale.x( piece.endMs ) - x0 ), RAIL, LarvaRailStyle.RAIL_ARC,
                    palette.outline );
        }
        paintWindows( g, rail, scale, railY + LarvaRailStyle.BAR_INSET, RAIL - 2 * LarvaRailStyle.BAR_INSET, LarvaRailStyle.BAR_ARC, hotspots );
        if ( !chrono )
            return;
        g.setColor( palette.chrono );
        final int stripeY = railY + LarvaRailStyle.BAR_INSET + 1;
        for ( int i = 0; i < rail.chrono.size(); i++ ) {
            final Span window = rail.chrono.get( i );
            final int sx = scale.x( window.startMs );
            // one stripe per cast: a pixel between a stripe and the cast that restarted it, so each cast shows
            final boolean restarted = i + 1 < rail.chrono.size() && rail.chrono.get( i + 1 ).startMs == window.endMs;
            final int width = Math.max( 1, scale.x( window.endMs ) - sx - ( restarted ? 1 : 0 ) );
            g.fillRect( sx, stripeY, width, CHRONO_STRIPE );
            // Registered after the windows, so it wins over the unit under it; a pixel more on each side keeps it easy to hit.
            addHotspot( hotspots, new Rectangle( sx, stripeY - 1, width, CHRONO_STRIPE + 2 ), window.tooltip );
        }
    }

    /**
     * A thin lane: the track pieces; an add-on lane's windows as the inject lane's bars, an energy lane's zones filled with its cast ticks
     * over them; loss ticks.
     */
    private void paintLane( final Graphics2D g, final Lane lane, final boolean energy, final Scale scale, final int laneY, final Hotspots hotspots ) {
        for ( final Span piece : lane.trackPieces() ) {
            final int x0 = scale.x( piece.startMs );
            LarvaRailStyle.paintTrack( g, palette, x0, laneY, Math.max( 4, scale.x( piece.endMs ) - x0 ), LANE, LarvaRailStyle.LANE_ARC,
                    palette.outline );
        }
        if ( energy )
            paintZones( g, lane, scale, laneY, hotspots );
        else
            paintWindows( g, lane, scale, laneY + 1, LANE - 2, LarvaRailStyle.LANE_ARC, hotspots );
        for ( final Span loss : lane.losses ) {
            final int x = scale.x( loss.startMs );
            LarvaRailStyle.paintMarker( g, palette, x, laneY - 1, LANE + 2 );
            addHotspot( hotspots, new Rectangle( x - 3, laneY - 2, 6, LANE + 4 ), loss.tooltip );
        }
        if ( !lane.ticks.isEmpty() )
            energyPainter.paintTicks( g, lane.ticks, scale.railLeft, scale.railWidth, scale.lengthMs, laneY, LANE, hotspots == null ? null
                    : new LarvaEnergyLanePainter.Hotspots() {
                        @Override
                        public void add( final Rectangle bounds, final String tooltip ) {
                            hotspots.add( bounds, tooltip );
                        }
                    } );
    }

    /** The energy zones: filled inside the track, no outline (a state, not a window). */
    private void paintZones( final Graphics2D g, final Lane lane, final Scale scale, final int laneY, final Hotspots hotspots ) {
        final Shape clip = g.getClip();
        final int x0 = scale.x( lane.trackStartMs );
        g.clipRect( x0 + 1, laneY + 1, Math.max( 1, scale.x( lane.trackEndMs ) - x0 - 1 ), LANE - 1 );
        for ( final Span zone : lane.windows ) {
            final Color color = colorOf( zone.fill );
            if ( color == null )
                continue;
            final int sx = scale.x( zone.startMs );
            g.setColor( color );
            g.fillRect( sx, laneY + 1, Math.max( 1, scale.x( zone.endMs ) - sx ), LANE - 1 );
        }
        g.setClip( clip );
        for ( final Span zone : lane.windows ) {
            final int sx = scale.x( zone.startMs );
            addHotspot( hotspots, new Rectangle( sx, laneY - 1, Math.max( 2, scale.x( zone.endMs ) - sx ), LANE + 2 ), zone.tooltip );
        }
    }

    /** The windows in start order, each an outlined bar from its exact start; an idle one cut from the tail of the one before. */
    private void paintWindows( final Graphics2D g, final Lane lane, final Scale scale, final int barY, final int barHeight, final int arc,
            final Hotspots hotspots ) {
        for ( final Span window : lane.windows ) {
            final Rectangle bar = barBounds( window, scale, barY, barHeight );
            final Color color = colorOf( window.fill );
            if ( color != null ) {
                LarvaRailStyle.paintBar( g, palette, bar.x, bar.y, bar.width, bar.height, arc, color );
                if ( window.fill == Fill.FLYING )
                    paintHatch( g, bar );
            }
            addHotspot( hotspots, new Rectangle( bar.x, bar.y - 1, Math.max( 2, bar.width ), bar.height + 2 ), window.tooltip );
        }
    }

    /**
     * @return the bar of a window: from its exact start and at least {@link LarvaRailStyle#MIN_BAR_WIDTH} wide; an idle one at least
     *         {@link #MIN_IDLE_WIDTH} wide and ending exactly (where the next unit starts), so it is cut from the window before
     */
    static Rectangle barBounds( final Span window, final Scale scale, final int barY, final int barHeight ) {
        final int sx = scale.x( window.startMs );
        final int ex = scale.x( window.endMs );
        if ( window.fill == Fill.IDLE && ex - sx < MIN_IDLE_WIDTH )
            return new Rectangle( ex - MIN_IDLE_WIDTH, barY, MIN_IDLE_WIDTH, barHeight );
        if ( window.fill == Fill.IDLE || window.fill == Fill.HOVER_ONLY )
            return new Rectangle( sx, barY, Math.max( 1, ex - sx ), barHeight );
        return new Rectangle( sx, barY, Math.max( LarvaRailStyle.MIN_BAR_WIDTH, ex - sx ), barHeight );
    }

    private void paintHatch( final Graphics2D g, final Rectangle bar ) {
        final Shape clip = g.getClip();
        g.clipRect( bar.x + 1, bar.y + 1, Math.max( 1, bar.width - 1 ), Math.max( 1, bar.height - 1 ) );
        g.setColor( palette.flyingHatch );
        for ( int x = bar.x - bar.height; x < bar.x + bar.width; x += 4 )
            g.drawLine( x, bar.y + bar.height, x + bar.height, bar.y );
        g.setClip( clip );
    }

    /** @return the fill of a window; null for one that is only a hover area */
    Color colorOf( final Fill fill ) {
        switch ( fill ) {
            case PRODUCING :
                return palette.buildingProducing;
            case BUSY_OTHER :
                return palette.busyOther;
            case IDLE :
                return palette.buildingIdle;
            case FLYING :
                return palette.rail;
            case TECH_LAB :
                return palette.techLab;
            case GIVEN_UP :
                return palette.givenUp;
            case ENERGY_READY :
                return palette.buildingEnergy;
            case ENERGY_CAPPED :
                return palette.buildingIdle;
            case HOVER_ONLY :
            default :
                return null;
        }
    }

    /** The rail's readout area, over its whole track and as tall as the window hotspots on it. */
    private static void addReadout( final Hotspots hotspots, final Row row, final Scale scale, final int railY ) {
        final LarvaProductionLaneModel.Readout readout = row.readout;
        if ( hotspots == null || readout == null )
            return;
        final int x0 = scale.x( row.rail.trackStartMs );
        final Rectangle bounds = new Rectangle( x0, railY - 1, Math.max( 6, scale.x( row.rail.trackEndMs ) - x0 ), RAIL + 2 );
        hotspots.readout( bounds, new MouseReadout() {
            @Override
            public String at( final int x ) {
                return readout.at( scale.ms( x ) );
            }
        } );
    }

    private static void addHotspot( final Hotspots hotspots, final Rectangle bounds, final String tooltip ) {
        if ( hotspots != null && tooltip != null )
            hotspots.add( bounds, tooltip );
    }

    /** A small triangle: pointing right when collapsed, down when expanded. */
    private void paintToggle( final Graphics2D g, final int x, final int centerY, final boolean expanded ) {
        final Polygon triangle = expanded ? new Polygon( new int[] { x, x + 8, x + 4 }, new int[] { centerY - 2, centerY - 2, centerY + 3 }, 3 )
                : new Polygon( new int[] { x + 1, x + 6, x + 1 }, new int[] { centerY - 4, centerY, centerY + 4 }, 3 );
        g.setColor( palette.outline );
        g.fillPolygon( triangle );
    }

    /** Draws the text cut with an ellipsis to the space left of the rails. */
    private static void drawLabel( final Graphics2D g, final FontMetrics fm, final String text, final int x, final int right, final int baseline,
            final Color color ) {
        if ( text == null || text.isEmpty() )
            return;
        g.setColor( color );
        g.drawString( fit( fm, text, right - x ), x, baseline );
    }

    /** @return true if the text fits without being shortened (a closing bracketed part may be left out) */
    static boolean fits( final FontMetrics fm, final String text, final int width ) {
        return !fit( fm, text, width ).endsWith( "…" );
    }

    /** @return the text, else without its closing bracketed part ({@code (1.5 casts)}), else cut with an ellipsis */
    static String fit( final FontMetrics fm, final String text, final int width ) {
        if ( fm.stringWidth( text ) <= width )
            return text;
        final int bracket = text.lastIndexOf( " (" );
        if ( bracket > 0 && text.endsWith( ")" ) && fm.stringWidth( text.substring( 0, bracket ) ) <= width )
            return text.substring( 0, bracket );
        String cut = text;
        while ( cut.length() > 1 && fm.stringWidth( cut + "…" ) > width )
            cut = cut.substring( 0, cut.length() - 1 );
        return cut.trim() + "…";
    }

    /** Game-clock milliseconds to x on the rails. */
    static final class Scale {

        final int railLeft;

        final int railWidth;

        final long lengthMs;

        Scale( final int railLeft, final int railWidth, final long lengthMs ) {
            this.railLeft = railLeft;
            this.railWidth = railWidth;
            this.lengthMs = lengthMs;
        }

        int x( final long ms ) {
            return railLeft + LarvaSupplyRailPainter.scale( ms, lengthMs, railWidth );
        }

        /** @return the time at a pixel of the rail, clamped to the replay */
        long ms( final int x ) {
            if ( railWidth <= 0 )
                return 0L;
            return Math.max( 0L, Math.min( lengthMs, (long) ( x - railLeft ) * lengthMs / railWidth ) );
        }
    }
}
