# Epic 24 — Version 4.1: Terran and Protoss in every matchup, resource heat map, spending quotient

Version 4.0 analyzes a Terran or Protoss player in any 1v1, but ranks them only against Zerg (TvZ, PvZ), and the multi page counts only games with a Zerg. Version 4.1 closes that gap. A new corpus of TvT, TvP and PvP games from SpawningTool (ladder games of every league from silver to GM, plus tournament games) gives the T/P metrics league bands in all six T/P matchups. The multi page now also counts games without a Zerg, with stats but no rankings in this version. Every player block on the replay page, Zerg and T/P, gets three thin **resource lanes** between the phase table and the block's time axis. They form a heat map of the unspent minerals, gas and both together, in eight colors from gray (up to 300) to indigo (over 10,000). Their labels show the player's **spending quotient** (SQ) as Scelight computes it, a minerals-only and a gas-only variant, and each SQ's league ranking for the player's race and matchup.

Written for the maintainer, for the agent that writes the stories ([epic24-stories.md](epic24-stories.md)) and for the agents that implement them. The maintainer's hand-off is [epic24-v4.1-TvP ranking and SQs.txt](epic24-v4.1-TvP%20ranking%20and%20SQs.txt), restated in 0.1. **The maintainer asked the agent to work fully autonomously** (2026-12-16): no questions during the epic. Every open question therefore has a default chosen by the agent (§4). The maintainer reviews these defaults after the release and decides them for 4.2. §2 holds what the code, Scelight's source and the first corpus downloads said on 2026-12-16.

## 0. Summary

