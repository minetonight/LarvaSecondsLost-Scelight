# MMR curves (Epic 27, S12)

Written by `benchmark-data/tools/mmr_curve_writer.py curves` (`ant MMR_CURVES`); the module reads `larva-mmr-curves.properties`. MMR-Ranges season 69, Europe scale.

- **Keys:** 146 rated keys of the five band tools, 139 with a curve. A curve rates only when it covers at least three league starts (silver to GM); the others are not rated.
- **Curve:** at every 100 MMR, the weighted 10th to 90th percentiles of the games under a kernel of 150 MMR (widened to 400 until the games within one width have an effective size of 30; under 10 no value). Each percentile improves with MMR; they never cross.
- **League starts:** the median at the league's lowest MMR, and in brackets the leagues it *could be*: where the median's 95 % range (bootstrap by players, inside each matchup and league) reaches that value.
- **Old = new:** share of the corpus's ladder games (weighted) whose new level (the league whose median the value is) is the tier today's bands give them; *within 1*: at most one league apart.

## larva

| Key | Ladder | Pro | MMR | silver | gold | plat | dia | masters | GM | Old = new | Within 1 |
|---|---:|---:|---|---|---|---|---|---|---|---:|---:|
| spawned.EARLY | 1644 | 276 | 1700-5800 | 6.001 (bronze-silver) | 6.519 (silver-plat) | 6.65 (gold-plat) | 6.798 (plat-dia) | 7.189 (dia-masters) | 7.333 (masters-GM) | 47 % | 96 % |
| spawned.MID | 1414 | 265 | 1800-5800 | 5.395 (bronze-gold) | 5.764 (silver-gold) | 6.215 (gold-plat) | 6.818 (plat-dia) | 8.029 (dia-GM) | 8.273 (masters-GM) | 57 % | 100 % |
| spawned.LATE | 858 | 181 | 1900-5800 | - | 4.284 (bronze-plat) | 4.515 (silver-plat) | 5.135 (plat-dia) | 6.968 (dia-GM) | 7.293 (dia-GM) | 57 % | 98 % |
| missed.EARLY | 1644 | 276 | 1700-5800 | 1.927 (bronze-silver) | 1.603 (silver-gold) | 1.178 (gold-plat) | 1.03 (gold-dia) | 0.642 (dia-masters) | 0.3965 (masters-GM) | 80 % | 99 % |
| missed.MID | 1414 | 265 | 1800-5800 | 3.133 (bronze-gold) | 2.979 (bronze-gold) | 2.558 (gold-dia) | 2.558 (gold-dia) | 1.763 (dia-masters) | 1.36 (masters-GM) | 58 % | 97 % |
| missed.LATE | 858 | 181 | 1900-5800 | - | 3.199 (bronze-dia) | 3.166 (bronze-dia) | 3.166 (bronze-dia) | 1.979 (dia-GM) | 1.931 (dia-GM) | 55 % | 78 % |
| gap.EARLY | 1643 | 276 | 1700-5800 | 377 (bronze-silver) | 332 (silver-gold) | 298 (gold-dia) | 288 (gold-dia) | 232 (dia-GM) | 225 (dia-GM) | 65 % | 100 % |
| gap.MID | 1405 | 264 | 1800-5800 | 499 (bronze-silver) | 453 (silver-gold) | 396 (gold-dia) | 363 (gold-dia) | 247 (dia-masters) | 227 (masters-GM) | 75 % | 100 % |
| gap.LATE | 847 | 181 | 1900-5800 | - | 585 (bronze-gold) | 420 (gold-dia) | 411 (gold-dia) | 286 (dia-masters) | 258 (masters-GM) | 57 % | 100 % |

## milestone

