# T/P ranking research (Epic 23, S14)

Written by `benchmark-data/tools/production_bands.py research` from `benchmark-data/exports/production-dump.csv`; do not edit by hand.

- Player-games: 1665 kept, 12 left out (games shorter than 4:00 for the T/P player). The 0:00-6:00 window counts only when the game lasts to 6:12 (a worker in training at 6:00 has its birth); 0:00-7:00 likewise to 7:12.
- Leagues of the T/P player's own MMR; pro: the elite corpus. Leagues with fewer than 20 games are in brackets and not compared. rho: Spearman with MMR over the ladder player-games (783 with an MMR).
- **Rated** (OQ-17): medians improve from silver to pro with at most one step that does not improve, and |rho| >= 0.30 in the metric's direction. Capacity (P5) is two-sided and is rated only through a distance.

| Race | Bronze | Silver | Gold | Platinum | Diamond | Master | GrandMaster | pro |
|---|---:|---:|---:|---:|---:|---:|---:|---:|
| Terran | 0 | 37 | 42 | 58 | 74 | 306 | 545 | 157 |
| Protoss | 0 | 40 | 46 | 69 | 51 | 35 | 23 | 182 |

## Terran: every metric and window

| Metric | Window | Dir | silver | gold | plat | dia | masters | GM | pro | Steps not improving | rho | n | Rated |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---|
| Worker production | EARLY | ↑ | 42% | 60% | 69% | 85% | 90% | 92% | 94% | 0 of 6 | +0.47 | 147 | **yes** |
| Worker production | MID | ↑ | 19% | 28% | 34% | 38% | 68% | 70% | 71% | 0 of 6 | +0.30 | 129 | **yes** |
| Worker production | LATE | ↑ | (12%) | (10%) | (14%) | 16% | 10% | 12% | 20% | 1 of 3 | +0.08 | 46 | no |
| P1 CC/Nexus uptime 0:00-6:00 | TO6MIN | ↑ | 56% | 65% | 69% | 77% | 87% | 88% | 91% | 0 of 6 | +0.41 | 140 | **yes** |
| P1 variant: 0:00-7:00 | TO7MIN | ↑ | 49% | 59% | 65% | 72% | 84% | 84% | 87% | 0 of 6 | +0.42 | 135 | **yes** |
| Army production | EARLY | ↑ | 49% | 48% | 58% | 67% | 74% | 75% | 79% | 1 of 6 | +0.44 | 147 | **yes** |
| Army production | MID | ↑ | 37% | 41% | 49% | 51% | 65% | 67% | 69% | 0 of 6 | +0.36 | 129 | **yes** |
| Army production | LATE | ↑ | (38%) | (28%) | (50%) | 52% | 45% | 47% | 58% | 1 of 3 | +0.43 | 46 | **yes** |
| Army uptime over the game | GAME | ↑ | 42% | 41% | 50% | 53% | 56% | 59% | 64% | 1 of 6 | +0.39 | 147 | **yes** |
| Army production gap [loops] | EARLY | ↓ | 373 | 311 | 283 | 186 | 123 | 115 | 102 | 0 of 6 | -0.58 | 147 | **yes** |
| Army production gap [loops] | MID | ↓ | 494 | 445 | 384 | 340 | 228 | 220 | 196 | 0 of 6 | -0.46 | 129 | **yes** |
| Army production gap [loops] | LATE | ↓ | (509) | (488) | (408) | 370 | 398 | 371 | 302 | 1 of 3 | -0.59 | 46 | **yes** |
| Army production gap over the game [loops] | GAME | ↓ | 451 | 406 | 370 | 325 | 294 | 275 | 228 | 0 of 6 | -0.54 | 147 | **yes** |
| Reactor slots | EARLY | ↑ | 47% | 46% | 55% | 64% | 77% | 79% | 75% | 2 of 6 | +0.40 | 123 | no |
| Reactor slots | MID | ↑ | (27%) | 34% | 44% | 47% | 59% | 61% | 64% | 0 of 5 | +0.24 | 118 | no |
| Reactor slots | LATE | ↑ | (34%) | (24%) | (37%) | 37% | 38% | 42% | 46% | 0 of 3 | +0.36 | 46 | **yes** |
| Energy missed / th / min | EARLY | ↓ | 0.0 | 0.0 | 0.0 | 0.0 | 0.0 | 0.0 | 0.0 | 6 of 6 | -0.19 | 142 | no |
| Energy missed / th / min | MID | ↓ | 1.0 | 0.0 | 0.0 | 0.0 | 0.0 | 0.0 | 0.0 | 5 of 6 | -0.35 | 128 | no |
| Energy missed / th / min | LATE | ↓ | (0.4) | (0.4) | (0.0) | 0.0 | 0.0 | 0.0 | 0.0 | 3 of 3 | -0.44 | 46 | no |
| P4 Group all-idle | EARLY | ↓ | 45% | 42% | 37% | 31% | 25% | 25% | 18% | 0 of 6 | -0.38 | 147 | **yes** |
| P4 Group all-idle | MID | ↓ | 56% | 54% | 48% | 42% | 28% | 26% | 23% | 0 of 6 | -0.31 | 129 | **yes** |
| P4 Group all-idle | LATE | ↓ | (44%) | (58%) | (51%) | 51% | 42% | 41% | 29% | 0 of 3 | -0.26 | 46 | no |
| P3 MULE wait (any cast) | EARLY | ↓ | 595 | 454 | 355 | 165 | 105 | 90 | 61 | 0 of 6 | -0.52 | 141 | **yes** |
| P3 MULE wait (any cast) | MID | ↓ | 1043 | 950 | 888 | 683 | 433 | 419 | 341 | 0 of 6 | -0.33 | 124 | **yes** |
| P3 MULE wait (any cast) | LATE | ↓ | (974) | (1186) | (1315) | 1163 | 1108 | 1149 | 695 | 1 of 3 | -0.07 | 46 | no |
| P3 variant: MULE-only wait | EARLY | ↓ | 667 | 491 | 391 | 167 | 103 | 90 | 61 | 0 of 6 | -0.49 | 139 | **yes** |
| P3 variant: MULE-only wait | MID | ↓ | (1106) | 1044 | 1155 | 951 | 479 | 422 | 413 | 1 of 5 | -0.24 | 117 | no |
| P3 variant: MULE-only wait | LATE | ↓ | (1724) | (1302) | (1624) | (1341) | 2034 | 2355 | 1926 | 1 of 2 | +0.10 | 37 | no |
| P5 Production capacity (ratio) | EARLY | two-sided | 97% | 90% | 78% | 70% | 70% | 68% | 64% | – | -0.29 | 147 | no |
| P5 Production capacity (ratio) | MID | two-sided | 159% | 133% | 124% | 118% | 95% | 91% | 90% | – | -0.32 | 129 | no |
| P5 Production capacity (ratio) | LATE | two-sided | (159%) | (199%) | (134%) | 140% | 157% | 150% | 140% | – | -0.35 | 46 | no |
| P5 variant: army only (ratio) | EARLY | two-sided | 72% | 58% | 50% | 39% | 40% | 37% | 34% | – | -0.31 | 147 | no |
| P5 variant: army only (ratio) | MID | two-sided | 126% | 103% | 95% | 92% | 71% | 68% | 66% | – | -0.29 | 129 | no |
| P5 variant: army only (ratio) | LATE | two-sided | (129%) | (144%) | (109%) | 108% | 124% | 120% | 110% | – | -0.30 | 46 | no |
| P5 distance from 100% | EARLY | ↓ | 23% | 26% | 23% | 32% | 30% | 32% | 36% | 4 of 6 | +0.09 | 147 | no |
| P5 distance from 100% | MID | ↓ | 59% | 33% | 25% | 22% | 14% | 14% | 13% | 0 of 6 | -0.24 | 129 | no |
| P5 distance from 100% | LATE | ↓ | (59%) | (99%) | (34%) | 40% | 57% | 50% | 40% | 1 of 3 | -0.33 | 46 | **yes** |
| P5 distance from the pro median | EARLY | ↓ | 33% | 25% | 16% | 8% | 7% | 4% | 5% | 1 of 6 | -0.35 | 147 | **yes** |
| P5 distance from the pro median | MID | ↓ | 69% | 42% | 33% | 28% | 10% | 10% | 9% | 0 of 6 | -0.31 | 129 | **yes** |
| P5 distance from the pro median | LATE | ↓ | (26%) | (60%) | (34%) | 25% | 31% | 31% | 25% | 2 of 3 | -0.13 | 46 | no |
| P5 army only, distance from 100% | EARLY | ↓ | 37% | 42% | 50% | 61% | 60% | 63% | 66% | 5 of 6 | +0.30 | 147 | no |
| P5 army only, distance from 100% | MID | ↓ | 31% | 22% | 25% | 21% | 30% | 32% | 34% | 4 of 6 | -0.02 | 129 | no |
| P5 army only, distance from 100% | LATE | ↓ | (29%) | (44%) | (23%) | 18% | 26% | 25% | 19% | 1 of 3 | -0.23 | 46 | no |
| P5 army only, distance from the pro median | EARLY | ↓ | 38% | 24% | 17% | 8% | 6% | 4% | 5% | 1 of 6 | -0.38 | 147 | **yes** |
| P5 army only, distance from the pro median | MID | ↓ | 60% | 38% | 29% | 26% | 10% | 9% | 8% | 0 of 6 | -0.28 | 129 | no |
| P5 army only, distance from the pro median | LATE | ↓ | (33%) | (34%) | (30%) | 22% | 23% | 24% | 20% | 2 of 3 | -0.16 | 46 | no |
| P1 variant: pauses >= 1 s, 0:00-6:00 | TO6MIN | ↓ | 10.0 | 12.5 | 13.0 | 14.0 | 16.0 | 16.0 | 13.5 | 5 of 6 | +0.29 | 140 | no |
| P1 variant: pauses >= 2 s, 0:00-6:00 | TO6MIN | ↓ | 9.0 | 10.5 | 11.0 | 11.0 | 12.0 | 11.0 | 9.0 | 4 of 6 | +0.10 | 140 | no |
| P1 variant: pauses >= 5 s, 0:00-6:00 | TO6MIN | ↓ | 7.0 | 8.0 | 7.0 | 6.0 | 5.0 | 5.0 | 4.0 | 2 of 6 | -0.14 | 140 | no |
| Spending quotient | EARLY | ↑ | 81.9 | 90.7 | 93.9 | 100.9 | 111.0 | 112.0 | 117.0 | 0 of 6 | +0.47 | 147 | **yes** |
| Spending quotient | MID | ↑ | 73.9 | 100.6 | 107.0 | 118.9 | 159.4 | 162.0 | 173.2 | 0 of 6 | +0.53 | 129 | **yes** |
| Spending quotient | LATE | ↑ | (96.6) | (106.1) | (124.1) | 138.7 | 143.2 | 144.5 | 182.1 | 0 of 3 | +0.47 | 46 | **yes** |
| Unspent resources | EARLY | ↓ | 476 | 397 | 346 | 292 | 224 | 217 | 189 | 0 of 6 | -0.44 | 147 | **yes** |
| Unspent resources | MID | ↓ | 1883 | 1487 | 1243 | 1111 | 608 | 583 | 378 | 0 of 6 | -0.40 | 129 | **yes** |
| Unspent resources | LATE | ↓ | (4308) | (2144) | (1914) | 1579 | 1481 | 1371 | 792 | 0 of 3 | -0.41 | 46 | **yes** |
| Third townhall time [loops] | GAME | ↓ | 8462 | 8455 | 7731 | 6488 | 3658 | 3620 | 3604 | 0 of 6 | -0.54 | 123 | **yes** |
| Townhalls at 6:00 | GAME | ↑ | 2.0 | 2.0 | 2.0 | 2.0 | 3.0 | 3.0 | 3.0 | 5 of 6 | +0.39 | 140 | no |
| Army supply at 6:00 | GAME | ↑ | 20.0 | 24.0 | 23.5 | 26.0 | 28.0 | 29.0 | 31.0 | 1 of 6 | +0.37 | 141 | **yes** |
| Army supply at 8:00 | GAME | ↑ | 28.5 | 38.0 | 40.0 | 44.5 | 62.0 | 64.0 | 65.0 | 0 of 6 | +0.44 | 134 | **yes** |
| Army supply at 10:00 | GAME | ↑ | 47.0 | 52.0 | 59.0 | 60.5 | 83.0 | 87.0 | 95.0 | 0 of 6 | +0.36 | 117 | **yes** |

