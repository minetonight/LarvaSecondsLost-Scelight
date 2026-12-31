# Epic 35 — Implementation stories

| | |
|---|---|
| **Epic** | [epic35-race-icons.md](epic35-race-icons.md) (D-01 to D-07) |
| **Created** | 2026-12-31 |
| **Status** | Done 2026-12-31: 5.0.2 committed in the Pages clone; the maintainer pushes |
| **Precedence** | 1. the maintainer's decisions (epic §2) → 2. this file → 3. the rest of the epic |

Written for the agents that implement Epic 35 and for the maintainer who reviews them afterwards.

## 0. Rules for every story

- Java 7 source level: no lambdas, no default methods, no Java 8 API.
- Text-dependent sizes through `LarvaTextScale` / the font in use (Epic 31).
- Module texts are impersonal; this epic changes no text.
- Never run a headless tool (goldens) while Scelight is running; stopping Scelight to test or deploy is allowed.
- The push of a release needs the maintainer.

## 1. Story index

| Story | Title | Depends on | Status |
|---|---|---|---|
| S01 | `LarvaRaceIcons`: the interface and Scelight's icons behind it | — | done |
| S02 | Replay page: the icon before each player's name | S01 | done |
| S03 | Multi page: the icon before each column's name | S01 | done |
| S04 | Landing screenshot, help, release 5.0.2 | S01–S03 | done: 5.0.2 in the Pages clone |
| S05 | Rename *larva gap* to *larva spending gap* (D-08) | — | done: in 5.0.2 |

## 2. Stories

### S01 `LarvaRaceIcons`

**Files.** New `LarvaRaceIcons` (interface, `NONE`), new `LarvaScelightRaceIcons` (maps `LarvaRace` to `IRace`, `getRicon().size(height)`).

**Do.** `Icon of(LarvaRace race, int height)`; null for `OTHER`, a null race or a height below 1. Only the module and the pages create the Scelight one.

**Done when.** Tests: `NONE` gives null; the Scelight icons give null for `OTHER`, a null race and height 0. (The three races need Scelight's app classes, which the test classpath lacks: they are checked in Scelight, S04.)

### S02 Replay page

**Files.** `LarvaTimelinePreviewComp` (`setRaceIcons`, `drawPlayerName`), `LarvaReplayPageComp` (passes the Scelight icons).

**Do.** The race comes from the model's analysis report (`getRaceByPlayerName`). The icon is painted at the left pad, as tall as the name font's ascent, its bottom on the baseline; the name moves right by the icon's width plus 4 px (scaled). Without icons or race the name stays at the left pad.

**Done when.** A test paints a model with a Zerg player and icons that record their calls: one call for Zerg at the name font's ascent; without icons the existing pixel tests pass unchanged.

### S03 Multi page

**Files.** `LarvaMultiAnalysisViewModel.PlayerSection` (its race), `LarvaMultiAnalysisViewModelBuilder`, `LarvaMultiAnalysisResultsPanel` (heading label with the icon, re-sized on every font change), the page comp that creates the panel.

**Do.** The heading text is unchanged; the label's icon is the race icon at the label font's ascent, 4 px before the text.

**Done when.** A test builds the panel with recording icons: each heading has an icon of its player's race; after a font change the icon follows the new ascent; without icons the headings have none.

### S04 Landing screenshot, help, release 5.0.2

**Do.** Retake the Zerg landing screenshot (sc1, light, pro). Help: the replay page and multi page paragraphs mention the race icon. Changes line, version 5.0.2, the release flow of RELEASING.md.

**Done when.** `ant TEST`, the goldens and the release check pass; Scelight shows the icons on both pages in both themes; 5.0.2 is committed in the Pages clone.

### S05 Rename *larva gap* to *larva spending gap*

**Files.** `LarvaPhaseTableViewModels`, `gaps/GapKind`, `LarvaGapHistogramPainter`, `LarvaMultiAnalysisViewModelBuilder` (help line), the help, `Scelight-mod-x-manifest-template.xml`, the landing template; tests and the two phase-table pixel references.

**Done when.** No user-visible *larva gap* is left except the help's note on the old name; the pixel references are regenerated on Java 17 (only the two row labels change); both landing screenshots are retaken.

## 3. Results

- `ant TEST`: 1038 OK (4 new tests in `LarvaRaceIconsTest`); the pixel references are unchanged (the tests paint without icons).
- The 8 golden targets pass; `BUILD_RELEASE`: "Release check passed: LarvaSecondsLost-5.0.2.zip".
- Scelight (5.0.2 installed, dev channel), sc1 (Serral vs Clem 2026-02-06) at pro: the Zerg icon before *Serral*, the Terran icon before
  *LiquidClem*, in the dark and the light theme; the light page differs from 5.0.1's in 1,361 pixels (the icons and the names moved
  right). The multi page of the three Serral vs Clem games: the icons before *LiquidClem (EU) — Terran* and *Serral (EU) — Zerg*.
- Landing: `zerg-replay.png` and its thumbnail retaken from that light page.
- Pages clone: commit `Larva Seconds Lost 5.0.2`; no private strings (the manifest's author name as in every version).
- S05: `ant TEST` 1038 OK after regenerating `phase-table-wide.png` and `phase-table-narrow.png` (Java 17, `-Dlarva.parity.writeDir`;
  the column widths are unchanged); the 8 goldens pass. Landing: `zerg-replay.png` retaken (the dropdown reads *Larva spending gap*),
  `multi-analysis.png` retaken from the 225 Serral games of the pro corpus (Serral 83 games, Classic 10; zerg,protoss, mixed). The
  unpushed first 5.0.2 commit in the Pages clone was dropped and 5.0.2 published again (`8e97cb3`).
