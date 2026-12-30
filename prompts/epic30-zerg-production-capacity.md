# Epic 30 — Zerg production capacity

| | |
|---|---|
| **Branch** | `epic30-zerg-production` (from `main`; Epic 27 waits on `epic27-clean-corpus`) |
| **Asked** | 2026-12-26, the maintainer, on the proposal to add a Zerg production capacity row: "yes. use the real larva generation for the player from their own game and calculate if they have more income than the units and drones they are producing. like hydra ling bane, or roach hydra or whatever. make two things: heatmap row with +-5 stages above and below 100%. thus zergs and i can learn when their productions falls behind their droning and income. make a row in the metrics table. that will be new release 4.6 and the new bands rankings will move for 4.7 once we complete the replays collection process (slow as we are throttled by the websites). ask me open questions, make a new epic about the zerg production." |
| **Release** | **4.6** (maintainer, 2026-12-26). Epic 27's new bands move to **4.7**. |
| **Status** | 4.6 released on 2026-12-26 (pushed by the maintainer, smoke check OK). The 4.7 ranking (§9): S10–S13 done on `epic30-capacity-ranking`, S14 waits for Epic 27. Decisions made while building: §7; the measured flicker of the 60 s lane: §8. |

Written for the agents who implement the epic and for the maintainer who reviews it.

## 1. Goal

Zerg players learn **when their production falls behind their droning and their income**. Terran and Protoss already have *Production capacity [%]* (Epic 23, P5). This epic gives Zerg the same idea, built on what limits Zerg production: larva.

Two things on the replay page of every Zerg player:

1. **A heat map lane, *Production capacity*.** Over the whole game it shows whether the larva the player's own hatcheries and queens produce, spent on the player's own unit mix, could keep up with the income. 100% is the balance. Five shades lie below it (production behind the income) and five above it (more larva than money).
2. **A row in the Zerg phase table, *Production capacity [%]*,** per phase, written like the Terran and Protoss row (`84% (under)`, `118% (over)`). In 4.6 it shows the value only. Its ranking comes with Epic 27's bands in 4.7.

## 2. How Terran and Protoss do it (the model to follow)

`production/ProductionCapacity.java`, P5 of Epic 23:

- Every production slot counts the loops it was **available**: producing, busy with something else (a morph or an add-on), or idle. Lifted-off time does not count, and neither does time at maximum supply. A reactor is a second slot.
- Each slot has a **cost rate**: the cost of what the building actually made, divided by the loops that took. A building that made nothing uses its group's default unit (`default.*` in `larva-train-times.properties`). A warp gate uses its cooldown.
- **Production capacity = Σ available loops × rate ÷ income in the window.** Income is minerals plus gas collected (`PlayerStatsSamples.incomeIn`).
- Ranking: the distance from the pro median (`capacitytarget.*`).

## 3. What changes for Zerg

A larva is used up the moment it is spent. The egg does not block the hatchery the way a unit in production blocks a barracks. So Zerg capacity is a count of larva times a cost per larva, not slot time times a rate:

**capacity = larva in the window × cost per larva (+ the share the open questions decide)**

### 3.1 Facts in the code today

| Fact | Where |
|---|---|
| A hatchery spawns a natural larva every 240 loops (10.7 s) while it holds fewer than 3. An inject pops 3 larva after 641 loops. | `LarvaGameClock.LARVA_SPAWN_LOOPS`, `INJECT_CYCLE_LOOPS` |
| Larva births per hatchery (natural and injected), the natural larva missed at the cap, and the inject larva missed, all per phase | `LarvaReplayAnalyzer`, `LarvaPhaseStats` (`totalSpawnedLarvaCount`, `missedLarvaCount`, `missedInjectLarvaCount`) |
| Every `Larva → Egg` (the larva was spent), overlords included. The egg keeps the larva's tag. **What the egg became is not recorded yet.** | `rhythm/EggStart`, `rhythm/LarvaLifeCollector` |
| Income per window, from the `PlayerStats` collection rates | `production/PlayerStatsSamples.incomeIn` |
| The resource lanes' time grid: one window per `PlayerStats` sample (7.1 s) | `resources/ResourceLaneBuilder` |
| Unit costs per base build (`cost.<Unit>=<baseBuild>:<minerals>/<gas>`): **35 Terran and Protoss entries, no Zerg** | `larva-train-times.properties`, `production/TrainTimeTable` |
| The Terran and Protoss row and its words: `Production capacity [%]`, `118% (over)`, `84% (under)` | `LarvaTerranProtossTableViewModels`, module help |

### 3.2 Proposed definitions (defaults; §4 asks about the open parts)

