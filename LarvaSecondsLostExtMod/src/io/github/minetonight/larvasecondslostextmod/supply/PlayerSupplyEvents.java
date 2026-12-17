package io.github.minetonight.larvasecondslostextmod.supply;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Everything the supply analysis needs from the tracker events of one player, in event order (Epic 21, S01). Filled by
 * {@link SupplyEventCollector}, or by hand in tests.
 */
public final class PlayerSupplyEvents {

    private final int playerId;

    private final List< SupplySample > samples = new ArrayList<>();

    private final List< CapChange > capChanges = new ArrayList<>();

    private final List< UnitEvent > eggStarts = new ArrayList<>();

    private final List< UnitEvent > births = new ArrayList<>();

    private final List< UnitEvent > eggDeaths = new ArrayList<>();

    /** Terran and Protoss: supply depots and pylons placed ({@code UnitInit}), as egg starts with the structure's tag. */
    private final List< UnitEvent > providerStarts = new ArrayList<>();

    /** Terran and Protoss: supply depots and pylons that died before they finished, as egg deaths. */
    private final List< UnitEvent > providerDeaths = new ArrayList<>();

    /** Loops where supply was freed without a cap change: an own unit died, or a drone became a building. */
    private final List< Integer > freedSupplyLoops = new ArrayList<>();

    public PlayerSupplyEvents( final int playerId ) {
        this.playerId = playerId;
    }

    public int getPlayerId() {
        return playerId;
    }

    public PlayerSupplyEvents addSample( final SupplySample sample ) {
        samples.add( sample );
        return this;
    }

    public PlayerSupplyEvents addCapChange( final CapChange change ) {
        capChanges.add( change );
        return this;
    }

    public PlayerSupplyEvents addEggStart( final UnitEvent start ) {
        eggStarts.add( start );
        return this;
    }

    public PlayerSupplyEvents addBirth( final UnitEvent birth ) {
        births.add( birth );
        return this;
    }

    public PlayerSupplyEvents addEggDeath( final UnitEvent death ) {
        eggDeaths.add( death );
        return this;
    }

    public PlayerSupplyEvents addProviderStart( final UnitEvent start ) {
        providerStarts.add( start );
        return this;
    }

    public PlayerSupplyEvents addProviderDeath( final UnitEvent death ) {
        providerDeaths.add( death );
        return this;
    }

    public PlayerSupplyEvents addFreedSupply( final int loop ) {
        freedSupplyLoops.add( Integer.valueOf( loop ) );
        return this;
    }

    public List< SupplySample > getSamples() {
        return Collections.unmodifiableList( samples );
    }

    public List< CapChange > getCapChanges() {
        return Collections.unmodifiableList( capChanges );
    }

    public List< UnitEvent > getEggStarts() {
        return Collections.unmodifiableList( eggStarts );
    }

    public List< UnitEvent > getBirths() {
        return Collections.unmodifiableList( births );
    }

    public List< UnitEvent > getEggDeaths() {
        return Collections.unmodifiableList( eggDeaths );
    }

    /** @return supply depots and pylons placed (Terran and Protoss) */
    public List< UnitEvent > getProviderStarts() {
        return Collections.unmodifiableList( providerStarts );
    }

    /** @return supply depots and pylons that died before they finished (Terran and Protoss) */
    public List< UnitEvent > getProviderDeaths() {
        return Collections.unmodifiableList( providerDeaths );
    }

    public List< Integer > getFreedSupplyLoops() {
        return Collections.unmodifiableList( freedSupplyLoops );
    }

    /** @return the loop of the last sample with supply (after a player leaves the tracker writes zeros), or -1 */
    public int getLastLiveLoop() {
        for ( int i = samples.size() - 1; i >= 0; i-- )
            if ( !samples.get( i ).isEmpty() )
                return samples.get( i ).getLoop();
        return -1;
    }
}
