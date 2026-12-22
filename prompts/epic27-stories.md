# Epic 27 — Implementation stories

| | |
|---|---|
| **Epic** | [epic27-clean-corpus-bands.md](epic27-clean-corpus-bands.md) (decisions in §0.2, F-*, OQ-*) |
| **Replays to find** | [epic27-replay-targets.md](epic27-replay-targets.md) |
| **Created** | 2026-12-22 |
| **Status** | S01, S02, S03 and S08 done. S04 to S07 wait for the corpus (the maintainer collects more replays from 2026-12-23). |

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
| S04 | First bands, before-and-after report | blocked: the band tool stops while cells fail (OQ-11) |
| S05 | More replays (sc2replaystats, by hand with the agent's help) | in work by the maintainer |
| S06 | Outlier players | waits for S04 |
| S07 | Final bands, stability check | waits for S05, S06 |
| S08 | 8-worker games: no ranks; train times of 98310 and 98745 | done 2026-12-22 |
| S09 | Goldens, help, docs, release 4.4 | waits for S07 |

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

