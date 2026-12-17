# Epic 23 — Version 4: Terran and Protoss against Zerg (production uptime and townhall energy)

Up to version 3.5.1 the module analyzes and ranks Zerg players only. Version 4 also analyzes the **Terran or Protoss opponent** in games against Zerg. It shows two things the module could not show before: how well the player used the **townhalls' energy** (MULEs, scans, supply drops, chrono boosts), and how much of the time the **production buildings were producing**. Each townhall gets thin lanes for worker production and energy: yellow while it holds 50 energy or more, red at 200, and a colored tick per cast. The production buildings follow, grouped by type. Each group has an aggregation bar and a text line above a collapsible list of its buildings, and a Terran add-on gets a lane directly under its building. The milestone table and the Supply Management rail work for Terran and Protoss too. Every number that separates skill gets league rankings for TvZ and PvZ, built from the Terran and Protoss opponents already in the benchmark corpus and from named pros. On the hub, the multi analysis moves into a collapsible section with race checkboxes and a ladder / customs / mixed filter.

Written for the maintainer, for the agent that writes the stories ([epic23-stories.md](epic23-stories.md)) and for the agents that implement them. The maintainer's hand-off is [epic23-prompt.md](epic23-prompt.md), restated in 0.1. Like Epic 22, this epic comes before its measurements. §2 holds what the code, the protocol definitions and the corpus files said on 2026-12-14; no replay was probed for it. Items marked *spike* are defaults that S01 (replay facts) or S14 (ranking research) confirm or change. Their results go into §2 (F-10 onward) and §4. The maintainer answered the open questions on 2026-12-14 (0.2, §4), picked five extra skill metrics for S14 to test (3.11) and added a replay page cleanup for all races (3.14, S28). On 2026-12-15 the maintainer turned the first pick into CC/Nexus uptime until 6:00, added an army uptime column to the milestones table, and chose red rectangles for production downtime (0.2).

## 0. Summary

- **Why.** The module rates Zerg only. Every ZvT and ZvP replay already holds a Terran or Protoss player with their own MMR. The benchmark corpus therefore has about 400 TvZ and 400 PvZ ladder player-games from silver to GM without a new download. The elite corpus adds 81 TvZ games of Clem, Maru and ByuN and 44 PvZ games of herO, ShoWTimE and MaxPax (F-6).
- **The replay does not record when production starts.** A trained unit's `UnitBorn` names its building (creator tag and ability, F-2) and marks the end of its production; the start is the birth minus the train time. Train times change between patches, so the module needs a train-time table per build (F-5). Protoss production also needs the chrono boost windows. Warped-in units come as `UnitInit`/`UnitDone` without a creator, so the warp gate that made a unit is modeled. The warp gate group's uptime is exact anyway (3.4).
- **Energy is not in the replay either.** It is modeled like queen energy (Epic 19): 50 at completion, 0.7875 per second, cap 200, 50 per cast. Casts come from MULE births and from ability commands. With several townhalls selected one of them casts, and the replay does not say which (F-3). If MULE births name their orbital, S01 can measure the game's rule on them.
- **Most of the module carries over.** The worker-count phases, the milestones, the command stream with selections, the energy timeline, the supply cap ledger, the rail look and the band tools all work for any race. The Zerg-only assumption sits in about ten places (F-1).
- **Ranking.** Milestones and Supply Management get TvZ and PvZ bands. Production uptime and energy get bands per phase where S14 finds that they separate leagues (rule: OQ-17).
- **Five extra skill metrics, picked by the maintainer for testing:** CC/Nexus uptime until 6:00, chrono efficiency, MULE wait, all-idle time per group, and production capacity against income (over and under 100%). The maintainer does not play Terran or Protoss, so these picks are a hypothesis. S14 measures them against the other candidates of 3.11, and the maintainer confirms or swaps them on that data (OQ-26).
- **Scope.** TvZ and PvZ only. Replays without a Zerg stay out of scope as today. The benchmarks use only builds with 12 starting workers (no 5.0.16).
- **Replay page cleanup (all races, S28).** The bottom details pane goes. Players, map, winners, length and date replace the "Replay ready:" line. The legend becomes a tip icon left of the timeline title, as on the hub. Apart from that the Zerg pages do not change.
- **Plan.** Replay facts and corpus lists → race-aware pipeline and page cleanup → structure lives and add-ons → townhall energy → train times → production intervals, warp gates, uptime, picked metrics → Supply Management and milestones for T/P → dump CLI and golden → ranking research → replay page → bands and ranking rows → hub and multi page → help and release 4.0.

### 0.1 The maintainer's decisions (from the hand-off)

| Topic | Decision |
|---|---|
| Version | 4 of the module. |
| Goal | Assess Terran and Protoss players: townhall energy usage and production uptime. |
| Kept for T/P | The milestones for workers and supply, and the Supply Management rail and lane. Both are ranked. |
| Not for T/P | The Larva spent lane (spending gap). The production lanes show the same thing. |
| Rails | All new rails are thin, like the queen inject lane. |
| Townhall energy | A yellow box while the energy is above 50, a red box at 200. The potential energy missed is computed per townhall and shown as text. Each ability used gets a colored tick on the rail, and hovering it names the ability. |
| Grouping | All townhalls first, one after the other. Then the buildings of one production type (e.g. Barracks), then the next type (e.g. Factory), and so on. Each production type sits in a collapsible container, so 12 barracks or 20 gateways do not bloat the page. Above the container: an aggregation bar (OR-ed) that shows the type's uptime at a glance, and a line of text. |
| Terran add-ons | An extra lane directly below the building's lane, with no space between them. If the add-on dies and the building lives, only the add-on lane stops. An add-on moved to another building (normal Terran build orders), or a building landed next to an add-on, ends the lane at one building and starts it at the other. The add-on's metric is its uptime: a reactor building that does not produce two units leaves the reactor unused, and that lowers the player's production uptime. |
| Ranking | T/P players are ranked: the milestone table, Supply Management as in Epic 21, and production and energy by game phase (Early, Mid, Late, End) where research supports it (this epic, S14). The epic also suggests other measures of skill (3.11). |
| Pro tier | Protoss: Stats, MaxPax, herO, ShoWTimE. Terran: Clem, Maru, ByuN. Download their games if needed. |
| Matchups | Only TvZ and PvZ. PvT and mirror matches are neither ranked nor analyzed in this version (ZvZ stays as it is). |
| Hub | "Open Replay..." and "Analyze Latest Replay" stay. The multi analysis goes into a collapsible section: target race checkboxes (Zerg, Terran, Protoss; at most two checked, Zerg by default, never none), filter radios (ladder, customs, mixed), and the button "Multi analyze replays". |
| Multi players | First player: the player of the checked race(s) with the most games. Second player: the one with the most games of the race of the second check, if one is checked. If only one race is checked: another player with the most games in the selected replays. |

### 0.2 The maintainer's answers (2026-12-14 and 2026-12-15)

| Topic | Decision | Where |
|---|---|---|
| Open questions | OQ-18, OQ-19, OQ-25 and OQ-26 answered as below; **every other default accepted**. | §4 |
| Pro tier | **Both:** every pro opponent in the elite corpus, plus downloaded replays of the named pros. | OQ-18, 3.10 |
| Builds for the benchmarks | **Only builds with 12 starting workers.** No 5.0.16 replays in the corpus lists, downloads or bands. | OQ-18, OQ-23 |
| Second player, one race checked | **Of the same race**, so that the two players can be compared. Another race must be checked to be tracked. | OQ-19 |
| Multi page tables of a T/P player | An **All** table and an **XvZ** table. Next to a Zerg player, each sits on the row of the Zerg player's All and ZvX table. Without a Zerg player: All, then XvZ. Ready for more matchups later. | OQ-25, 3.9 |
| Extra skill metrics | **Picked for testing:** CC/Nexus uptime until 6:00 (renamed on 2026-12-15, below), chrono efficiency, MULE wait, all-idle time per group, production capacity (over and under 100%). S14 measures them, and the other candidates, with data; the maintainer confirms or swaps. | OQ-26, 3.11 |
| Replay page cleanup (new story) | Drop the bottom details pane (debug, never used). Keep only Players, Map, Winners, Length and Played, in place of the redundant "Replay ready:" line. The legend moves to a tip icon left of "Larva pressure timeline", shown on hover or click as on the hub. | 3.14, S28 |
| Production downtime look (2026-12-15) | **Red rectangles** on every production lane, townhalls included: idle time is drawn red, as the Zerg 3-larva bars. | 3.8, OQ-31 |
| Milestones table (2026-12-15) | **Two new uptime columns**, higher is better: **CC uptime [%]** (Nexus for Protoss) until 6:00, and **Army uptime [%]** over the whole game. Not "workers before 6:00", which reads like a count. The first replaces the idle-and-pauses form of P1. The phase table keeps its uptime rows. | 3.7, 3.11, OQ-28 |
| Names in code and UI (2026-12-15) | **Race-neutral** names for classes, enums and dump columns; the words of the race only in the UI texts. | F-22, S11 |
| End of a T/P player's game (2026-12-15) | **The leave, or the last sample with supply if it comes first.** The time after it is the winner on the victory screen, or a player already wiped out. | F-22 |
| Supply drops (2026-12-15, revised the same day) | **Judged as a depot, by the cast:** cast outside a block, preventive; cast inside it, reactive. Drops that end no block stay out of the share, as depots that end none. A drop is still suboptimal play (the energy of a MULE for a missing depot; its one good use, holding an all-in, is not what the module analyzes): the tooltip calls it a macro error, and its tick on the orbital's energy lane is red-orange. | F-22, 3.5, 3.6 |
| Supply drop tick (2026-12-15) | **Red or orange, visible among the energy lane's other colors.** Dark red-orange (160, 40, 10), taller than the lane; the other ticks use no warm color. | 3.5 |
| Supply block start (2026-12-15) | When the unit **starts** training, not when it is queued. | F-22 |
| Supply drop timing (2026-12-15) | It lands **60 loops** after the cast; its 8 supply is lost with its depot. | F-22 |
| T/P supply golden (2026-12-15) | fificent's lines **added** without a gameplay review: the maintainer does not judge Terran play. | S11 |

## 1. Sources

- **Hand-off:** [epic23-prompt.md](epic23-prompt.md).
- **Precedents:**
  - [Epic 19](epic19-drones-and-queen-injects.md): queen energy, commands with selections, the caster choice.
  - [Epic 20](epic20-milestone-benchmarks.md): milestone bands; opponents ranked in the league of their own MMR.
  - [Epic 21](epic21-supply-blocks.md): the supply rail and bands per matchup.
  - [Epic 22](epic22-larva-rhythm.md): an epic written before its spike, phase bands.
  - [epic22-stories.md](epic22-stories.md): the stories layout.
- **Replay facts:** [knowhow/replay-tracker-facts.md](../knowhow/replay-tracker-facts.md), [knowhow/time-management.md](../knowhow/time-management.md). Also the s2protocol definitions in `parser-research/s2protocol/` and sc2reader's event docs in `parser-research/sc2reader/sc2reader/events/tracker.py`.
- **Game data:** Scelight's balance data: data files in `scelight/src-sc2-balance-data/hu/slsc2balancedata/r/`, API in `scelight/src-ext-mod-api/hu/scelightapi/sc2/balancedata/`.
- **Corpus:**
  - Player lists: `benchmark-data/tmp/bands-replays.tsv` and `milestone-replays.tsv`.
  - Elite exports with both players' names: `benchmark-data/exports/elite-7000-replays-full/*.json` (`analysis.players`).
  - Ladder exports with builds: `benchmark-data/exports/replays-mmr/*.json`.
  - Opponents' MMR and toon in the corpus snapshot, used by `benchmark-data/tools/milestone_bands.py` (`opponent_lines`).
- **Fixtures:**
  - TvZ: `benchmark-data/queensMoved/*.SC2Replay` and `benchmark-data/injectsQueued/*.SC2Replay`.
  - Zerg only: `benchmark-data/queens-scenarios/`.
- **Related plans:** [knowhow/plan-for-apm-categories.md](../knowhow/plan-for-apm-categories.md) (effective APM by category) and [epic16-income-efficiency-stats-plan.md](epic16-income-efficiency-stats-plan.md) (Zerg income efficiency). Neither is implemented.

## 2. What we know already

### F-1 The module is Zerg-only end to end

| Where | Zerg-only today | Needed for v4 |
|---|---|---|
| `ReplaySummaryService` | auto-open says `notZerg`; the matchup is built only for Zerg players (E20-S09) | matchups of T/P players (TvZ, PvZ) |
| `LarvaReplayAnalyzer`, `LarvaAnalysisReport` (1,593 and 859 lines) | per-player maps (supply, rhythm, phases, milestones) for Zerg players | a race per player; T/P analyses alongside |
| `supply/SupplyAnalyzer`, `SupplyEventCollector`, `SupplyBlockCauseClassifier` | `getZergPlayerIds()`; overlords and hatcheries as providers | depots, pylons, command centers, nexuses, supply drops |
| `LarvaAggregationRecordBuilder`, `LarvaAggregationGameRecord.getZergPlayers()` | records of Zerg players only | players by race |
| `LarvaEligibilityFilter`, `LarvaEligibility.NO_ZERG` | "no Zerg" exclusion; ladder flag | target races, filter |
| `LarvaTrackedPlayerSelector` | Zerg player-games per identity | the race rules of 3.9 |
| `LarvaMatchupBucket` (ALL, ZVP, ZVT, ZVZ), `LarvaGameKinds.matchupOf` | Zerg matchups | TVZ, PVZ |
| Band tools and band files | Zerg lists and keys | TvZ and PvZ lists and keys |
| `LarvaHubPageComp` | one "Ladder games only" checkbox | collapsible section, race checkboxes, filter radios |

**Already race-neutral:**

- `LarvaPhaseIntervalResolver` and `LarvaMilestoneCalculator`: phases and milestones from `workersActiveCount` and `foodUsed`.
- `LarvaGameClock`.
- `queens/ReplayCommandStream` and `SelectionModel`: every command with the active selection, including `CmdUpdateTarget*`.
- `queens/QueenEnergyTimeline`: regeneration, cap, spends and conflict counting.
- The cap-ledger approach of `supply/SupplyCapLedger`, and `SupplyUnits.isMaxed`.
- `LarvaRailStyle` and `LarvaBenchmarkTiers`.

### F-2 What the tracker records about Terran and Protoss (protocol and docs; to verify in S01)

| Event | What it gives | Use in this epic |
|---|---|---|
| `UnitBorn` | type, owner, position, **creator tag and creator ability**: fields of `SUnitBornEvent` in the s2protocol definitions (for example protocols 60196, 76114, 84643). The module already relies on them for larva (creator = hatchery) and eggs (`LarvaTrain`). | end of a trained unit's production, and its building; the MULE and its orbital (*spike*) |
| `UnitInit`, `UnitDone` | buildings and **warped-in units** (sc2reader: "units that enter the game unfinished (all buildings, warped in units) generate a UnitInitEvent"); **no creator** | structure lives, add-on construction, warp-in starts |
| `UnitTypeChange` | the new type; no player id (knowhow) | CC → Orbital Command or Planetary Fortress, Gateway ↔ WarpGate, `X` ↔ `XFlying`, add-on types (`BarracksReactor` ↔ `Reactor`). *Spike:* does a morph change type at its start or its end, and does a lift or a landing change the add-on's type in the same loop? |
| `UnitDied` | killer and position, no type | deaths of structures and add-ons |
| `PlayerStats` | every 160 loops: workers, food used and made, resources, income | phases, milestones, supply, spending (3.11) |
| — | **no energy, no production start, no queue** | modeled (3.2 to 3.5) |

