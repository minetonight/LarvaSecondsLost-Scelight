# Epic 25 — Implementation stories

| | |
|---|---|
| **Epic** | [prompts/epic25-dark-theme.md](epic25-dark-theme.md) (F-*, OQ-*, sections 3.x) |
| **Created** | 2026-12-17 |
| **Status** | In progress |
| **Precedence** | 1. the maintainer's decisions (epic 0.1) → 2. the agent's defaults (epic §4) → 3. this file → 4. the rest of the epic |

Written for the agents that implement Epic 25 and for the maintainer who reviews them afterwards.

## 0. Read this first

### 0.1 Binding decisions

| Topic | Decision | Epic |
|---|---|---|
| Default | Dark, also after an update. | 0.1, OQ-6 |
| Scope | Larva pages only; Scelight's chrome, help viewer and the website unchanged. | 0.1, OQ-3, OQ-7 |
| Switch | One "Dark theme" checkbox on the hub; every open page repaints. | 0.1, 3.5 |
| Light theme | Pixel-equal to 4.1.1. | 3.1 |
| Storage | `appearance.properties` in the module cache folder, `theme=dark|light`. | 3.2 |

### 0.2 Rules for every story

- Java 7 source level: no lambdas, no streams, no Java 8 API.
- Painters get their colors from a `LarvaPalette` argument; no `new Color` outside `LarvaPalette` and the code that derives player colors.
- Swing only on the EDT.
- The light pixel references (`test/resources/phase-table-*.png`) and every golden stay unchanged.
- Module texts are impersonal, with correct plurals.
- Never run a headless tool while Scelight is running. Stopping Scelight with SIGTERM to test or deploy is allowed.
- Nothing is committed in this repository unless the maintainer asks. The release is committed in the Pages clone only; the push needs the maintainer.

## 1. Story index

| Story | Title | Depends on |
|---|---|---|
| E25-S01 | Palette | — |
| E25-S02 | Theme setting and manager | S01 |
| E25-S03 | Painters take the palette | S01 |
| E25-S04 | Swing chrome and scroll viewport | S01 |
| E25-S05 | Hub switch, live repaint, dev commands | S02, S03, S04 |
| E25-S06 | Check in Scelight, help, release 4.2 | S05 |

### E25-S01 Palette

**Files:** `LarvaPalette.java` (new), `LarvaPaletteTest.java` (new).

**Do:**
- One final field per semantic color (epic 3.1). `LIGHT` with the exact 4.1.1 values, `DARK` with epic 3.6.
- `resourceLevelColor(level)` and `playerNameColor(Color)` (darken for light, lighten for dark).
- Check the lightened dark data colors with `tick_contrast.py`; note the ΔE values in the **Done** line.

**Done when:** a test pins every `LIGHT` field to its 4.1.1 value; a test checks that `DARK` text colors have a WCAG contrast of at least 4.5 on their backgrounds.

**Done:** `LarvaPalette` with `LIGHT` and `DARK`; `LarvaPaletteTest` pins LIGHT, checks the dark contrasts and guards against colors outside the palette. ΔE (normal / deuteranopia / protanopia) on the dark track (64, 69, 77) and the energy purple: MULE (170, 215, 255) 52/52/52 and 37/21/29; supply drop (230, 90, 50) 40/43/32 and 40/52/52; battery (0, 170, 150) 40/30/37 and 47/19/33; busy-other (130, 160, 176) 35/34/35; supply outline (160, 130, 210) 33/33/33 on the track.

### E25-S02 Theme setting and manager

**Files:** `LarvaTheme.java`, `LarvaThemeStore.java`, `LarvaThemeManager.java` (new), tests.

**Do:**
- `LarvaThemeStore` loads and saves `appearance.properties` (tolerant load: missing or unknown → `DARK`).
- `LarvaThemeManager`: `getTheme()`, `getPalette()`, `setTheme(theme)` (store, then notify listeners on the EDT when it changed), `addListener`, `removeListener`.
- Created in `LarvaSecondsLostModule.init`; a cache folder problem falls back to an in-memory manager.

**Done when:** tests cover default, round trip, unknown value, no notification without a change.

