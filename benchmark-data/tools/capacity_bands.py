"""Bands of the Zerg production capacity (Epic 30; rated in 5.0 with Epic 27's corpus), written into the Zerg band file by `benchmark_bands.py bands`.

The value is capacity / income left for larva per phase (the columns `capacity` and `moneyForLarva` of LarvaPhaseRateDumpCli). It is
two-sided, as the Terran and Protoss production capacity (Epic 23, P5): a game is ranked by its distance from the target, the pro
median, in per mille; lower is better. One band per phase over all Zerg matchups (maintainer, 2026-12-26), phases Early, Mid and Late.

The rated-set rule of Epic 23 (OQ-17; the maintainer kept it for Zerg on 2026-12-26): a phase is ranked only if the league medians of
the distance improve from silver to pro with at most one step that does not, over at least three leagues, and Spearman's rho of the
distance with the player's MMR is -0.30 or lower over the ladder games. A phase that fails gets no keys, so the tables show no
capacity ranking row when no phase passes.

Weights: `read(rate_csv, weight_of)` takes the weight of a player-game (Epic 27's corpus weights); without it every game weighs 1.
The MMR of the rule's rho is each ladder player-game's own MMR from Epic 27's corpus index (`corpus_mmr`). In 5.0 the rank itself is
read from the MMR curve of `capacitydist.<PHASE>` (curve_inputs.py); these bands only decide which phases are rated.
"""

from __future__ import annotations

import csv
import statistics
from collections import defaultdict
from pathlib import Path

import benchmark_bands as bb
import production_research as pr

PHASES = ["EARLY", "MID", "LATE"]
RHO_MIN = 0.30
MIN_LEAGUES = 3
DISTANCE = "capacitydist"
TARGET = "capacitytarget"


def game_of(row: dict) -> tuple:
    """The player-game of a dump row: (replay file name, player)."""
    return Path(row["file"]).name, row["player"]


def read(rate_csv: Path, weight_of=None) -> dict:
    """phase -> [(cohort, (file name, player), ratio, weight)]; weight_of(row) -> weight, or None to leave the game out (default: 1)."""
    rows = defaultdict(list)
    with rate_csv.open(encoding="utf-8") as handle:
        for row in csv.DictReader(line for line in handle if not line.startswith("#")):
            if row.get("phase") not in PHASES or not row.get("capacity") or not row.get("moneyForLarva"):
                continue
            money = float(row["moneyForLarva"])
            if money <= 0:
                continue  # no income left for larva: the table reads n/a, nothing to rank
            weight = 1.0 if weight_of is None else weight_of(row)
            if weight is None:
                continue
            rows[row["phase"]].append((row["cohort"], game_of(row), float(row["capacity"]) / money, weight))
    return rows


def corpus_mmr() -> dict:
    """(replay file name, player) -> the player's MMR in that game, for every ladder player-game of Epic 27's corpus index."""
    import json
    import corpus_index as ci
    out = {}
    for game in json.loads(ci.INDEX.read_text(encoding="utf-8"))["games"]:
        if game.get("role") != "ladder":
            continue
        for player in game["players"]:
            if player.get("mmr"):
                out[(Path(game["file"]).name, player["name"])] = player["mmr"]
    return out


def median_and_size(pairs: list) -> tuple:
    """(median, size) of [(value, weight)]: weighted with Epic 27's weighted_stats when the band tool has it."""
    if hasattr(bb, "weighted_stats"):
        return bb.weighted_stats(pairs)
    return statistics.median(value for value, _ in pairs), len(pairs)


