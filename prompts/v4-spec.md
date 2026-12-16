lets make version 4 of the mod.

# goal
asses the terran and protoss performance:
townhall energy usage
production uptime

We keep and apply the milestones for workers and supply.
We keep and apply the supply management lane.

there will be no larva usage gap lane, as it will be visible in the production uptime lanes. 

# visualisation: 
all rails are thin rails like the queen injects rail.


## townhalls - thin rails like injects rails.
yellow rectangle when the energy of the townhalls is more than 50. 
red rectangle when energy is 200.
we calculate the potential energy missed per townhall and that is demonstrated to the player as text.

the different abilities used by townhalls are shown with colored ticks on the rails and mouse over shows text ability was used.


## groupings of the production buildings
all townhalls are shown one after the other,
then all one type of production are shown one after the other (eg barracks)
then next production, eg factories. 
and so on. 
production types are inside a collapser/accordion containers so that the page is not bloated by 12 barracks or 20 gateways and so on.
above the collapser there is an aggregation bar (OR-ed) that demonstrates overview of the building type uptime visually, and supported by a line of text on the page. 



# clarification about terran reactors: 
additional lane below the main lane with no space between the two. if an addon dies but the building lives, only the second lane is interrupted. 
an addon can be unassigned from a building and assigned to another (normal build order for terran): that is visible with just stopping the attached lane from one building and starting it for another building. same if a building is built next to an addon.

the important metric of an addon is the uptime: if a reactored building does not produce two units, then the reactor is rendered unused and that reduces the production uptime of the player.

# ranking or terran and protoss players
we do rank them.
the milestones table is ranked. 
the supply management is ranked as in epic 21.
the production time and energy usage might be ranked by games phases (early, mid, late, end game) and that needs research which you the ai agent will do.
suggest what else demonstrates players skill levels.

if needed, download and use games of stats, maxpax, hero and showtime as protoss pro players, clem, maru and byun as terran pro players. 

we only focus on PvZ and TvZ stats, not PvT and mirror matches are ranked and considered for this version. 

# Multi analysys page
the larva hub page needs a little rework: 
the open replay and analyze latest replay remain as is.
then the multi replay page is inside a collapser:

checkboxes up to to selections, by default zerg and cannot have nothing selected.
target race(s): [] Zerg [] Terran [] Protoss

then three radios: 
filter: () ladder () customs () mixed

then the button 
Multi analyze replays

## behavior for the second player of the multi analysis:
the first player is of the race(s) selected in the checks that has the most games.
the second player is the one with most games of the race of the second check, if selected. 
if no second race selected, then it is another player with the most games in the selected replays list. 