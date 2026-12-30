"""Epic 27 S07: the MMR curve of the main keys, its tier starts and their player bootstrap, against the S04 league medians.

Usage: python3 benchmark-data/tools/s04/curve_report.py <out.json> <out.md>
Reads benchmark-data/exports (phase-rates.csv, milestone-times.csv, milestone-times-tp.csv), the corpus index and the MMR-Ranges
snapshot. Writes the chart data (no names or ids: MMR and value per game only) and a markdown table.
"""
import csv
import json
import random
import sys
from collections import defaultdict
from concurrent.futures import ProcessPoolExecutor
from pathlib import Path

TOOLS = Path(__file__).resolve().parents[1]
ROOT = TOOLS.parents[1]
sys.path.insert(0, str(TOOLS))
import benchmark_bands as bb  # noqa: E402
import corpus_weights as cw  # noqa: E402
import mmr_curve as mc  # noqa: E402

EX = ROOT / "benchmark-data/exports"
LEAGUES = ["Silver", "Gold", "Platinum", "Diamond", "Master", "GrandMaster"]
SHORT = {"Silver": "silver", "Gold": "gold", "Platinum": "plat", "Diamond": "dia", "Master": "masters", "GrandMaster": "GM", "pro": "pro"}
ROUNDS = 200
MIN_LEAGUE_EFFECTIVE = 20.0    # the S04 league-median rule, for the comparison only
MILESTONES = ("QUEENS_4", "DRONES_44", "SUPPLY_100", "DRONES_55", "QUEENS_6", "DRONES_66", "SUPPLY_150")
MATCHUP_BUCKETS = ("ZVT", "ZVP", "ZVZ", "TVZ", "PVZ", "TVT", "TVP", "PVT", "PVP")


def rows_of(name):
    with open(EX / name, encoding="utf-8") as handle:
        return list(csv.DictReader(line for line in handle if not line.startswith("#")))


def index_rows(races, leagues):
    """(stem, name) -> row with x (Europe-scale MMR, ladder only), cohort, matchup, person, cell; and the weights."""
    mmr = {}
    for game in json.load(open(ROOT / "benchmark-data/tmp/corpus-index.json"))["games"]:
        for player in game["players"]:
            mmr[(cw.stem(game["file"]), player["name"])] = player.get("mmr")
    rows = cw.tool_rows(races)
    weights, _ = cw.weigh(rows, lambda r: (r["matchup"], r["cohort"]))
    out = {}
    for row in rows:
        key = (cw.stem(row["file"]), row["name"])
        x = None
        if row["role"] == "ladder" and mmr.get(key):
            x = mc.europe_scale(mmr[key], row["server"], leagues)
        out[key] = dict(row, x=x)
    return out, weights


def observations(csv_rows, idx, weights, column, phase=None, bucket=None, zerg_queens=False):
    """[(x or None, value, weight, person, cell, cohort)] of the games that reached the value."""
    out = []
    for r in csv_rows:
        if phase and r.get("phase") != phase:
            continue
        key = (r["file"].split(".")[0], r["player"])
        row, weight = idx.get(key), weights.get(key)
        if row is None or not weight or not r.get(column):
            continue
        if bucket not in (None, "ALL") and row["matchup"].upper() != bucket:
            continue
        if zerg_queens and row["race"] != "Zerg":
            continue
        out.append((row["x"], float(r[column]), weight, row["person"], (row["matchup"], row["cohort"]), row["cohort"]))
    return out


def evaluate(obs, higher, starts, step=mc.GRID_STEP):
    """(curve, [(league, start)], league medians, pro median, GM median x) for observations."""
    ladder = [(o[0], o[1], o[2]) for o in obs if o[5] in LEAGUES and o[0] is not None]
    pro = [(o[1], o[2]) for o in obs if o[5] == "pro"]
    gm_x = [(o[0], o[2]) for o in obs if o[5] == "GrandMaster" and o[0] is not None]
    curve = mc.fit(ladder, higher, step=step)
    pro_median = mc.weighted_median(pro) if pro else None
    gm_mmr = mc.weighted_median(gm_x) if gm_x else None
    tiers = mc.tier_starts(curve, starts, LEAGUES, higher, pro_median, gm_mmr)
    medians = {}
    for league in LEAGUES + ["pro"]:
        pairs = [(o[1], o[2]) for o in obs if o[5] == league]
        if pairs and mc.effective_size([w for _, w in pairs]) >= MIN_LEAGUE_EFFECTIVE:
            medians[league] = mc.weighted_median(pairs)
    return curve, tiers, medians, pro_median, gm_mmr


def resample(obs, rng):
    """Players drawn with replacement inside each cell (matchup, league)."""
    by_cell = defaultdict(lambda: defaultdict(list))
    for o in obs:
        by_cell[o[4]][o[3]].append(o)
    out = []
    for persons in by_cell.values():
        keys = list(persons)
        for _ in keys:
            out += persons[rng.choice(keys)]
    return out


def league_step(medians):
    present = [lg for lg in LEAGUES + ["pro"] if lg in medians]
    if len(present) < 2:
        return None
    order = LEAGUES + ["pro"]
    return abs(medians[present[0]] - medians[present[-1]]) / (order.index(present[-1]) - order.index(present[0]))


