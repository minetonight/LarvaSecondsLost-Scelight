package io.github.minetonight.larvasecondslostextmod.production;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * A Terran or Protoss player's production structures (epic 23, S05): lives ordered by group and completion, their spans, and the
 * add-on attachments.
 */
public final class PlayerStructures {

    /** Groups in display order, then completion, then tag (3.2). */
    private static final Comparator< StructureLife > DISPLAY_ORDER = new Comparator< StructureLife >() {
        @Override
        public int compare( final StructureLife a, final StructureLife b ) {
            if ( a.getGroup() != b.getGroup() )
                return a.getGroup().compareTo( b.getGroup() );
            if ( a.getStart() != b.getStart() )
                return Integer.compare( a.getStart(), b.getStart() );
            return Integer.compare( a.getTag(), b.getTag() );
        }
    };

    private final int playerId;

    private final List< StructureLife > lives;

    private final List< AddonAttachment > attachments;

    private final int unpairedAddonCount;

    private PlayerStructures( final int playerId, final List< StructureLife > lives, final List< AddonAttachment > attachments,
            final int unpairedAddonCount ) {
        this.playerId = playerId;
        this.lives = Collections.unmodifiableList( lives );
        this.attachments = Collections.unmodifiableList( attachments );
        this.unpairedAddonCount = unpairedAddonCount;
    }

    static PlayerStructures build( final int playerId, final List< StructureEventCollector.Record > records, final int endLoop ) {
        final List< StructureLife > lives = new ArrayList<>();
        final List< StructureEventCollector.Record > addons = new ArrayList<>();
        for ( final StructureEventCollector.Record record : records ) {
            if ( record.isAddon() ) {
                addons.add( record );
                continue;
            }
            final StructureLife life = lifeOf( record, endLoop );
            if ( life != null )
                lives.add( life );
        }
        Collections.sort( lives, DISPLAY_ORDER );
        final AddonAttachmentResolver.Result resolved = AddonAttachmentResolver.resolve( lives, addons, endLoop );
        return new PlayerStructures( playerId, lives, resolved.getAttachments(), resolved.getUnpairedCount() );
    }

    /** @return the life of a finished structure, or null for one that never finished before the end */
    private static StructureLife lifeOf( final StructureEventCollector.Record record, final int endLoop ) {
        final int start = record.doneLoop;
        if ( start < 0 || start >= endLoop )
            return null;
        final boolean died = record.diedLoop >= 0 && record.diedLoop < endLoop;
        final int end = died ? record.diedLoop : endLoop;
        if ( end <= start )
            return null;
        final String startType = record.typeAt( start );
        final StructureLife life = new StructureLife( record.tag, record.playerId, ProductionStructureType.groupOf( startType ), start, end,
                died ? StructureLife.EndReason.DIED : StructureLife.EndReason.END, startType );
        life.addPosition( start, record.x, record.y );
        life.setPlacedLoop( record.startLoop );
        String type = startType;
        int liftLoop = -1;
        for ( int i = 0; i < record.changeLoops.size(); i++ ) {
            final int loop = record.changeLoops.get( i ).intValue();
            final String next = record.changeTypes.get( i );
            if ( loop <= start || loop >= end || next.equals( type ) )
                continue;
            life.addTypeChange( loop, next );
            final StructureSpan.Kind busy = ProductionStructureType.busyKindOf( type, next );
            if ( busy != null )
                life.addSpan( new StructureSpan( busy, Math.max( start, loop - ProductionStructureType.busyLoopsOf( type, next ) ), loop ) );
            final boolean wasFlying = ProductionStructureType.isFlying( type );
            final boolean isFlying = ProductionStructureType.isFlying( next );
            if ( !wasFlying && isFlying )
                liftLoop = loop;
            else if ( wasFlying && !isFlying ) {
                life.addSpan( new StructureSpan( StructureSpan.Kind.FLYING, liftLoop, loop ) );
                addLandingPosition( life, record, liftLoop, loop );
                liftLoop = -1;
            }
            type = next;
        }
        if ( liftLoop >= 0 )
            life.addSpan( new StructureSpan( StructureSpan.Kind.FLYING, liftLoop, end ) );
        return life;
    }

    /** The landing point is the last land command between the lift and the landing; unknown without one. */
    private static void addLandingPosition( final StructureLife life, final StructureEventCollector.Record record, final int liftLoop,
            final int landLoop ) {
        double[] point = null;
        for ( final double[] candidate : record.landPoints )
            if ( candidate[ 0 ] >= liftLoop && candidate[ 0 ] <= landLoop )
                point = candidate;
        if ( point == null )
            life.addPosition( landLoop, Integer.MIN_VALUE, 0 );
        else
            life.addPosition( landLoop, (int) Math.floor( point[ 1 ] ), (int) Math.floor( point[ 2 ] ) );
    }

    /** @return the tracker player id */
    public int getPlayerId() {
        return playerId;
    }

    /** @return every life, groups in display order, then by completion */
    public List< StructureLife > getLives() {
        return lives;
    }

    /** @return the lives of one group, by completion */
    public List< StructureLife > getLives( final ProductionGroup group ) {
        final List< StructureLife > result = new ArrayList<>();
        for ( final StructureLife life : lives )
            if ( life.getGroup() == group )
                result.add( life );
        return result;
    }

    /** @return the groups that have at least one life, in display order */
    public List< ProductionGroup > getGroups() {
        final List< ProductionGroup > result = new ArrayList<>();
        for ( final StructureLife life : lives )
            if ( !result.contains( life.getGroup() ) )
                result.add( life.getGroup() );
        return result;
    }

    /** @return the life with the tag, or null */
    public StructureLife getLife( final int tag ) {
        for ( final StructureLife life : lives )
            if ( life.getTag() == tag )
                return life;
        return null;
    }

    /** @return every add-on attachment, by start */
    public List< AddonAttachment > getAttachments() {
        return attachments;
    }

    /** @return the attachments of one building, by start */
    public List< AddonAttachment > getAttachmentsOf( final int buildingTag ) {
        final List< AddonAttachment > result = new ArrayList<>();
        for ( final AddonAttachment attachment : attachments )
            if ( attachment.getBuildingTag() == buildingTag )
                result.add( attachment );
        return result;
    }

    /** @return add-ons started or attached without any building to pair them with (the dump counts them) */
    public int getUnpairedAddonCount() {
        return unpairedAddonCount;
    }
}
