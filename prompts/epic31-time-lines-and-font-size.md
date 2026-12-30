# Epic 31 — Time lines and font size

| | |
|---|---|
| **Branch** | `epic31-qol` (from `main` at ac33123, 4.6) |
| **Asked** | 2026-12-29, the maintainer: "make a quality of life minor version: ) vertical dotted lines that act like the chart vertical lines in the original scelight: left click and right click control one line each. the lines have time stamps and are vertical across all the replay page. ) below the dark theme add a dropdown with font size, so that uses can choose and persist their preferred font size for the replay and multy page. one value in the combo, that is uses and scaled accordingly. make an epic and stories and publish after confirmation" |
| **Release** | **4.6.1** (maintainer, 2026-12-29); 4.7 stays Epic 27's bands plus the Zerg capacity ranking |
| **Stories** | [epic31-stories.md](epic31-stories.md) |
| **Status** | Done: 4.6.1 released 2026-12-29 (pushed, smoke check OK) |

Written for the agents that implement the epic and for the maintainer who reviews it.

## 1. Goal

Two quality-of-life changes:

1. **Time lines.** On the replay page, a left click sets time line 1 and a right click sets time line 2, as in Scelight's charts. Each line is dotted, runs from the top to the bottom of the page, and shows its game clock time. With both lines set, the span between them shows too.
2. **Font size.** A "Font size" dropdown under the hub's "Dark theme" box. The chosen size is remembered and applies to the text and tooltips of the replay page and the multi replay page.

## 2. Decisions

The maintainer answered four questions on 2026-12-29.

| # | Decision | Why |
|---|---|---|
| D-01 | The font size changes **text and tooltips only**. Rails, lanes, bars and markers keep their pixel sizes. Whatever is laid out around text grows or shrinks with the text, so nothing clips or overlaps: line steps, table rows and headers, the rail label column, axis labels, gaps measured text to text. | Answer 1: "text and tooltips only". |
| D-02 | The dropdown offers 10, 11, 12, 13, 14, 16, 18 and 20. The default is Scelight's own font size, so a new install looks as it does today. If Scelight's size is not in the list, it is added. | Answer 2: "10 to 20". |
| D-03 | One value for both pages. It is stored next to the theme in `appearance.properties` (key `fontSize`) in the module cache folder. A missing or unreadable value means Scelight's size. Open pages follow a change at once. The hub itself keeps Scelight's size. | The request: "one value in the combo", "for the replay and multy page". |
| D-04 | The scale factor is the chosen size divided by Scelight's size. Every text-dependent pixel size is the 4.6 value times the factor, rounded. At factor 1 every pixel is the same as in 4.6. | Keeps the pixel references and the golden dumps unchanged. |
| D-05 | Time lines: left click sets line 1, right click sets line 2, at the clicked time. Ctrl+click removes that line, as in Scelight. The click must be over the rails' time span (not the label column), and must not hit a clickable item: a group header or a histogram dropdown. | Scelight's charts behave this way. |
| D-06 | Each line is dotted and runs over the whole page height. Its time (`7:42`, game clock) stands in a small box beside the line at the top of the **visible** part of the page, so the time stays readable when the page is scrolled. Line 1's box is in the first text row and line 2's in the second. With both lines set, the third row shows the span between them: an arrow from line to line and a box `Δ 1:23` in amber (maintainer 2026-12-29: `↔` read as a minus). A box flips to the line's left side when it would cross the page's right edge. | Answer 3: "Top of visible area". |
| D-07 | The lines reset when another replay opens. The multi replay page gets no lines. | They mark times of one replay. |
| D-08 | Line color: light blue in the dark theme, mid blue in the light theme. The boxes use the tooltip background with the line color as text. | Readable in both themes and apart from every lane color. |
| D-09 | Release 4.6.1, published only after the maintainer confirms. | Answer 4. |

## 3. Stories

