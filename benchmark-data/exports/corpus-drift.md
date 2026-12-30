# Age and server test (Epic 27, S02)

Written by `benchmark-data/tools/corpus_drift.py` from the dumps in `benchmark-data/exports/` and the corpus index. Ladder player-games, one vote per player, cells with 6 players or more on both sides. Columns: cells, median difference (value unit; milestones and gaps in game loops), the same in units of the cell's interquartile range, cells pointing the same way, verdict (shifted: |standardised| >= 0.25 and 70% of cells agree).

| Value | Age: cells | old minus new | std. | same sign | verdict | Server: cells | EU minus NA | std. | same sign | verdict |
|---|---:|---:|---:|---:|---|---:|---:|---:|---:|---|
| larva larvaMissedPerHatchPerMinute EARLY | - | - | - | - | - |  17 | -0.0117 | -0.02 | 10 of 17 | no |
| larva larvaMissedPerHatchPerMinute END | - | - | - | - | - |  - | - | - | - | - |
| larva larvaMissedPerHatchPerMinute LATE | - | - | - | - | - |  5 | +0.14 | +0.11 | 4 of 5 | no |
| larva larvaMissedPerHatchPerMinute MID | - | - | - | - | - |  16 | +0.0448 | +0.03 | 8 of 16 | no |
| larva spawnedLarvaPerHatchPerMinute EARLY | - | - | - | - | - |  17 | +0.101 | +0.18 | 11 of 17 | no |
| larva spawnedLarvaPerHatchPerMinute END | - | - | - | - | - |  - | - | - | - | - |
| larva spawnedLarvaPerHatchPerMinute LATE | - | - | - | - | - |  5 | +0.451 | +0.28 | 4 of 5 | **shifted** |
| larva spawnedLarvaPerHatchPerMinute MID | - | - | - | - | - |  16 | +0.292 | +0.22 | 10 of 16 | no |
| larva spendingGapLoops EARLY | - | - | - | - | - |  17 | -17.8 | -0.24 | 13 of 17 | no |
| larva spendingGapLoops END | - | - | - | - | - |  - | - | - | - | - |
| larva spendingGapLoops LATE | - | - | - | - | - |  5 | -32.1 | -0.35 | 4 of 5 | **shifted** |
| larva spendingGapLoops MID | - | - | - | - | - |  16 | -2.3 | -0.05 | 9 of 16 | no |
| milestone DRONES_44 | - | - | - | - | - |  40 | -300 | -0.22 | 28 of 40 | no |
| milestone DRONES_55 | - | - | - | - | - |  28 | -80 | -0.06 | 15 of 28 | no |
| milestone DRONES_66 | - | - | - | - | - |  11 | -240 | -0.11 | 6 of 11 | no |
| milestone DRONES_80 | - | - | - | - | - |  - | - | - | - | - |
| milestone QUEENS_4 | - | - | - | - | - |  15 | +79.5 | +0.03 | 8 of 15 | no |
| milestone QUEENS_6 | - | - | - | - | - |  6 | +13.2 | +0.02 | 3 of 6 | no |
| milestone SUPPLY_100 | - | - | - | - | - |  37 | -320 | -0.14 | 21 of 37 | no |
| milestone SUPPLY_150 | - | - | - | - | - |  13 | -240 | -0.05 | 8 of 13 | no |
| milestone SUPPLY_200 | - | - | - | - | - |  - | - | - | - | - |
| production armyGapLoops EARLY | - | - | - | - | - |  33 | -238 | -0.09 | 20 of 33 | no |
| production armyGapLoops END | - | - | - | - | - |  - | - | - | - | - |
| production armyGapLoops GAME | - | - | - | - | - |  33 | -3.48e+03 | -0.13 | 21 of 33 | no |
| production armyGapLoops LATE | - | - | - | - | - |  6 | +1.98e+03 | +0.12 | 4 of 6 | no |
| production armyGapLoops MID | - | - | - | - | - |  29 | +213 | +0.01 | 15 of 29 | no |
| production armyGapLoops TO6MIN | - | - | - | - | - |  33 | +25 | +0.01 | 17 of 33 | no |
| production armyGapLoops TO7MIN | - | - | - | - | - |  33 | +9 | +0.00 | 17 of 33 | no |
| production armySupply8 | - | - | - | - | - |  29 | -0.5 | -0.02 | 15 of 29 | no |
| production thirdTownhallLoop | - | - | - | - | - |  25 | -152 | -0.05 | 14 of 25 | no |
| production worker uptime EARLY | - | - | - | - | - |  33 | +0.00764 | +0.03 | 19 of 33 | no |
| production worker uptime END | - | - | - | - | - |  - | - | - | - | - |
| production worker uptime GAME | - | - | - | - | - |  33 | +0.0101 | +0.08 | 18 of 33 | no |
| production worker uptime LATE | - | - | - | - | - |  6 | +0.0391 | +0.25 | 4 of 6 | no |
| production worker uptime MID | - | - | - | - | - |  29 | -0.00116 | -0.00 | 15 of 29 | no |
| production worker uptime TO6MIN | - | - | - | - | - |  33 | -0.00446 | -0.04 | 17 of 33 | no |
| production worker uptime TO7MIN | - | - | - | - | - |  33 | +0.0074 | +0.05 | 19 of 33 | no |
| sq sqGas | 19 | +2 | +0.08 | 12 of 19 | no |  13 | +2.25 | +0.09 | 7 of 13 | no |
| sq sqMinerals | 19 | -2 | -0.12 | 10 of 19 | no |  14 | -1.5 | -0.07 | 9 of 14 | no |
| sq sqTotal | 19 | -1.5 | -0.06 | 10 of 19 | no |  14 | -0.25 | -0.02 | 7 of 14 | no |
| supply blockedLoops | - | - | - | - | - |  50 | -57.5 | -0.05 | 26 of 50 | no |
| supply blocks | - | - | - | - | - |  50 | +0 | +0.00 | 18 of 50 | no |

130275 value samples joined to the index. The inbox replays are not in the dumps yet (S03 builds the lists from the index); a 5.0.17 comparison follows then.
