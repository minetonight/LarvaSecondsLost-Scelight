# T/P ranking research (Epic 23, S14)

Written by `benchmark-data/tools/production_bands.py research` from `benchmark-data/exports/production-dump.csv`; do not edit by hand.

- Player-games: 1024 kept, 59 left out (games shorter than 4:00 for the T/P player). The 0:00-6:00 window counts only when the game lasts to 6:12 (a worker in training at 6:00 has its birth); 0:00-7:00 likewise to 7:12.
- Leagues of the T/P player's own MMR; pro: the elite corpus. Leagues with fewer than 20 games are in brackets and not compared. rho: Spearman with MMR over the ladder player-games (783 with an MMR).
- **Rated** (OQ-17): medians improve from silver to pro with at most one step that does not improve, and |rho| >= 0.30 in the metric's direction. Capacity (P5) is two-sided and is rated only through a distance.

| Race | Bronze | Silver | Gold | Platinum | Diamond | Master | GrandMaster | pro |
|---|---:|---:|---:|---:|---:|---:|---:|---:|
| Terran | 0 | 38 | 30 | 50 | 82 | 83 | 82 | 149 |
| Protoss | 1 | 31 | 42 | 55 | 72 | 83 | 77 | 149 |

## Terran: every metric and window

| Metric | Window | Dir | silver | gold | plat | dia | masters | GM | pro | Steps not improving | rho | n | Rated |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---|
| Worker production | EARLY | ↑ | 64% | 68% | 69% | 83% | 88% | 92% | 94% | 0 of 6 | +0.60 | 365 | **yes** |
| Worker production | MID | ↑ | 25% | 28% | 34% | 37% | 61% | 55% | 76% | 1 of 6 | +0.47 | 324 | **yes** |
| Worker production | LATE | ↑ | (9%) | (7%) | (14%) | 15% | 14% | 21% | 20% | 2 of 3 | +0.22 | 146 | no |
| P1 CC/Nexus uptime 0:00-6:00 | TO6MIN | ↑ | 65% | 71% | 70% | 75% | 84% | 87% | 91% | 1 of 6 | +0.60 | 335 | **yes** |
| P1 variant: 0:00-7:00 | TO7MIN | ↑ | 60% | 65% | 64% | 69% | 81% | 83% | 88% | 1 of 6 | +0.61 | 321 | **yes** |
| Army production | EARLY | ↑ | 49% | 56% | 57% | 67% | 68% | 76% | 80% | 0 of 6 | +0.51 | 365 | **yes** |
| Army production | MID | ↑ | 41% | 45% | 48% | 52% | 53% | 65% | 70% | 0 of 6 | +0.48 | 324 | **yes** |
| Army production | LATE | ↑ | (38%) | (41%) | (45%) | 47% | 51% | 54% | 55% | 0 of 3 | +0.36 | 146 | **yes** |
| Army uptime over the game | GAME | ↑ | 42% | 46% | 49% | 52% | 56% | 64% | 63% | 1 of 6 | +0.50 | 365 | **yes** |
| Army production gap [loops] | EARLY | ↓ | 397 | 279 | 288 | 183 | 172 | 123 | 97 | 1 of 6 | -0.64 | 365 | **yes** |
| Army production gap [loops] | MID | ↓ | 477 | 413 | 362 | 343 | 325 | 236 | 192 | 0 of 6 | -0.60 | 324 | **yes** |
| Army production gap [loops] | LATE | ↓ | (506) | (430) | (433) | 398 | 349 | 330 | 306 | 0 of 3 | -0.48 | 146 | **yes** |
| Army production gap over the game [loops] | GAME | ↓ | 464 | 377 | 374 | 327 | 306 | 228 | 228 | 0 of 6 | -0.63 | 365 | **yes** |
| Reactor slots | EARLY | ↑ | 35% | 54% | 54% | 63% | 68% | 79% | 77% | 1 of 6 | +0.50 | 322 | **yes** |
| Reactor slots | MID | ↑ | 32% | 41% | 45% | 48% | 45% | 58% | 63% | 1 of 6 | +0.37 | 307 | **yes** |
| Reactor slots | LATE | ↑ | (34%) | (36%) | (34%) | 35% | 35% | 43% | 43% | 0 of 3 | +0.18 | 145 | no |
| Energy missed / th / min | EARLY | ↓ | 0.0 | 0.0 | 0.0 | 0.0 | 0.0 | 0.0 | 0.0 | 6 of 6 | -0.16 | 357 | no |
| Energy missed / th / min | MID | ↓ | 0.0 | 0.0 | 0.0 | 0.0 | 0.0 | 0.0 | 0.0 | 6 of 6 | -0.38 | 323 | no |
| Energy missed / th / min | LATE | ↓ | (2.8) | (3.9) | (0.0) | 0.0 | 0.0 | 0.0 | 0.0 | 3 of 3 | -0.39 | 146 | no |
| P4 Group all-idle | EARLY | ↓ | 45% | 39% | 40% | 30% | 30% | 23% | 17% | 2 of 6 | -0.42 | 365 | no |
| P4 Group all-idle | MID | ↓ | 50% | 45% | 49% | 46% | 38% | 30% | 21% | 1 of 6 | -0.41 | 324 | **yes** |
| P4 Group all-idle | LATE | ↓ | (48%) | (52%) | (54%) | 48% | 40% | 38% | 24% | 0 of 3 | -0.29 | 146 | no |
| P3 MULE wait (any cast) | EARLY | ↓ | 415 | 298 | 350 | 164 | 109 | 93 | 60 | 1 of 6 | -0.55 | 355 | **yes** |
| P3 MULE wait (any cast) | MID | ↓ | 930 | 962 | 833 | 673 | 455 | 397 | 325 | 1 of 6 | -0.47 | 314 | **yes** |
| P3 MULE wait (any cast) | LATE | ↓ | (1246) | (1302) | (1147) | 1121 | 1026 | 720 | 710 | 0 of 3 | -0.32 | 140 | **yes** |
| P3 variant: MULE-only wait | EARLY | ↓ | 401 | 376 | 382 | 164 | 112 | 91 | 60 | 1 of 6 | -0.54 | 353 | **yes** |
| P3 variant: MULE-only wait | MID | ↓ | 1093 | 1234 | 1120 | 849 | 638 | 510 | 387 | 1 of 6 | -0.39 | 298 | **yes** |
| P3 variant: MULE-only wait | LATE | ↓ | (2085) | (1890) | (1447) | 1424 | 1967 | 2088 | 2176 | 3 of 3 | +0.06 | 114 | no |
| P5 Production capacity (ratio) | EARLY | two-sided | 76% | 78% | 78% | 68% | 67% | 65% | 67% | – | -0.37 | 365 | no |
| P5 Production capacity (ratio) | MID | two-sided | 138% | 135% | 133% | 116% | 102% | 100% | 91% | – | -0.50 | 324 | no |
| P5 Production capacity (ratio) | LATE | two-sided | (180%) | (183%) | (156%) | 143% | 143% | 128% | 143% | – | -0.31 | 146 | no |
| P5 variant: army only (ratio) | EARLY | two-sided | 47% | 46% | 49% | 38% | 39% | 35% | 37% | – | -0.34 | 365 | no |
| P5 variant: army only (ratio) | MID | two-sided | 111% | 106% | 101% | 92% | 80% | 75% | 68% | – | -0.48 | 324 | no |
| P5 variant: army only (ratio) | LATE | two-sided | (148%) | (133%) | (130%) | 111% | 110% | 103% | 113% | – | -0.26 | 146 | no |
| P5 distance from 100% | EARLY | ↓ | 30% | 26% | 23% | 33% | 33% | 35% | 33% | 3 of 6 | +0.24 | 365 | no |
| P5 distance from 100% | MID | ↓ | 38% | 35% | 33% | 17% | 14% | 14% | 14% | 1 of 6 | -0.38 | 324 | **yes** |
| P5 distance from 100% | LATE | ↓ | (80%) | (83%) | (56%) | 43% | 43% | 28% | 43% | 1 of 3 | -0.28 | 146 | no |
| P5 distance from the pro median | EARLY | ↓ | 15% | 13% | 12% | 7% | 6% | 6% | 5% | 0 of 6 | -0.34 | 365 | **yes** |
| P5 distance from the pro median | MID | ↓ | 47% | 44% | 42% | 25% | 14% | 13% | 9% | 0 of 6 | -0.48 | 324 | **yes** |
| P5 distance from the pro median | LATE | ↓ | (51%) | (41%) | (30%) | 19% | 25% | 25% | 24% | 1 of 3 | -0.07 | 146 | no |
| P5 army only, distance from 100% | EARLY | ↓ | 53% | 54% | 51% | 62% | 61% | 65% | 63% | 3 of 6 | +0.34 | 365 | no |
| P5 army only, distance from 100% | MID | ↓ | 31% | 11% | 23% | 19% | 24% | 26% | 33% | 4 of 6 | +0.08 | 324 | no |
| P5 army only, distance from 100% | LATE | ↓ | (48%) | (35%) | (30%) | 14% | 20% | 24% | 18% | 2 of 3 | -0.17 | 146 | no |
| P5 army only, distance from the pro median | EARLY | ↓ | 16% | 10% | 13% | 7% | 5% | 5% | 5% | 1 of 6 | -0.37 | 365 | **yes** |
| P5 army only, distance from the pro median | MID | ↓ | 43% | 38% | 33% | 24% | 14% | 13% | 9% | 0 of 6 | -0.47 | 324 | **yes** |
| P5 army only, distance from the pro median | LATE | ↓ | (48%) | (35%) | (28%) | 18% | 19% | 19% | 19% | 2 of 3 | -0.14 | 146 | no |
| P1 variant: pauses >= 1 s, 0:00-6:00 | TO6MIN | ↓ | 10.0 | 13.0 | 12.5 | 14.0 | 14.0 | 13.0 | 13.0 | 4 of 6 | +0.17 | 335 | no |
| P1 variant: pauses >= 2 s, 0:00-6:00 | TO6MIN | ↓ | 9.0 | 11.0 | 10.5 | 11.5 | 10.0 | 10.0 | 8.0 | 3 of 6 | -0.05 | 335 | no |
| P1 variant: pauses >= 5 s, 0:00-6:00 | TO6MIN | ↓ | 7.0 | 8.0 | 7.0 | 7.0 | 6.0 | 5.0 | 3.0 | 2 of 6 | -0.35 | 335 | no |
| Spending quotient | EARLY | ↑ | 89.8 | 95.2 | 91.0 | 103.4 | 104.9 | 109.9 | 117.1 | 1 of 6 | +0.55 | 365 | **yes** |
| Spending quotient | MID | ↑ | 88.6 | 100.7 | 108.5 | 122.1 | 143.3 | 146.1 | 174.6 | 0 of 6 | +0.59 | 324 | **yes** |
| Spending quotient | LATE | ↑ | (92.0) | (103.3) | (122.3) | 128.7 | 143.0 | 165.8 | 177.5 | 0 of 3 | +0.50 | 146 | **yes** |
| Unspent resources | EARLY | ↓ | 380 | 327 | 362 | 271 | 266 | 220 | 188 | 1 of 6 | -0.51 | 365 | **yes** |
| Unspent resources | MID | ↓ | 1622 | 1689 | 1269 | 969 | 804 | 603 | 367 | 1 of 6 | -0.66 | 324 | **yes** |
| Unspent resources | LATE | ↓ | (4305) | (3471) | (2671) | 1802 | 1476 | 1055 | 851 | 0 of 3 | -0.57 | 146 | **yes** |
| Third townhall time [loops] | GAME | ↓ | 8242 | 7869 | 7954 | 6485 | 5650 | 5144 | 3617 | 1 of 6 | -0.48 | 297 | **yes** |
| Townhalls at 6:00 | GAME | ↑ | 2.0 | 2.0 | 2.0 | 2.0 | 3.0 | 3.0 | 3.0 | 5 of 6 | +0.44 | 335 | no |
| Army supply at 6:00 | GAME | ↑ | 18.0 | 24.0 | 24.0 | 27.0 | 25.0 | 28.0 | 32.0 | 2 of 6 | +0.27 | 340 | no |
| Army supply at 8:00 | GAME | ↑ | 29.0 | 37.5 | 38.5 | 46.0 | 47.0 | 56.0 | 67.0 | 0 of 6 | +0.42 | 304 | **yes** |
| Army supply at 10:00 | GAME | ↑ | 48.5 | 60.5 | 59.0 | 66.0 | 74.0 | 68.0 | 95.0 | 2 of 6 | +0.30 | 250 | no |

