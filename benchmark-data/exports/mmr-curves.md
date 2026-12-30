# MMR curves (Epic 27, S12)

Written by `benchmark-data/tools/mmr_curve_writer.py curves` (`ant MMR_CURVES`); the module reads `larva-mmr-curves.properties`. MMR-Ranges season 69, Europe scale.

- **Keys:** 146 rated keys of the five band tools, 139 with a curve. A curve rates only when it covers at least three league starts (silver to GM); the others are not rated.
- **Curve:** at every 100 MMR, the weighted 10th to 90th percentiles of the games under a kernel of 150 MMR (widened to 400 until the games within one width have an effective size of 30; under 10 no value). Each percentile improves with MMR; they never cross.
- **League starts:** the median at the league's lowest MMR, and in brackets the leagues it *could be*: where the median's 95 % range (bootstrap by players, inside each matchup and league) reaches that value.
- **Old = new:** share of the corpus's ladder games (weighted) whose new level (the league whose median the value is) is the tier today's bands give them; *within 1*: at most one league apart.

## larva

| Key | Ladder | Pro | MMR | silver | gold | plat | dia | masters | GM | Old = new | Within 1 |
|---|---:|---:|---|---|---|---|---|---|---|---:|---:|
| spawned.EARLY | 1644 | 276 | 1700-5800 | 6.001 (bronze-silver) | 6.519 (silver-plat) | 6.65 (gold-plat) | 6.794 (plat-dia) | 7.189 (dia-masters) | 7.334 (masters-GM) | 47 % | 96 % |
| spawned.MID | 1414 | 265 | 1800-5800 | 5.395 (bronze-gold) | 5.759 (silver-gold) | 6.219 (gold-plat) | 6.824 (plat-dia) | 8.046 (dia-masters) | 8.275 (masters-GM) | 56 % | 100 % |
| spawned.LATE | 858 | 181 | 1900-5800 | - | 4.286 (bronze-plat) | 4.538 (silver-plat) | 5.16 (plat-dia) | 6.968 (dia-masters) | 7.302 (dia-GM) | 59 % | 98 % |
| missed.EARLY | 1644 | 276 | 1700-5800 | 1.917 (bronze-silver) | 1.603 (silver-gold) | 1.162 (gold-plat) | 1.03 (gold-dia) | 0.6393 (dia-masters) | 0.3965 (masters-GM) | 79 % | 99 % |
| missed.MID | 1414 | 265 | 1800-5800 | 3.133 (bronze-gold) | 2.979 (bronze-gold) | 2.556 (gold-dia) | 2.556 (gold-dia) | 1.76 (dia-masters) | 1.359 (masters-GM) | 58 % | 97 % |
| missed.LATE | 858 | 181 | 1900-5800 | - | 3.169 (bronze-dia) | 3.144 (bronze-dia) | 3.144 (bronze-dia) | 2.081 (dia-GM) | 1.923 (dia-GM) | 53 % | 77 % |
| gap.EARLY | 1643 | 276 | 1700-5800 | 377 (bronze-silver) | 332 (silver-gold) | 298 (gold-dia) | 288 (gold-dia) | 232 (dia-GM) | 224 (masters-GM) | 64 % | 100 % |
| gap.MID | 1405 | 264 | 1800-5800 | 499 (bronze-silver) | 453 (silver-gold) | 396 (gold-plat) | 360 (plat-dia) | 247 (dia-masters) | 227 (masters-GM) | 75 % | 100 % |
| gap.LATE | 847 | 181 | 1900-5800 | - | 560 (bronze-gold) | 417 (gold-dia) | 404 (gold-dia) | 286 (dia-masters) | 258 (masters-GM) | 57 % | 99 % |

## milestone

