package io.github.minetonight.larvasecondslostextmod.energy;

import io.github.minetonight.larvasecondslostextmod.LarvaRace;
import io.github.minetonight.larvasecondslostextmod.queens.ReplayCommandStream;
import hu.scelightapi.sc2.rep.model.IEvent;
import hu.scelightapi.sc2.rep.model.trackerevents.ITrackerEvents;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Townhall casts of one player (epic 23, 3.5): MULEs from their births (the creator names the orbital), every other ability from the
 * commands (queued ones and target updates included), decoded by name for Terran and by raw id for Protoss (F-13). The caster of a
 * command is chosen by {@link CasterRule} among the selected townhalls. A command no selected townhall can afford was not cast.
 *
 * <p>The {@code on…} callbacks take plain values, so tests need no Scelight runtime.</p>
 */
public final class TownhallCastCollector {

    /** What {@link #resolve} counts besides the casts. */
    public static final class Counts {

        int unaffordable;

        int unknownSpells;

        int mulesWithoutCaster;

        int mulesReassigned;

        final Map< String, Integer > unknownSpellIds = new java.util.TreeMap<>();

        /** @return commands of a townhall ability whose selected townhalls could not afford it: not cast */
        public int getUnaffordable() {
            return unaffordable;
        }

        /**
         * @return commands of nexuses alone on a target unit whose raw id the build table does not know (a right-click has no ability
         *         and a rally is no spell: neither counts)
         */
        public int getUnknownSpells() {
            return unknownSpells;
        }

        /** @return the unknown spells by {@code abilLink:cmdIndex}, for the dump */
        public Map< String, Integer > getUnknownSpellIds() {
            return java.util.Collections.unmodifiableMap( unknownSpellIds );
        }

        /** @return MULEs whose creator could not afford them, cast by another orbital by the caster rule */
        public int getMulesReassigned() {
            return mulesReassigned;
        }

        /** @return MULEs whose creator is no known orbital and that no orbital could afford */
        public int getMulesWithoutCaster() {
            return mulesWithoutCaster;
        }
    }

    private static final String MULE = "MULE";

    /** One input in loop order: a MULE birth or a command. */
    private static final class Input {

        final int loop;

        final int sequence;

        final Integer muleCreator;

        final String abilityName;

        final int rawAbilLink;

        final int rawCmdIndex;

        final Integer targetTag;

        final double x;

        final double y;

        final int[] selection;

        Input( final int loop, final int sequence, final Integer muleCreator, final String abilityName, final int rawAbilLink, final int rawCmdIndex,
                final Integer targetTag, final double x, final double y, final int[] selection ) {
            this.loop = loop;
            this.sequence = sequence;
            this.muleCreator = muleCreator;
            this.abilityName = abilityName;
            this.rawAbilLink = rawAbilLink;
            this.rawCmdIndex = rawCmdIndex;
            this.targetTag = targetTag;
            this.x = x;
            this.y = y;
            this.selection = selection;
        }

        boolean isMule() {
            return selection == null;
        }
    }

    private final List< Input > inputs = new ArrayList<>();

    /**
     * A MULE's {@code UnitBorn}.
     *
     * @param creatorTag the orbital named as creator, or null
     */
    public void onMuleBorn( final int loop, final Integer creatorTag ) {
        inputs.add( new Input( loop, inputs.size(), creatorTag, null, -1, -1, null, Double.NaN, Double.NaN, null ) );
    }

    /**
     * A command of the player.
     *
     * @param abilityName Scelight's ability name; may be null
     * @param rawAbilLink the raw ability link, -1 when unknown
     * @param rawCmdIndex the raw command index, -1 when unknown
     * @param targetTag the target unit, or null
     * @param x target x in tracker cells, NaN without one
     * @param y target y in tracker cells, NaN without one
     * @param selection tags of the selection
     */
    public void onCommand( final int loop, final String abilityName, final int rawAbilLink, final int rawCmdIndex, final Integer targetTag,
            final double x, final double y, final int[] selection ) {
        inputs.add( new Input( loop, inputs.size(), null, abilityName, rawAbilLink, rawCmdIndex, targetTag, x, y,
                selection == null ? new int[ 0 ] : selection.clone() ) );
    }

