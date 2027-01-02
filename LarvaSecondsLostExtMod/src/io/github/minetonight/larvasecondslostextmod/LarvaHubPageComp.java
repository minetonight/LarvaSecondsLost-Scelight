package io.github.minetonight.larvasecondslostextmod;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.Box;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JToggleButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;

/**
 * Content of the "Larva" hub (epic 23, 3.9; E23-S21): "Open Replay..." and "Analyze Latest Replay", then the collapsible
 * "Multi replay analysis" section with the target race checkboxes, the game kind filter, the tip icon and the button.
 *
 * <pre>
 * [ Open Replay... ]
 * [ Analyze Latest Replay ]
 * ▸ Multi replay analysis
 *      Target race(s):  [x] Zerg  [ ] Terran  [ ] Protoss
 *      Filter:          (•) Ladder  ( ) Customs  ( ) Mixed
 *      (?) [ Multi Analyze Replays... ]
 * ▾ Player's league                      (▸ Player's league: Platinum 2 once set)
 *      Ranks the games without an MMR ...
 *      League: [icon Platinum v] tier [2 v]
 *
 * [x] Dark theme
 * Font size: [12 v]
 * </pre>
 *
 * <p>Deliberately passive (AC-1.4): no page-selected or hierarchy listener, so showing the hub never starts an analysis. The
 * controls and the section state are not persisted (OQ-21, OQ-22); they live in this instance, which Scelight caches, so they survive
 * navigation and reset on restart. The player's league (Epic 27, S14) is kept ({@link LarvaHubLeague}): its section is expanded while
 * it is empty and collapses once a league and tier are chosen. At most two races can be checked (the third box is disabled while two are) and the last checked
 * box cannot be unchecked (it is disabled while it is the only one).</p>
 *
 * <p>Must be created and used on the EDT. Icons are passed in as components so the class is testable without Scelight.</p>
 */
@SuppressWarnings( "serial" )
final class LarvaHubPageComp extends JPanel {

    static final String OPEN_REPLAY_LABEL = "Open Replay...";
    static final String ANALYZE_LATEST_LABEL = "Analyze Latest Replay";
    static final String MULTI_ANALYSIS_LABEL = "Multi Analyze Replays...";
    static final String MULTI_SECTION_LABEL = "Multi replay analysis";
    static final String RACES_LABEL = "Target race(s):";
    static final String FILTER_LABEL = "Filter:";
    static final String DARK_THEME_LABEL = "Dark theme";
    static final String FONT_SIZE_LABEL = "Font size:";
    static final String LEAGUE_SECTION_LABEL = "Player's league";
    static final String LEAGUE_HINT = "Ranks the games without an MMR (customs, vs AI, tournaments) at this league.";

    /** The section toggle's marks, as the T/P production groups' (▸ collapsed, ▾ expanded). */
    static final String COLLAPSED_MARK = "▸ ";
    static final String EXPANDED_MARK = "▾ ";

    /** FR-1 tip text; must match {@code help/larva-multi-tip.html}. */
    static final String MULTI_TIP_TEXT = "Select multiple replays to get aggregated stats for the most common players of the target races across "
            + "them: Zerg, Terran and Protoss in any 1v1 matchup. The filter picks ladder games, all "
            + "other games, both, or archon games, which are averaged per team.";

    /** The race checkboxes, in display order. */
    static final LarvaRace[] TARGET_RACES = { LarvaRace.ZERG, LarvaRace.TERRAN, LarvaRace.PROTOSS };

    private static final int BUTTON_GAP = 10;
    private static final int SECTION_INDENT = 18;

    /** Space between two race boxes or two filter radios. */
    private static final int OPTION_GAP = 14;
    private static final int PAGE_PADDING = 12;

