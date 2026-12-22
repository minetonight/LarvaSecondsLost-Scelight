#!/usr/bin/env python3
"""Milestone bands for the milestone rankings (Epic 20): league medians of the loop at which a milestone was first reached, tier
starts halfway between medians, per milestone and matchup bucket. An earlier loop is better.

Same method and rules as benchmark_bands.py (league per replay from the Zerg player's MMR and MMR-Ranges, pro = elite corpus;
MIN_SAMPLES games per league; medians must improve with skill, else the league is dropped). The differences:

- The value is the first PlayerStats loop at or above the milestone (LarvaMilestoneCalculator, through LarvaMilestoneDumpCli). Games
  that never reached it are left out, so MIN_SAMPLES counts games that reached it. The module shows k/n next to every ranking.
- Medians must get earlier with skill by at least one PlayerStats sample (MIN_GAP_LOOPS, 160 loops, 7.1 s): milestone loops are
  samples, so two leagues closer than that cannot be told apart. Walking down from pro, such a league is dropped from the tiers but
  named in the tier it was too close to ("plat/dia": plat reaches it as early as dia, E20-S10).
- One tier left: the band is a pace (E20-S10), the slowest median of the leagues named in the tier, so they all count as at pace
  ("GM/pro pace 6:47"). No tier left: not rated (n/a).
- Buckets ALL, ZVP, ZVT, ZVZ. ALL and the matchup buckets use the primary Zerg player of each replay, as the larva bands do. The ZVZ
  bucket also uses the second Zerg player of each ladder ZvZ, in the league of their own MMR (E20 OQ-4), only there, so ZvZ games do
  not weigh twice in ALL.
- Buckets TVZ and PVZ (Epic 23, S19): the Terran and Protoss players of benchmark-data/tmp/tp-replays.tsv (`production_bands.py list`),
  dumped by LarvaMilestoneDumpCli into a second CSV (`--tp-times`). The milestones count SCVs and probes instead of drones. Games
  shorter than 4:00 for the T/P player are left out (S14, F-24).
- Buckets TVT, TVP, PVT and PVP (Epic 24, S04): the same list holds the players of the TvT, TvP and PvP corpus; the matchup column (the
  player's view) gives the bucket, the method is the one of TVZ and PVZ. A key of these buckets is written only where the epic 23 rule
  holds (S14 there): the league medians improve from silver to pro with at most one step that does not, over three leagues or more,
  and the Spearman rho of the time with the player's MMR is -0.30 or lower (ladder player-games of the TvT, TvP and PvP manifest).
- Queen milestones (QUEENS_4, QUEENS_6; 2026-12-19): the loop of the player's 4th and 6th queen birth. Written for ZVT and ZVP only: the
  queen research of 2026-12-19 found them rankable there (rho with MMR -0.49 to -0.54, league medians improving), not in ZvZ, where
  every league trains about as many queens; ALL would mix ZvZ in.

Commands (from the repository root; `ant MILESTONE_BANDS` in LarvaSecondsLostExtMod runs all three):

    python3 benchmark-data/tools/milestone_bands.py list --output benchmark-data/tmp/milestone-replays.tsv
    java ... LarvaMilestoneDumpCli --list benchmark-data/tmp/milestone-replays.tsv > benchmark-data/exports/milestone-times.csv
    python3 benchmark-data/tools/milestone_bands.py bands benchmark-data/exports/milestone-times.csv \
        --tp-times benchmark-data/exports/milestone-times-tp.csv
"""

from __future__ import annotations

import argparse
import csv
import datetime
import statistics
import sys
from collections import defaultdict, namedtuple
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import benchmark_bands as bb  # noqa: E402  (the league code and rules are shared)
import production_band_writer as pbw  # noqa: E402  (Epic 24: the rule of the new buckets and the MMR of their ladder players)
import corpus_weights as cw  # noqa: E402  (Epic 27: the corpus index, weights and weighted medians)

