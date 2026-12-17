# Epic 22 — Implementation stories

| | |
|---|---|
| **Epic** | [prompts/epic22-larva-rhythm.md](epic22-larva-rhythm.md) (F-*, OQ-*, sections 3.x) |
| **Maintainer's hand-off** | [knowhow/plan-for-larva-spending-rhythm.md](../knowhow/plan-for-larva-spending-rhythm.md) |
| **Spike** | `knowhow/epic22-rhythm-spike/` (written by S01) |
| **Created** | 2026-12-03 |
| **Status** | Implemented (2026-12-03); 3.5 committed in the Pages clone, not pushed (epic §8), with the maintainer's review fixes (epic F-14). S14 written as a draft (`docs/blog/2026-12-larva-rhythm.html`), S15 not started. Open questions decided: every default accepted, OQ-10 the larva wait is not rated (maintainer, 2026-12-03). |
| **Precedence** | 1. the decisions in epic §4 and the spike results in 0.4 below → 2. this file → 3. the rest of the epic |

Written for the agents that implement Epic 22 and for the maintainer who reviews them.

## 0. Read this first

### 0.1 Binding decisions

| Topic | Decision | Epic |
|---|---|---|
| Eggs | every `Larva → Egg` of the player counts, overlords included | 0.1, 3.1 |
| Round | eggs chain while each is at most `ROUND_MERGE_LOOPS` (3 s, 67 loops) after the previous one; round start = first egg | 3.1, OQ-9 |
| Gap | start of the next round minus start of this round; the last round has none | 3.1 |
| Unusable time | loops of the gap with no larva on any hatchery, or inside a supply zone (`OPENING`, `BLOCK`, `MAXED`), counted once where both hold | 3.1 |
| Kept gap | unusable time at most half of the gap; more than half → left out | OQ-1, OQ-2 |
| Phase | a gap: the phase of its first round; a larva: the phase of its birth; four phases (Early, Mid, Late, End), no splitting | OQ-3, OQ-5 |
| Spending gap | mean of the kept gaps, in loops; no kept gap → `n/a` | 0.1 |
| Larva wait | per larva that became an egg: egg start − birth; phase value = mean; killed larva and larva alive at the end left out of the mean, counted in the dump | OQ-4 |
| Could spend | at the first PlayerStats snapshot at or after the round's last egg: larva left ≥ 1, and (minerals ≥ 50 and free supply ≥ 1) or minerals ≥ 100; gas ignored | OQ-6 |
| Phase table rows | `Spending gap [s (rounds)]` `15.7 (42)`, `spending gap ranking`, `Larva wait [s]` `6.4`, `larva wait ranking`, after `larva missed ranking`; a ranking row only for a metric in the rated set (0.4) | OQ-7, 3.4 |
| Lane | `Larva spent`, between the Supply Management rail and the first hatchery rail, overlord-lane look; green tick per round; leftover box or red tick | 3.4 |
| Multi page | the same rows, **pooled** over the games as the larva rows (summed loops / summed counts) | 3.5 |
| Bands | per phase, All matchups, in `larva-benchmark-bands.properties`, key `gap.<PHASE>` (the parser also accepts `wait.<PHASE>`), values in loops, lower is better | OQ-8, 3.6 |
| Larva wait | shown, **not rated**: no `larva wait ranking` row; the missed-larva row keeps its ranking | OQ-10 |

### 0.2 Rules for every story

