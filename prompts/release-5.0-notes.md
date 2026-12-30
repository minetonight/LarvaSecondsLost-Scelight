# Release notes draft: 5.0

**Status:** released 2026-12-30 (version 5.0.0, Scelight folder `5.0`; committed in the Pages clone, the maintainer pushes). Release **5.0** (a major version: every rank changes meaning). It was planned as 4.4, 4.5, 4.6 and 4.7 before; the maintainer redirected Epic 27 to 5.0 on 2026-12-30 ("the end goal is a major release 5.0").

## On release (RELEASING.md, step 2)

1. Set `version.major=5`, `version.minor=0`, `version.revision=0` in `LarvaSecondsLostExtMod/release/release.properties`.
2. Paste the Changes line below at the top of the "Changes" list in `release/site/index-template.html`.
3. Manifest: the description's benchmark text says how the ranks read now (`like Diamond`, green and red at the player's MMR).
4. Publishing and the push need the maintainer's OK (RELEASING.md).

## What is in it

| Change | Epic | Where |
|---|---|---|
| Every rank reads the level of the value (`like Diamond`, `like GM`, `like pro`, `below Silver`) and is green ▲ or red ▼ against the players at the player's own MMR; a tooltip on every rank says both | 27 (S13) | `epic27-clean-corpus` |
| The player's MMR from the replay; the league and tier set on the hub (*Player's league*) or chosen on a replay page rank the games without one (customs, vs AI, tournaments) | 27 (S11, S14, S15) | `epic27-clean-corpus` |
| New comparison data: ladder games of 2023 to 2026 from Europe and Americas, 12 starting workers, weighed so no player, tier or server dominates, wins and losses alike; short, idle and one-sided games, provisional and smurf accounts weigh a quarter (S06); percentile curves over MMR for 136 values | 27 (S01–S03, S06, S07, S10, S12) | `epic27-clean-corpus` |
| Games that start with 8 workers show without rankings | 27 (S08) | `epic27-clean-corpus` |
| Ladder replay pages show the MMR's league and tier in the same boxes, locked | 27 (S18) | `epic27-clean-corpus` |
| Replay page: the three buttons, the league boxes and the title in one row; "Larva pressure timeline" is now "Macro timelines" | 27 (S17) | `epic27-clean-corpus` |
| Zerg production capacity ranking: merged, but no phase passes the rated-set rule on the new corpus (rho −0.11 to −0.18, the bar −0.30), so no row shows; not in the Changes line | 30 (S10–S14) | merged into `epic27-clean-corpus` |

**Before and after** (the goldens' 98 ranks, S13): 54 in the same league, 29 one league apart, 8 two apart, 7 that had no rank now have one. S10 then moved 2 more by one league; S06 (outliers weigh a quarter) moved 14, both ways. The goldens' games have no MMR (pro and tournament replays) or are unranked, so none shows a color.

## Changes line (landing page)

```html
<li><b>5.0</b>: Rankings at the player's own level. Every rank now names the level of the value, <i>like Diamond</i> or <i>like GM</i>, and turns green &#9650; when the value beats 70 % or more of the players at the player's MMR, red &#9660; at 30 % or less; its tooltip gives the details. The MMR comes from the replay; for custom games, games against the AI and tournaments the hub's new <b>Player's league</b> setting (or the boxes on top of the replay page) sets the level. New comparison data from 2023 to 2026 ladder games of Europe and Americas and pro games; short and one-sided games and smurf accounts count a quarter. The replay page's buttons, league boxes and timeline title share one row; the timeline is now <i>Macro timelines</i>. Games that start with 8 workers show without rankings.</li>
```
