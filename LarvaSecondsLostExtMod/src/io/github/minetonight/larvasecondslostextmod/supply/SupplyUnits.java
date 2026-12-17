package io.github.minetonight.larvasecondslostextmod.supply;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Unit kinds that matter for supply (Epic 21, F-1). Supply values are tracker fixed point: one supply is {@link #ONE}.
 */
public final class SupplyUnits {

    /** One supply in tracker fixed point ({@code foodUsed} and {@code foodMade} are multiplied by 4096). */
    public static final int ONE = 4096;

    /** The supply cap of the game: 200. */
    public static final int MAX_CAP = 200 * ONE;

    /**
     * Maxed out from this much used at the 200 cap: 198.5 (maintainer, 2026-12-14). Lenient on purpose: with 1 or 1.5 free a player
     * at the cap is maxed, not idle.
     */
    public static final int MAXED_MIN_USED = MAX_CAP - 3 * ONE / 2;

    /** Supply an overlord, overlord cocoon, overseer or transport overlord gives (the same in every build checked, F-2). */
    public static final int OVERLORD_SUPPLY = 8 * ONE;

    /** Town hall supply when the first sample does not tell (builds before 5.0.16). */
    public static final int DEFAULT_TOWN_HALL_SUPPLY = 6 * ONE;

    /** Zerg units that cost supply (burrowed and cocoon forms included by prefix, see {@link #costsSupply(String)}). */
    private static final Set< String > SUPPLY_UNITS = new HashSet<>( Arrays.asList( "Drone", "Zergling", "Baneling", "BanelingCocoon", "Queen",
            "Roach", "Ravager", "RavagerCocoon", "Hydralisk", "LurkerMP", "LurkerMPEgg", "Lurker", "Infestor", "SwarmHostMP", "SwarmHost", "Mutalisk",
            "Corruptor", "BroodLord", "BroodLordCocoon", "Viper", "Ultralisk" ) );

    /** Zerg buildings a drone turns into (its supply is freed when the building starts). */
    private static final Set< String > DRONE_BUILDINGS = new HashSet<>( Arrays.asList( "Hatchery", "Extractor", "ExtractorRich", "SpawningPool",
            "EvolutionChamber", "RoachWarren", "BanelingNest", "SpineCrawler", "SporeCrawler", "HydraliskDen", "LurkerDenMP", "LurkerDen",
            "InfestationPit", "Spire", "NydusNetwork", "UltraliskCavern" ) );

    /** Terran and Protoss units that cost supply (epic 23, 3.6; their burrowed, sieged and other modes by prefix). */
    private static final Set< String > TERRAN_PROTOSS_SUPPLY_UNITS = new HashSet<>( Arrays.asList( "SCV", "Marine", "Marauder", "Reaper",
            "Ghost", "GhostAlternate", "GhostNova", "Hellion", "HellionTank", "WidowMine", "SiegeTank", "Cyclone", "Thor", "VikingFighter",
            "VikingAssault", "Medivac", "Liberator", "Raven", "Banshee", "Battlecruiser", "Probe", "Zealot", "Stalker", "Sentry", "Adept",
            "HighTemplar", "DarkTemplar", "Archon", "Immortal", "Colossus", "Disruptor", "Observer", "WarpPrism", "Phoenix", "VoidRay", "Oracle",
            "Tempest", "Carrier", "Mothership" ) );

    /** Mode suffixes of Terran and Protoss units ({@code SiegeTankSieged}, {@code WidowMineBurrowed}, {@code ThorAP}, …). */
    private static final String[] MODE_SUFFIXES = { "Burrowed", "Sieged", "AP", "AG", "Phasing", "SiegeMode" };

    /** Terran and Protoss town halls (give supply when finished; a flying command center still does). */
    private static final Set< String > TERRAN_PROTOSS_TOWN_HALLS = new HashSet<>( Arrays.asList( "Nexus", "CommandCenter", "CommandCenterFlying",
            "OrbitalCommand", "OrbitalCommandFlying", "PlanetaryFortress" ) );

    /** Supply depot (raised or lowered) and pylon: +8 when finished (epic 23, 3.6). */
    private static final Set< String > SUPPLY_STRUCTURES = new HashSet<>( Arrays.asList( "SupplyDepot", "SupplyDepotLowered", "Pylon" ) );

    /** Supply depot build time, {@code UnitInit} to {@code UnitDone} (epic 23, F-15): the cause window of a Terran block. */
    public static final int DEPOT_BUILD_LOOPS = 480;

    /** Pylon build time (F-15): the cause window of a Protoss block. */
    public static final int PYLON_BUILD_LOOPS = 400;

    /** A supply drop raises {@code foodMade} about this long after its cast (S01, spike finding 12). */
    public static final int SUPPLY_DROP_DELAY_LOOPS = 60;

    /** Town halls of every race. */
    private static final Set< String > TOWN_HALLS = new HashSet<>( Arrays.asList( "Hatchery", "Lair", "Hive", "Nexus", "CommandCenter",
            "CommandCenterFlying", "OrbitalCommand", "OrbitalCommandFlying", "PlanetaryFortress" ) );

    private SupplyUnits() {
    }

    /**
     * The one maxed rule of the module: the supply rail's black zones, the Larva spent lane's boxes and its "maxed out" tooltip.
     *
     * @param used supply used, fixed point
     * @param made supply made or the cap, fixed point (not capped at 200 in the tracker)
     * @return true at the 200 cap with at least {@link #MAXED_MIN_USED} used
     */
    public static boolean isMaxed( final int used, final int made ) {
        return made >= MAX_CAP && used >= MAXED_MIN_USED;
    }

    /** @return true for an overlord, overlord cocoon, overseer (any mode) or transport overlord: units that give supply */
    public static boolean isOverlordFamily( final String type ) {
        return type != null && ( type.startsWith( "Overlord" ) || type.startsWith( "Overseer" ) );
    }

    /** @return true for a Zerg town hall (gives supply when finished) */
    public static boolean isZergTownHall( final String type ) {
        return "Hatchery".equals( type ) || "Lair".equals( type ) || "Hive".equals( type );
    }

    /** @return true for a town hall of any race (decides the side of the map, OQ-3) */
    public static boolean isTownHall( final String type ) {
        return type != null && TOWN_HALLS.contains( type );
    }

    /** @return true for a Zerg unit whose death frees supply */
    public static boolean costsSupply( final String type ) {
        if ( type == null )
            return false;
        final String base = type.endsWith( "Burrowed" ) ? type.substring( 0, type.length() - "Burrowed".length() ) : type;
        return SUPPLY_UNITS.contains( base );
    }

    /** @return true for a Terran or Protoss unit whose death frees supply */
    public static boolean costsTerranProtossSupply( final String type ) {
        if ( type == null )
            return false;
        if ( TERRAN_PROTOSS_SUPPLY_UNITS.contains( type ) )
            return true;
        for ( final String suffix : MODE_SUFFIXES )
            if ( type.endsWith( suffix ) && TERRAN_PROTOSS_SUPPLY_UNITS.contains( type.substring( 0, type.length() - suffix.length() ) ) )
                return true;
        return false;
    }

    /** @return true for a supply depot (raised or lowered) or a pylon */
    public static boolean isSupplyStructure( final String type ) {
        return type != null && SUPPLY_STRUCTURES.contains( type );
    }

    /** @return true for a Terran or Protoss town hall */
    public static boolean isTerranProtossTownHall( final String type ) {
        return type != null && TERRAN_PROTOSS_TOWN_HALLS.contains( type );
    }

    /** @return true for a Zerg building that consumes a drone when it starts */
    public static boolean isDroneBuilding( final String type ) {
        return type != null && DRONE_BUILDINGS.contains( type );
    }

    /** @return true for an overlord (the type a larva egg hatches into) */
    public static boolean isOverlord( final String type ) {
        return "Overlord".equals( type );
    }

    /** @return supply with at most one decimal: {@code 76}, {@code 65.5} */
    public static String format( final int fixedPoint ) {
        final int tenths = (int) Math.round( fixedPoint * 10.0d / ONE );
        final String sign = tenths < 0 ? "-" : "";
        final int abs = Math.abs( tenths );
        return abs % 10 == 0 ? sign + abs / 10 : sign + abs / 10 + "." + abs % 10;
    }
}
