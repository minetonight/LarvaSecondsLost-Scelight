"""Ranking research for the Terran and Protoss metrics (Epic 23, S14): league medians, Spearman rho with MMR, the rated set and
the comparison of the maintainer's picks with the unpicked candidates. Called by `production_bands.py research`.

The rated-set rule (OQ-17): the league medians improve from silver to pro with at most one step that does not improve, and
|rho| with MMR >= 0.30 over the ladder player-games, in the metric's direction. A two-sided metric (production capacity, P5) is
rated through its distance from a target: 100% and the pro median are both tried.
"""

from __future__ import annotations

import os
import statistics
from collections import defaultdict
from pathlib import Path

import benchmark_bands as bb
import production_dump as pd

RHO_MIN = 0.30
REPEAT_RHO = 0.80
COHORTS = [cohort for cohort, _ in bb.COHORTS]
LABELS = dict(bb.COHORTS)


# ---------------------------------------------------------------------------------------------------------------- statistics


def ranks(values: list) -> list:
    """Average ranks (1-based), ties share their mean rank."""
    order = sorted(range(len(values)), key=lambda i: values[i])
    result = [0.0] * len(values)
    i = 0
    while i < len(order):
        j = i
        while j + 1 < len(order) and values[order[j + 1]] == values[order[i]]:
            j += 1
        for k in range(i, j + 1):
            result[order[k]] = (i + j) / 2.0 + 1.0
        i = j + 1
    return result


def pearson(x: list, y: list):
    if len(x) < 3:
        return None
    mx, my = statistics.fmean(x), statistics.fmean(y)
    sxy = sum((a - mx) * (b - my) for a, b in zip(x, y))
    sxx = sum((a - mx) ** 2 for a in x)
    syy = sum((b - my) ** 2 for b in y)
    return sxy / (sxx * syy) ** 0.5 if sxx > 0 and syy > 0 else None


def spearman(x: list, y: list):
    return pearson(ranks(x), ranks(y))


# ---------------------------------------------------------------------------------------------------------------- MMR


def ladder_mmr() -> dict:
    """Replay file name -> the T/P opponent's MMR (the ladder corpus records the Zerg's opponent)."""
    mmr = {}
    for entry in bb.manifest_entries(bb.MMR_MANIFEST):
        if entry.get("matchup") in ("ZvT", "ZvP") and entry.get("opponentMmr") is not None:
            mmr[os.path.basename(entry["filePath"])] = int(entry["opponentMmr"])
    return mmr


# ---------------------------------------------------------------------------------------------------------------- values


class Values:
    """Metric values per (race, metric, window): a list of (game, value)."""

    def __init__(self, games: list):
        self.games = games
        self.values = defaultdict(list)
        self.pro_median = {}
        for game in games:
            for metric in pd.METRICS:
                if game.race not in metric.races:
                    continue
                for window in metric.windows:
                    value = metric.value(game, window)
                    if value is not None:
                        self.values[(game.race, metric.name, window)].append((game, value))
        self._add_distances()

    def _add_distances(self) -> None:
        """P5's distances: from 100% and from the pro median of the race and window."""
        for race in pd.RACES:
            for base in ("capacity", "capacityarmy"):
                for window in pd.PHASES:
                    pairs = self.values.get((race, base, window), [])
                    pro = [value for game, value in pairs if game.role == "pro"]
                    pro_median = statistics.median(pro) if pro else 1.0
                    self.values[(race, base + "dist100", window)] = [(g, abs(v - 1.0)) for g, v in pairs]
                    self.values[(race, base + "distpro", window)] = [(g, abs(v - pro_median)) for g, v in pairs]
                    self.pro_median[(race, base, window)] = pro_median


DISTANCES = {
    "capacitydist100": ("P5 distance from 100%", "pick"),
    "capacitydistpro": ("P5 distance from the pro median", "variant"),
    "capacityarmydist100": ("P5 army only, distance from 100%", "variant"),
    "capacityarmydistpro": ("P5 army only, distance from the pro median", "variant"),
}


