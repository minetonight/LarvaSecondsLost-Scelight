package io.github.minetonight.larvasecondslostextmod.production;

import io.github.minetonight.larvasecondslostextmod.LarvaGameClock;
import hu.scelightapi.sc2.rep.model.IEvent;
import hu.scelightapi.sc2.rep.model.trackerevents.IPlayerStatsEvent;
import hu.scelightapi.sc2.rep.model.trackerevents.ITrackerEvents;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * One player's {@code PlayerStats} samples for the skill metrics (epic 23, 3.11): bank, collection rates, food used and active workers.
 *
 * <p>The collection rates are per game clock minute (S26, F-21: their integral over 1:00 to 4:00 matches the minerals and gas the
 * player got to 1%), so income integrates them through {@link LarvaGameClock#loopsToMinutes(long)}. Between two samples a rate is
 * interpolated linearly.</p>
 */
public final class PlayerStatsSamples {

    /** One sample. */
    public static final class Sample {

        final int loop;

        final int mineralsCurrent;

        final int gasCurrent;

        final int mineralsRate;

        final int gasRate;

        final int foodUsed;

        final int workersActive;

        /**
         * @param loop the sample's loop
         * @param mineralsCurrent minerals in the bank
         * @param gasCurrent gas in the bank
         * @param mineralsRate minerals collection rate per game minute
         * @param gasRate gas collection rate per game minute
         * @param foodUsed food used, fixed point (× 4096)
         * @param workersActive active workers
         */
        public Sample( final int loop, final int mineralsCurrent, final int gasCurrent, final int mineralsRate, final int gasRate, final int foodUsed,
                final int workersActive ) {
            this.loop = loop;
            this.mineralsCurrent = mineralsCurrent;
            this.gasCurrent = gasCurrent;
            this.mineralsRate = mineralsRate;
            this.gasRate = gasRate;
            this.foodUsed = foodUsed;
            this.workersActive = workersActive;
        }

        int rate() {
            return mineralsRate + gasRate;
        }
    }

    /** Collects the samples of every player in one pass over the tracker events. */
    public static final class Collector {

        private final Map< Integer, List< Sample > > samplesByPlayerId = new HashMap<>();

        /** Feeds one tracker event; events of other kinds are ignored. */
        public void onEvent( final IEvent event ) {
            if ( event.getId() != ITrackerEvents.ID_PLAYER_STATS || !( event instanceof IPlayerStatsEvent ) )
                return;
            final IPlayerStatsEvent stats = (IPlayerStatsEvent) event;
            if ( stats.getPlayerId() == null )
                return;
            List< Sample > samples = samplesByPlayerId.get( stats.getPlayerId() );
            if ( samples == null ) {
                samples = new ArrayList<>();
                samplesByPlayerId.put( stats.getPlayerId(), samples );
            }
            samples.add( new Sample( event.getLoop(), zero( stats.getMineralsCurrent() ), zero( stats.getGasCurrent() ), zero( stats.getMinsCollRate() ),
                    zero( stats.getGasCollRate() ), zero( stats.getFoodUsed() ), zero( stats.getWorkersActiveCount() ) ) );
        }

        /** @return the player's samples */
        public PlayerStatsSamples samplesOf( final int playerId ) {
            final List< Sample > samples = samplesByPlayerId.get( Integer.valueOf( playerId ) );
            return samples == null ? none() : new PlayerStatsSamples( samples );
        }

        private static int zero( final Integer value ) {
            return value == null ? 0 : value.intValue();
        }
    }

    /** Fixed point of the tracker's food values. */
    private static final int FOOD_ONE = 4096;

    private final List< Sample > samples;

    /** @param samples in loop order */
    public PlayerStatsSamples( final List< Sample > samples ) {
        this.samples = Collections.unmodifiableList( new ArrayList<>( samples ) );
    }

    /** @return no samples (every value is null) */
    public static PlayerStatsSamples none() {
        return new PlayerStatsSamples( Collections.< Sample >emptyList() );
    }

    public List< Sample > getSamples() {
        return samples;
    }

    /**
     * @return minerals plus gas collected inside {@code [from, to)}: the collection rates integrated between the samples, or null
     *         without two samples around the window
     */
    public Double incomeIn( final int from, final int to ) {
        if ( samples.size() < 2 || to <= from || samples.get( 0 ).loop >= to || samples.get( samples.size() - 1 ).loop <= from )
            return null;
        double income = 0.0d;
        for ( int i = 1; i < samples.size(); i++ ) {
            final Sample a = samples.get( i - 1 );
            final Sample b = samples.get( i );
            final int start = Math.max( from, a.loop );
            final int end = Math.min( to, b.loop );
            if ( end <= start || b.loop <= a.loop )
                continue;
            final double rateAtStart = rateBetween( a, b, start );
            final double rateAtEnd = rateBetween( a, b, end );
            income += ( rateAtStart + rateAtEnd ) / 2.0d * LarvaGameClock.loopsToMinutes( end - start );
        }
        return Double.valueOf( income );
    }

    private static double rateBetween( final Sample a, final Sample b, final int loop ) {
        return a.rate() + ( b.rate() - a.rate() ) * (double) ( loop - a.loop ) / ( b.loop - a.loop );
    }

    /** @return the minerals plus gas collected per game minute inside {@code [from, to)}, or null */
    public Double incomePerMinuteIn( final int from, final int to ) {
        final Double income = incomeIn( from, to );
        final int start = Math.max( from, samples.isEmpty() ? from : samples.get( 0 ).loop );
        final int end = Math.min( to, samples.isEmpty() ? to : samples.get( samples.size() - 1 ).loop );
        final double minutes = LarvaGameClock.loopsToMinutes( end - start );
        return income == null || minutes <= 0.0d ? null : Double.valueOf( income.doubleValue() / minutes );
    }

    /** @return the mean of minerals plus gas in the bank over the samples inside {@code [from, to)}, or null without one */
    public Double meanUnspentIn( final int from, final int to ) {
        long sum = 0;
        int count = 0;
        for ( final Sample sample : samples )
            if ( sample.loop >= from && sample.loop < to ) {
                sum += sample.mineralsCurrent + sample.gasCurrent;
                count++;
            }
        return count == 0 ? null : Double.valueOf( (double) sum / count );
    }

    /**
     * @param loop a game loop
     * @return food used minus active workers at the last sample at or before the loop, fixed point (× 4096); null before the first
     *         sample or when the last sample is more than one sample interval before the loop (the game ended)
     */
    public Integer armySupplyAt( final int loop ) {
        Sample found = null;
        for ( final Sample sample : samples )
            if ( sample.loop <= loop )
                found = sample;
        if ( found == null || samples.size() < 2 )
            return null;
        final int interval = samples.get( 1 ).loop - samples.get( 0 ).loop;
        if ( found == samples.get( samples.size() - 1 ) && loop - found.loop >= Math.max( 1, interval ) )
            return null;
        return Integer.valueOf( found.foodUsed - found.workersActive * FOOD_ONE );
    }
}