## Protoss: every metric and window

| Metric | Window | Dir | silver | gold | plat | dia | masters | GM | pro | Steps not improving | rho | n | Rated |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---|
| Worker production | EARLY | ↑ | 41% | 62% | 74% | 80% | 83% | 91% | 93% | 0 of 6 | +0.46 | 139 | **yes** |
| Worker production | MID | ↑ | 28% | 28% | 38% | 38% | 50% | 65% | 66% | 1 of 6 | +0.22 | 113 | no |
| Worker production | LATE | ↑ | (8%) | (19%) | (28%) | (19%) | 12% | (10%) | 17% | 0 of 1 | -0.03 | 31 | no |
| P1 CC/Nexus uptime 0:00-6:00 | TO6MIN | ↑ | 53% | 59% | 68% | 66% | 75% | (86%) | 87% | 1 of 5 | +0.39 | 122 | **yes** |
| P1 variant: 0:00-7:00 | TO7MIN | ↑ | 48% | 57% | 62% | 60% | 72% | (80%) | 78% | 1 of 5 | +0.40 | 117 | **yes** |
| Army production | EARLY | ↑ | 34% | 43% | 42% | 46% | 51% | 55% | 55% | 1 of 6 | +0.26 | 138 | no |
| Army production | MID | ↑ | 31% | 38% | 41% | 46% | 48% | 50% | 51% | 0 of 6 | +0.24 | 113 | no |
| Army production | LATE | ↑ | (33%) | (39%) | (42%) | (40%) | 49% | (53%) | 55% | 0 of 1 | +0.47 | 31 | no |
| Army uptime over the game | GAME | ↑ | 33% | 38% | 42% | 46% | 49% | 52% | 54% | 0 of 6 | +0.29 | 138 | no |
| Army production gap [loops] | EARLY | ↓ | 411 | 378 | 356 | 333 | 332 | 313 | 334 | 1 of 6 | -0.23 | 138 | no |
| Army production gap [loops] | MID | ↓ | 473 | 426 | 377 | 328 | 313 | 304 | 240 | 0 of 6 | -0.26 | 113 | no |
| Army production gap [loops] | LATE | ↓ | (450) | (437) | (387) | (402) | 341 | (312) | 283 | 0 of 1 | -0.41 | 31 | no |
| Army production gap over the game [loops] | GAME | ↓ | 453 | 434 | 383 | 333 | 329 | 316 | 266 | 0 of 6 | -0.26 | 138 | no |
| Energy missed / th / min | EARLY | ↓ | 0.6 | 0.0 | 0.0 | 0.0 | 0.0 | 0.0 | 0.0 | 5 of 6 | -0.30 | 139 | no |
| Energy missed / th / min | MID | ↓ | 8.4 | 2.2 | 0.0 | 0.0 | 0.0 | 0.0 | 0.0 | 4 of 6 | -0.30 | 113 | no |
| Energy missed / th / min | LATE | ↓ | (22.1) | (18.9) | (6.7) | (1.9) | 0.3 | (0.0) | 0.0 | 0 of 1 | -0.40 | 31 | no |
| P4 Group all-idle | EARLY | ↓ | 57% | 53% | 56% | 51% | 46% | 45% | 44% | 1 of 6 | -0.17 | 138 | no |
| P4 Group all-idle | MID | ↓ | 58% | 55% | 54% | 58% | 52% | 51% | 54% | 2 of 6 | -0.11 | 113 | no |
| P4 Group all-idle | LATE | ↓ | (62%) | (52%) | (55%) | (58%) | 53% | (50%) | 48% | 0 of 1 | -0.18 | 31 | no |
| Chrono wait | EARLY | ↓ | 1230 | 1070 | 771 | 892 | 686 | 619 | 636 | 2 of 6 | -0.24 | 137 | no |
| Chrono wait | MID | ↓ | 1329 | 1683 | 1654 | 1525 | 1094 | (720) | 750 | 1 of 5 | -0.15 | 106 | no |
| Chrono wait | LATE | ↓ | (3368) | (2202) | (1470) | (1531) | (1934) | (1170) | 1314 | 0 of 0 | -0.41 | 29 | no |
| P2 Chrono efficiency | EARLY | ↑ | 92% | 95% | 92% | 97% | 96% | 98% | 99% | 2 of 6 | +0.06 | 137 | no |
| P2 Chrono efficiency | MID | ↑ | 94% | 94% | 91% | 95% | 90% | (94%) | 94% | 2 of 5 | +0.12 | 107 | no |
| P2 Chrono efficiency | LATE | ↑ | (88%) | (98%) | (82%) | (90%) | (88%) | (88%) | 85% | 0 of 0 | -0.39 | 30 | no |
| P2 variant: without research | EARLY | ↑ | 92% | 94% | 92% | 96% | 96% | 99% | 99% | 2 of 6 | +0.08 | 137 | no |
| P2 variant: without research | MID | ↑ | 97% | 93% | 88% | 91% | 84% | (92%) | 94% | 3 of 5 | +0.05 | 99 | no |
| P2 variant: without research | LATE | ↑ | (90%) | (97%) | (80%) | (93%) | (84%) | (86%) | 80% | 0 of 0 | -0.08 | 22 | no |
| P5 Production capacity (ratio) | EARLY | two-sided | 100% | 77% | 72% | 67% | 68% | 65% | 64% | – | -0.35 | 139 | no |
| P5 Production capacity (ratio) | MID | two-sided | 147% | 152% | 134% | 124% | 119% | 96% | 103% | – | -0.26 | 113 | no |
| P5 Production capacity (ratio) | LATE | two-sided | (191%) | (165%) | (158%) | (166%) | 159% | (149%) | 148% | – | -0.08 | 31 | no |
| P5 variant: army only (ratio) | EARLY | two-sided | 62% | 45% | 39% | 35% | 34% | 32% | 33% | – | -0.32 | 139 | no |
| P5 variant: army only (ratio) | MID | two-sided | 117% | 118% | 103% | 101% | 92% | 69% | 77% | – | -0.22 | 113 | no |
| P5 variant: army only (ratio) | LATE | two-sided | (161%) | (130%) | (129%) | (139%) | 131% | (124%) | 122% | – | -0.03 | 31 | no |
| P5 distance from 100% | EARLY | ↓ | 26% | 26% | 29% | 34% | 32% | 35% | 36% | 5 of 6 | +0.15 | 139 | no |
| P5 distance from 100% | MID | ↓ | 47% | 52% | 34% | 24% | 24% | 10% | 13% | 3 of 6 | -0.25 | 113 | no |
| P5 distance from 100% | LATE | ↓ | (91%) | (65%) | (58%) | (66%) | 59% | (49%) | 48% | 0 of 1 | -0.08 | 31 | no |
| P5 distance from the pro median | EARLY | ↓ | 35% | 15% | 12% | 8% | 7% | 6% | 3% | 0 of 6 | -0.42 | 139 | **yes** |
| P5 distance from the pro median | MID | ↓ | 44% | 49% | 34% | 27% | 22% | 11% | 13% | 2 of 6 | -0.25 | 113 | no |
| P5 distance from the pro median | LATE | ↓ | (43%) | (32%) | (29%) | (17%) | 17% | (21%) | 18% | 1 of 1 | -0.38 | 31 | no |
| P5 army only, distance from 100% | EARLY | ↓ | 39% | 55% | 62% | 65% | 66% | 68% | 67% | 5 of 6 | +0.31 | 139 | no |
| P5 army only, distance from 100% | MID | ↓ | 28% | 32% | 32% | 26% | 19% | 31% | 27% | 2 of 6 | -0.07 | 113 | no |
| P5 army only, distance from 100% | LATE | ↓ | (61%) | (34%) | (43%) | (39%) | 31% | (25%) | 22% | 0 of 1 | -0.14 | 31 | no |
| P5 army only, distance from the pro median | EARLY | ↓ | 30% | 15% | 12% | 7% | 5% | 2% | 2% | 1 of 6 | -0.43 | 139 | **yes** |
| P5 army only, distance from the pro median | MID | ↓ | 39% | 41% | 31% | 26% | 19% | 12% | 13% | 2 of 6 | -0.21 | 113 | no |
| P5 army only, distance from the pro median | LATE | ↓ | (38%) | (25%) | (29%) | (18%) | 17% | (19%) | 17% | 1 of 1 | -0.30 | 31 | no |
| P1 variant: pauses >= 1 s, 0:00-6:00 | TO6MIN | ↓ | 8.0 | 11.0 | 12.0 | 12.0 | 12.5 | (10.0) | 11.0 | 4 of 5 | +0.12 | 122 | no |
| P1 variant: pauses >= 2 s, 0:00-6:00 | TO6MIN | ↓ | 7.0 | 10.0 | 11.0 | 10.0 | 9.5 | (7.0) | 9.0 | 2 of 5 | +0.07 | 122 | no |
| P1 variant: pauses >= 5 s, 0:00-6:00 | TO6MIN | ↓ | 6.0 | 7.0 | 8.0 | 7.0 | 6.0 | (5.0) | 5.0 | 2 of 5 | +0.02 | 122 | no |
| Spending quotient | EARLY | ↑ | 83.7 | 89.9 | 97.9 | 107.0 | 108.3 | 111.3 | 115.9 | 0 of 6 | +0.54 | 139 | **yes** |
| Spending quotient | MID | ↑ | 97.5 | 96.5 | 110.8 | 120.5 | 133.4 | 142.9 | 149.6 | 1 of 6 | +0.48 | 113 | **yes** |
| Spending quotient | LATE | ↑ | (112.3) | (148.7) | (142.2) | (142.6) | 151.2 | (161.0) | 164.5 | 0 of 1 | +0.15 | 31 | no |
| Unspent resources | EARLY | ↓ | 412 | 347 | 256 | 213 | 205 | 187 | 166 | 0 of 6 | -0.51 | 139 | **yes** |
| Unspent resources | MID | ↓ | 1542 | 1216 | 889 | 901 | 763 | 595 | 515 | 1 of 6 | -0.37 | 113 | **yes** |
| Unspent resources | LATE | ↓ | (2858) | (1989) | (1919) | (1705) | 1151 | (1191) | 927 | 0 of 1 | -0.42 | 31 | no |
| Third townhall time [loops] | GAME | ↓ | 9294 | 9058 | 7452 | 6556 | 5948 | (5210) | 5196 | 0 of 5 | -0.33 | 83 | **yes** |
| Townhalls at 6:00 | GAME | ↑ | 2.0 | 2.0 | 2.0 | 2.0 | 3.0 | (3.0) | 3.0 | 4 of 5 | +0.28 | 122 | no |
| Army supply at 6:00 | GAME | ↑ | 14.0 | 20.5 | 21.0 | 21.0 | 24.0 | (27.0) | 24.0 | 2 of 5 | +0.20 | 124 | no |
| Army supply at 8:00 | GAME | ↑ | 24.5 | 38.0 | 36.0 | 38.0 | 42.0 | (50.0) | 49.0 | 1 of 5 | +0.33 | 105 | **yes** |
| Army supply at 10:00 | GAME | ↑ | 34.5 | 52.0 | 49.0 | 41.5 | 54.0 | (74.5) | 74.0 | 2 of 5 | +0.25 | 72 | no |

