# Epic 24 — Implementation stories

| | |
|---|---|
| **Epic** | [prompts/epic24-tp-matchups-resources-sq.md](epic24-tp-matchups-resources-sq.md) (F-*, OQ-*, sections 3.x) |
| **Maintainer's hand-off** | [prompts/epic24-v4.1-TvP ranking and SQs.txt](epic24-v4.1-TvP%20ranking%20and%20SQs.txt) |
| **Created** | 2026-12-16 |
| **Status** | Done (2026-12-16): release 4.1 built, checked in Scelight and committed in the Pages clone; the push waits for the maintainer. All open questions hold the agent's defaults (epic §4); the maintainer reviews them for 4.2. |
| **Precedence** | 1. the hand-off (epic 0.1) → 2. the agent's defaults (epic 0.2 and §4) and the measured results in 0.4 below → 3. this file → 4. the rest of the epic |

Written for the agents that implement Epic 24 and for the maintainer who reviews them afterwards. Version 4.1 ranks Terran and Protoss players in every matchup, shows games without a Zerg on the multi page, and adds a resource heat map with the spending quotient to every player block of the replay page.

## 0. Read this first

### 0.1 Binding decisions

| Topic | Decision | Epic |
|---|---|---|
| Buckets | New `TVT`, `TVP`, `PVT`, `PVP`; `ZERG_BUCKETS` unchanged; `TERRAN_BUCKETS = ALL, TVZ, TVP, TVT`, `PROTOSS_BUCKETS = ALL, PVZ, PVT, PVP`. | 3.1 |
| Replay page rankings | Every T/P ranking in all six T/P matchups, wherever the band file has the key; dropped keys read `n/a`. | 3.2 |
| Corpus | SpawningTool, 2023-01-01 to 2026-06-30, builds 60321 to 97363 (S01 found 8 workers at 97364), 1v1, Faster, ≥ 4:00. Ladder: own MMR → league (silver to GM), 40 per league and bucket. Pro: pro-only listing, both players, 60 per bucket. No toon handles in the manifest. | 3.3, OQ-18 to OQ-22 |
| Rated set of new buckets | The XvZ windows of the race as candidates; the epic 23 rule (OQ-17 there) per key; failing keys are not written. | 3.4, OQ-21 |
| Multi page | T/P records for any T/P 1v1; All + three matchups always; new matchups unranked; All ranked only while all games are XvZ; rows by matchup pair; Zerg-only pages unchanged; no SQ. | 3.5, OQ-14 to OQ-17 |
| Heat map | Three lanes (resources, minerals, gas), 8 px on 16 px rows, between the phase table and the time axis of every player block; levels ≤ 300 (track only), ≤ 600 yellow, ≤ 900 orange, ≤ 2,000 light red, ≤ 3,000 deep red, ≤ 5,000 purple, ≤ 10,000 blue, above indigo; one `PlayerStats` interval per window; neighbors of one level merge; every segment hoverable. | 3.6, OQ-7 to OQ-13 |
| SQ | Scelight's samples and formula; minerals-only and gas-only with the same formula; no samples → n/a; gas without income → n/a; U < 1 → 1. | 3.7, OQ-1 to OQ-4 |
| SQ ranking | `larva-sq-bands.properties`, keys `sq`, `sqminerals`, `sqgas` × nine buckets; higher is better; only 1v1 games of ≥ 4:00. | 3.7, OQ-5, OQ-6 |
| Labels | `Resources available (85 SQ) top 30% dia` (league bold); without ranking the SQ alone; shorter forms when too wide. | 3.6, OQ-11 |
| Version | 4.1, names unchanged. | OQ-23 |

### 0.2 Rules for every story

