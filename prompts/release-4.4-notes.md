# Release notes: 4.4

**Status:** prepared, not published. 4.4 is Epic 28 (difference lanes). The two epics swapped numbers (maintainer, 2026-12-22): Epic 27's new bands take longer to collect replays for, so they move to **4.5** (`prompts/release-4.5-notes.md`).

## Done (RELEASING.md, steps 1–4)

1. `version.minor` raised to 4 in `LarvaSecondsLostExtMod/release/release.properties`.
2. The Changes line below is at the top of the "Changes" list in `release/site/index-template.html`.
3. The manifest changes below are in `release/resources/Scelight-mod-x-manifest-template.xml`.
4. `ant TEST` and `ant BUILD_RELEASE` (with `CHECK_RELEASE`).

## Still to do

5. Local check: stop Scelight, `ant INSTALL_DEPLOYMENT`, start Scelight, open a 1v1 replay: the income lanes under the resource lanes, the supply and army value lanes under the Supply Management rail, in both themes. Run the six golden targets while Scelight is stopped (E28-S10).
6. `ant PUBLISH_RELEASE`, review and commit in the Pages clone; the maintainer pushes; then `ant SMOKE_CHECK_RELEASE`.
7. Optional: a landing page screenshot of the difference lanes (crop Scelight's title bar, strip metadata).

## What is in it

| Change | Epic | Where |
|---|---|---|
| Income difference lanes for minerals and gas, both players of a 1v1 | 28 (S01–S06) | `main` |
| Supply difference and army value difference lanes under the Supply Management rail | 28 (S07–S09) | `main` |

Not in 4.4: Epic 27 (games that start with 8 workers show without rankings, new league bands); see the 4.5 notes.

## Changes line (landing page)

```html
<li><b>4.4</b>: Difference lanes. In a 1v1, every player block on the replay page now compares the two players over the whole game. Under the resource lanes, <i>Minerals income difference</i> and <i>Gas income difference</i>: green while the player collects more than the opponent, orange while less, deeper as the gap grows (from 10%, 25% and 50% of the higher income). Under the Supply Management rail, <i>Supply difference</i> (deeper over 10, 20, 35 and 50 supply) and <i>Army value difference</i>, the minerals and gas in the standing armies, without units in production or eggs (deeper over 300, 600, 900 and 2,000). Hover a lane for both players' numbers at that moment: income and workers, supply, or each army's minerals and gas. The lanes show the state of the game and rate nothing.</li>
```

## Manifest (`Scelight-mod-x-manifest-template.xml`)

- `<shortDesc>`: `… resource heat maps and spending quotient, league benchmarks …` became `… resource heat maps and spending quotient, income, supply and army differences to the opponent, league benchmarks …`.
- `<description>`: a new item after "Resources and spending quotient":

```html
<li><b>Difference lanes:</b> in a 1v1, each player's minerals and gas income, supply and standing army value against the opponent's over the game, green while higher and orange while lower, with both players' numbers on hover.</li>
```
