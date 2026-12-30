# Supply bands

Written by `benchmark-data/tools/supply_bands.py` (`ant SUPPLY_BANDS`) on 2026-12-30. Do not edit by hand.

- Players: [supply-blocks.csv](supply-blocks.csv), one `player` line per player-game of `LarvaSupplyBlockDumpCli`.
- Leagues: [MMR-Ranges](https://burnysc2.github.io/MMR-Ranges/) 1v1, season 69 (start 2026-11-10), as the larva and milestone bands. Pro: the elite corpus.
- Value: the pooled share of block-ending overlords (born inside a supply block or the opening block) whose egg started before the block. A league needs 20 games with at least one such overlord; walking down from pro, a league whose share is not lower than the next kept league is named in that league's tier. Higher is better.
- Band file used by the module: `LarvaSecondsLostExtMod/src/io/github/minetonight/larvasecondslostextmod/larva-supply-bands.properties`.

## All

| league | games | games rated | preventive overlords | blocks / game | blocked / game (median) |
|---|---:|---:|---:|---:|---:|
| silver | 123 | 102 | 27.8% (67/241) | 2.9 | 48 s |
| gold | 145 | 124 | 37.0% (108/292) | 3.2 | 53 s |
| plat | 211 | 182 | 40.4% (183/453) | 3.4 | 50 s |
| dia | 241 | 204 | 49.0% (246/502) | 3.1 | 42 s |
| masters | 450 | 422 | 58.1% (812/1398) | 4.5 | 56 s |
| GM | 474 | 456 | 60.4% (942/1560) | 4.8 | 57 s |
| pro | 276 | 272 | 79.3% (805/1015) | 4.4 | 43 s |

Tier starts: silver 20.9%, gold 31.9%, plat 38.2%, dia 43.8%, masters 51.0%, GM 59.4%, pro 72.5%.

## ZvP

| league | games | games rated | preventive overlords | blocks / game | blocked / game (median) |
|---|---:|---:|---:|---:|---:|
| silver | 46 | 40 | 23.0% (20/87) | 2.8 | 53 s |
| gold | 46 | 42 | 44.9% (44/98) | 3.8 | 56 s |
| plat | 65 | 58 | 37.1% (56/151) | 3.5 | 52 s |
| dia | 62 | 55 | 51.7% (75/145) | 3.1 | 43 s |
| masters | 33 | 31 | 66.0% (64/97) | 4.0 | 50 s |
| GM | 22 | 20 | 73.0% (46/63) | 3.4 | 46 s |
| pro | 110 | 109 | 80.0% (324/405) | 4.6 | 42 s |

Tier starts: silver 13.2%, gold/plat 27.7%, masters 49.9%, GM 68.9%, pro 77.9%. Dropped: dia, 17 games with a block-ending overlord (fewer than 20); gold, its share 41.4% is not lower than plat 35.0%, named in that tier.

## ZvT

| league | games | games rated | preventive overlords | blocks / game | blocked / game (median) |
|---|---:|---:|---:|---:|---:|
| silver | 38 | 35 | 29.4% (30/102) | 3.4 | 56 s |
| gold | 44 | 35 | 36.6% (30/82) | 2.9 | 45 s |
| plat | 66 | 58 | 38.4% (63/164) | 3.8 | 53 s |
| dia | 75 | 69 | 46.5% (86/185) | 3.6 | 51 s |
| masters | 395 | 375 | 58.5% (724/1238) | 4.6 | 57 s |
| GM | 430 | 416 | 59.6% (862/1447) | 5.0 | 59 s |
| pro | 104 | 101 | 76.0% (297/391) | 4.6 | 49 s |

Tier starts: silver 18.7%, gold/plat 30.8%, dia 41.3%, masters 51.1%, GM 56.8%, pro 65.2%. Dropped: gold, its share 40.3% is not lower than plat 36.8%, named in that tier.

## ZvZ

| league | games | games rated | preventive overlords | blocks / game | blocked / game (median) |
|---|---:|---:|---:|---:|---:|
| silver | 39 | 27 | 32.7% (17/52) | 2.4 | 44 s |
| gold | 55 | 47 | 30.4% (34/112) | 3.0 | 45 s |
| plat | 80 | 66 | 46.4% (64/138) | 3.0 | 43 s |
| dia | 104 | 80 | 49.4% (85/172) | 2.8 | 36 s |
| masters | 22 | 16 | 38.1% (24/63) | 3.5 | 44 s |
| GM | 22 | 20 | 68.0% (34/50) | 2.6 | 21 s |
| pro | 62 | 62 | 84.0% (184/219) | 3.8 | 33 s |

Tier starts: gold 25.7%, plat/dia 36.4%, pro 62.6%. Dropped: GM, 18 games with a block-ending overlord (fewer than 20); masters, 15 games with a block-ending overlord (fewer than 20); plat, its share 46.9% is not lower than dia 41.8%, named in that tier; silver, 15 games with a block-ending overlord (fewer than 20).

## TvZ

| league | games | games rated | preventive depots and drops | blocks / game | blocked / game (median) |
|---|---:|---:|---:|---:|---:|
| silver | 37 | 27 | 23.3% (17/73) | 2.4 | 63 s |
| gold | 42 | 30 | 38.6% (27/70) | 2.1 | 48 s |
| plat | 58 | 47 | 50.0% (49/98) | 2.4 | 41 s |
| dia | 74 | 60 | 47.8% (77/161) | 2.5 | 28 s |
| masters | 306 | 292 | 70.9% (762/1075) | 3.6 | 42 s |
| GM | 545 | 519 | 73.9% (1325/1794) | 3.4 | 36 s |
| pro | 157 | 134 | 74.9% (289/386) | 2.9 | 22 s |

Tier starts: gold 32.3%, plat 42.2%, dia 49.3%, masters 57.8%, GM 66.0%, pro 71.5%. Dropped: silver, 14 games with a block-ending overlord (fewer than 20).

## PvZ

| league | games | games rated | preventive pylons | blocks / game | blocked / game (median) |
|---|---:|---:|---:|---:|---:|
| silver | 40 | 18 | 42.3% (11/26) | 0.9 | 8 s |
| gold | 46 | 32 | 48.7% (37/76) | 2.0 | 30 s |
| plat | 69 | 52 | 58.2% (46/79) | 1.6 | 15 s |
| dia | 51 | 37 | 71.2% (47/66) | 1.6 | 14 s |
| masters | 35 | 31 | 68.5% (50/73) | 2.6 | 25 s |
| GM | 23 | 20 | 72.7% (32/44) | 2.3 | 27 s |
| pro | 182 | 175 | 74.0% (341/461) | 2.8 | 26 s |

Tier starts: gold 44.0%, plat 52.9%, masters 63.5%, pro 70.7%. Dropped: GM, 19 games with a block-ending overlord (fewer than 20); dia, 14 games with a block-ending overlord (fewer than 20); silver, 9 games with a block-ending overlord (fewer than 20).

## TvT

| league | games | games rated | preventive depots and drops | blocks / game | blocked / game (median) |
|---|---:|---:|---:|---:|---:|
| silver | 41 | 23 | 48.1% (25/52) | 1.7 | 34 s |
| gold | 38 | 27 | 57.8% (37/64) | 1.8 | 23 s |
| plat | 30 | 20 | 30.2% (16/53) | 2.1 | 35 s |
| dia | 34 | 28 | 56.5% (39/69) | 2.6 | 34 s |
| masters | 695 | 582 | 68.7% (1076/1567) | 2.7 | 28 s |
| GM | 965 | 823 | 69.9% (1521/2175) | 2.6 | 29 s |
| pro | 124 | 112 | 76.1% (229/301) | 2.9 | 27 s |

Tier starts: silver 45.6%, gold 51.4%, masters 59.5%, GM 68.8%, pro 75.1% (rule: pass 0/4, rho +0.41 (53)). Dropped: dia, 17 games with a block-ending overlord (fewer than 20); plat, 13 games with a block-ending overlord (fewer than 20).

## TvP

| league | games | games rated | preventive depots and drops | blocks / game | blocked / game (median) |
|---|---:|---:|---:|---:|---:|
| silver | 70 | 51 | 40.8% (42/103) | 1.8 | 30 s |
| gold | 42 | 30 | 41.0% (32/78) | 2.5 | 55 s |
| plat | 54 | 44 | 49.1% (56/114) | 2.5 | 33 s |
| dia | 61 | 48 | 52.6% (60/114) | 2.2 | 37 s |
| masters | 333 | 298 | 77.9% (742/952) | 3.1 | 33 s |
| GM | 561 | 513 | 76.5% (1211/1583) | 3.0 | 32 s |
| pro | 233 | 217 | 79.8% (494/619) | 3.2 | 27 s |

Tier starts: silver/gold 33.7%, plat 43.0%, dia 53.6%, masters/GM 63.0%, pro 74.1% (rule: fail 2/6, rho +0.13 (112); not written). Dropped: masters, its share 70.9% is not lower than GM 66.5%, named in that tier; silver, its share 41.6% is not lower than gold 38.3%, named in that tier.

## PvT

| league | games | games rated | preventive pylons | blocks / game | blocked / game (median) |
|---|---:|---:|---:|---:|---:|
| silver | 60 | 30 | 69.2% (27/39) | 0.9 | 8 s |
| gold | 46 | 28 | 57.1% (28/49) | 1.4 | 16 s |
| plat | 60 | 42 | 54.3% (38/70) | 1.3 | 18 s |
| dia | 58 | 38 | 67.1% (47/70) | 1.5 | 14 s |
| masters | 447 | 329 | 64.1% (413/644) | 1.8 | 17 s |
| GM | 439 | 328 | 63.6% (436/686) | 1.9 | 21 s |
| pro | 233 | 187 | 78.4% (333/425) | 2.3 | 22 s |

Tier starts: silver/gold 52.2%, dia/masters/GM 57.1%, pro 69.0% (rule: fail 3/5, rho +0.03 (87); not written). Dropped: masters, its share 64.5% is not lower than GM 59.5%, named in that tier; dia, its share 67.7% is not lower than GM 59.5%, named in that tier; plat, 16 games with a block-ending overlord (fewer than 20); silver, its share 68.9% is not lower than gold 54.6%, named in that tier.

## PvP

| league | games | games rated | preventive pylons | blocks / game | blocked / game (median) |
|---|---:|---:|---:|---:|---:|
| silver | 43 | 16 | 30.8% (8/26) | 0.9 | 0 s |
| gold | 45 | 30 | 52.4% (22/42) | 1.3 | 16 s |
| plat | 68 | 42 | 56.7% (38/67) | 1.2 | 13 s |
| dia | 71 | 50 | 47.7% (42/88) | 1.5 | 19 s |
| masters | 28 | 20 | 75.0% (30/40) | 1.7 | 19 s |
| GM | 26 | 22 | 62.3% (43/69) | 2.9 | 30 s |
| pro | 262 | 245 | 74.9% (435/581) | 2.5 | 25 s |

Tier starts: gold 49.8%, plat 54.9%, dia 58.0%, GM 59.5%, pro 68.1% (rule: fail 0/4, rho -0.09 (78); not written). Dropped: masters, 17 games with a block-ending overlord (fewer than 20); silver, 10 games with a block-ending overlord (fewer than 20).

