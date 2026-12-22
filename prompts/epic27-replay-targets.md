# Epic 27: replays to download (2026-12-22)

What the corpus still needs, under the rules of [epic27-clean-corpus-bands.md](epic27-clean-corpus-bands.md) §0.2. Made from the corpus plus the measured
5.0.17 replays. No names or account ids. Rebuild it after each batch of downloads.

## Which games count

- 1v1 **ladder**, two humans, 4:00 or longer, Europe or Americas.
- Played **26 November 2024 to 21 June 2026, or from 7 October 2026**. Nothing from 22 June to 6 October 2026 (8 workers).
- Both players' **MMR at most 300 apart**; neither player on Random.
- **At most 3 games per player** in one matchup: a player may give no more than 10% of a cell. Many different players matter more
  than many games.
- One game fills both players' cells: a ZvT game in masters 2 counts for ZvT masters and TvZ masters.

## What is missing

Players still needed per tier (3, 2, 1), aiming at 5 players per tier and 15 in GM. "(NA)" or "(EU)": the other server already
has more than 65% of the cell's players, so prefer this one. `ok`: the cell passes and every tier has 5 players.

| Games | Silver | Gold | Plat | Dia | Masters | GM |
|---|---|---|---|---|---|---|
| **ZvT** | T3: 5 (NA) | T2: 2 (NA) | T2: 1 (NA) | T2: 1 | T3: 1, T2: 3, T1: 1 (NA) | 3 players |
| **ZvP** | T3: 5 (NA) | T3: 1 (NA) | T3: 1, T2: 3, T1: 1 (NA) | T3: 1, T2: 1 (NA) | T3: 2, T2: 1, T1: 1 | 9 players |
| **ZvZ** | T3: 5, T2: 1 | T2: 1 (NA) | ok | T1: 2 (NA) | T3: 3, T2: 5, T1: 3 (EU) | 12 players (EU) |
| **TvT** | T3: 2 (NA) | ok | ok | T2: 2, T1: 3 (EU) | T3: 1, T2: 2 (NA) | 8 players |
| **TvP** | T3: 4, T2: 2 (NA) | T3: 1 (NA) | T3: 2, T2: 3, T1: 2 (NA) | T2: 4, T1: 3 (NA) | T3: 1, T2: 4, T1: 2 | ok |
| **PvP** | T3: 2 (NA) | T1: 1 (NA) | T3: 4, T2: 1 (NA) | T2: 5, T1: 4 (NA) | T3: 4, T2: 4 (EU) | 10 players |

**First:** masters and GM in every matchup (almost nothing from 5.0.14 on), then diamond 1 and 2, then silver 3.

## MMR per tier (season 69 limits)

| Tier | Europe | Americas |
|---|---|---|
| GrandMaster | 5005+ | 4954+ |
| Master 1 | 4764–5004 | 4716–4953 |
| Master 2 | 4522–4763 | 4478–4715 |
| Master 3 | 4280–4521 | 4240–4477 |
| Diamond 1 | 3947–4279 | 3867–4239 |
| Diamond 2 | 3613–3946 | 3493–3866 |
| Diamond 3 | 3280–3612 | 3120–3492 |
| Platinum 1 | 3133–3279 | 2987–3119 |
| Platinum 2 | 2987–3132 | 2853–2986 |
| Platinum 3 | 2840–2986 | 2720–2852 |
| Gold 1 | 2707–2839 | 2587–2719 |
| Gold 2 | 2573–2706 | 2453–2586 |
| Gold 3 | 2440–2572 | 2320–2452 |
| Silver 1 | 2227–2439 | 2107–2319 |
| Silver 2 | 2013–2226 | 1893–2106 |
| Silver 3 | 1800–2012 | 1680–1892 |
