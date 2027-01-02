# Epic 36 — Army losses difference lane

| | |
|---|---|
| **Branch** | `epic36-army-losses` (from `main` at 4968f8e, 5.0.2) |
| **Asked** | 2027-01-02, the maintainer: "a heatmap below armies heatmap with armies resources lost. total, not only minerals and gas. economic structures and workers are not counted. ask me open questions." |
| **Answered** | 2027-01-02, the maintainer, on OQ-1 to OQ-3: "5.1, shifting hue, tooltip with minerals and gas lost per player, per 7 seconds. implement the epic stories" |
| **Release** | **5.1** (maintainer, 2027-01-02) |
| **Stories** | [epic36-stories.md](epic36-stories.md) |
| **Status** | Implemented 2027-01-02 (S01 to S06). 5.1 is committed in the Pages clone (15cb88e), waiting for the push (S07). |

Written for the agents that implement the epic and for the maintainer who reviews it.

## 1. Goal

The *Army value difference* lane (Epic 28) shows who has the bigger army now. It does not show what the armies cost to get there: two equal armies can follow an even trade or a lost one.

A third thin lane under it, **Army losses difference**, compares the minerals and gas of all army units each player has lost since 0:00. Green to blue: the player has lost less than the opponent. Orange to purple: more. The lane describes the game and rates nothing.

## 2. Decisions

D-01 to D-04, D-06 and the second half of D-08 are the maintainer's answers of 2027-01-02. The others are the agent's: review them.

| # | Decision | Why |
|---|---|---|
| D-01 | The lane shows the **total lost so far**: the player's losses from 0:00 to the sample, minus the opponent's. One lane, minerals and gas added up. | The maintainer's answer, over a lane of the last 30 s, both, or own losses without a comparison. |
| D-02 | The numbers are those of **Scelight's *Army Resources Lost* chart**: `mineralsLostArmy` + `vespeneLostArmy` of `PlayerStats`. Units killed by their own side are not in it, detonated banelings included (§3, F-2). The help says so. | The maintainer's answer, over adding the game's friendly fire value. |
| D-03 | **Static defense is not counted.** Neither are workers, overlords, town halls or any other building. Queens and overseers are counted. | The request and the maintainer's answer. It is how the game sorts its own numbers (F-1), and the *Army value difference* lane uses the same units. |
| D-04 | **Ten shades per side.** Limits, each inclusive: 500, 1,000, 2,000, 4,000, then every 2,000 up to 16,000. Up to 500 apart the lane is empty; over 16,000 is the deepest shade. | The maintainer: "a typical zerg loses 6000 more and wins, imo, so that must 500, 1000, 2000, 4000 and steps of 2000 up to 16000 maybe. many shades." F-4 and F-5 have the measurements. |
| D-05 | **Losing less is the good side** (green). The sign in the tooltip stays plain: `+3,986` means the player lost 3,986 more, on an orange lane. | In all five difference lanes green then means "better off than the opponent". |
| D-06 | **Colors:** the ahead side runs from light green over teal to indigo, the behind side from light orange over red to purple, the same on both themes. Values in S03. | Ten shades of one green are hard to tell apart (F-6). The maintainer chose the shifting hue (OQ-2). |
| D-07 | **Label** `Army losses difference`, shortened to `Losses difference`, then `Losses`. | The army value lane already shortens to `Army difference` and `Army`. |
| D-08 | **Tooltip**, one per 7.1 s window: both players' losses so far and the difference, as the lane above, **then the minerals and gas each player lost in that window**; `nothing lost in these 7.1 s` when neither lost anything. See below. | The look of Epic 28's D-13 and Epic 34; the window's losses are the maintainer's answer to OQ-3. |
| D-09 | **Place:** the third lane of `LarvaDifferenceLanesModel`, directly under *Army value difference*, on the same 16 px row, for both players. 1v1 only. Sample windows, pairing and merging stay as in Epic 28 (D-2, D-4, D-6). | "below armies heatmap". |
| D-10 | A value below 0 counts as 0, and so does a fall within a window. | A cancelled warp-in is refunded through the lost value, which can push it under 0 (F-3). |
| D-11 | A golden covers all three difference lanes (`ant TEST_GOLDEN_DIFFERENCE`). | The supply and army value lanes never got one (Epic 28, Results); S01 changes the code they share. |

The tooltip of D-08, with the values of the `queensMoved` fixture (the Zerg won this game):

```
Army losses 18:12–18:20
ScorpionБГ 11,600 army lost (8,775 minerals, 2,825 gas)
fificent 7,614 army lost (6,603 minerals, 1,011 gas)
difference +3,986 army lost
lost in these 7.1 s:
ScorpionБГ 425 minerals, 0 gas
fificent 0 minerals, 0 gas
```