sc2reader on births: "units that are born do not have events marking their beginnings ... The closest thing to it are the CommandEvent game events where the command is a train unit command."

### F-3 Ability commands: one caster, chosen by the game

- `queens/ReplayCommandStream` reads every `Cmd` and every `CmdUpdateTargetUnit`/`CmdUpdateTargetPoint` with the active selection, using the module's own selection model (E19-S11). The ability id comes from Scelight's balance data (`ICmdEvent.getCommand().getAbilId()`).
- Scelight's ability constants are `TimeWarp` (Chrono Boost; the name of the pre-4.0 ability, so current replays may use another id), `CalldownMULE`, `ScannerSweep` and `SupplyDrop`. Strategic Recall and Battery Overcharge have none. *Spike:* the ids per build.
- **One caster per spell**: when several casters are selected, one casts, and the replay does not record which (knowhow, queens). The queen attributor chooses by selection, affordability, distance, energy, then tag (`QueenSpendAttributor`). Townhalls do not move, so the candidates for the game's rule are "closest to the target" and "most energy".
- **Decoding stops:** Scelight stops decoding game events partway in some replays (knowhow: one ZvT pro game ends at 11:05 of 20:15). After the last game event, no cast is known.

### F-4 Energy game data

- Regeneration as for the queen: 0.5625 per Normal-speed second = **0.03515625 per loop** (0.7875 per game clock second), cap 200 (`QueenEnergy`). 50 energy take **1,423 loops (63.5 s)**.
- Start energy: 50 for an orbital when its morph ends and for a nexus at `UnitDone`; the starting nexus has 50 at loop 0 (*spike*).
- Every townhall spell costs 50 (*spike*, per build and ability).

### F-5 Train times change between patches

- Scelight's balance data gives each train command a time (`IEntity.getCostTime()`; S07 checks the unit). It is kept per version range, and the last range is **one file for every 5.0.x build**, so balance changes within 5.0.x are not in it.
- The time-basis rule ([time-management.md](../knowhow/time-management.md)): game-data durations are loop constants measured on replays. Train times are a table (unit × build range), so they become one measured resource file, cross-checked against the balance data (OQ-23).
- **Builds in the corpus:**
  - 1,042 of the 1,200 ladder exports are 5.0.x (5.0.14: 449, 5.0.15: 244); 158 are 3.16 to 4.12.
  - The elite corpus is 5.0.10 to 5.0.15.

### F-6 The corpus already holds Terran and Protoss players

Ladder ZvT and ZvP replays per league of the Zerg player (`bands-replays.tsv`, primary Zergs):

| | silver | gold | plat | dia | masters | GM | total |
|---|---:|---:|---:|---:|---:|---:|---:|
| ZvT | 45 | 31 | 61 | 93 | 69 | 99 | 398 |
| ZvP | 48 | 36 | 58 | 85 | 82 | 89 | 398 |

The T/P opponents get the league of their own MMR (MMR-Ranges season 69, by their region), as `milestone_bands.py` already does for ZvZ opponents. Their counts per league will differ a little from this table (S02).

Opponents of Serral and Reynor in the elite corpus (430 replays, builds 5.0.10 to 5.0.15, names from the exports, clan tags removed):

| | Named pros (hand-off) | Games | Other pros in the corpus |
|---|---|---:|---|
| TvZ (150 games) | Clem 57 (21 as Clem, 36 as LiquidClem), Maru 23 (incl. 3 as VITmaru), ByuN 1 | 81 | Cure 15, HeroMarine 15, Oliveira 12, Spirit 9, 18 more |
| PvZ (150 games) | herO 26, ShoWTimE 12, MaxPax 6, Stats 0 | 44 | Classic 24, MaNa 13, SKillous 9, Harstem 7, 53 more |

Tournament games are custom games without MMR, so the pros form their own tier, as for Zerg. Two PvZ games list Reynor as the Protoss: off-race games of the Zerg pros. They are left out.

### F-7 The replay page and the hub today

- **Replay page:**
  - One painted component (`LarvaTimelinePreviewComp`, 662 lines) holds every rail, grouped per player.
  - Rails are 16 px, lanes 6 px with a 4 px gap, and a loss is a black tick (`LarvaRailStyle`). Labels sit in a 280 px column.
  - Each feature has its own painter and tooltip class (`LarvaSupplyRailPainter`, `LarvaSpendingLanePainter`, `LarvaSupplyTooltipText`).
  - **No collapsible container exists** on any page, apart from the multi page's skipped-replays list (`[+]`/`[-]` button).
- **Replay page frame** (`LarvaReplayPageComp`):
  - The header line is `statusLabel`: "Replay ready: <file>", "Analyzing replay..." or "Replay could not be analyzed."
  - Below the buttons, a vertical `JSplitPane` holds the timeline on top and `detailsArea` at the bottom (the "sash"). `buildSummaryText` fills the details with:
    - the replay overview: replay, map, players, winners, length, played;
    - player totals, player phases and a hatchery breakdown;
    - a legend that is out of date (11 s and 29 s thresholds; ranking anchors gold to pro).

    `showBusy` and `showError` also write into it; it is the only place where the error reason is shown.
  - The timeline paints the title "Larva pressure timeline" (`LarvaTimelineModelBuilder.TITLE`), a subtitle and a mode label. The mode label shows a literal `LARVA_PERIOD-second`, a placeholder that was never filled. Under the time axis it paints three more legend lines (11 s, 29 s).
  - The dev command `page-text` prints the status line and the details (`LarvaDevReplayCommands`).
- **Hub** (`LarvaHubPageComp`):
  - Buttons: "Open Replay...", "Analyze Latest Replay" and "Multi Analysis...". The last has a "?" tip icon and the "Ladder games only" checkbox (on by default, not persisted, E17 OQ-8).
  - `MULTI_TIP_TEXT` must equal `help/larva-multi-tip.html`. The tip is Scelight's rich HTML content (`guiFactory.newRHtml( "Multi Analysis", … )`) behind a "?" icon; the replay page legend uses the same pattern (3.14).
  - The dev command channel drives the hub (`LarvaDevHubCommands`).
- **Multi players** (`LarvaTrackedPlayerSelector`):
  - Zerg player-games are counted per identity.
  - The first player is always tracked. The second needs at least 3 games and at least 20% of the eligible games.
  - Ties go to the latest game, then to the name.

### F-8 Fixtures

- Two TvZ replays of 2026-07-03:
  - `queensMoved/2026-07-03- - (Z)Scorpion VS (T)fificent.SC2Replay`: 5.0.16 (Epic 21 F-9: 8 starting workers, Terran 8/13).
  - `injectsQueued/2026-07-03 - (T)CookieMan VS (Z)Scorpion.SC2Replay`.
- No PvZ fixture and no Terran or Protoss scenario replay.

### F-9 Related plans

- **Effective APM by category** (agreed 2026-12-05, not implemented): per-phase actions by category. A skill metric for every race (3.11), but large enough for its own epic.
- **Income efficiency** (Epic 16 plan): Zerg only, not implemented.

### F-10 Births (S01, 2026-12-15)

Measured on 1,079 T/P player-games (the corpus of F-17) with `knowhow/epic23-tp-spike/TpReplayProbe`; details in [knowhow/epic23-tp-spike/README.md](../knowhow/epic23-tp-spike/README.md).

- Every trained unit's `UnitBorn` names its structure and a train ability: `BarracksTrain`, `FactoryTrain`, `StarportTrain`, `CommandCenterTrain` (also on orbitals and fortresses), `NexusTrain`, `NexusTrainMothership`, `GatewayTrain`, `RoboticsFacilityTrain`, `StargateTrain`.
- Not production: `CalldownMULE`, `CarrierHangar`, `AdeptPhaseShift`, `PurificationNovaTargeted`, hallucinations, changelings, the 16 beacons per player at loop 0, and the starting workers and townhall (no creator).
- Warp-ins: `UnitInit` in the same loop as the `WarpGate` train command (29,142 of 29,153); the warp lasts 80–95 loops near a nexus or gate, about 256 elsewhere. Warp gate cooldowns cannot be measured per gate; they come from the balance data.

### F-11 Morphs and transforms change type at their end

- CC → Orbital Command: the type change comes 559 loops after the command (95% of 1,735); CC → Planetary Fortress: 799 loops (606). Busy-other is `[change − 560, change)` and `[change − 800, change)`.
- Gateways transform to warp gates **without a command**, about 160 loops after the Warp Gate research's `Upgrade` event (median 162). Busy-other `[change − 160, change)`. WarpGate → Gateway (6 times): 159 loops after the command.

### F-12 Add-ons change type one loop after a lift or landing

- Detach (`BarracksReactor → Reactor`): 1 loop after the building's lift (1,490 of 1,570), never in the same loop.
- Attach (`Reactor → BarracksReactor`): 0 or 1 loop after the landing (1,148 of 1,230).
- Pairing: type changes within 1 loop, then position. An add-on dies alone 475 times, with its building in the same loop once.

### F-13 Townhall abilities: names shift, raw ids do not

- Every MULE (8,770) names its orbital as creator: the MULE's caster is exact. Scans and supply drops leave no tracker trace; they need the caster rule.
- Scelight names abilities from older balance data. **Chrono** is `ChronoBoostEnergyCost` up to 5.0.13, but `NexusMassRecall` on 77379–78285 and 5.0.14–5.0.15, and `RavenRepairDroneHeal` on 71523. **Recall** has no name on 5.0.14+.
- Raw `abilLink` (command index 0):

| Ability | 60321 | 71523 | 74456–76811 | 77379–78285 | 80188 | 81102–92440 | 93272–96883 | 97364–98310 |
|---|---|---|---|---|---|---|---|---|
| Chrono Boost | 706 | 714 | 716 | 717 | 718 | 722 | 723 | 724 |
| Strategic Recall | | | 717 (76114+) | 718 | 719 | 723 | 724 | 725 |
| Battery Overcharge | | | | | 695 | 698 | | |
| Energy Recharge (unit or battery target) | | | | | | | 732 | 733 |

S06 added build 80188 and the recall ids of 77379–80188 (the spike table had missed them). **2026-12-17 (bug report, 5.0.17):** 5.0.16 (97364) moved every nexus id up by one; the open last range made 5.0.16+ chrono boosts read as recalls (0 chronos, up to 62 "recalls" per player) until the 97364 column was added. Measured on 13 Protoss players of 97364 and one of 98310 (5.0.17). Check each new base build with the production dump's `#cast` rows and `unknownSpellIds`. A right-click ("smart" command, raw id −1) with nexuses selected and a rally (107) are no spells.

- Terran names are stable on every build: `CalldownMULE`, `ScannerSweep`, `SupplyDrop`. The energy model decodes Protoss spells by raw id per build range; a nexus spell on a friendly structure with an unknown id is counted, not guessed.
- Start energy: the first MULE comes 2 loops after a morph ends at the earliest, the first chrono at loop 12: 50 at start, as F-4.

### F-14 Train times: balance data minus one loop

- Births of one unit from one building come **balance-data time − 1 loop** apart: SCV and probe 271, marine 399, marauder 479, tank and cyclone 719, ghost 639, viking 671, thor and banshee 959, battlecruiser and carrier 1439, immortal 879, adept 671, phoenix 559, oracle 831, tempest 959, colossus 1199, disruptor 799.
- Changes within 5.0.x: observer 479 → 399, void ray 831 → 963, stalker from a gateway 671 → 607, and more. **Corrected by F-20:** the version labels here were wrong, and S08's corpus run found three more changes.
- The table holds the measured spacing, so back-to-back units tile without a conflict.
- Chrono: probes under chrono come 181 loops apart; a chrono lasts **448 loops** (20 s game clock) from the command (1,257 of 1,546 estimates).

### F-15 Supply for Terran and Protoss

- Ledger: first `foodMade`, + 8 per depot or pylon `UnitDone`, + 15 per townhall `UnitDone`, minus both on death, **+ 8 per supply drop cast**. Equal to `foodMade` on 99.1% of 118,023 samples; most of the rest are drop commands that were not cast.
- Depot 480 loops, pylon 400 loops from `UnitInit` to `UnitDone`.

### F-16 Workers and phases

- MULEs are **not** in `workersActiveCount` (5,818 samples).
- With the Zerg thresholds, T/P players reach Mid in 48–98%, Late in 8–78% and **End (89 workers) in 0–7%** of games per league: their End column is almost always n/a.
- Scelight stops decoding game events early in 2 of 1,079 games (0.2%).

### F-17 The T/P corpus (S02)

`benchmark-data/tools/production_bands.py list` writes `benchmark-data/tmp/tp-replays.tsv`: 1,079 player-games, 779 ladder and 300 pro; 21 ladder replays skipped (opponent region not in MMR-Ranges). Every game has 12 starting workers (builds 60321 to 95841).

| Bucket | silver | gold | plat | dia | masters | GM | pro | total |
|---|---:|---:|---:|---:|---:|---:|---:|---:|
| TVZ | 43 | 32 | 56 | 84 | 88 | 84 | 150 | 538 |
| PVZ | 37 | 45 | 63 | 78 | 87 | 80 | 150 | 541 |

Bronze has one game per bucket and is dropped. The pro games name the player by race (`@Terran`, `@Protoss`): the elite manifest has no opponent names. The downloads of named pros are not done yet.

### F-18 The 6:00 window (maintainer's question, 2026-12-15)

Townhall uptime (worker production and morphs, over finished townhalls that are not flying), median per league and minute, from the spike; tables in the spike README.

| Minute | 4–5 | 5–6 | 6–7 | 7–8 | 8–9 |
|---|---:|---:|---:|---:|---:|
| Terran pro | 90 | 85 | 78 | 45 | 33 |
| Terran silver | 67 | 50 | 43 | 21 | 30 |
| Protoss pro | 86 | 84 | 51 | 28 | 21 |
| Protoss silver | 37 | 46 | 33 | 34 | 24 |

- Pros make workers at near full speed **until about 7:00**: Protoss pros reach 60 workers at 6:11, Terran pros at 6:47 (medians).
- ρ with MMR of the uptime from 0:00 to the window end is **flat from 4:00 to 8:00** (Terran 0.58–0.61, Protoss 0.50–0.54) and falls after 8:00 (Terran 0.46 and Protoss 0.42 at 10:00).
- 6:00 is not special but inside the best range; 7:00 covers the pros' whole worker phase and separates as well. **The maintainer chooses** (6:00 or 7:00); S26 and S13 compute both until then.

### F-19 Structures and energy on the corpus (S05, S06, 2026-12-15)

`LarvaProductionDumpCli --list benchmark-data/tmp/tp-replays.tsv --players-only` over the T/P corpus (1,077 player-games analyzed, 38 s):

