package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * The ranks from the MMR curves (Epic 27, S13): the level in words, the direction against the player's level, the tooltip. On the test
 * fixture's curves (a frozen copy of S12) and the packaged league limits.
 */
public class LarvaMmrRatingTest {

    private static final String SUPPLY_100 = "milestone.SUPPLY_100.ALL";

    private static final LarvaRater PLAT_2 = LarvaRater.ofEuropeMmr( 3450, "this player's 3,450 MMR (Platinum 2, Europe)" );

    private static LarvaRanking rank( final String key, final double value, final LarvaRater rater ) {
        return LarvaMmrRating.rank( key, Double.valueOf( value ), rater );
    }

    /** The median curve read backwards names the league; earlier is better for a milestone. */
    @Test
    public void theLevelIsTheLeagueWhoseMedianTheValueIs() {
        assertEquals( "like pro", rank( SUPPLY_100, 8000, LarvaRater.LEVEL_ONLY ).getText() );
        assertEquals( "like GM", rank( SUPPLY_100, 9000, LarvaRater.LEVEL_ONLY ).getText() );
        assertEquals( "like Diamond", rank( SUPPLY_100, 10000, LarvaRater.LEVEL_ONLY ).getText() );
        assertEquals( "like Gold", rank( SUPPLY_100, 10800, LarvaRater.LEVEL_ONLY ).getText() );
        assertEquals( "below Silver", rank( SUPPLY_100, 11500, LarvaRater.LEVEL_ONLY ).getText() );
        assertEquals( "like Master", rank( "larva.spawned.EARLY", 7.2, LarvaRater.LEVEL_ONLY ).getText() );
    }

    /** Without the player's level there is no color, and the tooltip has only the level. */
    @Test
    public void levelOnlyHasNoDirection() {
        final LarvaRanking ranking = rank( SUPPLY_100, 10800, LarvaRater.LEVEL_ONLY );
        assertEquals( LarvaRanking.Direction.NONE, ranking.getDirection() );
        assertFalse( ranking.hasLabel() );
        assertEquals( "Typical of Gold (about 2,800 MMR; could be Silver to Diamond).", ranking.getTooltip() );
    }

    /** 70 % beaten or more: green ▲; 30 % or less: red ▼; in between no color. The whole text is the colored mark. */
    @Test
    public void theDirectionComparesWithThePlayersLevel() {
        final LarvaRanking up = rank( SUPPLY_100, 9000, PLAT_2 );
        assertEquals( "▲ like GM", up.getText() );
        assertEquals( LarvaRanking.Direction.UP, up.getDirection() );
        assertTrue( up.hasLabel() );
        assertEquals( 0, up.getLabelStart() );
        assertEquals( up.getText().length(), up.getLabelEnd() );
        final LarvaRanking middle = rank( SUPPLY_100, 10000, PLAT_2 );
        assertEquals( "like Diamond", middle.getText() );
        assertEquals( LarvaRanking.Direction.NONE, middle.getDirection() );
        final LarvaRanking down = rank( SUPPLY_100, 11500, PLAT_2 );
        assertEquals( "▼ below Silver", down.getText() );
        assertEquals( LarvaRanking.Direction.DOWN, down.getDirection() );
    }

    /** The same time is fine at platinum and weak at master: the color is the player's own par. */
    @Test
    public void theSameValueIsRedAtAHigherLevel() {
        assertEquals( LarvaRanking.Direction.NONE, rank( SUPPLY_100, 10000, PLAT_2 ).getDirection() );
        assertEquals( "▼ like Diamond", rank( SUPPLY_100, 10000, LarvaRater.ofEuropeMmr( 4600, "x" ) ).getText() );
    }

    @Test
    public void theTooltipHasTheLevelAndTheShare() {
        assertEquals( "Typical of Gold (about 2,800 MMR; could be Silver to Diamond). Better than 50 % of players at this player's 3,450 MMR "
                + "(Platinum 2, Europe).", rank( SUPPLY_100, 10800, PLAT_2 ).getTooltip() );
        assertEquals( "At the level of the pros. Better than 90 % of players at this player's 3,450 MMR (Platinum 2, Europe).",
                rank( SUPPLY_100, 8000, PLAT_2 ).getTooltip() );
        assertEquals( "Below what Silver players typically reach. Worse than 90 % of players at this player's 3,450 MMR (Platinum 2, Europe).",
                rank( "larva.spawned.EARLY", 5.0, PLAT_2 ).getTooltip() );
    }

