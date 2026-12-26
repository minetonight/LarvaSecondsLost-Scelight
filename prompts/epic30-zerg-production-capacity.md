# Epic 30 — Zerg production capacity

| | |
|---|---|
| **Branch** | `epic30-zerg-production` (from `main`; Epic 27 waits on `epic27-clean-corpus`) |
| **Asked** | 2026-12-26, the maintainer, on the proposal to add a Zerg production capacity row: "yes. use the real larva generation for the player from their own game and calculate if they have more income than the units and drones they are producing. like hydra ling bane, or roach hydra or whatever. make two things: heatmap row with +-5 stages above and below 100%. thus zergs and i can learn when their productions falls behind their droning and income. make a row in the metrics table. that will be new release 4.6 and the new bands rankings will move for 4.7 once we complete the replays collection process (slow as we are throttled by the websites). ask me open questions, make a new epic about the zerg production." |
| **Release** | **4.6** (maintainer, 2026-12-26). Epic 27's new bands move to **4.7**. |
| **Status** | Planned; the open questions are decided (2026-12-26, §4). Implementation not started. |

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
| E30-S01 | Zerg costs in `larva-train-times.properties`: every larva unit (the zergling pair as one entry), the queen and the morphs (baneling, ravager, lurker, brood lord, overseer), per base build, checked against the game data the table already uses; `TrainTimeTableTest` cases | planned |
| E30-S02 | What each egg became: the egg tag's next type change gives the unit (a zergling egg gives a pair). A cancelled egg counts nothing. An egg killed before it hatched takes the window's mix. A later morph of that unit adds its cost to the larva (OQ-2). Tests on the fixture replays (`queensMoved/`, `injectsQueued/`). | planned |
| E30-S03 | Larva born per window and per phase (OQ-1): the births already assigned to each hatchery, split natural and injected; the larva on hand at a loop | planned |
| E30-S04 | `ZergProductionCapacity`: `capacityIn(from, to)`, the cost per larva, the comparison of OQ-3 (spending without larva from unit inits, queen births and research events), the ratio per phase and per trailing window; unit tests with hand-made timelines | planned |
| E30-S05 | Heat map lane: levels (OQ-5), lane builder on the sample grid (OQ-4), page model, painter under *Larva spent*, palette, tooltip, hotspots, heights; pixel test | planned |
| E30-S06 | Table rows: replay page (`LarvaPhaseTableViewModels`) and multi page (pooled, `LarvaAggregator`); dumps; the view and multi goldens regenerate only for the new row | planned |
| E30-S07 | Dump and golden of the lane over the fixture replays (`ant TEST_GOLDEN_ZERG_CAPACITY`) | planned |
| E30-S08 | Help and the Zerg legend describe the lane, the shades, the tooltip and the row, without "you" | planned |
| E30-S09 | Checks: `ant TEST`, every golden target, a look at the page in Scelight; release 4.6 by RELEASING.md (the maintainer pushes). Epic 27's notes and documents now say 4.7. | planned |

## 6. Not in this epic

- A ranking of the row (Epic 27's corpus and bands, release 4.7).
- Terran and Protoss: their capacity stays as it is.