## Terran: the picks against the candidates (OQ-26)

rho per window with MMR (rated in bold). *Repeats*: the highest |rho| with a rated base metric (workerprod, armyprod, reactor, energymissed) in the same window; above 0.80 the metric repeats it.

| Metric | Kind | rho EARLY | rho MID | rho LATE | rho other | Rated windows | Repeats |
|---|---|---:|---:|---:|---:|---|---|
| P1 CC/Nexus uptime 0:00-6:00 | pick | – | – | – | TO6MIN **+0.41** | TO6MIN | – |
| P1 variant: 0:00-7:00 | variant | – | – | – | TO7MIN **+0.42** | TO7MIN | – |
| Army production gap [loops] | candidate | **-0.58** | **-0.46** | **-0.59** | – | EARLY, MID, LATE | EARLY armyprod -0.87 (repeats); MID armyprod -0.87 (repeats); LATE armyprod -0.85 (repeats) |
| Army production gap over the game [loops] | candidate | – | – | – | GAME **-0.54** | GAME | – |
| P4 Group all-idle | pick | **-0.38** | **-0.31** | -0.26 | – | EARLY, MID | EARLY armyprod -0.89 (repeats); MID armyprod -0.83 (repeats); LATE armyprod -0.74 |
| P3 MULE wait (any cast) | pick | **-0.52** | **-0.33** | -0.07 | – | EARLY, MID | EARLY workerprod -0.62; MID workerprod -0.58 |
| P3 variant: MULE-only wait | variant | **-0.49** | -0.24 | +0.10 | – | EARLY | EARLY workerprod -0.61; MID workerprod -0.55 |
| P5 Production capacity (ratio) | pick | -0.29 | -0.32 | -0.35 | – | none | MID workerprod -0.76; LATE armyprod -0.76 |
| P5 variant: army only (ratio) | variant | -0.31 | -0.29 | -0.30 | – | none | MID workerprod -0.76; LATE armyprod -0.75 |
| P5 distance from 100% | pick | +0.09 | -0.24 | **-0.33** | – | LATE | LATE armyprod -0.77 |
| P5 distance from the pro median | variant | **-0.35** | **-0.31** | -0.13 | – | EARLY, MID | MID workerprod -0.52; LATE armyprod -0.52 |
| P5 army only, distance from 100% | variant | +0.30 | -0.02 | -0.23 | – | none | MID workerprod +0.54; LATE armyprod -0.70 |
| P5 army only, distance from the pro median | variant | **-0.38** | -0.28 | -0.16 | – | EARLY | MID workerprod -0.57; LATE armyprod -0.53 |
| P1 variant: pauses >= 1 s, 0:00-6:00 | variant | – | – | – | TO6MIN +0.29 | none | – |
| P1 variant: pauses >= 2 s, 0:00-6:00 | variant | – | – | – | TO6MIN +0.10 | none | – |
| P1 variant: pauses >= 5 s, 0:00-6:00 | variant | – | – | – | TO6MIN -0.14 | none | – |
| Spending quotient | candidate | **+0.47** | **+0.53** | **+0.47** | – | EARLY, MID, LATE | EARLY workerprod +0.60; MID armyprod +0.62; LATE armyprod +0.68 |
| Unspent resources | candidate | **-0.44** | **-0.40** | **-0.41** | – | EARLY, MID, LATE | EARLY workerprod -0.57; MID workerprod -0.57; LATE armyprod -0.57 |
| Third townhall time [loops] | candidate | – | – | – | GAME **-0.54** | GAME | – |
| Townhalls at 6:00 | candidate | – | – | – | GAME +0.39 | none | – |
| Army supply at 6:00 | candidate | – | – | – | GAME **+0.37** | GAME | – |
| Army supply at 8:00 | candidate | – | – | – | GAME **+0.44** | GAME | – |
| Army supply at 10:00 | candidate | – | – | – | GAME **+0.36** | GAME | – |

