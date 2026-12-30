import sys; sys.path.insert(0, str(__import__("pathlib").Path(__file__).resolve().parent))
from load import *; from stats import *
pr = rows("phase-rates.csv"); ix = index()
bands = {}
for line in open(R / "LarvaSecondsLostExtMod/src/io/github/minetonight/larvasecondslostextmod/larva-benchmark-bands.properties"):
    if "=" in line and not line.startswith("#"):
        k, v = line.strip().split("="); bands[k] = parse_band(v)
for col, key, higher, wcol in [("spawnedLarvaPerHatchPerMinute", "spawned", True, "hatchEligibleLoops"), ("larvaMissedPerHatchPerMinute", "missed", False, "hatchEligibleLoops"), ("spendingGapLoops", "gap", False, "keptGaps")]:
    for phase in ("EARLY", "MID", "LATE"):
        tiers = bands.get("%s.%s" % (key, phase))
        width = st.median([abs(b[1] - a[1]) for a, b in zip(tiers, tiers[1:])])
        per = defaultdict(list)
        for r in pr:
            if r["phase"] == phase and r[col] and r["cohort"] != "pro" and float(r[wcol] or 0) > 0:
                p, g = ix[(r["file"].split(".")[0], r["player"])]
                per[p["toon"]].append((float(r[col]), float(r[wcol])))
        d = []; moved = 0
        for t, v in per.items():
            if len(v) >= 4:
                pooled = sum(a * w for a, w in v) / sum(w for _, w in v); med = st.median([a for a, _ in v])
                d.append((pooled - med) / width); moved += classify(pooled, tiers, higher) != classify(med, tiers, higher)
        print("%s.%s: %d players with 4+ games; pooled minus median of games, in tier widths: median %+.2f (IQR %.2f); other tier for %d%%" % (key, phase, len(d), st.median(d), iqr(d), 100 * moved / len(d)))