- **Larva in the window** (OQ-1, decided): the larva the player's hatcheries actually gave, natural and injected, by their birth loops. A player who sits on 3 larva stops the natural spawn, so the value drops although larva wait. The tooltip therefore shows the larva on hand at the end of the window, so the reader sees why.
- **Cost per larva:** the player's own mix. It is the cost of what the eggs became, with any morph that follows added to the larva it came from (OQ-2), divided by the eggs:
  - a drone is 50, a zergling pair 50, an overlord 100, a roach 100, a hydralisk 150;
  - a zergling pair that becomes two banelings is 50 + 2 × 50 = 150 per larva.
  - The heat map takes the eggs of its own trailing window. Without eggs there, it takes the phase's eggs, then the game's, then a drone's 50. The table takes the phase's eggs.
- **What is compared** (OQ-3, decided): larva capacity ÷ (income − spending that uses no larva in the same window: queens, buildings, tech, upgrades). 100% means the larva can spend exactly the money left. When the money left is 0 or less, the window reads *no income left* and has no shade.
- **The heat map's window** (OQ-4, decided): one tooltip per 7.1 s sample window, as on the resource lanes. Each window shows the trailing 60 s up to its end, because 7 s hold only a few larva. The first minute uses the time since the game started.
- **Shades** (OQ-5, decided, widening steps): even from 95% to 105% (no fill).
  - Below, five oranges: 85–95%, 70–85%, 55–70%, 40–55%, under 40%.
  - Above, five greens: 105–120%, 120–140%, 140–170%, 170–200%, over 200%.
  - The maintainer chose the limits 95, 85, 70, 55 and 105, 120, 140, 170. The fifth limit per side (40%, 200%) is this file's proposal for "5 stages": review.
- **Colors:**
  - below 100% in oranges (production behind the income);
  - above 100% in greens;
  - the even band unfilled, so the track shows.

  This continues the difference lanes' palette with a fifth shade per side, the same on both themes.
- **Placement:** in the Zerg player block, directly under the *Larva spent* lane, as an 8 px lane on a 16 px row. The supply rail's height includes it.
- **Tooltip** (impersonal, units named), for example:
  - `Production capacity 8:00–8:07`
  - `larva in the last 60 s: 15 (9 natural, 6 injected), 2 on hand`
  - `cost per larva 92 (drones, roaches, overlords)`
  - `capacity 1,380 per minute, income left for larva 1,640 per minute: 84% (under)`
  - `income 1,890 per minute, 250 per minute spent without larva (queens, buildings, tech, upgrades)`
- **Table row:** `Production capacity [%]` in the Zerg phase table, after the larva rows, with the same formatting as Terran and Protoss.
  - The multi page gets the row too, pooled like the Terran and Protoss one: Σ capacity ÷ Σ income.
  - No ranking row until 4.7.

## 4. Decided questions (maintainer, 2026-12-26)

| # | Question | Decided |
|---|---|---|
| OQ-1 | Which larva count as capacity? | **Only larva actually born** (natural and injected). The agent's default, the cap included, was not taken. |
| OQ-2 | Morphs that need no larva (baneling, ravager, lurker, brood lord, overseer) | **Their cost is added to the larva they came from.** |
| OQ-3 | What is 100%? | **Income left for larva:** capacity ÷ (income − queens, buildings, tech, upgrades). |
| OQ-4 | The heat map's trailing span | **60 s** |
| OQ-5 | Shade steps | **Widening steps:** 95, 85, 70, 55 below and 105, 120, 140, 170 above; even band 95–105%. The fifth limit per side (40%, 200%) is open for review. |

## 5. Stories

| Id | Story | Status |
|---|---|---|
| E30-S01 | Zerg costs in `larva-train-times.properties`: every larva unit (the zergling pair as one entry), the queen and the morphs (baneling, ravager, lurker, brood lord, overseer), per base build, checked against the game data the table already uses; `TrainTimeTableTest` cases | done |
| E30-S02 | What each egg became: the egg tag's next type change gives the unit (a zergling egg gives a pair). A cancelled egg counts nothing. An egg killed before it hatched takes the window's mix. A later morph of that unit adds its cost to the larva (OQ-2). Tests on the fixture replays (`queensMoved/`, `injectsQueued/`). | done |
| E30-S03 | Larva born per window and per phase (OQ-1): the births already assigned to each hatchery, split natural and injected; the larva on hand at a loop | done |
| E30-S04 | `ZergProductionCapacity`: `capacityIn(from, to)`, the cost per larva, the comparison of OQ-3 (spending without larva from unit inits, queen births and research events), the ratio per phase and per trailing window; unit tests with hand-made timelines | done |
| E30-S05 | Heat map lane: levels (OQ-5), lane builder on the sample grid (OQ-4), page model, painter under *Larva spent*, palette, tooltip, hotspots, heights; pixel test | done |
| E30-S06 | Table rows: replay page (`LarvaPhaseTableViewModels`) and multi page (pooled, `LarvaAggregator`); dumps; the view and multi goldens regenerate only for the new row | done |
| E30-S07 | Dump and golden of the lane over the fixture replays (`ant TEST_GOLDEN_ZERG_CAPACITY`) | done |
| E30-S08 | Help and the Zerg legend describe the lane, the shades, the tooltip and the row, without "you" | done |
| E30-S09 | Checks: `ant TEST`, every golden target, a look at the page in Scelight; release 4.6 by RELEASING.md (the maintainer pushes). Epic 27's notes and documents now say 4.7. | done |