    private final LarvaHubActions actions;
    private final JComponent tipIcon;
    private final JButton openButton = new JButton( OPEN_REPLAY_LABEL );
    private final JButton latestButton = new JButton( ANALYZE_LATEST_LABEL );
    private final JButton multiButton = new JButton( MULTI_ANALYSIS_LABEL );
    private final JButton sectionToggle = new JButton( COLLAPSED_MARK + MULTI_SECTION_LABEL );
    private final JPanel section = new JPanel( new GridBagLayout() );
    private final Map< LarvaRace, JCheckBox > raceBoxes = new EnumMap<>( LarvaRace.class );
    private final Map< LarvaGameKindFilter, JRadioButton > filterRadios = new EnumMap<>( LarvaGameKindFilter.class );

    /** Epic 25: the theme switch of all Larva pages; {@code null} without a theme manager (tests). */
    private final JCheckBox themeBox;

    private final LarvaThemeManager themeManager;

    /** Epic 31: the font size of the replay and multi pages, under the theme switch; {@code null} without a theme manager. */
    private final JComboBox< Integer > fontSizeBox;

    /** Epic 31: "Font size:" left of the dropdown; its font is Scelight's, which the dropdown offers as its default. */
    private final JLabel fontSizeLabel = new JLabel( FONT_SIZE_LABEL );

    /** Mirror of the controls so non-EDT readers (dev commands, the module) get a safe value. */
    private volatile LarvaMultiAnalysisOptions options = LarvaMultiAnalysisOptions.DEFAULT;

    private boolean expanded;

    /** Epic 27, S14: the player's league, for the games without an MMR. */
    private final JButton leagueToggle = new JButton();
    private final JPanel leagueSection = new JPanel( new GridBagLayout() );
    private final LarvaLeaguePicker leaguePicker;
    private boolean leagueExpanded;

    /** The hub's league this section last showed: a change from none to one collapses it. */
    private LarvaLeagueTier leagueShown;

    /**
     * @param actions the actions behind the buttons
     * @param tipIcon the "?" tip icon shown left of the multi analysis button
     * @param helpIcon the module help icon shown in the top-right corner; may be <code>null</code> (tests)
     */
    LarvaHubPageComp( final LarvaHubActions actions, final JComponent tipIcon, final JComponent helpIcon ) {
        this( actions, tipIcon, helpIcon, null, null );
    }

    /**
     * @param actions the actions behind the buttons
     * @param tipIcon the "?" tip icon shown left of the multi analysis button
     * @param helpIcon the module help icon shown in the top-right corner; may be <code>null</code> (tests)
     * @param footer the online update row (E18-S09) shown at the bottom; may be <code>null</code>
     */
    LarvaHubPageComp( final LarvaHubActions actions, final JComponent tipIcon, final JComponent helpIcon, final JComponent footer ) {
        this( actions, tipIcon, helpIcon, footer, null );
    }

    /**
     * @param actions the actions behind the buttons
     * @param tipIcon the "?" tip icon shown left of the multi analysis button
     * @param helpIcon the module help icon shown in the top-right corner; may be <code>null</code> (tests)
     * @param footer the online update row (E18-S09) shown at the bottom; may be <code>null</code>
     * @param themeManager the theme of the Larva pages (Epic 25); <code>null</code>: no "Dark theme" switch
     */
    LarvaHubPageComp( final LarvaHubActions actions, final JComponent tipIcon, final JComponent helpIcon, final JComponent footer,
            final LarvaThemeManager themeManager ) {
        this( actions, tipIcon, helpIcon, footer, themeManager, null );
    }

