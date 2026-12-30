package io.github.minetonight.larvasecondslostextmod;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsConfiguration;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JToolTip;
import javax.swing.JViewport;
import javax.swing.SwingUtilities;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

/**
 * Simple chart-like visualization used on the supported module-owned Larva page.
 *
 * <p>This renders a normalized replay timeline model so replay-analysis code can evolve without
 * pushing chart logic down into Swing painting.</p>
 */
@SuppressWarnings("serial")
public class LarvaTimelinePreviewComp extends JPanel {

    /** The colors to paint with (Epic 25); the light theme until the page sets its own. */
    private LarvaPalette palette = LarvaPalette.LIGHT;

    /** Left padding. */
    private static final int LEFT_PAD = 12;

    /** Right padding. */
    private static final int RIGHT_PAD = 12;

    /** Top padding. */
    private static final int TOP_PAD = 12;

    /** Space reserved for row labels. */
    private static final int LABEL_WIDTH = 280;

    /** Height of a timeline rail. */
    private static final int RAIL_HEIGHT = LarvaRailStyle.RAIL_HEIGHT;

    /** Height of the dedicated inject lane. */
    private static final int INJECT_LANE_HEIGHT = LarvaRailStyle.LANE_HEIGHT;

    /** Vertical gap between the main rail and the inject lane. */
    private static final int INJECT_LANE_GAP = LarvaRailStyle.LANE_GAP;

    /** Height of the dedicated idle-inject lane. */
    private static final int IDLE_INJECT_LANE_HEIGHT = LarvaRailStyle.LANE_HEIGHT;

    /** Vertical gap between the inject lane and the idle-inject lane. */
    private static final int IDLE_INJECT_LANE_GAP = 3;

    /** Width of a missed-larva threshold marker. */
    private static final int MARKER_WIDTH = LarvaRailStyle.MARKER_WIDTH;

    /** Inset of a bar from the top and bottom of the main rail. */
    private static final int BAR_INSET = LarvaRailStyle.BAR_INSET;

    /** Arc of a bar on the main rail. */
    private static final int BAR_ARC = LarvaRailStyle.BAR_ARC;

    /** Vertical step between rows. */
    private static final int ROW_STEP = 52;

    /** Extra gap inserted when a new player group begins. */
    private static final int GROUP_GAP = 16;

    /**
     * Player names as the multi page's headings (maintainer 2026-12-16): bold, 1.25 times the page font, in the player's color. The name's
     * baseline sits this much lower than a plain line's, so the taller letters keep their gap to the line or table above.
     */
    static final float PLAYER_NAME_SCALE = 1.25f;

    private static final int PLAYER_NAME_EXTRA = 5;

    /**
     * Height of a player block's time axis (maintainer 2026-12-16: one per block, under the metrics table, above the Supply Management
     * rail, instead of one at the page bottom): from the baseline after the table to the next baseline.
     */
    static final int BLOCK_AXIS_HEIGHT = 24;

    /** From an axis line down to the baseline of its 0:00 and length labels. */
    private static final int AXIS_LABEL_BELOW = 16;

    /** From the baseline after the table up to the axis line: the line sits midway in the gap under the table. */
    private static final int BLOCK_AXIS_LINE_ABOVE = 12;

    /** Extra space before the axis when no table stands above it, so its ticks clear the text line above. */
    private static final int BLOCK_AXIS_NO_TABLE_PAD = 10;

    /** Baseline of the first player's name below the top padding (E23-S28: no painted header above it). */
    private static final int FIRST_BASELINE_OFFSET = 10;

    /** Height that is not rows, tables, axes or rails: the top padding to the first baseline. */
    private static final int FRAME_HEIGHT = 12;

    /** Size of one small larva rhythm dot. */
    private static final int RHYTHM_DOT_SIZE = 4;

    /** Minimum horizontal spacing between accumulation labels to avoid clutter. */
    private static final int MIN_ACCUMULATION_LABEL_GAP = 16;

    /** Horizontal padding between lane labels and the timeline rail. */
    private static final int STATUS_LABEL_GAP = LarvaRailStyle.STATUS_LABEL_GAP;

    /** Number of body rows shown in the per-player phase table. */
    private static final int PHASE_TABLE_BODY_ROW_COUNT = LarvaPhaseTableViewModels.SINGLE_REPLAY_ROW_LABELS.length;

    /** Height of the per-player phase table. */
    static final int PHASE_TABLE_HEIGHT = LarvaTablePainter.HEADER_HEIGHT + LarvaTablePainter.ROW_HEIGHT * PHASE_TABLE_BODY_ROW_COUNT;

    /** Height of the per-player milestone table (E20-S09). */
    static final int MILESTONE_TABLE_HEIGHT = LarvaTablePainter.HEADER_HEIGHT + LarvaTablePainter.ROW_HEIGHT * LarvaMilestoneTableViewModels.BODY_ROW_COUNT;

    /**
     * From the milestone table's bottom to the baseline of the summary line under it (E20-S13): measured text to text on the page,
     * the summary then stands as far below the table (19 px) as it stands above the phase table, and the player name above the
     * milestone table.
     */
    private static final int TEXT_BASELINE_BELOW_TABLE = 27;

    /** Gap after the per-player phase table, so the first rail label stands as far (19 px, text to text) below it (E20-S13). */
    private static final int PHASE_TABLE_GAP = 24;

    /** Gap between the line above (player name, summary line) and a table, after the 14 px line step. */
    private static final int PHASE_TABLE_TOP_GAP = 4;

    /** Current normalized timeline model to render. */
    private LarvaTimelineModel timelineModel;

    /** Tooltip hotspots rebuilt on every paint pass. */
    private final List< TooltipHotspot > tooltipHotspotList = new ArrayList<>();

    /** The readout areas of the T/P production rails, rebuilt on every paint pass: their text joins the tooltip under the cursor. */
    private final List< ReadoutArea > readoutAreaList = new ArrayList<>();

    /** Space between a tooltip's bottom and the top of the area it describes. */
    private static final int TOOLTIP_GAP = 4;

    /** The tooltip shown last and its anchor x: it stays put while the text stays the same. */
    private String tipAnchorText;

    private int tipAnchorX;

    /** The height of {@link #tipAnchorText}'s tooltip. */
    private int tipAnchorHeight;

    /** Paints the per-player phase tables. */
    private final LarvaTablePainter phaseTablePainter = new LarvaTablePainter();

    /** Paints the Supply Management rails (Epic 21). */
    private final LarvaSupplyRailPainter supplyRailPainter = new LarvaSupplyRailPainter();

    /** Paints the Larva spent lanes (Epic 22). */
    private final LarvaSpendingLanePainter spendingLanePainter = new LarvaSpendingLanePainter();

    /** Paints the T/P production sections (Epic 23). */
    private final LarvaProductionLanePainter productionLanePainter = new LarvaProductionLanePainter();

    /** Paints the resource lanes of every player block (Epic 24). */
    private final LarvaResourceLanePainter resourceLanePainter = new LarvaResourceLanePainter();

    /** Which production groups are expanded; lives as long as the page (OQ-12). */
    private final LarvaGroupAccordion groupAccordion = new LarvaGroupAccordion();

    /** The gap histograms beside the metrics tables and their dropdowns (Epic 29). */
    private final LarvaGapHistogramSection gapHistograms = new LarvaGapHistogramSection();

    /** The phase and milestone ticks of the block axes (Epic 33). */
    private final LarvaAxisMarkPainter axisMarkPainter = new LarvaAxisMarkPainter();

    /** The two time lines a left and a right click set (Epic 31). */
    private final LarvaTimeLines timeLines = new LarvaTimeLines();

    /**
     * The boxes' strip at the visible top as of the last scroll, in page coordinates; {@code null} before the first. Kept by the scroll
     * listener, not by paint: a scroll first paints the part that comes into view (at the top when scrolling up), and that paint must
     * not move the place the old boxes are repainted from (maintainer 2026-12-29: scrolling up left old span boxes behind).
     */
    private Rectangle boxStripShown;

    /** The scroll view the page is in, while it listens to it (the boxes follow the visible top); {@code null} otherwise. */
    private JViewport viewport;