## Protoss: the picks against the candidates (OQ-26)

rho per window with MMR (rated in bold). *Repeats*: the highest |rho| with a rated base metric (workerprod, armyprod, reactor, energymissed) in the same window; above 0.80 the metric repeats it.

| Metric | Kind | rho EARLY | rho MID | rho LATE | rho other | Rated windows | Repeats |
|---|---|---:|---:|---:|---:|---|---|
| P1 CC/Nexus uptime 0:00-6:00 | pick | – | – | – | TO6MIN **+0.39** | TO6MIN | – |
| P1 variant: 0:00-7:00 | variant | – | – | – | TO7MIN **+0.40** | TO7MIN | – |
| Army production gap [loops] | candidate | -0.23 | -0.26 | -0.41 | – | none | – |
| Army production gap over the game [loops] | candidate | – | – | – | GAME -0.26 | none | – |
| P4 Group all-idle | pick | -0.17 | -0.11 | -0.18 | – | none | – |
| Chrono wait | candidate | -0.24 | -0.15 | -0.41 | – | none | – |
| P2 Chrono efficiency | pick | +0.06 | +0.12 | -0.39 | – | none | EARLY workerprod +0.50 |
| P2 variant: without research | variant | +0.08 | +0.05 | -0.08 | – | none | – |
| P5 Production capacity (ratio) | pick | -0.35 | -0.26 | -0.08 | – | none | EARLY workerprod -0.66 |
| P5 variant: army only (ratio) | variant | -0.32 | -0.22 | -0.03 | – | none | EARLY workerprod -0.62 |
| P5 distance from 100% | pick | +0.15 | -0.25 | -0.08 | – | none | – |
| P5 distance from the pro median | variant | **-0.42** | -0.25 | -0.38 | – | EARLY | EARLY workerprod -0.71 |
| P5 army only, distance from 100% | variant | +0.31 | -0.07 | -0.14 | – | none | EARLY workerprod +0.60 |
| P5 army only, distance from the pro median | variant | **-0.43** | -0.21 | -0.30 | – | EARLY | EARLY workerprod -0.71 |
| P1 variant: pauses >= 1 s, 0:00-6:00 | variant | – | – | – | TO6MIN +0.12 | none | – |
| P1 variant: pauses >= 2 s, 0:00-6:00 | variant | – | – | – | TO6MIN +0.07 | none | – |
| P1 variant: pauses >= 5 s, 0:00-6:00 | variant | – | – | – | TO6MIN +0.02 | none | – |
| Spending quotient | candidate | **+0.54** | **+0.48** | +0.15 | – | EARLY, MID | EARLY workerprod +0.81 (repeats) |
| Unspent resources | candidate | **-0.51** | **-0.37** | -0.42 | – | EARLY, MID | EARLY workerprod -0.77 |
| Third townhall time [loops] | candidate | – | – | – | GAME **-0.33** | GAME | – |
| Townhalls at 6:00 | candidate | – | – | – | GAME +0.28 | none | – |
| Army supply at 6:00 | candidate | – | – | – | GAME +0.20 | none | – |
| Army supply at 8:00 | candidate | – | – | – | GAME **+0.33** | GAME | – |
| Army supply at 10:00 | candidate | – | – | – | GAME +0.25 | none | – |

