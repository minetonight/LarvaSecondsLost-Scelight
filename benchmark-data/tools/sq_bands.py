#!/usr/bin/env python3
"""SQ bands of the resource lanes (Epic 24, S09): league medians of the spending quotient per kind and matchup, tier starts halfway
between medians, and a key only where the epic 23 rule holds (OQ-17 there).

Inputs: `LarvaSqDumpCli --list` over the milestone list (the primary Zerg players and the second Zerg of a ladder ZvZ) and over the
T/P list (`production_bands.py list`: Terran and Protoss players of every matchup). Per player-game the dump gives the total, minerals
and gas SQ (Scelight's formula over the PlayerStats samples before the player's last command) and the bucket of the matchup; the
league comes from the list. Games shorter than 4:00 are left out: the module ranks no shorter game
(LarvaSqBenchmarkRatingFormatter.RANKED_FROM_LOOP).

Per key (sq, sqminerals, sqgas x ZVP ... PVP):
- league medians over the player-games; a league needs MIN_SAMPLES of them;
- the rule: the medians improve from silver to pro with at most one step that does not improve, and the Spearman rho of the SQ with
  the player's MMR is at least 0.30 over the ladder player-games with an MMR in the manifests; a key that fails is not written;
- the tiers as the production bands: walking down from pro, a league that is not below the next kept league is named in that tier.

    python3 benchmark-data/tools/sq_bands.py bands benchmark-data/exports/sq-dump.csv --tp benchmark-data/exports/sq-dump-tp.csv

`ant SQ_BANDS` (LarvaSecondsLostExtMod) writes the two lists, runs the two dumps and this tool.
"""

from __future__ import annotations

import argparse
import datetime
import os
import statistics
import sys
from collections import defaultdict, namedtuple
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import benchmark_bands as bb  # noqa: E402  (leagues, MIN_SAMPLES, tier starts)
import production_band_writer as pbw  # noqa: E402  (the tier choice and the MMR of the TvT, TvP and PvP corpus)
import production_research as pr  # noqa: E402  (the rule of epic 23)

ROOT = bb.ROOT
BANDS_FILE = ROOT / "LarvaSecondsLostExtMod/src/io/github/minetonight/larvasecondslostextmod/larva-sq-bands.properties"
REPORT_FILE = ROOT / "benchmark-data/exports/sq-bands.md"
# Band key prefix (LarvaSqBenchmarkRatingFormatter.keyPrefix), dump column, label.
KINDS = [("sq", "sqTotal", "Resources"), ("sqminerals", "sqMinerals", "Minerals"), ("sqgas", "sqGas", "Gas")]
BUCKETS = ["ZVP", "ZVT", "ZVZ", "TVZ", "TVP", "TVT", "PVZ", "PVT", "PVP"]
LABELS = {"ZVP": "ZvP", "ZVT": "ZvT", "ZVZ": "ZvZ", "TVZ": "TvZ", "TVP": "TvP", "TVT": "TvT", "PVZ": "PvZ", "PVT": "PvT", "PVP": "PvP"}
# 4:00 game clock in loops (22.4 loops per second); only the tools use it, the module goes through LarvaGameClock.
MIN_LOOPS = 4 * 1344
PRO = "pro"

Game = namedtuple("Game", "file player league role bucket loops values")


def read_dump(path: Path) -> list:
    """The player-games of a LarvaSqDumpCli dump (its sq lines), with their SQ per kind (None when empty)."""
    header, games = None, []
    with path.open(encoding="utf-8") as handle:
        for line in handle:
            line = line.rstrip("\n")
            if line.startswith("#sq,"):
                header = line[1:].split(",")
            if not line.startswith("sq,"):
                continue
            if header is None:
                raise SystemExit("%s: sq line before the #sq header" % bb.rel(path))
            row = dict(zip(header, line.split(",")))
            values = {column: int(row[column]) if row[column] else None for _, column, _ in KINDS}
            games.append(Game(row["file"], row["player"], row["league"], row["role"], row["bucket"], int(row["replayLoops"]), values))
    return games