def metric_rows(race: str) -> list:
    """(name, label, higher is better or None, windows, kind) of every metric of a race, distances included."""
    rows = []
    for metric in pd.METRICS:
        if race in metric.races:
            rows.append((metric.name, metric.label, metric.higher, metric.windows, metric.kind))
        if metric.name == "capacityarmy":
            for name, (label, kind) in DISTANCES.items():
                rows.append((name, label, False, pd.PHASES, kind))
    return rows


# ---------------------------------------------------------------------------------------------------------------- the rule


def league_stats(pairs: list) -> dict:
    by_cohort = defaultdict(list)
    for game, value in pairs:
        by_cohort[game.league].append(value)
    return {cohort: (statistics.median(values), len(values), values) for cohort, values in by_cohort.items()}


def steps_not_improving(stats: dict, higher) -> tuple:
    """(non-improving steps, leagues compared) over the leagues with at least MIN_SAMPLES games, silver to pro."""
    medians = [stats[c][0] for c in COHORTS if c in stats and stats[c][1] >= bb.MIN_SAMPLES]
    bad = sum(1 for a, b in zip(medians, medians[1:]) if not (b > a if higher else b < a))
    return bad, len(medians)


def mmr_rho(pairs: list, mmr: dict):
    xs, ys = [], []
    for game, value in pairs:
        if game.role == "ladder" and game.file in mmr:
            xs.append(value)
            ys.append(mmr[game.file])
    return (spearman(xs, ys), len(xs)) if len(xs) >= bb.MIN_SAMPLES else (None, len(xs))


def is_rated(bad: int, leagues: int, rho, higher) -> bool:
    if higher is None or rho is None or leagues < 3:
        return False
    in_direction = rho > 0 if higher else rho < 0
    return bad <= 1 and abs(rho) >= RHO_MIN and in_direction


def cross_rho(values: Values, race: str, a: str, b: str, window: str):
    """Spearman rho between two metrics over the player-games that have both in the window."""
    first = {(g.file, g.player): v for g, v in values.values.get((race, a, window), [])}
    xs, ys = [], []
    for game, value in values.values.get((race, b, window), []):
        key = (game.file, game.player)
        if key in first:
            xs.append(first[key])
            ys.append(value)
    return spearman(xs, ys) if len(xs) >= bb.MIN_SAMPLES else None


# ---------------------------------------------------------------------------------------------------------------- report


def fmt(value, name: str) -> str:
    if value is None:
        return "–"
    if name in ("mulewait", "mulewaitonly", "chronowait", "third", "unspent", "armygap", "armygapgame"):
        return "%.0f" % value
    if name in ("energymissed", "sq", "army6", "army8", "army10", "townhalls6", "pauses1", "pauses2", "pauses5"):
        return "%.1f" % value
    return "%.0f%%" % (100.0 * value)


def analyze(values: Values, mmr: dict) -> dict:
    """(race, name, window) -> {stats, bad, leagues, rho, n, rated}."""
    result = {}
    for race in pd.RACES:
        for name, _, higher, windows, _ in metric_rows(race):
            for window in windows:
                pairs = values.values.get((race, name, window), [])
                if not pairs:
                    continue
                stats = league_stats(pairs)
                bad, leagues = steps_not_improving(stats, higher) if higher is not None else (None, 0)
                rho, n = mmr_rho(pairs, mmr)
                result[(race, name, window)] = {"stats": stats, "bad": bad, "leagues": leagues, "rho": rho, "n": n,
                                                "rated": is_rated(bad, leagues, rho, higher), "higher": higher}
    return result


def medians_cell(stats: dict, name: str) -> str:
    cells = []
    for cohort in COHORTS[1:]:
        if cohort in stats and stats[cohort][1] >= bb.MIN_SAMPLES:
            cells.append(fmt(stats[cohort][0], name))
        else:
            cells.append("(%s)" % fmt(stats[cohort][0], name) if cohort in stats else "–")
    return " | ".join(cells)


