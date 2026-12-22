# Replay corpus: coverage and known biases (2026-12-21)

Input for a possible corpus epic. Counts are player-games from the manifests in `benchmark-data/manifests/` (canonical MMR buckets,
elite-7000-full, tp-matchups); leagues by MMR-Ranges season 69, by the player's server. 2,223 unique replays.

## Coverage

- Servers (where known): Europe 2,210, Americas 1,171, Korea 140. Cells (matchup x league, silver to GM, 54 in all) with 20+
  player-games: Europe 42, Americas 18, Korea 0. Enough for bands per league and matchup, not per server.
- League and server are confounded: silver to plat is mostly Europe, masters in the Zerg matchups mostly Americas.
- Zerg pro is Reynor and Serral only (430 games), with no server recorded.
- Thinnest: PvP masters and GM (19 each); TvP, TvT, PvT masters (21-22). Bronze: 2.

## Few accounts carry the low Zerg leagues

- Three European Zerg accounts supply 197 of the 279 ZvT and ZvP games from silver to plat (71%); one alone 49 of 58 ZvP plat.
- In part or all of their games the replay records highest league Master while the MMR is silver to plat (off-race, return or smurf:
  not known). They are not uniformly better than their league, but they do differ: ZvT plat 4th queen 4:49 against 6:22 for the others.
- PvT has the same pattern: one player has 47 of 51 plat games, one 31 of 43 silver games.

## MMR to league tiers

- The limits are per server (Master 3 starts at 4240 Americas, 4280 Europe, 4760 Korea), so a league is a rank within its server,
  not equal skill across servers.
- One season's limits (69) are applied to every replay, old patches included. Not checked: how far the limits moved.
- GM means "MMR above Master 1", not the real top-200 rank.
- Tiers 1/2/3, ladder player-games: masters 193/160/175, dia 202/64/462, plat 283/173/125, gold 138/108/126, silver 240/138/25.
  The Zerg corpus was collected in 1,000-MMR buckets starting at 2,000, filled to 300 games each, which explains the missing low silver
  and probably the diamond 2 hole (about 3,500 to 3,950).

## Age (2026-12-21)

- 418 of the 2,223 replays are from 2026 (Zerg ladder: 90 of 1,200, back to 2017). 211 ladder player-games are Random players.
- Neither age (before or after 5.0.14) nor server (Europe or Americas) shifted the median times of 44 and 55 workers and 100 supply.
- 12 workers in 2026: 1 January to 21 June and from 7 October (5.0.17). 8 workers only in between (5.0.16). The corpus has nothing from 5.0.17 yet.
- SpawningTool for 5.0.17 so far (to 2026-12-20): 94 usable ladder replays, about 40 a month, mostly Americas, gold to dia. January to June: about 155 usable
  ones not held yet, nearly all plat. 2026 alone reaches about 960 player-games of the 2,430 an even corpus needs.
- 5.0.17 games show no clear shift against the older 12-worker games at 44 and 55 workers and 100 supply.

The plan and the open questions: [prompts/epic27-clean-corpus-bands.md](../prompts/epic27-clean-corpus-bands.md).
