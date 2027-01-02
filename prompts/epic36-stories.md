# Epic 36 — Implementation stories

| | |
|---|---|
| **Epic** | [prompts/epic36-army-losses.md](epic36-army-losses.md) (D-01 to D-11, F-1 to F-6) |
| **Created** | 2027-01-02 |
| **Status** | S01 to S06 done 2027-01-02. S07: 5.1 is committed in the Pages clone (15cb88e), waiting for the maintainer's push and the smoke check. |
| **Commits** | 7e4e790 (S01 to S05), then the 5.1 release commit, on `epic36-army-losses` |
| **Precedence** | 1. the maintainer's decisions (epic §2) → 2. this file → 3. the rest of the epic |

Written for the agents that implement Epic 36 and for the maintainer who reviews them afterwards.

## 0. Read this first

### 0.1 Binding decisions

| Topic | Decision | Epic |
|---|---|---|
| Value | `mineralsLostArmy` + `vespeneLostArmy` since 0:00, as Scelight's *Army Resources Lost*; no friendly fire, no static defense; below 0 counts as 0. | D-01 to D-03, D-10 |
| Shades | Ten per side: 500, 1,000, 2,000, 4,000, 6,000, 8,000, 10,000, 12,000, 14,000, 16,000, each inclusive. | D-04 |
| Direction | Lost less = ahead (green side); the tooltip's sign is player minus opponent. | D-05 |
| Colors | Green to indigo, orange to purple, the same on both themes (maintainer: shifting hue). | D-06, OQ-2 |
| Texts | `Army losses difference`, `Losses difference`, `Losses`; tooltip as the epic's example, with the minerals and gas each player lost in the 7.1 s window. | D-07, D-08, OQ-3 |
| Release | 5.1. | OQ-1 |
| Place | Third difference lane, both players, 1v1 only. | D-09 |
| Unchanged | The supply, army value and income lanes, pixel for pixel. | §5 |

### 0.2 Rules for every story

- Java 7 source level: no lambdas, no default methods, no Java 8 API.
- Colors only from `LarvaPalette`; compute in loops, show times only through `LarvaGameClock`.
- Text-dependent sizes through `LarvaTextScale` (Epic 31).
- Module texts are impersonal, with correct plurals.
- Never run a headless tool (goldens, dumps) while Scelight is running; stopping Scelight to test or deploy is allowed.
- Nothing is committed unless the maintainer asks; the push of a release needs the maintainer.

## 1. Story index

| Story | Title | Size | Depends on | Status |
|---|---|---|---|---|
| E36-S01 | Difference lanes with any number of shades | S | — | done |
| E36-S02 | Army losses in the samples and as a difference kind | S | S01 | done |
| E36-S03 | The lane on the page: colors, label, tooltip | M | S02 | done |
| E36-S04 | Dump and golden of the three difference lanes | S | S02 | done |
| E36-S05 | Help, legends, knowhow | S | S03 | done |
| E36-S06 | Checks | S | S03 to S05 | done |
| E36-S07 | Release | S | S06 | waiting for the push |

## 2. Stories

### E36-S01 Difference lanes with any number of shades

**Files:** `difference/DifferenceLevel.java` (removed), `difference/DifferenceKind.java`, `DifferenceLane.java`, `DifferenceLaneBuilder.java`, `LarvaDifferenceLanesModel.java`, `LarvaDifferenceLanesModelBuilder.java`, `LarvaDifferenceLanePainter.java`, `LarvaPalette.java`; tests `DifferenceLevelTest` (becomes `DifferenceKindTest`), `DifferenceLaneBuilderTest`, `LarvaDifferenceLanesTest`.

**Do:** the enum `DifferenceLevel` fixes four shades per side, and the new lane needs ten.
- Replace it with a signed step: 0 even, 1 to n ahead, −1 to −n behind, where n is the number of the kind's limits.
- `DifferenceKind.step(gap)` computes it from `limits` (inclusive, as today).
- `LarvaPalette.differenceColor(kind, step)` returns the color, the track for 0. Supply and army value keep their four colors per side.