    /**
     * @param leagueIcons Scelight's league icons for the player's league (Epic 27, S14); <code>null</code>: league names only
     * @see #LarvaHubPageComp(LarvaHubActions, JComponent, JComponent, JComponent, LarvaThemeManager)
     */
    LarvaHubPageComp( final LarvaHubActions actions, final JComponent tipIcon, final JComponent helpIcon, final JComponent footer,
            final LarvaThemeManager themeManager, final LarvaLeaguePicker.Icons leagueIcons ) {
        super( new BorderLayout() );
        this.leaguePicker = new LarvaLeaguePicker( leagueIcons );
        this.actions = actions;
        this.tipIcon = tipIcon;
        this.themeManager = themeManager;
        this.themeBox = themeManager == null ? null : new JCheckBox( DARK_THEME_LABEL, themeManager.getTheme() == LarvaTheme.DARK );
        this.fontSizeBox = themeManager == null ? null : createFontSizeBox( themeManager, scelightFontSize() );
        setBorder( BorderFactory.createEmptyBorder( PAGE_PADDING, PAGE_PADDING, PAGE_PADDING, PAGE_PADDING ) );
        createControls();
        wireListeners();
        equalizeButtonWidths();
        buildSection();
        buildLeagueSection();
        if ( helpIcon != null ) {
            final JPanel header = new JPanel( new BorderLayout() );
            header.add( helpIcon, BorderLayout.EAST );
            add( header, BorderLayout.NORTH );
        }
        add( buildCenteredStack(), BorderLayout.CENTER );
        if ( footer != null )
            add( footer, BorderLayout.SOUTH );
        setExpanded( false );
        leagueShown = LarvaHubLeague.get();
        leaguePicker.setChoice( leagueShown );
        setLeagueExpanded( LarvaHubLeague.get() == null );
        updateRaceBoxes();
    }

    private void createControls() {
        for ( final LarvaRace race : TARGET_RACES ) {
            final JCheckBox box = new JCheckBox( race.getDisplayName() );
            box.setModel( new KeepOneCheckedModel() );
            box.setSelected( race == LarvaRace.ZERG );
            raceBoxes.put( race, box );
        }
        final ButtonGroup group = new ButtonGroup();
        for ( final LarvaGameKindFilter filter : LarvaGameKindFilter.values() ) {
            final JRadioButton radio = new JRadioButton( filter.getLabel(), filter == LarvaGameKindFilter.LADDER );
            group.add( radio );
            filterRadios.put( filter, radio );
        }
        styleToggle( sectionToggle );
        styleToggle( leagueToggle );
    }

    /** A section toggle: a bold flat text with a hand cursor. */
    private static void styleToggle( final JButton toggle ) {
        toggle.setBorderPainted( false );
        toggle.setContentAreaFilled( false );
        toggle.setFocusPainted( false );
        toggle.setMargin( new Insets( 0, 0, 0, 0 ) );
        toggle.setCursor( Cursor.getPredefinedCursor( Cursor.HAND_CURSOR ) );
        toggle.setFont( LarvaFonts.bold( toggle.getFont() ) );
    }

    private void wireListeners() {
        openButton.addActionListener( new ActionListener() {
            @Override
            public void actionPerformed( final ActionEvent e ) {
                actions.openReplay( LarvaHubPageComp.this );
            }
        } );
        latestButton.addActionListener( new ActionListener() {
            @Override
            public void actionPerformed( final ActionEvent e ) {
                actions.analyzeLatestReplay();
            }
        } );
        multiButton.addActionListener( new ActionListener() {
            @Override
            public void actionPerformed( final ActionEvent e ) {
                actions.startMultiAnalysis( LarvaHubPageComp.this, options );
            }
        } );
        sectionToggle.addActionListener( new ActionListener() {
            @Override
            public void actionPerformed( final ActionEvent e ) {
                setExpanded( !expanded );
            }
        } );
        final ItemListener changed = new ItemListener() {
            @Override
            public void itemStateChanged( final ItemEvent e ) {
                updateRaceBoxes();
            }
        };
        for ( final JCheckBox box : raceBoxes.values() )
            box.addItemListener( changed );
        for ( final JRadioButton radio : filterRadios.values() )
            radio.addItemListener( changed );
        if ( themeBox != null )
            wireThemeBox();
        if ( fontSizeBox != null )
            wireFontSizeBox();
        wireLeague();
    }

