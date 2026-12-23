# Epic 29 — Gap histograms

| | |
|---|---|
| **Branch** | `epic29-gap-histograms` (from `main` at 1f3f7cf) |
| **Asked** | 2026-12-23, the maintainer: "make a new feature - histograms for the gaps: larva gap, mule gap, production gaps, all of them. place the histogram to the right of the metrics tables. two combos above adjust what is displayed: type of gap and type of game phase: all, and the other 4 phases. a mouse over the vertical lines tells the count and the value. axis of the graphs: vertical: times occured, horizontal length of the gap. goal - to know the prevalent gaps and the outliers. sometimes i personally have 20-30s gaps in larva and i want to see that. that will go in a new release." |
| **Release** | **4.5** (maintainer, 2026-12-23: this epic ships as 4.5; Epic 27's bands move to 4.6) |
| **Asked (follow-up)** | 2026-12-23, the maintainer, on "Protoss army production gaps and worker pauses would be easy to add": "add them" |
| **Status** | S01–S07 done; 4.5 committed in the Pages clone, waiting for the push (2026-12-23) |

Written for the agents that implement the epic and for the maintainer who reviews it.

## 1. Goal

Every player block of a replay page gets a histogram right of its phase table: how often each gap length occurred, so the usual gaps and the outliers (a 20–30 s larva gap) stand out. Two dropdowns above it choose the gap and the phase.

## 2. Decisions

The maintainer answered seven questions on 2026-12-23 ("1 - ans a / 2 - b / 3 - a / 4 - counted where it ends / 5 - and b and c. all lines are thin vertical lines. 1s stays at x coord 1, 3 sec lay on x coord 3 and so on. / 6 - yes to all / 7 - a").

| # | Decision | Why |
|---|---|---|
| D-01 | The gaps: Zerg the larva gap; Terran the army production gap, the MULE gap and worker pauses; Protoss the chrono gap, the army production gap and worker pauses. | Answer 1a (the tables' gaps), then the follow-up "add them" (D-09). |
| D-02 | Every gap counts, unfiltered: every spending gap whatever ended it (kept, no larva, supply), every idle stretch of a barracks, factory or starport slot (main and reactor) in full (the table caps each at 30 s), every energy wait from 50 energy to the next cast (any cast ends it). | Answer 2b: the outliers are the point. |
| D-03 | Replay page only; the multi-replay page gets none. | Answer 3a. |
| D-04 | A gap counts in the phase where it ends: the last reached phase that starts at or before its end loop (the game's last loop belongs to the last phase). | Answer 4. |
| D-05 | No bins: each gap is rounded to a whole game clock second (`LarvaGameClock.roundSeconds`) and drawn as one thin vertical line at that second (1 s at 1, 3 s at 3), as tall as the count. The axis runs from 0 to the longest gap rounded up to a tick step (1, 2, 5, 10, 15, 30 s, ...; at most 8 ticks). The median of the exact lengths is a dashed line; the summary `41 gaps, median 9.9 s` stands right of the dropdowns. | Answer 5 ("and b and c"). |
| D-06 | Placement: right of the phase table (16 px gap), 360 px wide, as tall as the table; below the table (180 px) when the page is too narrow. Defaults: the race's first gap (larva, army production, chrono) and "All phases". The dropdowns are painted (themed with the table colors) and open their option list over the page. A choice lives as long as the replay page shows that replay. | Answer 6 ("yes to all"). |
| D-07 | Hover a line: `12 s: 7 of 41 larva gaps` (`in the Mid phase` when a phase is chosen); the 0 s line reads `0 s (under half a second)`; the dashed line: `median 9.9 s`. An empty choice says `No MULE gaps end in the Late phase.` | Impersonal texts with plurals. |
| D-08 | Release 4.5; Epic 27's bands become 4.6. | Answer 7a. |
| D-09 | Follow-up: a worker pause is an idle stretch of a townhall's main slot (the milestones line's "12 pauses"), uncapped, so the stretch after the player stopped making workers is one long pause; the Protoss army production gap is an idle stretch of a gateway, warp gate, robotics facility or stargate, as the Terran one. Dropdown order, the default first: Terran army production, MULE, worker pause; Protoss chrono, army production, worker pause. Title `Worker pause` (plural `worker pauses`), the page's word for it. | The maintainer: "add them"; defaults stay as D-06. |

## 3. Stories

| Story | What | State |
|---|---|---|
| E29-S01 | Pure model `gaps/`: `GapKind`, `Gap`, `GapHistogram` (seconds, counts, median), `PlayerGaps` (kinds, phase of a gap's end); `LarvaGameClock.roundSeconds`; `StructureTimeline.idleStretches` (public, uncapped; `PickedMetricsCalculator` uses it) | done |
| E29-S02 | `LarvaGapHistogramsBuilder`: every player's gaps from the analysis report (spending gaps, non-townhall idle stretches, energy waits) | done |
| E29-S03 | `LarvaGapHistogramPainter` (dropdowns, axes, lines, median, hotspots, option list) and `LarvaGapHistogramSection` (placement beside or below, choices, clicks) | done |
| E29-S04 | `LarvaTimelinePreviewComp`: paints the histograms after the Zerg and T/P phase tables, forwards clicks and the hand cursor, preferred height follows the width (resize listener); dev command `page-gaps`, and `page-snapshot` lays the page out at its width | done |
| E29-S05 | Help: module help entry, a legend line per race, the race sentences | done |
| E29-S07 | Follow-up: `GapKind.WORKER_PRODUCTION`, Protoss `ARMY_PRODUCTION`, `GapKind.of` holds the order; `LarvaGapHistogramsBuilder.workerPauses`; help texts; test fixture `StructureTimelineFixtures` | done |
| E29-S06 | Checks: `ant TEST`, the seven golden targets, a look at the page in Scelight (wide and narrow, open dropdown) | done |

## 4. Results (2026-12-23)

- `ant TEST`: 918 tests pass, 919 after S07 (16 new: `gaps/GapHistogramTest`, `LarvaGapHistogramTest`, `StructureTimelineGapTest.idleStretchesAreUncapped`). The pixel references do not change: their fixture model has no analysis report, so no histogram.
- The seven golden targets pass unchanged (the dumps hold no histogram).
- Eye check in the dark theme, `page-snapshot` at 1500 and 900 px: TvZ "2026-07-03 - (T)CookieMan VS (Z)Scorpion" (Zerg: 41 larva gaps, median 9.9 s, one at 50 s; Terran army production gaps up to 22 s) and PvZ "g1-2026-04-01 - (P)Hristo VS (Z)Scorpion" (8 chrono gaps, median 70.7 s, two at 221 s). At 900 px the histogram stands below the table. The open dropdown was rendered offscreen.
- S07 eye check: PvZ Protoss army production gaps (one gateway idle over 7 minutes, near 430 s) and worker pauses (29, median 9.6 s); the TvZ Terran never reached Mid, so its Mid worker pauses show the empty text.
