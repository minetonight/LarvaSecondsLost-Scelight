# MMR curves (Epic 27, S12)

Written by `benchmark-data/tools/mmr_curve_writer.py curves` (`ant MMR_CURVES`); the module reads `larva-mmr-curves.properties`. MMR-Ranges season 69, Europe scale.

- **Keys:** 146 rated keys of the five band tools, 136 with a curve. A curve rates only when it covers at least three league starts (silver to GM); the others are not rated.
- **Curve:** at every 100 MMR, the weighted 10th to 90th percentiles of the games under a kernel of 150 MMR (widened to 400 until the games within one width have an effective size of 30; under 10 no value). Each percentile improves with MMR; they never cross.
- **League starts:** the median at the league's lowest MMR, and in brackets the leagues it *could be*: where the median's 95 % range (bootstrap by players, inside each matchup and league) reaches that value.
- **Old = new:** share of the corpus's ladder games (weighted) whose new level (the league whose median the value is) is the tier today's bands give them; *within 1*: at most one league apart.

## larva

| Key | Ladder | Pro | MMR | silver | gold | plat | dia | masters | GM | Old = new | Within 1 |
|---|---:|---:|---|---|---|---|---|---|---|---:|---:|
| spawned.EARLY | 1644 | 276 | 1800-5800 | 6.045 (bronze-silver) | 6.543 (silver-plat) | 6.64 (silver-dia) | 6.794 (gold-dia) | 7.186 (dia-masters) | 7.345 (masters-GM) | 46 % | 97 % |
| spawned.MID | 1414 | 265 | 1800-5800 | 5.424 (bronze-gold) | 5.652 (bronze-plat) | 6.206 (gold-plat) | 6.817 (plat-dia) | 8.006 (dia-masters) | 8.33 (masters-GM) | 59 % | 100 % |
| spawned.LATE | 858 | 181 | 1900-5800 | - | 4.536 (bronze-plat) | 4.543 (bronze-plat) | 5.192 (gold-dia) | 6.785 (dia-masters) | 7.353 (masters-GM) | 57 % | 100 % |
| missed.EARLY | 1644 | 276 | 1800-5800 | 1.958 (bronze-silver) | 1.631 (silver-gold) | 1.207 (gold-plat) | 1.035 (plat-dia) | 0.5898 (dia-masters) | 0.3531 (masters-GM) | 74 % | 99 % |
| missed.MID | 1414 | 265 | 1800-5800 | 3.429 (bronze-gold) | 3.14 (bronze-gold) | 2.571 (gold-dia) | 2.571 (gold-dia) | 1.749 (dia-masters) | 1.398 (masters-GM) | 64 % | 100 % |
| missed.LATE | 858 | 181 | 1900-5800 | - | 3.205 (bronze-dia) | 3.179 (bronze-dia) | 3.179 (bronze-dia) | 2.397 (dia-masters) | 1.929 (dia-GM) | 56 % | 82 % |
| gap.EARLY | 1643 | 276 | 1800-5800 | 379 (bronze-silver) | 342 (bronze-gold) | 302 (gold-dia) | 290 (plat-dia) | 230 (dia-GM) | 218 (masters-GM) | 59 % | 100 % |
| gap.MID | 1405 | 264 | 1800-5800 | 483 (bronze-gold) | 447 (bronze-gold) | 401 (gold-plat) | 370 (gold-dia) | 250 (dia-masters) | 221 (masters-GM) | 79 % | 100 % |
| gap.LATE | 847 | 181 | 1900-5700 | - | 497 (bronze-plat) | 421 (silver-dia) | 405 (gold-dia) | 291 (dia-masters) | 258 (masters-GM) | 56 % | 97 % |

## milestone

