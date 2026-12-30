# Epic 27 S04: first bands from the clean corpus (2026-12-30)

Written for the maintainer. Corpus index of 2026-12-30: 10,514 replays read, 6 unreadable (games with observers). Failing cells kept with their weights (OQ-11 revised 2026-12-30): ZvP, ZvZ, TvZ and PvZ silver (too few silver 3), TvT plat (effective size 18.9), PvP pro (all Europe), TvZ pro (one player 18 %). Released band files untouched; the new ones are in this branch's `src/`.

Scripts: `benchmark-data/tools/s04/` (compare.py, s04.py, tiers.py).

## Inside-league tiers: tier 3 median minus tier 1 median, in league steps

```
tier 3 minus tier 1 median, in league steps (+ = tier 1 better for lower-is-better keys); (games t3/t1)
larvaMissedPerHatchPerMinute.EARLY Silv +0.4 (8/79)  Gold +1.2 (57/50)  Plat +1.2 (66/71)  Diam +1.5 (175/28)  Mast +0.9 (22/315)
spendingGapLoops.EARLY           Silv +1.5 (8/78)  Gold +0.8 (57/50)  Plat +0.0 (66/71)  Diam +1.5 (175/28)  Mast -0.1 (22/315)
larvaMissedPerHatchPerMinute.MID Gold +1.8 (46/41)  Plat -0.3 (52/50)  Diam +1.8 (122/26)  Mast +1.9 (19/296)
spendingGapLoops.MID             Gold +0.7 (45/41)  Plat -0.2 (52/50)  Diam +2.3 (120/25)  Mast +0.4 (19/294)
larvaMissedPerHatchPerMinute.LATE Gold +1.3 (9/10)  Plat -1.3 (19/16)  Diam +1.6 (31/10)  Mast +2.0 (10/237)
spendingGapLoops.LATE            Gold +1.4 (9/10)  Plat +0.4 (16/14)  Diam +2.1 (30/9)  Mast +0.3 (9/236)
DRONES_44                        Gold +1.4 (37/33)  Plat +2.9 (45/38)  Diam +0.2 (102/23)  Mast +1.0 (18/290)
QUEENS_4                         Gold +2.0 (38/37)  Plat -1.2 (49/42)  Diam +1.9 (101/19)  Mast -0.2 (16/287)
SUPPLY_100                       Gold +1.3 (35/30)  Plat +1.9 (41/38)  Diam +2.2 (90/19)  Mast +0.3 (15/277)
DRONES_55                        Gold +1.7 (22/19)  Plat +0.0 (30/23)  Diam -0.6 (59/21)  Mast +1.7 (15/274)
DRONES_44                        Silv -0.9 (18/66)  Gold +2.1 (41/74)  Plat -1.7 (57/83)  Diam +2.1 (145/49)  Mast +0.4 (31/1287)
SUPPLY_100                       Silv -1.2 (14/62)  Gold +2.4 (41/60)  Plat +0.0 (56/73)  Diam +1.2 (133/39)  Mast -0.6 (25/1128)
DRONES_55                        Silv -4.5 (10/39)  Gold +3.0 (30/49)  Plat -1.5 (43/60)  Diam +3.0 (106/31)  Mast -0.9 (22/1107)
```

## Released bands against the first Epic 27 bands

| file | keys released | keys new | added | removed | changed | unchanged | tier labels released → new |
|---|---:|---:|---:|---:|---:|---:|---|
| larva-benchmark-bands | 9 | 9 | 0 | 0 | 9 | 0 | 60 → 60 |
| larva-milestone-bands | 51 | 48 | 3 | 6 | 45 | 0 | 217 → 153 |
| larva-supply-bands | 7 | 7 | 0 | 0 | 7 | 0 | 39 → 36 |
| larva-production-bands | 61 | 55 | 8 | 14 | 47 | 0 | 319 → 256 |
| larva-sq-bands | 24 | 20 | 1 | 5 | 19 | 0 | 147 → 126 |


## larva-benchmark-bands

Keys: 9 released, 9 new; 0 added, 0 removed, 9 changed, 0 unchanged. Tier labels: 60 → 60.

Changed:

- `gap.EARLY`
  - released: silver 340.6, gold 328, plat 305.7, dia 277.8, masters 253.1, GM 230.1, pro 203.6
  - new: silver 403.3, gold 345.4, plat 304.3, dia 269.2, masters 240.8, GM 219.2, pro 189.9
- `gap.LATE`
  - released: silver 851, plat 580.8, dia 404.6, masters 337.9, GM 277.2, pro 216.9
  - new: silver 833, gold 566.6, plat 421.2, dia 361.2, masters 298.8, GM 261.8, pro 208.9
- `gap.MID`
  - released: silver 484.8, gold 456, plat 420.7, dia 365.3, masters 293.4, GM 230.3, pro 185.4
  - new: silver 513.3, gold 462, plat 404, dia 314.4, masters 252.4, GM 223.9, pro 183.2
- `missed.EARLY`
  - released: silver 1.559, gold 1.506, plat 1.186, dia 0.8434, masters 0.6505, GM 0.4422, pro 0.2709
  - new: silver 2.334, gold 1.582, plat 1.153, dia 0.8889, masters 0.6221, GM 0.4418, pro 0.2401
- `missed.LATE`
  - released: silver 4.519, gold 4.099, plat 3.601, dia 3.143, masters 2.623, GM 2.167, pro 1.793
  - new: silver 3.828, plat 3.41, dia 3.066, GM 2.436, pro 1.689
- `missed.MID`
  - released: silver 3.452, gold 3.255, plat 2.912, dia 2.566, masters 2.168, GM 1.638, pro 1.056
  - new: silver 3.142, gold 2.846, plat 2.659, dia 2.189, masters 1.7, GM 1.484, pro 1.037
- `spawned.EARLY`
  - released: silver 6.384, gold 6.586, plat 6.815, dia 6.968, masters 7.053, GM 7.163, pro 7.365
  - new: silver 5.781, plat 6.359, dia 6.862, masters 7.147, GM 7.328, pro 7.535
- `spawned.LATE`
  - released: gold 4.458, plat 4.573, dia 5.274, masters 6.206, GM 6.877, pro 7.706
  - new: silver 3.691, gold 4.259, plat 4.653, dia 5.459, masters 6.709, GM 7.317, pro 7.804
- `spawned.MID`
  - released: gold 5.414, plat 6.075, dia 6.726, masters 7.488, GM 8.165, pro 8.843
  - new: silver 5.208, gold 5.693, plat 6.193, dia 7.157, masters 7.947, GM 8.32, pro 8.866

## larva-milestone-bands

Keys: 51 released, 48 new; 3 added, 6 removed, 45 changed, 0 unchanged. Tier labels: 217 → 153.

Added:

- `DRONES_55.TVP` = plat 11:22, pro 9:06
- `SUPPLY_100.TVT` = GM/pro 7:30
- `SUPPLY_150.PVT` = masters 10:14, GM 10:00, pro 9:46

Removed:

- `DRONES_44.TVP` (was gold 7:44, plat/dia 6:47, GM/pro 6:01)
- `DRONES_80.TVZ` (was pro 9:39)
- `SUPPLY_100.PVT` (was gold 8:38, plat/dia 8:02, GM 7:37, pro 7:19)
- `SUPPLY_100.TVP` (was gold 7:59, plat/dia 7:51, GM 7:28, pro 7:01)
- `SUPPLY_200.PVZ` (was pro 13:49)
- `SUPPLY_200.ZVZ` (was pro 9:31)

Changed:

- `DRONES_44.ALL`
  - released: silver 7:26, gold 6:51, plat 6:15, dia 5:39, masters 5:11, GM 4:53, pro 4:42
  - new: silver 8:13, gold 6:47, plat 6:01, dia/masters 5:32, GM 5:00, pro 4:42
- `DRONES_44.PVZ`
  - released: gold 6:58, plat 6:08, dia 5:29, masters 5:09, GM/pro 4:55
  - new: gold 6:47, plat 6:04, masters 5:36, pro 5:07
- `DRONES_44.TVT`
  - released: silver/gold 8:59, plat 8:09, dia 7:30, masters 6:56, GM 6:24, pro 6:08
  - new: masters 6:44, GM 6:22, pro 6:04
- `DRONES_44.TVZ`
  - released: silver 7:09, gold/plat 6:54, dia 6:26, masters 5:54, GM 5:36, pro 5:21
  - new: plat 7:16, dia 6:19, masters 5:46, GM 5:32, pro 5:18
- `DRONES_44.ZVP`
  - released: silver 8:02, gold 7:19, plat 6:24, dia 5:32, masters 5:07, GM 4:53, pro 4:42
  - new: silver 8:24, gold 7:05, plat 5:50, masters 5:07, pro 4:46
- `DRONES_44.ZVT`
  - released: silver 6:49, gold/plat 6:10, dia 5:29, masters 5:04, GM 4:49, pro 4:35
  - new: gold/plat 6:44, dia 5:39, masters/GM 4:56, pro 4:39
- `DRONES_44.ZVZ`
  - released: silver/gold 7:19, plat 6:44, dia 6:19, masters 5:54, GM 5:21, pro 5:00
  - new: gold 7:12, pro 5:39
- `DRONES_55.ALL`
  - released: silver/gold/plat 9:26, dia 7:43, masters 6:31, GM 6:01, pro 5:36
  - new: silver 9:14, gold/plat 8:24, dia 7:26, masters 6:36, GM 6:04, pro 5:39
- `DRONES_55.PVT`
  - released: plat 8:58, dia 8:11, GM 7:25, pro 6:40
  - new: gold 10:00, masters/GM 8:06, pro 6:51
- `DRONES_55.PVZ`
  - released: dia 6:58, masters 6:36, GM 6:11, pro 5:54
  - new: gold 9:31, plat 8:06, masters 6:58, pro 6:11
- `DRONES_55.TVT`
  - released: dia 10:20, GM/pro 8:36
  - new: GM/pro 7:37
- `DRONES_55.TVZ`
  - released: plat 9:28, dia 8:24, masters 7:26, GM 6:51, pro 6:29
  - new: plat 9:49, dia 8:16, masters 7:26, GM/pro 6:54
- `DRONES_55.ZVP`
  - released: gold 9:22, dia 7:32, masters 6:22, GM 5:54, pro 5:30
  - new: gold 10:21, masters 7:30, pro 5:43
- `DRONES_55.ZVT`
  - released: silver/plat 10:14, dia 8:06, masters 6:33, GM 5:54, pro 5:32
  - new: plat 9:14, dia 7:41, masters 6:29, GM 5:57, pro 5:36
- `DRONES_55.ZVZ`
  - released: dia/masters 7:50, GM 6:49, pro 6:04
  - new: pro 6:19
- `DRONES_66.ALL`
  - released: silver/gold 11:01, plat 10:54, dia 9:31, masters 7:44, GM 7:01, pro 6:33
  - new: silver/gold 11:29, plat 10:25, dia 8:52, masters 7:41, GM 7:09, pro 6:36
- `DRONES_66.PVZ`
  - released: dia 8:24, masters 7:48, GM/pro 7:09
  - new: masters 8:49, pro 7:23
- `DRONES_66.TVZ`
  - released: dia 9:21, masters 8:45, GM 8:13, pro 7:37
  - new: pro 7:30
- `DRONES_66.ZVP`
  - released: dia 8:22, masters 7:28, GM 6:51, pro 6:29
  - new: pro 6:19
- `DRONES_66.ZVT`
  - released: plat 13:38, dia 10:11, masters 7:59, GM 7:16, pro 6:40
  - new: plat 11:26, dia 9:17, masters 7:41, GM 7:01, pro 6:36
- `DRONES_66.ZVZ`
  - released: GM/pro 6:47
  - new: pro 6:54
- `DRONES_80.ALL`
  - released: dia 10:09, masters 9:37, GM 8:58, pro 8:16
  - new: masters 9:17, GM 9:03, pro 8:27
- `DRONES_80.PVZ`
  - released: pro 9:21
  - new: pro 10:07
- `DRONES_80.ZVP`
  - released: masters 9:01, GM 8:43, pro 8:15
  - new: pro 8:13
- `DRONES_80.ZVT`
  - released: masters 9:49, GM 8:52, pro 8:15
  - new: masters 9:06, GM 8:59, pro 8:24
- `QUEENS_4.ZVP`
  - released: silver 7:16, gold 6:01, plat/dia 5:08, masters 4:37, GM 4:13, pro 3:57
  - new: silver 7:35, gold 6:20, plat 5:30, masters 4:52, pro 4:14
- `QUEENS_4.ZVT`
  - released: silver 5:58, gold 5:36, plat 5:12, dia 4:43, masters 4:19, GM 4:04, pro 3:54
  - new: gold 5:36, plat 5:15, dia 4:48, masters/GM 4:20, pro 4:05
- `QUEENS_6.ZVP`
  - released: gold 9:29, dia 7:46, masters 6:14, GM 5:29, pro 5:03
  - new: gold 10:22, pro 7:24
- `QUEENS_6.ZVT`
  - released: silver 11:46, plat 8:41, dia 6:20, masters 5:16, GM 4:57, pro 4:46
  - new: plat 7:27, dia 6:41, masters/GM 5:48, pro 5:05
