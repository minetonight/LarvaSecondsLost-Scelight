"""Writes the production bands of the T/P phase and milestones tables (Epic 23, S19): larva-production-bands.properties and
benchmark-data/exports/production-bands.md, from the production dump. Called by `production_bands.py bands`.

Only the rated set of S14 (F-24) gets bands. It is provisional until the maintainer confirms the picks (OQ-26); RATED below is the
one place to change it. Per metric, bucket and window: league medians over the player-games, a tier starts halfway between
medians (the weakest half a step below its own), a league needs MIN_SAMPLES games, and walking down from pro a league that is not
better than the next kept league is named in that league's tier (masters/GM), as the milestone and supply bands do. Two tiers or
more, else no band.

Epic 24 (E24-S04): the TvT, TvP, PvT and PvP buckets take the windows of their race's XvZ bucket (WINDOWS_FROM); there a key is
written only when it passes S14's rule (OQ-17: medians improve with at most one step that does not, |rho| with MMR >= 0.30 over the
bucket's own ladder player-games). Values, medians and capacity targets are per bucket, so the TvZ and PvZ keys stay as they were.
"""

from __future__ import annotations

import datetime
import json
import os
import statistics
from collections import defaultdict
from pathlib import Path

import benchmark_bands as bb
import production_dump as pd
import production_research as pr

BANDS_FILE = bb.ROOT / "LarvaSecondsLostExtMod/src/io/github/minetonight/larvasecondslostextmod/larva-production-bands.properties"
REPORT_FILE = bb.ROOT / "benchmark-data/exports/production-bands.md"

# Dump metric -> (band key, higher is better, unit, windows per bucket). Provisional (S14, F-24; the maintainer confirms OQ-26).
# Units: "share" per mille of a 0..1 share, "loops" game loops, "distance" per mille of a capacity distance from the pro median.
RATED = [
    ("workerprod", "workerprod", True, "share", {"TVZ": ["EARLY", "MID"], "PVZ": ["EARLY", "MID"]}),
    ("p1uptime6", "workerprod", True, "share", {"TVZ": ["TO6MIN"], "PVZ": ["TO6MIN"]}),
    # Maintainer 2026-12-19: the Terran tables show the army production gap instead of army production, which it repeats and ranks better.
    ("armyprod", "armyprod", True, "share", {"PVZ": ["EARLY", "LATE"]}),
    ("armyuptime", "armyprod", True, "share", {"PVZ": ["GAME"]}),
    ("armygap", "armygap", False, "loops", {"TVZ": ["EARLY", "MID", "LATE"]}),
    ("armygapgame", "armygap", False, "loops", {"TVZ": ["GAME"]}),
    ("reactor", "reactor", True, "share", {"TVZ": ["EARLY", "MID"]}),
    ("mulewait", "mulewait", False, "loops", {"TVZ": ["EARLY", "MID", "LATE"]}),
    ("chronowait", "chronowait", False, "loops", {"PVZ": ["EARLY", "MID", "LATE"]}),
    ("capacitydistpro", "capacitydist", False, "distance", {"TVZ": ["EARLY", "MID"], "PVZ": ["EARLY", "MID"]}),
    # Maintainer 2026-12-16: the third townhall time and the army supply at 8:00, one value per game, on a line of the phase table.
    ("third", "third", False, "loops", {"TVZ": ["GAME"], "PVZ": ["GAME"]}),
    ("army8", "army8", True, "supply", {"TVZ": ["GAME"], "PVZ": ["GAME"]}),
]
# Epic 24: the buckets in band-file order, the race of each, and the XvZ bucket whose windows a new bucket takes.
BUCKETS = ["TVZ", "PVZ", "TVT", "TVP", "PVT", "PVP"]
RACE_OF_BUCKET = {"TVZ": "TERRAN", "PVZ": "PROTOSS", "TVT": "TERRAN", "TVP": "TERRAN", "PVT": "PROTOSS", "PVP": "PROTOSS"}
WINDOWS_FROM = {"TVT": "TVZ", "TVP": "TVZ", "PVT": "PVZ", "PVP": "PVZ"}
MATCHUP_MANIFEST = bb.ROOT / "benchmark-data/manifests/replay-corpus-tp-matchups.json"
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


def windows_of(windows: dict, bucket: str) -> list:
    """The rated windows of a bucket: its own (TvZ, PvZ), else those of its race's XvZ bucket (Epic 24)."""
    return windows.get(bucket, windows.get(WINDOWS_FROM[bucket], []) if bucket in WINDOWS_FROM else [])