- Java 7 source level: no lambdas, no streams, no Java 8 API (the compiler does not catch API calls).
- Compute in loops; show times only through `LarvaGameClock` (`knowhow/time-management.md`). `LarvaTimeBasisGuardTest` must stay green. New constants through `LarvaGameClock.secondsToLoops` (`ROUND_MERGE_LOOPS`, the 5/10/15 s wait thresholds). A seconds-with-one-decimal display (`15.7`) needs a new `LarvaGameClock` method (S07); do not divide by 22.4 anywhere else.
- Supply values stay fixed point (×4096) in the model; display through `supply/SupplyUnits.format`.
- New logic in `io.github.minetonight.larvasecondslostextmod.rhythm`; the big classes (`LarvaReplayAnalyzer`, `LarvaTimelineModelBuilder`, `LarvaTimelinePreviewComp`) only call into it.
- JUnit tests on synthetic events and values in `test/io/github/minetonight/larvasecondslostextmod/rhythm/` (`ant TEST`). Replays only in goldens and CLIs.
- Never run a headless tool while Scelight is running; one headless JVM at a time (`knowhow/running-scelight.md`).
- Goldens and pixel references change only with a reviewed diff; the maintainer accepts them.
- Never write a player's identity keys (region-S2-realm-id) or the maintainer's private replay paths into a committed file (`knowhow/forget-analysis.md`).
- Nothing is committed by an agent unless the maintainer asks (`/commit`).

### 0.3 Fixtures

- `benchmark-data/queensMoved/*.SC2Replay` (5.0.16: 8 workers, hatchery 4 supply; opening block, a killed hatchery at 3:41, killed overlords; facts in `epic21-stories.md` 0.3).
- `benchmark-data/queens-scenarios/*.SC2Replay` (custom scenarios).
- Corpus lists: `benchmark-data/tmp/bands-replays.tsv` (`benchmark_bands.py list`, primary Zergs, used by `ant BENCHMARK_BANDS`) and `benchmark-data/tmp/milestone-replays.tsv` (`ant MILESTONE_BANDS`, with the ZvZ opponents and a role column).
- The maintainer's games for the F-1 sanity check: the forget analysis list (`knowhow/forget-analysis.md`, outputs under the gitignored `maintainer-analysis/`).

### 0.4 Spike results (filled by S01, read by every later story)

S01 writes the measured values here and in the epic. Until then the defaults hold.

| Setting | Default | After S01 (2026-12-03) |
|---|---|---|
| `ROUND_MERGE_LOOPS` | 67 (3 s) | **67** (2 s equal, 5 s worse; F-7) |
| Kept-gap rule | maintainer's rule, more than 50% unusable → left out | **unchanged** (all gaps, 75% and subtracted within 0.02 of ρ; F-7) |
| Larva wait number | mean | **mean** shown; median and shares over 5/10/15 s in the dump (F-8) |
| Rated set (metric × phase) | none until measured | **spending gap: EARLY, MID, LATE** (`benchmark_bands.py` rates only these three phases; End has too few games). **Larva wait: not rated** (OQ-10, maintainer 2026-12-03) |
| Band scope | per phase, All matchups | **per phase, All matchups** (F-9) |
| Larva wait vs missed-larva ρ per phase | — | Early 0.88, Mid 0.94, Late 0.87, End 0.83 (F-8) |

OQ-10 is decided: the larva wait is not rated, so the phase tables have three new rows (spending gap, spending gap ranking, larva wait).

A default changes only on the evidence its epic row names (OQ-1: ρ with MMR higher by 0.05 or more; OQ-9: "clearly better"; OQ-8: matchups more than one league step apart). When one changes, S01 ends with the numbers for the maintainer, and S02 waits for the OK.

## 1. Story index

| Story | Title | Size | Needs | Status |
|---|---|---|---|---|
| S01 | Spike: rhythm and wait over the corpus | M | — | done |
| S02 | Larva life collector | M | S01 | done |
| S03 | Rounds and gaps | M | S02 | done |
| S04 | Larva wait | S | S02 | done |
| S05 | Rhythm analyzer, round snapshots, report | S | S03, S04 | done |
| S06 | Dump CLI, golden, corpus check | M | S05 | done |
| S07 | Phase table value rows | S | S05 | done |
| S08 | Larva spent lane model and tooltips | M | S05 | done |
| S09 | Paint the lane | M | S08 | done |
| S10 | Band columns, band tool, band keys | M | S06 | done |
| S11 | Rating formatter and ranking rows | S | S10, S07 | done |
| S12 | Multi page rows | M | S10 | done |
| S13 | Help, facts, release 3.5 | S | all | done except the push |
| S14 | Optional: blog post | S | S01 | done (draft, epic F-14) |
| S15 | Optional: exact gaps in the larva leaks report | S | S06 | |

