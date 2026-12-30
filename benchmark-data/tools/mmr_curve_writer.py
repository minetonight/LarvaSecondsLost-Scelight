#!/usr/bin/env python3
"""Epic 27, S11 and S12: the files the module rates with.

  limits  writes larva-league-limits.properties: the MMR-Ranges 1v1 limits of every tier and server, the scale of the curves (S11)
  curves  writes larva-mmr-curves.properties: the percentile curves of every rated key of the five band tools (S12), and the report
          benchmark-data/exports/mmr-curves.md

The curves are read from the dumps of the five band tools (`ant *_BANDS` writes them) and today's band files decide which keys are
rated (curve_inputs.py). Run `limits` and `curves` after the band tools: `ant MMR_CURVES`.

Usage:
    python3 benchmark-data/tools/mmr_curve_writer.py limits [--output <file>]
    python3 benchmark-data/tools/mmr_curve_writer.py curves [--output <file>] [--report <file>] [--rounds N]
                                                            [--outliers <flags.json> | --no-outliers]

Outliers (Epic 27, S06): the player-games of the flag file (corpus_outliers.py; by default the committed
benchmark-data/exports/corpus-outlier-flags.json) weigh a quarter. --no-outliers builds the curves of the uncleaned corpus.
"""

from __future__ import annotations

import argparse
import json
import random
import sys
from collections import defaultdict
from concurrent.futures import ProcessPoolExecutor
from pathlib import Path

TOOLS = Path(__file__).resolve().parent
ROOT = TOOLS.parents[1]
sys.path.insert(0, str(TOOLS))

import benchmark_bands as bb  # noqa: E402

MODULE = ROOT / "LarvaSecondsLostExtMod/src/io/github/minetonight/larvasecondslostextmod"
LIMITS_FILE = MODULE / "larva-league-limits.properties"
CURVES_FILE = MODULE / "larva-mmr-curves.properties"
REPORT_FILE = ROOT / "benchmark-data/exports/mmr-curves.md"
OUTLIER_FILE = ROOT / "benchmark-data/exports/corpus-outlier-flags.json"
STEP = 100.0                 # grid of the module's curves, Europe-scale MMR
ROUNDS = 200                 # bootstrap rounds of the median's 95 % range
LEAGUES = ("Silver", "Gold", "Platinum", "Diamond", "Master", "GrandMaster")
MIN_LEAGUE_STARTS = 3        # a curve rates only when it covers three league starts or more (as the epic 23 rule: three leagues)
SERVERS = ("Americas", "Europe", "Korea")


def limits_key(tier: str, server: str) -> str:
    """'Diamond 3', 'Europe' -> 'DIAMOND_3.EUROPE'."""
    return "%s.%s" % (tier.upper().replace(" ", "_"), server.upper())


def limits_lines(snapshot: dict) -> list:
    leagues = snapshot["leagues"]
    lines = ["# League limits of the MMR curves (Epic 27, S11). Written by benchmark-data/tools/mmr_curve_writer.py; do not edit by hand.",
             "# MMR-Ranges 1v1, season %s (start %s). <TIER>.<SERVER>=<lowest MMR>,<highest MMR>; above master 1 is GM;" % (
                 snapshot.get("season"), snapshot.get("seasonStart")),
             "# GRANDMASTER gives the ladder's top for the Europe scale (its lowest MMR lies inside master and is not used).",
             "season=%s" % snapshot.get("season")]
    for tier in bb.TABLE_ROWS:
        for server in SERVERS:
            low, high = leagues[tier][server]
            lines.append("%s=%d,%d" % (limits_key(tier, server), low, high))
    return lines


def write_limits(output: Path) -> int:
    output.write_text("\n".join(limits_lines(bb.load_snapshot())) + "\n", encoding="ascii")
    print("Wrote %s" % output)
    return 0


# ---------------------------------------------------------------------------------------------------------------- curves (S12)


def resample(games: list, rng: random.Random) -> list:
    """Players drawn with replacement inside each cell (matchup, league): the bootstrap of S07."""
    by_cell = defaultdict(lambda: defaultdict(list))
    for game in games:
        by_cell[game.cell][game.person].append(game)
    out = []
    for persons in by_cell.values():
        keys = sorted(persons)
        for _ in keys:
            out += persons[rng.choice(keys)]
    return out


def ladder_points(games: list) -> list:
    return [(game.x, game.value, game.weight) for game in games if game.x is not None and game.cohort in LEAGUES]


def covered_starts(curves, starts: dict) -> int:
    """The league starts (silver to GM) inside the curve's MMR range."""
    return sum(1 for league in LEAGUES if curves.xs and curves.xs[0] <= starts[league] <= curves.xs[-1])


