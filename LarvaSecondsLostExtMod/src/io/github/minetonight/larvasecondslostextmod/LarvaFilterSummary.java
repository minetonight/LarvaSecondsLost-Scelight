package io.github.minetonight.larvasecondslostextmod;

import java.util.EnumMap;
import java.util.Map;

/**
 * Immutable counts of the eligibility filter result (FR-8, AC-8.2).
 *
 * <p>Invariant: {@code selected == eligible + sum(excluded)}, because every selected file is counted exactly once.</p>
 */
public final class LarvaFilterSummary {

    private final Map< LarvaEligibility, Integer > counts;

    /** Epic 23: the run's target races and filter, which name two of the exclusion counts. */
    private final LarvaMultiAnalysisOptions options;

    private LarvaFilterSummary( final Map< LarvaEligibility, Integer > counts, final LarvaMultiAnalysisOptions options ) {
        this.counts = new EnumMap<>( counts );
        this.options = options;
    }

    /** @return the target races and the game kind filter of the run */
    public LarvaMultiAnalysisOptions getOptions() {
        return options;
    }

    /** @return number of selected files */
    public int getSelected() {
        int sum = 0;
        for ( final int count : counts.values() )
            sum += count;
        return sum;
    }

    /** @return number of eligible files */
    public int getEligible() {
        return getCount( LarvaEligibility.ELIGIBLE );
    }

    /** @return number of excluded files (all reasons) */
    public int getExcludedTotal() {
        return getSelected() - getEligible();
    }

    /**
     * @param reason
     *            the eligibility result
     * @return number of files with that result
     */
    public int getCount( final LarvaEligibility reason ) {
        final Integer count = counts.get( reason );
        return count == null ? 0 : count.intValue();
    }

    /**
     * @return text like {@code selected 6 · eligible 3 · excluded: not 1v1 0, non-ladder 2, < 4 min 1, no Zerg 0, failed to parse 0}; the
     *         filter's reason follows the filter ({@code ladder 2} for Customs) and the race reason names the races
     *         ({@code no Zerg or Terran 0}). Archon games are named only if there are some; an Archon run (Epic 37) starts with
     *         {@code not archon 2} and looks for teams ({@code no Zerg team 0})
     */
    public String toText() {
        final LarvaEligibility filtered = options.getFilter().exclusion();
        final int archon = getCount( LarvaEligibility.ARCHON );
        return "selected " + getSelected() + " · eligible " + getEligible() + " · excluded: " + ( archon == 0 ? "" : "archon " + archon + ", " )
                + ( options.isArchon() ? "" : "not 1v1 " + getCount( LarvaEligibility.NOT_1V1 ) + ", " ) + filtered.getLabel() + " "
                + getCount( filtered ) + ", < 4 min " + getCount( LarvaEligibility.TOO_SHORT ) + ", no " + options.racesText()
                + ( options.isArchon() ? " team " : " " ) + getCount( LarvaEligibility.NO_TARGET_RACE ) + ", failed to parse "
                + getCount( LarvaEligibility.FAILED_TO_PARSE );
    }

    @Override
    public String toString() {
        return toText();
    }

    /** Mutable collector; call {@link #add(LarvaEligibility)} once per selected file. */
    public static final class Builder {

        private final Map< LarvaEligibility, Integer > counts = new EnumMap<>( LarvaEligibility.class );

        private final LarvaMultiAnalysisOptions options;

        /** A collector of the default run (Zerg, Ladder). */
        public Builder() {
            this( LarvaMultiAnalysisOptions.DEFAULT );
        }

        /** @param options the run's target races and filter */
        public Builder( final LarvaMultiAnalysisOptions options ) {
            if ( options == null )
                throw new IllegalArgumentException( "Options are required." );
            this.options = options;
        }

        /**
         * @param result
         *            the result of one file
         * @return this builder
         */
        public Builder add( final LarvaEligibility result ) {
            if ( result == null )
                throw new IllegalArgumentException( "Eligibility result is required." );
            final Integer old = counts.get( result );
            counts.put( result, old == null ? 1 : old + 1 );
            return this;
        }

        /** @return the immutable summary */
        public LarvaFilterSummary build() {
            return new LarvaFilterSummary( counts, options );
        }
    }
}