- `SUPPLY_100.ALL`
  - released: silver/gold 8:45, plat 8:38, dia 8:02, masters 7:16, GM 6:54, pro 6:29
  - new: silver 8:38, gold/plat 8:16, dia 7:41, masters 7:05, GM 6:47, pro 6:26
- `SUPPLY_100.PVZ`
  - released: gold 9:35, plat/dia 8:24, masters 7:30, GM 7:07, pro 6:54
  - new: gold 8:56, plat 8:27, masters 7:51, pro 7:12
- `SUPPLY_100.TVZ`
  - released: silver 10:18, gold 9:14, plat 8:34, dia 8:02, masters 7:26, GM 7:09, pro 6:51
  - new: plat 8:41, dia 7:59, masters 7:19, GM 6:58, pro 6:47
- `SUPPLY_100.ZVP`
  - released: gold 9:06, plat/dia 8:02, masters 7:16, GM 6:51, pro 6:29
  - new: silver 8:02, gold 7:55, plat 7:48, masters 7:26, pro 6:44
- `SUPPLY_100.ZVT`
  - released: silver 9:26, plat 9:15, dia 8:24, masters 7:19, GM 6:54, pro 6:29
  - new: gold/plat 9:46, dia 8:06, masters 7:05, GM 6:51, pro 6:29
- `SUPPLY_100.ZVZ`
  - released: silver/plat 8:24, dia/masters 7:48, GM 7:16, pro 6:35
  - new: gold 8:41, pro 7:01
- `SUPPLY_150.ALL`
  - released: silver 12:09, gold/plat 11:54, dia 10:43, masters 9:21, GM 8:50, pro 8:15
  - new: silver 13:45, gold 11:58, plat 10:57, dia 10:00, masters/GM 8:56, pro 8:24
- `SUPPLY_150.PVZ`
  - released: masters 10:02, GM 9:37, pro 9:21
  - new: pro 9:31
- `SUPPLY_150.TVZ`
  - released: plat 12:09, dia 10:43, masters 9:53, GM 9:35, pro 8:56
  - new: plat 12:55, dia 10:54, pro 9:14
- `SUPPLY_150.ZVP`
  - released: gold 11:54, dia 10:00, masters/GM 8:56, pro 8:20
  - new: gold 11:58, masters 9:56, pro 8:24
- `SUPPLY_150.ZVT`
  - released: silver/plat 13:31, dia 11:15, masters 9:39, GM 8:56, pro 8:20
  - new: dia 9:56, masters/GM 9:06, pro 8:24
- `SUPPLY_150.ZVZ`
  - released: dia 10:04, masters 9:28, GM 8:45, pro 8:06
  - new: pro 8:06
- `SUPPLY_200.ALL`
  - released: dia 13:40, masters 12:39, GM 11:49, pro 10:45
  - new: GM 11:19, pro 10:36
- `SUPPLY_200.TVZ`
  - released: pro 12:01
  - new: pro 11:26
- `SUPPLY_200.ZVP`
  - released: GM 11:22, pro 10:32
  - new: pro 10:29
- `SUPPLY_200.ZVT`
  - released: GM 13:02, pro 11:01
  - new: masters 15:43, GM 13:06, pro 11:01

## larva-supply-bands

Keys: 7 released, 7 new; 0 added, 0 removed, 7 changed, 0 unchanged. Tier labels: 39 → 36.

Changed:

- `PREVENTIVE_DEPOTS.TVT`
  - released: silver 308, gold/plat 309, dia 387, GM 604, pro 750
  - new: silver 456, gold 514, masters 595, GM 688, pro 751
- `PREVENTIVE_DEPOTS.TVZ`
  - released: silver 153, gold 298, plat 417, dia 473, masters/GM 566, pro 713
  - new: gold 323, plat 422, dia 493, masters 578, GM 660, pro 715
- `PREVENTIVE_OVERLORDS.ALL`
  - released: silver 223, gold 334, plat 403, dia 475, masters 570, GM 627, pro 745
  - new: silver 209, gold 319, plat 382, dia 438, masters 510, GM 594, pro 725
- `PREVENTIVE_OVERLORDS.ZVP`
  - released: silver 247, gold/plat 356, dia 482, masters/GM 574, pro 722
  - new: silver 132, gold/plat 277, masters 499, GM 689, pro 779
- `PREVENTIVE_OVERLORDS.ZVT`
  - released: silver 233, gold/plat 324, dia 452, masters 583, GM 647, pro 751
  - new: silver 187, gold/plat 308, dia 413, masters 511, GM 568, pro 652
- `PREVENTIVE_OVERLORDS.ZVZ`
  - released: silver 287, gold 332, plat 402, dia/masters 465, GM 591, pro 768
  - new: gold 257, plat/dia 364, pro 626
- `PREVENTIVE_PYLONS.PVZ`
  - released: gold 433, plat 551, dia/masters 640, GM/pro 687
  - new: gold 440, plat 529, masters 635, pro 707

## larva-production-bands

Keys: 61 released, 55 new; 8 added, 14 removed, 47 changed, 0 unchanged. Tier labels: 319 → 256.

Added:

- `armyprod.PVP.GAME` = silver 273, gold 356, plat 421, dia 459, masters/GM 488, pro 542
- `capacitydist.TVT.EARLY` = silver 483, gold 319, dia 236, masters 148, GM 58, pro 46
- `capacitydist.TVT.MID` = masters 140, GM/pro 130
- `capacitytarget.TVT.EARLY` = 691
- `capacitytarget.TVT.MID` = 925
- `mulewait.TVP.MID` = silver 978.8, plat 928.2, dia 820.4, masters 636, GM 518.4, pro 438.5
- `mulewait.TVT.MID` = masters 863.7, GM/pro 529.2
- `workerprod.PVT.EARLY` = silver 538, gold/plat 623, dia 694, masters/GM 802, pro 904

Removed:

- `army8.PVP.GAME` (was silver 22, gold 30, dia 37.5, pro 41.5)
- `armygap.TVZ.LATE` (was dia 422.8, masters 373.7, GM 339.8, pro 318.5)
- `armyprod.PVT.EARLY` (was silver 401, gold 427, plat 444, dia 450, masters 467, GM 504, pro 534)
- `armyprod.PVZ.LATE` (was masters/GM 472, pro 508)
- `capacitydist.TVP.EARLY` (was silver 444, gold/plat/dia 263, masters 115, GM 54, pro 45)
- `capacitydist.TVP.MID` (was gold 364, plat 258, dia 187, GM/pro 134)
- `capacitytarget.TVP.EARLY` (was 650)
- `capacitytarget.TVP.MID` (was 1066)
- `chronowait.PVZ.LATE` (was masters 1463, GM 1336, pro 1239)
- `mulewait.TVZ.LATE` (was dia 1168, masters 1074, GM 873.4, pro 715.3)
- `reactor.TVP.MID` (was gold 359, plat 388, dia 417, GM/pro 501)
- `reactor.TVT.EARLY` (was silver 419, gold/plat 443, dia 456, masters 558, GM 664, pro 712)
- `third.PVT.GAME` (was silver 9518, gold 9333, plat 9220, dia 9000, GM 7636, pro 6199)
- `workerprod.PVT.MID` (was silver 247, gold 259, plat 275, dia 310, masters/GM 381, pro 492)

Changed:

- `army8.PVZ.GAME`
  - released: silver 14.5, gold 28.5, plat 36.2, dia 39, masters 42.8, GM 46.5, pro 49.8
  - new: gold/plat 34.5, masters 39.5, pro 45.5
- `army8.TVP.GAME`
  - released: silver 23.8, gold/plat 38.2, dia 47.8, GM 55.5, pro 63
  - new: silver/gold 29, plat 39, dia 46, masters/GM 51, pro 59.5
- `army8.TVZ.GAME`
  - released: silver 24.8, gold 33.2, plat 38, dia 42.2, masters 46.5, GM 51.5, pro 61.5
  - new: gold 33.5, plat 38.5, dia 43, masters 51, GM/pro 60.5
- `armygap.TVP.EARLY`
  - released: silver 428.7, gold 312.9, plat 251.1, dia 240.1, masters 191, GM 134.5, pro 115.8
  - new: silver 380.7, gold 326.5, plat 284.4, dia 257.9, masters 197.8, GM 140.8, pro 124.9
- `armygap.TVP.GAME`
  - released: silver 429.1, gold 374.9, plat 347.3, dia 321.3, masters 279.5, GM/pro 240.7
  - new: silver 405.6, gold 398.4, plat 376.7, dia 334.8, masters 287.4, GM/pro 237.8
- `armygap.TVP.MID`
  - released: gold 432.9, plat 392.5, dia 353.2, GM 289.5, pro 239.1
  - new: silver/gold 479.2, plat 408.7, dia 356.8, masters 313.9, GM 265.9, pro 240.5
- `armygap.TVT.EARLY`
  - released: silver 352.1, gold 341.7, plat 318.1, dia 289.6, masters 220.5, GM 155.3, pro 138.4
  - new: silver 425, gold 334, dia 258.2, masters 204.9, GM 165.5, pro 135.2
- `armygap.TVT.GAME`
  - released: silver 420, gold 405.9, plat 380.1, dia 353.1, masters 294.1, GM 226.1, pro 208.3
  - new: silver/gold 434.2, dia 368.8, masters 293, GM/pro 234.6
- `armygap.TVT.MID`
  - released: silver 467.5, gold 459.7, plat 437.6, dia 402, masters 340.6, GM 271.8, pro 234
  - new: masters 295.1, GM 264.9, pro 234
- `armygap.TVZ.EARLY`
  - released: silver 451.5, gold/plat 342.6, dia 235.5, masters 177.7, GM 147.7, pro 109.8
  - new: silver 377.5, gold 361.4, plat 317.4, dia 230.8, masters 165.2, GM 141.4, pro 118.9
- `armygap.TVZ.GAME`
  - released: silver 506.9, gold 420.3, plat 375.2, dia 350.2, masters 316.3, GM 266.7, pro 227.8
  - new: silver 462.6, gold 440, plat 398.6, dia/masters 341.6, GM/pro 276.6
- `armygap.TVZ.MID`
  - released: silver 508.8, gold 444.8, plat 387.3, dia 352.6, masters 334.2, GM 280.4, pro 214.2
  - new: gold 510.4, plat 423.6, dia 343.9, masters 290.7, GM 246.6, pro 209.9
- `armyprod.PVP.EARLY`
  - released: silver 363, gold 384, plat/dia 430, pro 511
  - new: silver 272, gold 373, plat 426, dia 459, masters 498, GM 515, pro 540
- `armyprod.PVZ.EARLY`
  - released: silver 324, gold 384, plat 422, dia 434, masters 458, GM 484, pro 523
  - new: silver 292, gold/plat 379, dia 466, masters 513, GM 533, pro 558
- `armyprod.PVZ.GAME`
  - released: silver 343, gold 365, plat 400, dia 438, masters 463, GM 489, pro 520
  - new: silver 301, gold 358, plat 400, dia 445, masters 484, GM 506, pro 535
- `capacitydist.PVZ.EARLY`
  - released: silver 294, gold 234, plat 167, dia 106, masters 75, GM 54, pro 33
  - new: silver 389, gold 235, plat 137, dia 104, masters 84, GM 66, pro 41
- `capacitydist.PVZ.MID`
  - released: gold 791, plat 552, dia 354, masters 265, GM 214, pro 146
  - new: gold 576, plat 408, masters 270, pro 172
- `capacitydist.TVZ.EARLY`
  - released: silver 164, gold 140, plat 126, dia 96, masters 64, GM 57, pro 52
  - new: silver/gold 391, plat 239, dia 124, masters 76, GM 58, pro 46
- `capacitydist.TVZ.MID`
  - released: silver 482, gold 455, plat 433, dia 339, masters 199, GM 137, pro 110
  - new: gold 484, plat 384, dia 295, masters 244, GM 181, pro 95
- `capacitytarget.PVZ.EARLY`
  - released: 635
  - new: 643
- `capacitytarget.PVZ.MID`
  - released: 1002
  - new: 1027
- `capacitytarget.TVZ.EARLY`
  - released: 666
  - new: 642
- `capacitytarget.TVZ.MID`
  - released: 910
  - new: 902
- `chronowait.PVZ.EARLY`
  - released: silver 1184, gold 1061, plat/dia 925.9, masters 740.6, GM 621, pro 593.7
  - new: silver 1388, gold 1172, plat/dia 959.6, masters 770.6, GM/pro 658.1
- `chronowait.PVZ.MID`
  - released: gold 1674, plat 1663, dia 1472, masters 1097, GM/pro 772.2
  - new: gold 1703, plat 1672, masters 1405, pro 946.3
- `mulewait.TVP.EARLY`
  - released: silver 751.8, gold 509.5, plat 330.2, dia 265.2, masters 178.2, GM/pro 85.3
  - new: silver 554.8, gold 465.5, plat 370.9, dia 312, masters 203.4, GM 89, pro 74.2
- `mulewait.TVT.EARLY`
  - released: silver/gold 434.5, plat 387.5, dia 298.8, masters 173.5, GM 109.5, pro 96.2
  - new: silver 933, gold 580.1, dia 357.4, masters 245.4, GM 141.5, pro 92.2
- `mulewait.TVZ.EARLY`
  - released: silver 447.4, gold/plat 382.6, dia 257, masters 136.3, GM 101.1, pro 76.9
  - new: gold 517.9, plat 389.7, dia 243.2, masters 140.8, GM 103.5, pro 73
