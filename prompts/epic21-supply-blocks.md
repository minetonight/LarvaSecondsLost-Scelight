# Epic 21 — Supply Management: the supply block rail and its benchmark

The replay page shows, per hatchery, when larva piled up and when injects were missed. It does not show **why** larva piled up when the reason was supply. This epic adds one **Supply Management** rail per player, above all hatchery rails: a colored zone for every supply block, colored by its cause, with a tooltip like the larva tooltips, and a thin line above the rail for each overlord that got the player out of the block, green if it was started before the block (preventive) and red if after (reactive). The share of preventive overlords is a skill metric (silver 30%, pro 85%), so it gets league bands and a ranking, on the replay page and on the multi page.

Written for the maintainer and for the agents that will implement this epic. The maintainer's description is [epic21-supplyBlocks-visual.txt](epic21-supplyBlocks-visual.txt) (Bulgarian, restated in 0.1). Implementation details per story: [epic21-stories.md](epic21-stories.md). All numbers come from a throwaway probe run over the benchmark corpus on 2026-11-29 (module 3.3); probe and scripts are in [knowhow/epic21-supply-spike/](../knowhow/epic21-supply-spike/). The blog post on these findings: [docs/blog/2026-11-supply-blocks.html](../docs/blog/2026-11-supply-blocks.html) (images in `docs/blog/img/`).

## 0. Summary

