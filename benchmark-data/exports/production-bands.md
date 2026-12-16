# Production bands (T/P)

Written by `benchmark-data/tools/production_bands.py bands` (`ant PRODUCTION_BANDS`) on 2026-12-16. Do not edit by hand.

- Values per player-game: `benchmark-data/exports/production-dump.csv` (`LarvaProductionDumpCli --players-only`); 53 games left out (shorter than 4:00, or an 8-worker build). Leagues: MMR-Ranges 1v1 season 69; pro: the elite corpus.
- Only the rated set of S14 (F-24, [tp-ranking-research.md](tp-ranking-research.md)), provisional until the maintainer confirms the picks. Band file: `LarvaSecondsLostExtMod/src/hu/aleks/larvasecondslostextmod/larva-production-bands.properties`.

| Key | Dir | silver | gold | plat | dia | masters | GM | pro | Tier starts |
|---|---|---:|---:|---:|---:|---:|---:|---:|---|
| `workerprod.TVZ.EARLY` | ↑ | 641 (38) | 677 (30) | 695 (50) | 827 (82) | 882 (83) | 920 (82) | 945 (149) | silver 622, gold 659, plat 686, dia 761, masters 854, GM 901, pro 932 |
| `workerprod.TVZ.MID` | ↑ | 245 (32) | 280 (24) | 342 (40) | 375 (73) | 612 (75) | 545 (80) | 757 (146) | silver 228, gold 263, plat 311, dia 358, masters/GM 460, pro 651 |
| `workerprod.PVZ.EARLY` | ↑ | 396 (31) | 600 (42) | 734 (55) | 815 (72) | 850 (83) | 895 (77) | 927 (149) | silver 294, gold 498, plat 667, dia 774, masters 833, GM 873, pro 911 |
| `workerprod.PVZ.MID` | ↑ | *297 (17)* | 251 (37) | 383 (44) | 379 (58) | 439 (71) | 656 (66) | 697 (148) | gold 187, plat/dia 315, masters 409, GM 548, pro 677 |
| `workerprod.TVZ.TO6MIN` | ↑ | 653 (35) | 709 (27) | 698 (46) | 752 (76) | 842 (76) | 871 (75) | 911 (143) | silver 631, gold/plat 675, dia 725, masters 797, GM 856, pro 891 |
| `workerprod.PVZ.TO6MIN` | ↑ | 499 (26) | 580 (40) | 674 (47) | 709 (57) | 787 (77) | 845 (65) | 871 (148) | silver 458, gold 539, plat 627, dia 691, masters 748, GM 816, pro 858 |
| `armyprod.TVZ.EARLY` | ↑ | 493 (38) | 559 (30) | 568 (50) | 668 (82) | 682 (83) | 758 (82) | 803 (149) | silver 461, gold 526, plat 564, dia 618, masters 675, GM 720, pro 780 |
| `armyprod.TVZ.MID` | ↑ | 412 (32) | 450 (24) | 481 (40) | 522 (73) | 532 (75) | 645 (80) | 697 (146) | silver 393, gold 431, plat 465, dia 502, masters 527, GM 589, pro 671 |
| `armyprod.TVZ.LATE` | ↑ | *377 (10)* | *407 (8)* | *450 (14)* | 470 (27) | 505 (49) | 537 (38) | 553 (98) | dia 452, masters 487, GM 521, pro 545 |
| `armyprod.PVZ.EARLY` | ↑ | 354 (31) | 414 (42) | 429 (54) | 440 (72) | 477 (83) | 490 (77) | 557 (149) | silver 324, gold 384, plat 422, dia 434, masters 458, GM 484, pro 523 |
| `armyprod.PVZ.LATE` | ↑ | *213 (3)* | *427 (11)* | *331 (7)* | *420 (18)* | 514 (37) | 490 (39) | 525 (113) | masters/GM 472, pro 508 |
| `armyprod.TVZ.GAME` | ↑ | 416 (38) | 457 (30) | 489 (50) | 522 (82) | 556 (83) | 643 (82) | 631 (149) | silver 396, gold 437, plat 473, dia 506, masters 539, GM/pro 593 |
| `armyprod.PVZ.GAME` | ↑ | 354 (31) | 376 (42) | 424 (54) | 452 (72) | 475 (83) | 504 (77) | 537 (149) | silver 343, gold 365, plat 400, dia 438, masters 463, GM 489, pro 520 |
| `reactor.TVZ.EARLY` | ↑ | 352 (27) | 536 (26) | 540 (40) | 632 (70) | 684 (80) | 787 (79) | 774 (144) | silver 260, gold 444, plat 538, dia 586, masters 658, GM/pro 729 |
| `reactor.TVZ.MID` | ↑ | 321 (25) | 405 (22) | 454 (36) | 477 (72) | 448 (73) | 581 (79) | 631 (145) | silver 279, gold 363, plat/dia/masters 427, GM 515, pro 606 |
| `mulewait.TVZ.EARLY` | ↓ | 415.0 (34) | 297.7 (29) | 350.3 (49) | 163.8 (78) | 108.8 (83) | 93.3 (82) | 60.5 (149) | silver 447.4, gold/plat 382.6, dia 257.0, masters 136.3, GM 101.1, pro 76.9 |
| `mulewait.TVZ.MID` | ↓ | 930.0 (29) | 962.0 (23) | 832.7 (39) | 673.3 (70) | 454.7 (74) | 397.1 (79) | 325.5 (144) | silver/gold 1026.6, plat 897.4, dia 753.0, masters 564.0, GM 425.9, pro 361.3 |
| `mulewait.TVZ.LATE` | ↓ | *1246.1 (9)* | *1301.8 (7)* | *1147.2 (14)* | 1120.7 (26) | 1026.4 (47) | 720.5 (37) | 710.2 (98) | dia 1167.9, masters 1073.5, GM 873.4, pro 715.3 |
| `chronowait.PVZ.EARLY` | ↓ | 1122.9 (30) | 999.8 (42) | 799.6 (53) | 851.9 (72) | 629.3 (83) | 612.8 (77) | 574.6 (149) | silver 1184.5, gold 1061.4, plat/dia 925.9, masters 740.6, GM 621.0, pro 593.7 |
| `chronowait.PVZ.MID` | ↓ | *1484.3 (15)* | 1668.4 (36) | 1657.0 (41) | 1288.1 (54) | 905.3 (70) | 632.0 (63) | 639.0 (148) | gold 1674.0, plat 1662.7, dia 1472.5, masters 1096.7, GM/pro 772.2 |
| `chronowait.PVZ.LATE` | ↓ | *3856.3 (3)* | *1759.5 (11)* | *2218.2 (6)* | *1852.3 (16)* | 1399.4 (37) | 1272.2 (39) | 1204.9 (111) | masters 1463.0, GM 1335.8, pro 1238.6 |
| `capacitydist.TVZ.EARLY` | ↓ | 152 (38) | 128 (30) | 123 (50) | 70 (82) | 58 (83) | 56 (82) | 49 (149) | silver 164, gold 140, plat 126, dia 96, masters 64, GM 57, pro 52 |
| `capacitydist.TVZ.MID` | ↓ | 469 (32) | 442 (24) | 423 (40) | 254 (73) | 145 (75) | 128 (80) | 92 (146) | silver 482, gold 455, plat 433, dia 339, masters 199, GM 137, pro 110 |
| `capacitydist.PVZ.EARLY` | ↓ | 264 (31) | 204 (42) | 131 (55) | 81 (72) | 69 (83) | 39 (77) | 27 (149) | silver 294, gold 234, plat 167, dia 106, masters 75, GM 54, pro 33 |
| `capacitydist.PVZ.MID` | ↓ | *358 (17)* | 671 (37) | 432 (44) | 277 (58) | 254 (71) | 174 (66) | 118 (148) | gold 791, plat 552, dia 354, masters 265, GM 214, pro 146 |
| `third.TVZ.GAME` | ↓ | 8242.0 (29) | 7869.0 (23) | 7954.0 (37) | 6485.0 (65) | 5650.0 (73) | 5143.5 (70) | 3617.0 (135) | silver 8386.0, gold/plat 8098.0, dia 7219.5, masters 6067.5, GM 5396.8, pro 4380.2 |
| `third.PVZ.GAME` | ↓ | *9433.0 (14)* | 9408.5 (28) | 7611.0 (32) | 6980.0 (43) | 6095.0 (69) | 5879.5 (54) | 5202.0 (145) | gold 10307.2, plat 8509.8, dia 7295.5, masters 6537.5, GM 5987.2, pro 5540.8 |
| `army8.TVZ.GAME` | ↑ | 29.0 (33) | 37.5 (24) | 38.5 (46) | 46.0 (69) | 47.0 (69) | 56.0 (63) | 67.0 (137) | silver 24.8, gold 33.2, plat 38.0, dia 42.2, masters 46.5, GM 51.5, pro 61.5 |
| `army8.PVZ.GAME` | ↑ | 21.5 (22) | 35.5 (40) | 37.0 (38) | 41.0 (49) | 44.5 (68) | 48.5 (54) | 51.0 (137) | silver 14.5, gold 28.5, plat 36.2, dia 39.0, masters 42.8, GM 46.5, pro 49.8 |

Capacity targets (the pro median of capacity / income): `capacitytarget.TVZ.EARLY` 666‰, `capacitytarget.TVZ.MID` 910‰, `capacitytarget.PVZ.EARLY` 635‰, `capacitytarget.PVZ.MID` 1002‰.

Medians in italics: fewer than 20 games, not a tier.