| Key | Ladder | Pro | MMR | silver | gold | plat | dia | masters | GM | Old = new | Within 1 |
|---|---:|---:|---|---|---|---|---|---|---|---:|---:|
| QUEENS_4.ZVP | 221 | 110 | 1900-5600 | - | 8173 (bronze-plat) | 7160 (gold-dia) | 7160 (gold-dia) | 6069 (dia-GM) | 5854 (dia-GM) | 65 % | 94 % |
| QUEENS_4.ZVT | 957 | 99 | 1900-5700 | - | 7900 (bronze-gold) | 7291 (gold-dia) | 6264 (plat-dia) | 5893 (plat-masters) | 5707 (dia-GM) | 69 % | 100 % |
| DRONES_44.ALL | 1292 | 254 | 1800-5800 | 9994 (bronze-silver) | 8928 (silver-gold) | 8000 (gold-dia) | 7520 (plat-dia) | 6880 (dia-GM) | 6560 (masters-GM) | 88 % | 100 % |
| DRONES_44.ZVP | 204 | 106 | 1900-5600 | - | 9344 (bronze-gold) | 7712 (gold-dia) | 7072 (plat-dia) | 6720 (dia-GM) | 6560 (dia-GM) | 62 % | 100 % |
| DRONES_44.ZVT | 947 | 97 | 2000-5700 | - | 8320 (bronze-dia) | 8159 (bronze-dia) | 7616 (gold-dia) | 6720 (dia-masters) | 6400 (masters-GM) | 84 % | 100 % |
| DRONES_44.ZVZ | 141 | 51 | 2000-5500 | - | 9312 (bronze-dia) | 8960 (bronze-dia) | 8960 (bronze-dia) | 8160 (dia-GM) | 8010 (dia-GM) | 76 % | 98 % |
| DRONES_44.TVZ | 946 | 147 | 2100-5600 | - | 9895 (bronze-plat) | 9895 (bronze-plat) | 8832 (gold-dia) | 7680 (dia-masters) | 7520 (dia-GM) | 69 % | 95 % |
| DRONES_44.PVZ | 188 | 166 | 2000-5500 | - | 8640 (bronze-gold) | 7680 (gold-dia) | 7680 (gold-dia) | 6957 (dia-GM) | 6560 (masters-GM) | 62 % | 100 % |
| DRONES_44.TVT | 1427 | 106 | 1800-5700 | 12320 (bronze-dia) | 12320 (bronze-dia) | 12000 (bronze-dia) | 12000 (bronze-dia) | 8840 (dia-masters) | 8480 (masters-GM) | 70 % | 93 % |
| DRONES_44.TVP | 837 | 199 | 1800-5800 | 10560 (bronze-gold) | 9760 (bronze-plat) | 9120 (silver-dia) | 8800 (silver-masters) | 8384 (dia-GM) | 8160 (dia-GM) | 60 % | 100 % |
| QUEENS_6.ZVP | 117 | 99 | 1900-5400 | - | 12361 (bronze-dia) | 11877 (bronze-dia) | 11391 (gold-dia) | 9280 (dia-GM) | 8069 (dia-GM) | 27 % | 81 % |
| QUEENS_6.ZVT | 776 | 92 | 2000-5700 | - | 11052 (bronze-plat) | 10168 (bronze-plat) | 8520 (plat-masters) | 8376 (plat-masters) | 7245 (masters-GM) | 45 % | 89 % |
| DRONES_55.ALL | 1083 | 230 | 1900-5800 | - | 11110 (bronze-gold) | 10131 (silver-dia) | 10131 (silver-dia) | 8864 (dia-masters) | 7898 (masters-GM) | 88 % | 98 % |
| DRONES_55.ZVP | 145 | 100 | 1900-5600 | - | 11840 (bronze-gold) | 9632 (gold-dia) | 9152 (gold-dia) | 8000 (dia-GM) | 7832 (dia-GM) | 49 % | 92 % |
| DRONES_55.ZVT | 879 | 92 | 2000-5700 | - | 10459 (bronze-dia) | 10459 (bronze-dia) | 10459 (bronze-dia) | 8352 (dia-masters) | 7840 (masters-GM) | 63 % | 95 % |
| DRONES_55.ZVZ | 59 | 38 | 2000-4800 | - | 10400 (bronze-masters) | 10137 (bronze-masters) | 10123 (bronze-masters) | 10080 (bronze-masters) | - | 38 % | 53 % |
| DRONES_55.TVZ | 860 | 133 | 2100-5600 | - | 12992 (bronze-plat) | 12352 (bronze-dia) | 11872 (silver-dia) | 9440 (dia-GM) | 9280 (dia-GM) | 64 % | 82 % |
| DRONES_55.PVZ | 134 | 158 | 2000-5500 | - | 11520 (bronze-gold) | 10592 (gold-plat) | 9792 (plat-dia) | 8784 (dia-GM) | 8312 (dia-GM) | 52 % | 81 % |
| DRONES_55.TVT | 1124 | 89 | 2300-5700 | - | 16480 (bronze-gold) | 16000 (silver-dia) | 15232 (gold-dia) | 11751 (dia-masters) | 10560 (masters-GM) | 52 % | 83 % |
| DRONES_55.PVT | 707 | 177 | 1800-5800 | 12047 (bronze-dia) | 11840 (bronze-dia) | 11617 (bronze-dia) | 11617 (bronze-dia) | 9920 (dia-masters) | 9518 (dia-GM) | 42 % | 61 % |
| SUPPLY_100.ALL | 1215 | 254 | 1800-5800 | 11385 (bronze-plat) | 11311 (bronze-plat) | 10765 (silver-dia) | 10765 (silver-dia) | 9280 (dia-GM) | 9120 (dia-GM) | 73 % | 97 % |
| SUPPLY_100.ZVP | 184 | 106 | 1900-5600 | - | 10720 (bronze-dia) | 10400 (bronze-dia) | 10400 (bronze-dia) | 9600 (dia-GM) | 9120 (dia-GM) | 48 % | 84 % |
| SUPPLY_100.ZVT | 904 | 93 | 2000-5700 | - | 12256 (bronze-plat) | 11808 (bronze-dia) | 11232 (bronze-dia) | 9425 (dia-GM) | 9280 (dia-GM) | 78 % | 100 % |
| SUPPLY_100.ZVZ | 127 | 55 | 2200-5400 | - | 10880 (bronze-dia) | 10560 (bronze-dia) | 10304 (gold-dia) | 9120 (dia-GM) | 9120 (dia-GM) | 68 % | 90 % |
| SUPPLY_100.TVZ | 918 | 136 | 2100-5600 | - | 12160 (bronze-plat) | 11913 (bronze-plat) | 10912 (plat-dia) | 9440 (dia-GM) | 9432 (dia-GM) | 69 % | 96 % |
| SUPPLY_100.PVZ | 158 | 152 | 1900-5500 | - | 12192 (bronze-gold) | 11136 (gold-plat) | 10592 (gold-dia) | 9760 (dia-GM) | 9752 (dia-GM) | 54 % | 100 % |
| SUPPLY_100.TVP | 783 | 182 | 1800-5800 | 12480 (bronze-gold) | 12192 (bronze-plat) | 10957 (silver-dia) | 10722 (silver-dia) | 9952 (dia-GM) | 9920 (dia-GM) | 50 % | 93 % |
| SUPPLY_100.PVT | 723 | 173 | 1800-5800 | 12960 (bronze-gold) | 12480 (bronze-dia) | 11481 (silver-dia) | 11481 (silver-dia) | 10210 (dia-GM) | 10185 (dia-GM) | 49 % | 86 % |
| DRONES_66.ALL | 882 | 194 | 1900-5800 | - | 14323 (bronze-plat) | 13856 (bronze-dia) | 12416 (plat-dia) | 10272 (dia-masters) | 9120 (masters-GM) | 84 % | 98 % |
| DRONES_66.ZVP | 103 | 86 | 2000-5600 | - | 13760 (bronze-dia) | 13568 (bronze-dia) | 11776 (plat-masters) | 10240 (dia-masters) | 9120 (masters-GM) | 57 % | 73 % |
| DRONES_66.ZVT | 756 | 86 | 2100-5700 | - | 14720 (bronze-dia) | 14432 (bronze-dia) | 13056 (gold-dia) | 10272 (dia-masters) | 9280 (masters-GM) | 57 % | 81 % |
| DRONES_66.ZVZ | 23 | 22 | not rated: covers 1 league start | | | | | | | | |
| DRONES_66.TVZ | 687 | 105 | 2500-5400 | - | - | 13376 (silver-dia) | 12736 (gold-masters) | 10864 (dia-GM) | 10846 (dia-GM) | 55 % | 71 % |
| DRONES_66.PVZ | 85 | 121 | 2300-5400 | - | 13696 (bronze-plat) | 12320 (silver-plat) | 10944 (plat-masters) | 10676 (plat-GM) | 10072 (masters-GM) | 50 % | 82 % |
| SUPPLY_150.ALL | 836 | 208 | 1900-5700 | - | 15680 (bronze-plat) | 14912 (silver-dia) | 13792 (plat-dia) | 11680 (dia-GM) | 11653 (dia-GM) | 68 % | 97 % |
| SUPPLY_150.ZVP | 116 | 84 | 1900-5400 | - | 15008 (bronze-gold) | 13952 (gold-plat) | 13440 (gold-dia) | 12192 (dia-masters) | 11680 (dia-GM) | 67 % | 97 % |
| SUPPLY_150.ZVT | 667 | 84 | 2100-5700 | - | 16640 (bronze-plat) | 15840 (bronze-dia) | 15232 (bronze-dia) | 12160 (dia-masters) | 11840 (dia-GM) | 77 % | 100 % |
| SUPPLY_150.ZVZ | 53 | 40 | 2300-4700 | - | 17088 (bronze-dia) | 16320 (bronze-dia) | 14598 (bronze-dia) | 11520 (dia-masters) | - | 21 % | 42 % |
| SUPPLY_150.TVZ | 736 | 110 | 2300-5500 | - | 17280 (bronze-plat) | 16448 (bronze-plat) | 14304 (plat-dia) | 12480 (dia-GM) | 12152 (dia-GM) | 51 % | 75 % |
| SUPPLY_150.PVZ | 69 | 88 | 2200-5400 | - | 15648 (bronze-plat) | 14304 (bronze-masters) | 13920 (silver-masters) | 13920 (silver-masters) | 13280 (dia-GM) | 29 % | 61 % |
| DRONES_80.ALL | 539 | 113 | 1900-5600 | - | 15520 (bronze-dia) | 15200 (bronze-dia) | 15040 (bronze-dia) | 12038 (dia-GM) | 12038 (dia-GM) | 48 % | 70 % |
| DRONES_80.ZVP | 38 | 48 | 2300-4900 | - | 15200 (bronze-dia) | 15040 (bronze-dia) | 14639 (bronze-dia) | 13208 (gold-masters) | - | 36 % | 73 % |
| DRONES_80.ZVT | 498 | 65 | 2400-5700 | - | 16237 (bronze-dia) | 16237 (bronze-dia) | 16000 (bronze-dia) | 12220 (dia-GM) | 11958 (dia-GM) | 59 % | 72 % |
| DRONES_80.TVZ | 52 | 42 | not rated: covers 0 league starts | | | | | | | | |
| DRONES_80.PVZ | 28 | 33 | not rated: covers 1 league start | | | | | | | | |
| SUPPLY_200.ALL | 418 | 112 | 2000-5600 | - | 20320 (bronze-plat) | 18848 (bronze-masters) | 17887 (gold-masters) | 17887 (gold-masters) | 15344 (masters-GM) | 42 % | 69 % |
| SUPPLY_200.ZVP | 36 | 44 | not rated: covers 2 league starts | | | | | | | | |
| SUPPLY_200.ZVT | 374 | 51 | 2500-5800 | - | - | 21440 (silver-dia) | 20192 (silver-masters) | 18772 (silver-masters) | 16624 (masters-GM) | 45 % | 61 % |
| SUPPLY_200.ZVZ | 8 | 17 | not rated: covers 0 league starts | | | | | | | | |
| SUPPLY_200.TVZ | 229 | 52 | not rated: covers 2 league starts | | | | | | | | |
| SUPPLY_200.PVZ | 17 | 16 | not rated: covers 0 league starts | | | | | | | | |

