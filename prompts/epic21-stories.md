# Epic 21 — Implementation stories

| | |
|---|---|
| **Epic** | [prompts/epic21-supply-blocks.md](epic21-supply-blocks.md) (F-*, OQ-*, sections 3.x) |
| **Maintainer's description** | [prompts/epic21-supplyBlocks-visual.txt](epic21-supplyBlocks-visual.txt) |
| **Spike** | [knowhow/epic21-supply-spike/](../knowhow/epic21-supply-spike/) |
| **Created** | 2026-11-29 |
| **Status** | Implemented except the release 3.4 (see the epic, section 8). The benchmark counts supply blocks only, not the opening (F-14). |
| **Precedence** | 1. the decisions in epic §4 → 2. this file → 3. the rest of the epic |

Written for the agents that implement Epic 21 and for the maintainer who reviews them.

## 0. Read this first

### 0.1 Binding decisions

| Topic | Decision | Epic |
|---|---|---|
| Block | free supply below 1: `used > cap − 1`, cap below 200. `65.5/66` is a block. | 3.1 |
| Maxed | cap 200 (or more) and `used ≥ 198.5` (3.5.1; was `used > 199`): black | 3.1 |
| Opening block | gray zone; its own label part `opening 14 s`; not in the block count | OQ-1 |
| Cause window | 400 loops (18 s, `LarvaGameClock.OVERLORD_EGG_LOOPS`), losses 18–30 s before only in the red tooltip | OQ-4, F-10 |
| Causality | a loss counts only if `used ≤ min(cap + lost, 200) − 1` at the first blocked sample | 3.1 |
| Color | most lost supply; ties purple > yellow > orange | OQ-2 |
| Side | nearer an enemy town hall than any own or allied one, at the loop of death; else starting locations | OQ-3 |
| Killed overlord eggs | in scope: a loss of 8 supply, a line from egg start to death | OQ-5, F-12 |
| Hatchery ends a block | tooltip only, no line | OQ-6 |
| Labels | `Supply Management` / `Rank: top 55% **dia**` / `3 supply blocks (41 s)` / `opening 14 s, maxed for 1:08` | OQ-7, OQ-8, 3.5 |
| Rail | hatchery rail style (`LarvaRailStyle`), track and overlord lane outlined purple (106, 76, 147) (2026-11-30) | 3.3, 3.5 |
| Benchmark | preventive share, bands from pooled league shares per matchup, higher is better | OQ-8, 3.7 |

The maintainer wrote `Rank: 55% *dia*`. The stories use `Rank: top 55% **dia**`, the text every other ranking in the module uses (E20-S12); dropping `top` is a one-line change in S12 if the maintainer wants it.

### 0.2 Rules for every story

- Java 7 source level: no lambdas, no streams, no Java 8 API (the compiler does not catch API calls).
- Compute in loops; show times only through `LarvaGameClock` (`knowhow/time-management.md`). `LarvaTimeBasisGuardTest` must stay green. New constants: `OVERLORD_EGG_LOOPS = 400` (measured, F-1), the cause window = that constant, the 30 s tooltip look-back = `LarvaGameClock.secondsToLoops( 30 )`.
- Supply values in fixed point (`foodUsed`/`foodMade` ×4096) in the model; convert only for display (`formatSupply`).
- New logic in `io.github.minetonight.larvasecondslostextmod.supply`; existing big classes (`LarvaReplayAnalyzer`, `LarvaTimelineModelBuilder`, `LarvaTimelinePreviewComp`) only call into it.
- JUnit tests on synthetic events in `test/io/github/minetonight/larvasecondslostextmod/supply/` (`ant TEST`). Replays only in goldens and CLIs.
- Never run a headless tool while Scelight is running; one headless JVM at a time (`knowhow/running-scelight.md`).
- Goldens and pixel references change only with a reviewed diff; the maintainer accepts them.
- Nothing is committed by an agent unless the maintainer asks (`/commit`).

### 0.3 Fixtures