ROOT = bb.ROOT
BANDS_FILE = ROOT / "LarvaSecondsLostExtMod/src/io/github/minetonight/larvasecondslostextmod/larva-milestone-bands.properties"
REPORT_FILE = ROOT / "benchmark-data/exports/milestone-bands.md"
BUCKETS = ["ALL", "ZVP", "ZVT", "ZVZ", "TVZ", "PVZ", "TVT", "TVP", "PVT", "PVP"]
BUCKET_LABELS = {"ALL": "All", "ZVP": "ZvP", "ZVT": "ZvT", "ZVZ": "ZvZ", "TVZ": "TvZ", "PVZ": "PvZ", "TVT": "TvT", "TVP": "TvP", "PVT": "PvT",
                 "PVP": "PvP"}
MATCHUP_BUCKETS = {"ZvP": "ZVP", "ZvT": "ZVT", "ZvZ": "ZVZ"}
# Epic 23: the T/P list's matchups and roles; a T/P player counts only in its own bucket. Epic 24 adds TvT, TvP, PvT and PvP.
TP_BUCKETS = {"TvZ": "TVZ", "PvZ": "PVZ", "TvT": "TVT", "TvP": "TVP", "PvT": "PVT", "PvP": "PVP"}
TP_ROLES = ("ladder", "pro")
TP_RACES = ("Terran", "Protoss")
# Epic 23 S14 (F-24): T/P games shorter than 4:00 (in loops) are left out.
TP_MIN_LOOPS = 4 * 1344
# Columns of LarvaMilestoneDumpCli before the milestone columns (one per LarvaMilestone, its name).
FIXED_COLUMNS = ["file", "cohort", "matchup", "role", "player", "result", "replayLoops", "lastLiveLoop"]
PRIMARY, OPPONENT = "primary", "opponent"
# One PlayerStats sample (LarvaGameClock.PLAYER_STATS_INTERVAL_LOOPS): the smallest step between two league medians that means something.
MIN_GAP_LOOPS = 160
# Epic 24: the buckets of the TvT, TvP and PvP corpus; their keys are written only where the epic 23 rule holds.
NEW_BUCKETS = ("TVT", "TVP", "PVT", "PVP")
# 2026-12-19: the queen milestones are written in these buckets only (see the docstring).
QUEEN_BUCKETS = ("ZVT", "ZVP")
# A player-game of a new bucket, for the rule (production_band_writer.rule_of reads these fields).
PlayerGame = namedtuple("PlayerGame", "file player league role")


