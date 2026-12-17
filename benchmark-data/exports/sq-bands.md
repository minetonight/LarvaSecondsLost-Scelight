# SQ bands

Written by `benchmark-data/tools/sq_bands.py` (`ant SQ_BANDS`) on 2026-12-16. Do not edit by hand.

- Values: `benchmark-data/exports/sq-dump.csv`, `benchmark-data/exports/sq-dump-tp.csv` (`LarvaSqDumpCli --list`); 3989 player-games, 254 left out (shorter than 4:00). Leagues: MMR-Ranges 1v1 season 69; pro: the pro corpora.
- SQ as Scelight computes it: `35 × (0.00137 × income − ln unspent) + 240`, income and unspent averaged over the PlayerStats samples before the player's last command; minerals and gas alone with their own income and bank.
- *Rule* (OQ-17): steps that do not improve / leagues compared, rho with MMR over the ladder player-games (n). A key that fails is not written. Medians in italics: fewer than 20 games, not a tier.
- Band file: `LarvaSecondsLostExtMod/src/io/github/minetonight/larvasecondslostextmod/larva-sq-bands.properties`.

| Key | silver | gold | plat | dia | masters | GM | pro | Rule | Tier starts |
|---|---:|---:|---:|---:|---:|---:|---:|---|---|
| `sq.ZVP` | 76.5 (40) | 92.0 (35) | 97.0 (53) | 106.0 (78) | 114.5 (78) | 124.0 (85) | 143.5 (146) | pass 0/6, rho +0.60 (369) | silver 68.8, gold 84.2, plat 94.5, dia 101.5, masters 110.2, GM 119.2, pro 133.8 |
| `sq.ZVT` | 76.5 (40) | 93.0 (29) | 93.0 (56) | 105.0 (89) | 114.0 (68) | 124.0 (95) | 143.0 (145) | pass 1/6, rho +0.70 (377) | silver 68.2, gold/plat 84.8, dia 99.0, masters 109.5, GM 119.0, pro 133.5 |
| `sq.ZVZ` | 86.5 (48) | 86.0 (43) | 93.0 (94) | 99.0 (169) | 104.0 (103) | 113.0 (174) | 131.0 (126) | pass 1/6, rho +0.60 (631) | silver/gold 82.5, plat 89.5, dia 96.0, masters 101.5, GM 108.5, pro 122.0 |
| `sq.TVZ` | 77.0 (39) | 79.5 (30) | 91.0 (50) | 103.0 (83) | 110.0 (84) | 122.5 (82) | 142.0 (153) | pass 0/6, rho +0.66 (368) | silver 75.8, gold 78.2, plat 85.2, dia 97.0, masters 106.5, GM 116.2, pro 132.2 |
| `sq.TVP` | 73.0 (43) | 90.0 (45) | 96.0 (41) | 98.0 (42) | 114.0 (21) | 122.0 (39) | 131.0 (60) | pass 0/6, rho +0.69 (231) | silver 64.5, gold 81.5, plat 93.0, dia 97.0, masters 106.0, GM 118.0, pro 126.5 |
| `sq.TVT` | 79.5 (46) | 82.5 (46) | 87.0 (40) | 97.0 (40) | 112.5 (22) | 121.0 (37) | 125.0 (60) | pass 0/6, rho +0.68 (231) | silver 78.0, gold 81.0, plat 84.8, dia 92.0, masters 104.8, GM 116.8, pro 123.0 |
| `sq.PVZ` | 79.0 (31) | 83.0 (42) | 96.0 (55) | 100.0 (72) | 113.0 (83) | 121.0 (77) | 131.0 (152) | pass 0/6, rho +0.63 (361) | silver 77.0, gold 81.0, plat 89.5, dia 98.0, masters 106.5, GM 117.0, pro 126.0 |
| `sq.PVT` | 88.0 (43) | 87.5 (40) | 97.0 (51) | 103.0 (43) | 112.0 (22) | 116.0 (37) | 127.5 (60) | pass 1/6, rho +0.62 (236) | silver/gold 82.8, plat 92.2, dia 100.0, masters 107.5, GM 114.0, pro 121.8 |
| `sq.PVP` | 86.5 (44) | 86.0 (39) | 94.0 (52) | 92.0 (46) | *110.0 (19)* | *115.0 (19)* | 104.5 (60) | fail 2/4, rho +0.40 (219) | not written (fails the rule): silver/gold 83.0, plat/dia 89.0, pro 98.2 |
| `sqminerals.ZVP` | 85.0 (40) | 91.0 (35) | 99.0 (53) | 106.0 (78) | 116.5 (78) | 114.0 (85) | 138.0 (146) | pass 1/6, rho +0.57 (369) | silver 82.0, gold 88.0, plat 95.0, dia 102.5, masters/GM 110.0, pro 126.0 |
| `sqminerals.ZVT` | 70.5 (40) | 98.0 (29) | 91.0 (56) | 105.0 (89) | 113.0 (68) | 123.0 (95) | 138.0 (145) | pass 1/6, rho +0.63 (377) | silver 60.2, gold/plat 80.8, dia 98.0, masters 109.0, GM 118.0, pro 130.5 |
| `sqminerals.ZVZ` | 93.5 (48) | 92.0 (43) | 95.5 (94) | 104.0 (169) | 109.0 (103) | 115.0 (174) | 131.0 (126) | pass 1/6, rho +0.54 (631) | silver/gold 90.2, plat 93.8, dia 99.8, masters 106.5, GM 112.0, pro 123.0 |
| `sqminerals.TVZ` | 80.0 (39) | 83.5 (30) | 95.5 (50) | 107.5 (82) | 109.5 (84) | 125.0 (82) | 139.0 (153) | pass 0/6, rho +0.67 (367) | silver 78.2, gold 81.8, plat 89.5, dia 101.5, masters 108.5, GM 117.2, pro 132.0 |
| `sqminerals.TVP` | 79.0 (43) | 92.0 (45) | 103.0 (41) | 104.5 (42) | 116.0 (21) | 123.0 (39) | 132.0 (60) | pass 0/6, rho +0.65 (231) | silver 72.5, gold 85.5, plat 97.5, dia 103.8, masters 110.2, GM 119.5, pro 127.5 |
| `sqminerals.TVT` | 86.5 (46) | 81.0 (45) | 92.5 (40) | 99.0 (40) | 111.5 (22) | 121.0 (37) | 127.5 (60) | pass 1/6, rho +0.61 (230) | silver/gold 75.2, plat 86.8, dia 95.8, masters 105.2, GM 116.2, pro 124.2 |
| `sqminerals.PVZ` | 90.0 (31) | 85.5 (42) | 100.0 (55) | 102.5 (72) | 113.0 (83) | 120.0 (77) | 126.0 (152) | pass 1/6, rho +0.64 (361) | silver/gold 78.2, plat 92.8, dia 101.2, masters 107.8, GM 116.5, pro 123.0 |
| `sqminerals.PVT` | 99.0 (43) | 92.5 (40) | 104.0 (51) | 105.0 (43) | 111.5 (22) | 120.0 (37) | 126.5 (60) | pass 1/6, rho +0.52 (236) | silver/gold 86.8, plat 98.2, dia 104.5, masters 108.2, GM 115.8, pro 123.2 |
| `sqminerals.PVP` | 98.5 (44) | 92.5 (38) | 97.5 (52) | 101.5 (46) | *118.0 (19)* | *117.0 (19)* | 112.5 (60) | pass 1/4, rho +0.37 (218) | silver/gold 90.0, plat 95.0, dia 99.5, pro 107.0 |
| `sqgas.ZVP` | 53.5 (40) | 59.0 (35) | 73.5 (52) | 79.5 (78) | 70.0 (78) | 81.0 (85) | 84.5 (146) | pass 1/6, rho +0.33 (368) | silver 50.8, gold 56.2, plat/dia/masters 64.5, GM 75.5, pro 82.8 |
| `sqgas.ZVT` | 43.0 (40) | 55.0 (29) | 57.5 (56) | 63.0 (89) | 63.0 (68) | 75.0 (95) | 77.0 (145) | pass 1/6, rho +0.36 (377) | silver 37.0, gold 49.0, plat 56.2, dia/masters 60.2, GM 69.0, pro 76.0 |
| `sqgas.ZVZ` | 61.0 (48) | 64.0 (42) | 79.5 (94) | 84.5 (168) | 83.0 (100) | 89.0 (174) | 96.0 (126) | fail 1/6, rho +0.27 (626) | not written (fails the rule): silver 59.5, gold 62.5, plat 71.8, dia/masters 81.2, GM 86.0, pro 92.5 |
| `sqgas.TVZ` | 50.0 (39) | 50.0 (30) | 54.5 (50) | 56.0 (79) | 66.0 (84) | 76.5 (82) | 80.0 (152) | pass 1/6, rho +0.39 (364) | silver/gold 47.8, plat 52.2, dia 55.2, masters 61.0, GM 71.2, pro 78.2 |
| `sqgas.TVP` | 61.0 (42) | 68.0 (44) | 63.5 (40) | 69.0 (42) | 78.0 (21) | 85.0 (39) | 87.5 (60) | pass 1/6, rho +0.41 (228) | silver 59.8, gold/plat 62.2, dia 66.2, masters 73.5, GM 81.5, pro 86.2 |
| `sqgas.TVT` | 48.0 (46) | 58.5 (44) | 65.5 (40) | 70.5 (40) | 76.5 (22) | 84.0 (37) | 85.5 (60) | pass 0/6, rho +0.51 (229) | silver 42.8, gold 53.2, plat 62.0, dia 68.0, masters 73.5, GM 80.2, pro 84.8 |
| `sqgas.PVZ` | 56.5 (30) | 47.5 (42) | 68.0 (55) | 67.0 (72) | 72.0 (83) | 74.0 (77) | 74.5 (152) | fail 2/6, rho +0.36 (360) | not written (fails the rule): silver/gold 37.8, plat/dia 57.2, masters 69.5, GM 73.0, pro 74.2 |
| `sqgas.PVT` | 46.0 (43) | 58.0 (40) | 66.0 (50) | 65.0 (43) | 70.5 (22) | 79.0 (37) | 81.0 (60) | pass 1/6, rho +0.39 (235) | silver 40.0, gold 52.0, plat/dia 61.5, masters 67.8, GM 74.8, pro 80.0 |
| `sqgas.PVP` | 56.0 (43) | 66.0 (38) | 78.5 (52) | 73.0 (46) | *83.0 (19)* | *77.0 (19)* | 84.0 (60) | pass 1/4, rho +0.35 (217) | silver 51.0, gold 61.0, plat/dia 69.5, pro 78.5 |