## supply

| Key | Ladder | Pro | MMR | silver | gold | plat | dia | masters | GM | Old = new | Within 1 |
|---|---:|---:|---|---|---|---|---|---|---|---:|---:|
| PREVENTIVE_OVERLORDS.ALL | 1490 | 272 | 1900-5800 | - | 250 (silver-gold) | 333 (gold-plat) | 500 (dia-GM) | 500 (dia-GM) | 630 (masters-GM) | 74 % | 100 % |
| PREVENTIVE_OVERLORDS.ZVP | 246 | 109 | 1900-5400 | - | 250 (silver-plat) | 440 (gold-dia) | 500 (plat-dia) | 667 (dia-GM) | 752 (masters-GM) | 53 % | 94 % |
| PREVENTIVE_OVERLORDS.ZVT | 988 | 101 | 2100-5700 | - | 283 (bronze-plat) | 333 (bronze-dia) | 400 (silver-masters) | 486 (dia-masters) | 540 (masters-GM) | 57 % | 100 % |
| PREVENTIVE_OVERLORDS.ZVZ | 256 | 62 | 2000-5500 | - | 250 (bronze-plat) | 305 (bronze-masters) | 348 (gold-masters) | 348 (gold-masters) | 500 (masters-GM) | 61 % | 95 % |
| PREVENTIVE_DEPOTS.TVZ | 975 | 134 | 2100-5400 | - | 283 (bronze-gold) | 480 (silver-dia) | 480 (silver-dia) | 600 (dia-GM) | 667 (dia-GM) | 92 % | 100 % |
| PREVENTIVE_PYLONS.PVZ | 190 | 175 | 2100-5400 | - | 500 (bronze-dia) | 500 (bronze-dia) | 500 (bronze-dia) | 667 (plat-masters) | 800 (dia-GM) | 64 % | 100 % |
| PREVENTIVE_DEPOTS.TVT | 1503 | 112 | 1700-5700 | 463 (bronze-masters) | 463 (bronze-masters) | 463 (bronze-masters) | 500 (bronze-masters) | 500 (bronze-masters) | 667 (dia-GM) | 83 % | 89 % |

