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
- Epic 24 (S04): TVT and TVP (depots and drops) and PVT and PVP (pylons) from the same dump, the players of the TvT, TvP and PvP corpus.
  A key of these buckets is written only where the epic 23 rule holds: the pooled league shares improve from silver to pro with at
  most one step that does not, over three leagues or more, and the Spearman rho of the per-game share with the player's MMR is 0.30 or
  more (ladder player-games of the TvT, TvP and PvP manifest with at least one block-ending provider).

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
import corpus_weights as cw  # noqa: E402  (Epic 27: the corpus index, weights and weighted medians)
import production_band_writer as pbw  # noqa: E402  (Epic 24: the MMR of the new buckets' ladder players)
import production_research as pr  # noqa: E402  (Epic 24: the rule of epic 23)

ROOT = bb.ROOT
BANDS_FILE = ROOT / "LarvaSecondsLostExtMod/src/io/github/minetonight/larvasecondslostextmod/larva-supply-bands.properties"
REPORT_FILE = ROOT / "benchmark-data/exports/supply-bands.md"
METRIC = "PREVENTIVE_OVERLORDS"
# Epic 23: the metric of the T/P buckets (LarvaSupplyBenchmarkRatingFormatter.DEPOTS_METRIC, PYLONS_METRIC).
METRICS = {"TVZ": "PREVENTIVE_DEPOTS", "PVZ": "PREVENTIVE_PYLONS", "TVT": "PREVENTIVE_DEPOTS", "TVP": "PREVENTIVE_DEPOTS",
           "PVT": "PREVENTIVE_PYLONS", "PVP": "PREVENTIVE_PYLONS"}
PROVIDERS = {"TVZ": "depots and drops", "PVZ": "pylons", "TVT": "depots and drops", "TVP": "depots and drops", "PVT": "pylons", "PVP": "pylons"}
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


def collect(rows: list, weights: dict = None) -> dict:
    """(bucket, cohort) -> {games, rated, preventive, overlords, blocks, blocked seconds per game}; Epic 27: also the weighted sums
    wPreventive and wOverlords and the weights of the rated games (weights None: 1 each)."""
    acc = defaultdict(lambda: {"games": 0, "rated": 0, "preventive": 0, "overlords": 0, "blocks": [], "blocked": [],
                               "wPreventive": 0.0, "wOverlords": 0.0, "ratedWeights": []})
    for row in rows:
        weight = 1.0 if weights is None else weights[(cw.stem(row["file"]), row["player"])]
        for bucket in buckets_of(row):
            cell = acc[(bucket, row["cohort"])]
            cell["games"] += 1
            cell["blocks"].append(row["blocks"])
            cell["blocked"].append(row["blockedLoops"] * 625 / 14 / 1000.0)  # game clock seconds, as milestone_bands.game_clock
            if row["blockEndingProviders"] > 0:
                cell["rated"] += 1
                cell["preventive"] += row["preventiveProviders"]
                cell["overlords"] += row["blockEndingProviders"]
                cell["wPreventive"] += weight * row["preventiveProviders"]
                cell["wOverlords"] += weight * row["blockEndingProviders"]
                cell["ratedWeights"].append(weight)
    return acc


def new_bucket_pairs(rows: list) -> dict:
    """Epic 24: new bucket -> [(player-game, preventive share)] over the games with at least one block-ending provider."""
    pairs = defaultdict(list)
    for row in rows:
        if row["blockEndingProviders"] <= 0:
            continue
        for bucket in buckets_of(row):
            if bucket in mb.NEW_BUCKETS:
                pairs[bucket].append((mb.PlayerGame(row["file"], row["player"], row["cohort"], row["role"]),
                                      row["preventiveProviders"] / float(row["blockEndingProviders"])))
    return pairs


def rule_of(stats: dict, pairs: list, mmr: dict) -> tuple:
    """The epic 23 rule on a new bucket (Epic 24): (passes, steps not improving, leagues compared, rho, ladder games with an MMR).
    The steps on the pooled league shares, the tool's own values (per-game medians tie between leagues), rho on the per-game shares."""
    shares = [stats[cohort][0] for cohort in pr.COHORTS if cohort in stats and stats[cohort][1] >= bb.MIN_SAMPLES]
    bad = sum(1 for a, b in zip(shares, shares[1:]) if not b > a)
    xs, ys = [], []
    for game, value in pairs:
        if game.role == "ladder" and (game.file, game.player) in mmr:
            xs.append(value)
            ys.append(mmr[(game.file, game.player)])
    rho = pr.spearman(xs, ys) if len(xs) >= bb.MIN_SAMPLES else None
    return pr.is_rated(bad, len(shares), rho, True), bad, len(shares), rho, len(xs)