**Done:** `LarvaTheme`, `LarvaThemeStore`, `LarvaThemeManager`; `LarvaThemeManagerTest` (4 tests); the module creates the manager in `init` and falls back to an unstored dark theme on a cache folder problem.

### E25-S03 Painters take the palette

**Files:** `LarvaRailStyle`, `LarvaTimelinePreviewComp`, `LarvaTablePainter`, `LarvaTableComp`, `LarvaSupplyRailPainter`, `LarvaSpendingLanePainter`, `LarvaEnergyLanePainter`, `LarvaResourceLanePainter`, `LarvaProductionLanePainter`, `LarvaTimelineModelBuilder` (tooltip red, player colors), their tests.

**Do:**
- Replace the color constants with palette fields; pass the palette down from the components.
- The timeline and table components get `setPalette(palette)` and repaint.
- Tooltip HTML takes the warning red from the palette. The timeline's tooltip is dark in the dark theme.
- A guard test fails on `new Color(` in the painters outside `LarvaPalette`.

**Done when:** `ant TEST` passes with the light pixel references unchanged; dark spot tests check a background, a table header and a rail track pixel.

**Done:** every painter takes the palette (LIGHT by default); the light pixel references pass unchanged; `LarvaThemeApplierTest.darkPaintsDarkTablesAndRails` checks the dark table header, rows and rail track, and the timeline background is checked in the applier tests.

### E25-S04 Swing chrome and scroll viewport

**Files:** `LarvaThemeApplier.java` (new), `LarvaReplayPageComp`, `LarvaMultiAnalysisPageComp`, `LarvaMultiAnalysisResultsPanel`, `LarvaHubPageComp`, `update/UpdatePanel`, test.

**Do:**
- `apply(root, palette)`: panels' background, labels', checkboxes', radio buttons' and text areas' foreground; skip buttons and components that are not the module's (Scelight's icons, the progress bar).
- Color the enclosing scroll pane's viewport once the page is showing (hierarchy listener).
- Call it on creation, on a theme change and after the multi page puts in its results.

**Done when:** a test applies `DARK` to a small tree and checks the colors; the hub, a replay page and a multi page show no light panel in a dark snapshot.

**Done:** `LarvaThemeApplier` and `LarvaThemeBinding` (no `pageDisposed` hook needed: the binding listens while the page is displayable); tests for dark, the light restore, displayability and refresh; dark window snapshots of the hub, a ZvZ, a PvP and the multi page show no light panel.

### E25-S05 Hub switch, live repaint, dev commands

**Files:** `LarvaHubPageComp`, `LarvaHubPage`, `LarvaSubPage` or the page comps (listener registration and removal on dispose), `LarvaDevThemeCommands.java` (new), `LarvaDevBuiltinCommands`.

**Do:**
- The "Dark theme" checkbox (epic 3.5). Pages register with the manager when created and unregister when closed.
- `theme-state`, `theme dark|light`.

**Done when:** switching repaints every open page at once; a restart keeps the choice; closed pages leave no listener behind (`theme-state` count).

**Done:** the hub's "Dark theme" check box; `theme-state`, `theme dark|light` and `window-snapshot`; live: switching repainted the open replay page, `appearance.properties` held `theme=light`, the listener count stayed at 2 (hub switch + the shown page) with four pages open.

### E25-S06 Check in Scelight, help, release 4.2

**Files:** `help/larva-module-help.html`, `release/site/index-template.html`, `release/release.properties`, `release/resources/Scelight-mod-x-manifest-template.xml` (only if the description lists features), the epic's §8.

**Do:**
- Dark and light snapshots of a ZvZ, a TvT, a PvP and a Zerg + Protoss multi page; review them by eye.
- A help line on the dark theme; a 4.2 changelog line.
- Version 4.2.0; `ant TEST` and every golden; `INSTALL_DEPLOYMENT`, a live check; `PUBLISH_RELEASE`, review, commit in the Pages clone.

**Done when:** release 4.2.0 is committed in the Pages clone and the open questions go to the maintainer.

**Done:** help line, 4.2 changelog line, a manifest feature line; `ant TEST` 830 OK, six goldens pass; live check in Scelight (dark and light); release 4.2 committed in the Pages clone as `3aa9dc6` (SHA-256 b90804bc…, matches module.xml; no private data). Push and smoke check wait for the maintainer.