- `mulewait.TVZ.MID`
  - released: silver/gold 1027, plat 897.4, dia 753, masters 564, GM 425.9, pro 361.3
  - new: gold 1077, plat 957.2, dia 787.3, masters 610.8, GM 525.5, pro 455.6
- `reactor.TVP.EARLY`
  - released: silver 394, gold/plat 472, dia 531, GM 667, pro 785
  - new: silver 342, gold 451, plat 513, dia 573, masters 648, GM 714, pro 790
- `reactor.TVT.MID`
  - released: silver/gold 340, plat 392, dia 439, masters 507, GM 588, pro 648
  - new: masters 598, GM 621, pro 653
- `reactor.TVZ.EARLY`
  - released: silver 260, gold 444, plat 538, dia 586, masters 658, GM/pro 729
  - new: gold 302, plat 456, dia/masters 610, GM/pro 723
- `reactor.TVZ.MID`
  - released: silver 279, gold 363, plat/dia/masters 427, GM 515, pro 606
  - new: gold 213, plat 367, dia/masters 465, GM/pro 551
- `third.PVZ.GAME`
  - released: gold 1.031e+04, plat 8510, dia 7296, masters 6538, GM 5987, pro 5541
  - new: gold 1.006e+04, plat 8432, masters 6785, pro 5568
- `third.TVZ.GAME`
  - released: silver 8386, gold/plat 8098, dia 7220, masters 6068, GM 5397, pro 4380
  - new: gold 9820, plat 8064, dia/masters 6088, GM/pro 4316
- `workerprod.PVT.TO6MIN`
  - released: silver/gold 499, plat 638, dia 714, GM 759, pro 821
  - new: silver 569, gold 606, plat 636, dia 665, masters/GM 731, pro 805
- `workerprod.PVZ.EARLY`
  - released: silver 294, gold 498, plat 667, dia 774, masters 833, GM 873, pro 911
  - new: silver 304, gold 514, plat 677, dia/masters 788, GM 874, pro 918
- `workerprod.PVZ.MID`
  - released: gold 187, plat/dia 315, masters 409, GM 548, pro 677
  - new: gold 228, plat 331, masters 440, pro 592
- `workerprod.PVZ.TO6MIN`
  - released: silver 458, gold 539, plat 627, dia 691, masters 748, GM 816, pro 858
  - new: silver 521, gold 566, plat 637, masters 716, pro 814
- `workerprod.TVP.MID`
  - released: gold/plat 241, dia 351, GM 468, pro 559
  - new: silver 159, gold/plat 248, dia 337, masters 413, GM 467, pro 492
- `workerprod.TVP.TO6MIN`
  - released: silver 489, gold 625, plat 705, dia 724, GM 804, pro 888
  - new: silver 509, gold 600, plat 674, dia 717, masters/GM 795, pro 882
- `workerprod.TVT.EARLY`
  - released: silver 633, gold 635, plat 661, dia 692, masters 788, GM 890, pro 912
  - new: silver 398, gold 540, dia 641, masters 773, GM 887, pro 912
- `workerprod.TVT.MID`
  - released: silver 174, gold 248, plat 298, dia 338, masters 489, GM/pro 653
  - new: masters 554, GM/pro 647
- `workerprod.TVT.TO6MIN`
  - released: silver/gold 618, plat 659, dia 684, masters 777, GM 882, pro 901
  - new: silver 473, gold 577, dia 652, masters 776, GM 889, pro 902
- `workerprod.TVZ.EARLY`
  - released: silver 622, gold 659, plat 686, dia 761, masters 854, GM 901, pro 932
  - new: silver 541, gold 577, plat 641, dia/masters 771, GM 892, pro 930
- `workerprod.TVZ.MID`
  - released: silver 228, gold 263, plat 311, dia 358, masters/GM 460, pro 651
  - new: gold 143, plat 277, dia/masters/GM 403, pro 582
- `workerprod.TVZ.TO6MIN`
  - released: silver 631, gold/plat 675, dia 725, masters 797, GM 856, pro 891
  - new: silver/gold 544, plat 638, dia 750, masters 820, GM 857, pro 890

## larva-sq-bands

Keys: 24 released, 20 new; 1 added, 5 removed, 19 changed, 0 unchanged. Tier labels: 147 → 126.

Added:

- `sqgas.PVZ` = silver 46, gold 52, plat 59, masters 65.5, GM 71, pro 76

Removed:

- `sqgas.PVP` (was silver 51, gold 61, plat/dia 69.5, pro 78.5)
- `sqgas.TVZ` (was silver/gold 47.8, plat 52.2, dia 55.2, masters 61, GM 71.2, pro 78.2)
- `sqgas.ZVT` (was silver 37, gold 49, plat 56.2, dia/masters 60.2, GM 69, pro 76)
- `sqminerals.PVP` (was silver/gold 90, plat 95, dia 99.5, pro 107)
- `sqminerals.ZVZ` (was silver/gold 90.2, plat 93.8, dia 99.8, masters 106.5, GM 112, pro 123)

Changed:

- `sq.PVT`
  - released: silver/gold 82.8, plat 92.2, dia 100, masters 107.5, GM 114, pro 121.8
  - new: silver 85, gold 87, plat 88.5, dia 96, masters 106, GM 112, pro 119.5
- `sq.PVZ`
  - released: silver 77, gold 81, plat 89.5, dia 98, masters 106.5, GM 117, pro 126
  - new: silver 73.5, gold 80.5, plat 90, dia 102.5, masters 112.5, GM 121, pro 127
- `sq.TVP`
  - released: silver 64.5, gold 81.5, plat 93, dia 97, masters 106, GM 118, pro 126.5
  - new: silver 78, gold 82, plat 87.5, dia 95, masters 109.5, GM 121, pro 126
- `sq.TVT`
  - released: silver 78, gold 81, plat 84.8, dia 92, masters 104.8, GM 116.8, pro 123
  - new: silver 69.5, gold 78.5, dia 89.5, masters 102.5, GM 113, pro 122
- `sq.TVZ`
  - released: silver 75.8, gold 78.2, plat 85.2, dia 97, masters 106.5, GM 116.2, pro 132.2
  - new: silver 71, gold 77, plat 86.5, dia 99, masters 111, GM 121, pro 132.5
- `sq.ZVP`
  - released: silver 68.8, gold 84.2, plat 94.5, dia 101.5, masters 110.2, GM 119.2, pro 133.8
  - new: silver 69.5, gold 84.5, plat 96.5, dia 107, masters 114.5, GM 124.5, pro 140
- `sq.ZVT`
  - released: silver 68.2, gold/plat 84.8, dia 99, masters 109.5, GM 119, pro 133.5
  - new: silver 61.5, gold/plat 82.5, dia 102.5, masters 115.5, GM 123.5, pro 136
- `sq.ZVZ`
  - released: silver/gold 82.5, plat 89.5, dia 96, masters 101.5, GM 108.5, pro 122
  - new: silver 76.5, gold 79.5, plat 86, dia 97, masters 105.5, GM 109, pro 123
- `sqgas.PVT`
  - released: silver 40, gold 52, plat/dia 61.5, masters 67.8, GM 74.8, pro 80
  - new: silver 50.5, gold/plat 51.5, dia 59, masters/GM 68.5, pro 76
- `sqgas.TVP`
  - released: silver 59.8, gold/plat 62.2, dia 66.2, masters 73.5, GM 81.5, pro 86.2
  - new: silver/gold 57.5, plat 60.5, dia 65.5, masters 71.5, GM 78.5, pro 85.5
- `sqgas.TVT`
  - released: silver 42.8, gold 53.2, plat 62, dia 68, masters 73.5, GM 80.2, pro 84.8
  - new: silver/gold 48, dia 66, masters 76.5, GM 80, pro 83
- `sqgas.ZVP`
  - released: silver 50.8, gold 56.2, plat/dia/masters 64.5, GM 75.5, pro 82.8
  - new: silver 54.5, gold 57.5, plat/dia 64.5, masters 74, GM 79.5, pro 84.5
- `sqminerals.PVT`
  - released: silver/gold 86.8, plat 98.2, dia 104.5, masters 108.2, GM 115.8, pro 123.2
  - new: silver 89, gold/plat 91, dia 98.5, masters 109.5, GM 116, pro 122
- `sqminerals.PVZ`
  - released: silver/gold 78.2, plat 92.8, dia 101.2, masters 107.8, GM 116.5, pro 123
  - new: silver/gold 84.5, plat 93.5, dia/masters 104.5, GM 115.5, pro 123
- `sqminerals.TVP`
  - released: silver 72.5, gold 85.5, plat 97.5, dia 103.8, masters 110.2, GM 119.5, pro 127.5
  - new: silver 77.5, gold 84.5, plat 94.5, dia 104.5, masters 112.5, GM 120, pro 127
- `sqminerals.TVT`
  - released: silver/gold 75.2, plat 86.8, dia 95.8, masters 105.2, GM 116.2, pro 124.2
  - new: silver 81, gold 85, dia 91, masters 103, GM 114, pro 122
- `sqminerals.TVZ`
  - released: silver 78.2, gold 81.8, plat 89.5, dia 101.5, masters 108.5, GM 117.2, pro 132
  - new: silver 78.5, gold 81.5, plat 89.5, dia 102, masters 111.5, GM 121, pro 132.5
- `sqminerals.ZVP`
  - released: silver 82, gold 88, plat 95, dia 102.5, masters/GM 110, pro 126
  - new: silver 68, gold 84, plat 96.5, dia 106, masters 113, GM 119.5, pro 133
- `sqminerals.ZVT`
  - released: silver 60.2, gold/plat 80.8, dia 98, masters 109, GM 118, pro 130.5
  - new: silver 60, gold/plat 80, dia 100, masters 114, GM 120, pro 131


## Epic 27 S04: how sure are the new league medians

Bootstrap: 300 rounds, players resampled inside each matchup and league. "range in tiers": width of the 95% range of the league median divided by the key's mean league step, (weakest league median - pro median) / steps (under 0.5 = stable). "IQR in tiers": the middle half of the league's games in the same unit. rho MMR: Spearman of value and MMR inside the league.

## Overview over all keys

| league | keys | median players | median ess | median range in tiers | keys stable (<0.5) | median IQR in tiers | median rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|
| silver | 52 | 15 | 13 | 7.30 | 0% | 6.9 | +0.02 |
| gold | 54 | 18 | 21 | 4.29 | 0% | 5.5 | -0.14 |
| plat | 56 | 20 | 23 | 3.72 | 0% | 5.4 | -0.08 |
| dia | 58 | 21 | 16 | 3.16 | 0% | 3.5 | -0.26 |
| masters | 57 | 32 | 23 | 1.64 | 0% | 2.6 | -0.05 |
| GM | 58 | 35 | 22 | 1.43 | 1% | 2.3 | - |
| pro | 67 | 9 | 75 | 0.72 | 37% | 1.7 | - |

## Larva and spending gap (Zerg, all matchups pooled, each matchup equal)

### missed.EARLY

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 123 | 64 | 75 | 1.96 | 1.63–2.07 | 1.47 | 4.0 | 100% | 47% | -0.14 |
| gold | 145 | 81 | 126 | 1.21 | 0.95–1.49 | 1.83 | 4.5 | 100% | 51% | -0.14 |
| plat | 211 | 96 | 117 | 1.10 | 0.91–1.32 | 1.34 | 3.6 | 100% | 46% | -0.11 |
| dia | 241 | 92 | 93 | 0.68 | 0.49–0.98 | 1.64 | 2.8 | 100% | 50% | -0.30 |
| masters | 450 | 187 | 88 | 0.57 | 0.33–0.72 | 1.31 | 2.3 | 100% | 47% | -0.17 |
| GM | 474 | 138 | 83 | 0.32 | 0.19–0.43 | 0.79 | 1.7 | 100% | 46% | - |
| pro | 276 | 4 | 225 | 0.16 | 0.16–0.17 | 0.05 | 1.1 | 100% | 57% | - |

### missed.MID

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 90 | 47 | 56 | 2.99 | 2.81–3.43 | 1.67 | 3.9 | 68% | 49% | +0.03 |
| gold | 120 | 68 | 103 | 2.70 | 2.47–3.10 | 1.69 | 4.2 | 84% | 53% | -0.15 |
| plat | 157 | 69 | 88 | 2.62 | 2.26–2.91 | 1.74 | 3.8 | 80% | 46% | +0.01 |
| dia | 181 | 70 | 75 | 1.76 | 1.64–2.09 | 1.21 | 2.6 | 86% | 48% | -0.47 |
| masters | 414 | 170 | 78 | 1.64 | 1.44–2.03 | 1.56 | 3.2 | 85% | 48% | -0.12 |
| GM | 452 | 129 | 74 | 1.33 | 1.18–1.42 | 0.63 | 2.2 | 86% | 45% | - |
| pro | 265 | 4 | 215 | 0.75 | 0.70–0.86 | 0.43 | 1.7 | 96% | 57% | - |