def write(values: Values, mmr: dict, left_out: int, dump: Path, output: Path) -> dict:
    found = analyze(values, mmr)
    lines = header(values, mmr, left_out, dump)
    for race, race_label in pd.RACES.items():
        lines += full_table(found, race, race_label)
    for race, race_label in pd.RACES.items():
        lines += comparison(values, found, race, race_label)
    lines += capacity_spread(values)
    output.parent.mkdir(parents=True, exist_ok=True)
    output.write_text("\n".join(lines) + "\n", encoding="utf-8")
    return found


def header(values: Values, mmr: dict, left_out: int, dump: Path) -> list:
    counts = defaultdict(int)
    for game in values.games:
        counts[(game.race, game.league)] += 1
    lines = [
        "# T/P ranking research (Epic 23, S14)",
        "",
        "Written by `benchmark-data/tools/production_bands.py research` from `%s`; do not edit by hand." % bb.rel(dump),
        "",
        "- Player-games: %d kept, %d left out (games shorter than 4:00 for the T/P player). The 0:00-6:00 window counts only when "
        "the game lasts to 6:12 (a worker in training at 6:00 has its birth); 0:00-7:00 likewise to 7:12." % (len(values.games), left_out),
        "- Leagues of the T/P player's own MMR; pro: the elite corpus. Leagues with fewer than %d games are in brackets and not "
        "compared. rho: Spearman with MMR over the ladder player-games (%d with an MMR)." % (bb.MIN_SAMPLES, len(mmr)),
        "- **Rated** (OQ-17): medians improve from silver to pro with at most one step that does not improve, and |rho| >= %.2f in the "
        "metric's direction. Capacity (P5) is two-sided and is rated only through a distance." % RHO_MIN,
        "",
        "| Race | " + " | ".join(COHORTS) + " |",
        "|---|" + "---:|" * len(COHORTS),
    ]
    for race, race_label in pd.RACES.items():
        lines.append("| %s | %s |" % (race_label, " | ".join(str(counts.get((race, c), 0)) for c in COHORTS)))
    return lines + [""]


def full_table(found: dict, race: str, race_label: str) -> list:
    lines = ["## %s: every metric and window" % race_label, "",
             "| Metric | Window | Dir | " + " | ".join(LABELS[c] for c in COHORTS[1:]) + " | Steps not improving | rho | n | Rated |",
             "|---|---|---|" + "---:|" * (len(COHORTS) - 1) + "---:|---:|---:|---|"]
    for name, label, higher, windows, _ in metric_rows(race):
        for window in windows:
            cell = found.get((race, name, window))
            if not cell:
                continue
            direction = "↑" if higher else ("↓" if higher is False else "two-sided")
            bad = "–" if cell["bad"] is None else "%d of %d" % (cell["bad"], max(0, cell["leagues"] - 1))
            rho = "–" if cell["rho"] is None else "%+.2f" % cell["rho"]
            lines.append("| %s | %s | %s | %s | %s | %s | %d | %s |" % (label, window, direction, medians_cell(cell["stats"], name), bad, rho,
                                                                     cell["n"], "**yes**" if cell["rated"] else "no"))
    return lines + [""]


BASE_FOR_REPEATS = ["workerprod", "armyprod", "reactor", "energymissed"]
PICKS = {"TERRAN": ["p1uptime6", "mulewait", "groupidle", "capacitydist100"],
         "PROTOSS": ["p1uptime6", "chronoeff", "groupidle", "capacitydist100"]}


