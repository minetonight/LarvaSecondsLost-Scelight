#!/usr/bin/env python3
"""Supply bands for the Supply Management rank (Epic 21, section 3.7): per league the pooled share of block-ending overlords whose
egg started before the block (preventive), tier starts halfway between league shares, per matchup bucket. Higher is better.

Same leagues and corpus as milestone_bands.py (league per replay from the Zerg player's MMR and MMR-Ranges, pro = elite corpus;
the ZVZ bucket also has the second Zerg of each ladder ZvZ, in the league of their own MMR). The differences:

- The value is pooled, not a median of games: sum of preventive overlords over sum of block-ending overlords of the league's games.
  A game has only a few block-ending overlords (0, 1/3, 1/2, ...), so per-game medians tie between leagues; pooled shares do not
  (epic F-11). A league needs MIN_SAMPLES games with at least one block-ending overlord.
- Walking down from pro, a league whose share is not lower than the next kept league above it is dropped from the tiers and named in
  that tier (masters/GM), as the milestone bands do. Fewer than two tiers: not rated (n/a).
- Values in the band file are per mille (650 = 65.0%).
- Epic 23 (S19): TVZ and PVZ from a second dump (`--tp-blocks`, LarvaSupplyBlockDumpCli --with-terran-protoss over
  benchmark-data/tmp/tp-replays.tsv): block-ending supply depots and supply drops (PREVENTIVE_DEPOTS.TVZ), pylons
  (PREVENTIVE_PYLONS.PVZ), judged by the same rule; games of 4:00 or more (S14, F-24).

Commands (from the repository root; `ant SUPPLY_BANDS` in LarvaSecondsLostExtMod runs all three):

    python3 benchmark-data/tools/supply_bands.py list --output benchmark-data/tmp/milestone-replays.tsv
    java ... LarvaSupplyBlockDumpCli --list benchmark-data/tmp/milestone-replays.tsv > benchmark-data/exports/supply-blocks.csv
    python3 benchmark-data/tools/supply_bands.py bands benchmark-data/exports/supply-blocks.csv \
        --tp-blocks benchmark-data/exports/supply-blocks-tp.csv
"""

from __future__ import annotations

import argparse
import datetime
import statistics
import sys
from collections import defaultdict
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import benchmark_bands as bb  # noqa: E402  (league code and rules are shared)
import milestone_bands as mb  # noqa: E402  (the same player list)

ROOT = bb.ROOT
BANDS_FILE = ROOT / "LarvaSecondsLostExtMod/src/hu/aleks/larvasecondslostextmod/larva-supply-bands.properties"
REPORT_FILE = ROOT / "benchmark-data/exports/supply-bands.md"
METRIC = "PREVENTIVE_OVERLORDS"
# Epic 23: the metric of the T/P buckets (LarvaSupplyBenchmarkRatingFormatter.DEPOTS_METRIC, PYLONS_METRIC).
METRICS = {"TVZ": "PREVENTIVE_DEPOTS", "PVZ": "PREVENTIVE_PYLONS"}
PROVIDERS = {"TVZ": "depots and drops", "PVZ": "pylons"}
# Columns of the player lines of LarvaSupplyBlockDumpCli (its #player header).
PLAYER_COLUMNS = ["kind", "file", "cohort", "matchup", "role", "player", "replayLoops", "lastLiveLoop", "ledgerMismatches", "blocks",
                  "blockedLoops", "openingLoops", "maxedLoops", "preventiveProviders", "blockEndingProviders", "zones", "startsPinned"]


def read_players(dump_csv: Path) -> list:
    rows = []
    with dump_csv.open(encoding="utf-8") as handle:
        for line in handle:
            if line.startswith("#player"):
                if line.strip().lstrip("#").split(",")[1:] != PLAYER_COLUMNS[1:]:
                    raise SystemExit("%s: player header %s is not the one of LarvaSupplyBlockDumpCli" % (bb.rel(dump_csv), line.strip()))
            if not line.startswith("player,"):
                continue
            row = dict(zip(PLAYER_COLUMNS, line.rstrip("\n").split(",")))
            for key in PLAYER_COLUMNS[6:]:
                row[key] = int(row[key])
            rows.append(row)
    return rows


