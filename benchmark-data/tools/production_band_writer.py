"""Writes the production bands of the T/P phase and milestones tables (Epic 23, S19): larva-production-bands.properties and
benchmark-data/exports/production-bands.md, from the production dump. Called by `production_bands.py bands`.

Only the rated set of S14 (F-24) gets bands. It is provisional until the maintainer confirms the picks (OQ-26); RATED below is the
one place to change it. Per metric, bucket and window: league medians over the player-games, a tier starts halfway between
medians (the weakest half a step below its own), a league needs MIN_SAMPLES games, and walking down from pro a league that is not
better than the next kept league is named in that league's tier (masters/GM), as the milestone and supply bands do. Two tiers or
more, else no band.
"""

from __future__ import annotations

import datetime
import statistics
from collections import defaultdict
from pathlib import Path

import benchmark_bands as bb
import production_dump as pd
import production_research as pr

BANDS_FILE = bb.ROOT / "LarvaSecondsLostExtMod/src/hu/aleks/larvasecondslostextmod/larva-production-bands.properties"
REPORT_FILE = bb.ROOT / "benchmark-data/exports/production-bands.md"

# Dump metric -> (band key, higher is better, unit, windows per bucket). Provisional (S14, F-24; the maintainer confirms OQ-26).
# Units: "share" per mille of a 0..1 share, "loops" game loops, "distance" per mille of a capacity distance from the pro median.
RATED = [
    ("workerprod", "workerprod", True, "share", {"TVZ": ["EARLY", "MID"], "PVZ": ["EARLY", "MID"]}),
    ("p1uptime6", "workerprod", True, "share", {"TVZ": ["TO6MIN"], "PVZ": ["TO6MIN"]}),
    ("armyprod", "armyprod", True, "share", {"TVZ": ["EARLY", "MID", "LATE"], "PVZ": ["EARLY", "LATE"]}),
    ("armyuptime", "armyprod", True, "share", {"TVZ": ["GAME"], "PVZ": ["GAME"]}),
    ("reactor", "reactor", True, "share", {"TVZ": ["EARLY", "MID"]}),
    ("mulewait", "mulewait", False, "loops", {"TVZ": ["EARLY", "MID", "LATE"]}),
    ("chronowait", "chronowait", False, "loops", {"PVZ": ["EARLY", "MID", "LATE"]}),
    ("capacitydistpro", "capacitydist", False, "distance", {"TVZ": ["EARLY", "MID"], "PVZ": ["EARLY", "MID"]}),
    # Maintainer 2026-12-16: the third townhall time and the army supply at 8:00, one value per game, on a line of the phase table.
    ("third", "third", False, "loops", {"TVZ": ["GAME"], "PVZ": ["GAME"]}),
    ("army8", "army8", True, "supply", {"TVZ": ["GAME"], "PVZ": ["GAME"]}),
]
RACE_OF_BUCKET = {bucket: race for race, bucket in pd.BUCKETS.items()}
TARGET_KEY = "capacitytarget"


def band_value(value: float, unit: str) -> float:
    return value * 1000.0 if unit in ("share", "distance") else value


def text(value: float, unit: str) -> str:
    return "%d" % round(value) if unit in ("share", "distance") else "%.1f" % value


def choose_tiers(stats: dict, higher: bool) -> tuple:
    """stats: cohort -> (median, n). (kept [(cohort, median, n)] weakest first, dropped [(cohort, reason)], merged)."""
    kept, dropped, merged = [], [], defaultdict(list)
    for cohort, _ in reversed(bb.COHORTS):
        if cohort not in stats:
            continue
        median, count = stats[cohort]
        if count < bb.MIN_SAMPLES:
            dropped.append((cohort, "%d games (fewer than %d)" % (count, bb.MIN_SAMPLES)))
        elif kept and not bb.is_worse(median, kept[-1][1], higher):
            dropped.append((cohort, "not worse than %s, named in that tier" % bb.label(kept[-1][0])))
            merged[kept[-1][0]].append((cohort, median))
        else:
            kept.append((cohort, median, count))
    kept.reverse()
    return kept, dropped, dict(merged)


def labels_of(kept: list, merged: dict) -> list:
    return ["/".join([bb.label(c) for c, _ in reversed(merged.get(cohort, []))] + [bb.label(cohort)]) for cohort, _, _ in kept]


def compute(values: pr.Values) -> list:
    """[(key, metric, higher, unit, stats, kept, dropped, labels, starts)] in RATED order."""
    result = []
    for metric, prefix, higher, unit, windows in RATED:
        for bucket in ("TVZ", "PVZ"):
            race = RACE_OF_BUCKET[bucket]
            for window in windows.get(bucket, []):
                pairs = values.values.get((race, metric, window), [])
                by_cohort = defaultdict(list)
                for game, value in pairs:
                    by_cohort[game.league].append(band_value(value, unit))
                stats = {c: (statistics.median(v), len(v)) for c, v in by_cohort.items()}
                kept, dropped, merged = choose_tiers(stats, higher)
                starts = bb.tier_starts([m for _, m, _ in kept]) if len(kept) >= 2 else []
                result.append(("%s.%s.%s" % (prefix, bucket, window), metric, higher, unit, stats, kept, dropped,
                               labels_of(kept, merged), starts))
    return result


def targets(values: pr.Values) -> list:
    """(key, per mille) of the capacity targets: the pro median of the ratio per bucket and window."""
    lines = []
    for _, prefix, _, _, windows in RATED:
        if prefix != "capacitydist":
            continue
        for bucket in ("TVZ", "PVZ"):
            for window in windows.get(bucket, []):
                lines.append(("%s.%s.%s" % (TARGET_KEY, bucket, window), values.pro_median[(RACE_OF_BUCKET[bucket], "capacity", window)]))
    return lines


