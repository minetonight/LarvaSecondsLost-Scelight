import sys, random; sys.path.insert(0, str(__import__("pathlib").Path(__file__).resolve().parent))
from load import *; from stats import *
random.seed(11)
pr = rows("phase-rates.csv"); ix = index()
ms = {(r["file"].split(".")[0], r["player"]): r["result"] for r in rows("milestone-times.csv")}
LAB = {"Silver": "silver", "Gold": "gold", "Platinum": "plat", "Diamond": "dia", "Master": "masters", "GrandMaster": "GM", "pro": "pro"}
LADDER = ["Silver", "Gold", "Platinum", "Diamond", "Master", "GrandMaster", "pro"]
METRICS = [("spawnedLarvaPerHatchPerMinute", "spawned", True), ("larvaMissedPerHatchPerMinute", "missed", False), ("spendingGapLoops", "gap", False)]
def bands_of(by, higher):
    """The released rule: league medians, n>=20, walk down from pro dropping non-improving leagues, midpoint starts."""
    kept = []
    for c in reversed(LADDER):
        v = by.get(c, [])
        if len(v) < 20: continue
        m = st.median(v)
        if kept and not ((m < kept[-1][1]) if higher else (m > kept[-1][1])): continue
        kept.append((c, m))
    kept.reverse()
    if len(kept) < 2: return []
    meds = [m for _, m in kept]
    starts = [meds[0] - (meds[1] - meds[0]) / 2] + [(meds[i - 1] + meds[i]) / 2 for i in range(1, len(meds))]
    return list(zip([c for c, _ in kept], starts))
print("== A. survivorship: share of each league's games that reach a phase (Mid needs 37 workers, Late 67)")
games = defaultdict(lambda: defaultdict(int))
for r in pr:
    if r["spawnedLarvaPerHatchPerMinute"]: games[r["cohort"]][r["phase"]] += 1
for c in LADDER:
    g = games[c]; print("  %-11s early %4d  mid %3.0f%%  late %3.0f%%" % (c, g["EARLY"], 100 * g["MID"] / g["EARLY"], 100 * g["LATE"] / g["EARLY"]))
print("\n== B. band stability: cluster bootstrap (players) of the whole released rule, 300 rounds")
for col, key, higher in METRICS:
    for phase in ("EARLY", "MID", "LATE"):
        data = defaultdict(lambda: defaultdict(list))
        for r in pr:
            if r["phase"] == phase and r[col]:
                p, g = ix[(r["file"].split(".")[0], r["player"])]
                t = p["toon"] if r["cohort"] != "pro" else "pro:" + r["player"]
                data[r["cohort"]][t].append(float(r[col]))
        full = bands_of({c: [x for v in d.values() for x in v] for c, d in data.items()}, higher)
        width = st.median([abs(b[1] - a[1]) for a, b in zip(full, full[1:])])
        kept_count = defaultdict(int); shifts = defaultdict(list)
        for _ in range(300):
            by = {}
            for c, d in data.items():
                gl = list(d.values()); by[c] = [x for g in (random.choice(gl) for _ in gl) for x in g]
            b = dict(bands_of(by, higher))
            for c, s in full:
                if c in b: kept_count[c] += 1; shifts[c].append(abs(b[c] - s) / width)
        print("  %s.%s: kept in %% of rounds / median |shift of tier start| in tier widths: %s" % (key, phase, ", ".join(
            "%s %d%%/%.2f" % (LAB[c], kept_count[c] / 3, st.median(shifts[c]) if shifts[c] else float("nan")) for c, _ in full)))
print("\n== C. multi page estimator: pooled rate (sum over games) vs the median of the player's per-game rates (bands use per-game medians)")
for col, key, higher in METRICS[:2]:
    for phase in ("MID",):
        per = defaultdict(list)
        for r in pr:
            if r["phase"] == phase and r[col] and r["cohort"] != "pro":
                p, g = ix[(r["file"].split(".")[0], r["player"])]
                per[p["toon"]].append((float(r[col]), float(r["hatchEligibleLoops"])))
        diffs = []
        for t, v in per.items():
            if len(v) >= 8:
                pooled = sum(a * w for a, w in v) / sum(w for _, w in v)
                diffs.append(pooled - st.median([a for a, _ in v]))
        print("  %s %s: %d players with 8+ games, pooled minus median: median %+.3f, IQR %.3f" % (key, phase, len(diffs), st.median(diffs), iqr(diffs)))
print("\n== D. wins vs losses inside a league (result from milestone-times.csv), median of wins minus median of losses")
for col, key, higher in METRICS:
    for phase in ("EARLY", "MID", "LATE"):
        out = []; share = []
        for c in LADDER:
            w = []; l = []
            for r in pr:
                if r["phase"] == phase and r["cohort"] == c and r[col]:
                    res = ms.get((r["file"].split(".")[0], r["player"]))
                    (w if res == "Victory" else l if res == "Defeat" else []).append(float(r[col]))
            if len(w) >= 10 and len(l) >= 10:
                out.append("%s %+.2f" % (LAB[c], st.median(w) - st.median(l))); share.append("%s %d%%" % (LAB[c], 100 * len(w) / (len(w) + len(l))))
        print("  %s.%s: %s   | win share: %s" % (key, phase, ", ".join(out), ", ".join(share)))
