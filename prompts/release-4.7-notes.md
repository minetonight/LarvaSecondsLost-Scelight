# Release notes draft: 4.7

**Status:** draft. **Do not release yet:** 4.7 waits until Epic 27's new bands are done and merged (S04–S07, S09; blocked on corpus replays). It was 4.4 until the maintainer swapped the numbers on 2026-12-22 (Epic 28's difference lanes shipped as 4.4), then 4.5 until 2026-12-23, when Epic 29's gap histograms took 4.5, then 4.6 until 2026-12-26, when Epic 30's Zerg production capacity took 4.6. Epic 27's own file (`prompts/epic27-clean-corpus-bands.md` on `epic27-clean-corpus`) still says 4.6 in its header: change it to 4.7 with the next Epic 27 commit.

## On release (RELEASING.md, step 2)

1. Raise `version.minor` to 7 in `LarvaSecondsLostExtMod/release/release.properties`.
2. Paste the Changes line below at the top of the "Changes" list in `release/site/index-template.html`, with the Epic 27 sentence written from its results.
3. Manifest: mention the new bands only if the description's benchmark text changes.

## What is in it

| Change | Epic | Where |
|---|---|---|
| Games that start with 8 workers show without rankings | 27 (S08) | `epic27-clean-corpus` |
| New league bands from the clean 2026 corpus | 27 (S04–S07, S09) | not done |
| Zerg production capacity ranked in the phases that pass the rated-set rule (the band tool decides; possibly none) | 30 (S10–S13) | branch `epic30-capacity-ranking` |

Merging `epic27-clean-corpus` into `main` has one known conflict, in `LarvaResourceLanesModelBuilder.build(report)`: keep both Epic 27's ranked-only bucket line and Epic 28's `withIncomeDelta` loop. Epic 28's second part (supply and army value lanes) touches `LarvaTimelineModelBuilder.buildPlayerSupplyRailMap` and the supply rail; check that merge too. Epic 29 (4.5) touches `LarvaTimelinePreviewComp` and `StructureTimeline`; Epic 27 does not, as far as known. Epic 30 (4.6) adds the Zerg row *Production capacity [%]*; its 4.7 ranking is on `epic30-capacity-ranking` (merge it with Epic 27): `capacity_bands.py` is called from `benchmark_bands.write_bands`, so keep that call and pass Epic 27's weights to `cb.read(rate_csv, weight_of)` and the corpus index's MMR to `cb.compute`; Epic 27 S08's 8-worker rule must blank the new *capacity ranking* row too. With today's corpus no phase passes the rule (rho −0.19 to −0.23).

## Changes line (landing page)

```html
<li><b>4.7</b>: New league bands, measured on 2026 games that start with 12 workers: TODO (Epic 27 results: which values, matchups and leagues changed). Games that start with 8 workers show without rankings, as the bands come from 12-worker games.</li>
```