def comparison(values: Values, found: dict, race: str, race_label: str) -> list:
    """The table for the maintainer: each pick and variant against the candidates; rho per window and the repeats."""
    lines = ["## %s: the picks against the candidates (OQ-26)" % race_label, "",
             "rho per window with MMR (rated in bold). *Repeats*: the highest |rho| with a rated base metric (%s) in the same window; "
             "above %.2f the metric repeats it." % (", ".join(BASE_FOR_REPEATS), REPEAT_RHO), "",
             "| Metric | Kind | rho EARLY | rho MID | rho LATE | rho other | Rated windows | Repeats |",
             "|---|---|---:|---:|---:|---:|---|---|"]
    for name, label, _, windows, kind in metric_rows(race):
        if kind == "base":
            continue
        cells, rated, repeats = [], [], []
        for window in ("EARLY", "MID", "LATE"):
            cells.append(rho_cell(found.get((race, name, window))))
        other = [w for w in windows if w not in pd.PHASES]
        cells.append(", ".join("%s %s" % (w, rho_cell(found.get((race, name, w)))) for w in other) or "–")
        for window in windows:
            cell = found.get((race, name, window))
            if cell and cell["rated"]:
                rated.append(window)
            repeat = strongest_repeat(values, found, race, name, window)
            if repeat:
                repeats.append(repeat)
        lines.append("| %s | %s | %s | %s | %s |" % (label, kind, " | ".join(cells), ", ".join(rated) or "none",
                                                     "; ".join(repeats) or "–"))
    return lines + [""]


def rho_cell(cell) -> str:
    if not cell or cell["rho"] is None:
        return "–"
    text = "%+.2f" % cell["rho"]
    return "**%s**" % text if cell["rated"] else text


def strongest_repeat(values: Values, found: dict, race: str, name: str, window: str) -> str:
    best = None
    for base in BASE_FOR_REPEATS:
        if base == name or not (found.get((race, base, window)) or {}).get("rated"):
            continue
        rho = cross_rho(values, race, name, base, window)
        if rho is not None and (best is None or abs(rho) > abs(best[1])):
            best = (base, rho)
    if best is None or abs(best[1]) < 0.5:
        return ""
    flag = " (repeats)" if abs(best[1]) > REPEAT_RHO else ""
    return "%s %s %+.2f%s" % (window, best[0], best[1], flag)


def capacity_spread(values: Values) -> list:
    """P5 is two-sided: the medians and the middle half of the ratio per league."""
    lines = ["## Production capacity (P5): the ratio per league", "",
             "Median and the middle half (25th-75th percentile) of capacity / income; 100% spends the income exactly.", "",
             "| Race | Variant | Window | " + " | ".join(LABELS[c] for c in COHORTS[1:]) + " |",
             "|---|---|---|" + "---:|" * (len(COHORTS) - 1)]
    for race, race_label in pd.RACES.items():
        for base, variant in (("capacity", "with townhalls"), ("capacityarmy", "army only")):
            for window in pd.PHASES:
                stats = league_stats(values.values.get((race, base, window), []))
                cells = []
                for cohort in COHORTS[1:]:
                    if cohort not in stats or stats[cohort][1] < bb.MIN_SAMPLES:
                        cells.append("–")
                        continue
                    quartiles = statistics.quantiles(stats[cohort][2], n=4)
                    cells.append("%.0f%% (%.0f–%.0f)" % (100 * stats[cohort][0], 100 * quartiles[0], 100 * quartiles[2]))
                lines.append("| %s | %s | %s | %s |" % (race_label, variant, window, " | ".join(cells)))
    return lines + [""]


def run(dump: Path, output: Path) -> int:
    games, left_out = pd.kept(pd.load(dump))
    # Epic 24: the research of S14 stays on the TvZ and PvZ games; the other matchups are judged per key by production_band_writer.
    games = [game for game in games if pd.bucket_of(game) in pd.XVZ_BUCKETS]
    values = Values(games)
    found = write(values, ladder_mmr(), left_out, dump, output)
    rated = sorted("%s %s.%s" % (pd.BUCKETS[race], name, window) for (race, name, window), cell in found.items() if cell["rated"])
    print("Wrote %s: %d player-games (%d left out); rated: %s" % (bb.rel(output), len(games), left_out, ", ".join(rated) or "none"))
    return 0