    /** Repaints the time boxes' old and new place when the page scrolls. */
    private final ChangeListener scrollListener = new ChangeListener() {
        @Override
        public void stateChanged( final ChangeEvent event ) {
            repaintBoxStrip();
        }
    };

    /** Space between a T/P player's name and the first row of the production section. */
    private static final int PRODUCTION_SECTION_TOP = 4;

    /**
     * The font size choice (Epic 31, D-01): every size laid out around text follows it, the rails keep theirs. {@link LarvaTextScale#ONE}
     * (Scelight's size) paints exactly as 4.6.
     */
    private LarvaTextScale text = LarvaTextScale.ONE;

    /** The space after a Zerg player's Research group. */
    private static final int ZERG_RESEARCH_GAP = 8;

    /**
     * Creates a new timeline preview component.
     */
    public LarvaTimelinePreviewComp() {
        setOpaque( true );
        applyPaletteColors();
        setPreferredSize( new Dimension( 220, 150 ) );
        setToolTipText( "" );
        final MouseAdapter groupToggle = new MouseAdapter() {
            @Override
            public void mousePressed( final MouseEvent event ) {
                pressTimeLine( event );
            }

            @Override
            public void mouseClicked( final MouseEvent event ) {
                if ( gapHistograms.click( event.getPoint() ) ) {
                    repaint();
                    return;
                }
                if ( groupAccordion.click( event.getPoint() ) ) {
                    updatePreferredHeight();
                    revalidate();
                    repaint();
                }
            }

            @Override
            public void mouseMoved( final MouseEvent event ) {
                setCursor( groupAccordion.isOnHeader( event.getPoint() ) || gapHistograms.isClickable( event.getPoint() ) ? Cursor.getPredefinedCursor( Cursor.HAND_CURSOR ) : Cursor.getDefaultCursor() );
            }
        };
        addMouseListener( groupToggle );
        addMouseMotionListener( groupToggle );
        // Epic 29: a histogram moves below its table when the page gets too narrow, which changes the page's height
        addComponentListener( new ComponentAdapter() {
            @Override
            public void componentResized( final ComponentEvent event ) {
                final int before = getPreferredSize().height;
                updatePreferredHeight();
                if ( getPreferredSize().height != before )
                    revalidate();
            }
        } );
    }

    /**
     * Lays the page out for a width (dev snapshots): the preferred height follows where the gap histograms stand at that width.
     *
     * @return the preferred height at the width
     */
    int layOutForWidth( final int width ) {
        setSize( width, Math.max( 1, getHeight() ) );
        updatePreferredHeight();
        return getPreferredSize().height;
    }

    /** @return the gap histograms (Epic 29), for dev commands and tests */
    LarvaGapHistogramSection getGapHistograms() {
        return gapHistograms;
    }

    /** @return the Zerg players' Research groups and the T/P sections */
    private List< LarvaProductionLaneModel > allSections() {
        final List< LarvaProductionLaneModel > all = new java.util.ArrayList<>( timelineModel.getPlayerResearchLaneMap().values() );
        all.addAll( timelineModel.getPlayerProductionLaneMap().values() );
        return all;
    }

    /** @return the accordion of the T/P production groups (E23-S15), for dev commands and tests */
    LarvaGroupAccordion getGroupAccordion() {
        return groupAccordion;
    }

    /**
     * Expands or collapses every production group of every T/P player; for dev commands.
     *
     * @return the number of groups
     */
    int setAllGroupsExpanded( final boolean expand ) {
        int groups = 0;
        if ( timelineModel != null )
            for ( final LarvaProductionLaneModel production : allSections() )
                for ( final LarvaProductionLaneModel.Row row : production.getRows() )
                    if ( row.kind == LarvaProductionLaneModel.RowKind.GROUP ) {
                        groupAccordion.setExpanded( production.playerName, row.groupKey, expand );
                        groups++;
                    }
        updatePreferredHeight();
        revalidate();
        repaint();
        return groups;
    }

    /**
     * Updates the normalized timeline model shown in the preview.
     *
     * @param timelineModel timeline model to render; may be <code>null</code>
     */
    public void setTimelineModel( final LarvaTimelineModel timelineModel ) {
        if ( timelineModel != this.timelineModel ) // Epic 31, D-07: the lines mark times of one replay
            LarvaPhaseLinePreset.apply( timeLines, timelineModel ); // Epic 32: they open at the starts of mid and late game
        this.timelineModel = timelineModel;
        gapHistograms.setGaps( LarvaGapHistogramsBuilder.build( timelineModel == null ? null : timelineModel.getLarvaAnalysisReport() ) );
        updatePreferredHeight();
        revalidate();
        repaint();
    }

    /**
     * The same replay's model with new ranks (Epic 27, S15): unlike {@link #setTimelineModel} the time lines, the gap choices and the open
     * groups stay, as the replay is the same.
     *
     * @param timelineModel the re-rated model of the replay shown
     */
    void setReratedTimelineModel( final LarvaTimelineModel timelineModel ) {
        this.timelineModel = timelineModel;
        updatePreferredHeight();
        revalidate();
        repaint();
    }

    @Override
    protected void paintComponent( final Graphics g_ ) {
        super.paintComponent( g_ );

        tooltipHotspotList.clear();
        readoutAreaList.clear();
        groupAccordion.clearHeaders();
        gapHistograms.startPaint();

        // the antialiasing hint must not reach the border Swing paints after this method: a filled LineBorder with antialiasing took
        // most of the paint time of a tall page (E23-S24). The same Graphics, not a copy, keeps the rails' pixels unchanged.
        final Graphics2D g = (Graphics2D) g_;
        final Object antialiasing = g.getRenderingHint( RenderingHints.KEY_ANTIALIASING );
        g.setRenderingHint( RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON );
        try {
            paintTimeline( g );
            paintTimeLines( g );
            gapHistograms.paintOpenOptions( g, g.getFontMetrics(), tooltipSink() );
        } finally {
            g.setRenderingHint( RenderingHints.KEY_ANTIALIASING, antialiasing == null ? RenderingHints.VALUE_ANTIALIAS_DEFAULT : antialiasing );
        }
    }

    /** @return true when the page shows rails, so the time lines have a time axis */
    private boolean hasRails() {
        return timelineModel != null && timelineModel.getReplayLengthMs() > 0L
                && !( timelineModel.getRowList().isEmpty() && timelineModel.getPlayerProductionLaneMap().isEmpty() );
    }

    /**
     * A left or right press over the rails sets time line 1 or 2 at its time; with Ctrl it removes the line (Epic 31, D-05). A press on a
     * dropdown, an open option list or a group header belongs to them.
     */
    private void pressTimeLine( final MouseEvent event ) {
        final int line = SwingUtilities.isLeftMouseButton( event ) ? LarvaTimeLines.FIRST
                : SwingUtilities.isRightMouseButton( event ) ? LarvaTimeLines.SECOND : -1;
        final Point point = event.getPoint();
        if ( line < 0 || !hasRails() || gapHistograms.isOpen() || gapHistograms.isClickable( point ) || groupAccordion.isOnHeader( point ) )
            return;
        if ( point.x < railLeft() || point.x > railLeft() + railWidth() )
            return;
        timeLines.press( line, LarvaTimeLines.loopAt( point.x, railLeft(), railWidth(), timelineModel.getReplayLengthMs() ), event.isControlDown() );
        repaint();
    }

    /** Paints the time lines over the page and their boxes at the top of its visible part (Epic 31, D-06). */
    private void paintTimeLines( final Graphics2D g ) {
        if ( timeLines.isEmpty() || !hasRails() )
            return;
        final FontMetrics fm = g.getFontMetrics();
        final Rectangle visible = getVisibleRect();
        timeLines.paint( g, fm, palette, railLeft(), railWidth(), timelineModel.getReplayLengthMs(), getHeight(), visible, getWidth() - RIGHT_PAD );
        if ( boxStripShown == null )
            boxStripShown = LarvaTimeLines.boxStrip( fm, visible );
    }

    /**
     * After a scroll the view copies the old pixels, the boxes with them: their old place and the new visible top are painted again.
     */
    private void repaintBoxStrip() {
        final Rectangle now = LarvaTimeLines.boxStrip( getFontMetrics( getFont() ), getVisibleRect() );
        if ( !timeLines.isEmpty() ) {
            if ( boxStripShown != null )
                repaint( boxStripShown );
            repaint( now );
        }
        boxStripShown = now;
    }

