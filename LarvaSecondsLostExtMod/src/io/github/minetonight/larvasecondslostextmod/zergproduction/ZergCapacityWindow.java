package io.github.minetonight.larvasecondslostextmod.zergproduction;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Zerg production capacity of one window (Epic 30, S04): the larva born, what one larva costs in the player's own mix, and the money
 * there was for larva. Capacity = larva born × cost per larva; money for larva = money spent on eggs and morphs + the bank's change
 * (the income left after spending without larva: queens, buildings, tech, upgrades; OQ-3). Immutable.
 */
public final class ZergCapacityWindow {

    private final int from;

    private final int to;

    private final int natural;

    private final int injected;

    private final int onHand;

    private final int eggs;

    private final double costPerLarva;

    private final boolean ownMix;

    private final Map< String, Integer > mix;

    private final double larvaSpent;

    private final double bankChange;

    private final Double income;

    ZergCapacityWindow( final int from, final int to, final int natural, final int injected, final int onHand, final int eggs,
            final double costPerLarva, final boolean ownMix, final Map< String, Integer > mix, final double larvaSpent, final double bankChange,
            final Double income ) {
        this.from = from;
        this.to = to;
        this.natural = natural;
        this.injected = injected;
        this.onHand = onHand;
        this.eggs = eggs;
        this.costPerLarva = costPerLarva;
        this.ownMix = ownMix;
        this.mix = Collections.unmodifiableMap( new LinkedHashMap<>( mix ) );
        this.larvaSpent = larvaSpent;
        this.bankChange = bankChange;
        this.income = income;
    }

    public int getFrom() {
        return from;
    }

    public int getTo() {
        return to;
    }

    /** @return natural larva born in the window */
    public int getNatural() {
        return natural;
    }

    /** @return injected larva born in the window */
    public int getInjected() {
        return injected;
    }

    /** @return larva born in the window */
    public int getLarvaBorn() {
        return natural + injected;
    }

    /** @return the player's larva at the window's last loop */
    public int getOnHand() {
        return onHand;
    }

    /** @return eggs started in the window (killed ones included) */
    public int getEggs() {
        return eggs;
    }

    /** @return minerals plus gas one larva cost in the mix */
    public double getCostPerLarva() {
        return costPerLarva;
    }

    /** @return true when the cost per larva comes from the window's own eggs, false when it is a fallback (no eggs with a known unit) */
    public boolean isOwnMix() {
        return ownMix;
    }

    /** @return what the money went into (hatched units and morphs), by unit type, most first */
    public Map< String, Integer > getMix() {
        return mix;
    }

    /** @return minerals plus gas spent on eggs and morphs in the window */
    public double getLarvaSpent() {
        return larvaSpent;
    }

    /** @return the bank's change (minerals plus gas) over the window */
    public double getBankChange() {
        return bankChange;
    }

    /** @return minerals plus gas collected in the window, from the collection rates; null without samples */
    public Double getIncome() {
        return income;
    }

    /** @return what the larva born could cost: larva born × cost per larva */
    public double getCapacity() {
        return getLarvaBorn() * costPerLarva;
    }

    /** @return the income left for larva: money spent on eggs and morphs + the bank's change */
    public double getMoneyForLarva() {
        return larvaSpent + bankChange;
    }

    /** @return capacity / money for larva (1.0 = 100%), or null when no money was left for larva */
    public Double getRatio() {
        final double money = getMoneyForLarva();
        return money <= 0.0d ? null : Double.valueOf( getCapacity() / money );
    }

    @Override
    public String toString() {
        return from + "-" + to + " born " + natural + "+" + injected + " hand " + onHand + " eggs " + eggs + " cpl " + Math.round( costPerLarva )
                + ( ownMix ? "" : "*" ) + " spent " + Math.round( larvaSpent ) + " bank " + Math.round( bankChange ) + " ratio "
                + ( getRatio() == null ? "-" : Math.round( getRatio().doubleValue() * 100d ) + "%" );
    }
}