    /**
     * @param userId the player's user id: commands of other users are skipped
     * @return a listener that feeds a {@link ReplayCommandStream} into {@link #onCommand}
     */
    public ReplayCommandStream.Listener commandListener( final int userId ) {
        return new ReplayCommandStream.Listener() {
            @Override
            public void onCommand( final ReplayCommandStream.Command command ) {
                if ( command.getUserId() == userId )
                    TownhallCastCollector.this.onCommand( command.getLoop(), command.getAbilityId(), command.getRawAbilLink(), command.getRawCmdIndex(),
                            command.getTargetTag(), command.getX(), command.getY(), command.getSelection() );
            }
        };
    }

    /** Feeds the player's MULE births from the tracker events into {@link #onMuleBorn}. */
    public void collectMules( final IEvent[] trackerEvents, final int playerId ) {
        if ( trackerEvents == null )
            return;
        for ( final IEvent event : trackerEvents ) {
            if ( event == null || event.getId() != ITrackerEvents.ID_UNIT_BORN || !MULE.equals( text( event.get( "unitTypeName" ) ) ) )
                continue;
            final Integer owner = intOrNull( event.get( "controlPlayerId" ) );
            if ( owner == null || owner.intValue() != playerId )
                continue;
            final Integer index = intOrNull( event.get( "creatorUnitTagIndex" ) );
            final Integer recycle = intOrNull( event.get( "creatorUnitTagRecycle" ) );
            onMuleBorn( event.getLoop(), index == null || recycle == null ? null : Integer.valueOf( index.intValue() << 18 | recycle.intValue() ) );
        }
    }

    /**
     * Assigns the casts to the townhalls' timelines in loop order.
     *
     * @param townhalls the player's energy townhalls
     * @param baseBuild the replay's base build (nexus spells are decoded by raw id per build)
     * @return what was counted besides the casts
     */
    public Counts resolve( final List< EnergyTownhall > townhalls, final int baseBuild ) {
        final Map< Integer, EnergyTownhall > byTag = new HashMap<>();
        for ( final EnergyTownhall townhall : townhalls )
            byTag.put( Integer.valueOf( townhall.getTag() ), townhall );
        final List< Input > ordered = new ArrayList<>( inputs );
        Collections.sort( ordered, new Comparator< Input >() {
            @Override
            public int compare( final Input a, final Input b ) {
                if ( a.loop != b.loop )
                    return Integer.compare( a.loop, b.loop );
                if ( a.isMule() != b.isMule() )
                    return a.isMule() ? -1 : 1;
                return Integer.compare( a.sequence, b.sequence );
            }
        } );
        final Counts counts = new Counts();
        for ( final Input input : ordered ) {
            if ( input.isMule() )
                resolveMule( input, byTag, townhalls, counts );
            else
                resolveCommand( input, byTag, baseBuild, counts );
        }
        return counts;
    }