    @Override
    public void addNotify() {
        super.addNotify();
        viewport = (JViewport) SwingUtilities.getAncestorOfClass( JViewport.class, this );
        if ( viewport != null )
            viewport.addChangeListener( scrollListener );
    }

    @Override
    public void removeNotify() {
        if ( viewport != null )
            viewport.removeChangeListener( scrollListener );
        viewport = null;
        super.removeNotify();
    }

    /** @return per player in page order, each axis mark's label, time, row and tooltip as laid out now (Epic 33), for dev commands */
    List< String > describeAxisMarks() {
        final List< String > lines = new ArrayList<>();
        if ( timelineModel == null )
            return lines;
        final java.util.Set< String > players = new java.util.LinkedHashSet<>();
        for ( final LarvaTimelineRow row : timelineModel.getRowList() )
            if ( row.getGroupLabel() != null && row.getGroupLabel().length() > 0 )
                players.add( row.getGroupLabel() );
        players.addAll( timelineModel.getPlayerProductionLaneMap().keySet() );
        final FontMetrics fm = getFontMetrics( getFont() );
        for ( final String player : players ) {
            final List< LarvaAxisMark > marks = LarvaAxisMarks.of( timelineModel, player );
            final LarvaAxisMarkLayout layout = axisMarkPainter.layout( fm, marks, railLeft(), railWidth(), timelineModel.getReplayLengthMs(),
                    timelineModel.getReplayLengthLabel() );
            lines.add( player + ": " + marks.size() + " marks in " + layout.rowCount + " rows" );
            for ( int i = 0; i < marks.size(); i++ )
                lines.add( "  " + marks.get( i ).label + " " + LarvaGameClock.format( marks.get( i ).loop ) + " row " + layout.rows[ i ] + " ("
                        + marks.get( i ).tooltip + ")" );
        }
        return lines;
    }

    /** @return the time lines (Epic 31), for dev commands and tests */
    LarvaTimeLines getTimeLines() {
        return timeLines;
    }

    /** Paints the players' sections and the time axis, with antialiasing on. */
    private void paintTimeline( final Graphics2D g ) {
        final int width = getWidth();
        final FontMetrics fm = g.getFontMetrics();

        // E23-S28: the title is a Swing row above this component (with the legend tip); no painted title, subtitle or mode label
        final int firstBaselineY = TOP_PAD + px( FIRST_BASELINE_OFFSET );
        g.setColor( palette.subtleText );
        if ( timelineModel == null || timelineModel.getReplayLengthMs() <= 0L ) {
            g.drawString( "Choose a replay to fill the timeline.", LEFT_PAD, firstBaselineY );
            return;
        }

        final List< LarvaTimelineRow > rowList = timelineModel.getRowList();
        if ( rowList.isEmpty() && timelineModel.getPlayerProductionLaneMap().isEmpty() ) {
            g.drawString( timelineModel.getEmptyMessage(), LEFT_PAD, firstBaselineY );
            return;
        }

        final int railLeft = railLeft();
        final int railWidth = railWidth();
        int y = firstBaselineY;
        String previousGroup = null;
        final Map< String, String > groupOverviewLabelMap = timelineModel.getGroupOverviewLabelMap();
        final Map< String, Color > groupColorMap = timelineModel.getGroupColorMap();

        for ( final LarvaTimelineRow row : rowList ) {
            final String groupLabel = row.getGroupLabel();
            if ( groupLabel != null && groupLabel.length() > 0 && !groupLabel.equals( previousGroup ) ) {
                if ( previousGroup != null ) {
                    y = paintZergResearch( g, fm, previousGroup, railLeft, railWidth, y );
                    y += px( GROUP_GAP );
                }
                y = drawPlayerName( g, groupLabel, resolveGroupColor( groupLabel, groupColorMap ), y );
                // E20-S13: player name, milestones, the bold larva summary, the phase table, then the rails
                final LarvaPlayerMilestones milestones = timelineModel.getPlayerMilestones( groupLabel );
                if ( milestones != null ) {
                    final int tableTop = y + px( PHASE_TABLE_TOP_GAP );
                    paintTable( g, fm, LarvaMilestoneTableViewModels.fromPlayerMilestones( milestones ), LEFT_PAD, tableTop,
                            width - LEFT_PAD - RIGHT_PAD );
                    y = tableTop + milestoneTableHeight() + px( TEXT_BASELINE_BELOW_TABLE );
                }
                final String groupOverviewLabel = groupOverviewLabelMap.get( groupLabel );
                if ( groupOverviewLabel != null && groupOverviewLabel.length() > 0 ) {
                    final Font font = g.getFont();
                    g.setColor( palette.overviewText );
                    g.setFont( LarvaFonts.bold( font ) );
                    g.drawString( groupOverviewLabel, LEFT_PAD, y );
                    g.setFont( font );
                    y += px( 14 );
                }
                final LarvaPlayerPhaseTable playerPhaseTable = timelineModel.getPlayerPhaseTable( groupLabel );
                if ( playerPhaseTable != null ) {
                    y += px( PHASE_TABLE_TOP_GAP );
                    final LarvaTableViewModel tableModel = zergPhaseTableModel( playerPhaseTable );
                    paintTable( g, fm, tableModel, LEFT_PAD, y, width - LEFT_PAD - RIGHT_PAD );
                    final int below = gapHistograms.paint( g, fm, groupLabel, phaseTablePainter, tableModel, LEFT_PAD, y, phaseTableHeight(),
                            width - RIGHT_PAD, tooltipSink() );
                    y += phaseTableHeight() + below + px( PHASE_TABLE_GAP );
                }
                y += paintResourceLanes( g, fm, groupLabel, railLeft, railWidth, y, playerPhaseTable != null );
                y = paintBlockAxis( g, fm, groupLabel, railLeft, railWidth, y, playerPhaseTable != null );
                // Epic 21: the Supply Management rail above all hatchery rails
                final LarvaSupplyRailModel supplyRail = timelineModel.getPlayerSupplyRail( groupLabel );
                if ( supplyRail != null )
                    y += supplyRailPainter.paint( g, fm, supplyRail, LEFT_PAD, railLeft, railWidth, y, timelineModel.getReplayLengthMs(),
                            new LarvaSupplyRailPainter.Hotspots() {
                                @Override
                                public void add( final Rectangle bounds, final String tooltip ) {
                                    tooltipHotspotList.add( new TooltipHotspot( bounds, tooltip ) );
                                }
                            } );
                // Epic 22: the Larva spent lane between the Supply Management rail and the hatchery rails
                final LarvaSpendingLaneModel spendingLane = timelineModel.getPlayerSpendingLane( groupLabel );
                if ( spendingLane != null )
                    y += spendingLanePainter.paint( g, fm, spendingLane, railLeft, railWidth, y, timelineModel.getReplayLengthMs(),
                            new LarvaSpendingLanePainter.Hotspots() {
                                @Override
                                public void add( final Rectangle bounds, final String tooltip ) {
                                    tooltipHotspotList.add( new TooltipHotspot( bounds, tooltip ) );
                                }
                            } );
                previousGroup = groupLabel;
            }

            drawRow( g, fm, row, railLeft, y, railWidth );
            y += rowStep();
        }

        if ( previousGroup != null )
            y = paintZergResearch( g, fm, previousGroup, railLeft, railWidth, y );

        // Epic 23: the Terran or Protoss player's section after the Zerg section, in the Zerg section's order
        for ( final LarvaProductionLaneModel production : timelineModel.getPlayerProductionLaneMap().values() )
            y = paintTerranProtossSection( g, fm, production, groupColorMap, railLeft, railWidth, width, y );
    }