### missed.LATE

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 29 | 15 | 23 | 3.62 | 2.78–4.73 | 5.37 | 5.5 | 17% | 59% | -0.38 |
| gold | 32 | 21 | 25 | 3.02 | 2.67–3.70 | 2.83 | 4.8 | 26% | 61% | -0.05 |
| plat | 51 | 31 | 39 | 3.20 | 2.47–3.98 | 4.16 | 6.3 | 36% | 53% | -0.16 |
| dia | 54 | 27 | 28 | 2.93 | 2.01–3.30 | 3.54 | 6.1 | 38% | 67% | -0.34 |
| masters | 314 | 135 | 52 | 1.86 | 1.61–2.61 | 2.73 | 4.4 | 44% | 54% | -0.08 |
| GM | 378 | 114 | 58 | 1.94 | 1.52–2.24 | 2.00 | 4.4 | 57% | 41% | - |
| pro | 181 | 4 | 154 | 1.44 | 1.11–1.64 | 1.43 | 3.5 | 57% | 55% | - |

### spawned.EARLY

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 123 | 64 | 75 | 6.07 | 5.66–6.20 | 2.06 | 4.1 | 100% | 47% | +0.23 |
| gold | 145 | 81 | 126 | 6.72 | 6.57–6.85 | 1.07 | 4.7 | 100% | 51% | +0.12 |
| plat | 211 | 96 | 117 | 6.65 | 6.50–6.80 | 1.15 | 3.7 | 100% | 46% | +0.18 |
| dia | 241 | 92 | 93 | 7.07 | 7.01–7.18 | 0.64 | 2.2 | 100% | 50% | +0.24 |
| masters | 450 | 187 | 88 | 7.22 | 7.01–7.34 | 1.27 | 2.9 | 100% | 47% | +0.06 |
| GM | 474 | 138 | 83 | 7.44 | 7.32–7.56 | 0.93 | 1.9 | 100% | 46% | - |
| pro | 276 | 4 | 225 | 7.63 | 7.57–7.68 | 0.45 | 2.2 | 100% | 57% | - |

### spawned.MID

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 90 | 47 | 56 | 5.45 | 4.83–5.79 | 1.57 | 3.0 | 68% | 49% | +0.39 |
| gold | 120 | 68 | 103 | 5.94 | 5.58–6.26 | 1.10 | 3.2 | 84% | 53% | +0.05 |
| plat | 157 | 69 | 88 | 6.45 | 6.25–6.83 | 0.95 | 2.5 | 80% | 46% | +0.20 |
| dia | 181 | 70 | 75 | 7.86 | 7.39–8.03 | 1.05 | 2.8 | 86% | 48% | +0.34 |
| masters | 414 | 170 | 78 | 8.03 | 7.66–8.25 | 0.97 | 2.4 | 85% | 48% | +0.19 |
| GM | 452 | 129 | 74 | 8.61 | 8.40–8.83 | 0.70 | 1.8 | 86% | 45% | - |
| pro | 265 | 4 | 215 | 9.12 | 9.00–9.22 | 0.35 | 1.8 | 96% | 57% | - |

### spawned.LATE

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 29 | 15 | 23 | 3.98 | 3.16–4.20 | 1.47 | 1.8 | 17% | 59% | +0.30 |
| gold | 32 | 21 | 25 | 4.54 | 4.15–5.72 | 2.21 | 2.9 | 26% | 61% | -0.26 |
| plat | 51 | 31 | 39 | 4.76 | 4.22–5.20 | 1.38 | 3.0 | 36% | 53% | +0.27 |
| dia | 54 | 27 | 28 | 6.16 | 5.42–7.09 | 2.35 | 3.1 | 38% | 67% | +0.39 |
| masters | 314 | 135 | 52 | 7.26 | 6.46–7.72 | 1.77 | 3.2 | 44% | 54% | +0.11 |
| GM | 378 | 114 | 58 | 7.37 | 7.05–7.65 | 0.84 | 2.5 | 57% | 41% | - |
| pro | 181 | 4 | 154 | 8.24 | 7.91–8.49 | 0.82 | 2.6 | 57% | 55% | - |

### gap.EARLY

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 122 | 63 | 74 | 374 | 336–396 | 1.80 | 4.4 | 99% | 47% | -0.15 |
| gold | 145 | 81 | 126 | 316 | 295–336 | 1.23 | 3.4 | 100% | 51% | -0.18 |
| plat | 211 | 96 | 117 | 292 | 285–305 | 0.60 | 2.6 | 100% | 46% | -0.15 |
| dia | 241 | 92 | 93 | 246 | 230–266 | 1.09 | 2.2 | 100% | 50% | -0.38 |
| masters | 450 | 187 | 88 | 235 | 227–246 | 0.57 | 1.6 | 100% | 47% | -0.13 |
| GM | 474 | 138 | 83 | 203 | 192–211 | 0.59 | 1.8 | 100% | 46% | - |
| pro | 276 | 4 | 225 | 177 | 173–180 | 0.21 | 1.0 | 100% | 57% | - |

### gap.MID

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 89 | 46 | 56 | 488 | 453–552 | 1.83 | 5.9 | 67% | 49% | -0.27 |
| gold | 119 | 68 | 102 | 436 | 404–457 | 0.98 | 3.4 | 83% | 53% | -0.04 |
| plat | 156 | 69 | 88 | 372 | 334–397 | 1.18 | 2.8 | 80% | 46% | -0.09 |
| dia | 178 | 69 | 74 | 257 | 236–314 | 1.46 | 2.4 | 85% | 48% | -0.34 |
| masters | 412 | 169 | 78 | 248 | 232–261 | 0.54 | 1.2 | 85% | 48% | -0.19 |
| GM | 451 | 129 | 74 | 200 | 192–216 | 0.46 | 1.2 | 86% | 45% | - |
| pro | 264 | 4 | 214 | 166 | 164–170 | 0.11 | 0.5 | 95% | 57% | - |

### gap.LATE

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 29 | 15 | 23 | 700 | 634–779 | 1.67 | 4.6 | 17% | 59% | -0.18 |
| gold | 32 | 21 | 25 | 433 | 326–633 | 3.54 | 5.3 | 26% | 61% | +0.21 |
| plat | 45 | 26 | 34 | 409 | 380–469 | 1.02 | 2.7 | 32% | 53% | -0.18 |
| dia | 52 | 27 | 27 | 313 | 265–408 | 1.64 | 2.1 | 37% | 69% | -0.48 |
| masters | 312 | 134 | 52 | 284 | 256–306 | 0.58 | 1.2 | 43% | 56% | -0.06 |
| GM | 377 | 113 | 57 | 239 | 223–267 | 0.51 | 1.1 | 56% | 42% | - |
| pro | 181 | 4 | 154 | 178 | 168–183 | 0.18 | 0.5 | 57% | 55% | - |

## Milestones (per matchup; times are game clock, reach = share of the league's games that got there)

### DRONES_44.ZVP

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 27 | 17 | 24 | 7:44 | 7:01–9:24 | 4.44 | 6.7 | 54% | 43% | -0.19 |
| gold | 38 | 24 | 35 | 6:26 | 5:21–7:30 | 4.00 | 5.3 | 84% | 59% | +0.01 |
| plat | 47 | 20 | 26 | 5:14 | 5:00–5:57 | 1.78 | 2.0 | 72% | 57% | +0.03 |
| dia | 47 | 13 | 16 | 4:53 | 4:31–5:29 | 1.78 | 1.8 | 85% | 49% | -0.29 |
| masters | 26 | 17 | 22 | 5:00 | 4:39–5:14 | 1.11 | 1.1 | 76% | 54% | -0.45 |
| GM | 19 | 16 | 19 | 4:53 | 4:39–5:21 | 1.33 | 1.3 | 86% | 37% | - |
| pro | 106 | 4 | 95 | 4:31 | 4:31–4:39 | 0.22 | 0.2 | 96% | 67% | - |

### DRONES_44.ZVT

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 25 | 15 | 14 | 7:23 | 5:36–10:14 | 9.75 | 8.0 | 67% | 46% | -0.09 |
| gold | 32 | 21 | 24 | 5:43 | 5:29–6:26 | 2.00 | 2.2 | 75% | 53% | -0.40 |
| plat | 57 | 25 | 37 | 6:11 | 5:21–7:30 | 4.50 | 5.8 | 90% | 34% | -0.27 |
| dia | 66 | 31 | 38 | 5:07 | 4:53–5:29 | 1.25 | 2.2 | 91% | 52% | -0.26 |
| masters | 360 | 146 | 48 | 4:46 | 4:39–5:14 | 1.25 | 1.8 | 91% | 41% | -0.20 |
| GM | 407 | 110 | 72 | 4:46 | 4:31–4:46 | 0.50 | 0.8 | 93% | 45% | - |
| pro | 97 | 4 | 81 | 4:31 | 4:24–4:39 | 0.50 | 0.8 | 92% | 46% | - |

### DRONES_44.ZVZ

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 21 | 17 | 12 | 7:23 | 4:46–11:11 | 15.43 | 12.9 | 51% | 61% | -0.09 |
| gold | 31 | 23 | 29 | 6:26 | 5:57–7:30 | 3.71 | 6.3 | 58% | 61% | -0.30 |
| plat | 20 | 16 | 11 | 7:51 | 5:50–11:33 | 13.71 | 13.7 | 30% | 29% | -0.13 |
| dia | 40 | 27 | 17 | 6:11 | 5:36–6:47 | 2.86 | 3.4 | 57% | 49% | -0.13 |
| masters | 14 | 13 | 13 | 5:29 | 5:00–6:40 | 4.00 | 3.7 | 62% | 53% | -0.16 |
| GM | 15 | 14 | 14 | 5:50 | 5:00–6:26 | 3.43 | 3.4 | 67% | 55% | - |
| pro | 51 | 4 | 45 | 4:53 | 4:39–5:00 | 0.86 | 2.9 | 83% | 57% | - |

### QUEENS_4.ZVP

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 29 | 18 | 26 | 6:58 | 4:44–7:45 | 6.20 | 6.2 | 59% | 51% | +0.09 |
| gold | 41 | 24 | 37 | 5:42 | 5:09–7:53 | 5.59 | 6.7 | 87% | 58% | -0.20 |
| plat | 52 | 20 | 26 | 5:18 | 4:56–6:40 | 3.54 | 6.6 | 75% | 58% | -0.03 |
| dia | 51 | 13 | 17 | 4:58 | 4:18–6:17 | 4.06 | 4.1 | 87% | 48% | -0.08 |
| masters | 29 | 18 | 26 | 4:26 | 4:16–4:47 | 1.04 | 2.0 | 83% | 62% | -0.13 |
| GM | 19 | 16 | 19 | 4:10 | 4:01–4:39 | 1.30 | 1.6 | 86% | 37% | - |
| pro | 110 | 4 | 98 | 4:02 | 3:57–4:08 | 0.39 | 0.7 | 100% | 67% | - |

### QUEENS_4.ZVT

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 28 | 18 | 16 | 6:16 | 5:32–8:56 | 9.03 | 9.0 | 72% | 48% | -0.08 |
| gold | 38 | 24 | 32 | 5:26 | 5:02–6:06 | 2.83 | 5.3 | 83% | 42% | -0.27 |
| plat | 61 | 25 | 38 | 5:05 | 4:37–6:59 | 6.30 | 10.0 | 91% | 35% | -0.31 |
| dia | 70 | 31 | 40 | 4:30 | 4:17–4:59 | 1.86 | 4.3 | 92% | 54% | -0.01 |
| masters | 360 | 148 | 49 | 4:10 | 3:59–4:23 | 1.07 | 2.2 | 92% | 41% | +0.02 |
| GM | 400 | 110 | 71 | 4:09 | 4:00–4:30 | 1.29 | 2.3 | 92% | 45% | - |
| pro | 99 | 4 | 83 | 4:00 | 3:59–4:06 | 0.32 | 0.9 | 96% | 45% | - |

### QUEENS_4.ZVZ

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 25 | 20 | 18 | 7:05 | 5:30–9:06 | 63.27 | 63.3 | 51% | 41% | -0.19 |
| gold | 27 | 19 | 25 | 6:08 | 4:49–7:13 | 42.09 | 53.1 | 51% | 46% | -0.02 |
| plat | 33 | 22 | 19 | 5:44 | 4:11–6:40 | 43.72 | 54.1 | 44% | 32% | +0.35 |
| dia | 28 | 23 | 12 | 5:20 | 4:26–7:19 | 50.58 | 50.0 | 43% | 46% | -0.32 |
| masters | 9 | 8 | 9 | 7:14 | 3:47–8:02 | 74.40 | 67.5 | 38% | 45% | +0.57 |
| GM | 6 | 6 | 6 | 5:38 | 3:06–7:21 | 74.40 | 74.1 | 26% | 44% | - |
| pro | 38 | 4 | 33 | 6:45 | 6:19–7:21 | 18.09 | 50.8 | 63% | 63% | - |

### SUPPLY_100.ZVP

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 24 | 15 | 22 | 7:59 | 7:30–9:03 | 5.57 | 5.6 | 50% | 62% | -0.07 |
| gold | 38 | 25 | 35 | 7:51 | 7:30–8:41 | 4.29 | 8.1 | 84% | 64% | -0.06 |
| plat | 40 | 18 | 23 | 7:44 | 7:16–8:13 | 3.43 | 6.4 | 66% | 66% | +0.13 |
| dia | 37 | 11 | 13 | 6:47 | 6:26–8:27 | 7.29 | 5.6 | 67% | 61% | -0.46 |
| masters | 27 | 17 | 24 | 7:09 | 6:33–7:37 | 3.86 | 4.3 | 76% | 61% | -0.41 |
| GM | 18 | 16 | 18 | 6:33 | 6:15–7:16 | 3.64 | 3.9 | 82% | 39% | - |
| pro | 106 | 4 | 95 | 6:19 | 6:11–6:26 | 0.86 | 1.7 | 96% | 67% | - |