def compute(rows: dict, mmr: dict) -> dict:
    """phase -> {target, stats, kept, dropped, starts, bad, leagues, rho, n, rated}; target and starts in per mille."""
    result = {}
    for phase in PHASES:
        games = rows.get(phase, [])
        pro = [(ratio, weight) for cohort, _, ratio, weight in games if cohort == "pro"]
        if not pro or median_and_size(pro)[1] < bb.MIN_SAMPLES:
            result[phase] = {"target": None, "stats": {}, "kept": [], "dropped": [], "starts": [], "bad": 0, "leagues": 0, "rho": None,
                             "n": 0, "rated": False}
            continue
        target = median_and_size(pro)[0] * 1000.0
        by_cohort = defaultdict(list)
        xs, ys = [], []
        for cohort, game, ratio, weight in games:
            distance = abs(ratio * 1000.0 - target)
            by_cohort[cohort].append((distance, weight))
            if cohort != "pro" and game in mmr:
                xs.append(distance)
                ys.append(mmr[game])
        stats = {cohort: median_and_size(pairs) for cohort, pairs in by_cohort.items()}
        medians = [stats[c][0] for c, _ in bb.COHORTS if c in stats and stats[c][1] >= bb.MIN_SAMPLES]
        bad = sum(1 for a, b in zip(medians, medians[1:]) if not b < a)
        rho = pr.spearman(xs, ys) if len(xs) >= bb.MIN_SAMPLES else None
        rated = len(medians) >= MIN_LEAGUES and bad <= 1 and rho is not None and rho <= -RHO_MIN
        kept, dropped = bb.choose_tiers(stats, False)
        starts = bb.tier_starts([median for _, median, _ in kept]) if rated and len(kept) >= 2 else []
        result[phase] = {"target": target, "stats": stats, "kept": kept, "dropped": dropped, "starts": starts, "bad": bad,
                         "leagues": len(medians), "rho": rho, "n": len(xs), "rated": bool(starts)}
    return result


def property_lines(result: dict) -> list:
    """The band file lines: a comment, then per rated phase its tiers and its target (none for a phase that fails the rule)."""
    lines = ["# %s: distance of the Zerg production capacity / income left for larva from %s (the pro median), per mille, lower is"
             " better (Epic 30); only phases that pass the rated-set rule (league medians, rho with MMR <= -%.2f)." % (DISTANCE, TARGET,
                                                                                                                    RHO_MIN)]
    for phase in PHASES:
        cell = result[phase]
        if cell["rated"]:
            lines.append("%s.%s=%s" % (DISTANCE, phase, ",".join(
                "%s:%.0f" % (bb.label(cohort), start) for (cohort, _, _), start in zip(cell["kept"], cell["starts"]))))
    for phase in PHASES:
        if result[phase]["rated"]:
            lines.append("%s.%s=%.0f" % (TARGET, phase, result[phase]["target"]))
    return lines


def report_lines(result: dict) -> list:
    """The report section: target, league medians of the distance, the rule's numbers and the verdict per phase."""
    out = ["", "## Zerg production capacity (Epic 30; distance from the pro median, lower is better)", "",
           "Rated only where the league medians improve with at most one step that does not (%d leagues or more) and rho with MMR is"
           " -%.2f or lower (Epic 23's rated-set rule, kept for Zerg by the maintainer on 2026-12-26)." % (MIN_LEAGUES, RHO_MIN), "",
           "| phase | target | " + " | ".join(short for _, short in bb.COHORTS) + " | steps not improving | rho (n) | rated |",
           "|---|---:|" + "---:|" * len(bb.COHORTS) + "---:|---:|---|"]
    for phase in PHASES:
        cell = result[phase]
        target = "-" if cell["target"] is None else "%.0f%%" % (cell["target"] / 10.0)
        medians = " | ".join("%.0f (%.0f)" % cell["stats"][c] if c in cell["stats"] else "-" for c, _ in bb.COHORTS)
        rho = "-" if cell["rho"] is None else "%+.2f (%d)" % (cell["rho"], cell["n"])
        out.append("| %s | %s | %s | %d | %s | %s |" % (phase, target, medians, cell["bad"], rho, "yes" if cell["rated"] else "no"))
    return out