## Protoss: every metric and window

| Metric | Window | Dir | silver | gold | plat | dia | masters | GM | pro | Steps not improving | rho | n | Rated |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---|
| Worker production | EARLY | ↑ | 40% | 60% | 73% | 81% | 85% | 90% | 93% | 0 of 6 | +0.49 | 361 | **yes** |
| Worker production | MID | ↑ | (30%) | 25% | 38% | 38% | 44% | 66% | 70% | 1 of 5 | +0.42 | 293 | **yes** |
| Worker production | LATE | ↑ | (3%) | (11%) | (28%) | (17%) | 15% | 17% | 17% | 1 of 2 | +0.09 | 115 | no |
| P1 CC/Nexus uptime 0:00-6:00 | TO6MIN | ↑ | 50% | 58% | 67% | 71% | 79% | 85% | 87% | 0 of 6 | +0.55 | 313 | **yes** |
| P1 variant: 0:00-7:00 | TO7MIN | ↑ | 46% | 54% | 60% | 67% | 74% | 79% | 78% | 1 of 6 | +0.55 | 297 | **yes** |
| Army production | EARLY | ↑ | 35% | 41% | 43% | 44% | 48% | 49% | 56% | 0 of 6 | +0.32 | 360 | **yes** |
| Army production | MID | ↑ | (33%) | 37% | 40% | 45% | 47% | 49% | 51% | 0 of 5 | +0.28 | 293 | no |
| Army production | LATE | ↑ | (21%) | (43%) | (33%) | (42%) | 51% | 49% | 53% | 1 of 2 | +0.31 | 115 | **yes** |
| Army uptime over the game | GAME | ↑ | 35% | 38% | 42% | 45% | 47% | 50% | 54% | 0 of 6 | +0.36 | 360 | **yes** |
| Army production gap [loops] | EARLY | ↓ | 421 | 388 | 353 | 375 | 332 | 319 | 332 | 2 of 6 | -0.26 | 360 | no |
| Army production gap [loops] | MID | ↓ | (449) | 426 | 381 | 342 | 323 | 296 | 251 | 0 of 5 | -0.40 | 293 | **yes** |
| Army production gap [loops] | LATE | ↓ | (525) | (377) | (381) | (411) | 359 | 357 | 301 | 0 of 2 | -0.20 | 115 | no |
| Army production gap over the game [loops] | GAME | ↓ | 444 | 406 | 383 | 353 | 325 | 321 | 276 | 0 of 6 | -0.37 | 360 | **yes** |
| Energy missed / th / min | EARLY | ↓ | 0.0 | 0.0 | 0.0 | 0.0 | 0.0 | 0.0 | 0.0 | 6 of 6 | -0.34 | 361 | no |
| Energy missed / th / min | MID | ↓ | (4.5) | 3.5 | 0.0 | 0.0 | 0.0 | 0.0 | 0.0 | 4 of 5 | -0.51 | 293 | no |
| Energy missed / th / min | LATE | ↓ | (22.0) | (6.9) | (6.2) | (8.2) | 0.0 | 0.0 | 0.0 | 2 of 2 | -0.45 | 115 | no |
| P4 Group all-idle | EARLY | ↓ | 61% | 52% | 56% | 51% | 48% | 51% | 44% | 2 of 6 | -0.17 | 360 | no |
| P4 Group all-idle | MID | ↓ | (53%) | 57% | 53% | 56% | 53% | 54% | 53% | 2 of 5 | -0.06 | 293 | no |
| P4 Group all-idle | LATE | ↓ | (52%) | (50%) | (57%) | (56%) | 48% | 48% | 46% | 1 of 2 | -0.22 | 115 | no |
| Chrono wait | EARLY | ↓ | 1123 | 1000 | 800 | 852 | 629 | 613 | 575 | 1 of 6 | -0.43 | 358 | **yes** |
| Chrono wait | MID | ↓ | (1484) | 1668 | 1657 | 1288 | 905 | 632 | 639 | 1 of 5 | -0.48 | 279 | **yes** |
| Chrono wait | LATE | ↓ | (3856) | (1760) | (2218) | (1852) | 1399 | 1272 | 1205 | 0 of 2 | -0.42 | 112 | **yes** |
| P2 Chrono efficiency | EARLY | ↑ | 89% | 94% | 94% | 96% | 95% | 97% | 99% | 2 of 6 | +0.12 | 358 | no |
| P2 Chrono efficiency | MID | ↑ | (93%) | 89% | 92% | 94% | 90% | 92% | 95% | 1 of 5 | -0.06 | 281 | no |
| P2 Chrono efficiency | LATE | ↑ | (97%) | (94%) | (82%) | (89%) | 87% | 87% | 87% | 1 of 2 | -0.15 | 113 | no |
| P2 variant: without research | EARLY | ↑ | 89% | 94% | 93% | 95% | 95% | 97% | 99% | 2 of 6 | +0.18 | 358 | no |
| P2 variant: without research | MID | ↑ | (94%) | 87% | 88% | 90% | 90% | 90% | 96% | 1 of 5 | -0.00 | 265 | no |
| P2 variant: without research | LATE | ↑ | (89%) | (84%) | (84%) | (89%) | 85% | 84% | 84% | 1 of 2 | +0.01 | 98 | no |
| P5 Production capacity (ratio) | EARLY | two-sided | 90% | 84% | 72% | 66% | 65% | 64% | 63% | – | -0.31 | 361 | no |
| P5 Production capacity (ratio) | MID | two-sided | (136%) | 167% | 143% | 128% | 120% | 102% | 100% | – | -0.38 | 293 | no |
| P5 Production capacity (ratio) | LATE | two-sided | (182%) | (146%) | (176%) | (180%) | 153% | 149% | 153% | – | -0.26 | 115 | no |
| P5 variant: army only (ratio) | EARLY | two-sided | 57% | 49% | 43% | 35% | 34% | 32% | 32% | – | -0.28 | 361 | no |
| P5 variant: army only (ratio) | MID | two-sided | (111%) | 137% | 112% | 103% | 96% | 78% | 72% | – | -0.35 | 293 | no |
| P5 variant: army only (ratio) | LATE | two-sided | (158%) | (116%) | (146%) | (153%) | 126% | 123% | 126% | – | -0.24 | 115 | no |
| P5 distance from 100% | EARLY | ↓ | 24% | 23% | 31% | 34% | 35% | 36% | 37% | 5 of 6 | +0.20 | 361 | no |
| P5 distance from 100% | MID | ↓ | (36%) | 67% | 43% | 28% | 25% | 17% | 12% | 0 of 5 | -0.39 | 293 | **yes** |
| P5 distance from 100% | LATE | ↓ | (82%) | (46%) | (76%) | (80%) | 53% | 49% | 53% | 1 of 2 | -0.27 | 115 | no |
| P5 distance from the pro median | EARLY | ↓ | 26% | 20% | 13% | 8% | 7% | 4% | 3% | 0 of 6 | -0.41 | 361 | **yes** |
| P5 distance from the pro median | MID | ↓ | (36%) | 67% | 43% | 28% | 25% | 17% | 12% | 0 of 5 | -0.39 | 293 | **yes** |
| P5 distance from the pro median | LATE | ↓ | (28%) | (25%) | (69%) | (35%) | 20% | 21% | 20% | 1 of 2 | -0.18 | 115 | no |
| P5 army only, distance from 100% | EARLY | ↓ | 43% | 51% | 62% | 65% | 66% | 68% | 68% | 6 of 6 | +0.27 | 361 | no |
| P5 army only, distance from 100% | MID | ↓ | (15%) | 42% | 28% | 24% | 26% | 28% | 30% | 3 of 5 | -0.12 | 293 | no |
| P5 army only, distance from 100% | LATE | ↓ | (58%) | (34%) | (46%) | (53%) | 26% | 29% | 28% | 1 of 2 | -0.19 | 115 | no |
| P5 army only, distance from the pro median | EARLY | ↓ | 25% | 20% | 13% | 6% | 7% | 4% | 2% | 1 of 6 | -0.40 | 361 | **yes** |
| P5 army only, distance from the pro median | MID | ↓ | (39%) | 64% | 39% | 30% | 26% | 15% | 12% | 0 of 5 | -0.36 | 293 | **yes** |
| P5 army only, distance from the pro median | LATE | ↓ | (31%) | (21%) | (64%) | (33%) | 15% | 17% | 17% | 2 of 2 | -0.16 | 115 | no |
| P1 variant: pauses >= 1 s, 0:00-6:00 | TO6MIN | ↓ | 9.5 | 12.0 | 12.0 | 12.0 | 12.0 | 11.0 | 11.0 | 5 of 6 | +0.02 | 313 | no |
| P1 variant: pauses >= 2 s, 0:00-6:00 | TO6MIN | ↓ | 8.5 | 10.0 | 10.0 | 11.0 | 10.0 | 8.0 | 9.0 | 4 of 6 | -0.09 | 313 | no |
| P1 variant: pauses >= 5 s, 0:00-6:00 | TO6MIN | ↓ | 7.5 | 8.0 | 8.0 | 7.0 | 6.0 | 6.0 | 5.0 | 3 of 6 | -0.24 | 313 | no |
| Spending quotient | EARLY | ↑ | 82.1 | 90.0 | 98.8 | 105.4 | 108.9 | 113.2 | 116.2 | 0 of 6 | +0.62 | 361 | **yes** |
| Spending quotient | MID | ↑ | (97.5) | 91.3 | 103.7 | 114.6 | 136.7 | 139.4 | 151.2 | 0 of 5 | +0.65 | 293 | **yes** |
| Spending quotient | LATE | ↑ | (146.6) | (119.1) | (148.6) | (147.5) | 163.7 | 169.6 | 165.3 | 1 of 2 | +0.49 | 115 | **yes** |
| Unspent resources | EARLY | ↓ | 370 | 349 | 256 | 224 | 208 | 178 | 164 | 0 of 6 | -0.59 | 361 | **yes** |
| Unspent resources | MID | ↓ | (1443) | 1408 | 927 | 878 | 759 | 583 | 501 | 0 of 5 | -0.60 | 293 | **yes** |
| Unspent resources | LATE | ↓ | (2980) | (2342) | (1096) | (1684) | 1225 | 1014 | 925 | 0 of 2 | -0.54 | 115 | **yes** |
| Third townhall time [loops] | GAME | ↓ | (9433) | 9408 | 7611 | 6980 | 6095 | 5880 | 5202 | 0 of 5 | -0.48 | 241 | **yes** |
| Townhalls at 6:00 | GAME | ↑ | 2.0 | 2.0 | 2.0 | 2.0 | 2.0 | 3.0 | 3.0 | 5 of 6 | +0.42 | 313 | no |
| Army supply at 6:00 | GAME | ↑ | 10.0 | 20.0 | 23.0 | 19.0 | 22.0 | 23.0 | 25.0 | 1 of 6 | +0.31 | 317 | **yes** |
| Army supply at 8:00 | GAME | ↑ | 21.5 | 35.5 | 37.0 | 41.0 | 44.5 | 48.5 | 51.0 | 0 of 6 | +0.40 | 272 | **yes** |
| Army supply at 10:00 | GAME | ↑ | (24.0) | 55.0 | (54.0) | 46.0 | 64.5 | 70.5 | 78.0 | 1 of 4 | +0.45 | 187 | **yes** |