| Key | Ladder | Pro | MMR | silver | gold | plat | dia | masters | GM | Old = new | Within 1 |
|---|---:|---:|---|---|---|---|---|---|---|---:|---:|
| QUEENS_4.ZVP | 221 | 110 | 1900-5500 | - | 8061 (bronze-dia) | 7418 (bronze-dia) | 7418 (bronze-dia) | 6060 (dia-GM) | 5807 (dia-GM) | 68 % | 91 % |
| QUEENS_4.ZVT | 957 | 99 | 2000-5700 | - | 7867 (bronze-plat) | 7198 (gold-dia) | 6537 (plat-dia) | 5893 (plat-GM) | 5706 (dia-GM) | 65 % | 100 % |
| DRONES_44.ALL | 1292 | 254 | 1800-5800 | 10400 (bronze-silver) | 9088 (silver-gold) | 8256 (gold-plat) | 7520 (plat-dia) | 6880 (dia-GM) | 6560 (masters-GM) | 92 % | 100 % |
| DRONES_44.ZVP | 204 | 106 | 1900-5500 | - | 9056 (bronze-gold) | 8000 (gold-dia) | 7392 (plat-dia) | 6880 (dia-GM) | 6560 (dia-GM) | 75 % | 99 % |
| DRONES_44.ZVT | 947 | 97 | 2000-5700 | - | 8428 (bronze-plat) | 8349 (bronze-dia) | 7552 (plat-dia) | 6592 (dia-masters) | 6400 (dia-GM) | 85 % | 98 % |
| DRONES_44.ZVZ | 141 | 51 | 2000-5500 | - | 9440 (bronze-dia) | 9216 (bronze-dia) | 9120 (bronze-dia) | 8320 (dia-GM) | 8160 (dia-GM) | 58 % | 98 % |
| DRONES_44.TVZ | 946 | 147 | 2100-5600 | - | 10025 (bronze-dia) | 10025 (bronze-dia) | 9664 (bronze-dia) | 7552 (dia-masters) | 7360 (dia-GM) | 41 % | 91 % |
| DRONES_44.PVZ | 188 | 166 | 1900-5500 | - | 8640 (bronze-gold) | 7776 (gold-dia) | 7680 (gold-dia) | 6880 (dia-GM) | 6560 (masters-GM) | 61 % | 100 % |
| DRONES_44.TVT | 1427 | 106 | 2000-5700 | - | 12320 (bronze-dia) | 12000 (bronze-dia) | 12000 (bronze-dia) | 9216 (dia-masters) | 8480 (masters-GM) | 74 % | 91 % |
| DRONES_44.TVP | 837 | 199 | 1800-5800 | 12320 (bronze-silver) | 10496 (bronze-plat) | 9632 (silver-dia) | 9280 (gold-dia) | 8800 (plat-masters) | 8160 (masters-GM) | 61 % | 90 % |
| QUEENS_6.ZVP | 117 | 99 | 1900-5400 | - | 12654 (bronze-dia) | 12654 (bronze-dia) | 12654 (bronze-dia) | 9280 (dia-GM) | 8203 (dia-GM) | 22 % | 72 % |
| QUEENS_6.ZVT | 776 | 92 | 2000-5700 | - | 11310 (bronze-plat) | 10225 (bronze-dia) | 8925 (plat-masters) | 8367 (plat-masters) | 7258 (masters-GM) | 43 % | 89 % |
| DRONES_55.ALL | 1083 | 230 | 1900-5800 | - | 11353 (bronze-plat) | 10020 (gold-dia) | 10020 (gold-dia) | 9152 (dia-masters) | 7840 (masters-GM) | 83 % | 97 % |
| DRONES_55.ZVP | 145 | 100 | 2000-5500 | - | 11616 (bronze-plat) | 9952 (silver-dia) | 9312 (gold-masters) | 8160 (dia-GM) | 7840 (dia-GM) | 58 % | 97 % |
| DRONES_55.ZVT | 879 | 92 | 2000-5700 | - | 10475 (bronze-dia) | 10475 (bronze-dia) | 10475 (bronze-dia) | 8480 (dia-masters) | 7840 (masters-GM) | 61 % | 96 % |
| DRONES_55.ZVZ | 59 | 38 | not rated: covers 2 league starts | | | | | | | | |
| DRONES_55.TVZ | 860 | 133 | 2300-5600 | - | 13280 (bronze-dia) | 12992 (bronze-dia) | 12000 (gold-dia) | 9472 (dia-masters) | 9112 (dia-GM) | 68 % | 83 % |
| DRONES_55.PVZ | 134 | 158 | 1900-5500 | - | 11808 (bronze-gold) | 10912 (gold-plat) | 10112 (plat-dia) | 8780 (dia-GM) | 8160 (dia-GM) | 55 % | 79 % |
| DRONES_55.TVT | 1124 | 89 | 2400-5700 | - | 16480 (bronze-plat) | 16096 (bronze-dia) | 15360 (gold-dia) | 11914 (dia-masters) | 10712 (masters-GM) | 50 % | 87 % |
| DRONES_55.PVT | 707 | 177 | 2000-5800 | - | 12379 (bronze-dia) | 12379 (bronze-dia) | 12379 (bronze-dia) | 9931 (dia-masters) | 9640 (masters-GM) | 38 % | 71 % |
| SUPPLY_100.ALL | 1215 | 254 | 1900-5800 | - | 11739 (bronze-gold) | 10976 (gold-dia) | 10880 (gold-dia) | 9312 (dia-GM) | 9272 (dia-GM) | 72 % | 100 % |
| SUPPLY_100.ZVP | 184 | 106 | 1900-5600 | - | 10803 (bronze-dia) | 10691 (bronze-dia) | 10691 (bronze-dia) | 9632 (dia-GM) | 9272 (dia-GM) | 56 % | 85 % |
| SUPPLY_100.ZVT | 904 | 93 | 2100-5700 | - | 12640 (bronze-plat) | 12288 (bronze-plat) | 11072 (gold-dia) | 9424 (dia-GM) | 9272 (dia-GM) | 72 % | 100 % |
| SUPPLY_100.ZVZ | 127 | 55 | 2100-5400 | - | 10880 (bronze-dia) | 10816 (bronze-dia) | 10560 (bronze-dia) | 9120 (dia-GM) | 9120 (dia-GM) | 71 % | 92 % |
| SUPPLY_100.TVZ | 918 | 136 | 2100-5600 | - | 12160 (bronze-dia) | 12000 (bronze-dia) | 11200 (plat-dia) | 9440 (dia-GM) | 9433 (dia-GM) | 59 % | 96 % |
| SUPPLY_100.PVZ | 158 | 152 | 1800-5500 | 13280 (bronze-silver) | 12096 (bronze-gold) | 11232 (gold-plat) | 10752 (gold-dia) | 9760 (dia-GM) | 9600 (dia-GM) | 70 % | 100 % |
| SUPPLY_100.TVP | 783 | 182 | 1800-5600 | 12960 (bronze-gold) | 12640 (bronze-plat) | 12032 (silver-plat) | 11200 (gold-masters) | 10080 (dia-GM) | 9920 (dia-GM) | 47 % | 75 % |
| SUPPLY_100.PVT | 723 | 173 | 1900-5800 | - | 12800 (bronze-dia) | 12640 (silver-dia) | 12064 (silver-dia) | 10506 (dia-GM) | 10400 (dia-GM) | 46 % | 75 % |
| DRONES_66.ALL | 882 | 194 | 1900-5800 | - | 14303 (bronze-dia) | 14112 (bronze-dia) | 13312 (gold-dia) | 10592 (dia-masters) | 9120 (masters-GM) | 88 % | 98 % |
| DRONES_66.ZVP | 103 | 86 | 2100-5400 | - | 13638 (bronze-masters) | 13495 (bronze-masters) | 12416 (gold-masters) | 11693 (plat-masters) | 9120 (masters-GM) | 40 % | 65 % |
| DRONES_66.ZVT | 756 | 86 | 2100-5700 | - | 14720 (bronze-dia) | 14656 (bronze-dia) | 13920 (bronze-dia) | 10400 (dia-masters) | 9280 (masters-GM) | 62 % | 82 % |
| DRONES_66.ZVZ | 23 | 22 | not rated: covers 0 league starts | | | | | | | | |
| DRONES_66.TVZ | 687 | 105 | 2500-5300 | - | - | 13760 (silver-dia) | 13184 (gold-masters) | 11045 (dia-GM) | 11020 (dia-GM) | 49 % | 74 % |
| DRONES_66.PVZ | 85 | 121 | 2400-5400 | - | 13600 (bronze-plat) | 12832 (bronze-dia) | 11936 (bronze-dia) | 11056 (plat-masters) | 9920 (masters-GM) | 46 % | 83 % |
| SUPPLY_150.ALL | 836 | 208 | 2000-5700 | - | 15776 (bronze-plat) | 15296 (silver-plat) | 14016 (plat-dia) | 12192 (dia-masters) | 11680 (dia-GM) | 78 % | 100 % |
| SUPPLY_150.ZVP | 116 | 84 | 2100-5400 | - | 15296 (bronze-plat) | 14432 (silver-dia) | 13440 (plat-dia) | 12184 (dia-masters) | 11680 (masters-GM) | 65 % | 99 % |
| SUPPLY_150.ZVT | 667 | 84 | 2200-5700 | - | 16384 (bronze-plat) | 15840 (bronze-plat) | 15040 (bronze-dia) | 12352 (dia-masters) | 11840 (masters-GM) | 79 % | 100 % |
| SUPPLY_150.ZVZ | 53 | 40 | 2500-4400 | - | - | 16320 (silver-dia) | 14048 (silver-dia) | 11760 (dia-masters) | - | 51 % | 85 % |
| SUPPLY_150.TVZ | 736 | 110 | 2400-5400 | - | 17440 (bronze-plat) | 17376 (bronze-plat) | 15616 (gold-dia) | 12501 (dia-GM) | 12152 (dia-GM) | 45 % | 79 % |
| SUPPLY_150.PVZ | 69 | 88 | 2200-5100 | - | 16032 (bronze-plat) | 14355 (bronze-masters) | 14008 (silver-masters) | 13495 (dia-GM) | 13104 (dia-GM) | 34 % | 59 % |
| DRONES_80.ALL | 539 | 113 | 2100-5600 | - | 15200 (bronze-dia) | 15136 (bronze-dia) | 14240 (bronze-dia) | 12044 (dia-GM) | 12044 (dia-GM) | 50 % | 72 % |
| DRONES_80.ZVP | 38 | 48 | not rated: covers 0 league starts | | | | | | | | |
| DRONES_80.ZVT | 498 | 65 | 2600-5600 | - | - | 16160 (silver-dia) | 14592 (silver-dia) | 12222 (dia-GM) | 11975 (dia-GM) | 59 % | 74 % |
| DRONES_80.TVZ | 52 | 42 | not rated: covers 1 league start | | | | | | | | |
| DRONES_80.PVZ | 28 | 33 | not rated: covers 0 league starts | | | | | | | | |
| SUPPLY_200.ALL | 418 | 112 | 2000-5600 | - | 20000 (bronze-dia) | 18560 (silver-masters) | 17985 (gold-masters) | 17985 (gold-masters) | 15584 (masters-GM) | 41 % | 70 % |
| SUPPLY_200.ZVP | 36 | 44 | not rated: covers 2 league starts | | | | | | | | |
| SUPPLY_200.ZVT | 374 | 51 | not rated: covers 1 league start | | | | | | | | |
| SUPPLY_200.ZVZ | 8 | 17 | not rated: covers 0 league starts | | | | | | | | |
| SUPPLY_200.TVZ | 229 | 52 | not rated: covers 1 league start | | | | | | | | |
| SUPPLY_200.PVZ | 17 | 16 | not rated: covers 0 league starts | | | | | | | | |

