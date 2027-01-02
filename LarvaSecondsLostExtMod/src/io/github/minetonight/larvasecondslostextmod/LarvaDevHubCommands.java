package io.github.minetonight.larvasecondslostextmod;

import java.awt.Component;
import java.awt.Container;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import hu.scelightapibase.gui.comp.IPopupIcon;

/**
 * E17-S05 and E23-S21 dev commands: {@code hub-state} (buttons, races, filter, section state, tooltip), {@code set-races zerg[,terran]},
 * {@code set-filter ladder|customs|mixed|archon}, {@code toggle-multi [expand|collapse]} and {@code hub-league [<league> [<tier>]|clear]} (Epic 27,
 * S14: works without the hub content). All need the hub content, which Scelight creates
 * lazily when the hub is first shown ({@code select Larva}).
 */
final class LarvaDevHubCommands {

    private static final String NOT_CREATED = "hub component not created yet (select Larva first)";

    private final LarvaSecondsLostModule module;

    private LarvaDevHubCommands( final LarvaSecondsLostModule module ) {
        this.module = module;
    }

    static void registerAll( final LarvaDevCommandRegistry registry, final LarvaSecondsLostModule module ) {
        final LarvaDevHubCommands c = new LarvaDevHubCommands( module );
        registry.register( c.hubState() );
        registry.register( c.setRaces() );
        registry.register( c.setFilter() );
        registry.register( c.toggleMulti() );
        registry.register( c.showHelp() );
        registry.register( c.hubLeague() );
    }

    /** Epic 27, S14: shows or sets the player's league of the hub, as the hub's boxes would. */
    private LarvaDevCommand hubLeague() {
        return new EdtCommand( "hub-league" ) {
            @Override
            LarvaDevCommandResult run( final List< String > args ) {
                if ( !args.isEmpty() ) {
                    final boolean clear = args.size() == 1 && "clear".equals( args.get( 0 ) );
                    final LarvaLeagueTier tier = clear ? null : parseLeague( args );
                    if ( tier == null && !clear )
                        return LarvaDevCommandResult.fail( "usage: hub-league [bronze..master 1-3 | gm | pro | clear]" );
                    LarvaHubLeague.set( tier );
                }
                final LarvaHubPageComp comp = module.getHubComp();
                return LarvaDevCommandResult.ok( "league=" + LarvaHubLeague.get() + ( comp == null ? ""
                        : " section=" + ( comp.isLeagueExpanded() ? "expanded" : "collapsed" ) + " toggle='" + comp.getLeagueToggle().getText() + "'" ) );
            }
        };
    }

    /** @return the league and tier of {@code plat 2}, {@code diamond 1}, {@code gm}, {@code pro}; null for anything else */
    static LarvaLeagueTier parseLeague( final List< String > args ) {
        if ( args.isEmpty() || args.size() > 2 )
            return null;
        final String name = args.get( 0 ).toLowerCase( java.util.Locale.ROOT );
        for ( final LarvaLeague league : LarvaLeague.values() ) {
            final boolean matches = league.name().toLowerCase( java.util.Locale.ROOT ).startsWith( name ) && name.length() >= 2
                    || league == LarvaLeague.GRANDMASTER && "gm".equals( name );
            if ( !matches )
                continue;
            if ( !league.isTiered() )
                return args.size() == 1 ? LarvaLeagueTier.of( league, 0 ) : null;
            try {
                return args.size() == 2 ? LarvaLeagueTier.of( league, Integer.parseInt( args.get( 1 ) ) ) : null;
            } catch ( final IllegalArgumentException e ) { // not a tier 1 to 3
                return null;
            }
        }
        return null;
    }

    private LarvaDevCommand hubState() {
        return new EdtCommand( "hub-state" ) {
            @Override
            LarvaDevCommandResult run( final List< String > args ) {
                final LarvaHubPageComp comp = module.getHubComp();
                if ( comp == null )
                    return LarvaDevCommandResult.fail( NOT_CREATED );
                final List< String > lines = new ArrayList< String >();
                for ( final String label : comp.getButtonLabels() )
                    lines.add( "button '" + label + "'" );
                lines.add( "tipTooltip '" + comp.getTipToolTip() + "'" );
                lines.add( "tipText '" + LarvaHubPageComp.MULTI_TIP_TEXT + "'" );
                for ( final LarvaRace race : LarvaHubPageComp.TARGET_RACES )
                    lines.add( "race " + race.getDisplayName() + " checked=" + comp.getRaceBox( race ).isSelected() + " enabled="
                            + comp.getRaceBox( race ).isEnabled() );
                lines.add( "size " + comp.getWidth() + "x" + comp.getHeight() + " showing=" + comp.isShowing() );
                return LarvaDevCommandResult.ok( stateText( comp ) + " buttons=" + comp.getButtonLabels().length, lines );
            }
        };
    }

