# SQ bands

Written by `benchmark-data/tools/sq_bands.py` (`ant SQ_BANDS`) on 2026-12-30. Do not edit by hand.

- Values: `benchmark-data/exports/sq-dump.csv`, `benchmark-data/exports/sq-dump-tp.csv` (`LarvaSqDumpCli --list`); 8764 player-games, 2 left out (shorter than 4:00). Leagues: MMR-Ranges 1v1 season 69; pro: the pro corpora.
- SQ as Scelight computes it: `35 × (0.00137 × income − ln unspent) + 240`, income and unspent averaged over the PlayerStats samples before the player's last command; minerals and gas alone with their own income and bank.
- *Rule* (OQ-17): steps that do not improve / leagues compared, rho with MMR over the ladder player-games (n). A key that fails is not written. Medians in italics: fewer than 20 games, not a tier.
- Band file: `LarvaSecondsLostExtMod/src/io/github/minetonight/larvasecondslostextmod/larva-sq-bands.properties`.

| Key | silver | gold | plat | dia | masters | GM | pro | Rule | Tier starts |
|---|---:|---:|---:|---:|---:|---:|---:|---|---|
| `sq.ZVP` | 77.0 (31) | 92.0 (42) | 101.0 (35) | 113.0 (20) | 116.0 (28) | 133.0 (22) | 147.0 (98) | pass 0/6, rho +0.47 (147) | silver 69.5, gold 84.5, plat 96.5, dia 107.0, masters 114.5, GM 124.5, pro 140.0 |
| `sq.ZVT` | 72.0 (22) | 93.0 (35) | 93.0 (42) | 112.0 (43) | 119.0 (56) | 128.0 (75) | 144.0 (87) | pass 1/6, rho +0.63 (153) | silver 61.5, gold/plat 82.5, dia 102.5, masters 115.5, GM 123.5, pro 136.0 |
| `sq.ZVZ` | 78.0 (22) | 81.0 (51) | 91.0 (39) | 103.0 (38) | 108.0 (20) | 110.0 (20) | 136.0 (54) | pass 0/6, rho +0.36 (218) | silver 76.5, gold 79.5, plat 86.0, dia 97.0, masters 105.5, GM 109.0, pro 123.0 |
| `sq.TVZ` | 74.0 (21) | 80.0 (28) | 93.0 (54) | 105.0 (47) | 117.0 (23) | 125.0 (24) | 140.0 (53) | pass 0/6, rho +0.56 (148) | silver 71.0, gold 77.0, plat 86.5, dia 99.0, masters 111.0, GM 121.0, pro 132.5 |
| `sq.TVP` | 80.0 (48) | 84.0 (34) | 91.0 (51) | 99.0 (36) | 120.0 (25) | 122.0 (26) | 130.0 (91) | pass 0/6, rho +0.62 (142) | silver 78.0, gold 82.0, plat 87.5, dia 95.0, masters 109.5, GM 121.0, pro 126.0 |
| `sq.TVT` | 74.0 (38) | 83.0 (29) | *87.0 (18)* | 96.0 (20) | 109.0 (37) | 117.0 (58) | 127.0 (106) | pass 0/6, rho +0.71 (71) | silver 69.5, gold 78.5, dia 89.5, masters 102.5, GM 113.0, pro 122.0 |
| `sq.PVZ` | 77.0 (22) | 84.0 (42) | 96.0 (66) | 109.0 (20) | 116.0 (33) | 126.0 (22) | 128.0 (123) | pass 0/6, rho +0.52 (139) | silver 73.5, gold 80.5, plat 90.0, dia 102.5, masters 112.5, GM 121.0, pro 127.0 |
| `sq.PVT` | 86.0 (49) | 88.0 (43) | 89.0 (24) | 103.0 (33) | 109.0 (41) | 115.0 (117) | 124.0 (106) | pass 0/6, rho +0.47 (138) | silver 85.0, gold 87.0, plat 88.5, dia 96.0, masters 106.0, GM 112.0, pro 119.5 |
| `sq.PVP` | 79.0 (25) | 93.0 (44) | 87.0 (45) | 94.0 (42) | 101.0 (24) | 109.5 (25) | 109.0 (262) | fail 3/6, rho +0.22 (127) | not written (fails the rule): silver 75.0, gold/plat 83.0, dia 90.5, masters 97.5, GM/pro 105.0 |
| `sqminerals.ZVP` | 76.0 (31) | 92.0 (42) | 101.0 (35) | 111.0 (20) | 115.0 (28) | 124.0 (22) | 142.0 (98) | pass 0/6, rho +0.40 (147) | silver 68.0, gold 84.0, plat 96.5, dia 106.0, masters 113.0, GM 119.5, pro 133.0 |
| `sqminerals.ZVT` | 70.0 (22) | 94.0 (35) | 90.0 (42) | 110.0 (43) | 118.0 (56) | 122.0 (75) | 140.0 (87) | pass 1/6, rho +0.55 (153) | silver 60.0, gold/plat 80.0, dia 100.0, masters 114.0, GM 120.0, pro 131.0 |
| `sqminerals.ZVZ` | 80.0 (22) | 90.0 (51) | 95.0 (39) | 107.0 (38) | 112.0 (20) | 116.0 (20) | 135.0 (54) | fail 0/6, rho +0.26 (218) | not written (fails the rule): silver 75.0, gold 85.0, plat 92.5, dia 101.0, masters 109.5, GM 114.0, pro 125.5 |
| `sqminerals.TVZ` | 80.0 (21) | 83.0 (28) | 96.0 (54) | 108.0 (47) | 115.0 (23) | 127.0 (24) | 138.0 (53) | pass 0/6, rho +0.56 (148) | silver 78.5, gold 81.5, plat 89.5, dia 102.0, masters 111.5, GM 121.0, pro 132.5 |
| `sqminerals.TVP` | 81.0 (48) | 88.0 (34) | 101.0 (51) | 108.0 (36) | 117.0 (25) | 123.0 (26) | 131.0 (91) | pass 0/6, rho +0.56 (142) | silver 77.5, gold 84.5, plat 94.5, dia 104.5, masters 112.5, GM 120.0, pro 127.0 |
| `sqminerals.TVT` | 83.0 (38) | 87.0 (29) | *91.0 (18)* | 95.0 (20) | 111.0 (37) | 117.0 (58) | 127.0 (106) | pass 1/6, rho +0.70 (71) | silver 81.0, gold 85.0, dia 91.0, masters 103.0, GM 114.0, pro 122.0 |
| `sqminerals.PVZ` | 89.0 (22) | 89.0 (42) | 98.0 (66) | 113.0 (20) | 111.0 (33) | 120.0 (22) | 126.0 (123) | pass 0/6, rho +0.42 (139) | silver/gold 84.5, plat 93.5, dia/masters 104.5, GM 115.5, pro 123.0 |
| `sqminerals.PVT` | 90.0 (49) | 92.0 (43) | 92.0 (24) | 105.0 (33) | 114.0 (41) | 118.0 (117) | 126.0 (106) | pass 1/6, rho +0.43 (138) | silver 89.0, gold/plat 91.0, dia 98.5, masters 109.5, GM 116.0, pro 122.0 |
| `sqminerals.PVP` | 89.0 (25) | 96.0 (44) | 96.0 (45) | 105.0 (42) | 106.0 (24) | 111.5 (25) | 115.0 (262) | fail 0/6, rho +0.21 (127) | not written (fails the rule): silver 85.5, gold/plat 92.5, dia 100.5, masters 105.5, GM 108.8, pro 113.2 |
| `sqgas.ZVP` | 56.0 (31) | 59.0 (42) | 70.0 (34) | 70.0 (20) | 78.0 (28) | 81.0 (22) | 88.0 (98) | pass 0/6, rho +0.43 (146) | silver 54.5, gold 57.5, plat/dia 64.5, masters 74.0, GM 79.5, pro 84.5 |
| `sqgas.ZVT` | 41.0 (22) | 57.0 (35) | 50.0 (42) | 66.0 (43) | 64.0 (56) | 66.0 (75) | 81.0 (87) | fail 2/6, rho +0.31 (153) | not written (fails the rule): silver 36.5, gold/plat 45.5, dia/masters 57.0, GM 65.0, pro 73.5 |
| `sqgas.ZVZ` | 67.0 (22) | 62.0 (50) | 77.0 (39) | 82.0 (37) | 80.0 (20) | 91.0 (20) | 99.0 (54) | fail 2/6, rho +0.40 (217) | not written (fails the rule): silver/gold 54.5, plat 69.5, dia/masters 78.5, GM 85.5, pro 95.0 |
| `sqgas.TVZ` | *55.0 (19)* | 60.0 (28) | 56.0 (54) | 58.0 (46) | 58.0 (23) | 65.0 (24) | 83.0 (52) | fail 2/6, rho +0.18 (147) | not written (fails the rule): gold/plat 55.0, dia/masters 57.0, GM 61.5, pro 74.0 |
| `sqgas.TVP` | 66.0 (43) | 59.0 (34) | 62.0 (51) | 69.0 (36) | 74.0 (25) | 83.0 (26) | 88.0 (91) | pass 1/6, rho +0.39 (141) | silver/gold 57.5, plat 60.5, dia 65.5, masters 71.5, GM 78.5, pro 85.5 |
| `sqgas.TVT` | 61.0 (36) | 57.0 (29) | *66.0 (18)* | 75.0 (20) | 78.0 (37) | 82.0 (58) | 84.0 (106) | pass 1/6, rho +0.61 (70) | silver/gold 48.0, dia 66.0, masters 76.5, GM 80.0, pro 83.0 |
| `sqgas.PVZ` | 49.0 (22) | 55.0 (42) | 63.0 (63) | *71.0 (19)* | 68.0 (33) | 74.0 (22) | 78.0 (123) | pass 0/6, rho +0.30 (139) | silver 46.0, gold 52.0, plat 59.0, masters 65.5, GM 71.0, pro 76.0 |
| `sqgas.PVT` | 51.0 (48) | 55.0 (43) | 52.0 (23) | 66.0 (33) | 71.0 (41) | 71.0 (117) | 81.0 (106) | pass 0/6, rho +0.36 (137) | silver 50.5, gold/plat 51.5, dia 59.0, masters/GM 68.5, pro 76.0 |
| `sqgas.PVP` | 56.0 (24) | 66.0 (44) | 68.0 (45) | 72.0 (42) | 81.0 (23) | 78.0 (25) | 84.0 (261) | fail 2/6, rho +0.20 (126) | not written (fails the rule): silver 51.0, gold 61.0, plat 67.0, dia 70.0, masters/GM 75.0, pro 81.0 |
