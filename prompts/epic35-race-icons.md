# Epic 35 — Race icon before the player's name

| | |
|---|---|
| **Branch** | `epic35-race-icons` (from `main` at 49b6292, 5.0.1) |
| **Asked** | 2026-12-31, the maintainer: "before the player name add the faction symbol in the replay page and on the multypage. use the icons within scelight. make a release" |
| **Added** | 2026-12-31, the maintainer: "rename larva gap to larva spending gap everywhere. in the same feature version." (D-08) |
| **Release** | **5.0.2** (maintainer), published only after the maintainer pushes |
| **Stories** | [epic35-stories.md](epic35-stories.md) |
| **Status** | Done 2026-12-31: 5.0.2 (with D-08) committed in the Pages clone; results in the stories §3 |

Written for the agents that implement the epic and for the maintainer who reviews it.

## 1. Goal

The replay page heads each player's block with the name in the player's color; the multi page heads each column with the name. Neither
shows the race. From 5.0.2 a race icon stands before the name on both pages.

## 2. Decisions

| # | Decision | Why |
|---|---|---|
| D-01 | The icons are Scelight's own race icons (`IRace.getRicon()`: Zerg, Terran, Protoss), the ones of its replay lists. | "use the icons within scelight". |
| D-02 | Replay page: before the name that heads each player's block, Zerg and Terran/Protoss alike. Multi page: before the name that heads each player's column. | "in the replay page and on the multypage". |
| D-03 | The icon is as tall as the name's letters (the font's ascent) and follows the font size (Epic 31); 4 px (scaled) between icon and name. | It reads as part of the heading at every font size. |
| D-04 | A player without a known race (random before the game, observers, unknown) shows no icon; the name stays where it was. | Scelight's Random icon is empty. |
| D-05 | Texts, dumps and goldens are unchanged; tests that build the pages without Scelight show no icons (the icons come in through a small interface, like the league icons of Epic 27). | Only the look was asked. |
| D-06 | The landing page's Zerg screenshot is retaken (same game, Serral vs Clem at pro, light), so it shows the icons. | The landing shows the current look. |
| D-07 | Release 5.0.2. | The request. |
| D-08 | *Larva gap* becomes *larva spending gap* in every text a user sees: the phase and multi tables (*Larva spending gap [s]*, *larva spending gap ranking*), the gap histogram's dropdown and empty text, the multi page's help line, the help, the module description and the landing page's feature list; also in code comments. Property keys and class names stay. Old Changes lines and old planning notes keep the name they had. Both landing screenshots are retaken; the multi one (Serral and Classic, 93 replays) replaces the pre-5.0 one, whose replay list no longer exists. | "everywhere. in the same feature version." |