## Production capacity (P5): the ratio per league

Median and the middle half (25th-75th percentile) of capacity / income; 100% spends the income exactly.

| Race | Variant | Window | silver | gold | plat | dia | masters | GM | pro |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|
| Terran | with townhalls | EARLY | 97% (77–128) | 90% (72–120) | 78% (68–100) | 70% (64–85) | 70% (65–77) | 68% (64–74) | 64% (59–69) |
| Terran | with townhalls | MID | 159% (121–201) | 133% (110–175) | 124% (102–166) | 118% (99–146) | 95% (84–108) | 91% (83–106) | 90% (84–101) |
| Terran | with townhalls | LATE | – | – | – | 140% (113–156) | 157% (127–206) | 150% (121–193) | 140% (114–162) |
| Terran | army only | EARLY | 72% (50–94) | 58% (41–90) | 50% (38–72) | 39% (34–56) | 40% (35–46) | 37% (34–43) | 34% (29–40) |
| Terran | army only | MID | 126% (93–163) | 103% (82–144) | 95% (77–134) | 92% (75–115) | 71% (61–84) | 68% (60–81) | 66% (59–78) |
| Terran | army only | LATE | – | – | – | 108% (87–128) | 124% (101–154) | 120% (97–148) | 110% (90–131) |
| Protoss | with townhalls | EARLY | 100% (72–126) | 77% (68–100) | 72% (60–92) | 67% (63–80) | 68% (62–75) | 65% (62–71) | 64% (62–67) |
| Protoss | with townhalls | MID | 147% (129–181) | 152% (115–181) | 134% (103–166) | 124% (105–157) | 119% (101–137) | 96% (90–112) | 103% (93–123) |
| Protoss | with townhalls | LATE | – | – | – | – | 159% (139–203) | – | 148% (133–176) |
| Protoss | army only | EARLY | 62% (40–92) | 45% (37–68) | 39% (28–61) | 35% (30–46) | 34% (31–42) | 32% (30–35) | 33% (31–35) |
| Protoss | army only | MID | 117% (100–144) | 118% (88–144) | 103% (69–136) | 101% (80–133) | 92% (75–110) | 69% (62–88) | 77% (67–98) |
| Protoss | army only | LATE | – | – | – | – | 131% (111–168) | – | 122% (108–146) |

