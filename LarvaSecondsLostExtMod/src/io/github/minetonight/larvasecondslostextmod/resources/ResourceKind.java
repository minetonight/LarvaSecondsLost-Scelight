package io.github.minetonight.larvasecondslostextmod.resources;

/**
 * The three resource lanes of a player block (Epic 24, 3.6): both resources together, minerals, gas. Each has its spending quotient
 * (3.7).
 */
public enum ResourceKind {

    /** Minerals and gas together: the lane of Scelight's spending quotient. */
    RESOURCES( "Resources", "minerals and gas" ),

    /** Minerals only. */
    MINERALS( "Minerals", "minerals" ),

    /** Gas only. */
    GAS( "Gas", "gas" );

    private final String title;

    private final String unit;

    private ResourceKind( final String title, final String unit ) {
        this.title = title;
        this.unit = unit;
    }

    /** @return {@code Resources}, {@code Minerals} or {@code Gas}: the lane's name */
    public String getTitle() {
        return title;
    }

    /** @return {@code minerals and gas}, {@code minerals} or {@code gas}: the unit after a number */
    public String getUnit() {
        return unit;
    }

    /** @return the sample's bank of this kind */
    public int bank( final ResourceSample sample ) {
        switch ( this ) {
            case MINERALS :
                return sample.getMinerals();
            case GAS :
                return sample.getGas();
            case RESOURCES :
            default :
                return sample.getMinerals() + sample.getGas();
        }
    }

    /** @return the sample's collection rate of this kind, per game minute */
    public int rate( final ResourceSample sample ) {
        switch ( this ) {
            case MINERALS :
                return sample.getMineralsRate();
            case GAS :
                return sample.getGasRate();
            case RESOURCES :
            default :
                return sample.getMineralsRate() + sample.getGasRate();
        }
    }
}
