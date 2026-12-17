# Epic 25 — Version 4.2: dark theme

| | |
|---|---|
| **Version** | 4.2.0 |
| **Created** | 2026-12-17 |
| **Stories** | [prompts/epic25-stories.md](epic25-stories.md) |
| **Status** | Implemented; release 4.2.0 built into the Pages clone, push pending |

Written for the agents that implement Epic 25 and for the maintainer who reviews it.

## 0. Summary

The Larva pages get a dark theme. It is on by default and a single "Dark theme" checkbox on the Larva hub switches between dark and light. The choice is remembered across restarts. Every open Larva page repaints at once when it changes. The light theme stays exactly as in 4.1.1, pixel for pixel.

### 0.1 The maintainer's decisions (2026-12-17)

| Topic | Decision |
|---|---|
| Default | Dark, also for players who update from 4.1.1. |
| Scope | The Larva pages only: the hub, replay pages and multi analysis pages, with their tables, rails, lanes and tooltips. Scelight's window, menus, left tree, settings, help dialog and other modules' pages keep Scelight's look. The landing page at minetonight.github.io is unchanged. |
| Switch | One "Dark theme" checkbox on the Larva hub only. No switch on the replay or multi pages. |
| Version | 4.2.0. |

### 0.2 The agent's defaults (decided by the agent; the maintainer reviews them for 4.3)

See §4.

## 1. Sources

- 4.1.1 source (commit `6288743`), Scelight 3.1.4 on Java 8 with the Nimbus look and feel.
- The color contrast tool `benchmark-data/tools/color/tick_contrast.py` (CIEDE2000, plain and under deuteranopia and protanopia). Below about 20, two colors read as alike at 2 px.

## 2. What we know already

### F-1 Where the colors live

- **Painted content** (most of a page): `LarvaRailStyle` (rails, tracks, outlines, markers, production states, chrono, queens, energy, heat-map levels), `LarvaTimelinePreviewComp` (page background `Color.WHITE`, border, texts, larva windows, inject lanes, player names), `LarvaTablePainter` (table header, rows, grid, text), `LarvaSupplyRailPainter`, `LarvaSpendingLanePainter`, `LarvaEnergyLanePainter`, `LarvaResourceLanePainter`, `LarvaProductionLanePainter`. There are 139 references to color constants in 8 source files.
- **Swing chrome:** `JPanel`, `JLabel`, `JButton`, `JCheckBox`, `JRadioButton` and one `JTextArea` on the hub (`LarvaHubPageComp`, `update/UpdatePanel`), the replay page (`LarvaReplayPageComp`) and the multi page (`LarvaMultiAnalysisPageComp`, `LarvaMultiAnalysisResultsPanel`, `LarvaTableComp`). They take Nimbus's light defaults.
- **Scelight's components on our pages:** the help and tip icons (`guiFactory.newHelpIcon`, the tip icon), the multi page's progress bar, and the page's scroll pane (Scelight wraps every page component in a `JScrollPane`; a page shorter than the window shows the viewport's background under it).
- **HTML:** two tooltip texts carry `<font color='#c62828'>` (`LarvaTimelineModelBuilder`); the replay page header is an HTML label. The help and legends open in Scelight's own HTML viewer (`guiFactory.newRHtml`), which the module does not style.
- **Player names** are drawn in the player's color; `LarvaTimelineModelBuilder.adjustForReadability` darkens bright colors for a white background.

### F-2 Tests that pin colors

- Pixel references `test/resources/phase-table-*.png` (`LarvaPhaseTablePixelParityTest`, `LarvaTerranProtossTablePixelTest`). They match only under Java 17 (`ant TEST`).
- Spot checks against color constants in `LarvaRailStyleTest`, `LarvaProductionLaneTest`, `LarvaSupplyRailTest`, `LarvaSpendingLaneTest`, `LarvaResourceLanePainterTest`.

### F-3 Persistence

The module keeps its state in Scelight's module cache folder (`IModEnv.getCacheFolder()`, `~/.config/scelight/mod-x-cache/larva-seconds-lost/` on Linux): `update.properties`, `chooser-folders.properties`. Scelight keys the folder by the module folder name, so it survives updates and the 4.1.1 package rename.

## 3. Design

### 3.1 Palette

