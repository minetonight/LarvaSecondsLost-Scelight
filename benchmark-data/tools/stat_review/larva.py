import sys, random; sys.path.insert(0, str(__import__("pathlib").Path(__file__).resolve().parent))
from load import *; from stats import *
random.seed(7)
pr = rows("phase-rates.csv"); ix = index()
bands = {}
for line in open(R / "LarvaSecondsLostExtMod/src/io/github/minetonight/larvasecondslostextmod/larva-benchmark-bands.properties"):
    if "=" in line and not line.startswith("#"):
        k, v = line.strip().split("="); bands[k] = parse_band(v)
LAB = {"Silver": "silver", "Gold": "gold", "Platinum": "plat", "Diamond": "dia", "Master": "masters", "GrandMaster": "GM", "pro": "pro", "Bronze": "bronze"}
ORDER = ["bronze", "silver", "gold", "plat", "dia", "masters", "GM", "pro"]
METRICS = [("spawnedLarvaPerHatchPerMinute", "spawned", True), ("larvaMissedPerHatchPerMinute", "missed", False), ("spendingGapLoops", "gap", False)]
for col, key, higher in METRICS:
    for phase in ("EARLY", "MID", "LATE"):
        data = []
        for r in pr:
            if r["phase"] != phase or not r[col]: continue
            p, g = ix[(r["file"].split(".")[0], r["player"])]
            data.append((r["cohort"], float(r[col]), p.get("mmr"), p.get("toon") if r["cohort"] != "pro" else "pro:" + r["player"]))
        by = defaultdict(list)
        for c, v, m, t in data: by[c].append(v)
        print("\n### %s %s  (higher better: %s)" % (key, phase, higher))
        print("league n median IQR robustSD")
        meds = []
        for c in LEAGUES:
            if len(by[c]) >= 5:
                print("  %-11s %4d %8.3f %8.3f %8.3f" % (c, len(by[c]), st.median(by[c]), iqr(by[c]), iqr(by[c]) / 1.349))
                meds.append((c, st.median(by[c]), iqr(by[c]) / 1.349, len(by[c])))
        steps = [abs(b[1] - a[1]) for a, b in zip(meds, meds[1:])]
        sd = st.median([m[2] for m in meds])
        print("  median step between leagues %.3f = %.2f robust SD; whole range silver..pro = %.2f SD" % (st.median(steps), st.median(steps) / sd, abs(meds[-1][1] - meds[0][1]) / sd))
        lad = [(v, m) for c, v, m, t in data if c != "pro" and m]
        print("  spearman rho (value, MMR) ladder n=%d: %+.2f" % (len(lad), spearman([a for a, _ in lad], [b for _, b in lad])))
        # bootstrap SE of medians (cluster by player)
        ses = []
        for c, med, _, n in meds:
            groups = defaultdict(list)
            for cc, v, m, t in data:
                if cc == c: groups[t].append(v)
            gl = list(groups.values()); bs = []
            for _ in range(400):
                s = [x for g in (random.choice(gl) for _ in gl) for x in g]
                bs.append(st.median(s))
            ses.append((c, q(bs, .025), q(bs, .975), len(gl)))
        print("  95% cluster-bootstrap CI of league medians: " + "; ".join("%s %.3f..%.3f (%d players)" % s for s in ses))
        # classification of single games
        k = "%s.%s" % (key, phase)
        if k in bands:
            tiers = bands[k]; ok = near = tot = 0
            labs = [l for l, _ in tiers]
            for c, v, m, t in data:
                if c in ("Bronze",): continue
                got = classify(v, tiers, higher); want = LAB[c]
                if want not in labs: continue
                tot += 1
                gi = labs.index(got) if got in labs else -1
                ok += got == want; near += abs(gi - labs.index(want)) <= 1
            print("  single game in its own league's tier: %.0f%%, within one tier: %.0f%% (n=%d, %d tiers; chance of exact by guessing ~%.0f%%)" % (100 * ok / tot, 100 * near / tot, tot, len(labs), 100 / len(labs)))
        # reliability within league
        groups = defaultdict(list)
        for c, v, m, t in data:
            groups[(c, t)].append(v - st.median(by[c]))
        icc, a, N = icc1(list(groups.values()))
        print("  within-league ICC(1) over players with >=2 games: %.2f (%d players, %d games); games for reliability 0.8: %.0f" % (icc, a, N, games_for(icc)))
