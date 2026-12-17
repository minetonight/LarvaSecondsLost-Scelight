package io.github.minetonight.larvasecondslostextmod.resources;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * The spending quotient of a player (Epic 24, 3.7), as Scelight computes it (F-7): over the player's {@code PlayerStats} samples before
 * their last command, U is the average unspent resources and I the average collection rate, both truncated to integers, and
 * {@code SQ = 35 × (0.00137 × I − ln U) + 240}, rounded. The minerals-only and gas-only variants use the same formula on one resource.
 * Immutable.
 *
 * <p>Guards (OQ-4): without samples there is no SQ; minerals or gas without income has none (a game without gas); U below 1 counts as 1,
 * where Scelight's {@code ln 0} would give −1.</p>
 */
public final class SpendingQuotient {

    /** The averages and the SQ of one kind. */
    public static final class Value {

        private final int unspent;

        private final int income;

        private final Integer sq;

        Value( final int unspent, final int income, final Integer sq ) {
            this.unspent = unspent;
            this.income = income;
            this.sq = sq;
        }

        /** @return U: the average unspent resources of the kind, truncated */
        public int getUnspent() {
            return unspent;
        }

        /** @return I: the average collection rate of the kind per game minute, truncated */
        public int getIncome() {
            return income;
        }

        /** @return the spending quotient, or null (no income of the kind) */
        public Integer getSq() {
            return sq;
        }
    }

    private static final SpendingQuotient NONE = new SpendingQuotient( 0, new EnumMap< ResourceKind, Value >( ResourceKind.class ) );

    private final int sampleCount;

    private final Map< ResourceKind, Value > values;

    private SpendingQuotient( final int sampleCount, final Map< ResourceKind, Value > values ) {
        this.sampleCount = sampleCount;
        this.values = values;
    }

    /**
     * Scelight's {@code RepProcessor.calculateSQImpl}, to the letter.
     *
     * @param unspent U, the average unspent resources
     * @param income I, the average collection rate per game minute
     * @return {@code (int) Math.round( 35 * ( 0.00137 * I - Math.log( U ) ) + 240 )}
     */
    public static int scelight( final int unspent, final int income ) {
        return (int) Math.round( 35 * ( 0.00137 * income - Math.log( unspent ) ) + 240 );
    }

    /**
     * @param samples the player's samples in loop order
     * @param lastCommandLoop the loop of the player's last command ({@code IUser.getLastCmdLoop()}); −1 without any
     * @return the three spending quotients; none without a sample before the last command
     */
    public static SpendingQuotient of( final List< ResourceSample > samples, final int lastCommandLoop ) {
        final Map< ResourceKind, long[] > sums = new EnumMap<>( ResourceKind.class );
        for ( final ResourceKind kind : ResourceKind.values() )
            sums.put( kind, new long[ 2 ] );
        int count = 0;
        for ( final ResourceSample sample : samples ) {
            if ( sample.getLoop() >= lastCommandLoop )
                continue; // Scelight: event.loop < user.lastCmdLoop
            count++;
            for ( final ResourceKind kind : ResourceKind.values() ) {
                final long[] sum = sums.get( kind );
                sum[ 0 ] += kind.bank( sample );
                sum[ 1 ] += kind.rate( sample );
            }
        }
        if ( count == 0 )
            return NONE;
        final Map< ResourceKind, Value > values = new EnumMap<>( ResourceKind.class );
        for ( final ResourceKind kind : ResourceKind.values() ) {
            final int unspent = (int) ( sums.get( kind )[ 0 ] / count );
            final int income = (int) ( sums.get( kind )[ 1 ] / count );
            final boolean noIncome = kind != ResourceKind.RESOURCES && income <= 0;
            values.put( kind, new Value( unspent, income, noIncome ? null : Integer.valueOf( scelight( Math.max( 1, unspent ), income ) ) ) );
        }
        return new SpendingQuotient( count, values );
    }

    /** @return the samples used: those before the last command */
    public int getSampleCount() {
        return sampleCount;
    }

    /** @return the SQ of the kind, or null (no samples, or no income of the kind) */
    public Integer get( final ResourceKind kind ) {
        final Value value = values.get( kind );
        return value == null ? null : value.getSq();
    }

    /** @return the averages and SQ of the kind, or null without samples */
    public Value getValue( final ResourceKind kind ) {
        return values.get( kind );
    }
}