`LarvaPalette` is an immutable value object with one field per semantic color: page and content backgrounds, borders, the text tones (normal, subtle, group, overview, hint), table colors, rail track and outline, markers, the larva and inject windows, the production states, chrono, queens, energy, MULE and spell ticks, supply rail colors, spending lane colors, heat-map levels, and the tooltip warning red. `LarvaPalette.LIGHT` holds exactly the 4.1.1 values. `LarvaPalette.DARK` holds the dark values (§3.6).

Painters take a `LarvaPalette` parameter instead of reading static constants. The components hold the current palette and pass it on. The constants in `LarvaRailStyle` and the painters disappear or become `LIGHT` fields. Tests pass `LIGHT` and keep their references.

### 3.2 Theme setting

- `LarvaTheme` enum `DARK`, `LIGHT`, each with its palette.
- `LarvaThemeStore`: `appearance.properties` in the module cache folder, key `theme=dark|light`. A missing file, a missing key or an unknown value reads `DARK`. Save failures are logged, never thrown.
- `LarvaThemeManager` (one per module): the current theme, change listeners notified on the EDT, `setTheme` stores and notifies only on a change.

### 3.3 Painted components

`LarvaTimelinePreviewComp` and `LarvaTableComp` hold a palette, repaint on a change, and paint their background from it. The timeline's tooltip is created dark in the dark theme, and tooltip HTML uses the palette's warning red instead of the fixed `#c62828`.

### 3.4 Swing chrome

`LarvaThemeApplier.apply(root, palette)` walks a page's component tree: opaque panels get the page background, labels, checkboxes, radio buttons and text areas the text color. Buttons, Scelight's icons and the progress bar keep Nimbus's look. The applier also colors the viewport of the enclosing scroll pane, so a short page has no light strip under it. It runs when a page is created, when the theme changes, and when the multi page puts its results in.

As built: `LarvaThemeBinding.bind(root, manager)` ties a page root to the manager. The binding listens only while the root is displayable (a hierarchy listener), so a closed page leaves no listener and needs no `pageDisposed` hook; a page that was not displayable during a change is themed again when it is shown. Pages that add components later (the replay page's legend row, the multi page's results) call `LarvaThemeBinding.refresh(component)`. The applier remembers each component's own colors before its first change (a client property), and `LIGHT` puts them back, so light is the 4.1.1 page exactly. A button without a content area (the hub's section toggle) counts as text.

### 3.5 Hub switch

A "Dark theme" checkbox on the hub, its own row under the Multi Analysis section. It reads the manager on creation and calls `setTheme` when clicked. Every open Larva page and the hub listen to the manager and repaint.

### 3.6 Dark colors

- Backgrounds: page (40, 43, 48), content (30, 32, 36), border (70, 74, 80).
- Text: normal (222, 226, 232), subtle (150, 160, 172), group (176, 196, 216), overview (208, 216, 226), hint (118, 126, 134).
- Tables: header (48, 55, 66), rows (30, 32, 36) and (36, 39, 44), grid (66, 72, 80), text (214, 219, 225).
- Rails: track (64, 69, 77), lifetime track (80, 86, 95), outline (140, 146, 154), threshold markers near-white (236, 236, 236) instead of black.
- Data colors keep their hue. Colors that disappear on a dark track are lightened, checked with `tick_contrast.py` (ΔE ≥ 20 against the track and the bars they sit on): busy-other slate, the battery teal, the supply drop red, the supply rail outline. The MULE/chrono tick changes from navy to a light sky blue (170, 215, 255): a lighter navy kept ΔE 4 to the energy purple for deuteranopia, and most casts sit on purple. The heat map keeps all its hues, indigo included (it reads on the dark track; see OQ-9).
- Maxed out on the Supply Management rail stays near-black: black means maxed in the help.
- Player names: colors darker than a threshold are lightened toward white instead of darkened.

### 3.7 Dev channel

`theme-state` prints the theme, the file and the number of listeners. `theme dark|light` switches as the hub checkbox does. `page-snapshot` and `multi-page-snapshot` show whichever theme is on. Added while checking: `window-snapshot <png>` paints Scelight's window content (the selected page with Scelight's frame) into a PNG, nothing outside that window.

### 3.8 Docs and release

The module help gets a line on the dark theme. The site changelog gets a 4.2 line. Version 4.2.0; the release goes to the Pages clone, and the push waits for the maintainer.