- **Add-ons:** none without a building. On 60 Terran games: 73% built in place, 22% paired by a landing within 1 loop, 5% by position only (F-12's 7% of attaches outside the window).
- **MULE creator:** in a burst of MULEs from several orbitals the creator does not always name the caster (one orbital named on 4 MULEs in 36 loops from 190 energy). The module keeps the creator when it can afford the MULE, else applies the caster rule: 505 MULEs reassigned (about 3.8%); 9 energy conflicts left in 7 games.
- **Commands not cast** (no selected townhall could afford them): 190 Terran in 48 games, 130 Protoss in 65 games. Unknown nexus spells: 0.
- **Game events end early** (more than 60 s before the replay end): 9 player-games (0.8%; 3 Terran, 6 Protoss). Their casts stop there and they stay out of the energy bands. This replaces F-16's 2 of 1,079, which used another criterion. **Since F-22's end rule: 0** (1 with the leave alone). They were players on the victory screen, not decoding stops: the check now compares with the player's end.
- Two replays whose players share a name are not analyzed: the report's maps are keyed by player name.

### F-20 Production on the corpus (S07–S10, 2026-12-15)

`LarvaProductionDumpCli --list benchmark-data/tmp/tp-replays.tsv` over the T/P corpus (1,077 player-games, 39 s). The base build → version map comes from the replay headers (in `knowhow/epic23-tp-spike/train-time-overrides.txt`).

- **Train times** (upper bound: on a building without a reactor a unit takes at most the loops since the previous birth there, chrono counted 1.5):

  | Unit | Balance data | Measured | From |
  |---|---:|---:|---|
  | Void ray | 831 | 963 | 5.0.9 (87702); F-14 said 5.0.11 |
  | Raven | 959 | 767 | 5.0.11 (89634); still 959 on 5.0.10 |
  | Observer | 479 | 399 | 5.0.13 (92028); F-14 said 5.0.14 |
  | Sentry (gateway) | 591 | 511 | by 5.0.13; placed at 92028, the change itself not pinned |
  | Mothership | 2559 | 1999 | by 5.0.12; placed at 91115, not pinned |
  | Stalker (gateway) | 671 | 607 | 5.0.14 (93272) |

- **Intervals:** 104,439 Terran and 38,083 Protoss. Conflicts **0.04%** Terran (46 in 8 games) and **0.10%** Protoss (39 in 18 games), down from 0.18% and 0.32% before the corrections. What is left: chrono not seen (probes 181 loops apart without a known chrono), and 3 Terran games where a barracks landed without a land command and built its add-on later, so the add-on paired with a neighbor.
- **Land-and-build:** a building that lands and starts an add-on in the same loop has no land command, so its position is unknown; it now takes the add-on (only an exact position beats it).
- **Warp-ins:** 29,153, all with a warp gate alive; 11 without a command (0.04%).
  - 335 (1.2%) had no ready warp gate in the command's tracked selection, which misses warp gates now and then: the module takes the longest-ready of all (OQ-10's "else").
  - **A warp-in killed while warping in frees its warp gate at its death** (417 warp-ins). Seen twice in pro games: 4 and 7 zealots killed during the warp, then 4 and 5 high templar on the same warp gates within 100 loops.
  - Warp gate conflicts: 499 → **21** (0.07%, 18 games).
- **Uptime, median per league** (silver → pro):

  | | Terran | Protoss |
  |---|---|---|
  | CC/Nexus uptime 0:00–6:00 | 63 → 91% | 44 → 87% |
  | the same to 7:00 | 60 → 87% | 42 → 78% |
  | Army uptime, game | 42 → 62% | 35 → 53% |
  | Reactor slots, game | 36 → 54% | — |
  | Group all-idle, game (lower is better) | 51 → 23% | 54 → 48% |

  Every column moves steadily from silver to pro; the Protoss group all-idle barely moves (relevant for P4 in S14). To 6:00 spreads the leagues a little more than to 7:00 (F-18).

### F-21 Skill metrics on the corpus (S26, 2026-12-15)

Measured on the probe output (`knowhow/epic23-tp-spike/`, tools `collrate`, `research`, `costdelta`) and on `LarvaProductionDumpCli --list benchmark-data/tmp/tp-replays.tsv --players-only` (1,077 player-games, `skill` and `skillgame` lines).

- **`PlayerStats` collection rates are per game clock minute** (1,344 loops). The rates integrated over 1:00–4:00 against what the player got (bank + used + in progress + lost): a median of 1,358 loops per rate unit for minerals and 1,378 for gas (2:00–8:00: 1,408 and 1,586, since research is not in those tallies). Income = Σ rate × `LarvaGameClock.loopsToMinutes`, linear between samples.
- **Research times** (command → `Upgrade` event, without chrono): Normal-speed seconds × 16, **no −1** (unlike train times). The balance data holds except for the Forge, which 5.0.11 (89634) shortened: levels 1/2/3 take 2,720/3,240/3,760 loops (were 2,880/3,440/4,000). Air weapons and armor keep 2,880/3,440/4,000. The table also says which structure researches what (`researchAt.`).
- **Unit costs** (minerals/gas; `cost.` in the table, evidence in the overrides file), from single-type `PlayerStats` sample pairs. Changes within the corpus: cyclone 150/100 → 125/50 (5.0.12) → 150/100 (5.0.14); immortal 275/100 → 250/100 (5.0.14); liberator 150/150 → 150/125 and raven 100/200 → 100/150 (5.0.11); viking 150/75 → 125/75 (5.0.15); void ray 250/150 → 200/150 (5.0.2) → 250/150 (5.0.9); warp prism 200 → 250 (4.10, weak); mothership 400/400 → 300/300 (5.0.12) → 400/400 (5.0.14). Every produced unit of the corpus has a cost.
- **Default units** (a building that produced nothing, P5): the group's most produced unit: SCV, marine, hellion, medivac; probe, zealot, immortal, void ray.
- **Research intervals:** 2,613 in 482 Protoss games; 84 conflicts (3.2%, 69 games), most likely chrono the module does not see; none without a structure.
- **League medians** (silver → pro; Terran / Protoss):

  | Metric | Terran | Protoss | Trend |
  |---|---|---|---|
  | P1 CC/Nexus uptime 0:00–6:00 | 63 → 91% | 44 → 87% | steady |
  | P1 pauses ≥ 2 s to 6:00 | 8 → 8 (10–11 between) | 6 → 9 | **flat** |
  | P1 pauses ≥ 5 s to 6:00 | 6 → 3 | 5 → 5 | Terran only |
  | Army uptime, game | 42 → 62% | 35 → 53% | steady |
  | P2 chrono efficiency, game | — | 89 → 89% (86–91) | **flat** |
  | P2 without research | — | 87 → 90% | flat |
  | P3 MULE wait / chrono wait, game | 40 → 20 s (GM 17) | 58 → 40 s | steady |
  | P3 MULE-only wait | 44 → 34 s | — | weaker |
  | MULE share of orbital casts | 73 → 61% | — | pros scan more |
  | P5 production capacity, game | 139 → 115% (GM 95) | 122 → 129% | mixed |
  | P5 production capacity, Mid | 138 → 92% | 136 → 100% | toward 100% |
  | SQ, game | 78 → 143 | 81 → 131 | steady |
  | Unspent, game | 1,094 → 429 | 545 → 540 | Terran only |
  | Third townhall placed | 6:08 → 2:42 | 7:01 → 3:52 | steady |
  | Townhalls at 6:00 | 2 → 3 | 2 → 3 | coarse |
  | Army supply at 8:00 | 29 → 67 | 22 → 51 | steady |

  For S14: chrono efficiency and the P1 pauses barely move with league, so they will likely fail the rated-set rule (OQ-17); P5 in Mid moves toward 100% (pros near 100%), which favors ranking its distance from 100% or the pro median; SQ, the third townhall, army supply and the energy waits move steadily.

### F-22 Supply Management on the corpus (S11, 2026-12-15)

Measured with `LarvaSupplyBlockDumpCli --with-terran-protoss --list benchmark-data/tmp/tp-replays.tsv` (1,077 player-games; the two same-name games are skipped).

- **Ledger:** the first sample's `foodMade`, + 8 per depot or pylon `UnitDone`, + 15 per townhall `UnitDone`, + 8 per supply drop 60 loops after the modeled cast on a living depot, minus each on death (a depot takes its drops with it). Equal to `foodMade` on **99.97%** of about 116,000 samples; 1,056 players have no mismatch. All 35 mismatches are Terran, spread over 11 builds.
- **Block edges:** 90% of block starts are a unit start (a production interval start of a supply-costing unit, or a warp-in), 9% a loss, 1% the middle of a sample interval. 83% of blocks end at a cap raise (1,752 depots or pylons, 230 townhalls, 160 supply drops), 15% at freed supply.
- **Causes:** 2,282 forgotten, 214 providers lost at home, 63 townhalls lost, 21 providers lost far from home; 1,015 opening blocks and 880 maxed zones.
- **Supply drops** are 225 of 1,234 Terran block-ending providers (18%); 98% of them are cast after the block began. **A drop is judged as a depot, by its cast** (maintainer, 2026-12-15, revising the same day's "never preventive"): cast outside the block, preventive (green); cast inside it, reactive (red). 5 block-ending drops are preventive, cast 6 to 44 loops (0.3–2.0 s) before the block. The tooltip judges drops with the depots ("look reactive (the supply drop was cast 3 s after the block began)") and adds that a drop is a macro error ("the drop is a macro error: the energy of a MULE"). The orbital's energy lane shows it too: the drop's tick is red-orange (3.5).
- **Preventive share** (pooled, silver → pro): Terran 23 / 37 / 47 / 49 / 67 / 65 / 78% (with drops never preventive, the rule it replaced: 23 / 37 / 45 / 49 / 66 / 64 / 77%), 31 / 55 / 58 / 60 / 81 / 84 / 87% with depots only; Protoss 25 / 48 / 61 / 73 / 67 / 76 / 70%.
- **Drops outside blocks:** 220 of the 445 modeled drop casts land outside every block. They are preventive (maintainer) and, like depots that end no block, stay out of the share. 56 of 150 pros cast at least one drop (80 in all). Counted as macro errors in the share's denominator, Terran would read 15 / 27 / 36 / 40 / 59 / 55 / 71%; not taken.
- **Blocked time** per game (median): Terran 76 s in silver, 25–33 s from gold on; Protoss 0–28 s, with no clear trend. It is not a skill signal; the preventive share is.
- **Opening block:** Terran about 14 s in every league, Protoss 12–14 s.
- **A T/P player's game ends at the leave, or at the last sample with supply if that comes first** (maintainer, 2026-12-15; `TerranProtossReplayAnalyzer.leaveLoopOf` and `endLoopOf`, `TerranProtossPlayerAnalysis.getEndLoop`, the `endLoop` column of the production dump's player line). Phases, structures, energy, production, research and the skill windows all stop there. The game writes a last `PlayerStats` sample, off the 160-loop grid, when the game ends for a player. Over the 1,077 players (a throwaway probe of every player's leave, last sample and last unit event):
  - 749: the last sample is at the player's own leave;
  - 315: it is at the **opponent's leave**, and the player stays on the victory screen after it (median 37 loops). Units keep training there: in 9 games for minutes (a pro kept building for 8 minutes after the Zerg left at 6:26; in one game the Zerg left at loop 6, in another at 1:26);
  - 5: wiped out, with empty samples after the last one with supply (one for 5,500 loops);
  - 8: defeated, with the last sample 34–107 loops before the player's own leave.
- **Correction:** the "tracker streams that stop early" reported here before (8 games, "Scelight's decoding") are the 9 games of the opponent's early leave above: the samples stop at the game's end, and the unit events after it are the winner playing on alone.
- **Effect on the production dump** against the leave-only rule: 328 ends move (median 38 loops). The army uptime over the game moves in 301 players, by more than 1 point in 40 and more than 5 in 9 (up to 46 points, the games played on after the opponent left). The CC/Nexus uptime until 6:00 moves in 22, by more than 1 point in 8: short games, because a unit still training at the end has no birth before it and is left out (a 3:46 game loses 9 points), the same as for a player who leaves. A game that ends at loop 6 has no uptime at all.
- **For S14:** leave games that end very early (the two above at 0:00 and 1:26) out of the bands.
- **Golden:** `GOLDEN_SUPPLY_RUN` passes `--with-terran-protoss`; `epic21-supply.txt` gained fificent's 6 lines (1 player, 5 zones, additions only; maintainer, 2026-12-15).
- **Maxed time** for the production states now comes from the rail's maxed zones (OQ-6's one rule) instead of the raw samples. Against S26's dump the uptimes move by a median of −0.15 points (p95 1.0, max 3.2) in 196 games, from the sharper zone edges. A maxed zone that lasts to the last sample runs to the player's end.
- **Names** (maintainer, 2026-12-15): the classes and the dump hold race-neutral names, the UI the words of the race (`LarvaSupplyVocabulary`). `OverlordTiming` → `ProviderTiming` (`Finished`, `Killed`, `linesOf`), `OverlordEgg` → `ProviderLine`, `EggEvent` → `UnitEvent`; causes `SCOUT_OVERLORD_LOST` → `PROVIDER_LOST_FAR`, `OVERLORD_LOST_AT_HOME` → `PROVIDER_LOST_AT_HOME`, `HATCHERY_LOST` → `TOWN_HALL_LOST`; losses `OVERLORD`/`OVERLORD_EGG` → `PROVIDER`/`PROVIDER_BUILDING`; the start edge `EGG` → `UNIT_START`; `getPreventiveProviders`, `getBlockEndingProviders`, `SupplyBlock.getProviderLines`, `SupplyAnalyzer.analyzeZergPlayer`. The supply dump's columns `preventiveProviders`, `blockEndingProviders`, `providers` (a supply drop's line ends in `D`). The Zerg supply golden changed by these tokens only: 35 lines, the old golden with the token map applied is byte-equal to the new one; `supply_bands.py` reads the new columns and writes the same bands. The forget dump keeps its column names (Zerg only).


### F-23 The production dump on the corpus (S13, 2026-12-15)

Measured with `LarvaProductionDumpCli --list benchmark-data/tmp/tp-replays.tsv --players-only` (1,077 player-games; the two games whose players are all named `llllllllllll` have no T/P analysis, F-22).

- **Production conflicts** (more overlapping intervals than slots): 85 in 26 games, 0.06% of 141,415 production intervals. One game holds 28 of them. **Warp conflicts** (more warp-ins than ready warp gates): 21 in 18 games, 0.07% of 29,153 warp-ins. Per build, the highest rate is 0.31 conflicts per game (95841) and 0.30 (93333). Near 0, as 0.4 assumed: no change to the model.
- **Unaffordable commands** (a cast without the energy for it, kept by the caster rule's fallback): 320 in 113 games (0.3 per game). MULEs without a caster that could afford them: 69 in 9 games; energy conflicts: 9.
- **Births without a structure** (a trained unit whose creator is not a known production structure): 1,107 in 242 games, 1.03 per game; one game holds 94. These units are left out of the intervals.
- **Warp-ins** without a warp-in command: 11; without a ready warp gate: 28 (the longest-ready of all is used, F-20).
- **Unknown** spells, train times and cooldowns: none. Train times are measured, not taken from the table's fallback, in every game. **Early decoding stops: none** (since F-22's end rule).
- **Golden:** `test/golden/epic23-production.txt` over the two TvZ fixtures and the two PvZ tournament fixtures in `benchmark-data/tp-fixtures/` (`ant TEST_GOLDEN_PRODUCTION`). S14 added two columns to the skill line (`energyMissed`, `townhallLoops`); the golden changed only there. The maintainer still reviews it, and S03's own ZvP fixture and the scenario replays with `ground-truth.txt` are not played yet: the scenario check waits for them.

### F-24 Ranking research (S14, 2026-12-15)

Measured with `production_bands.py research` over the production dump of `tp-replays.tsv` (`benchmark-data/tmp/epic23-dump-s14.csv`); every table is in [tp-ranking-research.md](../benchmark-data/exports/tp-ranking-research.md). 1,024 player-games, 783 ladder games with the T/P player's MMR.

