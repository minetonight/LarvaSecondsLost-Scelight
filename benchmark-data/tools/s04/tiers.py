"""Inside-league spread by tier: median of tier 1 minus tier 3, in league steps. Usage: python -I tiers.py <wt27 root>"""
import csv, sys
from collections import defaultdict
from pathlib import Path
ROOT = Path(sys.argv[1]); sys.path.insert(0, str(ROOT / "benchmark-data/tools"))
import corpus_weights as cw
EX = ROOT / "benchmark-data/exports"
def rows_of(n):
    with open(EX / n, encoding="utf-8") as h: return list(csv.DictReader(l for l in h if not l.startswith("#")))
LG = ["Silver", "Gold", "Platinum", "Diamond", "Master"]
def run(races, csvname, keys, phase=None):
    idx = {(cw.stem(r["file"]), r["name"]): r for r in cw.tool_rows(races)}
    w, _ = cw.weigh(list(idx.values()), lambda r: (r["matchup"], r["cohort"]))
    data = rows_of(csvname)
    for key in keys:
        by = defaultdict(list); lgv = defaultdict(list)
        for r in data:
            if phase and r["phase"] != phase: continue
            k = (r["file"].split(".")[0], r["player"]); row = idx.get(k)
            if not row or not w.get(k) or not r.get(key): continue
            if row["cohort"] == "pro": lgv["pro"].append((float(r[key]), w[k])); continue
            by[row["tier"]].append((float(r[key]), w[k])); lgv[row["cohort"]].append((float(r[key]), w[k]))
        med = lambda p: cw.weighted_median([a for a, _ in p], [b for _, b in p])
        step = abs(med(lgv["Silver"]) - med(lgv["pro"])) / 6
        out = []
        for lg in LG:
            t1, t3 = by.get(lg + " 1", []), by.get(lg + " 3", [])
            if len(t1) >= 8 and len(t3) >= 8:
                out.append("%s %+.1f (%d/%d)" % (lg[:4], (med(t3) - med(t1)) / step, len(t3), len(t1)))
        print("%-32s %s" % (key + ("." + phase if phase else ""), "  ".join(out)))
print("tier 3 minus tier 1 median, in league steps (+ = tier 1 better for lower-is-better keys); (games t3/t1)")
for ph in ("EARLY", "MID", "LATE"):
    run(("Zerg",), "phase-rates.csv", ["larvaMissedPerHatchPerMinute", "spendingGapLoops"], ph)
run(("Zerg",), "milestone-times.csv", ["DRONES_44", "QUEENS_4", "SUPPLY_100", "DRONES_55"])
run(("Terran", "Protoss"), "milestone-times-tp.csv", ["DRONES_44", "SUPPLY_100", "DRONES_55"])
