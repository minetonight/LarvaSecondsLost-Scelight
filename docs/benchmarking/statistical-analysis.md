# Phase 5 statistical analysis

This document defines the Phase 5 offline benchmark-analysis contract for Epic 13.

## Goals

Phase 5 must convert the deterministic Phase 4 exports into benchmark-oriented tables.

Required outcomes:

- per-cohort descriptive statistics by matchup and phase,
- matchup-agnostic fallback tables,
- outlier visibility,
- cross-cohort trend checks,
- simple metric-vs-skill correlation review.

## Canonical tool

The canonical Phase 5 tool is:

- [benchmark-data/tools/benchmark_stats_tool.py](../../benchmark-data/tools/benchmark_stats_tool.py)

It reads the Phase 4 long-form CSV export:

- [benchmark-data/exports/phase-metrics.csv](../../benchmark-data/exports/phase-metrics.csv)

## Canonical outputs

Phase 5 writes:

- [benchmark-data/reports/benchmark-summary.json](../../benchmark-data/reports/benchmark-summary.json)
- [benchmark-data/reports/benchmark-summary.md](../../benchmark-data/reports/benchmark-summary.md)
- [benchmark-data/exports/benchmark-percentiles.json](../../benchmark-data/exports/benchmark-percentiles.json)
- [benchmark-data/exports/benchmark-percentiles.csv](../../benchmark-data/exports/benchmark-percentiles.csv)
- [benchmark-data/exports/benchmark-fallback-percentiles.json](../../benchmark-data/exports/benchmark-fallback-percentiles.json)
- [benchmark-data/exports/benchmark-fallback-percentiles.csv](../../benchmark-data/exports/benchmark-fallback-percentiles.csv)

## Statistics currently computed

For each `metricName × matchup × phase × cohortBucket` group:

- `sampleSize`
- `mean`
- `median`
- `p10`
- `p25`
- `p50`
- `p75`
- `p90`
- `stddev`
- `outlierRule`
- `qualityNote`

The default outlier review rule is IQR-based `1.5x` fencing.

## Trend checks

Trend checks currently compare adjacent cohort medians in bucket order:

- `mmr-2000`
- `mmr-3000`
- `mmr-4000`
- `mmr-5000`
- `elite-7000`

Expected direction:

- `larvaMissedPerHatchPerMinute` → lower is better
- `injectMissedLarvaPerHatchPerMinute` → lower is better
- `spawnedLarvaPerHatchPerMinute` → higher is better
- `injectUptimePct` → higher is better

Any median inversion is surfaced as a warning row, not silently ignored.

## Correlation review

The first Phase 5 implementation uses Pearson correlation between:

- cohort rank as an ordinal variable,
- the per-row metric value.

This is intentionally simple. It is sufficient for early validation and can later be replaced or supplemented by stronger statistical methods if needed.

## Productized phase benchmarks

The first in-product player ratings use the matchup-agnostic fallback means from the MMR-bucket corpus, not the per-matchup tables.

Rationale:

- the UI needs one stable reference table per metric and phase,
- the fallback means were less noisy than individual matchup slices,
- exact replay-MMR correlations were not strong enough to justify a finer-grained direct-MMR model,
- bucket-level cohort ordering was still directionally strong enough to ship an initial benchmark ladder.

The compact user-facing tiers are:

- `gold`
- `plat`
- `diamond`
- `masters`
- `pro`

### Selected benchmark anchors

These anchors come from the all-matchup fallback mean tables.

#### `spawnedLarvaPerHatchPerMinute`

Only `MID` and `LATE` are productized.

`EARLY` and `END` are intentionally omitted because those phases were less stable and less interpretable for player-facing feedback.

| phase | gold | plat | diamond | masters | pro 
| ---- | ----: | ----: | ----:  | ----: | ----:
| MID  | 4.119 | 4.638 | 5.555  | 5.906 | 6.023
| LATE | 3.214 | 3.824 | 4.233  | 4.646 | (5.000)

NB: late game is normal to drop the larva spending, as the Zerg is not necessary trading all the time. They sit on larva and bank and wait on battle to remax. 
Reason: waiting for quality trades.

#### `larvaMissedPerHatchPerMinute`

Only `EARLY`, `MID`, and `LATE` are productized.