    /**
     * Epic 27, S14: a complete choice sets the hub's league. The first league set (here or by a dev command) collapses the section, an
     * emptied one opens it; a league set elsewhere moves the boxes. The hub lives as long as Scelight runs, so its listener is never removed.
     */
    private void wireLeague() {
        leagueToggle.addActionListener( new ActionListener() {
            @Override
            public void actionPerformed( final ActionEvent e ) {
                setLeagueExpanded( !leagueExpanded );
            }
        } );
        leaguePicker.addListener( new LarvaLeaguePicker.Listener() {
            @Override
            public void leagueChosen( final LarvaLeagueTier tier ) {
                if ( tier != null ) // null: the league without its tier yet; the stored setting stays
                    LarvaHubLeague.set( tier );
            }
        } );
        LarvaHubLeague.addListener( new LarvaHubLeague.Listener() {
            @Override
            public void hubLeagueChanged( final LarvaLeagueTier tier ) {
                if ( tier == null ? leaguePicker.getChoice() != null : !tier.equals( leaguePicker.getChoice() ) )
                    leaguePicker.setChoice( tier );
                final boolean first = leagueShown == null;
                leagueShown = tier;
                if ( tier == null || first )
                    setLeagueExpanded( tier == null ); // emptied: open; first set: collapse
                else
                    updateLeagueToggle(); // a change keeps the section as it is
            }
        } );
    }

    /** @return Scelight's font size, the dropdown's default (Epic 31) */
    int scelightFontSize() {
        return fontSizeLabel.getFont().getSize();
    }

    private static JComboBox< Integer > createFontSizeBox( final LarvaThemeManager manager, final int scelightSize ) {
        final JComboBox< Integer > box = new JComboBox<>( LarvaFontSizes.options( scelightSize ).toArray( new Integer[ 0 ] ) );
        box.setSelectedItem( LarvaFontSizes.effective( manager.getFontSize(), scelightSize ) );
        box.setMaximumRowCount( box.getItemCount() );
        return box;
    }

    /**
     * The dropdown sets the font size of the replay and multi pages (Epic 31); Scelight's size is stored as the default. A size set
     * elsewhere (dev command) moves the dropdown. The hub lives as long as Scelight runs, so its listener is never removed.
     */
    private void wireFontSizeBox() {
        fontSizeBox.addItemListener( new ItemListener() {
            @Override
            public void itemStateChanged( final ItemEvent e ) {
                if ( e.getStateChange() != ItemEvent.SELECTED )
                    return;
                final int size = (Integer) e.getItem();
                themeManager.setFontSize( size == scelightFontSize() ? LarvaFontSizes.DEFAULT : size );
            }
        } );
        themeManager.addFontSizeListener( new LarvaThemeManager.FontSizeListener() {
            @Override
            public void fontSizeChanged( final int size ) {
                final Integer shown = LarvaFontSizes.effective( size, scelightFontSize() );
                if ( !shown.equals( fontSizeBox.getSelectedItem() ) )
                    fontSizeBox.setSelectedItem( shown );
            }
        } );
    }

    /**
     * The switch sets the theme of every Larva page; a theme set elsewhere (dev command) moves the switch. The hub lives as long as
     * Scelight runs, so its listener is never removed.
     */
    private void wireThemeBox() {
        themeBox.addItemListener( new ItemListener() {
            @Override
            public void itemStateChanged( final ItemEvent e ) {
                themeManager.setTheme( themeBox.isSelected() ? LarvaTheme.DARK : LarvaTheme.LIGHT );
            }
        } );
        themeManager.addListener( new LarvaThemeManager.Listener() {
            @Override
            public void themeChanged( final LarvaPalette palette ) {
                final boolean dark = themeManager.getTheme() == LarvaTheme.DARK;
                if ( themeBox.isSelected() != dark )
                    themeBox.setSelected( dark );
            }
        } );
    }