### SUPPLY_100.ZVT

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 24 | 15 | 13 | 9:17 | 7:23–10:00 | 5.08 | 4.4 | 56% | 61% | +0.31 |
| gold | 29 | 20 | 22 | 8:34 | 7:30–9:31 | 3.92 | 5.5 | 68% | 59% | +0.14 |
| plat | 52 | 25 | 34 | 8:56 | 7:59–9:24 | 2.77 | 3.0 | 83% | 37% | -0.14 |
| dia | 59 | 28 | 33 | 7:16 | 6:47–7:44 | 1.85 | 2.8 | 83% | 52% | -0.36 |
| masters | 342 | 142 | 45 | 6:54 | 6:40–7:09 | 0.92 | 1.6 | 88% | 42% | -0.14 |
| GM | 398 | 111 | 70 | 6:47 | 6:33–7:09 | 1.15 | 1.6 | 92% | 45% | - |
| pro | 93 | 4 | 78 | 6:11 | 6:04–6:11 | 0.23 | 1.2 | 87% | 49% | - |

### SUPPLY_100.ZVZ

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 15 | 12 | 8 | 8:13 | 7:37–10:43 | 9.18 | 8.8 | 39% | 72% | +0.03 |
| gold | 28 | 21 | 27 | 7:51 | 7:37–8:20 | 2.12 | 6.0 | 54% | 71% | -0.05 |
| plat | 26 | 20 | 14 | 8:13 | 7:09–13:27 | 18.71 | 18.7 | 47% | 42% | +0.00 |
| dia | 35 | 21 | 12 | 7:37 | 7:01–7:37 | 1.76 | 3.5 | 45% | 55% | +0.12 |
| masters | 11 | 10 | 10 | 6:47 | 5:57–7:30 | 4.59 | 2.8 | 50% | 57% | +0.48 |
| GM | 12 | 11 | 11 | 6:33 | 6:04–8:20 | 6.71 | 6.7 | 55% | 53% | - |
| pro | 55 | 4 | 48 | 6:11 | 6:04–6:15 | 0.53 | 2.8 | 89% | 62% | - |

### DRONES_55.ZVP

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 18 | 12 | 16 | 8:49 | 7:44–9:46 | 3.52 | 3.7 | 35% | 62% | -0.09 |
| gold | 25 | 18 | 23 | 8:56 | 6:26–10:21 | 6.83 | 8.3 | 57% | 61% | -0.09 |
| plat | 26 | 16 | 18 | 6:54 | 6:11–8:41 | 4.34 | 4.6 | 53% | 61% | -0.03 |
| dia | 32 | 11 | 13 | 5:50 | 5:21–7:44 | 4.14 | 3.1 | 71% | 57% | -0.53 |
| masters | 25 | 16 | 22 | 6:04 | 5:36–6:54 | 2.28 | 3.5 | 74% | 56% | -0.56 |
| GM | 19 | 16 | 19 | 5:43 | 5:14–6:04 | 1.45 | 1.9 | 86% | 37% | - |
| pro | 100 | 4 | 90 | 5:21 | 5:14–5:29 | 0.41 | 0.8 | 90% | 67% | - |

### DRONES_55.ZVT

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 22 | 12 | 12 | 8:34 | 6:54–12:51 | 11.11 | 11.1 | 46% | 55% | -0.02 |
| gold | 24 | 15 | 17 | 6:47 | 6:26–7:23 | 1.78 | 2.7 | 56% | 65% | -0.12 |
| plat | 45 | 23 | 32 | 8:27 | 7:44–9:31 | 3.33 | 6.4 | 80% | 37% | -0.13 |
| dia | 54 | 27 | 32 | 6:54 | 5:50–7:59 | 4.00 | 4.4 | 82% | 52% | -0.38 |
| masters | 339 | 142 | 45 | 6:04 | 5:50–6:19 | 0.89 | 1.6 | 88% | 42% | -0.17 |
| GM | 395 | 110 | 70 | 5:50 | 5:36–6:04 | 0.89 | 2.0 | 91% | 45% | - |
| pro | 92 | 4 | 76 | 5:21 | 5:14–5:29 | 0.44 | 0.9 | 87% | 48% | - |

### DRONES_55.ZVZ

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 11 | 10 | 11 | 9:17 | 8:41–12:01 | 6.72 | 6.7 | 16% | 52% | +0.15 |
| gold | 10 | 8 | 10 | 6:40 | 5:57–7:44 | 3.60 | 3.1 | 19% | 54% | -0.19 |
| plat | 9 | 8 | 5 | 9:53 | 7:30–13:13 | 11.52 | 11.5 | 18% | 18% | +0.29 |
| dia | 14 | 12 | 8 | 7:37 | 7:01–10:57 | 7.92 | 1.7 | 34% | 42% | +0.38 |
| masters | 9 | 8 | 8 | 7:23 | 6:54–7:51 | 1.92 | 1.9 | 42% | 59% | +0.16 |
| GM | 6 | 6 | 6 | 7:09 | 6:11–8:45 | 5.16 | 3.1 | 26% | 15% | - |
| pro | 38 | 4 | 33 | 6:19 | 5:57–6:40 | 1.44 | 3.4 | 62% | 59% | - |

### QUEENS_6.ZVP

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 17 | 14 | 16 | 9:24 | 8:06–12:21 | 7.30 | 7.3 | 38% | 43% | +0.06 |
| gold | 26 | 15 | 23 | 8:53 | 7:28–12:00 | 7.75 | 10.4 | 52% | 47% | -0.31 |
| plat | 24 | 11 | 13 | 8:37 | 8:24–10:09 | 3.00 | 2.6 | 38% | 57% | -0.26 |
| dia | 22 | 9 | 10 | 6:59 | 5:53–9:59 | 7.02 | 7.0 | 51% | 58% | -0.35 |
| masters | 16 | 13 | 15 | 7:03 | 5:24–8:46 | 5.78 | 4.3 | 43% | 58% | -0.16 |
| GM | 12 | 11 | 12 | 6:22 | 5:24–7:10 | 3.02 | 3.2 | 55% | 50% | - |
| pro | 99 | 4 | 88 | 5:54 | 5:32–6:39 | 1.92 | 2.4 | 92% | 69% | - |

### QUEENS_6.ZVT

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 21 | 13 | 12 | 8:56 | 6:39–13:56 | 10.72 | 10.5 | 52% | 41% | +0.11 |
| gold | 18 | 13 | 14 | 7:33 | 6:47–9:41 | 4.27 | 4.3 | 41% | 50% | -0.24 |
| plat | 48 | 20 | 30 | 7:04 | 5:24–9:28 | 5.99 | 8.9 | 74% | 36% | -0.17 |
| dia | 60 | 26 | 33 | 6:18 | 5:47–6:50 | 1.53 | 1.9 | 79% | 57% | +0.34 |
| masters | 288 | 132 | 39 | 5:14 | 4:50–6:20 | 2.21 | 4.7 | 68% | 35% | -0.17 |
| GM | 341 | 104 | 60 | 5:19 | 4:48–5:37 | 1.20 | 3.1 | 80% | 46% | - |
| pro | 92 | 4 | 77 | 4:52 | 4:43–4:57 | 0.35 | 1.6 | 89% | 45% | - |

### QUEENS_6.ZVZ

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 12 | 10 | 9 | 9:53 | 7:41–12:25 | 9.04 | 9.1 | 24% | 52% | +0.17 |
| gold | 13 | 11 | 12 | 7:49 | 7:25–9:04 | 3.17 | 3.2 | 27% | 58% | +0.11 |
| plat | 13 | 10 | 9 | 8:41 | 5:29–13:01 | 14.39 | 14.4 | 16% | 22% | +0.43 |
| dia | 5 | 5 | 2 | 7:09 | 6:07–10:42 | 8.76 | 0.0 | 7% | 13% | - |
| masters | 5 | 4 | 5 | 9:44 | 4:07–11:34 | 14.24 | 2.4 | 23% | 41% | - |
| GM | 1 | 1 | 1 | 5:55 | 5:55–5:55 | 0.00 | 0.0 | 4% | 100% | - |
| pro | 9 | 4 | 8 | 6:44 | 6:20–10:30 | 7.95 | 6.0 | 15% | 73% | - |

### DRONES_66.ZVP

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 13 | 8 | 12 | 9:46 | 9:17–10:29 | 2.07 | 2.3 | 25% | 72% | -0.20 |
| gold | 15 | 13 | 14 | 11:26 | 10:14–12:44 | 4.34 | 5.6 | 36% | 63% | -0.02 |
| plat | 19 | 14 | 15 | 9:03 | 8:13–11:04 | 4.97 | 5.4 | 46% | 60% | +0.16 |
| dia | 19 | 9 | 10 | 7:37 | 6:33–8:41 | 3.72 | 3.7 | 53% | 67% | -0.41 |
| masters | 19 | 12 | 17 | 8:13 | 6:19–10:43 | 7.66 | 8.1 | 52% | 66% | -0.53 |
| GM | 18 | 15 | 18 | 6:47 | 6:15–7:16 | 1.76 | 2.1 | 82% | 33% | - |
| pro | 86 | 4 | 78 | 6:19 | 6:19–6:26 | 0.21 | 1.7 | 76% | 64% | - |

### DRONES_66.ZVT

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 14 | 8 | 9 | 11:33 | 9:46–17:59 | 9.41 | 4.4 | 22% | 40% | +0.38 |
| gold | 12 | 9 | 8 | 10:57 | 7:44–11:19 | 4.09 | 4.1 | 32% | 52% | +0.06 |
| plat | 31 | 17 | 23 | 10:21 | 8:56–13:20 | 5.05 | 5.0 | 56% | 51% | -0.10 |
| dia | 35 | 20 | 23 | 8:13 | 7:37–8:41 | 1.23 | 1.8 | 53% | 59% | -0.57 |
| masters | 301 | 130 | 38 | 7:09 | 6:40–7:59 | 1.50 | 1.8 | 81% | 45% | -0.18 |
| GM | 363 | 106 | 63 | 6:54 | 6:26–7:23 | 1.09 | 1.9 | 86% | 46% | - |
| pro | 86 | 4 | 71 | 6:19 | 6:04–6:47 | 0.82 | 1.2 | 80% | 49% | - |

### DRONES_66.ZVZ

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 4 | 4 | 4 | 13:16 | 10:29–16:04 | 5.27 | 3.1 | 6% | 100% | - |
| gold | 6 | 4 | 6 | 10:07 | 8:34–10:29 | 1.79 | 1.8 | 11% | 72% | - |
| plat | 7 | 6 | 5 | 10:57 | 8:13–13:49 | 5.27 | 5.3 | 11% | 15% | - |
| dia | 3 | 3 | 2 | 9:03 | 7:37–10:21 | 2.58 | 1.3 | 11% | 96% | - |
| masters | 1 | 1 | 1 | 7:51 | 7:51–7:51 | 0.00 | 0.0 | 4% | 100% | - |
| GM | 2 | 2 | 2 | 7:44 | 5:57–9:31 | 3.36 | 3.4 | 8% | 50% | - |
| pro | 22 | 4 | 20 | 6:54 | 5:50–7:30 | 1.57 | 1.8 | 32% | 62% | - |

### SUPPLY_150.ZVP

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 14 | 9 | 13 | 11:40 | 10:43–14:31 | 6.00 | 5.6 | 28% | 72% | -0.22 |
| gold | 25 | 17 | 23 | 10:57 | 10:00–12:09 | 3.38 | 4.7 | 55% | 62% | +0.02 |
| plat | 22 | 16 | 17 | 9:46 | 9:10–10:43 | 2.44 | 2.6 | 52% | 61% | +0.05 |
| dia | 19 | 7 | 7 | 9:03 | 8:06–10:00 | 3.00 | 2.2 | 35% | 79% | -0.39 |
| masters | 22 | 13 | 20 | 8:56 | 8:27–10:00 | 2.44 | 2.4 | 59% | 66% | -0.32 |
| GM | 14 | 12 | 14 | 8:41 | 8:06–8:56 | 1.31 | 1.5 | 64% | 36% | - |
| pro | 84 | 4 | 75 | 7:51 | 7:44–8:06 | 0.56 | 1.7 | 76% | 70% | - |

### SUPPLY_150.ZVT

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 20 | 13 | 11 | 12:51 | 10:14–13:41 | 4.35 | 3.7 | 51% | 58% | -0.05 |
| gold | 17 | 11 | 13 | 11:04 | 10:14–13:34 | 4.20 | 4.2 | 37% | 73% | +0.15 |
| plat | 28 | 15 | 20 | 11:47 | 10:21–12:23 | 2.55 | 5.1 | 49% | 59% | -0.25 |
| dia | 38 | 19 | 23 | 9:31 | 9:03–10:07 | 1.35 | 2.1 | 59% | 67% | -0.37 |
| masters | 242 | 117 | 30 | 8:34 | 8:20–9:03 | 0.90 | 2.4 | 64% | 57% | -0.12 |
| GM | 322 | 102 | 58 | 8:41 | 8:20–9:10 | 1.05 | 2.5 | 73% | 53% | - |
| pro | 84 | 4 | 70 | 8:06 | 7:59–8:13 | 0.30 | 0.9 | 79% | 51% | - |

