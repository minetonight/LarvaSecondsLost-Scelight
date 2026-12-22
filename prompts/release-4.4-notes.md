# Release notes draft: 4.4

**Status:** draft. **Do not release yet:** 4.4 waits until Epic 27's new bands are done and merged (S04–S07, S09; blocked on corpus replays). Maintainer, 2026-12-22.

The notes live here, not in `release/site/index-template.html`, until the release: `ant PUBLISH_SITE` renders the template for the version already published, so a 4.4 line there would show under 4.3.

## On release (RELEASING.md, step 2)

1. Raise `version.minor` to 4 in `LarvaSecondsLostExtMod/release/release.properties`.
2. Paste the Changes line below at the top of the "Changes" list in `release/site/index-template.html`, with the Epic 27 sentence written from its results.
3. Apply the manifest changes below to `release/resources/Scelight-mod-x-manifest-template.xml`.
4. Optional: a landing page screenshot of the income difference lanes (crop Scelight's title bar, strip metadata).

## What is in it

| Change | Epic | Where |
|---|---|---|
| Income difference lanes for minerals and gas, both players of a 1v1 | 28 | `main` |
| Games that start with 8 workers show without rankings | 27 (S08) | `epic27-clean-corpus` |
| New league bands from the clean 2026 corpus | 27 (S04–S07, S09) | not done |

Merging `epic27-clean-corpus` into `main` has one conflict, in `LarvaResourceLanesModelBuilder.build(report)`: keep both Epic 27's ranked-only bucket line and Epic 28's `withIncomeDelta` loop.

## Changes line (landing page)

```html
<li><b>4.4</b>: Income difference. In a 1v1, every player block on the replay page gets two more thin lanes under the resource lanes, <i>Minerals income difference</i> and <i>Gas income difference</i>: green while the player collects more than the opponent, orange while less, deeper as the gap grows (light from 10%, medium from 25%, deep when one player collects twice as much as the other); empty while the two are close. Hover a lane for both players' income per minute and workers at that moment, and the difference, also in percent of the opponent's income. The lanes show the state of the game and rate nothing. New league bands, measured on 2026 games that start with 12 workers: TODO (Epic 27 results: which values, matchups and leagues changed). Games that start with 8 workers show without rankings, as the bands come from 12-worker games.</li>
```

## Manifest (`Scelight-mod-x-manifest-template.xml`)

- `<shortDesc>`: `… resource heat maps and spending quotient …` becomes `… resource heat maps, income difference and spending quotient …`.
- `<description>`: a new item after "Resources and spending quotient":

```html
<li><b>Income difference:</b> in a 1v1, each player's minerals and gas income against the opponent's over the game, green while higher and orange while lower, with both players' income and workers on hover.</li>
```
