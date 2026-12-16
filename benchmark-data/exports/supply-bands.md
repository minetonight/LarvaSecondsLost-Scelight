# Supply bands

Written by `benchmark-data/tools/supply_bands.py` (`ant SUPPLY_BANDS`) on 2026-12-15. Do not edit by hand.

- Players: [supply-blocks.csv](supply-blocks.csv), one `player` line per player-game of `LarvaSupplyBlockDumpCli`.
- Leagues: [MMR-Ranges](https://burnysc2.github.io/MMR-Ranges/) 1v1, season 69 (start 2026-11-10), as the larva and milestone bands. Pro: the elite corpus.
- Value: the pooled share of block-ending overlords (born inside a supply block or the opening block) whose egg started before the block. A league needs 20 games with at least one such overlord; walking down from pro, a league whose share is not lower than the next kept league is named in that league's tier. Higher is better.
- Band file used by the module: `LarvaSecondsLostExtMod/src/hu/aleks/larvasecondslostextmod/larva-supply-bands.properties`.

## All

| league | games | games rated | preventive overlords | blocks / game | blocked / game (median) |
|---|---:|---:|---:|---:|---:|
| silver | 119 | 93 | 27.9% (61/219) | 2.8 | 46 s |
| gold | 103 | 83 | 39.0% (69/177) | 3.0 | 46 s |
| plat | 178 | 133 | 41.6% (147/353) | 2.9 | 48 s |
| dia | 290 | 231 | 53.4% (319/597) | 2.9 | 36 s |
| masters | 214 | 183 | 60.5% (302/499) | 3.3 | 40 s |
| GM | 286 | 251 | 64.8% (497/767) | 3.6 | 41 s |
| pro | 423 | 408 | 84.2% (1191/1415) | 3.9 | 36 s |

Tier starts: silver 22.3%, gold 33.4%, plat 40.3%, dia 47.5%, masters 57.0%, GM 62.7%, pro 74.5%.

## ZvP

| league | games | games rated | preventive overlords | blocks / game | blocked / game (median) |
|---|---:|---:|---:|---:|---:|
| silver | 48 | 38 | 30.1% (22/73) | 2.4 | 38 s |
| gold | 36 | 32 | 44.7% (34/76) | 4.0 | 54 s |
| plat | 58 | 50 | 41.0% (55/134) | 3.3 | 52 s |
| dia | 85 | 71 | 55.4% (102/184) | 2.9 | 39 s |
| masters | 82 | 71 | 64.5% (131/203) | 3.3 | 39 s |
| GM | 89 | 81 | 59.4% (148/249) | 3.7 | 45 s |
| pro | 147 | 144 | 84.9% (412/485) | 4.1 | 34 s |

Tier starts: silver 24.7%, gold/plat 35.6%, dia 48.2%, masters/GM 57.4%, pro 72.2%. Dropped: masters, its share 64.5% is not lower than GM 59.4%, named in that tier; gold, its share 44.7% is not lower than plat 41.0%, named in that tier.

## ZvT

| league | games | games rated | preventive overlords | blocks / game | blocked / game (median) |
|---|---:|---:|---:|---:|---:|
| silver | 45 | 36 | 27.9% (29/104) | 3.1 | 52 s |
| gold | 31 | 26 | 37.5% (18/48) | 2.5 | 36 s |
| plat | 61 | 51 | 37.0% (57/154) | 3.7 | 57 s |
| dia | 93 | 83 | 53.4% (125/234) | 3.6 | 45 s |
| masters | 69 | 66 | 63.1% (118/187) | 4.0 | 49 s |
| GM | 99 | 92 | 66.2% (198/299) | 4.1 | 43 s |
| pro | 146 | 139 | 83.9% (432/515) | 4.3 | 43 s |

Tier starts: silver 23.3%, gold/plat 32.4%, dia 45.2%, masters 58.3%, GM 64.7%, pro 75.1%. Dropped: gold, its share 37.5% is not lower than plat 37.0%, named in that tier.

## ZvZ

| league | games | games rated | preventive overlords | blocks / game | blocked / game (median) |
|---|---:|---:|---:|---:|---:|
| silver | 54 | 37 | 31.0% (26/84) | 2.5 | 38 s |
| gold | 56 | 36 | 35.4% (28/79) | 2.4 | 38 s |
| plat | 153 | 81 | 44.9% (70/156) | 1.8 | 19 s |
| dia | 215 | 146 | 51.5% (172/334) | 2.4 | 27 s |
| masters | 118 | 85 | 48.2% (95/197) | 2.5 | 33 s |
| GM | 181 | 148 | 70.1% (276/394) | 3.1 | 35 s |
| pro | 130 | 125 | 83.6% (347/415) | 3.3 | 31 s |

Tier starts: silver 28.7%, gold 33.2%, plat 40.2%, dia/masters 46.5%, GM 59.1%, pro 76.8%. Dropped: dia, its share 51.5% is not lower than masters 48.2%, named in that tier.

## TvZ

| league | games | games rated | preventive depots and drops | blocks / game | blocked / game (median) |
|---|---:|---:|---:|---:|---:|
| silver | 38 | 32 | 22.5% (23/102) | 3.0 | 83 s |
| gold | 30 | 20 | 37.0% (17/46) | 2.1 | 34 s |
| plat | 50 | 39 | 46.4% (39/84) | 2.2 | 41 s |
| dia | 82 | 67 | 48.2% (80/166) | 2.5 | 35 s |
| masters | 83 | 73 | 66.7% (138/207) | 2.8 | 27 s |
| GM | 82 | 73 | 65.0% (139/214) | 2.9 | 26 s |
| pro | 149 | 134 | 77.6% (318/410) | 3.1 | 25 s |

Tier starts: silver 15.3%, gold 29.8%, plat 41.7%, dia 47.3%, masters/GM 56.6%, pro 71.3%. Dropped: masters, its share 66.7% is not lower than GM 65.0%, named in that tier.

## PvZ

| league | games | games rated | preventive pylons | blocks / game | blocked / game (median) |
|---|---:|---:|---:|---:|---:|
| bronze | 1 | 1 | 0.0% (0/1) | 1.0 | 26 s |
| silver | 31 | 13 | 25.0% (4/16) | 0.8 | 5 s |
| gold | 42 | 30 | 49.2% (31/63) | 1.9 | 29 s |
| plat | 55 | 42 | 61.0% (36/59) | 1.6 | 11 s |
| dia | 72 | 50 | 72.7% (64/88) | 1.5 | 14 s |
| masters | 83 | 66 | 66.9% (99/148) | 2.1 | 21 s |
| GM | 77 | 70 | 75.7% (112/148) | 2.3 | 23 s |
| pro | 149 | 143 | 70.5% (322/457) | 3.3 | 29 s |

Tier starts: gold 43.3%, plat 55.1%, dia/masters 64.0%, GM/pro 68.7%. Dropped: GM, its share 75.7% is not lower than pro 70.5%, named in that tier; dia, its share 72.7% is not lower than masters 66.9%, named in that tier; silver, 13 games with a block-ending overlord (fewer than 20); bronze, 1 games with a block-ending overlord (fewer than 20).