## supply

| Key | Ladder | Pro | MMR | silver | gold | plat | dia | masters | GM | Old = new | Within 1 |
|---|---:|---:|---|---|---|---|---|---|---|---:|---:|
| PREVENTIVE_OVERLORDS.ALL | 1490 | 272 | 1800-5800 | 148 (bronze-silver) | 250 (bronze-plat) | 333 (gold-dia) | 430 (gold-masters) | 500 (dia-masters) | 630 (masters-GM) | 59 % | 90 % |
| PREVENTIVE_OVERLORDS.ZVP | 246 | 109 | 1900-5400 | - | 250 (silver-plat) | 333 (silver-dia) | 500 (plat-dia) | 667 (dia-GM) | 800 (masters-GM) | 51 % | 92 % |
| PREVENTIVE_OVERLORDS.ZVT | 988 | 101 | 2100-5700 | - | 333 (bronze-dia) | 333 (bronze-dia) | 400 (bronze-masters) | 480 (plat-masters) | 536 (masters-GM) | 53 % | 100 % |
| PREVENTIVE_OVERLORDS.ZVZ | 256 | 62 | 2000-5400 | - | 250 (bronze-masters) | 250 (bronze-masters) | 273 (bronze-masters) | 273 (bronze-masters) | 500 (masters-GM) | 53 % | 80 % |
| PREVENTIVE_DEPOTS.TVZ | 975 | 134 | 2200-5500 | - | 310 (bronze-plat) | 500 (gold-GM) | 500 (gold-GM) | 557 (dia-GM) | 667 (dia-GM) | 97 % | 100 % |
| PREVENTIVE_PYLONS.PVZ | 190 | 175 | 2000-5400 | - | 424 (bronze-dia) | 500 (bronze-dia) | 500 (bronze-dia) | 667 (plat-masters) | 752 (dia-GM) | 50 % | 100 % |
| PREVENTIVE_DEPOTS.TVT | 1503 | 112 | 1800-5700 | 354 (bronze-masters) | 354 (bronze-masters) | 354 (bronze-masters) | 500 (silver-masters) | 500 (silver-masters) | 667 (dia-GM) | 85 % | 90 % |