    /**
     * Paints the player's resource lanes (Epic 24, 3.6) between the metrics table and the block's time axis.
     *
     * @param baseline the baseline after the table ({@link #PHASE_TABLE_GAP} below it)
     * @param afterTable false when no table stands above: the lanes start below the text instead
     * @return the height the lanes add above the axis; 0 without lanes
     */
    private int paintResourceLanes( final Graphics2D g, final FontMetrics fm, final String playerName, final int railLeft, final int railWidth,
            final int baseline, final boolean afterTable ) {
        final LarvaResourceLanesModel lanes = timelineModel.getPlayerResourceLanes( playerName );
        if ( lanes == null )
            return 0;
        final int top = afterTable ? baseline - px( PHASE_TABLE_GAP ) : baseline;
        return resourceLanePainter.paint( g, fm, lanes, LEFT_PAD, railLeft, railWidth, top, timelineModel.getReplayLengthMs(),
                new LarvaResourceLanePainter.Hotspots() {
                    @Override
                    public void add( final Rectangle bounds, final String tooltip ) {
                        tooltipHotspotList.add( new TooltipHotspot( bounds, tooltip ) );
                    }
                } );
    }

    /**
     * Paints a player block's time axis under its metrics table.
     *
     * @param baseline the baseline the next line would take after the table
     * @param afterTable false when no table stands above: the axis then moves down to clear the text above
     * @return the baseline after the axis
     */
    private int paintBlockAxis( final Graphics2D g, final FontMetrics fm, final String player, final int railLeft, final int railWidth,
            final int baseline, final boolean afterTable ) {
        final int y = afterTable ? baseline : baseline + px( BLOCK_AXIS_NO_TABLE_PAD );
        final int axisY = y - px( BLOCK_AXIS_LINE_ABOVE );
        drawAxis( g, fm, railLeft, railWidth, axisY );
        // Epic 33: the player's phase and milestone ticks, their labels staggered below 0:00 and the length
        final List< LarvaAxisMark > marks = LarvaAxisMarks.of( timelineModel, player );
        axisMarkPainter.paint( g, fm, marks, railLeft, railWidth, timelineModel.getReplayLengthMs(), timelineModel.getReplayLengthLabel(), axisY,
                axisY + px( AXIS_LABEL_BELOW ), tooltipSink() );
        return y + px( BLOCK_AXIS_HEIGHT ) + axisMarkPainter.extraHeight( fm, marks, railLeft, railWidth, timelineModel.getReplayLengthMs(),
                timelineModel.getReplayLengthLabel() );
    }

    /**
     * Paints a player's name as a heading: bold, larger, in the player's color.
     *
     * @param y the baseline a plain line would have
     * @return the baseline of the next line
     */
    private int drawPlayerName( final Graphics2D g, final String name, final Color color, final int y ) {
        final Font font = g.getFont();
        g.setColor( color );
        g.setFont( LarvaFonts.scaled( font, Font.BOLD, PLAYER_NAME_SCALE ) );
        g.drawString( name, LEFT_PAD, y + px( PLAYER_NAME_EXTRA ) );
        g.setFont( font );
        return y + px( PLAYER_NAME_EXTRA ) + px( 14 );
    }


    /** Paints a table and makes its cell tooltips (the ranks' level and percentile, Epic 27 S13) hoverable. */
    private int paintTable( final Graphics2D g, final FontMetrics fm, final LarvaTableViewModel model, final int left, final int top,
            final int maxWidth ) {
        final int height = phaseTablePainter.paint( g, fm, model, left, top, maxWidth );
        for ( final LarvaTablePainter.CellTooltip tip : phaseTablePainter.cellTooltips( fm, model, left, top ) )
            tooltipHotspotList.add( new TooltipHotspot( tip.bounds, LarvaRanking.tooltipHtml( tip.text ) ) );
        return height;
    }

    /**
     * Paints a T/P player's section (E23-S18): the name, the milestones table with its two uptime columns, the bold line, the phase table,
     * the Supply Management rail, then the townhalls and production groups.
     *
     * @return the y after the section
     */
    private int paintTerranProtossSection( final Graphics2D g, final FontMetrics fm, final LarvaProductionLaneModel production,
            final Map< String, Color > groupColorMap, final int railLeft, final int railWidth, final int width, final int top ) {
        int y = top + px( GROUP_GAP );
        y = drawPlayerName( g, production.playerName, resolveGroupColor( production.playerName, groupColorMap ), y );
        if ( production.milestoneTable != null ) {
            final int tableTop = y + px( PHASE_TABLE_TOP_GAP );
            paintTable( g, fm, production.milestoneTable, LEFT_PAD, tableTop, width - LEFT_PAD - RIGHT_PAD );
            final java.util.List< Rectangle > headers = phaseTablePainter.headerBounds( fm, production.milestoneTable, LEFT_PAD, tableTop );
            for ( int column = 0; column < headers.size(); column++ )
                if ( production.milestoneTable.getHeaderTooltip( column ) != null )
                    tooltipHotspotList.add( new TooltipHotspot( headers.get( column ), production.milestoneTable.getHeaderTooltip( column ) ) );
            y = tableTop + phaseTablePainter.tableHeight( production.milestoneTable ) + px( TEXT_BASELINE_BELOW_TABLE );
        }
        if ( production.overview != null ) {
            final Font font = g.getFont();
            g.setColor( palette.overviewText );
            g.setFont( LarvaFonts.bold( font ) );
            g.drawString( production.overview, LEFT_PAD, y );
            g.setFont( font );
            y += px( 14 );
        }
        if ( production.phaseTable != null ) {
            y += px( PHASE_TABLE_TOP_GAP );
            paintTable( g, fm, production.phaseTable, LEFT_PAD, y, width - LEFT_PAD - RIGHT_PAD );
            final int below = gapHistograms.paint( g, fm, production.playerName, phaseTablePainter, production.phaseTable, LEFT_PAD, y,
                    phaseTablePainter.tableHeight( production.phaseTable ), width - RIGHT_PAD, tooltipSink() );
            y += phaseTablePainter.tableHeight( production.phaseTable ) + below + px( PHASE_TABLE_GAP );
        }
        y += paintResourceLanes( g, fm, production.playerName, railLeft, railWidth, y, production.phaseTable != null );
        y = paintBlockAxis( g, fm, production.playerName, railLeft, railWidth, y, production.phaseTable != null );
        final LarvaSupplyRailModel supplyRail = timelineModel.getPlayerSupplyRail( production.playerName );
        if ( supplyRail != null )
            y += supplyRailPainter.paint( g, fm, supplyRail, LEFT_PAD, railLeft, railWidth, y, timelineModel.getReplayLengthMs(),
                    new LarvaSupplyRailPainter.Hotspots() {
                        @Override
                        public void add( final Rectangle bounds, final String tooltip ) {
                            tooltipHotspotList.add( new TooltipHotspot( bounds, tooltip ) );
                        }
                    } );
        y += PRODUCTION_SECTION_TOP;
        y += productionLanePainter.paint( g, fm, production, groupAccordion, LEFT_PAD, railLeft, railWidth, y, timelineModel.getReplayLengthMs(),
                new LarvaProductionLanePainter.Hotspots() {
                    @Override
                    public void add( final Rectangle bounds, final String tooltip ) {
                        tooltipHotspotList.add( new TooltipHotspot( bounds, tooltip ) );
                    }

                    @Override
                    public void readout( final Rectangle bounds, final LarvaProductionLanePainter.MouseReadout readout ) {
                        readoutAreaList.add( new ReadoutArea( bounds, readout ) );
                    }
                } );
        return y + px( 14 );
    }

    /**
     * Paints a Zerg player's Research group under the hatchery rails (2026-12-16), with the T/P painter and the same accordion.
     *
     * @return the y after it; the same y for a player without one
     */
    private int paintZergResearch( final Graphics2D g, final FontMetrics fm, final String playerName, final int railLeft, final int railWidth,
            final int top ) {
        final LarvaProductionLaneModel research = timelineModel.getPlayerResearchLaneMap().get( playerName );
        if ( research == null )
            return top;
        final int y = top;
        return y + productionLanePainter.paint( g, fm, research, groupAccordion, LEFT_PAD, railLeft, railWidth, y, timelineModel.getReplayLengthMs(),
                new LarvaProductionLanePainter.Hotspots() {
                    @Override
                    public void add( final Rectangle bounds, final String tooltip ) {
                        tooltipHotspotList.add( new TooltipHotspot( bounds, tooltip ) );
                    }

                    @Override
                    public void readout( final Rectangle bounds, final LarvaProductionLanePainter.MouseReadout readout ) {
                        readoutAreaList.add( new ReadoutArea( bounds, readout ) );
                    }
                } ) + ZERG_RESEARCH_GAP;
    }

