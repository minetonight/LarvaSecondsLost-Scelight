# Milestone bands

Written by `benchmark-data/tools/milestone_bands.py` (`ant MILESTONE_BANDS`) on 2026-12-19. Do not edit by hand.

- Times per player-game: [milestone-times.csv](milestone-times.csv), the first `PlayerStats` loop at or above each milestone (`LarvaMilestoneCalculator`). Times are game clock m:ss (22.4 loops per second).
- Leagues: [MMR-Ranges](https://burnysc2.github.io/MMR-Ranges/) 1v1, season 69 (start 2026-11-10), as the larva bands (`benchmark-bands.md`). Pro: the elite corpus.
- Players: the primary Zerg of each replay in All, ZvP, ZvT and ZvZ; the ZvZ bucket also has the second Zerg of each ladder ZvZ, in the league of their own MMR. TvZ and PvZ: the Terran and Protoss players of the T/P list (Epic 23), in the league of their own MMR, games of 4:00 or more; their milestones count SCVs and probes.
- Method: median per league over the games that reached the milestone (`k/n` below); a tier starts halfway between its median and the median of the league below; the weakest tier half a step below its own median. A league needs 20 games that reached it, and its median must be at least one `PlayerStats` sample (160 loops, 7.1 s) later than the next kept league above it, else the league is dropped and named in that league's tier (`plat/dia`). One tier left: a pace, the slowest median of the leagues it names (`GM/pro pace 6:47`). No tier left: not rated (n/a).
- Band file used by the module: `LarvaSecondsLostExtMod/src/io/github/minetonight/larvasecondslostextmod/larva-milestone-bands.properties`.

## Player-games per league

| league | All | ZvP | ZvT | ZvZ | TvZ | PvZ | TvT | TvP | PvT | PvP |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| bronze | 0 | 0 | 0 | 0 | 0 | 1 | 0 | 0 | 0 | 0 |
| silver | 119 | 48 | 45 | 54 | 38 | 31 | 46 | 43 | 43 | 44 |
| gold | 103 | 36 | 31 | 56 | 30 | 42 | 45 | 45 | 40 | 38 |
| plat | 178 | 58 | 61 | 153 | 50 | 54 | 40 | 41 | 51 | 52 |
| dia | 290 | 85 | 93 | 215 | 82 | 72 | 40 | 42 | 43 | 46 |
| masters | 214 | 82 | 69 | 118 | 84 | 83 | 22 | 21 | 22 | 19 |
| GM | 286 | 89 | 99 | 181 | 82 | 78 | 37 | 40 | 38 | 19 |
| pro | 430 | 150 | 150 | 130 | 149 | 149 | 60 | 59 | 59 | 60 |

## 4 queens

Median of the games that reached it (k/n):

| league | All | ZvP | ZvT | ZvZ | TvZ | PvZ | TvT | TvP | PvT | PvP |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| bronze | - | - | - | - | - | - (0/1) | - | - | - | - |
| silver | 6:12 (67/119) | 6:38 (25/48) | 5:46 (31/45) | 7:19 (23/54) | - (0/38) | - (0/31) | - (0/46) | - (0/43) | - (0/43) | - (0/44) |
| gold | 5:32 (69/103) | 5:24 (33/36) | 5:25 (23/31) | 7:49 (20/56) | - (0/30) | - (0/42) | - (0/45) | - (0/45) | - (0/40) | - (0/38) |
| plat | 5:04 (112/178) | 4:59 (44/58) | 4:58 (53/61) | 5:57 (38/153) | - (0/50) | - (0/54) | - (0/40) | - (0/41) | - (0/51) | - (0/52) |
| dia | 4:46 (174/290) | 4:52 (62/85) | 4:27 (80/93) | 5:57 (65/215) | - (0/82) | - (0/72) | - (0/40) | - (0/42) | - (0/43) | - (0/46) |
| masters | 4:22 (155/214) | 4:22 (67/82) | 4:10 (62/69) | 6:05 (47/118) | 4:03 (1/84) | - (0/83) | - (0/22) | - (0/21) | - (0/22) | - (0/19) |
| GM | 4:04 (211/286) | 4:03 (70/89) | 3:57 (89/99) | 5:46 (100/181) | - (0/82) | 3:40 (1/78) | - (0/37) | - (0/40) | - (0/38) | - (0/19) |
| pro | 3:54 (370/430) | 3:49 (146/150) | 3:49 (140/150) | 6:22 (84/130) | - (0/149) | - (0/149) | - (0/60) | - (0/59) | - (0/59) | - (0/60) |

Tier starts:

- All: silver 6:32 (8786.5), gold 5:52 (7887.5), plat 5:18 (7129), dia 4:55 (6620.25), masters 4:34 (6145.75), GM 4:13 (5671), pro 3:59 (5359) (not written: queens are ranked in ZvT and ZvP only).
- ZvP: silver 7:15 (9765), gold 6:01 (8097), plat/dia 5:08 (6903.25), masters 4:37 (6207.25), GM 4:12 (5665.75), pro 3:56 (5298.25). Dropped: plat, its median 4:59 (6701.5) is not one sample (160 loops) later than dia 4:52 (6543.5), named in that tier.
- ZvT: silver 5:57 (8015), gold 5:36 (7529), plat 5:11 (6987.5), dia 4:43 (6343.75), masters 4:18 (5800.25), GM 4:03 (5465.5), pro 3:53 (5237).
- ZvZ: silver/gold 8:32 (11481.5), plat/dia/masters/GM/pro 7:05 (9536.5) (not written: queens are ranked in ZvT and ZvP only). Dropped: GM, its median 5:46 (7771.5) is not one sample (160 loops) later than pro 6:22 (8564), named in that tier; masters, its median 6:05 (8191) is not one sample (160 loops) later than pro 6:22 (8564), named in that tier; dia, its median 5:57 (8004) is not one sample (160 loops) later than pro 6:22 (8564), named in that tier; plat, its median 5:57 (8002) is not one sample (160 loops) later than pro 6:22 (8564), named in that tier; silver, its median 7:19 (9844) is not one sample (160 loops) later than gold 7:49 (10509), named in that tier.
- TvZ: not rated (no tier). Dropped: masters, 1 games reached it (fewer than 20).
- PvZ: not rated (no tier). Dropped: GM, 1 games reached it (fewer than 20).
- TvT: not rated (no tier) (rule: fail 0/0, rho – (0); not written).
- TvP: not rated (no tier) (rule: fail 0/0, rho – (0); not written).
- PvT: not rated (no tier) (rule: fail 0/0, rho – (0); not written).
- PvP: not rated (no tier) (rule: fail 0/0, rho – (0); not written).

## 44 drones

Median of the games that reached it (k/n):

| league | All | ZvP | ZvT | ZvZ | TvZ | PvZ | TvT | TvP | PvT | PvP |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| bronze | - | - | - | - | - | - (0/1) | - | - | - | - |
| silver | 7:08 (68/119) | 7:40 (24/48) | 6:29 (32/45) | 6:15 (24/54) | 7:01 (26/38) | 6:18 (13/31) | 8:02 (28/46) | 7:30 (11/43) | 6:50 (26/43) | 6:00 (22/44) |
| gold | 6:32 (63/103) | 6:57 (30/36) | 5:42 (20/31) | 7:01 (21/56) | 6:50 (20/30) | 6:32 (29/42) | 8:34 (27/45) | 7:15 (29/45) | 7:22 (23/40) | 7:05 (16/38) |
| plat | 5:57 (93/178) | 5:50 (38/58) | 5:50 (47/61) | 6:25 (23/153) | 6:47 (36/50) | 5:42 (39/54) | 7:44 (25/40) | 6:22 (24/41) | 5:32 (32/51) | 7:30 (11/52) |
| dia | 5:21 (171/290) | 5:14 (58/85) | 5:07 (77/93) | 6:11 (76/215) | 6:04 (67/82) | 5:14 (48/72) | 7:15 (24/40) | 6:18 (22/42) | 6:04 (33/43) | 7:12 (18/46) |
| masters | 5:00 (158/214) | 5:00 (68/82) | 5:00 (60/69) | 5:35 (53/118) | 5:42 (69/84) | 5:03 (70/83) | 6:36 (20/22) | 6:11 (17/21) | 5:39 (18/22) | 5:28 (11/19) |
| GM | 4:45 (212/286) | 4:45 (63/89) | 4:38 (89/99) | 5:07 (109/181) | 5:28 (73/82) | 4:49 (60/78) | 6:11 (34/37) | 5:42 (31/40) | 5:14 (30/38) | 5:46 (10/19) |
| pro | 4:38 (383/430) | 4:38 (146/150) | 4:31 (138/150) | 4:52 (99/130) | 5:14 (141/149) | 4:45 (144/149) | 6:04 (50/60) | 5:42 (48/59) | 5:07 (54/59) | 6:15 (24/60) |

Tier starts:

- All: silver 7:26 (10000), gold 6:50 (9200), plat 6:15 (8400), dia 5:39 (7600), masters 5:10 (6960), GM 4:52 (6560), pro 4:42 (6320).
- ZvP: silver 8:02 (10800), gold 7:19 (9840), plat 6:23 (8600), dia 5:32 (7440), masters 5:07 (6880), GM 4:52 (6560), pro 4:42 (6320).
- ZvT: silver 6:48 (9160), gold/plat 6:09 (8280), dia 5:28 (7360), masters 5:03 (6800), GM 4:49 (6480), pro 4:35 (6160). Dropped: gold, its median 5:42 (7680) is not one sample (160 loops) later than plat 5:50 (7840), named in that tier.
- ZvZ: silver/gold 7:19 (9840), plat 6:43 (9040), dia 6:18 (8480), masters 5:53 (7920), GM 5:21 (7200), pro 5:00 (6720). Dropped: silver, its median 6:15 (8400) is not one sample (160 loops) later than gold 7:01 (9440), named in that tier.
- TvZ: silver 7:08 (9600), gold/plat 6:54 (9280), dia 6:25 (8640), masters 5:53 (7920), GM 5:35 (7520), pro 5:21 (7200). Dropped: gold, its median 6:50 (9200) is not one sample (160 loops) later than plat 6:47 (9120), named in that tier.
- PvZ: gold 6:57 (9360), plat 6:07 (8240), dia 5:28 (7360), masters 5:08 (6920), GM/pro 4:54 (6600). Dropped: GM, its median 4:49 (6480) is not one sample (160 loops) later than pro 4:45 (6400), named in that tier; silver, 13 games reached it (fewer than 20).
- TvT: silver/gold 8:59 (12080), plat 8:09 (10960), dia 7:30 (10080), masters 6:56 (9320), GM 6:23 (8600), pro 6:07 (8240) (rule: pass 1/6, rho -0.47 (158)). Dropped: silver, its median 8:02 (10800) is not one sample (160 loops) later than gold 8:34 (11520), named in that tier.
- TvP: gold 7:44 (10400), plat/dia 6:47 (9120), GM/pro 6:00 (8080) (rule: pass 1/4, rho -0.53 (134)). Dropped: GM, its median 5:42 (7680) is not one sample (160 loops) later than pro 5:42 (7680), named in that tier; masters, 17 games reached it (fewer than 20); plat, its median 6:22 (8560) is not one sample (160 loops) later than dia 6:18 (8480), named in that tier; silver, 11 games reached it (fewer than 20).
- PvT: silver/gold 8:02 (10800), plat/dia 6:43 (9040), GM 5:39 (7600), pro 5:10 (6960) (rule: fail 2/5, rho -0.42 (162); not written). Dropped: masters, 18 games reached it (fewer than 20); plat, its median 5:32 (7440) is not one sample (160 loops) later than dia 6:04 (8160), named in that tier; silver, its median 6:50 (9200) is not one sample (160 loops) later than gold 7:22 (9920), named in that tier.
- PvP: one tier, silver/pro pace 6:15 (8400) (rule: fail 1/1, rho -0.10 (88); not written). Dropped: GM, 10 games reached it (fewer than 20); masters, 11 games reached it (fewer than 20); dia, 18 games reached it (fewer than 20); plat, 11 games reached it (fewer than 20); gold, 16 games reached it (fewer than 20); silver, its median 6:00 (8080) is not one sample (160 loops) later than pro 6:15 (8400), named in that tier.

## 6 queens

Median of the games that reached it (k/n):

| league | All | ZvP | ZvT | ZvZ | TvZ | PvZ | TvT | TvP | PvT | PvP |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| bronze | - | - | - | - | - | - (0/1) | - | - | - | - |
| silver | 10:13 (37/119) | 10:19 (12/48) | 10:13 (21/45) | 12:02 (8/54) | - (0/38) | - (0/31) | - (0/46) | - (0/43) | - (0/43) | - (0/44) |
| gold | 9:32 (47/103) | 8:37 (25/36) | 9:20 (12/31) | 10:43 (14/56) | - (0/30) | - (0/42) | - (0/45) | - (0/45) | - (0/40) | - (0/38) |
| plat | 7:20 (64/178) | 7:41 (19/58) | 7:07 (40/61) | 8:27 (16/153) | - (0/50) | - (0/54) | - (0/40) | - (0/41) | - (0/51) | - (0/52) |
| dia | 6:07 (110/290) | 6:54 (31/85) | 5:32 (67/93) | 8:18 (27/215) | - (0/82) | - (0/72) | - (0/40) | - (0/42) | - (0/43) | - (0/46) |
| masters | 5:16 (93/214) | 5:33 (42/82) | 5:00 (45/69) | 7:38 (16/118) | 4:41 (1/84) | - (0/83) | - (0/22) | - (0/21) | - (0/22) | - (0/19) |
| GM | 5:04 (152/286) | 5:25 (57/89) | 4:53 (78/99) | 6:50 (38/181) | - (0/82) | 4:23 (1/78) | - (0/37) | - (0/40) | - (0/38) | - (0/19) |
| pro | 4:48 (298/430) | 4:40 (138/150) | 4:38 (130/150) | 7:39 (30/130) | - (0/149) | - (0/149) | - (0/60) | - (0/59) | - (0/59) | - (0/60) |

Tier starts:

- All: silver 10:33 (14195.5), gold 9:52 (13274.5), plat 8:26 (11338.75), dia 6:43 (9047.5), masters 5:41 (7659.75), GM 5:10 (6954.25), pro 4:56 (6644.25) (not written: queens are ranked in ZvT and ZvP only).
- ZvP: gold 9:28 (12745), dia 7:45 (10435), masters 6:13 (8371.25), GM 5:29 (7371.25), pro 5:02 (6785.75). Dropped: plat, 19 games reached it (fewer than 20); silver, 12 games reached it (fewer than 20).
- ZvT: silver 11:45 (15809.5), plat 8:40 (11660.5), dia 6:20 (8514.5), masters 5:16 (7087.5), GM 4:56 (6650.5), pro 4:46 (6408). Dropped: gold, 12 games reached it (fewer than 20).
- ZvZ: dia 8:38 (11613.5), GM/pro 7:58 (10726.5) (not written: queens are ranked in ZvT and ZvP only). Dropped: GM, its median 6:50 (9200) is not one sample (160 loops) later than pro 7:39 (10283), named in that tier; masters, 16 games reached it (fewer than 20); plat, 16 games reached it (fewer than 20); gold, 14 games reached it (fewer than 20); silver, 8 games reached it (fewer than 20).
- TvZ: not rated (no tier). Dropped: masters, 1 games reached it (fewer than 20).
- PvZ: not rated (no tier). Dropped: GM, 1 games reached it (fewer than 20).
- TvT: not rated (no tier) (rule: fail 0/0, rho – (0); not written).
- TvP: not rated (no tier) (rule: fail 0/0, rho – (0); not written).
- PvT: not rated (no tier) (rule: fail 0/0, rho – (0); not written).
- PvP: not rated (no tier) (rule: fail 0/0, rho – (0); not written).

## 55 drones

Median of the games that reached it (k/n):

| league | All | ZvP | ZvT | ZvZ | TvZ | PvZ | TvT | TvP | PvT | PvP |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| bronze | - | - | - | - | - | - (0/1) | - | - | - | - |
| silver | 8:12 (53/119) | 7:44 (14/48) | 8:41 (31/45) | 8:41 (17/54) | 9:24 (19/38) | 8:37 (6/31) | 10:28 (15/46) | 8:41 (5/43) | 9:10 (16/43) | 8:20 (17/44) |
| gold | 7:58 (38/103) | 8:27 (20/36) | 6:54 (16/31) | 8:41 (6/56) | 9:52 (17/30) | 8:34 (19/42) | 10:28 (19/45) | 8:55 (14/45) | 9:10 (16/40) | 9:31 (8/38) |
| plat | 8:34 (51/178) | 6:47 (14/58) | 9:10 (35/61) | 9:24 (11/153) | 8:55 (25/50) | 7:15 (17/54) | 10:07 (15/40) | 9:45 (20/41) | 8:34 (25/51) | 9:31 (9/52) |
| dia | 6:50 (110/290) | 6:36 (34/85) | 7:01 (64/93) | 7:15 (29/215) | 7:51 (51/82) | 6:47 (33/72) | 9:27 (22/40) | 8:41 (18/42) | 7:47 (22/43) | 8:55 (13/46) |
| masters | 6:11 (133/214) | 6:07 (60/82) | 6:04 (55/69) | 7:19 (34/118) | 7:01 (60/84) | 6:25 (60/83) | 7:51 (13/22) | 8:12 (7/21) | 6:54 (15/22) | 7:01 (8/19) |
| GM | 5:50 (181/286) | 5:39 (58/89) | 5:42 (82/99) | 6:18 (75/181) | 6:40 (56/82) | 5:57 (47/78) | 7:22 (22/37) | 7:51 (17/40) | 7:01 (24/38) | 6:25 (7/19) |
| pro | 5:21 (349/430) | 5:21 (143/150) | 5:21 (130/150) | 5:50 (76/130) | 6:18 (126/149) | 5:50 (142/149) | 7:44 (39/60) | 7:51 (35/59) | 6:18 (41/59) | 6:54 (12/60) |

Tier starts:

- All: silver/gold/plat 9:26 (12680), dia 7:42 (10360), masters 6:31 (8760), GM 6:00 (8080), pro 5:35 (7520). Dropped: gold, its median 7:58 (10720) is not one sample (160 loops) later than plat 8:34 (11520), named in that tier; silver, its median 8:12 (11040) is not one sample (160 loops) later than plat 8:34 (11520), named in that tier.
- ZvP: gold 9:22 (12600), dia 7:31 (10120), masters 6:22 (8560), GM 5:53 (7920), pro 5:30 (7400). Dropped: plat, 14 games reached it (fewer than 20); silver, 14 games reached it (fewer than 20).
- ZvT: silver/plat 10:14 (13760), dia 8:05 (10880), masters 6:32 (8800), GM 5:53 (7920), pro 5:32 (7440). Dropped: gold, 16 games reached it (fewer than 20); silver, its median 8:41 (11680) is not one sample (160 loops) later than plat 9:10 (12320), named in that tier.
- ZvZ: dia/masters 7:49 (10522.5), GM 6:48 (9157.5), pro 6:04 (8157.5). Dropped: dia, its median 7:15 (9760) is not one sample (160 loops) later than masters 7:19 (9840), named in that tier; plat, 11 games reached it (fewer than 20); gold, 6 games reached it (fewer than 20); silver, 17 games reached it (fewer than 20).
- TvZ: plat 9:27 (12720), dia 8:23 (11280), masters 7:26 (10000), GM 6:50 (9200), pro 6:29 (8720). Dropped: gold, 17 games reached it (fewer than 20); silver, 19 games reached it (fewer than 20).
- PvZ: dia 6:57 (9360), masters 6:36 (8880), GM 6:11 (8320), pro 5:53 (7920). Dropped: plat, 17 games reached it (fewer than 20); gold, 19 games reached it (fewer than 20); silver, 6 games reached it (fewer than 20).
- TvT: dia 10:19 (13880), GM/pro 8:36 (11560) (rule: pass 1/2, rho -0.59 (106)). Dropped: GM, its median 7:22 (9920) is not one sample (160 loops) later than pro 7:44 (10400), named in that tier; masters, 13 games reached it (fewer than 20); plat, 15 games reached it (fewer than 20); gold, 19 games reached it (fewer than 20); silver, 15 games reached it (fewer than 20).
- TvP: plat 10:42 (14400), pro 8:48 (11840) (rule: fail 0/1, rho -0.35 (81); not written). Dropped: GM, 17 games reached it (fewer than 20); masters, 7 games reached it (fewer than 20); dia, 18 games reached it (fewer than 20); gold, 14 games reached it (fewer than 20); silver, 5 games reached it (fewer than 20).
- PvT: plat 8:57 (12040), dia 8:11 (11000), GM 7:24 (9960), pro 6:40 (8960) (rule: pass 0/3, rho -0.54 (118)). Dropped: masters, 15 games reached it (fewer than 20); gold, 16 games reached it (fewer than 20); silver, 16 games reached it (fewer than 20).
- PvP: not rated (no tier) (rule: fail 0/0, rho -0.33 (62); not written). Dropped: pro, 12 games reached it (fewer than 20); GM, 7 games reached it (fewer than 20); masters, 8 games reached it (fewer than 20); dia, 13 games reached it (fewer than 20); plat, 9 games reached it (fewer than 20); gold, 8 games reached it (fewer than 20); silver, 17 games reached it (fewer than 20).

## 100 supply

Median of the games that reached it (k/n):

| league | All | ZvP | ZvT | ZvZ | TvZ | PvZ | TvT | TvP | PvT | PvP |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| bronze | - | - | - | - | - | - (0/1) | - | - | - | - |
| silver | 8:23 (60/119) | 8:20 (19/48) | 9:20 (32/45) | 7:51 (20/54) | 9:45 (28/38) | 9:02 (11/31) | 10:21 (28/46) | 9:31 (15/43) | 10:00 (17/43) | 8:41 (20/44) |
| gold | 8:41 (59/103) | 8:34 (30/36) | 8:48 (17/31) | 8:55 (19/56) | 8:41 (22/30) | 8:59 (26/42) | 10:35 (29/45) | 7:55 (26/45) | 8:20 (20/40) | 8:55 (13/38) |
| plat | 8:34 (81/178) | 7:33 (30/58) | 9:10 (42/61) | 8:05 (28/153) | 8:27 (34/50) | 7:37 (23/54) | 9:52 (22/40) | 7:51 (24/41) | 7:44 (29/51) | 8:48 (11/52) |
| dia | 7:30 (149/290) | 7:30 (43/85) | 7:37 (70/93) | 7:22 (70/215) | 7:37 (69/82) | 7:47 (40/72) | 8:34 (23/40) | 7:47 (22/42) | 7:44 (26/43) | 8:27 (15/46) |
| masters | 7:01 (154/214) | 7:01 (67/82) | 7:01 (56/69) | 7:30 (51/118) | 7:15 (62/84) | 7:12 (66/83) | 7:55 (14/22) | 7:22 (14/21) | 7:30 (13/22) | 7:30 (11/19) |
| GM | 6:47 (198/286) | 6:40 (62/89) | 6:47 (82/99) | 7:01 (103/181) | 7:01 (64/82) | 7:01 (50/78) | 7:19 (22/37) | 7:08 (27/40) | 7:30 (23/38) | 7:33 (8/19) |
| pro | 6:11 (384/430) | 6:18 (147/150) | 6:11 (137/150) | 6:07 (100/130) | 6:40 (133/149) | 6:47 (139/149) | 7:58 (39/60) | 6:54 (42/59) | 7:08 (36/59) | 8:09 (22/60) |

Tier starts:

- All: silver/gold 8:45 (11760), plat 8:37 (11600), dia 8:02 (10800), masters 7:15 (9760), GM 6:54 (9280), pro 6:29 (8720). Dropped: silver, its median 8:23 (11280) is not one sample (160 loops) later than gold 8:41 (11680), named in that tier.
- ZvP: gold 9:06 (12240), plat/dia 8:02 (10800), masters 7:15 (9760), GM 6:50 (9200), pro 6:29 (8720). Dropped: plat, its median 7:33 (10160) is not one sample (160 loops) later than dia 7:30 (10080), named in that tier; silver, 19 games reached it (fewer than 20).
- ZvT: silver 9:26 (12680), plat 9:15 (12440), dia 8:23 (11280), masters 7:19 (9840), GM 6:54 (9280), pro 6:29 (8720). Dropped: gold, 17 games reached it (fewer than 20).
- ZvZ: silver/plat 8:23 (11280), dia/masters 7:47 (10480), GM 7:15 (9760), pro 6:34 (8840). Dropped: dia, its median 7:22 (9920) is not one sample (160 loops) later than masters 7:30 (10080), named in that tier; gold, 19 games reached it (fewer than 20); silver, its median 7:51 (10560) is not one sample (160 loops) later than plat 8:05 (10880), named in that tier.
- TvZ: silver 10:17 (13840), gold 9:13 (12400), plat 8:34 (11520), dia 8:02 (10800), masters 7:26 (10000), GM 7:08 (9600), pro 6:50 (9200).
- PvZ: gold 9:35 (12880), plat/dia 8:23 (11280), masters 7:30 (10080), GM 7:06 (9560), pro 6:54 (9280). Dropped: plat, its median 7:37 (10240) is not one sample (160 loops) later than dia 7:47 (10480), named in that tier; silver, 11 games reached it (fewer than 20).
- TvT: silver/gold 10:57 (14720), plat 10:14 (13760), dia 9:13 (12400), GM/pro 8:16 (11120) (rule: fail 2/5, rho -0.52 (138); not written). Dropped: GM, its median 7:19 (9840) is not one sample (160 loops) later than pro 7:58 (10720), named in that tier; masters, 14 games reached it (fewer than 20); silver, its median 10:21 (13920) is not one sample (160 loops) later than gold 10:35 (14240), named in that tier.
- TvP: gold 7:58 (10720), plat/dia 7:51 (10560), GM 7:28 (10040), pro 7:01 (9440) (rule: pass 0/4, rho -0.54 (128)). Dropped: masters, 14 games reached it (fewer than 20); plat, its median 7:51 (10560) is not one sample (160 loops) later than dia 7:47 (10480), named in that tier; silver, 15 games reached it (fewer than 20).
- PvT: gold 8:37 (11600), plat/dia 8:02 (10800), GM 7:37 (10240), pro 7:19 (9840) (rule: pass 1/4, rho -0.45 (128)). Dropped: masters, 13 games reached it (fewer than 20); plat, its median 7:44 (10400) is not one sample (160 loops) later than dia 7:44 (10400), named in that tier; silver, 17 games reached it (fewer than 20).
- PvP: silver 8:57 (12040), pro 8:25 (11320) (rule: fail 0/1, rho -0.47 (78); not written). Dropped: GM, 8 games reached it (fewer than 20); masters, 11 games reached it (fewer than 20); dia, 15 games reached it (fewer than 20); plat, 11 games reached it (fewer than 20); gold, 13 games reached it (fewer than 20).

## 66 drones

Median of the games that reached it (k/n):

| league | All | ZvP | ZvT | ZvZ | TvZ | PvZ | TvT | TvP | PvT | PvP |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| bronze | - | - | - | - | - | - (0/1) | - | - | - | - |
| silver | 10:00 (32/119) | 9:06 (10/48) | 10:21 (18/45) | 10:07 (9/54) | 11:00 (10/38) | 10:35 (3/31) | 12:19 (4/46) | 9:52 (3/43) | 10:28 (7/43) | 9:02 (10/44) |
| gold | 10:57 (23/103) | 10:28 (13/36) | 10:57 (9/31) | 10:14 (4/56) | 12:40 (10/30) | 9:17 (11/42) | 12:58 (12/45) | 9:38 (6/45) | 12:15 (4/40) | 11:11 (6/38) |
| plat | 10:50 (33/178) | 9:31 (9/58) | 11:54 (22/61) | 10:10 (8/153) | 9:45 (14/50) | 9:10 (7/54) | 11:54 (9/40) | 9:31 (9/41) | 12:22 (7/51) | 11:32 (5/52) |
| dia | 8:12 (71/290) | 7:55 (22/85) | 8:27 (45/93) | 7:22 (13/215) | 9:02 (29/82) | 8:05 (21/72) | 10:50 (15/40) | 10:00 (11/42) | 10:21 (9/43) | 9:31 (6/46) |
| masters | 7:15 (97/214) | 7:01 (41/82) | 7:30 (45/69) | 9:13 (18/118) | 8:27 (51/84) | 7:30 (44/83) | 9:52 (9/22) | 10:57 (5/21) | 8:41 (7/22) | 8:48 (6/19) |
| GM | 6:47 (128/286) | 6:40 (43/89) | 7:01 (69/99) | 6:47 (31/181) | 7:58 (41/82) | 6:47 (40/78) | 8:30 (10/37) | 8:55 (11/40) | 9:24 (10/38) | 7:22 (3/19) |
| pro | 6:18 (297/430) | 6:18 (126/150) | 6:18 (123/150) | 6:43 (48/130) | 7:15 (100/149) | 6:47 (117/149) | 9:02 (22/60) | 8:55 (21/59) | 8:34 (31/59) | 9:02 (2/60) |

Tier starts:

- All: silver/gold 11:00 (14800), plat 10:53 (14640), dia 9:31 (12800), masters 7:44 (10400), GM 7:01 (9440), pro 6:32 (8800). Dropped: silver, its median 10:00 (13440) is not one sample (160 loops) later than gold 10:57 (14720), named in that tier.
- ZvP: dia 8:21 (11240), masters 7:28 (10040), GM 6:50 (9200), pro 6:29 (8720). Dropped: plat, 9 games reached it (fewer than 20); gold, 13 games reached it (fewer than 20); silver, 10 games reached it (fewer than 20).
- ZvT: plat 13:37 (18320), dia 10:10 (13680), masters 7:58 (10720), GM 7:15 (9760), pro 6:40 (8960). Dropped: gold, 9 games reached it (fewer than 20); silver, 18 games reached it (fewer than 20).
- ZvZ: one tier, GM/pro pace 6:47 (9120). Dropped: GM, its median 6:47 (9120) is not one sample (160 loops) later than pro 6:43 (9040), named in that tier; masters, 18 games reached it (fewer than 20); dia, 13 games reached it (fewer than 20); plat, 8 games reached it (fewer than 20); gold, 4 games reached it (fewer than 20); silver, 9 games reached it (fewer than 20).
- TvZ: dia 9:20 (12560), masters 8:45 (11760), GM 8:12 (11040), pro 7:37 (10240). Dropped: plat, 14 games reached it (fewer than 20); gold, 10 games reached it (fewer than 20); silver, 10 games reached it (fewer than 20).
- PvZ: dia 8:23 (11280), masters 7:47 (10480), GM/pro 7:08 (9600). Dropped: GM, its median 6:47 (9120) is not one sample (160 loops) later than pro 6:47 (9120), named in that tier; plat, 7 games reached it (fewer than 20); gold, 11 games reached it (fewer than 20); silver, 3 games reached it (fewer than 20).
- TvT: one tier, pro pace 9:02 (12160) (rule: fail 0/0, rho -0.64 (59); not written). Dropped: GM, 10 games reached it (fewer than 20); masters, 9 games reached it (fewer than 20); dia, 15 games reached it (fewer than 20); plat, 9 games reached it (fewer than 20); gold, 12 games reached it (fewer than 20); silver, 4 games reached it (fewer than 20).
- TvP: one tier, pro pace 8:55 (12000) (rule: fail 0/0, rho -0.23 (45); not written). Dropped: GM, 11 games reached it (fewer than 20); masters, 5 games reached it (fewer than 20); dia, 11 games reached it (fewer than 20); plat, 9 games reached it (fewer than 20); gold, 6 games reached it (fewer than 20); silver, 3 games reached it (fewer than 20).
- PvT: one tier, pro pace 8:34 (11520) (rule: fail 0/0, rho -0.47 (44); not written). Dropped: GM, 10 games reached it (fewer than 20); masters, 7 games reached it (fewer than 20); dia, 9 games reached it (fewer than 20); plat, 7 games reached it (fewer than 20); gold, 4 games reached it (fewer than 20); silver, 7 games reached it (fewer than 20).
- PvP: not rated (no tier) (rule: fail 0/0, rho -0.15 (36); not written). Dropped: pro, 2 games reached it (fewer than 20); GM, 3 games reached it (fewer than 20); masters, 6 games reached it (fewer than 20); dia, 6 games reached it (fewer than 20); plat, 5 games reached it (fewer than 20); gold, 6 games reached it (fewer than 20); silver, 10 games reached it (fewer than 20).

## 150 supply

Median of the games that reached it (k/n):

| league | All | ZvP | ZvT | ZvZ | TvZ | PvZ | TvT | TvP | PvT | PvP |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| bronze | - | - | - | - | - | - (0/1) | - | - | - | - |
| silver | 12:01 (42/119) | 11:47 (10/48) | 12:22 (25/45) | 10:00 (12/54) | 14:38 (18/38) | 14:52 (5/31) | 15:14 (15/46) | 13:34 (6/43) | 12:22 (9/43) | 12:05 (10/44) |
| gold | 11:18 (39/103) | 10:57 (22/36) | 11:15 (14/31) | 13:41 (6/56) | 11:47 (14/30) | 12:01 (15/42) | 12:51 (13/45) | 10:21 (9/45) | 12:01 (11/40) | 13:12 (9/38) |
| plat | 11:47 (31/178) | 9:31 (8/58) | 12:22 (21/61) | 9:49 (6/153) | 11:25 (21/50) | 12:08 (7/54) | 12:44 (14/40) | 10:35 (17/41) | 10:21 (15/51) | 12:08 (8/52) |
| dia | 9:38 (83/290) | 9:02 (23/85) | 10:07 (43/93) | 9:45 (36/215) | 10:00 (46/82) | 10:35 (14/72) | 11:43 (18/40) | 10:53 (14/42) | 11:15 (12/43) | 11:22 (12/46) |
| masters | 9:02 (98/214) | 8:48 (42/82) | 9:10 (40/69) | 9:10 (31/118) | 9:45 (49/84) | 9:49 (32/83) | 11:54 (7/22) | 10:28 (7/21) | 10:35 (7/22) | 10:21 (3/19) |
| GM | 8:37 (138/286) | 8:48 (45/89) | 8:41 (57/99) | 8:20 (67/181) | 9:24 (41/82) | 9:24 (34/78) | 10:39 (10/37) | 9:49 (12/40) | 9:20 (10/38) | 8:41 (5/19) |
| pro | 7:51 (319/430) | 7:51 (127/150) | 7:58 (122/150) | 7:51 (70/130) | 8:27 (113/149) | 9:17 (95/149) | 10:35 (18/60) | 10:00 (27/59) | 9:52 (29/59) | 9:52 (5/60) |

Tier starts:

- All: silver 12:08 (16320), gold/plat 11:54 (16000), dia 10:42 (14400), masters 9:20 (12560), GM 8:50 (11880), pro 8:14 (11080). Dropped: gold, its median 11:18 (15200) is not one sample (160 loops) later than plat 11:47 (15840), named in that tier.
- ZvP: gold 11:54 (16000), dia 10:00 (13440), masters/GM 8:55 (12000), pro 8:20 (11200). Dropped: masters, its median 8:48 (11840) is not one sample (160 loops) later than GM 8:48 (11840), named in that tier; plat, 8 games reached it (fewer than 20); silver, 10 games reached it (fewer than 20).
- ZvT: silver/plat 13:30 (18160), dia 11:15 (15120), masters 9:38 (12960), GM 8:55 (12000), pro 8:20 (11200). Dropped: gold, 14 games reached it (fewer than 20); silver, its median 12:22 (16640) is not one sample (160 loops) later than plat 12:22 (16640), named in that tier.
- ZvZ: dia 10:03 (13520), masters 9:27 (12720), GM 8:45 (11760), pro 8:05 (10880). Dropped: plat, 6 games reached it (fewer than 20); gold, 6 games reached it (fewer than 20); silver, 12 games reached it (fewer than 20).
- TvZ: plat 12:08 (16320), dia 10:42 (14400), masters 9:52 (13280), GM 9:35 (12880), pro 8:55 (12000). Dropped: gold, 14 games reached it (fewer than 20); silver, 18 games reached it (fewer than 20).
- PvZ: masters 10:01 (13480), GM 9:36 (12920), pro 9:20 (12560). Dropped: dia, 14 games reached it (fewer than 20); plat, 7 games reached it (fewer than 20); gold, 15 games reached it (fewer than 20); silver, 5 games reached it (fewer than 20).
- TvT: not rated (no tier) (rule: fail 0/0, rho -0.58 (77); not written). Dropped: pro, 18 games reached it (fewer than 20); GM, 10 games reached it (fewer than 20); masters, 7 games reached it (fewer than 20); dia, 18 games reached it (fewer than 20); plat, 14 games reached it (fewer than 20); gold, 13 games reached it (fewer than 20); silver, 15 games reached it (fewer than 20).
- TvP: one tier, pro pace 10:00 (13440) (rule: fail 0/0, rho -0.35 (65); not written). Dropped: GM, 12 games reached it (fewer than 20); masters, 7 games reached it (fewer than 20); dia, 14 games reached it (fewer than 20); plat, 17 games reached it (fewer than 20); gold, 9 games reached it (fewer than 20); silver, 6 games reached it (fewer than 20).
- PvT: one tier, pro pace 9:52 (13280) (rule: fail 0/0, rho -0.52 (64); not written). Dropped: GM, 10 games reached it (fewer than 20); masters, 7 games reached it (fewer than 20); dia, 12 games reached it (fewer than 20); plat, 15 games reached it (fewer than 20); gold, 11 games reached it (fewer than 20); silver, 9 games reached it (fewer than 20).
- PvP: not rated (no tier) (rule: fail 0/0, rho -0.45 (47); not written). Dropped: pro, 5 games reached it (fewer than 20); GM, 5 games reached it (fewer than 20); masters, 3 games reached it (fewer than 20); dia, 12 games reached it (fewer than 20); plat, 8 games reached it (fewer than 20); gold, 9 games reached it (fewer than 20); silver, 10 games reached it (fewer than 20).

## 80 drones

Median of the games that reached it (k/n):

| league | All | ZvP | ZvT | ZvZ | TvZ | PvZ | TvT | TvP | PvT | PvP |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| bronze | - | - | - | - | - | - (0/1) | - | - | - | - |
| silver | 11:43 (14/119) | 10:03 (6/48) | 13:34 (7/45) | 19:31 (1/54) | 10:28 (4/38) | 11:40 (1/31) | 15:14 (1/46) | 11:11 (3/43) | 21:00 (2/43) | 12:51 (3/44) |
| gold | 8:48 (5/103) | 8:48 (1/36) | 9:20 (4/31) | 18:41 (1/56) | 13:55 (1/30) | 9:06 (6/42) | 11:04 (2/45) | 10:42 (2/45) | - (0/40) | - (0/38) |
| plat | 13:27 (10/178) | 10:50 (2/58) | 15:00 (7/61) | 9:24 (1/153) | 16:54 (1/50) | 10:57 (4/54) | 14:10 (5/40) | 11:40 (1/41) | - (0/51) | - (0/52) |
| dia | 9:52 (27/290) | 10:21 (7/85) | 9:35 (18/93) | 9:42 (4/215) | 10:50 (5/82) | 9:17 (9/72) | 14:06 (4/40) | 12:40 (4/42) | - (0/43) | 10:46 (2/46) |
| masters | 9:20 (46/214) | 8:52 (20/82) | 9:20 (24/69) | 11:04 (2/118) | 9:38 (9/84) | 10:35 (11/83) | 12:40 (4/22) | - (0/21) | 10:28 (3/22) | 9:52 (1/19) |
| GM | 8:34 (56/286) | 8:34 (25/89) | 8:23 (30/99) | 13:30 (2/181) | 9:42 (12/82) | 9:10 (12/78) | 9:45 (1/37) | 12:58 (1/40) | 10:28 (2/38) | - (0/19) |
| pro | 7:58 (169/430) | 7:55 (80/150) | 8:05 (87/150) | 7:55 (2/130) | 9:38 (59/149) | 9:20 (50/149) | 11:04 (4/60) | 10:32 (2/59) | 10:50 (22/59) | 15:14 (1/60) |

Tier starts:

- All: dia 10:08 (13640), masters 9:36 (12920), GM 8:57 (12040), pro 8:16 (11120). Dropped: plat, 10 games reached it (fewer than 20); gold, 5 games reached it (fewer than 20); silver, 14 games reached it (fewer than 20).
- ZvP: masters 9:01 (12120), GM 8:43 (11720), pro 8:14 (11080). Dropped: dia, 7 games reached it (fewer than 20); plat, 2 games reached it (fewer than 20); gold, 1 games reached it (fewer than 20); silver, 6 games reached it (fewer than 20).
- ZvT: masters 9:49 (13200), GM 8:52 (11920), pro 8:14 (11080). Dropped: dia, 18 games reached it (fewer than 20); plat, 7 games reached it (fewer than 20); gold, 4 games reached it (fewer than 20); silver, 7 games reached it (fewer than 20).
- ZvZ: not rated (no tier). Dropped: pro, 2 games reached it (fewer than 20); GM, 2 games reached it (fewer than 20); masters, 2 games reached it (fewer than 20); dia, 4 games reached it (fewer than 20); plat, 1 games reached it (fewer than 20); gold, 1 games reached it (fewer than 20); silver, 1 games reached it (fewer than 20).
- TvZ: one tier, pro pace 9:38 (12960). Dropped: GM, 12 games reached it (fewer than 20); masters, 9 games reached it (fewer than 20); dia, 5 games reached it (fewer than 20); plat, 1 games reached it (fewer than 20); gold, 1 games reached it (fewer than 20); silver, 4 games reached it (fewer than 20).
- PvZ: one tier, pro pace 9:20 (12560). Dropped: GM, 12 games reached it (fewer than 20); masters, 11 games reached it (fewer than 20); dia, 9 games reached it (fewer than 20); plat, 4 games reached it (fewer than 20); gold, 6 games reached it (fewer than 20); silver, 1 games reached it (fewer than 20).
- TvT: not rated (no tier) (rule: fail 0/0, rho – (17); not written). Dropped: pro, 4 games reached it (fewer than 20); GM, 1 games reached it (fewer than 20); masters, 4 games reached it (fewer than 20); dia, 4 games reached it (fewer than 20); plat, 5 games reached it (fewer than 20); gold, 2 games reached it (fewer than 20); silver, 1 games reached it (fewer than 20).
- TvP: not rated (no tier) (rule: fail 0/0, rho – (11); not written). Dropped: pro, 2 games reached it (fewer than 20); GM, 1 games reached it (fewer than 20); dia, 4 games reached it (fewer than 20); plat, 1 games reached it (fewer than 20); gold, 2 games reached it (fewer than 20); silver, 3 games reached it (fewer than 20).
- PvT: one tier, pro pace 10:50 (14560) (rule: fail 0/0, rho – (7); not written). Dropped: GM, 2 games reached it (fewer than 20); masters, 3 games reached it (fewer than 20); silver, 2 games reached it (fewer than 20).
- PvP: not rated (no tier) (rule: fail 0/0, rho – (6); not written). Dropped: pro, 1 games reached it (fewer than 20); masters, 1 games reached it (fewer than 20); dia, 2 games reached it (fewer than 20); silver, 3 games reached it (fewer than 20).

## 200 supply

Median of the games that reached it (k/n):

| league | All | ZvP | ZvT | ZvZ | TvZ | PvZ | TvT | TvP | PvT | PvP |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| bronze | - | - | - | - | - | - (0/1) | - | - | - | - |
| silver | 15:00 (19/119) | 14:42 (6/48) | 15:07 (13/45) | 11:32 (1/54) | 17:40 (6/38) | 14:10 (1/31) | 27:12 (2/46) | 13:27 (2/43) | 37:30 (1/43) | 14:10 (1/44) |
| gold | 13:34 (14/103) | 13:20 (7/36) | 15:14 (7/31) | - (0/56) | 13:27 (5/30) | 12:44 (3/42) | 15:28 (4/45) | 13:05 (3/45) | - (0/40) | 15:00 (1/38) |
| plat | 15:28 (11/178) | 11:40 (1/58) | 15:32 (10/61) | 11:29 (2/153) | 16:04 (4/50) | - (0/54) | 17:44 (4/40) | 13:16 (6/41) | 13:34 (3/51) | 16:07 (2/52) |
| dia | 13:09 (20/290) | 12:15 (6/85) | 13:23 (14/93) | 10:00 (5/215) | 14:52 (11/82) | 14:02 (1/72) | 12:58 (5/40) | 13:20 (5/42) | 15:28 (1/43) | 15:07 (1/46) |
| masters | 12:08 (41/214) | 10:50 (14/82) | 12:22 (19/69) | 11:04 (9/118) | 13:41 (17/84) | 12:22 (8/83) | 15:21 (1/22) | 12:01 (3/21) | 15:35 (3/22) | - (0/19) |
| GM | 11:29 (52/286) | 10:57 (21/89) | 12:01 (23/99) | 12:19 (18/181) | 12:30 (11/82) | 14:17 (10/78) | 19:38 (1/37) | 12:55 (2/40) | 13:52 (2/38) | - (0/19) |
| pro | 10:00 (187/430) | 10:07 (82/150) | 10:00 (72/150) | 9:31 (33/130) | 12:01 (60/149) | 13:48 (31/149) | 12:15 (1/60) | 13:41 (11/59) | 12:44 (15/59) | 17:01 (1/60) |

Tier starts:

- All: dia 13:39 (18360), masters 12:38 (17000), GM 11:48 (15880), pro 10:44 (14440). Dropped: plat, 11 games reached it (fewer than 20); gold, 14 games reached it (fewer than 20); silver, 19 games reached it (fewer than 20).
- ZvP: GM 11:22 (15280), pro 10:32 (14160). Dropped: masters, 14 games reached it (fewer than 20); dia, 6 games reached it (fewer than 20); plat, 1 games reached it (fewer than 20); gold, 7 games reached it (fewer than 20); silver, 6 games reached it (fewer than 20).
- ZvT: GM 13:02 (17520), pro 11:00 (14800). Dropped: masters, 19 games reached it (fewer than 20); dia, 14 games reached it (fewer than 20); plat, 10 games reached it (fewer than 20); gold, 7 games reached it (fewer than 20); silver, 13 games reached it (fewer than 20).
- ZvZ: one tier, pro pace 9:31 (12800). Dropped: GM, 18 games reached it (fewer than 20); masters, 9 games reached it (fewer than 20); dia, 5 games reached it (fewer than 20); plat, 2 games reached it (fewer than 20); silver, 1 games reached it (fewer than 20).
- TvZ: one tier, pro pace 12:01 (16160). Dropped: GM, 11 games reached it (fewer than 20); masters, 17 games reached it (fewer than 20); dia, 11 games reached it (fewer than 20); plat, 4 games reached it (fewer than 20); gold, 5 games reached it (fewer than 20); silver, 6 games reached it (fewer than 20).
- PvZ: one tier, pro pace 13:48 (18560). Dropped: GM, 10 games reached it (fewer than 20); masters, 8 games reached it (fewer than 20); dia, 1 games reached it (fewer than 20); gold, 3 games reached it (fewer than 20); silver, 1 games reached it (fewer than 20).
- TvT: not rated (no tier) (rule: fail 0/0, rho – (17); not written). Dropped: pro, 1 games reached it (fewer than 20); GM, 1 games reached it (fewer than 20); masters, 1 games reached it (fewer than 20); dia, 5 games reached it (fewer than 20); plat, 4 games reached it (fewer than 20); gold, 4 games reached it (fewer than 20); silver, 2 games reached it (fewer than 20).
- TvP: not rated (no tier) (rule: fail 0/0, rho -0.23 (21); not written). Dropped: pro, 11 games reached it (fewer than 20); GM, 2 games reached it (fewer than 20); masters, 3 games reached it (fewer than 20); dia, 5 games reached it (fewer than 20); plat, 6 games reached it (fewer than 20); gold, 3 games reached it (fewer than 20); silver, 2 games reached it (fewer than 20).
- PvT: not rated (no tier) (rule: fail 0/0, rho – (10); not written). Dropped: pro, 15 games reached it (fewer than 20); GM, 2 games reached it (fewer than 20); masters, 3 games reached it (fewer than 20); dia, 1 games reached it (fewer than 20); plat, 3 games reached it (fewer than 20); silver, 1 games reached it (fewer than 20).
- PvP: not rated (no tier) (rule: fail 0/0, rho – (5); not written). Dropped: pro, 1 games reached it (fewer than 20); dia, 1 games reached it (fewer than 20); plat, 2 games reached it (fewer than 20); gold, 1 games reached it (fewer than 20); silver, 1 games reached it (fewer than 20).
