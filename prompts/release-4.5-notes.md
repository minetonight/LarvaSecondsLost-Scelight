# Release notes draft: 4.5

**Status:** released. Committed in the Pages clone (`Larva Seconds Lost 4.5`) on 2026-12-23, pushed by the maintainer; `ant SMOKE_CHECK_RELEASE` OK on 2026-12-24 (downloads, every checksum matches, installs 4.5). 4.5 is Epic 29 (gap histograms, branch `epic29-gap-histograms`); the maintainer set the number on 2026-12-23, and Epic 27's bands moved to 4.6 (`prompts/release-4.6-notes.md`). The branch is merged into `main`.

## Done (RELEASING.md, steps 1–2)

1. Raised `version.minor` to 5 in `LarvaSecondsLostExtMod/release/release.properties`.
2. Pasted the Changes line below at the top of the "Changes" list in `release/site/index-template.html`, and the "What it shows" line after the phase tables' entry.
3. Manifest (shortDesc names gap histograms; `release/resources/Scelight-mod-x-manifest-template.xml`): the li below is added.

## Steps 3–7

3. Done: `ant TEST` (919 tests), `ant BUILD_RELEASE` with `CHECK_RELEASE`.
4. Done: the seven golden targets pass.
5. Done: `INSTALL_DEPLOYMENT`, Scelight started with 4.5, page snapshot of a PvZ with its chrono gap histogram.
6. Done: `ant PUBLISH_RELEASE`, reviewed and committed in the Pages clone; pushed by the maintainer; `ant SMOKE_CHECK_RELEASE` OK (2026-12-24).
7. Optional: a landing page screenshot of a gap histogram.

## What is in it

| Change | Epic | Where |
|---|---|---|
| A gap histogram right of every player's phase table on the replay page, with a gap and a phase dropdown | 29 (S01–S06) | `epic29-gap-histograms` |

## Changes line (landing page)

```html
<li><b>4.5</b>: Gap histograms. On the replay page, right of each player's phase table, a histogram shows how often each gap length occurred: the larva gap for Zerg; the army production gap, the MULE gap and worker pauses for Terran; the chrono gap, the army production gap and worker pauses for Protoss. Each length is one thin line at its second, as tall as its count, so the usual gaps and the long outliers stand out; the dashed line is the median. Two dropdowns choose the gap and the phase (all, Early, Mid, Late, End). The histogram counts every gap, also the ones the table's mean leaves out. Hover a line for its length and count.</li>
```

## What it shows (landing page)

```html
<li><b>Gap histograms</b>: next to the phase table, how often each length of larva gap, army production gap, MULE or chrono gap, or worker pause occurred, for the whole game or one phase, so your usual gaps and your long outliers stand out.</li>
```

## Manifest

```html
<li><b>Gap histograms:</b> how often each gap length occurred (larva, army production, MULE, chrono, worker pauses), for the whole game or one phase, right of the phase table.</li>
```
