#!/usr/bin/env python3
"""Production bands for the Terran and Protoss analysis (Epic 23).

Subcommands (from the repository root):

    python3 benchmark-data/tools/production_bands.py list --output benchmark-data/tmp/tp-replays.tsv

`list` (E23-S02) writes one line per Terran or Protoss player-game of a TvZ or PvZ game in the corpora:

    replay<TAB>player<TAB>league<TAB>matchup<TAB>role<TAB>race<TAB>bucket<TAB>build

- The first five columns have the layout of milestone-replays.tsv, so the dump tools read both.
- Ladder (role `ladder`): the Terran or Protoss opponent of every ZvT and ZvP ladder replay of the MMR corpus, in the league of their
  own MMR (MMR-Ranges, by the region of their toon). Replays whose region is not in MMR-Ranges are listed as skipped.
- Pro (role `pro`): every Terran or Protoss opponent in the elite corpus, and the downloads of named pros recorded in the elite
  manifest. The elite manifest has no opponent names, so the player column holds `@Terran` or `@Protoss`: the dump tools take the
  replay's only player of that race.
- Epic 24 (E24-S04): the players of the TvT, TvP and PvP corpus (`matchup_corpus_builder.py`, manifest
  `replay-corpus-tp-matchups.json`): ladder players in the league of their own MMR, pro games as `pro`, by name; the matchup column is the
  player's view (`TvP` for the Terran, `PvT` for the Protoss) and gives the bucket.
- Builds: from the phase-metrics exports where the replay is in them, else `?`. Only builds with 12 starting workers count (OQ-18);
  the dump tools check the starting workers themselves and skip the rest, because a `?` build cannot be filtered here.

    python3 benchmark-data/tools/production_bands.py research [--dump benchmark-data/exports/production-dump.csv]

`research` (E23-S14) reads the production dump (`LarvaProductionDumpCli --list tp-replays.tsv --players-only`) and writes
`benchmark-data/exports/tp-ranking-research.md`: league medians, Spearman rho with MMR, the rated set and the comparison of the
picks with the candidates (`production_research.py`).

    python3 benchmark-data/tools/production_bands.py bands [--dump benchmark-data/exports/production-dump.csv]

`bands` (E23-S19) writes `larva-production-bands.properties` and `benchmark-data/exports/production-bands.md` for the rated set
(`production_band_writer.py`). `ant PRODUCTION_BANDS` runs list, the dump and bands.
"""

from __future__ import annotations

import argparse
import csv
import json
import sys
from collections import Counter
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import benchmark_bands as bb  # noqa: E402  (league code shared with the larva bands)
import production_band_writer  # noqa: E402
import production_research  # noqa: E402

ROOT = bb.ROOT
DEFAULT_LIST = ROOT / "benchmark-data/tmp/tp-replays.tsv"
DEFAULT_DUMP = ROOT / "benchmark-data/exports/production-dump.csv"
RESEARCH_FILE = ROOT / "benchmark-data/exports/tp-ranking-research.md"
LADDER_METRICS = ROOT / "benchmark-data/exports/phase-metrics-mmr.csv"
PRO_METRICS = ROOT / "benchmark-data/exports/phase-metrics-elite-7000-full.csv"
MATCHUP_MANIFEST = ROOT / "benchmark-data/manifests/replay-corpus-tp-matchups.json"
RACE_BY_MATCHUP = {"ZvT": "Terran", "ZvP": "Protoss"}
BUCKET_BY_RACE = {"Terran": "TVZ", "Protoss": "PVZ"}
MATCHUP_BY_RACE = {"Terran": "TvZ", "Protoss": "PvZ"}
# Epic 24: the bucket of a list line from its matchup column (the player's view), in the order of the counts table.
BUCKET_OF_MATCHUP = {"TvZ": "TVZ", "PvZ": "PVZ", "TvT": "TVT", "TvP": "TVP", "PvT": "PVT", "PvP": "PVP"}
BUCKETS = list(BUCKET_OF_MATCHUP.values())
MATCHUP_OF_BUCKET = {bucket: matchup for matchup, bucket in BUCKET_OF_MATCHUP.items()}
LADDER, PRO = "ladder", "pro"
TP_RACES = ("Terran", "Protoss")
# Leagues with fewer player-games than this are named in the counts; S19 drops them (benchmark_bands.MIN_SAMPLES).
MIN_GAMES = bb.MIN_SAMPLES


def builds_by_key() -> dict:
    """Replay hash and repository-relative path -> build, from the phase-metrics exports."""
    builds = {}
    for path in (LADDER_METRICS, PRO_METRICS):
        if not path.exists():
            continue
        with path.open(encoding="utf-8") as handle:
            for row in csv.DictReader(handle):
                build = row.get("replayBuild")
                if not build:
                    continue
                if row.get("replayHash"):
                    builds[row["replayHash"]] = build
                if row.get("replayFilePath"):
                    builds[row["replayFilePath"].replace("<REPO>/", "")] = build
    return builds


def ladder_lines(snapshot: dict, builds: dict) -> tuple:
    """(lines, skipped [(file, reason)]) for the T/P opponents of the ladder ZvT and ZvP replays."""
    lines, skipped = [], []
    for entry in bb.manifest_entries(bb.MMR_MANIFEST):
        race = RACE_BY_MATCHUP.get(entry.get("matchup"))
        if race is None:
            continue
        if entry.get("opponentRace") != race or not entry.get("opponentPlayer"):
            skipped.append((entry["filePath"], "no %s opponent recorded" % race))
            continue
        region = bb.REGIONS.get(str(entry.get("opponentToon", "")).split("-")[0])
        if region is None or entry.get("opponentMmr") is None:
            skipped.append((entry["filePath"], "opponent region %s or MMR not in MMR-Ranges" % str(entry.get("opponentToon", "?")).split("-")[0]))
            continue
        league = bb.league_of(int(entry["opponentMmr"]), region, snapshot["leagues"])
        build = builds.get(entry.get("replayHash")) or builds.get(entry["filePath"]) or "?"
        lines.append((entry["filePath"], entry["opponentPlayer"], league, MATCHUP_BY_RACE[race], LADDER, race, build))
    return lines, skipped