## 3. Facts

Measured on 2027-01-02 with [knowhow/epic36-army-losses-spike](../knowhow/epic36-army-losses-spike/README.md): 750 corpus replays (704 usable 1v1 games, silver to pro) and 900 of the maintainer's games (675 usable).

**F-1. What the game counts as what.** Taken from sample windows in which only one kind of unit died:

| Field | Units |
|---|---|
| Army | every fighting unit, queens (150, newer builds 175), overseers (150/50, the overlord included), observers, medivacs, warp prisms, high templar; carriers with their interceptors |
| Economy | workers, overlords, overlord transports, pylons, depots, gas buildings, town halls |
| Technology | production and tech buildings, add-ons, **and static defense**: spines, spores, cannons, turrets, bunkers, shield batteries |
| Nothing | MULEs, hallucinations, changelings, broodlings, locusts, auto-turrets, creep tumors, templar merging into an archon, units left when a player leaves |

**F-2. Friendly fire is separate.** A detonated baneling adds 50/25 to `friendlyFireArmy` and nothing to the lost value; so do marines under the player's own tanks. In ZvT this leaves out a median 6% of the Zerg's losses, and 20% or more in about one game in ten. A Zerg who trades with banelings therefore looks slightly better on this lane than the trade was.

**F-3. Cancelled warp-ins** subtract their cost from the lost value. The lowest values seen were −350 minerals and −375 gas.

**F-4. Zerg losses in won games.** The Zerg's losses minus the opponent's at the end of the game:

| Games the Zerg won | Games | Median | p75 | p90 | 6,000 or more |
|---|---|---|---|---|---|
| ZvT, 12:00 and longer, corpus | 41 | +3,025 | +4,950 | +10,200 | 22% |
| ZvT, 12:00 and longer, maintainer | 54 | 0 | +3,325 | +6,325 | 13% |
| ZvP, 12:00 and longer, corpus | 16 | −740 | +2,700 | +4,300 | 6% |
| ZvP, 12:00 and longer, maintainer | 44 | −3,300 | −225 | +3,447 | 11% |

So a Zerg who wins a long ZvT has often lost more, but 6,000 more is about the top fifth of those wins, not the typical one; in ZvP the winning Zerg has usually lost less. Orange on this lane does not mean "losing", and the help says so.

**F-5. How the shades fill up** (corpus, share of the lane from 12:00 on):

| Limits | Empty | Deepest shade | Windows where the shade changes |
|---|---|---|---|
| D-04 (ten) | 10% | 5% | 6.5% |
| 300, 600, 900, 2,000 (as army value) | 6% | 66% | 7.5% |

The gap passes 4,000 in 26% of the corpus games, 8,000 in 9% and 16,000 in 2%, so the last shades are rare but used.

**F-6. Telling ten shades apart** (CIEDE2000 between neighbouring shades; the four shades of today's lanes are 12 to 24 apart):

| Ramp | Neighbours | Green against orange, same step, red-blind (protan) |
|---|---|---|
| One hue per side, light to dark | 5 to 9 | 4 to 9 |
| Shifting hue (D-06) | 7 to 14 | 5 to 33 |

## 4. Decided questions (maintainer, 2027-01-02)

| # | Question | Decided |
|---|---|---|
| OQ-1 | The release number. | **5.1** |
| OQ-2 | Colors: green to indigo and orange to purple, or only greens and oranges? | **Shifting hue** (D-06) |
| OQ-3 | Should the tooltip also say what each player lost in that window? | **Yes**, minerals and gas per player (D-08). The agent's default, no, was not taken. |

## 5. Not in this epic

- A ranking, a table row, or anything on the multi page.
- Workers, buildings and static defense lost.
- New limits or colors for the supply, army value and income lanes.

## 6. Results

2027-01-02, version 5.1, commit 7e4e790.

| Check | Result |
|---|---|
| `ant TEST` | OK, 1,043 tests |
| Nine golden targets | all match; the eight older ones unchanged |
| The lanes against a separate Python parse | 1,026 segments of the three lanes, no difference |
| 5.0.2 against 5.1, page snapshots at 1500 px | each player's block is 16 px taller. Outside the new row only the two dotted time lines differ (the dots shift with the height). A 4-player game is identical and has no lane. |
| By eye | both themes, 1500 and 900 px, font size 20, and a game with a gap over 16,000: fine. The deep blues stay readable on the dark track, so their colors were kept. |
| Tooltips on the open page | right at 9:52, 18:05 and 18:27; the 175 minerals lost in the 18:05 window match the replay's data |
| Scelight's *Army Resources Lost* chart | **not compared by eye.** The module reads the same fields, `scoreValueMineralsLostArmy` and `scoreValueVespeneLostArmy`. |