def matchup_mmr() -> dict:
    """(replay file name, player) -> MMR of the ladder players of the TvT, TvP and PvP corpus (names as the dump writes them)."""
    mmr = {}
    if not MATCHUP_MANIFEST.exists():
        return mmr
    for entry in json.loads(MATCHUP_MANIFEST.read_text(encoding="utf-8"))["acceptedReplayList"]:
        if entry.get("role") != "ladder":
            continue
        for player in entry["players"]:
            if player.get("mmr") is not None:
                mmr[(os.path.basename(entry["filePath"]), player["name"].replace(",", " "))] = int(player["mmr"])
    return mmr


def rule_of(pairs: list, higher: bool, mmr: dict) -> tuple:
    """S14's rule on a new bucket's player-games: (passes, steps not improving, leagues compared, rho, ladder games with an MMR)."""
    bad, leagues = pr.steps_not_improving(pr.league_stats(pairs), higher)
    xs, ys = [], []
    for game, value in pairs:
        if game.role == "ladder" and (game.file, game.player) in mmr:
            xs.append(value)
            ys.append(mmr[(game.file, game.player)])
    rho = pr.spearman(xs, ys) if len(xs) >= bb.MIN_SAMPLES else None
    return pr.is_rated(bad, leagues, rho, higher), bad, leagues, rho, len(xs)


def is_written(band: tuple) -> bool:
    """A band is written when it has two tiers or more and, in a new bucket, passes the rule."""
    starts, rule = band[8], band[9]
    return bool(starts) and (rule is None or rule[0])


def compute(values_by_bucket: dict, mmr: dict, weights: dict = None) -> list:
    """[(key, metric, higher, unit, stats, kept, dropped, labels, starts, rule)] in RATED order, buckets in BUCKETS order; rule is
    None for the TvZ and PvZ keys (S14 picked them), else rule_of's result."""
    result = []
    for metric, prefix, higher, unit, windows in RATED:
        for bucket in BUCKETS:
            values = values_by_bucket.get(bucket)
            if values is None:
                continue
            race = RACE_OF_BUCKET[bucket]
            for window in windows_of(windows, bucket):
                pairs = values.values.get((race, metric, window), [])
                by_cohort = defaultdict(list)
                for game, value in pairs:
                    weight = 1.0 if weights is None else weights[(Path(game.file).name.split(".")[0], game.player)]
                    by_cohort[game.league].append((band_value(value, unit), weight))
                stats = {c: bb.weighted_stats(v) for c, v in by_cohort.items()}  # Epic 27: weighted median, effective size
                kept, dropped, merged = choose_tiers(stats, higher)
                starts = bb.tier_starts([m for _, m, _ in kept]) if len(kept) >= 2 else []
                rule = None if bucket in pd.XVZ_BUCKETS else rule_of(pairs, higher, mmr)
                result.append(("%s.%s.%s" % (prefix, bucket, window), metric, higher, unit, stats, kept, dropped,
                               labels_of(kept, merged), starts, rule))
    return result


def targets(values_by_bucket: dict, bands: list) -> list:
    """(key, per mille) of the capacity targets: the pro median of the ratio per bucket and window; in a new bucket only where its
    capacity band is written (the module needs the target of every capacity band)."""
    written = {band[0] for band in bands if is_written(band)}
    lines = []
    for _, prefix, _, _, windows in RATED:
        if prefix != "capacitydist":
            continue
        for bucket in BUCKETS:
            values = values_by_bucket.get(bucket)
            for window in windows_of(windows, bucket):
                if values is None or ( bucket not in pd.XVZ_BUCKETS and "%s.%s.%s" % (prefix, bucket, window) not in written ):
                    continue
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
        "# is better. armygap (Terran): mean idle stretch of the non-townhall slots, each capped at 30 s, in loops, lower is better.",
        "# capacitydist: distance of production capacity / income from capacitytarget (the pro median), per mille, lower is better.",
        "# third: loop the third townhall started, lower is better. army8: army supply at 8:00 (food used minus workers), higher is better.",
        "# Epic 24: TVT, TVP, PVT, PVP take the windows of their race's XvZ bucket; a key is written only when it passes S14's rule there.",
    ]
    for band in bands:
        if is_written(band):
            key, unit, labels, starts = band[0], band[3], band[7], band[8]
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
           "confirms the picks. Band file: `%s`." % bb.rel(BANDS_FILE),
           "- Epic 24: TvT, TvP, PvT and PvP take the windows of their race's XvZ bucket; a key is written only when it passes S14's "
           "rule on the bucket's own games (*Rule*: steps that do not improve / leagues compared, rho with MMR over the ladder games).", "",
           "| Key | Dir | " + " | ".join(label for _, label in bb.COHORTS[1:]) + " | Rule | Tier starts |",
           "|---|---|" + "---:|" * (len(bb.COHORTS) - 1) + "---|---|"]
    for band in bands:
        key, higher, unit, stats, labels, starts, rule = band[0], band[2], band[3], band[4], band[7], band[8], band[9]
        cells = []
        for cohort, _ in bb.COHORTS[1:]:
            if cohort not in stats:
                cells.append("–")
            else:
                cell = "%s (%d)" % (text(stats[cohort][0], unit), stats[cohort][1])
                cells.append(cell if stats[cohort][1] >= bb.MIN_SAMPLES else "*%s*" % cell)
        tiers = ", ".join("%s %s" % (label, text(start, unit)) for label, start in zip(labels, starts)) or "no band (fewer than two tiers)"
        if not is_written(band) and starts:
            tiers = "not written (fails the rule): " + tiers
        out.append("| `%s` | %s | %s | %s | %s |" % (key, "↑" if higher else "↓", " | ".join(cells), rule_text(rule), tiers))
    out += ["", "Capacity targets (the pro median of capacity / income): " +
            ", ".join("`%s` %d‰" % (key, round(1000.0 * value)) for key, value in target_lines) + ".", "",
            "Medians in italics: fewer than %d games, not a tier." % bb.MIN_SAMPLES]
    output.parent.mkdir(parents=True, exist_ok=True)
    output.write_text("\n".join(out) + "\n", encoding="utf-8")