    /**
     * A race box's model that refuses to uncheck the last checked race (maintainer 2026-12-16: a disabled last box read as forbidden). The
     * click on it is ignored, so the box stays checked and enabled; the analysis needs one race.
     */
    private final class KeepOneCheckedModel extends JToggleButton.ToggleButtonModel {

        private static final long serialVersionUID = 1L;

        @Override
        public void setSelected( final boolean selected ) {
            if ( !selected && isSelected() && checkedCount() == 1 )
                return;
            super.setSelected( selected );
        }

    }

    private int checkedCount() {
        int count = 0;
        for ( final JCheckBox box : raceBoxes.values() )
            if ( box.isSelected() )
                count++;
        return count;
    }

    /**
     * The checkbox rules and the options mirror: the third box (with two checked) is disabled; the last checked box stays enabled, and
     * unchecking it is refused ({@link KeepOneCheckedModel}).
     */
    private void updateRaceBoxes() {
        final Set< LarvaRace > checked = EnumSet.noneOf( LarvaRace.class );
        for ( final Map.Entry< LarvaRace, JCheckBox > entry : raceBoxes.entrySet() )
            if ( entry.getValue().isSelected() )
                checked.add( entry.getKey() );
        for ( final JCheckBox box : raceBoxes.values() )
            box.setEnabled( box.isSelected() || checked.size() < LarvaMultiAnalysisOptions.MAX_RACES );
        if ( !checked.isEmpty() && checked.size() <= LarvaMultiAnalysisOptions.MAX_RACES )
            options = new LarvaMultiAnalysisOptions( checked, selectedFilter() );
    }

    private LarvaGameKindFilter selectedFilter() {
        for ( final Map.Entry< LarvaGameKindFilter, JRadioButton > entry : filterRadios.entrySet() )
            if ( entry.getValue().isSelected() )
                return entry.getKey();
        return LarvaGameKindFilter.LADDER;
    }

    /** One preferred width (the widest label) for all three buttons. */
    private void equalizeButtonWidths() {
        int width = 0;
        for ( final JButton b : new JButton[] { openButton, latestButton, multiButton } )
            width = Math.max( width, b.getPreferredSize().width );
        for ( final JButton b : new JButton[] { openButton, latestButton, multiButton } )
            b.setPreferredSize( new Dimension( width, b.getPreferredSize().height ) );
    }

    /**
     * The section body: the races row and the filter row, their options in columns (Zerg over Ladder, Terran over Customs, Protoss over
     * Mixed), then the tip icon and the button.
     */
    private void buildSection() {
        section.setOpaque( false );
        final List< JComponent > races = new ArrayList<>();
        for ( final LarvaRace race : TARGET_RACES )
            races.add( raceBoxes.get( race ) );
        final List< JComponent > filters = new ArrayList<>();
        for ( final LarvaGameKindFilter filter : LarvaGameKindFilter.values() )
            filters.add( filterRadios.get( filter ) );
        final JPanel button = new JPanel( new FlowLayout( FlowLayout.LEFT, 0, 0 ) );
        button.setOpaque( false );
        button.add( tipIcon );
        button.add( javax.swing.Box.createHorizontalStrut( BUTTON_GAP ) );
        button.add( multiButton );
        addSectionRow( 0, new JLabel( RACES_LABEL ), races );
        addSectionRow( 1, new JLabel( FILTER_LABEL ), filters );
        final GridBagConstraints c = constraints( 0, 2, new Insets( BUTTON_GAP / 2, SECTION_INDENT, 0, 0 ) );
        c.gridwidth = GridBagConstraints.REMAINDER;
        c.anchor = GridBagConstraints.WEST;
        section.add( button, c );
    }

