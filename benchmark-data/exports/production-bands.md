# Production bands (T/P)

Written by `benchmark-data/tools/production_bands.py bands` (`ant PRODUCTION_BANDS`) on 2026-12-30. Do not edit by hand.

- Values per player-game: `benchmark-data/exports/production-dump.csv` (`LarvaProductionDumpCli --players-only`); 12 games left out (shorter than 4:00, or an 8-worker build). Leagues: MMR-Ranges 1v1 season 69; pro: the elite corpus.
- Only the rated set of S14 (F-24, [tp-ranking-research.md](tp-ranking-research.md)), provisional until the maintainer confirms the picks. Band file: `LarvaSecondsLostExtMod/src/io/github/minetonight/larvasecondslostextmod/larva-production-bands.properties`.
- Epic 24: TvT, TvP, PvT and PvP take the windows of their race's XvZ bucket; a key is written only when it passes S14's rule on the bucket's own games (*Rule*: steps that do not improve / leagues compared, rho with MMR over the ladder games).

| Key | Dir | silver | gold | plat | dia | masters | GM | pro | Rule | Tier starts |
|---|---|---:|---:|---:|---:|---:|---:|---:|---|---|
| `workerprod.TVZ.EARLY` | ↑ | 559 (21) | 595 (28) | 687 (54) | 881 (47) | 855 (23) | 928 (24) | 932 (53) | – | silver 541, gold 577, plat 641, dia/masters 771, GM 892, pro 930 |
| `workerprod.TVZ.MID` | ↑ | *152 (12)* | 210 (23) | 344 (46) | 485 (42) | 550 (21) | 462 (24) | 702 (51) | – | gold 143, plat 277, dia/masters/GM 403, pro 582 |
| `workerprod.PVZ.EARLY` | ↑ | 409 (22) | 619 (43) | 736 (66) | 861 (20) | 840 (33) | 908 (22) | 928 (123) | – | silver 304, gold 514, plat 677, dia/masters 788, GM 874, pro 918 |
| `workerprod.PVZ.MID` | ↑ | *279 (14)* | 279 (35) | 382 (54) | *465 (18)* | 498 (31) | *596 (19)* | 686 (116) | – | gold 228, plat 331, masters 440, pro 592 |
| `workerprod.TVT.EARLY` | ↑ | 469 (38) | 610 (29) | *616 (18)* | 672 (20) | 874 (37) | 900 (58) | 924 (104) | pass 1/6, rho +0.51 (71) | silver 398, gold 540, dia 641, masters 773, GM 887, pro 912 |
| `workerprod.TVT.MID` | ↑ | *163 (16)* | *306 (18)* | *382 (10)* | *504 (17)* | 600 (27) | 751 (50) | 693 (97) | pass 0/4, rho +0.71 (56) | masters 554, GM/pro 647 |
| `workerprod.TVP.EARLY` | ↑ | 498 (48) | 614 (34) | 704 (51) | 747 (36) | 893 (25) | 877 (26) | 924 (90) | fail 2/6, rho +0.55 (142) | not written (fails the rule): silver 441, gold 556, plat 659, dia 725, masters/GM 812, pro 901 |
| `workerprod.TVP.MID` | ↑ | 204 (27) | 297 (21) | 293 (39) | 382 (25) | 443 (22) | 490 (23) | 494 (82) | pass 1/6, rho +0.49 (96) | silver 159, gold/plat 248, dia 337, masters 413, GM 467, pro 492 |
| `workerprod.PVT.EARLY` | ↑ | 580 (49) | 675 (43) | 665 (24) | 722 (33) | 886 (41) | 882 (117) | 926 (105) | pass 0/6, rho +0.36 (138) | silver 538, gold/plat 623, dia 694, masters/GM 802, pro 904 |
| `workerprod.PVT.MID` | ↑ | 212 (38) | 257 (37) | *366 (18)* | 396 (23) | 472 (33) | 434 (104) | 476 (100) | fail 0/6, rho +0.29 (117) | not written (fails the rule): silver 190, gold 234, dia 326, masters/GM 415, pro 455 |
| `workerprod.PVP.EARLY` | ↑ | 562 (25) | 616 (44) | 575 (45) | 603 (42) | 703 (24) | 831 (25) | 779 (258) | fail 2/6, rho +0.08 (127) | not written (fails the rule): silver 556, gold/plat 568, dia 589, masters 653, GM/pro 741 |
| `workerprod.PVP.MID` | ↑ | *359 (15)* | 290 (25) | 361 (23) | 275 (21) | *361 (13)* | *350 (19)* | 386 (167) | fail 1/5, rho +0.19 (63) | not written (fails the rule): gold/plat/dia 219, pro 330 |
| `workerprod.TVZ.TO6MIN` | ↑ | 611 (20) | 591 (28) | 684 (49) | 816 (43) | 824 (22) | 889 (23) | 891 (52) | – | silver/gold 544, plat 638, dia 750, masters 820, GM 857, pro 890 |
| `workerprod.PVZ.TO6MIN` | ↑ | 544 (21) | 589 (39) | 684 (54) | *681 (17)* | 748 (30) | *858 (18)* | 879 (117) | – | silver 521, gold 566, plat 637, masters 716, pro 814 |
| `workerprod.TVT.TO6MIN` | ↑ | 525 (31) | 629 (25) | *672 (14)* | 675 (20) | 878 (30) | 899 (52) | 904 (90) | pass 1/6, rho +0.50 (68) | silver 473, gold 577, dia 652, masters 776, GM 889, pro 902 |
| `workerprod.TVP.TO6MIN` | ↑ | 555 (45) | 645 (31) | 703 (45) | 731 (30) | 868 (23) | 859 (23) | 904 (80) | pass 0/6, rho +0.57 (126) | silver 509, gold 600, plat 674, dia 717, masters/GM 795, pro 882 |
| `workerprod.PVT.TO6MIN` | ↑ | 587 (42) | 624 (42) | 648 (21) | 682 (29) | 789 (35) | 780 (103) | 829 (104) | pass 1/6, rho +0.44 (124) | silver 569, gold 606, plat 636, dia 665, masters/GM 731, pro 805 |
| `workerprod.PVP.TO6MIN` | ↑ | 607 (23) | 629 (32) | 645 (32) | 565 (33) | *709 (17)* | 738 (21) | 769 (206) | fail 2/6, rho +0.05 (95) | not written (fails the rule): silver/gold/plat/dia 479, GM 652, pro 753 |
| `armyprod.PVZ.EARLY` | ↑ | 336 (22) | 428 (42) | 423 (65) | 509 (20) | 518 (33) | 548 (22) | 568 (123) | – | silver 292, gold/plat 379, dia 466, masters 513, GM 533, pro 558 |
| `armyprod.PVZ.LATE` | ↑ | *423 (4)* | *374 (10)* | *421 (15)* | *464 (6)* | *493 (19)* | *532 (12)* | 559 (76) | – | no band (fewer than two tiers) |
| `armyprod.PVT.EARLY` | ↑ | 425 (47) | 432 (43) | 355 (24) | 495 (33) | 479 (41) | 533 (117) | 541 (105) | fail 1/6, rho +0.26 (138) | not written (fails the rule): silver/gold/plat 293, dia/masters 417, GM 506, pro 537 |
| `armyprod.PVT.LATE` | ↑ | *422 (10)* | *446 (7)* | *361 (12)* | *438 (7)* | 545 (25) | 522 (97) | 605 (49) | fail 0/2, rho – (16) | not written (fails the rule): masters/GM 481, pro 563 |
| `armyprod.PVP.EARLY` | ↑ | 322 (24) | 424 (44) | 428 (45) | 489 (42) | 508 (23) | 522 (25) | 557 (257) | pass 0/6, rho +0.34 (126) | silver 272, gold 373, plat 426, dia 459, masters 498, GM 515, pro 540 |
| `armyprod.PVP.LATE` | ↑ | *401 (6)* | *422 (4)* | *461 (7)* | *569 (6)* | *576 (2)* | *429 (5)* | 613 (20) | fail 0/0, rho +0.50 (20) | no band (fewer than two tiers) |
| `armyprod.PVZ.GAME` | ↑ | 330 (22) | 387 (42) | 414 (65) | 477 (20) | 490 (33) | 522 (22) | 548 (123) | – | silver 301, gold 358, plat 400, dia 445, masters 484, GM 506, pro 535 |
| `armyprod.PVT.GAME` | ↑ | 372 (47) | 415 (43) | 362 (24) | 456 (33) | 543 (41) | 538 (117) | 584 (105) | fail 0/6, rho +0.15 (138) | not written (fails the rule): silver/gold/plat 316, dia 409, masters/GM 497, pro 561 |
| `armyprod.PVP.GAME` | ↑ | 315 (24) | 398 (44) | 443 (45) | 474 (42) | 526 (23) | 501 (25) | 583 (257) | pass 1/6, rho +0.31 (126) | silver 273, gold 356, plat 421, dia 459, masters/GM 488, pro 542 |
| `armygap.TVZ.EARLY` | ↓ | 369.4 (21) | 353.4 (28) | 281.4 (54) | 180.1 (47) | 150.2 (23) | 132.7 (24) | 105.2 (53) | – | silver 377.5, gold 361.4, plat 317.4, dia 230.8, masters 165.2, GM 141.4, pro 118.9 |
| `armygap.TVZ.MID` | ↓ | *465.3 (12)* | 467.0 (23) | 380.2 (46) | 307.6 (42) | 273.8 (21) | 219.4 (24) | 200.4 (51) | – | gold 510.4, plat 423.6, dia 343.9, masters 290.7, GM 246.6, pro 209.9 |
| `armygap.TVZ.LATE` | ↓ | *540.6 (3)* | *488.0 (8)* | *408.3 (16)* | *368.9 (16)* | *361.6 (16)* | *317.2 (11)* | 319.0 (34) | – | no band (fewer than two tiers) |
| `armygap.TVT.EARLY` | ↓ | 379.5 (38) | 288.5 (29) | *292.9 (18)* | 227.9 (20) | 181.8 (37) | 149.2 (58) | 121.3 (104) | pass 1/6, rho -0.61 (71) | silver 425.0, gold 334.0, dia 258.2, masters 204.9, GM 165.5, pro 135.2 |
| `armygap.TVT.MID` | ↓ | *515.3 (16)* | *490.0 (18)* | *367.0 (10)* | *383.7 (17)* | 280.0 (27) | 249.7 (50) | 218.2 (97) | pass 0/4, rho -0.52 (56) | masters 295.1, GM 264.9, pro 234.0 |
| `armygap.TVT.LATE` | ↓ | – | *420.4 (6)* | *386.3 (2)* | *335.8 (5)* | *307.5 (13)* | *246.4 (15)* | 299.5 (55) | fail 0/2, rho – (14) | no band (fewer than two tiers) |
| `armygap.TVP.EARLY` | ↓ | 353.6 (48) | 299.4 (34) | 269.3 (51) | 246.6 (36) | 148.9 (25) | 132.6 (26) | 117.3 (90) | pass 1/6, rho -0.58 (142) | silver 380.7, gold 326.5, plat 284.4, dia 257.9, masters 197.8, GM 140.8, pro 124.9 |
| `armygap.TVP.MID` | ↓ | 425.6 (27) | 444.0 (21) | 373.5 (39) | 340.1 (25) | 287.6 (22) | 244.3 (23) | 236.7 (82) | pass 1/6, rho -0.49 (96) | silver/gold 479.2, plat 408.7, dia 356.8, masters 313.9, GM 265.9, pro 240.5 |
| `armygap.TVP.LATE` | ↓ | *450.1 (3)* | *428.7 (4)* | *446.3 (9)* | *395.6 (8)* | *381.7 (9)* | *367.1 (8)* | 326.5 (59) | fail 0/2, rho -0.24 (20) | no band (fewer than two tiers) |
| `armygap.TVZ.GAME` | ↓ | 451.3 (21) | 428.7 (28) | 368.4 (54) | 296.3 (47) | 314.7 (23) | 203.2 (24) | 238.4 (53) | – | silver 462.6, gold 440.0, plat 398.6, dia/masters 341.6, GM/pro 276.6 |
| `armygap.TVT.GAME` | ↓ | 397.8 (38) | 401.5 (29) | *342.4 (18)* | 336.0 (20) | 250.0 (37) | 216.4 (58) | 219.3 (104) | pass 0/6, rho -0.65 (71) | silver/gold 434.2, dia 368.8, masters 293.0, GM/pro 234.6 |
| `armygap.TVP.GAME` | ↓ | 402.0 (48) | 394.8 (34) | 358.7 (51) | 311.0 (36) | 263.9 (25) | 210.6 (26) | 211.6 (90) | pass 0/6, rho -0.46 (142) | silver 405.6, gold 398.4, plat 376.7, dia 334.8, masters 287.4, GM/pro 237.8 |
| `reactor.TVZ.EARLY` | ↑ | *532 (11)* | 379 (21) | 533 (45) | 708 (43) | 688 (22) | 790 (23) | 758 (51) | – | gold 302, plat 456, dia/masters 610, GM/pro 723 |
| `reactor.TVZ.MID` | ↑ | *302 (10)* | 290 (22) | 445 (41) | 513 (41) | 485 (21) | 637 (24) | 617 (51) | – | gold 213, plat 367, dia/masters 465, GM/pro 551 |
| `reactor.TVT.EARLY` | ↑ | 375 (28) | 511 (24) | *375 (15)* | *559 (17)* | 687 (30) | 666 (52) | 757 (94) | fail 1/6, rho +0.25 (58) | not written (fails the rule): silver 307, gold 443, masters/GM 589, pro 712 |
| `reactor.TVT.MID` | ↑ | *356 (15)* | *316 (16)* | *405 (8)* | *448 (16)* | 610 (27) | 632 (49) | 674 (97) | pass 0/4, rho +0.44 (51) | masters 598, GM 621, pro 653 |
| `reactor.TVP.EARLY` | ↑ | 397 (38) | 506 (28) | 521 (44) | 625 (31) | 671 (24) | 758 (26) | 822 (88) | pass 0/6, rho +0.44 (124) | silver 342, gold 451, plat 513, dia 573, masters 648, GM 714, pro 790 |
| `reactor.TVP.MID` | ↑ | 332 (27) | 312 (20) | 410 (37) | 426 (25) | 479 (21) | 530 (23) | 570 (81) | fail 1/6, rho +0.24 (92) | not written (fails the rule): silver/gold 264, plat 361, dia 418, masters 453, GM 504, pro 550 |
| `mulewait.TVZ.EARLY` | ↓ | *587.3 (19)* | 453.8 (28) | 325.6 (54) | 160.8 (46) | 120.8 (23) | 86.2 (24) | 59.8 (52) | – | gold 517.9, plat 389.7, dia 243.2, masters 140.8, GM 103.5, pro 73.0 |
| `mulewait.TVZ.MID` | ↓ | *1308.0 (11)* | 1016.9 (22) | 897.6 (46) | 677.0 (40) | 544.5 (21) | 506.6 (24) | 404.6 (51) | – | gold 1076.6, plat 957.2, dia 787.3, masters 610.8, GM 525.5, pro 455.6 |
| `mulewait.TVZ.LATE` | ↓ | *1255.1 (3)* | *1085.1 (7)* | *1432.8 (16)* | *1526.0 (14)* | *970.3 (16)* | *1041.8 (11)* | 675.0 (33) | – | no band (fewer than two tiers) |
| `mulewait.TVT.EARLY` | ↓ | 756.6 (33) | 403.6 (28) | *364.3 (18)* | 311.2 (20) | 179.7 (37) | 103.2 (58) | 81.2 (104) | pass 1/6, rho -0.54 (68) | silver 933.0, gold 580.1, dia 357.4, masters 245.4, GM 141.5, pro 92.2 |
| `mulewait.TVT.MID` | ↓ | *1148.3 (14)* | *1296.1 (17)* | *607.9 (10)* | *597.5 (16)* | 696.4 (25) | 345.6 (49) | 361.9 (93) | pass 0/4, rho -0.61 (54) | masters 863.7, GM/pro 529.2 |
| `mulewait.TVT.LATE` | ↓ | – | *1318.0 (6)* | *402.9 (2)* | *929.0 (5)* | 671.5 (101) | *563.9 (15)* | 558.2 (55) | fail 0/2, rho – (12) | not written (fails the rule): masters 728.2, pro 614.9 |
| `mulewait.TVP.EARLY` | ↓ | 510.1 (47) | 420.8 (32) | 321.0 (50) | 303.0 (36) | 103.8 (25) | 74.2 (26) | 74.1 (90) | pass 0/6, rho -0.56 (141) | silver 554.8, gold 465.5, plat 370.9, dia 312.0, masters 203.4, GM 89.0, pro 74.2 |
| `mulewait.TVP.MID` | ↓ | 953.5 (25) | *946.6 (19)* | 903.0 (39) | 737.8 (23) | 534.2 (21) | 502.6 (21) | 374.4 (82) | pass 1/6, rho -0.45 (89) | silver 978.8, plat 928.2, dia 820.4, masters 636.0, GM 518.4, pro 438.5 |
| `mulewait.TVP.LATE` | ↓ | *2300.5 (2)* | *1720.3 (4)* | *1030.1 (8)* | *1037.9 (8)* | *870.0 (8)* | *645.0 (8)* | 520.2 (53) | fail 0/2, rho – (19) | no band (fewer than two tiers) |
| `chronowait.PVZ.EARLY` | ↓ | 1280.2 (22) | 1064.0 (42) | 763.8 (64) | 855.2 (20) | 686.0 (33) | 618.7 (22) | 630.2 (123) | – | silver 1388.3, gold 1172.1, plat/dia 959.6, masters 770.6, GM/pro 658.1 |
| `chronowait.PVZ.MID` | ↓ | *1552.0 (10)* | 1687.4 (32) | 1657.0 (50) | *1067.0 (15)* | 1152.7 (30) | *720.4 (18)* | 740.0 (115) | – | gold 1702.6, plat 1672.2, masters 1404.8, pro 946.3 |
| `chronowait.PVZ.LATE` | ↓ | *4541.8 (5)* | *1993.7 (9)* | *1470.3 (12)* | *1604.2 (6)* | *1934.0 (18)* | *1006.2 (12)* | 1336.9 (74) | – | no band (fewer than two tiers) |
| `chronowait.PVT.EARLY` | ↓ | 1055.2 (48) | 1070.7 (43) | 916.7 (24) | 879.0 (33) | 703.2 (41) | 691.0 (117) | 627.8 (105) | fail 1/6, rho -0.17 (138) | not written (fails the rule): silver/gold 1147.7, plat 993.7, dia 897.8, masters 791.1, GM 697.1, pro 659.4 |
| `chronowait.PVT.MID` | ↓ | 2526.0 (33) | 1626.7 (36) | *1158.3 (18)* | 1327.2 (23) | 1252.8 (32) | 851.1 (103) | 938.4 (107) | fail 1/6, rho -0.17 (113) | not written (fails the rule): silver 2975.7, gold 2076.3, dia 1476.9, masters 1290.0, GM/pro 1095.6 |
| `chronowait.PVT.LATE` | ↓ | *1279.9 (7)* | *2534.5 (5)* | *2381.0 (10)* | *1523.7 (6)* | 1857.5 (23) | 1363.5 (89) | 1211.3 (49) | fail 0/2, rho – (13) | not written (fails the rule): masters 2104.5, GM 1610.5, pro 1287.4 |
| `chronowait.PVP.EARLY` | ↓ | 947.6 (25) | 933.9 (44) | 1183.5 (45) | 1051.2 (42) | 695.2 (24) | 556.5 (25) | 613.5 (258) | fail 2/6, rho +0.33 (127) | not written (fails the rule): silver/gold/plat 1249.6, dia 1117.4, masters 873.2, GM/pro 654.4 |
| `chronowait.PVP.MID` | ↓ | *1773.2 (15)* | 1294.5 (23) | 1471.6 (23) | 1839.8 (20) | *1085.6 (12)* | *1122.7 (17)* | 851.2 (159) | fail 2/4, rho +0.25 (58) | not written (fails the rule): gold/plat/dia 2334.1, pro 1345.5 |
| `chronowait.PVP.LATE` | ↓ | *2926.0 (4)* | *1817.2 (4)* | *2339.0 (7)* | *2006.8 (4)* | *3859.5 (2)* | *2366.5 (5)* | *1470.9 (18)* | fail 0/0, rho – (16) | no band (fewer than two tiers) |
| `capacitydist.TVZ.EARLY` | ↓ | 293 (21) | 315 (28) | 162 (54) | 86 (47) | 66 (23) | 51 (24) | 41 (53) | – | silver/gold 391, plat 239, dia 124, masters 76, GM 58, pro 46 |
| `capacitydist.TVZ.MID` | ↓ | *632 (12)* | 434 (23) | 333 (46) | 257 (42) | 231 (21) | 131 (24) | 58 (51) | – | gold 484, plat 384, dia 295, masters 244, GM 181, pro 95 |
| `capacitydist.PVZ.EARLY` | ↓ | 312 (22) | 158 (43) | 116 (66) | 92 (20) | 76 (33) | 56 (22) | 26 (123) | – | silver 389, gold 235, plat 137, dia 104, masters 84, GM 66, pro 41 |
| `capacitydist.PVZ.MID` | ↓ | *445 (14)* | 492 (35) | 323 (54) | *215 (18)* | 217 (31) | *110 (19)* | 126 (116) | – | gold 576, plat 408, masters 270, pro 172 |
| `capacitydist.TVT.EARLY` | ↓ | 401 (38) | 237 (29) | *259 (18)* | 234 (20) | 63 (37) | 54 (58) | 38 (104) | pass 1/6, rho -0.36 (71) | silver 483, gold 319, dia 236, masters 148, GM 58, pro 46 |
| `capacitydist.TVT.MID` | ↓ | *611 (16)* | *498 (18)* | *562 (10)* | *312 (17)* | 135 (27) | 105 (50) | 124 (97) | pass 1/4, rho -0.64 (56) | masters 140, GM/pro 130 |
| `capacitydist.TVP.EARLY` | ↓ | 232 (48) | 175 (34) | 163 (51) | 133 (36) | 64 (25) | 58 (26) | 45 (90) | fail 2/6, rho -0.41 (142) | not written (fails the rule): silver 261, gold 203, plat 169, dia 148, masters 98, GM 61, pro 51 |
| `capacitydist.TVP.MID` | ↓ | 310 (27) | 294 (21) | 360 (39) | 273 (25) | 125 (22) | 75 (23) | 72 (82) | fail 1/6, rho -0.29 (96) | not written (fails the rule): silver/gold/plat 403, dia 316, masters 199, GM 100, pro 74 |
| `capacitydist.PVT.EARLY` | ↓ | 180 (49) | 217 (43) | 257 (24) | 194 (33) | 66 (41) | 35 (117) | 30 (105) | fail 2/6, rho -0.25 (138) | not written (fails the rule): silver/gold/plat 288, dia 226, masters 130, GM 50, pro 33 |
| `capacitydist.PVT.MID` | ↓ | 341 (38) | 403 (37) | *234 (18)* | 225 (23) | 168 (33) | 159 (104) | 111 (100) | fail 1/6, rho -0.17 (117) | not written (fails the rule): silver/gold 492, dia 314, masters 196, GM 163, pro 135 |
| `capacitydist.PVP.EARLY` | ↓ | 252 (25) | 144 (44) | 201 (45) | 185 (42) | 177 (24) | 179 (25) | 163 (258) | fail 2/6, rho -0.12 (127) | not written (fails the rule): silver 278, gold/plat 226, dia 193, masters/GM 182, pro 171 |
| `capacitydist.PVP.MID` | ↓ | *380 (15)* | 213 (25) | 130 (23) | 281 (21) | *239 (13)* | *156 (19)* | 164 (167) | fail 2/5, rho -0.13 (63) | not written (fails the rule): gold/plat/dia 339, pro 222 |
| `third.TVZ.GAME` | ↓ | *8710.0 (14)* | 8942.0 (23) | 7185.0 (44) | 4388.0 (37) | 4992.0 (21) | 3633.0 (23) | 3640.0 (49) | – | gold 9820.5, plat 8063.5, dia/masters 6088.5, GM/pro 4316.0 |
| `third.PVZ.GAME` | ↓ | *9726.0 (12)* | 9246.0 (28) | 7619.0 (41) | *5497.0 (12)* | 5951.0 (27) | *5209.5 (17)* | 5185.0 (115) | – | gold 10059.5, plat 8432.5, masters 6785.0, pro 5568.0 |
| `third.TVT.GAME` | ↓ | *11627.0 (18)* | *9449.0 (19)* | *8613.0 (10)* | *8142.0 (17)* | 7493.0 (25) | 6773.0 (41) | 6895.0 (91) | fail 1/5, rho -0.27 (50) | not written (fails the rule): masters 7792.0, GM/pro 7194.0 |
| `third.TVP.GAME` | ↓ | 10837.0 (29) | 9323.0 (23) | 7966.0 (32) | 7423.0 (21) | 8060.0 (20) | *8143.0 (17)* | 8491.0 (59) | fail 4/6, rho -0.22 (81) | not written (fails the rule): silver 11594.0, gold 10080.0, plat/dia/masters/pro 8907.0 |
| `third.PVT.GAME` | ↓ | 8784.0 (31) | 9161.0 (30) | *8780.0 (17)* | *7867.0 (19)* | 6161.0 (28) | 6653.0 (93) | 5981.0 (98) | fail 2/6, rho -0.38 (85) | not written (fails the rule): silver/gold 10415.0, masters/GM 7907.0, pro 6317.0 |
| `third.PVP.GAME` | ↓ | *7634.0 (15)* | 9317.0 (21) | *8947.0 (17)* | *9703.0 (17)* | *7230.0 (6)* | *7880.0 (15)* | 7239.0 (128) | fail 1/4, rho +0.06 (47) | not written (fails the rule): gold 10356.0, pro 8278.0 |
| `army8.TVZ.GAME` | ↑ | *29.0 (17)* | 36.0 (25) | 41.0 (49) | 45.0 (41) | 57.0 (20) | 64.0 (22) | 64.0 (48) | – | gold 33.5, plat 38.5, dia 43.0, masters 51.0, GM/pro 60.5 |
| `army8.PVZ.GAME` | ↑ | *30.0 (19)* | 39.0 (37) | 37.0 (46) | *40.0 (12)* | 42.0 (26) | *50.0 (17)* | 49.0 (104) | – | gold/plat 34.5, masters 39.5, pro 45.5 |
| `army8.TVT.GAME` | ↑ | 28.0 (26) | 30.0 (20) | *31.0 (11)* | *33.0 (17)* | 40.0 (23) | 40.0 (38) | 44.0 (75) | fail 0/5, rho +0.17 (56) | not written (fails the rule): silver 27.0, gold 29.0, masters/GM 35.0, pro 42.0 |
| `army8.TVP.GAME` | ↑ | 40.0 (35) | 34.0 (26) | 44.0 (38) | 48.0 (25) | 63.0 (20) | 54.0 (20) | 65.0 (70) | pass 0/6, rho +0.43 (103) | silver/gold 29.0, plat 39.0, dia 46.0, masters/GM 51.0, pro 59.5 |
| `army8.PVT.GAME` | ↑ | 30.0 (33) | 33.0 (36) | *37.0 (18)* | 33.0 (23) | 40.0 (30) | 41.0 (88) | 50.0 (86) | fail 1/6, rho +0.25 (102) | not written (fails the rule): silver 28.5, gold/dia 31.5, masters 36.5, GM 40.5, pro 45.5 |
| `army8.PVP.GAME` | ↑ | 26.0 (20) | 30.0 (28) | 37.0 (25) | 31.0 (24) | *39.0 (13)* | *41.0 (19)* | 42.0 (153) | fail 2/5, rho +0.37 (70) | not written (fails the rule): silver 24.0, gold 28.0, plat/dia 30.5, pro 36.5 |

Capacity targets (the pro median of capacity / income): `capacitytarget.TVZ.EARLY` 642‰, `capacitytarget.TVZ.MID` 902‰, `capacitytarget.PVZ.EARLY` 643‰, `capacitytarget.PVZ.MID` 1027‰, `capacitytarget.TVT.EARLY` 691‰, `capacitytarget.TVT.MID` 925‰.

Medians in italics: fewer than 20 games, not a tier.