- **Why.** 4.0 draws the T/P section in any 1v1 (since 2026-12-16), but outside TvZ and PvZ every ranking reads `n/a`, because the benchmark corpus has no game without a Zerg (F-1, F-5). The multi page does not count those games at all (F-3). The module also shows no measure of how well a player spends their resources over the whole game. The spending quotient (SQ) is the community's standard measure for that, and Scelight already shows it in its own columns (F-7).
- **Matchups.** Four new matchup buckets: `TVT`, `TVP`, `PVT`, `PVP`. On the replay page every T/P ranking (milestones, the two uptime columns, Supply Management, the rated rows of the phase table, third base, army supply at 8:00) is ranked in all six T/P matchups, wherever the new bands pass the rule of epic 23 (OQ-17 there).
- **Corpus.** `benchmark-data/tools/matchup_corpus_builder.py` downloads TvT, TvP and PvP games from SpawningTool, one replay at a time. Ladder games (2023-01 to 2026-06, builds with 12 starting workers) put each player in the league of their own MMR, with up to 40 player-games per league and matchup. Tournament games (SpawningTool's pro filter) make the pro tier, with up to 60 player-games per matchup. A TvP game counts for both TvP and PvT.
- **Multi page.** TvT, TvP and PvP games count for the tracked Terran and Protoss players. Each such player gets the tables All, XvZ and the two other matchups (`TvZ`, `TvP`, `TvT` or `PvZ`, `PvT`, `PvP`). As the hand-off asks, the new matchups are **not ranked** in 4.1: their tables show the stats only. TvZ and PvZ keep their 4.0 rankings. The All table is ranked only while all of its games are XvZ. *Changed before the 4.1 push (maintainer, 2026-12-17, OQ-8): every matchup is ranked against its own bands, and All is ranked while all of its games are in one matchup.*
- **Resource heat map.** Three thin lanes per player block: `Resources available`, `Minerals available`, `Gas available`. Each `PlayerStats` sample (every 160 loops) colors its interval by the bank's size: up to 300 gray (the empty track), up to 600 yellow, 900 orange, 2,000 light red, 3,000 deep red, 5,000 purple, 10,000 blue, and indigo above. Neighboring intervals of the same color merge into one bordered rectangle. Hovering a rectangle names its time span and its range.
- **Spending quotient.** `SQ = 35 × (0.00137 × I − ln U) + 240`, with U the average unspent resources and I the average collection rate over the player's `PlayerStats` samples before their last command. This is exactly Scelight's code, so the total SQ equals the SQ that Scelight shows (F-7). The minerals-only and gas-only SQ use the same formula on one resource. All three are ranked by league, per race and matchup (nine buckets), from bands built on the same corpora.
- **Labels.** `Resources available (85 SQ) top 30% dia` (league bold), `Minerals available (82 SQ) top 40% plat`, `Gas available (90 SQ) top 25% dia`.
- **Plan.** Corpus (background) → matchup buckets → resource samples and SQ → heat-map model, painter and layout → SQ dump and golden → multi page → band tools for the new matchups, SQ bands → help, legends and release 4.1.

### 0.1 The maintainer's decisions (from the hand-off)

| Topic | Decision |
|---|---|
| Version | 4.1. |
| Matchup rankings | All matchup rankings for Terran and Protoss. Download replays for PvP, PvT and TvT for all leagues and rank the metrics there. |
| Multi page | Games without a Zerg appear on the multi-replay page too. No ranking for this version, just the stats. |
| Resource heat map | A heat map of the players' current, unspent resources, for minerals and for gas. Thin lanes above the time lane, after the metrics table. Bordered rectangles filled with the colors. |
| Colors | Up to 300 empty/gray, up to 600 yellow, up to 900 orange, up to 2,000 red-orange (light red until 2026-12-17), up to 3,000 deep red, up to 5,000 purple, up to 10,000 blue, above 10,000 indigo. |
| Tooltip | Hovering names the window's time and the resource range it falls into. |
| Spending quotient | Calculated just like Scelight does. Ranked by league per race per matchup. |
| Labels | Three labels left of the lanes: `resources available (X SQ) Y% rank` (rank in bold; the total SQ), `minerals available (X SQ)` (minerals-only SQ, ranked), `gas available (X SQ)` (gas-only SQ, ranked). |
| Way of working | Fully autonomous: the agent writes the epic and the stories, implements them and builds the release, then lists the open questions and assumptions for 4.2. The project and Liquipedia hold the information needed. |

### 0.2 The agent's defaults in place of the maintainer's answers

The maintainer answers nothing during this epic. These defaults are binding for the stories until the maintainer decides otherwise (§4 has all of them, with alternatives):

| Topic | Default | Where |
|---|---|---|
| Gas label | The hand-off's third label says "minerals only SQ" for gas: read as **gas-only SQ** (a copy slip). | OQ-1 |
| Minerals and gas SQ | **Scelight's formula unchanged** on one resource: U and I of minerals only, or of gas only. The constants were fitted to both resources together, so the variants sit on their own scale; the bands rank them per kind. | OQ-2 |
| Rank text | The module's usual form: `top 30% dia`, league bold. | OQ-11 |
| Limits | The same eight colors and limits for minerals, gas and the combined lane. | OQ-7 |
| ≤ 300 | **No rectangle:** the lane's gray track shows through. A tooltip still names the span. | OQ-8 |
| Window | One `PlayerStats` interval (160 loops, F-8): a sample's bank holds until the next sample. Neighbors of the same color merge. | OQ-9 |
| Corpus | SpawningTool, 2023-01-01 to 2026-06-30, builds with 12 starting workers only (as 4.0's bands, epic 23 OQ-18). Ladder: MMR from the replay, league from MMR-Ranges; pro: tournament games, both players pro. | OQ-18, OQ-19 |
| Rated set | Per new matchup, the candidates are the rated metrics and windows of the race's XvZ bucket; the rule of epic 23 (OQ-17 there) keeps or drops each key per matchup. | OQ-21 |
| Multi page | All + three matchups per T/P player, always shown (as the Zerg tables). Rows by matchup pair. The new matchups unranked; All ranked only while all its games are XvZ. No SQ on the multi page. | OQ-14 to OQ-17 |

## 1. Sources

- **Hand-off:** [epic24-v4.1-TvP ranking and SQs.txt](epic24-v4.1-TvP%20ranking%20and%20SQs.txt).
- **Epic 23** ([epic23-terran-protoss.md](epic23-terran-protoss.md), [epic23-stories.md](epic23-stories.md)): the T/P analysis, its bands, the rated-set rule (OQ-17), the corpus rules (OQ-18) and the multi page (3.9).
- **Scelight's SQ:** `scelight/src-app/hu/scelight/sc2/rep/repproc/RepProcessor.java` (`calculateSQImpl`, the SQ loop over the tracker events, `User.lastCmdLoop`); the module API `IUser.getSq()`, `IUser.getLastCmdLoop()`, `IRepProcessor.calculateSQ`.
- **The formula's origin:** "Spending quotient" by Excalibur_Z on Team Liquid (2011), also on Liquipedia (*Spending quotient*). The formula there is the one in Scelight's code.
- **SpawningTool** (`lotv.spawningtool.com`): the replay listing with matchup tags, the pro filter and date filters (F-5).
- **sc2reader** (`parser-research/sc2reader`) to read the downloads: players, races, MMR, build, length (F-6).
- **MMR-Ranges** season 69 snapshot (`benchmark-data/mmr-ranges/mmr-ranges-1v1.json`) and `benchmark-data/tools/benchmark_bands.py`: leagues from MMR by region, tiers, labels.
- **Code read for this epic:** `LarvaMatchupBucket`, `LarvaGameKinds`, `LarvaTerranProtossTableViewModels`, `LarvaProductionBenchmarkRatingFormatter`, `LarvaAggregator`, `LarvaAggregationResult`, `LarvaAggregationRecordBuilder`, `LarvaMultiAnalysisViewModelBuilder`, `LarvaMultiTerranProtossTables`, `LarvaTimelineModel(Builder)`, `LarvaTimelinePreviewComp`, `LarvaRailStyle`, `LarvaSupplyRailPainter`, `production/PlayerStatsSamples`, `LarvaPlayerResourceSnapshot`, `LarvaReplayAnalyzer` (the `PlayerStats` pass), the band tools `production_bands.py`, `production_dump.py`, `production_band_writer.py`, `milestone_bands.py`, `supply_bands.py`, and `build.xml`.

## 2. What we know already

### F-1 The matchup buckets stop at XvZ

`LarvaMatchupBucket` has `ALL`, `ZVP`, `ZVT`, `ZVZ`, `TVZ`, `PVZ`. `of(race, opponentRace)` returns `TVZ` or `PVZ` for a T/P player against Zerg and **null for TvT, TvP, PvT and PvP**. That null has three effects:

- The replay page draws the T/P section but every ranking reads `n/a`: `LarvaTerranProtossTableViewModels.bucket()` is null, so the milestones table is built `unranked`, and every `rank(…, null, …)` answers `n/a`.
- `LarvaAggregationRecordBuilder.addTerranProtossPlayers` skips the player, so the multi page never sees the game (F-3).
- The band files have no key for those matchups.

The rating formatters parse a key's bucket with `LarvaMatchupBucket.valueOf`, so four new enum values make keys such as `workerprod.TVT.EARLY`, `DRONES_44.PVP` or `PREVENTIVE_PYLONS.PVT` parse with no other change.

### F-2 The band keys and tools

- Production: `larva-production-bands.properties`, keys `<metric>.<BUCKET>.<WINDOW>` (`workerprod`, `armyprod`, `reactor`, `mulewait`, `chronowait`, `capacitydist` with `capacitytarget`, `third`, `army8`; windows `EARLY` … `LATE`, `TO6MIN`, `GAME`).
- Milestones: `larva-milestone-bands.properties`, keys `<MILESTONE>.<BUCKET>`.
- Supply: `larva-supply-bands.properties`, keys `PREVENTIVE_DEPOTS.<BUCKET>` (Terran) and `PREVENTIVE_PYLONS.<BUCKET>` (Protoss).
- Tools: `production_bands.py list` writes the T/P list `benchmark-data/tmp/tp-replays.tsv` (`replay, player, league, matchup, role, race, bucket, build`). `LarvaMilestoneDumpCli`, `LarvaSupplyBlockDumpCli --with-terran-protoss` and `LarvaProductionDumpCli --players-only` read it. `milestone_bands.py bands --tp-times`, `supply_bands.py bands --tp-blocks` and `production_bands.py bands` write the bands.
- The matchup is hard-wired to TvZ/PvZ in five places: `production_bands.py` (`RACE_BY_MATCHUP`, `BUCKET_BY_RACE`, `MATCHUP_BY_RACE`), `production_dump.py` (`BUCKETS` by race), `production_band_writer.py` (the `RATED` windows per `TVZ`/`PVZ`), `milestone_bands.py` (`TP_BUCKETS`, `BUCKETS`, labels) and `supply_bands.py` (`METRICS`, `PROVIDERS`).

### F-3 The multi page and T/P players

- Eligibility (`LarvaEligibilityFilter`): a game is eligible when it has a player of a target race among its records. T/P records exist only for XvZ (F-1), so with Terran or Protoss as a target, TvT/TvP/PvP games are skipped as `NO_TARGET_RACE`.
- `LarvaAggregationResult.bucketsOf`: a Zerg player has `ALL, ZVP, ZVT, ZVZ`; a T/P player has `ALL` and its XvZ.
- `LarvaAggregator`: each bucket has a rating bucket. For a T/P player, All is rated against its XvZ ("in v4 it holds the same games").
- `LarvaMultiAnalysisViewModelBuilder.terranProtossTables`: milestones, supply, then the phase tables. Beside a Zerg player they follow the Zerg rows, with XvZ on the row of the same matchup (TvZ beside ZvT, PvZ beside ZvP; null for an empty cell). Without a Zerg player: All, then XvZ.
- The milestone and supply tables of a T/P player have a column per bucket; their ranking rows come from the cells' rating bucket.
- The hub tip says: "Zerg in any matchup, Terran in TvZ, Protoss in PvZ."

### F-4 The replay page layout of a player block

- Zerg block (`LarvaTimelinePreviewComp.paintTimeline`): name, milestones table, overview line, phase table (`PHASE_TABLE_GAP` 24 below it), the block's time axis (`paintBlockAxis`), the Supply Management rail, the Larva spent lane, the hatchery rows, research.
- T/P block (`paintTerranProtossSection`): name, milestones table, overview, phase table, time axis, supply rail, production section.
- The hand-off's place, "above the time lane after the metrics table", is **between the phase table and `paintBlockAxis`** in both blocks.
- Heights are summed in `updatePreferredHeight()` and `productionSectionHeight()`; both must count the new lanes.
- Tooltips are `TooltipHotspot(bounds, html)` entries in `tooltipHotspotList`.
- The label column is `LABEL_WIDTH` = 280 px. The supply rail paints its rank with the league in `LarvaFonts.bold` (`LarvaSupplyRailPainter.paintRank`).
- `LarvaRailStyle` has the rail colors, `RAIL_HEIGHT` 16, `LANE_HEIGHT` 6, `paintTrack` and `paintBar` (fill plus `OUTLINE_COLOR` outline).

### F-5 SpawningTool as the source of the new corpus (2026-12-16)

- The listing `lotv.spawningtool.com/replays/` filters by matchup tag: TvZ 3, PvP 9, PvT 10, PvZ 11, TvT 12, ZvZ 13. Other filters: `pro_only=on`, `coop=n`, `after_played_on` and `before_played_on` (`M/D/YY`), and `order_by=play`. Pages are `&p=N`, with 25 rows each.
- The `patch=` filter is ignored: a 5.0.17 game came back for an old patch. The build is therefore checked on the file.
- The page ZIP (`/zip/`) now redirects to the login, so every replay is downloaded alone (`/<id>/download/`).
- TvT alone has about 39 pages from 2024-01 to 2026-06.

### F-6 Reading a download

sc2reader at `load_level=2` without the map gives each player's name, race, toon region, MMR (`scaled_rating`), human flag, plus the game type, ladder flag, speed, base build and length, in about 6 ms per replay. Checked on a corpus ZvT: both MMRs (3127, 3111) and the Platinum league match the MMR corpus. The league comes from `benchmark_bands.league_of(mmr, region, leagues)`, as for 4.0's T/P players.

### F-7 Scelight's spending quotient (source, 2026-12-16)

`RepProcessor` (tracker pass):

- **Samples:** every `PlayerStats` event of the player with `event.loop < user.lastCmdLoop`. `lastCmdLoop` is the loop of the player's last `Cmd` game event, or −1 without any (then there is no sample and no SQ).
- **Averages:** `U = (int) (Σ (mineralsCurrent + gasCurrent) / n)` and `I = (int) (Σ (minsCollRate + gasCollRate) / n)`, both integer, truncated.
- **Formula:** `SQ = (int) Math.round( 35 * ( 0.00137 * I - Math.log( U ) ) + 240 )`.
- **Edge case:** with U = 0, `ln 0` is −∞, so the result is `(int) Long.MAX_VALUE` = −1. This never happens to the total in a real game. It can happen to a gas-only variant: a game without gas has U = 0 and I = 0.
- **API:** `IUser.getSq()` gives Scelight's value for every player, so a dump can check the module's total SQ against it. `IRepProcessor.calculateSQ(unspent, income)` is the same formula.
- The collection rates are per game minute (epic 23 F-21), so SQ needs no time conversion.

### F-8 PlayerStats timing

On the PvZ fixture (MaNa vs Reynor, 18,753 loops), each player has a sample at loop 1, then one every **160 loops**, and one or two more at the end (18,720 and 18,723). The module reads the samples once, in `LarvaReplayAnalyzer`'s tracker pass, into `LarvaPlayerResourceSnapshot` (minerals, gas, food, active workers). The snapshot has **no collection rates**. The production package's `PlayerStatsSamples` has the rates, but only T/P players get it.

### F-9 Fixtures

- **TvZ/PvZ:** the four T/P fixtures of epic 23 (two TvZ in `queensMoved/` and `injectsQueued/`, two PvZ in `tp-fixtures/`).
- **TvT, TvP, PvP:** none yet. S02 adds one public tournament replay per matchup from the pro downloads to `benchmark-data/tp-fixtures/`, as epic 23 did with the PvZ ones. Ladder downloads stay out of the repository.

### F-10 The new corpus (S01)

Downloaded on 2026-12-16 in about seven hours: SpawningTool serves one replay at a time and stalls, so three jobs ran side by side (TvT in the main manifest, TvP and PvP in shards, merged by `matchup_corpus_builder.py merge`). **593 replays** are kept: TvT 150 (120 ladder, 30 pro), TvP 302 (242 ladder, 60 pro), PvP 141 (111 ladder, 30 pro). Player-games per bucket and league (ladder: the player's own MMR; pro: SpawningTool's pro listing, both players):

| Bucket | silver | gold | plat | dia | masters | GM | pro | Total |
|---|---:|---:|---:|---:|---:|---:|---:|---:|
| TVT | 46 | 47 | 40 | 40 | 22 | 37 | 60 | 292 |
| TVP | 43 | 45 | 41 | 42 | 21 | 40 | 60 | 292 |
| PVT | 43 | 40 | 51 | 43 | 22 | 38 | 60 | 297 |
| PVP | 44 | 40 | 52 | 46 | **19** | **19** | 60 | 280 |

- **Builds:** 5.0.11 11 replays, 5.0.12 22, 5.0.13 30, 5.0.14 177, 5.0.15 353 (base builds up to 96883, which still starts with 12 workers).
- **8 starting workers at 97364:** 10 downloads were 5.0.16 games of base build 97364, and their first `PlayerStats` sample shows 8 workers (32,768 = 8 × 4,096 food used). Epic 23's boundary, 97425, was a later 5.0.16 build. The tools now stop at 97364 (`matchup_corpus_builder.py`, `production_dump.py`), and `merge` leaves those 10 out (TVT GM 4, TVP GM 3, PVT GM 2 and masters 1, PVP GM 3, masters 5, silver 1, one without a league).
- **Leagues under 20:** PvP masters and PvP GM (19 each). The PvP ladder scan read 70 pages (1,222 replays) and kept 0 or 1 per page at the end. Masters is the scarcest league in every matchup (21 to 22).
- **Skipped while scanning** (3,481 replays read): 2,366 ladder games without an MMR (unranked), 491 of a full league, 354 against the computer, 246 shorter than 4:00, 14 pro-listed games with an MMR, 9 not 1v1, 1 with other races. Pages: TvT ladder 58 (page 59 timed out), TvP and PvP ladder 70 (the limit), pro 2 to 3 pages each.

### F-11 The rated set per new matchup (S04)

The rule (epic 23 OQ-17) decides every key of the new buckets in all three tools. S04 also applied it in `milestone_bands.py` and `supply_bands.py`: without it, their new keys came out as bands without a league signal, such as `DRONES_44.PVP` as one `silver/pro` tier, or TvP supply as `silver/gold/plat/dia`. The supply tool judges the steps on its pooled league shares and ρ on the per-game shares. League medians, ρ and dropped leagues per key are in `benchmark-data/exports/production-bands.md`, `milestone-bands.md` and `supply-bands.md`. **Kept:**

| Bucket | Production | Milestones | Supply |
|---|---|---|---|
| TvT (9 + 2 + 1) | worker production Early and Mid, CC uptime; army production Early and Mid, army uptime; reactor slots Early and Mid; MULE gap Early | 44 SCVs, 55 SCVs | preventive depots |
| TvP (10 + 2) | worker production Mid, CC uptime; army production Early and Mid; reactor slots Early and Mid; MULE gap Early; production capacity Early and Mid; army supply at 8:00 | 44 SCVs, 100 supply | — (ρ +0.24) |
| PvT (4 + 2) | worker production Mid, Nexus uptime; army production Early; third base | 55 probes, 100 supply | — (ρ +0.17) |
| PvP (2) | army production Early; army supply at 8:00 | — | — (ρ +0.13) |

- **Dropped everywhere:** every Late window, because fewer than three leagues have 20 games with a Late phase (TvT Late: 52 ladder games). Milestones from 66 workers and 150 supply on, because few ladder games reach them.
- **Dropped by the steps** (two or more steps without gain from silver to pro): worker production Early in TvP and PvT (it saturates near 90% from plat up); army uptime in TvP, PvT and PvP; production capacity in TvT and PvT; MULE gap Mid in TvT and TvP; chrono gap Early and Mid in PvT; the third base in TvT; army supply at 8:00 in TvT and PvT; 100 supply in TvT.
- **Dropped by ρ** (below 0.30 in size): chrono gap in PvP (−0.03, −0.18); worker production (+0.17 to +0.25) and production capacity (−0.08, −0.29) in PvP; the third base in TvP (−0.23) and PvP (−0.27); supply in TvP, PvT and PvP (+0.24, +0.17, +0.13).
- **Dropped for too few leagues** (fewer than three with 20 games): every PvP milestone (44 probes also ρ −0.10), 55 SCVs in TvP.
- **PvP keeps the least:** its masters and GM leagues have 19 games each, so at most four leagues are compared, and the mirror's macro separates the leagues less (worker production ρ +0.17 to +0.25).
- **XvZ and Zerg keys stay byte-equal:** each diff only adds keys and header lines. One exception predates this epic: `PREVENTIVE_OVERLORDS.ZVT` pro is 750 in the committed file, but the committed tool on the committed, unchanged dump writes 751. 751 is kept; the Zerg goldens do not change.

### F-12 SQ on the corpus (S09)

3,989 player-games of 4:00 or more (the Zerg list and the T/P list; 254 shorter games left out). Median **total SQ** per league (games), with ρ with MMR over the ladder player-games:

| Bucket | silver | gold | plat | dia | masters | GM | pro | ρ |
|---|---:|---:|---:|---:|---:|---:|---:|---:|
| ZvP | 76.5 | 92.0 | 97.0 | 106.0 | 114.5 | 124.0 | 143.5 | +0.60 |
| ZvT | 76.5 | 93.0 | 93.0 | 105.0 | 114.0 | 124.0 | 143.0 | +0.70 |
| ZvZ | 86.5 | 86.0 | 93.0 | 99.0 | 104.0 | 113.0 | 131.0 | +0.60 |
| TvZ | 77.0 | 79.5 | 91.0 | 103.0 | 110.0 | 122.5 | 142.0 | +0.66 |
| TvP | 73.0 | 90.0 | 96.0 | 98.0 | 114.0 | 122.0 | 131.0 | +0.69 |
| TvT | 79.5 | 82.5 | 87.0 | 97.0 | 112.5 | 121.0 | 125.0 | +0.68 |
| PvZ | 79.0 | 83.0 | 96.0 | 100.0 | 113.0 | 121.0 | 131.0 | +0.63 |
| PvT | 88.0 | 87.5 | 97.0 | 103.0 | 112.0 | 116.0 | 127.5 | +0.62 |
| PvP | 86.5 | 86.0 | 94.0 | 92.0 | *110.0* | *115.0* | 104.5 | +0.40 |

- **The total SQ separates the leagues in every matchup** (ρ +0.60 to +0.70), about nine points per league, pros 125 to 143.5. PvP fails the rule: dia sits below plat, and the pro median (104.5) below the masters and GM medians, which have 19 games each.
- **Minerals SQ** passes in all nine buckets (ρ +0.37 to +0.67), on nearly the total's scale (silver 70.5 to 99, pro 112.5 to 139).
- **Gas SQ** sits lower (silver 43 to 61, pro 74.5 to 96: a small bank and a small income) and follows MMR less (ρ +0.27 to +0.51). It fails in ZvZ (ρ +0.27) and PvZ (two steps the wrong way).
- **Written:** 24 of 27 keys; not `sq.PVP`, `sqgas.ZVZ`, `sqgas.PVZ`. Those lanes show their SQ without a ranking.
- **Scelight check:** the total SQ equals Scelight's for all 14 players of the resources golden (S08).

## 3. Design

### 3.1 Matchup buckets

- New `LarvaMatchupBucket` values `TVT("TvT")`, `TVP("TvP")`, `PVT("PvT")` and `PVP("PvP")`, declared after `PVZ`. `of(race, opponentRace)` returns them. `getPlayerRace()` covers them.
- `ZERG_BUCKETS` is unchanged (`ALL, ZVP, ZVT, ZVZ`). New lists: `TERRAN_BUCKETS = ALL, TVZ, TVP, TVT` and `PROTOSS_BUCKETS = ALL, PVZ, PVT, PVP`. In each list, XvZ comes right after All (its 4.0 place), then the other two matchups in the order of the matchup pairs (3.5).
- `bucketsOf(race)` returns the race's list. `LarvaAggregationResult.bucketsOf` uses it.
- A T/P player against Random or an unknown race still has no bucket (`n/a`, no multi record), as today.

### 3.2 Replay page: rankings in every T/P matchup

No new UI. `LarvaTerranProtossTableViewModels.bucket()` now gives TVT, TVP, PVT or PVP, so:

- the milestones table is ranked (`fromPlayerMilestones`), and its two uptime columns are ranked;
- the phase table's rated rows, third base and army supply at 8:00 are ranked;
- the Supply Management rank uses `PREVENTIVE_DEPOTS.<BUCKET>` or `PREVENTIVE_PYLONS.<BUCKET>`;

each wherever the band file has the key. A key the rule dropped (3.4) reads `n/a`, as a dropped XvZ key does today.

### 3.3 The new corpus

`benchmark-data/tools/matchup_corpus_builder.py` (S01) writes `benchmark-data/manifests/replay-corpus-tp-matchups.json`. Downloads go to `benchmark-data/raw-replays/tp-matchups/<matchup>/<role>/<sha256>.SC2Replay`, which is not committed. The tool can resume: `benchmark-data/tmp/matchup-corpus-state.json` keeps the replays seen and the last page read.

- **Listing:** matchup tags TvT 12, TvP 10, PvP 9; `coop=n`; played from 2023-01-01 to 2026-06-30 (OQ-18); oldest first in the game's play order (`order_by=play`).
- **Kept replays:** 1v1, two humans, Faster, base build from 60321 (the train-time table's first build) up to but not including 97364 (5.0.16's first base build, which already starts with 8 workers; epic 23 named 97425, a later 5.0.16 build: corrected in S01), at least 4:00 long.
- **Ladder role:** a player counts when the game is a ladder game (AMM) and the player has an MMR in a league from silver to GM (MMR-Ranges, by the toon's region). A replay is kept while one of its counted players is in a (bucket, league) below the target of **40** player-games.
- **Pro role:** the listing with `pro_only=on`; a game without MMR that is not a ladder game counts **both** players in the pro tier (OQ-19). Target: **60** player-games per bucket.
- **Duplicates:** by file hash. **Privacy:** the manifest stores names, races, region code and MMR, never a toon handle (identity key).
- `counts` prints the table per bucket and league, and the builds.

### 3.4 Bands for the new matchups

- `production_bands.py list` also lists the new manifest's player-games. Ladder players are listed with their league; pro games are listed by name, with role `pro`. The bucket comes from the race and the opponent's race, and the matchup column holds `TvT`, `TvP`, `PvT` or `PvP`.
- The dumps run over the longer list unchanged: they already take the player by name and analyze any 1v1 (4.0).
- **Band writers:**
  - `production_dump.py` and `production_band_writer.py` take the bucket from the list (or from race and matchup) instead of from the race alone.
  - `production_band_writer.RATED` gives each new bucket the windows of its race's XvZ bucket (OQ-21): TVT and TVP as TVZ, PVT and PVP as PVZ.
  - `milestone_bands.py` and `supply_bands.py` add `TVT`, `TVP`, `PVT` and `PVP` to their bucket lists. Supply: Terran buckets use `PREVENTIVE_DEPOTS`, Protoss buckets `PREVENTIVE_PYLONS`.
- **The rule** (epic 23 OQ-17): a key is written only if its league medians improve from silver to pro with at most one step that does not improve, and |ρ| with MMR ≥ 0.30. A key that fails is left out, and the page shows `n/a`. The writers print the dropped keys, and S04 lists them in F-11.
- **XvZ keys stay byte-equal.** The XvZ part of the list does not change, and each bucket is computed on its own. The band diff of S04 shows only new lines.

### 3.5 Multi page

- **Records:** `addTerranProtossPlayers` now adds the T/P players of every T/P 1v1 (F-1). With Terran or Protoss as a target, TvT, TvP and PvP games become eligible. A TvT or PvP game has two records of the tracked race, and each counts for its own player.
- **Buckets:** a T/P player has All and its three matchups, **always shown**, with `0 games` tables where there are none, as the Zerg tables (OQ-15).
- **Rankings** (hand-off: "no ranking for this version"):
  - XvZ is ranked as in 4.0.
  - TvP, TvT, PvT and PvP are **not ranked**: their rating bucket is null, so every ranking cell reads `n/a`.
  - All is ranked against XvZ only while all of its games are XvZ (then it holds the same games as XvZ, as in 4.0). Otherwise All is not ranked (OQ-14).
- **Rows by matchup pair** (OQ-16), in this order: All; Z–P (ZvP, PvZ); Z–T (ZvT, TvZ); ZvZ; T–P (TvP, PvT); TvT; PvP.
  - A row shows when a tracked player has a table for it. Each player's table sits on its pair's row, and cells without a table stay empty.
  - Zerg alone: All, ZvP, ZvT, ZvZ, unchanged.
  - Zerg and Terran: All; ZvP and an empty cell; ZvT beside TvZ; ZvZ and an empty cell; an empty cell and TvP; an empty cell and TvT.
  - Terran and Protoss: All; PvZ; TvZ; TvP beside PvT; TvT; PvP.
- **Milestone and supply tables:** a column per bucket, in the list order of 3.1.
- **Texts:** the hub tip says "Zerg, Terran and Protoss in any 1v1 matchup". The help line of a race run says that only the matchups against Zerg are ranked in this version. The dump formatter lists every bucket of the player.
- **No SQ on the multi page** (not asked; OQ-17).

### 3.6 Resource heat map

**Model** (new package `io.github.minetonight.larvasecondslostextmod.resources`):

- `ResourceBankLevel`: the eight levels. Each has an upper limit (inclusive), a color and a range text. ≤ 300 `up to 300`, gray, no fill. ≤ 600 `301 to 600`, yellow (247, 214, 64). ≤ 900 `601 to 900`, orange (245, 146, 35). ≤ 2,000 `901 to 2,000`, light red (240, 120, 110). ≤ 3,000 `2,001 to 3,000`, deep red (183, 28, 28). ≤ 5,000 `3,001 to 5,000`, purple (142, 68, 173). ≤ 10,000 `5,001 to 10,000`, blue (30, 110, 220). Above `over 10,000`, indigo (63, 33, 140). Exact RGB values: OQ-13.
- `ResourceSample`: loop, minerals and gas in the bank, minerals and gas collection rates (per game minute).
- `ResourceLaneBuilder` builds a lane per kind (resources = minerals + gas, minerals, gas) from a player's samples:
  - **window** `[loop_i, loop_{i+1})` per sample, the last one ends at its own loop (F-8: the last samples sit at the end of the game);
  - **segments:** neighboring windows of the same level merge, each segment keeping its start, end, level and highest bank;
  - pure, no AWT.
- **Tooltip:** `<b>Minerals</b> 3:12–4:05<br/>601 to 900 minerals (highest 812)`. Gas reads `gas`; the combined lane reads `minerals and gas`. The time comes from `LarvaGameClock.format`.

**Painting** (`LarvaResourceLanePainter`, like `LarvaSupplyRailPainter`):

- **Lanes:** three thin lanes, `Resources available`, `Minerals available`, `Gas available`, top to bottom. Each lane is 8 px high on a 16 px row step. The lane is the gray track (`LarvaRailStyle.paintTrack`), and each segment above 300 is a rectangle in its level's color with the dark outline (`paintBar`). Every segment, gray included, is a hotspot.
- **Labels:** in the label column, vertically centered on the lane: `Resources available (85 SQ) top 30% dia`, with the league in `LarvaFonts.bold`.
  - Without a ranking, the SQ alone: `Resources available (85 SQ)`.
  - Without an SQ: `Resources available`.
  - If the text is wider than the label column, `available` is dropped, then the ranking.
- **Place:** below the phase table and above the block's time axis, in the Zerg and the T/P blocks, with 8 px between the last lane and the axis. The phase-table gap above stays.
- **Height:** `ResourceLanePainter.heightOf(model)`, counted in `updatePreferredHeight()` and `productionSectionHeight()`. Players without samples get no lanes and no height.
- **Time scale:** the block's: the lanes use the same `loop → x` as the rails below them.

### 3.7 Spending quotient

- **`SpendingQuotient`** (pure; in `resources`): `scelight(U, I)` is Scelight's `calculateSQImpl` to the letter.
  - `of(samples, lastCmdLoop)` gives the three SQs. The samples are those with `loop < lastCmdLoop` (F-7). The integer averages are U and I of minerals + gas, of minerals, and of gas.
  - **Guards** (OQ-4): no sample gives no SQ (n/a). Gas with I = 0 (no gas mined before the last command) gives no gas SQ. U < 1 counts as 1, so `ln U` is 0 instead of −∞. For the total in a real game this guard never fires (F-7).
- **Data:** `LarvaPlayerResourceSnapshot` gains the two collection rates, read in the same `PlayerStats` pass, and `getResourceSamples(player)` turns snapshots into `ResourceSample`s. `lastCmdLoop` comes from `IUser.getLastCmdLoop()` (`repProc.getUsersByPlayerId()`), kept per player name in the report.
- **Ranking:** a new band file `larva-sq-bands.properties` with keys `sq.<BUCKET>`, `sqminerals.<BUCKET>` and `sqgas.<BUCKET>` for the nine buckets ZVP, ZVT, ZVZ, TVZ, TVP, TVT, PVZ, PVT and PVP. Higher is better. Tiers come from `LarvaBenchmarkTiers`, as in every band file.
  - `LarvaSqBenchmarkRatingFormatter.rank(kind, bucket, sq)` gives `top 30% dia`.
  - Only 1v1 games of at least 4:00 are ranked (OQ-5), the bands' own rule; other games show the SQ without a ranking.
- **Band tool:** `benchmark-data/tools/sq_bands.py` (S09).
  - Input: `LarvaSqDumpCli` over `milestone-replays.tsv` (the Zerg MMR and elite corpora, both Zergs of a ZvZ) and over `tp-replays.tsv` (XvZ and the new matchups).
  - It applies the rule (OQ-17 of epic 23) per key and writes the band file and `benchmark-data/exports/sq-bands.md`. `ant SQ_BANDS` runs the lists, the dumps and the tool.

### 3.8 Dumps and goldens

- `LarvaSqDumpCli`:
  - `--list` (band input): one CSV line per listed player with file, league, matchup, role, player, race, replay loops, `lastCmdLoop`, samples, U and I per kind, the three SQs, and **Scelight's SQ**.
  - `--replays` (golden): the same for every player of the given replays, plus the segments of each lane.
- New golden `test/golden/epic24-resources.txt` over the Zerg fixtures (`queensMoved/`), the T/P fixtures and the new TvT/TvP/PvP fixtures; `ant TEST_GOLDEN_RESOURCES`. Its check: the module's total SQ **equals Scelight's** for every player.
- `epic23-production.txt` gains the new fixtures. Its existing lines change only where a ranking now appears (TvT/TvP/PvP games), with a reviewed diff.
- The multi goldens: `epic17-multi-queensMoved.txt` (Zerg) stays byte-equal. `epic23-multi-tp.txt` and `epic23-multi-zt.txt` change by the new buckets (columns, tables, `n/a` rankings), with a reviewed diff.
- Pixel references: none change. The phase-table painter is untouched, and the lanes have their own tests.

### 3.9 Help and legends

- **Legend tips** (Zerg, Terran, Protoss): an entry for the resource lanes with the eight colors and their ranges, and one line on SQ (the formula in words, and that it is Scelight's).
- **Module help:** the lanes, SQ (with the minerals-only and gas-only variants and their own scale), the matchups ranked, and the multi page's unranked matchups.
- **Multi tip:** the new races-and-matchups sentence (3.5).
- `docs/benchmarking/statistical-analysis.md`: the new corpus and the SQ bands.

## 4. Open questions — decided by the agent

**Decision (agent, 2026-12-16, by the maintainer's order to work autonomously):** every row holds the agent's default. The maintainer reviews them after the release, and the answers go into 4.2.

| # | Question | Default (alternative) |
|---|---|---|
| OQ-1 | The hand-off's gas label says "minerals only SQ". | **Gas-only SQ.** (Alternative: the minerals SQ twice, which would make the label pointless.) |
| OQ-2 | How to compute minerals-only and gas-only SQ. | **Scelight's formula unchanged** on one resource's U and I. The values sit on their own scale, and the bands rank each kind separately. (Alternative: refit the constants per resource, e.g. so that a median gold player scores the same in all three.) |
| OQ-3 | Which samples SQ uses. | **Scelight's:** `PlayerStats` with loop < the player's last command (F-7), so the total equals Scelight's SQ. The heat map uses every sample of the player. |
| OQ-4 | Degenerate SQ. | No samples: n/a. Gas without income: n/a. U < 1 counts as 1. (Scelight shows −1 for U = 0.) |
| OQ-5 | Which games get an SQ ranking. | 1v1 games of at least 4:00 with a bucket (any race, any matchup). Shorter or team games show the SQ without a ranking. |
| OQ-6 | The SQ corpus. | Zerg: the larva and milestone corpora (ladder by MMR, elite as pro). T/P: the 4.0 T/P list plus the new corpus. Builds with 12 starting workers only. |
| OQ-7 | Limits of the combined lane. | **The same eight limits** as minerals and gas. (Alternative: double limits for the sum.) |
| OQ-8 | "Empty/gray" up to 300. | **No rectangle:** the gray track. Hover still works. (Alternative: a gray filled rectangle.) |
| OQ-9 | The time window of a color. | **One `PlayerStats` interval** (160 loops); neighbors of one color merge. (Alternative: a fixed window, e.g. 30 s, with the bank's mean or peak.) |
| OQ-10 | Lane order, height, label place. | Resources, minerals, gas; 8 px lanes on 16 px rows; labels left in the label column. |
| OQ-11 | The rank text. | `top 30% dia`, league bold (the module's form). The hand-off's "Y% rank" is read as that. |
| OQ-12 | Which blocks get the lanes. | **Every player block** on the replay page: Zerg in any game, T/P in any 1v1. |
| OQ-13 | Exact colors. | 3.6's RGB values, picked to stay apart from each other and from the rails' red and green. |
| OQ-14 | Rank of a T/P player's All on the multi page. | Against XvZ only while all of its games are XvZ; else `n/a`. |
| OQ-15 | Multi tables of a T/P player. | **All + three matchups, always** (0-game tables too), as the Zerg tables. (Alternative: only matchups with games.) |
| OQ-16 | Multi rows. | **By matchup pair** (3.5); Zerg-only pages unchanged. (Alternative: each player's own order, unaligned.) |
| OQ-17 | SQ on the multi page. | **None in 4.1** (not asked). Natural next step: pooled SQ per bucket in the milestones table. |
| OQ-18 | Builds and dates of the new corpus. | 2023-01-01 to 2026-06-30, builds 60321 to 97363 (12 starting workers; 97364, 5.0.16, starts with 8), consistent with 4.0's bands. Current ladder games (8 starting workers) are not in the bands, as in 4.0. |
| OQ-19 | Pro tier of the new matchups. | SpawningTool's pro-only games (tournaments, no MMR): both players are pro. (Alternative: a list of named pros, as epic 23's XvZ.) |
| OQ-20 | Corpus size. | 40 player-games per league and matchup (ladder), 60 per matchup (pro). The band tools merge leagues under 20, as always. |
| OQ-21 | Rated set of the new matchups. | The XvZ rated windows of the race as candidates. The rule decides per matchup; no new research of other windows. |
| OQ-22 | Identity data in the new manifest. | Names, races, region code, MMR; **no toon handles**. |
| OQ-23 | Version. | **4.1**; module name, folder and titles unchanged. |
| OQ-24 | Zerg goldens. | Byte-equal. The resource lanes and SQ are in the new golden only; the Zerg multi golden has no SQ. |

## 5. Stories

**For the agent that writes `epic24-stories.md`:** use the layout of [epic23-stories.md](epic23-stories.md): a header table; §0 with the binding decisions (0.1 and 0.2 and §4 above), the rules for every story, the fixtures and a table of measured results; §1 the story index; one section per phase with **Files**, **Do**, **Done when**. The rules for every story are epic 23's (Java 7 source; loops and `LarvaGameClock`; fixed-point supply; new logic in new packages; JUnit tests on synthetic data; one headless JVM at a time and never while Scelight runs; goldens and pixel references change only with a reviewed diff; no identity keys or private paths in committed files; no commits unless the maintainer asks; impersonal texts with correct plurals; the Pages push needs the maintainer's login; never contact the Scelight author). In this epic the agent decides in place of the maintainer and records each decision in the story and in §8.

| Story | Goal | Size | Needs |
|---|---|---|---|
| **Phase 0 — Data** | | | |
| E24-S01 | **Corpus** (3.3): `matchup_corpus_builder.py`; ladder download (TvT, TvP, PvP; silver to GM by MMR), then pro; counts into F-10. Runs in the background while the other stories go on. | M | — |
| E24-S02 | **Fixtures:** one public tournament replay per new matchup (TvT, TvP, PvP) from the pro downloads into `benchmark-data/tp-fixtures/`; `epic23-production.txt` regenerated with a reviewed diff. | S | S01, S03 |
| **Phase 1 — Matchups** | | | |
| E24-S03 | **Buckets** (3.1, 3.2): TVT, TVP, PVT, PVP; race bucket lists; `of()`; the replay page ranks the new matchups wherever keys exist; tests. | S | — |
| E24-S04 | **Bands for the new matchups** (3.4): the list, `production_dump.py`, `production_band_writer.py`, `milestone_bands.py`, `supply_bands.py`; `ant MILESTONE_BANDS`, `SUPPLY_BANDS`, `PRODUCTION_BANDS`; F-11; band diff with XvZ lines unchanged. | M | S01, S03 |
| **Phase 2 — Resources and SQ** | | | |
| E24-S05 | **Samples and SQ** (3.7): rates in the snapshot, `ResourceSample`, `SpendingQuotient` (Scelight-exact, minerals, gas, guards), `lastCmdLoop` per player in the report; tests. | S | — |
| E24-S06 | **Heat-map model** (3.6): `ResourceBankLevel`, `ResourceLaneBuilder`, tooltips; the per-player lanes in `LarvaTimelineModel`; tests. | S | S05 |
| E24-S07 | **Painter and layout** (3.6): `LarvaResourceLanePainter`; labels with SQ and ranking; both blocks; heights; hotspots; tests; screenshot. | M | S06 |
| E24-S08 | **SQ dump and golden** (3.8): `LarvaSqDumpCli`, `ant TEST_GOLDEN_RESOURCES`, `epic24-resources.txt`; total SQ = Scelight's. | S | S05, S06 |
| E24-S09 | **SQ bands** (3.7): `sq_bands.py`, `ant SQ_BANDS`, `larva-sq-bands.properties`, `LarvaSqBenchmarkRatingFormatter`; rankings in the labels; F-12. | M | S04, S07, S08 |
| **Phase 3 — Multi page** | | | |
| E24-S10 | **Games without a Zerg** (3.5): records, buckets, rating rules, pair rows, dump formatter, texts; multi goldens with reviewed diffs; Zerg golden equal. | M | S03 |
| **Phase 4 — Docs and release** | | | |
| E24-S11 | **Help, legends, release 4.1** (3.9): legend tips, module help, multi tip, statistical-analysis doc; changelog and manifest; `ant TEST`, all goldens, `BUILD_RELEASE`, local install check, `PUBLISH_RELEASE` into the Pages clone, commit there; the maintainer pushes; `SMOKE_CHECK_RELEASE` afterwards. | S | all above |

Order: S01 (background, from the start) → S03 → S05 → S06 → S07 → S08 → S10 → S02 and S04 (when the downloads are done) → S09 → S11.

## 6. Risks

| Risk | Mitigation |
|---|---|
| SpawningTool holds few games of some leagues (masters, plat) in a matchup. | Up to 200 pages per matchup and role; leagues under 20 player-games merge into a neighbor or drop (`n/a`), as for 4.0's gold ZvT. F-10 names them. |
| The download is slow (about 2 minutes per page) and may be cut. | It resumes from the state file; the other stories do not wait for it. |
| SpawningTool's ladder replays are a self-selected sample (uploaded by players and casters), unlike the 4.0 opponents' MMR corpus. | MMR from the replay itself, not the uploader's claim; the league medians and ρ are reported in F-11 before the bands are used. |
| The pro tier "both players of a pro-only game" includes weaker tournament players. | The same as 4.0's "every pro opponent" rule; the medians show it. A named-pro list is the 4.2 alternative (OQ-19). |
| The minerals and gas SQ variants use constants fitted to the total. | They are ranked against bands of their own kind, never compared with the total. 4.2 may refit (OQ-2). |
| Gas SQ is undefined or extreme in games with little gas. | n/a without gas income; U < 1 counts as 1; the bands' rule drops the key if it does not separate leagues. |
| The heat-map labels overflow the 280 px label column. | Shorter forms (3.6); a test measures the longest label in the table font. |
| The resource lanes push every block down by about 56 px. | Thin lanes; heights counted in one place; the time axis stays right above the rails. |
| The multi page gets more tables per T/P player (four instead of two). | They are the same tables; empty matchups read `0 games`, as the Zerg ones. |
| Regenerating the band files changes the XvZ keys by accident. | Each bucket is computed on its own; S04 checks that the diff only adds lines. |
| The rule drops most keys of a new matchup, so the replay page still shows many `n/a`. | F-11 lists the dropped keys and their medians for the maintainer; 4.2 can widen the corpus. |

**Rollback.** The new buckets come with their band keys, so a band file without them restores 4.0's `n/a`. The resource lanes are one painter call per block, behind a model map that may be empty. The multi page's new buckets come from `bucketsOf`, so going back to `[ALL, XvZ]` restores 4.0.

## 7. Definition of done (epic)

- In a TvT, TvP, PvT or PvP replay, the T/P section shows rankings wherever the new bands passed the rule. The other cells read `n/a`, as dropped XvZ keys do.
- Every player block of the replay page has the three resource lanes between the phase table and the time axis. The lanes show the eight colors, bordered, merged by level, with tooltips. Their labels show the SQ and its ranking, league bold.
- The total SQ equals Scelight's SQ for every player of the golden replays.
- The multi page counts TvT, TvP and PvP games for Terran and Protoss players: All and three matchups per player, the new ones unranked, aligned by matchup pair. Zerg-only pages are unchanged.
- `ant MILESTONE_BANDS`, `SUPPLY_BANDS`, `PRODUCTION_BANDS` and the new `SQ_BANDS` build all bands without hand edits; the XvZ lines are unchanged.
- `ant TEST` passes, as do `TEST_GOLDEN_MULTI`, `TEST_GOLDEN_SCENARIO`, `TEST_GOLDEN_SUPPLY`, `TEST_GOLDEN_RHYTHM`, `TEST_GOLDEN_PRODUCTION` and the new `TEST_GOLDEN_RESOURCES`. The changed goldens have reviewed diffs.
- The help, legends, multi tip and docs are updated. 4.1 is built, installed and checked locally, and published into the Pages clone and committed there. The maintainer pushes.
- The final report lists the open questions and assumptions for 4.2 (§4 and what the stories add).

## 8. Status (2026-12-16)

- **2026-12-16:** epic written. S01 started: `matchup_corpus_builder.py` written and tested on two replays; the ladder download runs in the background (TvT first).
- **2026-12-16, later:** S03, S05 to S08 and S10 done (S10 before S05 in practice: it only needed S03). S02's fixtures picked from the pro listing (the first PvP pick stayed Early for both players and was replaced by ShoWTimE vs Zoun). The S04 tools take the new buckets (`production_dump.py` reads the bucket from the matchup column; the band writer gives TVT/TVP the TVZ windows and PVT/PVP the PVZ windows and checks the rule per key); on the existing dumps their output equals the committed band files except for the new header lines (the supply file also differs in `PREVENTIVE_OVERLORDS.ZVT` pro, 750 committed against 751 from the committed tool and dump: an older drift, left alone). S09's tool, target and formatter are done; the band file waits for the corpus. The resources golden matches Scelight's SQ for all 14 players. The download runs as three parallel jobs (TvT in the main manifest, TvP and PvP in shards merged afterwards) because SpawningTool serves one replay at a time and stalls; each ladder job stops at 70 pages.

- **2026-12-16, evening:** S01 done (593 replays; F-10). On the way: base build 97364 (5.0.16) already starts with 8 workers, so the boundary moved from 97425 to 97364 and 10 downloads were left out; PvP masters and GM end at 19 player-games. S04 done (F-11): the rule of 3.4 also runs in the milestone and supply tools for the new buckets, since their first run wrote bands without a league signal. S09 done (F-12): 24 of 27 SQ keys. S11 done: help, legends, README, landing page and manifest texts, `docs/benchmarking/statistical-analysis.md`. `ant TEST` 787 OK, every golden target passes (resources golden regenerated with rankings, reviewed). Release 4.1 (build 274) built, installed and checked in Scelight (TvT, TvP and ZvP pages: lanes, SQ rankings, new-matchup rankings, `n/a` for dropped keys), published into the Pages clone and committed there (`add8f93`); the push waits for the maintainer. The open questions of §4 and the findings above go to the 4.2 review.

## 9. Must-knows (blog material)

- **SQ is Scelight's, to the letter:** samples before the player's last command, integer averages, `35 × (0.00137 × I − ln U) + 240`. The module's total SQ matches Scelight's column, so a player can compare both.
- **One `PlayerStats` sample every 160 loops** (about 7 seconds of game time), plus one at the end: the heat map's resolution.
- **SpawningTool's page ZIPs need a login now**, and its patch filter is ignored; replays come one by one, and the build is checked on the file.
- **A TvP game feeds two buckets:** TvP from the Terran's side, PvT from the Protoss's.
