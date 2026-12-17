package io.github.minetonight.larvasecondslostextmod.production;

import hu.scelightapi.sc2.rep.model.IEvent;
import hu.scelightapi.sc2.rep.model.trackerevents.ITrackerEvents;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * One pass over the tracker events for chrono efficiency (epic 23, 3.11 P2): the Protoss research structures (from {@code UnitDone}
 * to their death) and the {@code Upgrade} events per player.
 */
public final class ResearchEventCollector {

    /** One finished upgrade. */
    public static final class Upgrade {

        private final int loop;

        private final String name;

        public Upgrade( final int loop, final String name ) {
            this.loop = loop;
            this.name = name;
        }

        public int getLoop() {
            return loop;
        }

        public String getName() {
            return name;
        }
    }

    /**
     * Structure type → research family: the research ability of the balance data ({@code researchAt.} values) that the type uses. The
     * Protoss structures (3.11), and since 2026-12-16 the Terran and Zerg ones: a lair and a hive research as a hatchery, a greater spire as
     * a spire; a tech lab off its building ({@code TechLab}) researches nothing.
     */
    private static final Map< String, String > FAMILY_BY_TYPE;

    static {
        final Map< String, String > families = new HashMap<>();
        for ( final String type : Arrays.asList( "Forge", "CyberneticsCore", "TwilightCouncil", "RoboticsBay", "FleetBeacon", "TemplarArchive",
                "DarkShrine", "EngineeringBay", "Armory", "FusionCore", "GhostAcademy", "BarracksTechLab", "FactoryTechLab", "StarportTechLab",
                "EvolutionChamber", "SpawningPool", "RoachWarren", "HydraliskDen", "BanelingNest", "InfestationPit", "UltraliskCavern", "LurkerDenMP" ) )
            families.put( type, type );
        families.put( "Hatchery", "Hatchery" );
        families.put( "Lair", "Hatchery" );
        families.put( "Hive", "Hatchery" );
        families.put( "Spire", "GreaterSpire" );
        families.put( "GreaterSpire", "GreaterSpire" );
        families.put( "TechLab", null );
        FAMILY_BY_TYPE = Collections.unmodifiableMap( families );
    }

    /** Structure types that research, of all races. */
    public static final Set< String > RESEARCH_TYPES = FAMILY_BY_TYPE.keySet();

    /** @return the research family of a structure type or of a {@code researchAt.} value, or null when it researches nothing */
    public static String familyOf( final String type ) {
        return FAMILY_BY_TYPE.get( type );
    }

    private static final class Record {

        final int tag;

        final int playerId;

        /** the type changes: {loop, index into types} */
        final List< String > types = new ArrayList<>();

        final List< Integer > typeLoops = new ArrayList<>();

        int doneLoop = -1;

        int diedLoop = -1;

        Record( final int loop, final int tag, final int playerId, final String type ) {
            this.tag = tag;
            this.playerId = playerId;
            types.add( type );
            typeLoops.add( Integer.valueOf( loop ) );
        }
    }

    private final Map< Integer, Record > recordByTag = new HashMap<>();

    private final List< Record > records = new ArrayList<>();

    private final Map< Integer, List< Upgrade > > upgradesByPlayerId = new HashMap<>();

    /** A research structure is placed. */
    public void onUnitInit( final int tag, final int playerId, final String type ) {
        onUnitInit( 0, tag, playerId, type );
    }

    /** A research structure is placed at the loop. */
    public void onUnitInit( final int loop, final int tag, final int playerId, final String type ) {
        if ( !RESEARCH_TYPES.contains( type ) || recordByTag.containsKey( Integer.valueOf( tag ) ) )
            return;
        final Record record = new Record( loop, tag, playerId, type );
        recordByTag.put( Integer.valueOf( tag ), record );
        records.add( record );
    }

    /** {@code UnitBorn} of a research structure (a starting hatchery): placed and finished at once. */
    public void onUnitBorn( final int loop, final int tag, final int playerId, final String type ) {
        onUnitInit( loop, tag, playerId, type );
        onUnitDone( loop, tag );
    }

    /** {@code UnitTypeChange}: a hatchery's morph, a tech lab taken off or landed on. */
    public void onUnitTypeChange( final int loop, final int tag, final String type ) {
        final Record record = recordByTag.get( Integer.valueOf( tag ) );
        if ( record == null || !RESEARCH_TYPES.contains( type ) || type.equals( record.types.get( record.types.size() - 1 ) ) )
            return;
        record.types.add( type );
        record.typeLoops.add( Integer.valueOf( loop ) );
    }

