# Epic 34 — Implementation stories

| | |
|---|---|
| **Epic** | [epic34-tooltips.md](epic34-tooltips.md) (D-01 to D-06) |
| **Created** | 2026-12-31 |
| **Status** | Done 2026-12-31: 5.0.1 committed in the Pages clone; the maintainer pushes |
| **Precedence** | 1. the maintainer's decisions (epic §2) → 2. this file → 3. the rest of the epic |

Written for the agents that implement Epic 34 and for the maintainer who reviews them afterwards.

## 0. Rules for every story

- Java 7 source level: no lambdas, no default methods, no Java 8 API.
- Colors only from `LarvaPalette`; Swing only on the EDT.
- Text-dependent sizes through `LarvaTextScale` (Epic 31).
- Module texts are impersonal; this epic changes no text.
- Never run a headless tool (goldens) while Scelight is running; stopping Scelight to test or deploy is allowed.
- The push of a release needs the maintainer.

## 1. Story index

| Story | Title | Depends on | Status |
|---|---|---|---|
| S01 | `LarvaToolTips`: one themed tooltip and the "above the area" placement | — | done |
| S02 | Multi page tables: the shared tooltip above the cell | S01 | done |
| S03 | Replay page header line, league label and boxes: the shared tooltip | S01 | done |
| S04 | Dev command `tooltip-at` to check a tooltip in Scelight | S01 | done |
| S05 | Landing screenshot: Serral vs Clem at pro, light theme | — | done: sc1, 2026-02-06 Tourmaline |
| S06 | Help, notes, release 5.0.1 | S01–S05 | done: 5.0.1 in the Pages clone |

## 2. Stories

### S01 `LarvaToolTips`

**Files.** New `LarvaToolTips` (create, place), `LarvaTimelinePreviewComp` (uses it; `OwnBackgroundToolTip` moves there), tests `LarvaToolTipsTest`, `LarvaDarkToolTipTest`.

**Do.**
1. `LarvaToolTips.create(owner, lookAndFeelTip, palette, textScale)`: the light theme returns the look and feel's tooltip with the scaled font; the dark theme an `OwnBackgroundToolTip` in the palette's colors and border, scaled.
2. `LarvaToolTips.Anchor.above(owner, event, text, area)`: the timeline's rule (D-02) as a small class with its state (text, x, height); null near the screen's top.
3. The timeline uses both; its tooltips look and sit as in 5.0.

**Done when.** The timeline's tooltip tests pass unchanged; new tests: light keeps the look and feel's class, dark the palette's colors, the font follows the scale, the place is 4 px over the area's top and keeps its x while the text stays.

### S02 Multi page tables

**Files.** `LarvaTableComp`, `LarvaTablePainter` (the cell at a point), test `LarvaTableCompToolTipTest`.

**Do.** `LarvaTableComp` keeps its palette and text scale (already given by the theme and font appliers) and creates its tooltip with `LarvaToolTips.create`; `getToolTipLocation` puts it above the hovered cell.

**Done when.** A dark table's tooltip has the dark background and the scaled font; its location is above the cell; a light table's is the look and feel's.

### S03 Replay page labels and boxes

**Files.** New `LarvaToolTipLabel` (a `JLabel` with the shared tooltip, above the label), `LarvaLeaguePicker` (its two boxes show the picker's tooltip, shared look, above the box), `LarvaPageLeagueBar`, `LarvaReplayPageComp` (header line). The palette and the scale come from the page's `LarvaThemeBinding`.

**Done when.** In the dark theme the header line's, the league label's and both boxes' tooltips are dark, scaled and open above them; the hub's picker, which has no tooltip, is unchanged.

### S04 Dev command `tooltip-at`

`tooltip-at <label|multi:index> <x> <y>`: the page component at that point of the page, its tooltip text, the tooltip's class, background and font size, and where it would open relative to the point. Checks S02 and S03 in a running Scelight without moving the mouse.

### S05 Landing screenshot

Serral vs Clem (one of the maintainer's three 2026 replays), light theme, page league `pro`, `page-snapshot` at 1600 px; the one where Serral is most green. Replace `release/site/img/zerg-replay.png` and its thumbnail; caption and alt text name the game and "ranked at pro".

### S06 Help, notes, release 5.0.1

Help: one sentence that every tooltip opens above what it describes. Changes line for 5.0.1. Version 5.0.1, `BUILD_RELEASE`, local check, `PUBLISH_RELEASE`, commit in the Pages clone; the maintainer pushes; smoke check; merge into main.

## 3. Results (2026-12-31)

- **S01–S03.** `LarvaToolTips` holds the look (`create`, `createInPage` for components without a palette of their own, `OwnBackgroundToolTip`) and the place (`Anchor.above`). The timeline uses both, so its tooltips look and sit as in 5.0. `LarvaTableComp` (multi page) keeps its palette and opens its rank tooltips above the cell. `LarvaToolTipLabel` (header line, league labels) and `LarvaToolTipComboBox` (league and tier boxes; the look and feel's copy of the tooltip on the arrow button is removed) take the page's palette and font size from its `LarvaThemeBinding`. `LarvaLeaguePicker.setToolTipText` gives the hint to its labels and both boxes.
- **S04.** `tooltip-list <label|multi:index>` and `tooltip-at <label|multi:index> <x> <y>`. Checked in Scelight, dark theme: on the replay page the header line, the league label and both boxes, and a timeline rank all give `OwnBackgroundToolTip #30343a` opening 11–17 px above the point; on a multi page of the pro fixtures a rank cell gives the same, 8 px above the cell's point.
- **Found on the way:** a multi page of one game said "in these 1 games". `LarvaAggregator.levelText` now reads "in this game (3,780 MMR, …)" for one game (test `oneGameReadsInTheSingular`).
- **S05.** Of the maintainer's three Serral vs Clem replays, ranked at pro: 2026-02-06 on Tourmaline (24 min, Clem won) is the greenest. Serral has 5 of 7 milestones green ▲ and larva generation green in early and mid game; the reds are his late game. Clem is green nearly everywhere. Taken with the page selected, since a hidden page takes a theme change only when shown.
- **S06.** Help: the tooltips open above what they describe, and the dark theme covers all tooltips of the replay and multi pages. Changes line for 5.0.1. `ant TEST` 1034 OK (twice), the 8 golden targets pass, `CHECK_RELEASE` passes; installed, Scelight runs 5.0.1 and the tooltips check as above. `PUBLISH_RELEASE`, commit `Larva Seconds Lost 5.0.1` in the Pages clone.
- **Left:** the maintainer's push, then `ant SMOKE_CHECK_RELEASE` and the merge into main.