def mmr_lookup() -> dict:
    """(replay file name, player) -> MMR: both players of the ladder MMR corpus and the ladder players of the TvT, TvP, PvP corpus."""
    mmr = {}
    for entry in bb.manifest_entries(bb.MMR_MANIFEST):
        name = os.path.basename(entry["filePath"])
        for player, value in ((entry.get("primaryZergPlayer"), entry.get("primaryZergMmr")),
                              (entry.get("opponentPlayer"), entry.get("opponentMmr"))):
            if player and value is not None:
                mmr[(name, player.replace(",", " "))] = int(value)
    mmr.update(pbw.matchup_mmr())
    return mmr


def rule_of(pairs: list, mmr: dict) -> tuple:
    """(passes, steps not improving, leagues compared, rho, ladder player-games with an MMR); higher SQ is better."""
    bad, leagues = pr.steps_not_improving(pr.league_stats(pairs), True)
    xs, ys = [], []
    for game, value in pairs:
        if game.league != PRO and (game.file, game.player) in mmr:
            xs.append(value)
            ys.append(mmr[(game.file, game.player)])
    rho = pr.spearman(xs, ys) if len(xs) >= bb.MIN_SAMPLES else None
    return pr.is_rated(bad, leagues, rho, True), bad, leagues, rho, len(xs)


def compute(games: list, mmr: dict, weights: dict = None) -> list:
    """[(key, label, stats, kept, dropped, labels, starts, rule)] per kind and bucket; Epic 27: weighted medians (weights None: 1 each)."""
    result = []
    for prefix, column, label in KINDS:
        for bucket in BUCKETS:
            pairs = [(g, g.values[column]) for g in games if g.bucket == bucket and g.values[column] is not None]
            by_cohort = defaultdict(list)
            for game, value in pairs:
                weight = 1.0 if weights is None else weights[(Path(game.file).name.split(".")[0], game.player)]
                by_cohort[game.league].append((value, weight))
            stats = {cohort: bb.weighted_stats(values) for cohort, values in by_cohort.items()}
            kept, dropped, merged = pbw.choose_tiers(stats, True)
            starts = bb.tier_starts([median for _, median, _ in kept]) if len(kept) >= 2 else []
            result.append(("%s.%s" % (prefix, bucket), "%s %s" % (label, LABELS[bucket]), stats, kept, dropped,
                           pbw.labels_of(kept, merged), starts, rule_of(pairs, mmr)))
    return result


def is_written(band: tuple) -> bool:
    return bool(band[6]) and band[7][0]


def rule_text(rule: tuple) -> str:
    passes, bad, leagues, rho, n = rule
    return "%s %d/%d, rho %s (%d)" % ("pass" if passes else "fail", bad, max(leagues - 1, 0), "–" if rho is None else "%+.2f" % rho, n)


def write_properties(bands: list, snapshot: dict, dumps: list, output: Path) -> None:
    lines = [
        "# Spending quotient bands (Epic 24, 3.7): written by `ant SQ_BANDS` (benchmark-data/tools/sq_bands.py); do not edit by hand.",
        "# Keys: sq.<bucket> (minerals and gas, Scelight's SQ), sqminerals.<bucket>, sqgas.<bucket>; higher is better.",
        "# Values: %s. Leagues: MMR-Ranges 1v1 season %s (start %s), by the player's region; pro: the pro corpora. Games of 4:00 or more." % (
            ", ".join(bb.rel(dump) for dump in dumps), snapshot.get("season"), snapshot.get("seasonStart")),
        "# A tier starts halfway between its league median and the median of the league below; the weakest tier half a step below its own.",
        "# A key is written only when the medians improve with at most one step that does not and rho with MMR is 0.30 or more (OQ-17).",
    ]
    for band in bands:
        if is_written(band):
            lines.append("%s=%s" % (band[0], ",".join("%s:%.1f" % (label, start) for label, start in zip(band[5], band[6]))))
    output.write_text("\n".join(lines) + "\n", encoding="ascii")