## 4. Open questions — decided by the agent

| # | Question | Default |
|---|---|---|
| OQ-1 | Exact dark colors. | §3.6; every lightened data color checked with `tick_contrast.py`. |
| OQ-2 | Buttons on a dark page. | Nimbus's light buttons stay; restyling them would fight Nimbus's painters. |
| OQ-3 | Help and legend popups. | Scelight's HTML viewer, unchanged (light). |
| OQ-4 | Tooltips. | Dark on the painted replay page in the dark theme; Nimbus tooltips elsewhere. |
| OQ-5 | Where the switch sits. | Its own row on the hub, under the Multi Analysis section. |
| OQ-6 | Players who update. | Dark, as no `appearance.properties` exists yet. |
| OQ-7 | Landing page screenshots. | Unchanged (light); the website is out of scope. |
| OQ-8 | Maxed out on a dark track. | Near-black, as the help says. |
| OQ-9 | Heat map on a dark track. | Same hues, indigo included; the empty level is the dark track. |

## 5. Stories

| Story | Title |
|---|---|
| E25-S01 | Palette |
| E25-S02 | Theme setting and manager |
| E25-S03 | Painters take the palette |
| E25-S04 | Swing chrome and scroll viewport |
| E25-S05 | Hub switch, live repaint, dev commands |
| E25-S06 | Check in Scelight, help, release 4.2 |

## 6. Risks

- **Nimbus ignores some colors.** Nimbus paints some components (text areas, buttons) with its own painters. Mitigation: those stay as Nimbus draws them, or are made transparent so the page background shows.
- **A light pixel slips through.** A color constant missed by the refactor shows light on dark. Mitigation: no `new Color` outside `LarvaPalette` (a guard test), and dark snapshots of a Zerg, a Terran, a Protoss and a multi page reviewed by eye.
- **The light theme drifts.** Mitigation: pixel references and spot tests run on `LIGHT` and stay unchanged.

## 7. Definition of done (epic)

- Dark by default; the hub checkbox switches every open Larva page at once; the choice survives a restart.
- The light theme is pixel-equal to 4.1.1 (pixel references unchanged); all goldens unchanged.
- `ant TEST` passes; dark snapshots of every page kind reviewed.
- Release 4.2.0 committed in the Pages clone; the source changes uncommitted until the maintainer asks.

## 8. Status (2026-12-17)

All six stories done. `ant TEST`: 830 tests OK; the six goldens pass unchanged. Live check in Scelight 4.2 (Java 8, Nimbus): the hub, a ZvZ, a TvT, a PvP and a Zerg + Protoss multi page in dark show no light panel; switching to light gives the 4.1.1 look; the choice is written to `appearance.properties` and the hub catches up when shown again. Not checked live: the dark tooltip of the timeline (a dev command cannot open a real tooltip); a unit test covers the palette swap of its HTML. Release 4.2.0 is built into the Pages clone; the push waits for the maintainer.

### 8.1 Maintainer's answers (2026-12-17)

| # (handover list) | Answer | Done |
|---|---|---|
| 1 Buttons, scroll bars, progress bar | not answered | kept light |
| 2 Help and legend viewer | "no, make it dark" | `LarvaThemedPopupIcon`: Scelight's help and tip popups (help, legends, Multi Analysis tip) are painted in the tooltip colors when they open, dark theme only |
| 3 Tooltips | "still yellow with gray text, practically unreadable" | Nimbus ignores a tooltip's `setBackground`; the timeline's tooltip (`OwnBackgroundToolTip`) fills its own background. `LarvaDarkToolTipTest` paints both under Nimbus |
| 5 Landing page screenshots | "no" | unchanged |
| 6 Maxed out near-black | "acceptable as is" | unchanged |
| 8 Color names in the help | "yes, per theme" | `LarvaThemedHtml`: in dark, the help and legends say light blue, teal, red-orange for navy, dark teal, dark red-orange |
| 9 Author field | "noted, keep" | unchanged |

Also in 4.2: research cancelled or lost with its building is drawn gray from its command to the cancel or the death (`ResearchInterval.Ending`); its time counts as the building's research time, so a chrono boost on it is no longer idle chrono. The 4.2 release waits for the maintainer to confirm the dark theme.

