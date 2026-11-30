package hu.aleks.larvasecondslostextmod.supply;

import java.util.Collections;
import java.util.List;

/** One zone of the supply rail with its cause and overlords (Epic 21, 3.2 to 3.4). */
public final class SupplyBlock {

    private final SupplyZone zone;

    private final SupplyBlockCauseClassifier.Classification classification;

    private final List< OverlordEgg > overlords;

    private final OverlordTiming.Verdict verdict;

    public SupplyBlock( final SupplyZone zone, final SupplyBlockCauseClassifier.Classification classification, final List< OverlordEgg > overlords ) {
        this.zone = zone;
        this.classification = classification;
        this.overlords = Collections.unmodifiableList( overlords );
        this.verdict = OverlordTiming.verdictOf( overlords );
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

    /** @return the drawn eggs: block-ending overlords, then killed overlord eggs */
    public List< OverlordEgg > getOverlords() {
        return overlords;
    }

    public OverlordTiming.Verdict getVerdict() {
        return verdict;
    }

    /** @return the block-ending overlords that started before the block */
    public int getPreventiveCount() {
        int count = 0;
        for ( final OverlordEgg egg : overlords )
            if ( !egg.isKilled() && egg.isPreventive() )
                count++;
        return count;
    }

    /** @return the overlords born inside the block (killed eggs left out) */
    public int getEndingOverlordCount() {
        int count = 0;
        for ( final OverlordEgg egg : overlords )
            if ( !egg.isKilled() )
                count++;
        return count;
    }
}