    /** {@code UnitDone}. */
    public void onUnitDone( final int loop, final int tag ) {
        final Record record = recordByTag.get( Integer.valueOf( tag ) );
        if ( record != null && record.doneLoop < 0 )
            record.doneLoop = loop;
    }

    /** {@code UnitDied}. */
    public void onUnitDied( final int loop, final int tag ) {
        final Record record = recordByTag.get( Integer.valueOf( tag ) );
        if ( record != null && record.diedLoop < 0 )
            record.diedLoop = loop;
    }

    /** An {@code Upgrade} event. */
    public void onUpgrade( final int loop, final int playerId, final String name ) {
        List< Upgrade > upgrades = upgradesByPlayerId.get( Integer.valueOf( playerId ) );
        if ( upgrades == null ) {
            upgrades = new ArrayList<>();
            upgradesByPlayerId.put( Integer.valueOf( playerId ), upgrades );
        }
        upgrades.add( new Upgrade( loop, name ) );
    }

    /** Feeds one tracker event; events of other kinds are ignored. */
    public void onEvent( final IEvent event ) {
        final int id = event.getId();
        if ( id == ITrackerEvents.ID_UPGRADE ) {
            final Integer playerId = intOrNull( event.get( "playerId" ) );
            final Object name = event.get( "upgradeTypeName" );
            if ( playerId != null && name != null )
                onUpgrade( event.getLoop(), playerId.intValue(), name.toString() );
            return;
        }
        if ( id != ITrackerEvents.ID_UNIT_INIT && id != ITrackerEvents.ID_UNIT_BORN && id != ITrackerEvents.ID_UNIT_DONE
                && id != ITrackerEvents.ID_UNIT_DIED && id != ITrackerEvents.ID_UNIT_TYPE_CHANGE )
            return;
        final Integer index = intOrNull( event.get( "unitTagIndex" ) );
        final Integer recycle = intOrNull( event.get( "unitTagRecycle" ) );
        if ( index == null || recycle == null )
            return;
        final int tag = index.intValue() << 18 | recycle.intValue();
        if ( id == ITrackerEvents.ID_UNIT_INIT || id == ITrackerEvents.ID_UNIT_BORN ) {
            final Integer control = intOrNull( event.get( "controlPlayerId" ) );
            final Object type = event.get( "unitTypeName" );
            if ( control == null || type == null )
                return;
            if ( id == ITrackerEvents.ID_UNIT_INIT )
                onUnitInit( event.getLoop(), tag, control.intValue(), type.toString() );
            else
                onUnitBorn( event.getLoop(), tag, control.intValue(), type.toString() );
        } else if ( id == ITrackerEvents.ID_UNIT_TYPE_CHANGE ) {
            final Object type = event.get( "unitTypeName" );
            if ( type != null )
                onUnitTypeChange( event.getLoop(), tag, type.toString() );
        } else if ( id == ITrackerEvents.ID_UNIT_DONE )
            onUnitDone( event.getLoop(), tag );
        else
            onUnitDied( event.getLoop(), tag );
    }

    /**
     * @param playerId the tracker player id
     * @param endLoop the player's leave or the replay end
     * @return the player's finished research structures, in placement order
     */
    public List< ResearchStructure > structuresOf( final int playerId, final int endLoop ) {
        final List< ResearchStructure > structures = new ArrayList<>();
        for ( final Record record : records ) {
            if ( record.playerId != playerId || record.doneLoop < 0 || record.doneLoop >= endLoop )
                continue;
            final int end = record.diedLoop >= 0 && record.diedLoop < endLoop ? record.diedLoop : endLoop;
            if ( end > record.doneLoop )
                structures.add( new ResearchStructure( record.tag, record.types, record.typeLoops, record.doneLoop, end ) );
        }
        return structures;
    }

    /** @return the player's upgrades in event order */
    public List< Upgrade > upgradesOf( final int playerId ) {
        final List< Upgrade > upgrades = upgradesByPlayerId.get( Integer.valueOf( playerId ) );
        return upgrades == null ? Collections.< Upgrade >emptyList() : Collections.unmodifiableList( upgrades );
    }

    private static Integer intOrNull( final Object value ) {
        return value instanceof Number ? Integer.valueOf( ( (Number) value ).intValue() ) : null;
    }
}
