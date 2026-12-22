# Epic 28 — Income difference lanes

| | |
|---|---|
| **Branch** | `epic28-income-delta` (from `main`; Epic 27 waits on `epic27-clean-corpus`) |
| **Asked** | 2026-12-22, the maintainer: "income difference, with heatmap, below the resources lines, same layout. positive delta is shades of green, negative delta is shades of orange. two lines for minerals income delta and gas income delta … for 1v1 and the lines are for both players … nothing is rated … on mouse over show the enemy workers and income, as well as our. a base to start is the resource collection rate in base scelight." |
| **Status** | S01–S06 done (2026-12-22) |

Written for the agents that implement the epic and for the maintainer who reviews it.

## 1. Goal

Every player block of a 1v1 replay page gets two more thin lanes under its three resource lanes: **Minerals income difference** and **Gas income difference**. Each lane shows, over the game, whether the player collected more (green) or less (orange) than the opponent, the shade deepening with the size of the gap. It describes the game state; nothing is ranked or rated.

## 2. Decisions (taken by the agent, the maintainer was away: review them)

| # | Decision | Why |
|---|---|---|
| D-1 | The income is the `PlayerStats` collection rate (`mineralsCollectionRate`, `gasCollectionRate`, per game minute): the numbers of Scelight's *Resource collection rate* chart. | The maintainer's base; the module already reads them (Epic 24). |
| D-2 | A window per sample, as the bank lanes: from a sample's loop to the next one (7.1 s), the last sample opens none. The opponent's value is its sample at the same loop (the game writes both at once), else its latest earlier sample. | Same time grid as the resource lanes above. |
| D-3 | **Under review (2026-12-22): the maintainer leans to absolute differences; see the open question below.** The shade follows the gap as a share of the higher of the two incomes: under 10% even (no fill, the track shows), also any gap under 60 per minute (about one worker's income; the rate moves by a worker's trip, which flickered the first minute and the gas lanes), 10% to 25% light, 25% to 50% medium, 50% and more deep; green when the player collects more, orange when less. | A relative gap reads the same early (600 against 900) and late (2,400 against 2,700 is small); both players see the same shade, mirrored. Absolute numbers are in the tooltip. |
| D-4 | Neighbouring windows of one shade paint as one rectangle, but every window keeps its own tooltip. | The rectangles stay calm; the hover gives the numbers of that moment. |
| D-5 | Tooltip: the lane, the window's time, both players' income and workers (the block's player first), the difference with its percent: `Minerals income 4:00–4:07`, `A 2,410 per minute, 44 workers`, `B 2,090 per minute, 38 workers`, `difference +320 per minute (+15%)`; the percent is the player's income against the opponent's, `(own − opponent) / opponent`, so the same moment reads +100% for the player who collects twice as much and −50% for the other (maintainer, 2026-12-22); no percent when the opponent collects nothing. Workers are the active workers of the sample (all workers, also in the gas lane). | The maintainer: "show the enemy workers and income, as well as our"; impersonal texts name the players. |
| D-6 | Only games with exactly two players with samples; team games, observers' games and single-player replays show no delta lanes. | "for 1v1". |
| D-7 | Labels `Minerals income difference` / `Gas income difference` ("difference", not "delta", so every player understands it; maintainer, 2026-12-22), shortened to `Minerals difference`, then `Minerals`, when the label column is narrow. No ranking, no value. | "nothing is rated". |
| D-8 | The lanes belong to the player's resource lanes model (one more part of the same block), 4 px below the gas lane, the same 8 px lanes on 16 px rows. | "below the resources lines, same layout"; heights stay in one place. |
| D-9 | Colors: green 165,214,167 / 102,187,106 / 46,125,50; orange 255,204,128 / 255,152,0 / 230,81,0; the same on the dark theme (areas keep their hues, as the bank levels). | Shades of green and orange, readable on both tracks. |
| D-10 | A golden of the delta segments over the fixture replays (`ant TEST_GOLDEN_INCOME`, `test/golden/epic28-income.txt`). | The same steps as the resource heat map (Epic 24 S08). |


## Open question (2026-12-22)

- **OQ-1: shade by absolute or relative difference?** Today D-3 shades by the gap over the higher income: 10%, 25% and 50% below the higher income, which is +11%, +33% and +100% above the lower one, so both players get the same shade, mirrored. Options: (a) keep it; (b) shade by the absolute gap per minute, in steps of a few workers' income, the same steps for minerals and gas; (c) shade by the percent of the opponent's income with the same steps up and down (+50% and −50%), which is not mirrored.

## 3. Stories

| Id | Story | Status |
|---|---|---|
| E28-S01 | Delta levels, windows and lane builder (`resources/IncomeDeltaLevel`, `IncomeDeltaLane`, `IncomeDeltaLaneBuilder`; workers in `ResourceSample`) | done |
| E28-S02 | Page model: `LarvaIncomeDeltaLanesModel` and its builder (1v1 pairing, titles, tooltips), attached to `LarvaResourceLanesModel` | done |
| E28-S03 | Painter and layout: `LarvaIncomeDeltaLanePainter`, called by `LarvaResourceLanePainter` (heights included), palette colors | done |
| E28-S04 | Dump and golden: `LarvaIncomeDeltaDumpCli`, `GOLDEN_INCOME_RUN`, `TEST_GOLDEN_INCOME`, `GOLDEN_INCOME_REGENERATE` | done |
| E28-S05 | Help and legends describe the lanes | done |
| E28-S06 | Checks: `ant TEST`, every golden target, a look at the page in Scelight | done |

### E28-S01 Delta levels, windows and lane builder

**Done when:** `IncomeDeltaLevel.of(own, opponent)` gives the seven shades with the limits of D-3 (inclusive lower limits; both 0 → even); `IncomeDeltaLaneBuilder.build(kind, own, opponent)` gives one window per own sample but the last, paired by D-2, merged into segments by shade; tests cover the limits, the pairing (same loop, earlier loop, none), merging and empty input.

### E28-S02 Page model

**Done when:** `LarvaResourceLanesModelBuilder.build(report)` attaches a `LarvaIncomeDeltaLanesModel` to both players of a 1v1 and none otherwise; the tooltips read as D-5; tests cover a 1v1, a team game and a player without workers.

### E28-S03 Painter and layout

**Done when:** the two lanes paint under the gas lane (track, green or orange fills, none for even), one hotspot per window; `LarvaResourceLanePainter.heightOf` includes them, so the page's height is right for Zerg and Terran/Protoss blocks; a pixel test checks the colors and the hotspots.

### E28-S04 Dump and golden

**Done when:** `ant TEST_GOLDEN_INCOME` passes over `queensMoved/`, `injectsQueued/` and `tp-fixtures/`; the other goldens are unchanged.

### E28-S05 Help

**Done when:** the module help and the three legends describe the two lanes, the shades and the tooltip, without "you".

### E28-S06 Checks

**Done when:** `ant TEST` (Java 17) and the six golden targets pass; the page is checked by eye.

## 4. Results (2026-12-22)

- `DISPLAY=:0 ant TEST` (Java 17): OK, 891 tests (new: `IncomeDeltaLevelTest`, `IncomeDeltaLaneBuilderTest`, `LarvaIncomeDeltaLanesModelBuilderTest`, `LarvaIncomeDeltaLanePainterTest`).
- `ant TEST_GOLDEN_INCOME` passes on the new `test/golden/epic28-income.txt`: the 7 1v1 fixture games, 14 players, 986 segments; every player's lanes are the exact mirror of the opponent's. The six older golden targets (`MULTI`, `SCENARIO`, `SUPPLY`, `PRODUCTION`, `RHYTHM`, `RESOURCES`) pass unchanged.
- The one-worker floor (D-3) came from the first dump: without it the first minute flickered between even and the light shades (gaps of 42 and 56 per minute, a worker's trip), and so did the gas lanes around 2:30 (±22).
- Checked by eye in Scelight through the dev channel (`page-snapshot` of `2026-07-03 - (T)CookieMan VS (Z)Scorpion`, dark theme): both blocks show the two lanes 4 px under the gas lane, above the block's time axis; the Zerg block shows deep green gas early, then deep orange gas and green minerals, and the Terran block shows the mirror.