    /** Epic 27, S14: the hint, then the league and tier boxes, indented as the multi analysis section. */
    private void buildLeagueSection() {
        leagueSection.setOpaque( false );
        final GridBagConstraints hint = constraints( 0, 0, new Insets( 2, SECTION_INDENT, 2, 0 ) );
        hint.anchor = GridBagConstraints.WEST;
        leagueSection.add( new JLabel( LEAGUE_HINT ), hint );
        final GridBagConstraints picker = constraints( 0, 1, new Insets( 2, SECTION_INDENT, 2, 0 ) );
        picker.anchor = GridBagConstraints.WEST;
        leagueSection.add( leaguePicker, picker );
    }

    /** A label in the first column, then one option per column, {@link #OPTION_GAP} apart. */
    private void addSectionRow( final int row, final JLabel label, final List< JComponent > options ) {
        final GridBagConstraints left = constraints( 0, row, new Insets( 2, SECTION_INDENT, 2, BUTTON_GAP ) );
        left.anchor = GridBagConstraints.WEST;
        section.add( label, left );
        for ( int i = 0; i < options.size(); i++ ) {
            final GridBagConstraints c = constraints( 1 + i, row, new Insets( 2, 0, 2, i + 1 < options.size() ? OPTION_GAP : 0 ) );
            c.anchor = GridBagConstraints.WEST;
            section.add( options.get( i ), c );
        }
    }

    /** The two buttons centered, the section toggle and body below them, left-aligned with the buttons. */
    private JComponent buildCenteredStack() {
        final JPanel stack = new JPanel( new GridBagLayout() );
        final Insets rowInsets = new Insets( BUTTON_GAP / 2, 0, BUTTON_GAP / 2, 0 );
        stack.add( openButton, constraints( 0, 0, rowInsets ) );
        stack.add( latestButton, constraints( 0, 1, rowInsets ) );
        final GridBagConstraints toggle = constraints( 0, 2, new Insets( BUTTON_GAP, 0, 0, 0 ) );
        toggle.anchor = GridBagConstraints.WEST;
        stack.add( sectionToggle, toggle );
        final GridBagConstraints body = constraints( 0, 3, new Insets( 0, 0, 0, 0 ) );
        body.anchor = GridBagConstraints.WEST;
        stack.add( section, body );
        final GridBagConstraints leagueToggleAt = constraints( 0, 4, new Insets( BUTTON_GAP, 0, 0, 0 ) );
        leagueToggleAt.anchor = GridBagConstraints.WEST;
        stack.add( leagueToggle, leagueToggleAt );
        final GridBagConstraints leagueBody = constraints( 0, 5, new Insets( 0, 0, 0, 0 ) );
        leagueBody.anchor = GridBagConstraints.WEST;
        stack.add( leagueSection, leagueBody );
        if ( themeBox != null ) {
            final GridBagConstraints theme = constraints( 0, 6, new Insets( BUTTON_GAP * 2, 0, 0, 0 ) );
            theme.anchor = GridBagConstraints.WEST;
            stack.add( themeBox, theme );
        }
        if ( fontSizeBox != null ) {
            final JPanel row = new JPanel( new FlowLayout( FlowLayout.LEFT, 0, 0 ) );
            row.add( fontSizeLabel );
            row.add( Box.createHorizontalStrut( OPTION_GAP / 2 ) );
            row.add( fontSizeBox );
            final GridBagConstraints size = constraints( 0, 7, new Insets( BUTTON_GAP / 2, 0, 0, 0 ) );
            size.anchor = GridBagConstraints.WEST;
            stack.add( row, size );
        }

        // GridBagLayout with no weights centers the whole block in the outer panel.
        final JPanel outer = new JPanel( new GridBagLayout() );
        outer.add( stack );
        return outer;
    }

    private static GridBagConstraints constraints( final int column, final int row, final Insets insets ) {
        final GridBagConstraints c = new GridBagConstraints();
        c.gridx = column;
        c.gridy = row;
        c.insets = insets;
        c.fill = GridBagConstraints.NONE;
        return c;
    }