- Java 7 source level: no lambdas, no streams, no Java 8 API.
- Compute in loops; show times and rates only through `LarvaGameClock` (`knowhow/time-management.md`). `LarvaTimeBasisGuardTest` stays green.
- Supply values stay fixed point (×4096); display through `supply/SupplyUnits`.
- New logic in the new package `io.github.minetonight.larvasecondslostextmod.resources`; `LarvaReplayAnalyzer`, `LarvaAnalysisReport`, `LarvaTimelineModelBuilder` and `LarvaTimelinePreviewComp` only call into it.
- JUnit tests on synthetic data (`ant TEST`); replays only in goldens and CLIs.
- **Zerg stays equal:** `TEST_GOLDEN_MULTI` (Zerg part), `TEST_GOLDEN_SCENARIO`, `TEST_GOLDEN_SUPPLY` and `TEST_GOLDEN_RHYTHM` keep every line. The pixel references do not change.
- Goldens change only with a diff the agent has reviewed line by line; the review is noted in the story's **Done** line.
- Module texts are impersonal ("the player", never "you"), with correct plurals.
- Never run a headless tool while Scelight is running; one headless JVM at a time. Stopping Scelight with SIGTERM to test or deploy is allowed.
- Never write a player's identity keys (region-S2-realm-id) or private replay paths into a committed file. Lists go to `benchmark-data/tmp/`, downloads to `benchmark-data/raw-replays/`.
- Nothing is committed in this repository unless the maintainer asks. The release is committed in the Pages clone only; the push needs the maintainer's login (`RELEASING.md`).
- Never contact the Scelight author.
- The agent decides open points itself (the maintainer's order); every decision goes into the story's **Done** line and the epic's §8, and the final report lists it for 4.2.

### 0.3 Fixtures

- **Zerg:** `benchmark-data/queensMoved/`, `queens-scenarios/`, `injectsQueued/` as before.
- **TvZ, PvZ:** epic 23's four (`queensMoved/…(T)fificent`, `injectsQueued/…(T)CookieMan…`, `tp-fixtures/pvz-pro*`).
- **TvT, TvP, PvP** (S02): one public tournament replay each, from the pro downloads, copied to `benchmark-data/tp-fixtures/` as `tvt-pro - …`, `tvp-pro - …`, `pvp-pro - …`.
- **Corpus lists:** `benchmark-data/tmp/tp-replays.tsv` (now with the new matchups), `benchmark-data/tmp/milestone-replays.tsv` (Zerg).

### 0.4 Measured results (filled by S01, S04, S08 and S09)

| Story | Result |
|---|---|
| S01 | 593 replays after 10 with 8 starting workers (base build 97364) were left out. TVT 292 player-games (silver 46, gold 47, plat 40, dia 40, masters 22, GM 37, pro 60), TVP 292 (43, 45, 41, 42, 21, 40, 60), PVT 297 (43, 40, 51, 43, 22, 38, 60), PVP 280 (44, 40, 52, 46, **19**, **19**, 60). Under 20: PvP masters and GM. Details in the epic's F-10. |
| S04 | Kept (production + milestones + supply): TvT 9 + 2 + 1, TvP 10 (+ 2 capacity targets) + 2 + 0, PvT 4 + 2 + 0, PvP 2 + 0 + 0. Every Late window, every milestone from 66 workers on and three of the four supply keys fail; PvP keeps the least. Details and reasons in the epic's F-11. |
| S08 | 14 players of the resources golden (Zerg, TvZ, PvZ, TvT, TvP, PvP): the total SQ equals Scelight's for every one. |
| S09 | 24 of 27 keys written; not `sq.PVP`, `sqgas.ZVZ`, `sqgas.PVZ`. Total SQ ρ +0.60 to +0.70 (PvP +0.40), pros 125 to 143.5, silver 73 to 88; gas SQ on a lower scale (pro 74.5 to 96). Medians in the epic's F-12. |

## 1. Story index

| Story | Title | Size | Needs | Status |
|---|---|---|---|---|
| E24-S01 | Corpus download | M | — | done |
| E24-S02 | TvT, TvP, PvP fixtures | S | S01, S03 | done |
| E24-S03 | Matchup buckets | S | — | done |
| E24-S04 | Bands for the new matchups | M | S01, S03 | done |
| E24-S05 | Resource samples and SQ | S | — | done |
| E24-S06 | Heat-map model | S | S05 | done |
| E24-S07 | Heat-map painter and layout | M | S06 | done |
| E24-S08 | SQ dump and resources golden | S | S05, S06 | done |
| E24-S09 | SQ bands and ranking | M | S04, S07, S08 | done |
| E24-S10 | Multi page without a Zerg | M | S03 | done |
| E24-S11 | Help, legends and release 4.1 | S | all | done (push pending) |

Order: S01 (background) → S03 → S05 → S06 → S07 → S08 → S10 → S02 + S04 (after the downloads) → S09 → S11.

## Phase 0 — Data

### E24-S01 Corpus download

**Files:** `benchmark-data/tools/matchup_corpus_builder.py` (new); `benchmark-data/manifests/replay-corpus-tp-matchups.json` (new); `benchmark-data/tmp/matchup-corpus-state.json`, `benchmark-data/tmp/matchup-corpus-download.log`; downloads under `benchmark-data/raw-replays/tp-matchups/`.

**Do:**
- The tool of epic 3.3: `download --role ladder|pro [--matchups …] [--target N] [--max-pages N] [--sleep s] [--restart]`, `counts`.
- Run the ladder role for TvT, TvP and PvP with target 40, then the pro role with target 60, in the background.
- Write the counts table (bucket × league, pro, builds) into the epic's F-10 and 0.4 above; name the leagues under 20.

**Done when:** the manifest holds the downloads with region and MMR but no toon handles; every kept file is 1v1, Faster, ≥ 4:00, build 60321 to 97363; `counts` prints the table; F-10 is filled.

**Done (2026-12-16):** three parallel jobs (TvT in the main manifest; TvP and PvP in shards, `download --shard`, then `merge --shards TvP PvP`), ladder up to 70 pages, then pro. 593 replays kept; F-10 has the table and the skip reasons. Found on the way: base build 97364 (5.0.16) already starts with 8 workers; the boundary moved from 97425 to 97364 in `matchup_corpus_builder.py` and `production_dump.py`, and `merge` leaves out the 10 such downloads. PvP masters and GM stay at 19 player-games.

### E24-S02 TvT, TvP, PvP fixtures

**Files:** `benchmark-data/tp-fixtures/tvt-pro - …SC2Replay`, `tvp-pro - …`, `pvp-pro - …`; `LarvaSecondsLostExtMod/test/golden/epic23-production.txt`; `build.xml` (only if the fixture folder is not already a `--replays` argument).

**Do:**
- Pick from the pro downloads one public tournament game per matchup that lasts 12 to 20 minutes and reaches the Late phase for at least one player.
- Copy it with a readable name `(<race initial>)<player> VS (<race initial>)<player>`.
- Regenerate the production golden; review the diff: new blocks for the three replays; no change in the existing blocks except rankings that now appear.

**Done when:** `ant TEST_GOLDEN_PRODUCTION` passes on the regenerated golden; the review is noted.

**Done (2026-12-16):** `tvt-pro - (T)Percival VS (T)Vindicta` (SpawningTool 88074, 13:54), `tvp-pro - (T)HeroMarine VS (P)ShoWTimE` (89581, 13:06), `pvp-pro - (P)ShoWTimE VS (P)Zoun` (86903, 16:12; both players reach Late). The first PvP pick (SKillous vs trigger) stayed Early for both players and was replaced. The production golden was regenerated: +1,617 lines, 0 removed; reviewed: only the three new blocks, every new-matchup ranking `n/a` until S04. S04 did not change it: the production golden dumps values, not rankings.

## Phase 1 — Matchups

### E24-S03 Matchup buckets

**Files:** `LarvaMatchupBucket.java`, `LarvaAggregationResult.java` (`bucketsOf`), `LarvaTerranProtossTableViewModels.java` (javadoc of `bucket`), `LarvaAnalysisReport.java`, `ReplaySummaryService.java`, `LarvaAggregationPlayerRecord.java`, `LarvaPlayerMilestones.java` (javadocs), tests `LarvaMatchupBucketTest`, `LarvaTerranProtossTableViewModelsTest`.

**Do:**
- Add `TVT("TvT")`, `TVP("TvP")`, `PVT("PvT")`, `PVP("PvP")` after `PVZ`; `of()` returns them for the four pairings; `getPlayerRace()` covers them.
- Add `TERRAN_BUCKETS`, `PROTOSS_BUCKETS` and `bucketsOf(LarvaRace)`.
- Keep `LarvaAggregationResult.bucketsOf` as 4.0 (`ALL` + XvZ) until S10, so the multi page does not change in this story; S10 switches it.
- Check every caller of `of()` (`LarvaGameKinds.matchupOf`, `ReplaySummaryService.buildPlayerMatchupMap`, `LarvaAnalysisReport.getTerranProtossMilestones`, `LarvaTerranProtossTableViewModels.bucket`, `LarvaAggregationRecordBuilder.addTerranProtossPlayers`) for a null meaning "not ranked". Where a caller must keep 4.0 behavior until a later story, say so in a comment.
- Records (`addTerranProtossPlayers`) start to include TvT/TvP/PvP players. They stay invisible until S10: eligibility counts them, but `LarvaAggregator.recordsOf` only feeds buckets that exist. Check that a T/P player with a TvT record does not throw. If it would, S03 filters the records to XvZ until S10.

**Done when:** `of()` returns the new buckets; tests for all 3×3 pairings plus Random/null; the band formatters parse the new keys (test with fixture properties); the replay page ranks a TvT player when a fixture band file has `…TVT…` keys (unit test on `LarvaTerranProtossTableViewModels.milestoneTable`/`phaseTable`); `ant TEST` passes; Zerg goldens unchanged.

**Done (2026-12-16):** `LarvaMatchupBucketTest` covers the 3×3 pairings, `OTHER` and null; the production, milestone and supply formatters parse `TVT`/`TVP`/`PVT`/`PVP` keys from fixture properties and rank only their own bucket; `LarvaTerranProtossTableViewModelsTest.everyTerranAndProtossMatchupHasItsOwnBucket` builds TvT, TvP, PvT and PvP players (`TerranProtossTestPlayers.terranVs`/`protossVs`) and checks that a TvT milestone table ranks through the `TVT` keys. Callers of `of()` checked; records of the new matchups do not throw, and the multi page kept 4.0's buckets until S10. Zerg goldens byte-equal.

### E24-S04 Bands for the new matchups

**Files:** `benchmark-data/tools/production_bands.py`, `production_dump.py`, `production_band_writer.py`, `milestone_bands.py`, `supply_bands.py`; the band files `larva-production-bands.properties`, `larva-milestone-bands.properties`, `larva-supply-bands.properties`; `benchmark-data/exports/*.md` written by the tools.

**Do:**
- `production_bands.py list` adds the new manifest's player-games (ladder: league; pro: `pro`), with matchup `TvT`/`TvP`/`PvT`/`PvP` and bucket from race + opponent race; the counts table covers six buckets.
- `production_dump.py`: the bucket from the dump's matchup column (map `TvZ→TVZ`, `PvZ→PVZ`, `TvT→TVT`, `TvP→TVP`, `PvT→PVT`, `PvP→PVP`) instead of the race.
- `production_band_writer.RATED`: per metric, the new buckets get the windows of their race's XvZ bucket; the rule decides; failing keys are not written and are printed.
- `milestone_bands.py` and `supply_bands.py`: the new buckets and labels; Terran buckets → `PREVENTIVE_DEPOTS`, Protoss → `PREVENTIVE_PYLONS`.
- Run `ant MILESTONE_BANDS`, `ant SUPPLY_BANDS`, `ant PRODUCTION_BANDS` (Scelight stopped).
- Diff the band files: the XvZ and Zerg lines must be byte-equal; only new keys are added. Fill F-11 and 0.4: kept and dropped keys per new bucket, with the league medians.

**Done when:** the three targets run without hand edits; the diff only adds keys for the new buckets; `ant TEST` passes; F-11 is filled.

**Done (2026-12-16):** `ant MILESTONE_BANDS`, `SUPPLY_BANDS` and `PRODUCTION_BANDS` ran over the merged corpus (the T/P list: 779 ladder and 300 pro player-games against a Zerg, 1,161 of the new matchups). The milestone and supply runs gave new keys without a league signal (`DRONES_44.PVP` as one `silver/pro` tier), so the rule of 3.4 now runs in `milestone_bands.py` and `supply_bands.py` too, for the new buckets only (supply: the steps on its pooled shares, ρ on the per-game shares); their band step was rerun on the same dumps. Diffs reviewed: only new keys and header lines (milestones +6 keys, supply +1, production +27), apart from the older `PREVENTIVE_OVERLORDS.ZVT` 750/751 drift (751 kept: the committed tool on the unchanged dump writes it; no golden changes). The production test fixture got the 27 new keys (`packagedFileParsesAndHasTheFixturesKeys`), the supply test counts 7 buckets. `ant TEST` 787 OK; every golden target passes except the resources golden, which S09 regenerates.

## Phase 2 — Resources and SQ

### E24-S05 Resource samples and SQ

**Files:** `LarvaPlayerResourceSnapshot.java` (two rates), `LarvaReplayAnalyzer.java` (pass the rates), `LarvaAnalysisReport.java` (samples and `lastCmdLoop` per player name), new `resources/ResourceSample.java`, `resources/SpendingQuotient.java`, tests `resources/SpendingQuotientTest.java`.

**Do:**
- Add `mineralsCollectionRate` and `gasCollectionRate` (Integer, per game minute) to the snapshot, filled from `getMinsCollRate()` and `getGasCollRate()`; a second constructor keeps the old one working.
- `ResourceSample(loop, minerals, gas, mineralsRate, gasRate)`; `ResourceSample.fromSnapshots(List<LarvaPlayerResourceSnapshot>)`.
- `SpendingQuotient`: `static int scelight(int unspent, int income)` (Scelight's line, literally); `static SpendingQuotient of(List<ResourceSample> samples, int lastCmdLoop)` with `getTotal()`, `getMinerals()`, `getGas()` (Integer, null = n/a), the averages U and I per kind and the sample count; guards of 0.1.
- The report keeps `lastCmdLoop` per player name (from `IUser.getLastCmdLoop()` in the analyzer, where `repProc.getUsersByPlayerId()` is already read) and offers `getSpendingQuotient(playerName)`.
- Tests: known values (`scelight(500, 1000)`, `scelight(1, 0)`), integer truncation of the averages, the last-command cut, no samples, no gas, U = 0.

**Done when:** tests pass; no change in any golden.

**Done (2026-12-16):** `resources/ResourceSample`, `resources/SpendingQuotient` (Scelight's line literally, integer averages, the last-command cut, U < 1 → 1, no gas income → n/a), the two collection rates in `LarvaPlayerResourceSnapshot`, `lastCmdLoop` and Scelight's own `getSq()` per player in the report; tests with hand-computed values. No golden changed.

### E24-S06 Heat-map model

**Files:** new `resources/ResourceBankLevel.java`, `resources/ResourceLane.java` (kind, segments), `resources/ResourceLaneBuilder.java`, `LarvaResourceLanesModel.java` (the three lanes and the three SQ labels of a player), `LarvaTimelineModel.java` (map by player name), `LarvaTimelineModelBuilder.java` (build for each player with samples); tests `resources/ResourceLaneBuilderTest.java`, `resources/ResourceBankLevelTest.java`.

**Do:**
- `ResourceBankLevel.of(int bank)` with the eight levels (inclusive upper limits), colors, `rangeText()` (`up to 300`, `301 to 600`, …, `over 10,000`) and `isFilled()` (false for ≤ 300).
- `ResourceLaneBuilder.build(kind, samples, endLoop)`: windows per sample, merged segments with start, end, level and the highest bank; the last window ends at the last sample.
- Tooltip text per segment: `<html><b>Minerals</b> 3:12–4:05<br/>601 to 900 minerals (highest 812)</html>`; `gas`, `minerals and gas`.
- `LarvaResourceLanesModel`: three lanes, each with its label text and its ranking (`LarvaRanking`, NOT_AVAILABLE until S09).
- Timeline model: a new constructor argument at the end of the longest constructor (the older constructors pass an empty map), and a getter.

**Done when:** tests cover every limit (300/301, 600/601, …, 10,000/10,001), merging, single samples, empty input; `ant TEST` passes.

**Done (2026-12-16):** `ResourceBankLevel`, `ResourceLane`, `ResourceLaneBuilder`, `LarvaResourceLanesModel` and its builder (titles, SQ labels, tooltips such as `<html><b>Resources</b> 0:00–1:00<br/>up to 300 minerals and gas (highest 50)</html>`); every limit, merging, a single sample and empty input are tested.

### E24-S07 Heat-map painter and layout

**Files:** new `LarvaResourceLanePainter.java`, `LarvaTimelinePreviewComp.java`, `LarvaRailStyle.java` (level colors if shared), tests `LarvaResourceLanePainterTest.java`.

**Do:**
- Painter as `LarvaSupplyRailPainter`: `heightOf(model)`, `paint(g, fm, model, railLeft, railWidth, y, scale, hotspots)` returning the height; labels with the bold league (`LarvaFonts.bold`), shortened when wider than the label column.
- Insert between the phase table and `paintBlockAxis` in the Zerg block and in the T/P section; count the height in `updatePreferredHeight()` and `productionSectionHeight()`.
- Hotspots for every segment.
- Tests: height 0 without a model; label fit; a segment's x range from its loops; hotspot count.
- A screenshot of a Zerg and a T/P block (dev command or headless render) checked by eye.

**Done when:** tests pass; the pixel references are unchanged (`LarvaPhaseTablePixelParityTest`, `LarvaTerranProtossTablePixelTest`); the screenshot shows the lanes in place.

**Done (2026-12-16):** `LarvaResourceLanePainter` (8 px lanes on 16 px rows, bordered segments, labels shortened to fit, a hotspot per segment); heights counted in `updatePreferredHeight()` and `productionSectionHeight()`; `LarvaRailStyle.paintTrack` keeps its inner arc ≥ 0 for the arc-0 lanes (pixel references unchanged). Checked by eye in Scelight 4.1 through the dev channel (`page-snapshot` of a PvZ replay): the lanes sit under the phase table of the Zerg and the Protoss block, above the time axis, labelled `Resources available (148 SQ)` etc.

### E24-S08 SQ dump and resources golden

**Files:** new `LarvaSqDumpCli.java`, `build.xml` (`GOLDEN_RESOURCES_RUN`, `TEST_GOLDEN_RESOURCES`, `GOLDEN_RESOURCES_REGENERATE`), new `test/golden/epic24-resources.txt`, test `LarvaSqDumpCliTest.java` (line format).

**Do:**
- `--list FILE` (milestone list or T/P list format) and `--replays PATH…`; output: a header, then per player `sq,file,league,matchup,role,player,race,replayLoops,lastCmdLoop,samples,uTotal,iTotal,sq,uMinerals,iMinerals,sqMinerals,uGas,iGas,sqGas,scelightSq`; with `--segments`, the segments of each lane.
- Golden over `queensMoved/`, `injectsQueued/` and `tp-fixtures/`; check by eye that `sq` equals `scelightSq` on every line, and add a JUnit-free check in the CLI (`--check-scelight` prints a mismatch count, the golden target fails on a mismatch).

**Done when:** `ant TEST_GOLDEN_RESOURCES` passes; every player's SQ equals Scelight's; 0.4 notes it.

**Done (2026-12-16):** `LarvaSqDumpCli` (`--list`, `--replays`, `--segments`, `--check-scelight` with exit code 3 on a mismatch; `@Race` players allowed in a list); `epic24-resources.txt` over `queensMoved/`, `injectsQueued/` and `tp-fixtures/`: 14 players, 1,579 lines, 0 mismatches with Scelight's SQ (for example 102 for the maintainer's ZvT, 107 to 158 for the pros).

### E24-S09 SQ bands and ranking

**Files:** new `benchmark-data/tools/sq_bands.py`, `build.xml` (`SQ_BANDS`), new `src/…/larva-sq-bands.properties`, new `LarvaSqBenchmarkRatingFormatter.java`, `LarvaTimelineModelBuilder.java` (rankings into the labels), `test/golden/larva-sq-bands-fixture.properties`, tests `LarvaSqBenchmarkRatingFormatterTest.java`, `benchmark-data/exports/sq-bands.md`.

**Do:**
- `sq_bands.py bands <zerg dump> --tp <tp dump>`: player-games of ≥ 4:00 with an SQ; bucket from the matchup column; league from the list; per key the league medians, ρ with MMR (ladder only; MMR from the list's league midpoint is not enough — use the manifests' MMR where present, else the league rank as ρ input, as the other tools do), the epic 23 rule, `bb.tier_starts`; writes the band file and the export.
- `SQ_BANDS`: the two lists (`supply_bands.py list` and `TP_LIST`), `LarvaSqDumpCli --list` on each, then the tool.
- Formatter: kinds `TOTAL(sq)`, `MINERALS(sqminerals)`, `GAS(sqgas)`; `rank(kind, bucket, sq)`; n/a without key, value, bucket, or for games under 4:00.
- Labels: the ranking after the SQ; the bucket from the player's matchup (Zerg: `playerMatchupMap`; T/P: the analysis).
- Fill F-12 and 0.4.

**Done when:** `ant SQ_BANDS` writes the band file without hand edits; tests pass; a Zerg and a T/P replay show rankings in the labels; the resources golden is unchanged (it dumps values, not rankings) or regenerated with a reviewed diff.

**Done (2026-12-16):** `ant SQ_BANDS` wrote 24 of 27 keys (F-12). New test fixture `test/resources/larva-sq-bands-fixture.properties`, copied by COMPILE_TESTS like the other band fixtures, and `LarvaResourceLanesModelBuilderTest.fromFourMinutesEachSqIsRankedInTheMatchup`. The resources golden was regenerated: 38 labels gained their ranking (for example `Resources available (102 SQ) top 75% dia` for the maintainer's ZvT), the 4 lanes of failed keys (PvZ gas, PvP total) kept the SQ alone; values and segments unchanged; reviewed; still 0 SQ mismatches with Scelight.

## Phase 3 — Multi page

### E24-S10 Multi page without a Zerg

**Files:** `LarvaAggregationResult.java`, `LarvaAggregator.java`, `LarvaMultiAnalysisViewModelBuilder.java`, `LarvaMultiTerranProtossTables.java`, `LarvaMultiAnalysisDumpFormatter.java`, `LarvaHubPageComp.java` (tip), `help/larva-multi-tip.html`, `LarvaEligibility.java` (javadoc), tests `LarvaAggregatorTest`, `LarvaMultiAnalysisViewModelBuilderTest`, `LarvaMultiAnalysisDumpFormatterTest`, `LarvaEligibilityFilterTest`; goldens `epic23-multi-tp.txt`, `epic23-multi-zt.txt`.

**Do:**
- `bucketsOf(player)` → the race's bucket list (3.1).
- Rating buckets: XvZ → XvZ; the new matchups → null; All → XvZ when all of the player's counted games are XvZ, else null (decided after the records are added).
- Pair rows (3.5): one list of row keys for the page; each player's tables placed on their pair's row, null elsewhere; Zerg-only pages produce exactly the 4.0 rows.
- The dump formatter prints every bucket of a T/P player.
- Texts: the multi tip (`Zerg, Terran and Protoss in any 1v1 matchup`), `HELP_LINE_RACES` (only the matchups against Zerg are ranked in this version).
- Regenerate the two T/P multi goldens; review: new columns and tables with `n/a` rankings; XvZ values and rankings unchanged.

**Done when:** tests for the rating rules and the pair rows; `ant TEST_GOLDEN_MULTI` passes with the Zerg golden byte-equal; the reviews are noted.

**Done (2026-12-16), before S05 to S08 in practice:** buckets per race; rating buckets as specified; pair rows `ALL, ZVP, ZVT, ZVZ, TVP, TVT, PVP` (tests `aTerranBesideAZergPutsTvzOnTheZvtRow`, `terranAndProtossWithoutAZergShowAllThenTheirMatchup`, `pairRowsJoinTheSameGamesSeenFromBothSides`, `gamesWithoutZergCountWithoutRanking`, …). Goldens: `epic23-multi-zt.txt` +38 lines (empty TVP/TVT tables), `epic23-multi-tp.txt` +76 lines (empty PVT/PVP and TVP/TVT tables), XvZ values and rankings unchanged, reviewed; the Zerg golden byte-equal. New `epic24-multi-nozerg.list`/`.txt` (TvP and PvP pro games, races `terran,protoss`): ShoWTimE All 6, PvZ 0, PvT 3, PvP 3; HeroMarine All 3, TvP 3; every ranking n/a. `LarvaMultiViewGoldenCheck` knows the new tables.

## Phase 4 — Docs and release

### E24-S11 Help, legends and release 4.1

**Files:** `help/larva-timeline-legend-zerg.html`, `-terran.html`, `-protoss.html`, `help/larva-module-help.html`, `LarvaTimelineLegend.java` (if entries are built there), `docs/benchmarking/statistical-analysis.md`, `release/release.properties`, `release/site/index-template.html`, `release/resources/Scelight-mod-x-manifest-template.xml`, `README.md` (module readme if it lists features).

**Do:**
- Legend entries: the eight colors with ranges; SQ in one sentence (Scelight's formula; minerals-only and gas-only on their own scale).
- Module help: the lanes, SQ, ranked matchups, the unranked matchups on the multi page.
- Changelog line for 4.1, manifest description, version 4.1.
- `ant TEST`, every golden target, `ant BUILD_RELEASE`; stop Scelight, `ant INSTALL_DEPLOYMENT`, open a TvT, a TvP and a ZvP replay and look at the lanes and rankings; `ant PUBLISH_RELEASE`; review and commit in the Pages clone; ask the maintainer to push; `ant SMOKE_CHECK_RELEASE` after the push.

**Done when:** the release zip is built and checked, installed and seen working, published into the Pages clone and committed there; the final report lists the open questions and assumptions for 4.2.

**Done (2026-12-16):** legends (the eight colors, hover, SQ; every matchup ranked where a value separates the leagues), module help (resource lanes and SQ formula, ranked matchups), README feature list, changelog line and feature items of the landing page, manifest description; Epic 24 section in `docs/benchmarking/statistical-analysis.md`; the 8-worker boundary in `knowhow/replay-tracker-facts.md`. `ant TEST` 787 OK and every golden target passes. `ant BUILD_RELEASE` (check passed), `ant INSTALL_DEPLOYMENT`, Scelight 4.1 through the dev channel: TvT, TvP and ZvP fixtures opened and painted (`page-snapshot`); lanes under every phase table, SQ labels ranked with the bold league, the new matchups ranked where their keys exist, `n/a` and unranked SQ where keys failed; the log has only the known Replay Counter noise. `ant PUBLISH_RELEASE` (build 274), diff reviewed (`module.xml`, `index.html`, the new zip; checksum and size match; no private data), committed in the Pages clone as `add8f93`. Not done by the agent: the push and `ant SMOKE_CHECK_RELEASE` afterwards; the source changes in this repository stay uncommitted until the maintainer asks.