| Key | Ladder | Pro | MMR | silver | gold | plat | dia | masters | GM | Old = new | Within 1 |
|---|---:|---:|---|---|---|---|---|---|---|---:|---:|
| QUEENS_4.ZVP | 221 | 110 | 1900-5600 | - | 8451 (bronze-gold) | 7075 (gold-dia) | 7075 (gold-dia) | 6060 (dia-GM) | 5810 (masters-GM) | 66 % | 97 % |
| QUEENS_4.ZVT | 957 | 99 | 1900-5700 | - | 7891 (bronze-gold) | 7115 (gold-dia) | 6354 (plat-dia) | 5893 (plat-masters) | 5706 (dia-GM) | 73 % | 100 % |
| DRONES_44.ALL | 1292 | 254 | 1800-5800 | 10017 (bronze-silver) | 8928 (silver-gold) | 8000 (gold-dia) | 7520 (plat-dia) | 6880 (dia-GM) | 6560 (masters-GM) | 88 % | 100 % |
| DRONES_44.ZVP | 204 | 106 | 1900-5600 | - | 9248 (bronze-gold) | 7712 (gold-dia) | 7200 (plat-dia) | 6720 (dia-GM) | 6552 (dia-GM) | 62 % | 100 % |
| DRONES_44.ZVT | 947 | 97 | 2000-5700 | - | 8320 (bronze-dia) | 8147 (bronze-dia) | 7744 (bronze-dia) | 6720 (dia-masters) | 6400 (masters-GM) | 79 % | 100 % |
| DRONES_44.ZVZ | 141 | 51 | 2000-5500 | - | 9216 (bronze-plat) | 8640 (bronze-dia) | 8640 (bronze-dia) | 8160 (dia-GM) | 7967 (dia-GM) | 74 % | 100 % |
| DRONES_44.TVZ | 946 | 147 | 2100-5600 | - | 9899 (bronze-dia) | 9899 (bronze-dia) | 9248 (gold-dia) | 7520 (dia-GM) | 7520 (dia-GM) | 74 % | 95 % |
| DRONES_44.PVZ | 188 | 166 | 2000-5500 | - | 8640 (bronze-gold) | 7601 (gold-dia) | 7601 (gold-dia) | 6957 (dia-GM) | 6560 (masters-GM) | 61 % | 100 % |
| DRONES_44.TVT | 1427 | 106 | 2000-5700 | - | 12320 (bronze-dia) | 12000 (bronze-dia) | 12000 (bronze-dia) | 8840 (dia-masters) | 8480 (masters-GM) | 70 % | 93 % |
| DRONES_44.TVP | 837 | 199 | 1800-5800 | 10560 (bronze-gold) | 9760 (bronze-plat) | 9010 (silver-dia) | 8845 (silver-dia) | 8640 (gold-masters) | 8160 (dia-GM) | 55 % | 100 % |
| QUEENS_6.ZVP | 117 | 99 | 1900-5400 | - | 11937 (bronze-dia) | 11877 (bronze-dia) | 11391 (gold-dia) | 9280 (dia-GM) | 8040 (dia-GM) | 26 % | 80 % |
| QUEENS_6.ZVT | 776 | 92 | 2000-5700 | - | 11158 (bronze-plat) | 10175 (bronze-dia) | 8785 (plat-masters) | 8355 (plat-masters) | 7245 (dia-GM) | 46 % | 90 % |
| DRONES_55.ALL | 1083 | 230 | 1900-5800 | - | 10916 (bronze-gold) | 9978 (gold-dia) | 9978 (gold-dia) | 8922 (dia-masters) | 7840 (masters-GM) | 87 % | 96 % |
| DRONES_55.ZVP | 145 | 100 | 1900-5600 | - | 11520 (bronze-plat) | 9952 (silver-dia) | 9152 (gold-masters) | 8032 (dia-GM) | 7832 (dia-GM) | 49 % | 95 % |
| DRONES_55.ZVT | 879 | 92 | 2000-5700 | - | 10301 (bronze-dia) | 10301 (bronze-dia) | 10301 (bronze-dia) | 8320 (dia-masters) | 7840 (masters-GM) | 61 % | 94 % |
| DRONES_55.ZVZ | 59 | 38 | 2000-4400 | - | 10749 (bronze-dia) | 10749 (bronze-dia) | 10640 (bronze-dia) | 10080 (bronze-masters) | - | 51 % | 69 % |
| DRONES_55.TVZ | 860 | 133 | 2100-5600 | - | 13280 (bronze-plat) | 12736 (bronze-dia) | 12000 (silver-dia) | 9440 (dia-GM) | 9280 (dia-GM) | 57 % | 80 % |
| DRONES_55.PVZ | 134 | 158 | 2000-5500 | - | 11712 (bronze-gold) | 10592 (gold-plat) | 9664 (plat-dia) | 8784 (dia-GM) | 8312 (dia-GM) | 56 % | 80 % |
| DRONES_55.TVT | 1124 | 89 | 2300-5700 | - | 16480 (bronze-gold) | 15744 (gold-dia) | 15200 (gold-dia) | 11510 (dia-masters) | 10712 (masters-GM) | 57 % | 82 % |
| DRONES_55.PVT | 707 | 177 | 1800-5800 | 12077 (bronze-dia) | 11840 (bronze-dia) | 11499 (bronze-dia) | 11499 (bronze-dia) | 9920 (dia-masters) | 9513 (dia-GM) | 41 % | 60 % |
| SUPPLY_100.ALL | 1215 | 254 | 1900-5800 | - | 11392 (bronze-plat) | 10839 (bronze-dia) | 10778 (silver-dia) | 9280 (dia-GM) | 9120 (masters-GM) | 73 % | 98 % |
| SUPPLY_100.ZVP | 184 | 106 | 1900-5600 | - | 10759 (bronze-dia) | 10400 (bronze-dia) | 10272 (silver-dia) | 9600 (dia-GM) | 9272 (dia-GM) | 55 % | 87 % |
| SUPPLY_100.ZVT | 904 | 93 | 2000-5700 | - | 12320 (bronze-plat) | 11456 (bronze-dia) | 11232 (bronze-dia) | 9421 (dia-GM) | 9272 (dia-GM) | 77 % | 100 % |
| SUPPLY_100.ZVZ | 127 | 55 | 2200-5400 | - | 10880 (bronze-dia) | 10560 (silver-dia) | 10304 (gold-dia) | 9120 (dia-GM) | 9120 (dia-GM) | 69 % | 91 % |
| SUPPLY_100.TVZ | 918 | 136 | 2000-5600 | - | 12160 (bronze-plat) | 11936 (bronze-plat) | 11200 (gold-dia) | 9440 (dia-GM) | 9440 (dia-GM) | 62 % | 96 % |
| SUPPLY_100.PVZ | 158 | 152 | 1900-5500 | - | 12256 (bronze-gold) | 11136 (gold-plat) | 10592 (gold-dia) | 9760 (dia-GM) | 9752 (dia-GM) | 55 % | 100 % |
| SUPPLY_100.TVP | 783 | 182 | 1800-5600 | 12727 (bronze-gold) | 12416 (bronze-plat) | 11016 (silver-dia) | 10794 (gold-dia) | 9845 (dia-GM) | 9827 (dia-GM) | 50 % | 86 % |
| SUPPLY_100.PVT | 723 | 173 | 1800-5800 | 12960 (bronze-gold) | 12480 (bronze-dia) | 11509 (silver-dia) | 11509 (silver-dia) | 10302 (dia-GM) | 10284 (dia-GM) | 50 % | 89 % |
| DRONES_66.ALL | 882 | 194 | 1900-5800 | - | 14355 (bronze-dia) | 13856 (bronze-dia) | 13024 (gold-dia) | 10272 (dia-masters) | 9120 (masters-GM) | 86 % | 98 % |
| DRONES_66.ZVP | 103 | 86 | 2100-5400 | - | 13708 (bronze-dia) | 13708 (bronze-dia) | 12288 (gold-masters) | 10240 (dia-masters) | 9120 (dia-GM) | 55 % | 71 % |
| DRONES_66.ZVT | 756 | 86 | 2100-5700 | - | 14720 (bronze-dia) | 14432 (bronze-dia) | 13056 (silver-dia) | 10240 (dia-masters) | 9275 (masters-GM) | 50 % | 79 % |
| DRONES_66.ZVZ | 23 | 22 | not rated: covers 1 league start | | | | | | | | |
| DRONES_66.TVZ | 687 | 105 | 2500-5400 | - | - | 13760 (silver-dia) | 13120 (silver-dia) | 11139 (dia-GM) | 11136 (dia-GM) | 51 % | 72 % |
| DRONES_66.PVZ | 85 | 121 | 2300-5400 | - | 13600 (bronze-plat) | 12128 (silver-dia) | 10944 (plat-masters) | 10752 (plat-masters) | 10224 (masters-GM) | 42 % | 82 % |
| SUPPLY_150.ALL | 836 | 208 | 1900-5700 | - | 15744 (bronze-plat) | 14866 (silver-dia) | 14016 (gold-dia) | 11680 (dia-GM) | 11680 (dia-GM) | 70 % | 97 % |
| SUPPLY_150.ZVP | 116 | 84 | 2100-5400 | - | 15200 (bronze-plat) | 14272 (gold-plat) | 13440 (gold-dia) | 12032 (dia-masters) | 11680 (dia-GM) | 66 % | 97 % |
| SUPPLY_150.ZVT | 667 | 84 | 2100-5700 | - | 16640 (bronze-plat) | 15840 (bronze-dia) | 15040 (bronze-dia) | 12192 (dia-masters) | 11840 (dia-GM) | 75 % | 100 % |
| SUPPLY_150.ZVZ | 53 | 40 | 2300-4700 | - | 16320 (bronze-dia) | 15200 (bronze-dia) | 13393 (bronze-dia) | 11520 (dia-masters) | - | 19 % | 43 % |
| SUPPLY_150.TVZ | 736 | 110 | 2200-5400 | - | 17440 (bronze-plat) | 16896 (bronze-plat) | 15488 (plat-dia) | 12192 (dia-GM) | 12160 (dia-GM) | 48 % | 73 % |
| SUPPLY_150.PVZ | 69 | 88 | 2200-5100 | - | 15744 (bronze-plat) | 13920 (silver-masters) | 13760 (gold-GM) | 13760 (gold-GM) | 13272 (plat-GM) | 36 % | 59 % |
| DRONES_80.ALL | 539 | 113 | 1900-5600 | - | 15520 (bronze-dia) | 15200 (bronze-dia) | 14400 (bronze-dia) | 12032 (dia-GM) | 12032 (dia-GM) | 49 % | 70 % |
| DRONES_80.ZVP | 38 | 48 | 2300-4900 | - | 15392 (bronze-dia) | 15072 (bronze-dia) | 14498 (bronze-dia) | 12561 (plat-masters) | - | 56 % | 73 % |
| DRONES_80.ZVT | 498 | 65 | 2400-5700 | - | 16000 (bronze-dia) | 16000 (bronze-dia) | 14240 (bronze-dia) | 12243 (dia-GM) | 11971 (dia-GM) | 55 % | 68 % |
| DRONES_80.TVZ | 52 | 42 | not rated: covers 1 league start | | | | | | | | |
| DRONES_80.PVZ | 28 | 33 | not rated: covers 0 league starts | | | | | | | | |
| SUPPLY_200.ALL | 418 | 112 | 2000-5600 | - | 20320 (bronze-plat) | 18848 (bronze-masters) | 18017 (plat-masters) | 18017 (plat-masters) | 15344 (masters-GM) | 34 % | 69 % |
| SUPPLY_200.ZVP | 36 | 44 | not rated: covers 2 league starts | | | | | | | | |
| SUPPLY_200.ZVT | 374 | 51 | 2500-5800 | - | - | 23072 (silver-plat) | 18917 (gold-masters) | 18766 (gold-masters) | 17112 (masters-GM) | 42 % | 50 % |
| SUPPLY_200.ZVZ | 8 | 17 | not rated: covers 0 league starts | | | | | | | | |
| SUPPLY_200.TVZ | 229 | 52 | not rated: covers 1 league start | | | | | | | | |
| SUPPLY_200.PVZ | 17 | 16 | not rated: covers 0 league starts | | | | | | | | |

