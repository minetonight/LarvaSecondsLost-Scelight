# Epic 33 — Phase and milestone ticks on the time axes

| | |
|---|---|
| **Branch** | `epic33-axis-marks` (from `main` at 4bc6f5d, 4.6.2) |
| **Asked** | 2026-12-30, the maintainer: "make ticks on the time line that is currently with only start time 00:00 and end time xx:yy. make colored ticks with EG, MG, LG, EG for the four game phases for each player, some good color, same color. then add colored tick for the milestones reached, colored by group: worker milestones (tool icon x NN), supply milestones (x/200), queens (NxQ). all the labels below the ticks must be short. hover on the short texts tell the full milestone name and the time. feature version 4.6.3" |
| **Release** | **4.6.3** (maintainer), published only after the maintainer confirms |
| **Stories** | [epic33-stories.md](epic33-stories.md) |
| **Status** | S01–S07 done; S08 built (`BUILD_RELEASE` passed), waiting for the maintainer to confirm publishing |

Written for the agents that implement the epic and for the maintainer who reviews it.

## 1. Goal

Every player block has a time axis under its phase table and resource lanes, today with only `0:00` and the replay's length. From
4.6.3 the axis also marks, for that player, where each game phase starts and when each milestone was reached, with short colored
labels; hovering a label tells the full name and the time.

## 2. Decisions

The maintainer answered two questions on 2026-12-30.

| # | Decision | Why |
|---|---|---|
| D-01 | Each player's ticks go on that player's own block axis (Zerg and Terran/Protoss blocks alike). | "for each player"; phases and milestones belong to a player. |
| D-02 | Phase ticks where **mid**, **late** and **end** game start, when the player reached them: **MG**, **LG**, **EG**, all in one color. Early game gets no tick: it always starts at 0:00, where the axis already says 0:00. A phase is reached as in Epic 32 D-03 (it starts before the player's game ends). | Answer 1 ("ErlG, MidG, LtG, EndG"), then the maintainer the same day after seeing it: "drop the early game label on the timeline, as it is always under 00:00 … shorten again to MG, LG, EG". |
| D-03 | Milestone ticks for every milestone the player reached (`LarvaMilestone.of(race)`), one color per group: workers `🔧×44` (a small painted wrench, then `×` and the count; drones, SCVs or probes), supply **`100`**, **`150`**, **`200`** (number only), queens `4×Q`, `6×Q` (Zerg only). | The request; answer 1: "NNN/200 to become just 100, 200". Scelight's wrench icon is not in the module API, so the wrench is painted. |
| D-04 | Hovering a label (or its tick) shows the full name and the game time: `Mid game (MG) from 4:10`, `44 drones at 5:14`, `100 supply at 7:22`, `4 queens at 5:33`. Times through `LarvaGameClock`. | The request. |
| D-05 | Labels are **staggered in any row**: `0:00` and the length take the first row first; then each label, in time order, takes the first row where it does not overlap another label; a label is centered on its tick and kept inside the axis. The axis grows by one text line per row beyond the first, so the page below moves down. | Answer 2: "Stagger in any row". |
| D-06 | Colors, both themes: phases violet, workers green, supply orange, queens pink; apart from the time lines' blue and the span's amber (Epic 31). Ticks and labels share their group's color. | "some good color, same color"; "colored by group". |
| D-07 | The multi page is unchanged. Golden dumps are unchanged (they hold no layout). The phase table pixel references are regenerated, because the fixture's axes now carry ticks; the new references must differ from the old only on the axes. | The axes are in the fixture's picture. |
| D-08 | Release 4.6.3 after the maintainer confirms. | The request. |

## 3. Results (2026-12-30)

- `ant TEST`: 975 tests pass (new: `LarvaAxisMarksTest`, `LarvaAxisMarkLayoutTest`, `LarvaAxisMarkPainterTest`). The eight golden targets pass unchanged.
- Pixel references `phase-table-wide.png` and `phase-table-narrow.png` regenerated on Java 17 (see the D-02 change below for the final comparison). The fixture now sets the width before the model, as a laid out page has it: at width 0 every label overlaps and the height counted too many rows.
- First build: an `ErlG` tick at 0:00 always took a second label row under `0:00`. The maintainer dropped it and shortened the phase labels to MG, LG, EG (D-02). With that, the wide fixture is back to the 4.6.2 height; compared with the 4.6.2 references only the first player's axis rows (282–304) differ, and the narrow one adds one label row with everything below identical, shifted 14 px.
- Eye check in Scelight via `page-marks` and `page-snapshot` (the window was not on screen, so no window screenshots):
  - TvZ "2026-07-03 - (T)CookieMan VS (Z)Scorpion": Scorpion 4×Q 5:33, MG and ×44 at 6:04 (×44 in row 1 under MG); CookieMan reached no milestone and no mid game (n/a in the table), so no ticks.
  - TvP "tvp-pro - (T)HeroMarine VS (P)ShoWTimE": ShoWTimE's ten marks match the milestone table (×44 5:14 … 200 12:22), two rows; HeroMarine six marks. At font size 20 in the light theme: three rows, the wrench grows with the text, all four colors readable.
  - ZvZ Reynor vs Serral (seeded sample): 11 marks each, both queen marks; Serral's 6:11–6:25 cluster (LG, ×66, 4×Q, 100) took four rows (checked before D-02 changed), all readable.
- Seen: the preset time lines (Epic 32) stand at the MG and LG ticks of the player they follow, so their dotted lines cross those two labels.
- A legend test keeps the three legends' "All players" section identical, so every legend names the queens ("a Zerg's queens").