- `benchmark-data/queensMoved/*.SC2Replay` (5.0.16: 8 workers, hatchery 4 supply; opening block 12/12 from 0:28 to 1:47; hatchery killed at 3:41 with 30.5/28 after it; overlords killed at 7:52, 10:15, 13:15 and later).
- `benchmark-data/queens-scenarios/*.SC2Replay` (custom scenarios).
- The corpus list `benchmark-data/tmp/bands-replays.tsv` (written by `benchmark_bands.py list`; `ant MILESTONE_BANDS` writes `benchmark-data/tmp/milestone-replays.tsv` with the ZvZ opponents).

## 1. Story index

| Story | Title | Size | Needs | Status |
|---|---|---|---|---|
| S14 | Spike: cause window, benchmark metric, egg commands | S | — | done |
| S01 | Event collector and cap ledger | M | S14 | done |
| S09 | Overlord eggs from commands | M | S01 | done |
| S02 | Block detector | M | S01 | done |
| S03 | Causes and sides | M | S02, S09 | done |
| S04 | Overlord timing | S | S02, S09 | done |
| S05 | Dump CLI, corpus check, golden | M | S03, S04 | done |
| S06 | Rail view model, tooltips, label lines | M | S04 | done |
| S07 | Paint the rail and the lane | M | S06 | done |
| S11 | Band tool and band file | M | S05 | done |
| S12 | Rating formatter and the rank line | S | S11, S06 | done |
| S13 | Supply Management on the multi page | M | S11 | done |
| S15 | Blog post | S | S14 | done |
| S08 | Help, facts, release 3.4 | S | all | docs done, release open |
| S10 | Optional: blocks between two samples | L | S05 | |

## 2. Phase 0 — Spike

### E21-S14 — Cause window, benchmark metric, egg commands (done)

**Result:** epic F-10 (no window separates skill better: 18 s chosen), F-11 (preventive share, pooled bands), F-12 (command matching 99.1% precision, 92.7% recall), F-13 (pro habits). Script `knowhow/epic21-supply-spike/supply_tuning.py.txt`.

## 3. Phase 1 — Supply model

### E21-S01 — Event collector and cap ledger