## supply

| Key | Ladder | Pro | MMR | silver | gold | plat | dia | masters | GM | Old = new | Within 1 |
|---|---:|---:|---|---|---|---|---|---|---|---:|---:|
| PREVENTIVE_OVERLORDS.ALL | 1490 | 272 | 1900-5800 | - | 250 (silver-gold) | 333 (gold-plat) | 500 (dia-GM) | 500 (dia-GM) | 631 (masters-GM) | 75 % | 100 % |
| PREVENTIVE_OVERLORDS.ZVP | 246 | 109 | 1900-5400 | - | 250 (silver-plat) | 500 (plat-dia) | 500 (plat-dia) | 667 (dia-GM) | 800 (masters-GM) | 53 % | 92 % |
| PREVENTIVE_OVERLORDS.ZVT | 988 | 101 | 2100-5700 | - | 283 (bronze-plat) | 333 (bronze-dia) | 400 (silver-masters) | 480 (plat-masters) | 539 (masters-GM) | 59 % | 100 % |
| PREVENTIVE_OVERLORDS.ZVZ | 256 | 62 | 2000-5500 | - | 250 (bronze-dia) | 297 (bronze-masters) | 313 (silver-masters) | 313 (silver-masters) | 500 (masters-GM) | 62 % | 87 % |
| PREVENTIVE_DEPOTS.TVZ | 975 | 134 | 2100-5500 | - | 250 (bronze-gold) | 483 (silver-GM) | 483 (silver-GM) | 653 (dia-GM) | 667 (dia-GM) | 93 % | 100 % |
| PREVENTIVE_PYLONS.PVZ | 190 | 175 | 2100-5400 | - | 500 (bronze-dia) | 500 (bronze-dia) | 667 (gold-masters) | 674 (plat-GM) | 800 (plat-GM) | 68 % | 100 % |
| PREVENTIVE_DEPOTS.TVT | 1503 | 112 | 1800-5700 | 457 (bronze-masters) | 457 (bronze-masters) | 457 (bronze-masters) | 500 (bronze-masters) | 500 (bronze-masters) | 667 (dia-GM) | 83 % | 89 % |