def pro_lines(builds: dict) -> list:
    """Every T/P opponent of the elite corpus (and recorded downloads), named by race."""
    lines = []
    for entry in bb.manifest_entries(bb.PRO_MANIFEST):
        race = RACE_BY_MATCHUP.get(entry.get("matchup"))
        if entry.get("downloadedPro"):  # E23-S02 downloads: the named pro plays T or P against a Zerg
            race = entry.get("proRace")
        if race not in BUCKET_BY_RACE:
            continue
        player = entry.get("downloadedPro") or "@" + race
        build = builds.get(entry["filePath"]) or "?"
        lines.append((entry["filePath"], player, "pro", MATCHUP_BY_RACE[race], PRO, race, build))
    return lines


def matchup_lines() -> list:
    """Epic 24: every counted player of the TvT, TvP and PvP corpus: ladder in its league, pro as pro; by name, build from the replay."""
    if not MATCHUP_MANIFEST.exists():
        return []
    lines = []
    for entry in json.loads(MATCHUP_MANIFEST.read_text(encoding="utf-8"))["acceptedReplayList"]:
        for player in entry["players"]:
            if not player.get("bucket") or not player.get("cohort"):
                continue
            lines.append((entry["filePath"], player["name"], player["cohort"], MATCHUP_OF_BUCKET[player["bucket"]], entry["role"],
                          player["race"], entry.get("release") or "?"))
    return lines


def write_list(output: Path) -> int:
    """Epic 27, S03: every counted Terran or Protoss player-game of the corpus index, by name, in its league (or pro) and matchup;
    the build column is the replay's release. Stops when a cell fails (OQ-11)."""
    import corpus_weights as cw
    snapshot = bb.load_snapshot()
    cw.tool_weights(TP_RACES)
    lines = [(row["file"], row["name"], row["cohort"], row["matchup"], PRO if row["cohort"] == PRO else LADDER, row["race"], row["release"])
             for row in cw.tool_rows(TP_RACES)]
    header = ["# replay<TAB>player<TAB>league<TAB>matchup<TAB>role<TAB>race<TAB>bucket<TAB>build; the corpus index (Epic 27), leagues from"
              " MMR-Ranges 1v1 season %s, written by production_bands.py list." % snapshot.get("season")]
    body = ["${REPO}/%s\t%s\t%s\t%s\t%s\t%s\t%s\t%s" % (path, player, league, matchup, role, race, BUCKET_OF_MATCHUP[matchup], build)
            for path, player, league, matchup, role, race, build in lines]
    output.parent.mkdir(parents=True, exist_ok=True)
    output.write_text("\n".join(header + body) + "\n", encoding="utf-8")
    print("Wrote %s: %d player-games" % (bb.rel(output), len(lines)))
    print_counts(lines)
    return 0


def print_counts(lines: list) -> None:
    """Player-games per bucket and league, and per build (E23-S02 counts table)."""
    leagues = [cohort for cohort, _ in bb.COHORTS]
    counts = Counter((BUCKET_OF_MATCHUP[matchup], league) for _, _, league, matchup, _, _, _ in lines)
    print("\n| Bucket | " + " | ".join(leagues) + " | Total |")
    print("|---|" + "---:|" * (len(leagues) + 1))
    for bucket in BUCKETS:
        row = [counts.get((bucket, league), 0) for league in leagues]
        print("| %s | %s | %d |" % (bucket, " | ".join(str(n) for n in row), sum(row)))
    small = ["%s %s (%d)" % (bucket, league, counts[(bucket, league)]) for bucket in BUCKETS for league in leagues
             if 0 < counts.get((bucket, league), 0) < MIN_GAMES]
    print("\nLeagues under %d player-games: %s" % (MIN_GAMES, ", ".join(small) or "none"))
    by_build = Counter(build for *_, build in lines)
    print("\nBuilds: " + ", ".join("%s: %d" % (build, n) for build, n in sorted(by_build.items(), key=lambda item: item[0])))


def main(argv: list) -> int:
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    commands = parser.add_subparsers(dest="command", required=True)
    list_command = commands.add_parser("list", help="write the T/P player-game list")
    list_command.add_argument("--output", type=Path, default=DEFAULT_LIST)
    research_command = commands.add_parser("research", help="write the ranking research from the production dump")
    research_command.add_argument("--dump", type=Path, default=DEFAULT_DUMP)
    research_command.add_argument("--output", type=Path, default=RESEARCH_FILE)
    bands_command = commands.add_parser("bands", help="write the production band file of the rated set from the production dump")
    bands_command.add_argument("--dump", type=Path, default=DEFAULT_DUMP)
    bands_command.add_argument("--properties", type=Path, default=production_band_writer.BANDS_FILE)
    bands_command.add_argument("--report", type=Path, default=production_band_writer.REPORT_FILE)
    args = parser.parse_args(argv)
    import corpus_weights as cw
    if args.command == "bands":
        return cw.run_checked(lambda: production_band_writer.run(args.dump, args.properties, args.report))
    if args.command == "list":
        return cw.run_checked(lambda: write_list(args.output))
    if args.command == "research":
        return production_research.run(args.dump, args.output)
    return 1


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