- **The replay has what the rail needs.** The supply cap can be rebuilt to the loop from overlord, hatchery and death events; it equals the tracker's `foodMade` on 99.986% of 197,931 samples (F-2). An overlord egg starts with a `Larva→Egg` type change and hatches **exactly 400 loops (17.9 s) later** (34,682 of 34,682 overlords, F-1).
- **Start and end are pinned to events.** Supply used is sampled every 7.1 s, and half of all blocks are seen in one sample only. A block not caused by a loss starts at the last egg that cost supply; it ends at the overlord or hatchery that raised the cap. 96% of starts are pinned to a loop (F-3).
- **Every game opens with a block** at 14/14 (99% of games, median 14 s from masters up, 20–25 s below): a **gray** "opening" zone (OQ-1).
- **Causes.** 3.3 blocks per game (a block is free supply below 1, so `65.5/66` counts). About 83% are "forgot" (red), 10% scouting overlords lost near the enemy (orange), 6% overlords lost at home (yellow), 1% hatcheries lost (purple) (F-5).
- **Cause window: 18 s** (one overlord egg, 400 loops) instead of 10 s. No window between 5 and 60 s separates skill better (the preventive share's correlation with MMR is +0.31 for all of them), so the window follows the game: a lost overlord replaced at once hatches 18 s later (F-10, OQ-4).
- **The overlord line measures skill.** Of the overlords that ended a block, the share started before the block: silver 30%, gold 41%, plat 43%, dia 54%, masters 60%, GM 68%, pro 85%. It is the best single-game metric of the ones tried (Spearman ρ +0.32 with MMR). Blocked time does not separate leagues (ρ −0.06) (F-6, F-11).
- **Pros are blocked more often, not less**: 3.8 blocks per game (silver 2.9), but 9 s each (silver 19 s). They start overlords one at a time with 4–10 supply to spare; lower leagues make them in batches at 1–2 supply left (F-13).
- **Hatchery supply matters** at the natural (22 → 28) and the third (36, 44, 52): 4.5% of blocks end only because a hatchery finished. The tooltip names it; no overlord line (F-7, OQ-6).
- **Killed overlord eggs** are found through the module's own command tracking: a `Larva/Overlord` command whose selection holds the larva, 0–8 loops before the egg starts. 99% precision, 93% recall on hatched eggs; 16 killed overlord eggs in the corpus. In scope (OQ-5, F-12).
- **Benchmark (OQ-8).** "Supply Management" rank = the preventive share against pooled league shares per matchup, shown under the rail label (`Rank: top 55% **dia**`) and as a ranked row on the multi page (section 3.7).
- **Side finding, not part of this epic:** the `queensMoved` fixture (5.0.16, July 2026) starts with 8 workers and its hatcheries give 4 supply; no corpus replay is from 5.0.16 (F-9).

### 0.1 The maintainer's description (English)

- One rail above all hatcheries, for supply blocks, with zones: **red** (you forgot overlords; no overlord died in the last 10 seconds), **orange** (a scouting overlord died on the other side of the map, and that led to the block), **yellow** (harass killed overlords on your side of the map), **purple** (a hatchery was killed in the last 10 s, and that led to the block), **black** (200/200, maxed); **no zone** when supply used is below what the overlords give.
- Every zone has a hover tooltip that explains what happened and shows supply used and the cap (`76/66`), like the larva tooltip.
- A thin colored line above the rail shows when the overlord(s) that got the player out of the block were started: **green** before the block, **red** after. The block's tooltip says whether it looks preventive or reactive. The line has no tooltip; it is 18 s long, an overlord's time from egg to birth. A green line also for an overlord egg the opponent killed.
- Hatcheries give supply too; tell the maintainer if a new hatchery's supply matters (maybe around 36 supply and the third base).
- Added 2026-11-29: the rail label reads **Supply Management**, with `Rank: 55% **dia**` under it, then `3 supply blocks (41 s)` and `opening 14 s, maxed for 1:08`; the rail gets a purple outline; `65.5/66` is a block; the preventive share goes into the benchmarks; a blog post on the findings.

## 1. How this was measured

- **Probe.** `SupplyEventProbe` ([knowhow/epic21-supply-spike/SupplyEventProbe.java.txt](../knowhow/epic21-supply-spike/SupplyEventProbe.java.txt)), compiled with the module's `bin`, run with Java 8. Per replay: the player names, PlayerStats samples (food used, food made, workers), the `UnitBorn`, `UnitInit`, `UnitDone`, `UnitTypeChange` and `UnitDied` events of overlords, overseers, eggs, cocoons and town halls (creator tag, killer, position), and every `Larva/*` command with its selection (`queens/ReplayCommandStream`).
- **Corpus.** The 1,625 replays of the band list (`benchmark-data/tmp/bands-replays.tsv`), builds 3.16 to 5.0.15.
  - **First run** (F-1 to F-4, F-7, F-8): every Zerg of a 1v1, 2,146 player-games, block rule `used ≥ cap`, side by starting locations.
  - **Second run** (F-5, F-6, F-10 to F-13): the decided rules (free supply below 1, side by nearest town hall, colors by most supply lost). Player-games with a league: the primary Zerg (league from the list), the ZvZ opponent with their own MMR and league (as Epic 20, OQ-4), pros only the named pro: **1,896 player-games** (silver 135, gold 110, plat 226, dia 371, masters 263, GM 368, pro 423). Correlations: Spearman ρ with the player's MMR over the 1,473 ladder player-games.
- **Scripts.** `cap_ledger_check.py.txt` (F-2), `supply_block_league_table.py.txt` (first run), `supply_tuning.py.txt` (second run).

## 2. Findings

### F-1 What the replay records about supply

- **Samples.** `PlayerStats` every 160 loops: `foodUsed` (includes units in eggs and in production) and `foodMade`, fixed point (/4096). `foodMade` is **not capped at 200** (up to 230 seen); the cap that counts is `min(foodMade, 200)`. After a player leaves, their samples are 0.
- **Egg start.** The larva gets `UnitTypeChange Larva→Egg` (same tag) at the loop the egg starts; its supply is taken then.
- **Hatch.** The new unit gets `UnitBorn` with `creatorAbilityName = LarvaTrain` and the **egg's tag as creator tag**; at the same loop the egg tag gets `UnitTypeChange Egg→Larva`.
- **Overlord egg.** `UnitBorn Overlord` comes exactly **400 loops** (17.9 s game clock, 25 Normal-speed seconds) after its egg's `Larva→Egg`: 34,682 of 34,682 overlords; 8 more had no egg event.
- **Killed egg.** `UnitDied` of the egg tag; its type is not in the tracker (F-12 gets it from the command).
- **Cap changes.** `UnitBorn` overlord (+8), `UnitDone` hatchery (+6; an unfinished one gives nothing), `UnitDied` of an overlord, overseer or finished town hall (−). Overlord → OverlordCocoon → Overseer keeps 8. `UnitDied` has no type: keep a tag → type map through type changes.
- **Losses.** `UnitDied` has the killer's player id and the death position (tracker scale).

### F-2 The cap, rebuilt from events, equals the samples

Start with the first sample's `foodMade`, add +8 per overlord born and +6 per hatchery done, subtract the same on deaths (events at a sample's loop come after it): **197,904 of 197,931 samples equal** `foodMade` (99.986%; the other 27 are off by ±8, in 5 player-games, 20 of them in one). The 5.0.16 fixture needs 4 per hatchery (F-9); the ledger takes the town hall value from the first sample (`first foodMade − 8`).

### F-3 Pinning a block's start and end to events

- **Blocks are short.** Of 5,577 blocks (first run, opening excluded), 2,798 are seen in one sample only, 1,347 in two, 861 in three. With samples alone both edges are off by up to 7.1 s.
- **Start** (between the last unblocked and the first blocked sample): the first loss in that interval that lowered the cap (987 blocks); else the **last egg start that cost supply** (every `Larva→Egg` whose egg did not become an overlord; nothing that costs supply starts while blocked) (4,359); else (231, 4%: a queen or a morph filled it) the middle of the interval. The pinned start is a median 62 loops (2.8 s), 90th percentile 132 loops (5.9 s), before the first blocked sample.
- **End:** the first event after the last blocked sample that raised the cap (overlord born, hatchery done) or freed supply (own unit died, drone became a building); else the middle of the interval.
- **Missed blocks.** A block that starts and ends between two samples is not seen (S10).

### F-4 Every game opens with a block

13 overlord, one more drone, 14/14 until the first overlord hatches: 2,115 of 2,146 player-games (99%). Median length 14 s from masters up, 20–25 s below (F-5). In 676 player-games (32%) supply used goes above the cap inside it (15/14, the extractor trick).

