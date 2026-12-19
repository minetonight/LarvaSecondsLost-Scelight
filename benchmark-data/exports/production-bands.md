# Production bands (T/P)

Written by `benchmark-data/tools/production_bands.py bands` (`ant PRODUCTION_BANDS`) on 2026-12-19. Do not edit by hand.

- Values per player-game: `benchmark-data/exports/production-dump.csv` (`LarvaProductionDumpCli --players-only`); 59 games left out (shorter than 4:00, or an 8-worker build). Leagues: MMR-Ranges 1v1 season 69; pro: the elite corpus.
- Only the rated set of S14 (F-24, [tp-ranking-research.md](tp-ranking-research.md)), provisional until the maintainer confirms the picks. Band file: `LarvaSecondsLostExtMod/src/io/github/minetonight/larvasecondslostextmod/larva-production-bands.properties`.
- Epic 24: TvT, TvP, PvT and PvP take the windows of their race's XvZ bucket; a key is written only when it passes S14's rule on the bucket's own games (*Rule*: steps that do not improve / leagues compared, rho with MMR over the ladder games).

| Key | Dir | silver | gold | plat | dia | masters | GM | pro | Rule | Tier starts |
|---|---|---:|---:|---:|---:|---:|---:|---:|---|---|
| `workerprod.TVZ.EARLY` | ↑ | 641 (38) | 677 (30) | 695 (50) | 827 (82) | 882 (83) | 920 (82) | 945 (149) | – | silver 622, gold 659, plat 686, dia 761, masters 854, GM 901, pro 932 |
| `workerprod.TVZ.MID` | ↑ | 245 (32) | 280 (24) | 342 (40) | 375 (73) | 612 (75) | 545 (80) | 757 (146) | – | silver 228, gold 263, plat 311, dia 358, masters/GM 460, pro 651 |
| `workerprod.PVZ.EARLY` | ↑ | 396 (31) | 600 (42) | 734 (55) | 815 (72) | 850 (83) | 895 (77) | 927 (149) | – | silver 294, gold 498, plat 667, dia 774, masters 833, GM 873, pro 911 |
| `workerprod.PVZ.MID` | ↑ | *297 (17)* | 251 (37) | 383 (44) | 379 (58) | 439 (71) | 656 (66) | 697 (148) | – | gold 187, plat/dia 315, masters 409, GM 548, pro 677 |
| `workerprod.TVT.EARLY` | ↑ | 634 (46) | 637 (45) | 684 (40) | 699 (40) | 878 (22) | 902 (37) | 921 (60) | pass 0/6, rho +0.48 (230) | silver 633, gold 635, plat 661, dia 692, masters 788, GM 890, pro 912 |
| `workerprod.TVT.MID` | ↑ | 211 (34) | 285 (31) | 312 (25) | 364 (29) | 613 (20) | 720 (36) | 693 (55) | pass 1/6, rho +0.66 (175) | silver 174, gold 248, plat 298, dia 338, masters 489, GM/pro 653 |
| `workerprod.TVP.EARLY` | ↑ | 446 (43) | 729 (45) | 724 (41) | 683 (42) | 879 (21) | 900 (39) | 928 (59) | fail 2/6, rho +0.61 (231) | not written (fails the rule): silver 327, gold/plat/dia 564, masters 781, GM 890, pro 914 |
| `workerprod.TVP.MID` | ↑ | *208 (17)* | 364 (31) | 296 (32) | 406 (27) | *463 (18)* | 529 (34) | 589 (54) | pass 1/4, rho +0.44 (159) | gold/plat 241, dia 351, GM 468, pro 559 |
| `workerprod.PVT.EARLY` | ↑ | 626 (43) | 583 (40) | 765 (51) | 809 (43) | 902 (22) | 895 (37) | 930 (59) | fail 2/6, rho +0.56 (236) | not written (fails the rule): silver/gold 492, plat 674, dia 787, masters/GM 852, pro 912 |
| `workerprod.PVT.MID` | ↑ | 253 (36) | 265 (30) | 285 (37) | 336 (39) | 428 (21) | 425 (35) | 559 (57) | pass 1/6, rho +0.37 (198) | silver 247, gold 259, plat 275, dia 310, masters/GM 381, pro 492 |
| `workerprod.PVP.EARLY` | ↑ | 578 (44) | 535 (38) | 506 (52) | 555 (46) | *809 (19)* | *710 (19)* | 580 (60) | fail 2/4, rho +0.17 (218) | not written (fails the rule): silver/gold/plat 481, dia 530, pro 567 |
| `workerprod.PVP.MID` | ↑ | 288 (29) | *281 (19)* | *321 (17)* | 328 (25) | *427 (14)* | *357 (12)* | 384 (32) | fail 0/2, rho +0.25 (116) | not written (fails the rule): silver 269, dia 308, pro 356 |
| `workerprod.TVZ.TO6MIN` | ↑ | 653 (35) | 709 (27) | 698 (46) | 752 (76) | 842 (76) | 871 (75) | 911 (143) | – | silver 631, gold/plat 675, dia 725, masters 797, GM 856, pro 891 |
| `workerprod.PVZ.TO6MIN` | ↑ | 499 (26) | 580 (40) | 674 (47) | 709 (57) | 787 (77) | 845 (65) | 871 (148) | – | silver 458, gold 539, plat 627, dia 691, masters 748, GM 816, pro 858 |
| `workerprod.TVT.TO6MIN` | ↑ | 656 (39) | 638 (39) | 679 (35) | 688 (37) | 865 (20) | 898 (36) | 904 (52) | pass 1/6, rho +0.55 (206) | silver/gold 618, plat 659, dia 684, masters 777, GM 882, pro 901 |
| `workerprod.TVP.TO6MIN` | ↑ | 557 (40) | 693 (39) | 717 (35) | 731 (35) | *863 (19)* | 877 (31) | 898 (53) | pass 0/5, rho +0.64 (199) | silver 489, gold 625, plat 705, dia 724, GM 804, pro 888 |
| `workerprod.PVT.TO6MIN` | ↑ | 586 (40) | 568 (35) | 707 (43) | 722 (37) | *797 (19)* | 796 (30) | 845 (53) | pass 1/5, rho +0.58 (204) | silver/gold 499, plat 638, dia 714, GM 759, pro 821 |
| `workerprod.PVP.TO6MIN` | ↑ | 611 (40) | 610 (28) | 580 (29) | 573 (36) | *761 (16)* | *746 (17)* | 702 (44) | fail 3/4, rho +0.24 (166) | not written (fails the rule): silver/gold/plat/dia 509, pro 638 |
| `armyprod.PVZ.EARLY` | ↑ | 354 (31) | 414 (42) | 429 (54) | 440 (72) | 477 (83) | 490 (77) | 557 (149) | – | silver 324, gold 384, plat 422, dia 434, masters 458, GM 484, pro 523 |
| `armyprod.PVZ.LATE` | ↑ | *213 (3)* | *427 (11)* | *331 (7)* | *420 (18)* | 514 (37) | 490 (39) | 525 (113) | – | masters/GM 472, pro 508 |
| `armyprod.PVT.EARLY` | ↑ | 414 (43) | 440 (40) | 449 (51) | 451 (43) | 483 (22) | 525 (37) | 543 (59) | pass 0/6, rho +0.30 (236) | silver 401, gold 427, plat 444, dia 450, masters 467, GM 504, pro 534 |
| `armyprod.PVT.LATE` | ↑ | *489 (7)* | *391 (4)* | *404 (7)* | *380 (8)* | *465 (7)* | *588 (9)* | 625 (31) | fail 0/0, rho +0.43 (42) | no band (fewer than two tiers) |
| `armyprod.PVP.EARLY` | ↑ | 373 (43) | 394 (38) | 490 (52) | 466 (46) | *576 (19)* | *506 (19)* | 556 (60) | pass 1/4, rho +0.43 (217) | silver 363, gold 384, plat/dia 430, pro 511 |
| `armyprod.PVP.LATE` | ↑ | *401 (9)* | *397 (6)* | *397 (5)* | *510 (6)* | *600 (4)* | *673 (3)* | *650 (2)* | fail 0/0, rho +0.56 (33) | no band (fewer than two tiers) |
| `armyprod.PVZ.GAME` | ↑ | 354 (31) | 376 (42) | 424 (54) | 452 (72) | 475 (83) | 504 (77) | 537 (149) | – | silver 343, gold 365, plat 400, dia 438, masters 463, GM 489, pro 520 |
| `armyprod.PVT.GAME` | ↑ | 461 (43) | 411 (40) | 438 (51) | 408 (43) | 551 (22) | 551 (37) | 579 (59) | fail 2/6, rho +0.32 (236) | not written (fails the rule): silver/gold/plat/dia 337, masters 479, GM 551, pro 565 |
| `armyprod.PVP.GAME` | ↑ | 391 (43) | 372 (38) | 483 (52) | 472 (46) | *608 (19)* | *582 (19)* | 586 (60) | fail 2/4, rho +0.47 (217) | not written (fails the rule): silver/gold 322, plat/dia 422, pro 529 |
| `armygap.TVZ.EARLY` | ↓ | 397.0 (38) | 279.5 (30) | 288.1 (50) | 182.9 (82) | 172.4 (83) | 122.9 (82) | 96.7 (149) | – | silver 451.5, gold/plat 342.6, dia 235.5, masters 177.7, GM 147.7, pro 109.8 |
| `armygap.TVZ.MID` | ↓ | 476.8 (32) | 412.8 (24) | 361.8 (40) | 343.3 (73) | 325.0 (75) | 235.8 (80) | 192.5 (146) | – | silver 508.8, gold 444.8, plat 387.3, dia 352.6, masters 334.2, GM 280.4, pro 214.2 |
| `armygap.TVZ.LATE` | ↓ | *506.1 (10)* | *430.1 (8)* | *433.5 (14)* | 398.3 (27) | 349.2 (49) | 330.5 (38) | 306.5 (98) | – | dia 422.8, masters 373.7, GM 339.8, pro 318.5 |
| `armygap.TVT.EARLY` | ↓ | 346.9 (46) | 336.5 (45) | 299.7 (40) | 279.6 (40) | 161.3 (22) | 149.2 (37) | 127.5 (60) | pass 0/6, rho -0.63 (230) | silver 352.1, gold 341.7, plat 318.1, dia 289.6, masters 220.5, GM 155.3, pro 138.4 |
| `armygap.TVT.MID` | ↓ | 463.6 (34) | 455.8 (31) | 419.4 (25) | 384.5 (29) | 296.8 (20) | 246.8 (36) | 221.3 (55) | pass 0/6, rho -0.68 (175) | silver 467.5, gold 459.7, plat 437.6, dia 402.0, masters 340.6, GM 271.8, pro 234.0 |
| `armygap.TVT.LATE` | ↓ | *500.5 (4)* | *440.2 (10)* | *458.6 (9)* | *458.9 (12)* | *371.1 (9)* | *275.1 (8)* | 286.1 (21) | fail 0/0, rho -0.52 (52) | no band (fewer than two tiers) |
| `armygap.TVP.EARLY` | ↓ | 370.8 (43) | 255.0 (45) | 247.2 (41) | 233.0 (42) | 148.9 (21) | 120.1 (39) | 111.6 (59) | pass 0/6, rho -0.68 (231) | silver 428.7, gold 312.9, plat 251.1, dia 240.1, masters 191.0, GM 134.5, pro 115.8 |
| `armygap.TVP.MID` | ↓ | *429.0 (17)* | 412.7 (31) | 372.2 (32) | 334.1 (27) | *284.2 (18)* | 244.8 (34) | 233.4 (54) | pass 0/4, rho -0.60 (159) | gold 432.9, plat 392.5, dia 353.2, GM 289.5, pro 239.1 |
| `armygap.TVP.LATE` | ↓ | *508.5 (3)* | *355.6 (5)* | *461.3 (8)* | *381.3 (11)* | *438.4 (5)* | *356.1 (9)* | 298.3 (21) | fail 0/0, rho -0.30 (41) | no band (fewer than two tiers) |
| `armygap.TVZ.GAME` | ↓ | 463.6 (38) | 377.0 (30) | 373.5 (50) | 327.0 (82) | 305.6 (83) | 227.9 (82) | 227.8 (149) | – | silver 506.9, gold 420.3, plat 375.2, dia 350.2, masters 316.3, GM 266.7, pro 227.8 |
| `armygap.TVT.GAME` | ↓ | 412.9 (46) | 398.9 (45) | 361.3 (40) | 344.9 (40) | 243.2 (22) | 209.1 (37) | 207.5 (60) | pass 0/6, rho -0.60 (230) | silver 420.0, gold 405.9, plat 380.1, dia 353.1, masters 294.1, GM 226.1, pro 208.3 |
| `armygap.TVP.GAME` | ↓ | 402.0 (43) | 347.7 (45) | 346.9 (41) | 295.7 (42) | 263.3 (21) | 200.3 (39) | 218.1 (59) | pass 1/6, rho -0.55 (231) | silver 429.1, gold 374.9, plat 347.3, dia 321.3, masters 279.5, GM/pro 240.7 |
| `reactor.TVZ.EARLY` | ↑ | 352 (27) | 536 (26) | 540 (40) | 632 (70) | 684 (80) | 787 (79) | 774 (144) | – | silver 260, gold 444, plat 538, dia 586, masters 658, GM/pro 729 |
| `reactor.TVZ.MID` | ↑ | 321 (25) | 405 (22) | 454 (36) | 477 (72) | 448 (73) | 581 (79) | 631 (145) | – | silver 279, gold 363, plat/dia/masters 427, GM 515, pro 606 |
| `reactor.TVT.EARLY` | ↑ | 431 (34) | 456 (33) | 456 (33) | 456 (34) | 661 (21) | 667 (36) | 757 (55) | pass 1/6, rho +0.37 (191) | silver 419, gold/plat 443, dia 456, masters 558, GM 664, pro 712 |
| `reactor.TVT.MID` | ↑ | 374 (32) | 366 (25) | 418 (22) | 460 (28) | 554 (20) | 623 (36) | 674 (55) | pass 1/6, rho +0.50 (163) | silver/gold 340, plat 392, dia 439, masters 507, GM 588, pro 648 |
| `reactor.TVP.EARLY` | ↑ | 433 (35) | 547 (39) | 511 (35) | 551 (37) | *710 (19)* | 782 (39) | 788 (58) | pass 1/5, rho +0.49 (204) | silver 394, gold/plat 472, dia 531, GM 667, pro 785 |
| `reactor.TVP.MID` | ↑ | *348 (16)* | 374 (30) | 403 (30) | 432 (27) | *465 (18)* | 614 (34) | 570 (54) | pass 1/4, rho +0.44 (155) | gold 359, plat 388, dia 417, GM/pro 501 |
| `mulewait.TVZ.EARLY` | ↓ | 415.0 (34) | 297.7 (29) | 350.3 (49) | 163.8 (78) | 108.8 (83) | 93.3 (82) | 60.5 (149) | – | silver 447.4, gold/plat 382.6, dia 257.0, masters 136.3, GM 101.1, pro 76.9 |
| `mulewait.TVZ.MID` | ↓ | 930.0 (29) | 962.0 (23) | 832.7 (39) | 673.3 (70) | 454.7 (74) | 397.1 (79) | 325.5 (144) | – | silver/gold 1026.6, plat 897.4, dia 753.0, masters 564.0, GM 425.9, pro 361.3 |
| `mulewait.TVZ.LATE` | ↓ | *1246.1 (9)* | *1301.8 (7)* | *1147.2 (14)* | 1120.7 (26) | 1026.4 (47) | 720.5 (37) | 710.2 (98) | – | dia 1167.9, masters 1073.5, GM 873.4, pro 715.3 |
| `mulewait.TVT.EARLY` | ↓ | 331.8 (42) | 411.0 (41) | 364.0 (40) | 233.7 (39) | 113.2 (22) | 105.8 (37) | 86.6 (60) | pass 1/6, rho -0.50 (221) | silver/gold 434.5, plat 387.5, dia 298.8, masters 173.5, GM 109.5, pro 96.2 |
| `mulewait.TVT.MID` | ↓ | 946.1 (30) | 1218.9 (27) | 897.4 (25) | 631.5 (29) | 277.7 (20) | 386.6 (36) | 426.4 (53) | fail 3/6, rho -0.58 (167) | not written (fails the rule): silver/gold 1379.6, plat 1058.1, dia 764.4, masters/GM/pro 528.9 |
| `mulewait.TVT.LATE` | ↓ | *1562.0 (3)* | *1288.2 (9)* | *1237.8 (8)* | *696.7 (12)* | *471.9 (8)* | *613.1 (8)* | 623.0 (21) | fail 0/0, rho -0.49 (48) | no band (fewer than two tiers) |
| `mulewait.TVP.EARLY` | ↓ | 630.7 (42) | 388.3 (45) | 272.1 (40) | 258.3 (42) | 98.0 (21) | 71.4 (39) | 72.6 (59) | pass 1/6, rho -0.62 (229) | silver 751.8, gold 509.5, plat 330.2, dia 265.2, masters 178.2, GM/pro 85.3 |
| `mulewait.TVP.MID` | ↓ | *1103.5 (15)* | 971.0 (27) | 696.7 (32) | 705.6 (26) | *522.3 (17)* | 351.0 (33) | 383.0 (54) | fail 2/4, rho -0.55 (150) | not written (fails the rule): gold 1103.7, plat/dia 838.3, GM/pro 544.3 |
| `mulewait.TVP.LATE` | ↓ | *2314.4 (3)* | *859.7 (5)* | *703.4 (7)* | *1236.8 (10)* | *441.3 (5)* | *609.1 (9)* | 612.4 (20) | fail 0/0, rho -0.32 (39) | no band (fewer than two tiers) |
| `chronowait.PVZ.EARLY` | ↓ | 1122.9 (30) | 999.8 (42) | 799.6 (53) | 851.9 (72) | 629.3 (83) | 612.8 (77) | 574.6 (149) | – | silver 1184.5, gold 1061.4, plat/dia 925.9, masters 740.6, GM 621.0, pro 593.7 |
| `chronowait.PVZ.MID` | ↓ | *1484.3 (15)* | 1668.4 (36) | 1657.0 (41) | 1288.1 (54) | 905.3 (70) | 632.0 (63) | 639.0 (148) | – | gold 1674.0, plat 1662.7, dia 1472.5, masters 1096.7, GM/pro 772.2 |
| `chronowait.PVZ.LATE` | ↓ | *3856.3 (3)* | *1759.5 (11)* | *2218.2 (6)* | *1852.3 (16)* | 1399.4 (37) | 1272.2 (39) | 1204.9 (111) | – | masters 1463.0, GM 1335.8, pro 1238.6 |
| `chronowait.PVT.EARLY` | ↓ | 992.7 (43) | 993.9 (40) | 1151.0 (51) | 984.0 (43) | 683.9 (22) | 660.3 (37) | 602.2 (59) | fail 2/6, rho -0.31 (236) | not written (fails the rule): silver/gold/plat 1234.5, dia 1067.5, masters 833.9, GM 672.1, pro 631.2 |
| `chronowait.PVT.MID` | ↓ | 1502.8 (33) | 1729.6 (28) | 2601.2 (36) | 1814.6 (39) | 999.2 (21) | 710.7 (34) | 907.2 (54) | fail 3/6, rho -0.37 (191) | not written (fails the rule): silver/gold/plat 2994.5, dia 2207.9, masters 1406.9, GM/pro 953.2 |
| `chronowait.PVT.LATE` | ↓ | *1301.7 (6)* | *2252.1 (3)* | *3101.7 (6)* | *3051.0 (7)* | *1259.2 (6)* | *1027.2 (9)* | 1284.5 (31) | fail 0/0, rho -0.46 (37) | no band (fewer than two tiers) |
| `chronowait.PVP.EARLY` | ↓ | 866.4 (44) | 844.0 (37) | 1210.4 (52) | 1290.0 (46) | *646.7 (19)* | *718.0 (19)* | 587.0 (60) | fail 2/4, rho -0.03 (217) | not written (fails the rule): silver/gold/plat/dia 1641.4, pro 938.5 |
| `chronowait.PVP.MID` | ↓ | 1442.8 (25) | *886.2 (18)* | *2474.0 (15)* | 2164.8 (22) | *818.6 (14)* | *752.8 (12)* | 811.2 (30) | fail 1/2, rho -0.18 (106) | not written (fails the rule): silver/dia 2841.6, pro 1488.0 |
| `chronowait.PVP.LATE` | ↓ | *2607.5 (7)* | *1683.3 (5)* | *1820.8 (5)* | *2006.8 (3)* | *1408.5 (3)* | *931.8 (3)* | *2018.3 (2)* | fail 0/0, rho -0.10 (26) | no band (fewer than two tiers) |
| `capacitydist.TVZ.EARLY` | ↓ | 152 (38) | 128 (30) | 123 (50) | 70 (82) | 58 (83) | 56 (82) | 49 (149) | – | silver 164, gold 140, plat 126, dia 96, masters 64, GM 57, pro 52 |
| `capacitydist.TVZ.MID` | ↓ | 469 (32) | 442 (24) | 423 (40) | 254 (73) | 145 (75) | 128 (80) | 92 (146) | – | silver 482, gold 455, plat 433, dia 339, masters 199, GM 137, pro 110 |
| `capacitydist.PVZ.EARLY` | ↓ | 264 (31) | 204 (42) | 131 (55) | 81 (72) | 69 (83) | 39 (77) | 27 (149) | – | silver 294, gold 234, plat 167, dia 106, masters 75, GM 54, pro 33 |
| `capacitydist.PVZ.MID` | ↓ | *358 (17)* | 671 (37) | 432 (44) | 277 (58) | 254 (71) | 174 (66) | 118 (148) | – | gold 791, plat 552, dia 354, masters 265, GM 214, pro 146 |
| `capacitydist.TVT.EARLY` | ↓ | 175 (46) | 247 (45) | 225 (40) | 261 (40) | 51 (22) | 42 (37) | 38 (60) | fail 2/6, rho -0.37 (230) | not written (fails the rule): silver/gold/plat/dia 366, masters 156, GM 47, pro 40 |
| `capacitydist.TVT.MID` | ↓ | 552 (34) | 504 (31) | 535 (25) | 426 (29) | 137 (20) | 84 (36) | 123 (55) | fail 2/6, rho -0.62 (175) | not written (fails the rule): silver 560, gold/plat 543, dia 481, masters 282, GM/pro 130 |
| `capacitydist.TVP.EARLY` | ↓ | 354 (43) | 172 (45) | 137 (41) | 173 (42) | 56 (21) | 52 (39) | 39 (59) | pass 1/6, rho -0.45 (231) | silver 444, gold/plat/dia 263, masters 115, GM 54, pro 45 |
| `capacitydist.TVP.MID` | ↓ | *303 (17)* | 311 (31) | 205 (32) | 169 (27) | *159 (18)* | 70 (34) | 98 (54) | pass 1/4, rho -0.36 (159) | gold 364, plat 258, dia 187, GM/pro 134 |
| `capacitydist.PVT.EARLY` | ↓ | 126 (43) | 321 (40) | 98 (51) | 111 (43) | 54 (22) | 41 (37) | 39 (59) | fail 2/6, rho -0.39 (236) | not written (fails the rule): silver/gold 426, plat/dia 216, masters 82, GM 48, pro 40 |
| `capacitydist.PVT.MID` | ↓ | 246 (36) | 513 (30) | 283 (37) | 209 (39) | 110 (21) | 161 (35) | 112 (57) | fail 2/6, rho -0.26 (198) | not written (fails the rule): silver/gold 628, plat 398, dia 246, masters/GM 185, pro 137 |
| `capacitydist.PVP.EARLY` | ↓ | 331 (44) | 179 (38) | 213 (52) | 184 (46) | *253 (19)* | *286 (19)* | 118 (60) | fail 1/4, rho -0.08 (218) | not written (fails the rule): silver 390, gold/plat 272, dia 199, pro 151 |
| `capacitydist.PVP.MID` | ↓ | 392 (29) | *228 (19)* | *246 (17)* | 358 (25) | *224 (14)* | *236 (12)* | 200 (32) | fail 0/2, rho -0.29 (116) | not written (fails the rule): silver 409, dia 375, pro 279 |
| `third.TVZ.GAME` | ↓ | 8242.0 (29) | 7869.0 (23) | 7954.0 (37) | 6485.0 (65) | 5650.0 (73) | 5143.5 (70) | 3617.0 (135) | – | silver 8386.0, gold/plat 8098.0, dia 7219.5, masters 6067.5, GM 5396.8, pro 4380.2 |
| `third.PVZ.GAME` | ↓ | *9433.0 (14)* | 9408.5 (28) | 7611.0 (32) | 6980.0 (43) | 6095.0 (69) | 5879.5 (54) | 5202.0 (145) | – | gold 10307.2, plat 8509.8, dia 7295.5, masters 6537.5, GM 5987.2, pro 5540.8 |
| `third.TVT.GAME` | ↓ | 10091.0 (31) | 8608.5 (30) | 8990.0 (24) | 8283.0 (30) | 7119.0 (20) | 6771.0 (28) | 7023.0 (53) | fail 2/6, rho -0.35 (163) | not written (fails the rule): silver 10641.5, gold/plat 9540.5, dia 8636.5, masters 7701.0, GM/pro 7071.0 |
| `third.TVP.GAME` | ↓ | *9867.0 (19)* | 8655.0 (29) | 7182.0 (24) | 8337.0 (25) | *8041.0 (14)* | 8302.0 (21) | 8274.0 (39) | fail 1/4, rho -0.23 (132) | not written (fails the rule): gold 8814.0, plat/dia 8496.0, GM 8319.5, pro 8288.0 |
| `third.PVT.GAME` | ↓ | 9425.5 (26) | 9241.0 (21) | 9199.0 (27) | 8802.0 (28) | *6585.0 (18)* | 6471.0 (29) | 5926.5 (50) | pass 0/5, rho -0.55 (149) | silver 9517.8, gold 9333.2, plat 9220.0, dia 9000.5, GM 7636.5, pro 6198.8 |
| `third.PVP.GAME` | ↓ | 9588.0 (20) | *9496.0 (17)* | *9466.5 (12)* | *9383.0 (17)* | *7081.0 (12)* | *6401.0 (9)* | 7684.0 (24) | fail 0/1, rho -0.27 (87) | not written (fails the rule): silver 10540.0, pro 8636.0 |
| `army8.TVZ.GAME` | ↑ | 29.0 (33) | 37.5 (24) | 38.5 (46) | 46.0 (69) | 47.0 (69) | 56.0 (63) | 67.0 (137) | – | silver 24.8, gold 33.2, plat 38.0, dia 42.2, masters 46.5, GM 51.5, pro 61.5 |
| `army8.PVZ.GAME` | ↑ | 21.5 (22) | 35.5 (40) | 37.0 (38) | 41.0 (49) | 44.5 (68) | 48.5 (54) | 51.0 (137) | – | silver 14.5, gold 28.5, plat 36.2, dia 39.0, masters 42.8, GM 46.5, pro 49.8 |
| `army8.TVT.GAME` | ↑ | 35.0 (35) | 31.0 (37) | 32.0 (31) | 36.0 (33) | *43.0 (18)* | 39.5 (22) | 39.5 (42) | fail 2/5, rho +0.18 (176) | not written (fails the rule): silver/gold 30.5, plat 31.5, dia 34.0, GM/pro 37.8 |
| `army8.TVP.GAME` | ↑ | 31.0 (32) | 47.0 (33) | 45.5 (28) | 50.0 (26) | *59.0 (15)* | 61.0 (26) | 65.0 (39) | pass 1/5, rho +0.50 (160) | silver 23.8, gold/plat 38.2, dia 47.8, GM 55.5, pro 63.0 |
| `army8.PVT.GAME` | ↑ | 26.0 (35) | 39.0 (27) | 49.0 (33) | 45.0 (31) | *42.5 (14)* | 41.0 (26) | 51.0 (39) | fail 2/5, rho +0.33 (166) | not written (fails the rule): silver 19.5, gold 32.5, plat/dia/GM 40.0, pro 46.0 |
| `army8.PVP.GAME` | ↑ | 26.0 (30) | 34.0 (23) | *42.0 (19)* | 41.0 (22) | *50.0 (10)* | *57.0 (9)* | 42.0 (32) | pass 0/3, rho +0.55 (113) | silver 22.0, gold 30.0, dia 37.5, pro 41.5 |

Capacity targets (the pro median of capacity / income): `capacitytarget.TVZ.EARLY` 666‰, `capacitytarget.TVZ.MID` 910‰, `capacitytarget.PVZ.EARLY` 635‰, `capacitytarget.PVZ.MID` 1002‰, `capacitytarget.TVP.EARLY` 650‰, `capacitytarget.TVP.MID` 1066‰.

Medians in italics: fewer than 20 games, not a tier.