def buckets_of(row: dict) -> list:
    bucket = mb.MATCHUP_BUCKETS.get(row["matchup"])
    if row["matchup"] in mb.TP_BUCKETS and row["role"] in mb.TP_ROLES:
        return [mb.TP_BUCKETS[row["matchup"]]] if row["lastLiveLoop"] >= mb.TP_MIN_LOOPS else []
    if row["role"] == mb.PRIMARY:
        return ["ALL"] + ([bucket] if bucket else [])
    if row["role"] == mb.OPPONENT and bucket == "ZVZ":
        return ["ZVZ"]
    raise SystemExit("unexpected role %r for matchup %r" % (row["role"], row["matchup"]))


def collect(rows: list) -> dict:
    """(bucket, cohort) -> {games, rated, preventive, overlords, blocks, blocked seconds per game}."""
    acc = defaultdict(lambda: {"games": 0, "rated": 0, "preventive": 0, "overlords": 0, "blocks": [], "blocked": []})
    for row in rows:
        for bucket in buckets_of(row):
            cell = acc[(bucket, row["cohort"])]
            cell["games"] += 1
            cell["blocks"].append(row["blocks"])
            cell["blocked"].append(row["blockedLoops"] * 625 / 14 / 1000.0)  # game clock seconds, as milestone_bands.game_clock
            if row["blockEndingProviders"] > 0:
                cell["rated"] += 1
                cell["preventive"] += row["preventiveProviders"]
                cell["overlords"] += row["blockEndingProviders"]
    return acc


def choose_tiers(stats: dict) -> tuple:
    """stats: cohort -> (share, rated games). Returns (kept [(cohort, share, n)] weakest first, dropped [(cohort, reason)], merged)."""
    kept, dropped, merged = [], [], defaultdict(list)
    for cohort, _ in reversed(bb.COHORTS):
        if cohort not in stats:
            continue
        share, count = stats[cohort]
        if count < bb.MIN_SAMPLES:
            dropped.append((cohort, "%d games with a block-ending overlord (fewer than %d)" % (count, bb.MIN_SAMPLES)))
        elif kept and share >= kept[-1][1]:
            dropped.append((cohort, "its share %.1f%% is not lower than %s %.1f%%, named in that tier" % (
                100 * share, bb.label(kept[-1][0]), 100 * kept[-1][1])))
            merged[kept[-1][0]].append((cohort, share))
        else:
            kept.append((cohort, share, count))
    kept.reverse()
    return kept, dropped, dict(merged)


def compute_bands(acc: dict) -> dict:
    result = {}
    for bucket in mb.BUCKETS:
        stats = {cohort: (acc[(bucket, cohort)]["preventive"] / float(acc[(bucket, cohort)]["overlords"]), acc[(bucket, cohort)]["rated"])
                 for cohort, _ in bb.COHORTS if acc.get((bucket, cohort)) and acc[(bucket, cohort)]["overlords"]}
        kept, dropped, merged = choose_tiers(stats)
        starts = bb.tier_starts([share for _, share, _ in kept]) if len(kept) >= 2 else []
        result[bucket] = {"stats": stats, "kept": kept, "dropped": dropped, "labels": mb.tier_labels(kept, merged),
                          "starts": [int(round(1000 * start)) for start in starts]}
    return result


def write_properties(bands: dict, snapshot: dict, dump_csv: Path, output: Path, tp_blocks: Path = None) -> None:
    lines = [
        "# Supply bands of the Supply Management rank. Written by benchmark-data/tools/supply_bands.py; do not edit by hand.",
        "# Players: %s. Leagues: MMR-Ranges 1v1 season %s (start %s), by the player's region; pro: elite corpus." % (
            bb.rel(dump_csv), snapshot.get("season"), snapshot.get("seasonStart")),
        "# Value: pooled share of block-ending overlords whose egg started before the block, per mille. ZVZ also counts the second Zerg.",
        "# A tier starts halfway between its league share and the share of the league below; the weakest tier half a step below its own.",
        "# A label names the leagues of its tier (masters/GM: masters is not lower than GM).",
        "# %s.<LarvaMatchupBucket>=<label>:<tier start per mille>,... weakest tier first; higher is better." % METRIC,
    ]
    if tp_blocks is not None:
        lines.append("# Epic 23: %s.TVZ (depots and supply drops) and %s.PVZ (pylons) from %s, games of 4:00 or more." % (
            METRICS["TVZ"], METRICS["PVZ"], bb.rel(tp_blocks)))
    for bucket in mb.BUCKETS:
        band = bands[bucket]
        if band["starts"]:
            lines.append("%s.%s=%s" % (METRICS.get(bucket, METRIC), bucket, ",".join("%s:%d" % (label, start) for label, start in zip(band["labels"], band["starts"]))))
    output.write_text("\n".join(lines) + "\n", encoding="ascii")