    /** @return {@code races=zerg filter=ladder section=collapsed} */
    private static String stateText( final LarvaHubPageComp comp ) {
        return comp.getOptions() + " section=" + ( comp.isExpanded() ? "expanded" : "collapsed" );
    }

    private LarvaDevCommand setRaces() {
        return new EdtCommand( "set-races" ) {
            @Override
            LarvaDevCommandResult run( final List< String > args ) {
                final java.util.Set< LarvaRace > races = args.size() == 1 ? LarvaMultiAnalysisOptions.parseRaces( args.get( 0 ) ) : null;
                if ( races == null )
                    return LarvaDevCommandResult.fail( "usage: set-races <zerg|terran|protoss>[,<second race>]" );
                final LarvaHubPageComp comp = module.getHubComp();
                if ( comp == null )
                    return LarvaDevCommandResult.fail( NOT_CREATED );
                comp.setRaces( races );
                return LarvaDevCommandResult.ok( stateText( comp ) );
            }
        };
    }

    private LarvaDevCommand setFilter() {
        return new EdtCommand( "set-filter" ) {
            @Override
            LarvaDevCommandResult run( final List< String > args ) {
                final LarvaGameKindFilter filter = args.size() == 1 ? LarvaGameKindFilter.parse( args.get( 0 ) ) : null;
                if ( filter == null )
                    return LarvaDevCommandResult.fail( "usage: set-filter <ladder|customs|mixed|archon>" );
                final LarvaHubPageComp comp = module.getHubComp();
                if ( comp == null )
                    return LarvaDevCommandResult.fail( NOT_CREATED );
                comp.setFilter( filter );
                return LarvaDevCommandResult.ok( stateText( comp ) );
            }
        };
    }

    /** {@code toggle-multi [expand|collapse]}: opens or closes the multi analysis section, as a click on its toggle. */
    private LarvaDevCommand toggleMulti() {
        return new EdtCommand( "toggle-multi" ) {
            @Override
            LarvaDevCommandResult run( final List< String > args ) {
                final LarvaHubPageComp comp = module.getHubComp();
                if ( comp == null )
                    return LarvaDevCommandResult.fail( NOT_CREATED );
                if ( args.isEmpty() )
                    comp.getSectionToggle().doClick();
                else if ( "expand".equals( args.get( 0 ) ) || "collapse".equals( args.get( 0 ) ) )
                    comp.setExpanded( "expand".equals( args.get( 0 ) ) );
                else
                    return LarvaDevCommandResult.fail( "usage: toggle-multi [expand|collapse]" );
                return LarvaDevCommandResult.ok( stateText( comp ) );
            }
        };
    }

    /** {@code show-help [hide]}: opens (or closes) the help popup of the hub's help icon, as a click on it would. */
    private LarvaDevCommand showHelp() {
        return new EdtCommand( "show-help" ) {
            @Override
            LarvaDevCommandResult run( final List< String > args ) {
                final LarvaHubPageComp comp = module.getHubComp();
                if ( comp == null )
                    return LarvaDevCommandResult.fail( NOT_CREATED );
                final IPopupIcon icon = findPopupIcon( comp );
                if ( icon == null )
                    return LarvaDevCommandResult.fail( "no help icon in the hub" );
                if ( !args.isEmpty() && "hide".equals( args.get( 0 ) ) ) {
                    icon.hidePopup();
                    return LarvaDevCommandResult.ok( "help popup hidden" );
                }
                final Component source = (Component) icon;
                icon.showPopup( new MouseEvent( source, MouseEvent.MOUSE_PRESSED, System.currentTimeMillis(), 0, 1, 1, 1, false ) );
                return LarvaDevCommandResult.ok( "help popup shown" );
            }
        };
    }

    private static IPopupIcon findPopupIcon( final Container parent ) {
        for ( final Component child : parent.getComponents() ) {
            if ( child instanceof IPopupIcon && child.getClass().getName().endsWith( "HelpIcon" ) )
                return (IPopupIcon) child;
            if ( child instanceof Container ) {
                final IPopupIcon found = findPopupIcon( (Container) child );
                if ( found != null )
                    return found;
            }
        }
        return null;
    }

    private abstract static class EdtCommand implements LarvaDevCommand {
        private final String name;

        EdtCommand( final String name ) {
            this.name = name;
        }

        abstract LarvaDevCommandResult run( List< String > args );

        @Override
        public String getName() {
            return name;
        }

        @Override
        public boolean runsOnEdt() {
            return true;
        }

        @Override
        public LarvaDevCommandResult execute( final List< String > args ) {
            return run( args );
        }
    }

}