### F-5 How often, and what causes it (decided rules)

Opening blocks excluded. Block: free supply below 1. Cause: an enemy-killed overlord, overseer, overlord egg (F-12) or finished town hall in the **18 s** window before the pinned start, only if the player would not have been blocked without it. Color by most supply lost, then purple > yellow > orange. Side by nearest town hall.

| league | player-games | opening block (median) | blocks / game | blocked s / game (median) | block length (median) | red | orange | yellow | purple | preventive overlords | games maxed | maxed time (median) |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 135 | 25 s | 2.9 | 49 s | 19.0 s | 85% | 7% | 6% | 2% | 30% | 15% | 50 s |
| gold | 110 | 20 s | 3.2 | 49 s | 16.0 s | 82% | 11% | 6% | 1% | 41% | 13% | 18 s |
| plat | 226 | 25 s | 3.1 | 47 s | 14.5 s | 81% | 14% | 5% | 1% | 43% | 6% | 21 s |
| dia | 371 | 25 s | 3.0 | 37 s | 12.5 s | 83% | 11% | 4% | 2% | 54% | 7% | 32 s |
| masters | 263 | 14 s | 3.2 | 40 s | 11.4 s | 83% | 10% | 5% | 2% | 60% | 16% | 21 s |
| GM | 368 | 14 s | 3.5 | 42 s | 10.3 s | 83% | 10% | 6% | 1% | 68% | 17% | 36 s |
| pro | 423 | 14 s | 3.8 | 36 s | 8.9 s | 82% | 9% | 8% | 1% | 85% | 44% | 57 s |
| all | 1,896 | 14 s | 3.3 | 40 s | 11.0 s | 83% | 10% | 6% | 1% | 65% | 19% | 43 s |

- **The causality check matters little but is right:** in the first run, 1,105 of 1,135 blocks with a loss in the 10 s before would not have happened without it.
- **Sides:** of 6,877 enemy-killed overlords and overseers (first run), 3,468 died nearer the enemy start, 3,409 nearer the own.
- **How blocks end** (first run): an overlord 65%, supply freed without a cap change (units died, drones became buildings) 26%, only a hatchery 4.5%, a hatchery and an overlord 2.7%, the game ended 0.8%.

### F-6 Preventive overlords follow skill, blocked time does not

- Preventive share (pooled over the overlords that ended a block): silver 30% → pro 85%, rising with every league (F-5). Per matchup (pooled, games): ZvP silver 27%, gold 47%, plat 44%, dia 57%, masters 66%, GM 63%, pro 88%; ZvT 32%, 38%, 39%, 54%, 65%, 68%, 84%; ZvZ 31%, 37%, 45%, 52%, 50%, 70%, 84%.
- Blocked seconds per game: 49 s silver to 36 s pro, not in order in between (dia 37 s, GM 42 s).

### F-7 Hatchery supply (the maintainer's question)

| cap before the hatchery finished | blocks ended only by that hatchery (first run) | most likely |
|---:|---:|---|
| 22 | 79 | the natural of a hatch-first build: 22 → 28 |
| 28–30 | 18 | |
| 36 | 17 | an early third hatchery |
| 44 | 30 | the third hatchery |
| 52 | 31 | the third hatchery, one overlord round later |
| 60–68 | 15 | |
| 50, 74–196 | 61 | macro hatcheries, 1–5 per cap value |

- 251 blocks (4.5%) end only because a hatchery finished, 150 (2.7%) by a hatchery and an overlord together.
- 1,215 of 7,079 hatchery completions (17%) come when the player needs the 6 supply right away (at the next sample, used is above the cap minus 6).
- So: the ledger counts hatcheries (also for purple zones), and the tooltip says `Ended by: the hatchery finishing at 2:13 (+6)`; no overlord line (OQ-6).

### F-8 Killed eggs (first run)

The enemy killed 390 eggs of any type in 2,146 player-games; 9 blocks had an egg killed in the 10 s before them. F-12 finds which were overlords.

### F-9 Side finding: the 5.0.16 fixture

