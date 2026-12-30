# Epic 33 — Implementation stories

| | |
|---|---|
| **Epic** | [prompts/epic33-axis-marks.md](epic33-axis-marks.md) (D-01 to D-08) |
| **Created** | 2026-12-30 |
| **Status** | Done: 4.6.3 released 2026-12-30 |
| **Commits** | 8058692 (S01 to S04), 86ec96f (S05, S06), 749d49a (S07, S08 notes), then the "released" commit |
| **Precedence** | 1. the maintainer's decisions (epic §2) → 2. this file → 3. the rest of the epic |

Written for the agents that implement Epic 33 and for the maintainer who reviews them afterwards.

## 0. Read this first

### 0.1 Binding decisions

| Topic | Decision | Epic |
|---|---|---|
| Where | Each player's own block axis. | D-01 |
| Phases | MG, LG, EG where mid, late and end game start, when reached; no early game tick; one color. | D-02 |
| Milestones | Reached ones only: `🔧×44` (painted wrench), `100`, `4×Q`; one color per group. | D-03 |
| Hover | Full name and game time. | D-04 |
| Layout | Staggered in any row; the axis grows one text line per extra row. | D-05 |
| Colors | Phases violet, workers green, supply orange, queens pink, both themes. | D-06 |
| Unchanged | Multi page, goldens; pixel references regenerated, differing only on the axes. | D-07 |
| Version | 4.6.3 after the maintainer confirms. | D-08 |

### 0.2 Rules for every story

- Java 7 source level: no lambdas, no default methods, no Java 8 API.
- Colors only from `LarvaPalette`; Swing only on the EDT.
- Compute in loops; show times only through `LarvaGameClock` (`knowhow/time-management.md`).
- Text-dependent sizes through `LarvaTextScale` (Epic 31 §5); at Scelight's size the axis without marks is as in 4.6.2.
- Module texts are impersonal, with correct plurals.
- Never run a headless tool while Scelight is running; stopping Scelight to test or deploy is allowed.
- Nothing is committed unless the maintainer asks; the push of a release needs the maintainer.

## 1. Story index

| Story | Title | Depends on |
|---|---|---|
| E33-S01 | Marks of a player | — |
| E33-S02 | Staggered label layout | — |
| E33-S03 | Mark painter and palette | S01, S02 |
| E33-S04 | The page paints the marks and grows the axes | S03 |
| E33-S05 | Dev command `page-marks` | S04 |
| E33-S06 | Help and legends | S04 |
| E33-S07 | Checks and pixel references | S01 to S06 |
| E33-S08 | Release 4.6.3 | S07 |

### E33-S01 Marks of a player

**Files:** `LarvaAxisMark.java` (new), `LarvaAxisMarks.java` (new), `LarvaAxisMarksTest.java` (new).

**Do:**
- `LarvaAxisMark`: loop, group (`PHASE`, `WORKERS`, `SUPPLY`, `QUEENS`), short label, tooltip.
- `LarvaAxisMarks.of(model, player)`: the player's phase intervals (the Zerg phase table, else the Terran/Protoss analysis in the report); one mark per reached mid, late and end game (`LarvaPhaseLinePreset.startIfReached`; early game none, D-02). One mark per reached milestone of `LarvaMilestone.of(race)` (race from the report, Zerg when unknown). Sorted by loop, phases first on a tie.
- Labels: `MG`, `LG`, `EG` (end game); workers `×44` (the painter adds the wrench); supply `100`; queens `4×Q`.
- Tooltips: `Mid game (MG) from 4:10`, `44 drones at 5:14` (`getLabel(race)`: SCVs, probes), `100 supply at 7:22`, `4 queens at 5:33`.

**Done when:** tests cover a Zerg and a Terran player, an unreached phase and milestone, labels, tooltips and order.

**Done:** `LarvaAxisMarksTest` (5 tests).

### E33-S02 Staggered label layout

**Files:** `LarvaAxisMarkLayout.java` (new), `LarvaAxisMarkLayoutTest.java` (new).

**Do:** pure: given the axis left and right, the widths of `0:00` and the length label, and each mark's x and label width, place `0:00` and the length in row 0, then each mark in order in the first row whose labels it does not overlap (a gap of a few pixels), centered on its x and kept inside the axis. Returns each label's left and row, and the row count.

**Done when:** tests cover no overlap (all in row 0), overlaps going to rows 1 and 2, the first free row being reused, clamping at both ends.

**Done:** `LarvaAxisMarkLayoutTest` (5 tests).

### E33-S03 Mark painter and palette

**Files:** `LarvaAxisMarkPainter.java` (new), `LarvaPalette.java`, `LarvaAxisMarkPainterTest.java` (new).

**Do:**
- Palette: `axisPhase`, `axisWorkers`, `axisSupply`, `axisQueens` for dark and light (D-06), readable on the page background.
- Painter (holds palette and text scale like the others): `rows(fm, marks, …)` for the height; `paint(g, fm, marks, …, hotspots)`: ticks on the axis line in the group color (phases a little longer), labels in their rows in the same color, the wrench before a worker label, a hotspot per label and tick with its tooltip.
- The wrench: a few Java2D strokes sized from the font's ascent.

**Done when:** a test paints marks and finds each group's color at its tick and the hotspots with the tooltips.

**Done:** palette dark: violet 200,150,255, green 110,215,130, orange 255,140,90, pink 255,125,200; light: 120,60,190, 20,125,50, 200,70,20, 185,30,120. `LarvaAxisMarkPainterTest` (2 tests).

### E33-S04 The page paints the marks and grows the axes

**Files:** `LarvaTimelinePreviewComp.java`.

**Do:** `paintBlockAxis` takes the player and paints the marks under the `0:00`/length row; the axis height is per player (`blockAxisHeight` + extra rows × the text line); `updatePreferredHeight` and `productionSectionHeight` use it; a resize relays out (the existing listener).

**Done when:** the Zerg and Terran/Protoss blocks show their marks and the content below starts below the last label row.

**Done:** checked on TvZ, TvP and ZvZ (epic §3).

### E33-S05 Dev command `page-marks`

**Files:** `LarvaDevReplayCommands.java`, `knowhow/running-scelight.md`.

**Do:** `page-marks <label>` logs, per player, each mark's label, time and row, for the eye check without a mouse.

**Done:** `describeAxisMarks()` on the page; documented in `knowhow/running-scelight.md`.

### E33-S06 Help and legends

**Files:** `help/larva-module-help.html`, the three `help/larva-timeline-legend-*.html`, release texts.

**Do:** describe the ticks, the labels and their colors, and the hover. Impersonal.

**Done:** the module help's time axis sentence and each legend's Time axis entry (identical in the three, as `LarvaTimelineLegendTest` requires).

### E33-S07 Checks and pixel references

**Do:** `ant TEST`; regenerate `phase-table-wide.png` and `phase-table-narrow.png` on Java 17 and check the old and new differ only on the axes; the eight golden targets; Scelight eye check with TvZ, TvP and a ZvZ in both themes and at font size 20, with `page-marks` and screenshots.

**Done:** see the epic's §3 Results.

### E33-S08 Release 4.6.3

**Files:** `release/release.properties`, `release/site/index-template.html`, `release/resources/Scelight-mod-x-manifest-template.xml`.

**Do:** version 4.6.3, changelog line, manifest bullet; `BUILD_RELEASE`; after the maintainer confirms `PUBLISH_RELEASE` and a commit in the Pages clone; the maintainer pushes; `SMOKE_CHECK_RELEASE`; the "released" commit.

**Done:** pushed 2026-12-30, smoke check OK, merged into `main`.
