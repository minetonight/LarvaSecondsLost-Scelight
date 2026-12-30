# Epic 27 — Implementation stories

| | |
|---|---|
| **Epic** | [epic27-clean-corpus-bands.md](epic27-clean-corpus-bands.md) (decisions in §0.2, F-*, OQ-*) |
| **Replays to find** | [epic27-replay-targets.md](epic27-replay-targets.md) |
| **Created** | 2026-12-22 |
| **Status** | **Done 2026-12-30: released as 5.0.** Every story done or closed (S05 stays open as the maintainer's own replay hunting; S07's bands became S12's curves; S09 became S16). Redirected to release 5.0 on 2026-12-30: rating at the player's own MMR (epic §0.3), stories S11 to S18. |

Written for the agents that implement Epic 27 and for the maintainer who reviews them.

## 0. Rules for every story

- The epic's §0.2 decides. This file only adds how.
- No player identity (toon handle, account id, ladder name) in a committed file. The corpus index lives in `benchmark-data/tmp/` (git-ignored); committed reports show counts only.
- One headless JVM at a time, never while Scelight runs. Tests: `ant TEST` on Java 17; the Python tests with `python3 -m unittest` from `benchmark-data/tools`.
- Nothing is committed unless the maintainer asks.

## 1. Stories

| Story | What | Status |
|---|---|---|
| S01 | Corpus index | done 2026-12-22: `ant CORPUS_INDEX` |
| S02 | Age and server test, all rated metrics | done 2026-12-22: `corpus_drift.py`, report `benchmark-data/exports/corpus-drift.md`; the 5.0.17 comparison follows S03 |
| S03 | Eligible player-games, weights, weighted medians in the five band tools | done 2026-12-22: `corpus_weights.py`; every band target stops on failing cells (all fail today) |
| S04 | First bands, before-and-after report | done 2026-12-30: `benchmark-data/exports/epic27-first-bands.md`; failing cells are warnings (OQ-11 revised) |
| S05 | More replays (sc2replaystats, by hand with the agent's help) | closed for 5.0; more replays feed a later refit (`ant MMR_CURVES`) |
| S06 | Outlier player-games down-weighted, an alternative corpus and its curves (maintainer, 2026-12-30) | done 2026-12-30: adopted |
| S07 | Final bands from one MMR curve per key, stability check | done 2026-12-30: the curve; the module reads S12's curves instead of bands |
| S08 | 8-worker games: no ranks; train times of 98310 and 98745 | done 2026-12-22 |
| S09 | Goldens, help, docs, release | replaced by S16 (release 5.0) |
| S10 | Wins and losses weigh half each where the outcome moves a value (statistical review F5) | done 2026-12-30: in the curves |
| S11 | The player's MMR in the module | done 2026-12-30 |
| S12 | Percentile curves over MMR for every rated key | done 2026-12-30: `ant MMR_CURVES` |
| S13 | Rating at the player's MMR in the module | done 2026-12-30 |
| S14 | Hub setting: league and tier | done |
| S15 | Replay page: league and tier combos | done |
| S16 | Help, legends, goldens, release 5.0 | done 2026-12-30: released as 5.0 |
| S17 | Replay page: one row for the buttons, the league boxes and the timelines' title, now *Macro timelines* (maintainer, 2026-12-30) | done |
| S18 | Ladder replay page: the league boxes show the MMR's league and tier, locked (maintainer, 2026-12-30) | done |

### S01 Corpus index

**Goal.** One list of every replay the bands may use, read from the files, with the facts the rules need. It replaces the rules spread over three manifests.

**Tool.** `benchmark-data/tools/corpus_index.py`:

- `build`: reads the replays of the three manifests (`replay-corpus-mmr-buckets-canonical.json`, `replay-corpus-elite-7000-full.json`, `replay-corpus-tp-matchups.json`) and of `benchmark-data/raw-replays/epic27-inbox/`, once each (same file content once), and writes `benchmark-data/tmp/corpus-index.json`.
- `report`: writes `benchmark-data/exports/corpus-index.md`: replays by source, player-games left out by reason, and per cell (matchup × league) the player-games, players, tiers and servers. No names or ids.

**Facts per replay:** source, role (ladder or pro), file, content hash, date, base build, release, length in loops, ladder flag, game type, speed, starting workers (first `PlayerStats` sample of each player). **Per player:** name and toon (index only), server, race (normalised: the game client writes race names in its own language), Random pick, MMR, highest league, league and tier (MMR-Ranges limits of the player's server).

**Rules per ladder player-game** (`eligibility`, first reason wins): not 1v1 between humans; not Faster; not ladder; starting workers not 12; before 2024-11-26; shorter than 4:00; MMR missing (either player); server not Europe or Americas; Random; MMR gap above 300; off-race (the same account has another race at least 400 MMR higher in the window); race name unknown.

**Pro games:** the elite manifest's games, both players. Same rules for workers, date, length and race name; MMR, server and gap do not apply.

**Done when:** the index holds every manifest and inbox replay; the report reproduces the counts measured on 2026-12-22 (cells that pass) within the replays that changed since; unit tests cover the race names, tiers, every rule and the off-race check.

### S02 Age and server test (done 2026-12-22)

`benchmark-data/tools/corpus_drift.py` (part of `ant CORPUS_INDEX`) joins every dump to the index and compares, per value and inside a matchup and league, games before 5.0.14 with games from 5.0.14 on, and Europe with Americas from 5.0.14 on (one vote per player, 6 players a side).

**Result:** age shifts only the LATE larva values and the LATE worker uptime (3 to 5 cells each); milestones, SQ, supply and the early and mid production values do not move. The window from 5.0.14 (OQ-1 B) loses nothing that matters. Server: a few values differ, each on 1 to 9 cells only; no reason for bands per server. 5.0.17 is not in the dumps yet; S03's lists from the index bring it in, then the test runs again.

### S04 First bands (first run 2026-12-30)

- **Rule change** (maintainer, 2026-12-30): `corpus_weights.failing` and `warn_failing` replace `require` and `CellError`; the band tools warn about failing cells and go on. `corpus_index.py build` warns about unreadable replays (games with observers crash sc2reader) instead of exiting 1; they stay listed in the index and the report.
- **Run:** `ant BENCHMARK_BANDS MILESTONE_BANDS SUPPLY_BANDS PRODUCTION_BANDS SQ_BANDS` (22 min). All five band files rewritten in this branch.
- **Report:** `benchmark-data/exports/epic27-first-bands.md`, from `benchmark-data/tools/s04/` (released against new, key by key; a player bootstrap of every league median, 300 rounds; reach and win shares; tier 1 against tier 3 inside each league).
- **Findings:** below GM a league median's 95 % range spans 1.2 to 4 league steps (pro 0.7, GM 1.4); none is under half a step (statistical review F3). Milestone keys per matchup keep fewer leagues (217 to 153 tier labels): a league needs an effective size of 20 among the games that reached the milestone. Diamond 1 plays 1.5 to 2.3 league steps better than diamond 3 on most keys; gold and plat show no steady tier order.
- **Decided (maintainer, 2026-12-30):** the final bands come from a monotone curve over MMR (S07), not from league medians.

### S06 Outlier player-games: an alternative corpus (maintainer, 2026-12-30)

**Asked.** "lets make a comparison without outlier players. there are people with provisional mmr that are not diamond 3 plat 1 and have 3000mmr. there are smurfs, there are bronze leaguers. there are the weird games that throw people off. i want to know the standard macro game meta. so see if we can isolate outlier players, make alternative replay corpus, analyze it and see if bands change." Answers: signals **account history, macro far from the own MMR, weird games** (not the highest-league gap, F-10); a flagged game is **down-weighted**, not removed; **adopt if it moves**: if the cleaned curves move a rank beyond the 10-point steps, the cleaned corpus goes into 5.0 without asking again.

**Files.** `benchmark-data/tools/corpus_outliers.py` (new: the three signals, one flag file), `benchmark-data/tools/sc2pulse_history.py` (new: the account lookups, cached in `benchmark-data/tmp/sc2pulse/`), `curve_inputs.py` (the down-weight), `mmr_curve_writer.py` (an output folder for the alternative curves), tests `test_corpus_outliers.py`, the report `benchmark-data/exports/epic27-outliers.md`.

**Do.**

- **Account history** (SC2Pulse, the public API of sc2pulse.nephest.com, credited in the report; corpus ladder accounts only, never the maintainer's own accounts; no ids in committed files; a low request rate read from its rate-limit headers). Per ladder player-game, from the 1v1 team of the game's race and season: **provisional** (fewer than 20 games on that race in the season and none the season before), **climbing** (the season's highest rating 500 or more above the game's MMR: a smurf or a new account on its way up), **main elsewhere** (another race, or another character of the same Battle.net account, 700 or more above in that season).
- **Macro far from the own MMR.** Per player-game with 8 or more rated values: the median over the values of the level MMR (the median curve read backwards); flagged when it lies 1,000 MMR (about two leagues) or more from the game's own MMR. One value guesses the MMR only to about ±500 (memory: MMR from macro is infeasible); the median of many values is steadier, and down-weighting, not removal, keeps a misjudged game in.
- **Weird games** (both players): over before 7:00 on the game clock (cheese or all-in); a player who gave no command for the last 60 s of the game (left the keyboard); an opening the other player did not play (44 workers 2:30 or more apart, or reached by one only in a game of 8:00 or more).
- **Down-weight.** A flagged player-game keeps a quarter of its weight (one factor, however many flags). Pro games: only the weird-game flags.
- **Compare.** Curves of both corpora; per key and MMR the old median's percentile on the new curve (as S10); the golden ranks of both; per league the share of flagged games and why.
- **Adopt** when a key's old median sits 10 or more percentile points off on the new curve over a league's MMR range (a rank's color or text can change): the cleaned curves become `larva-mmr-curves.properties`, goldens regenerated.

**Done when.** The flag tool has tests per signal; the report gives the flag counts per league and signal, the curve shifts and the golden rank changes; the decision (adopt or not) follows the rule above and is written here.

**Result (2026-12-30): adopted.** Report `benchmark-data/exports/epic27-outliers.md`; flags `benchmark-data/exports/corpus-outlier-flags.json` (committed, so `ant MMR_CURVES` rebuilds the shipped curves without network); `ant CORPUS_OUTLIERS` refreshes them from SC2Pulse. Two rules were tightened after the first run, which flagged 36 %: **one-sided** is now 4:00 apart, or one player only by 6:00 (the loose rule flagged a third of Silver and Gold, i.e. normal play there); **macro-far** counts only play 1,000 or more *above* the own MMR (16 % of climbing or main-elsewhere games pass it against 4 % of all; the downward side tracked no account evidence). Macro levels are read from curves of the uncleaned corpus, so a rerun does not feed on its own result. 2,012 of 8,773 player-games flagged (Silver to Diamond 33 to 48 %, Master and GM 16 to 20 %, pro 20 %), most for short games (1,270). Shift: 62 key-league cells move 10 points or more, against 19 to 25 when the same counts are down-weighted at random. Silver to Diamond get easier by 2 to 4 points on average; Master holds; GM gets 1.3 points stricter. Macro-far moves the curves the most per game; part of that is the mechanical pull of down-weighting games high on the curve. Three thin Zerg milestones lose their curve (DRONES_55 ZvZ, DRONES_80 ZvP, SUPPLY_200 ZvT; 136 rated keys). Goldens: 14 ranks change both ways (epic23-multi-tp, epic24-multi-nozerg, epic24-resources). `mmr_curve_writer.py curves --no-outliers` builds the uncleaned curves.

### S07 Final bands from one MMR curve per key

**Goal.** Steadier tier starts from the same corpus: every game informs its MMR neighbours, so thin leagues borrow from the next ones, and a wide league (diamond, 1,000 MMR) gets the value at its own start instead of one median for all three tiers.

**Files.** `benchmark-data/tools/mmr_curve.py` (pure functions), `test_mmr_curve.py`, `benchmark-data/tools/s04/curve_report.py` (curves of the main keys, bootstrap, chart data). Then the five band tools take their league tier starts from the curve.

**Do.**

1. **One MMR scale.** Americas MMR is mapped onto the Europe scale piecewise linearly between the two servers' tier limits (Bronze 3 start to Master 1 top; above and below shifted by the end offsets). League starts are then one number each: the Europe limits.
2. **Curve.** Over the weighted ladder games of a key (corpus weights as S03: equal tiers, player at most 10 %, server at most 65 %), on a grid every 25 MMR: the weighted median of the games with a Gaussian kernel around the grid point. The kernel width is 150 MMR, widened (up to 400) until the games within one width have an effective size of 30; under 10 the point has no value. (The effective size of the kernel weights alone does not work: a far cluster down-weighted evenly keeps its full size.) Then weighted isotonic regression (pool adjacent violators) makes the curve improve with MMR. Only games that reached the value count (as today).
3. **Tier starts.** A league's tier starts at the curve's value at the league's lowest MMR (silver 3, gold 3, ..., master 3; GM at the top of master 1). The weakest kept league starts there too: below it is "aim for" or "top 100 %" as today. Pro stays a separate reference: the weighted pro median; its tier starts halfway between the curve at the GM games' median MMR and the pro median, and only when pro is better.
4. **Range.** The curve is drawn only where the data reaches: a league whose start lies outside the MMR range of the key's games (or with less than an effective size of 10 within a kernel width) is not rated for that key.
5. **Stability.** Bootstrap by players (resample players inside each cell, refit, 300 rounds): the 95 % range of every tier start in league steps. Compared with the S04 league medians.

**Result (2026-12-30).** `mmr_curve.py` with 12 tests; `s04/curve_report.py` (report `benchmark-data/exports/epic27-s07-curve.md`; 63 keys, 200 bootstrap rounds, 10 s on 18 processes) and `s04/curve_chart.py` (the chart). The curve gives a gold start on 50 keys (league medians: 26) and a start at every league's own lowest MMR. It is not surer: the median 95 % range of a tier start is 3.0 league steps at gold, 2.6 plat, 2.2 dia, 1.3 masters, 1.0 GM, 0.6 pro (league medians 2.7, 2.9, 2.0, 1.4, 1.1, 0.6). Tried on 15 keys: kernels of 300 and 500 MMR, local linear fits, linear splines with 0 to 5 knots. The 500 MMR kernel narrows the ranges by about a third (dia 1.3) but moves the curve up to 0.7 league steps off the league medians (silver); a straight line narrows them most (dia 1.3, gold 1.9) and fits worst (dia 1.1 steps off). No method reaches half a league step below masters with this corpus. Kept: the 150 MMR kernel (least bias). Next: the maintainer reviews the chart; then the band tools switch to the curve.

**Done when.** Unit tests for the server mapping, the kernel median, the isotonic fit and the tier starts; a chart of the main keys for the maintainer (curve, game values, tier starts, pro); the bootstrap table. The band tools are switched over only after the maintainer has seen the curve.

### S08 8-worker games and 5.0.17 train times (done 2026-12-22)

- **Rule** (`LarvaStartingWorkers`): a player whose first `PlayerStats` sample shows fewer than 12 active workers gets no ranks; unknown (no samples) stays ranked. Per player, not per build (custom games on 97563 start with 12).
- **Single replay:** larva phase table, milestones (Zerg and T/P), supply rail, SQ lanes, the T/P phase table, game line and uptimes read `n/a` (T/P through `bucket()` returning null). The overview line ends with ", started with 8 workers, not ranked: the rankings hold games that start with 12 workers".
- **Multi page:** the player record keeps the starting workers; one such game in a pool leaves the pool's ranks at `n/a` (values still pooled).
- **Tests:** `LarvaStartingWorkersTest`, plus cases in the milestone, T/P table and aggregator tests. Goldens updated, rank-only changes on the two 8-worker fixtures: `epic17-multi-queensMoved`, `epic23-multi-zt`, `epic23-multi-tp`, `epic24-resources`. The multi goldens now test unranked pools only: S09 should add a 12-worker fixture to them.
- **Train times:** `LarvaProductionDumpCli` over the 59 5.0.17 inbox replays (85 T/P player-games), spacing of back-to-back births per structure slot. Only the reaper changed: 716 loops on 98745 (15 of 28 pairs, none lower) against 719 on 94137/95299. Override `train.Reaper 98310 716` (not pinned on 98310: no tight pair), `builds.lastMeasured 0 98745`. Warp gate cooldowns unchanged. `LarvaTrainTimeTableCli --check` shows one older difference, `researchAt.Frenzy=HydraliskDen` in the packaged table only (a `--write` would drop it).

### S03 Eligible games, weights, weighted medians (done 2026-12-22)

- **`benchmark-data/tools/corpus_weights.py`** (tests `test_corpus_weights.py`, 15; run by `ant CORPUS_INDEX`): the counted rows of the index (bronze is not a cell), the Zerg pro tier Serral, Reynor, Lambo, Solar (clan prefixes stripped: FalconsSolar), the T/P pro tier every elite T/P player. Weights per (matchup, league) cell: equal tiers, player at most 10 %, server at most 65 %, alternated until stable; Zerg pros a quarter each. A cell needs an effective size of 20; `CellError` lists every failing cell (OQ-11), the tools exit 2.
- **The five tools:** `list` (benchmark, milestone and supply share one list, production) is written from the index and checks the cells first, so `ant *_BANDS` stops in about 20 s, before the Java dumps. `bands` leaves out player-games without a weight, uses weighted medians (supply: the weighted pooled share), and holds `MIN_SAMPLES` against the effective size. Weights sum to 1 per matchup cell, so pooled buckets (larva phases, milestone `ALL`) count each matchup the same. The ant band targets depend on `CORPUS_INDEX`.
- **Changed on the way:** `production_dump.kept()` dropped every build from 97364; it now drops 5.0.16 only (97364 to 98309), so 5.0.17 games count. ZvZ opponents are no longer a separate role: both players are rows of their own cells.
- **Today:** 1,914 counted player-games; 6 of the 63 required cells (54 league cells, 9 pro cells) pass: PvT GM, TvP GM, ZvZ plat, PvT, PvZ and TvT pro. The Zerg pro cells lack Lambo or Solar games in their matchup. Smoke run with the check off (scratch wrapper): every tool writes its files; most leagues drop out on the effective size.
- **Not done:** the capacity targets (`production_band_writer.targets`) stay unweighted pro medians; the S02 test on 5.0.17 games waits for dumps over the new lists (S04).



### S10 Wins and losses weigh half each (done 2026-12-30)

**Why.** The statistical review's F5: the outcome moves some values (Late larva: winners float larva while ahead; SQ: winners +1.5 to +11), and the corpus is not even (ladder Zerg rows 47 % wins, pro rows 65 %).

**Done.** `curve_inputs.balance_outcomes`: inside every key's league cohort and the pro cohort, the wins and the losses each get half of the cohort's weight; ratios inside an outcome stay; ties, unknown results and a cohort with only one outcome keep their weights. The result comes from the milestone dumps (`result`, every player-game). Applied to every key: where the outcome does not move a value it changes nothing that matters. Tests: `test_mmr_curve.OutcomeBalanceTest` (4), run by `ant MMR_CURVES`.

**Effect** (old against new curves, same corpus). At each MMR of a curve, the old median sits at the 50th percentile ± 0.3 points of the new curve (median over the 139 keys; at most 5.7 points: `milestone.SUPPLY_200.ZVT`), below the 10-point steps of the text. Larva keys within 0.5 points, SQ within 2.1. The pro tier starts move under 1 %; `production.workerprod.TVP.MID` lost its pro tier start (the pros' median no longer beats the GM curve's best). Goldens: two ranks moved, nothing else: reactor slots on `epic24-multi-nozerg` `like GM` → `like Master` (the S12 report's one-league overshoot), and one pro's minerals SQ on `epic24-resources` `like pro` → `like GM`. The ladder corpus was already close to even, so the balance matters most for the pros.

### OQ-15 The Zerg capacity ranking in 5.0 (done 2026-12-30)

`epic30-capacity-ranking` merged into this branch and ported to the curves (E30-S14 in `epic30-zerg-production-capacity.md`). On this corpus no phase passes Epic 30's rated-set rule (rho −0.11 to −0.18 against −0.30), so no capacity ranking row shows in 5.0; the band tool decides again at each regeneration. 1025 tests, the eight goldens unchanged.

### S11 The player's MMR in the module

**Goal.** Every ladder player's MMR, server, and league and tier of that MMR, known to the analysis.

**Files.** `LarvaPlayerMmr` (new: reads `IUserInitData.get("scaledRating")` per player, matched to the player as `LarvaStartingWorkers` matches its samples), `LarvaLeagueLimits` (new: the MMR-Ranges 1v1 limits of the season used by the curves, shipped as `larva-league-limits.properties`, written by `benchmark_bands.py`), the overview line.

**Do.** MMR null or 0 (customs, vs AI, tournaments): no MMR. The server from the player's toon region. The Europe scale (`mmr_curve.europe_scale`) in Java, with the same limits; league and tier of an MMR on its own server, GM above master 1. The overview line ends with ", 3,450 MMR (plat 2)".

**Done when.** Unit tests for the scale (equal to the Python function on a table of cases), the league of an MMR, null and 0; the spike's 4 replays give the index's MMR.

**Result (2026-12-30).** `LarvaLeague`, `LarvaLeagueTier`, `LarvaLeagueLimits`, `LarvaPlayerMmr`; `LarvaAnalysisReport.getPlayerMmr(name)`, built in `LarvaReplayAnalyzer.buildMmrs` from `IUser.getUid().get("scaledRating")` and the toon's region (1 Americas, 2 Europe, 3 Korea; China has no limits: no MMR). The limits file is written by `benchmark-data/tools/mmr_curve_writer.py limits` (season 69). Both overview lines (Zerg larva, T/P production) end with ", 3,117 MMR (Platinum 2)"; the goldens do not hold the overview and did not change. `LarvaPlayerMmrTest` (6 tests) checks the scale against `mmr_curve.europe_scale` on 11 cases.
- **Found on the way:** `mmr_curve.zip_limits` joined GM's lowest MMR to the scale; it lies inside master (Korea: inside diamond 1, 4,043), so the scale folded back (Korea 4,043 → 4,713, 4,300 → 4,116). GM now gives only its top. This moved Korea and Americas games between about 4,000 and 4,950 MMR in S07's curves; S12 refits every curve with the fixed scale.

### S12 Percentile curves over MMR

**Goal.** For every rated key, the value at the 10th, 20th, ..., 90th percentile at every MMR, from the weighted corpus (S03 weights; failing cells warned, OQ-11 revised).

**Files.** `mmr_curve.py` (weighted kernel quantiles; every percentile monotone over MMR; percentiles kept in order at each MMR), `mmr_curve_writer.py` (new: one band file `larva-mmr-curves.properties` for the keys of all five tools; a grid every 100 MMR on the Europe scale; the pro percentiles apart), the five tools' `bands` commands feed it, `ant MMR_CURVES`.

**Do.** The keys and their rating rules stay those of today's files (the T/P rule on ρ with MMR, the monotone checks): a key not rated today stays unrated. Range: an MMR without an effective size of 10 near it is outside the curve. The report: per key, the curve, the percentiles' 95 % range at league starts (bootstrap by players), and the old against the new rank of the corpus games.

**Done when.** Tests for the quantiles, their order and monotony; the file round-trips through the Java reader (S13); `benchmark-data/exports/mmr-curves.md` written.

**Result (2026-12-30).**
- **Inputs** (`curve_inputs.py`): every key of today's five band files, read by the tool's own reader from its own dump with the S03 weights; the larva and milestone readers get weights that remember their player-game (`GameWeight`). Supply: the per-game preventive share, weighted by the corpus weight times the game's block-ending providers (its weighted mean is the tool's pooled share). 146 rated keys.
- **Curves** (`mmr_curve.fit_percentiles`): p10 to p90 by the S07 kernel, each made monotone, then put in order at every grid point. Curve pNN is the value that beats NN % of the games (lower-is-better keys read the 1 - q quantile), so p90 is always the best. `level_mmr` (the median read backwards, the middle of a flat stretch) and `beaten_share` (linear between percentiles, the middle of a run of equal ones) are the reference for the Java port. 20 tests.
- **Coverage rule** (new): a curve rates only when it covers at least three league starts, the "three leagues" of the epic 23 rule. Without it, a key with games over 300 MMR only (DRONES_66 ZvZ: 2,600 to 2,900) would call a GM value "like Platinum". 7 milestone keys drop: DRONES_66 ZvZ, DRONES_80 TvZ and PvZ, SUPPLY_200 ZvP, ZvZ, TvZ, PvZ. 139 keys rated.
- **File** `larva-mmr-curves.properties` (2,090 lines): per key `higher`, `x` (every 100 MMR), `p10`..`p90`, `medianWorse`/`medianBetter` (the median's 95 % range, 200 rounds of the player bootstrap), `pro` (p10..p90 of the pros), `proStart`. 10 s on 18 processes.
- **Report** `benchmark-data/exports/mmr-curves.md`. The "could be" range at a league start spans a median of 3 leagues (gold and plat: 4), as S07 found. Old rank against new level: a median key gives 64 % of the corpus's ladder games the same league, 97 % within one; lowest within one: the thin keys (SUPPLY_150 ZvZ 42 %, SUPPLY_200 ALL and DRONES_55 PvT about 60 %). S07's report moved to `benchmark-data/exports/epic27-s07-curve.md`.

### S13 Rating at the player's MMR

**Goal.** Every rank in the module from the curves (OQ-17): the stat's level in words, coloured against the player's own level.

**Files.** `LarvaMmrCurves` (new reader of `larva-mmr-curves.properties`), `LarvaMmrRating` (new: the level of a value, the percentile at an MMR), the five `*BenchmarkRatingFormatter` classes, `LarvaRanking` (a direction ▲/▼/none next to the text), the table and rail painters that colour it, `LarvaBenchmarkTiers` (retired where nothing reads it), the aggregated cells of the multi page.

**Do.**

- **Level.** The MMR where the value is the median (the median curve read backwards; on a flat stretch its middle), shown as its league: `like Diamond`. Better than the GM curve's best: `like GM`; at or better than the pro tier start (halfway between the GM curve and the pro median, S07): `like pro`. Worse than the curve's weakest: `below Silver`. Needs no MMR of the player.
- **Colour.** The player's MMR (the replay; else the page's league and tier, S15; else the hub setting, S14): the share of players at that MMR the value beats. 70 % or more: green ▲; 30 % or less: red ▼; else plain. No level: no colour. Tournament games: the pros' percentiles, when the page's league is pro.
- **Tooltip.** "44 workers at 5:14: typical of Diamond (about 3,900 MMR; could be Platinum to Master). Faster than 70 % of players at this player's 3,450 MMR (Platinum 2, Europe)." The "could be" range is the leagues of the curve's 95 % range at that value (S12's bootstrap). Percent in steps of 10 (OQ-16). Impersonal texts.
- **n/a:** a key not rated; 8 starting workers (S08); a value outside the curve's values with no pro tier.
- **Multi page:** the level and the percentile of the median of the games (the milestones already use medians); a game without MMR uses the hub setting (OQ-14).

**Done when.** Unit tests per formatter and for the level and percentile; goldens regenerated and every rank change explained in the before-and-after report.

**Result (2026-12-30).**
- **Core.** `LarvaMmrCurves` reads the curve file; `Curve.level` and `Curve.beatenShare` port `mmr_curve.level_mmr` and `beaten_share` (`LarvaMmrCurvesTest` checks them against Python on the fixture). `LarvaRater` is the player's level: the replay's MMR (`ofPlayerMmr`), a chosen league and tier (`ofLeagueTier`: the tier's middle on the Europe scale, GM 300 above its start, pro the pros' percentiles), `LEVEL_ONLY` (no level: no colour) or `UNRANKED` (8 workers: n/a). `LarvaMmrRating.rank(key, value, rater)` gives the text, the direction and the tooltip. `LarvaPageLeague` (per report) and `LarvaHubLeague` (a stub until S14) feed the rater of a player without MMR.
- **Curve keys** `<tool>.<band key>`: `larva.spawned.MID`, `milestone.SUPPLY_100.ZVT`, `supply.PREVENTIVE_OVERLORDS.ALL`, `production.workerprod.TVZ.EARLY`, `sq.sqgas.PVP`. The band files still decide which keys are rated and are still validated as they load; `LarvaBenchmarkTiers` keeps only the parser. A band whose curve S12 dropped reads n/a.
- **Text.** `like Diamond`, `like GM`, `like pro`, `below Silver` (also for a level in the bronze range: the corpus has no bronze games), `above <league>` where a curve ends below GM. With a direction the whole text is the mark: `▲ like GM` in green, `▼ below Silver` in red (`LarvaPalette.rankUp`/`rankDown`, contrast at least 5.17 on both themes' rows), in the tables, the merged T/P game line, the supply rail and the SQ lanes.
- **Tooltip** on every ranked cell, merged row, rail rank line and lane label: "Typical of Gold (about 2,800 MMR; could be Silver to Diamond). Better than 50 % of players at this player's 3,450 MMR (Platinum 2, Europe)." The percent is rounded in steps of 10 toward 50 %, so "70 %" or more always comes with green and "30 %" or less with red; under 5 %: "Worse than 90 % of …". The multi page has the same tooltips (`LarvaTableComp.getToolTipText`).
- **Multi page.** The rater of a bucket is the median Europe MMR of its games (games without MMR at the hub's league); any 8-worker game leaves the pool unranked (S08).
- **Tests.** `LarvaMmrCurvesTest` (10), `LarvaMmrRatingTest` (10); the formatter, view model, aggregator and painter tests moved to the curves. The test classpath gets a frozen copy of the S12 curves (`test/resources/larva-mmr-curves-fixture.properties`), as for the bands. Pixel references regenerated (Java 17). 997 tests.
- **Goldens.** Three changed, rank texts only (checked with the ranks masked): `epic23-multi-tp`, `epic24-multi-nozerg`, `epic24-resources`; the five others hold no rank or only unranked players. 98 ranks: 54 the same league, 29 one league apart, 8 two apart, 7 that had no league now have one. The goldens' games have no MMR (pro and tournament replays) or are unranked, so no golden shows a direction; the unit tests cover it. The larger changes: values at the bottom of an old tier (`top 95% pro`, `top 100% masters`) read one league lower, because the pro tier now starts halfway to the pro median and a level is where the value is the median; T/P milestones slower than their weakest band (`aim for 6:57`) now get a level (Gold to Diamond); a third base at `top 45% GM` reads `like Diamond` and reactor slots at `top 15% dia` read `like GM` (the S12 report's "within one league" misses, 3 %).
- **Left for S16:** the help page and the three legends still describe "top p%".

### S14 Hub setting: league and tier

**Files.** `LarvaHubPageComp` (a collapsible section like the existing ones: `▸`/`▾`), the hub's settings store (as the font size).

**Do.** Two combos `league [icon ▾] tier [N ▾]`: bronze to GM and pro; tier 1 to 3, off for GM and pro. Expanded while empty, collapsed once both are set (the collapsed title shows the choice: "League: plat 2"). Icons from `ILeague.getRicon()` (Scelight's own), the league's name when missing. Impersonal texts ("the player's league").

**Done when.** A hub test for empty → expanded, set → collapsed, and the setting surviving a restart.

**Result (2026-12-30).**
- **Hub.** A section `▾ Player's league` between the multi replay section and the theme: `League: [icon name ▾] tier [N ▾]` with the hint "Ranks the games without an MMR (customs, vs AI, tournaments) at this league." Expanded while empty; once a league (and its tier) is set it collapses to `▸ Player's league: Platinum 2` (or `GM`, `pro`). The tier combo is off for GM and pro. Clicking the title opens it again.
- **Store.** `LarvaHubLeague` holds the choice and notifies listeners; it saves `league=PLATINUM 2` to `player-league.properties` in the module's cache folder. `LarvaPropertiesFile` is the small file store it shares with `LarvaThemeStore` (read with defaults, write through a temp file, a failed save is logged and kept for the session).
- **Picker.** `LarvaLeaguePicker` is the pair of combos S15 reuses on the replay page; `LarvaScelightLeagueIcons` gives Scelight's own icons (`ILeague.getRicon()`), the name alone for pro. `LarvaLeagueTier.key()`/`ofKey()` is the stored form.
- **Dev command** `hub-league [<league> [<tier>]|clear]` sets the choice as the combos would and reports `league=… section=… toggle='…'`.
- **Tests.** `LarvaHubLeagueTest` (keys, restart via a temp file, listeners), `LarvaLeaguePickerTest`, three hub tests (empty → expanded, set → collapsed, stored → collapsed). 1010 tests.
- **Checked live** (dark and light): the icons render; Master 2 survived a restart and showed collapsed; `clear` expands, `gm` collapses.

### S15 Replay page: league and tier combos

**Files.** `LarvaReplayPageComp` and its controller, the dev command `page-league` (sets the combos from the dev channel).

**Do.** One pair at the top of the page, the same component as S14, prefilled from the hub setting. Shown only when a player of the page has no MMR; it rates those players only. A change re-rates the page at once (all tables, the milestone and supply rails, the SQ lanes, the T/P tables). It never changes the hub setting.

**Done when.** A page test: a custom game with the setting gold 2 rates at gold 2; switching to dia 1 changes the ranks; a ladder game shows no combos. Checked in a running Scelight in both themes.

**Result (2026-12-30).**
- **Page.** Below the page's buttons: `Players without an MMR:  League: [icon Gold ▾] tier [2 ▾]` (`LarvaPageLeagueBar`, the S14 picker), with the hint "Ranks the players without an MMR (customs, vs AI, tournaments) at this league, on this page only. The league on the Larva hub stays as it is." Hidden when every player has an MMR, and while the page is busy or failed. Prefilled with the page's choice, else the hub's league, else empty (the ranks then read the level only, no colour).
- **Re-rate.** A complete choice (a league and its tier) goes to `LarvaReplayPageController.choosePageLeague`: the report's `LarvaPageLeague` takes it, and `LarvaReplayPageSummary.rerated()` builds the timeline model again from the same report (no replay is read), so the tables, the milestone and supply rails, the SQ lanes and the T/P tables all read it. `LarvaTimelinePreviewComp.setReratedTimelineModel` swaps the model and keeps the time lines, the gap choices and the open groups. An incomplete choice keeps the ranks.
- **The hub.** A page without its own choice follows the hub: each controller listens to `LarvaHubLeague` and re-rates a page with a player without an MMR (`followHub`). A page with its own choice keeps it; the page never changes the hub. The page's choice survives Refresh (a new report gets it before it is shown).
- **Dev command** `page-league <label> [<league> [<tier>]|hub]`: logs `page=… hub=… combos=shown '…'|hidden` and each player's level.
- **Tests.** `LarvaPageLeagueBarTest` (5: hidden for a ladder game, the hub's league prefilled, empty without it, the page's choice first, only a complete choice re-rates) and six controller tests on a small report (`LarvaPageLeagueFixture`): gold 2 from the hub, then diamond 1 from the page changes every tooltip; a hub change re-rates a page that follows it, not one with its own choice, not a ladder game; the choice survives Refresh. 1021 tests.
- **Checked live** (dark and light) on a game vs the AI: the hub's Gold 2 showed and coloured the ranks; diamond 1 on the page re-rated it (the phase table's `▲ like Master`/`▲ like Diamond` turned plain), the hub stayed Gold 2 and the time lines stayed; `hub` went back to the hub's league; clearing the hub emptied the combos (level only). A ladder game showed no combos.
- **Not done:** the multi page reads the hub's league when it aggregates; a later hub change does not re-rate an open multi page (its Refresh does).

### S16 Help, legends, goldens, release 5.0

Replaces S09. The help page explains the percentile in plain words, the MMR source (the replay, or the page's league and tier), and that a rank below masters compares with players of the same level, not with the league lines. Release notes for 5.0: every rank changes meaning; the before-and-after table.

**Result (2026-12-30, texts).**
- **Help page.** *Rankings* explains both answers: the level in words (`like Diamond`, `like GM`, `like pro`, `below Silver`; a league, not a tier) and the color against the players at the player's own MMR (green ▲ at 70 % or more, red ▼ at 30 % or less), with the tooltip's example, the steps of 10, where the comparison games come from, the MMR source (the replay; else the hub's *Player's league* or the page's boxes; else the level only) and the 8-worker rule. New item *Player's league* (hub and replay page). The milestone paragraph lost the tier texts (`top 30%`, `plat/dia`, `pace`, `aim for`: 5.0 shows none of them); the SQ example, the multi page's matchup tables and the caveat follow.
- **Legends** (Zerg, Terran, Protoss): `like Diamond` and the colors instead of `top 30% dia`.
- **Published texts** (`release/resources/Scelight-mod-x-manifest-template.xml`, `release/site/index-template.html`): the benchmark and milestone lines say how the ranks read now. They go public with the release only.
- **Release notes:** `prompts/release-5.0-notes.md` (was the 4.7 draft): steps, contents, before-and-after, the Changes line.
- **Goldens:** regenerated in S13 and S10; unchanged by S14, S15 and the capacity merge.
- **Left:** the release by RELEASING.md (version 5.0.0; the maintainer pushes).

**Release (2026-12-30, maintainer: "Release, commit and finish the epic 27").** Version 5.0.0 (Scelight folder `5.0`); the Changes line, the manifest's benchmark line (the MMR in the replay, or the league set on the hub or the page) and a new Zerg screenshot on the landing page (pro ZvP at Diamond 3, `like Diamond` to `like pro`, green and red). `ant TEST` 1027 OK, the 8 golden targets pass, `BUILD_RELEASE` and `CHECK_RELEASE` pass; installed locally, the ladder ZvZ of 2026-04-03 opens ranked with the locked `3,132 MMR: League [Platinum] tier [2]`. `PUBLISH_RELEASE` committed `Larva Seconds Lost 5.0` in the Pages clone; the maintainer pushed it on 2026-12-31, Pages deployed at 01:49 and `ant SMOKE_CHECK_RELEASE` passed (5.0 downloads, matches every checksum and installs); merged into main. Screenshots for the knowhow: `knowhow/epic27-screenshots/`.
- **Found on the way:** `LarvaReplayPageControllerTest.aCustomGameRatesAtTheHubsLeagueThenAtThePagesChoice` failed about one run in three: the hub's league set off the EDT posts the page's re-rating there, and it could land after the test cleared the view's calls. `showGame` now drains the EDT first (6 of 6 runs OK).
- **Golden runs need Scelight stopped:** with a Scelight JVM running, the golden runs write empty dumps and every golden target fails.

### S17 One header row (maintainer, 2026-12-30)

"make the three rows open replay buttons, league setting, larva pressure timeline one row. change the text to macro timelines". **Done:** `LarvaReplayPageComp` puts the three buttons, the league boxes (only for a game without an MMR) and the title with its legend icons in one left-aligned row; `LarvaTimelineModelBuilder.TITLE` is *Macro timelines*; the help says so. 1025 tests. Checked in Scelight 2026-12-30 at 1920 px: a ladder replay shows buttons and title in one row; a pro replay (no MMR) shows buttons, "Players without an MMR: League [Diamond] tier [3]" and the title in one row.

### S18 Locked league boxes on ladder pages (maintainer, 2026-12-30)

"on the place of the dropdowns, show disabled league and tier, not editable." **Done:** when every player has an MMR, `LarvaPageLeagueBar` shows `3,121 MMR:  League [Platinum] tier [2]` with both boxes locked (`LarvaLeaguePicker.setLocked`): the first Zerg of the page, else its first player; the tooltip lists every player's MMR, league and server. A game with a player without an MMR keeps the changeable boxes. The help's *Player's league* item says so; `page-league` reports `locked`. 1027 tests.

**8-worker games (maintainer, 2026-12-30):** "No worries for 8 workers games, dont rank them." The patch 5.0.16 ladder games (June to October 2026, 234 in the corpus) that start with 8 workers stay unranked as S08 has it; no correction for them is planned.