def game_clock(loop: float) -> str:
    """m:ss on the game clock (22.4 loops per second, rounded down), as LarvaGameClock.format."""
    seconds = int(loop) * 625 // 14 // 1000
    return "%d:%02d" % (seconds // 60, seconds % 60)


def milestone_label(name: str) -> str:
    kind, threshold = name.split("_")
    return "%s %s" % (threshold, {"DRONES": "drones", "QUEENS": "queens"}.get(kind, "supply"))


# ---------------------------------------------------------------------------------------------------------------- replay list


def opponent_lines(snapshot: dict) -> list:
    """The second Zerg of every ladder ZvZ with the opponent's MMR and a region in MMR-Ranges, in the league of their own MMR."""
    lines = []
    for entry in bb.manifest_entries(bb.MMR_MANIFEST):
        region = bb.REGIONS.get(str(entry.get("opponentToon", "")).split("-")[0])
        if entry.get("matchup") != "ZvZ" or entry.get("opponentMmr") is None or region is None or not entry.get("opponentPlayer"):
            continue
        league = bb.league_of(int(entry["opponentMmr"]), region, snapshot["leagues"])
        lines.append("${REPO}/%s\t%s\t%s\tZvZ\t%s" % (entry["filePath"], entry["opponentPlayer"], league, OPPONENT))
    return lines


def write_list(output: Path) -> int:
    """Epic 27, S03: every counted Zerg player-game of the corpus index (both players of a ZvZ, each in its own cell) as primary;
    stops when a cell fails (OQ-11)."""
    snapshot = bb.load_snapshot()
    cw.tool_weights(bb.ZERG)
    rows = cw.tool_rows(bb.ZERG)
    lines = ["# replay<TAB>player<TAB>cohort<TAB>matchup<TAB>role; the corpus index (Epic 27), leagues from MMR-Ranges 1v1 season %s,"
             " written by milestone_bands.py" % snapshot.get("season")]
    lines += ["%s\t%s" % (cw.list_line(row), PRIMARY) for row in rows]
    output.parent.mkdir(parents=True, exist_ok=True)
    output.write_text("\n".join(lines) + "\n", encoding="utf-8")
    print("Wrote %s: %d player-games" % (bb.rel(output), len(rows)))
    return 0


# ---------------------------------------------------------------------------------------------------------------- bands


def read_times(times_csv: Path, tp_times: Path = None, weights: dict = None) -> tuple:
    """(milestone names, reached [(loop, weight)] per (milestone, bucket, cohort), games per (bucket, cohort), (player-game, loop)
    pairs per (milestone, new bucket)). Epic 27: a player-game without a weight is left out; weights None: every game weighs 1."""
    reached = defaultdict(list)
    games = defaultdict(int)
    pairs = defaultdict(list)
    milestones = read_csv(times_csv, reached, games, pairs, weights)
    if tp_times is not None:
        read_csv(tp_times, reached, games, pairs, weights)
    return milestones, reached, games, pairs


def buckets_of(row: dict, times_csv: Path) -> list:
    bucket = MATCHUP_BUCKETS.get(row["matchup"])
    if row["matchup"] in TP_BUCKETS and row["role"] in TP_ROLES:
        return [TP_BUCKETS[row["matchup"]]] if int(row["lastLiveLoop"]) >= TP_MIN_LOOPS else []
    if row["role"] == PRIMARY:
        return ["ALL"] + ([bucket] if bucket else [])
    if row["role"] == OPPONENT and bucket == "ZVZ":
        return ["ZVZ"]
    raise SystemExit("%s: unexpected role %r for matchup %r" % (bb.rel(times_csv), row["role"], row["matchup"]))


def read_csv(times_csv: Path, reached: dict, games: dict, pairs: dict, weights: dict = None) -> list:
    with times_csv.open(encoding="utf-8") as handle:
        reader = csv.DictReader(line for line in handle if not line.startswith("#"))
        if reader.fieldnames[:len(FIXED_COLUMNS)] != FIXED_COLUMNS:
            raise SystemExit("%s: header %s is not the one of LarvaMilestoneDumpCli" % (bb.rel(times_csv), reader.fieldnames))
        milestones = reader.fieldnames[len(FIXED_COLUMNS):]
        for row in reader:
            weight = 1.0 if weights is None else weights.get((cw.stem(row["file"]), row["player"]))
            if weight is None:
                continue
            for target in buckets_of(row, times_csv):
                games[(target, row["cohort"])] += 1
                for milestone in milestones:
                    if row[milestone]:
                        reached[(milestone, target, row["cohort"])].append((int(row[milestone]), weight))
                        if target in NEW_BUCKETS:
                            pairs[(milestone, target)].append(
                                (PlayerGame(row["file"], row["player"], row["cohort"], row["role"]), int(row[milestone])))
    return milestones


def choose_tiers(stats: dict) -> tuple:
    """stats: cohort -> (median loop, reached games). As benchmark_bands.choose_tiers for lower is better, plus the one-sample gap.

    Returns (kept [(cohort, median, n)] weakest first, dropped [(cohort, reason)], merged {kept cohort: [(cohort, median)] of the
    leagues dropped for the gap into that tier, strongest first})."""
    kept, dropped, merged = [], [], defaultdict(list)
    for cohort, _ in reversed(bb.COHORTS):
        if cohort not in stats:
            continue
        median, count = stats[cohort]
        if count < bb.MIN_SAMPLES:
            dropped.append((cohort, "%d games reached it (fewer than %d)" % (count, bb.MIN_SAMPLES)))
        elif kept and median - kept[-1][1] < MIN_GAP_LOOPS:
            dropped.append((cohort, "its median %s (%s) is not one sample (%d loops) later than %s %s (%s), named in that tier" % (
                game_clock(median), loop_text(median), MIN_GAP_LOOPS, bb.label(kept[-1][0]), game_clock(kept[-1][1]),
                loop_text(kept[-1][1]))))
            merged[kept[-1][0]].append((cohort, median))
        else:
            kept.append((cohort, median, count))
    kept.reverse()
    return kept, dropped, dict(merged)


def tier_labels(kept: list, merged: dict) -> list:
    """One label per kept tier, naming the leagues merged into it weakest first: plat/dia."""
    return ["/".join([bb.label(c) for c, _ in reversed(merged.get(cohort, []))] + [bb.label(cohort)]) for cohort, _, _ in kept]


def tier_starts(kept: list, merged: dict) -> list:
    """Two tiers or more: benchmark_bands.tier_starts. One tier: its pace, the slowest median of the leagues it names."""
    if len(kept) >= 2:
        return bb.tier_starts([median for _, median, _ in kept])
    if kept:
        cohort, median, _ = kept[0]
        return [max([median] + [m for _, m in merged.get(cohort, [])])]
    return []


def compute_bands(milestones: list, reached: dict, pairs: dict = None, mmr: dict = None) -> dict:
    """(milestone, bucket) -> {stats, kept, dropped, labels, starts, rule}; lower is better. The rule (Epic 24) only for the new
    buckets, else None."""
    result = {}
    pairs = pairs or {}
    mmr = mmr or {}
    for milestone in milestones:
        for bucket in BUCKETS:
            stats = {cohort: bb.weighted_stats(reached[(milestone, bucket, cohort)])
                     for cohort, _ in bb.COHORTS if reached.get((milestone, bucket, cohort))}
            kept, dropped, merged = choose_tiers(stats)
            rule = pbw.rule_of(pairs.get((milestone, bucket), []), False, mmr) if bucket in NEW_BUCKETS else None
            result[(milestone, bucket)] = {"queens": milestone.startswith("QUEENS_"), "bucket": bucket, "stats": stats, "kept": kept, "dropped": dropped, "labels": tier_labels(kept, merged),
                                           "starts": tier_starts(kept, merged), "rule": rule}
    return result


def is_written(band: dict) -> bool:
    """A band with a tier is written; in a new bucket only when it passes the rule (Epic 24); a queen band only in QUEEN_BUCKETS."""
    if band.get("queens") and band.get("bucket") not in QUEEN_BUCKETS:
        return False
    return bool(band["starts"]) and (band["rule"] is None or band["rule"][0])


def loop_text(value: float) -> str:
    return str(int(value)) if value == int(value) else ("%.2f" % value).rstrip("0").rstrip(".")


def write_properties(bands: dict, milestones: list, snapshot: dict, times_csv: Path, output: Path, tp_times: Path = None) -> None:
    lines = [
        "# Milestone bands of the milestone rankings. Written by benchmark-data/tools/milestone_bands.py; do not edit by hand.",
        "# Times: %s. Leagues: MMR-Ranges 1v1 season %s (start %s), by the player's region; pro: elite corpus." % (
            bb.rel(times_csv), snapshot.get("season"), snapshot.get("seasonStart")),
        "# Value: first PlayerStats loop at or above the milestone, over the games that reached it. ZVZ also counts the second Zerg.",
        "# A tier starts halfway between its league median and the median of the league below; the weakest tier half a step below its own.",
        "# A label names the leagues of its tier (plat/dia: plat is not one sample later than dia). One tier: its pace, read as <label> pace m:ss.",
        "# <LarvaMilestone>.<LarvaMatchupBucket>=<label>:<tier start loop>,... weakest tier first; lower is better.",
    ]
    if tp_times is not None:
        lines.append("# TVZ and PVZ (Epic 23): the Terran and Protoss players of %s, SCVs and probes for drones, games of 4:00 or more." %
                     bb.rel(tp_times))
        lines.append("# TVT, TVP, PVT, PVP (Epic 24): the same, from the players of the TvT, TvP and PvP corpus in that list; a key only where")
        lines.append("# the league medians improve from silver to pro with at most one step that does not and rho with MMR is -0.30 or lower.")
    for milestone in milestones:
        for bucket in BUCKETS:
            band = bands[(milestone, bucket)]
            if is_written(band):
                lines.append("%s.%s=%s" % (milestone, bucket, ",".join(
                    "%s:%s" % (label, loop_text(start)) for label, start in zip(band["labels"], band["starts"]))))
    output.write_text("\n".join(lines) + "\n", encoding="ascii")


def write_report(bands: dict, milestones: list, games: dict, snapshot: dict, times_csv: Path, output: Path) -> None:
    out = ["# Milestone bands", "",
           "Written by `benchmark-data/tools/milestone_bands.py` (`ant MILESTONE_BANDS`) on %s. Do not edit by hand." %
           datetime.date.today().isoformat(), "",
           "- Times per player-game: [%s](%s), the first `PlayerStats` loop at or above each milestone (`LarvaMilestoneCalculator`). "
           "Times are game clock m:ss (22.4 loops per second)." % (Path(bb.rel(times_csv)).name, Path(bb.rel(times_csv)).name),
           "- Leagues: [MMR-Ranges](%s) 1v1, season %s (start %s), as the larva bands (`benchmark-bands.md`). Pro: the elite corpus." % (
               snapshot["source"], snapshot.get("season"), snapshot.get("seasonStart")),
           "- Players: the primary Zerg of each replay in All, ZvP, ZvT and ZvZ; the ZvZ bucket also has the second Zerg of each ladder "
           "ZvZ, in the league of their own MMR. TvZ and PvZ: the Terran and Protoss players of the T/P list (Epic 23), in the league "
           "of their own MMR, games of 4:00 or more; their milestones count SCVs and probes.",
           "- Method: median per league over the games that reached the milestone (`k/n` below); a tier starts halfway between its "
           "median and the median of the league below; the weakest tier half a step below its own median. A league needs %d games "
           "that reached it, and its median must be at least one `PlayerStats` sample (%d loops, 7.1 s) later than the next kept "
           "league above it, else the league is dropped and named in that league's tier (`plat/dia`). One tier left: a pace, the "
           "slowest median of the leagues it names (`GM/pro pace 6:47`). No tier left: not rated (n/a)." % (bb.MIN_SAMPLES, MIN_GAP_LOOPS),
           "- Band file used by the module: `%s`." % bb.rel(BANDS_FILE), "",
           "## Player-games per league", "",
           "| league | " + " | ".join(BUCKET_LABELS[b] for b in BUCKETS) + " |", "|---|" + "---:|" * len(BUCKETS)]
    for cohort, short in bb.COHORTS:
        if any(games.get((bucket, cohort)) for bucket in BUCKETS):
            out.append("| %s | %s |" % (short, " | ".join(str(games.get((bucket, cohort), 0)) for bucket in BUCKETS)))
    for milestone in milestones:
        out += ["", "## %s" % milestone_label(milestone), "", "Median of the games that reached it (k/n):", "",
                "| league | " + " | ".join(BUCKET_LABELS[b] for b in BUCKETS) + " |", "|---|" + "---:|" * len(BUCKETS)]
        for cohort, short in bb.COHORTS:
            cells = []
            for bucket in BUCKETS:
                n = games.get((bucket, cohort), 0)
                stats = bands[(milestone, bucket)]["stats"]
                cells.append("%s (%d/%d)" % (game_clock(stats[cohort][0]), stats[cohort][1], n) if cohort in stats else
                             ("- (0/%d)" % n if n else "-"))
            if any(games.get((bucket, cohort)) for bucket in BUCKETS):
                out.append("| %s | %s |" % (short, " | ".join(cells)))
        out += ["", "Tier starts:", ""]
        for bucket in BUCKETS:
            band = bands[(milestone, bucket)]
            tiers = ", ".join("%s %s (%s)" % (label, game_clock(start), loop_text(start))
                              for label, start in zip(band["labels"], band["starts"]))
            if len(band["starts"]) == 1:
                tiers = "one tier, %s pace %s (%s)" % (band["labels"][0], game_clock(band["starts"][0]), loop_text(band["starts"][0]))
            line = "- %s: %s" % (BUCKET_LABELS[bucket], tiers if tiers else "not rated (no tier)")
            if band["rule"] is not None:
                line += " (rule: %s%s)" % (pbw.rule_text(band["rule"]), "" if is_written(band) else "; not written")
            elif band["queens"] and band["starts"] and not is_written(band):
                line += " (not written: queens are ranked in ZvT and ZvP only)"
            if band["dropped"]:
                line += ". Dropped: " + "; ".join("%s, %s" % (bb.label(cohort), reason) for cohort, reason in band["dropped"])
            out.append(line + ".")
    output.parent.mkdir(parents=True, exist_ok=True)
    output.write_text("\n".join(out) + "\n", encoding="utf-8")


def write_bands(times_csv: Path, properties: Path, report: Path, tp_times: Path = None) -> int:
    snapshot = bb.load_snapshot()
    weights = cw.tool_weights(bb.ZERG)
    if tp_times is not None:
        weights.update(cw.tool_weights(TP_RACES))
    milestones, reached, games, pairs = read_times(times_csv, tp_times, weights)
    bands = compute_bands(milestones, reached, pairs, pbw.matchup_mmr())
    write_properties(bands, milestones, snapshot, times_csv, properties, tp_times)
    write_report(bands, milestones, games, snapshot, times_csv, report)
    for (milestone, bucket), band in bands.items():
        tiers = " ".join("%s=%s" % (label, game_clock(start)) for label, start in zip(band["labels"], band["starts"]))
        rule = "" if band["rule"] is None else "  [rule: %s%s]" % (pbw.rule_text(band["rule"]), "" if is_written(band) else ", NOT WRITTEN")
        print("%-11s %-4s %s%s%s" % (milestone, bucket, tiers or "not rated",
                                     "  (dropped: %s)" % ", ".join(bb.label(c) for c, _ in band["dropped"]) if band["dropped"] else "", rule))
    print("Wrote %s and %s" % (bb.rel(properties), bb.rel(report)))
    return 0


def main(argv: list) -> int:
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    sub = parser.add_subparsers(dest="command", required=True)
    listing = sub.add_parser("list", help="write the player list for LarvaMilestoneDumpCli: league, matchup and role per player-game")
    listing.add_argument("--output", type=Path, required=True)
    bands = sub.add_parser("bands", help="league medians and tier starts from the milestone CSV")
    bands.add_argument("times_csv", type=Path)
    bands.add_argument("--properties", type=Path, default=BANDS_FILE)
    bands.add_argument("--report", type=Path, default=REPORT_FILE)
    bands.add_argument("--tp-times", type=Path, default=None, help="LarvaMilestoneDumpCli CSV of the T/P list (TVZ, PVZ buckets)")
    args = parser.parse_args(argv)
    if args.command == "list":
        return cw.run_checked(lambda: write_list(args.output))
    return cw.run_checked(lambda: write_bands(args.times_csv, args.properties, args.report, args.tp_times))


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
