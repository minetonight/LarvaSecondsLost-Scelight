package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.awt.Component;
import java.awt.GraphicsEnvironment;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Scanner;

import javax.swing.JLabel;

import org.junit.Assume;
import org.junit.Before;
import org.junit.Test;

/** The hub content (E17-S05, E23-S21): the buttons, the collapsible multi section, the race checkbox rules, the filter radios. */
public class LarvaHubPageCompTest {

    private static final class FakeActions implements LarvaHubActions {
        final List< String > calls = new ArrayList< String >();

        @Override
        public void openReplay( final Component parent ) {
            calls.add( "open" );
        }

        @Override
        public void analyzeLatestReplay() {
            calls.add( "latest" );
        }

        @Override
        public void startMultiAnalysis( final Component parent, final LarvaMultiAnalysisOptions options ) {
            calls.add( "multi:" + options );
        }
    }

    private FakeActions actions;
    private LarvaHubPageComp comp;

    @Before
    public void setUp() {
        Assume.assumeFalse( GraphicsEnvironment.isHeadless() );
        actions = new FakeActions();
        comp = new LarvaHubPageComp( actions, new JLabel( "?" ), null );
    }

    @Test
    public void startStateIsZergLadderCollapsed() {
        assertEquals( LarvaMultiAnalysisOptions.DEFAULT, comp.getOptions() );
        assertTrue( comp.getRaceBox( LarvaRace.ZERG ).isSelected() );
        assertFalse( comp.getRaceBox( LarvaRace.TERRAN ).isSelected() );
        assertFalse( comp.getRaceBox( LarvaRace.PROTOSS ).isSelected() );
        assertTrue( comp.getFilterRadio( LarvaGameKindFilter.LADDER ).isSelected() );
        assertFalse( comp.isExpanded() );
        assertEquals( LarvaHubPageComp.COLLAPSED_MARK + LarvaHubPageComp.MULTI_SECTION_LABEL, comp.getSectionToggle().getText() );
    }

    @Test
    public void toggleExpandsAndCollapsesTheSection() {
        comp.getSectionToggle().doClick( 0 );
        assertTrue( comp.isExpanded() );
        assertEquals( LarvaHubPageComp.EXPANDED_MARK + LarvaHubPageComp.MULTI_SECTION_LABEL, comp.getSectionToggle().getText() );
        assertTrue( comp.getRaceBox( LarvaRace.ZERG ).getParent().isVisible() );
        comp.getSectionToggle().doClick( 0 );
        assertFalse( comp.isExpanded() );
        // the options survive collapsing
        comp.setRaces( EnumSet.of( LarvaRace.TERRAN ) );
        comp.setExpanded( true );
        comp.setExpanded( false );
        assertEquals( EnumSet.of( LarvaRace.TERRAN ), comp.getOptions().getRaces() );
    }

    @Test
    public void theOnlyCheckedBoxStaysEnabledAndAClickLeavesItChecked() {
        // maintainer 2026-12-16: a disabled last box read as forbidden; the uncheck is refused instead
        assertTrue( comp.getRaceBox( LarvaRace.ZERG ).isEnabled() );
        assertTrue( comp.getRaceBox( LarvaRace.TERRAN ).isEnabled() );
        assertTrue( comp.getRaceBox( LarvaRace.PROTOSS ).isEnabled() );
        comp.getRaceBox( LarvaRace.ZERG ).doClick( 0 );
        assertTrue( comp.getRaceBox( LarvaRace.ZERG ).isSelected() );
        assertEquals( EnumSet.of( LarvaRace.ZERG ), comp.getOptions().getRaces() );
    }

