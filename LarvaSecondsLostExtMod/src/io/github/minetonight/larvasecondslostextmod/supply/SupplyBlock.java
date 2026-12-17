package io.github.minetonight.larvasecondslostextmod.supply;

import java.util.Collections;
import java.util.List;

/** One zone of the supply rail with its cause and provider lines (Epic 21, 3.2 to 3.4; epic 23, 3.6). */
public final class SupplyBlock {

    private final SupplyZone zone;

    private final SupplyBlockCauseClassifier.Classification classification;

    private final List< ProviderLine > lines;

    private final ProviderTiming.Verdict verdict;

    public SupplyBlock( final SupplyZone zone, final SupplyBlockCauseClassifier.Classification classification, final List< ProviderLine > lines ) {
        this.zone = zone;
        this.classification = classification;
        this.lines = Collections.unmodifiableList( lines );
        this.verdict = ProviderTiming.verdictOf( lines );
    }

    public SupplyZone getZone() {
        return zone;
    }

    public SupplyBlockCause getCause() {
        return classification.getCause();
    }

    public List< SupplyLoss > getCauseLosses() {
        return classification.getCauseLosses();
    }

    public List< SupplyLoss > getLossesDuring() {
        return classification.getLossesDuring();
    }

    public List< SupplyLoss > getEarlierLosses() {
        return classification.getEarlierLosses();
    }

    /** @return the drawn lines: block-ending providers, then providers killed before they finished */
    public List< ProviderLine > getProviderLines() {
        return lines;
    }

    public ProviderTiming.Verdict getVerdict() {
        return verdict;
    }

    /** @return the block-ending providers that started before the block */
    public int getPreventiveCount() {
        int count = 0;
        for ( final ProviderLine line : lines )
            if ( !line.isKilled() && line.isPreventive() )
                count++;
        return count;
    }

    /** @return the providers that finished inside the block (killed ones left out) */
    public int getEndingProviderCount() {
        int count = 0;
        for ( final ProviderLine line : lines )
            if ( !line.isKilled() )
                count++;
        return count;
    }
}