## production

| Key | Ladder | Pro | MMR | silver | gold | plat | dia | masters | GM | Old = new | Within 1 |
|---|---:|---:|---|---|---|---|---|---|---|---:|---:|
| workerprod.TVZ.EARLY | 1062 | 157 | 1900-5600 | - | 573 (bronze-plat) | 604 (bronze-plat) | 740 (plat-dia) | 887 (dia-masters) | 916 (dia-GM) | 65 % | 91 % |
| workerprod.TVZ.MID | 994 | 153 | 2100-5600 | - | 217 (bronze-gold) | 306 (gold-dia) | 340 (gold-dia) | 527 (dia-GM) | 527 (dia-GM) | 70 % | 99 % |
| workerprod.PVZ.EARLY | 264 | 182 | 1800-5600 | 409 (bronze-silver) | 528 (bronze-gold) | 703 (gold-plat) | 774 (plat-masters) | 843 (plat-masters) | 877 (dia-GM) | 81 % | 100 % |
| workerprod.PVZ.MID | 217 | 173 | 2000-5500 | - | 285 (bronze-plat) | 325 (bronze-dia) | 387 (plat-dia) | 470 (dia-masters) | 517 (dia-GM) | 47 % | 84 % |
| workerprod.TVT.EARLY | 1803 | 124 | 1700-5700 | 469 (bronze-silver) | 538 (silver-gold) | 613 (gold-dia) | 640 (gold-dia) | 847 (dia-masters) | 876 (masters-GM) | 52 % | 82 % |
| workerprod.TVT.MID | 1540 | 116 | 1800-5700 | 163 (bronze-silver) | 250 (bronze-plat) | 312 (silver-dia) | 377 (gold-dia) | 586 (dia-GM) | 616 (dia-GM) | 73 % | 100 % |
| workerprod.TVP.MID | 942 | 217 | 1800-5800 | 214 (bronze-gold) | 265 (bronze-plat) | 293 (bronze-dia) | 369 (plat-masters) | 407 (plat-masters) | 489 (masters-GM) | 37 % | 100 % |
| workerprod.PVT.MID | 969 | 223 | 1700-5900 | 208 (bronze-silver) | 249 (bronze-gold) | 336 (gold-dia) | 341 (gold-dia) | 473 (dia-GM) | 473 (dia-GM) | 59 % | 95 % |
| workerprod.TVZ.TO6MIN | 1009 | 146 | 1900-5600 | - | 595 (bronze-plat) | 618 (bronze-plat) | 703 (plat-dia) | 827 (dia-GM) | 862 (dia-GM) | 72 % | 87 % |
| workerprod.PVZ.TO6MIN | 231 | 175 | 1800-5500 | 548 (bronze-gold) | 554 (bronze-gold) | 667 (gold-masters) | 678 (gold-masters) | 748 (dia-masters) | 831 (masters-GM) | 75 % | 98 % |
| workerprod.TVT.TO6MIN | 1614 | 108 | 1700-5700 | 532 (bronze-silver) | 619 (silver-gold) | 668 (gold-dia) | 668 (gold-dia) | 846 (dia-masters) | 868 (masters-GM) | 64 % | 100 % |
| workerprod.TVP.TO6MIN | 998 | 213 | 1700-5800 | 554 (bronze-silver) | 614 (bronze-gold) | 668 (silver-dia) | 711 (gold-dia) | 799 (dia-masters) | 848 (dia-GM) | 71 % | 100 % |
| workerprod.PVT.TO6MIN | 986 | 213 | 1700-5900 | 564 (bronze-silver) | 619 (bronze-dia) | 642 (gold-dia) | 642 (gold-dia) | 742 (dia-masters) | 775 (dia-GM) | 60 % | 100 % |
| armyprod.PVZ.EARLY | 262 | 182 | 1800-5600 | 339 (bronze-silver) | 409 (bronze-dia) | 418 (silver-dia) | 427 (silver-dia) | 518 (dia-GM) | 520 (dia-GM) | 62 % | 88 % |
| armyprod.PVZ.LATE | 81 | 115 | 2300-5400 | - | 414 (bronze-dia) | 414 (bronze-dia) | 436 (gold-dia) | 479 (dia-masters) | 516 (dia-GM) | 49 % | 67 % |
| armyprod.PVT.EARLY | 1108 | 233 | 1700-5900 | 425 (bronze-dia) | 425 (bronze-dia) | 425 (bronze-dia) | 447 (bronze-masters) | 489 (plat-masters) | 511 (dia-GM) | 73 % | 100 % |
| armyprod.PVP.EARLY | 279 | 261 | 1800-5900 | 318 (bronze-silver) | 374 (silver-gold) | 439 (silver-dia) | 447 (gold-dia) | 489 (dia-GM) | 515 (dia-GM) | 74 % | 99 % |
| armyprod.PVZ.GAME | 262 | 182 | 1800-5600 | 330 (bronze-silver) | 373 (bronze-gold) | 419 (gold-dia) | 426 (gold-dia) | 501 (dia-GM) | 517 (dia-GM) | 64 % | 95 % |
| armygap.TVZ.EARLY | 1061 | 157 | 1900-5600 | - | 360 (bronze-gold) | 298 (gold-plat) | 240 (plat-dia) | 156 (dia-GM) | 138 (dia-GM) | 72 % | 100 % |
| armygap.TVZ.MID | 994 | 153 | 2100-5600 | - | 457 (bronze-gold) | 419 (gold-plat) | 370 (plat-dia) | 262 (dia-GM) | 256 (dia-GM) | 55 % | 97 % |
| armygap.TVZ.LATE | 658 | 98 | 2500-5400 | - | - | 440 (silver-plat) | 405 (plat-GM) | 360 (plat-GM) | 360 (plat-GM) | 45 % | 83 % |
| armygap.TVT.EARLY | 1801 | 124 | 1700-5700 | 367 (bronze-gold) | 343 (silver-gold) | 316 (silver-dia) | 285 (gold-dia) | 201 (dia-masters) | 151 (masters-GM) | 81 % | 100 % |
| armygap.TVT.MID | 1540 | 116 | 1800-5700 | 515 (bronze-silver) | 476 (bronze-plat) | 465 (bronze-dia) | 432 (gold-dia) | 297 (dia-masters) | 263 (masters-GM) | 57 % | 96 % |
| armygap.TVP.EARLY | 1121 | 233 | 1700-5800 | 350 (bronze-gold) | 337 (bronze-gold) | 275 (gold-dia) | 250 (gold-dia) | 205 (dia-masters) | 133 (masters-GM) | 66 % | 100 % |
| armygap.TVP.MID | 942 | 217 | 1800-5800 | 440 (bronze-plat) | 440 (bronze-plat) | 417 (bronze-plat) | 366 (gold-dia) | 288 (dia-GM) | 263 (dia-GM) | 56 % | 98 % |
| armygap.TVZ.GAME | 1061 | 157 | 1900-5600 | - | 427 (bronze-gold) | 378 (gold-plat) | 348 (plat-dia) | 300 (dia-GM) | 276 (dia-GM) | 70 % | 100 % |
| armygap.TVT.GAME | 1801 | 124 | 1700-5700 | 398 (bronze-plat) | 394 (bronze-plat) | 377 (bronze-dia) | 348 (gold-dia) | 263 (dia-masters) | 249 (masters-GM) | 70 % | 97 % |
| armygap.TVP.GAME | 1121 | 233 | 1700-5800 | 398 (bronze-gold) | 396 (bronze-gold) | 367 (bronze-plat) | 333 (gold-dia) | 278 (dia-GM) | 264 (dia-GM) | 70 % | 100 % |
| reactor.TVZ.EARLY | 1012 | 151 | 2000-5600 | - | 463 (bronze-dia) | 477 (bronze-dia) | 553 (plat-dia) | 706 (dia-GM) | 776 (dia-GM) | 50 % | 98 % |
| reactor.TVZ.MID | 978 | 151 | 2000-5600 | - | 331 (bronze-gold) | 389 (gold-plat) | 447 (plat-masters) | 540 (dia-GM) | 540 (dia-GM) | 71 % | 96 % |
| reactor.TVT.EARLY | 1636 | 113 | 1700-5700 | 386 (bronze-dia) | 444 (bronze-dia) | 444 (bronze-dia) | 455 (bronze-dia) | 631 (dia-masters) | 696 (masters-GM) | 75 % | 100 % |
| reactor.TVT.MID | 1512 | 116 | 1800-5700 | 324 (bronze-plat) | 324 (bronze-plat) | 338 (bronze-dia) | 423 (plat-dia) | 559 (dia-GM) | 570 (dia-GM) | 74 % | 99 % |
| reactor.TVP.EARLY | 1065 | 229 | 1800-5800 | 413 (bronze-gold) | 461 (bronze-plat) | 511 (silver-dia) | 518 (silver-dia) | 680 (dia-GM) | 715 (masters-GM) | 80 % | 98 % |
| reactor.TVP.MID | 932 | 216 | 1800-5800 | 329 (bronze-plat) | 329 (bronze-plat) | 369 (bronze-plat) | 427 (plat-masters) | 478 (dia-GM) | 498 (dia-GM) | 57 % | 100 % |
| mulewait.TVZ.EARLY | 1054 | 156 | 1900-5600 | - | 481 (bronze-plat) | 457 (bronze-plat) | 233 (plat-dia) | 139 (dia-masters) | 96.82 (masters-GM) | 80 % | 92 % |
| mulewait.TVZ.MID | 975 | 150 | 2000-5600 | - | 1024 (bronze-plat) | 920 (gold-dia) | 834 (gold-dia) | 553 (dia-GM) | 553 (dia-GM) | 72 % | 97 % |
| mulewait.TVZ.LATE | 637 | 97 | 2500-5300 | - | - | 1283 (silver-masters) | 1250 (silver-masters) | 1250 (silver-masters) | 1003 (dia-GM) | 32 % | 56 % |
| mulewait.TVT.EARLY | 1790 | 124 | 1700-5700 | 624 (bronze-silver) | 510 (bronze-plat) | 406 (silver-dia) | 364 (gold-dia) | 205 (dia-masters) | 121 (masters-GM) | 66 % | 96 % |
| mulewait.TVP.EARLY | 1115 | 233 | 1700-5800 | 510 (bronze-plat) | 471 (bronze-plat) | 409 (silver-plat) | 301 (gold-dia) | 133 (dia-GM) | 106 (dia-GM) | 55 % | 100 % |
| chronowait.PVZ.EARLY | 260 | 182 | 1900-5600 | - | 1117 (bronze-gold) | 928 (silver-plat) | 804 (gold-masters) | 751 (plat-masters) | 626 (masters-GM) | 69 % | 100 % |
| chronowait.PVZ.MID | 196 | 172 | 2000-5500 | - | 1633 (bronze-dia) | 1633 (bronze-dia) | 1622 (bronze-dia) | 1042 (dia-masters) | 886 (masters-GM) | 49 % | 98 % |
| chronowait.PVZ.LATE | 73 | 112 | 2400-5400 | - | 2195 (bronze-dia) | 1994 (bronze-masters) | 1806 (bronze-masters) | 1804 (bronze-masters) | 1181 (dia-GM) | 0 % | 59 % |
| capacitydist.TVZ.EARLY | 1062 | 157 | 1900-5600 | - | 305 (bronze-plat) | 280 (bronze-plat) | 123 (plat-dia) | 68.72 (dia-GM) | 53.41 (dia-GM) | 66 % | 80 % |
| capacitydist.TVZ.MID | 994 | 153 | 2100-5600 | - | 513 (bronze-plat) | 414 (gold-dia) | 398 (gold-dia) | 231 (dia-GM) | 185 (dia-GM) | 80 % | 97 % |
| capacitydist.PVZ.EARLY | 264 | 182 | 1800-5600 | 312 (bronze-silver) | 237 (bronze-gold) | 128 (gold-plat) | 87.81 (plat-masters) | 87.81 (plat-masters) | 60.35 (dia-GM) | 67 % | 100 % |
| capacitydist.PVZ.MID | 217 | 173 | 2000-5500 | - | 512 (bronze-gold) | 343 (silver-dia) | 343 (silver-dia) | 213 (dia-GM) | 196 (dia-GM) | 52 % | 87 % |
| capacitydist.TVP.EARLY | 1121 | 233 | 1700-5800 | 241 (bronze-gold) | 219 (bronze-plat) | 174 (silver-dia) | 150 (gold-dia) | 74.74 (dia-GM) | 59.35 (masters-GM) | 60 % | 97 % |
| capacitydist.TVP.MID | 942 | 217 | 1800-5800 | 328 (bronze-plat) | 328 (bronze-plat) | 328 (bronze-plat) | 224 (gold-masters) | 203 (gold-masters) | 100 (dia-GM) | 35 % | 93 % |
| third.TVZ.GAME | 996 | 146 | 2000-5600 | - | 8640 (bronze-plat) | 8134 (bronze-dia) | 7755 (silver-dia) | 3734 (dia-GM) | 3693 (dia-GM) | 62 % | 78 % |
| third.PVZ.GAME | 172 | 168 | 2000-5500 | - | 9214 (bronze-gold) | 8245 (gold-plat) | 7155 (plat-dia) | 5836 (dia-GM) | 5836 (dia-GM) | 53 % | 92 % |
| third.PVT.GAME | 843 | 204 | 1800-5900 | 9093 (bronze-dia) | 9093 (bronze-dia) | 8797 (bronze-dia) | 8797 (bronze-dia) | 6537 (dia-GM) | 6537 (dia-GM) | 65 % | 71 % |
| army8.TVZ.GAME | 960 | 135 | 1900-5600 | - | 31.8 (bronze-gold) | 37.8 (gold-dia) | 42.8 (gold-dia) | 56 (dia-GM) | 57.05 (dia-GM) | 65 % | 91 % |
| army8.PVZ.GAME | 200 | 154 | 1900-5500 | - | 34.01 (bronze-plat) | 37.73 (silver-dia) | 37.73 (silver-dia) | 41 (dia-masters) | 49.05 (masters-GM) | 39 % | 91 % |
| army8.TVP.GAME | 870 | 181 | 1800-5800 | 37.54 (bronze-plat) | 37.54 (bronze-plat) | 44 (bronze-masters) | 45.8 (gold-masters) | 56.54 (dia-GM) | 56.54 (dia-GM) | 69 % | 99 % |
| army8.PVP.GAME | 176 | 156 | 1900-5600 | - | 28 (bronze-gold) | 34.89 (silver-masters) | 34.89 (silver-masters) | 37.38 (gold-GM) | 43 (dia-GM) | 37 % | 92 % |