## production

| Key | Ladder | Pro | MMR | silver | gold | plat | dia | masters | GM | Old = new | Within 1 |
|---|---:|---:|---|---|---|---|---|---|---|---:|---:|
| workerprod.TVZ.EARLY | 1062 | 157 | 1900-5700 | - | 578 (bronze-plat) | 604 (bronze-plat) | 751 (plat-dia) | 881 (dia-GM) | 916 (masters-GM) | 68 % | 92 % |
| workerprod.TVZ.MID | 994 | 153 | 2000-5700 | - | 221 (silver-gold) | 305 (gold-dia) | 343 (gold-masters) | 520 (dia-GM) | 520 (dia-GM) | 73 % | 100 % |
| workerprod.PVZ.EARLY | 264 | 182 | 1800-5600 | 409 (bronze-silver) | 528 (silver-gold) | 703 (gold-plat) | 772 (plat-dia) | 845 (dia-masters) | 877 (dia-GM) | 78 % | 100 % |
| workerprod.PVZ.MID | 217 | 173 | 1900-5500 | - | 285 (bronze-plat) | 314 (bronze-plat) | 383 (plat-dia) | 484 (dia-masters) | 518 (dia-GM) | 49 % | 85 % |
| workerprod.TVT.EARLY | 1803 | 124 | 1700-5700 | 469 (bronze-silver) | 525 (silver-gold) | 613 (gold-dia) | 639 (gold-dia) | 847 (dia-masters) | 875 (masters-GM) | 53 % | 80 % |
| workerprod.TVT.MID | 1540 | 116 | 1800-5700 | 163 (bronze-silver) | 250 (bronze-plat) | 312 (silver-dia) | 379 (gold-dia) | 587 (dia-GM) | 616 (dia-GM) | 72 % | 100 % |
| workerprod.TVP.MID | 942 | 217 | 1800-5800 | 214 (bronze-gold) | 262 (bronze-plat) | 293 (bronze-plat) | 370 (plat-masters) | 410 (plat-masters) | 468 (dia-GM) | 57 % | 100 % |
| workerprod.PVT.MID | 969 | 223 | 1700-5900 | 208 (bronze-silver) | 258 (bronze-gold) | 336 (gold-dia) | 341 (gold-dia) | 448 (dia-masters) | 473 (dia-GM) | 63 % | 95 % |
| workerprod.TVZ.TO6MIN | 1009 | 146 | 1900-5600 | - | 595 (bronze-plat) | 627 (bronze-plat) | 713 (plat-dia) | 825 (dia-GM) | 856 (dia-GM) | 76 % | 86 % |
| workerprod.PVZ.TO6MIN | 231 | 175 | 1800-5500 | 548 (bronze-gold) | 554 (bronze-gold) | 668 (gold-masters) | 679 (gold-masters) | 748 (dia-masters) | 831 (masters-GM) | 75 % | 97 % |
| workerprod.TVT.TO6MIN | 1614 | 108 | 1700-5700 | 532 (bronze-silver) | 619 (silver-gold) | 668 (gold-dia) | 668 (gold-dia) | 846 (dia-masters) | 868 (masters-GM) | 62 % | 100 % |
| workerprod.TVP.TO6MIN | 998 | 213 | 1800-5800 | 554 (bronze-silver) | 611 (bronze-gold) | 655 (silver-plat) | 711 (gold-dia) | 823 (dia-masters) | 858 (dia-GM) | 66 % | 94 % |
| workerprod.PVT.TO6MIN | 986 | 213 | 1700-5900 | 564 (bronze-silver) | 619 (bronze-dia) | 643 (gold-dia) | 643 (gold-dia) | 733 (dia-masters) | 773 (dia-GM) | 60 % | 100 % |
| armyprod.PVZ.EARLY | 262 | 182 | 1800-5600 | 339 (bronze-silver) | 409 (silver-dia) | 419 (silver-dia) | 427 (silver-dia) | 519 (dia-GM) | 531 (dia-GM) | 61 % | 85 % |
| armyprod.PVZ.LATE | 81 | 115 | 2300-5400 | - | 379 (bronze-dia) | 382 (bronze-dia) | 429 (gold-dia) | 479 (dia-masters) | 516 (dia-GM) | 49 % | 75 % |
| armyprod.PVT.EARLY | 1108 | 233 | 1600-5900 | 417 (bronze-dia) | 417 (bronze-dia) | 417 (bronze-dia) | 438 (bronze-dia) | 493 (dia-masters) | 510 (dia-GM) | 74 % | 93 % |
| armyprod.PVP.EARLY | 279 | 261 | 1800-5900 | 322 (bronze-silver) | 374 (bronze-gold) | 438 (silver-dia) | 445 (gold-dia) | 507 (dia-GM) | 514 (dia-GM) | 77 % | 99 % |
| armyprod.PVZ.GAME | 262 | 182 | 1800-5600 | 330 (bronze-silver) | 373 (bronze-gold) | 414 (gold-dia) | 418 (gold-dia) | 502 (dia-GM) | 514 (dia-GM) | 64 % | 95 % |
| armygap.TVZ.EARLY | 1061 | 157 | 1900-5700 | - | 353 (bronze-gold) | 295 (gold-plat) | 233 (plat-dia) | 156 (dia-masters) | 130 (masters-GM) | 71 % | 100 % |
| armygap.TVZ.MID | 994 | 153 | 2000-5700 | - | 453 (bronze-gold) | 415 (gold-plat) | 370 (plat-dia) | 284 (dia-GM) | 226 (masters-GM) | 55 % | 100 % |
| armygap.TVZ.LATE | 658 | 98 | 2500-5400 | - | - | 440 (silver-plat) | 405 (plat-dia) | 359 (dia-GM) | 357 (dia-GM) | 48 % | 85 % |
| armygap.TVT.EARLY | 1801 | 124 | 1700-5700 | 367 (bronze-gold) | 344 (silver-gold) | 317 (silver-dia) | 288 (silver-dia) | 201 (dia-masters) | 152 (masters-GM) | 84 % | 100 % |
| armygap.TVT.MID | 1540 | 116 | 1800-5700 | 515 (bronze-silver) | 472 (bronze-plat) | 465 (bronze-dia) | 432 (gold-dia) | 304 (dia-masters) | 263 (masters-GM) | 58 % | 97 % |
| armygap.TVP.EARLY | 1121 | 233 | 1700-5800 | 345 (bronze-gold) | 337 (bronze-gold) | 278 (gold-dia) | 252 (gold-dia) | 189 (dia-masters) | 133 (masters-GM) | 67 % | 99 % |
| armygap.TVP.MID | 942 | 217 | 1800-5800 | 436 (bronze-plat) | 436 (bronze-plat) | 419 (bronze-plat) | 366 (plat-dia) | 288 (dia-GM) | 264 (masters-GM) | 57 % | 99 % |
| armygap.TVZ.GAME | 1061 | 157 | 1900-5700 | - | 421 (bronze-gold) | 377 (gold-plat) | 342 (plat-dia) | 315 (dia-masters) | 272 (dia-GM) | 75 % | 100 % |
| armygap.TVT.GAME | 1801 | 124 | 1700-5700 | 398 (bronze-plat) | 396 (bronze-plat) | 378 (bronze-dia) | 351 (gold-dia) | 264 (dia-masters) | 249 (masters-GM) | 71 % | 97 % |
| armygap.TVP.GAME | 1121 | 233 | 1700-5800 | 395 (bronze-gold) | 395 (bronze-gold) | 367 (bronze-plat) | 333 (plat-dia) | 278 (dia-GM) | 266 (dia-GM) | 70 % | 100 % |
| reactor.TVZ.EARLY | 1012 | 151 | 2100-5700 | - | 465 (bronze-plat) | 486 (bronze-plat) | 576 (plat-dia) | 693 (dia-GM) | 773 (dia-GM) | 57 % | 98 % |
| reactor.TVZ.MID | 978 | 151 | 2100-5700 | - | 316 (bronze-gold) | 390 (silver-plat) | 449 (plat-masters) | 513 (dia-GM) | 587 (masters-GM) | 68 % | 100 % |
| reactor.TVT.EARLY | 1636 | 113 | 1700-5700 | 386 (bronze-dia) | 437 (bronze-dia) | 437 (bronze-dia) | 451 (bronze-dia) | 612 (dia-masters) | 696 (masters-GM) | 77 % | 99 % |
| reactor.TVT.MID | 1512 | 116 | 1800-5700 | 324 (bronze-plat) | 324 (bronze-plat) | 338 (bronze-dia) | 423 (plat-dia) | 557 (dia-GM) | 569 (dia-GM) | 74 % | 99 % |
| reactor.TVP.EARLY | 1065 | 229 | 1800-5800 | 413 (bronze-gold) | 461 (bronze-plat) | 510 (silver-dia) | 517 (silver-dia) | 681 (dia-GM) | 713 (dia-GM) | 80 % | 97 % |
| reactor.TVP.MID | 932 | 216 | 1800-5800 | 331 (bronze-plat) | 331 (bronze-plat) | 369 (bronze-plat) | 427 (plat-masters) | 464 (plat-GM) | 483 (dia-GM) | 53 % | 97 % |
| mulewait.TVZ.EARLY | 1054 | 156 | 1900-5700 | - | 481 (bronze-plat) | 456 (bronze-plat) | 224 (plat-dia) | 150 (dia-masters) | 93.16 (masters-GM) | 77 % | 93 % |
| mulewait.TVZ.MID | 975 | 150 | 2100-5700 | - | 1037 (bronze-plat) | 925 (gold-plat) | 790 (gold-dia) | 563 (dia-GM) | 561 (dia-GM) | 74 % | 97 % |
| mulewait.TVZ.LATE | 637 | 97 | 2500-5400 | - | - | 1297 (silver-masters) | 1266 (silver-masters) | 1198 (silver-masters) | 932 (dia-GM) | 40 % | 63 % |
| mulewait.TVT.EARLY | 1790 | 124 | 1700-5700 | 634 (bronze-silver) | 510 (bronze-plat) | 406 (silver-dia) | 364 (gold-dia) | 205 (dia-masters) | 122 (masters-GM) | 64 % | 96 % |
| mulewait.TVP.EARLY | 1115 | 233 | 1700-5800 | 506 (bronze-plat) | 476 (bronze-plat) | 409 (bronze-plat) | 299 (gold-dia) | 132 (dia-GM) | 97.73 (masters-GM) | 60 % | 100 % |
| chronowait.PVZ.EARLY | 260 | 182 | 1900-5600 | - | 1125 (bronze-gold) | 928 (silver-plat) | 802 (plat-masters) | 751 (plat-masters) | 626 (masters-GM) | 68 % | 100 % |
| chronowait.PVZ.MID | 196 | 172 | 2000-5500 | - | 1627 (bronze-dia) | 1627 (bronze-dia) | 1619 (bronze-dia) | 1042 (dia-masters) | 886 (masters-GM) | 47 % | 97 % |
| chronowait.PVZ.LATE | 73 | 112 | 2300-5400 | - | 2324 (bronze-dia) | 1982 (silver-masters) | 1748 (silver-masters) | 1748 (silver-masters) | 1182 (dia-GM) | 0 % | 61 % |
| capacitydist.TVZ.EARLY | 1062 | 157 | 1900-5700 | - | 305 (bronze-plat) | 280 (bronze-plat) | 114 (plat-dia) | 84.5 (plat-masters) | 59.27 (dia-GM) | 66 % | 79 % |
| capacitydist.TVZ.MID | 994 | 153 | 2000-5700 | - | 510 (bronze-gold) | 361 (gold-dia) | 361 (gold-dia) | 257 (dia-masters) | 129 (masters-GM) | 76 % | 98 % |
| capacitydist.PVZ.EARLY | 264 | 182 | 1800-5600 | 312 (bronze-silver) | 237 (bronze-gold) | 129 (gold-plat) | 87.31 (plat-masters) | 85.4 (plat-masters) | 61.23 (dia-GM) | 67 % | 100 % |
| capacitydist.PVZ.MID | 217 | 173 | 1900-5500 | - | 489 (bronze-gold) | 346 (silver-dia) | 346 (silver-dia) | 213 (dia-GM) | 196 (dia-GM) | 53 % | 84 % |
| capacitydist.TVP.EARLY | 1121 | 233 | 1700-5800 | 225 (bronze-plat) | 219 (bronze-plat) | 174 (silver-dia) | 151 (gold-dia) | 80.18 (dia-GM) | 58.3 (dia-GM) | 62 % | 94 % |
| capacitydist.TVP.MID | 942 | 217 | 1800-5800 | 335 (bronze-plat) | 335 (bronze-plat) | 335 (bronze-plat) | 205 (plat-masters) | 196 (plat-masters) | 112 (dia-GM) | 37 % | 94 % |
| third.TVZ.GAME | 996 | 146 | 2000-5700 | - | 8682 (bronze-plat) | 7756 (silver-dia) | 7460 (gold-dia) | 3963 (dia-GM) | 3715 (masters-GM) | 61 % | 77 % |
| third.PVZ.GAME | 172 | 168 | 2000-5500 | - | 9298 (bronze-gold) | 8253 (gold-plat) | 7277 (plat-dia) | 5818 (dia-GM) | 5818 (dia-GM) | 56 % | 92 % |
| third.PVT.GAME | 843 | 204 | 1700-5900 | 9051 (bronze-dia) | 9051 (bronze-dia) | 8712 (bronze-dia) | 8696 (bronze-dia) | 6516 (dia-GM) | 6516 (dia-GM) | 64 % | 71 % |
| army8.TVZ.GAME | 960 | 135 | 1900-5600 | - | 31.8 (bronze-plat) | 37.8 (gold-dia) | 44.6 (gold-dia) | 55.8 (dia-GM) | 58 (dia-GM) | 59 % | 92 % |
| army8.PVZ.GAME | 200 | 154 | 1900-5500 | - | 33.73 (bronze-plat) | 36.97 (silver-dia) | 36.97 (silver-dia) | 41 (dia-masters) | 49.05 (masters-GM) | 40 % | 91 % |
| army8.TVP.GAME | 870 | 181 | 1800-5800 | 36.8 (bronze-plat) | 36.8 (bronze-plat) | 42.4 (bronze-plat) | 45.6 (gold-masters) | 55.82 (dia-GM) | 55.82 (dia-GM) | 70 % | 100 % |
| army8.PVP.GAME | 176 | 156 | 1900-5600 | - | 28 (bronze-gold) | 34.91 (silver-masters) | 34.91 (silver-masters) | 37.38 (gold-GM) | 43 (dia-GM) | 39 % | 93 % |