    /** @return the height of a Zerg player's Research group, as {@link #paintZergResearch} adds it */
    int zergResearchHeight( final LarvaProductionLaneModel research ) {
        return LarvaProductionLanePainter.heightOf( research, groupAccordion, text ) + ZERG_RESEARCH_GAP;
    }

    /** @return the height of a painted table: the header and its rows */
    static int tableHeight( final LarvaTableViewModel table ) {
        return LarvaTablePainter.HEADER_HEIGHT + LarvaTablePainter.ROW_HEIGHT * table.getRowCount();
    }

    /** @return the view of a Zerg player's Epic 12 phase table */
    private LarvaTableViewModel zergPhaseTableModel( final LarvaPlayerPhaseTable playerPhaseTable ) {
        final LarvaAnalysisReport report = timelineModel == null ? null : timelineModel.getLarvaAnalysisReport();
        return LarvaPhaseTableViewModels.fromPlayerPhaseTable( playerPhaseTable, report );
    }

    /** @return a sink that adds tooltip hotspots of this paint */
    private LarvaSupplyRailPainter.Hotspots tooltipSink() {
        return new LarvaSupplyRailPainter.Hotspots() {
            @Override
            public void add( final Rectangle bounds, final String tooltip ) {
                tooltipHotspotList.add( new TooltipHotspot( bounds, tooltip ) );
            }
        };
    }

    /** @return the height the player's gap histogram adds below the phase table at the current width (Epic 29) */
    private int gapHistogramHeightBelow( final String player, final LarvaTableViewModel table ) {
        return gapHistograms.heightBelow( player, getFontMetrics( getFont() ), phaseTablePainter, table, LEFT_PAD, getWidth() - RIGHT_PAD );
    }

    /**
     * Draws one normalized timeline row.
     *
     * @param g graphics context
     * @param fm font metrics
     * @param row row to draw
     * @param railLeft rail left position
     * @param y top y position of the row
     * @param railWidth rail width
     */
    private void drawRow( final Graphics2D g, final FontMetrics fm, final LarvaTimelineRow row, final int railLeft, final int y, final int railWidth ) {
        g.setColor( palette.outline );
        g.drawString( row.getRowLabel(), LEFT_PAD, y + 2 );
        g.setColor( palette.subtleText );
        g.drawString( row.getDetailLabel(), LEFT_PAD, y + 2 + px( 14 ) );
        if ( row.getSecondaryDetailLabel() != null && row.getSecondaryDetailLabel().length() > 0 )
            g.drawString( row.getSecondaryDetailLabel(), LEFT_PAD, y + 2 + 2 * px( 14 ) );

        final int railY = y + 2;
        final int rowStartX = railLeft + scaleToWidth( row.getStartMs(), timelineModel.getReplayLengthMs(), railWidth );
        final int rowEndX = railLeft + scaleToWidth( row.getEndMs(), timelineModel.getReplayLengthMs(), railWidth );
        final int lifetimeWidth = Math.max( 6, rowEndX - rowStartX );
        final int injectLaneY = railY + RAIL_HEIGHT + INJECT_LANE_GAP;
        final int idleInjectLaneY = injectLaneY + INJECT_LANE_HEIGHT + IDLE_INJECT_LANE_GAP;
        final int statusLabelRightX = railLeft - STATUS_LABEL_GAP;

        LarvaRailStyle.paintTrack( g, palette, rowStartX, railY, lifetimeWidth, RAIL_HEIGHT, LarvaRailStyle.RAIL_ARC, palette.outline );

        LarvaRailStyle.paintTrack( g, palette, rowStartX, injectLaneY, lifetimeWidth, INJECT_LANE_HEIGHT, LarvaRailStyle.LANE_ARC, palette.outline );
        LarvaRailStyle.paintTrack( g, palette, rowStartX, idleInjectLaneY, lifetimeWidth, IDLE_INJECT_LANE_HEIGHT, LarvaRailStyle.LANE_ARC, palette.outline );
        // Epic 31: the two lanes keep their 9 px spacing, so their labels never grow past Scelight's size (they would overlap)
        final Font font = g.getFont();
        if ( text.factor > 1f )
            g.setFont( LarvaFonts.scaled( font, font.getStyle(), 1f / text.factor ) );
        final FontMetrics laneFm = g.getFontMetrics();
        g.setColor( palette.injectWindow() );
        drawRightAlignedString( g, laneFm, "Inject", statusLabelRightX, injectLaneY + INJECT_LANE_HEIGHT );
        g.setColor( palette.idleInjectWindow );
        drawRightAlignedString( g, laneFm, "Missed", statusLabelRightX, idleInjectLaneY + IDLE_INJECT_LANE_HEIGHT );
        g.setFont( font );

        for ( final LarvaTimelineSegment segment : row.getSegmentList() )
            drawSegment( g, fm, segment, railLeft, railY, injectLaneY, idleInjectLaneY, railWidth );

        drawDecorations( g, fm, row, railLeft, railY, railWidth );

        for ( final LarvaTimelineMarker marker : row.getMarkerList() )
            drawMarker( g, marker, railLeft, railY, idleInjectLaneY, railWidth );

        drawQueenTrainings( g, row, railLeft, railY, railWidth );
    }

    /**
     * Paints the queens the hatchery trained (2026-12-16): a thin purple stripe on top of the rail, as the chrono stripe of the T/P rails,
     * over the larva bars and ticks. A queen queued right after another starts a pixel later, so each queen shows.
     */
    private void drawQueenTrainings( final Graphics2D g, final LarvaTimelineRow row, final int railLeft, final int railY, final int railWidth ) {
        final List< LarvaTimelineSegment > trainings = row.getQueenTrainingList();
        final int stripeY = railY + LarvaRailStyle.BAR_INSET + 1;
        g.setColor( palette.queenTraining );
        for ( int i = 0; i < trainings.size(); i++ ) {
            final LarvaTimelineSegment training = trainings.get( i );
            final int startX = railLeft + scaleToWidth( training.getStartMs(), timelineModel.getReplayLengthMs(), railWidth );
            final int endX = railLeft + scaleToWidth( training.getEndMs(), timelineModel.getReplayLengthMs(), railWidth );
            final boolean queued = i + 1 < trainings.size() && trainings.get( i + 1 ).getStartMs() <= training.getEndMs();
            final int width = Math.max( 1, endX - startX - ( queued ? 1 : 0 ) );
            g.fillRect( startX, stripeY, width, LarvaProductionLanePainter.CHRONO_STRIPE );
            // registered last, so it wins over the larva bar under it; a pixel more on each side keeps it easy to hit
            tooltipHotspotList.add( new TooltipHotspot( new Rectangle( startX, stripeY - 1, width, LarvaProductionLanePainter.CHRONO_STRIPE + 2 ),
                    training.getTooltipText() ) );
        }
    }

    /**
     * Draws one semantic segment onto a timeline rail.
     *
     * @param g graphics context
     * @param fm font metrics
     * @param segment segment to draw
     * @param railLeft rail left position
     * @param railY rail top position
     * @param railWidth rail width
     */
            private void drawSegment( final Graphics2D g, final FontMetrics fm, final LarvaTimelineSegment segment, final int railLeft, final int railY,
                final int injectLaneY, final int idleInjectLaneY, final int railWidth ) {
        final int startX = railLeft + scaleToWidth( segment.getStartMs(), timelineModel.getReplayLengthMs(), railWidth );
        final int endX = railLeft + scaleToWidth( segment.getEndMs(), timelineModel.getReplayLengthMs(), railWidth );
        final boolean marker = segment.getKind() == LarvaTimelineSegment.Kind.PREVIEW_MARKER;
        final int segmentWidth = Math.max( marker ? 4 : LarvaRailStyle.MIN_BAR_WIDTH, endX - startX );
        final SegmentVisual segmentVisual = resolveSegmentVisual( segment, railY, injectLaneY, idleInjectLaneY, marker );

        LarvaRailStyle.paintBar( g, palette, startX, segmentVisual.y, segmentWidth, segmentVisual.height, segmentVisual.arc, segmentVisual.color );

        if ( segment.getTooltipText() != null && segment.getTooltipText().length() > 0 )
            tooltipHotspotList.add( new TooltipHotspot( new Rectangle( startX, segmentVisual.y, segmentWidth, segmentVisual.height ), segment.getTooltipText() ) );

    }