### SUPPLY_150.ZVZ

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 6 | 5 | 4 | 16:11 | 13:41–16:19 | 1.94 | 1.9 | 11% | 100% | - |
| gold | 11 | 9 | 11 | 11:19 | 9:31–13:27 | 2.91 | 2.9 | 22% | 66% | +0.67 |
| plat | 5 | 5 | 3 | 10:00 | 8:27–14:39 | 4.59 | 4.0 | 7% | 18% | - |
| dia | 17 | 12 | 6 | 8:41 | 8:41–10:29 | 1.32 | 0.8 | 27% | 56% | +0.02 |
| masters | 10 | 10 | 9 | 8:06 | 7:37–8:34 | 0.71 | 0.7 | 45% | 64% | +0.31 |
| GM | 4 | 4 | 4 | 7:44 | 7:23–8:13 | 0.62 | 0.4 | 15% | 50% | - |
| pro | 40 | 4 | 35 | 8:06 | 7:37–8:13 | 0.44 | 0.9 | 64% | 65% | - |

### SUPPLY_200.ZVP

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 8 | 7 | 8 | 16:04 | 14:53–21:47 | 7.40 | 1.7 | 17% | 66% | -0.52 |
| gold | 8 | 7 | 7 | 13:34 | 11:19–13:49 | 2.68 | 1.1 | 17% | 50% | +0.12 |
| plat | 6 | 6 | 5 | 13:13 | 11:33–14:10 | 2.81 | 2.8 | 16% | 45% | - |
| dia | 3 | 3 | 2 | 9:10 | 9:10–13:41 | 4.85 | 2.4 | 12% | 66% | - |
| masters | 4 | 3 | 3 | 15:00 | 11:26–27:44 | 17.49 | 14.9 | 12% | 81% | - |
| GM | 7 | 7 | 7 | 10:50 | 10:21–11:19 | 1.02 | 1.0 | 32% | 57% | - |
| pro | 44 | 4 | 40 | 10:29 | 10:07–10:36 | 0.51 | 1.4 | 38% | 63% | - |

### SUPPLY_200.ZVT

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 11 | 7 | 6 | 14:46 | 9:39–17:51 | 10.89 | 10.9 | 25% | 61% | -0.04 |
| gold | 6 | 4 | 4 | 17:16 | 10:36–25:14 | 19.42 | 13.4 | 15% | 91% | - |
| plat | 14 | 9 | 9 | 15:57 | 12:23–18:34 | 8.21 | 7.6 | 22% | 73% | +0.02 |
| dia | 11 | 7 | 7 | 13:13 | 10:14–15:14 | 6.63 | 3.6 | 21% | 80% | -0.36 |
| masters | 130 | 79 | 23 | 14:24 | 12:16–22:23 | 13.42 | 14.5 | 28% | 43% | -0.11 |
| GM | 202 | 80 | 49 | 11:47 | 10:43–12:44 | 2.68 | 4.4 | 38% | 73% | - |
| pro | 51 | 4 | 42 | 10:14 | 10:00–11:04 | 1.42 | 3.0 | 44% | 65% | - |

### SUPPLY_200.ZVZ

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 2 | 2 | 2 | 15:07 | 11:33–15:07 | 4.29 | 4.3 | 3% | 100% | - |
| gold | 1 | 1 | 1 | 25:14 | 25:14–25:14 | 0.00 | 0.0 | 2% | 100% | - |
| plat | 1 | 1 | 1 | 10:29 | 10:29–10:29 | 0.00 | 0.0 | 0% | 100% | - |
| dia | 1 | 1 | 1 | 12:16 | 12:16–12:16 | 0.00 | 0.0 | 0% | 0% | - |
| masters | 2 | 2 | 2 | 10:43 | 10:43–11:33 | 1.00 | 1.0 | 12% | 100% | - |
| GM | 1 | 1 | 1 | 8:27 | 8:27–8:27 | 0.00 | 0.0 | 4% | 0% | - |
| pro | 17 | 4 | 16 | 10:07 | 10:07–10:14 | 0.14 | 1.4 | 25% | 57% | - |

### DRONES_44.PVP

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 22 | 19 | 12 | 5:36 | 5:07–6:04 | 12.00 | 12.0 | 45% | 71% | +0.06 |
| gold | 22 | 17 | 22 | 6:54 | 6:40–7:30 | 10.50 | 33.0 | 47% | 59% | +0.09 |
| plat | 24 | 19 | 18 | 7:30 | 5:36–7:51 | 28.50 | 34.5 | 44% | 50% | +0.19 |
| dia | 31 | 22 | 18 | 7:30 | 6:33–8:41 | 27.00 | 36.0 | 46% | 48% | -0.01 |
| masters | 12 | 10 | 10 | 6:04 | 5:36–7:01 | 18.00 | 13.5 | 41% | 69% | -0.03 |
| GM | 18 | 16 | 18 | 6:33 | 5:43–6:47 | 13.50 | 15.0 | 70% | 39% | - |
| pro | 141 | 23 | 139 | 6:04 | 5:57–6:19 | 4.50 | 13.5 | 53% | 53% | - |

### DRONES_44.PVT

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 41 | 30 | 34 | 6:54 | 5:57–8:13 | 7.60 | 10.0 | 67% | 43% | -0.12 |
| gold | 34 | 28 | 32 | 6:19 | 5:29–7:59 | 8.40 | 8.8 | 73% | 47% | -0.22 |
| plat | 42 | 17 | 17 | 6:04 | 5:43–7:16 | 5.20 | 5.2 | 73% | 71% | -0.13 |
| dia | 37 | 18 | 20 | 6:11 | 5:57–6:47 | 2.80 | 3.6 | 63% | 42% | +0.13 |
| masters | 345 | 162 | 29 | 5:14 | 5:00–6:04 | 3.60 | 4.8 | 82% | 42% | +0.01 |
| GM | 354 | 129 | 97 | 5:14 | 5:07–5:36 | 1.60 | 3.2 | 78% | 58% | - |
| pro | 211 | 25 | 103 | 5:07 | 5:00–5:14 | 0.80 | 2.4 | 88% | 41% | - |

### DRONES_44.PVZ

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 23 | 21 | 13 | 6:40 | 5:14–10:36 | 16.88 | 16.9 | 61% | 51% | -0.26 |
| gold | 29 | 25 | 28 | 6:26 | 5:14–7:30 | 7.12 | 7.1 | 61% | 50% | -0.17 |
| plat | 50 | 46 | 48 | 5:43 | 5:29–6:04 | 1.88 | 3.4 | 73% | 42% | +0.01 |
| dia | 36 | 33 | 14 | 5:00 | 4:39–5:36 | 3.00 | 3.0 | 67% | 53% | -0.27 |
| masters | 31 | 30 | 30 | 5:29 | 5:07–5:36 | 1.50 | 2.6 | 87% | 50% | -0.03 |
| GM | 19 | 15 | 18 | 4:46 | 4:39–4:53 | 0.75 | 0.8 | 81% | 50% | - |
| pro | 166 | 25 | 112 | 4:46 | 4:46–4:53 | 0.38 | 0.8 | 94% | 43% | - |

### DRONES_44.TVP

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 30 | 22 | 20 | 7:51 | 6:54–9:31 | 7.33 | 9.0 | 40% | 64% | -0.12 |
| gold | 22 | 18 | 19 | 6:26 | 6:11–7:44 | 4.33 | 5.0 | 48% | 58% | -0.52 |
| plat | 31 | 31 | 29 | 6:54 | 6:04–7:16 | 3.33 | 5.3 | 56% | 42% | -0.28 |
| dia | 32 | 28 | 21 | 6:40 | 6:04–7:30 | 4.00 | 5.7 | 58% | 69% | -0.19 |
| masters | 268 | 19 | 21 | 6:11 | 5:57–6:40 | 2.00 | 2.0 | 85% | 69% | +0.05 |
| GM | 455 | 17 | 24 | 5:50 | 5:43–6:04 | 1.00 | 1.3 | 84% | 50% | - |
| pro | 199 | 16 | 78 | 5:43 | 5:36–5:50 | 0.67 | 1.3 | 85% | 54% | - |

### DRONES_44.TVT

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 14 | 13 | 13 | 9:17 | 8:13–9:39 | 2.57 | 3.0 | 31% | 70% | +0.22 |
| gold | 20 | 17 | 15 | 8:41 | 7:44–10:50 | 5.57 | 5.6 | 49% | 59% | -0.55 |
| plat | 14 | 13 | 10 | 8:56 | 7:16–9:53 | 4.71 | 2.8 | 57% | 44% | -0.12 |
| dia | 24 | 19 | 15 | 7:44 | 6:19–9:31 | 5.79 | 5.8 | 75% | 45% | -0.07 |
| masters | 550 | 137 | 23 | 6:33 | 6:26–6:47 | 0.64 | 1.5 | 75% | 47% | -0.11 |
| GM | 805 | 117 | 45 | 6:11 | 5:50–6:26 | 1.07 | 1.9 | 84% | 55% | - |
| pro | 106 | 16 | 89 | 5:57 | 5:50–6:11 | 0.64 | 1.1 | 85% | 52% | - |

### DRONES_44.TVZ

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 17 | 17 | 9 | 7:37 | 6:47–8:13 | 3.60 | 3.0 | 44% | 40% | +0.15 |
| gold | 25 | 20 | 19 | 7:01 | 6:04–9:03 | 7.50 | 7.5 | 48% | 62% | -0.26 |
| plat | 44 | 41 | 41 | 6:47 | 6:11–7:37 | 3.60 | 10.5 | 76% | 69% | -0.22 |
| dia | 61 | 42 | 40 | 5:50 | 5:36–6:40 | 2.70 | 3.9 | 80% | 58% | -0.31 |
| masters | 284 | 22 | 21 | 5:43 | 5:29–6:04 | 1.50 | 1.8 | 94% | 30% | +0.01 |
| GM | 515 | 16 | 22 | 5:21 | 5:07–5:36 | 1.20 | 1.2 | 90% | 76% | - |
| pro | 147 | 18 | 50 | 5:14 | 5:07–5:29 | 0.90 | 0.9 | 96% | 52% | - |

### SUPPLY_100.PVP

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 22 | 20 | 13 | 8:34 | 8:06–9:46 | 16.80 | 16.8 | 39% | 61% | +0.17 |
| gold | 16 | 13 | 16 | 8:34 | 7:51–10:43 | 28.80 | 30.0 | 35% | 62% | +0.08 |
| plat | 20 | 16 | 14 | 8:27 | 7:51–9:53 | 20.40 | 20.4 | 34% | 63% | +0.14 |
| dia | 26 | 18 | 14 | 8:41 | 7:51–10:14 | 24.00 | 24.0 | 33% | 63% | -0.04 |
| masters | 7 | 6 | 6 | 7:44 | 7:16–7:59 | 7.20 | 7.2 | 20% | 76% | - |
| GM | 16 | 14 | 16 | 8:13 | 7:37–8:34 | 9.60 | 9.6 | 62% | 43% | - |
| pro | 117 | 24 | 115 | 7:59 | 7:44–8:06 | 3.60 | 10.8 | 43% | 53% | - |

### SUPPLY_100.PVT

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 28 | 23 | 24 | 9:46 | 8:41–10:14 | 3.71 | 5.7 | 47% | 55% | +0.02 |
| gold | 28 | 24 | 27 | 8:41 | 7:51–9:39 | 4.29 | 6.9 | 62% | 50% | -0.22 |
| plat | 40 | 18 | 17 | 8:49 | 7:59–10:00 | 4.86 | 5.4 | 80% | 74% | -0.16 |
| dia | 29 | 14 | 16 | 7:51 | 7:44–8:41 | 2.29 | 2.9 | 51% | 52% | +0.13 |
| masters | 294 | 144 | 27 | 7:23 | 7:09–7:37 | 1.14 | 2.3 | 66% | 51% | -0.03 |
| GM | 304 | 120 | 80 | 7:30 | 7:23–7:59 | 1.43 | 2.6 | 71% | 59% | - |
| pro | 173 | 24 | 81 | 7:16 | 7:09–7:16 | 0.29 | 2.0 | 73% | 44% | - |

### SUPPLY_100.PVZ

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 21 | 21 | 12 | 10:14 | 8:20–12:23 | 7.29 | 7.3 | 59% | 51% | +0.08 |
| gold | 28 | 24 | 27 | 8:41 | 7:44–9:24 | 3.00 | 3.0 | 60% | 55% | -0.09 |
| plat | 34 | 32 | 33 | 8:13 | 7:37–8:27 | 1.50 | 2.8 | 51% | 49% | -0.33 |
| dia | 29 | 28 | 12 | 7:09 | 6:54–7:51 | 1.71 | 1.7 | 54% | 72% | -0.40 |
| masters | 27 | 27 | 26 | 7:30 | 7:16–7:44 | 0.86 | 1.7 | 77% | 56% | +0.10 |
| GM | 19 | 15 | 18 | 7:01 | 6:40–7:09 | 0.86 | 1.1 | 81% | 50% | - |
| pro | 152 | 23 | 104 | 6:54 | 6:40–7:01 | 0.64 | 0.9 | 84% | 48% | - |