    @Test
    public void theThirdBoxIsDisabledWhileTwoAreChecked() {
        comp.getRaceBox( LarvaRace.TERRAN ).doClick( 0 );
        assertEquals( EnumSet.of( LarvaRace.ZERG, LarvaRace.TERRAN ), comp.getOptions().getRaces() );
        assertTrue( comp.getRaceBox( LarvaRace.ZERG ).isEnabled() );
        assertTrue( comp.getRaceBox( LarvaRace.TERRAN ).isEnabled() );
        assertFalse( comp.getRaceBox( LarvaRace.PROTOSS ).isEnabled() );
        // unchecking Zerg leaves Terran alone: it cannot be unchecked, and Protoss opens again
        comp.getRaceBox( LarvaRace.ZERG ).doClick( 0 );
        assertEquals( EnumSet.of( LarvaRace.TERRAN ), comp.getOptions().getRaces() );
        assertTrue( comp.getRaceBox( LarvaRace.TERRAN ).isEnabled() );
        comp.getRaceBox( LarvaRace.TERRAN ).doClick( 0 );
        assertEquals( EnumSet.of( LarvaRace.TERRAN ), comp.getOptions().getRaces() );
        assertTrue( comp.getRaceBox( LarvaRace.ZERG ).isEnabled() );
        assertTrue( comp.getRaceBox( LarvaRace.PROTOSS ).isEnabled() );
    }

    @Test
    public void setRacesReplacesTheCheckedBoxes() {
        comp.setRaces( EnumSet.of( LarvaRace.TERRAN, LarvaRace.PROTOSS ) );
        assertEquals( EnumSet.of( LarvaRace.TERRAN, LarvaRace.PROTOSS ), comp.getOptions().getRaces() );
        assertFalse( comp.getRaceBox( LarvaRace.ZERG ).isSelected() );
        assertFalse( comp.getRaceBox( LarvaRace.ZERG ).isEnabled() );
    }

    @Test( expected = IllegalArgumentException.class )
    public void setRacesRejectsThreeRaces() {
        comp.setRaces( EnumSet.of( LarvaRace.ZERG, LarvaRace.TERRAN, LarvaRace.PROTOSS ) );
    }

    @Test
    public void filterRadiosAreExclusive() {
        comp.getFilterRadio( LarvaGameKindFilter.CUSTOMS ).doClick( 0 );
        assertEquals( LarvaGameKindFilter.CUSTOMS, comp.getOptions().getFilter() );
        assertFalse( comp.getFilterRadio( LarvaGameKindFilter.LADDER ).isSelected() );
        comp.setFilter( LarvaGameKindFilter.MIXED );
        assertEquals( LarvaGameKindFilter.MIXED, comp.getOptions().getFilter() );
        assertFalse( comp.getFilterRadio( LarvaGameKindFilter.CUSTOMS ).isSelected() );
    }

    @Test
    public void buttonsHaveSpecLabelsInOrder() {
        assertEquals( "Open Replay...", comp.getButtonLabels()[0] );
        assertEquals( "Analyze Latest Replay", comp.getButtonLabels()[1] );
        assertEquals( "Multi Analyze Replays...", comp.getButtonLabels()[2] );
    }

    @Test
    public void buttonsInvokeMatchingActions() {
        comp.getOpenButton().doClick( 0 );
        comp.getLatestButton().doClick( 0 );
        comp.getMultiButton().doClick( 0 );
        assertEquals( "[open, latest, multi:races=zerg filter=ladder]", actions.calls.toString() );
    }

    @Test
    public void theButtonPassesTheChosenOptions() {
        comp.getRaceBox( LarvaRace.PROTOSS ).doClick( 0 );
        comp.getFilterRadio( LarvaGameKindFilter.MIXED ).doClick( 0 );
        comp.getMultiButton().doClick( 0 );
        assertEquals( "[multi:races=zerg,protoss filter=mixed]", actions.calls.toString() );
    }

    @Test
    public void allButtonsShareOnePreferredWidth() {
        final int w = comp.getOpenButton().getPreferredSize().width;
        assertEquals( w, comp.getLatestButton().getPreferredSize().width );
        assertEquals( w, comp.getMultiButton().getPreferredSize().width );
    }

    @Test
    public void tipResourceContainsTipText() throws Exception {
        final InputStream in = LarvaHubPageComp.class.getResourceAsStream( "help/larva-multi-tip.html" );
        assertTrue( "tip resource missing", in != null );
        final String html = new Scanner( in, "UTF-8" ).useDelimiter( "\\A" ).next();
        in.close();
        assertTrue( html.contains( LarvaHubPageComp.MULTI_TIP_TEXT ) );
        assertFalse( "impersonal tip", LarvaHubPageComp.MULTI_TIP_TEXT.matches( "(?i).*\\byou(r)?\\b.*" ) );
    }
}