def write_report(bands: list, snapshot: dict, dumps: list, games: list, left_out: int, output: Path) -> None:
    cohorts = bb.COHORTS[1:]
    out = ["# SQ bands", "",
           "Written by `benchmark-data/tools/sq_bands.py` (`ant SQ_BANDS`) on %s. Do not edit by hand." % datetime.date.today().isoformat(), "",
           "- Values: %s (`LarvaSqDumpCli --list`); %d player-games, %d left out (shorter than 4:00). Leagues: MMR-Ranges 1v1 season %s; "
           "pro: the pro corpora." % (", ".join("`%s`" % bb.rel(dump) for dump in dumps), len(games), left_out, snapshot.get("season")),
           "- SQ as Scelight computes it: `35 × (0.00137 × income − ln unspent) + 240`, income and unspent averaged over the PlayerStats "
           "samples before the player's last command; minerals and gas alone with their own income and bank.",
           "- *Rule* (OQ-17): steps that do not improve / leagues compared, rho with MMR over the ladder player-games (n). A key that fails "
           "is not written. Medians in italics: fewer than %d games, not a tier." % bb.MIN_SAMPLES,
           "- Band file: `%s`." % bb.rel(BANDS_FILE), "",
           "| Key | " + " | ".join(label for _, label in cohorts) + " | Rule | Tier starts |",
           "|---|" + "---:|" * len(cohorts) + "---|---|"]
    for band in bands:
        key, _, stats, _, _, labels, starts, rule = band
        cells = []
        for cohort, _ in cohorts:
            if cohort not in stats:
                cells.append("–")
            else:
                cell = "%.1f (%d)" % stats[cohort]
                cells.append(cell if stats[cohort][1] >= bb.MIN_SAMPLES else "*%s*" % cell)
        tiers = ", ".join("%s %.1f" % (label, start) for label, start in zip(labels, starts)) or "no band (fewer than two tiers)"
        if starts and not is_written(band):
            tiers = "not written (fails the rule): " + tiers
        out.append("| `%s` | %s | %s | %s |" % (key, " | ".join(cells), rule_text(rule), tiers))
    output.parent.mkdir(parents=True, exist_ok=True)
    output.write_text("\n".join(out) + "\n", encoding="utf-8")


def write_bands(dumps: list, properties: Path, report: Path) -> int:
    import corpus_weights as cw
    snapshot = bb.load_snapshot()
    weights = cw.tool_weights(bb.ZERG)  # Epic 27: stops when a cell fails (OQ-11)
    if len(dumps) > 1:
        weights.update(cw.tool_weights(("Terran", "Protoss")))
    games = [game for dump in dumps for game in read_dump(dump)]
    kept_games = [game for game in games if game.loops >= MIN_LOOPS and game.bucket in BUCKETS
                  and (cw.stem(game.file), game.player) in weights]
    bands = compute(kept_games, mmr_lookup(), weights)
    write_properties(bands, snapshot, dumps, properties)
    write_report(bands, snapshot, dumps, kept_games, len(games) - len(kept_games), report)
    for band in bands:
        tiers = " ".join("%s=%.1f" % (label, start) for label, start in zip(band[5], band[6]))
        print("%-14s %-40s [%s]%s" % (band[0], tiers or "no band", rule_text(band[7]), "" if is_written(band) else "  NOT WRITTEN"))
    print("Wrote %s and %s" % (bb.rel(properties), bb.rel(report)))
    return 0


def main(argv: list) -> int:
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    sub = parser.add_subparsers(dest="command", required=True)
    bands = sub.add_parser("bands", help="league medians, the rule and tier starts from the LarvaSqDumpCli dumps")
    bands.add_argument("dump_csv", type=Path)
    bands.add_argument("--tp", type=Path, default=None, help="LarvaSqDumpCli --list output of the T/P list")
    bands.add_argument("--properties", type=Path, default=BANDS_FILE)
    bands.add_argument("--report", type=Path, default=REPORT_FILE)
    args = parser.parse_args(argv)
    import corpus_weights as cw
    return cw.run_checked(lambda: write_bands([args.dump_csv] + ([args.tp] if args.tp else []), args.properties, args.report))


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