def write_properties(bands: list, target_lines: list, snapshot: dict, dump: Path, output: Path) -> None:
    lines = [
        "# Production bands of the Terran and Protoss tables (Epic 23). Written by benchmark-data/tools/production_bands.py; do not edit by hand.",
        "# Values: %s. Leagues: MMR-Ranges 1v1 season %s (start %s), by the player's region; pro: elite corpus. Games of 4:00 or more." % (
            bb.rel(dump), snapshot.get("season"), snapshot.get("seasonStart")),
        "# A tier starts halfway between its league median and the median of the league below; the weakest tier half a step below its own.",
        "# A label names the leagues of its tier (masters/GM: masters is not worse than GM). Only the rated set of S14 (F-24).",
        "# <metric>.<LarvaMatchupBucket>.<window>=<label>:<tier start>,... weakest tier first. Windows: EARLY, MID, LATE, TO6MIN, GAME.",
        "# workerprod, armyprod, reactor: busy share per mille, higher is better. mulewait, chronowait: mean energy wait in loops, lower",
        "# is better. capacitydist: distance of production capacity / income from capacitytarget (the pro median), per mille, lower is better.",
        "# third: loop the third townhall started, lower is better. army8: army supply at 8:00 (food used minus workers), higher is better.",
    ]
    for key, _, _, unit, _, _, _, labels, starts in bands:
        if starts:
            lines.append("%s=%s" % (key, ",".join("%s:%s" % (label, text(start, unit)) for label, start in zip(labels, starts))))
    for key, value in target_lines:
        lines.append("%s=%d" % (key, round(1000.0 * value)))
    output.write_text("\n".join(lines) + "\n", encoding="ascii")


def write_report(bands: list, target_lines: list, snapshot: dict, dump: Path, left_out: int, output: Path) -> None:
    out = ["# Production bands (T/P)", "",
           "Written by `benchmark-data/tools/production_bands.py bands` (`ant PRODUCTION_BANDS`) on %s. Do not edit by hand." %
           datetime.date.today().isoformat(), "",
           "- Values per player-game: `%s` (`LarvaProductionDumpCli --players-only`); %d games left out (shorter than 4:00, or an "
           "8-worker build). Leagues: MMR-Ranges 1v1 season %s; pro: the elite corpus." % (bb.rel(dump), left_out, snapshot.get("season")),
           "- Only the rated set of S14 (F-24, [tp-ranking-research.md](tp-ranking-research.md)), provisional until the maintainer "
           "confirms the picks. Band file: `%s`." % bb.rel(BANDS_FILE), "",
           "| Key | Dir | " + " | ".join(label for _, label in bb.COHORTS[1:]) + " | Tier starts |",
           "|---|---|" + "---:|" * (len(bb.COHORTS) - 1) + "---|"]
    for key, _, higher, unit, stats, _, dropped, labels, starts in bands:
        cells = []
        for cohort, _ in bb.COHORTS[1:]:
            if cohort not in stats:
                cells.append("–")
            else:
                cell = "%s (%d)" % (text(stats[cohort][0], unit), stats[cohort][1])
                cells.append(cell if stats[cohort][1] >= bb.MIN_SAMPLES else "*%s*" % cell)
        tiers = ", ".join("%s %s" % (label, text(start, unit)) for label, start in zip(labels, starts)) or "no band (fewer than two tiers)"
        out.append("| `%s` | %s | %s | %s |" % (key, "↑" if higher else "↓", " | ".join(cells), tiers))
    out += ["", "Capacity targets (the pro median of capacity / income): " +
            ", ".join("`%s` %d‰" % (key, round(1000.0 * value)) for key, value in target_lines) + ".", "",
            "Medians in italics: fewer than %d games, not a tier." % bb.MIN_SAMPLES]
    output.parent.mkdir(parents=True, exist_ok=True)
    output.write_text("\n".join(out) + "\n", encoding="utf-8")


def check_rule(values: pr.Values) -> list:
    """Rated entries that no longer pass S14's rule on this dump (a warning; the maintainer decides)."""
    found = pr.analyze(values, pr.ladder_mmr())
    failing = []
    for metric, prefix, _, _, windows in RATED:
        for bucket, bucket_windows in windows.items():
            for window in bucket_windows:
                cell = found.get((RACE_OF_BUCKET[bucket], metric, window))
                if not cell or not cell["rated"]:
                    failing.append("%s.%s.%s" % (prefix, bucket, window))
    return failing


def run(dump: Path, properties: Path, report: Path) -> int:
    games, left_out = pd.kept(pd.load(dump))
    values = pr.Values(games)
    snapshot = bb.load_snapshot()
    bands = compute(values)
    target_lines = targets(values)
    write_properties(bands, target_lines, snapshot, dump, properties)
    write_report(bands, target_lines, snapshot, dump, left_out, report)
    for key, _, _, unit, _, _, dropped, labels, starts in bands:
        tiers = " ".join("%s=%s" % (label, text(start, unit)) for label, start in zip(labels, starts))
        print("%-24s %s%s" % (key, tiers or "no band", "  (dropped: %s)" % ", ".join(bb.label(c) for c, _ in dropped) if dropped else ""))
    failing = check_rule(values)
    if failing:
        print("WARNING: no longer rated by S14's rule on this dump: %s" % ", ".join(failing))
    print("Wrote %s and %s" % (bb.rel(properties), bb.rel(report)))
    return 0