    /**
     * OQ-16: in steps of 10 %, 10 to 90, rounded toward 50 % so the words match the color (70 % or more green, 30 % or less red);
     * almost nothing beaten reads as worse than 90 %.
     */
    @Test
    public void theShareIsInStepsOfTenTowardTheMiddle() {
        final LarvaRater x = LarvaRater.ofEuropeMmr( 1, "x" );
        assertEquals( "Better than 60 % of players at x.", LarvaMmrRating.shareSentence( 0.66d, x ) );
        assertEquals( "Better than 70 % of players at x.", LarvaMmrRating.shareSentence( 0.7d, x ) );
        assertEquals( "Better than 70 % of players at x.", LarvaMmrRating.shareSentence( 0.6999999999999999d, x ) );
        assertEquals( "Better than 40 % of players at x.", LarvaMmrRating.shareSentence( 0.31d, x ) );
        assertEquals( "Better than 30 % of players at x.", LarvaMmrRating.shareSentence( 0.3d, x ) );
        assertEquals( "Better than 50 % of players at x.", LarvaMmrRating.shareSentence( 0.45d, x ) );
        assertEquals( "Better than 90 % of players at x.", LarvaMmrRating.shareSentence( 1.0d, x ) );
        assertEquals( "Better than 10 % of players at x.", LarvaMmrRating.shareSentence( 0.06d, x ) );
        assertEquals( "Worse than 90 % of players at x.", LarvaMmrRating.shareSentence( 0.05d, x ) );
    }

    /** A pro rater compares with the pros' own percentiles. */
    @Test
    public void aProRaterUsesThePros() {
        final LarvaRater pro = LarvaRater.ofLeagueTier( LarvaLeagueTier.of( LarvaLeague.PRO, 0 ), "the league chosen on this page",
                LarvaLeagueLimits.get() );
        assertTrue( pro.isPro() );
        final LarvaRanking ranking = rank( SUPPLY_100, 10800, pro );
        assertEquals( "▼ like Gold", ranking.getText() );
        assertTrue( ranking.getTooltip(), ranking.getTooltip().endsWith( "of the pros' games." ) );
    }

    @Test
    public void noRaterNoValueOrNoCurveIsNotAvailable() {
        assertEquals( "n/a", rank( SUPPLY_100, 10000, LarvaRater.UNRANKED ).getText() );
        assertEquals( "n/a", LarvaMmrRating.rank( SUPPLY_100, null, PLAT_2 ).getText() );
        assertEquals( "n/a", rank( SUPPLY_100, Double.NaN, PLAT_2 ).getText() );
        assertEquals( "n/a", rank( "milestone.NO_SUCH.ALL", 10000, PLAT_2 ).getText() );
        assertNull( rank( SUPPLY_100, 10000, LarvaRater.UNRANKED ).getTooltip() );
    }

    /** Outside the curve's MMR range the level still shows, without a direction. */
    @Test
    public void aLevelOutsideTheCurveHasNoDirection() {
        final LarvaRanking ranking = rank( SUPPLY_100, 9000, LarvaRater.ofEuropeMmr( 900, "x" ) );
        assertEquals( "like GM", ranking.getText() );
        assertEquals( LarvaRanking.Direction.NONE, ranking.getDirection() );
    }

    /** S11: a league + tier chosen without MMR rates at its middle; GM a little above its start. */
    @Test
    public void aChosenTierRatesAtItsMiddle() {
        final LarvaLeagueLimits limits = LarvaLeagueLimits.get();
        final LarvaRater diamond = LarvaRater.ofLeagueTier( LarvaLeagueTier.of( LarvaLeague.DIAMOND, 2 ), "the league set on the Larva hub", limits );
        assertEquals( limits.europeMiddle( LarvaLeagueTier.of( LarvaLeague.DIAMOND, 2 ) ), diamond.getEuropeMmr(), 0.0d );
        assertEquals( "Diamond 2 (the league set on the Larva hub)", diamond.getDescription() );
        final LarvaRater gm = LarvaRater.ofLeagueTier( LarvaLeagueTier.of( LarvaLeague.GRANDMASTER, 0 ), "s", limits );
        assertEquals( limits.europeStart( LarvaLeague.GRANDMASTER ) + LarvaRater.GM_ABOVE_START, gm.getEuropeMmr(), 0.0d );
        assertFalse( LarvaRater.ofLeagueTier( null, "s", limits ).hasLevel() );
    }
}
