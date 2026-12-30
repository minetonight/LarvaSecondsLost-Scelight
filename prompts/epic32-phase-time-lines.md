# Epic 32 — Time lines open at the game phases

| | |
|---|---|
| **Branch** | `epic32-phase-lines` (from `main` at dfd885a, 4.6.1) |
| **Asked** | 2026-12-30, the maintainer: "make a feature version: the marker lines must be pre-selected, pre-shown at the starts of midgame and lategame if any. if posssible 4.6.1.1, if not 4.6.2" |
| **Release** | **4.6.2**: Scelight's module version has three parts (major, minor, revision), so 4.6.1.1 cannot exist |
| **Stories** | [epic32-stories.md](epic32-stories.md) |
| **Status** | Done: 4.6.2 released 2026-12-30 (pushed, smoke check OK) |

Written for the agents that implement the epic and for the maintainer who reviews it.

## 1. Goal

Epic 31's two time lines start empty. From 4.6.2 a replay page opens with line 1 at the start of mid game and line 2 at the start of
late game, so the span between them is the mid game at a glance. Clicks work as before.

## 2. Decisions

| # | Decision |
|---|---|
| D-01 | Phases belong to a player (mid game above 36 workers, late game above 66, `LarvaGamePhase`), so the lines follow one player: **the Zerg player; in a game without Zerg the first player on the page** (maintainer, 2026-12-30). In ZvZ the first Zerg on the page. |
| D-02 | A phase that player never reached is **taken from the other player** (maintainer, 2026-12-30). A phase no player reached leaves its line off: a short game can open with line 1 only, or with none. |
| D-03 | A phase counts as reached when it starts before the player's game ends: `LarvaPhaseIntervalResolver` starts a phase never reached at that end. |
| D-04 | The preset runs where Epic 31 cleared the lines: whenever the page gets another model (a new replay, a refresh). Clicks, Ctrl+click and `page-lines` work on the preset lines as on any. |
| D-05 | The multi page has no time lines; nothing changes there. |

## 3. Stories

| Story | What | State |
|---|---|---|
| E32-S01 | `LarvaPhaseLinePreset`: the players' phase intervals in order (Zerg phase tables in page order, then Terran/Protoss analyses in page order), the first reached start per phase, `apply` to the lines; `LarvaTimelinePreviewComp.setTimelineModel` calls it instead of `clear`. Tests: `LarvaPhaseLinePresetTest`; the phase table pixel fixture clears the lines, its references show the tables only. | done |
| E32-S02 | Help, the three legends, the manifest text and the 4.6.2 changelog line say that a replay opens with the lines at the starts of mid and late game. | done |
| E32-S03 | Checks: `ant TEST`; Scelight with a TvZ replay (line 1 at the Zerg's mid game, no late game in the game: line 2 off) and a TvP replay (the first player's mid and late game). | done |
| E32-S05 | The race legend popups (`larva-timeline-legend-*.html`) are 900 px wide (maintainer 2026-12-30: "the terran tooltip on top of page is too many lines"). Scelight's `PopupIcon` puts every tip in a 350 px body; a wider table inside it widens the popup, as the module help's 700 px table does. Measured with Java's default font: Terran 454 x 1820 px before, 900 x 1014 after (700 px would still be 1269 px tall, over a 1200 px screen). | done |
| E32-S04 | Release 4.6.2: version, `BUILD_RELEASE`, `PUBLISH_RELEASE` after the maintainer confirms; the maintainer pushes, then `SMOKE_CHECK_RELEASE`. | done (pushed 2026-12-30, smoke check OK) |

## 4. Results (2026-12-30)

- `ant TEST`: 963 tests OK.
- TvZ "2026-07-03 - (T)CookieMan VS (Z)Scorpion" (7:54): line 1 at 6:04, the Zerg's mid game start (phase table: early 0:00–6:04); neither player reached late game, line 2 off.
- TvP "tvp-pro - (T)HeroMarine VS (P)ShoWTimE": the first player on the page is ShoWTimE (Protoss); lines at 4:10 and 7:58, as their phase table (mid 4:10–7:58), span Δ 3:48.
- The fallback to the other player is covered by the unit tests (no replay at hand where the Zerg misses a phase the opponent reaches).