def write_report(bands: dict, acc: dict, snapshot: dict, dump_csv: Path, output: Path) -> None:
    out = ["# Supply bands", "",
           "Written by `benchmark-data/tools/supply_bands.py` (`ant SUPPLY_BANDS`) on %s. Do not edit by hand." % datetime.date.today().isoformat(),
           "",
           "- Players: [%s](%s), one `player` line per player-game of `LarvaSupplyBlockDumpCli`." % (
               Path(bb.rel(dump_csv)).name, Path(bb.rel(dump_csv)).name),
           "- Leagues: [MMR-Ranges](%s) 1v1, season %s (start %s), as the larva and milestone bands. Pro: the elite corpus." % (
               snapshot["source"], snapshot.get("season"), snapshot.get("seasonStart")),
           "- Value: the pooled share of block-ending overlords (born inside a supply block or the opening block) whose egg started "
           "before the block. A league needs %d games with at least one such overlord; walking down from pro, a league whose share is "
           "not lower than the next kept league is named in that league's tier. Higher is better." % bb.MIN_SAMPLES,
           "- Band file used by the module: `%s`." % bb.rel(BANDS_FILE), ""]
    for bucket in mb.BUCKETS:
        out += ["## %s" % mb.BUCKET_LABELS[bucket], "",
                "| league | games | games rated | preventive %s | blocks / game | blocked / game (median) |" % PROVIDERS.get(bucket, "overlords"),
                "|---|---:|---:|---:|---:|---:|"]
        for cohort, short in bb.COHORTS:
            cell = acc.get((bucket, cohort))
            if not cell or not cell["games"]:
                continue
            share = "%.1f%% (%d/%d)" % (100.0 * cell["preventive"] / cell["overlords"], cell["preventive"], cell["overlords"]) if cell["overlords"] else "-"
            out.append("| %s | %d | %d | %s | %.1f | %.0f s |" % (short, cell["games"], cell["rated"], share,
                                                               sum(cell["blocks"]) / float(cell["games"]), statistics.median(cell["blocked"])))
        band = bands[bucket]
        tiers = ", ".join("%s %.1f%%" % (label, start / 10.0) for label, start in zip(band["labels"], band["starts"]))
        line = "Tier starts: %s" % (tiers if tiers else "not rated (fewer than two tiers)")
        if band["dropped"]:
            line += ". Dropped: " + "; ".join("%s, %s" % (bb.label(cohort), reason) for cohort, reason in band["dropped"])
        out += ["", line + ".", ""]
    output.parent.mkdir(parents=True, exist_ok=True)
    output.write_text("\n".join(out) + "\n", encoding="utf-8")


def write_bands(dump_csv: Path, properties: Path, report: Path, tp_blocks: Path = None) -> int:
    snapshot = bb.load_snapshot()
    acc = collect(read_players(dump_csv) + (read_players(tp_blocks) if tp_blocks is not None else []))
    bands = compute_bands(acc)
    write_properties(bands, snapshot, dump_csv, properties, tp_blocks)
    write_report(bands, acc, snapshot, dump_csv, report)
    for bucket in mb.BUCKETS:
        band = bands[bucket]
        tiers = " ".join("%s=%.1f%%" % (label, start / 10.0) for label, start in zip(band["labels"], band["starts"]))
        print("%-4s %s%s" % (bucket, tiers or "not rated",
                             "  (dropped: %s)" % ", ".join(bb.label(c) for c, _ in band["dropped"]) if band["dropped"] else ""))
    print("Wrote %s and %s" % (bb.rel(properties), bb.rel(report)))
    return 0


def main(argv: list) -> int:
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    sub = parser.add_subparsers(dest="command", required=True)
    listing = sub.add_parser("list", help="write the player list (the one of milestone_bands.py, with the ZvZ opponents)")
    listing.add_argument("--output", type=Path, required=True)
    bands = sub.add_parser("bands", help="pooled league shares and tier starts from the LarvaSupplyBlockDumpCli output")
    bands.add_argument("dump_csv", type=Path)
    bands.add_argument("--properties", type=Path, default=BANDS_FILE)
    bands.add_argument("--report", type=Path, default=REPORT_FILE)
    bands.add_argument("--tp-blocks", type=Path, default=None, help="LarvaSupplyBlockDumpCli --with-terran-protoss output of the T/P list")
    args = parser.parse_args(argv)
    if args.command == "list":
        return mb.write_list(args.output)
    return write_bands(args.dump_csv, args.properties, args.report, args.tp_blocks)


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
