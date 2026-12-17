# Epic 23 spike: Terran and Protoss replay facts

Throwaway tools behind the findings F-10 to F-18, F-21 and F-22 of [prompts/epic23-terran-protoss.md](../../prompts/epic23-terran-protoss.md) (S01, 2026-12-15). Not part of the build.

- `TpReplayProbe.java.txt`: a `main` class (package `io.github.minetonight.larvasecondslostextmod`). Rename to `.java`, compile with Java 8 against the module's `bin` and the classpath of `build.xml`'s `GOLDEN_SUPPLY_RUN`. Run `TpReplayProbe <list tsv> <Scelight folder>` with `REPO` set, never while Scelight runs. It reads `benchmark-data/tmp/tp-replays.tsv` (written by `production_bands.py list`, E23-S02) and writes per player-game the raw events of the Terran or Protoss player: births with creator, `UnitInit`, `UnitDone`, deaths, type changes, upgrades, `PlayerStats` samples, and every command with a structure selected (Scelight's ability name and the raw `abilLink:abilCmdIndex`). The corpus (1,079 player-games) took 29 s and wrote 41 MB to `benchmark-data/tmp/epic23-tp-probe.tsv` (not committed).
- S26 tools, `python3 -I <tool> <probe output> …` over the probe output, which since S26 also carries the army, economy and tech values of each `PlayerStats` sample (`benchmark-data/tmp/epic23-tp-probe2.tsv`, not committed); findings in F-21 of the epic:
  - `costdelta.py.txt`: unit costs per build. Per sample pair in which only one unit type was born (warp-ins at their `UnitDone`), the change of the army value (economy for workers), minerals current + in progress + lost, divided by the births; a second pass subtracts the known costs from mixed pairs.
  - `research.py.txt`: Protoss research loops per build. The `Upgrade` loop minus the last research command of that upgrade before it, without any command on a structure of the researching type in between (so without chrono); lowest and mode.
  - `collrate.py.txt <probe> <from loop> <to loop>`: the time unit of the `PlayerStats` collection rates. The rates integrated over the window against the minerals (gas) the player got: current + used + in progress + lost.
- S11, the end of a player's game (F-22): `LeaveProbe.java.txt`, a throwaway class (default package, compiled against the dump classpath) that prints per player of each listed replay the leave, the last sample with supply, the last sample and the last unit event: `java LeaveProbe <scelight dir> benchmark-data/tmp/tp-replays.tsv` (about 25 s; `REPO` set).
- S11: `supply_tp_summary.py.txt <dump csv> <tp-replays.tsv>`: the corpus check of the T/P supply rails (F-22): ledger mismatches, blocks and blocked time per league, the pooled preventive share, causes, edges and end providers. Its input is `LarvaSupplyBlockDumpCli --with-terran-protoss --list benchmark-data/tmp/tp-replays.tsv` (about 40 s for the corpus, written to `benchmark-data/tmp/epic23-supply-tp.csv`, not committed).
- `tp_probe_summary.py.txt`: `python3 tp_probe_summary.py <probe output> <repo root> workers`. The 6:00 question: townhall uptime per minute and per league, the window end that separates the leagues best, and when the worker count levels off. Runs in 2 s. The other findings below come from short one-off scripts over the same probe output; their method is written next to each finding.

## Corpus (S02)

`production_bands.py list` lists 1,079 T/P player-games: 779 ladder (the T/P opponents of the ZvT and ZvP ladder replays, in the league of their own MMR) and 300 pro (every T/P opponent in the elite corpus). 21 ladder replays are skipped (opponent region not in MMR-Ranges). Every game has 12 starting workers; the builds run from 60321 (4.0) to 95841 (5.0.15). The two TvZ fixtures are build 97425 (5.0.16, 8 starting workers).

| Bucket | Bronze | Silver | Gold | Platinum | Diamond | Master | GrandMaster | pro | Total |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| TVZ | 1 | 43 | 32 | 56 | 84 | 88 | 84 | 150 | 538 |
| PVZ | 1 | 37 | 45 | 63 | 78 | 87 | 80 | 150 | 541 |

Bronze (1 each) is under the 20 games a league needs. The downloads of named pros (OQ-18) are not done yet: the elite corpus already holds Clem 57, Maru 23, herO 26, ShoWTimE 12, MaxPax 6 games.

## Findings

| # | Question | Finding | Default |
|---|---|---|---|
| 1 | Creator on trained units | Every trained unit's `UnitBorn` names its structure and a train ability: `BarracksTrain`, `FactoryTrain`, `StarportTrain`, `CommandCenterTrain` (CC, orbital and fortress), `NexusTrain`, `NexusTrainMothership`, `GatewayTrain`, `RoboticsFacilityTrain`, `StargateTrain`. | holds |
| 2 | Not production | Births with another creator ability: `CalldownMULE` (MULE), `CarrierHangar` (interceptor), `AdeptPhaseShift`, `PurificationNovaTargeted` (`DisruptorPhased`), `HallucinationPhoenix` and other hallucinations, changelings, the 16 beacons per player at loop 0, starting workers and townhalls (no creator). | holds |
| 3 | Morph type change | **At the end** of the morph: CC → Orbital Command 559 loops after the command (95% of 1,735), CC → Planetary Fortress 799 loops after it (606). So the busy span is `[change − 560, change)` and `[change − 800, change)`. | measured |
| 4 | Gateway → WarpGate | **No command:** gateways transform by themselves when Warp Gate research finishes; the type change comes about 160 loops after the `Upgrade` event (median 162). Busy span `[change − 160, change)`. WarpGate → Gateway (6 times): 159 loops after the command. | measured |
| 5 | Add-on on lift and landing | **Not the same loop.** Detach (`BarracksReactor → Reactor`): 1 loop after the building's lift (1,490 of 1,570). Attach (`Reactor → BarracksReactor`): 0 or 1 loop after the landing (1,148 of 1,230). Pair within 1 loop, then by position. An add-on dies alone 475 times and with its building in the same loop once. | changed: within 1 loop |
| 6 | Train times | Births of one unit from one building come **balance-data time − 1 loop** apart: SCV and probe 271, marine 399, marauder 479, siege tank and cyclone 719, ghost 639, viking 671, thor and banshee 959, battlecruiser and carrier 1439, immortal 879, zealot and stalker from a gateway 607 (5.0.12+; too few earlier games), adept 671, phoenix 559, oracle 831, tempest 959, colossus 1199, disruptor 799. **Observer changed:** 479 before 5.0.14, 399 from 5.0.14. Void ray 831 up to 5.0.10, 963 from 5.0.11. The table holds the measured spacing, so back-to-back units tile without overlap. | measured |
| 7 | MULE creator, caster rule (OQ-9) | Every MULE (8,770) names its orbital as creator (ability `CalldownMULE`): the caster of a MULE is exact. Scans and supply drops have no birth; the caster rule (most energy, then the lower tag) is needed for them only. | MULE exact |
| 8 | Townhall ability ids | Scelight names abilities from older balance data, so **names shift on recent builds**. Chrono is `ChronoBoostEnergyCost` up to 5.0.13 but `NexusMassRecall` on 77379–78285 and on 5.0.14–5.0.15, and `RavenRepairDroneHeal` on 71523. Raw ids: chrono 706 (60321), 714 (71523), 716 (74456–76811), 717 (77379–78285), 722 (81102–92440), 723 (93272–95841); recall 717 (76114–76811), 723 (81433–92440), 724 (93272–95841, no name in Scelight); Battery Overcharge 698 (84643–92440); on 5.0.14+ a nexus spell 732 on units and batteries (Energy Recharge). Terran names are stable (`CalldownMULE`, `ScannerSweep`, `SupplyDrop`). The energy model decodes by raw id per build range. | changed: raw ids |
| 9 | Scans and supply drops in the tracker | No trace. A supply drop shows only in `foodMade` (+8). | holds |
| 10 | Chrono | +50%: probes under chrono come 181 loops apart (780 pairs, 272 / 1.5). Duration **448 loops** (20 s game clock) from the command (1,257 of 1,546 estimates). | holds |
| 11 | Warp-in | `UnitInit` in **the same loop** as the `WarpGate` train command (29,142 of 29,153). The warp lasts 80–95 loops (near a nexus or gate) or about 256 (elsewhere). Cooldowns cannot be measured per gate; they come from the balance data. | offset 0 |
| 12 | Supply ledger | First `foodMade` + 8 per depot or pylon `UnitDone` + 15 per townhall `UnitDone`, minus both on death, **+ 8 per supply drop cast** (from the command, about 60 loops later): equal to `foodMade` on 99.1% of 118,023 samples; most of the rest are drop commands that were not cast. Depot 480 loops, pylon 400 loops (`UnitInit` → `UnitDone`). | holds, drops from commands |
| 13 | MULEs in `workersActiveCount` | **Not counted** (sample-to-sample change minus SCV births: median 0 without MULEs, −1 with them; 5,818 samples). | holds |
| 14 | Phase reach (OQ-15) | With the Zerg thresholds, T/P players reach Mid in 48–98%, Late in 8–78%, **End (89 workers) in 0–7%** of games per league: the End column is almost always n/a. | report |
| 15 | Decoding stops | 2 of 1,079 games (0.2%) have their last game event more than 30 s before the end. | measured |
| 16 | Start energy | An orbital casts its first MULE 2 loops after its morph ends at the earliest; a nexus chronos at loop 12 at the earliest: 50 at start. | holds |

## The 6:00 window (maintainer's question, 2026-12-15)

Is 6:00 the right end for the CC/Nexus uptime column, or do pros keep making workers to 8:00? Townhall uptime is worker production plus morphs, over finished townhalls that are not flying; a probe's time is cut at the previous probe of the same nexus (chrono). Medians per league.

## The 6:00 window: townhall worker production by minute

Player-games with 12 starting workers: 1079 of 1079. Uptime = worker-production loops / available townhall loops (finished, not flying), all townhalls of the player; a minute counts only for games still running at its end.

### Terran: median townhall uptime per minute (%)

| League | n | 1-2 | 2-3 | 3-4 | 4-5 | 5-6 | 6-7 | 7-8 | 8-9 | 9-10 | 10-11 | 11-12 | 12-13 | 13-14 | 14-15 |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 43 | 86 | 76 | 75 | 67 | 50 | 43 | 21 | 30 | 23 | 15 | 18 | 5 | 10 | 6 |
| gold | 32 | 90 | 71 | 64 | 67 | 59 | 38 | 37 | 35 | 29 | 21 | 22 | 18 | 18 | 13 |
| plat | 56 | 92 | 69 | 68 | 63 | 61 | 48 | 40 | 44 | 39 | 29 | 20 | 20 | 18 | 3 |
| dia | 84 | 94 | 83 | 78 | 76 | 59 | 50 | 42 | 39 | 31 | 19 | 18 | 12 | 11 | 8 |
| masters | 88 | 96 | 90 | 86 | 84 | 76 | 73 | 55 | 41 | 36 | 20 | 15 | 12 | 7 | 6 |
| GM | 84 | 97 | 95 | 92 | 88 | 80 | 67 | 49 | 27 | 23 | 17 | 18 | 19 | 12 | 19 |
| pro | 150 | 99 | 97 | 94 | 90 | 85 | 78 | 45 | 33 | 23 | 16 | 13 | 13 | 10 | 13 |

### Protoss: median townhall uptime per minute (%)

| League | n | 1-2 | 2-3 | 3-4 | 4-5 | 5-6 | 6-7 | 7-8 | 8-9 | 9-10 | 10-11 | 11-12 | 12-13 | 13-14 | 14-15 |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 37 | 79 | 57 | 45 | 37 | 46 | 33 | 34 | 24 | 14 | 34 | 0 | 0 |  |  |
| gold | 45 | 78 | 56 | 53 | 56 | 45 | 40 | 21 | 30 | 17 | 19 | 1 | 7 | 4 | 5 |
| plat | 63 | 76 | 74 | 77 | 61 | 49 | 35 | 33 | 27 | 19 | 18 | 6 | 0 | 6 |  |
| dia | 78 | 80 | 81 | 81 | 74 | 51 | 49 | 38 | 30 | 22 | 6 | 15 | 5 | 1 |  |
| masters | 87 | 80 | 94 | 83 | 72 | 73 | 52 | 27 | 21 | 20 | 15 | 6 | 10 | 16 | 1 |
| GM | 80 | 84 | 96 | 88 | 79 | 78 | 56 | 23 | 18 | 11 | 17 | 2 | 5 | 31 | 0 |
| pro | 150 | 84 | 100 | 92 | 86 | 84 | 51 | 28 | 21 | 19 | 11 | 10 | 0 | 0 | 0 |

### Window end: league separation of the uptime from 0:00 to the window end

Spearman rho with the player's MMR over the ladder player-games that lasted past the window end, and the pro and silver medians. The window that separates the leagues best is the one with the largest rho.

| Race | Window | n ladder | rho with MMR | silver | plat | masters | GM | pro |
|---|---|---:|---:|---:|---:|---:|---:|---:|
| Terran | 0:00-4:00 | 366 | 0.61 | 72 | 76 | 90 | 93 | 96 |
| Terran | 0:00-5:00 | 354 | 0.58 | 69 | 72 | 88 | 91 | 93 |
| Terran | 0:00-6:00 | 343 | 0.60 | 65 | 70 | 84 | 87 | 91 |
| Terran | 0:00-7:00 | 327 | 0.60 | 60 | 64 | 82 | 83 | 88 |
| Terran | 0:00-8:00 | 305 | 0.60 | 56 | 60 | 76 | 76 | 79 |
| Terran | 0:00-9:00 | 278 | 0.54 | 54 | 59 | 70 | 69 | 73 |
| Terran | 0:00-10:00 | 251 | 0.46 | 49 | 53 | 64 | 62 | 66 |
| Terran | 0:00-12:00 | 203 | 0.41 | 44 | 50 | 55 | 53 | 54 |
| Protoss | 0:00-4:00 | 361 | 0.51 | 60 | 77 | 86 | 91 | 93 |
| Protoss | 0:00-5:00 | 343 | 0.50 | 52 | 75 | 82 | 87 | 90 |
| Protoss | 0:00-6:00 | 317 | 0.53 | 51 | 68 | 80 | 85 | 88 |
| Protoss | 0:00-7:00 | 305 | 0.54 | 47 | 61 | 74 | 80 | 79 |
| Protoss | 0:00-8:00 | 273 | 0.52 | 47 | 58 | 66 | 71 | 70 |
| Protoss | 0:00-9:00 | 225 | 0.46 | 42 | 54 | 60 | 63 | 62 |
| Protoss | 0:00-10:00 | 188 | 0.42 | 41 | 51 | 54 | 55 | 56 |
| Protoss | 0:00-12:00 | 139 | 0.34 | 33 | 43 | 45 | 46 | 47 |

### When the worker count levels off

Median per league: workersActiveCount at 6:00, 8:00 and 10:00; the time of the first sample at 95% of the highest count before 14:00 (games that lasted 14:00); the time the player first had 60 workers.

| Race | League | n | workers 6:00 | 8:00 | 10:00 | 95% of peak at | peak | 60 workers at |
|---|---|---:|---:|---:|---:|---:|---:|---:|
| Terran | silver | 43 | 35 | 43 | 43 | 11:32 | 55 | 10:00 (30%) |
| Terran | gold | 32 | 38 | 46 | 51 | 12:30 | 61 | 10:21 (46%) |
| Terran | plat | 56 | 38 | 42 | 46 | 11:47 | 59 | 9:49 (39%) |
| Terran | dia | 84 | 41 | 50 | 54 | 11:04 | 64 | 8:34 (46%) |
| Terran | masters | 88 | 45 | 60 | 65 | 9:35 | 74 | 7:30 (64%) |
| Terran | GM | 84 | 47 | 61 | 64 | 10:32 | 71 | 7:05 (59%) |
| Terran | pro | 150 | 51 | 66 | 74 | 9:38 | 81 | 6:47 (79%) |
| Protoss | silver | 37 | 28 | 36 | 37 | 11:25 | 48 | 8:45 (10%) |
| Protoss | gold | 45 | 37 | 42 | 46 | 10:32 | 62 | 9:45 (35%) |
| Protoss | plat | 63 | 43 | 46 | 45 | 8:12 | 66 | 7:51 (22%) |
| Protoss | dia | 78 | 44 | 52 | 61 | 9:17 | 76 | 6:50 (35%) |
| Protoss | masters | 87 | 49 | 60 | 66 | 10:21 | 74 | 7:01 (63%) |
| Protoss | GM | 80 | 52 | 67 | 68 | 10:28 | 78 | 6:11 (55%) |
| Protoss | pro | 150 | 57 | 68 | 71 | 9:38 | 81 | 6:11 (86%) |

### Reading

- **Pros make workers at near full speed until about 7:00**, not 8:00. Pro townhall uptime is 85% (Terran) and 84% (Protoss) from 5:00 to 6:00, 78% and 51% from 6:00 to 7:00, then 45% and 28% from 7:00 to 8:00. Protoss pros reach 60 workers at 6:11 (median), Terran pros at 6:47; both reach 95% of their peak (about 81 workers) around 9:40, slowly, with the last few workers.
- **League separation is flat from 4:00 to 8:00.** Spearman ρ with MMR of the uptime from 0:00 to the window end: Terran 0.58–0.61, Protoss 0.50–0.54. It falls after 8:00 (Terran 0.46 at 10:00, Protoss 0.42), because every league has stopped making workers by then.
- **So 6:00 is not special, but it is inside the best range.** 7:00 would cover the pros' whole worker phase (Protoss ρ 0.54, the best by 0.01; Terran 0.60, as at 6:00). Differences of 0.01 are well inside the noise (about ±0.05 at n ≈ 300). Beyond 8:00 the column would measure when a player stopped, not how well they produced.
- **Choice for the maintainer:** keep 6:00 (simple, separates as well) or move to 7:00 (the end of the pros' worker phase). Until decided, S26 and S13 compute both (`TO6MIN`, `TO7MIN`).
- The Protoss medians from 1:00 to 2:00 are lower than the Terran ones (84% for pros): Protoss players often pause probes for 20 s or more around 1:30 (in one pro game, probes at 1:28 and 1:52 with supply 20/23). The spike's shortcut for chrono (a probe's time cut at the previous probe of the same nexus) counts an idle nexus before a chronoed probe as busy for up to 91 loops, so it overestimates Protoss uptime a little; the module models chrono exactly (S08).
