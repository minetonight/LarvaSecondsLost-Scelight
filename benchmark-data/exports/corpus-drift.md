# Age and server test (Epic 27, S02)

Written by `benchmark-data/tools/corpus_drift.py` from the dumps in `benchmark-data/exports/` and the corpus index. Ladder player-games, one vote per player, cells with 6 players or more on both sides. Columns: cells, median difference (value unit; milestones and gaps in game loops), the same in units of the cell's interquartile range, cells pointing the same way, verdict (shifted: |standardised| >= 0.25 and 70% of cells agree).

| Value | Age: cells | old minus new | std. | same sign | verdict | Server: cells | EU minus NA | std. | same sign | verdict |
|---|---:|---:|---:|---:|---|---:|---:|---:|---:|---|
| larva larvaMissedPerHatchPerMinute EARLY | 7 | -0.00289 | -0.01 | 4 of 7 | no |  3 | +0.402 | +0.54 | 2 of 3 | no |
| larva larvaMissedPerHatchPerMinute END | - | - | - | - | - |  - | - | - | - | - |
| larva larvaMissedPerHatchPerMinute LATE | 5 | +0.814 | +0.46 | 4 of 5 | **shifted** |  - | - | - | - | - |
| larva larvaMissedPerHatchPerMinute MID | 6 | -0.121 | -0.12 | 5 of 6 | no |  2 | -0.199 | -0.17 | 1 of 2 | no |
| larva spawnedLarvaPerHatchPerMinute EARLY | 7 | +0.0409 | +0.04 | 4 of 7 | no |  3 | -0.246 | -0.42 | 3 of 3 | **shifted** |
| larva spawnedLarvaPerHatchPerMinute END | - | - | - | - | - |  - | - | - | - | - |
| larva spawnedLarvaPerHatchPerMinute LATE | 5 | -1.18 | -0.50 | 5 of 5 | **shifted** |  - | - | - | - | - |
| larva spawnedLarvaPerHatchPerMinute MID | 6 | +0.22 | +0.16 | 3 of 6 | no |  2 | -0.157 | -0.11 | 2 of 2 | no |
| larva spendingGapLoops EARLY | 7 | +20.4 | +0.21 | 6 of 7 | no |  3 | -2.05 | -0.02 | 2 of 3 | no |
| larva spendingGapLoops END | - | - | - | - | - |  - | - | - | - | - |
| larva spendingGapLoops LATE | 5 | +53.2 | +0.40 | 5 of 5 | **shifted** |  - | - | - | - | - |
| larva spendingGapLoops MID | 6 | +14.2 | +0.15 | 5 of 6 | no |  1 | -5.85 | -0.08 | 1 of 1 | no |
| milestone DRONES_44 | 18 | +0 | +0.00 | 7 of 18 | no |  5 | -280 | -0.32 | 4 of 5 | **shifted** |
| milestone DRONES_55 | 12 | +60 | +0.04 | 7 of 12 | no |  3 | -200 | -0.17 | 2 of 3 | no |
| milestone DRONES_66 | 8 | +360 | +0.15 | 6 of 8 | no |  1 | -1.72e+03 | -0.32 | 1 of 1 | **shifted** |
| milestone DRONES_80 | 1 | +240 | +0.05 | 1 of 1 | no |  - | - | - | - | - |
| milestone QUEENS_4 | 7 | +103 | +0.07 | 5 of 7 | no |  2 | +99.5 | +0.07 | 1 of 2 | no |
| milestone QUEENS_6 | 4 | -850 | -0.25 | 2 of 4 | no |  - | - | - | - | - |
| milestone SUPPLY_100 | 15 | +0 | +0.00 | 7 of 15 | no |  5 | -400 | -0.15 | 3 of 5 | no |
| milestone SUPPLY_150 | 9 | +640 | +0.13 | 5 of 9 | no |  1 | -720 | -0.18 | 1 of 1 | no |
| milestone SUPPLY_200 | - | - | - | - | - |  - | - | - | - | - |
| production armyGapLoops EARLY | 12 | -24.8 | -0.03 | 6 of 12 | no |  9 | +80.5 | +0.07 | 6 of 9 | no |
| production armyGapLoops END | - | - | - | - | - |  - | - | - | - | - |
| production armyGapLoops GAME | 12 | +1.26e+03 | +0.03 | 7 of 12 | no |  9 | -4.23e+03 | -0.24 | 5 of 9 | no |
| production armyGapLoops LATE | 3 | -5.4e+03 | -0.25 | 2 of 3 | no |  1 | -7.77e+03 | -0.41 | 1 of 1 | **shifted** |
| production armyGapLoops MID | 12 | -337 | -0.05 | 7 of 12 | no |  5 | +4.52e+03 | +0.32 | 4 of 5 | **shifted** |
| production armyGapLoops TO6MIN | 12 | +93.8 | +0.04 | 6 of 12 | no |  9 | +332 | +0.13 | 6 of 9 | no |
| production armyGapLoops TO7MIN | 12 | -364 | -0.13 | 8 of 12 | no |  9 | +243 | +0.07 | 5 of 9 | no |
| production armySupply8 | 10 | +4.75 | +0.21 | 6 of 10 | no |  3 | +6 | +0.29 | 3 of 3 | **shifted** |
| production thirdTownhallLoop | 10 | -86.5 | -0.06 | 5 of 10 | no |  3 | -795 | -0.19 | 2 of 3 | no |
| production worker uptime EARLY | 12 | -0.000979 | -0.01 | 6 of 12 | no |  9 | -0.0159 | -0.04 | 6 of 9 | no |
| production worker uptime END | - | - | - | - | - |  - | - | - | - | - |
| production worker uptime GAME | 12 | +0.0476 | +0.22 | 8 of 12 | no |  9 | -0.0005 | -0.00 | 5 of 9 | no |
| production worker uptime LATE | 3 | +0.107 | +0.41 | 3 of 3 | **shifted** |  1 | +0.0571 | +0.24 | 1 of 1 | no |
| production worker uptime MID | 12 | +0.0454 | +0.14 | 8 of 12 | no |  5 | +0.0645 | +0.22 | 3 of 5 | no |
| production worker uptime TO6MIN | 12 | -0.0129 | -0.07 | 8 of 12 | no |  9 | +0.062 | +0.31 | 6 of 9 | no |
| production worker uptime TO7MIN | 12 | +0.0116 | +0.07 | 7 of 12 | no |  9 | +0.0223 | +0.19 | 7 of 9 | no |
| sq sqGas | 19 | +2 | +0.08 | 12 of 19 | no |  13 | +2.25 | +0.09 | 7 of 13 | no |
| sq sqMinerals | 19 | -2 | -0.12 | 10 of 19 | no |  14 | -1.5 | -0.07 | 9 of 14 | no |
| sq sqTotal | 19 | -1.5 | -0.06 | 10 of 19 | no |  14 | -0.25 | -0.02 | 7 of 14 | no |
| supply blockedLoops | 19 | -63 | -0.07 | 11 of 19 | no |  14 | -138 | -0.10 | 10 of 14 | no |
| supply blocks | 19 | +0 | +0.00 | 8 of 19 | no |  14 | +0 | +0.00 | 6 of 14 | no |

42904 value samples joined to the index. The inbox replays are not in the dumps yet (S03 builds the lists from the index); a 5.0.17 comparison follows then.