def fit_key(job: tuple) -> dict:
    """The fit of one key: percentile curves, the median's bootstrap range at every grid point, the pro percentiles and tier start.
    A curve covering fewer than MIN_LEAGUE_STARTS league starts is dropped (empty xs; ``covered`` says how many)."""
    series, rounds, starts = job
    import mmr_curve as mc
    curves = mc.fit_percentiles(ladder_points(series.games), series.higher, STEP)
    covered = covered_starts(curves, starts)
    if covered < MIN_LEAGUE_STARTS:
        curves = mc.PercentileCurves([], {q: [] for q in mc.PERCENTILES}, [], series.higher)
    worse, better = [], []
    if curves.xs:
        rng = random.Random(sum(map(ord, series.key)))
        by_x = defaultdict(list)
        for _ in range(rounds):
            boot = mc.fit(ladder_points(resample(series.games, rng)), series.higher, low=curves.xs[0], high=curves.xs[-1], step=STEP)
            for x, value in zip(boot.xs, boot.values):
                by_x[x].append(value)
        for x, median in zip(curves.xs, curves.by_share[0.5]):
            values = sorted(by_x.get(x) or [median])
            low, high = values[int(0.025 * len(values))], values[max(0, int(0.975 * len(values)) - 1)]
            worse.append(min(low, median) if series.higher else max(high, median))
            better.append(max(high, median) if series.higher else min(low, median))
        worse = mc.isotonic(worse, curves.sizes, series.higher)
        better = mc.isotonic(better, curves.sizes, series.higher)
    pro = [(game.value, game.weight) for game in series.games if game.cohort == "pro"]
    gm = [(game.x, game.weight) for game in series.games if game.cohort == "GrandMaster" and game.x is not None]
    pro_values = [mc.weighted_quantile(pro, q if series.higher else 1.0 - q) for q in mc.PERCENTILES] if pro else None
    pro_start = None
    if pro and gm and curves.xs:
        tiers = mc.tier_starts(curves.median(), {}, [], series.higher, mc.weighted_median(pro), mc.weighted_median(gm))
        pro_start = tiers[-1][1] if tiers else None
    return {"key": series.key, "higher": series.higher, "curves": curves, "worse": worse, "better": better, "pro": pro_values,
            "proStart": pro_start, "ladderGames": len(ladder_points(series.games)), "proGames": len(pro), "covered": covered}


def number(value: float) -> str:
    text = "%.4f" % value
    return text.rstrip("0").rstrip(".") if "." in text else text


def curve_lines(fit: dict) -> list:
    key, curves = fit["key"], fit["curves"]
    if not curves.xs:
        return ["# %s: not rated, its curve covers %d league start%s (at least %d)" % (
            key, fit["covered"], "" if fit["covered"] == 1 else "s", MIN_LEAGUE_STARTS)]
    lines = ["%s.higher=%s" % (key, "true" if fit["higher"] else "false"),
             "%s.x=%s" % (key, ",".join("%d" % x for x in curves.xs))]
    for q in sorted(curves.by_share):
        lines.append("%s.p%d=%s" % (key, round(100 * q), ",".join(number(v) for v in curves.by_share[q])))
    lines.append("%s.medianWorse=%s" % (key, ",".join(number(v) for v in fit["worse"])))
    lines.append("%s.medianBetter=%s" % (key, ",".join(number(v) for v in fit["better"])))
    if fit["pro"]:
        lines.append("%s.pro=%s" % (key, ",".join(number(v) for v in fit["pro"])))
    if fit["proStart"] is not None:
        lines.append("%s.proStart=%s" % (key, number(fit["proStart"])))
    return lines


def curves_text(fits: list, snapshot: dict, outliers: int = 0) -> str:
    import mmr_curve as mc
    lines = ["# MMR curves of the rated keys (Epic 27, S12). Written by benchmark-data/tools/mmr_curve_writer.py curves; do not edit by hand.",
             "# Corpus: the five band tools' dumps and weights (S03). Scale: Europe MMR of MMR-Ranges season %s; other servers map onto it"
             % snapshot.get("season"),
             "# through larva-league-limits.properties. A kernel of %d MMR (widened to %d), every curve monotone over MMR." % (
                 mc.WIDTH, mc.MAX_WIDTH),
             "# <key>.x: grid MMR. <key>.pNN: the value that beats NN %% of the games at that MMR (curves never cross). medianWorse,",
             "# medianBetter: the 95 %% range of the median (bootstrap by players, %d rounds). pro: the pros' p10..p90. proStart:" % ROUNDS,
             "# halfway between the median at the GM games' MMR and the pro median, only when pro is better. Values in the band file's unit."]
    if outliers:
        lines.append("# Outliers (S06): %d flagged player-games (short, idle or one-sided games, provisional or smurf accounts, macro far above the"
                     " own MMR) weigh a quarter." % outliers)
    lines = [line.replace("%%", "%") for line in lines]
    for fit in fits:
        lines += curve_lines(fit)
    return "\n".join(lines) + "\n"


def write_curves(output: Path, report: Path, rounds: int, outliers: Path = None) -> int:
    import curve_inputs
    import mmr_curve as mc
    import mmr_curve_report
    snapshot = bb.load_snapshot()
    factors = None
    if outliers is not None:
        import corpus_outliers
        factors = {tuple(key.split("|", 1)): corpus_outliers.FACTOR for key in json.loads(outliers.read_text(encoding="utf-8"))}
    series = curve_inputs.all_series(snapshot["leagues"], factors=factors)
    with ProcessPoolExecutor() as pool:
        fits = list(pool.map(fit_key, [(one, rounds, mc.league_starts(snapshot["leagues"])) for one in series]))
    output.write_text(curves_text(fits, snapshot, len(factors or {})), encoding="ascii")
    mmr_curve_report.write(fits, series, snapshot, report)
    print("Wrote %s (%d keys) and %s" % (bb.rel(output), sum(1 for fit in fits if fit["curves"].xs), bb.rel(report)))
    return 0


def main(argv: list) -> int:
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    sub = parser.add_subparsers(dest="command", required=True)
    limits = sub.add_parser("limits")
    limits.add_argument("--output", type=Path, default=LIMITS_FILE)
    curves = sub.add_parser("curves")
    curves.add_argument("--output", type=Path, default=CURVES_FILE)
    curves.add_argument("--report", type=Path, default=REPORT_FILE)
    curves.add_argument("--rounds", type=int, default=ROUNDS)
    curves.add_argument("--outliers", type=Path, default=OUTLIER_FILE)
    curves.add_argument("--no-outliers", dest="outliers", action="store_const", const=None)
    args = parser.parse_args(argv)
    if args.command == "limits":
        return write_limits(args.output)
    if args.command == "curves":
        return write_curves(args.output, args.report, args.rounds, args.outliers)
    return 2


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