- **Short games:** 53 games end before 4:00 for the T/P player and are left out (the multi analysis's minimum). The 0:00–6:00 window counts only when the game lasts to 6:12, so a worker in training at 6:00 has its birth. Games ending between 4:00 and 7:00 read 55–66% CC/Nexus uptime against 75% for longer games: partly the missing births, mostly all-ins that stop making workers on purpose.
- **Rated by the rule** (medians improve silver → pro with at most one other step, |ρ| ≥ 0.30 in the right direction):

| Metric | Terran (ρ) | Protoss (ρ) |
|---|---|---|
| Worker production | Early +0.60, Mid +0.47 | Early +0.49, Mid +0.42 |
| Army production | Early +0.51, Mid +0.48, Late +0.36 | Early +0.32, Late +0.31 (Mid +0.28) |
| Reactor slots | Early +0.50, Mid +0.37 | – |
| CC/Nexus uptime 0:00–6:00 (P1) | +0.60 | +0.55 |
| Army uptime over the game | +0.50 | +0.36 |
| MULE wait (P3, any cast) / Chrono wait | Early −0.55, Mid −0.47, Late −0.32 | Early −0.43, Mid −0.48, Late −0.42 |
| Production capacity (P5), distance from the pro median | Early −0.34, Mid −0.48 | Early −0.41, Mid −0.39 |

- **Not rated:** worker production in Late (players stop making workers: OQ-14); energy missed (the median is 0 in nearly every league and phase: an orbital or nexus seldom sits at 200, although ρ is −0.38 to −0.51); chrono efficiency (P2: 89–99% in every league, ρ −0.02 to +0.13, with or without research); group all-idle (P4) for Protoss (ρ −0.06 to −0.22), and for Terran it repeats army production (ρ −0.86 to −0.93 with it); production capacity as a ratio (two-sided) and as the distance from 100% (rated only in Mid); the pause counts of P1 at 1, 2 and 5 s (ρ −0.35 to +0.17; the uptime carries the signal).
- **Variants:** P1 0:00–7:00 separates the leagues as well as 6:00 (ρ +0.61 / +0.55): 6:00 stays. P3 any cast beats MULE only (MULE only fails in Late: ρ +0.06). P5 from the pro median beats 100% (in Early the pros sit at 63–67%, far below 100%); with townhalls and army only are alike.
- **Candidates:** spending quotient and unspent resources are rated in every phase for both races (|ρ| 0.49–0.66) and do not repeat a rated metric (highest ρ with one 0.76). The third townhall time (ρ −0.48) and army supply at 8:00 (+0.42 / +0.40) are rated too; the third townhall is already a milestone.
- **Recommendation (provisional, for the maintainer):** P1 **keep** (until 6:00, pauses unranked). P2 **swap for chrono wait**: the row is already in the Protoss table, and chrono efficiency stays a value without a ranking. P3 **keep**, any cast. P4 **show without a ranking**: the value stays on the group lines and in the table. P5 **keep**, ranked by the distance from the pro median, townhalls included, Early and Mid. Unspent resources is the strongest unpicked candidate: a fifth ranked row if the maintainer wants one.

## 3. Design

Items marked *spike* are defaults that S01 or S14 may change; §2 and §4 get the measured values.

### 3.1 Scope: who is analyzed

- **Replay page:**
  - Every 1v1 with a Zerg player, as today. **New:** its Terran or Protoss opponent gets a T/P section.
  - ZvZ is unchanged. Replays without a Zerg show today's message. Team games: no T/P section (OQ-1).
  - The Zerg section comes first, then the T/P section (OQ-2).
- **Multi analysis:**
  - Zerg players as today (ZvP, ZvT, ZvZ).
  - Terran players in TvZ games, Protoss players in PvZ games.
- **Benchmarks:** TvZ and PvZ only, builds with 12 starting workers only (OQ-18).
- **Zerg output does not change**, except for the page frame of S28 (header line, no details pane, legend tip), which changes for all races. The Zerg rails and tables and the Zerg goldens stay byte-equal through every story (S04 first). So do the pixel references, except for S28's reviewed diff if the removed painted lines move the phase table.

### 3.2 Production model

**Groups** (display order) and what they produce:

| Race | Group | Structure types | Produces |
|---|---|---|---|
| Terran | Townhalls | CommandCenter, OrbitalCommand, PlanetaryFortress (and their flying types) | SCVs |
| Terran | Barracks | Barracks (+ flying) | marines, marauders, reapers, ghosts |
| Terran | Factory | Factory (+ flying) | hellions, mines, cyclones, tanks, thors |
| Terran | Starport | Starport (+ flying) | vikings, medivacs, liberators, ravens, banshees, battlecruisers |
| Protoss | Townhalls | Nexus | probes (and the mothership) |
| Protoss | Gateways | Gateway and WarpGate in one group | gateway units |
| Protoss | Robotics Facility | RoboticsFacility | robo units |
| Protoss | Stargate | Stargate | air units |

Within a group, buildings are ordered by completion. Research buildings (Engineering Bay, Armory, Forge, Twilight Council, …) are not production groups; see 3.11 and S27.

**Definitions**

- **Life** of a structure: from its `UnitDone` (loop 0 for the starting townhall) to its `UnitDied`, the player's leave or the replay end. A structure that never finished is not shown.
- **Production interval** of a unit: `[birth − train loops, birth)`. The birth is a `UnitBorn` whose creator is the structure and whose creator ability is a train ability. Expected ability names: `BarracksTrain`, `FactoryTrain`, `StarportTrain`, `CommandCenterTrain`, `NexusTrain*`, `GatewayTrain`, `RoboticsFacilityTrain`, `StargateTrain` (*spike*: the full list from the corpus).
  - Not production: MULEs (they are energy, 3.5), interceptors, auto-turrets, phase shifts and other ability spawns.
  - Protoss: train loops are stretched by chrono boost (3.4).
- **Slots:** 1, plus 1 while a finished reactor is attached (3.3). An interval goes into a free slot, the main slot first. More overlap than slots is a **conflict**: the interval is kept, and the dump counts it. S01 and S13 measure conflicts; the target is near 0.
- **States of the main slot:**
  - **producing:** inside a production interval;
  - **busy-other:** morphing (CC → Orbital Command or Planetary Fortress), transforming (Gateway ↔ WarpGate) or building an add-on. Counts as busy (OQ-4);
  - **flying:** not available, neither busy nor idle (OQ-3);
  - **idle:** everything else.
- **Uptime** = busy slot-loops / available slot-loops, over a structure, a group or a phase.
  - Available = life minus flying, per slot.
  - Loops inside a MAXED supply zone are not available: nothing can be built. Loops in a supply block count as idle, since the block is the player's mistake and already shows on the supply rail (OQ-6).
- **Worker production** is the uptime of the townhall group. **Army production** is the uptime of all other groups together, reactor slots and warp gates included (OQ-14).
- **Group bar (OR):** the union of the busy intervals of a group's buildings. It is on while at least one building of the group is busy (hand-off). **All-idle time:** the group's available time with no building busy.
- **Phase:** a building-loop belongs to the player's phase at that loop (3.7).
- Cancelled units are invisible: their time counts as idle, a rare and conservative error.

### 3.3 Terran add-ons

- **Types:** `BarracksReactor`, `BarracksTechLab`, `FactoryReactor`, `FactoryTechLab`, `StarportReactor`, `StarportTechLab`; detached: `Reactor`, `TechLab`.
- **Built:** the add-on's `UnitInit` comes next to its building. The building is busy-other until the add-on's `UnitDone`, death or cancel.
- **Pairing** (*spike*):
  - A lift (`X` → `XFlying`) and the add-on's `XReactor` → `Reactor` happen in the same loop.
  - A landing (`XFlying` → `X`) and the add-on's `Reactor` → `XReactor` happen in the same loop.
  - Several changes in one loop are paired by position: the building from its `UnitInit` or the target point of its last land command, the add-on from its `UnitInit`. Fallback: position only.
- **Lanes:** the add-on lane sits directly under its building's lane, with no gap (hand-off).
  - The **reactor** lane is the second slot: producing or idle.
  - The **tech lab** lane shows presence only (OQ-5).
- **Moves and losses:**
  - An add-on dies: its lane ends with a loss tick, and the building lane goes on.
  - The building lifts or dies: the add-on lane ends.
  - Another building lands on the add-on: a new add-on lane starts under that building.
- **Reactor uptime:** the second slot's busy / available loops. It is part of the building's and the group's uptime, so "a reactor building that does not produce two units lowers the uptime" holds by construction.

### 3.4 Protoss: gateways, warp gates and chrono boost

- **Gateway production** before warp gates works like Barracks: births with the gateway as creator.
- **Transform** Gateway → WarpGate (and back) is busy-other while it lasts (*spike*: its loops and which loop the type changes).
- **Warp-in:** the unit's `UnitInit` is the warp-in start.
  - A warp-in occupies one warp gate for the unit type's **warp gate cooldown** (*spike*, per build), counted from the cast (*spike*: how many loops the cast comes before `UnitInit`).
  - **Group uptime** = Σ cooldown loops / Σ available warp gate loops. This is exact whichever warp gate the unit came from.
- **Which warp gate** (for the lanes): the replay does not say (F-2). Default (OQ-10): among the warp gates in the selection of the `WarpGateTrain` command of that loop, the one ready for the longest time; without a command, the longest-ready warp gate of all. The tooltip says that the module assigned it.
- **Chrono boost:**
  - A window on the target structure from the cast loop. Duration and speed are *spike* (expected: 20 s of game clock at +50%).
  - The target is the command's target unit (exact). The casting nexus follows the caster rule (3.5).
  - A cast needs 50 modeled energy on the caster and a target not already boosted (*spike*: does a second chrono on a boosted target fail or renew the window?).
- **Intervals under chrono:** walk back from the birth until the train loops are used up, where a loop inside a chrono window counts as 1.5 loops of progress (*spike*). Chrono on a warp gate shortens its cooldown the same way.
- **On the page:** chrono windows show as a thin stripe on the target's lane (OQ-11).

### 3.5 Townhall energy

- **Which townhalls:** an orbital from the end of its morph, a nexus from `UnitDone` (the starting nexus from loop 0). Command centers and planetary fortresses have no energy lane.
- **Model:** start 50, regeneration as the queen's, cap 200, 50 per cast. One energy timeline per townhall, generalized from `QueenEnergyTimeline`, with start, cap and costs as parameters.
- **Casts:**
  1. **MULE:** the MULE's `UnitBorn`. The caster is its creator tag if one is set (*spike*).
  2. **Scan, supply drop, chrono boost, Strategic Recall, Battery Overcharge** (where the build has them): the ability command (`Cmd` or `CmdUpdateTarget*`, queued ones included). The caster is chosen by the caster rule among the selected townhalls of that type that can afford it. A command that no candidate can afford was not cast; the dump counts it.
  3. If S01 finds a tracker trace of scans or supply drops, it confirms the command.
- **Caster rule** (OQ-9): S01 compares MULE commands with two or more orbitals selected against the creator of the MULE that was born. One candidate rule is the townhall closest to the target, the other the one with the most energy. If MULEs carry no creator, the default is most energy, then the lower tag, which also keeps every timeline at or above zero.
- **After the last decoded game event** (F-3) casts are unknown. The lane stops its zones there and says so in the tooltip, and the player-game is left out of the energy bands. S13 counts how often this happens.
- **Zones on the energy lane:**
  - **yellow** while energy ≥ 50 and below 200 (OQ-7); purple-pink since 2026-12-16, see the ticks below;
  - **red** while at 200.
- **Ticks:** one per cast, colored by ability. Hovering shows the ability, the time, the energy before → after, and the target: the structure's name for chrono, the base for a MULE, the map point for a scan. It also says "caster chosen by the module" when the caster was not exact.
- **The supply drop's tick** (maintainer, 2026-12-15): a drop is suboptimal play, a MULE's energy spent on a missing depot, so its tick is red-orange where the other ticks are not.
  - Color **(160, 40, 10)**, a dark red-orange. Against the yellow zone, the gray track and the white page it differs by ΔE2000 51–57 (37 or more under red-green color blindness), measured with the page's yellow (232, 194, 26) and red (220, 70, 70) as the zones. S16 measures again with `benchmark-data/tools/color/tick_contrast.py` if it picks other zone colors.
  - No red or orange stands out from the **red zone** by color: the best reaches ΔE2000 20. A drop cast at 200 energy sits right at the red zone's end. So the drop's tick is also **taller**: 2 px wide, from 2 px above the 6 px lane to 2 px below it, as the Larva spent lane's ticks stand out of their track. The parts above and below show on the white page over any zone, and the shape tells it apart for color-blind readers.
  - The other ticks (MULE, scan; on a nexus chrono, recall, overcharge) stay inside the lane and use no red, orange or yellow.
  - **Changed 2026-12-16 (maintainer: "the energy of CC/Nexus to be drawn in purple/pink color as in the game, that yellow is not visible"):** the 50+ zone is purple-pink **(196, 84, 214)**. The ticks were measured again with `tick_contrast.py` (ΔE2000 plain / deutan / protan): MULE and chrono navy **(16, 36, 94)**: 37/35/29 on the zone, 47/58/42 on red, 66 on the track. Scan and recall light yellow **(250, 235, 120)**: 74/59/65 on the zone, 55/27/40 on red, 33 on the track. Battery overcharge and energy recharge dark teal **(0, 96, 88)**: 42/28/30 on the zone, 55/33/14 on red. The supply drop (160, 40, 10): 43/53/54 on the zone, 17 on red (its overhang still marks it). The light yellow breaks the "no yellow" rule above, which held while the zone was yellow; the drop stays the only red-orange tick and the only one that stands out of the lane. Open for the maintainer: keep the light yellow, or pick a non-warm light tick.
  - Its tooltip adds "a macro error: the energy of a MULE".
- **Numbers per townhall:**
  - **energy missed** = regeneration lost at 200 = red loops × 0.03515625. It is the townhall's "larva missed" and the hand-off's "potential energy missed" (OQ-8). It is also shown as casts (÷ 50);
  - casts per ability, energy spent, energy left at the end;
  - yellow time, and the **energy wait**: the mean time from reaching 50 (or from a cast that left 50 or more) to the next cast. The wait is a *spike* candidate for ranking.
- **Text on the page:** in the townhall's label, e.g. `Orbital Command 2 · 9 MULEs, 2 scans · missed 75 energy (1.5 casts)`. Plurals right, no "you".

### 3.6 Supply Management for Terran and Protoss

The rail, zones, tooltip style and rank of Epic 21, with providers per race:

| | Terran | Protoss |
|---|---|---|
| supply structure | supply depot: +8 at `UnitDone` (lowered or raised alike) | pylon: +8 |
| townhall | CC, OC, PF: +15 (the value comes from the first sample, as the Zerg ledger does; 5.0.16 differs, F-8) | nexus: +15 |
| other | supply drop: +8 on a depot (*spike*: evidence and delay) | — |

- **Cap ledger:** the first sample's `foodMade`, plus providers at `UnitDone`, minus them on `UnitDied`. S01 checks it against `foodMade` as Epic 21 F-2 did.
- **Block edges:**
  - The start is the last supply-costing event before the first blocked sample: a train command that took supply (*spike*: queued units take supply when queued) or a warp-in start. Without one, the middle of the sample interval.
  - The end is the provider's `UnitDone` or a death that freed supply.
- **Causes** as in Epic 21:
  - forgot (red);
  - provider lost near own bases (yellow);
  - provider lost on the far side, e.g. a proxy pylon (orange);
  - townhall lost (purple);
  - maxed (black, `SupplyUnits.isMaxed`);
  - opening (gray).

  The cause window is the provider's build time instead of the overlord egg's (*spike*: depot and pylon `UnitInit` → `UnitDone` in loops).
- **Lane:** named `Depots` or `Pylons` instead of `Overlords`. Each provider gets a line from its `UnitInit` to its `UnitDone`: green if started before the block (preventive), red if after. A provider killed while building counts as an attempt, as killed overlord eggs did in Epic 21.
- **Rank:** the preventive share, with bands per bucket TVZ and PVZ (`PREVENTIVE_DEPOTS.TVZ`, `PREVENTIVE_PYLONS.PVZ` in `larva-supply-bands.properties`).

### 3.7 Phases and milestones

- **Phases:** the same worker thresholds (Mid 36, Late 66, End 89 workers) from `workersActiveCount` (OQ-15). S01 reports how often T/P players reach each phase and whether the count includes MULEs.
- **Milestones:** the same seven (44, 55, 66 and 80 workers; 100, 150 and 200 supply) with race labels (`44 SCVs`, `44 probes`). Bands per TVZ and PVZ come from `milestone_bands.py`, and its rules decide which milestones get tiers (OQ-16).
- **Two uptime columns** (maintainer, 2026-12-15) close the T/P milestones table. Each holds one value per game, and higher is better:
  - **`CC uptime [%]`** (`Nexus uptime [%]` for Protoss): the townhall group's uptime from 0:00 to 6:00 (P1, 3.11).
  - **`Army uptime [%]`:** the army production of 3.2 over the whole game. Maxed time is not available, as in the phase table.

  The header tooltips name the windows. The columns show even where they have no bands; their rankings come from `production_bands.py` (3.10). The Zerg milestones table does not change.

### 3.8 Replay page

A T/P player's section:

```
<player header: name, race, matchup, overview line>
<phase table: T/P rows>
<milestones table, ranked against TvZ / PvZ>
Supply Management  [16 px rail]  rank line          + Depots / Pylons lane
Orbital Command 1 (main) · 9 MULEs · missed 75 energy   [production lane, 6 px]
                                                         [energy lane, 6 px: yellow/red zones, cast ticks]
Command Center 2 (natural) · SCVs 88%                   [production lane]
▸ Barracks ×5 (2 reactors, 2 tech labs)                 [group bar: OR of busy]
  uptime 74% · reactor slots 58% · all idle 1:12        (text line)
  (expanded)  Barracks 1 · 81%                          [lane]
              + Reactor · 52%                           [lane, directly below, no gap]
▸ Factory ×1 …
▸ Starport ×2 …
```

- All new lanes are 6 px, like the inject lane (hand-off). The Supply Management rail keeps its 16 px look (OQ-24).
- **Townhalls** are always shown, never collapsed, and have no group bar (OQ-12). Each has a production lane (workers) and, for orbitals and nexuses, an energy lane below it with the inject lane's 4 px gap. A text line above the first townhall gives the townhall uptime until 6:00 (3.11, P1), e.g. `CC uptime until 6:00: 93% · 3 pauses`, with its rank once it has bands.
- **A production group** is a header row (toggle ▸/▾, the group name and count, and the group bar across the timeline), then the text line, then its buildings when expanded. Groups start collapsed, and the state lives while the page is open (OQ-12). The text line shows the count, the add-ons, the uptime, reactor slots (Terran) and the all-idle time (OQ-13).
- **Look** (S16 and S17 pick the colors, checked on screenshots):
  - producing: green, as the inject lane (67, 160, 71);
  - busy-other (morph, add-on, transform): blue;
  - **idle (downtime): a red rectangle** (maintainer, OQ-31), the hatchery's 3-larva red from `LarvaRailStyle`, so red means lost time across the page. It covers supply-block time too (OQ-6);
  - not available (maxed): the empty track;
  - flying: hatched gray;
  - group bar: green while a building of the group is busy, red while all are idle (P4);
  - reactor lane: green while the reactor slot produces, red while it is idle;
  - energy zones: yellow and red. The energy lane's red at 200 and the production lane's red above it are told apart by their lanes and tooltips;
  - cast ticks: one color per ability, unlike the zones and the green; the supply drop's dark red-orange and taller than the lane, the only warm tick (3.5);
  - chrono: a thin stripe on the target's lane.
- **As built (S15–S17, 2026-12-15):** the colors above; the add-on lanes are named on their building's line, right-aligned (`+ Reactor 54%, Tech Lab`), since a 6 px lane without a gap has no room for a text line. **Paint time** of the whole page with every group expanded: 35–50 ms on a 17-minute pro PvZ with 22 structures, 56–68 ms on the 22-minute TvZ fixture. After S29 (an outlined bar per unit) the whole TvZ fixture page took 105–170 ms on Java 8, about 40% of it the T/P section and most of the rest the Zerg larva dots and segments: antialiased rounded shapes. A scroll step repaints only a strip, yet every shape was rasterized; since S24 the rail shapes outside the clip are skipped (`LarvaRailStyle.outsideClip`, pixel-neutral), so a 900 px viewport paints in 34 ms and a 40 px scroll strip in 2 ms. Screenshots: `knowhow/epic23-screenshots/`.
- **Tooltips:** HTML like the supply tooltips, with times through `LarvaGameClock`. They cover:
  - a unit and its interval (and chrono);
  - an idle span; a morph, add-on or flying span;
  - a group gap ("No Barracks producing 6:10–6:31");
  - an energy zone; a cast.

  Impersonal, plurals right.
- **Phase table for T/P.** Value rows, the picked metrics (3.11) included. A ranking row follows a value row only when that metric and phase are in the rated set from S14 (`top 30% **dia**`, as the larva rows). A picked metric that S14 does not confirm loses its row (OQ-26).

| Row | Race | Cell | Better |
|---|---|---|---|
| `Phase span` | both | as for Zerg | — |
| `Worker production [%]` | both | `92` | higher |
| `Army production [%]` | both | `74` | higher |
| `Reactor slots [%]` | Terran | `58` | higher |
| `Group all-idle [%]` (P4) | both | `9` | lower |
| `Production capacity [%]` (P5) | both | `118 (over)` / `84 (under)` | closer to the target (3.11) |
| `Energy missed [energy / CC / min]` (T), `Energy missed [energy / Nexus / min]` (P); was `th`, renamed 2026-12-16 | both | `3.4` | lower |
| `MULE wait [s]` (P3) | Terran | `12.3` | lower |
| `Chrono wait [s]` | Protoss | `9.8` (the same calculation on nexuses) | lower |
| `Chrono efficiency [%]` (P2) | Protoss | `81` | higher |

- The per-game values, CC/Nexus uptime until 6:00 (P1) and army uptime over the game, are milestones table columns (3.7), not phase rows.
- **Legend:** the T/P entries (lane colors with the red downtime, energy zones, cast ticks, chrono stripe, group bar) go into the legend tip of 3.14. There is no details pane any more (S28).
- **Checks:** screenshots at 1000 and 1640 px of page width (as E22-S09), on a mid game and a 20+ building late game. The Zerg sections and their pixel references do not change; the T/P phase table gets its own pixel references.

### 3.9 Hub and multi analysis

**Hub** (hand-off):

```
[ Open Replay... ]
[ Analyze Latest Replay ]
▸ Multi replay analysis
     Target race(s):  [x] Zerg  [ ] Terran  [ ] Protoss
     Filter:          (•) Ladder  ( ) Customs  ( ) Mixed
     (?) [ Multi Analyze Replays... ]
<online update row>
```

- **Race checkboxes:**
  - At most two can be checked: the third box is disabled while two are checked.
  - The last checked box cannot be unchecked.
  - Zerg is checked at start.
- **Filter radios** (OQ-22), default Ladder:
  - **Ladder:** ladder (AMM) games only, today's checkbox on;
  - **Customs:** every other game: custom lobbies, games against the AI, tournament replays;
  - **Mixed:** all games.
- **The section** starts collapsed (OQ-21). The checkboxes, radios and collapse state live in the hub instance and are not persisted, like today's checkbox. The button label follows the other buttons' style. The tip text and `help/larva-multi-tip.html` change together (impersonal). The dev hub commands follow the new controls.
- **Eligibility**, checks in this order:
  1. failed to parse;
  2. not 1v1;
  3. excluded by the filter;
  4. shorter than 4 min;
  5. **no player of a target race in a supported matchup** (`NO_TARGET_RACE` replaces `NO_ZERG`).
- **Tracked players** (OQ-19, OQ-20):
  1. Count player-games per identity for players of the checked races: Zerg in any matchup, Terran in TvZ, Protoss in PvZ.
  2. **First:** the most games over the checked races (ties as today).
  3. **Two races checked:** second = the player with the most games of the other checked race, with at least 3 games.
  4. **One race checked:** second = the next player of **the same race**, so that the two can be compared (maintainer, OQ-19). Today's thresholds apply: at least 3 games and 20% of the eligible games. A player of another race is tracked only if that race is checked.
  5. At most two players.
- **Multi page per T/P player** (OQ-25, maintainer):
  - An **All** table and an **XvZ** table (TvZ or PvZ). In v4 both hold the same games; the All table is there so that TvP and TvT can join later without a new layout.
  - The tables hold the T/P phase rows, pooled over the games:
    - shares: Σ busy loops / Σ available loops;
    - energy missed: Σ energy missed / Σ townhall minutes;
    - waits: Σ wait loops / Σ waits;
    - production capacity: Σ capacity / Σ income.
  - The milestones table and the Supply Management table have the buckets All and TvZ (or PvZ).
  - **Alignment.** The page is a two-column grid built row by row (`LarvaMultiAnalysisResultsPanel`, `GridLayout(1, 2)` per row). The rows follow the Zerg player's tables when a Zerg player is tracked; a cell without a table stays empty, at the same width:

| Row | Zerg + Terran | Zerg + Protoss | Terran and/or Protoss only |
|---|---|---|---|
| heading, milestones, supply | both players | both players | both players |
| All | All \| All | All \| All | All \| All |
| ZvP | ZvP \| — | ZvP \| **PvZ** | — |
| ZvT | ZvT \| **TvZ** | ZvT \| — | — |
| ZvZ | ZvZ \| — | ZvZ \| — | — |
| XvZ | — | — | TvZ \| PvZ (or one table) |

The XvZ table sits on the row of the same games seen from the Zerg side. A Terran with more games than the Zerg takes the left column, and the rows still follow the Zerg's tables. Two Zerg players: as today. The page header and help line name the races.
- `LarvaMultiAnalysisCli` gets race and filter options. The multi golden gets a T/P run and its analysis-time estimate is checked (S22).

### 3.10 Benchmark and ranking

- **Player lists (S02):**
  - **Ladder:** the TvZ and PvZ player-games are the opponents in the ladder ZvT and ZvP replays, each in the league of their own MMR, as `milestone_bands.py` lists ZvZ opponents.
  - **Pro tier** (OQ-18, maintainer: "both"): every Terran or Protoss opponent of Serral and Reynor in the elite corpus (150 TvZ and 148 PvZ games, off-race games left out), plus downloaded replays of the named pros.
  - **Builds:** only builds with **12 starting workers** (no 5.0.16 or later 8-worker build), and only builds the train-time table covers (OQ-23).
- **Pro downloads:**
  - S02 downloads public replays of the named pros with `internet_replay_source_tool.py` (SpawningTool): Stats, MaxPax, herO and ShoWTimE in PvZ; Clem, Maru and ByuN in TvZ. It aims at about 20 new games per player where SpawningTool has them, Stats, MaxPax and ByuN first. Only builds with 12 starting workers, no duplicates of corpus replays (same file hash).
  - The files go to `raw-replays/` (not committed), and the elite manifest records them with the pro's name.
  - The 5.0.16 fixtures (F-8) stay in the goldens: the module must work on current replays even though the bands leave that build out.
- **Ranking research (S14, after the dump CLI):**
  - Per player-game and phase: the candidate values of 3.2 to 3.5, the five picked metrics and the other candidates of 3.11.
  - Per metric and phase: the league medians, and Spearman ρ with MMR over the ladder player-games.
  - **Rated set** (OQ-17): league medians that improve from silver to pro with at most one step that does not improve, and |ρ| ≥ 0.30.
  - **Two-sided metric** (production capacity, P5): S14 reports the league medians and spreads of the ratio. It also reports ρ of the distance from a target: 100% and the pro median are both tried. The distance is rated when it passes the rule; the band tool then ranks the distance, lower is better.
  - **For the maintainer (OQ-26):** one table that compares each picked metric with the unpicked candidates: ρ per phase, league medians, and ρ with the metrics already rated, where above 0.8 means it repeats them. Each pick gets a recommendation: keep, swap for a named candidate, or show without a ranking.
  - Findings go into §2 (F-10 onward) and the rated set into §4. The maintainer decides.
- **Bands:**
  - **Milestones:** `<LarvaMilestone>.TVZ` and `.PVZ` in `larva-milestone-bands.properties` (`ant MILESTONE_BANDS`).
  - **Supply:** `PREVENTIVE_DEPOTS.TVZ` and `PREVENTIVE_PYLONS.PVZ` (`ant SUPPLY_BANDS`).
  - **Production, energy and picked metrics, per phase:** a new `larva-production-bands.properties` with keys `<metric>.<bucket>.<phase>`. Examples: `workerprod.TVZ.MID`, `armyprod.PVZ.LATE`, `energymissed.TVZ.MID`, `groupidle.TVZ.MID`, `capacitydist.PVZ.MID`, `mulewait.TVZ.EARLY`, `chronoeff.PVZ.MID`. A new `production_bands.py` writes it (`ant PRODUCTION_BANDS`), read by its own formatter. That way the Zerg phase band file and its parser, which throws on unknown keys (Epic 22 §3.6), stay untouched.
  - **The two milestones columns** (one value per game, higher is better): two extra windows in the same file, `TO6MIN` and `GAME`: `workerprod.TVZ.TO6MIN` (P1, CC/Nexus uptime until 6:00) and `armyprod.TVZ.GAME` (army uptime over the game), and the same for PVZ (OQ-28). `larva-milestone-bands.properties` stays times only, lower is better.
  - Values: shares in per mille, energy per townhall per minute, times in loops.
  - The tools keep their rules: 20 games per league, a tier starts halfway between medians, two tiers or more (one for milestones).

### 3.11 Other skill metrics: candidates and the maintainer's picks

The hand-off asks what else shows a player's skill. These candidates are cheap to measure once the models exist.

**The maintainer picked five for testing (2026-12-14, marked ✔).** The maintainer does not play Terran or Protoss, so the picks are a hypothesis: "inform me with data" (OQ-26). S26 computes the picks and the unpicked candidates, S13 dumps them, and S14 compares them. The maintainer then confirms or swaps them. Only confirmed picks get rows and rankings on the pages. The two milestones columns (3.7) show in any case, since the maintainer asked for them; only their rankings wait for S14.

| # | Metric | Pick | From | Why it may show skill | Cost |
|---|---|---|---|---|---|
| 1 | Spending quotient (SQ) per phase | | `PlayerStats` income and unspent resources | The best-known macro score; it rises with league and works for every race. | S |
| 2 | Unspent resources per phase | | `PlayerStats` | The plain form of SQ: floating money. | S |
| 3 | **Chrono efficiency** (Protoss) | ✔ P2 | chrono windows × production and research | Chrono on an idle building is lost. | S |
| 4 | **MULE wait** (Terran) | ✔ P3 | energy model | Every second between 50 energy and the MULE is lost income. | free |
| 5 | **All-idle time per group** | ✔ P4 | group bars | A whole group idle is a missed production round: the T/P counterpart of the spending gap. | free |
| 6 | **Production capacity** against income | ✔ P5 | slots, unit costs, `PlayerStats` income | Players both overbuild and underbuild production. | S |
| 7 | **CC/Nexus uptime until 6:00** (was: worker production pauses before 6:00) | ✔ P1 | townhall lanes | Constant worker production in the opening. | free |
| 8 | Third townhall time; townhalls at 6:00 | | tracker | Expansion timing. | S |
| 9 | Upgrade uptime (Forge, Engineering Bay, Armory, …) | | `UpgradeCompleted` events and research times | Constant upgrades. | M (S27) |
| 10 | Army supply at 6:00, 8:00 and 10:00 | | `PlayerStats` (food used − workers) | Army built in time. | S |
| 11 | Effective APM by category | | [plan-for-apm-categories.md](../knowhow/plan-for-apm-categories.md) | Where the player's attention goes. | L, own epic |

S14 measures 1 to 8 and 10. Epic 21 F-6 found that blocked supply time does not separate leagues, so it is not a candidate.

**Definitions of the picks** (computed in S26, in loops; *spike* items are S14's to tune):

- **P1. CC/Nexus uptime until 6:00** (both races; one value per game, not per phase; renamed by the maintainer on 2026-12-15).
  - The window is game clock 0:00 to 6:00: `LarvaGameClock.secondsToLoops( 360 )` = 8,064 loops.
  - **Uptime** of the townhall group inside the window: busy slot-loops / available slot-loops over all townhalls, under the states of 3.2. An orbital morph is busy; flying and maxed time are not available.
  - Cell: `93`. Higher is better.
  - Shown as the column `CC uptime [%]` (`Nexus uptime [%]`) of the milestones table on both pages (3.7), pooled on the multi page, and in the townhall text line (3.8) (OQ-28).
  - **Pauses:** idle stretches of at least 2 s (45 loops; *spike*: 1, 2 and 5 s) on any townhall. They stay in the text line, the townhall tooltip and the dump, and are not ranked.
- **Army uptime over the game** (not a pick: a milestones column the maintainer asked for on 2026-12-15). The army production of 3.2 from the first army structure's completion to the end, with maxed time not available. Higher is better. S14 measures it like the picks.
- **P2. Chrono efficiency** (Protoss, per phase).
  - The share of chrono-boosted loops in which the target was busy: producing, on warp gate cooldown, transforming, or **researching**.
  - **Research intervals** of Protoss research structures (Forge, Cybernetics Core, Twilight Council, Robotics Bay, Fleet Beacon, Templar Archives, Dark Shrine) come from the tracker's upgrade events. The end is the upgrade's loop. The start is the end minus the research loops from the S07 table, stretched by chrono. The structure is one of the right type, and the chrono target decides which one when there are several (*spike*).
  - The dump also splits chrono by target kind: workers, army, research, idle. The nexus tooltip shows the split.
  - Higher is better.
- **P3. MULE wait** (Terran, per phase).
  - The energy wait of 3.5 on orbitals: the mean time from reaching 50 energy (or from a cast that left 50 or more) to the next cast.
  - Any cast ends a wait. S14 also measures the MULE-only variant and reports the MULE share of orbital casts.
  - Lower is better.
  - The same calculation on nexuses is `Chrono wait`, shown for Protoss next to P2 (unpicked, so S14 measures it too).
- **P4. All-idle time per group** (both races, per phase; townhalls not included).
  - Per group: all-idle loops / available loops, where a loop is available when the group has at least one available building (3.2). Shown per group on its text line, as time and share.
  - The player's value is pooled over the groups: Σ all-idle loops / Σ available loops.
  - Lower is better.
- **P5. Production capacity** (both races, per phase; two-sided).
  - **Capacity:** for every available slot-loop, the slot's cost rate (minerals + gas per loop): what the slot could spend if it never stopped.
    - A building's cost rate is the cost of the units it produced in the game divided by their production loops. A building that produced nothing takes its group's default unit from the S07 table.
    - Reactors double capacity; warp gates count cost per cooldown.
    - Townhalls are included, since workers are spent income too (*spike*: S14 also tries army only).
  - **Income:** minerals + gas collected in the phase, from the `PlayerStats` collection rates (*spike*: the rates' time unit, through `LarvaGameClock`).
  - **Production capacity [%]** = capacity / income × 100.
    - 100%: production can spend exactly the income.
    - Above: overbuilt, so idle production is expected.
    - Below: underbuilt, with money left for structures, tech and upgrades, or floated.
  - Cell: `118 (over)` or `84 (under)`.
  - Ranked only through the distance from a target (3.10). Without a ranking, the cell stays and says over or under.
  - **Unit costs** (minerals, gas) per unit and build range join the train-time table (S07).

### 3.12 Code structure

New packages, as `supply/` and `rhythm/`. The big classes only call into them.

| Package / class | Job |
|---|---|
| `production/StructureEventCollector` | One pass over the tracker events for T/P players, as `SupplyEventCollector`: structure lives (`UnitInit`, `UnitDone`, `UnitDied`, `UnitTypeChange`), add-ons, births with creator, warp-in starts; a tag → type map. |
| `production/StructureLife`, `PlayerStructures` | Immutable lives with states (flying, morphing, building an add-on) and positions. |
| `production/AddonAttachmentResolver` | Add-on ↔ building intervals (3.3). |
| `production/TrainTimeTable` | Unit × build range → loops, from a resource file (`larva-train-times.properties`); warp gate cooldowns; chrono, morph and transform constants. |
| `production/ProductionIntervalBuilder`, `SlotAssigner` | Births → intervals with chrono; main and reactor slots; conflicts. |
| `production/WarpGateModel` | Warp-ins → cooldowns; the warp gate assignment. |
| `production/ProductionUptimeCalculator` | Uptime per structure, group and phase; group bars; all-idle time. |
| `production/ResearchIntervals` | Protoss research intervals from upgrade events and research loops, for chrono efficiency (P2). |
| `production/PickedMetricsCalculator` | P1 to P5 per player and phase (3.11): CC/Nexus uptime until 6:00, chrono efficiency, MULE and chrono wait, group all-idle, production capacity; also the army uptime over the game and the unpicked candidates. |
| `production/PlayerProductionAnalysis`, `ProductionAnalyzer` | Results and the facade. |
| `energy/EnergyTimeline` | Generalized from `QueenEnergyTimeline` (start, cap, costs). The queens move onto it only if the Zerg goldens stay equal; otherwise they keep their class. |
| `energy/TownhallCastCollector`, `CasterRule` | MULE births and ability commands (through `queens/ReplayCommandStream`) → casts; the caster choice. |
| `energy/TownhallEnergyStats`, `PlayerEnergyAnalysis`, `EnergyAnalyzer` | Zones and numbers per townhall and phase; the facade. |
| `supply/` | Providers per race, cause rules for T/P, provider timing (generalized `OverlordTiming`). |
| Core | A race per player in `LarvaAnalysisReport`, plus `getProductionAnalysisByPlayerName()` and `getEnergyAnalysisByPlayerName()`. `LarvaReplayAnalyzer` calls the new analyzers for T/P players only. TVZ and PVZ buckets. |
| UI | `LarvaProductionLaneModel` and its builder, `LarvaProductionLanePainter`, `LarvaEnergyLanePainter`, `LarvaProductionTooltipText`, `LarvaEnergyTooltipText`, `LarvaGroupAccordion` (toggle state and hit test). `LarvaTimelinePreviewComp` only lays out and delegates. |
| Page frame (S28) | `LarvaReplayPageComp` without the split pane and `detailsArea`; a header line built by a pure, tested formatter (e.g. `LarvaReplayHeaderText`); the legend in `help/larva-timeline-legend.html` behind a tip icon. |
| Multi | Race-aware records, `LarvaGameKindFilter` (LADDER, CUSTOMS, MIXED), the selector rules, T/P cells in `LarvaAggregator`, rows in the view model, lines in the dump formatter. |
| Hub | The collapsible section in `LarvaHubPageComp`; `LarvaHubActions.startMultiAnalysis( owner, races, filter )`. |

- Java 7 source, loops only. Shown times and rates go through `LarvaGameClock`, and new constants through `LarvaGameClock.secondsToLoops`. Balance-data times convert through `LarvaGameClock.LOOPS_PER_GAME_DATA_SECOND`. `LarvaTimeBasisGuardTest` stays green.
- Tests on synthetic events in `test/io/github/minetonight/larvasecondslostextmod/production/` and `energy/`.

### 3.13 Dev tools, fixtures, goldens

- **`LarvaProductionDumpCli`** (dev only, like `LarvaSupplyBlockDumpCli`):
  - Input: `--list <tsv>` or `--replays <files>`.
  - One line per structure life with its states; per production interval (unit, slot, start, end, chrono); per cast (ability, caster, exact or modeled, energy before).
  - Per player and phase, a `#player` line:
    - worker, army, reactor and group uptimes;
    - energy missed, energy wait and yellow share;
    - the picked metrics P1 to P5 with their *spike* variants (pauses of 1/2/5 s before 6:00, MULE-only wait, capacity without townhalls, chrono split by target kind), and the army uptime over the game;
    - the other 3.11 candidates (SQ, unspent resources, third townhall time, army supply at 6/8/10 min);
    - conflicts, unaffordable commands, unknown abilities, and the last game-event loop.
  - `--summary` per league, for S14.
- **Golden** `test/golden/epic23-production.txt` over the two TvZ fixtures, one PvZ ladder game of the maintainer's own (S03; no other ladder player's replay is committed) and one public PvZ tournament replay from the elite corpus, in `benchmark-data/tp-fixtures/`; `ant TEST_GOLDEN_PRODUCTION`, `GOLDEN_PRODUCTION_REGENERATE`. The supply golden gains the T/P players (additions only). The multi golden gains a T/P run.
- **Scenario replays** (the maintainer, S03), against the AI, with a written ground truth like `queens-scenarios/ground-truth.txt`:
  - **Terran:**
    - add-ons: a barracks lifts off its reactor and a factory lands on it; a reactor killed under a living barracks; a barracks killed with its tech lab;
    - morphs: CC → OC and CC → PF; a lifted orbital;
    - casts: a MULE with three orbitals selected, aimed once at the main's and once at the third's minerals; a scan; a supply drop.
  - **Protoss:**
    - chrono on a nexus, a gateway, a warp gate and an idle gateway;
    - warp-ins with four warp gates selected; a gateway → warp gate transform;
    - a recall.

### 3.14 Replay page header and legend (all races, S28)

Maintainer, 2026-12-14: the bottom details pane was for debugging and is never used.

- **Drop the details pane.** The `JSplitPane` and `detailsArea` go, and the timeline fills the space below the buttons.
- **Header line.** It replaces the "Replay ready: <file>" line, which repeated the page title. It sits in the same place, with the larva icon on the left and the help icon on the right as now. It keeps only the replay overview the maintainer named (example from the maintainer):

```
Players: [VNGRĐ]ScorpionБГ vs A.I. 1 (Elite)
Map: At Eternity's Edge LE
Winners: ScorpionБГ
Length: 11m 23s
Played: 2026-11-26 02:10:47
```

  - Default (OQ-30): one line, `Players: … · Map: … · Winners: … · Length: … · Played: …`, wrapping on narrow pages.
  - The values come from `ReplaySummary`, as the old overview did. The length is already on the game clock (`LarvaGameClock.loopToMs`).
  - Busy: `Analyzing <file>...`. Error: `Replay could not be analyzed: <reason>`, with a long reason in the tooltip; the reason used to be shown only in the pane.
- **Legend tip.** A "?" tip icon sits left of the title "Larva pressure timeline". Hovering or clicking it shows the legend, as the hub's multi tip does (`guiFactory.newTipIcon( guiFactory.newRHtml( "Legend", … help/larva-timeline-legend.html ) ).asLabel()`). Default: the title becomes a Swing row (icon + label) above the painted timeline, so the icon is the same component as on the hub.
- **Legend text, rewritten.** The pane's legend is out of date (11 s, 29 s, ranking anchors gold to pro), so it is rewritten from the current module:
  - the phase table and the silver to pro ranking rows;
  - red 3-larva bars, the green inject lane, the dark red missed-inject lane;
  - black ticks per 240 loops (10.7 s) of missed larva and per 641 loops (28.6 s) of missed injects, with the numbers taken from `LarvaGameClock`;
  - gray larva-count labels;
  - the Supply Management rail and the Overlords lane;
  - the Larva spent lane;
  - hovering for details.

  S16 to S18 add the T/P entries. Impersonal wording.
- **Painted legend lines** (OQ-29, default): the painted subtitle, the mode label (with its literal `LARVA_PERIOD-second`) and the three painted legend lines under the time axis also go into the tip and are no longer painted.
- **Removed code:** `buildSummaryText` and its sections (player totals, player phases, hatchery breakdown), and whatever only they use. The dev command `page-text` prints the header line and the legend instead.
- **Elsewhere:** the APM categories plan put its "Unknown abilities" log into `detailsArea`; S28 adds a note to [plan-for-apm-categories.md](../knowhow/plan-for-apm-categories.md) that the log needs another place.
- **Checks:** a before/after screenshot. Zerg goldens unchanged. The phase-table pixel references are regenerated only if the header change moves them, with a reviewed diff.

## 4. Open questions — decided

**Decision (maintainer, 2026-12-14):** OQ-18, OQ-19, OQ-25 and OQ-26 are answered as written in their rows; **every other default of OQ-1 to OQ-27 is accepted**. On 2026-12-15 the maintainer decided OQ-28 and OQ-31. OQ-29, OQ-30 and OQ-32 hold their defaults until the maintainer says otherwise. S01 and S14 still measure the rows marked *spike*. A default changes only on the evidence its row names, and those numbers go to the maintainer first.

| # | Question | Decision or default |
|---|---|---|
| OQ-1 | Which games get a T/P section? | The Terran or Protoss player of a **1v1 against Zerg** (TvZ, PvZ). TvP, TvT, PvP and team games: none ("not considered for this version"). Alternative: unrated lanes for any 1v1. |
| OQ-2 | Order on the replay page | The Zerg section first, then the T/P section. |
| OQ-3 | Flying time | **Not available:** neither busy nor idle, drawn hatched. The dump reports it. |
| OQ-4 | Morphs, transforms, add-on construction | **Busy:** the building is in use. |
| OQ-5 | Tech lab lane | **Presence only** (gray lane, no uptime). Research in tech labs and upgrade buildings is optional (S27). |
| OQ-6 | Supply zones and production | Maxed time is **not available** (nothing can be built). Supply-block time **counts as idle**. |
| OQ-7 | Yellow threshold | **≥ 50.** The hand-off says "more than 50", but at 50 a cast is possible, and the model rarely sits at exactly 50. |
| OQ-8 | "Potential energy missed" | **Regeneration lost at 200** (red time × rate), as larva missed. The text adds the casts, and the tooltip the yellow time. Alternative: count the energy left above 50 at the end too. |
| OQ-9 | Caster rule for several selected townhalls (*spike*) | What S01 measures on MULE births. If MULEs name no creator: **most energy, then the lower tag**. **S01:** every MULE names its orbital (exact); scans and supply drops use the rule (F-13). |
| OQ-10 | Which warp gate made a warp-in | The **longest-ready warp gate** in the command's selection, else of all. The group uptime is exact; the lanes say "assigned". |
| OQ-11 | Chrono on the target | A **thin stripe** on the target's lane during the window. |
| OQ-12 | Collapsing | Production groups **start collapsed**; the state lives while the page is open. Townhalls are never collapsed and have no group bar. |
| OQ-13 | Group bar and text | Bar = **OR of busy** (hand-off). Text = count and add-ons, uptime, reactor slots (Terran), all-idle time. Alternative bar: shaded by the share of busy buildings. |
| OQ-14 | Worker and army production | Two numbers: **worker production** (townhall lanes) and **army production** (all other groups, reactor slots and warp gates included). Workers stop by design after saturation, so S14 decides in which phases worker production is ranked. **S14:** worker production ranked in Early and Mid; army production in Early, Mid and Late (Terran) and Early and Late (Protoss) (F-24). |
| OQ-15 | Phases for T/P (*spike*) | The Zerg worker thresholds (36, 66, 89), so all tables read alike. S01 reports how often T/P players reach each phase. **S01:** Mid 48–98%, Late 8–78%, End 0–7% per league (F-16); the End column is almost always n/a. |
| OQ-16 | Milestones for T/P | The same seven with race labels (`SCVs`, `probes`). The band tool decides which get tiers. |
| OQ-17 | Rated set (*spike*, S14) | League medians improve from silver to pro with at most one step that does not improve, and **\|ρ\| with MMR ≥ 0.30** (Epic 21's preventive share has 0.32 and is rated). **S14 (provisional, the maintainer approves):** the set of F-24's table; energy missed, chrono efficiency, group all-idle and the capacity ratio are shown without a ranking. |
| OQ-18 | Pro tier | **Decided: both.** Every pro opponent in the elite corpus (150 TvZ, 148 PvZ after off-race games), plus downloaded replays of the named pros (Clem, Maru, ByuN; Stats, MaxPax, herO, ShoWTimE). **No 5.0.16 replays: only builds with 12 starting workers.** The 5.0.16 fixtures stay in the goldens (3.10). |
| OQ-19 | Second player with one race checked | **Decided: the same race**, so that the two can be compared; today's thresholds (3 games, 20%). Another race must be checked to be tracked. |
| OQ-20 | Second player with two races checked | The player with the most games of **the other checked race**, whatever the first player's race; at least 3 games, no 20% rule. |
| OQ-21 | Hub section at start | **Collapsed.** The state is kept while Scelight runs, not persisted. |
| OQ-22 | Filter meaning | Ladder = AMM; Customs = every other mode (custom lobbies, the AI, tournament replays); Mixed = all. **Ladder** by default. |
| OQ-23 | Train times and builds (*spike*) | A **measured table** per unit and build range, in loops, in a resource file, with Scelight's balance data as a cross-check. The table also holds unit costs and Protoss research loops (S07). T/P bands use only covered builds with 12 starting workers (probably 5.0.0 to 5.0.15: 87% of the ladder corpus, every pro game). **S01:** spacing = balance-data time − 1 loop; observer and void ray change within 5.0.x (F-14). |
| OQ-24 | Supply rail look for T/P | As for Zerg (16 px rail, 6 px lane). The "thin rails" rule covers the new townhall and production lanes. |
| OQ-25 | Multi page tables for a T/P player | **Decided: an All table and an XvZ table.** Next to a Zerg player, they sit on the rows of the Zerg's All and ZvX tables (TvZ beside ZvT, PvZ beside ZvP). Without a Zerg player: All, then XvZ. Ready for more matchups later (3.9). |
| OQ-26 | Suggested skill metrics (3.11) in v4 | **Decided: five picks for testing.** CC/Nexus uptime until 6:00 (P1; first worded as worker production pauses), chrono efficiency (P2), MULE wait (P3), all-idle time per group (P4), production capacity over and under 100% (P5). The maintainer: "inform me with data"; the picks are a hypothesis from someone who does not play T/P. S14 measures them against the other candidates and recommends; the maintainer confirms or swaps. Only confirmed picks get rows and rankings. **S14 recommends (F-24), provisional until the maintainer confirms:** keep P1, P3 and P5 (distance from the pro median); swap P2 for chrono wait; show P4 without a ranking. S19 and S20 build on this recommendation. |
| OQ-27 | Version and names | **4.0.** The module, hub and page titles keep their names. |
| OQ-28 | Where CC/Nexus uptime until 6:00 (P1) shows | **Decided (2026-12-15): two uptime columns close the milestones table on both pages:** `CC uptime [%]` (`Nexus uptime [%]`) until 6:00, and `Army uptime [%]` over the whole game; higher is better; pooled on the multi page (3.7). The townhall text line repeats P1 with its pauses. The phase table keeps its uptime rows. |
| OQ-29 | Painted legend lines on the timeline | **Into the tip as well:** the subtitle, the mode label (with its literal `LARVA_PERIOD-second`) and the three lines under the time axis are no longer painted. They repeat the legend and are out of date. |
| OQ-30 | Layout of the header line (S28) | **One line**, `Players: … · Map: … · Winners: … · Length: … · Played: …`, wrapping on narrow pages. Alternative: the five lines of the maintainer's example. |
| OQ-31 | How production downtime looks | **Decided (2026-12-15): red rectangles** on every production lane, townhalls and reactor lanes included, and red on the group bar while the whole group is idle. Maxed time stays the empty track (3.8). |
| OQ-32 | Townhall lanes once the player stops making workers | **Red as elsewhere:** the lane shows what the townhall did, and saturation is the player's choice, not a gap in the model. The worker production rows rank only the phases where S14 finds separation (OQ-14). Alternative: a paler red on townhall lanes after the player's peak worker count. |

## 5. Stories

**For the agent that writes `epic23-stories.md`:**

- Use the layout of [epic22-stories.md](epic22-stories.md):
  - a header table: epic, hand-off, spike folder `knowhow/epic23-tp-spike/`, created, status, precedence;
  - §0 Read this first:
    - 0.1 binding decisions: §0.1, §0.2 and the decided §4. All OQs are decided; OQ-29, OQ-30 and OQ-32 hold their defaults until the maintainer says otherwise;
    - 0.2 rules for every story;
    - 0.3 fixtures;
    - 0.4 spike results, a table that S01 and S14 fill;
  - §1 a story index;
  - one section per phase, with **Files**, **Do**, **Done when** and the tests for each story.
- Keep the IDs, phases and order below. Split a story only if it is larger than M, and note the split in the index.
- Every story names the goldens and pixel references it may change. Zerg ones change in none, except S28: it removes the painted legend lines from every timeline and may move the phase table. Its pixel diff goes to the maintainer for review; the Zerg text goldens stay equal.
- **The five picks are a hypothesis** (OQ-26). S26 computes them and the unpicked candidates, S13 dumps them, S14 compares them. The maintainer then confirms or swaps them. S18 to S20 and S23 build rows and bands only for the confirmed metrics. Where a story text names a pick, read "if confirmed". The two uptime columns of the milestones table are the exception: the maintainer asked for them, so they show in any case.
- S26 is no longer optional: it is the computation of the picks. S28 is the page cleanup the maintainer asked for on 2026-12-14.
- **Rules for every story:**
  - Java 7 source: no lambdas, no streams, no Java 8 API.
  - Compute in loops and show through `LarvaGameClock` (guard test).
  - Supply stays fixed point; display through `SupplyUnits`.
  - New logic in new packages; JUnit tests on synthetic events.
  - One headless JVM at a time, never while Scelight runs (`knowhow/running-scelight.md`).
  - Goldens and pixel references change only with a diff the maintainer has reviewed.
  - No player identity keys or private replay paths in committed files.
  - No commits unless the maintainer asks.
  - Module texts are impersonal ("the player", never "you") with correct plurals.
  - The Pages push needs the maintainer's login (`RELEASING.md`).

| Story | Goal | Size | Needs |
|---|---|---|---|
| **Phase 0 — Facts and data** | | | |
| E23-S01 | **Replay facts (spike).** About 30 corpus replays (TvZ and PvZ, ladder and pro, builds 4.x and 5.0.x) and the two TvZ fixtures. Establish:<br>• the creator fields of births and the train ability names;<br>• warp-in `UnitInit`s and their commands;<br>• add-on and morph type changes and their loops;<br>• townhall ability ids per build, energy costs, start energy;<br>• the MULE's creator and the caster rule (OQ-9);<br>• tracker traces of scans and supply drops;<br>• chrono duration, speed and renewal;<br>• the T/P cap ledger against `foodMade`;<br>• MULEs in `workersActiveCount`; phase reach;<br>• train-time gaps against the balance data; decoding stops.<br>Output: findings F-10 onward; a T/P section in `replay-tracker-facts.md`; probe in `knowhow/epic23-tp-spike/`. | M | — |
| E23-S02 | **Corpus lists and pro tier** (OQ-18, 3.10). TvZ/PvZ lines with each player's own league (a `list` subcommand). The pro tier: every pro opponent in the elite corpus, plus downloads of the named pros (about 20 each where SpawningTool has them; Stats, MaxPax and ByuN first). Only builds with 12 starting workers: no 5.0.16 replays, no duplicates (same file hash). Counts per league and build. | M | — |
| E23-S03 | **Scenario replays** (the maintainer) with a ground truth (3.13), and one of the maintainer's own ZvP ladder games as the PvZ fixture. | S | — |
| **Phase 1 — Race-aware pipeline** | | | |
| E23-S04 | A race per player in the report, summaries and records; TVZ and PVZ matchups and buckets; analyzers dispatched by race. A pure refactor: Zerg goldens and pixel references unchanged. | M | — |
| E23-S28 | **Replay page header and legend** (3.14, all races). Drop the split pane and `detailsArea`. A header line from a tested formatter (`LarvaReplayHeaderText`: players, map, winners, length, played; one line, OQ-30) replaces "Replay ready:", with the busy and error texts. A "?" legend tip left of "Larva pressure timeline" (`help/larva-timeline-legend.html`, rewritten from the current module, numbers from `LarvaGameClock`). The painted subtitle, mode label and legend lines go into the tip (OQ-29). `buildSummaryText` is removed; `page-text` prints the header and the legend; a note goes into the APM plan. A before/after screenshot and a reviewed pixel diff. | M | — |
| **Phase 2 — Structures and energy** | | | |
| E23-S05 | Structure event collector, structure lives and states, add-on attachment (3.3). | M | S01, S04 |
| E23-S06 | Townhall energy: generalized energy timeline, casts from MULE births and commands, caster rule, zones, numbers per townhall (3.5). | M | S01, S05 |
| **Phase 3 — Production** | | | |
| E23-S07 | Train-time table: measured per build range, plus warp gate cooldowns and chrono, morph and transform constants. It also holds the unit costs (minerals, gas; for P5) and the Protoss research loops (for P2). A tool writes the table; a test checks it against the balance data. | M | S01, S05 |
| E23-S08 | Production intervals and slots: births → intervals, chrono stretch, main and reactor slots, conflicts. | M | S06, S07 |
| E23-S09 | Warp gates: warp-ins → cooldowns, assignment (OQ-10). | S | S06, S07 |
| E23-S10 | Uptime per structure, group (OR bar, all-idle) and phase; `ProductionAnalyzer`; report wiring. | M | S08, S09 |
| E23-S26 | **Skill metrics** (3.11). The five picks: P1 CC/Nexus uptime until 6:00, with its pauses; P2 chrono efficiency with `ResearchIntervals`; P3 MULE wait, plus chrono wait on nexuses; P4 group all-idle, pooled; P5 production capacity against income, two-sided. The army uptime over the game (a milestones column). Their *spike* variants for the dump. The unpicked candidates that S14 measures: SQ, unspent resources, third townhall time, army supply at 6, 8 and 10 min. All in `PickedMetricsCalculator`, JUnit tests on synthetic events. | M | S06, S07, S10 |
| **Phase 4 — Supply and milestones** | | | |
| E23-S11 | Supply Management for T/P: providers, ledger, block edges, causes, Depots/Pylons lane, preventive share (3.6). | M | S04, S05 |
| E23-S12 | Phases and milestones for T/P: race labels, TVZ/PVZ buckets (3.7). | S | S04 |
| **Phase 5 — Dump and golden** | | | |
| E23-S13 | `LarvaProductionDumpCli` with `--summary`: the uptimes, energy, the picks with their variants and the unpicked candidates (3.13). The golden; a corpus run (conflicts, unaffordable commands, decoding stops) → F-findings. | M | S10, S11, S12, S26 |
| **Phase 6 — Ranking research** | | | |
| E23-S14 | Metrics × phases over the T/P lists: league medians, ρ with MMR, rated set (OQ-17). For P5, the distance from 100% and from the pro median. **The comparison for the maintainer** (3.10): each pick against the unpicked candidates, with ρ per phase, league medians, ρ with the rated metrics, and a recommendation (keep, swap, show unranked). Findings into §2 and §4. The maintainer confirms or swaps the picks (OQ-26) and approves the rated set (OQ-14, OQ-17). | M | S02, S13 |
| **Phase 7 — Replay page** | | | |
| E23-S15 | T/P section layout: thin lanes, group headers with toggles, accordion state, hit tests, page height; in the page frame of S28. | M | S10, S28 |
| E23-S16 | Townhall lanes: production with red downtime rectangles (OQ-31, OQ-32), and energy (zones, ticks, tooltips, label text). The text line with the CC/Nexus uptime until 6:00 and its pauses (P1). The nexus tooltip with the chrono split by target kind (P2). Legend tip entries. | M | S06, S15, S26 |
| E23-S17 | Production groups: group bars (green, red while all idle), text lines (with the all-idle time, P4), building lanes and add-on lanes with red downtime, chrono stripes, tooltips. Legend tip entries. Screenshots at 1000 and 1640 px. | M | S15 |
| E23-S18 | T/P phase table: value rows for the uptimes, energy and the confirmed picks (3.8). The milestones table with the `CC uptime [%]` / `Nexus uptime [%]` and `Army uptime [%]` columns (3.7, OQ-28). The supply rail with the Depots/Pylons lane. New pixel references. | S | S11, S12, S14, S15 |
| **Phase 8 — Benchmark** | | | |
| E23-S19 | Bands from builds with 12 starting workers only: dump columns, `production_bands.py` (`ant PRODUCTION_BANDS`, with the keys of the confirmed picks, e.g. `groupidle`, `capacitydist`, `mulewait`, `chronoeff`), the windows `TO6MIN` and `GAME` for the two milestones columns, milestone and supply band tools for TVZ/PVZ, band files. | M | S14 |
| E23-S20 | Rating formatters; ranking rows (picks included), the ranks of the two uptime columns in the milestones table and of P1 in the townhall text line, and the supply rank line on the replay page. | S | S18, S19 |
| **Phase 9 — Hub and multi page** | | | |
| E23-S21 | Hub rework: collapsible section, race checkboxes, filter radios, button, tip text; the dev hub commands (`hub-state`, `set-ladder-only` in `LarvaDevHubCommands`) follow the new controls. | S | — |
| E23-S22 | Eligibility by target race and filter; tracked players by race, the second player of the same race when one race is checked (OQ-19); multi CLI options; analysis-time estimate. | M | S04, S21 |
| E23-S23 | Multi page for T/P players: the All and XvZ tables with pooled values, aligned with the Zerg player's tables (3.9, OQ-25); the two uptime columns, pooled; view model, dump formatter, multi golden. | M | S19, S22 |
| **Phase 10 — Docs and release** | | | |
| E23-S24 | Help page, multi tip and a final review of the legend tip; `replay-tracker-facts.md`, `time-management.md` (new constants and the train-time table), `docs/benchmarking/statistical-analysis.md` (T/P bands, 12-worker builds only); changelog and manifest; release 4.0 with the maintainer's OK. | S | all above |
| **Optional** | | | |
| E23-S25 | Blog post on the findings, as E21-S15 and E22-S14. | S | S14 |
| E23-S27 | Research lanes: tech labs and upgrade buildings. | M | S10 |

Order: S01 + S02 + S04 (S03 by the maintainer before S13) → S28 → S05 → S06 → S07 → S08 → S09 → S10 → S26 → S11 + S12 → S13 → S14 (the maintainer confirms the picks) → S15 → S16 → S17 → S18 → S19 → S20 → S21 → S22 → S23 → S24. S21 and S28 need nothing and may run earlier; S21 must come before S22, and S28 before S15. That makes 26 core stories (S01 to S24, S26, S28) and two optional ones (S25, S27).

## 6. Risks

| Risk | Mitigation |
|---|---|
| The replay does not name the caster of chrono, scans and supply drops, so energy can land on the wrong townhall. | S01 measures the game's rule on MULE births. Tooltips mark modeled casters. The player's total changes little with the choice; only the cap effects do. |
| Train times are wrong for a build (balance patches), which makes false idle time or conflicts. | A measured table per build range; conflicts counted per build (S13); bands only on covered builds (OQ-23). |
| Chrono timing (cast or effect, duration, renewal) shifts Protoss intervals by seconds. | S01 measures on probe births; conflicts counted. |
| Chrono efficiency (P2) rests on modeled research intervals: the start is the upgrade's end minus the research time, and the structure is chosen when there are several. | The dump splits chrono by target kind; S14 reports P2 with and without research before it recommends. |
| The warp gate of a warp-in is modeled. | Group uptime does not depend on it; tooltips say "assigned". |
| Scelight stops decoding game events partway (F-3), so casts are unknown after that loop. | Zones stop at the last event with a note; such games are left out of the energy bands; S13 counts them. |
| Ability ids come from Scelight's balance data, which may be wrong for later builds. | S01 lists the ids per build; the dump counts unknown abilities. |
| Workers stop by design after saturation, and buildings idle while maxed. | Ranked per phase only where S14 finds separation (OQ-14); maxed time not available (OQ-6). |
| The named pros are few in the elite corpus (81 TvZ games; 44 PvZ, none of Stats). | The pro tier also takes every other pro opponent (150 TvZ, 148 PvZ in all, OQ-18). S02 downloads about 20 games per named pro, Stats, MaxPax and ByuN first. |
| Opponents' leagues come from their own MMR, so a league can fall below 20 games (gold ZvT has 31 Zerg replays). | The band tool drops that league (`n/a`), as Late gold in Epic 22. |
| The bands come from builds with 12 starting workers (decided, OQ-18), so the early milestones and the CC/Nexus uptime until 6:00 do not fit 5.0.16 games (8 starting workers). | The same caveat as the Zerg bands, written in `statistical-analysis.md` and the help page. The 5.0.16 fixtures stay in the goldens, so the module keeps working on current replays. |
| The five picks may not separate leagues: they are a hypothesis from a maintainer who does not play Terran or Protoss. | S14 compares them with the unpicked candidates and recommends. Only confirmed picks get rows and rankings (OQ-26). |
| Red downtime on townhall lanes runs on to the end once the player stops making workers at saturation, which is intended play (OQ-32). | The worker rows rank only the phases where S14 finds separation (OQ-14), and P1 stops at 6:00. S16 checks a late game on screenshots and shows the maintainer; the paler red after the peak worker count is the fallback. |
| Production capacity (P5) is two-sided: neither high nor low is plainly better. | Only the distance from a target (100% or the pro median) is ranked, and only if it passes the rule. Otherwise the cell shows the value with over or under, without a rank (3.10, 3.11). |
| Dropping the details pane (S28) removes the only view of some texts: player totals, the hatchery breakdown, the APM plan's log of unknown abilities. | The maintainer confirmed that the pane is never used. The dump CLIs and `page-text` keep a dev view; S28 adds a note to the APM plan. |
| The race-aware refactor changes Zerg pages. | S04 first, as a pure refactor; the Zerg goldens and pixel references must stay equal. |
| `LarvaReplayAnalyzer` (1,593 lines), `LarvaAnalysisReport` (859) and `LarvaTimelinePreviewComp` (662) grow further. | New logic in new packages; the existing classes only call it. |
| Page height and paint time with 20+ buildings. | Groups start collapsed; paint time is measured on a late game (S17). |
| The multi analysis gets slower (game events for every T/P player). | T/P analysis runs only when Terran or Protoss is checked; the estimate is checked (S22). |
| 26 core stories for one release (S01 to S24, S26, S28; S25 and S27 optional). | Phases deliver parts that are tested on their own; one release, 4.0, at the end. |

**Rollback.** Everything is added beside the Zerg code. Leaving out the T/P calls restores 3.5.1 behavior, and the band files keep working without the new keys (rankings show `n/a`). S28 changes only the page frame and can be reverted on its own.

## 7. Definition of done (epic)

- In a ZvT or ZvP replay, the T/P player has:
  - a phase table with production and energy rows and the confirmed picks, ranked where S14 found separation;
  - a ranked milestones table with the `CC uptime [%]` (`Nexus uptime [%]`) and `Army uptime [%]` columns;
  - a Supply Management rail with its Depots/Pylons lane and rank;
  - townhall lanes with worker production (idle in red), energy zones, cast ticks and the missed-energy text, under the uptime-until-6:00 line;
  - production groups with OR bars, text lines and collapsible building lanes, and Terran add-on lanes, all with red downtime rectangles.
- The maintainer has confirmed or swapped the five picks on S14's comparison (OQ-26), and the pages show only confirmed metrics.
- The replay page of every race has the header line in place of "Replay ready:", the legend tip left of the timeline title, and no details pane (S28).
- Apart from S28's page frame, the Zerg sections are unchanged: the Zerg text goldens are equal, and the Zerg pixel references change only by S28's reviewed diff.
- The hub has the collapsible multi section with race checkboxes, filter radios and the new button. The multi analysis tracks players by race (the second of the same race when one race is checked) and shows the All and XvZ tables aligned with the Zerg player's tables.
- `ant MILESTONE_BANDS`, `ant SUPPLY_BANDS` and `ant PRODUCTION_BANDS` build the TvZ and PvZ bands without hand edits, from builds with 12 starting workers only.
- These pass, with the new goldens reviewed by the maintainer: `ant TEST`, `ant TEST_GOLDEN_MULTI`, `ant TEST_GOLDEN_SCENARIO`, `ant TEST_GOLDEN_SUPPLY`, `ant TEST_GOLDEN_RHYTHM` and the new `ant TEST_GOLDEN_PRODUCTION`.
- The help page, multi tip and knowhow are updated. 4.0 is published with the maintainer's OK; the Pages push needs the maintainer's login.

## 8. Status (2026-12-15)

- Epic written; no story started.
- The same day the maintainer answered the open questions (0.2, §4):
  - pro tier from both sources;
  - only builds with 12 starting workers;
  - the second player of the same race;
  - All and XvZ tables on the multi page;
  - five picked metrics, to be tested with data;
  - every other default accepted.
- The maintainer also asked for the replay page cleanup, now S28. S26 became the core story that computes the picks.
- On 2026-12-15 the maintainer:
  - renamed P1 to CC/Nexus uptime until 6:00, which reads as uptime, not as a count;
  - added two uptime columns to the milestones table, CC/Nexus until 6:00 and army over the whole game;
  - chose red rectangles for production downtime.
- The stories file is written: [epic23-stories.md](epic23-stories.md).
- **2026-12-15, implementation:** every story but S03 (the maintainer's scenario replays), the optional S25 and S27, and the release of S24 is done ([epic23-stories.md](epic23-stories.md), §1). `ant TEST` (709 tests) and every golden target pass; the Zerg goldens and pixel references are unchanged.
  - Replay page: the T/P block with the milestones (two uptime columns), the phase table with ranking rows, the Supply Management rail with the Depots or Pylons lane, townhall rails with energy lanes, production groups; after the maintainer's review (S29) rails at the hatchery rail's size, a bar per unit, idle time under 0.4 s not drawn, one add-on lane per building.
  - Hub and multi page: target races and the Ladder / Customs / Mixed filter (S21); eligibility, tracked players and the CLI by race (S22); T/P players pooled on the multi page, aligned with the Zerg's rows (S23); goldens `test/golden/epic23-multi-zt.txt` and `epic23-multi-tp.txt` from list files of committed fixtures.
  - Help, legend, knowhow and the benchmark doc describe the T/P pages (S24).
- **Waiting for the maintainer:** the picks and the rated set (0.4, provisional); OQ-32's screenshot; the review of the new goldens and the T/P pixel references; S03's replays; release 4.0 (`RELEASING.md`) and the Pages push.
- **2026-12-16, the maintainer's review of the pages:**
  - Phase table: the energy missed row is gone (it stays in the bold line and the dump). After army production ranking, one line across the table gives the **third base** (when the third townhall was placed) and the **army supply at 8:00**, each ranked for the whole game; both joined the rated set (`third`, lower is better, loops; `army8`, higher is better, supply; TvZ and PvZ, window GAME). The multi page shows their means over the games that have one (`4:59 (4/4)`).
  - MULE wait and chrono wait are now **MULE gap** and **chrono gap**, as the Zerg larva gap. The band keys keep `mulewait` and `chronowait`.
  - The legend is split in two tips, **Zerg** and **Terran/Protoss**, each with the shared "All players" section and only its race's entries.
  - Chrono stripes: the maintainer counted 4 stripes for 16 casts. 12 of them went to research buildings, which had no rail, and merged windows hid repeat casts. Now each cast is its own stripe, a collapsed group shows its buildings' stripes, and Protoss research buildings get a **Research** group (S27 in part; Terran tech labs not yet). On the PvZ pro replay all 16 casts show.
  - Caster of a non-MULE cast: exact when only one selected townhall could afford it (23 more casts of the production golden became exact; none went the other way); otherwise still the most-energy rule, which no replay has checked yet.
- **2026-12-16, second review:**
  - The game line became two rows, **Third base timing:** and **Army supply at 8:00:**, each a label and one cell merged across the phase columns; without a ranking the cell holds the value alone.
  - **Research group for every race**, collapsed at first: Terran (engineering bays, armories, ghost academies, fusion cores always; tech labs only if they researched, named after the building they sat on) and Zerg (under the hatchery rails; evolution chambers, pool, warren, den, nest, pit, spire, cavern, lurker den always; a hatchery, lair or hive only if it researched). Research loops of all races come from the balance data (`LarvaTrainTimeTableCli`, no measured overrides for Terran and Zerg); a structure keeps its type changes, so a lair researches as a hatchery and a tech lab as the building it sits on. The production golden changed only in the two Terran games' research counts (10 and 2 placed, no conflicts).
  - **Legends per race:** one tip icon per race of the replay (Zerg, Terran, Protoss), each legend with the shared "All players" section and its race's entries only.
  - **Any 1v1 draws:** TvP, TvT and PvP pages showed only a placeholder rail; now every Terran or Protoss player of a 1v1 gets the full block, with `n/a` rankings outside TvZ and PvZ (milestones `ranking (TvP)`, supply rank, phase rows). The monitor's auto-open now opens them too (a Zerg in any game, or a 1v1 of Terran and Protoss players; a team game without a Zerg has no block and stays closed). The multi page is unchanged (TvZ/PvZ records only).

- **2026-12-16, third review:**
  - **Upgrade names** follow Liquipedia (`LarvaUpgradeNames`): `ShieldWall` is Combat Shield, `PunisherGrenades` Concussive Shells, `zerglingmovementspeed` Metabolic Boost, levels read `Infantry Weapons Level 1`. A test checks that every research of the train table has a name; an unknown id falls back to its words.
  - **Hatcheries are numbered** by completion per player (`LarvaHatcheryNumbers`; ties by tag), no unit tag: `Hatchery 1`, `Lair 1`, `Hive 3`. A Zerg townhall's Research row takes its larva rail's number.
  - **One time axis per player block**, under the phase table and above the Supply Management rail; the axis at the page bottom is gone.
  - Checked: a ZvP block at 4:51–5:04 with no overlord was ended by a Zergling dying to the Protoss (0.5 supply freed, edge `SUPPLY_FREED`); no overlord was in production then. Several overlords that finish inside one block are all drawn, so their bars can overlap.
  - **Research header rail split** (maintainer: "[stim packs][stim packs; combat shields][combat shields]"): one piece per stretch with the same upgrades in research; its tooltip lists them with building row, research time and chrono. A swapped tech lab is named after its last research and says what it was before (`(a Starport Tech Lab then)`), in the header and the row tooltip. Stretches under a second (two researches ending a few loops apart) stay as thin pieces: they are what the replay says.
  - **Queens on hatchery rails** (maintainer: "a thin purple line on top of the hatch lane just like we have the chrono indication"): a queen's `UnitBorn` names its hatchery (`creatorAbilityName` `TrainQueen`, creator tag); the stripe runs from the birth back 800 loops (50 s normal-speed game data, as F-11's morph times) to the birth. Checked on two replays: command to birth 800 loops; a queen ordered in a supply block started when supply freed (command 6882, birth 8122). `ZergQueenTrainings`, kept off the row segments so the golden dumps stay as they were.
  - **Lair and hive morphs** in the Zerg Research group: slate bars (as a Terran townhall's morph) from the type change back 1280 / 1600 loops (80 s / 100 s game data; "Mutate into Lair" 6026 → `Lair` 7305 measured). A Zerg townhall is listed when it researched or morphed, named by its last type as its larva rail; the header splits on morphs too (slate where only a morph runs).
  - **Units in the cells** (maintainer: "|MULE gap [s]| 21.3s (11 rounds) |"): every table value in seconds or percent carries `s` or `%` (`LarvaStatFormat.formatSeconds`, `formatGap`; the T/P `percent` and `capacity`: `92%`, `118% (over)`). The MULE, chrono and larva gaps name their rounds: the casts (or spending rounds) the mean is taken over, per game on the multi page (`WindowSums.getWaitCount` / window games). **Spending gap is renamed larva gap** in the tables and help; the code keeps its `SpendingGap` names. The Zerg **inject-missed larva row follows the inject uptime** (replay and multi pages; pixel references and the view golden check follow). The multi dumps' Zerg lines are unchanged; their T/P lines carry the page texts.
  - **Supply table blocked time** reads `41s` (then everywhere, see below). **Replay page player names** as the multi page's headings: bold, 1.25 times the page font, in the player's color (`LarvaFonts.scaled`, cached; the name line is 5 px taller).
  - **The unit right after the number everywhere:** `LarvaSupplyTooltipText.duration` gives `9s` (tooltips, rail lines, tables), as do the legend's tick thresholds, the supply hints (`LarvaSupplyVocabulary`) and the help pages. Dumps and logs (`ms`) are unchanged.
  - **Release 4.0 built** (`LarvaSecondsLost-4.0.zip`, CHECK_RELEASE passed, local install checked on a PvZ replay): changelog, "What it shows" and the manifest describe Terran and Protoss; published to the Pages clone, pushed by the maintainer the same day; `SMOKE_CHECK_RELEASE` passed (the live 4.0 downloads, matches every checksum and installs). Source committed as `version 4.0`; the multi goldens now write `key=<redacted>` (`-Dlarva.dump.redactKeys=true` in the golden runs), so no identity key is committed.
  - **Multi analysis race boxes:** the last checked box stays enabled; unchecking it is refused (`KeepOneCheckedModel`). The third box stays disabled while two are checked.

## 9. Must-knows (blog material)

Filled by S14 and the release: what the epic found that a Terran or Protoss player, or a coach, should know, with the numbers to quote.

- **Constant worker production in the opening separates the leagues best:** the CC or Nexus is busy 65% (Terran) and 50% (Protoss) of the first six minutes in silver, 91% and 87% for pros (ρ with MMR +0.60 / +0.55).
- **Energy waits, not energy at the cap:** almost nobody lets an orbital or a nexus reach 200 energy, but the time from 50 energy to the next cast falls from 415 loops (19 s) in silver to 60 loops (3 s) for pro Terrans in the early game; Protoss chrono waits fall from 50 s to 26 s.
- **Where chrono goes hardly matters:** 89–99% of chrono lands on a busy building in every league. When it is cast matters.
- **Pros build less production than their income could feed:** in the early game production could spend 63–67% of income for pros, and the mid game sits near 100% only from master up; silver players overbuild to 138% (Terran) and 167% (Protoss, gold).
- **Army production over the whole game** rises with every league: silver Terrans keep their production busy 42% of the time it could produce, pros 63%; Protoss 35% and 54% (TvZ / PvZ, ρ +0.50 / +0.36). Reactors show it most: in the early game a silver Terran's second reactor slot works 35% of the time, a pro's 77%.
- **Floating money** (unspent minerals and gas) separates the leagues in every phase for both races (|ρ| 0.51–0.66): in the mid game 1,400–1,700 in silver and gold, 370 (Terran) and 500 (Protoss) for pros.
