package io.github.minetonight.larvasecondslostextmod;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The popular (Liquipedia) names of the research ids the replay uses: {@code ShieldWall} is Combat Shield, {@code PunisherGrenades}
 * Concussive Shells, {@code zerglingmovementspeed} Metabolic Boost. Weapon and armor levels read {@code Infantry Weapons Level 1}. An
 * unknown id falls back to its words.
 */
final class LarvaUpgradeNames {

    private static final Map< String, String > NAMES = new HashMap<>();

    private static final Map< String, String > LEVELED = new HashMap<>();

    private static final Pattern LEVEL = Pattern.compile( "(.+)Level(\\d)" );

    static {
        // Terran
        name( "ShieldWall", "Combat Shield" );
        name( "Stimpack", "Stimpack" );
        name( "PunisherGrenades", "Concussive Shells" );
        name( "HiSecAutoTracking", "Hi-Sec Auto Tracking" );
        name( "TerranBuildingArmor", "Neosteel Armor" );
        name( "NeosteelFrame", "Neosteel Frame" );
        name( "HighCapacityBarrels", "Infernal Pre-Igniter" );
        name( "DrillClaws", "Drilling Claws" );
        name( "SmartServos", "Smart Servos" );
        name( "CycloneLockOnDamageUpgrade", "Mag-Field Accelerator" );
        name( "CycloneRapidFireLaunchers", "Rapid Fire Launchers" );
        name( "HurricaneThrusters", "Hurricane Thrusters" );
        name( "MedivacCaduceusReactor", "Caduceus Reactor" );
        name( "InterferenceMatrix", "Interference Matrix" );
        name( "MicrobialShroud", "Microbial Shroud" );
        name( "BansheeCloak", "Cloaking Field" );
        name( "BansheeSpeed", "Hyperflight Rotors" );
        name( "RavenCorvidReactor", "Corvid Reactor" );
        name( "PersonalCloaking", "Personal Cloaking" );
        name( "EnhancedShockwaves", "Enhanced Shockwaves" );
        name( "BattlecruiserEnableSpecializations", "Weapon Refit" );
        name( "LiberatorAGRangeUpgrade", "Advanced Ballistics" );
        name( "MedivacIncreaseSpeedBoost", "Rapid Reignition System" );
        leveled( "TerranInfantryWeapons", "Infantry Weapons" );
        leveled( "TerranInfantryArmors", "Infantry Armor" );
        leveled( "TerranVehicleWeapons", "Vehicle Weapons" );
        leveled( "TerranShipWeapons", "Ship Weapons" );
        leveled( "TerranVehicleAndShipArmors", "Vehicle and Ship Plating" );
        // Protoss
        name( "WarpGateResearch", "Warp Gate" );
        name( "BlinkTech", "Blink" );
        name( "Charge", "Charge" );
        name( "AdeptPiercingAttack", "Resonating Glaives" );
        name( "PsiStormTech", "Psionic Storm" );
        name( "DarkTemplarBlinkUpgrade", "Shadow Stride" );
        name( "ExtendedThermalLance", "Extended Thermal Lance" );
        name( "GraviticDrive", "Gravitic Drive" );
        name( "ObserverGraviticBooster", "Gravitic Boosters" );
        name( "PhoenixRangeUpgrade", "Anion Pulse-Crystals" );
        name( "VoidRaySpeedUpgrade", "Flux Vanes" );
        name( "TempestGroundAttackUpgrade", "Tectonic Destabilizers" );
        name( "CarrierLaunchSpeedUpgrade", "Graviton Catapult" );
        leveled( "ProtossGroundWeapons", "Ground Weapons" );
        leveled( "ProtossGroundArmors", "Ground Armor" );
        leveled( "ProtossShields", "Shields" );
        leveled( "ProtossAirWeapons", "Air Weapons" );
        leveled( "ProtossAirArmors", "Air Armor" );
        // Zerg
        name( "zerglingmovementspeed", "Metabolic Boost" );
        name( "zerglingattackspeed", "Adrenal Glands" );
        name( "overlordspeed", "Pneumatized Carapace" );
        name( "Burrow", "Burrow" );
        name( "GlialReconstitution", "Glial Reconstitution" );
        name( "TunnelingClaws", "Tunneling Claws" );
        name( "CentrificalHooks", "Centrifugal Hooks" );
        name( "EvolveGroovedSpines", "Grooved Spines" );
        name( "EvolveMuscularAugments", "Muscular Augments" );
        name( "Frenzy", "Frenzy" );
        name( "InfestorEnergyUpgrade", "Pathogen Glands" );
        name( "NeuralParasite", "Neural Parasite" );
        name( "AnabolicSynthesis", "Anabolic Synthesis" );
        name( "ChitinousPlating", "Chitinous Plating" );
        name( "DiggingClaws", "Adaptive Talons" );
        name( "LurkerRange", "Seismic Spines" );
        leveled( "ZergMeleeWeapons", "Melee Attacks" );
        leveled( "ZergMissileWeapons", "Missile Attacks" );
        leveled( "ZergGroundArmors", "Ground Carapace" );
        leveled( "ZergFlyerWeapons", "Flyer Attacks" );
        leveled( "ZergFlyerArmors", "Flyer Carapace" );
    }

    private LarvaUpgradeNames() {
    }

    private static void name( final String id, final String name ) {
        NAMES.put( id, name );
    }

    private static void leveled( final String id, final String name ) {
        LEVELED.put( id, name );
    }

    /** @return the popular name of the research id, {@code Research} for null */
    static String of( final String upgrade ) {
        if ( upgrade == null )
            return "Research";
        final String known = NAMES.get( upgrade );
        if ( known != null )
            return known;
        final Matcher level = LEVEL.matcher( upgrade );
        if ( level.matches() && LEVELED.containsKey( level.group( 1 ) ) )
            return LEVELED.get( level.group( 1 ) ) + " Level " + level.group( 2 );
        return wordsOf( upgrade );
    }

    /** @return true when the id has a popular name, not just its words */
    static boolean isKnown( final String upgrade ) {
        if ( upgrade == null )
            return false;
        final Matcher level = LEVEL.matcher( upgrade );
        return NAMES.containsKey( upgrade ) || level.matches() && LEVELED.containsKey( level.group( 1 ) );
    }

    /** @return the words of an unknown id: {@code Some Upgrade 2} for {@code ProtossSomeUpgradeResearchLevel2} */
    private static String wordsOf( final String upgrade ) {
        String id = upgrade.replaceFirst( "^(Protoss|Terran|Zerg)(?=[A-Z])", "" );
        id = id.replaceAll( "Level(\\d)$", " $1" );
        if ( id.endsWith( "Research" ) && id.length() > "Research".length() )
            id = id.substring( 0, id.length() - "Research".length() );
        return LarvaProductionLaneModelBuilder.typeName( id );
    }

}
