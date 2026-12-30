import sys, random; sys.path.insert(0, str(__import__("pathlib").Path(__file__).resolve().parent))
from load import *; from stats import *
random.seed(5)
pr = rows("phase-rates.csv"); ix = index()
bands = {}
for line in open(R / "LarvaSecondsLostExtMod/src/io/github/minetonight/larvasecondslostextmod/larva-benchmark-bands.properties"):
    if "=" in line and not line.startswith("#"):
        k, v = line.strip().split("="); bands[k] = parse_band(v)
print("== rating consistency: players with 10+ games; tier of the median of n random games vs tier of the median of all their games")
for col, key, higher in [("larvaMissedPerHatchPerMinute", "missed", False), ("spendingGapLoops", "gap", False), ("spawnedLarvaPerHatchPerMinute", "spawned", True)]:
    for phase in ("EARLY", "MID"):
        tiers = bands["%s.%s" % (key, phase)]; labs = [l for l, _ in tiers]
        per = defaultdict(list)
        for r in pr:
            if r["phase"] == phase and r[col] and r["cohort"] != "pro":
                p, g = ix[(r["file"].split(".")[0], r["player"])]; per[p["toon"]].append(float(r[col]))
        players = [v for v in per.values() if len(v) >= 10]
        out = []
        for n in (1, 3, 5, 10):
            same = near = tot = 0
            for v in players:
                ref = classify(st.median(v), tiers, higher)
                for _ in range(200):
                    got = classify(st.median(random.sample(v, n)), tiers, higher)
                    tot += 1; same += got == ref
                    a = labs.index(got) if got in labs else -1; b = labs.index(ref) if ref in labs else -1; near += abs(a - b) <= 1
            out.append("n=%d: same %d%%, within one %d%%" % (n, 100 * same / tot, 100 * near / tot))
        print("  %s.%s (%d players): %s" % (key, phase, len(players), "; ".join(out)))
print("== cluster-bootstrap (players) 95%% CI of Spearman rho with MMR")
for col, key in [("spawnedLarvaPerHatchPerMinute", "spawned"), ("larvaMissedPerHatchPerMinute", "missed")]:
    for phase in ("EARLY", "LATE"):
        per = defaultdict(list)
        for r in pr:
            if r["phase"] == phase and r[col] and r["cohort"] != "pro":
                p, g = ix[(r["file"].split(".")[0], r["player"])]
                if p.get("mmr"): per[p["toon"]].append((float(r[col]), p["mmr"]))
        gl = list(per.values()); bs = []
        for _ in range(300):
            s = [x for g in (random.choice(gl) for _ in gl) for x in g]
            bs.append(spearman([a for a, _ in s], [b for _, b in s]))
        allv = [x for g in gl for x in g]
        print("  %s.%s: rho %+.2f, 95%% CI %+.2f..%+.2f (%d players, %d games)" % (key, phase, spearman([a for a, _ in allv], [b for _, b in allv]), q(bs, .025), q(bs, .975), len(gl), len(allv)))
