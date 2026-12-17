# Epic 23 — Implementation stories

| | |
|---|---|
| **Epic** | [prompts/epic23-terran-protoss.md](epic23-terran-protoss.md) (F-*, OQ-*, sections 3.x) |
| **Maintainer's hand-off** | [prompts/epic23-prompt.md](epic23-prompt.md) |
| **Spike** | `knowhow/epic23-tp-spike/` (written by S01 and S14) |
| **Created** | 2026-12-15 |
| **Status** | In progress (S01, S02, S04, S28, S05–S12, S26, S15–S18 and S29 done 2026-12-15; S03's scenario sheet written, the replays wait for the maintainer). Open questions decided (maintainer, 2026-12-14 and 2026-12-15): epic 0.2 and §4. OQ-29, OQ-30 and OQ-32 hold their defaults until the maintainer says otherwise. |
| **Precedence** | 1. the decisions in epic 0.1, 0.2 and §4, and the spike results in 0.4 below → 2. this file → 3. the rest of the epic |

Written for the agents that implement Epic 23 and for the maintainer who reviews them. Version 4.0 analyzes the Terran or Protoss player of a TvZ or PvZ game: production uptime, townhall energy, Supply Management and milestones, with league rankings. It also reworks the hub's multi analysis section and cleans up the replay page frame for every race.

## 0. Read this first

### 0.1 Binding decisions

| Topic | Decision | Epic |
|---|---|---|
| Scope | The Terran or Protoss player of a **1v1 against Zerg** (TvZ, PvZ) gets a T/P section after the Zerg section. Other matchups and team games: none. ZvZ unchanged. | 3.1, OQ-1, OQ-2 |
| Production interval | `[birth − train loops, birth)`; the birth is a `UnitBorn` with the structure as creator and a train ability. Protoss: stretched by chrono (a boosted loop counts 1.5). Cancelled units are invisible (idle). | 3.2, 3.4 |
| States | producing; busy-other (morph, transform, add-on construction) counts as busy; flying: not available; maxed: not available; supply block: idle; idle: everything else. | 3.2, OQ-3, OQ-4, OQ-6 |
| Slots | 1, plus 1 while a finished reactor is attached. More overlap than slots is a conflict: kept and counted. | 3.2, 3.3 |
| Uptime | busy slot-loops / available slot-loops over a structure, group or phase. **Worker production** = townhall group; **army production** = all other groups, reactor slots and warp gates included. | 3.2, OQ-14 |
| Groups | Townhalls first (never collapsed, no group bar), then Barracks, Factory, Starport, or Gateways (with warp gates), Robotics Facility, Stargate. Groups start collapsed; the state lives while the page is open. | 3.2, OQ-12 |
| Group bar and text | Bar = OR of busy: green while any building is busy, red while all are idle. Text = count and add-ons, uptime, reactor slots (Terran), all-idle time. | 3.8, OQ-13 |
| Downtime look | **Red rectangles** for idle time on every production lane, townhalls and reactor lanes included, in the hatchery's 3-larva red. Maxed: empty track. Flying: hatched gray. Townhall lanes stay red after saturation. | 3.8, OQ-31, OQ-32 |
| Add-ons | Lane directly under the building, no gap. Reactor lane = second slot (producing or idle). Tech lab lane = presence only. Pairing by same-loop type changes, then by position. | 3.3, OQ-5 |
| Warp gates | A warp-in occupies one warp gate for its cooldown from the cast. Group uptime exact; the lane's warp gate is the longest-ready one in the command's selection, else of all, and the tooltip says "assigned". | 3.4, OQ-10 |
| Chrono | A window on the target from the cast; a thin stripe on the target's lane. | 3.4, OQ-11 |
| Energy | Orbital from its morph's end, nexus from `UnitDone` (starting nexus loop 0). Start 50, 0.03515625 per loop, cap 200, 50 per cast. Yellow while ≥ 50 and below 200, red at 200. Energy missed = red loops × 0.03515625. | 3.5, OQ-7, OQ-8 |
| Caster rule | What S01 measures on MULE births; else most energy, then the lower tag. | 3.5, OQ-9 |
| Supply Management | Epic 21's rail, zones, causes and rank with depots, pylons, townhalls (+15) and supply drops; lane `Depots` / `Pylons`; bands `PREVENTIVE_DEPOTS.TVZ`, `PREVENTIVE_PYLONS.PVZ`. | 3.6, OQ-24 |
| Phases and milestones | Zerg worker thresholds (36, 66, 89); the seven milestones with race labels (`44 SCVs`, `44 probes`). | 3.7, OQ-15, OQ-16 |
| Milestones columns | Two uptime columns close the T/P milestones table, higher is better: **`CC uptime [%]`** (`Nexus uptime [%]`) from 0:00 to 6:00, and **`Army uptime [%]`** over the whole game. They show in any case; only their rankings wait for bands. | 3.7, OQ-28 |
| Phase table | `Phase span`, `Worker production [%]`, `Army production [%]`, `Reactor slots [%]` (T), `Group all-idle [%]`, `Production capacity [%]`, `Energy missed [energy / CC / min]` (P: `[energy / Nexus / min]`; was `th` until 2026-12-16), `MULE wait [s]` (T), `Chrono wait [s]` (P), `Chrono efficiency [%]` (P). Picks only if confirmed; ranking rows only for the rated set. | 3.8 |
| Picks | P1 CC/Nexus uptime until 6:00, P2 chrono efficiency, P3 MULE wait, P4 group all-idle, P5 production capacity (two-sided). **A hypothesis:** S14 compares them with the unpicked candidates; the maintainer confirms or swaps. | 3.11, OQ-26 |
| Rated set | League medians improve from silver to pro with at most one non-improving step, and \|ρ\| with MMR ≥ 0.30. | 3.10, OQ-17 |
| Corpus | Ladder: T/P opponents in the ZvT/ZvP ladder replays, in the league of their own MMR. Pro tier: every pro opponent in the elite corpus plus downloads of the named pros. **Only builds with 12 starting workers** (no 5.0.16) and builds the train-time table covers. | 3.10, OQ-18, OQ-23 |
| Bands | Milestones in `larva-milestone-bands.properties` (`.TVZ`, `.PVZ`); supply in `larva-supply-bands.properties`; production, energy, picks and the two milestones columns in a new `larva-production-bands.properties`, keys `<metric>.<bucket>.<window>`, windows `EARLY` … `END`, `TO6MIN`, `GAME`. | 3.10 |
| Hub | "Open Replay..." and "Analyze Latest Replay" stay. A collapsible section (collapsed at start): race checkboxes (at most two, Zerg by default, never none), filter radios Ladder (default) / Customs / Mixed, the button. Not persisted. | 3.9, OQ-21, OQ-22 |
| Tracked players | Two races checked: the second is the top player of the other race (≥ 3 games). One race checked: the second is of the **same race** (≥ 3 games and 20%). | 3.9, OQ-19, OQ-20 |
| Multi page | Per T/P player an **All** and an **XvZ** table, pooled. Beside a Zerg player they sit on the rows of the Zerg's All and ZvX tables (TvZ beside ZvT, PvZ beside ZvP); without one: All, then XvZ. | 3.9, OQ-25 |
| Page frame (all races) | No details pane. A one-line header `Players: … · Map: … · Winners: … · Length: … · Played: …` replaces "Replay ready:". A "?" legend tip left of "Larva pressure timeline". The painted subtitle, mode label and legend lines go into the tip. | 3.14, OQ-29, OQ-30 |
| Version | 4.0; names unchanged. | OQ-27 |

### 0.2 Rules for every story

- Java 7 source level: no lambdas, no streams, no Java 8 API (the compiler does not catch API calls).
- Compute in loops; show times and rates only through `LarvaGameClock` (`knowhow/time-management.md`). New constants through `LarvaGameClock.secondsToLoops`; balance-data seconds through `LarvaGameClock.LOOPS_PER_GAME_DATA_SECOND`. `LarvaTimeBasisGuardTest` stays green; do not divide by 22.4 or 16 anywhere else.
- Supply values stay fixed point (×4096) in the model; display through `supply/SupplyUnits.format`.
- New logic in new packages `io.github.minetonight.larvasecondslostextmod.production` and `.energy` (and `supply/` for providers). `LarvaReplayAnalyzer`, `LarvaAnalysisReport`, `LarvaTimelineModelBuilder` and `LarvaTimelinePreviewComp` only call into them.
- JUnit tests on synthetic events in `test/io/github/minetonight/larvasecondslostextmod/production/`, `energy/` and `supply/` (`ant TEST`). Replays only in goldens and CLIs.
- **Zerg stays equal:** `ant TEST_GOLDEN_MULTI`, `TEST_GOLDEN_SCENARIO`, `TEST_GOLDEN_SUPPLY` and `TEST_GOLDEN_RHYTHM` keep their Zerg lines byte-equal in every story; the supply and multi goldens may only gain T/P lines (S11, S23). The pixel references change only in S28 (frame) and S18 (new T/P references), each with a diff the maintainer has seen.
- Every story names the goldens and pixel references it may change; goldens and pixel references change only with a reviewed diff.
- Module texts (labels, tooltips, help) are impersonal ("the player", never "you"), with correct plurals (`1 MULE`, `2 MULEs`).
- Never run a headless tool while Scelight is running; one headless JVM at a time (`knowhow/running-scelight.md`). Stopping Scelight with SIGTERM to test or deploy is allowed.
- Never write a player's identity keys (region-S2-realm-id) or the maintainer's private replay paths into a committed file. Corpus lists go to `benchmark-data/tmp/`; downloads to `benchmark-data/raw-replays/` (not committed).
- Nothing is committed by an agent unless the maintainer asks (`/commit`). The Pages push needs the maintainer's login (`RELEASING.md`).
- Never contact the Scelight author.
- A story that finds a binding decision wrong stops and brings the numbers to the maintainer.

### 0.3 Fixtures

- **TvZ** (epic F-8):
  - `benchmark-data/queensMoved/2026-07-03- - (Z)Scorpion VS (T)fificent.SC2Replay`: 5.0.16, 8 starting workers, Terran 8/13 at the start.
  - `benchmark-data/injectsQueued/2026-07-03 - (T)CookieMan VS (Z)Scorpion.SC2Replay`.
- **PvZ** (S03 and S13): one of the maintainer's own ZvP ladder games and one public PvZ tournament replay from the elite corpus, copied to `benchmark-data/tp-fixtures/`. No other ladder player's replay is committed.
- **Scenarios** (S03): `benchmark-data/tp-scenarios/*.SC2Replay` with `ground-truth.txt`, played against the AI.
- **Corpus lists:** `benchmark-data/tmp/tp-replays.tsv` (S02; T/P player-games, ladder and pro) next to the existing `bands-replays.tsv` and `milestone-replays.tsv`.
- **Zerg fixtures** stay as they are: `queens-scenarios/`, the goldens in `test/golden/`, the pixel references `test/resources/phase-table-wide.png` and `phase-table-narrow.png`.

### 0.4 Spike results (filled by S01 and S14, read by every later story)

S01 and S14 write the measured values here and in the epic (§2 F-10 onward, §4). Until then the defaults hold. A default changes only on the evidence its epic row names; the numbers go to the maintainer first.

| Setting | Default | After S01 / S14 |
|---|---|---|
| Creator tag and ability on trained units' `UnitBorn` | present (F-2) | **Present** on every trained unit (F-10). |
| Train ability names | `BarracksTrain`, `FactoryTrain`, `StarportTrain`, `CommandCenterTrain`, `NexusTrain*`, `GatewayTrain`, `RoboticsFacilityTrain`, `StargateTrain` | As the default; `NexusTrain` and `NexusTrainMothership`. `CommandCenterTrain` also on orbitals and fortresses (F-10). |
| Not production | MULEs, interceptors, auto-turrets, phase shifts, other spawns | As the default, plus `DisruptorPhased`, hallucinations, changelings and the 16 beacons per player at loop 0 (F-10). Only the train abilities above are production. |
| Morph type change (CC → OC/PF, Gateway ↔ WarpGate) | the loop is measured; busy-other from command to change or change to end | **At the end:** busy-other `[change − 560, change)` for an orbital, `[change − 800, change)` for a fortress, `[change − 160, change)` for Gateway ↔ WarpGate. Gateways transform without a command, about 160 loops after Warp Gate research (F-11). |
| Add-on pairing on lift and landing | same loop as the building's type change | **Within 1 loop:** detach 1 loop after the lift, attach 0 or 1 loop after the landing; then by position (F-12). |
| MULE creator; caster rule (OQ-9) | most energy, then the lower tag | **MULE creator, with a fallback:** every MULE names an orbital; the module keeps it when it can afford the MULE, else the caster rule (3.8% of MULEs, F-19). Scans and supply drops: most energy, then the lower tag (F-13). |
| Townhall ability ids per build; cost | `CalldownMULE`, `ScannerSweep`, `SupplyDrop`, chrono id per build; 50 each | Terran names stable. **Protoss by raw `abilLink`**, not by Scelight's name (it shifts): chrono 706/714/716/717/722/723, recall 717/723/724, Battery Overcharge 698, Energy Recharge 732, per build range in F-13. 50 each. |
| Start energy | 50 (orbital at morph end, nexus at `UnitDone`, starting nexus at loop 0) | **Holds** (first MULE 2 loops after the morph, first chrono at loop 12). |
| Chrono | 20 s game clock at +50% (a loop counts 1.5); a second chrono on a boosted target: measured | **Holds:** 448 loops from the command, probes 181 loops apart. A second chrono on a boosted target: not measured yet; the window restarts (S08 counts it). |
| Warp-in | cast-to-`UnitInit` offset and cooldown per unit and build: measured | **Offset 0** (`UnitInit` in the command's loop). Cooldowns from the balance data (not measurable per gate). A warp-in killed while warping in frees its warp gate at its death; without a ready warp gate in the selection, the longest-ready of all (F-20). |
| Supply drop and scan in the tracker | no trace | **No trace;** a supply drop is +8 in `foodMade` about 60 loops after the cast. The ledger takes drops from S06's casts. |
| Depot and pylon build loops | measured (`UnitInit` → `UnitDone`) | Depot **480**, pylon **400**. |
| T/P cap ledger against `foodMade` | equal on every sample | **99.1%** with supply drops from the commands; the rest are drop commands that were not cast (S06 filters them). |
| MULEs in `workersActiveCount`; phase reach of T/P players | not counted; measured | MULEs **not counted**. Mid 48–98%, Late 8–78%, **End 0–7%** per league (F-16). |
| Games whose game events stop early | measured share; left out of the energy bands | **0.8%** (9 of 1,077 end more than 60 s before the replay end; S06, F-19). |
| Builds covered by the train-time table (OQ-23) | 5.0.0 to 5.0.15 | Spacing = balance-data time − 1 loop; observer and void ray change within 5.0.x (F-14). Table: 4.0 to 5.0.15 where measured. |
| Production conflicts per game | near 0 | **0.1 per game:** 85 interval conflicts in 26 games (0.06% of intervals), 21 warp conflicts in 18 games (0.07% of warp-ins); highest build 0.31 per game (F-23). |
| Rated set (metric × phase, OQ-14, OQ-17) | none until measured | **Provisional (S14, F-24):** worker production Early, Mid; army production Early, Mid, Late (T) / Early, Late (P); reactor slots Early, Mid; MULE wait / chrono wait Early, Mid, Late; capacity distance from the pro median Early, Mid; `TO6MIN` (P1) and `GAME` (army uptime). Not ranked: energy missed, chrono efficiency, group all-idle, the capacity ratio. |
| Picks confirmed (OQ-26) | none until the maintainer decides on S14's comparison | **Recommended, provisional:** keep P1, P3, P5; P2 → chrono wait; P4 without a ranking. Waiting for the maintainer. |
| P1 pause length | 2 s (45 loops); 1 and 5 s tried | **2 s, unranked:** no length separates the leagues (ρ −0.35 to +0.17, F-24); the pauses stay in the text and tooltip. |
| P1 window end | 6:00 | **6:00:** 7:00 is not better (ρ +0.61 / +0.55 against +0.60 / +0.55, F-24). |
| P2 research included | yes; with and without compared | **Yes;** neither variant separates the leagues (F-24), so P2 is shown unranked. |
| P3 wait variant | any cast ends a wait; MULE-only compared | **Any cast:** rated in Early, Mid and Late; MULE only fails in Late (F-24). |
| P5 target; townhalls included | 100% or the pro median; townhalls included, army-only compared | **The pro median, townhalls included:** rated in Early and Mid; 100% only in Mid (F-24). |
| `PlayerStats` collection-rate time unit | measured, converted through `LarvaGameClock` | **Per game clock minute** (1,344 loops; 1:00–4:00 integral within 1% of what the player got, F-21). |

## 1. Story index

| Story | Title | Size | Needs | Status |
|---|---|---|---|---|
| S01 | Spike: replay facts | M | — | Done 2026-12-15 |
| S02 | Corpus lists and pro tier | M | — | Done 2026-12-15 (pro downloads open) |
| S03 | Scenario replays and the PvZ fixture (maintainer) | S | — | Scenario sheet written 2026-12-15; the replays, ground truth and fixtures wait for the maintainer |
| S04 | Race-aware pipeline | M | — | Done 2026-12-15 |
| S28 | Replay page header and legend (all races) | M | — | Done 2026-12-15; pixel diff and live screenshot for the maintainer |
| S05 | Structure lives and add-ons | M | S01, S04 | Done 2026-12-15 |
| S06 | Townhall energy | M | S01, S05 | Done 2026-12-15 (queens stay on `QueenEnergyTimeline`) |
| S07 | Train-time table | M | S01, S05 | Done 2026-12-15 (corrected by S08's corpus run, F-20) |
| S08 | Production intervals and slots | M | S06, S07 | Done 2026-12-15 |
| S09 | Warp gates | S | S06, S07 | Done 2026-12-15 (killed warp-ins free the gate, F-20) |
| S10 | Uptime, groups, analyzer | M | S08, S09 | Done 2026-12-15 (maxed from the samples until S11) |
| S26 | Skill metrics (the picks and the candidates) | M | S06, S07, S10 | Done 2026-12-15 (costs, research times and the rate unit measured, F-21) |
| S11 | Supply Management for T/P | M | S04, S05 | Done 2026-12-15 |
| S12 | Phases and milestones for T/P | S | S04 | Done 2026-12-15 |
| S13 | Dump CLI, golden, corpus check | M | S10, S11, S12, S26 | Done 2026-12-15 (the maintainer reviews the golden; the scenario check waits for S03) |
| S14 | Ranking research and the picks comparison | M | S02, S13 | Done 2026-12-15 (recommendation provisional: the maintainer confirms the picks and the rated set) |
| S15 | T/P section layout and accordion | M | S10, S28 | Done 2026-12-15 |
| S16 | Townhall lanes | M | S06, S15, S26 | Done 2026-12-15 (the maintainer has the OQ-32 screenshot) |
| S17 | Production groups | M | S15 | Done 2026-12-15 |
| S18 | T/P tables and the supply rail | S | S11, S12, S14, S15 | Done 2026-12-15 (value rows; ranking rows with S20) |
| S19 | Bands | M | S14 | Done 2026-12-15 (the rated set is provisional, as S14) |
| S20 | Rating formatters and ranking rows | S | S18, S19 | Done 2026-12-15 (the maintainer reviews the T/P pixel references) |
| S21 | Hub rework | S | — | Done 2026-12-15 |
| S22 | Eligibility, tracked players, multi CLI | M | S04, S21 | Done 2026-12-15 |
| S23 | Multi page for T/P players | M | S19, S22 | Done 2026-12-15 (the maintainer reviews the two new goldens; the Zerg + Protoss screenshot is in `knowhow/epic23-screenshots/`) |
| S24 | Help, knowhow, release 4.0 | S | all above | Docs done 2026-12-15; release 4.0 waits for the maintainer's OK |
| S25 | Optional: blog post | S | S14 | |
| S27 | Optional: research lanes | M | S10 | |
| S29 | Production rails at the hatchery rail's size (maintainer feedback) | M | S17 | Done 2026-12-15 |

Order: S01 + S02 + S04 (S03 by the maintainer before S13) → S28 → S05 → S06 → S07 → S08 → S09 → S10 → S26 → S11 + S12 → S13 → S14 (the maintainer confirms the picks) → S15 → S16 → S17 → S18 → S19 → S20 → S21 → S22 → S23 → S24. S21 and S28 need nothing and may run earlier; S21 must come before S22, and S28 before S15.

## 2. Phase 0 — Facts and data

### E23-S01 — Spike: replay facts

**Files:** `knowhow/epic23-tp-spike/TpReplayProbe.java.txt` (throwaway `main`, compiled with the module's `bin` into a scratch folder and run with Java 8, as `RhythmProbe` in Epic 22), `knowhow/epic23-tp-spike/tp_probe_summary.py.txt` (standard library only); probe output in `benchmark-data/tmp/epic23-tp-probe.tsv` (not committed); findings into the epic (§2 F-10 onward, §4 outcome per OQ, §8), into 0.4 above and into a Terran and Protoss section of `knowhow/replay-tracker-facts.md`.

**Do:**

- Sample about 30 replays from the corpus lists: 10 TvZ and 10 PvZ ladder games across the leagues and builds (some 4.x, most 5.0.x), 5 TvZ and 5 PvZ pro games, plus the two TvZ fixtures. Note the build of each.
- **Births:** for every `UnitBorn` of the T/P player, the creator tag, creator ability and unit type. List every train ability name, the unit types born without a creator, and the spawns that are not production.
- **Warp-ins:** `UnitInit` of warped units; the loops from the `WarpGateTrain` command to `UnitInit` and to `UnitDone`.
- **Type changes:** the loop of CC → Orbital Command and CC → Planetary Fortress relative to the command and to the morph's end; Gateway ↔ WarpGate; `X` ↔ `XFlying`. For each lift and landing, whether the add-on's type changes (`BarracksReactor` ↔ `Reactor`) in the same loop.
- **Townhall abilities:** the ability ids per build of MULE, scan, supply drop, chrono, Strategic Recall and Battery Overcharge (`ICmdEvent.getCommand().getAbilId()`); energy costs from the balance data.
- **MULE creator and caster rule (OQ-9):** whether a MULE's `UnitBorn` names its orbital. For MULE commands with two or more orbitals selected, compare the born MULE's creator with "closest to the target" and "most energy" (energy from a first, simple model).
- **Scans and supply drops:** any tracker trace (a unit born, a type change).
- **Chrono:** duration, speed and renewal, from probe births inside and outside boosted windows.
- **Supply:** the T/P cap ledger (first sample's `foodMade`, providers at `UnitDone` and `UnitDied`) against every sample's `foodMade`; depot and pylon build loops.
- **Phases:** whether `workersActiveCount` includes MULEs; how often T/P players reach Mid, Late and End per league.
- **Train times:** for back-to-back births from one building (no gap above a few loops), the spacing per unit and build, against the balance data's `getCostTime()`.
- **Decoding stops:** the last game-event loop against the replay length; the share of games that stop early.
- **Start energy** of orbitals and nexuses, from the first casts.

**Done when:** the epic has F-10 onward with the measured tables; every OQ the spike measures (OQ-9, OQ-15, OQ-23 and the *spike* items of 3.2 to 3.6) has its outcome in epic §4; 0.4 is filled; `replay-tracker-facts.md` has the T/P section; probe and script are saved as `.txt`; if a default changed, the maintainer has seen the numbers and said OK.

### E23-S02 — Corpus lists and pro tier

**Files:** `benchmark-data/tools/production_bands.py` (new; this story writes only its `list` subcommand, S14 and S19 add the rest), reusing `opponent_lines` from `benchmark-data/tools/milestone_bands.py` and `portable_paths.py`; `benchmark-data/tools/internet_replay_source_tool.py` (downloads); `benchmark-data/manifests/replay-corpus-elite-7000-full.json` (download records); output `benchmark-data/tmp/tp-replays.tsv`; counts into the epic (§2, a new F-number).

**Do:**

- `production_bands.py list` writes one line per T/P player-game: replay path, player name, race, bucket (`TVZ` or `PVZ`), league from the player's own MMR (MMR-Ranges season 69, by region) or `pro`, build, role (`ladder` or `pro`).
  - **Ladder:** the opponents in the ZvT and ZvP ladder replays of `bands-replays.tsv`.
  - **Pro tier** (OQ-18): every Terran or Protoss opponent of Serral and Reynor in the elite corpus, plus the downloads. Off-race games (a Zerg pro playing Protoss) are left out.
  - **Builds:** only builds with 12 starting workers; nothing from 5.0.16 on. Builds outside the train-time table are marked, and S19 skips them.
- **Downloads** (SpawningTool): about 20 games per named pro where available, Stats, MaxPax and ByuN first, then Clem, Maru, herO and ShoWTimE; TvZ or PvZ only; 12-worker builds only; no duplicate of a corpus replay (same file hash). Files go to `benchmark-data/raw-replays/`; the elite manifest records each with the pro's name.
- Report counts per bucket × league and per build.

**Done when:** `tp-replays.tsv` exists and `list` regenerates it without hand edits; the counts table is in the epic; leagues under 20 games are named (S19 drops them); the downloads are recorded; no identity key in a committed file.

### E23-S03 — Scenario replays and the PvZ fixture (maintainer)

**Files:** `benchmark-data/tp-scenarios/README.md` (written by an agent: the steps per scenario), `benchmark-data/tp-scenarios/*.SC2Replay` and `ground-truth.txt` (the maintainer); `benchmark-data/tp-fixtures/` (the maintainer's ZvP ladder game and one public PvZ tournament replay chosen with S13).

**Do:**

- An agent writes the scenario steps from epic 3.13, each with the in-game actions in order and what to note (game clock times, which building, which target):
  - **Terran:** a barracks lifts off its reactor and a factory lands on it; a reactor killed under a living barracks; a barracks killed with its tech lab; CC → OC and CC → PF; a lifted orbital; a MULE with three orbitals selected, aimed once at the main's and once at the third's minerals; a scan; a supply drop.
  - **Protoss:** chrono on a nexus, a gateway, a warp gate and an idle gateway; warp-ins with four warp gates selected; a gateway → warp gate transform; a recall.
- The maintainer plays them against the AI and writes `ground-truth.txt` in the format of `queens-scenarios/ground-truth.txt`.

**Done when:** the replays and the ground truth are in place before S13 starts.

**Agent part done (2026-12-15):** `benchmark-data/tp-scenarios/README.md` lists the steps (T1–T10, P1–P8). Beyond 3.13, it adds supply steps that check S11's assumptions against real play: a block ended by a supply drop (T8), units queued at the cap (T9), a depot killed with a drop on it (T10), and a block ended by a pylon, a cancelled pylon and a far pylon lost (P6–P8). Waiting for the maintainer: the two replays, `ground-truth.txt` and the PvZ fixtures.

## 3. Phase 1 — Race-aware pipeline and page frame

### E23-S04 — Race-aware pipeline

**Files:** `LarvaRace.java` (new: `ZERG`, `TERRAN`, `PROTOSS`, `OTHER`, from Scelight's race), `LarvaAnalysisReport` (`getRaceByPlayerName()`), `ReplaySummaryService` (matchups of T/P players), `LarvaMatchupBucket` (`TVZ`, `PVZ`; a `ZERG_BUCKETS` list), `LarvaGameKinds.matchupOf`, `LarvaReplayAnalyzer` (dispatch by race: the Zerg path unchanged, an empty T/P hook that S06, S10 and S11 fill), `LarvaAggregationGameRecord` (players by race; `getZergPlayers()` keeps its meaning), `LarvaAggregationRecordBuilder`; tests `LarvaGameKindsTest` (new), `LarvaAggregationRecordBuilderTest`, `LarvaTimelineModelBuilderOverviewTest`.

**Do:**

- A race per player in the report, the summaries and the aggregation records.
- `TVZ` and `PVZ` buckets. Every loop over `LarvaMatchupBucket.values()` that builds Zerg tables or band keys uses `ZERG_BUCKETS` instead, so no Zerg table gains a row.
- A pure refactor: no T/P output yet.

**Done when:** `ant TEST` passes; `TEST_GOLDEN_MULTI`, `TEST_GOLDEN_SCENARIO`, `TEST_GOLDEN_SUPPLY` and `TEST_GOLDEN_RHYTHM` pass unchanged; the pixel references are unchanged; tests cover the race of each player in a ZvT, the matchup `TVZ` seen from the Terran, and a ZvZ unchanged.

### E23-S28 — Replay page header and legend (all races)

**Files:** `LarvaReplayPageComp` (drop the `JSplitPane`, `detailsArea`, `buildSummaryText` and its section builders; a header label; a title row), `LarvaReplayHeaderText.java` (new, pure: from `ReplaySummary` to the header line), `help/larva-timeline-legend.html` (new), `LarvaSecondsLostModule` (load the legend as `guiFactory.newRHtml( "Legend", requireResource( "help/larva-timeline-legend.html" ) )`, as `multiTipContent`), `LarvaTimelineModelBuilder` (`SUBTITLE`, `MODE_LABEL` removed), `LarvaTimelinePreviewComp` (no painted title, subtitle, mode label or axis legend lines; heights adjusted), `LarvaDevReplayCommands` (`page-text`), `knowhow/plan-for-apm-categories.md` (note); tests `LarvaReplayHeaderTextTest`, `LarvaTimelineLegendTest` (new), `LarvaTimelineModelBuilderOverviewTest`, `LarvaPhaseTablePixelParityTest`.

**Do:**

- **Header line** in place of `statusLabel`'s "Replay ready: <file>", same place, larva icon left and help icon right as now: `Players: … · Map: … · Winners: … · Length: … · Played: …` (OQ-30), values from `ReplaySummary` (`getPlayers()`, `getMapTitle()`, `getWinners()`, `getLength()`, `getReplayEndTime()`), as the old overview showed them. Wraps on narrow pages (HTML label).
  - Before a replay: today's text. Busy: `Analyzing <file>...`. Error: `Replay could not be analyzed: <reason>`, a long reason cut with the full text in the tooltip (the pane was its only place).
- **Title row:** a Swing row above the painted timeline: the "?" tip icon (`guiFactory.newTipIcon( legendContent ).asLabel()`), then the label "Larva pressure timeline". The timeline stops painting the title.
- **Legend**, rewritten from the current module, impersonal: the phase table and the silver-to-pro ranking rows; red 3-larva bars; the green inject lane and the dark red missed-inject lane; black ticks per 240 loops of missed larva and per 641 loops of missed injects, shown as 10.7 s and 28.6 s; gray larva-count labels; the Supply Management rail and the Overlords lane; the Larva spent lane; hovering for details.
- **Painted legend lines** (OQ-29): the subtitle, the mode label (with its literal `LARVA_PERIOD-second`) and the three lines under the time axis are no longer painted.
- `page-text` prints the header line and the legend's text instead of the status and details.
- A note in `plan-for-apm-categories.md`: its "Unknown abilities" log needs a place other than `detailsArea`.

**Done when:**
- `LarvaReplayHeaderTextTest` covers two players, a winner, no winner, a long line.
- `LarvaTimelineLegendTest` reads the resource and checks that its tick thresholds equal `LarvaGameClock`'s formatting of `LARVA_SPAWN_LOOPS` and `INJECT_CYCLE_LOOPS`, so they cannot drift again.
- `ant TEST` passes; the Zerg text goldens are unchanged.
- If the phase table moved, the pixel references are regenerated with `-Dlarva.parity.writeDir=<dir>` and the maintainer has seen old and new.
- A before/after screenshot of a ZvT page (dev command `page-snapshot`) is shown to the maintainer.

## 4. Phase 2 — Structures and energy

### E23-S05 — Structure lives and add-ons

**Files:** `production/ProductionStructureType.java` (type name → race, group, flying variant, townhall or production; the table of epic 3.2), `production/StructureEventCollector.java`, `production/StructureLife.java`, `production/StructureSpan.java` (a typed loop span: `MORPHING`, `TRANSFORMING`, `BUILDING_ADDON`, `FLYING`), `production/PlayerStructures.java`, `production/AddonAttachment.java`, `production/AddonAttachmentResolver.java`; tests `StructureEventCollectorTest`, `PlayerStructuresTest`, `AddonAttachmentResolverTest`.

**Do:**

- One pass over the tracker events for the T/P player, as `supply/SupplyEventCollector`: `UnitInit`, `UnitDone`, `UnitDied`, `UnitTypeChange`, `UnitBorn` with creator; a tag → type map that handles recycled tag indexes.
- **Lives:** from `UnitDone` (loop 0 for the starting townhall) to `UnitDied`, the player's leave or the replay end. A structure that never finished has no life.
- **Spans** from S01's type-change facts: morphs, transforms, add-on construction (busy-other), flying (not available). Positions from `UnitInit` and landings.
- **Add-ons** (3.3): attachment intervals per add-on and building, paired by same-loop type changes, then by position, then by position only. An add-on death ends its interval; a lift or the building's death ends it; a landing on a detached add-on starts a new one.

**Done when:** tests cover the starting CC at loop 0, CC → OC busy span, a lift and a landing, an add-on built and finished, an add-on moved to another building in one loop, two lifts in one loop (paired by position), a reactor killed under a living barracks, a barracks killed with its tech lab, Gateway → WarpGate, a recycled tag, an unfinished structure (no life); `ant TEST` passes.

### E23-S06 — Townhall energy

**Files:** `energy/EnergyTimeline.java` (generalized from `queens/QueenEnergyTimeline`: start loop, start energy, regeneration per loop, cap, spends, conflicts), `energy/TownhallCast.java`, `energy/TownhallCastCollector.java`, `energy/CasterRule.java`, `energy/TownhallEnergyStats.java`, `energy/PlayerEnergyAnalysis.java`, `energy/EnergyAnalyzer.java`; `LarvaAnalysisReport` (`getEnergyAnalysisByPlayerName()`, a delegating constructor with an empty map for existing callers), `LarvaReplayAnalyzer` (calls it for T/P players); tests `EnergyTimelineTest`, `TownhallCastCollectorTest`, `CasterRuleTest`, `TownhallEnergyStatsTest`.

**Do:**

- Energy townhalls, model and casts as epic 3.5: MULEs from their `UnitBorn` (creator exact when S01 found one), other casts from commands through `queens/ReplayCommandStream` (queued ones included), a caster among the selected townhalls of that type that can afford it, by the rule in 0.4. A command no candidate can afford is not a cast; it is counted.
- Chrono casts keep their exact target tag for S08.
- **Per townhall:** yellow and red intervals, energy missed (red loops × 0.03515625), casts per ability, energy spent and left, yellow time, the energy wait (mean loops from reaching 50, or from a cast that left 50 or more, to the next cast). Per phase as well.
- **After the last decoded game event:** zones stop; `castsKnownUntilLoop` is set; the player-game is flagged for the energy bands.
- The queens move onto `EnergyTimeline` only if every Zerg golden stays equal; otherwise they keep `QueenEnergyTimeline`.

**Done when:** tests cover 50 → 200 in 4,267 loops (3 × 1,422.2, rounding as `QueenEnergy` does), a cast at exactly 50, an unaffordable command (counted, no cast), two orbitals selected with an exact MULE creator and without one (most energy, then the lower tag), red time → energy missed, a wait from reaching 50, a wait from a cast that left 50, decoding stopping mid-game; `ant TEST` passes; the Zerg goldens are unchanged.

## 5. Phase 3 — Production

### E23-S07 — Train-time table

**Files:** `production/TrainTimeTable.java`, `src/io/github/minetonight/larvasecondslostextmod/larva-train-times.properties` (unit × build range → train loops, minerals, gas; warp gate cooldown loops; Protoss research loops per upgrade; chrono duration and factor; morph, transform and add-on loops), `LarvaTrainTimeTableCli.java` (dev only: writes the table from Scelight's balance data with S01's measured overrides, and `--check` compares the packaged table against the balance data; needs the Scelight folder, as `REQUIRE_SCELIGHT_FOLDER`), `knowhow/epic23-tp-spike/train-time-overrides.txt` (S01's measured differences, with evidence); test `TrainTimeTableTest`.

**Do:**

- Build ranges as the balance data's version ranges, split where S01 measured a change within 5.0.x.
- Times convert through `LarvaGameClock.LOOPS_PER_GAME_DATA_SECOND`.
- Lookup by unit and base build; a missing unit or uncovered build returns "unknown", and the analysis counts it (no guessing).
- Unit costs serve P5; research loops serve P2.

**Done when:** tests cover a lookup in each build range, a range edge, an unknown unit, an uncovered build, reading the packaged file; `LarvaTrainTimeTableCli --check` lists no difference that is not in the overrides file; `ant TEST` passes.

### E23-S08 — Production intervals and slots

**Files:** `production/ProductionInterval.java` (unit, structure tag, slot, start, end, chrono loops), `production/ChronoWindows.java` (from S06's casts per target), `production/ProductionIntervalBuilder.java`, `production/SlotAssigner.java`; tests `ProductionIntervalBuilderTest`, `SlotAssignerTest`.

**Do:**

- Births with a structure creator and a train ability → intervals `[birth − train loops, birth)`; under chrono, walk back from the birth where a boosted loop counts 1.5 (0.4).
- Slots: main, plus the reactor slot while S05's attachment holds. An interval takes the main slot first. More overlap than slots: a conflict, kept, counted per structure and build.
- Not production: the list in 0.4.

**Done when:** tests cover a marine (plain), two marines at once on a reactored barracks, a third overlapping one (conflict), a probe under chrono for part of its time, a reactor attached halfway through an interval, a birth with an unknown train time (counted); `ant TEST` passes.

### E23-S09 — Warp gates

**Files:** `production/WarpGateModel.java`, `production/WarpGateCooldown.java`; test `WarpGateModelTest`.

**Do:**

- Warp-in `UnitInit` → cast loop (S01's offset) → one cooldown on one warp gate; chrono on a warp gate shortens its cooldown as in S08.
- Assignment (OQ-10): the longest-ready warp gate in the selection of that loop's `WarpGateTrain` command (`ReplayCommandStream`); without a command, the longest-ready of all; flagged "assigned".
- Group uptime = Σ cooldown loops / Σ available warp gate loops, independent of the assignment.

**Done when:** tests cover four warp gates and four warp-ins (one each), five warp-ins on four gates (a conflict), no command found (all gates), a chrono-shortened cooldown, a gateway transformed halfway; `ant TEST` passes.

### E23-S10 — Uptime, groups, analyzer

**Files:** `production/StructureTimeline.java` (per structure and slot: spans of `PRODUCING`, `BUSY_OTHER`, `IDLE`, `FLYING`, `NOT_AVAILABLE`), `production/GroupTimeline.java` (OR bar, all-idle spans), `production/MaxedIntervals.java` (from the `PlayerStats` samples with `SupplyUnits.isMaxed`, the rule of the supply analysis), `production/ProductionUptimeCalculator.java`, `production/PhaseUptime.java`, `production/PlayerProductionAnalysis.java`, `production/ProductionAnalyzer.java`; `LarvaAnalysisReport` (`getProductionAnalysisByPlayerName()`), `LarvaReplayAnalyzer`; tests `ProductionUptimeCalculatorTest`, `GroupTimelineTest`, `ProductionAnalyzerTest`.

**Do:**

- States as 0.1. Uptime per structure, reactor slot, group and phase (a building-loop belongs to the player's phase at that loop).
- Worker production = townhall group; army production = all other groups; reactor slots separately for the phase table.
- Group bar = union of busy; all-idle = available time of the group with no building busy (a loop is available when at least one building is).

**Done when:** tests cover a barracks idle during a supply block (idle) and during maxed time (not available), a flying barracks, an orbital morph (busy), a group with two buildings where one idles (bar on, no all-idle), both idle (all-idle), a phase border inside an interval; `ant TEST` passes; the Zerg goldens are unchanged.

### E23-S26 — Skill metrics (the picks and the candidates)

**Files:** `production/ResearchIntervals.java`, `production/PickedMetricsCalculator.java`, `production/PlayerSkillMetrics.java` (values per phase and per game, `null` when not computable); `PlayerProductionAnalysis` (holds them); tests `ResearchIntervalsTest`, `PickedMetricsCalculatorTest`.

**Do:** compute in loops, as epic 3.11:

- **P1, CC/Nexus uptime until 6:00:** townhall group uptime over loops 0 to `secondsToLoops( 360 )`; pauses = idle stretches ≥ 45 loops on any townhall, plus the 1 s and 5 s variants for the dump.
- **Army uptime over the game:** army production over the whole game (a milestones column).
- **P2, chrono efficiency:** boosted loops whose target was busy (producing, cooldown, transforming, researching) / boosted loops; research intervals from `UpgradeCompleted` minus the research loops (S07), stretched by chrono, on a structure of the right type (the chrono target decides among several); split by target kind (workers, army, research, idle); a variant without research.
- **P3, MULE wait:** S06's energy wait on orbitals; the MULE-only variant; the chrono wait on nexuses.
- **P4, group all-idle:** Σ all-idle loops / Σ available loops over the groups, townhalls not included; per group as well.
- **P5, production capacity:** per available slot-loop, the slot's cost rate (S07 costs; a building that produced nothing takes its group's default unit; warp gates cost per cooldown), summed, against the income from the `PlayerStats` collection rates integrated over the phase (unit from 0.4); in per mille, with over or under; the army-only variant.
- **Unpicked candidates** for S14: SQ per phase (`35 × (0.00137 × income per minute − ln unspent) + 240`, rates through `LarvaGameClock`), unspent resources per phase, third townhall start loop and townhalls done at 6:00, army supply (food used − workers) at 6:00, 8:00 and 10:00.

**Done when:** tests cover each metric on a synthetic game, including P1 with an orbital morph and a lifted CC, P2 with chrono on an idle gateway and on a forge researching, P5 over and under 100% and with a reactor, and `null` where a phase has no townhall, no chrono or no income; `ant TEST` passes.

**Done (2026-12-15):** as above, with these additions. `TerranProtossPlayerAnalysis` holds the `PlayerSkillMetrics` (not `PlayerProductionAnalysis`, which does not see energy, research or income). Helpers: `PlayerStatsSamples` (bank, collection rates, food and workers per sample; income, unspent, army supply), `ResearchEventCollector`, `ResearchStructure`, `ResearchInterval`, `ChronoUse` (P2's split), `ProductionCapacity` (P5's cost rates), `WindowSkillMetrics` (one window: the phases, `TO6MIN`, `TO7MIN`, `GAME`); `TownhallEnergyStats.waitsEndedBy` (P3's MULE-only variant). The table gained `cost.`, `default.` and `researchAt.` keys and the Forge's 5.0.11 research times (F-21). `LarvaProductionDumpCli` writes `skill` and `skillgame` lines (also with `--players-only`). Tests: `PickedMetricsCalculatorTest`, `ResearchIntervalsTest`, `PlayerStatsSamplesTest`, new cases in `TrainTimeTableTest` and `TownhallEnergyStatsTest`.

## 6. Phase 4 — Supply and milestones

### E23-S11 — Supply Management for T/P

**Files:** `supply/SupplyEventCollector` (providers per race), `supply/SupplyCapLedger` (depots +8, pylons +8, townhalls +15, supply drops), `supply/ProviderTiming.java` (generalized from `OverlordTiming`; the Zerg path keeps its behavior), `supply/SupplyBlockCauseClassifier` (T/P rules), `supply/SupplyAnalyzer` (T/P players), `LarvaSupplyRailModelBuilder` (lane `Depots` / `Pylons`), `LarvaSupplyTooltipText` (provider names, plurals), `LarvaSupplyBenchmarkRatingFormatter` (keys `PREVENTIVE_DEPOTS.TVZ`, `PREVENTIVE_PYLONS.PVZ`); `LarvaSupplyBlockDumpCli` (T/P players); `test/golden/epic21-supply.txt` (T/P lines added); tests in `test/.../supply/`, `LarvaSupplyRailTest`, `LarvaSupplyTooltipTextTest`, `LarvaSupplyBenchmarkRatingFormatterTest`.

**Do:** epic 3.6: the cap ledger, block edges (supply-costing train command or warp-in start, else the middle of the sample interval), causes with the provider's build time as the cause window, the lane with green (preventive) and red provider lines, the preventive share.

**Done when:** tests cover a depot finished during a block, a pylon killed while building (an attempt), a CC finishing (+15), a supply drop, a far pylon lost (orange); the supply golden gains only T/P lines, which the maintainer has looked at; the Zerg lines are byte-equal; `ant TEST` and `TEST_GOLDEN_SUPPLY` pass.

**Done (2026-12-15):**
- `SupplyAnalyzer.analyzeTerranProtossPlayer` builds the rail. Costing events are the starts of supply-costing production intervals and the warp-ins. Supply drops come from the energy model's casts with a target. The cause window is the depot's 480 or the pylon's 400 loops. A provider the enemy killed while building is an attempt, and its loss is `PROVIDER_BUILDING`; a cancelled one is nothing.
- `OverlordTiming` became `ProviderTiming` (a window parameter, supply drops marked), with race-neutral names throughout the supply classes and the dump (maintainer, 2026-12-15; the rename list is in F-22). `SupplyBlockCauseClassifier` and `PlayerSupplyAnalysis` (`getCauseWindowLoops`) got overloads; every costing start is `UNIT_START`. The Zerg golden changed by renamed tokens only.
- `TerranProtossPlayerAnalysis.getSupply()`. The production states take maxed time from the rail (F-22).
- A T/P player's game ends at the leave, or at the last sample with supply if that comes first: the opponent's leave (the victory screen after it), a defeat, or a player wiped out (maintainer, 2026-12-15; `TerranProtossReplayAnalyzer.leaveLoopOf` and `endLoopOf`, `TerranProtossLeaveLoopTest`).
- A supply drop is judged as a depot, by its cast: preventive when cast outside the block, reactive inside it (maintainer, 2026-12-15, revising the same day's "never preventive"). The tooltip says so with the drop's own words ("the supply drop was cast 2 s before the block and landed 1 s into it") and adds that the drop is a macro error, the energy of a MULE. Drops that end no block stay out of the share, as depots that end none (F-22). Its red-orange tick on the energy lane is S16's (epic 3.5). Tests: `SupplyAnalyzerTerranProtossTest.aSupplyDropIsJudgedByItsCast`, `LarvaSupplyTooltipTextTest.supplyDropsAndCommandCenters`.
- `LarvaSupplyVocabulary` holds the words per race. `LarvaSupplyTooltipText` and `LarvaSupplyRailModelBuilder.build(..., race)` use it; the lane label lives in the model. The formatter reads `PREVENTIVE_DEPOTS.TVZ` and `PREVENTIVE_PYLONS.PVZ` (bands: S15).
- `LarvaSupplyBlockDumpCli --with-terran-protoss` adds the T/P players; without the flag the output is the Zerg golden's. `GOLDEN_SUPPLY_RUN` passes the flag, and the golden gained fificent's lines from the TvZ fixture in `queensMoved` (1 player line and 5 zones; additions only). The maintainer had them added without a gameplay review.
- Tests: `SupplyAnalyzerTerranProtossTest` (8), `TerranProtossLeaveLoopTest` (7), plus new cases in `LarvaSupplyTooltipTextTest`, `LarvaSupplyRailTest` and `LarvaSupplyBenchmarkRatingFormatterTest`.

### E23-S12 — Phases and milestones for T/P

**Files:** `LarvaMilestone` (race labels), `LarvaMilestoneTableViewModels` (race labels; the two uptime columns come in S18), `LarvaMilestoneBenchmarkRatingFormatter` (`.TVZ`, `.PVZ` keys), `LarvaReplayAnalyzer` (phase intervals and milestones for T/P players through `LarvaPhaseIntervalResolver` and `LarvaMilestoneCalculator`), `LarvaMilestoneDumpCli` (T/P players); tests `LarvaMilestoneCalculatorTest`, `LarvaMilestoneTableViewModelsTest`, `LarvaMilestoneBenchmarkRatingFormatterTest`, `LarvaPhaseIntervalResolverTest`.

**Do:** the same phases and seven milestones for T/P players (3.7), with S01's answer on MULEs in the worker count applied.

**Done when:** tests cover `44 SCVs`, `44 probes`, TVZ and PVZ band keys, a T/P player who never reaches Late; `ant TEST` passes; the Zerg goldens are unchanged.

## 7. Phase 5 — Dump and golden

### E23-S13 — Dump CLI, golden, corpus check

**Files:** `LarvaProductionDumpCli.java` (dev only, like `LarvaSupplyBlockDumpCli`; `--list <tsv>` or `--replays <files>`, `--summary`); `build.xml` targets `GOLDEN_PRODUCTION_RUN`, `TEST_GOLDEN_PRODUCTION`, `GOLDEN_PRODUCTION_REGENERATE` (copy the `GOLDEN_SUPPLY_*` targets); `test/golden/epic23-production.txt`; `benchmark-data/tp-fixtures/` (S03's two PvZ replays).

**Do:**

- Lines as epic 3.13: per structure life with its spans; per production interval (unit, slot, start, end, chrono); per cast (ability, caster, exact or modeled, energy before); per player and phase a `#player` line with the uptimes, energy, the picks and their variants, the army uptime over the game, the unpicked candidates, conflicts, unaffordable commands, unknown abilities and units, and the last game-event loop.
- `--summary` per bucket and league, for S14.
- Golden over the two TvZ fixtures and the two PvZ fixtures; check every number of the scenario replays against `ground-truth.txt`.
- **Corpus run** over `tp-replays.tsv`: conflicts per game and build, unaffordable commands, unknown abilities and units, games with early decoding stops. Findings into the epic (F-numbers) and 0.4.

**Done when:** `ant TEST_GOLDEN_PRODUCTION` passes; the scenario check matches the ground truth or each difference is explained in the epic; the corpus findings are in the epic; conflicts are near 0 or the maintainer has seen the numbers; the maintainer has looked at the golden.

## 8. Phase 6 — Ranking research

### E23-S14 — Ranking research and the picks comparison

**Files:** `benchmark-data/tools/production_bands.py` (`research` subcommand), output `benchmark-data/exports/tp-ranking-research.md`; findings into the epic (§2, §4 OQ-14, OQ-17, OQ-26, §9) and 0.4.

**Do:**

- Run `LarvaProductionDumpCli --list tp-replays.tsv --summary` once (one JVM).
- Leave out games that end very early for the T/P player (F-22: in two corpus games the Zerg left at 0:00 and 1:26). A unit still training at the player's end has no birth and is left out, so short games read low: say how short is too short from the data.
- Per metric × phase (and the windows `TO6MIN`, `GAME`): league medians silver to pro, Spearman ρ with MMR over the ladder player-games, the rated-set rule (0.1).
- Variants: P1 pause lengths, P2 with and without research, P3 any cast or MULE only, P5 distance from 100% and from the pro median, with and without townhalls.
- **The comparison for the maintainer:** one table per race; each pick against the unpicked candidates: ρ per phase, league medians, ρ with the already-rated metrics (above 0.8 = repeats them), and a recommendation: keep, swap for a named candidate, or show without a ranking.
- Stop and present the table. The maintainer confirms or swaps the picks and approves the rated set.

**Done when:** the research file and the epic hold the tables; 0.4 has the rated set, the confirmed picks and the chosen variants; the maintainer's decision is written in epic §4 (OQ-14, OQ-17, OQ-26).

## 9. Phase 7 — Replay page

### E23-S15 — T/P section layout and accordion

**Files:** `LarvaProductionLaneModel.java`, `LarvaProductionLaneModelBuilder.java` (rows: townhalls, then groups with their buildings and add-on lanes), `LarvaGroupAccordion.java` (toggle state per player and group, hit test), `LarvaTimelineModel` (a production lane map per player, constructor overload as for the supply rails), `LarvaTimelineModelBuilder` (fills it), `LarvaTimelinePreviewComp` (lays out the T/P section after the Zerg section, delegates painting, toggles on click, recomputes its height and revalidates); tests `LarvaProductionLaneModelBuilderTest`, `LarvaGroupAccordionTest`.

**Do:**

- Order and heights as epic 3.8: 6 px lanes, the energy lane 4 px under its townhall's production lane, add-on lanes with no gap, group header rows with ▸/▾, the text line, buildings when expanded.
- Groups start collapsed; the state lives while the page is open, not per replay.
- Gray tracks as placeholders: S16 and S17 paint the content.

**Done when:** tests cover the row order for a Terran and a Protoss game, a toggle changing the height, a hit test on a header, a click on the gap between rows (no toggle); `ant TEST` passes; the Zerg section's pixels are unchanged.

**Done (2026-12-15):**
- `LarvaProductionLaneModel` (rows: text, townhall, energy, group header, group text, building, add-on), `LarvaProductionLaneModelBuilder` (from `TerranProtossPlayerAnalysis`), `LarvaGroupAccordion`, `LarvaProductionLanePainter`. `LarvaTimelineModel` has a production map (constructor overload); `LarvaTimelineModelBuilder.buildPlayerProductionLaneMap` fills it; `LarvaTimelinePreviewComp` paints the section after the Zerg rows (the player's name, then the rows), toggles a group on a click on its header (hand cursor there) and recomputes its height.
- Rows are 6 px lanes; the gaps are the lane gap (4 px). The section has no phase table, milestones or supply rail yet: S18.
- Fixed on the way: the height counted the T/P player's phase table and milestones, which S12 put in the model but nothing paints, so since S12 the page ended in about 300 px of white. Only painted players count now.
- `TerranProtossPlayerAnalysis.getChrono()` (the windows the intervals were built with), for the stripes.
- Dev command `page-groups <label> expand|collapse`; `page-snapshot` says how long the paint took.
- Tests: `LarvaProductionLaneModelBuilderTest` (row order T and P, collapsed by default, toggle height, header hit test, names), on synthetic players (`production/TerranProtossTestPlayers` in the test tree).

### E23-S16 — Townhall lanes

**Files:** `LarvaProductionLanePainter.java` (green producing, blue busy-other, **red idle rectangles**, empty maxed, hatched flying), `LarvaEnergyLanePainter.java` (yellow and red zones, cast ticks by ability), `LarvaProductionTooltipText.java`, `LarvaEnergyTooltipText.java`, `LarvaRailStyle` (new colors, named), `help/larva-timeline-legend.html` (T/P entries); tests `LarvaProductionLaneTest`, `LarvaEnergyLaneTest`, `LarvaProductionTooltipTextTest`, `LarvaEnergyTooltipTextTest`.

**Do:**

- Production lanes in the look of 0.1; the idle red is the hatchery's 3-larva red (`LarvaRailStyle`).
- Energy lanes with zones and ticks; one color per ability, distinct from the zones and the green.
- The supply drop's tick as epic 3.5 gives it (maintainer, 2026-12-15): dark red-orange (160, 40, 10), 2 px wide, 2 px above and below the lane; the only warm tick; its tooltip adds "a macro error: the energy of a MULE". If the zones are not (232, 194, 26) and (220, 70, 70), measure the tick against them again (`benchmark-data/tools/color/tick_contrast.py <tick> <colors…>`). The screenshots show a drop cast from the red zone and one from the yellow zone.
- Labels: `Orbital Command 2 · 9 MULEs, 2 scans · missed 75 energy (1.5 casts)`, plurals right.
- The text line above the first townhall: `CC uptime until 6:00: 93% · 3 pauses` (`Nexus` for Protoss).
- Tooltips: a unit and its interval (and chrono), an idle span, a morph or flying span, an energy zone, a cast (ability, time, energy before → after, target; "caster chosen by the module" when modeled); after the last decoded event: "casts unknown after m:ss". The nexus tooltip shows the chrono split by target kind.
- **OQ-32 check:** a late-game screenshot where the townhalls stop making workers; show it to the maintainer.

**Done when:** tests cover each state's pixels, zones and tick pixels, every tooltip variant and plural; `ant TEST` passes; screenshots at 1000 and 1640 px of a TvZ and a PvZ; the maintainer has seen the OQ-32 screenshot.

**Done (2026-12-15):**
- Colors in `LarvaRailStyle`: producing (67, 160, 71), busy-other slate (96, 125, 139), idle and energy at 200 the 3-larva red (220, 70, 70), lifted hatched, energy 50+ yellow (232, 194, 26), chrono blue (21, 101, 192). Tick colors in `LarvaEnergyLanePainter`: MULE and chrono blue, scan and recall purple (106, 27, 154), battery overcharge slate (69, 90, 100), energy recharge dark blue (40, 53, 147), supply drop (160, 40, 10) and 2 px above and below the lane, painted last. **2026-12-16 (maintainer):** energy 50+ purple-pink (196, 84, 214); ticks MULE and chrono navy (16, 36, 94), scan and recall light yellow (250, 235, 120), overcharge and recharge dark teal (0, 96, 88); measurements in epic 3.5. The chrono stripe has a hover text (time, casts); tooltips open above the hovered area; group rails read supply and bank, townhall rails workers and army supply at the hovered time (`LarvaProductionReadouts`). The phase row is `Energy missed [energy / CC / min]` (Nexus for Protoss).
- Labels: `Orbital Command 1 · SCVs 46%` (`Nexus 1 · Probes 56%`), under it `10 MULEs, 2 supply drops · missed 145 energy (2.9 casts)`; when that does not fit, the bracket goes, then `16 casts · missed 111 energy`. No base names (main, natural): the analysis has none.
- Tooltips: `LarvaProductionTooltipText` (unit with chrono and slot conflict, warp-in with the assigned gate, idle, lifted, maxed, morph, transform, add-on build), `LarvaEnergyTooltipText` (zones, casts with target and modeled caster, the supply drop's macro error, casts unknown).
- Screenshots: `knowhow/epic23-screenshots/` (TvZ fixture and a pro PvZ, collapsed and expanded, 1000 and 1640 px). OQ-32: the fixture's townhalls stand idle (red) through the late game.
- Tests: `LarvaProductionLaneTest` (state, chrono, add-on, loss, zone and tick pixels, the drop's overhang), `LarvaProductionTooltipTextTest`.

### E23-S17 — Production groups

**Files:** `LarvaProductionLanePainter` (group bar, building lanes, add-on lanes, chrono stripes), `LarvaProductionTooltipText` (group gaps, add-ons, warp-ins), `LarvaTimelinePreviewComp` (hotspots), `help/larva-timeline-legend.html`; tests `LarvaProductionLaneTest`, `LarvaProductionTooltipTextTest`.

**Do:**

- Group bar: green while a building is busy, red while all are idle. Text line: `Barracks ×5 (2 reactors, 2 tech labs) · uptime 74% · reactor slots 58% · all idle 1:12`.
- Building lanes with red idle rectangles; reactor lanes (green or red), tech lab lanes (gray presence); an add-on's death ends its lane with a black loss tick.
- Chrono: a thin stripe on the target's lane.
- Tooltips: "No Barracks producing 6:10–6:31"; a warp-in with "assigned"; an add-on's span.
- **Paint time** on a late game with 20 or more buildings, all groups expanded, measured and written in the epic.

**Done when:** tests cover the bar's green and red, an add-on lane directly under its building, a moved reactor (one lane ends, another starts), chrono stripe pixels, tooltips; `ant TEST` passes; screenshots at 1000 and 1640 px, collapsed and expanded, in `knowhow/`; the paint time is in the epic.

**Done (2026-12-15):**
- Group header: toggle, `Barracks ×7 (4 reactors, 3 tech labs)`, the bar (green while one building is busy, red while all are idle); text line `uptime 47% · reactor slots 45% · all idle 5:39`. Buildings `Barracks 2 · 57%`; their reactor lane (the reactor slot's states) and tech lab lane (gray while attached) directly below, with no gap.
- The add-on lanes have no text of their own: 6 px lanes cannot carry a line each. The building's line names them right-aligned: `+ Reactor 54%, Tech Lab`.
- A moved reactor: the reactor slot's timeline per building, so one building's lane ends at the lift and the other's starts at the landing. An add-on killed: a black tick.
- Paint time (the whole page, Zerg section included, every group expanded): 35–50 ms on a 17-minute pro PvZ with 22 structures, 56–68 ms on the 22-minute TvZ fixture; written in epic 3.8.
- Legend (`help/larva-timeline-legend.html`): the T/P lanes, the energy lane and its ticks, the groups.
- Not covered by a test yet: the moved reactor across two buildings (the add-on resolver's tests cover the pairing; the lane follows the slot timeline). Covered on the fixture's screenshot (Barracks 2).

### E23-S18 — T/P tables and the supply rail

**Files:** `LarvaPhaseTableViewModels` (T/P rows), `LarvaMilestoneTableViewModels` (two uptime columns: `CC uptime [%]` or `Nexus uptime [%]`, and `Army uptime [%]`, with header tooltips naming the windows), `LarvaTimelinePreviewComp` (T/P table heights, the supply rail with the `Depots` / `Pylons` lane in the T/P section), `LarvaPhaseTableRenderFixture` (a T/P fixture); `test/resources/phase-table-tp-wide.png`, `phase-table-tp-narrow.png` (new); tests `LarvaTablePainterTest`, `LarvaMilestoneTableViewModelsTest`, `LarvaPhaseTablePixelParityTest`.

**Do:**

- Phase table rows as 0.1, only the confirmed picks (0.4); cells as epic 3.8 (`92`, `118 (over)`, `12.3`); `n/a` where a value is `null`.
- The two milestones columns show in any case; their cells `93` and `71`; ranks come in S20.

**Done when:** tests cover a Terran and a Protoss table, `n/a` cells, both column headers; the new pixel references exist and the maintainer has seen them; the Zerg pixel references are unchanged; `ant TEST` passes.

**Done (2026-12-15):**
- `LarvaTerranProtossTableViewModels`: the phase table with the race's value rows (Terran: reactor slots and MULE wait; Protoss: chrono wait and chrono efficiency), every pick's row shown (ranking rows wait for S20's rated set); the milestones table with `CC uptime [%]` or `Nexus uptime [%]` and `Army uptime [%]`, their header tooltips naming the windows (`LarvaTableViewModel.withHeaderTooltips`, `LarvaTablePainter.headerBounds`).
- Energy missed per townhall per minute: `PlayerEnergyAnalysis.townhallLoopsIn` (the loops orbitals and nexuses existed in the window, up to the last decoded game event).
- The section in the Zerg section's order: the name (in the player's color), the milestones table, a bold line (`68 SCVs and 351 army units produced, 2 energy missed, 11 CC pauses until 6:00`), the phase table, the Supply Management rail (`Depots` / `Pylons`, rated against `TVZ` / `PVZ`), then the townhalls and groups. The CC uptime line above the townhalls became the milestones column and the pause count in the bold line.
- Pixel references `test/resources/phase-table-tp-wide.png` and `-narrow.png` (`LarvaTerranProtossTablePixelTest`); the Zerg references are unchanged.
- Tests: `LarvaTerranProtossTableViewModelsTest`.

### E23-S29 — Production rails at the hatchery rail's size (maintainer feedback, 2026-12-15)

**Why:** the maintainer found the 6 px production lanes too thin and the draft without polish ("as polished for Terran and Protoss as for Zerg"), and a bug: Clem's Factory 1 (2026-03-27 TvZ against Serral) showed a reactor lane and a tech lab lane, three lines for one building.

**Files:** `LarvaProductionLaneModel` (rows `TOWNHALL`, `GROUP`, `BUILDING`, each a rail with an optional thin lane; windows in start order; track pieces), `LarvaProductionLaneModelBuilder`, `LarvaProductionLanePainter`; tests `LarvaProductionLaneModelBuilderTest`, `LarvaProductionLaneTest`, `production/TerranProtossTestPlayers.terranSwap()`.

**Done (2026-12-15):**
- Townhall, group and building rails are the hatchery rail's 16 px, with outlined bars inset 2 px; the energy lane and the add-on lane stay 6 px, 4 px under their rail as the inject lane. The second label line sits beside the thin lane (energy summary, add-ons) or under the group's name (its text line).
- **A bar per unit** (trained or warped in), outlined, so where one unit ends and the next starts shows. Every window (unit, idle, busy-other, lifted) is drawn from its exact start in start order; a short window is 8 px wide and the next one covers its end. **An idle window is at least 5 px wide and ends exactly where the next unit starts**, cut from the tail of the unit before it. **Idle time under 0.4 s is not drawn** (`MIN_DRAWN_IDLE_LOOPS`, 9 loops); every number still counts it. The group rail's all-idle stretches follow the same rule.
- **The bug:** the data was right: Clem's factory had a reactor, its own reactor, the starport's tech lab, then a reactor again, one at a time. The page drew the reactor slot and the tech lab as two lanes over the whole span. Now **one add-on lane per building**, a piece of track per add-on attached (from its finish to its detach): the reactor slot's units and idle time on a reactor's piece, the tech lab's gray on a tech lab's piece, nothing between. The second line names them in order: `+ Reactor 61%, Tech Lab`.
- Not a binding change: the add-on lane keeps the inject lane's 4 px gap under its 16 px rail (0.1 said "no gap" for 6 px lanes).

## 10. Phase 8 — Benchmark

### E23-S19 — Bands

**Files:** `benchmark-data/tools/production_bands.py` (`bands` subcommand), `src/.../larva-production-bands.properties` (new), `benchmark-data/tools/milestone_bands.py` (TVZ and PVZ from `tp-replays.tsv`), `benchmark-data/tools/supply_bands.py` (TVZ and PVZ), `src/.../larva-milestone-bands.properties`, `src/.../larva-supply-bands.properties`, `build.xml` target `PRODUCTION_BANDS` (as `SUPPLY_BANDS`); `benchmark-data/exports/production-bands.md`; `test/resources/larva-production-bands-fixture.properties`.

**Do:**

- Only the rated set and the confirmed picks of 0.4; keys `<metric>.<bucket>.<window>` (e.g. `workerprod.TVZ.MID`, `armyprod.PVZ.LATE`, `energymissed.TVZ.MID`, `groupidle.TVZ.MID`, `capacitydist.PVZ.MID`, `mulewait.TVZ.EARLY`, `chronoeff.PVZ.MID`, and the milestones columns `workerprod.TVZ.TO6MIN`, `armyprod.TVZ.GAME`); a direction per metric in the file header.
- Values: shares in per mille, energy per townhall per minute, times in loops.
- The tools' rules: 20 games per league, a tier starts halfway between medians, two tiers or more (one for milestones). Only 12-worker builds the train-time table covers; games with early decoding stops out of the energy bands.
- Zerg keys in the milestone and supply files stay byte-equal.

**Done when:** `ant PRODUCTION_BANDS`, `MILESTONE_BANDS` and `SUPPLY_BANDS` run without hand edits; the medians in `production-bands.md` match S14 within ±2%; the Zerg lines are unchanged; `ant TEST` passes.

**Done (2026-12-15):**
- `production_bands.py bands` (writer `production_band_writer.py`), `ant PRODUCTION_BANDS`: `larva-production-bands.properties` with the provisional rated set of 0.4 (25 bands and 4 `capacitytarget.*` keys, the pro medians for P5's distance), the report `benchmark-data/exports/production-bands.md`; fixture `test/resources/larva-production-bands-fixture.properties`.
- `milestone_bands.py` and `supply_bands.py` add `TVZ` and `PVZ` (`PREVENTIVE_DEPOTS.TVZ`, `PREVENTIVE_PYLONS.PVZ`); the files only gained lines.
- **For the maintainer:** a fresh `SUPPLY_BANDS` run moves the Zerg `PREVENTIVE_OVERLORDS.ZVT` pro tier from 750 to 751, a drift from commit 63fa2dc (maxed from 198.5/200), not from this epic. The line was kept at 750 so the Zerg goldens stay byte-equal; accepting 751 needs a Zerg golden review.

### E23-S20 — Rating formatters and ranking rows

**Files:** `LarvaProductionBenchmarkRatingFormatter.java` (new; parses `larva-production-bands.properties`, direction per metric, the distance for P5), `LarvaPhaseTableViewModels` (ranking rows, a constant row list so the table height is fixed), `LarvaMilestoneTableViewModels` (ranks of the two uptime columns), `LarvaProductionLaneModelBuilder` (the rank in the townhall text line), `LarvaSupplyRailModelBuilder` (the T/P rank line); tests `LarvaProductionBenchmarkRatingFormatterTest`, `LarvaTablePainterTest`, `LarvaPhaseTablePixelParityTest` (T/P references regenerated).

**Do:** rankings as the larva rows (`top 30% **dia**`); a ranking row only for a metric and phase in the rated set; `n/a` without a band.

**Done when:** tests cover both directions, P5's distance, the best tier, below the weakest tier, a missing key, `null`, the packaged file; the T/P pixel references are regenerated and shown to the maintainer; `ant TEST` passes.

**Done (2026-12-15):**
- `LarvaProductionBenchmarkRatingFormatter` (metrics, directions, P5's distance from `capacitytarget`, `TO6MIN` ranked only from 6:12, `TO6MIN_RANKED_FROM_LOOP`); ranking rows in the T/P phase table only for the rated metric and phase, `n/a` elsewhere; ranks of the two uptime columns; the supply rank against `TVZ` / `PVZ`.
- The townhall text line came back above the townhalls with its rank: `CC uptime until 6:00: 93% (top 30% dia) · 3 pauses` (S18 had folded it into the milestones column).
- T/P pixel references regenerated (`phase-table-tp-wide.png`, `-narrow.png`); tests `LarvaProductionBenchmarkRatingFormatterTest`, `LarvaTerranProtossTablePixelTest`.

## 11. Phase 9 — Hub and multi page

### E23-S21 — Hub rework

**Files:** `LarvaHubPageComp` (the collapsible section, race checkboxes, filter radios, the button "Multi Analyze Replays..."), `LarvaGameKindFilter.java` (new: `LADDER`, `CUSTOMS`, `MIXED`), `LarvaHubActions` (`startMultiAnalysis( owner, races, filter )`), `LarvaModuleHubActions`, `help/larva-multi-tip.html` and `MULTI_TIP_TEXT` (together, impersonal), `LarvaDevHubCommands` (`hub-state` prints races, filter and the section state; `set-races`, `set-filter` and `toggle-multi` replace `set-ladder-only`); tests `LarvaHubPageCompTest`, `LarvaHubPageTest`.

**Do:**

- Layout as epic 3.9, the tip icon left of the button as now. The section starts collapsed; state lives in the hub instance.
- Checkboxes: the third disabled while two are checked; the last checked cannot be unchecked; Zerg checked at start.
- Until S22, races other than Zerg are passed but not used, and Customs runs as Mixed; S21 and S22 ship together.

**Done when:** tests cover the checkbox rules, the default state, collapse and expand, the tip text matching the HTML file, the dev commands; `ant TEST` and `TEST_GOLDEN_MULTI` pass.

**Done (2026-12-15):**
- `LarvaHubPageComp`: the collapsible section `▸ Multi replay analysis` with `Target race(s):` and `Filter:`, the button `Multi Analyze Replays...`; `LarvaMultiAnalysisOptions` (races, filter; `DEFAULT` = Zerg, Ladder) travels from the hub to the page, the controller, the runner and the pipeline. `LarvaHubActions.startMultiAnalysis( parent, options )`.
- `MULTI_TIP_TEXT` and `help/larva-multi-tip.html` changed together.
- Dev commands: `hub-state` prints the options, the section state and each race box; `set-races`, `set-filter`, `toggle-multi [expand|collapse]` replace `set-ladder-only`.
- Shipped with S22 (Customs is a real filter, no Mixed stand-in).

### E23-S22 — Eligibility, tracked players, multi CLI

**Files:** `LarvaEligibilityFilter`, `LarvaEligibility` (`NO_TARGET_RACE` replaces `NO_ZERG`; the label "no player of the target races"; the non-ladder reason follows the filter), `LarvaTrackedPlayerSelector` (race rules), `LarvaMultiAnalysisPipeline` (T/P analysis only when Terran or Protoss is checked), `LarvaMultiAnalysisEstimate` (T/P cost), `LarvaMultiAnalysisCli` (`--races zerg,terran`, `--filter ladder|customs|mixed`; `--all-modes` stays as `--filter mixed`); tests `LarvaEligibilityFilterTest`, `LarvaTrackedPlayerSelectorTest`, `LarvaMultiAnalysisEstimateTest`, `LarvaMultiAnalysisPipelineTest`.

**Do:**

- Eligibility checks in the order of epic 3.9.
- Tracked players: count per identity for the checked races (Zerg in any matchup, Terran in TvZ, Protoss in PvZ); first = most games; two races: second = most games of the other race, ≥ 3; one race: second of the **same race**, ≥ 3 and 20%; at most two.
- The estimate covers the T/P analysis; check it on a folder of 50 replays.

**Done when:** tests cover each eligibility reason per filter, the selector cases (Zerg only, Zerg + Terran with more Terran games, Terran only, Terran + Protoss, ties); `ant TEST` passes; `TEST_GOLDEN_MULTI` is unchanged for the default run (Zerg, Ladder).

**Done (2026-12-15):**
- Eligibility in the order of 3.9; the filter's reason is `non-ladder` (Ladder) or `ladder` (Customs); `NO_TARGET_RACE` reads `no player of the target races` and the summary line names the races (`no Zerg or Terran N`; the default still `no Zerg N`).
- Tracked players keyed by race and account (an off-racer is one player per race); a T/P player's race comes from the matchup. Two races: the second is the top player of the other race with 3 games or more; there is no fallback to a second player of the same race when the other race has none (for the maintainer).
- The T/P analysis runs only with Terran or Protoss checked (`ReplaySummaryService.setTerranProtossAnalysis`). The estimate adds 20 ms per replay: measured 8–15 ms on 50 TvZ/PvZ replays (5.3 s for Zerg only, 5.7–6.1 s with Terran).
- `LarvaMultiAnalysisCli`: `--races`, `--filter`; `--multi` also takes a list file (paths relative to it, `#` comments), so the goldens list committed fixtures. The default multi golden is byte-equal.

### E23-S23 — Multi page for T/P players

**Files:** `LarvaAggregationPlayerRecord` (T/P values: busy and available loops per phase, energy missed and townhall minutes, wait sums, capacity and income, the two uptime columns' loops, milestones, supply), `LarvaAggregationRecordBuilder`, `LarvaAggregator` (pooled per bucket and phase), `LarvaAggregatedProductionCell.java` (new), `LarvaMultiAnalysisViewModelBuilder` (All and XvZ tables, the alignment rows), `LarvaMultiAnalysisResultsPanel` (rows with empty cells of the same width), `LarvaMultiPageLabels`, `LarvaMultiAnalysisDumpFormatter`, `LarvaMultiViewGoldenCheck`; `test/golden/epic23-multi-tp.txt` (new, a Zerg + Terran run over the fixtures); `build.xml` (the multi golden targets run both); tests `LarvaAggregatorTest`, `LarvaMultiAnalysisViewModelBuilderTest`, `LarvaMultiAnalysisResultsPanelTest`, `LarvaMultiAnalysisDumpFormatterTest`.

**Do:**

- Pooled values as epic 3.9: shares Σ busy / Σ available; energy missed Σ / Σ townhall minutes; waits Σ wait loops / Σ waits; capacity Σ capacity / Σ income; the two milestones columns pooled the same way.
- Alignment as the table in epic 3.9: TvZ beside ZvT, PvZ beside ZvP; without a Zerg: All, then XvZ.
- The page header and help line name the races.

**Done when:** tests cover the three alignment layouts and a Terran with more games than the Zerg (left column); `ant TEST_GOLDEN_MULTI` passes with the old golden unchanged and the new one reviewed by the maintainer; a screenshot of a Zerg + Protoss multi page.

**Done (2026-12-15):**
- `production/WindowSums` (the sums of a window: busy and available loops, waits, chrono, capacity × income and income) and `ProductionGameSums` (per window of a player-game) on `LarvaAggregationPlayerRecord`; the record builder also fills the T/P phase ends, milestones and supply.
- `LarvaAggregator` pools per bucket and window; 0:00 to 6:00 only over games that last until 6:12. A T/P player's buckets are All and TvZ (PvZ); All is ranked against the matchup's bands (it holds the same games). `LarvaAggregatedProductionCell`.
- `LarvaMultiTerranProtossTables`: milestones (with the two uptime columns, `70 (3/3)`), Supply Management in the race's words, All and XvZ phase tables with the replay page's rows. `LarvaMultiAnalysisViewModelBuilder`: the heading `Name (EU) — Terran`, header `Averaged Zerg and Terran stats for …`, a help line for races, the empty message with the races; the alignment of 3.9 with a null table as an empty cell (`table: (none)` in the text dump; the results panel skips it).
- `LarvaMultiPageLabels` needed no change (the page is named by its dates).
- Dump: `race=`, phase ends, `production <WINDOW>: <sums> games=k/n | <row>=<cell>; …`. Goldens `test/golden/epic23-multi-zt.txt` (Zerg + Terran, Ladder, `epic23-multi-zt.list`) and `epic23-multi-tp.txt` (Terran + Protoss, Mixed, `epic23-multi-tp.list`), with view checks (`LarvaMultiViewGoldenCheck` compares the page's T/P cells with the dump); `TEST_GOLDEN_MULTI` runs them, `GOLDEN_MULTI_TP_REGENERATE` rewrites them. The default golden is byte-equal.
- Tests: `LarvaAggregatorTest` (pooling, the 6:12 rule, All ranked as the matchup, races kept apart), `LarvaMultiAnalysisViewModelBuilderTest` (the three layouts, the empty state), `LarvaMultiAnalysisResultsPanelTest` (the TvZ table on the ZvT row), `LarvaMultiAnalysisDumpFormatterTest`; the Terran with more games on the left: `LarvaTrackedPlayerSelectorTest`.

## 12. Phase 10 — Docs and release

### E23-S24 — Help, knowhow, release 4.0

**Do:**

- `help/larva-module-help.html`: the T/P section (lanes, red downtime, energy zones and ticks, groups and add-ons, the phase table rows, the two milestones columns, which values are ranked), the hub section, the replay header and legend tip. A final read of `help/larva-timeline-legend.html` and `help/larva-multi-tip.html`. Impersonal, plurals right.
- `knowhow/replay-tracker-facts.md`: final T/P facts. `knowhow/time-management.md`: the new constants and the train-time table. `docs/benchmarking/statistical-analysis.md`: the T/P bands, 12-worker builds only, the 5.0.16 caveat.
- Changelog and manifest; release 4.0 per `RELEASING.md` with the maintainer's OK; the Pages push waits for the maintainer's login.
- Epic §8 status and §9 must-knows.

**Done when:** the help describes everything the pages show; every `ant TEST*` target passes; the maintainer approved and published.

**Docs done (2026-12-15):** `help/larva-module-help.html` (the replay header and legend tip, a Terran and Protoss section: rails, energy lane, groups and add-ons, milestones with the two uptime columns, the phase table rows, the ranked values, supply; the hub section; the multi page by race); `help/larva-timeline-legend.html` (the T/P entries in S29's look); `knowhow/time-management.md` (the epic's loop constants, the train-time table, the hand-picked limits); `docs/benchmarking/statistical-analysis.md` (the T/P bands, 12-worker builds, 5.0.16); epic §8 and §9. `knowhow/replay-tracker-facts.md` already had the T/P facts (S01, F-22). Polish found on the way: the hub's race boxes and filter radios sit in aligned columns (they ran into each other); the multi page no longer cuts a table title wider than its table (`LarvaTablePainter.measure`); the timeline restores the antialiasing hint after painting and skips rail shapes outside the clip (a scroll strip paints in 2 ms instead of a whole page's 105–170 ms; pixels unchanged); the dev list reader skips `#` comments and resolves relative paths as the CLI. Screenshots in `knowhow/epic23-screenshots/`: the hub section (`hub-multi-section.png`), the Zerg + Protoss multi page (`multi-zerg-protoss.png`), the TvZ and PvZ pages after S29 (collapsed and expanded, 1000 and 1640 px). `ant TEST` (713) and every golden target pass. **Open:** changelog, manifest and release 4.0 per `RELEASING.md` wait for the maintainer's OK; the Pages push for the maintainer's login.

## 13. Optional

### E23-S25 — Blog post

`docs/blog/2027-xx-terran-protoss.html`, as `docs/blog/2026-11-supply-blocks.html` (images in `docs/blog/img/`). Audience: StarCraft II Terran and Protoss players and coaches. Only if S14 finds something worth telling (which production and energy habits separate the leagues, pros against the rest); numbers only from the epic.

### E23-S27 — Research lanes

Tech labs and upgrade buildings (Engineering Bay, Armory, Forge, Twilight Council, Cybernetics Core, …) get lanes with research intervals from `UpgradeCompleted` and S07's research loops, shown like production lanes but not counted in army production. Candidate 9 of epic 3.11 (upgrade uptime) becomes measurable; S14's method decides whether it is ranked.

**Done for display (2026-12-16):** every race gets a **Research** group (`LarvaResearchGroupBuilder`): research windows in green with the upgrade in the tooltip, chrono stripes for Protoss. Research buildings are always listed; Terran tech labs and Zerg townhalls only when they researched. The Zerg group sits under the hatchery rails. Research loops for all races from the balance data. Not counted in army production. The upgrade uptime metric is still open.
