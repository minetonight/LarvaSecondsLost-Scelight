package io.github.minetonight.larvasecondslostextmod;

/**
 * League tiers of one benchmark band, weakest tier first. Immutable. Since 5.0 (Epic 27, S13) the ranks come from the MMR curves
 * ({@link LarvaMmrRating}); a band file only says which keys are rated, and this class validates its entries as they load.
 *
 * <p>A band entry is {@code <label>:<tier start>,...}, written by the band tools in {@code benchmark-data/tools}. A tier starts
 * halfway between its league median and the median of the league below; the weakest tier half a step below its own median. The
 * direction (higher or lower is better) belongs to the metric, so every method takes it.</p>
 *
 * <p>A label may name several leagues ({@code GM/pro}): the band tool merges a league whose median is too close to the league above
 * into that tier. A milestone band may have a single tier (E20-S10).</p>
 */
class LarvaBenchmarkTiers {

    /** League labels, weakest first. */
    final String[] labels;

    /** Tier starts, same order as {@link #labels}. */
    final double[] starts;

    LarvaBenchmarkTiers( final String[] labels, final double[] starts ) {
        this.labels = labels.clone();
        this.starts = starts.clone();
    }

    /**
     * @param key band key, only for the error messages
     * @param value {@code <label>:<start>,...}, weakest tier first
     * @param higherIsBetter direction of the metric
     * @return the tiers
     * @throws IllegalArgumentException if the entry is malformed, has fewer than two tiers or does not improve tier by tier
     */
    static LarvaBenchmarkTiers parse( final String key, final String value, final boolean higherIsBetter ) {
        return parse( key, value, higherIsBetter, 2 );
    }

    /**
     * @param minTiers fewest tiers the band may have: 2, or 1 for a milestone band (E20-S10)
     * @see #parse(String, String, boolean)
     */
    static LarvaBenchmarkTiers parse( final String key, final String value, final boolean higherIsBetter, final int minTiers ) {
        final String[] tiers = value.split( "," );
        if ( tiers.length < minTiers )
            throw new IllegalArgumentException( key + " needs at least " + minTiers + ( minTiers == 1 ? " tier" : " tiers" ) );
        final String[] labels = new String[ tiers.length ];
        final double[] starts = new double[ tiers.length ];
        for ( int i = 0; i < tiers.length; i++ ) {
            final String[] parts = tiers[ i ].trim().split( ":" );
            if ( parts.length != 2 || parts[ 0 ].isEmpty() )
                throw new IllegalArgumentException( key + ": tier '" + tiers[ i ] + "' is not <label>:<start>" );
            labels[ i ] = parts[ 0 ];
            starts[ i ] = Double.parseDouble( parts[ 1 ] );
            if ( i > 0 && ( higherIsBetter ? starts[ i ] <= starts[ i - 1 ] : starts[ i ] >= starts[ i - 1 ] ) )
                throw new IllegalArgumentException( key + ": tier " + labels[ i ] + " does not improve on " + labels[ i - 1 ] );
        }
        return new LarvaBenchmarkTiers( labels, starts );
    }
}