    /**
     * Resolves the visual placement and color for a timeline segment.
     *
     * @param segment segment to render
     * @param railY main rail top position
     * @param injectLaneY inject lane top position
     * @param marker tells if the segment is a narrow marker
     * @return visual settings for the segment
     */
    private SegmentVisual resolveSegmentVisual( final LarvaTimelineSegment segment, final int railY, final int injectLaneY,
            final int idleInjectLaneY, final boolean marker ) {
        if ( segment != null && segment.getKind() == LarvaTimelineSegment.Kind.INJECT_WINDOW )
            return new SegmentVisual( injectLaneY + 1, Math.max( 3, INJECT_LANE_HEIGHT - 2 ), LarvaRailStyle.LANE_ARC, palette.injectWindow() );

        if ( segment != null && segment.getKind() == LarvaTimelineSegment.Kind.IDLE_INJECT_WINDOW )
            return new SegmentVisual( idleInjectLaneY + 1, Math.max( 3, IDLE_INJECT_LANE_HEIGHT - 2 ), LarvaRailStyle.LANE_ARC, palette.idleInjectWindow );

        if ( marker )
            return new SegmentVisual( railY + BAR_INSET, RAIL_HEIGHT - 2 * BAR_INSET, BAR_ARC, palette.timelineMarker );

        if ( segment != null && segment.getKind() == LarvaTimelineSegment.Kind.SATURATION_WINDOW )
            return new SegmentVisual( railY + BAR_INSET, RAIL_HEIGHT - 2 * BAR_INSET, BAR_ARC, palette.larvaWindow() );

        return new SegmentVisual( railY + BAR_INSET, RAIL_HEIGHT - 2 * BAR_INSET, BAR_ARC, palette.previewInterval );
    }

    /**
     * Draws one semantic threshold marker onto a timeline rail.
     *
     * @param g graphics context
     * @param marker marker to draw
     * @param railLeft rail left position
     * @param railY rail top position
     * @param railWidth rail width
     */
    private void drawMarker( final Graphics2D g, final LarvaTimelineMarker marker, final int railLeft, final int railY, final int idleInjectLaneY,
            final int railWidth ) {
        final int centerX = railLeft + scaleToWidth( marker.getTimeMs(), timelineModel.getReplayLengthMs(), railWidth );
        final int markerX = centerX - MARKER_WIDTH / 2;
        final boolean injectLossMarker = marker.getKind() == LarvaTimelineMarker.Kind.MISSED_INJECT_LARVA;
        final int markerY = injectLossMarker ? idleInjectLaneY - 1 : railY - 1;
        final int markerHeight = injectLossMarker ? IDLE_INJECT_LANE_HEIGHT + 2 : RAIL_HEIGHT + 2;

        LarvaRailStyle.paintMarker( g, palette, centerX, markerY, markerHeight );

        if ( marker.getTooltipText() != null && marker.getTooltipText().length() > 0 )
            tooltipHotspotList.add( new TooltipHotspot( new Rectangle( markerX - 2, markerY - 1, MARKER_WIDTH + 4, markerHeight + 2 ), marker.getTooltipText() ) );
    }

    /**
     * Draws a right-aligned label.
     *
     * @param g graphics context
     * @param fm font metrics
     * @param text text to draw
     * @param rightX right edge position
     * @param baselineY baseline y position
     */
    private void drawRightAlignedString( final Graphics2D g, final FontMetrics fm, final String text, final int rightX, final int baselineY ) {
        if ( text == null || text.length() == 0 )
            return;

        g.drawString( text, rightX - fm.stringWidth( text ), baselineY );
    }

    /**
     * Draws one small rhythm decoration without adding tooltip hotspots.
     *
     * @param g graphics context
     * @param fm font metrics
     * @param decoration decoration to draw
     * @param railLeft rail left position
     * @param railY rail top position
     * @param railWidth rail width
     */
    private void drawDecoration( final Graphics2D g, final FontMetrics fm, final LarvaTimelineDecoration decoration, final int railLeft, final int railY,
            final int railWidth ) {
        if ( decoration == null )
            return;

        final int centerX = railLeft + scaleToWidth( decoration.getTimeMs(), timelineModel.getReplayLengthMs(), railWidth );
        // the rail's row, not the dot: a label is wider than a dot
        if ( LarvaRailStyle.outsideClip( g, 0, railY, getWidth(), RAIL_HEIGHT ) )
            return;
        g.setColor( palette.hintText );

        if ( decoration.getKind() == LarvaTimelineDecoration.Kind.LARVA_DOT_COLUMN ) {
            final int dotCount = Math.max( 1, Math.min( 2, decoration.getLarvaCount() ) );
            final int firstDotY = railY + RAIL_HEIGHT / 2 - ( dotCount == 2 ? 5 : 2 );
            for ( int i = 0; i < dotCount; i++ )
                g.fillOval( centerX - RHYTHM_DOT_SIZE / 2, firstDotY + i * 6, RHYTHM_DOT_SIZE, RHYTHM_DOT_SIZE );
            return;
        }

        if ( decoration.getKind() == LarvaTimelineDecoration.Kind.ACCUMULATION_LABEL && decoration.getLabel() != null ) {
            final int textX = centerX - fm.stringWidth( decoration.getLabel() ) / 2;
            g.drawString( decoration.getLabel(), textX, railY + RAIL_HEIGHT - 3 );
        }
    }

    /**
     * Draws row decorations while thinning accumulation labels so long windows stay readable.
     *
     * @param g graphics context
     * @param fm font metrics
     * @param row row whose decorations should be drawn
     * @param railLeft rail left position
     * @param railY rail top position
     * @param railWidth rail width
     */
    private void drawDecorations( final Graphics2D g, final FontMetrics fm, final LarvaTimelineRow row, final int railLeft, final int railY,
            final int railWidth ) {
        if ( row == null || row.getDecorationList().isEmpty() )
            return;

        int lastAccumulationLabelRight = Integer.MIN_VALUE;
        for ( final LarvaTimelineDecoration decoration : row.getDecorationList() ) {
            if ( decoration == null )
                continue;

            if ( decoration.getKind() != LarvaTimelineDecoration.Kind.ACCUMULATION_LABEL ) {
                drawDecoration( g, fm, decoration, railLeft, railY, railWidth );
                continue;
            }

            final String label = decoration.getLabel();
            if ( label == null || label.length() == 0 )
                continue;

            final int centerX = railLeft + scaleToWidth( decoration.getTimeMs(), timelineModel.getReplayLengthMs(), railWidth );
            final int textWidth = fm.stringWidth( label );
            final int textX = centerX - textWidth / 2;
            if ( textX <= lastAccumulationLabelRight + px( MIN_ACCUMULATION_LABEL_GAP ) )
                continue;

            drawDecoration( g, fm, decoration, railLeft, railY, railWidth );
            lastAccumulationLabelRight = textX + textWidth;
        }
    }

    /**
     * Paints in the palette from now on and repaints (EDT only, Epic 25).
     *
     * @param palette the theme's colors
     */
    void setPalette( final LarvaPalette palette ) {
        if ( palette == this.palette )
            return;
        this.palette = palette;
        applyPaletteColors();
        repaint();
    }

    /** @return the palette the component paints with */
    LarvaPalette getPalette() {
        return palette;
    }

    /**
     * Lays the page out for the font size choice from now on and repaints (EDT only, Epic 31); the font itself is set with
     * {@link #setFont}.
     */
    void setTextScale( final LarvaTextScale text ) {
        if ( text.equals( this.text ) )
            return;
        this.text = text;
        boxStripShown = null; // the boxes grow with the text: their strip is measured again at the next paint
        applyTextScale();
        updatePreferredHeight();
        revalidate();
        repaint();
    }

    LarvaTextScale getTextScale() {
        return text;
    }

    private void applyTextScale() {
        phaseTablePainter.setTextScale( text );
        supplyRailPainter.setTextScale( text );
        axisMarkPainter.setTextScale( text );
        spendingLanePainter.setTextScale( text );
        productionLanePainter.setTextScale( text );
        resourceLanePainter.setTextScale( text );
        gapHistograms.setTextScale( text );
    }

