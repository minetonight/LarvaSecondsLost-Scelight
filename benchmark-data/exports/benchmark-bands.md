# Benchmark bands

Written by `benchmark-data/tools/benchmark_bands.py` (`ant BENCHMARK_BANDS`) on 2026-12-30. Do not edit by hand.

- Rates per replay and phase: [phase-rates.csv](phase-rates.csv) (primary Zerg player; per game clock minute, 1344 loops, as in `LarvaPhaseStats` since 2026-11-26).
- Leagues: [MMR-Ranges](https://burnysc2.github.io/MMR-Ranges/) 1v1, season 69 (start 2026-11-10, site updated 2026-11-26 03:43, snapshot `benchmark-data/mmr-ranges/mmr-ranges-1v1.json`). The replays come from many seasons; one season's limits are used for all of them.
- Method: median per league; a tier starts halfway between its median and the median of the league below; the lowest tier half a step below its own median (the maintainer's spreadsheet, sheet "may 2026 v2.1"). A league needs 20 replays in the phase, and medians must improve with skill, else the league is dropped for that phase.
- Band file used by the module: `LarvaSecondsLostExtMod/src/io/github/minetonight/larvasecondslostextmod/larva-benchmark-bands.properties`.

## Leagues

| league | label | MMR Europe | MMR Americas | MMR Korea | replays |
|---|---|---|---|---|---:|
| Bronze | bronze | < 1800 | < 1680 | < 2000 | 0 |
| Silver | silver | 1800-2440 | 1680-2320 | 2000-2680 | 109 |
| Gold | gold | 2440-2840 | 2320-2720 | 2680-3080 | 126 |
| Platinum | plat | 2840-3280 | 2720-3120 | 3080-3600 | 184 |
| Diamond | dia | 3280-4280 | 3120-4240 | 3600-4760 | 199 |
| Master | masters | 4280-5005 | 4240-4954 | 4760-5577 | 441 |
| GrandMaster | GM | 5005+ | 4954+ | 5577+ | 465 |
| pro | pro | elite corpus (tournaments) | | | 254 |

## spawnedLarvaPerHatchPerMinute (higher is better)

Median (replays) per league:

| phase | bronze | silver | gold | plat | dia | masters | GM | pro |
|---|---:|---:|---:|---:|---:|---:|---:|---:|
| EARLY | - | 6.0700 (75) | 6.7200 (126) | 6.6482 (116) | 7.0748 (92) | 7.2201 (87) | 7.4364 (83) | 7.6327 (225) |
| MID | - | 5.4503 (56) | 5.9357 (103) | 6.4509 (87) | 7.8621 (74) | 8.0310 (78) | 8.6097 (74) | 9.1222 (215) |
| LATE | - | 3.9750 (23) | 4.5430 (24) | 4.7623 (38) | 6.1561 (28) | 7.2621 (52) | 7.3725 (58) | 8.2354 (153) |

Tier starts:

- EARLY: silver 5.7809, plat 6.3591, dia 6.8615, masters 7.1475, GM 7.3283, pro 7.5345. Dropped: gold, its median 6.7200 is not below the plat median 6.6482.
- MID: silver 5.2076, gold 5.6930, plat 6.1933, dia 7.1565, masters 7.9465, GM 8.3203, pro 8.8659.
- LATE: silver 3.6910, gold 4.2590, plat 4.6527, dia 5.4592, masters 6.7091, GM 7.3173, pro 7.8039.

## larvaMissedPerHatchPerMinute (lower is better)

Median (replays) per league:

| phase | bronze | silver | gold | plat | dia | masters | GM | pro |
|---|---:|---:|---:|---:|---:|---:|---:|---:|
| EARLY | - | 1.9581 (75) | 1.2060 (126) | 1.1002 (116) | 0.6777 (92) | 0.5665 (87) | 0.3172 (83) | 0.1630 (225) |
| MID | - | 2.9937 (56) | 2.6974 (103) | 2.6202 (87) | 1.7583 (74) | 1.6414 (78) | 1.3270 (74) | 0.7470 (215) |
| LATE | - | 3.6195 (23) | 3.0229 (24) | 3.2016 (38) | 2.9303 (28) | 1.8578 (52) | 1.9420 (58) | 1.4361 (153) |

Tier starts:

- EARLY: silver 2.3342, gold 1.5820, plat 1.1531, dia 0.8889, masters 0.6221, GM 0.4418, pro 0.2401.
- MID: silver 3.1419, gold 2.8456, plat 2.6588, dia 2.1893, masters 1.6998, GM 1.4842, pro 1.0370.
- LATE: silver 3.8284, plat 3.4105, dia 3.0659, GM 2.4361, pro 1.6890. Dropped: masters, its median 1.8578 is not above the GM median 1.9420; gold, its median 3.0229 is not above the plat median 3.2016.

## spendingGapLoops (lower is better)

Median (replays) per league:

| phase | bronze | silver | gold | plat | dia | masters | GM | pro |
|---|---:|---:|---:|---:|---:|---:|---:|---:|
| EARLY | - | 374.3750 (74) | 316.4444 (126) | 292.1429 (116) | 246.3529 (92) | 235.2400 (87) | 203.0769 (83) | 176.6667 (225) |
| MID | - | 487.6667 (55) | 436.4167 (102) | 371.6818 (87) | 257.1250 (73) | 247.5952 (78) | 200.1818 (74) | 166.2500 (214) |
| LATE | - | 699.7778 (23) | 433.4000 (24) | 409.0000 (34) | 313.4615 (27) | 284.2308 (52) | 239.3433 (57) | 178.4545 (153) |

Tier starts:

- EARLY: silver 403.3403, gold 345.4097, plat 304.2937, dia 269.2479, masters 240.7965, GM 219.1585, pro 189.8718.
- MID: silver 513.2917, gold 462.0417, plat 404.0492, dia 314.4034, masters 252.3601, GM 223.8885, pro 183.2159.
- LATE: silver 832.9667, gold 566.5889, plat 421.2000, dia 361.2308, masters 298.8462, GM 261.7870, pro 208.8989.