**Done when:** both existing lanes have the same shades, colors, tooltips and heights as before (the existing assertions, rewritten to steps, pass with the same values), and a step outside −n to n throws.

**Done:** 2027-01-02. `DifferenceLevel` is gone; `DifferenceKind.step(gap)` gives the signed step. The supply and army value shades keep their colors (`supplyAndArmyValueKeepTheirColors`), and a step beyond the kind's shades throws `IllegalArgumentException`.

### E36-S02 Army losses in the samples and as a difference kind

**Files:** `LarvaPlayerResourceSnapshot.java`, `LarvaReplayAnalyzer.java` (the `ID_PLAYER_STATS` case), `difference/GameStateSample.java`, `difference/DifferenceKind.java`; tests `DifferenceKindTest`, `DifferenceLaneBuilderTest`.

**Do:**
- The snapshot gets `armyMineralsLost` and `armyGasLost` from `getMinsLostArmy()` and `getGasLostArmy()`, through one more constructor; the older constructors pass null.
- `GameStateSample` carries both; null or a value below 0 becomes 0, minerals and gas each (D-10).
- `DifferenceKind.ARMY_LOSSES( "Army losses", 500, 1000, 2000, 4000, 6000, 8000, 10000, 12000, 14000, 16000 )`, a kind where less is better: `step(gap)` turns the sign, `Window.getGap()` stays player minus opponent (D-05).

**Done when:** tests cover every limit and limit + 1 on both sides, the turned sign (lost 600 more = −1, lost 600 less = +1), mirrored lanes for the two players, a missing value and a negative value.

**Done:** 2027-01-02. As described. `Window` also holds both samples at its end, for the window's losses in S03's tooltip.

### E36-S03 The lane on the page: colors, label, tooltip

**Files:** `LarvaDifferenceLanesModelBuilder.java` (`KINDS`, `title`, `tooltip`, `value`), `LarvaDifferenceLanePainter.java` (`fit`), `LarvaPalette.java`, `LarvaDifferenceLanesTest.java`.