## 6. Not in this epic

- A ranking of the row: the maintainer made it a ranked metric for 4.7 (2026-12-26), with Epic 27's corpus and bands.
- Terran and Protoss: their capacity stays as it is.

## 7. Decisions made while building (2026-12-26)

- **D-1 Money for larva by the accounting identity.** Income left for larva = what was spent on eggs and morphs + the change of the bank. That equals income − spending without larva, but uses only exact replay numbers: the egg and morph costs of the train-time table and the bank of the stats samples (interpolated linearly between samples). The income in the tooltip is the trapezoid of the collection rates; the spending without larva shown there is income − money for larva.
- **D-2 Charges at spend time.** An egg is charged at the loop its larva became an egg, a morph at the loop the cocoon started, whatever it became later. A cancelled egg or morph is refunded by the game and charges nothing; a killed egg costs the cost per larva of the span (its unit is unknown). Eggs and cocoons still open at the end are charged.
- **D-3 Morph costs are not per larva.** A morph adds its cost to the mix of its span (OQ-2): cost per larva = (egg costs + morph costs) ÷ eggs with a known unit. A baneling morph in a span with no eggs therefore raises the next fallback, not a larva of its own.
- **D-4 Natural and injected larva** come from the births per hatchery (`LarvaLife.creatorTag`) and the inject bursts of `InferredInjectDetector` (3 births within 8 loops = 3 injected). The start larva at loop 0 count as natural.
- **D-5 Lane windows** are the stats sample windows (160 loops); each shows the trailing 1,344 loops (60 s, `ZergCapacityLane.TRAILING_LOOPS`) up to its end, clipped at 0. No window starts at or after the player's end. Neighbouring windows of the same shade merge into one painted segment; each window keeps its own hover.
- **D-6 Fallback cost per larva**: the span's own eggs, else the phase's, else the game's, else a drone's 50. The tooltip marks a fallback.
- **D-7 The row on the multi page** pools Σ capacity ÷ Σ money for larva over the player's games in the phase; `n/a` when the pooled money is 0 or less.
- **D-8 Row height.** The lane sits on a 20 px row under *Larva spent* (the design said 16 px), so its right-aligned label fits.
- **Known gap:** the larva given back by a cancelled egg is not followed again by `LarvaLifeCollector` (pre-existing; rare).
- Tools: `LarvaZergCapacityDumpCli` (phases and segments, `--windows` for the raw windows); `ant TEST_GOLDEN_ZERG_CAPACITY` over queensMoved, injectsQueued and the T/P fixtures. Spike scripts in `knowhow/epic30-zerg-spike/`.

## 8. Measured: the 60 s lane flickers (open for the maintainer)

Over about 160 sample Zerg games (14,881 windows, silver to pro):

| Trailing span | Windows whose shade differs from the previous one | Median jump of the ratio |
|---|---|---|
| 60 s (built) | 65% | 13 points (p90 53) |
| 90 s | 59.5% | |
| 120 s | 54% | |
| 180 s | 46% | |