    /** Collapses or expands the multi analysis section, as a click on its toggle (EDT). */
    void setExpanded( final boolean value ) {
        expanded = value;
        section.setVisible( value );
        sectionToggle.setText( ( value ? EXPANDED_MARK : COLLAPSED_MARK ) + MULTI_SECTION_LABEL );
        revalidate();
        repaint();
    }

    boolean isExpanded() {
        return expanded;
    }

    /** Collapses or expands the player's league section, as a click on its toggle (EDT, Epic 27, S14). */
    void setLeagueExpanded( final boolean value ) {
        leagueExpanded = value;
        leagueSection.setVisible( value );
        updateLeagueToggle();
        revalidate();
        repaint();
    }

    /** {@code ▾ Player's league} expanded, {@code ▸ Player's league: Platinum 2} collapsed with a league set. */
    private void updateLeagueToggle() {
        final LarvaLeagueTier tier = LarvaHubLeague.get();
        leagueToggle.setText( leagueExpanded || tier == null ? ( leagueExpanded ? EXPANDED_MARK : COLLAPSED_MARK ) + LEAGUE_SECTION_LABEL
                : COLLAPSED_MARK + LEAGUE_SECTION_LABEL + ": " + tier );
    }

    boolean isLeagueExpanded() {
        return leagueExpanded;
    }

    JButton getLeagueToggle() {
        return leagueToggle;
    }

    LarvaLeaguePicker getLeaguePicker() {
        return leaguePicker;
    }

    /** @return the options the button passes now (any thread) */
    LarvaMultiAnalysisOptions getOptions() {
        return options;
    }

    /**
     * Sets the race checkboxes as user clicks would (EDT), checking the new races first so the "never none" rule holds.
     *
     * @param races one or two target races
     */
    void setRaces( final Set< LarvaRace > races ) {
        if ( races == null || races.isEmpty() || races.size() > LarvaMultiAnalysisOptions.MAX_RACES )
            throw new IllegalArgumentException( "One or two target races are required." );
        // check first: the model refuses to uncheck the last checked box
        for ( final LarvaRace race : races )
            raceBoxes.get( race ).setSelected( true );
        for ( final LarvaRace race : TARGET_RACES )
            if ( !races.contains( race ) )
                raceBoxes.get( race ).setSelected( false );
        updateRaceBoxes();
    }

    /** Selects a filter radio as a user click would (EDT). */
    void setFilter( final LarvaGameKindFilter filter ) {
        filterRadios.get( filter ).setSelected( true );
        updateRaceBoxes();
    }

    /** @return the race checkbox (tests and dev commands) */
    JCheckBox getRaceBox( final LarvaRace race ) {
        return raceBoxes.get( race );
    }

    JRadioButton getFilterRadio( final LarvaGameKindFilter filter ) {
        return filterRadios.get( filter );
    }

    /** @return the "Dark theme" switch; <code>null</code> without a theme manager */
    JCheckBox getThemeBox() {
        return themeBox;
    }

    /** @return the "Font size" dropdown (Epic 31); <code>null</code> without a theme manager */
    JComboBox< Integer > getFontSizeBox() {
        return fontSizeBox;
    }

    JButton getSectionToggle() {
        return sectionToggle;
    }

    /** @return the labels of the three action buttons, top to bottom */
    String[] getButtonLabels() {
        return new String[] { openButton.getText(), latestButton.getText(), multiButton.getText() };
    }

    JButton getOpenButton() {
        return openButton;
    }

    JButton getLatestButton() {
        return latestButton;
    }

    JButton getMultiButton() {
        return multiButton;
    }

    /** @return the tip icon component */
    Component getTipIcon() {
        return tipIcon;
    }

    /** @return the tooltip of the tip icon (may be <code>null</code>) */
    String getTipToolTip() {
        return tipIcon.getToolTipText();
    }

}
