package io.github.minetonight.larvasecondslostextmod.zergproduction;

/**
 * The shade of a production capacity window (Epic 30, OQ-5, widening steps): even from 95% to 105%, five steps below (production behind
 * the income) and five above (more larva than money). The maintainer chose 95, 85, 70, 55 and 105, 120, 140, 170; the fifth limits, 40%
 * and 200%, are the epic's proposal. A lower limit below 100% is inclusive, an upper limit above 100% too.
 */
public enum ZergCapacityLevel {

    /** No money was left for larva: no ratio, no fill. */
    NO_MONEY( "no income left for larva" ),

    UNDER_5( "under 40%" ),

    UNDER_4( "40% to 55%" ),

    UNDER_3( "55% to 70%" ),

    UNDER_2( "70% to 85%" ),

    UNDER_1( "85% to 95%" ),

    /** 95% to 105%: no fill, the track shows. */
    EVEN( "95% to 105%" ),

    OVER_1( "105% to 120%" ),

    OVER_2( "120% to 140%" ),

    OVER_3( "140% to 170%" ),

    OVER_4( "170% to 200%" ),

    OVER_5( "over 200%" );

    private final String range;

    ZergCapacityLevel( final String range ) {
        this.range = range;
    }

    /** @return the level's range, as the help and the dumps name it */
    public String getRange() {
        return range;
    }

    /** @return 1 to 5 below or above 100%, 0 for even and no money */
    public int getStep() {
        switch ( this ) {
            case UNDER_5 :
            case OVER_5 :
                return 5;
            case UNDER_4 :
            case OVER_4 :
                return 4;
            case UNDER_3 :
            case OVER_3 :
                return 3;
            case UNDER_2 :
            case OVER_2 :
                return 2;
            case UNDER_1 :
            case OVER_1 :
                return 1;
            default :
                return 0;
        }
    }

    public boolean isUnder() {
        return name().startsWith( "UNDER" );
    }

    public boolean isOver() {
        return name().startsWith( "OVER" );
    }

    /**
     * @param ratio capacity / money for larva (1.0 = 100%), or null when no money was left for larva
     * @return the shade
     */
    public static ZergCapacityLevel of( final Double ratio ) {
        if ( ratio == null )
            return NO_MONEY;
        final double percent = ratio.doubleValue() * 100.0d;
        if ( percent < 40.0d )
            return UNDER_5;
        if ( percent < 55.0d )
            return UNDER_4;
        if ( percent < 70.0d )
            return UNDER_3;
        if ( percent < 85.0d )
            return UNDER_2;
        if ( percent < 95.0d )
            return UNDER_1;
        if ( percent <= 105.0d )
            return EVEN;
        if ( percent <= 120.0d )
            return OVER_1;
        if ( percent <= 140.0d )
            return OVER_2;
        if ( percent <= 170.0d )
            return OVER_3;
        if ( percent <= 200.0d )
            return OVER_4;
        return OVER_5;
    }
}
