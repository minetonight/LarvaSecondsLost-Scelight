package io.github.minetonight.larvasecondslostextmod.production;

import io.github.minetonight.larvasecondslostextmod.production.ProductionStructureType.AddonKind;

/**
 * An add-on attached to one building over {@code [start, end)} (epic 23, 3.3). A reactor gives the building a second slot from
 * {@link #getReadyLoop()} (the add-on finished) to {@link #getEnd()}.
 */
public final class AddonAttachment {

    /** How the add-on was paired with its building. */
    public enum Pairing {

        /** Built by the building: the add-on's {@code UnitInit} stands next to it. */
        BUILT,

        /** The add-on's type change came within 1 loop of the building's landing (F-12). */
        TYPE_CHANGE,

        /** Several landings in the window: the one whose landing point fits the add-on's position. */
        POSITION,

        /** No landing in the window: the nearest building without an add-on. */
        POSITION_ONLY
    }

    /** Why the attachment ended. */
    public enum EndReason {
        ADDON_DIED, BUILDING_LIFTED, BUILDING_DIED, DETACHED, END
    }

    private final int addonTag;

    private final int buildingTag;

    private final AddonKind kind;

    private final Pairing pairing;

    private final int start;

    private final int readyLoop;

    private final int end;

    private final EndReason endReason;

    AddonAttachment( final int addonTag, final int buildingTag, final AddonKind kind, final Pairing pairing, final int start, final int readyLoop,
            final int end, final EndReason endReason ) {
        this.addonTag = addonTag;
        this.buildingTag = buildingTag;
        this.kind = kind;
        this.pairing = pairing;
        this.start = start;
        this.readyLoop = readyLoop;
        this.end = end;
        this.endReason = endReason;
    }

    public int getAddonTag() {
        return addonTag;
    }

    public int getBuildingTag() {
        return buildingTag;
    }

    public AddonKind getKind() {
        return kind;
    }

    public Pairing getPairing() {
        return pairing;
    }

    /** @return the loop the add-on was attached: its {@code UnitInit} when built, the building's landing otherwise */
    public int getStart() {
        return start;
    }

    /** @return the first loop the add-on is finished while attached; {@link #getEnd()} when it never finished here */
    public int getReadyLoop() {
        return readyLoop;
    }

    /** @return the loop after the last attached loop */
    public int getEnd() {
        return end;
    }

    public EndReason getEndReason() {
        return endReason;
    }

    /** @return true for a reactor: the building's second slot over {@code [readyLoop, end)} */
    public boolean isReactor() {
        return kind == AddonKind.REACTOR;
    }

    @Override
    public String toString() {
        return kind + " " + addonTag + "→" + buildingTag + " " + pairing + " [" + start + "," + end + ") ready " + readyLoop + " " + endReason;
    }
}