| Story | What | State |
|---|---|---|
| E31-S01 | Font size setting: `LarvaThemeStore` reads and writes `fontSize`, and keeps the other key when saving one; `LarvaThemeManager` holds the size and tells listeners (`fontSizeChanged`, a default method); `LarvaFontSizes` lists the options. Tests. | done |
| E31-S02 | Hub: a "Font size:" label and dropdown under "Dark theme". Picking a size stores it and updates the open pages. | done |
| E31-S03 | `LarvaTextScale` (factor, `px(int)`). The painters and `LarvaTimelinePreviewComp` take every text-dependent size through it: table rows, header and baselines, line steps, the label column, axis labels, histogram dropdowns and axes, the supply, spending, resource, difference, income delta and production lanes' text. The static height helpers take the scale. Factor 1 is pixel-identical. | done |
| E31-S04 | `LarvaThemeBinding` applies the size to the replay and multi pages (not the hub): fonts of the Swing parts (remembered originals, so Scelight's size restores them), the scale of the painted parts (`LarvaTimelinePreviewComp`, `LarvaTableComp`), and the tooltips of both. | done |
| E31-S05 | Time lines on the replay page: mouse press (left, right, Ctrl), the dotted lines, the time boxes at the top of the visible part and the span box, repaint of the old and new box strip on scroll, reset on a new replay, palette colors. | done |
| E31-S06 | Dev commands: `font-size <n|default>`; `page-lines <m:ss|-> <m:ss|->` to set the lines; `page-press <x> <y> left|right [ctrl]` (a mouse press without a mouse) and `page-scroll <y>` for the eye check. | done |
| E31-S07 | Help: the module help explains the time lines and the font size; the legends mention the lines. Impersonal texts. | done |
| E31-S08 | Checks: `ant TEST`, the seven golden targets, an eye check in Scelight (sizes 10, 12, 16 and 20 in both themes; the lines while scrolling; the multi page at 16). | done |
| E31-S09 | Release 4.6.1: version, changelog line, manifest text, `BUILD_RELEASE`, `INSTALL_DEPLOYMENT`, `PUBLISH_RELEASE`. The maintainer confirms and pushes, then `SMOKE_CHECK_RELEASE`. | done (pushed 2026-12-29, smoke check OK) |

## 4. Results (2026-12-29)

- `ant TEST`: 957 tests pass (new: `LarvaFontSizesTest`, `LarvaTimeLinesTest`, `LarvaTextApplierTest`, a hub dropdown test in `LarvaThemeApplierTest`). The pixel references are unchanged: at Scelight's size every size is the 4.6 one.
- The eight golden targets pass unchanged (the dumps hold no layout).
- Eye check in Scelight, TvZ "2026-07-03 - (T)CookieMan VS (Z)Scorpion": the hub shows `Font size: [12]` under Dark theme. Sizes 10, 16 and 20 lay the page out without overlaps; at 20 the gap histogram moves below the table at 1600 px. `page-press` set line 1 at 2:27 (left) and line 2 at 6:05 (right), span `↔ 3:37`; a press in the label column did nothing; Ctrl+right removed line 2. After `page-scroll` to y 870 the boxes stood at the new visible top, with no stale copies. Light theme checked. The multi page at 16 grows its text and tables, and `default` brings back the 4.6 look.
- Found in the eye check and fixed: at 20 the hatchery rows' "Inject" and "Missed" labels overlapped (their lanes stay 9 px apart), so these two labels keep Scelight's size; a group's arrow now follows its label's baseline.
- Maintainer check 2026-12-29 (screenshot): scrolling up left old span boxes behind, every row step. Cause: a scroll first paints the part that comes into view, at the top when scrolling up, and that paint recorded the new box strip before the scroll listener could repaint the old one. Fix: the scroll listener keeps the strip, paint only sets it once. The `↔` read as a minus: the span is now an amber arrow from line to line with a `Δ 0:31` box.
- Not covered: the replay page status label's own tooltip (a plain `JLabel`) keeps Scelight's tooltip size; Scelight's help and legend popups are Scelight's and keep its size.

## 5. How the text scale works (for later stories)

- `LarvaTextScale.px(n)` scales a 4.6 pixel size laid out around text; `atLeast(n)` does the same but never goes below 4.6, for steps that also hold rails or lanes (so a smaller font cannot make them overlap). At `ONE` both return `n`.
- Painters hold the scale like the palette (`setTextScale`); their static `heightOf(model)` stays the 4.6 value for tests, `heightOf(model, text)` is what the page uses.
- `LarvaTextApplier` scales only components with a font of their own (`isFontSet()`) and remembers the original in a client property, so a component that inherits its parent's font is never scaled twice.