`benchmark-data/queensMoved` (At Eternity's Edge LE, 5.0.16.97425, July 2026): both players start with **8 workers**; Zerg 8/12, Terran 8/13; a Zerg hatchery adds **4** supply (the ledger matches all 186 samples with 4, 37 with 6). The corpus has no 5.0.16 replay. If this is the current ladder, the larva and milestone bands (Epics 13, 20) come from another economy. Not part of this epic.

### F-10 The cause window (maintainer: "find a value that differentiates skill better")

| window | red | orange | yellow | purple | ρ red blocked s / 10 min | ρ red blocks / 10 min | ρ preventive share, red blocks only |
|---:|---:|---:|---:|---:|---:|---:|---:|
| 5 s | 86.3% | 7.9% | 4.7% | 1.1% | −0.040 | +0.111 | +0.312 |
| 10 s | 84.9% | 8.8% | 5.1% | 1.2% | −0.036 | +0.113 | +0.309 |
| 15 s | 83.3% | 9.8% | 5.6% | 1.2% | −0.041 | +0.109 | +0.313 |
| **18 s** | 82.6% | 10.2% | 5.9% | 1.3% | −0.040 | +0.108 | +0.310 |
| 20 s | 82.2% | 10.5% | 6.1% | 1.3% | −0.040 | +0.106 | +0.311 |
| 30 s | 79.9% | 11.9% | 6.7% | 1.6% | −0.046 | +0.098 | +0.313 |
| 45 s | 76.9% | 13.7% | 7.6% | 1.9% | −0.046 | +0.093 | +0.310 |
| 60 s | 74.8% | 15.1% | 8.2% | 1.9% | −0.051 | +0.083 | +0.313 |

- No window separates skill better than another: the window only moves blocks between red and the loss colors, and losses are spread evenly over the leagues.
- **Decision: 18 s (400 loops, `LarvaGameClock.OVERLORD_EGG_LOOPS`).** An overlord replaced at the moment of the loss hatches 18 s later, so a block inside that time is the opponent's doing; after it, a replacement could have hatched. The maintainer's 10 s ("half an overlord") reads 2.3 points more red. Losses 18–30 s before stay in the red tooltip (OQ-4).

### F-11 Which number to rank

Spearman ρ with MMR over ladder player-games (higher-is-better metrics positive), and league medians of the per-game values:

| per-game metric | ρ | silver | gold | plat | dia | masters | GM | pro |
|---|---:|---:|---:|---:|---:|---:|---:|---:|
| **preventive share** (games without a block-ending overlord left out) | **+0.315** | 0.00 | 0.33 | 0.33 | 0.50 | 0.67 | 0.75 | 1.00 |
| preventive share, games without blocks = 100% | +0.273 | 0.25 | 0.50 | 0.50 | 0.67 | 0.67 | 0.80 | 1.00 |
| median overlord lead (s before the block) | +0.301 | −3.1 | −1.4 | −1.3 | +2.5 | +4.0 | +6.1 | +8.7 |
| opening block length (lower better) | −0.167 | 25 s | 20 s | 25 s | 25 s | 14 s | 14 s | 14 s |
| reactive overlords / 10 min (lower better) | −0.139 | 1.00 | 0.81 | 0.96 | 0.69 | 0.43 | 0.00 | 0.00 |
| blocks / 10 min | +0.110 | 2.5 | 2.6 | 3.1 | 2.9 | 2.9 | 3.3 | 3.1 |
| blocked s / 10 min (lower better) | −0.056 | 47 | 45 | 48 | 39 | 36 | 41 | 31 |

- The preventive share is the best, and it is what the maintainer asked for. Its per-game values are coarse (a game has a few block-ending overlords: 0, 1/3, 1/2, …), so league **medians** of games tie; the **pooled** league shares (F-5: 30, 41, 43, 54, 60, 68, 85%) are smooth and in order. Bands use pooled shares (3.7).
- 2–9% of games have no block at all (pro 2%); they get no rank (`Rank: no supply blocks`).

### F-12 Overlord eggs from commands (OQ-5)

The egg's type is the `Larva/<unit>` command of the same player 0–8 loops before the `Larva→Egg`, whose selection holds that larva (one command can start several eggs over 0–3 loops). Checked against every egg whose type is known:

| egg (truth) | command says Overlord | other unit | no command |
|---|---:|---:|---:|
| hatched as an overlord | 29,688 | 6 | 2,325 |
| hatched as something else | 252 | 291,576 | 66,192 |
| killed before 400 loops | 16 | 213 | 64 |

Precision 99.1%, recall 92.7% (the rest: no command, mostly replays whose game events end early). **16 killed overlord eggs** in 1,896 player-games; each is a loss (8 supply) for the cause and gets a line (3.3).

### F-13 How the leagues manage supply (blog material)

| league | games without a block | free supply when starting an overlord (cap 30–99) | (cap 100–199) | overlords started within 2 s of another |
|---|---:|---:|---:|---:|
| silver | 8% | 1.0 | 7.0 | 77% |
| gold | 9% | 1.5 | 7.0 | 73% |
| plat | 7% | 2.0 | 7.0 | 68% |
| dia | 9% | 2.5 | 4.5 | 64% |
| masters | 7% | 3.0 | 7.5 | 59% |
| GM | 7% | 3.0 | 6.5 | 45% |
| pro | 2% | 4.5 | 10.0 | 21% |

Free supply: cap minus used at the last sample before the egg start (opening overlords left out). Pros make one overlord at a time, a little earlier; lower leagues make two or three at once, late. Pros are maxed in 44% of games (silver 15%).

### F-14 The module on the corpus (S05, 2026-11-29)

`LarvaSupplyBlockDumpCli` over `benchmark-data/tmp/milestone-replays.tsv` (1,996 player lines, ZvZ opponents included; 47 s):

- Colors of supply blocks: red 82.2%, orange 10.4%, yellow 6.2%, purple 1.2% (F-5: 83/10/6/1).
- Ledger: 5 player-games with one mismatching sample each (resynced); all others exact.
- Zone starts pinned to an event: 94.3–95.9% per league (opening and maxed zones included).
- Preventive share over supply blocks only: silver 30%, gold 39%, plat 41%, dia 53%, masters 59%, GM 66%, pro 84% (F-6 within 2 points). With the opening block counted, pro fell to 77% (the opening overlord is preventive in 54% of pro games, 34–76% elsewhere, in no order): the benchmark leaves it out (3.7).
- Bands (`ant SUPPLY_BANDS`, All, pooled, primary players): silver 27.9%, gold 39.0%, plat 41.6%, dia 53.4%, masters 60.5%, GM 64.8%, pro 84.1%; tier starts silver 22.3% to pro 74.5%. ZvP merges gold/plat and masters/GM, ZvT gold/plat, ZvZ dia/masters (`benchmark-data/exports/supply-bands.md`).

## 3. Design

### 3.1 Definitions

- **Used** `u`: PlayerStats `foodUsed` (halves possible). **Cap** `c`: the ledger's cap, `min(foodMade, 200)` when shown.
- **Blocked:** free supply below 1, `u > c − 1`, and `c < 200`: nothing but an overlord can be made (`65.5/66` is a block). **Maxed:** `c ≥ 200` and `u ≥ 198.5` (3.5.1, maintainer 2026-12-14; until 3.5: `u > 199`). One rule for the rail and the Larva spent lane: `SupplyUnits.isMaxed`.
- **Maxed zone end:** the first own unit death (or drone that became a building) after the last maxed sample, whatever that unit cost. In a fight the zone ends at the first death, so it marks where the fight starts; a sample at 199.5 or 200 can sit right at such an end, and a zone of a few loops is invisible on the rail. Counting the freed supply per unit type was considered and declined (maintainer, 2026-12-14).
- **Zone:** one contiguous blocked or maxed interval, start and end pinned (F-3). Blocked ↔ maxed splits it.
- **Opening block:** a block whose first sample comes before the first overlord from an egg is born, at a cap of 15 or less.
- **Loss:** an enemy-killed overlord, overseer, overlord cocoon, finished town hall, or overlord egg (F-12; counts 8, the supply it would have given).
- **Cause window:** the 400 loops (18 s) before the zone start. A loss in it is a cause if the player would not be blocked without it: `u ≤ min(c + lost, 200) − 1` at the first blocked sample.
- **Side of a loss:** "enemy side" if the death point is nearer a town hall of an enemy (alive at that loop) than any town hall of the player or an ally; else "own side". No town hall known: the starting locations.

### 3.2 Zones

| zone | when | fill (RGB) |
|---|---|---|
| red: overlords forgotten | blocked, no cause | (216, 67, 67) |
| orange: scouting overlord lost | most lost supply: overlords and eggs on the enemy side | (240, 140, 46) |
| yellow: overlords lost at home | most lost supply: overlords and eggs on the own side | (232, 194, 26) |
| purple: hatchery lost | most lost supply: town halls | (142, 68, 173) |
| black: maxed | maxed | (32, 32, 32) |
| gray: opening block | opening block | (154, 163, 173) |
| none | free supply 1 or more | rail background |

- Several kinds: most lost supply wins; ties purple > yellow > orange (OQ-2). The tooltip lists all.
- The color is decided at the zone start; later losses go into the tooltip (`while blocked: 1 more overlord lost at 6:20`).

### 3.3 Overlord lane

- A thin lane on top of the rail, like a hatchery's inject lane (`LarvaRailStyle`): 6 px rounded gray track outlined purple, 4 px above the rail, named `Overlords` in purple left of it (as `Inject`); each line is a rounded bar inside it with the dark outline (maintainer, 2026-11-30).
- For every red, orange, yellow, purple and gray zone: one line per overlord **born inside the zone** (`start < born ≤ end`), from its egg start to its birth (400 loops). Missing egg event: `born − OVERLORD_EGG_LOOPS`.
- One line per **killed overlord egg** that is a cause of the zone or died inside it: from its egg start to its death (shorter than 400 loops), ending in a black tick like the missed-larva ticks.
- **Green** (67, 160, 71) if the egg started before the zone start; **red** (198, 40, 40) otherwise.
- Eggs started together overlap and look like one line; the tooltip gives the count. No lines for black zones, none for zones ended by a hatchery or freed supply. No tooltip on lines.

### 3.4 Tooltip (HTML, like the larva tooltips)

```
<b>Supply block: overlords lost at home</b>
Block: 6:12 - 6:31 (19 s)
Supply: 76/66 at 6:14
Cause: 2 overlords killed near your bases at 6:05 and 6:08 (-16 supply)
Ended by: 2 overlords hatched at 6:29 and 6:31
Overlords: look reactive (eggs started 0:03 after the block began)
Resource snapshot: 6:14
Minerals: 450, Gas: 120
```

- **Titles:** `overlords forgotten`, `scouting overlord lost`, `overlords lost at home`, `hatchery lost`, `maxed out`, `opening block`.
- **Supply:** used/cap of the first sample inside the zone (`formatSupply`: `76/66`, `65.5/66`).
- **Cause:** kind, count, times, lost supply; a killed egg: `overlord egg killed near your bases at 6:02 (-8 supply)`. Red: `Cause: no overlord, egg or hatchery lost in the 18 s before`, plus `(overlord lost at 5:40, 22 s before)` for losses 18–30 s before (OQ-4).
- **Ended by:** `n overlord(s) hatched at …`, `the hatchery finishing at 2:13 (+6)`, `supply freed (units lost or drones became buildings) at …`, `the end of the game`.
- **Overlords:** `look preventive (egg started 0:04 before the block, too late by 0:14)`, `look reactive (egg started 0:06 after the block began)`, `mixed: 1 before, 1 after`; none: line left out.
- **Opening:** `Every game has one: masters to pro wait about 14 s here, silver to dia 20-25 s.`
- **Maxed:** title, `Maxed: 14:02 - 15:10 (1:08)`, supply, snapshot.
- Times through `LarvaGameClock.format`; durations under a minute `19 s`, else `m:ss`.

### 3.5 Rail row and layout

- Per player, after the phase table, before the first hatchery rail.
- Label column, four lines (OQ-7, OQ-8):
  1. `Supply Management`
  2. `Rank: top 55% **dia**` (the game's preventive share against the band of its matchup, `All` when unknown; bold league as in E20-S12)
  3. `3 supply blocks (41 s)` (opening block not counted)
  4. `opening 14 s, maxed for 1:08` (parts left out when zero)
- The rail: as long as the replay (the player's last live sample if they left), in the style of the hatchery rails (`LarvaRailStyle`, maintainer 2026-11-30): a 16 px rounded gray track, each zone a rounded bar inset 2 px with the dark outline; the track and the lane are outlined **purple** (106, 76, 147), 1 px, so they stand apart from the hatchery rails; no inject lanes. Gaps: 19 px text to text as in E20-S13.

### 3.6 Code structure

New package `io.github.minetonight.larvasecondslostextmod.supply`, like `queens/`:

| class | job |
|---|---|
| `SupplyEventCollector` | one pass over the tracker events (as `QueenEvidenceCollector.collect`): per player the samples, cap events with a tag → type map, egg starts, births from eggs, losses with killer and point, building starts, own unit deaths; town halls of all players with points and life spans |
| `OverlordEggCommands` | one pass over the game events (`queens/ReplayCommandStream`): `Larva/Overlord` commands with their selection; answers "was this egg an overlord egg" (F-12) |
| `SupplyCapLedger` | the cap as a step function in loops; provider values per replay; checked against every sample |
| `SupplyBlockDetector` | zones from samples and ledger, start and end pinned (F-3) |
| `SupplyBlockCauseClassifier` | causes in the window, causality check, side, color |
| `OverlordTiming` | per zone: block-ending overlords and killed eggs, preventive/reactive, verdict |
| `SupplyBlock`, `SupplyLoss`, `OverlordEgg`, `PlayerSupplyAnalysis` | immutable results; `PlayerSupplyAnalysis` also has the preventive count, the block-ending overlord count and the totals of the row labels |

- `LarvaAnalysisReport.getSupplyAnalysisByPlayerName()`; `LarvaReplayAnalyzer` only calls the collector and detector.
- UI: `LarvaSupplyRailModel` per player in `LarvaTimelineModel`, built by `LarvaSupplyRailModelBuilder`, painted by `LarvaSupplyRailPainter`.
- Loops only; `LarvaGameClock.OVERLORD_EGG_LOOPS = 400` with the other measured constants.

### 3.7 Supply Management benchmark (OQ-8)

- **Value:** preventive overlords / overlords born inside supply blocks (killed overlord eggs, the opening block and maxed intervals not counted). The opening was in at first; the S05 corpus check showed its overlord is preventive in only 54% of pro games against 84% in later blocks (build order, not skill), so it is left out (F-14). No block-ending overlord: no value.
- **Bands:** per matchup bucket (All, ZvP, ZvT, ZvZ; ZvZ with both Zerg players as Epic 20 OQ-4), per league the **pooled** share (sum of preventive over sum of block-ending overlords), at least 20 games per league; tier start halfway between a league's share and the league below; weakest tier half a step below its own share; higher is better; a league not better than the next kept league above is merged into its label (`masters/GM`, as E20-S10). Band file `larva-supply-bands.properties`, values in per mille: `PREVENTIVE_OVERLORDS.ALL=silver:255,gold:355,...`.
- **Tool:** `benchmark-data/tools/supply_bands.py` (`list` as `milestone_bands.py list`, `bands <csv>` with a report `benchmark-data/exports/supply-bands.md`), `ant SUPPLY_BANDS`.
- **Text:** `top p% <label>` (bold label), as the other rankings; below the weakest tier `aim for 40%` (where it starts); no value `n/a`, no blocks `no supply blocks`.
- **Single replay:** the rail's second label line, the game's matchup band.
- **Multi page:** a "Supply Management" table (columns All, ZvP, ZvT, ZvZ) under the milestones: `Preventive overlords` pooled over the player's games, `65% (123/190)` with bold percent, a ditto ranking row, and `Supply blocks / game` and `Blocked / game` (median) without ranking.

## 4. Open questions — decided

| # | Question | Default | Maintainer answers |
|---|---|---|---|
| OQ-1 | The opening block (14/14, 99% of games, F-4): how to show it? | A **gray** zone "opening block" with its overlord line; tooltip gives the league medians; not counted in the row's block count, its length shown as `opening 14 s`. Alternatives: red like any block; not shown. | gray, good suggestion |
| OQ-2 | Several kinds of loss in the window: which color? | Fixed order **purple > yellow > orange**: losing a base explains most, then harass at home, then scouting. Alternative: the kind that lost the most supply. The tooltip lists all. | by most supply first, then by your suggested order. |
| OQ-3 | "The other side of the map": how to decide? | **Nearer an enemy town hall** than to any own or allied one, at the loop of death; else the starting locations. An overlord at your own far base on the enemy's half counts as home. Alternative: the half of the map split between the two starting locations. | yes, by nearest base |
| OQ-4 | Cause window 10 s. 196 blocks (3.5%) had a loss only 10–30 s before, and read red. Keep 10 s? | Keep **10 s**, and add `(overlord lost at 5:40, 22 s before)` to a red zone's tooltip when a loss happened 10–30 s before. | yes, good suggestion. my intuition about 10s was about half the time an ovie is made. if available, find better value that differentiates skill level even better.  |
| OQ-5 | Green line for killed overlord eggs: not in the tracker, rare (9 blocks in the corpus, F-8). Now or later? | **Later**, optional S09 (from Train Overlord commands). | now, no need to postpone |
| OQ-6 | A block ended by a hatchery finishing (4.5% of blocks, mostly the natural at 22 and the third at 44–52): how to show it? | **No line**; the tooltip says `Ended by: the hatchery finishing at 2:13 (+6)`. A block ended by a hatchery and an overlord shows the overlord's line. | yes, good suggestion |
| OQ-7 | Row labels: `3 supply blocks (41 s)` and `opening 14 s, maxed 1:08`. | As written. | yes, keep the details: 3 supply blocks (41 s); second line: opening 14 s, maxed for 1:08. the text aginst the rail says "Supply Management" |
| OQ-8 | The preventive share separates leagues (31% silver → 84% pro, F-6). Rank it? | **Not in this epic.** Optional S11: preventive share and blocked time per minute on the single-replay page and the multi page, with bands as in Epics 13 and 20. | that preventative overs measurement is cool skill metric, add it in the benchmarks and in the stories. Visualisation: the text aginst the rail says "Supply Management" and below it Rank: 55% *dia*  |

**Decisions (maintainer, 2026-11-29):** OQ-1 gray zone; OQ-2 most lost supply, ties purple > yellow > orange; OQ-3 nearest town hall; OQ-4 the window was measured (F-10): none separates skill better, so it is **18 s**, one overlord egg (the agent's choice on that evidence; the maintainer may set 10 s back), with losses up to 30 s before in the red tooltip; OQ-5 now (S09, F-12); OQ-6 tooltip only; OQ-7 four label lines (3.5); OQ-8 benchmark the preventive share (3.7, S11–S13). Also decided in the chat: `65.5/66` is a block (free supply below 1), the rail gets a purple outline, and a blog post (S15).

## 5. Stories

Details, files and tests for each story: [epic21-stories.md](epic21-stories.md).

| Story | Goal | Size | Needs |
|---|---|---|---|
| **Phase 0 — Spike** | | | |
| E21-S14 | Tune the cause window, pick the benchmark metric, check egg commands (F-10 to F-12) | S | — |
| **Phase 1 — Supply model** | | | |
| E21-S01 | Event collector and cap ledger | M | S14 |
| E21-S02 | Block detector (free supply below 1, pinned edges, opening, maxed) | M | S01 |
| E21-S03 | Causes and sides (18 s window, most supply, nearest town hall) | M | S02, S09 |
| E21-S04 | Overlord timing (preventive/reactive, killed eggs, verdict) | S | S02, S09 |
| E21-S09 | Overlord eggs from commands (F-12) | M | S01 |
| E21-S05 | Dump CLI, corpus check, golden | M | S03, S04 |
| **Phase 2 — Replay page** | | | |
| E21-S06 | Rail view model, tooltips, label lines | M | S04 |
| E21-S07 | Paint the rail (purple outline) and the lane | M | S06 |
| **Phase 3 — Benchmark** | | | |
| E21-S11 | Band tool `ant SUPPLY_BANDS` and band file | M | S05 |
| E21-S12 | Rating formatter and the rail's rank line | S | S11, S06 |
| E21-S13 | Supply Management on the multi page | M | S11 |
| **Phase 4 — Docs and release** | | | |
| E21-S15 | Blog post on the findings | S | S14 |
| E21-S08 | Help, facts, release 3.4 | S | all above |
| **Optional** | | | |
| E21-S10 | Blocks between two samples (a used-supply ledger) | L | S05 |

Order: S14 → S01 → S09 → S02 → S03 + S04 → S05 → S06 → S07 → S11 → S12 → S13 → S08. S15 any time after S14.

## 6. Risks

| Risk | Mitigation |
|---|---|
| Blocks that start and end between two samples (under 7.1 s) are missed. | Help text; S10 if they matter. |
| 4% of starts are not pinned to an event (up to 3.6 s off). | The zone keeps how its start was found; the dump counts them. |
| Supply values change with the patch (F-9). | Town hall value from the first sample; every sample checked; mismatches in the dump. |
| A single game has few block-ending overlords, so its rank jumps (1/2 vs 2/3). | The rail shows the counts in the tooltip; the multi page pools games. |
| Game events end early in some replays: no egg commands. | Killed eggs are then not seen (7% of eggs have no command); nothing else needs game events. |
| The purple outline is close to the purple "hatchery lost" fill. | Outline darker and thin; check on a real replay with a purple zone (S07 screenshot). |
| The analyzer and the preview component are already long. | New logic in `supply/` and new UI classes; existing classes only call them. |

## 7. Definition of done (epic)

- Each Zerg player on the replay page has a Supply Management rail with a purple outline above the hatchery rails: red, orange, yellow, purple, black and gray zones with tooltips (used/cap, cause, how it ended, overlord verdict), green and red overlord lines including killed eggs, and the label lines with the rank.
- The cap comes from events and matches the samples; block edges are pinned where the replay allows it.
- `ant SUPPLY_BANDS` builds the bands from the corpus; the multi page shows the preventive share with its ranking.
- `ant TEST`, `ant TEST_GOLDEN_MULTI` and `ant TEST_GOLDEN_SUPPLY` pass; the help page and the knowhow facts are updated; the blog post is written; 3.4 is published with the maintainer's OK.

## 8. Status (2026-11-29)

Implemented except the release. `ant TEST` (470 tests), `ant TEST_GOLDEN_SUPPLY`, `ant TEST_GOLDEN_MULTI` and `ant TEST_GOLDEN_SCENARIO` pass. Nothing is committed (the maintainer commits). Checked in Scelight: the rail on a ZvZ and a ZvT page (`knowhow/epic21-supply-rail.png`) and the multi page table (`knowhow/epic21-multi-supply.png`).

| Story | Status | Notes |
|---|---|---|
| S14 spike: window, metric, egg commands | done | F-10 to F-13; `knowhow/epic21-supply-spike/supply_tuning.py.txt` |
| S01 collector, cap ledger | done | `supply/SupplyEventCollector`, `SupplyCapLedger` (town hall value from the first sample) |
| S09 egg commands | done | `supply/OverlordEggCommands`; killed overlord eggs are losses and draw a cut green/red line |
| S02 block detector | done | free supply below 1; a loss after the last egg starts the block if the egg did not fill the cap (found on `queensMoved`) |
| S03 causes, sides | done | 18 s window, most supply then purple > yellow > orange, nearest town hall |
| S04 overlord timing | done | benchmark counts supply blocks only (F-14) |
| S05 dump CLI, corpus check, golden | done | `LarvaSupplyBlockDumpCli`; F-14; new golden `test/golden/epic21-supply.txt` waits for the maintainer's review |
| S06 rail view model, tooltips | done | `LarvaSupplyRailModelBuilder`, `LarvaSupplyTooltipText`; `LarvaTimelineGoldenFormatter` not extended (dev dump only) |
| S07 painter | done | hatchery rail style with a purple outline, overlord lane as a thin purple lane on top (restyled 2026-11-30, shared `LarvaRailStyle`; hatchery rows pixel-identical); screenshot `knowhow/epic21-supply-rail.png`; new dev command `page-snapshot <label> <png> [width]` |
| S11 band tool | done | `benchmark-data/tools/supply_bands.py`, `ant SUPPLY_BANDS`, `larva-supply-bands.properties` |
| S12 rank on the rail | done | `Rank: top p% **league**` (with `top`, as every other ranking; one line to drop it) |
| S13 multi page | done | table "Supply Management" under the milestones; multi golden: 4 added lines; screenshot `knowhow/epic21-multi-supply.png` |
| S15 blog post | done | `docs/blog/2026-11-supply-blocks.html`, with the supply rails of a diamond and a Reynor ZvP game with the same blocked time (42 s) in `docs/blog/img/` (2026-11-30) |
| S08 help, facts, release 3.4 | docs done, release open | help page, `replay-tracker-facts.md`, `time-management.md`, `statistical-analysis.md`; release 3.4 waits for the maintainer's OK (3.3 is not pushed yet) |
| S10 blocks between samples | optional, not started | |