## production

| Key | Ladder | Pro | MMR | silver | gold | plat | dia | masters | GM | Old = new | Within 1 |
|---|---:|---:|---|---|---|---|---|---|---|---:|---:|
| workerprod.TVZ.EARLY | 1062 | 157 | 1900-5600 | - | 577 (bronze-plat) | 608 (bronze-plat) | 728 (plat-dia) | 892 (dia-masters) | 919 (masters-GM) | 67 % | 93 % |
| workerprod.TVZ.MID | 994 | 153 | 2000-5600 | - | 195 (bronze-gold) | 283 (gold-plat) | 337 (gold-dia) | 535 (dia-GM) | 535 (dia-GM) | 64 % | 93 % |
| workerprod.PVZ.EARLY | 264 | 182 | 1900-5500 | - | 558 (silver-gold) | 704 (gold-plat) | 765 (plat-dia) | 874 (dia-GM) | 882 (dia-GM) | 67 % | 99 % |
| workerprod.PVZ.MID | 217 | 173 | 1900-5500 | - | 289 (bronze-plat) | 314 (bronze-dia) | 359 (plat-dia) | 493 (dia-masters) | 516 (dia-GM) | 49 % | 83 % |
| workerprod.TVT.EARLY | 1803 | 124 | 1700-5700 | 463 (bronze-gold) | 493 (bronze-gold) | 600 (gold-dia) | 643 (gold-dia) | 844 (dia-masters) | 879 (masters-GM) | 55 % | 80 % |
| workerprod.TVT.MID | 1540 | 116 | 1800-5700 | 153 (bronze-silver) | 232 (silver-plat) | 299 (silver-dia) | 345 (gold-dia) | 599 (dia-GM) | 618 (dia-GM) | 72 % | 100 % |
| workerprod.TVP.MID | 942 | 217 | 1800-5800 | 199 (bronze-gold) | 230 (bronze-gold) | 283 (gold-dia) | 316 (plat-dia) | 383 (plat-masters) | 489 (masters-GM) | 33 % | 100 % |
| workerprod.PVT.MID | 969 | 223 | 1800-5900 | 203 (bronze-gold) | 233 (bronze-gold) | 308 (gold-dia) | 341 (gold-dia) | 397 (dia-masters) | 475 (dia-GM) | 64 % | 96 % |
| workerprod.TVZ.TO6MIN | 1009 | 146 | 1900-5600 | - | 595 (bronze-plat) | 619 (bronze-plat) | 710 (plat-dia) | 827 (dia-masters) | 867 (masters-GM) | 70 % | 89 % |
| workerprod.PVZ.TO6MIN | 231 | 175 | 1900-5500 | - | 564 (bronze-gold) | 665 (gold-dia) | 672 (gold-dia) | 773 (dia-masters) | 842 (masters-GM) | 64 % | 98 % |
| workerprod.TVT.TO6MIN | 1614 | 108 | 1700-5700 | 532 (bronze-silver) | 612 (silver-gold) | 660 (gold-dia) | 668 (gold-dia) | 844 (dia-masters) | 869 (masters-GM) | 66 % | 98 % |
| workerprod.TVP.TO6MIN | 998 | 213 | 1800-5800 | 554 (bronze-silver) | 593 (silver-gold) | 668 (gold-plat) | 710 (gold-dia) | 799 (dia-masters) | 840 (dia-GM) | 65 % | 100 % |
| workerprod.PVT.TO6MIN | 986 | 213 | 1800-5800 | 564 (bronze-dia) | 590 (bronze-dia) | 611 (bronze-dia) | 631 (gold-dia) | 694 (dia-masters) | 774 (masters-GM) | 45 % | 93 % |
| armyprod.PVZ.EARLY | 262 | 182 | 1900-5500 | - | 419 (silver-dia) | 419 (silver-dia) | 422 (silver-dia) | 509 (dia-GM) | 509 (dia-GM) | 57 % | 88 % |
| armyprod.PVZ.LATE | 81 | 115 | 2400-5400 | - | 382 (bronze-dia) | 409 (bronze-dia) | 429 (gold-dia) | 486 (dia-masters) | 528 (masters-GM) | 49 % | 70 % |
| armyprod.PVT.EARLY | 1108 | 233 | 1700-5900 | 419 (bronze-dia) | 428 (bronze-dia) | 435 (bronze-dia) | 448 (bronze-masters) | 490 (plat-masters) | 511 (masters-GM) | 82 % | 100 % |
| armyprod.PVP.EARLY | 279 | 261 | 1900-5800 | - | 374 (bronze-plat) | 419 (silver-dia) | 427 (gold-dia) | 504 (dia-masters) | 528 (masters-GM) | 75 % | 93 % |
| armyprod.PVZ.GAME | 262 | 182 | 1900-5500 | - | 381 (bronze-plat) | 414 (gold-dia) | 423 (gold-dia) | 489 (dia-masters) | 514 (dia-GM) | 61 % | 100 % |
| armygap.TVZ.EARLY | 1061 | 157 | 1900-5600 | - | 342 (bronze-gold) | 300 (gold-dia) | 268 (plat-dia) | 156 (dia-GM) | 137 (masters-GM) | 67 % | 100 % |
| armygap.TVZ.MID | 994 | 153 | 2000-5600 | - | 438 (bronze-plat) | 420 (gold-dia) | 379 (plat-dia) | 279 (dia-GM) | 238 (masters-GM) | 52 % | 99 % |
| armygap.TVZ.LATE | 658 | 98 | 2500-5300 | - | - | 470 (silver-plat) | 405 (plat-GM) | 371 (plat-GM) | 370 (plat-GM) | 56 % | 84 % |
| armygap.TVT.EARLY | 1801 | 124 | 1700-5700 | 396 (bronze-silver) | 358 (bronze-gold) | 324 (silver-dia) | 285 (gold-dia) | 201 (dia-masters) | 147 (masters-GM) | 76 % | 98 % |
| armygap.TVT.MID | 1540 | 116 | 1800-5700 | 532 (bronze-silver) | 491 (bronze-plat) | 472 (bronze-dia) | 465 (bronze-dia) | 304 (dia-masters) | 262 (masters-GM) | 56 % | 85 % |
| armygap.TVP.EARLY | 1121 | 233 | 1700-5800 | 371 (bronze-silver) | 351 (bronze-gold) | 290 (gold-dia) | 280 (gold-dia) | 189 (dia-masters) | 133 (masters-GM) | 66 % | 94 % |
| armygap.TVP.MID | 942 | 217 | 1800-5800 | 446 (bronze-plat) | 445 (bronze-plat) | 438 (bronze-plat) | 376 (plat-dia) | 313 (dia-masters) | 263 (masters-GM) | 45 % | 99 % |
| armygap.TVZ.GAME | 1061 | 157 | 1900-5600 | - | 415 (bronze-gold) | 379 (gold-dia) | 371 (gold-dia) | 311 (dia-GM) | 278 (dia-GM) | 60 % | 100 % |
| armygap.TVT.GAME | 1801 | 124 | 1700-5700 | 421 (bronze-plat) | 421 (bronze-plat) | 417 (bronze-dia) | 385 (gold-dia) | 265 (dia-masters) | 254 (masters-GM) | 58 % | 93 % |
| armygap.TVP.GAME | 1121 | 233 | 1700-5800 | 406 (bronze-gold) | 406 (bronze-gold) | 383 (gold-plat) | 360 (gold-dia) | 311 (dia-GM) | 271 (dia-GM) | 50 % | 95 % |
| reactor.TVZ.EARLY | 1012 | 151 | 2100-5600 | - | 460 (bronze-plat) | 465 (bronze-plat) | 532 (bronze-dia) | 691 (dia-masters) | 790 (dia-GM) | 50 % | 96 % |
| reactor.TVZ.MID | 978 | 151 | 2100-5600 | - | 360 (bronze-plat) | 379 (silver-plat) | 424 (plat-masters) | 536 (dia-GM) | 593 (dia-GM) | 73 % | 98 % |
| reactor.TVT.EARLY | 1636 | 113 | 1700-5700 | 368 (bronze-dia) | 375 (bronze-dia) | 406 (bronze-dia) | 440 (bronze-dia) | 612 (dia-masters) | 699 (masters-GM) | 67 % | 93 % |
| reactor.TVT.MID | 1512 | 116 | 1800-5700 | 331 (bronze-dia) | 331 (bronze-dia) | 338 (bronze-dia) | 414 (plat-dia) | 551 (dia-masters) | 571 (dia-GM) | 75 % | 99 % |
| reactor.TVP.EARLY | 1065 | 229 | 1800-5800 | 358 (bronze-gold) | 424 (bronze-gold) | 489 (gold-dia) | 489 (gold-dia) | 681 (dia-GM) | 718 (masters-GM) | 67 % | 97 % |
| reactor.TVP.MID | 932 | 216 | 1800-5800 | 313 (bronze-plat) | 313 (bronze-plat) | 353 (bronze-plat) | 412 (plat-dia) | 441 (plat-masters) | 487 (masters-GM) | 48 % | 95 % |
| mulewait.TVZ.EARLY | 1054 | 156 | 1900-5600 | - | 456 (bronze-plat) | 429 (bronze-plat) | 250 (plat-dia) | 142 (dia-masters) | 89.63 (masters-GM) | 81 % | 96 % |
| mulewait.TVZ.MID | 975 | 150 | 2100-5600 | - | 1085 (bronze-plat) | 980 (gold-dia) | 845 (plat-dia) | 563 (dia-GM) | 563 (dia-GM) | 60 % | 92 % |
| mulewait.TVZ.LATE | 637 | 97 | 2600-5300 | - | - | 1441 (silver-masters) | 1331 (silver-masters) | 1187 (plat-masters) | 975 (dia-GM) | 35 % | 69 % |
| mulewait.TVT.EARLY | 1790 | 124 | 1700-5700 | 634 (bronze-gold) | 555 (bronze-plat) | 449 (silver-dia) | 365 (gold-dia) | 205 (dia-masters) | 121 (masters-GM) | 60 % | 93 % |
| mulewait.TVP.EARLY | 1115 | 233 | 1700-5800 | 535 (bronze-gold) | 495 (bronze-plat) | 416 (silver-dia) | 305 (gold-dia) | 146 (dia-masters) | 106 (masters-GM) | 68 % | 100 % |
| chronowait.PVZ.EARLY | 260 | 182 | 1900-5500 | - | 1118 (bronze-plat) | 941 (bronze-dia) | 867 (gold-masters) | 755 (dia-masters) | 622 (masters-GM) | 61 % | 100 % |
| chronowait.PVZ.MID | 196 | 172 | 1900-5500 | - | 1649 (bronze-dia) | 1649 (bronze-dia) | 1649 (bronze-dia) | 1042 (dia-masters) | 885 (masters-GM) | 50 % | 99 % |
| chronowait.PVZ.LATE | 73 | 112 | 2600-5400 | - | - | 2114 (silver-masters) | 1767 (silver-masters) | 1756 (silver-masters) | 1181 (dia-GM) | 1 % | 65 % |
| capacitydist.TVZ.EARLY | 1062 | 157 | 1900-5600 | - | 305 (bronze-plat) | 291 (bronze-plat) | 143 (plat-dia) | 69.86 (dia-masters) | 50.52 (dia-GM) | 61 % | 73 % |
| capacitydist.TVZ.MID | 994 | 153 | 2000-5600 | - | 541 (bronze-dia) | 464 (silver-dia) | 446 (silver-dia) | 189 (dia-GM) | 132 (dia-GM) | 76 % | 92 % |
| capacitydist.PVZ.EARLY | 264 | 182 | 1900-5500 | - | 218 (silver-gold) | 128 (gold-plat) | 91.51 (plat-masters) | 67.81 (dia-masters) | 56.51 (dia-GM) | 72 % | 100 % |
| capacitydist.PVZ.MID | 217 | 173 | 1900-5500 | - | 485 (bronze-gold) | 377 (bronze-dia) | 367 (bronze-dia) | 211 (dia-GM) | 200 (dia-GM) | 55 % | 87 % |
| capacitydist.TVP.EARLY | 1121 | 233 | 1700-5800 | 334 (bronze-gold) | 278 (bronze-gold) | 189 (gold-dia) | 189 (gold-dia) | 80.66 (dia-masters) | 58.61 (dia-GM) | 75 % | 100 % |
| capacitydist.TVP.MID | 942 | 217 | 1800-5800 | 387 (bronze-plat) | 387 (bronze-plat) | 387 (bronze-plat) | 258 (gold-masters) | 258 (gold-masters) | 100 (masters-GM) | 30 % | 88 % |
| third.TVZ.GAME | 996 | 146 | 2000-5600 | - | 8894 (bronze-plat) | 8425 (bronze-dia) | 7769 (gold-dia) | 3846 (dia-GM) | 3692 (masters-GM) | 59 % | 72 % |
| third.PVZ.GAME | 172 | 168 | 1900-5500 | - | 9335 (bronze-gold) | 8251 (gold-plat) | 7342 (plat-dia) | 5900 (dia-GM) | 5898 (dia-GM) | 62 % | 93 % |
| third.PVT.GAME | 843 | 204 | 1800-5800 | 9219 (bronze-dia) | 9219 (bronze-dia) | 9186 (bronze-dia) | 9186 (bronze-dia) | 7006 (dia-masters) | 6651 (dia-GM) | 76 % | 90 % |
| army8.TVZ.GAME | 960 | 135 | 1900-5600 | - | 32.8 (bronze-plat) | 38.4 (gold-dia) | 41.6 (gold-dia) | 55.4 (dia-GM) | 58 (dia-GM) | 61 % | 92 % |
| army8.PVZ.GAME | 200 | 154 | 1900-5500 | - | 32 (bronze-plat) | 37.66 (gold-dia) | 37.93 (gold-dia) | 41 (plat-masters) | 50 (masters-GM) | 38 % | 99 % |
| army8.TVP.GAME | 870 | 181 | 1800-5800 | 35.71 (bronze-plat) | 35.71 (bronze-plat) | 38 (bronze-plat) | 43.8 (gold-masters) | 53.48 (dia-GM) | 53.86 (dia-GM) | 54 % | 95 % |
| army8.PVP.GAME | 176 | 156 | 2000-5600 | - | 26.8 (bronze-gold) | 35.17 (gold-GM) | 35.43 (gold-GM) | 36.69 (gold-GM) | 43 (dia-GM) | 38 % | 93 % |