### SUPPLY_100.TVP

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 33 | 26 | 23 | 9:31 | 8:20–10:00 | 3.65 | 5.7 | 44% | 64% | +0.02 |
| gold | 21 | 18 | 18 | 7:51 | 7:23–9:39 | 4.96 | 5.0 | 47% | 55% | -0.30 |
| plat | 33 | 32 | 31 | 8:13 | 7:37–9:17 | 3.65 | 6.3 | 59% | 49% | -0.27 |
| dia | 32 | 29 | 20 | 8:06 | 7:30–8:41 | 2.61 | 3.1 | 55% | 68% | +0.01 |
| masters | 249 | 18 | 20 | 7:16 | 6:54–7:30 | 1.30 | 1.3 | 82% | 68% | -0.01 |
| GM | 415 | 13 | 18 | 7:30 | 6:47–7:37 | 1.83 | 3.1 | 61% | 34% | - |
| pro | 182 | 16 | 70 | 6:47 | 6:40–7:09 | 1.04 | 1.8 | 80% | 53% | - |

### SUPPLY_100.TVT

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 16 | 15 | 15 | 9:39 | 8:34–11:19 | 7.67 | 8.7 | 36% | 59% | -0.09 |
| gold | 20 | 17 | 16 | 11:54 | 9:53–12:16 | 6.67 | 6.7 | 51% | 64% | -0.66 |
| plat | 14 | 13 | 9 | 10:43 | 8:41–11:19 | 7.33 | 7.3 | 54% | 47% | +0.07 |
| dia | 20 | 16 | 13 | 9:03 | 7:59–10:07 | 6.00 | 6.0 | 68% | 47% | -0.30 |
| masters | 444 | 118 | 19 | 8:06 | 7:51–8:34 | 2.00 | 2.7 | 56% | 59% | -0.12 |
| GM | 661 | 106 | 30 | 7:23 | 6:47–7:51 | 3.00 | 4.0 | 59% | 56% | - |
| pro | 90 | 16 | 75 | 7:30 | 7:16–7:59 | 2.00 | 4.0 | 71% | 55% | - |

### SUPPLY_100.TVZ

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 20 | 20 | 11 | 9:31 | 8:34–10:21 | 3.75 | 5.0 | 48% | 37% | +0.21 |
| gold | 26 | 22 | 19 | 8:49 | 8:27–10:50 | 5.00 | 5.8 | 56% | 62% | -0.28 |
| plat | 44 | 40 | 41 | 8:20 | 7:51–9:17 | 3.00 | 4.8 | 77% | 73% | -0.17 |
| dia | 59 | 43 | 38 | 7:37 | 6:54–7:51 | 2.00 | 4.0 | 73% | 54% | -0.24 |
| masters | 276 | 22 | 21 | 7:01 | 6:54–7:30 | 1.25 | 1.5 | 92% | 31% | -0.03 |
| GM | 493 | 16 | 22 | 6:54 | 6:26–7:09 | 1.50 | 2.0 | 89% | 76% | - |
| pro | 136 | 17 | 48 | 6:40 | 6:33–6:54 | 0.75 | 1.5 | 88% | 55% | - |

### DRONES_55.PVP

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 17 | 15 | 10 | 7:30 | 7:30–10:21 | 144.00 | 144.0 | 34% | 68% | +0.02 |
| gold | 13 | 9 | 13 | 9:17 | 7:16–9:31 | 114.00 | 210.0 | 28% | 61% | +0.33 |
| plat | 17 | 13 | 13 | 8:27 | 8:06–10:07 | 102.00 | 102.0 | 32% | 46% | +0.17 |
| dia | 21 | 16 | 12 | 8:56 | 7:34–12:09 | 231.00 | 216.0 | 25% | 58% | +0.03 |
| masters | 4 | 4 | 3 | 7:09 | 6:54–7:44 | 42.00 | 12.0 | 13% | 81% | - |
| GM | 12 | 11 | 12 | 8:06 | 7:30–9:31 | 102.00 | 102.0 | 46% | 48% | - |
| pro | 92 | 23 | 90 | 7:23 | 7:16–7:37 | 18.00 | 72.0 | 34% | 53% | - |

### DRONES_55.PVT

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 23 | 18 | 19 | 8:49 | 7:44–11:54 | 11.05 | 11.4 | 39% | 47% | +0.29 |
| gold | 22 | 17 | 21 | 9:03 | 7:09–10:14 | 8.21 | 9.2 | 46% | 51% | +0.12 |
| plat | 35 | 17 | 16 | 8:49 | 7:37–9:31 | 5.05 | 5.4 | 72% | 72% | +0.57 |
| dia | 26 | 15 | 16 | 7:44 | 7:23–8:34 | 3.16 | 3.2 | 51% | 50% | +0.02 |
| masters | 298 | 147 | 23 | 6:47 | 6:26–7:23 | 2.53 | 3.2 | 74% | 45% | +0.04 |
| GM | 303 | 119 | 80 | 7:09 | 6:33–7:23 | 2.21 | 3.8 | 70% | 59% | - |
| pro | 177 | 24 | 82 | 6:33 | 6:19–6:54 | 1.58 | 3.5 | 73% | 44% | - |

### DRONES_55.PVZ

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 16 | 16 | 10 | 8:56 | 6:54–11:04 | 8.08 | 7.8 | 41% | 63% | -0.15 |
| gold | 21 | 18 | 20 | 8:49 | 7:59–10:00 | 3.92 | 3.9 | 43% | 61% | -0.19 |
| plat | 29 | 27 | 28 | 7:23 | 6:47–7:44 | 1.85 | 2.5 | 43% | 44% | -0.08 |
| dia | 23 | 23 | 9 | 6:19 | 5:21–7:37 | 4.38 | 2.8 | 45% | 48% | -0.36 |
| masters | 27 | 26 | 26 | 6:33 | 6:19–6:47 | 0.92 | 1.8 | 76% | 47% | -0.14 |
| GM | 18 | 14 | 17 | 5:54 | 5:43–6:04 | 0.69 | 2.1 | 76% | 47% | - |
| pro | 158 | 25 | 105 | 5:50 | 5:36–5:50 | 0.46 | 0.9 | 90% | 42% | - |

### DRONES_55.TVP

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 14 | 9 | 9 | 8:56 | 8:41–12:51 | 26.25 | 25.5 | 18% | 66% | -0.28 |
| gold | 17 | 14 | 15 | 9:10 | 8:06–9:24 | 8.25 | 17.2 | 39% | 62% | -0.51 |
| plat | 25 | 25 | 24 | 10:14 | 8:49–10:36 | 11.25 | 23.2 | 43% | 50% | -0.28 |
| dia | 22 | 22 | 14 | 8:20 | 6:54–10:07 | 20.25 | 20.2 | 37% | 71% | -0.32 |
| masters | 227 | 12 | 16 | 8:13 | 6:47–8:27 | 10.50 | 6.8 | 45% | 67% | +0.05 |
| GM | 384 | 11 | 15 | 8:20 | 7:37–8:56 | 8.25 | 8.2 | 51% | 29% | - |
| pro | 139 | 16 | 52 | 7:59 | 7:37–8:06 | 3.00 | 6.8 | 61% | 56% | - |

### DRONES_55.TVT

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 8 | 7 | 8 | 12:16 | 9:31–13:41 | 5.38 | 3.7 | 18% | 58% | -0.10 |
| gold | 15 | 14 | 12 | 12:16 | 9:39–12:23 | 3.54 | 2.5 | 36% | 48% | -0.41 |
| plat | 11 | 10 | 8 | 11:26 | 10:36–12:01 | 1.85 | 1.8 | 48% | 51% | +0.16 |
| dia | 17 | 14 | 10 | 8:56 | 8:06–11:04 | 3.85 | 2.3 | 59% | 52% | -0.77 |
| masters | 438 | 117 | 19 | 8:41 | 7:59–9:03 | 1.38 | 1.7 | 55% | 58% | -0.09 |
| GM | 635 | 104 | 29 | 7:16 | 7:09–7:51 | 0.92 | 1.4 | 60% | 57% | - |
| pro | 89 | 16 | 74 | 7:37 | 7:16–7:59 | 0.92 | 1.5 | 72% | 51% | - |

### DRONES_55.TVZ

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 11 | 11 | 8 | 9:53 | 9:17–10:29 | 2.07 | 1.0 | 20% | 49% | +0.02 |
| gold | 16 | 13 | 12 | 9:31 | 8:13–12:59 | 8.28 | 8.3 | 33% | 64% | -0.50 |
| plat | 33 | 31 | 31 | 9:03 | 8:49–10:57 | 3.72 | 6.4 | 58% | 70% | -0.03 |
| dia | 47 | 35 | 30 | 7:30 | 6:33–8:06 | 2.69 | 3.7 | 61% | 55% | -0.33 |
| masters | 268 | 22 | 20 | 7:23 | 6:33–8:20 | 3.10 | 3.1 | 92% | 31% | -0.01 |
| GM | 485 | 15 | 21 | 6:26 | 6:11–6:54 | 1.24 | 1.2 | 85% | 75% | - |
| pro | 133 | 17 | 47 | 6:26 | 6:11–6:26 | 0.41 | 1.2 | 87% | 53% | - |

### DRONES_66.PVP

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 13 | 11 | 7 | 10:07 | 7:51–11:26 | 22.50 | 9.8 | 26% | 63% | +0.38 |
| gold | 5 | 3 | 5 | 8:56 | 8:20–9:46 | 9.00 | 9.0 | 11% | 79% | - |
| plat | 10 | 9 | 7 | 9:39 | 6:04–10:43 | 29.25 | 12.0 | 18% | 42% | +0.39 |
| dia | 10 | 10 | 6 | 9:46 | 9:03–12:01 | 18.75 | 17.2 | 13% | 49% | +0.12 |
| masters | 3 | 3 | 3 | 8:49 | 8:34–10:36 | 12.75 | 0.0 | 10% | 100% | - |
| GM | 7 | 7 | 7 | 10:29 | 7:51–10:57 | 19.50 | 19.5 | 28% | 55% | - |
| pro | 24 | 10 | 24 | 9:10 | 8:41–10:07 | 9.00 | 12.8 | 9% | 52% | - |

### DRONES_66.PVT

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 12 | 11 | 11 | 9:46 | 8:20–13:13 | 22.36 | 18.0 | 23% | 66% | -0.08 |
| gold | 9 | 6 | 9 | 9:03 | 8:34–12:37 | 18.55 | 11.5 | 18% | 53% | +0.02 |
| plat | 17 | 11 | 12 | 10:00 | 8:49–12:09 | 15.27 | 10.4 | 36% | 78% | +0.44 |
| dia | 12 | 10 | 9 | 10:07 | 9:03–12:01 | 13.64 | 9.8 | 30% | 75% | +0.01 |
| masters | 229 | 125 | 26 | 8:13 | 7:44–9:03 | 6.00 | 8.7 | 48% | 65% | +0.11 |
| GM | 230 | 94 | 104 | 8:49 | 8:20–9:17 | 4.36 | 10.9 | 40% | 72% | - |
| pro | 110 | 20 | 53 | 8:27 | 8:20–8:56 | 2.73 | 6.5 | 41% | 49% | - |

### DRONES_66.PVZ

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 8 | 8 | 5 | 10:36 | 9:24–14:24 | 7.64 | 5.1 | 26% | 73% | +0.00 |
| gold | 11 | 10 | 11 | 10:07 | 7:37–11:04 | 5.27 | 5.3 | 23% | 76% | -0.14 |
| plat | 16 | 14 | 15 | 8:20 | 7:16–9:39 | 3.64 | 3.5 | 24% | 56% | +0.19 |
| dia | 14 | 14 | 7 | 6:47 | 6:26–8:49 | 3.64 | 2.5 | 37% | 49% | -0.22 |
| masters | 22 | 22 | 21 | 8:06 | 7:37–8:41 | 1.64 | 3.1 | 62% | 53% | -0.26 |
| GM | 14 | 11 | 13 | 6:58 | 6:33–7:59 | 2.18 | 1.5 | 57% | 54% | - |
| pro | 121 | 21 | 81 | 6:40 | 6:40–6:54 | 0.36 | 1.5 | 67% | 46% | - |

### DRONES_66.TVP

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 6 | 6 | 4 | 10:07 | 9:53–14:53 | 28.00 | 22.0 | 10% | 67% | - |
| gold | 6 | 5 | 5 | 11:04 | 9:10–22:37 | 75.33 | 28.0 | 14% | 61% | - |
| plat | 11 | 11 | 10 | 9:31 | 8:56–11:40 | 15.33 | 15.3 | 19% | 61% | -0.30 |
| dia | 15 | 15 | 9 | 10:00 | 7:51–11:47 | 22.00 | 22.0 | 24% | 76% | -0.17 |
| masters | 167 | 9 | 10 | 9:31 | 9:10–12:16 | 17.33 | 17.3 | 33% | 64% | +0.07 |
| GM | 280 | 11 | 12 | 9:53 | 8:56–11:26 | 14.00 | 14.0 | 45% | 23% | - |
| pro | 89 | 13 | 67 | 9:03 | 8:41–9:46 | 6.00 | 8.0 | 31% | 54% | - |