def rule_text(rule) -> str:
    """The rule column: `–` for the XvZ keys (picked by S14), else `pass` / `fail` with the steps, leagues and rho."""
    if rule is None:
        return "–"
    passes, bad, leagues, rho, n = rule
    return "%s %d/%d, rho %s (%d)" % ("pass" if passes else "fail", bad, max(leagues - 1, 0), "–" if rho is None else "%+.2f" % rho, n)


def check_rule(values_by_bucket: dict) -> list:
    """Rated TvZ and PvZ entries that no longer pass S14's rule on this dump (a warning; the maintainer decides)."""
    mmr = pr.ladder_mmr()
    failing = []
    for bucket in pd.XVZ_BUCKETS:
        found = pr.analyze(values_by_bucket[bucket], mmr)
        for metric, prefix, _, _, windows in RATED:
            for window in windows.get(bucket, []):
                cell = found.get((RACE_OF_BUCKET[bucket], metric, window))
                if not cell or not cell["rated"]:
                    failing.append("%s.%s.%s" % (prefix, bucket, window))
    return failing


def values_per_bucket(games: list) -> dict:
    """Bucket -> the metric values of its player-games (the TvZ and PvZ buckets always, the others when they have games)."""
    by_bucket = defaultdict(list)
    for game in games:
        by_bucket[pd.bucket_of(game)].append(game)
    return {bucket: pr.Values(by_bucket[bucket]) for bucket in BUCKETS if bucket in pd.XVZ_BUCKETS or by_bucket.get(bucket)}


def run(dump: Path, properties: Path, report: Path) -> int:
    import corpus_weights as cw
    weights = cw.tool_weights(("Terran", "Protoss"))  # Epic 27: warns about failing cells (OQ-11)
    games, left_out = pd.kept(pd.load(dump))
    counted = [game for game in games if (cw.stem(game.file), game.player) in weights]
    left_out += len(games) - len(counted)
    values_by_bucket = values_per_bucket(counted)
    snapshot = bb.load_snapshot()
    bands = compute(values_by_bucket, matchup_mmr(), weights)
    target_lines = targets(values_by_bucket, bands)
    write_properties(bands, target_lines, snapshot, dump, properties)
    write_report(bands, target_lines, snapshot, dump, left_out, report)
    for band in bands:
        key, unit, dropped, labels, starts, rule = band[0], band[3], band[6], band[7], band[8], band[9]
        tiers = " ".join("%s=%s" % (label, text(start, unit)) for label, start in zip(labels, starts))
        print("%-24s %s%s%s" % (key, tiers or "no band", "  (dropped: %s)" % ", ".join(bb.label(c) for c, _ in dropped) if dropped else "",
                                "" if rule is None else "  [rule: %s%s]" % (rule_text(rule), "" if is_written(band) else ", NOT WRITTEN")))
    failing = check_rule(values_by_bucket)
    if failing:
        print("WARNING: no longer rated by S14's rule on this dump: %s" % ", ".join(failing))
    print("Wrote %s and %s" % (bb.rel(properties), bb.rel(report)))
    return 0
