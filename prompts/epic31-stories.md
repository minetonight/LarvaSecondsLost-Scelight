# Epic 31 — Implementation stories

| | |
|---|---|
| **Epic** | [prompts/epic31-time-lines-and-font-size.md](epic31-time-lines-and-font-size.md) (D-01 to D-09) |
| **Created** | 2026-12-30, after the release (the stories were first kept only as the epic's table; the maintainer asked for a stories file per epic) |
| **Status** | Done: 4.6.1 released 2026-12-29 |
| **Commits** | d112c0f (S01 to S04), 91acd35 (S05 to S07), 4fae173 (S08, S09 notes), dfd885a (released) |
| **Precedence** | 1. the maintainer's decisions (epic §2) → 2. this file → 3. the rest of the epic |

Written for the agents that implement or change Epic 31's features and for the maintainer who reviews them.

## 0. Read this first

### 0.1 Binding decisions

| Topic | Decision | Epic |
|---|---|---|
| Font size scope | Text and tooltips only; rails, lanes, bars and markers keep their pixels; whatever is laid out around text follows the text. | D-01 |
| Sizes | 10, 11, 12, 13, 14, 16, 18, 20, plus Scelight's own size if missing; default = Scelight's size. | D-02 |
| Storage | `fontSize` in `appearance.properties` next to `theme`; replay and multi pages follow at once; the hub keeps Scelight's size. | D-03 |
| Scale | factor = chosen / Scelight's size; at factor 1 every pixel is as in 4.6. | D-04 |
| Time lines | Left click line 1, right click line 2, Ctrl+click removes; only over the rails' time span, never on a group header or histogram dropdown. | D-05 |
| Time boxes | At the top of the visible part; line 1 row 1, line 2 row 2, span row 3 (amber arrow and `Δ m:ss`). | D-06 |
| Reset | The lines reset with another replay (from 4.6.2: preset at the phases, Epic 32); the multi page has none. | D-07 |
| Release | 4.6.1 after the maintainer confirms. | D-09 |

### 0.2 Rules for every story

- Java 7 source level: no lambdas, no default methods, no Java 8 API.
- Colors only from `LarvaPalette`; Swing only on the EDT.
- The pixel references (`test/resources/phase-table-*.png`) and every golden stay unchanged: at Scelight's font size nothing may move.
- Times shown only through `LarvaGameClock` (`knowhow/time-management.md`).
- Module texts are impersonal, with correct plurals.
- Nothing is committed unless the maintainer asks; the push of a release needs the maintainer.

## 1. Story index

| Story | Title | Depends on |
|---|---|---|
| E31-S01 | Font size setting | — |
| E31-S02 | Hub dropdown | S01 |
| E31-S03 | Text scale in the painters and the page | — |
| E31-S04 | The binding applies the size to the pages | S01, S03 |
| E31-S05 | Time lines | — |
| E31-S06 | Dev commands | S01, S05 |
| E31-S07 | Help and legends | S02, S05 |
| E31-S08 | Checks | S01 to S07 |
| E31-S09 | Release 4.6.1 | S08 |

### E31-S01 Font size setting

**Files:** `LarvaFontSizes.java` (new), `LarvaThemeStore.java`, `LarvaThemeManager.java`, `LarvaFontSizesTest.java` (new).

**Do:**
- `LarvaFontSizes`: `DEFAULT = 0` (Scelight's size), `OPTIONS`, `parse` (only offered sizes), `options(scelightSize)` (inserts Scelight's size if missing), `effective`, `factor(chosen, scelightSize)`.
- `LarvaThemeStore`: `loadFontSize`/`saveFontSize` with read-modify-write, so saving one key keeps the other; `DEFAULT` removes the key.
- `LarvaThemeManager`: holds the size, `FontSizeListener` (separate from the theme listener), add/remove, a listener count for the dev command.

**Done when:** a missing, bad or unoffered value reads as `DEFAULT`; saving the size keeps `theme` and back.

**Done:** as above; `LarvaFontSizesTest` covers parse, options and factor.

### E31-S02 Hub dropdown

**Files:** `LarvaHubPageComp.java`, `LarvaThemeApplierTest.java`.

**Do:** a "Font size:" label and a `JComboBox<Integer>` in a row under the "Dark theme" box. Picking Scelight's size stores `DEFAULT`. The box follows the manager (a change from the dev command moves it).

**Done when:** the box and the setting move together in both directions.

**Done:** `theHubFontSizeAndTheSettingMoveTogether`.

### E31-S03 Text scale in the painters and the page

**Files:** `LarvaTextScale.java` (new), `LarvaTablePainter`, `LarvaTableComp`, `LarvaSupplyRailPainter`, `LarvaDifferenceLanePainter`, `LarvaIncomeDeltaLanePainter`, `LarvaResourceLanePainter`, `LarvaSpendingLanePainter`, `LarvaProductionLanePainter`, `LarvaGapHistogramPainter`, `LarvaGapHistogramSection`, `LarvaTimelinePreviewComp`, `LarvaGapHistogramTest`.

**Do:**
- `LarvaTextScale`: `ONE`, `of(factor)`, `px(n)`, `atLeast(n)` (never below 4.6, for steps that also hold rails), `scaleFont(JToolTip)`.
- Painters hold the scale like the palette (`setTextScale`); static `heightOf(model)` stays the 4.6 value, `heightOf(model, text)` is what the page uses.
- The page: label column, row step (`atLeast`), table heights, axis labels, histogram placement, all through the scale.

**Done when:** at `ONE` the pixel references pass unchanged.

**Done:** all pixel references pass. Found in S08: at 20 the Inject/Missed labels overlapped, so they stay at most at Scelight's size; a group's arrow follows its label's baseline.

### E31-S04 The binding applies the size to the pages

**Files:** `LarvaTextApplier.java` (new), `LarvaThemeBinding.java`, `LarvaSecondsLostModule.java`, `LarvaTextApplierTest.java` (new).

**Do:**
- `LarvaTextApplier.apply(root, size)`: scales only components with `isFontSet()`, remembers the original in client property `larva.text.original` (never scaled twice); `LarvaTimelinePreviewComp` and `LarvaTableComp` get `setTextScale` and the walk stops there.
- `LarvaThemeBinding.bindWithFontSize` for the replay and multi pages; the hub keeps `bind`.

**Done when:** a size and back restores every original font; tooltips follow.

**Done:** `LarvaTextApplierTest` incl. `tooltipsFollowTheSize`.

### E31-S05 Time lines

**Files:** `LarvaTimeLines.java` (new), `LarvaTimelinePreviewComp.java`, `LarvaPalette.java`, `LarvaTimeLinesTest.java` (new).

**Do:**
- `LarvaTimeLines`: two lines as loops (`Integer`, `null` = off), `press(line, loop, remove)`, `spanText()` (`Δ m:ss`), `loopAt`/`xOf`, `rowHeight`, `boxStrip`, `paint` (dotted lines, then the boxes; a box flips left at the right edge; the amber span arrow is skipped under 15 px).
- The page: `mousePressed` → `pressTimeLine` (ignored on an open or clickable histogram dropdown, a group header, outside the rails); `paintTimeLines` after the timeline; a viewport `ChangeListener` repaints the old and the new box strip; lines reset on a new model.
- Palette: `timeLine`, `timeLineBox`, `timeSpan` for both themes.

**Done when:** the boxes follow the visible top when scrolling either way, with no stale copies.

**Done:** as above. Maintainer check: scrolling up left old span boxes behind (the paint of the newly exposed top recorded the strip first); fixed by letting only the scroll listener keep the strip. `↔` read as a minus; replaced by the amber arrow and `Δ`.

### E31-S06 Dev commands

**Files:** `LarvaDevThemeCommands.java`, `LarvaDevReplayCommands.java`, `knowhow/running-scelight.md`.

**Do:** `font-size <points>|default` (and the size in `theme-state`); `page-lines <label> <m:ss|-> <m:ss|->`; `page-press <label> <x> <y> left|right [ctrl]` (no `xdotool` on the dev machine); `page-scroll <label> <y>`.

**Done:** all four, documented in the knowhow table.

### E31-S07 Help and legends

**Files:** `help/larva-module-help.html`, the three `help/larva-timeline-legend-*.html`.

**Do:** a Time lines entry after Gap histograms and a Font size entry after Dark theme in the module help; a Time lines entry in each legend. Impersonal.

**Done:** as above.

### E31-S08 Checks

**Do:** `ant TEST`, the golden targets, an eye check in Scelight: sizes 10, 12, 16, 20 in both themes; the lines while scrolling down and up; the multi page at 16.

**Done:** see the epic's §4 Results.

### E31-S09 Release 4.6.1

**Files:** `release/release.properties`, `release/site/index-template.html`, `release/resources/Scelight-mod-x-manifest-template.xml`.

**Do:** version 4.6.1, changelog line, manifest bullets; `BUILD_RELEASE`, `INSTALL_DEPLOYMENT`; after the maintainer confirms `PUBLISH_RELEASE` and a commit in the Pages clone; the maintainer pushes; `SMOKE_CHECK_RELEASE`.

**Done:** pushed 2026-12-29, smoke check OK.
