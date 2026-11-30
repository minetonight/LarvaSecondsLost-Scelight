package hu.aleks.larvasecondslostextmod.supply;

/** What a zone of the supply rail shows (Epic 21, 3.2). */
public enum SupplyBlockCause {
    /** Gray: the block every game opens with. */
    OPENING,
    /** Red: blocked, nothing lost that mattered in the window. */
    FORGOT,
    /** Orange: most of the lost supply was overlords on the enemy side. */
    SCOUT_OVERLORD_LOST,
    /** Yellow: most of the lost supply was overlords near the own bases. */
    OVERLORD_LOST_AT_HOME,
    /** Purple: most of the lost supply was town halls. */
    HATCHERY_LOST,
    /** Black: 200/200. */
    MAXED
}