**Files:** `supply/SupplyEventCollector.java`, `supply/PlayerSupplyEvents.java`, `supply/SupplyCapLedger.java`, `supply/TownHall.java`; tests `SupplyCapLedgerTest`, `SupplyEventCollectorTest` (the collector's pure parts: tag → type tracking, provider kind).

**Do:**

- `SupplyEventCollector.collect( IEvent[] trackerEvents, PlayerResolver )` → `Map< Integer, PlayerSupplyEvents >` by player id, plus a `List< TownHall >` of all players. One pass, like `QueenEvidenceCollector`:
  - `PlayerStats`: loop, `foodUsed`, `foodMade` (fixed point).
  - Tag → type map from `UnitBorn`/`UnitInit`/`UnitTypeChange`; `UnitInit` marks a building unfinished until its `UnitDone`.
  - Cap events: `UnitBorn` of an overlord-family unit (type starting with `Overlord` or `Overseer`) after loop 0; `UnitDone` of `Hatchery`; `UnitDied` of a finished town hall or overlord-family unit, with killer player id and point.
  - Egg starts: `UnitTypeChange` to `Egg` (tag, loop). Births from eggs: `UnitBorn` with `creatorAbilityName = LarvaTrain` (unit type, creator tag, loop).
  - Egg deaths: `UnitDied` of a tag whose type is `Egg`, with killer and point.
  - Freed supply: `UnitInit` of a building by the player (drone consumed), and `UnitDied` of any own unit that is not a building, egg, larva or overlord-family unit (loop only).
  - Town halls of every player (`Hatchery`, `Lair`, `Hive`, `Nexus`, `CommandCenter`, `OrbitalCommand`, `PlanetaryFortress`, flying CCs): owner, point, from `UnitInit`/`UnitBorn` to `UnitDied`.
- `SupplyCapLedger( firstFoodMade, capEvents )`: overlord value 8 × 4096, town hall value `firstFoodMade − 8 × 4096` (F-2, F-9); `capAt( loop )` (events at a loop count from that loop on); `verify( samples )` returns the mismatch count, where a sample at loop L is compared with the cap **before** events at L; `capAtSample( sample )` = the sample's own `foodMade` when they disagree (resync).
- No caps at 200 inside the ledger; `min( cap, 200 × 4096 )` only where blocks are decided.

**Done when:** tests cover overlord born, hatchery done, overlord killed, finished and unfinished hatchery killed, Overlord → Overseer then killed, town hall 6 and 4, same-loop sample and event, resync; `ant TEST` passes.

### E21-S09 — Overlord eggs from commands

**Files:** `supply/OverlordEggCommands.java`; test `OverlordEggCommandsTest`.

**Do:**

- `OverlordEggCommands.collect( IEvent[] gameEvents, List< int[] > deaths, PlayerResolver )`: through `queens/ReplayCommandStream.read`, keep per player id every command with ability `Larva` (loop, command id, selection tags). Same user → player mapping as `QueenEvidenceCollector.playerIdOfUser`.
- `isOverlordEgg( playerId, larvaTag, eggStartLoop )`: the latest `Larva/*` command of that player with `eggStartLoop − 8 ≤ loop ≤ eggStartLoop` whose selection contains the tag; true if its command id is `Overlord` (F-12).
- `commandsEndLoop()` (the last command of any user), so callers can tell "no command" from "game events ended".

**Done when:** tests cover one command and several eggs over 0–3 loops, a Drone command right before an Overlord command, a larva not in the selection, a command 9 loops before (no match); on `queensMoved` every overlord egg that hatched matches (S05 dump).

### E21-S02 — Block detector

**Files:** `supply/SupplyBlockDetector.java`, `supply/SupplyBlock.java`; test `SupplyBlockDetectorTest`.

**Do:**

- Input: the player's samples, ledger, egg starts (minus overlord eggs: hatched overlords by creator tag, and killed eggs that S09 calls overlord eggs), cap events, freed-supply events, last live sample loop.
- Blocked at a sample: `used > min( cap, 200 ) − 1` with cap below 200; maxed: cap at 200 or more and `used ≥ 198.5` (fixed point; 3.5.1, was `used > 199`). Runs of samples give zones; a change between blocked and maxed splits them.
- Start between the last unblocked sample `P` and the first blocked one `F` (F-3): the first cap-lowering loss in `( P, F ]`; else the last supply-costing egg start in `( P, F ]`; else `( P + F ) / 2`. End between the last blocked sample `L` and the next `N`: the first cap raise or freed-supply event in `( L, N ]`; else `( L + N ) / 2`; no `N`: the last live sample. Keep `startFoundBy`, `endFoundBy` (enum).
- Kind: OPENING when `F` comes before the first overlord born from an egg and the cap at `F` is 15 or less; MAXED; else BLOCK.
- `SupplyBlock`: kind, start, end, used and cap at `F` (the tooltip's `76/66`), found-by fields; the cause and overlord parts are filled by S03/S04 (immutable: S03/S04 return new instances or a separate result object, `SupplyBlockReport`).

**Done when:** tests cover an egg-started block ended by an overlord, a loss-started one, one ended by a hatchery, one ended by freed supply, one open at the game end, `65.5/66` blocked, `65/66` not, maxed then blocked after a loss, the opening block, a player who left (samples 0); `ant TEST` passes.

### E21-S03 — Causes and sides

**Files:** `supply/SupplyBlockCauseClassifier.java`, `supply/SupplyLoss.java`, `supply/SupplyBlockCause.java` (enum FORGOT, SCOUT_OVERLORD_LOST, OVERLORD_LOST_AT_HOME, HATCHERY_LOST, MAXED, OPENING); test `SupplyBlockCauseClassifierTest`.

**Do:**

- Losses: enemy-killed overlord-family units and finished town halls (from S01), and killed overlord eggs (S09), each with loop, kind (OVERLORD, OVERLORD_EGG, TOWN_HALL), supply (8, 8, town hall value) and side.
- Side: nearest town hall alive at the loop of death, own and allied (same team) vs enemy; no town hall on either side: nearest starting location (first town hall of each player).
- For each BLOCK zone: losses in `[ start − OVERLORD_EGG_LOOPS, F ]`; cause if `used(F) ≤ min( cap(F) + lost, 200 ) − 1`; color by most lost supply per group (town halls → purple, overlords and eggs own side → yellow, enemy side → orange), ties purple > yellow > orange; no cause → FORGOT. Keep the losses of the window, the losses inside the zone, and (FORGOT only) losses in `[ start − 30 s, start − 18 s )`.

**Done when:** tests cover each color, a loss that did not matter, two kinds (more supply wins; tie by order), a loss 1 loop outside the window, a killed overlord egg, a scouting overlord at an enemy natural, an overlord at the own fourth base on the enemy's half; `ant TEST` passes.

### E21-S04 — Overlord timing

**Files:** `supply/OverlordTiming.java`, `supply/OverlordEgg.java`, `supply/PlayerSupplyAnalysis.java`; test `OverlordTimingTest`; `LarvaGameClock.OVERLORD_EGG_LOOPS`.

**Do:**

- Per BLOCK and OPENING zone: overlords born in `( start, end ]` with their egg start (`Larva→Egg` of the creator tag, else `born − OVERLORD_EGG_LOOPS`); killed overlord eggs that are a cause or died inside the zone (egg start, death). `preventive = eggStart < start`.
- Verdict per zone: PREVENTIVE, REACTIVE, MIXED, NONE (no block-ending overlord), with the counts and the earliest/latest egg start relative to the zone start.
- `PlayerSupplyAnalysis`: the zones, block count and blocked loops (BLOCK only), opening loops, maxed loops, preventive and block-ending overlord counts (supply blocks only, not the opening: F-14; killed eggs not counted), ledger mismatches.
- `LarvaAnalysisReport.getSupplyAnalysisByPlayerName()`; `LarvaReplayAnalyzer.analyze` calls collector, egg commands, ledger, detector, classifier and timing once per replay (a small `supply/SupplyAnalyzer` facade).

**Done when:** tests cover preventive, reactive, mixed, none, an egg started exactly at the zone start (reactive), a missing egg event, a killed egg line; `ant TEST` passes; the multi golden does not change.

### E21-S05 — Dump CLI, corpus check, golden

**Files:** `LarvaSupplyBlockDumpCli.java` (dev only, like `LarvaMilestoneDumpCli`); `build.xml` targets `TEST_GOLDEN_SUPPLY`, `GOLDEN_SUPPLY_REGENERATE`; `test/golden/epic21-supply.txt`.

**Do:**

- `--list <tsv>` (the milestone list format, optional role column) or `--replays <files>`; per zone one CSV line `file,player,role,matchup,kind,cause,startLoop,endLoop,startFoundBy,endFoundBy,used,cap,losses,overlords,preventive,verdict`, per player one `#player` line: ledger mismatches, blocks, blocked loops, opening loops, maxed loops, preventive, block-ending overlords, last live loop, game loops.
- The golden: the dump of `benchmark-data/queensMoved` and `benchmark-data/queens-scenarios` (fixed formats, file names only).
- Corpus check: run on `benchmark-data/tmp/milestone-replays.tsv` (with the ZvZ opponents) and compare with F-5: preventive shares per league within ±2 points, colors within ±2 points, 96% or more of starts pinned to an event, ledger mismatches only in the 5 player-games of F-2.

**Done when:** `ant TEST_GOLDEN_SUPPLY` passes; the corpus check numbers are in the epic's status; the maintainer has looked at the golden.

## 4. Phase 2 — Replay page

### E21-S06 — Rail view model, tooltips, label lines

**Files:** `LarvaSupplyRailModel.java`, `LarvaSupplyRailModelBuilder.java`, `LarvaSupplyTooltipText.java`; `LarvaTimelineModel` (`playerSupplyRailMap`), `LarvaTimelineModelBuilder` (fills it), `LarvaTimelineGoldenFormatter` (format 4); move `buildSnapshotTooltipLines` and `formatSupply` into a shared helper both builders use; tests `LarvaSupplyRailModelBuilderTest`, `LarvaSupplyTooltipTextTest`.

**Do:**

- Model per player: zones (kind/color, start and end in ms via `LarvaGameClock.loopToMs` as the other rows, tooltip HTML), lines (start, end, color, killed flag), label lines 1–4 (line 2 filled by S12, `Rank: n/a` until then).
- Tooltips exactly as epic 3.4, all times via `LarvaGameClock`; durations under 60 s as `19 s`, else `m:ss`.
- Label line 3: `n supply block(s) (41 s)`; line 4: `opening 14 s`, `maxed for 1:08`, joined with `, `, left out when zero (OQ-7).

**Done when:** tests cover every title, cause line (one, several, egg, red with an 18–30 s loss), every `Ended by`, every verdict, the opening and maxed texts, the label lines with and without parts; `ant TEST` passes.

### E21-S07 — Paint the rail and the lane

**Files:** `LarvaSupplyRailPainter.java`; `LarvaRailStyle.java` (track, bar and tick look shared with the hatchery rails); `LarvaTimelinePreviewComp` (calls it after the phase table, adds its height; paints its own rails through `LarvaRailStyle`); test `LarvaSupplyRailTest` (zone pixels in the right colors, purple outline at the rail and lane edges, green and red bars in the lane, the killed-egg tick, the lane name, hotspots, nothing below).

**Do:**

- Rail in the hatchery rail style, shared through `LarvaRailStyle` (restyled 2026-11-30 at the maintainer's request): 16 px rounded gray track outlined purple (106, 76, 147), zones as rounded bars inset 2 px with the dark outline; on top the overlord lane like an inject lane: 6 px rounded track outlined purple, 4 px above the rail, named `Overlords` in purple; lines as rounded bars in it; killed-egg lines end in a black tick like the missed-larva ticks.
- Label column: four lines (line 1 `OUTLINE_COLOR`, line 2 with the bold league part, lines 3–4 `SUBTLE_TEXT_COLOR`).
- Hotspots for zones only; the row height follows its label lines; gaps 19 px text to text (E20-S13).
- Existing phase- and milestone-table pixel references must not change.

**Done when:** `ant TEST` passes; in Scelight at 1280 and 1920 px on a ZvZ with both players nothing overlaps and the gaps measure 19 px; screenshot `knowhow/epic21-supply-rail.png` with a red, an orange or yellow, a gray zone, green and red lines, and the rank line.

## 5. Phase 3 — Benchmark

### E21-S11 — Band tool and band file

**Files:** `benchmark-data/tools/supply_bands.py`; `build.xml` target `SUPPLY_BANDS`; `src/.../larva-supply-bands.properties`; `benchmark-data/exports/supply-blocks.csv`, `benchmark-data/exports/supply-bands.md`.

**Do:**

- `list`: reuse `milestone_bands.py`'s list (primary Zergs and ZvZ opponents with role).
- `bands <csv>`: per bucket (ALL, ZVP, ZVT, ZVZ; ALL and the non-ZvZ buckets use `primary` lines only, ZVZ both roles, as `milestone_bands.py`), per league the pooled share `sum(preventive) / sum(block-ending overlords)` over its games with at least one block-ending overlord, at least 20 such games; drop going down from pro a league whose share is not higher than the next kept league above, naming it in that tier (`masters/GM`); tier starts halfway between shares, the weakest half a step below its own; per mille integers. Report: per bucket and league the pooled share with `games` and `overlords`, the tier starts, the dropped leagues and why.
- `SUPPLY_BANDS` (depends `COMPILE,REQUIRE_SCELIGHT_FOLDER,BENCHMARK_MMR_RANGES`): list → `LarvaSupplyBlockDumpCli --list` (player lines) → `bands`.

**Done when:** the shares in the report equal F-5/F-6 within ±2 points; `LarvaSupplyBenchmarkRatingFormatterTest` (S12) loads the generated file; the command runs without hand edits.

### E21-S12 — Rating formatter and the rank line

**Files:** `LarvaSupplyBenchmarkRatingFormatter.java`; `test/resources/larva-supply-bands-fixture.properties` (copied by `COMPILE_TESTS` ahead of the generated file, as the other fixtures); test `LarvaSupplyBenchmarkRatingFormatterTest`; `LarvaSupplyRailModelBuilder` (line 2).

**Do:**

- Keys `PREVENTIVE_OVERLORDS.<LarvaMatchupBucket>`; `LarvaBenchmarkTiers.parse( key, value, true )` (higher is better, values per mille).
- `rank( bucket, preventive, total )`: `total == 0` and no blocks → `no supply blocks`; `total == 0` with blocks → `n/a`; below the weakest tier → `aim for 40%`; else `tiers.rankTopPercent` (bold label). Missing or broken file: log once, `n/a`.
- Rail line 2: `Rank: ` + ranking, bold label part, against the game's matchup bucket (`ReplaySummary` matchup as E20-S09; unknown → ALL).

**Done when:** tests cover the tiers, the best tier capped at top 5%, `aim for`, `no supply blocks`, `n/a`, a missing key, a malformed file, the packaged file loads; `ant TEST` passes.

### E21-S13 — Supply Management on the multi page

**Files:** `LarvaAggregationPlayerRecord` (preventive, block-ending overlords, blocks, blocked loops per game), `LarvaAggregationRecordBuilder`, `LarvaAggregator` + a new `LarvaAggregatedSupplyCell`, `LarvaMultiAnalysisViewModelBuilder` (a `supplyTable`), `LarvaMultiAnalysisDumpFormatter`, `LarvaMultiViewGoldenCheck`; goldens.

**Do:**

- Per bucket: pooled preventive share `65% (123/190)` (bold percent) and its ranking (ditto row `"  ranking`, as the milestone table), `Supply blocks / game` (mean, one decimal), `Blocked / game` (median, `m:ss` or `41 s`).
- Table title "Supply Management", under the milestone table, same column layout.
- `HELP_LINE` mentions that the preventive share is pooled over games.

**Done when:** `ant TEST` and `ant TEST_GOLDEN_MULTI` pass (golden regenerated, only the new table added); screenshot of the multi page with two players.

## 6. Phase 4 — Docs and release

### E21-S15 — Blog post

**File:** `docs/blog/2026-11-supply-blocks.html` (HTML, images by relative path from `docs/blog/img/`). Audience: StarCraft II Zerg players. The skill findings: pros are blocked more often but shorter; preventive overlords by league; one overlord at a time with spare supply; the opening block; hatcheries as supply; what the new rail shows. Numbers only from the epic (F-5, F-6, F-11, F-13).

### E21-S08 — Help, facts, release 3.4

**Do:**

- Help page: a **Supply Management** bullet (zones and colors, the 18 s rule, sides, lines including killed eggs, the opening block, hatcheries ending blocks, the rank and what it rates, blocks under 7 s may be missed); the multi-page table.
- `knowhow/replay-tracker-facts.md`: a Supply section (F-1, F-2, F-12, F-9). `knowhow/time-management.md`: overlord egg 400 loops in the game-data table.
- `docs/benchmarking/statistical-analysis.md`: "Supply bands" (pooled shares, why not medians).
- Release 3.4 per `RELEASING.md`, with the maintainer's OK; the Pages push waits for the maintainer's login.

**Done when:** the help describes the rail and the table; the maintainer approved and published.

## 7. Optional

### E21-S10 — Blocks between two samples

Track used supply between samples (hatched egg supply by unit type at its egg start, minus deaths and building starts, resynced at each sample) to find blocks under 7.1 s and pin the 4% of starts S02 cannot. Needs a unit supply table per patch (F-9); measure the gain on the corpus first.