## sq

| Key | Ladder | Pro | MMR | silver | gold | plat | dia | masters | GM | Old = new | Within 1 |
|---|---:|---:|---|---|---|---|---|---|---|---:|---:|
| sq.ZVP | 273 | 110 | 1900-5600 | - | 83 (silver-gold) | 96.8 (gold-plat) | 103 (plat-masters) | 114 (dia-masters) | 127 (masters-GM) | 69 % | 100 % |
| sq.ZVT | 1048 | 104 | 1900-5800 | - | 81.2 (silver-gold) | 91 (gold-plat) | 99.6 (plat-dia) | 116 (dia-masters) | 123 (masters-GM) | 75 % | 100 % |
| sq.ZVZ | 322 | 62 | 1900-5600 | - | 83.43 (bronze-plat) | 87.4 (silver-dia) | 92.8 (plat-dia) | 108 (dia-GM) | 108 (dia-GM) | 70 % | 100 % |
| sq.TVZ | 1063 | 157 | 1900-5700 | - | 79.4 (bronze-gold) | 86.6 (gold-plat) | 97.6 (plat-dia) | 112 (dia-GM) | 121 (masters-GM) | 81 % | 100 % |
| sq.TVP | 1121 | 234 | 1700-5800 | 78.81 (bronze-gold) | 79.29 (bronze-gold) | 85.8 (gold-plat) | 97.6 (plat-dia) | 110 (dia-masters) | 120 (dia-GM) | 61 % | 100 % |
| sq.TVT | 1801 | 126 | 1700-5700 | 74 (bronze-silver) | 80.4 (silver-gold) | 85.8 (silver-dia) | 88.8 (plat-dia) | 106 (dia-masters) | 114 (masters-GM) | 79 % | 100 % |
| sq.PVZ | 263 | 182 | 1800-5600 | 78.11 (bronze-gold) | 81.8 (bronze-gold) | 90.4 (gold-plat) | 99.6 (plat-dia) | 113 (dia-GM) | 119 (masters-GM) | 75 % | 100 % |
| sq.PVT | 1110 | 234 | 1600-5900 | 85.68 (bronze-gold) | 86.8 (bronze-plat) | 90.25 (bronze-dia) | 93.8 (gold-dia) | 108 (dia-masters) | 115 (masters-GM) | 81 % | 100 % |
| sqminerals.ZVP | 273 | 110 | 1900-5600 | - | 84 (bronze-gold) | 96.2 (gold-plat) | 101 (gold-dia) | 115 (dia-masters) | 119 (masters-GM) | 71 % | 100 % |
| sqminerals.ZVT | 1048 | 104 | 1900-5800 | - | 82.8 (bronze-gold) | 90.46 (gold-plat) | 96 (gold-dia) | 115 (dia-GM) | 117 (masters-GM) | 71 % | 100 % |
| sqminerals.ZVZ | 322 | 62 | 1900-5600 | - | 90.51 (silver-plat) | 91.11 (silver-dia) | 95.8 (gold-dia) | 112 (dia-GM) | 112 (dia-GM) | 69 % | 100 % |
| sqminerals.TVZ | 1062 | 157 | 1900-5700 | - | 80.8 (bronze-gold) | 86.2 (gold-plat) | 102 (plat-dia) | 115 (dia-GM) | 123 (masters-GM) | 81 % | 100 % |
| sqminerals.TVP | 1121 | 234 | 1700-5800 | 81.33 (bronze-gold) | 84.2 (bronze-plat) | 91.8 (gold-plat) | 103 (plat-dia) | 115 (dia-GM) | 118 (dia-GM) | 69 % | 100 % |
| sqminerals.TVT | 1801 | 126 | 1700-5700 | 83.68 (bronze-gold) | 87 (bronze-plat) | 87.8 (bronze-dia) | 91 (gold-dia) | 109 (dia-masters) | 113 (masters-GM) | 65 % | 100 % |
| sqminerals.PVZ | 263 | 182 | 1800-5600 | 87.28 (bronze-gold) | 87.28 (bronze-gold) | 93.8 (silver-plat) | 102 (plat-dia) | 112 (dia-GM) | 115 (dia-GM) | 77 % | 100 % |
| sqminerals.PVT | 1110 | 234 | 1600-5900 | 89.44 (bronze-plat) | 91.4 (bronze-dia) | 95 (bronze-dia) | 96.8 (gold-dia) | 112 (dia-GM) | 113 (dia-GM) | 64 % | 96 % |
| sqminerals.PVP | 281 | 266 | 1800-5900 | 89 (bronze-gold) | 94 (bronze-plat) | 96.74 (bronze-dia) | 97 (bronze-dia) | 105 (dia-GM) | 107 (dia-GM) | 71 % | 98 % |
| sqgas.ZVP | 272 | 110 | 1900-5600 | - | 56.27 (bronze-gold) | 63.6 (gold-plat) | 70 (gold-masters) | 76.4 (dia-GM) | 78 (dia-GM) | 84 % | 100 % |
| sqgas.ZVT | 1048 | 104 | 1900-5800 | - | 45.6 (bronze-plat) | 50.99 (silver-dia) | 56.8 (plat-masters) | 64.16 (dia-GM) | 64.16 (dia-GM) | 62 % | 100 % |
| sqgas.TVZ | 1058 | 156 | 1900-5700 | - | 56.27 (bronze-GM) | 56.27 (bronze-GM) | 56.27 (bronze-GM) | 58 (bronze-GM) | 64.4 (dia-GM) | 61 % | 93 % |
| sqgas.TVP | 1116 | 234 | 1800-5800 | 61.21 (bronze-plat) | 61.21 (bronze-plat) | 61.21 (bronze-plat) | 64.8 (gold-dia) | 71.8 (dia-GM) | 74.15 (dia-GM) | 68 % | 98 % |
| sqgas.TVT | 1797 | 126 | 1700-5700 | 61 (bronze-plat) | 61 (bronze-plat) | 62.2 (bronze-plat) | 66.8 (bronze-dia) | 76 (plat-GM) | 78.05 (dia-GM) | 63 % | 93 % |
| sqgas.PVT | 1107 | 234 | 1600-5900 | 50.18 (bronze-plat) | 50.91 (bronze-plat) | 53 (bronze-dia) | 58.6 (gold-dia) | 69 (dia-GM) | 70 (dia-GM) | 51 % | 95 % |
| sqgas.PVP | 279 | 265 | 1800-5900 | 53.82 (bronze-gold) | 53.82 (bronze-gold) | 67.4 (gold-dia) | 70.64 (plat-masters) | 77 (dia-GM) | 78.08 (dia-GM) | 75 % | 100 % |
