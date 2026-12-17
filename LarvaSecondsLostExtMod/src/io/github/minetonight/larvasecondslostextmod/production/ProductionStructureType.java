package io.github.minetonight.larvasecondslostextmod.production;

import java.util.HashMap;
import java.util.Map;

/**
 * Tracker unit type names of production structures and Terran add-ons (epic 23, 3.2 and 3.3), and the loops of the type changes
 * that keep a structure busy (F-11).
 */
public final class ProductionStructureType {

    /** The kind of a Terran add-on. */
    public enum AddonKind {
        REACTOR, TECH_LAB
    }

    /** CC → Orbital Command: the type changes at the morph's end, 559 loops after the command (F-11). */
    public static final int ORBITAL_MORPH_LOOPS = 560;

    /** CC → Planetary Fortress: the type changes at the morph's end, 799 loops after the command (F-11). */
    public static final int FORTRESS_MORPH_LOOPS = 800;

    /**
     * Hatchery → Lair (2026-12-16, the Zerg Research group): the type changes at the morph's end, 80 s of the game data at normal speed
     * after it starts; the F-11 morph times above are the same game data (35 s and 50 s).
     */
    public static final int LAIR_MORPH_LOOPS = 1280;

    /** Lair → Hive: 100 s of the game data at normal speed, as {@link #LAIR_MORPH_LOOPS}. */
    public static final int HIVE_MORPH_LOOPS = 1600;

    /** Gateway ↔ WarpGate: the type changes at the transform's end, about 160 loops after it starts (F-11). */
    public static final int WARP_GATE_TRANSFORM_LOOPS = 160;

    /** Tracker cells from an add-on's position to its building's: the building stands 3 cells left of its add-on (S05). */
    public static final int ADDON_OFFSET_X = 3;

    private static final String FLYING = "Flying";

    private static final String REACTOR = "Reactor";

    private static final String TECH_LAB = "TechLab";

    private static final Map< String, ProductionGroup > GROUP_BY_GROUND_TYPE = new HashMap<>();

    static {
        GROUP_BY_GROUND_TYPE.put( "CommandCenter", ProductionGroup.TOWNHALLS );
        GROUP_BY_GROUND_TYPE.put( "OrbitalCommand", ProductionGroup.TOWNHALLS );
        GROUP_BY_GROUND_TYPE.put( "PlanetaryFortress", ProductionGroup.TOWNHALLS );
        GROUP_BY_GROUND_TYPE.put( "Barracks", ProductionGroup.BARRACKS );
        GROUP_BY_GROUND_TYPE.put( "Factory", ProductionGroup.FACTORY );
        GROUP_BY_GROUND_TYPE.put( "Starport", ProductionGroup.STARPORT );
        GROUP_BY_GROUND_TYPE.put( "Nexus", ProductionGroup.NEXUSES );
        GROUP_BY_GROUND_TYPE.put( "Gateway", ProductionGroup.GATEWAYS );
        GROUP_BY_GROUND_TYPE.put( "WarpGate", ProductionGroup.GATEWAYS );
        GROUP_BY_GROUND_TYPE.put( "RoboticsFacility", ProductionGroup.ROBOTICS_FACILITY );
        GROUP_BY_GROUND_TYPE.put( "Stargate", ProductionGroup.STARGATE );
    }

    private ProductionStructureType() {
    }

    /**
     * @param type a tracker unit type name, flying or not; may be null
     * @return the production group, or null when the type is no production structure
     */
    public static ProductionGroup groupOf( final String type ) {
        return type == null ? null : GROUP_BY_GROUND_TYPE.get( groundTypeOf( type ) );
    }

    /** @return true for a lifted Terran building ({@code BarracksFlying}, {@code OrbitalCommandFlying}, …) */
    public static boolean isFlying( final String type ) {
        return type != null && type.endsWith( FLYING ) && GROUP_BY_GROUND_TYPE.containsKey( groundTypeOf( type ) );
    }

    /** @return the type without its {@code Flying} suffix; the type itself otherwise */
    public static String groundTypeOf( final String type ) {
        return type != null && type.endsWith( FLYING ) ? type.substring( 0, type.length() - FLYING.length() ) : type;
    }

    /** @return the add-on kind of an attached ({@code BarracksReactor}) or detached ({@code Reactor}) add-on, or null */
    public static AddonKind addonKindOf( final String type ) {
        if ( type == null )
            return null;
        if ( type.endsWith( REACTOR ) && isAddonHostOrEmpty( type.substring( 0, type.length() - REACTOR.length() ) ) )
            return AddonKind.REACTOR;
        if ( type.endsWith( TECH_LAB ) && isAddonHostOrEmpty( type.substring( 0, type.length() - TECH_LAB.length() ) ) )
            return AddonKind.TECH_LAB;
        return null;
    }

    /** @return the ground type of the building an attached add-on belongs to ({@code Barracks} for {@code BarracksReactor}), or null */
    public static String addonHostOf( final String type ) {
        final AddonKind kind = addonKindOf( type );
        if ( kind == null )
            return null;
        final String host = type.substring( 0, type.length() - ( kind == AddonKind.REACTOR ? REACTOR : TECH_LAB ).length() );
        return host.isEmpty() ? null : host;
    }

    /** @return true for an add-on attached to a building ({@code FactoryTechLab}), false for a detached one or anything else */
    public static boolean isAttachedAddon( final String type ) {
        return addonHostOf( type ) != null;
    }

    /**
     * @param from the type before a type change
     * @param to the type after it
     * @return the busy span's kind of the change, or null when the change keeps nothing busy
     */
    public static StructureSpan.Kind busyKindOf( final String from, final String to ) {
        if ( "CommandCenter".equals( from ) && ( "OrbitalCommand".equals( to ) || "PlanetaryFortress".equals( to ) ) )
            return StructureSpan.Kind.MORPHING;
        if ( "Hatchery".equals( from ) && "Lair".equals( to ) || "Lair".equals( from ) && "Hive".equals( to ) )
            return StructureSpan.Kind.MORPHING;
        if ( "Gateway".equals( from ) && "WarpGate".equals( to ) || "WarpGate".equals( from ) && "Gateway".equals( to ) )
            return StructureSpan.Kind.TRANSFORMING;
        return null;
    }

    /** @return the loops before the type change that the change kept the structure busy (F-11), 0 when it keeps nothing busy */
    public static int busyLoopsOf( final String from, final String to ) {
        if ( busyKindOf( from, to ) == null )
            return 0;
        if ( "OrbitalCommand".equals( to ) )
            return ORBITAL_MORPH_LOOPS;
        if ( "PlanetaryFortress".equals( to ) )
            return FORTRESS_MORPH_LOOPS;
        if ( "Lair".equals( to ) )
            return LAIR_MORPH_LOOPS;
        if ( "Hive".equals( to ) )
            return HIVE_MORPH_LOOPS;
        return WARP_GATE_TRANSFORM_LOOPS;
    }

    private static boolean isAddonHostOrEmpty( final String host ) {
        return host.isEmpty() || "Barracks".equals( host ) || "Factory".equals( host ) || "Starport".equals( host );
    }
}