**Do:**
- Add `ARMY_LOSSES` to `KINDS` after `ARMY_VALUE`. The rail's height follows (`heightOf` counts the lanes), for Zerg and Terran/Protoss blocks.
- Tooltip and value texts as the epic's example; the difference line ends with `army lost`. Then each player's minerals and gas lost in the window, from the sample at the window's end (D-08).
- `fit` takes the first word of the title as the short form. That gives `Army` for the new lane too, so the short word moves into `DifferenceKind`: `Supply`, `Army`, `Losses`.
- Colors, shade 1 to 10 (a starting point, measured with `benchmark-data/tools/color/tick_contrast.py`'s CIEDE2000):

| Side | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 | 9 | 10 |
|---|---|---|---|---|---|---|---|---|---|---|
| Lost less | 196,230,191 | 147,202,146 | 94,175,105 | 24,156,113 | 0,138,129 | 0,122,142 | 0,105,159 | 0,84,158 | 0,63,138 | 16,42,116 |
| Lost more | 255,217,164 | 251,185,105 | 245,150,46 | 233,115,25 | 217,80,26 | 200,47,41 | 179,22,58 | 153,4,70 | 124,0,81 | 90,7,86 |

On the light track every shade is at least 21 away. On the dark track the four deepest blues are only 17 to 20 away: judge them by eye in S06 and lighten them on the dark theme if they sink into the track.

**Done when:** tests cover the third lane's title, both tooltips of a pair, the three label forms, the rail's height with three lanes, and a pixel of an ahead and a behind shade in the third row; all 21 colors differ from each other and neighbouring shades are at least 7 apart (CIEDE2000).

**Done:** 2027-01-02. Colors as in the table. The unit test checks that all 21 differ and are the same on both themes; the distance of 7 between neighbours was only measured in Python (lowest 7.3), no test guards it. The tooltip ends with `lost in these 7.1 s:` and a line per player, or with `nothing lost in these 7.1 s`; the last window of a game is shorter and says so.

### E36-S04 Dump and golden of the three difference lanes

**Files:** `LarvaDifferenceDumpCli.java` (new, after `LarvaIncomeDeltaDumpCli`), `build.xml` (`GOLDEN_DIFFERENCE_RUN`, `TEST_GOLDEN_DIFFERENCE`, `GOLDEN_DIFFERENCE_REGENERATE`), `test/golden/epic36-difference.txt` (new), `knowhow/testing.md`.

**Do:** per 1v1 fixture (`queensMoved/`, `injectsQueued/`, `tp-fixtures/`) a `pair` line per player and, for each of the three kinds, the segments: start, end, step, windows, lowest and highest gap. Loops and file names only.

**Done when:** `ant TEST_GOLDEN_DIFFERENCE` passes, every player's lanes mirror the opponent's, and the `queensMoved` segment that holds loop 24,480 (18:12) has step −3 for the Zerg (11,600 lost against 7,614).

**Done:** 2027-01-02. 1,042 lines: seven 1v1 fixtures, both players, 1,026 segments. They equal a separate Python parse of the replays, the two players mirror each other, and `queensMoved` has step −3 at loop 24,480.

### E36-S05 Help, legends, knowhow

**Files:** `help/larva-module-help.html`, the three `help/larva-timeline-legend-*.html`, `knowhow/replay-tracker-facts.md`.

**Do:**
- Help and legends: the lane, its limits, what green and orange mean, and that it counts from 0:00. Keep the shared legend entry identical in the three files (`LarvaTimelineLegendTest`).
- The help also says: the numbers are Scelight's army resources lost chart; workers, overlords, buildings and static defense do not count, queens do; units killed by their own side, detonated banelings included, are not in the game's number; a player who lost more can still be winning (F-4).
- `replay-tracker-facts.md`: a section *Army, economy, technology, friendly fire* with F-1 to F-3.

**Done when:** the texts are in, impersonal, and `ant TEST` passes.

**Done:** 2027-01-02. As described; `knowhow/testing.md` lists the nine golden targets.

### E36-S06 Checks

**Do:**
- `ant TEST` (Java 17) and the nine golden targets. The eight older ones pass unchanged; only pixel references that show difference lanes may change, and only by the new row.
- In Scelight, `page-snapshot` of a TvZ, a PvP and a long game with a gap over 10,000, in both themes, at 1500 and 900 px and at font size 20. Compare three windows with Scelight's *Army Resources Lost* chart.
- A team game shows no lane.

**Done when:** all pass, and the results stand in the epic's §6.

**Done:** 2027-01-02, results in the epic's §6. **Open:** the comparison with Scelight's *Army Resources Lost* chart was not done by eye; the module reads the same two fields as the chart.

### E36-S07 Release

**Files:** `release/release.properties`, `release/site/index-template.html` (the *Difference lanes* entry and a Changes line), `release/resources/Scelight-mod-x-manifest-template.xml` (the *Difference lanes* bullet).

**Do:** version 5.1, then the flow of `RELEASING.md`: `BUILD_RELEASE`; after the maintainer confirms, `PUBLISH_RELEASE` and a commit in the Pages clone; the maintainer pushes; `SMOKE_CHECK_RELEASE`; the "released" commit.

**Done when:** the smoke check is OK, and both files' Status say released.

**Done:** prepared 2027-01-02: version, landing page, Changes line, manifest bullet and the landing Zerg screenshot (retaken with the new lane). `BUILD_RELEASE`'s check passed for LarvaSecondsLost-5.1.zip, and 5.1 is installed in the maintainer's Scelight. The maintainer confirmed on the same day; `PUBLISH_RELEASE` ran and the Pages clone has commit 15cb88e. Not done: push, smoke check, "released" commit.