    /** @return the 4.6 pixel size at the text scale */
    private int px( final int designPx ) {
        return text.px( designPx );
    }

    /** @return the left of every rail: the label column grows with the text */
    private int railLeft() {
        return LEFT_PAD + px( LABEL_WIDTH );
    }

    /** @return the width of every rail at the current width */
    private int railWidth() {
        return Math.max( 80, getWidth() - railLeft() - RIGHT_PAD );
    }

    /** @return the step between two hatchery rows: three label lines, never less than the rails need */
    private int rowStep() {
        return text.atLeast( ROW_STEP );
    }

    private int phaseTableHeight() {
        return phaseTablePainter.headerHeight() + phaseTablePainter.rowHeight() * PHASE_TABLE_BODY_ROW_COUNT;
    }

    private int milestoneTableHeight() {
        return phaseTablePainter.headerHeight() + phaseTablePainter.rowHeight() * LarvaMilestoneTableViewModels.BODY_ROW_COUNT;
    }

    /** Background, border and the painters' colors from the palette. */
    private void applyPaletteColors() {
        setBackground( palette.contentBackground );
        setBorder( BorderFactory.createCompoundBorder( BorderFactory.createLineBorder( palette.contentBorder ),
                BorderFactory.createEmptyBorder( 8, 8, 8, 8 ) ) );
        phaseTablePainter.setPalette( palette );
        supplyRailPainter.setPalette( palette );
        axisMarkPainter.setPalette( palette );
        spendingLanePainter.setPalette( palette );
        productionLanePainter.setPalette( palette );
        resourceLanePainter.setPalette( palette );
        gapHistograms.setPalette( palette );
    }

    /** The tooltip in the palette's colors; the look and feel's in the light theme. */
    @Override
    public JToolTip createToolTip() {
        if ( palette.tooltipBackground == null )
            return text.scaleFont( super.createToolTip() );
        final JToolTip tip = text.scaleFont( new OwnBackgroundToolTip() );
        tip.setComponent( this );
        tip.setOpaque( true );
        tip.setBackground( palette.tooltipBackground );
        tip.setForeground( palette.tooltipText );
        tip.setBorder( BorderFactory.createCompoundBorder( BorderFactory.createLineBorder( palette.contentBorder ),
                BorderFactory.createEmptyBorder( 2, 4, 2, 4 ) ) );
        return tip;
    }

    /**
     * A tooltip that paints its own background (maintainer 2026-12-17: the dark tooltips were yellow with light text): Nimbus paints a
     * tooltip's background with its painter and ignores {@code setBackground}, so this one fills its background and lets the look and
     * feel draw the text only.
     */
    @SuppressWarnings( "serial" )
    static final class OwnBackgroundToolTip extends JToolTip {

        @Override
        protected void paintComponent( final Graphics g ) {
            g.setColor( getBackground() );
            g.fillRect( 0, 0, getWidth(), getHeight() );
            if ( ui != null ) {
                final Graphics text = g.create();
                try {
                    ui.paint( text, this );
                } finally {
                    text.dispose();
                }
            }
        }
    }

    /** @return the tooltip HTML with the warning red of the palette */
    String themed( final String tooltip ) {
        if ( tooltip == null || palette.tooltipWarningHex.equals( LarvaPalette.LIGHT.tooltipWarningHex ) )
            return tooltip;
        return tooltip.replace( LarvaPalette.LIGHT.tooltipWarningHex, palette.tooltipWarningHex );
    }

    @Override
    public String getToolTipText( final MouseEvent event ) {
        if ( event == null )
            return null;
        final TooltipHotspot hotspot = hotspotAt( event.getPoint() );
        final ReadoutArea area = readoutAreaAt( event.getPoint() );
        return themed( withReadout( hotspot == null ? null : hotspot.tooltipText, area == null ? null : area.readout.at( event.getX() ) ) );
    }

    /**
     * Tooltips open above the area under the cursor (maintainer 2026-12-16): below it, the cursor hid their first lines. The tooltip keeps
     * its x while its text stays the same, so it does not follow every pixel of the mouse; near the screen's top it opens below as before.
     */
    @Override
    public Point getToolTipLocation( final MouseEvent event ) {
        final String text = getToolTipText( event );
        final Rectangle area = text == null ? null : hoverBoundsAt( event.getPoint() );
        if ( area == null ) {
            tipAnchorText = null;
            return null;
        }
        if ( !text.equals( tipAnchorText ) ) {
            final JToolTip tip = createToolTip();
            tip.setTipText( text );
            tipAnchorText = text;
            tipAnchorX = event.getX();
            tipAnchorHeight = tip.getPreferredSize().height;
        }
        final Point location = new Point( tipAnchorX, Math.min( area.y, event.getY() ) - tipAnchorHeight - TOOLTIP_GAP );
        final Point onScreen = new Point( location );
        SwingUtilities.convertPointToScreen( onScreen, this );
        final GraphicsConfiguration screen = getGraphicsConfiguration();
        if ( screen != null && onScreen.y < screen.getBounds().y )
            return null;
        return location;
    }

    /** @return the tooltip with the readout as its last line; the readout alone without a tooltip */
    static String withReadout( final String tooltip, final String readout ) {
        if ( readout == null )
            return tooltip;
        if ( tooltip == null )
            return "<html>" + readout + "</html>";
        String body = tooltip;
        if ( body.startsWith( "<html>" ) )
            body = body.substring( "<html>".length() );
        if ( body.endsWith( "</html>" ) )
            body = body.substring( 0, body.length() - "</html>".length() );
        return "<html>" + body + "<br/>" + readout + "</html>";
    }

    /** @return the topmost hotspot at the point, or null */
    private TooltipHotspot hotspotAt( final Point point ) {
        for ( int i = tooltipHotspotList.size() - 1; i >= 0; i-- ) {
            final TooltipHotspot hotspot = tooltipHotspotList.get( i );
            if ( hotspot.bounds.contains( point ) )
                return hotspot;
        }
        return null;
    }

    /** @return the readout area at the point, or null */
    private ReadoutArea readoutAreaAt( final Point point ) {
        for ( final ReadoutArea area : readoutAreaList )
            if ( area.bounds.contains( point ) )
                return area;
        return null;
    }

    /** @return the bounds of what the tooltip at the point describes: its hotspot, else its readout area; null for none */
    private Rectangle hoverBoundsAt( final Point point ) {
        final TooltipHotspot hotspot = hotspotAt( point );
        if ( hotspot != null )
            return hotspot.bounds;
        final ReadoutArea area = readoutAreaAt( point );
        return area == null ? null : area.bounds;
    }

    /**
     * Draws a time axis: 0:00 at the rail's left, the replay length at its right.
     *
     * @param g graphics context
     * @param fm font metrics
     * @param railLeft rail left position
     * @param railWidth rail width
     * @param axisY y coordinate of the axis baseline
     */
    private void drawAxis( final Graphics2D g, final FontMetrics fm, final int railLeft, final int railWidth, final int axisY ) {
        g.setColor( palette.outline );
        g.setStroke( new BasicStroke( 1f ) );
        g.drawLine( railLeft, axisY, railLeft + railWidth, axisY );
        g.drawLine( railLeft, axisY - 4, railLeft, axisY + 4 );
        g.drawLine( railLeft + railWidth, axisY - 4, railLeft + railWidth, axisY + 4 );

        final String startLabel = "0:00";
        final String endLabel = timelineModel.getReplayLengthLabel();
        g.drawString( startLabel, railLeft, axisY + px( AXIS_LABEL_BELOW ) );
        g.drawString( endLabel, railLeft + railWidth - fm.stringWidth( endLabel ), axisY + px( AXIS_LABEL_BELOW ) );
    }

    /**
     * Resolves the color used for a player header.
     *
     * @param groupLabel player name
     * @param groupColorMap available player colors
     * @return header color
     */
    private Color resolveGroupColor( final String groupLabel, final Map< String, Color > groupColorMap ) {
        if ( groupColorMap == null || groupLabel == null )
            return palette.groupText;

        final Color groupColor = groupColorMap.get( groupLabel );
        return groupColor == null ? palette.groupText : palette.playerNameColor( groupColor );
    }