Order: S01 → S02 → S03 + S04 → S05 → S06 → S07 → S08 → S09 → S10 → S11 → S12 → S13. S14 any time after S01.

## 2. Phase 0 — Spike

### E22-S01 — Rhythm and wait over the corpus (done)

**Result:** epic F-6 (the gap is the best metric in Early, Mid and Late), F-7 (no default changed), F-8 (the wait repeats the missed-larva rate), F-9 (no matchup bands), F-10 (15.6 s on the maintainer's games against 15.7 s sliced), F-11 (rated set, OQ-10). Probe output `benchmark-data/tmp/epic22-rhythm-probe.tsv`.

**Files:** `knowhow/epic22-rhythm-spike/RhythmProbe.java.txt` (throwaway `main`, compiled with the module's `bin` into a scratch folder, run with Java 8, as `SupplyEventProbe` in Epic 21), `knowhow/epic22-rhythm-spike/rhythm_tuning.py.txt` (standard library only); probe output in `benchmark-data/tmp/` (not committed); findings into the epic (§2 F-6 onward, §4 outcome per OQ, §8) and into 0.4 above.

**Do:**

- **Probe**, per replay: run `LarvaReplayAnalyzer.analyze` for the phase intervals, the missed-larva rate per phase and the supply zones; one own pass over the tracker events for every larva's birth and end (tag, loop, end kind) and the egg starts. Per player-game and phase, write:
  - rounds for merge windows 2, 3 and 5 s;
  - gaps: all, kept at 50% and at 75% unusable, and all gaps minus their unusable time; mean and median of each; counts;
  - larva wait: mean, median, share over 5, 10 and 15 s, unused larva (died, alive at the end);
  - the phase's missed larva per hatchery per minute (the existing ranked metric);
  - file, player, role, matchup, league, MMR, game length.
- **Corpus:** `benchmark-data/tmp/milestone-replays.tsv` (primary Zergs plus the ZvZ opponents with their own MMR and league, as Epic 21 §1, second run).
- **Analysis** (`rhythm_tuning.py.txt`):
  - Per league and phase: the medians of the per-game values of each metric, as in Epic 21 F-5.
  - Spearman ρ with MMR over the ladder player-games, per metric and phase (lower is better, so a good metric has negative ρ).
  - OQ-1: ρ of the kept-gap mean vs the all-gaps mean vs the subtracted mean. OQ-2: 50% vs 75%. OQ-9: 2, 3, 5 s.
  - OQ-4: ρ of the wait mean vs the shares over N s.
  - ρ between the larva wait and the missed-larva rate per phase (risk: same number twice; above 0.8 → only the stronger is rated).
  - OQ-8: per matchup and phase the league medians; "more than one league step apart" = a matchup's median differs from All's by more than the median distance between neighbouring leagues in that phase.
  - **Rated set:** a metric and phase is rated if its league medians fall from silver to pro with at most one tie or inversion, and its |ρ| with MMR is at least the missed-larva rate's in that phase (epic 3.6).
- **Sanity check (F-1):** on the maintainer's games, the median of all gaps in Mid and Late should be near 15–16 s (the sliced analysis: 15.7 s). Report the module-style numbers next to it; no identities in the epic.

**Done when:** the epic has the per-league tables, the ρ tables and the sanity check; every OQ the spike measures has its outcome written in epic §4; 0.4 is filled; probe and script are saved as `.txt`; if a default changed, the maintainer has seen the numbers and said OK.

## 3. Phase 1 — Model

### E22-S02 — Larva life collector

**Files:** `rhythm/LarvaLifeCollector.java`, `rhythm/LarvaLife.java`, `rhythm/PlayerLarvaLives.java`; tests `LarvaLifeCollectorTest`, `PlayerLarvaLivesTest`.

**Do:**

- `LarvaLifeCollector.collect( IEvent[] trackerEvents, int replayEndLoop )` → `Map< Integer, PlayerLarvaLives >` by player id. One pass, as `SupplyEventCollector.collect` (same tag helper: combined index + recycle; same owner field: control player id):
  - `UnitBorn` of `Larva`: a life starts (tag, birth loop, owner, creator tag when present).
  - `UnitTypeChange` of a live larva tag to `Egg`: the life ends, kind `EGG`, at that loop. An egg start of a tag with no recorded birth still counts as an egg start (no life, no wait); count them (`eggStartsWithoutBirth`).
  - `UnitDied` of a live larva tag: ends, kind `DIED`.
  - `UnitTypeChange` of a live larva to anything else: ends, kind `OTHER` (not expected; counted).
  - Still alive after the last event: ends at `replayEndLoop`, kind `ALIVE`.
  - `UnitBorn` whose creator tag is an egg of the player (`creatorAbilityName = LarvaTrain`): the hatched unit type per egg tag, for the tooltip (S08). Egg deaths per egg tag.
- `LarvaLife`: tag, birth loop, end loop, end kind, creator hatchery tag (nullable). Immutable.
- `PlayerLarvaLives`: lives sorted by birth; `eggStartLoops()` (sorted, including starts without a birth); `larvaCountAt( loop )` (a birth at L counts from L, an end at L stops counting at L); `noLarvaLoops( from, to )` (loops in `[from, to)` with count 0); `hatchedTypesByEggTag()`, `eggDeathLoopByTag()`. Build the step function once from sorted change points; queries by binary search.

**Done when:** tests cover birth → egg, birth → death, alive at the end, a recycled tag index giving two lives, an egg start without a birth, two larva born at the same loop, the count at exactly the birth loop and the egg loop, `noLarvaLoops` over a stretch with zero larva and at its edges, a zergling egg hatching two units; `ant TEST` passes.

### E22-S03 — Rounds and gaps

**Files:** `rhythm/SpendingRoundDetector.java`, `rhythm/SpendingRound.java`, `rhythm/SpendingGapFilter.java`, `rhythm/SpendingGap.java`; tests `SpendingRoundDetectorTest`, `SpendingGapFilterTest`.

**Do:**

- `ROUND_MERGE_LOOPS = LarvaGameClock.secondsToLoops( 3 )` in `SpendingRoundDetector` (or the 0.4 value).
- `SpendingRoundDetector.detect( List< Integer > sortedEggLoops )` → rounds: a new round starts when an egg is more than `ROUND_MERGE_LOOPS` after the **previous egg** (chaining, as `extras.py`). `SpendingRound`: start loop, end loop, egg count, egg tags.
- `SpendingGapFilter.filter( rounds, PlayerLarvaLives, List< SupplyZone > zones, Map< LarvaGamePhase, LarvaPhaseInterval > phases )` → gaps. Per pair of consecutive rounds:
  - `length` = next start − start;
  - `noLarvaLoops` in `[start, nextStart)`, `supplyLoops` = overlap with any zone, `unusableLoops` = the union of both (counted once);
  - `kept` = `unusableLoops * 2 <= length`; reason `KEPT`, or `NO_LARVA` / `SUPPLY` (whichever has more loops);
  - `subtractedLength` = `length − unusableLoops` (dump only, the OQ-1 alternative);
  - `phase` = the phase whose interval contains `start` (`[startLoop, endLoop)`); none → the last phase that started before it.

**Done when:** tests cover one round (no gap), eggs 67 loops apart (one round) and 68 (two), three eggs chaining over 120 loops (one round), a gap across a phase border (first phase), unusable exactly half (kept) and one loop more (left out), a gap overlapping a supply block, no-larva and block overlapping (counted once), a game with no eggs after the opening (no gaps), a phase with rounds but no kept gap; `ant TEST` passes.

### E22-S04 — Larva wait

**Files:** `rhythm/LarvaWaitCalculator.java`, `rhythm/RhythmPhaseStats.java`; test `LarvaWaitCalculatorTest`.

**Do:**

- Per life with end kind `EGG`: wait = end − birth (loops); phase by birth loop.
- `RhythmPhaseStats` per phase, immutable, all in loops: rounds (rounds whose start is in the phase); kept gaps (count, sum); all gaps (count, sum, median); subtracted sum; waited larva (count, sum, median); waits over 5, 10, 15 s (`> secondsToLoops( n )`); unused larva (died, alive). Getters `getSpendingGapLoops()` and `getLarvaWaitLoops()` return the mean as `Double`, `null` when the count is 0.
- Medians: even count → mean of the two middle values (as `LarvaAggregator`).

**Done when:** tests cover the means, an even-count median, a larva born in Early and used in Mid (Early), a wait of 0, died and alive larva (unused, not in the mean), a wait exactly at 10 s (not over), an empty phase (`null`); `ant TEST` passes.

### E22-S05 — Rhythm analyzer, round snapshots, report

**Files:** `rhythm/RhythmAnalyzer.java`, `rhythm/PlayerRhythmAnalysis.java`, `rhythm/RoundSnapshot.java`; `LarvaAnalysisReport` (field, constructor parameter, `getRhythmAnalysisByPlayerName()`; keep a delegating constructor with an empty map for existing callers), `LarvaReplayAnalyzer` (`buildRhythmAnalyses`); test `RhythmAnalyzerTest`.

**Do:**

- `RhythmAnalyzer.analyzePlayer( PlayerLarvaLives, List< SupplyZone >, Map< LarvaGamePhase, LarvaPhaseInterval >, List< LarvaPlayerResourceSnapshot > )` → `PlayerRhythmAnalysis`: rounds, gaps, `RhythmPhaseStats` per phase, round snapshots, collector counts (`eggStartsWithoutBirth`, `OTHER` ends).
- `RoundSnapshot` per round: larva left = `larvaCountAt( round end )`; the first snapshot with `loop >= round end` (may be null); minerals, gas, used and made of that snapshot; `couldSpend` = larva left ≥ 1 and snapshot present and (minerals ≥ 50 and `min( made, 200×4096 ) − used ≥ 4096`, or minerals ≥ 100); the round's content: hatched types by egg tag, eggs killed, eggs not hatched at the end.
- `LarvaReplayAnalyzer`: after `buildPlayerPhaseTables` and the supply analyses, one `LarvaLifeCollector.collect` pass, then per player with a phase table: zones from `PlayerSupplyAnalysis.getBlocks()`, phase intervals from `LarvaPlayerPhaseTable`, snapshots from `resourceSnapshotsByPlayerName`; names through `resolvePlayerName`, as `buildSupplyAnalyses`. A player without a supply analysis gets no zones (only no-larva time counts).

**Done when:** tests cover could-spend: larva left 0 (no), minerals 49 (no), 50 with 1 free supply (yes), 50 while blocked (no), 100 while blocked (yes), no snapshot after the round (no); the round content (3 drones, 1 overlord; 2 zerglings from one egg; a killed egg); `ant TEST` passes; `ant TEST_GOLDEN_MULTI`, `TEST_GOLDEN_SUPPLY` and `TEST_GOLDEN_SCENARIO` do not change.

### E22-S06 — Dump CLI, golden, corpus check

**Files:** `LarvaRhythmDumpCli.java` (dev only, like `LarvaSupplyBlockDumpCli`); `build.xml` targets `GOLDEN_RHYTHM_RUN`, `TEST_GOLDEN_RHYTHM`, `GOLDEN_RHYTHM_REGENERATE` (copy the `GOLDEN_SUPPLY_*` targets); `test/golden/epic22-rhythm.txt`.

**Do:**

- `--list <tsv>` (milestone list format, optional role column) or `--replays <files>`. Per round one CSV line `file,player,role,matchup,phase,startLoop,endLoop,eggs,larvaLeft,couldSpend`; per gap a `#gap` line `file,player,phase,startLoop,length,noLarva,supply,unusable,kept,reason`; per player and phase a `#player` line with every `RhythmPhaseStats` value and the collector counts. Fixed formats, file names only, loops only.
- The golden: the dump of `benchmark-data/queensMoved` and `benchmark-data/queens-scenarios`.
- **Corpus check:** run on `benchmark-data/tmp/milestone-replays.tsv` and compare with S01. The probe and the module share the definition, so the league × phase medians should agree within ±2%; explain any difference. Also the share of egg starts without a birth and of `OTHER` ends (expect near 0).
- Add the corpus check to the epic as a finding ("The module on the corpus", as Epic 21 F-14) and to §8.

**Done when:** `ant TEST_GOLDEN_RHYTHM` passes; the corpus check is in the epic; the maintainer has looked at the golden.

## 4. Phase 2 — Replay page

### E22-S07 — Phase table value rows

**Files:** `LarvaGameClock` (a one-decimal seconds formatter from loops, e.g. `formatSecondsTenths( double loops )` → `15.7`); `LarvaPhaseTableViewModels` (two rows; an overload `fromPlayerPhaseTable( table, rhythm, report )`, the old signature passes `null`); `LarvaTimelinePreviewComp` (passes `report.getRhythmAnalysisByPlayerName().get( player )`, `PHASE_TABLE_BODY_ROW_COUNT`); tests `LarvaTablePainterTest`, `LarvaPhaseTableRenderFixture` (rhythm values for the fixture tables), `LarvaPhaseTablePixelParityTest`; `test/resources/phase-table-wide.png`, `phase-table-narrow.png`.

**Do:**

- Rows after `larva missed ranking`: `Spending gap [s (rounds)]` → `15.7 (42)` (rounds in the phase; no kept gap → `n/a`); `Larva wait [s]` → `6.4` (no waited larva → `n/a`). `null` rhythm → `n/a`.
- Regenerate the two pixel references with `-Dlarva.parity.writeDir=<dir>` and show the maintainer the old and new images: only the two new rows and the content below them moved.

**Done when:** `ant TEST` passes with the new references; a screenshot of a real replay's phase table (dev command `page-snapshot <label> <png> [width]`).

### E22-S08 — Larva spent lane model and tooltips

**Files:** `LarvaSpendingLaneModel.java`, `LarvaSpendingLaneModelBuilder.java`, `LarvaSpendingTooltipText.java`; `LarvaTimelineModel` (`playerSpendingLaneMap`, getter, constructor overload as for the supply rails), `LarvaTimelineModelBuilder` (fills it); tests `LarvaSpendingLaneModelBuilderTest`, `LarvaSpendingTooltipTextTest`.

**Do:**

- Model per player: one entry per round with its start in ms (`LarvaGameClock.loopToMs`, as the supply rail), larva left, `couldSpend`, and the tooltip HTML. Whether a box fits or the tick turns red depends on the paint width, so the painter decides (S09); the tooltip is the same either way.
- Tooltip, exactly as epic 3.4, times via `LarvaGameClock.format`, durations under 60 s as `14 s`, else `m:ss`:
  - title `Larva spent: n egg(s)`;
  - `Round: 7:42 - 7:44 (3 drones, 1 overlord)`; one egg: `Round: 7:42 (1 drone)`; killed or unhatched eggs: `, 1 egg killed`, `, 1 still an egg at the end`;
  - `Gap since the last round: 14 s`, with ` (left out: no larva for most of it)` or ` (left out: supply blocked for most of it)` when that gap was not kept; no line for the first round;
  - `Larva left: 3 (minerals and supply allowed more)`, `Larva left: 2 (not enough minerals or supply at 7:46)`, `Larva left: 0`;
  - `Supply: 70/90 at 7:46` and the resource snapshot lines as `LarvaSupplyTooltipText`; no snapshot → `Supply: unknown`.

**Done when:** tests cover every title, round, gap, larva-left and snapshot variant; `ant TEST` passes.

### E22-S09 — Paint the lane

**Files:** `LarvaSpendingLanePainter.java`; `LarvaRailStyle` (the leftover red, shared lane drawing if needed); `LarvaTimelinePreviewComp` (paints the lane after the supply rail and before the first hatchery rail, adds its height, registers hotspots); test `LarvaSpendingLaneTest`.

**Do:**

- Lane in the overlord lane's look: 6 px rounded gray track, `Larva spent` in the label column left of it (as `Overlords`).
- Tick: 2 px wide, the lane's height, green (67, 160, 71), at the round start.
- Leftover box, when `couldSpend`: a rounded box starting right after the tick, as wide as `"00"` in the lane font plus 2 px padding each side, the larva left in it (above 99: `99`), filled in a red that differs clearly from the hatchery's 3-larva zone (look up that constant; pick and name the new one in `LarvaRailStyle`). If the next tick's x is inside the box: no box, this tick is red (198, 40, 40).
- Hotspots on ticks and boxes, with the S08 tooltip.
- `LarvaSupplyRailTest` and the hatchery rail pixels stay unchanged.
- **Density check (epic risk):** on a real mid game at 1280 and 1920 px, count leftover rounds shown as boxes vs red ticks. If fewer than one in five shows as a box at 1280 px, stop and bring the screenshot and the options (narrower box, single digit, box only where there is room) to the maintainer.

**Done when:** `ant TEST` passes (green and red tick pixels, box pixels and digits, the lane name, hotspots, nothing painted into the supply rail or the hatchery rails); in Scelight on a ZvZ with both players at 1280 and 1920 px nothing overlaps; screenshot `knowhow/epic22-larva-spent-lane.png` with green ticks, a box and a red tick.

## 5. Phase 3 — Benchmark

### E22-S10 — Band columns, band tool, band keys

**Files:** `LarvaPhaseRateDumpCli.java` (columns); `LarvaPhaseBenchmarkRatingFormatter.parse` (accepts `gap.*` and `wait.*`, lower is better); `benchmark-data/tools/benchmark_bands.py` (metrics, rated set, report); `src/.../larva-benchmark-bands.properties` (regenerated); `test/resources/larva-benchmark-bands-fixture.properties` (gap and wait keys); `benchmark-data/exports/phase-rates.csv`, `benchmark-data/exports/benchmark-bands.md`.

**Do:**

- **First** the parser: today it throws on any key but `spawned.*` and `missed.*`, and a failed load makes every phase ranking `n/a`. Accept `gap.<PHASE>` and `wait.<PHASE>` (lower is better) before the band file has them; a test loads a file with all four metrics.
- `LarvaPhaseRateDumpCli`: append columns at the end (older readers keep working): `spendingGapLoops` (mean of kept gaps, empty when none), `keptGaps`, `rounds`, `larvaWaitLoops` (empty when none), `waitedLarva`.
- `benchmark_bands.py`: `METRICS` gets `spendingGapLoops → (gap, lower is better)` and `larvaWaitLoops → (wait, lower is better)`; a `RATED` set from 0.4 limits which metric × phase pairs are written; values in loops (integers); the header comment says so. The existing rules stay (20 replays per league, halfway tier starts, two tiers needed, worse-than-above leagues dropped).
- Run `ant BENCHMARK_BANDS`.

**Done when:** the command runs without hand edits; the league medians in `benchmark-bands.md` match S01 within ±2%; the existing `spawned` and `missed` lines are unchanged; the packaged file loads in `LarvaPhaseBenchmarkRatingFormatterTest`; `ant TEST` passes.

### E22-S11 — Rating formatter and ranking rows

**Files:** `LarvaPhaseBenchmarkRatingFormatter` (`rankSpendingGap( phase, Double loops )`, `rankLarvaWait( phase, Double loops )`); `LarvaPhaseTableViewModels` (ranking rows for the metrics in the rated set; the row list is a constant, not read from the band file, so the table height stays fixed); `LarvaTimelinePreviewComp.PHASE_TABLE_BODY_ROW_COUNT`; tests `LarvaPhaseBenchmarkRatingFormatterTest`, `LarvaTablePainterTest`, `LarvaPhaseTablePixelParityTest` (references regenerated again).

**Do:**

- Same text and bold league as the larva ranking rows (`top 30% **dia**`, the weakest-tier text, `n/a` for a phase without a key or a `null` value).
- Rows `spending gap ranking` under `Spending gap [s (rounds)]` and `larva wait ranking` under `Larva wait [s]`, each only if its metric is in the rated set.

**Done when:** tests cover the direction (lower is better), the best tier, below the weakest tier, a phase without a key, `null`, the packaged file; pixel references regenerated and shown to the maintainer; `ant TEST` passes.

### E22-S12 — Multi page rows

**Files:** `LarvaAggregationPlayerRecord` (per phase: kept gaps, kept-gap loops, rounds, waited larva, wait loops; absent without a rhythm analysis), `LarvaAggregationRecordBuilder`, `LarvaAggregator` (pooled per bucket and phase, ranked with S11's methods), `LarvaAggregatedPhaseCell` (values, rankings), `LarvaMultiAnalysisViewModelBuilder` (`PHASE_ROW_LABELS`, cells), `LarvaMultiAnalysisDumpFormatter`, `LarvaMultiViewGoldenCheck`; `test/golden/epic17-multi-queensMoved.txt`; tests `LarvaAggregatorTest`, `LarvaAggregationRecordBuilderTest`, `LarvaMultiAnalysisViewModelBuilderTest`, `LarvaMultiAnalysisDumpFormatterTest`.

**Do:**

- Pooled as the larva rows (epic 3.5): gap = Σ kept-gap loops / Σ kept gaps; rounds = mean rounds per game in the phase, rounded; wait = Σ wait loops / Σ waited larva. Cells `15.7 (42)` and `6.4`, `n/a` when empty.
- The same rows and order as the replay page (value rows always, ranking rows for the rated set).

**Done when:** `ant TEST` and `ant TEST_GOLDEN_MULTI` pass (golden regenerated, only the new rows added); screenshot of the multi page with two players.

## 6. Phase 4 — Docs and release

### E22-S13 — Help, facts, release 3.5

**Do:**

- Help page (`help/larva-module-help.html`): the two phase-table rows (what a round and a gap are, which gaps are left out and why, the larva wait, lower is better, which phases are rated); a **Larva spent** bullet (ticks, the leftover box and its rule, red ticks, resources and supply sampled every 7 s). `help/larva-multi-tip.html` if the multi rows need a line.
- `knowhow/replay-tracker-facts.md`: a Larva section (larva `UnitBorn` with the hatchery as creator, the larva tag becomes the egg tag, larva deaths, egg starts without a birth if S06 found any).
- `knowhow/time-management.md`: `ROUND_MERGE_LOOPS` and the wait thresholds in the constants table; the new seconds formatter.
- `docs/benchmarking/statistical-analysis.md`: "Rhythm bands" (per-game means, league medians, lower is better, the rated set and why, corpus older than 5.0.16).
- `knowhow/forget-analysis.md`: one line that the module now has the exact gaps (`LarvaRhythmDumpCli`).
- Release 3.5 per `RELEASING.md`, with the maintainer's OK; the Pages push waits for the maintainer's login.

**Done when:** the help describes the rows and the lane; the maintainer approved and published.

## 7. Optional

### E22-S14 — Blog post

`docs/blog/2026-12-larva-rhythm.html`, as `docs/blog/2026-11-supply-blocks.html` (images in `docs/blog/img/`). Audience: StarCraft II Zerg players. Only if S01 finds something worth telling (how often each league spends, how long larva wait, pros vs the rest); numbers only from the epic.

### E22-S15 — Exact gaps in the larva leaks report

`benchmark-data/tools/forget/extras.py` reads the gaps from `LarvaRhythmDumpCli` instead of building them from 32-loop slices; `run_forget_analysis.sh` runs the dump; the report says which version it used. Check: the weekly medians move by less than one slice (1.43 s).
