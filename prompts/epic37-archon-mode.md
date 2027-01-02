# Epic 37 — Archon mode

| | |
|---|---|
| **Branch** | `epic37-archon-mode` (from `main` at 8d64c35, 5.1) |
| **Asked** | 2027-01-02, the maintainer: "can you see the last two matches. and many more customs in my acc: archon mode bugs some stuff. epic and minor version for as good as possible archon mode support. the bug in the last two replays is that the chronos of archon toss are missed. there are reps for archon zerg and terran somewhere in the years in my folder. even double archons." |
| **Answered** | 2027-01-02, the maintainer, on OQ-1 to OQ-3 (§4) |
| **Release** | **5.2** |
| **Stories** | [epic37-stories.md](epic37-stories.md) |
| **Status** | Done 2027-01-02: 5.2 committed here and in the Pages clone; waits for the maintainer's push and the smoke check. |

Written for the agents that implement the epic and for the maintainer who reviews it.

## 1. Goal

In archon mode two or more people play one base together. To the game they are **one player with several users**: one bank, one army, one set of statistics, but each person has their own commands, selection and control groups.

From 5.2 an archon team is a player like any other on the replay page: one block with everything the team did, whoever did it. The multi page can average a team's archon games.

## 2. Decisions

D-05, D-06 and D-08 are the maintainer's answers of 2027-01-02. The others are the agent's: review them.

| # | Decision | Why |
|---|---|---|
| D-01 | **Players come from the tracker, not from Scelight's list.** The `PlayerSetup` events say which users play which tracker player. Every user of a player counts as that player. | It is how the game counts, and it holds in all 558 archon games found (F-2). Scelight's list holds people in slot order, so in 136 games it names the wrong team (F-3). |
| D-02 | **One adapter at the door.** Where the module loads a replay, an archon replay is turned into a game between its tracker players; the analysis behind it stays as it is. Replays without archon teams pass through untouched. | One place knows about archon mode. Every analysis, present and future, gets it right. |
| D-03 | **Replays on which Scelight fails** are opened as well: the module asks for the parsed replay and builds the players itself. | Scelight's own processor crashes on 97 of the 558 games (F-4). |
| D-04 | **The team's name** is the partners' names in lobby order, joined with ` + `: `Anna + Ben`. Its color is the team leader's. | The color is the one seen in the game. |
| D-05 | **The team is one player.** The page does not say which partner did what. | The maintainer's answer, over shares per partner and names in the cast tooltips. |
| D-06 | **Ranks stay.** A team is ranked as one player; the help says that the team is compared with solo players. Ladder archon games carry the team's own MMR, the same for every partner; custom games have none and use the league of the hub or page, as today. | The maintainer's answer, over no ranks for teams. |
| D-07 | **Each partner keeps their own selection and control groups**; only the finished commands are put together. The team plays until its last partner leaves. | A command acts on what that person has selected. In 20 of 749 teams one partner left 50 s or more before the end. |
| D-08 | **Multi page: a fourth choice, *Archon*,** next to Ladder, Customs and Mixed. It takes only archon games between two players, ladder and custom alike. The tracked player is the **team**: the same people are the same team, whatever their names or order; another partner makes another team. Solo players in archon games are not tracked. The other three choices leave archon games out, now with the reason *archon*. | The maintainer's answer, over one person with all partners, and over leaving them out. |
| D-09 | **"1v1" means two tracker players**, so the difference lanes, the Terran and Protoss blocks, matchups and opening new replays automatically work for 1 against 2, 2 against 2 and up to 4 against 3. | The game has one Protoss, whoever plays it. |
| D-10 | Fixtures are archon games from the public corpus, not the maintainer's games with friends. The golden has player ids, no names. | Privacy. |

## 3. Facts

Measured on 2027-01-02 over 52,419 replay files on the maintainer's computer, which hold **558 different archon games** (builds 51702 to 98745): 549 with two tracker players, 9 with three or four.

**F-1. Shapes** of the 523 two-player games longer than 3 minutes: 320 are one person against a team, 191 a team against a team, 12 a team against the computer. Teams have 2 people (650), 3 (58) or 4 (6). By race: Zerg 334, Protoss 237, Terran 142, one unknown.

**F-2. How a replay stores a team:**