## sq

| Key | Ladder | Pro | MMR | silver | gold | plat | dia | masters | GM | Old = new | Within 1 |
|---|---:|---:|---|---|---|---|---|---|---|---:|---:|
| sq.ZVP | 273 | 110 | 1900-5600 | - | 83 (silver-gold) | 96.8 (gold-dia) | 103 (plat-masters) | 114 (dia-masters) | 127 (masters-GM) | 66 % | 100 % |
| sq.ZVT | 1048 | 104 | 1900-5800 | - | 81.2 (silver-gold) | 91.53 (gold-plat) | 100 (plat-dia) | 117 (dia-masters) | 123 (masters-GM) | 72 % | 100 % |
| sq.ZVZ | 322 | 62 | 1900-5600 | - | 83.43 (silver-plat) | 87 (silver-dia) | 92.8 (plat-dia) | 108 (dia-GM) | 109 (dia-GM) | 69 % | 100 % |
| sq.TVZ | 1063 | 157 | 1900-5600 | - | 79 (bronze-gold) | 85.8 (gold-plat) | 96.8 (plat-dia) | 112 (dia-GM) | 117 (dia-GM) | 88 % | 100 % |
| sq.TVP | 1121 | 234 | 1700-5800 | 78.68 (bronze-gold) | 79.21 (bronze-gold) | 86.8 (gold-plat) | 96.9 (plat-dia) | 110 (dia-masters) | 120 (dia-GM) | 60 % | 100 % |
| sq.TVT | 1801 | 126 | 1700-5700 | 74 (bronze-silver) | 80.4 (silver-gold) | 85.8 (silver-dia) | 89 (plat-dia) | 109 (dia-masters) | 114 (dia-GM) | 82 % | 100 % |
| sq.PVZ | 263 | 182 | 1800-5600 | 78.3 (bronze-gold) | 81.8 (bronze-gold) | 90.8 (gold-plat) | 99.6 (plat-dia) | 111 (dia-masters) | 119 (masters-GM) | 77 % | 100 % |
| sq.PVT | 1110 | 234 | 1700-5900 | 86.22 (bronze-dia) | 87.4 (bronze-dia) | 89.27 (bronze-dia) | 92.4 (gold-dia) | 112 (dia-masters) | 115 (dia-GM) | 70 % | 100 % |
| sqminerals.ZVP | 273 | 110 | 1900-5600 | - | 84 (bronze-gold) | 96.2 (gold-plat) | 101 (gold-dia) | 116 (dia-masters) | 119 (masters-GM) | 73 % | 100 % |
| sqminerals.ZVT | 1048 | 104 | 1900-5800 | - | 82.8 (bronze-gold) | 89.98 (gold-dia) | 93.6 (gold-dia) | 115 (dia-GM) | 117 (masters-GM) | 72 % | 100 % |
| sqminerals.ZVZ | 322 | 62 | 1900-5600 | - | 90.84 (silver-plat) | 92.4 (silver-dia) | 95.8 (gold-dia) | 111 (dia-GM) | 112 (dia-GM) | 70 % | 100 % |
| sqminerals.TVZ | 1062 | 157 | 1900-5600 | - | 80.8 (bronze-gold) | 85.8 (gold-plat) | 102 (plat-dia) | 114 (dia-GM) | 120 (masters-GM) | 82 % | 100 % |
| sqminerals.TVP | 1121 | 234 | 1700-5800 | 81 (bronze-gold) | 84.2 (bronze-plat) | 91.8 (gold-plat) | 103 (plat-dia) | 116 (dia-GM) | 120 (dia-GM) | 68 % | 100 % |
| sqminerals.TVT | 1801 | 126 | 1700-5700 | 83.68 (bronze-gold) | 87 (bronze-plat) | 87.8 (bronze-dia) | 91 (gold-dia) | 109 (dia-masters) | 113 (masters-GM) | 66 % | 100 % |
| sqminerals.PVZ | 263 | 182 | 1800-5600 | 87.25 (bronze-gold) | 87.25 (bronze-gold) | 93.8 (silver-plat) | 102 (plat-dia) | 112 (dia-GM) | 115 (dia-GM) | 80 % | 100 % |
| sqminerals.PVT | 1110 | 234 | 1700-5900 | 88.22 (bronze-gold) | 91.4 (bronze-dia) | 93.29 (bronze-dia) | 95.8 (gold-dia) | 112 (dia-GM) | 114 (dia-GM) | 61 % | 94 % |
| sqminerals.PVP | 281 | 266 | 1800-5900 | 89 (bronze-gold) | 94 (bronze-plat) | 96.74 (silver-dia) | 97 (silver-dia) | 105 (dia-GM) | 107 (dia-GM) | 71 % | 98 % |
| sqgas.ZVP | 272 | 110 | 1900-5600 | - | 55.87 (bronze-gold) | 62.2 (gold-plat) | 70 (gold-masters) | 76.4 (dia-GM) | 78 (dia-GM) | 78 % | 100 % |
| sqgas.ZVT | 1048 | 104 | 1900-5800 | - | 47.6 (bronze-plat) | 51.43 (silver-dia) | 54.8 (gold-dia) | 64.14 (dia-GM) | 64.14 (dia-GM) | 67 % | 96 % |
| sqgas.TVZ | 1058 | 156 | 1900-5600 | - | 55.93 (bronze-GM) | 55.93 (bronze-GM) | 55.93 (bronze-GM) | 58 (silver-GM) | 61.05 (dia-GM) | 61 % | 97 % |
| sqgas.TVP | 1116 | 234 | 1800-5800 | 61.22 (bronze-dia) | 61.22 (bronze-dia) | 61.53 (bronze-dia) | 64.8 (bronze-masters) | 71.8 (dia-GM) | 76.07 (dia-GM) | 72 % | 98 % |
| sqgas.TVT | 1797 | 126 | 1700-5700 | 61 (bronze-plat) | 61 (bronze-plat) | 62.2 (bronze-plat) | 66.8 (bronze-dia) | 76 (dia-GM) | 78.05 (dia-GM) | 59 % | 92 % |
| sqgas.PVT | 1107 | 234 | 1700-5900 | 49.86 (bronze-plat) | 50.32 (bronze-plat) | 53 (bronze-dia) | 56.6 (gold-dia) | 69.28 (dia-GM) | 69.38 (dia-GM) | 49 % | 94 % |
| sqgas.PVP | 279 | 265 | 1800-5900 | 53.52 (bronze-gold) | 53.52 (bronze-gold) | 67.4 (gold-dia) | 70.78 (plat-masters) | 77 (dia-GM) | 77.91 (dia-GM) | 76 % | 98 % |