## Terran: the picks against the candidates (OQ-26)

rho per window with MMR (rated in bold). *Repeats*: the highest |rho| with a rated base metric (workerprod, armyprod, reactor, energymissed) in the same window; above 0.80 the metric repeats it.

| Metric | Kind | rho EARLY | rho MID | rho LATE | rho other | Rated windows | Repeats |
|---|---|---:|---:|---:|---:|---|---|
| P1 CC/Nexus uptime 0:00-6:00 | pick | – | – | – | TO6MIN **+0.60** | TO6MIN | – |
| P1 variant: 0:00-7:00 | variant | – | – | – | TO7MIN **+0.61** | TO7MIN | – |
| Army production gap [loops] | candidate | **-0.64** | **-0.60** | **-0.48** | – | EARLY, MID, LATE | EARLY armyprod -0.91 (repeats); MID armyprod -0.89 (repeats); LATE armyprod -0.74 |
| Army production gap over the game [loops] | candidate | – | – | – | GAME **-0.63** | GAME | – |
| P4 Group all-idle | pick | -0.42 | **-0.41** | -0.29 | – | MID | EARLY armyprod -0.93 (repeats); MID armyprod -0.86 (repeats); LATE armyprod -0.61 |
| P3 MULE wait (any cast) | pick | **-0.55** | **-0.47** | **-0.32** | – | EARLY, MID, LATE | EARLY workerprod -0.76; MID workerprod -0.50 |
| P3 variant: MULE-only wait | variant | **-0.54** | **-0.39** | +0.06 | – | EARLY, MID | EARLY workerprod -0.76 |
| P5 Production capacity (ratio) | pick | -0.37 | -0.50 | -0.31 | – | none | EARLY workerprod -0.63; MID workerprod -0.75; LATE armyprod -0.52 |
| P5 variant: army only (ratio) | variant | -0.34 | -0.48 | -0.26 | – | none | EARLY workerprod -0.61; MID workerprod -0.75; LATE armyprod -0.50 |
| P5 distance from 100% | pick | +0.24 | **-0.38** | -0.28 | – | MID | LATE armyprod -0.53 |
| P5 distance from the pro median | variant | **-0.34** | **-0.48** | -0.07 | – | EARLY, MID | MID workerprod -0.66 |
| P5 army only, distance from 100% | variant | +0.34 | +0.08 | -0.17 | – | none | EARLY workerprod +0.61 |
| P5 army only, distance from the pro median | variant | **-0.37** | **-0.47** | -0.14 | – | EARLY, MID | MID workerprod -0.64 |
| P1 variant: pauses >= 1 s, 0:00-6:00 | variant | – | – | – | TO6MIN +0.17 | none | – |
| P1 variant: pauses >= 2 s, 0:00-6:00 | variant | – | – | – | TO6MIN -0.05 | none | – |
| P1 variant: pauses >= 5 s, 0:00-6:00 | variant | – | – | – | TO6MIN -0.35 | none | – |
| Spending quotient | candidate | **+0.55** | **+0.59** | **+0.50** | – | EARLY, MID, LATE | EARLY workerprod +0.71; MID armyprod +0.71 |
| Unspent resources | candidate | **-0.51** | **-0.66** | **-0.57** | – | EARLY, MID, LATE | EARLY workerprod -0.67; MID armyprod -0.64 |
| Third townhall time [loops] | candidate | – | – | – | GAME **-0.48** | GAME | – |
| Townhalls at 6:00 | candidate | – | – | – | GAME +0.44 | none | – |
| Army supply at 6:00 | candidate | – | – | – | GAME +0.27 | none | – |
| Army supply at 8:00 | candidate | – | – | – | GAME **+0.42** | GAME | – |
| Army supply at 10:00 | candidate | – | – | – | GAME +0.30 | none | – |