`END` is intentionally omitted because the end-game sample shape was less stable for player-facing benchmarking.

| phase | gold | plat | diamond | masters | pro
| ----- | ----: | ----: | ----: |  ----: | ----:
| EARLY | 1.094 | 0.819 | 0.598 |  0.452 | 0.242
| MID   | 2.267 | 2.028 | 1.420 |  1.109 | 0.608
| LATE  | 2.572 | 2.255 | 1.807 |  1.595 | 0.891

## Player-facing rating method

The replay page shows two new rows below each player name:

- `larva gen ranking`
- `larva missed ranking`

Each row is rendered across the phase columns `Early`, `Mid`, `Late`, `End`.

Formatting rules:

- if no benchmark exists for that metric-phase pair, show `n/a`
- otherwise show `top X% tier`
- the UI uses the compact label `dia` for the `diamond` tier to keep the table narrow


### Tiers start values:

As the values above represent the averages per tier, the following table represent the the inferred starts of the tiers:

#### `spawnedLarvaPerHatchPerMinute`
| phase | gold | plat | diamond | masters | pro
| ----- | ----: | ----: | ----: |  ----: | ----:
MID		| 3.859 |4.378 | 5.096 | 5.730 | 5.964
LATE	| 2.909	|3.519 | 4.028 | 4.439 | 4.823	

#### `larvaMissedPerHatchPerMinute`
| phase | gold | plat | diamond | masters | pro
| ----- | ----: | ----: | ----: |  ----: | ----:
EARLY  | 1.2315 | 0.9565 | 0.708 | 0.525 | 0.347
MID	   | 2.3865 | 2.1475 | 1.724 | 1.266 | 0.859
LATE   | 2.7305 | 2.4135 | 2.031 | 1.701 | 1.243


Interpolation rules:

1. Treat the selected benchmark numbers as ordered tier anchors.
2. Determine the current tier by the interval containing the player value.
	- for `spawnedLarvaPerHatchPerMinute`, higher is better
	- for `larvaMissedPerHatchPerMinute`, lower is better
3. Interpolate progress inside that tier using the adjacent anchor distance.
4. Convert that progress into a compact percentile-inside-tier string.
5. Round the displayed percentile to the nearest `5%` for readability.

Interpretation examples:

- `top 80% plat` → barely into the plat band
- `top 40% plat` → solidly inside the plat band
- `top 15% plat` → close to the diamond anchor
- `top 5% masters` → better than the masters anchor by roughly one additional tier span
## Epic 19 update (phases on Workers Active)

Epic 19 moved the phase boundaries back to Scelight's Workers Active count (`PlayerStats.workersActiveCount`); the hand-built "drones alive" tally of April–November 2026 never subtracted killed drones. The tier starts in the tables above are history.

## Rate unit (since 2026-11-26)

Rates are per hatchery per game clock minute (60 s, 1344 loops). Before 2026-11-26 they were per 960 loops (a Normal-speed minute, 42.9 s), so every rate in the tables above, in the April 2026 exports and in the spreadsheet is 1/1.4 of today's value. See [knowhow/time-management.md](../../knowhow/time-management.md).

## League bands (since 2026-11-26)

The maintainer's spreadsheet (`benchmark-data/scelight mod - larva efficiency calculations.ods`, sheet "may 2026 v2.1") defines the method; `ant BENCHMARK_BANDS` (in `LarvaSecondsLostExtMod`) runs it as one command, without an agent:

