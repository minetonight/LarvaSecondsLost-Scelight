import sys; sys.path.insert(0, str(__import__("pathlib").Path(__file__).resolve().parent))
from load import *; from stats import *
import csv
ix = index()
res = {}
for f in ("milestone-times.csv", "milestone-times-tp.csv"):
    for r in rows(f): res[(r["file"].split(".")[0], r["player"])] = r["result"]
bands = {}
for line in open(R / "LarvaSecondsLostExtMod/src/io/github/minetonight/larvasecondslostextmod/larva-sq-bands.properties"):
    if "=" in line and not line.startswith("#"):
        k, v = line.strip().split("="); bands[k] = parse_band(v)
LAB = {"Silver": "silver", "Gold": "gold", "Platinum": "plat", "Diamond": "dia", "Master": "masters", "GrandMaster": "GM", "pro": "pro"}
data = []
for f in ("sq-dump.csv", "sq-dump-tp.csv"):
    for line in open(EX / f, encoding="utf-8"):
        if not line.startswith("sq,"): continue
        c = line.rstrip("\n").split(",")
        _, file, league, matchup, role, player, race, bucket, loops = c[:9]
        if int(loops) < 4 * 1344 or not c[13]: continue
        p, g = ix.get((file.split(".")[0], player), ({}, {}))
        data.append(dict(bucket=bucket, league=league, sq=float(c[13]), mmr=p.get("mmr"), toon=p.get("toon") or "pro:" + player, res=res.get((file.split(".")[0], player))))
ok = near = tot = 0; rhos = []; iccs = []; wl = []; agg = defaultdict(list)
for b in sorted({d["bucket"] for d in data}):
    sel = [d for d in data if d["bucket"] == b]
    lad = [d for d in sel if d["league"] != "pro" and d["mmr"]]
    rho = spearman([d["sq"] for d in lad], [d["mmr"] for d in lad])
    by = defaultdict(list)
    for d in sel: by[d["league"]].append(d["sq"])
    groups = defaultdict(list)
    for d in sel: groups[(d["league"], d["toon"])].append(d["sq"] - st.median(by[d["league"]]))
    icc, a, N = icc1(list(groups.values()))
    k = "sq.%s" % b
    acc = ""
    if k in bands:
        tiers = bands[k]; labs = [l for l, _ in tiers]; o = n1 = t = 0
        for d in sel:
            want = LAB.get(d["league"])
            wi = [i for i, l in enumerate(labs) if want in l.split("/")]
            if not wi: continue
            got = classify(d["sq"], tiers, True); gi = labs.index(got) if got in labs else -1
            t += 1; o += gi == wi[0]; n1 += abs(gi - wi[0]) <= 1
        acc = "own tier %d%%, within one %d%% (%d tiers)" % (100 * o / t, 100 * n1 / t, len(labs))
    meds = [(c, st.median(by[c]), iqr(by[c]) / 1.349) for c in LAB if len(by[c]) >= 20]
    if len(meds) < 2:
        print(b, "skipped: leagues", dict((c, len(v)) for c, v in by.items())); continue
    step = st.median([abs(y[1] - x[1]) for x, y in zip(meds, meds[1:])]); sd = st.median([m[2] for m in meds])
    w = defaultdict(list)
    for d in sel:
        if d["res"] in ("Victory", "Defeat") and d["league"] != "pro": w[(d["league"], d["res"])].append(d["sq"])
    wld = [st.median(w[(c, "Victory")]) - st.median(w[(c, "Defeat")]) for c in LAB if len(w[(c, "Victory")]) >= 10 and len(w[(c, "Defeat")]) >= 10]
    print("%s: n=%d rho=%+.2f step=%.1f SQ = %.2f SD; ICC within league %.2f (%d players) -> %.0f games for 0.8; %s; wins-losses median %+.1f SQ over %d leagues" % (
        b, len(sel), rho, step, step / sd, icc, a, games_for(icc), acc, st.median(wld) if wld else float("nan"), len(wld)))