    /**
     * Updates preferred height based on the number of visible rows.
     */
    private void updatePreferredHeight() {
        if ( timelineModel == null || timelineModel.getRowList().isEmpty() && timelineModel.getPlayerProductionLaneMap().isEmpty() ) {
            setPreferredSize( new Dimension( 220, 150 ) );
            return;
        }

        int groupCount = 0;
        String previousGroup = null;
        // only the players with rows get their tables and rails painted (a T/P player's come with E23-S18)
        final java.util.Set< String > paintedGroups = new java.util.HashSet<>();
        for ( final LarvaTimelineRow row : timelineModel.getRowList() ) {
            if ( row.getGroupLabel() != null && row.getGroupLabel().length() > 0 && !row.getGroupLabel().equals( previousGroup ) ) {
                groupCount++;
                previousGroup = row.getGroupLabel();
                paintedGroups.add( row.getGroupLabel() );
            }
        }

        int groupOverviewCount = 0;
        for ( final String label : timelineModel.getGroupOverviewLabelMap().values() ) {
            if ( label != null && label.length() > 0 )
                groupOverviewCount++;
        }

        int phaseTableCount = 0;
        int histogramsBelow = 0;
        for ( final Map.Entry< String, LarvaPlayerPhaseTable > table : timelineModel.getPlayerPhaseTableMap().entrySet() )
            if ( paintedGroups.contains( table.getKey() ) ) {
                phaseTableCount++;
                if ( gapHistograms.has( table.getKey() ) )
                    histogramsBelow += gapHistogramHeightBelow( table.getKey(), zergPhaseTableModel( table.getValue() ) );
            }
        int axisHeight = 0;
        for ( final String player : paintedGroups )
            axisHeight += blockAxisHeight( player, timelineModel.getPlayerPhaseTable( player ) != null );

        int milestoneTableCount = 0;
        for ( final String playerName : timelineModel.getPlayerMilestonesMap().keySet() )
            if ( paintedGroups.contains( playerName ) )
                milestoneTableCount++;

        int supplyRailHeight = 0;
        for ( final Map.Entry< String, LarvaSupplyRailModel > supplyRail : timelineModel.getPlayerSupplyRailMap().entrySet() )
            if ( paintedGroups.contains( supplyRail.getKey() ) )
                supplyRailHeight += LarvaSupplyRailPainter.heightOf( supplyRail.getValue(), text );
        for ( final Map.Entry< String, LarvaSpendingLaneModel > spendingLane : timelineModel.getPlayerSpendingLaneMap().entrySet() )
            if ( paintedGroups.contains( spendingLane.getKey() ) )
                supplyRailHeight += LarvaSpendingLanePainter.heightOf( spendingLane.getValue(), text );
        for ( final LarvaProductionLaneModel production : timelineModel.getPlayerProductionLaneMap().values() )
            supplyRailHeight += productionSectionHeight( production );
        for ( final Map.Entry< String, LarvaProductionLaneModel > research : timelineModel.getPlayerResearchLaneMap().entrySet() )
            if ( paintedGroups.contains( research.getKey() ) )
                supplyRailHeight += zergResearchHeight( research.getValue() );
        for ( final Map.Entry< String, LarvaResourceLanesModel > lanes : timelineModel.getPlayerResourceLanesMap().entrySet() )
            if ( paintedGroups.contains( lanes.getKey() ) ) // a T/P player's lanes are counted in productionSectionHeight
                supplyRailHeight += LarvaResourceLanePainter.heightOf( lanes.getValue(), text );

        final int preferredHeight = FRAME_HEIGHT + px( FIRST_BASELINE_OFFSET ) - FIRST_BASELINE_OFFSET + axisHeight + supplyRailHeight
                + timelineModel.getRowList().size() * rowStep() + Math.max( 0, groupCount - 1 ) * px( GROUP_GAP )
                + groupCount * ( px( 14 ) + px( PLAYER_NAME_EXTRA ) ) + groupOverviewCount * px( 14 )
                + phaseTableCount * ( phaseTableHeight() + px( PHASE_TABLE_GAP ) ) + histogramsBelow
                + milestoneTableCount * ( px( PHASE_TABLE_TOP_GAP ) + milestoneTableHeight() + px( TEXT_BASELINE_BELOW_TABLE ) ) + px( 18 );
        setPreferredSize( new Dimension( 220, preferredHeight ) );
    }

    /** @return the height of a player block's time axis with its mark rows, see {@link #paintBlockAxis} */
    private int blockAxisHeight( final String player, final boolean afterTable ) {
        return px( BLOCK_AXIS_HEIGHT ) + ( afterTable ? 0 : px( BLOCK_AXIS_NO_TABLE_PAD ) ) + axisMarkPainter.extraHeight( getFontMetrics( getFont() ),
                LarvaAxisMarks.of( timelineModel, player ), railLeft(), railWidth(), timelineModel.getReplayLengthMs(),
                timelineModel.getReplayLengthLabel() );
    }

    /** @return the height a T/P player's section takes below the Zerg rows, as {@link #paintTerranProtossSection} paints it */
    int productionSectionHeight( final LarvaProductionLaneModel production ) {
        int height = px( GROUP_GAP ) + px( PLAYER_NAME_EXTRA ) + px( 14 );
        if ( production.milestoneTable != null )
            height += px( PHASE_TABLE_TOP_GAP ) + phaseTablePainter.tableHeight( production.milestoneTable ) + px( TEXT_BASELINE_BELOW_TABLE );
        if ( production.overview != null )
            height += px( 14 );
        if ( production.phaseTable != null )
            height += px( PHASE_TABLE_TOP_GAP ) + phaseTablePainter.tableHeight( production.phaseTable ) + px( PHASE_TABLE_GAP )
                    + gapHistogramHeightBelow( production.playerName, production.phaseTable );
        if ( timelineModel != null )
            height += LarvaResourceLanePainter.heightOf( timelineModel.getPlayerResourceLanes( production.playerName ), text );
        height += blockAxisHeight( production.playerName, production.phaseTable != null );
        final LarvaSupplyRailModel supplyRail = timelineModel == null ? null : timelineModel.getPlayerSupplyRail( production.playerName );
        if ( supplyRail != null )
            height += LarvaSupplyRailPainter.heightOf( supplyRail, text );
        return height + PRODUCTION_SECTION_TOP + LarvaProductionLanePainter.heightOf( production, groupAccordion, text ) + px( 14 );
    }

    /**
     * Scales a replay time to the width of the preview rail.
     *
     * @param value time value to scale
     * @param maxValue total replay length
     * @param width target width
     * @return scaled x offset
     */
    private int scaleToWidth( final long value, final long maxValue, final int width ) {
        if ( maxValue <= 0L )
            return 0;
        return (int) ( ( value * width ) / maxValue );
    }

    /** A rail's readout area. */
    private static final class ReadoutArea {

        private final Rectangle bounds;

        private final LarvaProductionLanePainter.MouseReadout readout;

        private ReadoutArea( final Rectangle bounds, final LarvaProductionLanePainter.MouseReadout readout ) {
            this.bounds = bounds;
            this.readout = readout;
        }
    }

    /** Tooltip hotspot used for hit-testing. */
    private static class TooltipHotspot {

        /** Hoverable bounds. */
        private final Rectangle bounds;

        /** Tooltip text associated with the bounds. */
        private final String tooltipText;

        /**
         * Creates a new tooltip hotspot.
         *
         * @param bounds hoverable bounds
         * @param tooltipText tooltip text
         */
        private TooltipHotspot( final Rectangle bounds, final String tooltipText ) {
            this.bounds = bounds;
            this.tooltipText = tooltipText;
        }

    }

    /** Resolved visual settings for one timeline segment. */
    private static class SegmentVisual {

        /** Top y position. */
        private final int y;

        /** Segment height. */
        private final int height;

        /** Rounded-corner arc size. */
        private final int arc;

        /** Fill color. */
        private final Color color;

        /**
         * Creates a new visual descriptor.
         *
         * @param y top y position
         * @param height segment height
         * @param arc rounded-corner arc size
         * @param color fill color
         */
        private SegmentVisual( final int y, final int height, final int arc, final Color color ) {
            this.y = y;
            this.height = height;
            this.arc = arc;
            this.color = color;
        }

    }

}