1. **League per replay.** MMR-bucket corpus: the Zerg player's ladder MMR, read from the replay, against the 1v1 league limits of the player's region (toon `1-…` Americas, `2-…` Europe, `3-…` Korea; other regions are skipped) from [MMR-Ranges](https://burnysc2.github.io/MMR-Ranges/). An MMR above Master 1 counts as GrandMaster. Elite corpus (tournament replays of named pros, no MMR): `pro`. The MMR table is a snapshot, `benchmark-data/mmr-ranges/mmr-ranges-1v1.json`, of one season (the site shows only the current one), used for replays of all seasons; `-Dmmr.refresh=true` downloads the current table first.
2. **League median** of each rate per phase (the spreadsheet's "average" column holds medians; means are pulled by short phases with few hatcheries and turned early larva generated upside down).
3. **Tier start halfway** between a league's median and the median of the league below; the weakest tier starts half a step below its own median (spreadsheet formula `B3-(C3-B3)/2`).
4. **Rules instead of judgment:** a league needs 20 replays with a rate in the phase; walking down from pro, a league whose median is not worse than the next kept league above it is dropped for that phase; a phase with fewer than two tiers is not rated (n/a).

Outputs: the band file `LarvaSecondsLostExtMod/src/io/github/minetonight/larvasecondslostextmod/larva-benchmark-bands.properties` (read by `LarvaPhaseBenchmarkRatingFormatter`; labels `bronze`, `silver`, `gold`, `plat`, `dia`, `masters`, `GM`, `pro`), the report [benchmark-bands.md](../../benchmark-data/exports/benchmark-bands.md) (league limits, medians with counts, tier starts, dropped leagues) and the per-replay rates [phase-rates.csv](../../benchmark-data/exports/phase-rates.csv). After a run: `ant TEST` (the unit tests use fixed fixture bands, so they do not change), `ant GOLDEN_MULTI_REGENERATE` (the multi golden shows rankings), then review and commit the diff.

## Milestone bands (Epic 20, since 2026-11-27)

The milestone table of the multi page and of the single-replay page ranks each milestone time (44, 55, 66, 80 drones; 100, 150, 200 supply) the same way as the larva rows. `ant MILESTONE_BANDS` (in `LarvaSecondsLostExtMod`) runs it as one command; method and rules are in `benchmark-data/tools/milestone_bands.py`, which reuses the league code of `benchmark_bands.py`. Background and findings: [prompts/epic20-milestone-benchmarks.md](../../prompts/epic20-milestone-benchmarks.md).

1. **Corpus and leagues:** as the league bands above (same manifests, same MMR-Ranges snapshot), one player-game per replay: the primary Zerg player. The **ZvZ bucket** also has the second Zerg of each ladder ZvZ, in the league of their own MMR; All keeps one player per replay, so ZvZ does not weigh twice there.
2. **Value:** the first `PlayerStats` loop at or above the milestone (`LarvaMilestoneCalculator`, through `LarvaMilestoneDumpCli`). Games that never reached it are left out. That is survivorship: below Diamond the reached times barely change with skill, what changes is how often a game gets there. The module shows `k/n` next to every ranking for that reason.
3. **League median** per milestone and bucket (All, ZvP, ZvT, ZvZ), tier starts halfway between medians, the weakest tier half a step below its own median. Lower is better.
4. **Rules:** a league needs 20 games that reached the milestone; walking down from pro, a league whose median is not at least one `PlayerStats` sample (160 loops, 7.1 s) later than the next kept league above it is dropped (milestone loops are samples, so a smaller gap cannot be told apart) and named in the tier it was too close to (`plat/dia`: plat gets there as early as dia, so plat gets the credit; tier starts do not change). One tier left: the band is a pace, the slowest median of the leagues the tier names (ZvZ 66 drones: `GM/pro` 6:47). No tier left: not rated (n/a).
5. **Texts:** `top p% <league>` inside the tiers (same rule as the larva rows); a one-tier band reads `<league> pace m:ss` at or before the pace; a time later than the weakest tier reads `aim for m:ss`, the time where that tier starts (no `top 100% <league>`, which read like praise for a slow time). Inside the bands the league is painted bold. Leagues with fewer than 20 games get no tier, so their times aim for the start of the weakest league with data.
6. **Player value:** the multi page rates the player's median over the games that reached the milestone (not the mean: the time distribution has a long late tail, the mean was 11–46 s later than the median, about one tier); the single-replay page rates the game itself against its matchup's band (All when the matchup is unknown).

Outputs: the band file `LarvaSecondsLostExtMod/src/io/github/minetonight/larvasecondslostextmod/larva-milestone-bands.properties` (keys `<LarvaMilestone>.<LarvaMatchupBucket>`, tier starts in loops; read by `LarvaMilestoneBenchmarkRatingFormatter`), the report [milestone-bands.md](../../benchmark-data/exports/milestone-bands.md) and the per-player-game loops [milestone-times.csv](../../benchmark-data/exports/milestone-times.csv). After a run: `ant TEST` (the unit tests use `test/resources/larva-milestone-bands-fixture.properties`), `ant GOLDEN_MULTI_REGENERATE`, review the diff.

## Supply bands (Epic 21, since 2026-11-29)

The Supply Management rank of the replay page and the multi page rates the **preventive share**: of the overlords born inside a supply block (free supply below 1), the share whose egg started before the block began. The opening block (14/14 before the first overlord) and maxed intervals are left out: whether the opening overlord comes before the 14th drone is the build order, not skill (pro 54% there against 84% in later blocks).

- **Why this number.** Over 1,473 ladder player-games it follows MMR best of the supply metrics tried (Spearman ρ +0.32), and its pooled league shares rise with every league: silver 28%, gold 39%, plat 42%, dia 53%, masters 61%, GM 65%, pro 84% (All, `benchmark-data/exports/supply-bands.md`). Time spent blocked does not (ρ −0.06; pros are blocked more often than anyone, but shortest). Analysis: [prompts/epic21-supply-blocks.md](../../prompts/epic21-supply-blocks.md) F-6, F-10, F-11.
- **Corpus and leagues:** as the milestone bands (`benchmark-data/tmp/milestone-replays.tsv`): the primary Zerg of each replay, plus the second Zerg of each ladder ZvZ in the ZvZ bucket only, league from the player's own MMR and MMR-Ranges; pro = the elite corpus.
- **Method:** per league and bucket the **pooled** share (sum of preventive over sum of block-ending overlords; a league needs 20 games with at least one), not a median of games: a game has only a few block-ending overlords (0, 1/3, 1/2, ...), so per-game medians tie between leagues. Tier starts halfway between league shares, the weakest half a step below its own; walking down from pro, a league whose share is not lower than the next kept league is named in that tier (`masters/GM`). Higher is better; values in the band file are per mille.
- **Files:** `benchmark-data/tools/supply_bands.py`, `ant SUPPLY_BANDS` (list, `LarvaSupplyBlockDumpCli` into `benchmark-data/exports/supply-blocks.csv`, bands), band file `src/io/github/minetonight/larvasecondslostextmod/larva-supply-bands.properties`, report `benchmark-data/exports/supply-bands.md`.
- **Texts:** `top p% <league>` (bold league), below the weakest tier `aim for 22%`, a game without blocks `no supply blocks`, blocks but no overlord ended one `n/a`.

## Spending gap bands (Epic 22, since 2026-12-03)

The phase tables rate the **spending gap**: the mean time between the starts of two spending rounds (eggs at most 3 s apart are one round), over the gaps that count (for at least half of the gap the player had larva and was not supply blocked or maxed).

- **Why this number.** Over the ladder player-games of the corpus it follows MMR more closely than any larva metric the module rates (Spearman ρ −0.55 Early, −0.72 Mid, −0.62 Late, against −0.36, −0.58, −0.42 for larva missed), and its league medians fall with every league in all three phases (Mid: silver 20.3 s, dia 14.3 s, GM 9.2 s, pro 7.4 s). Analysis: [prompts/epic22-larva-rhythm.md](../../prompts/epic22-larva-rhythm.md) F-6 to F-11.
- **Not rated:** the larva wait (birth to egg). It moves with larva missed (ρ 0.83–0.94 between the two), so it would rate the same thing twice (OQ-10). It is shown without a ranking.
- **Corpus, leagues and method:** those of the larva bands (`benchmark_bands.py`, `ant BENCHMARK_BANDS`): primary Zergs, league medians of the per-game values, tier starts halfway between medians, 20 replays per league; lower is better. Phases: Early, Mid, Late (`RATED_PHASES`); End has too few games. Values in game loops (`gap.EARLY`, `gap.MID`, `gap.LATE`), the CSV column `spendingGapLoops` of `benchmark-data/exports/phase-rates.csv`.
- **Matchups:** one band for all matchups. Per matchup the league medians differ from All only in single cells, never across a matchup's leagues (F-9).
- **Multi page:** pooled over the games (all counted gaps together), as the larva rows; it sits closer to the middle than single games.

## Terran and Protoss bands (Epic 23, since 2026-12-15)

The Terran and Protoss tables of the replay page and the multi page rank production and townhall energy, the milestones and the supply share against **TvZ** and **PvZ** games. Research and findings: [prompts/epic23-terran-protoss.md](../../prompts/epic23-terran-protoss.md) F-24, every table in [tp-ranking-research.md](../../benchmark-data/exports/tp-ranking-research.md).

- **Corpus:** `benchmark-data/tmp/tp-replays.tsv` (TvZ and PvZ of the ladder manifests and the elite corpus), one player-game per replay: the Terran or Protoss player, league from their own MMR and MMR-Ranges (season 69); pro = the elite corpus. 1,024 player-games, 783 ladder games with an MMR.
- **12 starting workers only** (OQ-18). Patch 5.0.16 (July 2026) starts with 8 workers and a different supply (Terran 8/13; `knowhow/replay-tracker-facts.md`), which moves every early value. The dump tools check the starting workers and skip the others; `production-bands.md` counts them with the games shorter than 4:00 (53 left out).
- **Which values are rated (S14):** a metric and phase is rated when its league medians improve from silver to pro with at most one step the other way and |Spearman ρ| with MMR is at least 0.30. Rated: worker production Early and Mid; army production Early, Mid and Late (Protoss Early and Late); reactor slots Early and Mid; MULE gap and chrono gap (band keys `mulewait`, `chronowait`) Early, Mid and Late; production capacity Early and Mid as the distance from the pro median; the CC/Nexus uptime 0:00 to 6:00 and the army uptime over the game; since 2026-12-16, at the maintainer's request, the third base (`third`, the loop the third townhall was placed, lower is better) and the army supply at 8:00 (`army8`, higher is better), each for the whole game. Their bands move one way from silver to pro: TvZ third base 6:14 (silver) to 3:15 (pro), PvZ 7:40 (gold) to 4:07; army supply at 8:00 TvZ 25 to 62, PvZ 15 to 50. Not rated: energy missed (the median is 0 in nearly every league), chrono efficiency (89–99% everywhere), group all-idle (Protoss: no signal; Terran: repeats army production), worker production in Late. **Provisional:** the maintainer confirms the picks and the rated set.
- **Method:** the league median of the per-game values, tier starts halfway between medians, the weakest half a step below its own, 20 games per league; a league not better than the next kept league above it is named in that tier (`masters/GM`). Directions per metric are in the band file's header: shares higher is better, waits and the capacity distance lower is better.
- **The 0:00 to 6:00 window** counts only games that last until 6:12, so a worker in training at 6:00 has its birth (games ending between 4:00 and 7:00 read 55–66% against 75%).
- **Energy bands** leave out games whose game events stop more than 60 s before the end (0.8%, F-19): their casts are unknown.
- **Files:** `benchmark-data/tools/production_bands.py` (`research`, `bands`), `ant PRODUCTION_BANDS`; band file `src/io/github/minetonight/larvasecondslostextmod/larva-production-bands.properties` (keys `<metric>.<bucket>.<window>`; shares and the capacity distance per mille, waits in loops; `capacitytarget.*` the pro medians), read by `LarvaProductionBenchmarkRatingFormatter`; report `benchmark-data/exports/production-bands.md`. The milestone and supply tools add `TVZ` and `PVZ` keys to their band files (`ant MILESTONE_BANDS`, `ant SUPPLY_BANDS`, supply as `PREVENTIVE_DEPOTS.TVZ` and `PREVENTIVE_PYLONS.PVZ`); the Zerg keys stay byte-equal.
- **Multi page:** pooled over the games (busy over available time, all waits together, capacity over income), rated against the matchup's bands; the All column holds the same games and uses the same bands.

## Every Terran and Protoss matchup, and the spending quotient (Epic 24, since 2026-12-16)

Version 4.1 ranks the Terran and Protoss tables of the replay page in **TvT, TvP, PvT and PvP** too, and adds the **spending quotient** (SQ) to the resource lanes of every player block. Background, decisions and findings: [prompts/epic24-tp-matchups-resources-sq.md](../../prompts/epic24-tp-matchups-resources-sq.md) F-10 to F-12.

- **Corpus of the new matchups:** SpawningTool replays from 2023-01-01 to 2026-06-30 (base builds 60321 to 97363: 12 starting workers), 1v1, Faster, 4:00 or longer, downloaded one by one by `benchmark-data/tools/matchup_corpus_builder.py` into `benchmark-data/manifests/replay-corpus-tp-matchups.json` (no toon handles). Ladder games: each player's league from their own MMR in the replay and MMR-Ranges (season 69), silver to GM; pro: SpawningTool's pro-only listing, both players. A TvP game feeds two buckets: TvP from the Terran's side, PvT from the Protoss's. 593 replays (TvT 150, TvP 302, PvP 141; 120 pro games): TvT 292 player-games, TvP 292, PvT 297, PvP 280, about 40 per ladder league and 60 pro per bucket, masters 19 to 22 (PvP masters and GM 19: no tier). Base build 97364 (5.0.16) already starts with 8 workers, so the corpus stops at 97363 (10 downloads left out; epic 23's boundary, 97425, was a later 5.0.16 build).
- **Which values are rated:** the candidates are the keys of the race's XvZ bucket (TvT and TvP take the TvZ windows, PvT and PvP the PvZ ones); each key is written only where the epic 23 rule holds in that matchup (league medians improve from silver to pro with at most one step the other way, |Spearman ρ| with MMR at least 0.30 over the ladder player-games, at least three leagues compared). The milestone and supply tools apply the same rule to the new buckets (supply: the steps on its pooled shares, ρ on the per-game shares). Kept: TvT 9 production keys, 2 milestones (44 and 55 SCVs) and the supply share; TvP 10 production keys, 2 milestones (44 SCVs, 100 supply); PvT 4 production keys, 2 milestones (55 probes, 100 supply); PvP 2 production keys (army production Early, army supply at 8:00). Every Late window and the later milestones fail (too few leagues with 20 games), and so does supply in TvP, PvT and PvP (ρ +0.13 to +0.24). Each key and its reason: the epic's F-11.
- **The XvZ and Zerg keys stay as they were:** on the same dumps the three tools write the committed XvZ and Zerg lines byte for byte; only keys of the new buckets are added.
- **Multi page:** every Terran and Protoss matchup table is ranked against the bands of its own matchup (maintainer, 2026-12-17, OQ-8). A Terran's or Protoss's All games column is ranked against the bands of its one matchup while all its games are in that matchup; with games in several matchups it shows `n/a`.

### Spending quotient

- **Formula, as Scelight's** (`RepProcessor`): over the player's `PlayerStats` samples before their last command, `U` = the integer mean of minerals + gas in the bank and `I` = the integer mean of the minerals + gas collection rates (per game minute); `SQ = round(35 × (0.00137 × I − ln U) + 240)`. The module's total equals Scelight's SQ column on every player of the resources golden (`ant TEST_GOLDEN_RESOURCES`, `LarvaSqDumpCli --check-scelight`). **Minerals** and **gas** alone use the same formula with their own bank and rate, so their scale differs from the total's (gas SQ is lower: a small bank, a small income). No samples, or no income of the kind: `n/a`; a bank of 0 counts as 1.
- **Bands:** `benchmark-data/tools/sq_bands.py`, `ant SQ_BANDS` (both lists, `LarvaSqDumpCli --list` on each, then the tool): per kind (`sq`, `sqminerals`, `sqgas`) and bucket (ZvP, ZvT, ZvZ, TvZ, TvP, TvT, PvZ, PvT, PvP) the league medians of the player-games of 4:00 or more, tier starts halfway between medians, the same rule as above (higher is better), a key only where it holds. Total SQ: ρ +0.60 to +0.70 in eight buckets, about nine points per league (silver 73 to 88, pro 125 to 143.5); PvP fails (ρ +0.40, dia below plat, pro below masters and GM). Minerals: all nine pass. Gas: a lower scale (pro 74.5 to 96), ρ +0.27 to +0.51, fails in ZvZ and PvZ. 24 of 27 keys written; medians in the epic's F-12 and `benchmark-data/exports/sq-bands.md`.
- **Files:** band file `src/io/github/minetonight/larvasecondslostextmod/larva-sq-bands.properties` (read by `LarvaSqBenchmarkRatingFormatter`), report `benchmark-data/exports/sq-bands.md`, dumps `benchmark-data/exports/sq-dump.csv` and `sq-dump-tp.csv`.
- **Texts:** `Resources available (85 SQ) top 30% dia`, the league bold; without a band (a key that failed the rule, a game shorter than 4:00, not a 1v1) the SQ alone.
