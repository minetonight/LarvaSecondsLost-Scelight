# Milestone bands

Written by `benchmark-data/tools/milestone_bands.py` (`ant MILESTONE_BANDS`) on 2026-12-30. Do not edit by hand.

- Times per player-game: [milestone-times.csv](milestone-times.csv), the first `PlayerStats` loop at or above each milestone (`LarvaMilestoneCalculator`). Times are game clock m:ss (22.4 loops per second).
- Leagues: [MMR-Ranges](https://burnysc2.github.io/MMR-Ranges/) 1v1, season 69 (start 2026-11-10), as the larva bands (`benchmark-bands.md`). Pro: the elite corpus.
- Players: the primary Zerg of each replay in All, ZvP, ZvT and ZvZ; the ZvZ bucket also has the second Zerg of each ladder ZvZ, in the league of their own MMR. TvZ and PvZ: the Terran and Protoss players of the T/P list (Epic 23), in the league of their own MMR, games of 4:00 or more; their milestones count SCVs and probes.
- Method: median per league over the games that reached the milestone (`k/n` below); a tier starts halfway between its median and the median of the league below; the weakest tier half a step below its own median. A league needs 20 games that reached it, and its median must be at least one `PlayerStats` sample (160 loops, 7.1 s) later than the next kept league above it, else the league is dropped and named in that league's tier (`plat/dia`). One tier left: a pace, the slowest median of the leagues it names (`GM/pro pace 6:47`). No tier left: not rated (n/a).
- Band file used by the module: `LarvaSecondsLostExtMod/src/io/github/minetonight/larvasecondslostextmod/larva-milestone-bands.properties`.

## Player-games per league

| league | All | ZvP | ZvT | ZvZ | TvZ | PvZ | TvT | TvP | PvT | PvP |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 123 | 46 | 38 | 39 | 37 | 40 | 41 | 70 | 60 | 43 |
| gold | 145 | 46 | 44 | 55 | 42 | 46 | 38 | 42 | 46 | 45 |
| plat | 211 | 65 | 66 | 80 | 58 | 68 | 30 | 54 | 60 | 68 |
| dia | 241 | 62 | 75 | 104 | 74 | 51 | 34 | 61 | 58 | 71 |
| masters | 450 | 33 | 395 | 22 | 306 | 35 | 693 | 333 | 447 | 28 |
| GM | 474 | 22 | 430 | 22 | 545 | 23 | 965 | 562 | 440 | 26 |
| pro | 276 | 110 | 104 | 62 | 157 | 182 | 124 | 233 | 233 | 262 |

## 4 queens

Median of the games that reached it (k/n):

| league | All | ZvP | ZvT | ZvZ | TvZ | PvZ | TvT | TvP | PvT | PvP |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 6:31 (55/123) | 6:57 (25/46) | 6:15 (16/38) | 7:05 (18/39) | - (0/37) | - (0/40) | - (0/41) | - (0/70) | - (0/60) | - (0/43) |
| gold | 5:35 (93/145) | 5:42 (37/46) | 5:25 (32/44) | 6:07 (25/55) | - (0/42) | - (0/46) | - (0/38) | - (0/42) | - (0/46) | - (0/45) |
| plat | 5:26 (82/211) | 5:18 (26/65) | 5:04 (38/66) | 5:44 (19/80) | - (0/58) | - (0/68) | - (0/30) | - (0/54) | - (0/60) | - (0/68) |
| dia | 4:52 (60/241) | 4:57 (17/62) | 4:30 (40/75) | 5:19 (11/104) | - (0/74) | - (0/51) | - (0/34) | - (0/61) | - (0/58) | - (0/71) |
| masters | 4:23 (75/450) | 4:25 (25/33) | 4:10 (48/395) | 7:14 (8/22) | - (0/306) | - (0/35) | - (0/693) | - (0/333) | - (0/447) | - (0/28) |
| GM | 4:11 (65/474) | 4:10 (19/22) | 4:09 (70/430) | 5:37 (5/22) | - (0/545) | - (0/23) | - (0/965) | - (0/562) | - (0/440) | - (0/26) |
| pro | 4:07 (201/276) | 4:01 (98/110) | 4:00 (83/104) | 6:44 (32/62) | - (0/157) | - (0/182) | - (0/124) | - (0/233) | - (0/233) | - (0/262) |

Tier starts:

- All: silver 6:58 (9380.5), gold 6:03 (8143.5), plat 5:31 (7420), dia 5:09 (6932), masters 4:37 (6221), GM/pro 4:15 (5720.5) (not written: queens are ranked in ZvT and ZvP only). Dropped: GM, its median 4:11 (5642) is not one sample (160 loops) later than pro 4:07 (5548), named in that tier.
- ZvP: silver 7:35 (10202), gold 6:20 (8512), plat 5:30 (7398.5), masters 4:52 (6541), pro 4:13 (5686). Dropped: GM, 19 games reached it (fewer than 20); dia, 17 games reached it (fewer than 20).
- ZvT: gold 5:36 (7532), plat 5:15 (7062), dia 4:47 (6442), masters/GM 4:19 (5818), pro 4:04 (5478.5). Dropped: masters, its median 4:10 (5601) is not one sample (160 loops) later than GM 4:09 (5579), named in that tier; silver, 16 games reached it (fewer than 20).
- ZvZ: one tier, gold/pro pace 6:44 (9070) (not written: queens are ranked in ZvT and ZvP only). Dropped: GM, 5 games reached it (fewer than 20); masters, 8 games reached it (fewer than 20); dia, 11 games reached it (fewer than 20); plat, 19 games reached it (fewer than 20); gold, its median 6:07 (8235) is not one sample (160 loops) later than pro 6:44 (9070), named in that tier; silver, 18 games reached it (fewer than 20).
- TvZ: not rated (no tier).
- PvZ: not rated (no tier).
- TvT: not rated (no tier) (rule: fail 0/0, rho – (0); not written).
- TvP: not rated (no tier) (rule: fail 0/0, rho – (0); not written).
- PvT: not rated (no tier) (rule: fail 0/0, rho – (0); not written).
- PvP: not rated (no tier) (rule: fail 0/0, rho – (0); not written).

## 44 drones

Median of the games that reached it (k/n):

| league | All | ZvP | ZvT | ZvZ | TvZ | PvZ | TvT | TvP | PvT | PvP |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 7:30 (44/123) | 7:44 (23/46) | 7:22 (13/38) | 7:22 (12/39) | 7:37 (9/37) | 6:40 (13/40) | 9:17 (13/41) | 7:51 (20/70) | 6:54 (33/60) | 5:35 (12/43) |
| gold | 6:04 (86/145) | 6:25 (35/46) | 5:42 (24/44) | 6:25 (29/55) | 7:01 (19/42) | 6:25 (27/46) | 8:41 (15/38) | 6:25 (19/42) | 6:18 (32/46) | 6:54 (21/45) |
| plat | 5:57 (73/211) | 5:14 (25/65) | 6:11 (37/66) | 7:51 (11/80) | 6:47 (41/58) | 5:42 (48/68) | 8:55 (9/30) | 6:54 (29/54) | 6:04 (16/60) | 7:30 (17/68) |
| dia | 5:07 (63/241) | 4:52 (16/62) | 5:07 (37/75) | 6:11 (16/104) | 5:50 (39/74) | 5:00 (14/51) | 7:44 (14/34) | 6:40 (20/61) | 6:11 (19/58) | 7:30 (17/71) |
| masters | 5:07 (73/450) | 5:00 (22/33) | 4:45 (48/395) | 5:28 (13/22) | 5:42 (21/306) | 5:28 (29/35) | 6:32 (23/693) | 6:11 (20/333) | 5:14 (28/447) | 6:04 (10/28) |
| GM | 4:52 (72/474) | 4:52 (19/22) | 4:45 (72/430) | 5:50 (13/22) | 5:21 (22/545) | 4:45 (18/23) | 6:11 (44/965) | 5:50 (22/562) | 5:14 (81/440) | 6:32 (17/26) |
| pro | 4:31 (206/276) | 4:31 (95/110) | 4:31 (81/104) | 4:52 (44/62) | 5:14 (50/157) | 4:45 (111/182) | 5:57 (89/124) | 5:42 (77/233) | 5:07 (102/233) | 6:04 (138/262) |

Tier starts:

- All: silver 8:12 (11040), gold 6:47 (9120), plat 6:00 (8080), dia/masters 5:32 (7440), GM 5:00 (6720), pro 4:42 (6320). Dropped: dia, its median 5:07 (6880) is not one sample (160 loops) later than masters 5:07 (6880), named in that tier.
- ZvP: silver 8:23 (11280), gold 7:05 (9520), plat 5:50 (7840), masters 5:07 (6880), pro 4:45 (6400). Dropped: GM, 19 games reached it (fewer than 20); dia, 16 games reached it (fewer than 20).
- ZvT: gold/plat 6:43 (9040), dia 5:39 (7600), masters/GM 4:56 (6640), pro 4:38 (6240). Dropped: masters, its median 4:45 (6400) is not one sample (160 loops) later than GM 4:45 (6400), named in that tier; gold, its median 5:42 (7680) is not one sample (160 loops) later than plat 6:11 (8320), named in that tier; silver, 13 games reached it (fewer than 20).
- ZvZ: gold 7:12 (9680), pro 5:39 (7600). Dropped: GM, 13 games reached it (fewer than 20); masters, 13 games reached it (fewer than 20); dia, 16 games reached it (fewer than 20); plat, 11 games reached it (fewer than 20); silver, 12 games reached it (fewer than 20).
- TvZ: plat 7:15 (9760), dia 6:18 (8480), masters 5:46 (7760), GM 5:32 (7440), pro 5:17 (7120). Dropped: gold, 19 games reached it (fewer than 20); silver, 9 games reached it (fewer than 20).
- PvZ: gold 6:47 (9120), plat 6:04 (8160), masters 5:35 (7520), pro 5:07 (6880). Dropped: GM, 18 games reached it (fewer than 20); dia, 14 games reached it (fewer than 20); silver, 13 games reached it (fewer than 20).
- TvT: masters 6:43 (9040), GM 6:22 (8560), pro 6:04 (8160) (rule: pass 0/4, rho -0.52 (48)). Dropped: dia, 14 games reached it (fewer than 20); plat, 9 games reached it (fewer than 20); gold, 15 games reached it (fewer than 20); silver, 13 games reached it (fewer than 20).
- TvP: silver 8:20 (11200), plat 7:22 (9920), dia 6:47 (9120), masters 6:25 (8640), GM 6:00 (8080), pro 5:46 (7760) (rule: fail 2/6, rho -0.45 (77); not written). Dropped: gold, 19 games reached it (fewer than 20).
- PvT: silver 7:12 (9680), gold 6:36 (8880), masters/GM 5:46 (7760), pro 5:10 (6960) (rule: fail 1/6, rho -0.29 (99); not written). Dropped: masters, its median 5:14 (7040) is not one sample (160 loops) later than GM 5:14 (7040), named in that tier; dia, 19 games reached it (fewer than 20); plat, 16 games reached it (fewer than 20).
- PvP: gold 7:19 (9840), pro 6:29 (8720) (rule: fail 3/4, rho +0.30 (48); not written). Dropped: GM, 17 games reached it (fewer than 20); masters, 10 games reached it (fewer than 20); dia, 17 games reached it (fewer than 20); plat, 17 games reached it (fewer than 20); silver, 12 games reached it (fewer than 20).

## 6 queens

Median of the games that reached it (k/n):

| league | All | ZvP | ZvT | ZvZ | TvZ | PvZ | TvT | TvP | PvT | PvP |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 9:15 (34/123) | 9:24 (15/46) | 8:56 (12/38) | 9:52 (8/39) | - (0/37) | - (0/40) | - (0/41) | - (0/70) | - (0/60) | - (0/43) |
| gold | 7:56 (48/145) | 8:52 (23/46) | 7:32 (13/44) | 7:48 (12/55) | - (0/42) | - (0/46) | - (0/38) | - (0/42) | - (0/46) | - (0/45) |
| plat | 8:15 (50/211) | 8:37 (12/65) | 7:04 (30/66) | 8:41 (9/80) | - (0/58) | - (0/68) | - (0/30) | - (0/54) | - (0/60) | - (0/68) |
| dia | 6:36 (39/241) | 6:58 (10/62) | 6:18 (33/75) | 7:09 (1/104) | - (0/74) | - (0/51) | - (0/34) | - (0/61) | - (0/58) | - (0/71) |
| masters | 6:15 (51/450) | 7:03 (14/33) | 5:14 (39/395) | 9:44 (4/22) | - (0/306) | - (0/35) | - (0/693) | - (0/333) | - (0/447) | - (0/28) |
| GM | 5:28 (51/474) | 6:21 (11/22) | 5:18 (59/430) | 5:55 (1/22) | - (0/545) | - (0/23) | - (0/965) | - (0/562) | - (0/440) | - (0/26) |
| pro | 5:38 (170/276) | 5:54 (88/110) | 4:51 (77/104) | 6:44 (8/62) | - (0/157) | - (0/182) | - (0/124) | - (0/233) | - (0/233) | - (0/262) |

Tier starts:

- All: silver 9:45 (13117), gold/plat 8:45 (11767), dia 7:25 (9987.5), masters 6:25 (8644.5), GM/pro 5:56 (7992.5) (not written: queens are ranked in ZvT and ZvP only). Dropped: GM, its median 5:28 (7366) is not one sample (160 loops) later than pro 5:38 (7579), named in that tier; gold, its median 7:56 (10672) is not one sample (160 loops) later than plat 8:15 (11092), named in that tier.
- ZvP: gold 10:22 (13938.5), pro 7:23 (9935.5). Dropped: GM, 11 games reached it (fewer than 20); masters, 14 games reached it (fewer than 20); dia, 10 games reached it (fewer than 20); plat, 12 games reached it (fewer than 20); silver, 15 games reached it (fewer than 20).
- ZvT: plat 7:27 (10016), dia 6:41 (8984), masters/GM 5:48 (7803), pro 5:05 (6834). Dropped: masters, its median 5:14 (7039) is not one sample (160 loops) later than GM 5:18 (7138), named in that tier; gold, 13 games reached it (fewer than 20); silver, 12 games reached it (fewer than 20).
- ZvZ: not rated (no tier). Dropped: pro, 8 games reached it (fewer than 20); GM, 1 games reached it (fewer than 20); masters, 4 games reached it (fewer than 20); dia, 1 games reached it (fewer than 20); plat, 9 games reached it (fewer than 20); gold, 12 games reached it (fewer than 20); silver, 8 games reached it (fewer than 20).
- TvZ: not rated (no tier).
- PvZ: not rated (no tier).
- TvT: not rated (no tier) (rule: fail 0/0, rho – (0); not written).
- TvP: not rated (no tier) (rule: fail 0/0, rho – (0); not written).
- PvT: not rated (no tier) (rule: fail 0/0, rho – (0); not written).
- PvP: not rated (no tier) (rule: fail 0/0, rho – (0); not written).

## 55 drones

Median of the games that reached it (k/n):

| league | All | ZvP | ZvT | ZvZ | TvZ | PvZ | TvT | TvP | PvT | PvP |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 8:48 (34/123) | 8:48 (16/46) | 8:34 (11/38) | 9:17 (10/39) | 9:52 (8/37) | 8:55 (10/40) | 12:15 (7/41) | 8:55 (8/70) | 8:48 (19/60) | 7:30 (10/43) |
| gold | 7:01 (48/145) | 8:55 (23/46) | 6:47 (17/44) | 6:40 (9/55) | 9:31 (11/42) | 8:48 (20/46) | 12:15 (11/38) | 9:10 (14/42) | 9:02 (20/46) | 9:17 (12/45) |
| plat | 7:58 (54/211) | 6:54 (18/65) | 8:27 (31/66) | 9:52 (5/80) | 9:02 (30/58) | 7:22 (27/68) | 11:25 (7/30) | 10:14 (23/54) | 8:48 (16/60) | 8:27 (12/68) |
| dia | 6:54 (47/241) | 5:50 (13/62) | 6:54 (32/75) | 7:37 (7/104) | 7:30 (30/74) | 6:18 (9/51) | 8:55 (10/34) | 8:20 (13/61) | 7:44 (15/58) | 8:55 (11/71) |
| masters | 6:18 (65/450) | 6:04 (21/33) | 6:04 (44/395) | 7:22 (8/22) | 7:22 (20/306) | 6:32 (26/35) | 8:41 (18/693) | 8:12 (15/333) | 6:47 (23/447) | 7:08 (3/28) |
| GM | 5:50 (65/474) | 5:42 (19/22) | 5:50 (69/430) | 7:08 (5/22) | 6:25 (20/545) | 5:53 (17/23) | 7:15 (28/965) | 8:20 (15/562) | 7:08 (79/440) | 8:05 (11/26) |
| pro | 5:28 (187/276) | 5:21 (89/110) | 5:21 (76/104) | 6:18 (33/62) | 6:25 (46/157) | 5:50 (105/182) | 7:37 (74/124) | 7:58 (51/233) | 6:32 (82/233) | 7:22 (90/262) |

Tier starts:

- All: silver 9:13 (12400), gold/plat 8:23 (11280), dia 7:26 (10000), masters 6:36 (8880), GM 6:04 (8160), pro 5:39 (7600). Dropped: gold, its median 7:01 (9440) is not one sample (160 loops) later than plat 7:58 (10720), named in that tier.
- ZvP: gold 10:21 (13920), masters 7:30 (10080), pro 5:42 (7680). Dropped: GM, 19 games reached it (fewer than 20); dia, 13 games reached it (fewer than 20); plat, 18 games reached it (fewer than 20); silver, 16 games reached it (fewer than 20).
- ZvT: plat 9:13 (12400), dia 7:40 (10320), masters 6:29 (8720), GM 5:57 (8000), pro 5:35 (7520). Dropped: gold, 17 games reached it (fewer than 20); silver, 11 games reached it (fewer than 20).
- ZvZ: one tier, pro pace 6:18 (8480). Dropped: GM, 5 games reached it (fewer than 20); masters, 8 games reached it (fewer than 20); dia, 7 games reached it (fewer than 20); plat, 5 games reached it (fewer than 20); gold, 9 games reached it (fewer than 20); silver, 10 games reached it (fewer than 20).
- TvZ: plat 9:49 (13200), dia 8:16 (11120), masters 7:26 (10000), GM/pro 6:54 (9280). Dropped: GM, its median 6:25 (8640) is not one sample (160 loops) later than pro 6:25 (8640), named in that tier; gold, 11 games reached it (fewer than 20); silver, 8 games reached it (fewer than 20).
- PvZ: gold 9:31 (12800), plat 8:05 (10880), masters 6:57 (9360), pro 6:11 (8320). Dropped: GM, 17 games reached it (fewer than 20); dia, 9 games reached it (fewer than 20); silver, 10 games reached it (fewer than 20).
- TvT: one tier, GM/pro pace 7:37 (10240) (rule: pass 0/2, rho -0.53 (33)). Dropped: GM, its median 7:15 (9760) is not one sample (160 loops) later than pro 7:37 (10240), named in that tier; masters, 18 games reached it (fewer than 20); dia, 10 games reached it (fewer than 20); plat, 7 games reached it (fewer than 20); gold, 11 games reached it (fewer than 20); silver, 7 games reached it (fewer than 20).
- TvP: plat 11:22 (15280), pro 9:06 (12240) (rule: pass 0/4, rho -0.36 (49)). Dropped: GM, 15 games reached it (fewer than 20); masters, 15 games reached it (fewer than 20); dia, 13 games reached it (fewer than 20); gold, 14 games reached it (fewer than 20); silver, 8 games reached it (fewer than 20).
- PvT: gold 10:00 (13440), masters/GM 8:05 (10880), pro 6:50 (9200) (rule: pass 0/6, rho -0.45 (65)). Dropped: masters, its median 6:47 (9120) is not one sample (160 loops) later than GM 7:08 (9600), named in that tier; dia, 15 games reached it (fewer than 20); plat, 16 games reached it (fewer than 20); silver, 19 games reached it (fewer than 20).
- PvP: one tier, pro pace 7:22 (9920) (rule: fail 0/1, rho +0.03 (37); not written). Dropped: GM, 11 games reached it (fewer than 20); masters, 3 games reached it (fewer than 20); dia, 11 games reached it (fewer than 20); plat, 12 games reached it (fewer than 20); gold, 12 games reached it (fewer than 20); silver, 10 games reached it (fewer than 20).

## 100 supply

Median of the games that reached it (k/n):

| league | All | ZvP | ZvT | ZvZ | TvZ | PvZ | TvT | TvP | PvT | PvP |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 8:27 (39/123) | 7:58 (21/46) | 9:17 (13/38) | 8:12 (8/39) | 9:31 (11/37) | 10:14 (12/40) | 9:38 (14/41) | 9:31 (22/70) | 9:45 (24/60) | 8:34 (12/43) |
| gold | 8:05 (81/145) | 7:51 (35/46) | 8:34 (21/44) | 7:51 (26/55) | 8:48 (18/42) | 8:41 (26/46) | 11:54 (15/38) | 7:51 (18/42) | 8:41 (26/46) | 8:34 (15/45) |
| plat | 8:05 (69/211) | 7:44 (22/65) | 8:55 (33/66) | 8:12 (14/80) | 8:20 (41/58) | 8:12 (32/68) | 10:42 (8/30) | 8:12 (31/54) | 8:48 (17/60) | 8:27 (14/68) |
| dia | 7:15 (53/241) | 6:47 (13/62) | 7:15 (33/75) | 7:37 (12/104) | 7:37 (37/74) | 7:08 (11/51) | 9:02 (12/34) | 8:05 (20/61) | 7:51 (15/58) | 8:41 (14/71) |
| masters | 6:54 (70/450) | 7:08 (23/33) | 6:54 (45/395) | 6:47 (10/22) | 7:01 (20/306) | 7:30 (26/35) | 8:05 (19/693) | 7:15 (20/333) | 7:22 (26/447) | 7:44 (6/28) |
| GM | 6:40 (68/474) | 6:32 (18/22) | 6:47 (70/430) | 6:32 (11/22) | 6:54 (21/545) | 7:01 (18/23) | 7:22 (29/965) | 7:30 (17/562) | 7:30 (79/440) | 8:12 (15/26) |
| pro | 6:11 (206/276) | 6:18 (95/110) | 6:11 (77/104) | 6:11 (48/62) | 6:40 (47/157) | 6:54 (104/182) | 7:30 (75/124) | 6:47 (69/233) | 7:15 (81/233) | 7:58 (114/262) |

Tier starts:

- All: silver 8:37 (11600), gold/plat 8:16 (11120), dia 7:40 (10320), masters 7:05 (9520), GM 6:47 (9120), pro 6:25 (8640). Dropped: gold, its median 8:05 (10880) is not one sample (160 loops) later than plat 8:05 (10880), named in that tier.
- ZvP: silver 8:02 (10800), gold 7:55 (10640), plat 7:47 (10480), masters 7:26 (10000), pro 6:43 (9040). Dropped: GM, 18 games reached it (fewer than 20); dia, 13 games reached it (fewer than 20).
- ZvT: gold/plat 9:45 (13120), dia 8:05 (10880), masters 7:05 (9520), GM 6:50 (9200), pro 6:29 (8720). Dropped: gold, its median 8:34 (11520) is not one sample (160 loops) later than plat 8:55 (12000), named in that tier; silver, 13 games reached it (fewer than 20).
- ZvZ: gold 8:41 (11680), pro 7:01 (9440). Dropped: GM, 11 games reached it (fewer than 20); masters, 10 games reached it (fewer than 20); dia, 12 games reached it (fewer than 20); plat, 14 games reached it (fewer than 20); silver, 8 games reached it (fewer than 20).
- TvZ: plat 8:41 (11680), dia 7:58 (10720), masters 7:19 (9840), GM 6:57 (9360), pro 6:47 (9120). Dropped: gold, 18 games reached it (fewer than 20); silver, 11 games reached it (fewer than 20).
- PvZ: gold 8:55 (12000), plat 8:27 (11360), masters 7:51 (10560), pro 7:12 (9680). Dropped: GM, 18 games reached it (fewer than 20); dia, 11 games reached it (fewer than 20); silver, 12 games reached it (fewer than 20).
- TvT: one tier, GM/pro pace 7:30 (10080) (rule: pass 0/4, rho -0.39 (40)). Dropped: GM, its median 7:22 (9920) is not one sample (160 loops) later than pro 7:30 (10080), named in that tier; masters, 19 games reached it (fewer than 20); dia, 12 games reached it (fewer than 20); plat, 8 games reached it (fewer than 20); gold, 15 games reached it (fewer than 20); silver, 14 games reached it (fewer than 20).
- TvP: silver 10:10 (13680), plat 8:52 (11920), dia 8:09 (10960), masters 7:40 (10320), pro 7:01 (9440) (rule: fail 2/6, rho -0.45 (78); not written). Dropped: GM, 17 games reached it (fewer than 20); gold, 18 games reached it (fewer than 20).
- PvT: silver 10:17 (13840), gold 9:13 (12400), masters/GM 8:05 (10880), pro 7:22 (9920) (rule: fail 0/6, rho -0.28 (75); not written). Dropped: masters, its median 7:22 (9920) is not one sample (160 loops) later than GM 7:30 (10080), named in that tier; dia, 15 games reached it (fewer than 20); plat, 17 games reached it (fewer than 20).
- PvP: one tier, pro pace 7:58 (10720) (rule: fail 0/3, rho -0.17 (45); not written). Dropped: GM, 15 games reached it (fewer than 20); masters, 6 games reached it (fewer than 20); dia, 14 games reached it (fewer than 20); plat, 14 games reached it (fewer than 20); gold, 15 games reached it (fewer than 20); silver, 12 games reached it (fewer than 20).

## 66 drones

Median of the games that reached it (k/n):

| league | All | ZvP | ZvT | ZvZ | TvZ | PvZ | TvT | TvP | PvT | PvP |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 10:28 (24/123) | 9:45 (12/46) | 11:32 (9/38) | 13:16 (4/39) | 15:07 (3/37) | 10:35 (4/40) | - (0/41) | 10:07 (3/70) | 9:45 (10/60) | 10:07 (7/43) |
| gold | 10:57 (25/145) | 11:25 (14/46) | 10:57 (7/44) | 10:07 (5/55) | 10:14 (8/42) | 10:07 (10/46) | 13:48 (8/38) | 11:04 (4/42) | 9:02 (8/46) | 8:55 (4/45) |
| plat | 9:52 (41/211) | 9:02 (14/65) | 10:21 (22/66) | 10:57 (4/80) | 9:45 (16/58) | 8:20 (15/68) | 8:41 (2/30) | 9:31 (10/54) | 10:00 (12/60) | 9:38 (7/68) |
| dia | 7:51 (29/241) | 7:37 (9/62) | 8:12 (23/75) | 9:02 (2/104) | 8:34 (17/74) | 6:47 (6/51) | 9:38 (5/34) | 10:00 (8/61) | 10:07 (8/58) | 9:45 (6/71) |
| masters | 7:30 (54/450) | 8:12 (17/33) | 7:08 (38/395) | 7:51 (1/22) | 8:05 (16/306) | 8:05 (21/35) | 9:38 (13/693) | 9:31 (10/333) | 8:12 (26/447) | 8:48 (2/28) |
| GM | 6:47 (59/474) | 6:47 (18/22) | 6:54 (62/430) | 7:44 (2/22) | 7:30 (13/545) | 6:57 (13/23) | 8:27 (16/965) | 9:52 (12/562) | 8:48 (103/440) | 10:28 (6/26) |
| pro | 6:25 (165/276) | 6:18 (78/110) | 6:18 (71/104) | 6:54 (20/62) | 7:30 (37/157) | 6:40 (81/182) | 9:02 (57/124) | 9:02 (66/233) | 8:27 (52/233) | 9:10 (23/262) |

Tier starts:

- All: silver/gold 11:29 (15440), plat 10:25 (14000), dia 8:52 (11920), masters 7:40 (10320), GM 7:08 (9600), pro 6:36 (8880). Dropped: silver, its median 10:28 (14080) is not one sample (160 loops) later than gold 10:57 (14720), named in that tier.
- ZvP: one tier, pro pace 6:18 (8480). Dropped: GM, 18 games reached it (fewer than 20); masters, 17 games reached it (fewer than 20); dia, 9 games reached it (fewer than 20); plat, 14 games reached it (fewer than 20); gold, 14 games reached it (fewer than 20); silver, 12 games reached it (fewer than 20).
- ZvT: plat 11:25 (15360), dia 9:17 (12480), masters 7:40 (10320), GM 7:01 (9440), pro 6:36 (8880). Dropped: gold, 7 games reached it (fewer than 20); silver, 9 games reached it (fewer than 20).
- ZvZ: one tier, pro pace 6:54 (9280). Dropped: GM, 2 games reached it (fewer than 20); masters, 1 games reached it (fewer than 20); dia, 2 games reached it (fewer than 20); plat, 4 games reached it (fewer than 20); gold, 5 games reached it (fewer than 20); silver, 4 games reached it (fewer than 20).
- TvZ: one tier, pro pace 7:30 (10080). Dropped: GM, 13 games reached it (fewer than 20); masters, 16 games reached it (fewer than 20); dia, 17 games reached it (fewer than 20); plat, 16 games reached it (fewer than 20); gold, 8 games reached it (fewer than 20); silver, 3 games reached it (fewer than 20).
- PvZ: masters 8:48 (11840), pro 7:22 (9920). Dropped: GM, 13 games reached it (fewer than 20); dia, 6 games reached it (fewer than 20); plat, 15 games reached it (fewer than 20); gold, 10 games reached it (fewer than 20); silver, 4 games reached it (fewer than 20).
- TvT: one tier, pro pace 9:02 (12160) (rule: fail 0/2, rho – (17); not written). Dropped: GM, 16 games reached it (fewer than 20); masters, 13 games reached it (fewer than 20); dia, 5 games reached it (fewer than 20); plat, 2 games reached it (fewer than 20); gold, 8 games reached it (fewer than 20).
- TvP: one tier, pro pace 9:02 (12160) (rule: fail 1/2, rho -0.23 (24); not written). Dropped: GM, 12 games reached it (fewer than 20); masters, 10 games reached it (fewer than 20); dia, 8 games reached it (fewer than 20); plat, 10 games reached it (fewer than 20); gold, 4 games reached it (fewer than 20); silver, 3 games reached it (fewer than 20).
- PvT: masters/GM 8:59 (12080), pro 8:37 (11600) (rule: fail 0/2, rho – (17); not written). Dropped: masters, its median 8:12 (11040) is not one sample (160 loops) later than GM 8:48 (11840), named in that tier; dia, 8 games reached it (fewer than 20); plat, 12 games reached it (fewer than 20); gold, 8 games reached it (fewer than 20); silver, 10 games reached it (fewer than 20).
- PvP: one tier, pro pace 9:10 (12320) (rule: fail 0/0, rho +0.15 (21); not written). Dropped: GM, 6 games reached it (fewer than 20); masters, 2 games reached it (fewer than 20); dia, 6 games reached it (fewer than 20); plat, 7 games reached it (fewer than 20); gold, 4 games reached it (fewer than 20); silver, 7 games reached it (fewer than 20).

## 150 supply

Median of the games that reached it (k/n):

| league | All | ZvP | ZvT | ZvZ | TvZ | PvZ | TvT | TvP | PvT | PvP |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 12:51 (25/123) | 11:40 (13/46) | 12:51 (11/38) | 16:11 (4/39) | 12:51 (5/37) | 11:54 (5/40) | 15:14 (8/41) | 12:22 (12/70) | 13:27 (11/60) | 12:30 (8/43) |
| gold | 11:04 (45/145) | 10:57 (23/46) | 11:04 (12/44) | 11:18 (10/55) | 12:58 (12/42) | 10:21 (14/46) | 14:38 (10/38) | 10:21 (12/42) | 11:40 (15/46) | 12:08 (8/45) |
| plat | 10:50 (39/211) | 9:45 (17/65) | 11:47 (19/66) | 10:00 (3/80) | 11:54 (24/58) | 10:50 (12/68) | 11:11 (4/30) | 10:28 (18/54) | 10:21 (11/60) | 11:25 (9/68) |
| dia | 9:10 (32/241) | 9:02 (6/62) | 9:31 (22/75) | 8:41 (6/104) | 9:52 (27/74) | 9:45 (4/51) | 11:47 (6/34) | 11:54 (13/61) | 11:18 (8/58) | 11:40 (10/71) |
| masters | 8:34 (53/450) | 8:55 (20/33) | 8:34 (29/395) | 8:05 (9/22) | 9:31 (18/306) | 10:21 (12/35) | 10:28 (93/693) | 10:00 (10/333) | 10:07 (81/447) | 10:21 (2/28) |
| GM | 8:41 (52/474) | 8:41 (13/22) | 8:41 (57/430) | 7:44 (4/22) | 8:34 (17/545) | 9:31 (10/23) | 9:31 (15/965) | 11:04 (11/562) | 9:52 (68/440) | 10:29 (6/26) |
| pro | 8:05 (169/276) | 7:51 (75/110) | 8:05 (70/104) | 8:05 (35/62) | 8:34 (39/157) | 9:31 (57/182) | 10:35 (56/124) | 9:24 (76/233) | 9:38 (73/233) | 10:21 (45/262) |

Tier starts:

- All: silver 13:45 (18480), gold 11:57 (16080), plat 10:57 (14720), dia 10:00 (13440), masters/GM 8:55 (12000), pro 8:23 (11280). Dropped: masters, its median 8:34 (11520) is not one sample (160 loops) later than GM 8:41 (11680), named in that tier.
- ZvP: gold 11:57 (16080), masters 9:56 (13360), pro 8:23 (11280). Dropped: GM, 13 games reached it (fewer than 20); dia, 6 games reached it (fewer than 20); plat, 17 games reached it (fewer than 20); silver, 13 games reached it (fewer than 20).
- ZvT: dia 9:56 (13360), masters/GM 9:06 (12240), pro 8:23 (11280). Dropped: masters, its median 8:34 (11520) is not one sample (160 loops) later than GM 8:41 (11680), named in that tier; plat, 19 games reached it (fewer than 20); gold, 12 games reached it (fewer than 20); silver, 11 games reached it (fewer than 20).
- ZvZ: one tier, pro pace 8:05 (10880). Dropped: GM, 4 games reached it (fewer than 20); masters, 9 games reached it (fewer than 20); dia, 6 games reached it (fewer than 20); plat, 3 games reached it (fewer than 20); gold, 10 games reached it (fewer than 20); silver, 4 games reached it (fewer than 20).
- TvZ: plat 12:55 (17360), dia 10:53 (14640), pro 9:13 (12400). Dropped: GM, 17 games reached it (fewer than 20); masters, 18 games reached it (fewer than 20); gold, 12 games reached it (fewer than 20); silver, 5 games reached it (fewer than 20).
- PvZ: one tier, pro pace 9:31 (12800). Dropped: GM, 10 games reached it (fewer than 20); masters, 12 games reached it (fewer than 20); dia, 4 games reached it (fewer than 20); plat, 12 games reached it (fewer than 20); gold, 14 games reached it (fewer than 20); silver, 5 games reached it (fewer than 20).
- TvT: one tier, masters/pro pace 10:35 (14240) (rule: fail 2/2, rho -0.56 (23); not written). Dropped: GM, 15 games reached it (fewer than 20); masters, its median 10:28 (14080) is not one sample (160 loops) later than pro 10:35 (14240), named in that tier; dia, 6 games reached it (fewer than 20); plat, 4 games reached it (fewer than 20); gold, 10 games reached it (fewer than 20); silver, 8 games reached it (fewer than 20).
- TvP: one tier, pro pace 9:24 (12640) (rule: fail 1/4, rho -0.12 (38); not written). Dropped: GM, 11 games reached it (fewer than 20); masters, 10 games reached it (fewer than 20); dia, 13 games reached it (fewer than 20); plat, 18 games reached it (fewer than 20); gold, 12 games reached it (fewer than 20); silver, 12 games reached it (fewer than 20).
- PvT: masters 10:14 (13760), GM 10:00 (13440), pro 9:45 (13120) (rule: pass 0/3, rho -0.38 (36)). Dropped: dia, 8 games reached it (fewer than 20); plat, 11 games reached it (fewer than 20); gold, 15 games reached it (fewer than 20); silver, 11 games reached it (fewer than 20).
- PvP: one tier, pro pace 10:21 (13920) (rule: fail 0/0, rho -0.32 (33); not written). Dropped: GM, 6 games reached it (fewer than 20); masters, 2 games reached it (fewer than 20); dia, 10 games reached it (fewer than 20); plat, 9 games reached it (fewer than 20); gold, 8 games reached it (fewer than 20); silver, 8 games reached it (fewer than 20).

## 80 drones

Median of the games that reached it (k/n):

| league | All | ZvP | ZvT | ZvZ | TvZ | PvZ | TvT | TvP | PvT | PvP |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 11:54 (12/123) | 10:28 (7/46) | 11:54 (4/38) | 16:32 (1/39) | 13:37 (2/37) | 17:44 (2/40) | - (0/41) | 11:11 (2/70) | 9:31 (2/60) | 12:51 (3/43) |
| gold | 12:44 (13/145) | 12:58 (5/46) | 8:48 (6/44) | 10:07 (1/55) | 11:11 (1/42) | 10:28 (5/46) | 16:47 (2/38) | 19:02 (1/42) | 10:42 (2/46) | 10:14 (1/45) |
| plat | 11:11 (16/211) | 10:14 (5/65) | 12:15 (10/66) | 9:24 (1/80) | 10:35 (2/58) | 10:35 (7/68) | 9:45 (1/30) | 9:45 (1/54) | 14:02 (1/60) | 11:32 (1/68) |
| dia | 8:12 (11/241) | 7:51 (2/62) | 8:20 (9/75) | - (0/104) | 9:31 (1/74) | 9:17 (2/51) | 11:29 (2/34) | 14:06 (4/61) | 12:37 (3/58) | 10:57 (3/71) |
| masters | 9:10 (32/450) | 9:24 (6/33) | 9:02 (27/395) | - (0/22) | 11:18 (3/306) | 10:35 (2/35) | 11:04 (19/693) | 10:00 (2/333) | 10:57 (38/447) | 9:52 (1/28) |
| GM | 8:55 (37/474) | 8:48 (8/22) | 8:55 (54/430) | - (0/22) | 9:31 (3/545) | 10:50 (3/23) | 11:25 (55/965) | 13:05 (15/562) | 11:15 (88/440) | 11:04 (1/26) |
| pro | 7:58 (98/276) | 8:12 (46/110) | 7:51 (54/104) | - (0/62) | 10:00 (14/157) | 10:07 (21/182) | 10:35 (23/124) | 11:18 (8/233) | 10:50 (33/233) | 15:14 (5/262) |

Tier starts:

- All: masters 9:17 (12480), GM 9:02 (12160), pro 8:27 (11360). Dropped: dia, 11 games reached it (fewer than 20); plat, 16 games reached it (fewer than 20); gold, 13 games reached it (fewer than 20); silver, 12 games reached it (fewer than 20).
- ZvP: one tier, pro pace 8:12 (11040). Dropped: GM, 8 games reached it (fewer than 20); masters, 6 games reached it (fewer than 20); dia, 2 games reached it (fewer than 20); plat, 5 games reached it (fewer than 20); gold, 5 games reached it (fewer than 20); silver, 7 games reached it (fewer than 20).
- ZvT: masters 9:06 (12240), GM 8:59 (12080), pro 8:23 (11280). Dropped: dia, 9 games reached it (fewer than 20); plat, 10 games reached it (fewer than 20); gold, 6 games reached it (fewer than 20); silver, 4 games reached it (fewer than 20).
- ZvZ: not rated (no tier). Dropped: plat, 1 games reached it (fewer than 20); gold, 1 games reached it (fewer than 20); silver, 1 games reached it (fewer than 20).
- TvZ: not rated (no tier). Dropped: pro, 14 games reached it (fewer than 20); GM, 3 games reached it (fewer than 20); masters, 3 games reached it (fewer than 20); dia, 1 games reached it (fewer than 20); plat, 2 games reached it (fewer than 20); gold, 1 games reached it (fewer than 20); silver, 2 games reached it (fewer than 20).
- PvZ: one tier, pro pace 10:07 (13600). Dropped: GM, 3 games reached it (fewer than 20); masters, 2 games reached it (fewer than 20); dia, 2 games reached it (fewer than 20); plat, 7 games reached it (fewer than 20); gold, 5 games reached it (fewer than 20); silver, 2 games reached it (fewer than 20).
- TvT: GM 11:50 (15920), pro 11:00 (14800) (rule: fail 1/2, rho – (4); not written). Dropped: masters, 19 games reached it (fewer than 20); dia, 2 games reached it (fewer than 20); plat, 1 games reached it (fewer than 20); gold, 2 games reached it (fewer than 20).
- TvP: not rated (no tier) (rule: fail 0/0, rho – (6); not written). Dropped: pro, 8 games reached it (fewer than 20); GM, 15 games reached it (fewer than 20); masters, 2 games reached it (fewer than 20); dia, 4 games reached it (fewer than 20); plat, 1 games reached it (fewer than 20); gold, 1 games reached it (fewer than 20); silver, 2 games reached it (fewer than 20).
- PvT: masters/GM 11:27 (15400), pro 11:02 (14840) (rule: fail 0/2, rho – (1); not written). Dropped: masters, its median 10:57 (14720) is not one sample (160 loops) later than GM 11:15 (15120), named in that tier; dia, 3 games reached it (fewer than 20); plat, 1 games reached it (fewer than 20); gold, 2 games reached it (fewer than 20); silver, 2 games reached it (fewer than 20).
- PvP: not rated (no tier) (rule: fail 0/0, rho – (6); not written). Dropped: pro, 5 games reached it (fewer than 20); GM, 1 games reached it (fewer than 20); masters, 1 games reached it (fewer than 20); dia, 3 games reached it (fewer than 20); plat, 1 games reached it (fewer than 20); gold, 1 games reached it (fewer than 20); silver, 3 games reached it (fewer than 20).

## 200 supply

Median of the games that reached it (k/n):

| league | All | ZvP | ZvT | ZvZ | TvZ | PvZ | TvT | TvP | PvT | PvP |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| silver | 15:07 (13/123) | 16:04 (7/46) | 14:45 (5/38) | 15:07 (1/39) | 18:27 (3/37) | 17:08 (1/40) | 20:57 (1/41) | 13:12 (4/70) | 16:25 (2/60) | 14:10 (1/43) |
| gold | 13:48 (11/145) | 13:34 (7/46) | 17:15 (3/44) | 25:14 (1/55) | 13:27 (4/42) | 15:21 (5/46) | 16:40 (1/38) | 14:38 (3/42) | 11:54 (4/46) | 15:00 (1/45) |
| plat | 13:12 (14/211) | 13:12 (5/65) | 15:57 (9/66) | 10:28 (1/80) | 16:04 (4/58) | 12:58 (2/68) | 21:40 (1/30) | 13:34 (4/54) | 24:17 (2/60) | 15:28 (1/68) |
| dia | 12:15 (8/241) | 9:10 (1/62) | 13:12 (7/75) | 12:15 (1/104) | 12:01 (4/74) | 14:02 (1/51) | - (0/34) | 15:21 (3/61) | 15:28 (2/58) | 15:07 (1/71) |
| masters | 13:48 (17/450) | 15:00 (3/33) | 14:24 (23/395) | 10:42 (1/22) | 11:40 (5/306) | 15:42 (3/35) | 13:41 (21/693) | 12:58 (4/333) | 14:38 (25/447) | - (0/28) |
| GM | 10:57 (28/474) | 10:50 (6/22) | 11:47 (49/430) | 8:27 (1/22) | 12:37 (4/545) | 15:35 (1/23) | 14:24 (56/965) | 12:08 (3/562) | 14:52 (64/440) | 18:05 (2/26) |
| pro | 10:14 (93/276) | 10:28 (40/110) | 10:14 (42/104) | 10:07 (15/62) | 11:25 (20/157) | 13:27 (10/182) | 13:41 (19/124) | 12:22 (26/233) | 12:37 (23/233) | 13:20 (6/262) |

Tier starts:

- All: GM 11:18 (15200), pro 10:35 (14240). Dropped: masters, 17 games reached it (fewer than 20); dia, 8 games reached it (fewer than 20); plat, 14 games reached it (fewer than 20); gold, 11 games reached it (fewer than 20); silver, 13 games reached it (fewer than 20).
- ZvP: one tier, pro pace 10:28 (14080). Dropped: GM, 6 games reached it (fewer than 20); masters, 3 games reached it (fewer than 20); dia, 1 games reached it (fewer than 20); plat, 5 games reached it (fewer than 20); gold, 7 games reached it (fewer than 20); silver, 7 games reached it (fewer than 20).
- ZvT: masters 15:42 (21120), GM 13:05 (17600), pro 11:00 (14800). Dropped: dia, 7 games reached it (fewer than 20); plat, 9 games reached it (fewer than 20); gold, 3 games reached it (fewer than 20); silver, 5 games reached it (fewer than 20).
- ZvZ: not rated (no tier). Dropped: pro, 15 games reached it (fewer than 20); GM, 1 games reached it (fewer than 20); masters, 1 games reached it (fewer than 20); dia, 1 games reached it (fewer than 20); plat, 1 games reached it (fewer than 20); gold, 1 games reached it (fewer than 20); silver, 1 games reached it (fewer than 20).
- TvZ: one tier, pro pace 11:25 (15360). Dropped: GM, 4 games reached it (fewer than 20); masters, 5 games reached it (fewer than 20); dia, 4 games reached it (fewer than 20); plat, 4 games reached it (fewer than 20); gold, 4 games reached it (fewer than 20); silver, 3 games reached it (fewer than 20).
- PvZ: not rated (no tier). Dropped: pro, 10 games reached it (fewer than 20); GM, 1 games reached it (fewer than 20); masters, 3 games reached it (fewer than 20); dia, 1 games reached it (fewer than 20); plat, 2 games reached it (fewer than 20); gold, 5 games reached it (fewer than 20); silver, 1 games reached it (fewer than 20).
- TvT: one tier, masters/GM pace 14:24 (19360) (rule: fail 0/2, rho – (3); not written). Dropped: pro, 19 games reached it (fewer than 20); masters, its median 13:41 (18400) is not one sample (160 loops) later than GM 14:24 (19360), named in that tier; plat, 1 games reached it (fewer than 20); gold, 1 games reached it (fewer than 20); silver, 1 games reached it (fewer than 20).
- TvP: one tier, pro pace 12:22 (16640) (rule: fail 0/2, rho – (13); not written). Dropped: GM, 3 games reached it (fewer than 20); masters, 4 games reached it (fewer than 20); dia, 3 games reached it (fewer than 20); plat, 4 games reached it (fewer than 20); gold, 3 games reached it (fewer than 20); silver, 4 games reached it (fewer than 20).
- PvT: masters/GM 16:00 (21520), pro 13:45 (18480) (rule: fail 0/2, rho – (4); not written). Dropped: masters, its median 14:38 (19680) is not one sample (160 loops) later than GM 14:52 (20000), named in that tier; dia, 2 games reached it (fewer than 20); plat, 2 games reached it (fewer than 20); gold, 4 games reached it (fewer than 20); silver, 2 games reached it (fewer than 20).
- PvP: not rated (no tier) (rule: fail 0/0, rho – (4); not written). Dropped: pro, 6 games reached it (fewer than 20); GM, 2 games reached it (fewer than 20); dia, 1 games reached it (fewer than 20); plat, 1 games reached it (fewer than 20); gold, 1 games reached it (fewer than 20); silver, 1 games reached it (fewer than 20).
