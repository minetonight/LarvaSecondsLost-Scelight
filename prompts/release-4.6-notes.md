# Release notes draft: 4.6

**Status:** draft. **Do not release yet:** 4.6 waits until Epic 27's new bands are done and merged (S04–S07, S09; blocked on corpus replays). It was 4.4 until the maintainer swapped the numbers on 2026-12-22 (Epic 28's difference lanes shipped as 4.4), then 4.5 until 2026-12-23, when Epic 29's gap histograms took 4.5.

## On release (RELEASING.md, step 2)

1. Raise `version.minor` to 6 in `LarvaSecondsLostExtMod/release/release.properties`.
2. Paste the Changes line below at the top of the "Changes" list in `release/site/index-template.html`, with the Epic 27 sentence written from its results.
3. Manifest: mention the new bands only if the description's benchmark text changes.

## What is in it

| Change | Epic | Where |
|---|---|---|
| Games that start with 8 workers show without rankings | 27 (S08) | `epic27-clean-corpus` |
| New league bands from the clean 2026 corpus | 27 (S04–S07, S09) | not done |

Merging `epic27-clean-corpus` into `main` has one known conflict, in `LarvaResourceLanesModelBuilder.build(report)`: keep both Epic 27's ranked-only bucket line and Epic 28's `withIncomeDelta` loop. Epic 28's second part (supply and army value lanes) touches `LarvaTimelineModelBuilder.buildPlayerSupplyRailMap` and the supply rail; check that merge too. Epic 29 (4.5) touches `LarvaTimelinePreviewComp` and `StructureTimeline`; Epic 27 does not, as far as known.

## Changes line (landing page)

```html
<li><b>4.6</b>: New league bands, measured on 2026 games that start with 12 workers: TODO (Epic 27 results: which values, matchups and leagues changed). Games that start with 8 workers show without rankings, as the bands come from 12-worker games.</li>
```
