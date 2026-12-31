package io.github.minetonight.larvasecondslostextmod;

import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import javax.swing.Box;
import javax.swing.DefaultListCellRenderer;
import javax.swing.Icon;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JToolTip;

/**
 * The choice of a league and tier (Epic 27, S14 and S15): {@code League: [icon Platinum ▾] tier [2 ▾]}. Bronze to master take a tier
 * 1 to 3; GM and pro take none (the tier box is then off). Nothing is chosen until a league and, where it has tiers, a tier are picked.
 *
 * <p>The league icons are Scelight's own ({@link Icons}); without one the league's name stands alone. Must be created and used on the
 * EDT. {@link #setChoice} moves the boxes without telling the listeners.</p>
 */
@SuppressWarnings( "serial" )
final class LarvaLeaguePicker extends JPanel {

    static final String LEAGUE_LABEL = "League:";

    static final String TIER_LABEL = "tier";

    /** What the league box shows before a league is picked. */
    static final String NONE_TEXT = "choose";

    /** The icon of a league, from Scelight; null for none (pro, tests). */
    interface Icons {
        Icon of( LarvaLeague league );
    }

    /** Told about a complete choice, or null when it became incomplete (EDT). */
    interface Listener {
        void leagueChosen( LarvaLeagueTier tier );
    }

    private static final int GAP = 6;

    private boolean locked;

    private final JComboBox< LarvaLeague > leagueBox = new LarvaToolTipComboBox<>( LarvaLeague.values() );

    private final JComboBox< Integer > tierBox = new LarvaToolTipComboBox<>( new Integer[] { Integer.valueOf( 1 ), Integer.valueOf( 2 ), Integer.valueOf( 3 ) } );

    private final JLabel leagueLabel = new LarvaToolTipLabel( LEAGUE_LABEL );

    private final JLabel tierLabel = new LarvaToolTipLabel( TIER_LABEL );

    private final LarvaToolTips.Anchor tipAnchor = new LarvaToolTips.Anchor();

    private final List< Listener > listeners = new CopyOnWriteArrayList<>();

    /** True while {@link #setChoice} moves the boxes: no events. */
    private boolean quiet;

    /** @param icons the league icons; {@code null}: names only */
    LarvaLeaguePicker( final Icons icons ) {
        super( new FlowLayout( FlowLayout.LEFT, 0, 0 ) );
        setOpaque( false );
        leagueBox.setRenderer( new LeagueRenderer( icons ) );
        leagueBox.setMaximumRowCount( leagueBox.getItemCount() );
        leagueBox.setSelectedIndex( -1 );
        tierBox.setSelectedIndex( -1 );
        tierBox.setEnabled( false );
        tierBox.setPrototypeDisplayValue( Integer.valueOf( 3 ) ); // the same width with and without a tier
        add( leagueLabel );
        add( Box.createHorizontalStrut( GAP ) );
        add( leagueBox );
        add( Box.createHorizontalStrut( GAP ) );
        add( tierLabel );
        add( Box.createHorizontalStrut( GAP ) );
        add( tierBox );
        final ItemListener changed = new ItemListener() {
            @Override
            public void itemStateChanged( final ItemEvent e ) {
                if ( e.getStateChange() == ItemEvent.SELECTED )
                    boxesChanged();
            }
        };
        leagueBox.addItemListener( changed );
        tierBox.addItemListener( changed );
    }

    private void boxesChanged() {
        updateTierBox();
        if ( quiet )
            return;
        final LarvaLeagueTier choice = getChoice();
        for ( final Listener listener : listeners )
            listener.leagueChosen( choice );
    }

    private void updateTierBox() {
        final LarvaLeague league = (LarvaLeague) leagueBox.getSelectedItem();
        tierBox.setEnabled( !locked && league != null && league.isTiered() );
    }

    /** Locks the boxes (Epic 27, S18): they show a choice that cannot be changed, such as the league of the replay's MMR (EDT). */
    void setLocked( final boolean value ) {
        locked = value;
        leagueBox.setEnabled( !value );
        updateTierBox();
    }

    boolean isLocked() {
        return locked;
    }

    /** @return the league and tier chosen, or null while the choice is incomplete */
    LarvaLeagueTier getChoice() {
        final LarvaLeague league = (LarvaLeague) leagueBox.getSelectedItem();
        if ( league == null )
            return null;
        if ( !league.isTiered() )
            return LarvaLeagueTier.of( league, 0 );
        final Integer tier = (Integer) tierBox.getSelectedItem();
        return tier == null ? null : LarvaLeagueTier.of( league, tier.intValue() );
    }

    /** Shows a choice without telling the listeners; {@code null} empties both boxes (EDT). */
    void setChoice( final LarvaLeagueTier tier ) {
        quiet = true;
        try {
            if ( tier == null ) {
                leagueBox.setSelectedIndex( -1 );
                tierBox.setSelectedIndex( -1 );
            } else {
                leagueBox.setSelectedItem( tier.getLeague() );
                if ( tier.getLeague().isTiered() )
                    tierBox.setSelectedItem( Integer.valueOf( tier.getTier() ) );
                else
                    tierBox.setSelectedIndex( -1 );
            }
            updateTierBox();
        } finally {
            quiet = false;
        }
    }

    void addListener( final Listener listener ) {
        listeners.add( listener );
    }

    JComboBox< LarvaLeague > getLeagueBox() {
        return leagueBox;
    }

    JComboBox< Integer > getTierBox() {
        return tierBox;
    }

    /** A league as its icon and name; {@link #NONE_TEXT} before one is picked. */
    /** The tooltip on the whole picker, its labels and both boxes, in the page's look (Epic 34; before, only the gaps showed it). */
    @Override
    public void setToolTipText( final String text ) {
        super.setToolTipText( text );
        leagueLabel.setToolTipText( text );
        tierLabel.setToolTipText( text );
        leagueBox.setToolTipText( text );
        tierBox.setToolTipText( text );
    }

    @Override
    public JToolTip createToolTip() {
        return LarvaToolTips.createInPage( this, super.createToolTip() );
    }

    @Override
    public Point getToolTipLocation( final MouseEvent event ) {
        return tipAnchor.above( this, event, getToolTipText( event ), new Rectangle( 0, 0, getWidth(), getHeight() ) );
    }

    private static final class LeagueRenderer extends DefaultListCellRenderer {

        private final Icons icons;

        LeagueRenderer( final Icons icons ) {
            this.icons = icons;
        }

        @Override
        public Component getListCellRendererComponent( final JList< ? > list, final Object value, final int index, final boolean selected,
                final boolean focused ) {
            final JLabel label = (JLabel) super.getListCellRendererComponent( list, value, index, selected, focused );
            final LarvaLeague league = (LarvaLeague) value;
            label.setText( league == null ? NONE_TEXT : league.getText() );
            label.setIcon( league == null || icons == null ? null : icons.of( league ) );
            return label;
        }
    }
}
