import sys; sys.path.insert(0, str(__import__("pathlib").Path(__file__).resolve().parent))
from load import *; from stats import *
pr = rows("phase-rates.csv")
bands = {}
for line in open(R / "LarvaSecondsLostExtMod/src/io/github/minetonight/larvasecondslostextmod/larva-benchmark-bands.properties"):
    if "=" in line and not line.startswith("#"):
        k, v = line.strip().split("="); bands[k] = parse_band(v)
NAME = {"silver": "Silver", "gold": "Gold", "plat": "Platinum", "dia": "Diamond", "masters": "Master", "GM": "GrandMaster", "pro": "pro"}
def topp(v, tiers, higher):
    labs = [l for l, _ in tiers]; s = [x for _, x in tiers]
    i = 0
    for j in range(len(s) - 1):
        if (v < s[j + 1]) if higher else (v > s[j + 1]): break
        i = j + 1
    span = abs(s[i + 1] - s[i]) if i < len(s) - 1 else abs(s[i] - s[i - 1])
    prog = ((v - s[i]) if higher else (s[i] - v)) / span
    p = max(5, min(100, int(round((100 - max(0, min(1, prog)) * 95) / 5) * 5)))
    return labs[i], p
for col, key, higher, phase in [("larvaMissedPerHatchPerMinute", "missed", False, "MID"), ("spendingGapLoops", "gap", False, "MID")]:
    tiers = bands["%s.%s" % (key, phase)]
    by = defaultdict(list)
    for r in pr:
        if r["phase"] == phase and r[col]: by[r["cohort"]].append(float(r[col]))
    print("== %s.%s: shown 'top p%% <league>' vs the share of that league's games that are as good or better" % (key, phase))
    for lab in ("gold", "plat", "dia"):
        vals = by[NAME[lab]]
        for p in (90, 70, 50, 30, 10):
            # find a value that displays as top p% lab
            lo, hi = min(x for _, x in tiers) * 0.5, max(x for _, x in tiers) * 1.5
            cand = [lo + (hi - lo) * i / 4000 for i in range(4001)]
            hit = [v for v in cand if topp(v, tiers, higher) == (lab, p)]
            if not hit: continue
            v = st.median(hit)
            better = sum((x >= v) if higher else (x <= v) for x in vals) / len(vals)
            print("  shown 'top %2d%% %s' at %.2f: really top %2.0f%% of %s games" % (p, lab, v, 100 * better, lab))