### DRONES_66.TVT

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| gold | 11 | 10 | 8 | 13:49 | 11:26–16:33 | 5.38 | 4.4 | 25% | 70% | -0.43 |
| plat | 3 | 3 | 2 | 8:41 | 8:41–12:59 | 4.50 | 4.5 | 13% | 5% | - |
| dia | 10 | 8 | 6 | 9:39 | 8:13–11:26 | 3.38 | 2.5 | 36% | 57% | -0.70 |
| masters | 310 | 89 | 14 | 9:39 | 8:56–10:21 | 1.50 | 1.6 | 34% | 58% | -0.01 |
| GM | 459 | 90 | 17 | 8:27 | 7:51–9:03 | 1.25 | 1.6 | 44% | 57% | - |
| pro | 66 | 15 | 57 | 9:03 | 8:34–9:24 | 0.88 | 1.5 | 48% | 53% | - |

### DRONES_66.TVZ

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 5 | 5 | 4 | 15:07 | 9:39–17:01 | 5.81 | 2.2 | 8% | 76% | - |
| gold | 9 | 7 | 9 | 10:14 | 8:27–12:59 | 3.56 | 3.6 | 15% | 71% | -0.58 |
| plat | 17 | 15 | 16 | 9:46 | 8:06–10:57 | 2.25 | 2.2 | 31% | 76% | -0.09 |
| dia | 27 | 23 | 17 | 8:34 | 7:51–9:31 | 1.31 | 1.9 | 40% | 54% | -0.23 |
| masters | 222 | 18 | 17 | 8:06 | 7:16–10:07 | 2.25 | 2.6 | 73% | 37% | -0.02 |
| GM | 407 | 11 | 13 | 7:30 | 7:16–9:10 | 1.50 | 1.5 | 53% | 79% | - |
| pro | 105 | 16 | 38 | 7:30 | 7:16–7:37 | 0.28 | 0.7 | 73% | 50% | - |

### SUPPLY_150.PVP

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 15 | 14 | 9 | 12:30 | 11:11–15:25 | 11.83 | 8.7 | 31% | 73% | +0.19 |
| gold | 9 | 6 | 9 | 12:09 | 9:31–13:13 | 10.33 | 6.3 | 20% | 78% | +0.10 |
| plat | 13 | 11 | 9 | 11:26 | 11:19–12:37 | 3.67 | 3.7 | 23% | 49% | -0.03 |
| dia | 18 | 14 | 11 | 11:40 | 10:36–13:27 | 8.00 | 8.0 | 19% | 49% | -0.03 |
| masters | 3 | 3 | 3 | 10:21 | 10:21–11:19 | 2.67 | 0.0 | 10% | 100% | - |
| GM | 7 | 7 | 7 | 10:29 | 9:39–11:33 | 5.33 | 5.3 | 28% | 55% | - |
| pro | 47 | 14 | 46 | 10:21 | 9:49–11:11 | 3.83 | 5.7 | 17% | 61% | - |

### SUPPLY_150.PVT

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 14 | 12 | 12 | 13:27 | 9:39–14:03 | 6.94 | 6.9 | 24% | 77% | +0.12 |
| gold | 16 | 14 | 15 | 11:40 | 10:36–14:31 | 6.19 | 6.6 | 34% | 67% | +0.23 |
| plat | 22 | 12 | 12 | 10:21 | 10:00–17:30 | 11.81 | 6.2 | 37% | 85% | -0.25 |
| dia | 15 | 9 | 9 | 11:19 | 9:46–12:44 | 4.69 | 4.7 | 29% | 71% | +0.29 |
| masters | 205 | 114 | 82 | 10:07 | 9:39–10:43 | 1.69 | 2.8 | 34% | 60% | +0.04 |
| GM | 211 | 95 | 68 | 9:53 | 9:39–10:21 | 1.12 | 3.0 | 41% | 82% | - |
| pro | 105 | 19 | 74 | 9:39 | 9:17–10:07 | 1.31 | 3.0 | 37% | 64% | - |

### SUPPLY_150.PVZ

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 9 | 9 | 5 | 11:54 | 10:07–16:26 | 15.90 | 12.0 | 27% | 77% | +0.30 |
| gold | 15 | 13 | 14 | 10:21 | 10:00–12:59 | 7.50 | 7.5 | 32% | 70% | -0.39 |
| plat | 13 | 12 | 12 | 10:50 | 9:53–12:09 | 5.70 | 5.7 | 20% | 63% | +0.57 |
| dia | 8 | 8 | 5 | 9:46 | 9:31–11:19 | 4.50 | 4.5 | 25% | 68% | -0.08 |
| masters | 13 | 13 | 13 | 10:21 | 9:10–12:40 | 8.80 | 7.3 | 37% | 81% | +0.03 |
| GM | 11 | 8 | 10 | 9:31 | 8:38–10:14 | 4.05 | 3.9 | 43% | 72% | - |
| pro | 88 | 21 | 57 | 9:31 | 9:10–9:53 | 1.80 | 3.3 | 51% | 52% | - |

### SUPPLY_150.TVP

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 18 | 15 | 13 | 12:23 | 10:29–14:39 | 8.40 | 7.9 | 24% | 57% | +0.03 |
| gold | 15 | 13 | 13 | 10:21 | 9:39–13:27 | 7.68 | 7.7 | 35% | 68% | -0.02 |
| plat | 20 | 20 | 19 | 10:29 | 9:31–11:04 | 3.12 | 4.1 | 35% | 61% | -0.18 |
| dia | 21 | 20 | 14 | 11:54 | 9:53–12:09 | 4.56 | 4.6 | 38% | 73% | -0.01 |
| masters | 180 | 9 | 11 | 10:00 | 9:39–10:36 | 1.92 | 2.4 | 34% | 70% | -0.02 |
| GM | 282 | 9 | 12 | 11:04 | 9:39–11:54 | 4.56 | 4.3 | 39% | 22% | - |
| pro | 105 | 14 | 77 | 9:24 | 9:10–9:31 | 0.72 | 2.6 | 38% | 54% | - |

### SUPPLY_150.TVT

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 9 | 9 | 9 | 15:14 | 12:30–15:29 | 3.85 | 3.8 | 20% | 53% | -0.55 |
| gold | 13 | 12 | 10 | 14:39 | 11:47–16:47 | 6.46 | 6.0 | 33% | 65% | -0.43 |
| plat | 7 | 7 | 4 | 11:11 | 9:53–19:31 | 12.46 | 4.0 | 22% | 47% | - |
| dia | 11 | 9 | 7 | 11:47 | 9:46–14:17 | 5.85 | 5.7 | 43% | 63% | -0.36 |
| masters | 265 | 83 | 94 | 10:29 | 10:07–10:50 | 0.92 | 2.6 | 22% | 45% | -0.05 |
| GM | 407 | 85 | 15 | 9:31 | 8:49–10:43 | 2.46 | 2.5 | 42% | 60% | - |
| pro | 64 | 15 | 57 | 10:36 | 10:14–10:43 | 0.62 | 1.8 | 45% | 54% | - |

### SUPPLY_150.TVZ

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 11 | 11 | 6 | 12:51 | 11:19–17:37 | 8.83 | 5.5 | 33% | 34% | +0.18 |
| gold | 17 | 13 | 13 | 12:59 | 11:19–20:57 | 13.50 | 9.3 | 34% | 59% | -0.23 |
| plat | 26 | 24 | 24 | 11:54 | 10:36–13:20 | 3.83 | 4.5 | 45% | 77% | -0.41 |
| dia | 44 | 32 | 28 | 9:53 | 9:10–10:50 | 2.33 | 4.3 | 56% | 54% | -0.30 |
| masters | 232 | 20 | 18 | 9:31 | 8:41–9:39 | 1.33 | 2.7 | 76% | 36% | +0.01 |
| GM | 406 | 14 | 17 | 8:34 | 7:59–8:56 | 1.33 | 1.8 | 71% | 77% | - |
| pro | 110 | 16 | 39 | 8:34 | 8:34–8:49 | 0.33 | 1.3 | 78% | 52% | - |

### SUPPLY_200.PVP

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 1 | 1 | 1 | 14:10 | 14:10–14:10 | 0.00 | 0.0 | 7% | 100% | - |
| gold | 2 | 2 | 2 | 15:00 | 10:43–15:00 | 30.86 | 30.9 | 4% | 100% | - |
| plat | 2 | 2 | 2 | 15:29 | 14:17–15:29 | 8.57 | 8.6 | 1% | 65% | - |
| dia | 1 | 1 | 1 | 15:07 | 15:07–15:07 | 0.00 | 0.0 | 1% | 100% | - |
| GM | 3 | 3 | 3 | 18:06 | 11:47–24:24 | 90.86 | 90.9 | 12% | 31% | - |
| pro | 7 | 5 | 7 | 13:20 | 12:01–17:01 | 36.00 | 9.4 | 2% | 83% | - |

### SUPPLY_200.PVT

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 3 | 3 | 3 | 16:26 | 13:34–17:51 | 6.75 | 2.2 | 8% | 100% | - |
| gold | 5 | 4 | 5 | 11:54 | 11:19–39:31 | 44.44 | 19.1 | 11% | 68% | - |
| plat | 5 | 4 | 3 | 24:17 | 15:14–24:17 | 14.25 | 14.2 | 11% | 97% | - |
| dia | 3 | 2 | 2 | 15:29 | 15:07–15:29 | 0.56 | 3.0 | 4% | 100% | - |
| masters | 71 | 50 | 25 | 14:39 | 13:13–17:23 | 6.56 | 7.5 | 14% | 55% | -0.16 |
| GM | 64 | 37 | 64 | 14:53 | 13:49–15:29 | 2.62 | 6.0 | 10% | 83% | - |
| pro | 38 | 14 | 24 | 12:37 | 11:54–14:17 | 3.75 | 4.5 | 13% | 60% | - |

### SUPPLY_200.PVZ

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 1 | 1 | 1 | 17:09 | 17:09–17:09 | 0.00 | 0.0 | 2% | 100% | - |
| gold | 6 | 6 | 6 | 15:21 | 12:44–15:57 | 5.23 | 5.2 | 13% | 85% | - |
| plat | 3 | 3 | 3 | 12:59 | 12:16–15:57 | 6.00 | 6.0 | 4% | 100% | - |
| dia | 1 | 1 | 1 | 14:03 | 14:03–14:03 | 0.00 | 0.0 | 8% | 100% | - |
| masters | 4 | 4 | 4 | 15:43 | 9:10–28:56 | 32.13 | 0.4 | 11% | 78% | - |
| GM | 2 | 2 | 2 | 15:36 | 14:10–15:36 | 2.32 | 2.3 | 7% | 100% | - |
| pro | 16 | 7 | 11 | 13:27 | 12:23–14:24 | 3.29 | 4.5 | 9% | 59% | - |

### SUPPLY_200.TVP

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 7 | 7 | 5 | 13:13 | 12:16–21:33 | 66.86 | 58.3 | 12% | 61% | - |
| gold | 4 | 3 | 4 | 14:39 | 13:06–19:53 | 48.86 | 42.0 | 8% | 50% | - |
| plat | 5 | 5 | 5 | 13:34 | 11:11–15:00 | 27.43 | 10.3 | 8% | 46% | - |
| dia | 7 | 7 | 4 | 15:21 | 13:20–18:34 | 37.71 | 33.4 | 9% | 91% | - |
| masters | 58 | 5 | 4 | 12:59 | 12:30–16:40 | 30.00 | 7.7 | 17% | 72% | +0.19 |
| GM | 78 | 4 | 4 | 12:09 | 10:14–17:51 | 54.86 | 54.9 | 14% | 35% | - |
| pro | 39 | 11 | 26 | 12:23 | 11:54–13:06 | 8.57 | 22.3 | 15% | 59% | - |

### SUPPLY_200.TVT

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 1 | 1 | 1 | 20:57 | 20:57–20:57 | 0.00 | 0.0 | 3% | 0% | - |
| gold | 2 | 2 | 2 | 16:40 | 14:17–16:40 | 1.97 | 2.0 | 6% | 100% | - |
| plat | 1 | 1 | 1 | 21:40 | 21:40–21:40 | 0.00 | 0.0 | 4% | 100% | - |
| masters | 79 | 32 | 21 | 13:41 | 12:16–15:00 | 2.26 | 3.4 | 8% | 47% | -0.05 |
| GM | 96 | 35 | 57 | 14:24 | 13:20–15:57 | 2.16 | 4.0 | 7% | 71% | - |
| pro | 20 | 9 | 20 | 13:41 | 12:44–16:33 | 3.15 | 3.5 | 13% | 54% | - |

### SUPPLY_200.TVZ

| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 4 | 4 | 3 | 18:27 | 16:54–24:10 | 6.20 | 6.2 | 8% | 67% | - |
| gold | 5 | 3 | 5 | 13:27 | 12:51–16:11 | 2.85 | 2.8 | 9% | 58% | - |
| plat | 5 | 3 | 5 | 16:04 | 16:04–18:13 | 1.83 | 6.7 | 9% | 87% | - |
| dia | 8 | 8 | 5 | 12:01 | 10:57–16:47 | 4.98 | 3.8 | 10% | 55% | -0.33 |
| masters | 81 | 7 | 5 | 11:40 | 11:26–19:03 | 6.51 | 3.1 | 29% | 30% | -0.09 |
| GM | 126 | 4 | 4 | 12:37 | 10:21–16:40 | 5.39 | 5.4 | 16% | 95% | - |
| pro | 52 | 15 | 21 | 11:26 | 11:11–12:51 | 1.42 | 2.6 | 29% | 51% | - |
