package io.github.minetonight.larvasecondslostextmod;

import io.github.minetonight.larvasecondslostextmod.resources.ResourceBankLevel;
import io.github.minetonight.larvasecondslostextmod.resources.ResourceKind;
import io.github.minetonight.larvasecondslostextmod.resources.ResourceLane;
import io.github.minetonight.larvasecondslostextmod.resources.ResourceLaneBuilder;
import io.github.minetonight.larvasecondslostextmod.resources.ResourceSample;
import io.github.minetonight.larvasecondslostextmod.resources.SpendingQuotient;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Builds the resource lanes of every player with samples (Epic 24, 3.6 and 3.7): the three heat maps, the spending quotients and their
 * league rankings for the player's race and matchup; in a 1v1 also the income delta lanes (Epic 28). Pure and stateless.
 */
final class LarvaResourceLanesModelBuilder {

    private static final LarvaSqBenchmarkRatingFormatter RATINGS = new LarvaSqBenchmarkRatingFormatter();

    private LarvaResourceLanesModelBuilder() {
    }

    /** @return the lanes of every player that has samples, by player name, in the report's player order */
    static Map< String, LarvaResourceLanesModel > build( final LarvaAnalysisReport report ) {
        final Map< String, LarvaResourceLanesModel > lanes = new LinkedHashMap<>();
        if ( report == null )
            return lanes;
        final Map< String, List< ResourceSample > > samplesByPlayerName = new LinkedHashMap<>();
        for ( final Map.Entry< String, List< LarvaPlayerResourceSnapshot > > entry : report.getResourceSnapshotsByPlayerName().entrySet() )
            samplesByPlayerName.put( entry.getKey(), ResourceSample.fromSnapshots( entry.getValue() ) );
        final Map< String, LarvaIncomeDeltaLanesModel > incomeDelta = LarvaIncomeDeltaLanesModelBuilder.build( samplesByPlayerName );
        for ( final Map.Entry< String, List< ResourceSample > > entry : samplesByPlayerName.entrySet() ) {
            final List< ResourceSample > samples = entry.getValue();
            if ( samples.size() < 2 )
                continue;
            // Epic 27: rated at the player's level (S13); no rank for fewer starting workers than the bands' games (OQ-2)
            lanes.put( entry.getKey(), build( entry.getKey(), samples, report.getSpendingQuotient( entry.getKey() ), matchupOf( report, entry.getKey() ),
                    report.getReplayLengthLoops(), report.getRater( entry.getKey() ) ).withIncomeDelta( incomeDelta.get( entry.getKey() ) ) );
        }
        return lanes;
    }

    /**
     * @param bucket the player's matchup, or null (not a 1v1, a random opponent): no ranking
     * @param gameLoops the game's length: games shorter than 4:00 are not ranked
     * @param rater the player's level (Epic 27, S13)
     */
    static LarvaResourceLanesModel build( final String playerName, final List< ResourceSample > samples, final SpendingQuotient sq,
            final LarvaMatchupBucket bucket, final int gameLoops, final LarvaRater rater ) {
        final List< LarvaResourceLanesModel.Lane > lanes = new ArrayList<>();
        for ( final ResourceKind kind : ResourceKind.values() ) {
            final Integer value = sq == null ? null : sq.get( kind );
            final List< LarvaResourceLanesModel.Segment > segments = new ArrayList<>();
            for ( final ResourceLane.Segment segment : ResourceLaneBuilder.build( kind, samples ).getSegments() ) {
                final List< LarvaResourceLanesModel.Hover > hovers = new ArrayList<>();
                for ( final ResourceLane.Window window : segment.getWindows() )
                    hovers.add( new LarvaResourceLanesModel.Hover( LarvaGameClock.loopToMs( window.getStartLoop() ),
                            LarvaGameClock.loopToMs( window.getEndLoop() ), tooltip( kind, window ) ) );
                segments.add( new LarvaResourceLanesModel.Segment( LarvaGameClock.loopToMs( segment.getStartLoop() ),
                        LarvaGameClock.loopToMs( segment.getEndLoop() ), segment.getLevel(), hovers ) );
            }
            lanes.add( new LarvaResourceLanesModel.Lane( kind, title( kind ), value, RATINGS.rank( kind, bucket, value, gameLoops, rater ), segments ) );
        }
        return new LarvaResourceLanesModel( playerName, lanes );
    }

    /** @return {@code Resources available}, {@code Minerals available}, {@code Gas available} (the maintainer's labels) */
    static String title( final ResourceKind kind ) {
        return kind.getTitle() + " available";
    }

    /**
     * @return the bank of one sample window, as the difference lanes: {@code <b>Minerals</b> 3:12–3:19<br/>812 minerals}; the
     *         resources lane also splits it: {@code 1,050 resources: 812 minerals, 238 gas}
     */
    static String tooltip( final ResourceKind kind, final ResourceLane.Window window ) {
        final ResourceSample sample = window.getSample();
        final String amount = ResourceBankLevel.number( kind.bank( sample ) );
        final String bank = kind != ResourceKind.RESOURCES ? amount + " " + kind.getUnit()
                : amount + " resources: " + ResourceBankLevel.number( sample.getMinerals() ) + " minerals, "
                        + ResourceBankLevel.number( sample.getGas() ) + " gas";
        return "<html><b>" + kind.getTitle() + "</b> " + LarvaGameClock.format( window.getStartLoop() ) + "–"
                + LarvaGameClock.format( window.getEndLoop() ) + "<br/>" + bank + "</html>";
    }

    /** @return the player's matchup in a 1v1 by the two players' races; null otherwise */
    static LarvaMatchupBucket matchupOf( final LarvaAnalysisReport report, final String playerName ) {
        final Map< String, LarvaRace > races = report.getRaceByPlayerName();
        if ( races.size() != 2 || !races.containsKey( playerName ) )
            return null;
        LarvaRace opponent = null;
        for ( final Map.Entry< String, LarvaRace > entry : races.entrySet() )
            if ( !entry.getKey().equals( playerName ) )
                opponent = entry.getValue();
        return LarvaMatchupBucket.of( races.get( playerName ), opponent );
    }
}
