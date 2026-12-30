package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.awt.GraphicsEnvironment;
import java.util.ArrayList;
import java.util.List;

import org.junit.Assume;
import org.junit.Before;
import org.junit.Test;

/** The league and tier boxes (Epic 27, S14): a choice is complete with a league and, where it has tiers, a tier. */
public class LarvaLeaguePickerTest {

    private LarvaLeaguePicker picker;

    private final List< LarvaLeagueTier > heard = new ArrayList<>();

    @Before
    public void setUp() {
        Assume.assumeFalse( GraphicsEnvironment.isHeadless() );
        picker = new LarvaLeaguePicker( null );
        picker.addListener( new LarvaLeaguePicker.Listener() {
            @Override
            public void leagueChosen( final LarvaLeagueTier tier ) {
                heard.add( tier );
            }
        } );
    }

    @Test
    public void nothingIsChosenAtFirst() {
        assertNull( picker.getChoice() );
        assertEquals( -1, picker.getLeagueBox().getSelectedIndex() );
        assertFalse( picker.getTierBox().isEnabled() );
        assertEquals( LarvaLeague.values().length, picker.getLeagueBox().getItemCount() );
    }

    @Test
    public void aTieredLeagueWaitsForItsTier() {
        picker.getLeagueBox().setSelectedItem( LarvaLeague.GOLD );
        assertNull( picker.getChoice() );
        assertTrue( picker.getTierBox().isEnabled() );
        picker.getTierBox().setSelectedItem( Integer.valueOf( 2 ) );
        assertEquals( LarvaLeagueTier.of( LarvaLeague.GOLD, 2 ), picker.getChoice() );
        picker.getLeagueBox().setSelectedItem( LarvaLeague.DIAMOND ); // the tier stays
        assertEquals( LarvaLeagueTier.of( LarvaLeague.DIAMOND, 2 ), picker.getChoice() );
        assertEquals( "[null, Gold 2, Diamond 2]", heard.toString() );
    }

    @Test
    public void gmAndProTakeNoTier() {
        picker.getLeagueBox().setSelectedItem( LarvaLeague.GRANDMASTER );
        assertEquals( LarvaLeagueTier.of( LarvaLeague.GRANDMASTER, 0 ), picker.getChoice() );
        assertFalse( picker.getTierBox().isEnabled() );
        picker.getLeagueBox().setSelectedItem( LarvaLeague.PRO );
        assertEquals( "pro", picker.getChoice().toString() );
    }

    @Test
    public void setChoiceMovesTheBoxesQuietly() {
        picker.setChoice( LarvaLeagueTier.of( LarvaLeague.MASTER, 3 ) );
        assertEquals( LarvaLeague.MASTER, picker.getLeagueBox().getSelectedItem() );
        assertEquals( Integer.valueOf( 3 ), picker.getTierBox().getSelectedItem() );
        assertTrue( picker.getTierBox().isEnabled() );
        picker.setChoice( LarvaLeagueTier.of( LarvaLeague.PRO, 0 ) );
        assertFalse( picker.getTierBox().isEnabled() );
        picker.setChoice( null );
        assertNull( picker.getChoice() );
        assertTrue( heard.isEmpty() );
    }
}