## Protoss: the picks against the candidates (OQ-26)

rho per window with MMR (rated in bold). *Repeats*: the highest |rho| with a rated base metric (workerprod, armyprod, reactor, energymissed) in the same window; above 0.80 the metric repeats it.

| Metric | Kind | rho EARLY | rho MID | rho LATE | rho other | Rated windows | Repeats |
|---|---|---:|---:|---:|---:|---|---|
| P1 CC/Nexus uptime 0:00-6:00 | pick | – | – | – | TO6MIN **+0.55** | TO6MIN | – |
| P1 variant: 0:00-7:00 | variant | – | – | – | TO7MIN **+0.55** | TO7MIN | – |
| Army production gap [loops] | candidate | -0.26 | **-0.40** | -0.20 | – | MID | EARLY armyprod -0.63; LATE armyprod -0.87 (repeats) |
| Army production gap over the game [loops] | candidate | – | – | – | GAME **-0.37** | GAME | – |
| P4 Group all-idle | pick | -0.17 | -0.06 | -0.22 | – | none | EARLY armyprod -0.87 (repeats) |
| Chrono wait | candidate | **-0.43** | **-0.48** | **-0.42** | – | EARLY, MID, LATE | – |
| P2 Chrono efficiency | pick | +0.12 | -0.06 | -0.15 | – | none | – |
| P2 variant: without research | variant | +0.18 | -0.00 | +0.01 | – | none | – |
| P5 Production capacity (ratio) | pick | -0.31 | -0.38 | -0.26 | – | none | EARLY workerprod -0.64; MID workerprod -0.77 |
| P5 variant: army only (ratio) | variant | -0.28 | -0.35 | -0.24 | – | none | EARLY workerprod -0.61; MID workerprod -0.76 |
| P5 distance from 100% | pick | +0.20 | **-0.39** | -0.27 | – | MID | EARLY workerprod +0.52; MID workerprod -0.64 |
| P5 distance from the pro median | variant | **-0.41** | **-0.39** | -0.18 | – | EARLY, MID | EARLY workerprod -0.67; MID workerprod -0.63 |
| P5 army only, distance from 100% | variant | +0.27 | -0.12 | -0.19 | – | none | EARLY workerprod +0.60 |
| P5 army only, distance from the pro median | variant | **-0.40** | **-0.36** | -0.16 | – | EARLY, MID | EARLY workerprod -0.68; MID workerprod -0.65 |
| P1 variant: pauses >= 1 s, 0:00-6:00 | variant | – | – | – | TO6MIN +0.02 | none | – |
| P1 variant: pauses >= 2 s, 0:00-6:00 | variant | – | – | – | TO6MIN -0.09 | none | – |
| P1 variant: pauses >= 5 s, 0:00-6:00 | variant | – | – | – | TO6MIN -0.24 | none | – |
| Spending quotient | candidate | **+0.62** | **+0.65** | **+0.49** | – | EARLY, MID, LATE | EARLY workerprod +0.75; MID workerprod +0.62 |
| Unspent resources | candidate | **-0.59** | **-0.60** | **-0.54** | – | EARLY, MID, LATE | EARLY workerprod -0.76; MID workerprod -0.60 |
| Third townhall time [loops] | candidate | – | – | – | GAME **-0.48** | GAME | – |
| Townhalls at 6:00 | candidate | – | – | – | GAME +0.42 | none | – |
| Army supply at 6:00 | candidate | – | – | – | GAME **+0.31** | GAME | – |
| Army supply at 8:00 | candidate | – | – | – | GAME **+0.40** | GAME | – |
| Army supply at 10:00 | candidate | – | – | – | GAME **+0.45** | GAME | – |

