package io.github.minetonight.larvasecondslostextmod.supply;

/**
 * What a zone of the supply rail shows (Epic 21, 3.2). The names hold for every race: a provider is an overlord (or its egg), a supply
 * depot (with its supply drops) or a pylon; a town hall a hatchery, command center or nexus. The words per race are the UI's
 * ({@code LarvaSupplyVocabulary}).
 */
public enum SupplyBlockCause {
    /** Gray: the block every game opens with. */
    OPENING,
    /** Red: blocked, nothing lost that mattered in the window. */
    FORGOT,
    /** Orange: most of the lost supply was providers on the enemy side (a scouting overlord, a proxy pylon). */
    PROVIDER_LOST_FAR,
    /** Yellow: most of the lost supply was providers near the own bases. */
    PROVIDER_LOST_AT_HOME,
    /** Purple: most of the lost supply was town halls. */
    TOWN_HALL_LOST,
    /** Black: 200/200. */
    MAXED
}