- The noise comes mostly from the bank term: saving for a building or tech grows the bank and reads as under for that minute. A variant with the bank only flickers the same. Capacity ÷ raw income halves it (47%, median 7 points) but is not OQ-3's measure.
- The phase values separate the leagues: Early medians silver 88%, gold 94%, plat 91%, dia 97%, masters 98%, GM 98%, pro 102%; Mid medians from silver 82% to pro 96%. So the table row carries signal for the 4.7 bands.
- Options: keep 60 s (each minute's truth, noisy); 120 s (calmer, slower to show a change); wider shade limits; or both. The span is one constant (`ZergCapacityLane.TRAILING_LOOPS`).

## 9. The ranking for 4.7 (maintainer, 2026-12-26: "add production capacity for zerg as rated metric for 4.7")

Measured on the current band corpus (`benchmark-data/tmp/bands-replays.tsv`, 1,630 Zerg player-games, silver to pro; `LarvaPhaseRateDumpCli` now writes `capacity,moneyForLarva` per phase; spike `knowhow/epic30-zerg-spike/zcap_rank.py.txt`). Distance = |ratio − pro median| per mille, lower is better (as Terran and Protoss):

| Matchups | Phase | Pro median | Distance medians silver, gold, plat, dia, masters, GM, pro | Steps not improving | rho with MMR |
|---|---|---|---|---|---|
| All | Early | 99% | 97, 76, 65, 58, 58, 44, 34 | 1 | −0.23 |
| All | Mid | 96% | 152, 82, 73, 76, 63, 60, 52 | 1 | −0.19 |
| All | Late | 102% | 253, 138, 125, 72, 74, 65, 41 | 1 | −0.21 |
| ZvT | Early / Mid | 100% / 95% | 108 … 34 / 158 … 50 | 1 / 0 | −0.20 / −0.24 |
| ZvP | Early / Mid | 99% / 95% | 103 … 27 / 171 … 45 | 1 / 1 | −0.27 / −0.23 |
| ZvZ | Early / Mid | 97% / 101% | 93 … 40 / dia 65 … 37 | 1 / 1 | −0.22 / −0.25 |

- The league medians separate cleanly, but the correlation with MMR stays under the 0.30 of the Terran and Protoss rule (OQ-17 of Epic 23) everywhere. The ranked Zerg metrics reach −0.40 to −0.75 (larva missed, larva gap) and +0.25 to +0.75 (larva generated) on the same games.
- Other forms correlate less: the shortfall alone (−0.04 to −0.25), the plain ratio (0.00 to +0.23). The two-sided distance is the best form.
- The target barely matters: the pro median and 100% give the same picture.
- **Decided (maintainer, 2026-12-26):**
  - **Keep the rule:** a phase is ranked only where it passes Epic 23's rated-set rule (medians with at most one step not improving over 3+ leagues, rho with MMR ≤ −0.30). The band tool decides at each regeneration, so Epic 27's corpus may rank phases that today's does not.
  - **One band per phase** over all Zerg matchups (keys `capacitydist.<PHASE>`, `capacitytarget.<PHASE>` in `larva-benchmark-bands.properties`).
  - **Phases Early, Mid and Late.**

| Id | Story | Status |
|---|---|---|
| E30-S10 | `LarvaPhaseRateDumpCli` writes `capacity,moneyForLarva` per phase | done |
| E30-S11 | `capacity_bands.py` (target, distance medians, the rule, band lines, report section), called by `benchmark_bands.py bands`; weights ready for Epic 27 (`read(rate_csv, weight_of)`, Epic 27's `weighted_stats` when present); `test_capacity_bands.py` | done |
| E30-S12 | `LarvaPhaseBenchmarkRatingFormatter` parses the capacity keys (a band without its target is rejected) and ranks the distance; the Zerg phase table and the multi page get a *capacity ranking* row after *Production capacity [%]* only when the band file has a capacity band (the multi page ranks the pooled value); tests | done |
| E30-S13 | Module help: the row and the rule | done |
| E30-S14 | With Epic 27 (5.0): merge, pass the corpus weights and MMR, regenerate the bands; the 8-worker rule (Epic 27 S08) blanks the new row too; if a phase passes, look at the row in Scelight and regenerate the pixel and view goldens with 12 rows | done 2026-12-30: merged into `epic27-clean-corpus`; no phase passes (below) |

Today's corpus rates no phase (the band tool's run on 2026-12-26: rho −0.23 Early, −0.19 Mid, −0.21 Late), so the packaged band file has no capacity key and both tables keep their 11 rows: nothing visible changes until the bands are regenerated.

**E30-S14 result (2026-12-30, merged into Epic 27 for 5.0).** The rank is read from the MMR curve `larva.capacitydist.<PHASE>` like every 5.0 rank (`LarvaPhaseBenchmarkRatingFormatter.rankProductionCapacity(phase, ratio, rater)`; the multi page ranks the pooled value in the aggregator at the pool's level); `capacity_bands.py` takes Epic 27's corpus weights and each ladder player-game's own MMR from the corpus index (`corpus_mmr`), keyed by (file, player) so both players of a ZvZ count; `curve_inputs.py` adds `capacitydist.<PHASE>` for every phase the band file targets. The phase-rate dump was rebuilt with the capacity columns (4,900 of 7,680 rows; the other columns unchanged). **On Epic 27's corpus no phase passes the rule:** rho with MMR −0.18 (Early, 1 step not improving), −0.11 (Mid, 1), −0.18 (Late, 2), against the bar of −0.30. So the band file gets no capacity keys, the tables keep 11 rows and nothing shows; the band tool decides again at each regeneration. Goldens and pixel references unchanged.