def is_written(band: dict) -> bool:
    """A band of two tiers or more is written; in a new bucket only when it passes the rule (Epic 24)."""
    return bool(band["starts"]) and (band["rule"] is None or band["rule"][0])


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


def compute_bands(acc: dict, pairs: dict = None, mmr: dict = None) -> dict:
    result = {}
    pairs = pairs or {}
    mmr = mmr or {}
    for bucket in mb.BUCKETS:
        # Epic 27: the weighted pooled share, and the effective size of the rated games against MIN_SAMPLES
        stats = {cohort: (acc[(bucket, cohort)]["wPreventive"] / acc[(bucket, cohort)]["wOverlords"],
                          cw.effective_size(acc[(bucket, cohort)]["ratedWeights"]))
                 for cohort, _ in bb.COHORTS if acc.get((bucket, cohort)) and acc[(bucket, cohort)]["wOverlords"] > 0}
        kept, dropped, merged = choose_tiers(stats)
        starts = bb.tier_starts([share for _, share, _ in kept]) if len(kept) >= 2 else []
        result[bucket] = {"stats": stats, "kept": kept, "dropped": dropped, "labels": mb.tier_labels(kept, merged),
                          "starts": [int(round(1000 * start)) for start in starts],
                          "rule": rule_of(stats, pairs.get(bucket, []), mmr) if bucket in mb.NEW_BUCKETS else None}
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
        lines.append("# Epic 24: TVT and TVP (depots and drops), PVT and PVP (pylons), from the TvT, TvP and PvP players of the same list; a key")
        lines.append("# only where the league shares improve from silver to pro with at most one step that does not and rho with MMR is 0.30 or more.")
    for bucket in mb.BUCKETS:
        band = bands[bucket]
        if is_written(band):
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
        if band["rule"] is not None:
            line += " (rule: %s%s)" % (pbw.rule_text(band["rule"]), "" if is_written(band) else "; not written")
        if band["dropped"]:
            line += ". Dropped: " + "; ".join("%s, %s" % (bb.label(cohort), reason) for cohort, reason in band["dropped"])
        out += ["", line + ".", ""]
    output.parent.mkdir(parents=True, exist_ok=True)
    output.write_text("\n".join(out) + "\n", encoding="utf-8")


def write_bands(dump_csv: Path, properties: Path, report: Path, tp_blocks: Path = None) -> int:
    snapshot = bb.load_snapshot()
    weights = cw.tool_weights(bb.ZERG)  # Epic 27: stops when a cell fails (OQ-11)
    if tp_blocks is not None:
        weights.update(cw.tool_weights(mb.TP_RACES))
    rows = [row for row in read_players(dump_csv) + (read_players(tp_blocks) if tp_blocks is not None else [])
            if (cw.stem(row["file"]), row["player"]) in weights]
    acc = collect(rows, weights)
    bands = compute_bands(acc, new_bucket_pairs(rows), pbw.matchup_mmr())
    write_properties(bands, snapshot, dump_csv, properties, tp_blocks)
    write_report(bands, acc, snapshot, dump_csv, report)
    for bucket in mb.BUCKETS:
        band = bands[bucket]
        tiers = " ".join("%s=%.1f%%" % (label, start / 10.0) for label, start in zip(band["labels"], band["starts"]))
        rule = "" if band["rule"] is None else "  [rule: %s%s]" % (pbw.rule_text(band["rule"]), "" if is_written(band) else ", NOT WRITTEN")
        print("%-4s %s%s%s" % (bucket, tiers or "not rated",
                               "  (dropped: %s)" % ", ".join(bb.label(c) for c, _ in band["dropped"]) if band["dropped"] else "", rule))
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
        return cw.run_checked(lambda: mb.write_list(args.output))
    return cw.run_checked(lambda: write_bands(args.dump_csv, args.properties, args.report, args.tp_blocks))


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
