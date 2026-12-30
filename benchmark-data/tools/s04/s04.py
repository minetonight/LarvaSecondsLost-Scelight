"""Epic 27 S04 analysis: per key and league, the weighted median, its player-bootstrap 95% range in tier widths, spread,
reach and win shares, MMR trend inside the league. Usage: python -I s04.py <wt27 root> <out.md>"""
import csv, json, math, random, sys
from collections import defaultdict
from pathlib import Path

ROOT = Path(sys.argv[1]); OUT = Path(sys.argv[2])
sys.path.insert(0, str(ROOT / "benchmark-data/tools"))
import corpus_weights as cw  # noqa: E402

EX = ROOT / "benchmark-data/exports"
LEAGUES = ["Silver", "Gold", "Platinum", "Diamond", "Master", "GrandMaster", "pro"]
SHORT = dict(zip(LEAGUES, ["silver", "gold", "plat", "dia", "masters", "GM", "pro"]))
ROUNDS = 300
random.seed(27)
LOOPS_PER_SECOND = 22.4


def mmss(loops):
    s = int(round(loops / LOOPS_PER_SECOND)); return "%d:%02d" % (s // 60, s % 60)


def rows_of(name):
    with open(EX / name, encoding="utf-8") as h:
        return list(csv.DictReader(l for l in h if not l.startswith("#")))


MMR = {}
for _g in json.load(open(ROOT / "benchmark-data/tmp/corpus-index.json"))["games"]:
    for _p in _g["players"]:
        MMR[(cw.stem(_g["file"]), _p["name"])] = _p.get("mmr")


def index_rows(races):
    """(stem, name) -> row of the corpus index with person, mmr, tier, matchup, cohort; weights per (stem, name)."""
    rows = cw.tool_rows(races)
    for r in rows: r["mmr"] = MMR.get((cw.stem(r["file"]), r["name"])) if r["role"] == "ladder" else None
    weights, problems = cw.weigh(rows, lambda r: (r["matchup"], r["cohort"]))
    return {(cw.stem(r["file"]), r["name"]): r for r in rows}, weights, problems


def wq(pairs, q):
    return cw.weighted_quantile([v for v, _ in pairs], [w for _, w in pairs], q)


def spearman(x, y):
    def rank(v):
        o = sorted(range(len(v)), key=lambda i: v[i]); r = [0.0] * len(v); i = 0
        while i < len(o):
            j = i
            while j + 1 < len(o) and v[o[j + 1]] == v[o[i]]: j += 1
            for k in range(i, j + 1): r[o[k]] = (i + j) / 2 + 1
            i = j + 1
        return r
    if len(x) < 8: return float("nan")
    rx, ry = rank(x), rank(y); mx, my = sum(rx) / len(rx), sum(ry) / len(ry)
    num = sum((a - mx) * (b - my) for a, b in zip(rx, ry))
    den = math.sqrt(sum((a - mx) ** 2 for a in rx) * sum((b - my) ** 2 for b in ry))
    return num / den if den else float("nan")


def boot(obs):
    """obs: [(value, weight, person, stratum)]. Resample persons within each stratum; weighted median per round."""
    by = defaultdict(lambda: defaultdict(list))
    for v, w, p, s in obs: by[s][p].append((v, w))
    meds = []
    for _ in range(ROUNDS):
        pairs = []
        for s, persons in by.items():
            keys = list(persons)
            for _ in keys: pairs += persons[random.choice(keys)]
        if pairs: meds.append(wq(pairs, 0.5))
    meds.sort()
    return meds[int(0.025 * len(meds))], meds[int(0.975 * len(meds)) - 1]


def analyse(obs_by_league, lower_better):
    """obs_by_league: league -> [(value, weight, person, stratum, mmr, won, reached)]. Returns rows of stats."""
    stats = {}
    for lg in LEAGUES:
        obs = obs_by_league.get(lg, [])
        reached = [o for o in obs if o[6]]
        if not reached: continue
        pairs = [(o[0], o[1]) for o in reached]
        w = [o[1] for o in reached]
        med = wq(pairs, 0.5)
        lo, hi = boot([(o[0], o[1], o[2], o[3]) for o in reached])
        wall = sum(o[1] for o in obs)
        stats[lg] = dict(n=len(reached), players=len({o[2] for o in reached}), ess=cw.effective_size(w), med=med, lo=lo, hi=hi,
                         iqr=wq(pairs, 0.75) - wq(pairs, 0.25),
                         reach=sum(o[1] for o in reached) / wall if wall else float("nan"),
                         win=sum(o[1] for o in reached if o[5]) / sum(w),
                         rho=spearman([o[4] for o in reached if o[4]], [o[0] for o in reached if o[4]]))
    present = [lg for lg in LEAGUES if lg in stats]
    # unit: the key's mean league step, from the weakest league present to pro
    span = abs(stats[present[0]]["med"] - stats[present[-1]]["med"]) if len(present) > 1 else 0.0
    width = span / (LEAGUES.index(present[-1]) - LEAGUES.index(present[0])) if span else float("nan")
    for lg in present:
        stats[lg]["width"] = width
        stats[lg]["range_tiers"] = (stats[lg]["hi"] - stats[lg]["lo"]) / width if width else float("inf")
        stats[lg]["iqr_tiers"] = stats[lg]["iqr"] / width if width else float("inf")
    return stats


def table(title, stats, fmt, note=""):
    out = ["", "### " + title, ""] + ([note, ""] if note else [])
    out += ["| league | games | players | ess | median | 95% range | range in tiers | IQR in tiers | reach | wins | rho MMR |",
            "|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|"]
    for lg in LEAGUES:
        if lg not in stats: continue
        s = stats[lg]
        out.append("| %s | %d | %d | %.0f | %s | %s–%s | %.2f | %.1f | %.0f%% | %.0f%% | %s |" % (
            SHORT[lg], s["n"], s["players"], s["ess"], fmt(s["med"]), fmt(s["lo"]), fmt(s["hi"]), s["range_tiers"],
            s["iqr_tiers"], 100 * s["reach"], 100 * s["win"], "-" if lg in ("GrandMaster", "pro") or math.isnan(s["rho"]) else "%+.2f" % s["rho"]))
    return out


def larva_section(summary):
    idx, weights, _ = index_rows(("Zerg",))
    out = ["", "## Larva and spending gap (Zerg, all matchups pooled, each matchup equal)"]
    rates = rows_of("phase-rates.csv")
    won = {(r["file"].split(".")[0], r["player"]): r["result"] == "Victory" for r in rows_of("milestone-times.csv")}
    for metric, label, fmt, lower in [("larvaMissedPerHatchPerMinute", "missed", lambda v: "%.2f" % v, True),
                                      ("spawnedLarvaPerHatchPerMinute", "spawned", lambda v: "%.2f" % v, False),
                                      ("spendingGapLoops", "gap", lambda v: "%.0f" % v, True)]:
        for phase in ("EARLY", "MID", "LATE"):
            by = defaultdict(list)
            phase_rows = {(r["file"].split(".")[0], r["player"]): r for r in rates if r["phase"] == phase}
            all_games = {(r["file"].split(".")[0], r["player"]) for r in rates}
            for key in all_games:
                row = idx.get(key); w = weights.get(key)
                if row is None or not w: continue
                r = phase_rows.get(key)
                reached = bool(r and r.get(metric))
                by[row["cohort"]].append((float(r[metric]) if reached else 0.0, w, row["person"], row["matchup"],
                                          row.get("mmr"), won.get(key, False), reached))
            st = analyse(by, lower)
            summary.append(("%s.%s" % (label, phase), st))
            out += table("%s.%s" % (label, phase), st, fmt)
    return out


def milestone_section(summary):
    out = ["", "## Milestones (per matchup; times are game clock, reach = share of the league's games that got there)"]
    for races, name in ((("Zerg",), "milestone-times.csv"), (("Terran", "Protoss"), "milestone-times-tp.csv")):
        idx, weights, _ = index_rows(races)
        rows = rows_of(name)
        for key in ("DRONES_44", "QUEENS_4", "SUPPLY_100", "DRONES_55", "QUEENS_6", "DRONES_66", "SUPPLY_150", "SUPPLY_200"):
            per_mu = defaultdict(lambda: defaultdict(list))
            for r in rows:
                k = (r["file"].split(".")[0], r["player"])
                row = idx.get(k); w = weights.get(k)
                if row is None or not w or key not in r: continue
                if key.startswith("QUEENS") and row["race"] != "Zerg": continue
                reached = bool(r[key])
                per_mu[row["matchup"]][row["cohort"]].append((float(r[key]) if reached else 0.0, w, row["person"], row["matchup"],
                                                             row.get("mmr"), r["result"] == "Victory", reached))
            for mu in sorted(per_mu):
                st = analyse(per_mu[mu], True)
                summary.append(("%s.%s" % (key, mu.upper()), st))
                out += table("%s.%s" % (key, mu.upper()), st, mmss)
    return out


def main():
    summary = []
    body = larva_section(summary) + milestone_section(summary)
    head = ["# Epic 27 S04: how sure are the new league medians", "",
            "Bootstrap: %d rounds, players resampled inside each matchup and league. \"range in tiers\": width of the 95%% range of "
            "the league median divided by the key's mean league step, (weakest league median - pro median) / steps (under 0.5 = stable). \"IQR in tiers\": "
            "the middle half of the league's games in the same unit. rho MMR: Spearman of value and MMR inside the league." % ROUNDS, ""]
    # Overview: median range in tiers per league over all keys
    agg = defaultdict(list)
    for _, st in summary:
        for lg, s in st.items():
            if s["n"] >= 10 and not math.isinf(s["range_tiers"]): agg[lg].append(s)
    head += ["## Overview over all keys", "", "| league | keys | median players | median ess | median range in tiers | keys stable (<0.5) | median IQR in tiers | median rho MMR |",
             "|---|---:|---:|---:|---:|---:|---:|---:|"]
    md = lambda v: sorted(v)[len(v) // 2] if v else float("nan")
    for lg in LEAGUES:
        ss = agg.get(lg, [])
        if not ss: continue
        rhos = [s["rho"] for s in ss if not math.isnan(s["rho"])]
        head.append("| %s | %d | %d | %.0f | %.2f | %d%% | %.1f | %s |" % (
            SHORT[lg], len(ss), md([s["players"] for s in ss]), md([s["ess"] for s in ss]), md([s["range_tiers"] for s in ss]),
            100 * sum(s["range_tiers"] < 0.5 for s in ss) / len(ss), md([s["iqr_tiers"] for s in ss]),
            "-" if lg in ("GrandMaster", "pro") or not rhos else "%+.2f" % md(rhos)))
    OUT.write_text("\n".join(head + body) + "\n", encoding="utf-8")
    print("\n".join(head))


main()