| Where | What |
|---|---|
| Tracker `PlayerSetup` (loop 0) | one event per **user**: `playerId`, `userId`, `slotId`. Partners have the same `playerId`. `slotId` is the index into the lobby slots. Checked on all 558. |
| Lobby slots | the leader has no `tandemLeaderId`; a partner's `tandemLeaderId` is the leader's user id |
| `replay.details` | one entry per **person**, matched by `workingSetSlotId` (553 of 558; in the other 5 the A.I. is an archon team with two slots, and only the first has an entry) |
| Tracker events | player ids only: nothing says which partner |
| Game events | user ids: commands, selections, control groups and leaves are per person |
| `scaledRating` | the team's MMR in ladder games, equal for the partners in 128 of 128 teams; absent in custom games |

Player ids follow the lobby order in only 495 of the 558 games, so they cannot be guessed from the slots.

**F-3. What 5.1 does** with the 549 two-player games:

| Result | Games |
|---|---|
| Does not open | 93 |
| Opens, a Terran or Protoss block is missing | 222 |
| Opens with a block for a player who does not exist | 27 |
| Opens with a wrong name or race for at least one player | 136 (also in the two rows above) |

Where a Terran or Protoss team is shown, only one partner's commands count. In the maintainer's last two games the partner who was left out cast all the chronos: nine nexuses with "no casts", 4,474 energy missed.

**F-4. Why Scelight fails on 97 games.** In archon mode `RepProcessor` keeps only the slots whose index equals a player's `workingSetSlotId`, then looks up leaving players by an id beyond that shorter list (`trackPlayerLeave`, `completeWinnerDetection`). The parsed replay itself is fine: `IRepParserEngine.parseReplay` returns all 558.

**F-5. Both partners matter.** The busiest partner gives a median 66% of a team's commands (10th to 90th percentile 51% to 82%).

## 4. Decided questions (maintainer, 2027-01-02)

| # | Question | Decided |
|---|---|---|
| OQ-1 | The multi page and archon games. | **Own choice, per team** (D-08) |
| OQ-2 | Should the page say which partner did what? | **No, one player** (D-05) |
| OQ-3 | Ranks for archon teams. | **Rank the team as one player** (D-06) |

## 5. Not in this epic

- Statistics per partner (D-05).
- Team games with archon teams, three or more tracker players: names and values are right, but the page shows what it shows for any team game.
- Repairing Scelight's own pages for archon replays.
- Archon bands: teams are ranked on the solo players' curves (D-06).

## 6. Results

2027-01-02, version 5.2, commit d0b4d74.

| Check | Result |
|---|---|
| `ant TEST` | OK, 1,069 tests |
| Ten golden targets | all match; the nine older ones unchanged |
| All 558 archon games | all open, also the 97 Scelight fails on. Names, races and MMR equal a separate Python reading. Every Terran or Protoss team in a two-player game has its block. |
| Chronos against a separate Python count of all partners' commands | equal in all seven games counted: the maintainer's three of that morning (27, 31, 25), two older ones (27, 15) and two fixtures (13, 14) |
| The maintainer's last game, 5.1 against 5.2 | energy missed 4,474 → 2,927; the nexuses show their casts |
| In Scelight, by eye | eight archon games: Protoss, Zerg and Terran teams, one person against a team, teams against teams, a game 5.1 could not open, teams of three and four, and a team against the A.I. |
| Multi analysis, *Archon*, 490 files with Zerg and Protoss | 18 s: 394 eligible, 9 *not archon* (the games with three or four players), 0 failed |
| Multi analysis, *Mixed*, the 400 newest files, 5.1 against 5.2 | every number the same. 5.1's "not 1v1 93" is now "archon 45, not 1v1 48". |
| Page snapshots of five 1v1 games and a 2v2, 5.1 against 5.2 | identical files |

Found by the check in Scelight and fixed: in five games the A.I. is an archon team with two slots. Scelight's cached replays have no tracker events, so the multi page's pre-check counted three players and left such games out.

Limits that stay:

- **The A.I. as Terran or Protoss has no block**, as in any 1v1 against it: it gives no commands.
- **Ranks on the multi page can be `n/a` for a team with many games.** One game of patch 5.0.16, which started with 8 workers, leaves its whole column without ranks (Epic 27, OQ-2). That rule is older than this epic.
- **The dump tools behind the league bands** still read Scelight's own list. Archon games never entered the bands: all 14 in the corpus index fail its 1v1 ladder rule.
- **The seven fixtures** are public downloads and hold their players' nicknames inside the replay files. The golden has none.