def run_key(job):
    name, obs, higher, starts, fmt = job
    rng = random.Random(sum(map(ord, name)))
    curve, tiers, medians, pro_median, gm_mmr = evaluate(obs, higher, starts)
    step = league_step(medians)
    boot_tiers, boot_medians = defaultdict(list), defaultdict(list)
    for _ in range(ROUNDS):
        sample = resample(obs, rng)
        _, t, m, _, _ = evaluate(sample, higher, starts, step=50.0)
        for league, value in t:
            boot_tiers[league].append(value)
        for league, value in m.items():
            boot_medians[league].append(value)

    def spread(values):
        if len(values) < ROUNDS * 0.8 or not step:
            return None
        values = sorted(values)
        return (values[int(0.975 * len(values)) - 1] - values[int(0.025 * len(values))]) / step

    rng_pts = random.Random(7)
    ladder = [(round(o[0]), o[1]) for o in obs if o[5] in LEAGUES and o[0] is not None]
    shown = ladder if len(ladder) <= 1500 else rng_pts.sample(ladder, 1500)
    return {
        "key": name, "higher": higher, "format": fmt, "games": len(obs),
        "curve": {"x": curve.xs, "value": [round(v, 4) for v in curve.values], "raw": [round(v, 4) for v in curve.raw]},
        "points": shown, "pro": [o[1] for o in obs if o[5] == "pro"][:400],
        "tiers": [[SHORT[lg], round(v, 4), spread(boot_tiers[lg])] for lg, v in tiers],
        "medians": {SHORT[lg]: [round(v, 4), spread(boot_medians[lg])] for lg, v in medians.items()},
        "proMedian": pro_median, "gmMmr": gm_mmr, "step": step,
    }


def jobs(leagues):
    starts = mc.league_starts(leagues)
    out = []
    zidx, zw = index_rows(("Zerg",), leagues)
    rates = rows_of("phase-rates.csv")
    for column, label, higher, fmt in (("larvaMissedPerHatchPerMinute", "missed", False, "rate"),
                                       ("spawnedLarvaPerHatchPerMinute", "spawned", True, "rate"),
                                       ("spendingGapLoops", "gap", False, "loops")):
        for phase in ("EARLY", "MID", "LATE"):
            out.append(("%s.%s" % (label, phase), observations(rates, zidx, zw, column, phase=phase), higher, starts, fmt))
    times = rows_of("milestone-times.csv")
    tpidx, tpw = index_rows(("Terran", "Protoss"), leagues)
    tp_times = rows_of("milestone-times-tp.csv")
    for milestone in MILESTONES:
        for bucket in ("ALL",) + MATCHUP_BUCKETS:
            if milestone.startswith("QUEENS") and bucket not in ("ZVT", "ZVP"):
                continue
            zerg = bucket in ("ALL", "ZVT", "ZVP", "ZVZ")
            obs = observations(times if zerg else tp_times, zidx if zerg else tpidx, zw if zerg else tpw, milestone, bucket=bucket)
            if len(obs) >= 40:
                out.append(("%s.%s" % (milestone, bucket), obs, False, starts, "time"))
    return out


def fmt_value(value, fmt):
    if fmt == "time":
        seconds = int(round(value / 22.4))
        return "%d:%02d" % (seconds // 60, seconds % 60)
    return "%.0f" % value if fmt == "loops" else "%.2f" % value


def main(out_json: Path, out_md: Path):
    leagues = bb.load_snapshot()["leagues"]
    with ProcessPoolExecutor(18) as pool:
        results = list(pool.map(run_key, jobs(leagues)))
    out_json.write_text(json.dumps({"leagueStarts": {SHORT[k]: v for k, v in mc.league_starts(leagues).items()}, "keys": results}),
                        encoding="utf-8")
    lines = ["# MMR curve against league medians (Epic 27 S07)", "",
             "95 %% range of each tier start (curve) or league median (S04 method), in league steps; player bootstrap, %d rounds. "
             "Under 0.5 is stable." % ROUNDS, "",
             "| key | " + " | ".join(SHORT[lg] for lg in LEAGUES) + " | pro |", "|---|" + "---|" * (len(LEAGUES) + 1)]
    summary = defaultdict(lambda: [[], []])
    for r in results:
        cells = []
        tiers = {lg: (v, s) for lg, v, s in r["tiers"]}
        for lg in [SHORT[x] for x in LEAGUES] + ["pro"]:
            c = tiers.get(lg); m = r["medians"].get(lg)
            if c and c[1] is not None:
                summary[lg][0].append(c[1])
            if m and m[1] is not None:
                summary[lg][1].append(m[1])
            cells.append("%s %s / %s" % (fmt_value(c[0], r["format"]) if c else "-",
                                         "%.1f" % c[1] if c and c[1] is not None else "-",
                                         "%.1f" % m[1] if m and m[1] is not None else "-"))
        lines.append("| %s | %s |" % (r["key"], " | ".join(cells)))
    md = lambda v: sorted(v)[len(v) // 2] if v else float("nan")
    head = ["", "## Overview: median 95 % range in league steps, curve / league medians", "",
            "| league | curve | league medians | keys stable with the curve (< 0.5) |", "|---|---:|---:|---:|"]
    for lg in [SHORT[x] for x in LEAGUES] + ["pro"]:
        c, m = summary[lg]
        head.append("| %s | %.2f (%d keys) | %.2f (%d keys) | %d%% |" % (lg, md(c), len(c), md(m), len(m),
                                                                      100 * sum(v < 0.5 for v in c) / len(c) if c else 0))
    out_md.write_text("\n".join(lines[:3] + head + [""] + lines[3:]) + "\n", encoding="utf-8")
    print("\n".join(head))


if __name__ == "__main__":
    main(Path(sys.argv[1]), Path(sys.argv[2]))