    /**
     * The creator casts the MULE when it can afford it. In a burst of MULEs from several selected orbitals the creator field does not
     * always name the caster (S06: one orbital named on 4 MULEs in 36 loops from 190 energy), so a creator that cannot afford it gives
     * way to the caster rule among the other orbitals; with none that can, the creator keeps it (a conflict).
     */
    private static void resolveMule( final Input input, final Map< Integer, EnergyTownhall > byTag, final List< EnergyTownhall > townhalls,
            final Counts counts ) {
        final EnergyTownhall creator = input.muleCreator == null ? null : byTag.get( input.muleCreator );
        final boolean creatorAlive = creator != null && creator.getTimeline().isAliveAt( input.loop );
        if ( creatorAlive && creator.getTimeline().canAfford( input.loop, TownhallEnergyRules.CAST_COST ) ) {
            cast( creator, TownhallAbility.MULE, input, true );
            return;
        }
        final EnergyTownhall chosen = CasterRule.choose( ofRace( townhalls, LarvaRace.TERRAN ), input.loop, TownhallEnergyRules.CAST_COST );
        if ( chosen != null ) {
            if ( creatorAlive )
                counts.mulesReassigned++;
            cast( chosen, TownhallAbility.MULE, input, false );
        } else if ( creatorAlive )
            cast( creator, TownhallAbility.MULE, input, true );
        else
            counts.mulesWithoutCaster++;
    }

    private static void resolveCommand( final Input input, final Map< Integer, EnergyTownhall > byTag, final int baseBuild, final Counts counts ) {
        final List< EnergyTownhall > selected = new ArrayList<>();
        boolean onlyTownhalls = input.selection.length > 0;
        for ( final int tag : input.selection ) {
            final EnergyTownhall townhall = byTag.get( Integer.valueOf( tag ) );
            if ( townhall == null )
                onlyTownhalls = false;
            else if ( townhall.getTimeline().isAliveAt( input.loop ) )
                selected.add( townhall );
        }
        if ( selected.isEmpty() )
            return;
        final TownhallAbility ability = abilityOf( input, selected.get( 0 ).getRace(), baseBuild );
        if ( ability == null ) {
            if ( onlyTownhalls && selected.get( 0 ).getRace() == LarvaRace.PROTOSS && input.targetTag != null
                    && input.rawAbilLink >= 0 && input.rawAbilLink != NexusAbilityIds.RALLY ) {
                counts.unknownSpells++;
                final String key = input.rawAbilLink + ":" + input.rawCmdIndex + ( input.abilityName == null ? "" : "/" + input.abilityName );
                final Integer old = counts.unknownSpellIds.get( key );
                counts.unknownSpellIds.put( key, Integer.valueOf( old == null ? 1 : old.intValue() + 1 ) );
            }
            return;
        }
        final List< EnergyTownhall > candidates = ofRace( selected, ability.getRace() );
        final EnergyTownhall caster = CasterRule.choose( candidates, input.loop, TownhallEnergyRules.CAST_COST );
        if ( caster == null )
            counts.unaffordable++;
        else // exact when no other selected townhall could have cast it
            cast( caster, ability, input, CasterRule.affordableCount( candidates, input.loop, TownhallEnergyRules.CAST_COST ) == 1 );
    }

    private static TownhallAbility abilityOf( final Input input, final LarvaRace race, final int baseBuild ) {
        if ( race == LarvaRace.TERRAN )
            return TownhallAbility.terranOf( input.abilityName );
        return NexusAbilityIds.of( baseBuild, input.rawAbilLink, input.rawCmdIndex );
    }

    private static List< EnergyTownhall > ofRace( final List< EnergyTownhall > townhalls, final LarvaRace race ) {
        final List< EnergyTownhall > result = new ArrayList<>();
        for ( final EnergyTownhall townhall : townhalls )
            if ( townhall.getRace() == race )
                result.add( townhall );
        return result;
    }

    private static void cast( final EnergyTownhall caster, final TownhallAbility ability, final Input input, final boolean exact ) {
        final double before = caster.getTimeline().addSpend( input.loop, TownhallEnergyRules.CAST_COST );
        caster.addCast( new TownhallCast( ability, input.loop, caster.getTag(), exact, before, input.targetTag, input.x, input.y ) );
    }

    private static Integer intOrNull( final Object value ) {
        return value instanceof Number ? Integer.valueOf( ( (Number) value ).intValue() ) : null;
    }

    private static String text( final Object value ) {
        return value == null ? null : value.toString();
    }
}
