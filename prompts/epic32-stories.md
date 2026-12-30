# Epic 32 — Implementation stories

| | |
|---|---|
| **Epic** | [prompts/epic32-phase-time-lines.md](epic32-phase-time-lines.md) (D-01 to D-05) |
| **Created** | 2026-12-30, after the release (the stories were first kept only as the epic's table; the maintainer asked for a stories file per epic) |
| **Status** | Done: 4.6.2 released 2026-12-30 |
| **Commits** | 516de66 (S01 to S03), d22e1ee (S05), 9353bcf (S04 notes), 4bc6f5d (released) |
| **Precedence** | 1. the maintainer's decisions (epic §2) → 2. this file → 3. the rest of the epic |

Written for the agents that implement or change Epic 32's features and for the maintainer who reviews them.

## 0. Read this first

### 0.1 Binding decisions

| Topic | Decision | Epic |
|---|---|---|
| Whose phases | The Zerg player's; in a game without Zerg the first player on the page; in ZvZ the first Zerg. | D-01 |
| Missing phase | Taken from the other player; a phase no player reached leaves its line off. | D-02 |
| Reached | A phase is reached when it starts before the player's game ends. | D-03 |
| When | Whenever the page gets another model (new replay, refresh); clicks work as before. | D-04 |
| Version | 4.6.2: Scelight versions have three parts, 4.6.1.1 cannot exist. | header |

### 0.2 Rules for every story

- Java 7 source level; Swing only on the EDT; colors only from `LarvaPalette`.
- Phase starts are loops; times shown only through `LarvaGameClock`.
- Module texts are impersonal, with correct plurals.
- Nothing is committed unless the maintainer asks; the push of a release needs the maintainer.

## 1. Story index

| Story | Title | Depends on |
|---|---|---|
| E32-S01 | Phase line preset | Epic 31 S05 |
| E32-S02 | Help, legends, release texts | S01 |
| E32-S03 | Checks | S01, S02 |
| E32-S05 | Wider race legends | — |
| E32-S04 | Release 4.6.2 | S03, S05 |

### E32-S01 Phase line preset

**Files:** `LarvaPhaseLinePreset.java` (new), `LarvaTimelinePreviewComp.java`, `LarvaPhaseLinePresetTest.java` (new), `LarvaPhaseTableRenderFixture.java`.

**Do:**
- `playersByPriority(model)`: the Zerg phase tables in page order (row groups, then the rest of the phase table map), then the Terran/Protoss analyses' phases in page order (production lanes, then the rest).
- `startIfReached(intervals, phase)`: the start loop when it is before the END interval's end, else `null`. `firstStart(players, phase)`: the first player's reached start.
- `apply(lines, model)`: line 1 = MID start, line 2 = LATE start; no model = both off.
- `setTimelineModel` calls `apply` where Epic 31 called `clear`.
- The phase table pixel fixture clears the lines after setting the model: its references show the tables only.

**Done when:** tests cover reached/not reached, the fallback to the next player, a phase no player reached, no model.

**Done:** `LarvaPhaseLinePresetTest` (5 tests); 963 tests pass.

### E32-S02 Help, legends, release texts

**Files:** `help/larva-module-help.html`, the three `help/larva-timeline-legend-*.html`, `release/resources/Scelight-mod-x-manifest-template.xml`, `release/site/index-template.html`.

**Do:** say that a replay opens with the lines at the starts of mid and late game (the module help also says whose phases and the fallback). Impersonal.

**Done:** as above.

### E32-S03 Checks

**Do:** `ant TEST`, the eight golden targets, Scelight with a TvZ replay (Zerg's phases) and a TvP replay (first player's phases), via `page-press` outside the rails, which logs the lines.

**Done:** TvZ "2026-07-03 - (T)CookieMan VS (Z)Scorpion": line 1 at 6:04, no late game, line 2 off. TvP "tvp-pro - (T)HeroMarine VS (P)ShoWTimE": 4:10 and 7:58 as ShoWTimE's phase table, `Δ 3:48`. The fallback is covered by unit tests only.

### E32-S05 Wider race legends

**Files:** the three `help/larva-timeline-legend-*.html`.

**Do:** the maintainer found the Terran legend too tall. Scelight's `PopupIcon` puts every tip in a `<body style='width:350px;'>`; a `<table width="900">` inside widens it, as the module help's 700 px table does. 700 px would still be 1269 px tall, over a 1200 px screen.

**Done:** measured with Java's default font: Terran 454 x 1820 px before, 900 x 1014 after; Protoss 900 x 1014; Zerg 900 x 878. Not opened in Scelight by an agent (no mouse tool); the maintainer can hover it.

### E32-S04 Release 4.6.2

**Files:** `release/release.properties`, the changelog line, the manifest text.

**Do:** `BUILD_RELEASE`; after the maintainer confirms `PUBLISH_RELEASE` and a commit in the Pages clone; the maintainer pushes; `SMOKE_CHECK_RELEASE`; the "released" commit; merge into `main`.

**Done:** pushed 2026-12-30, smoke check OK, merged into `main` (4bc6f5d).