## sq

| Key | Ladder | Pro | MMR | silver | gold | plat | dia | masters | GM | Old = new | Within 1 |
|---|---:|---:|---|---|---|---|---|---|---|---:|---:|
| sq.ZVP | 273 | 110 | 1900-5600 | - | 83.6 (silver-gold) | 98.4 (gold-dia) | 107 (plat-masters) | 112 (dia-masters) | 130 (masters-GM) | 60 % | 100 % |
| sq.ZVT | 1048 | 104 | 1900-5700 | - | 81.2 (silver-gold) | 91 (gold-plat) | 100 (plat-dia) | 118 (dia-masters) | 126 (masters-GM) | 65 % | 100 % |
| sq.ZVZ | 322 | 62 | 1900-5600 | - | 79.4 (bronze-plat) | 84.8 (silver-dia) | 91.2 (plat-dia) | 108 (dia-GM) | 114 (dia-GM) | 48 % | 98 % |
| sq.TVZ | 1063 | 157 | 1900-5600 | - | 77.8 (bronze-gold) | 87.6 (gold-plat) | 95.6 (plat-dia) | 116 (dia-GM) | 124 (masters-GM) | 74 % | 100 % |
| sq.TVP | 1121 | 234 | 1700-5800 | 77.68 (bronze-gold) | 77.81 (bronze-gold) | 87.6 (gold-plat) | 97.6 (plat-dia) | 108 (dia-masters) | 120 (masters-GM) | 72 % | 100 % |
| sq.TVT | 1801 | 126 | 1700-5700 | 72 (bronze-gold) | 79.4 (silver-plat) | 83.8 (gold-plat) | 89.8 (plat-dia) | 110 (dia-masters) | 116 (masters-GM) | 75 % | 100 % |
| sq.PVZ | 263 | 182 | 1900-5500 | - | 79.8 (bronze-gold) | 88.8 (gold-plat) | 96.6 (plat-dia) | 113 (dia-masters) | 122 (masters-GM) | 74 % | 100 % |
| sq.PVT | 1110 | 234 | 1700-5900 | 78 (bronze-gold) | 86.8 (bronze-dia) | 88.73 (silver-dia) | 89 (silver-dia) | 108 (dia-masters) | 117 (masters-GM) | 72 % | 97 % |
| sqminerals.ZVP | 273 | 110 | 1900-5600 | - | 82.4 (bronze-gold) | 96.8 (gold-dia) | 101 (gold-dia) | 115 (dia-masters) | 122 (masters-GM) | 73 % | 100 % |
| sqminerals.ZVT | 1048 | 104 | 1900-5700 | - | 82.4 (bronze-plat) | 86.4 (silver-plat) | 93.4 (plat-dia) | 116 (dia-GM) | 118 (masters-GM) | 68 % | 100 % |
| sqminerals.ZVZ | 322 | 62 | 1900-5600 | - | 90.29 (silver-dia) | 91.4 (silver-dia) | 94.52 (gold-dia) | 110 (dia-GM) | 112 (dia-GM) | 67 % | 100 % |
| sqminerals.TVZ | 1062 | 157 | 1900-5600 | - | 79.4 (bronze-gold) | 86 (gold-plat) | 100 (plat-dia) | 116 (dia-GM) | 123 (masters-GM) | 72 % | 100 % |
| sqminerals.TVP | 1121 | 234 | 1700-5800 | 77.64 (bronze-gold) | 79.8 (bronze-gold) | 91.2 (gold-plat) | 103 (plat-dia) | 115 (dia-masters) | 120 (masters-GM) | 76 % | 100 % |
| sqminerals.TVT | 1801 | 126 | 1700-5700 | 83 (bronze-plat) | 85.4 (bronze-plat) | 87 (bronze-dia) | 89.8 (gold-dia) | 110 (dia-masters) | 114 (masters-GM) | 68 % | 100 % |
| sqminerals.PVZ | 263 | 182 | 1900-5500 | - | 86.74 (bronze-gold) | 92.6 (bronze-plat) | 99 (gold-dia) | 114 (dia-GM) | 120 (dia-GM) | 73 % | 100 % |
| sqminerals.PVT | 1110 | 234 | 1700-5900 | 85 (bronze-gold) | 91.26 (silver-dia) | 91.65 (silver-dia) | 92.8 (silver-dia) | 110 (dia-masters) | 114 (masters-GM) | 67 % | 90 % |
| sqminerals.PVP | 281 | 266 | 1900-5800 | - | 92 (bronze-plat) | 95 (silver-dia) | 96.6 (gold-dia) | 105 (dia-GM) | 107 (masters-GM) | 68 % | 97 % |
| sqgas.ZVP | 272 | 110 | 1900-5600 | - | 56 (bronze-gold) | 62.2 (silver-plat) | 70 (plat-GM) | 70 (plat-GM) | 77 (dia-GM) | 89 % | 100 % |
| sqgas.ZVT | 1048 | 104 | 1900-5700 | - | 43.4 (bronze-plat) | 46 (bronze-plat) | 52 (silver-dia) | 58 (plat-masters) | 62.73 (dia-GM) | 49 % | 80 % |
| sqgas.TVZ | 1058 | 156 | 1900-5600 | - | 53.74 (bronze-dia) | 53.74 (bronze-dia) | 53.74 (bronze-dia) | 58 (dia-GM) | 59 (dia-GM) | 54 % | 92 % |
| sqgas.TVP | 1116 | 234 | 1800-5800 | 60.56 (bronze-dia) | 60.56 (bronze-dia) | 61 (bronze-masters) | 62 (bronze-masters) | 70.8 (dia-GM) | 75 (masters-GM) | 62 % | 94 % |
| sqgas.TVT | 1797 | 126 | 1700-5700 | 51 (bronze-gold) | 56 (bronze-plat) | 57 (bronze-dia) | 63 (gold-masters) | 76 (dia-GM) | 76 (dia-GM) | 56 % | 99 % |
| sqgas.PVT | 1107 | 234 | 1700-5900 | 46 (bronze-gold) | 49.4 (bronze-dia) | 51.63 (silver-dia) | 52 (silver-dia) | 64 (dia-GM) | 67.05 (masters-GM) | 41 % | 85 % |
| sqgas.PVP | 279 | 265 | 1900-5800 | - | 53.45 (bronze-plat) | 56.4 (bronze-plat) | 62.71 (plat-masters) | 70 (dia-GM) | 72.17 (dia-GM) | 58 % | 70 % |