## Production capacity (P5): the ratio per league

Median and the middle half (25th-75th percentile) of capacity / income; 100% spends the income exactly.

| Race | Variant | Window | silver | gold | plat | dia | masters | GM | pro |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|
| Terran | with townhalls | EARLY | 76% (63–111) | 78% (70–92) | 78% (70–103) | 68% (62–84) | 67% (61–75) | 65% (60–71) | 67% (61–71) |
| Terran | with townhalls | MID | 138% (115–179) | 135% (120–155) | 133% (106–167) | 116% (106–146) | 102% (94–122) | 100% (86–114) | 91% (83–103) |
| Terran | with townhalls | LATE | – | – | – | 143% (124–168) | 143% (119–169) | 128% (106–161) | 143% (119–168) |
| Terran | army only | EARLY | 47% (32–83) | 46% (40–62) | 49% (40–76) | 38% (33–55) | 39% (33–44) | 35% (32–42) | 37% (32–41) |
| Terran | army only | MID | 111% (89–144) | 106% (96–121) | 101% (79–135) | 92% (79–114) | 80% (70–96) | 75% (63–89) | 68% (59–79) |
| Terran | army only | LATE | – | – | – | 111% (88–131) | 110% (91–134) | 103% (83–130) | 113% (93–131) |
| Protoss | with townhalls | EARLY | 90% (72–122) | 84% (68–103) | 72% (60–91) | 66% (60–76) | 65% (62–84) | 64% (60–70) | 63% (61–66) |
| Protoss | with townhalls | MID | – | 167% (112–200) | 143% (122–171) | 128% (108–156) | 120% (95–144) | 102% (91–134) | 100% (90–116) |
| Protoss | with townhalls | LATE | – | – | – | – | 153% (130–162) | 149% (131–173) | 153% (138–177) |
| Protoss | army only | EARLY | 57% (40–84) | 49% (36–71) | 43% (29–61) | 35% (29–43) | 34% (30–50) | 32% (30–37) | 32% (30–35) |
| Protoss | army only | MID | – | 137% (86–161) | 112% (94–144) | 103% (82–131) | 96% (69–117) | 78% (63–109) | 72% (64–91) |
| Protoss | army only | LATE | – | – | – | – | 126% (100–136) | 123% (108–142) | 126% (113–150) |

