#!/usr/bin/env python3
"""Replays of the Terran and Protoss matchups without a Zerg: TvT, TvP and PvP (Epic 24, E24-S02).

Downloads public 1v1 replays from the SpawningTool replay browser, one replay at a time (the page ZIP needs a login since 2026),
reads each with sc2reader (header and init data only) and keeps a replay while one of its players fills a quota:

- ladder (`--role ladder`): the player's ladder MMR in the league of their own region (MMR-Ranges, as `benchmark_bands.league_of`);
  a quota per bucket (TVT, TVP, PVT, PVP) and league (silver to GM). TvT and PvP count both players; a TvP counts the Terran in
  TVP and the Protoss in PVT.
- pro (`--role pro`): the browser's pro filter (`pro_only=on`), games without MMR (tournaments); both players count as pro, as the
  opponents of Serral and Reynor did in Epic 23; a quota per bucket.

Every replay kept is a 1v1 of two humans at Faster, at least 4:00 long, on a build with 12 starting workers that the train-time
table covers (base build 60321 up to 97363; 5.0.16 starts with 8 workers from its first base build, 97364, checked on the replays'
first PlayerStats sample on 2026-12-16; OQ-18 of Epic 23 named 97425, a later 5.0.16 build). The date window
(played 2023-01-01 to 2026-06-30) only saves downloads: the build decides.

Files go to `benchmark-data/raw-replays/tp-matchups/<matchup>/<role>/<sha256>.SC2Replay` (ignored by git). The tracked manifest
`benchmark-data/manifests/replay-corpus-tp-matchups.json` records each kept replay with its source URLs, build, length and per
player: name, race, region code (1, 2 or 3; no toon handle, no identity key), MMR and league. The scan state (seen replay ids and
the last page per matchup and role) is in `benchmark-data/tmp/matchup-corpus-state.json`, so a run can be resumed.

    python3 -I benchmark-data/tools/matchup_corpus_builder.py download --role ladder --target 40
    python3 -I benchmark-data/tools/matchup_corpus_builder.py download --role pro --target 60
    python3 -I benchmark-data/tools/matchup_corpus_builder.py counts

Parallel runs (one per matchup) write shards (`--shard TvP`: `benchmark-data/tmp/matchup-corpus-shard-TvP.json` and its own state);
`merge --shards TvP PvP` adds the shards' replays to the manifest. The matchups' buckets do not overlap, so each shard counts its own.
"""

from __future__ import annotations

import argparse
import datetime
import json
import shutil
import sys
import time
import urllib.parse
from collections import Counter
from pathlib import Path

TOOLS = Path(__file__).resolve().parent
ROOT = TOOLS.parents[1]
for extra in (TOOLS, ROOT / "parser-research/sc2reader"):
    if str(extra) not in sys.path:
        sys.path.insert(0, str(extra))
# mpyq (sc2reader's archive reader) is a single pure-Python file in the repository's virtual environment.
for site in sorted((ROOT / ".venv/lib").glob("python3*/site-packages")):
    if str(site) not in sys.path:
        sys.path.append(str(site))

import benchmark_bands as bb  # noqa: E402
from internet_replay_source_tool import download_file, parse_spawningtool_replays, sha256_hex  # noqa: E402

import sc2reader  # type: ignore  # noqa: E402

MANIFEST = ROOT / "benchmark-data/manifests/replay-corpus-tp-matchups.json"
STATE = ROOT / "benchmark-data/tmp/matchup-corpus-state.json"
RAW_ROOT = ROOT / "benchmark-data/raw-replays/tp-matchups"
STAGING = ROOT / "benchmark-data/raw-replays/tp-matchups-staging"
SCHEMA_VERSION = "epic24-tp-matchup-corpus-v1"

# SpawningTool matchup tags (the browser's "Matchup" filter; Epic 13 found TvZ 3, PvZ 11, ZvZ 13).
TAGS = {"TvT": 12, "TvP": 10, "PvP": 9}
RACES = {"TvT": ("Terran", "Terran"), "TvP": ("Terran", "Protoss"), "PvP": ("Protoss", "Protoss")}
BUCKET_OF_RACE = {("TvT", "Terran"): "TVT", ("TvP", "Terran"): "TVP", ("TvP", "Protoss"): "PVT", ("PvP", "Protoss"): "PVP"}
BUCKETS_OF_MATCHUP = {"TvT": ["TVT"], "TvP": ["TVP", "PVT"], "PvP": ["PVP"]}
LEAGUES = ["Silver", "Gold", "Platinum", "Diamond", "Master", "GrandMaster"]
AFTER_PLAYED, BEFORE_PLAYED = "1/1/23", "6/30/26"
FIRST_BUILD, FIRST_EIGHT_WORKER_BUILD = 60321, 97364
MIN_LENGTH_LOOPS = 4 * 1344  # 4:00 game clock (22.4 loops per second); only this tool, the module uses LarvaGameClock


def now() -> str:
    return datetime.datetime.now(datetime.timezone.utc).replace(microsecond=0).isoformat().replace("+00:00", "Z")


def listing_url(matchup: str, role: str) -> str:
    query = {"tag": str(TAGS[matchup]), "coop": "n", "after_played_on": AFTER_PLAYED, "before_played_on": BEFORE_PLAYED,
             "order_by": "play"}
    if role == "pro":
        query["pro_only"] = "on"
    return "https://lotv.spawningtool.com/replays/?" + urllib.parse.urlencode(query)


def load_json(path: Path, default):
    return json.loads(path.read_text(encoding="utf-8")) if path.exists() else default


def save_json(path: Path, payload) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    tmp = path.with_suffix(".tmp")
    tmp.write_text(json.dumps(payload, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    tmp.replace(path)


def read_replay(path: Path, snapshot: dict) -> dict:
    """The replay's facts, or {"reject": reason}."""
    replay = sc2reader.load_replay(str(path), load_level=2, load_map=False)
    if replay.game_type != "1v1" or len(replay.players) != 2:
        return {"reject": "not 1v1"}
    if any(not getattr(p, "is_human", False) for p in replay.players):
        return {"reject": "computer player"}
    if getattr(replay, "speed", None) != "Faster":
        return {"reject": "speed %s" % getattr(replay, "speed", None)}
    base_build = int(replay.base_build)
    if not FIRST_BUILD <= base_build < FIRST_EIGHT_WORKER_BUILD:
        return {"reject": "build %d" % base_build}
    length = int(getattr(replay, "frames", 0) or 0)
    if length < MIN_LENGTH_LOOPS:
        return {"reject": "shorter than 4:00"}
    players = []
    for player in replay.players:
        init = getattr(player, "init_data", None) or {}
        mmr = init.get("scaled_rating")
        mmr = int(mmr) if mmr not in (None, "") and int(mmr) > 0 else None
        region = str(getattr(player, "toon_handle", "") or "").split("-")[0]
        league = None
        if mmr is not None and region in bb.REGIONS:
            league = bb.league_of(mmr, bb.REGIONS[region], snapshot["leagues"])
        players.append({"name": player.name, "race": player.play_race, "region": region, "mmr": mmr, "league": league})
    return {"ladder": bool(getattr(replay, "is_ladder", False)), "baseBuild": base_build, "release": replay.release_string,
            "lengthLoops": length, "players": players}


def matchup_of(players: list) -> str:
    races = sorted(p["race"] for p in players)
    for matchup, wanted in RACES.items():
        if races == sorted(wanted):
            return matchup
    return None


def counted_players(facts: dict, matchup: str, role: str) -> list:
    """(bucket, league) per player this replay counts for: ladder players with a league, both players of a pro game."""
    result = []
    for player in facts["players"]:
        bucket = BUCKET_OF_RACE.get((matchup, player["race"]))
        if bucket is None:
            continue
        if role == "ladder":
            if facts["ladder"] and player["league"] in LEAGUES:
                result.append((bucket, player["league"]))
        elif not facts["ladder"] and all(p["mmr"] is None for p in facts["players"]):
            result.append((bucket, "pro"))
    return result


def counts_of(manifest: dict) -> Counter:
    counts = Counter()
    for entry in manifest["acceptedReplayList"]:
        for player in entry["players"]:
            if player.get("bucket") and player.get("cohort"):
                counts[(player["bucket"], player["cohort"])] += 1
    return counts


def quota_open(counts: Counter, buckets: list, role: str, target: int) -> bool:
    cohorts = LEAGUES if role == "ladder" else ["pro"]
    return any(counts[(bucket, cohort)] < target for bucket in buckets for cohort in cohorts)


def shard_paths(shard):
    """The manifest and state paths of a shard, or the main ones without a shard."""
    if not shard:
        return MANIFEST, STATE
    return ROOT / ("benchmark-data/tmp/matchup-corpus-shard-%s.json" % shard), ROOT / ("benchmark-data/tmp/matchup-corpus-state-%s.json" % shard)


def twelve_workers(entry: dict) -> bool:
    """True for a build the bands take: 12 starting workers (from FIRST_BUILD up to the first 8-worker build)."""
    return FIRST_BUILD <= int(entry["baseBuild"]) < FIRST_EIGHT_WORKER_BUILD


def merge(shards: list) -> int:
    """Adds the shards to the main manifest (once per replay) and leaves out every replay with 8 starting workers, also those an
    older run kept (the boundary was 97425 before 2026-12-16)."""
    manifest = load_json(MANIFEST, {"schemaVersion": SCHEMA_VERSION, "acceptedReplayList": []})
    entries = [entry for entry in manifest["acceptedReplayList"] if twelve_workers(entry)]
    print("main manifest: %d replays with 8 starting workers left out" % (len(manifest["acceptedReplayList"]) - len(entries)))
    manifest["acceptedReplayList"] = entries
    hashes = {entry["replayHash"] for entry in entries}
    for shard in shards:
        added, eight = 0, 0
        for entry in load_json(shard_paths(shard)[0], {"acceptedReplayList": []})["acceptedReplayList"]:
            if not twelve_workers(entry):
                eight += 1
            elif entry["replayHash"] not in hashes:
                manifest["acceptedReplayList"].append(entry)
                hashes.add(entry["replayHash"])
                added += 1
        print("shard %s: %d replays added, %d with 8 starting workers left out" % (shard, added, eight))
    manifest["generatedAt"] = now()
    save_json(MANIFEST, manifest)
    print_counts(manifest)
    return 0


def download(args) -> int:
    snapshot = bb.load_snapshot()
    manifest_path, state_path = shard_paths(args.shard)
    manifest = load_json(manifest_path, {"schemaVersion": SCHEMA_VERSION, "acceptedReplayList": []})
    state = load_json(state_path, {})
    hashes = {entry["replayHash"] for entry in manifest["acceptedReplayList"]}
    counts = counts_of(manifest)
    for matchup in args.matchups:
        buckets = BUCKETS_OF_MATCHUP[matchup]
        key = "%s/%s" % (matchup, args.role)
        scan = state.setdefault(key, {"lastPage": 0, "seen": [], "rejects": {}})
        seen = set(scan["seen"])
        page = scan["lastPage"] + 1 if not args.restart else 1
        while page <= args.max_pages and quota_open(counts, buckets, args.role, args.target):
            try:
                payload = parse_spawningtool_replays(listing_url(matchup, args.role) + ("&p=%d" % page if page > 1 else ""), 1)
            except Exception as exc:  # network: stop this matchup, keep what is there
                print("%s page %d: listing failed (%s), stopping this matchup" % (key, page, exc), flush=True)
                break
            replays = payload.get("replayList") or []
            if not replays:
                print("%s: no more pages after %d" % (key, page - 1), flush=True)
                break
            kept_here = 0
            for item in replays:
                if item["replayId"] in seen:
                    continue
                seen.add(item["replayId"])
                stage = STAGING / item["replayId"]
                try:
                    result = download_file(item["downloadUrl"], stage, "%s.SC2Replay" % item["replayId"])
                    path = Path(result["filePath"])
                    facts = read_replay(path, snapshot)
                    reason = facts.get("reject")
                    if reason is None and matchup_of(facts["players"]) != matchup:
                        reason = "races %s" % "/".join(p["race"] for p in facts["players"])
                    counted = [] if reason else counted_players(facts, matchup, args.role)
                    if reason is None and not counted:
                        reason = "no MMR" if args.role == "ladder" else "ladder or MMR"
                    if reason is None and not any(counts[c] < args.target for c in counted):
                        reason = "quota full"
                    digest = result["sha256"]
                    if reason is None and digest in hashes:
                        reason = "duplicate"
                    if reason is not None:
                        scan["rejects"][reason.split(" ")[0]] = scan["rejects"].get(reason.split(" ")[0], 0) + 1
                        continue
                    final = RAW_ROOT / matchup / args.role / ("%s.SC2Replay" % digest)
                    final.parent.mkdir(parents=True, exist_ok=True)
                    shutil.move(str(path), str(final))
                    cohort_of = {}
                    for bucket, cohort in counted:
                        counts[(bucket, cohort)] += 1
                    players = []
                    for player in facts["players"]:
                        bucket = BUCKET_OF_RACE.get((matchup, player["race"]))
                        cohort = None
                        if (bucket, player["league"]) in counted:
                            cohort = player["league"]
                        elif args.role == "pro" and (bucket, "pro") in counted:
                            cohort = "pro"
                        players.append(dict(player, bucket=bucket, cohort=cohort))
                    manifest["acceptedReplayList"].append({
                        "replayHash": digest, "filePath": str(final.relative_to(ROOT)), "matchup": matchup, "role": args.role,
                        "baseBuild": facts["baseBuild"], "release": facts["release"], "lengthLoops": facts["lengthLoops"],
                        "ladder": facts["ladder"], "players": players, "replayId": item["replayId"], "title": item.get("title"),
                        "detailUrl": item.get("detailUrl"), "downloadUrl": item.get("downloadUrl"),
                        "sourceLabel": "SpawningTool replay browser", "acquiredAt": now(),
                        "cohortEvidence": "Ladder MMR from init_data.scaled_rating, league by MMR-Ranges season %s"
                                          % snapshot.get("season") if args.role == "ladder" else
                                          "SpawningTool pro filter, no MMR (tournament or custom game)",
                    })
                    hashes.add(digest)
                    kept_here += 1
                except Exception as exc:  # a broken file or a network error: skip this replay
                    scan["rejects"]["error"] = scan["rejects"].get("error", 0) + 1
                    print("%s %s: %s" % (key, item["replayId"], exc), flush=True)
                finally:
                    shutil.rmtree(stage, ignore_errors=True)
                    time.sleep(args.sleep)
            scan["lastPage"] = page
            scan["seen"] = sorted(seen, key=int)
            manifest["generatedAt"] = now()
            save_json(manifest_path, manifest)
            save_json(state_path, state)
            print("%s page %d: kept %d; %s" % (key, page, kept_here, quota_text(counts, buckets, args.role)), flush=True)
            page += 1
    print_counts(manifest)
    return 0


def quota_text(counts: Counter, buckets: list, role: str) -> str:
    cohorts = LEAGUES if role == "ladder" else ["pro"]
    return "; ".join("%s %s" % (bucket, " ".join("%s=%d" % (bb.label(c) if c in dict(bb.COHORTS) else c, counts[(bucket, c)])
                                                 for c in cohorts)) for bucket in buckets)


def print_counts(manifest: dict) -> None:
    counts = counts_of(manifest)
    cohorts = LEAGUES + ["pro"]
    print("\n| Bucket | " + " | ".join(bb.label(c) if c in dict(bb.COHORTS) else c for c in cohorts) + " | Total |")
    print("|---|" + "---:|" * (len(cohorts) + 1))
    for bucket in ("TVT", "TVP", "PVT", "PVP"):
        row = [counts[(bucket, c)] for c in cohorts]
        print("| %s | %s | %d |" % (bucket, " | ".join(str(n) for n in row), sum(row)))
    builds = Counter(entry["release"].rsplit(".", 1)[0] for entry in manifest["acceptedReplayList"])
    print("\nReplays: %d; builds: %s" % (len(manifest["acceptedReplayList"]),
                                         ", ".join("%s: %d" % item for item in sorted(builds.items()))))


def main(argv: list) -> int:
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    commands = parser.add_subparsers(dest="command", required=True)
    down = commands.add_parser("download", help="download replays until the quotas are full")
    down.add_argument("--role", choices=("ladder", "pro"), required=True)
    down.add_argument("--matchups", nargs="+", choices=tuple(TAGS), default=list(TAGS))
    down.add_argument("--target", type=int, default=40, help="player-games per bucket and league (pro: per bucket)")
    down.add_argument("--max-pages", type=int, default=200)
    down.add_argument("--sleep", type=float, default=0.6, help="seconds between downloads")
    down.add_argument("--restart", action="store_true", help="scan from page 1 again (seen replays are still skipped)")
    down.add_argument("--shard", help="write a shard of this name instead of the manifest (parallel runs)")
    counts = commands.add_parser("counts", help="print the counts of the manifest (or of a shard)")
    counts.add_argument("--shard")
    joined = commands.add_parser("merge", help="add the shards' replays to the manifest")
    joined.add_argument("--shards", nargs="+", required=True)
    args = parser.parse_args(argv)
    if args.command == "download":
        return download(args)
    if args.command == "merge":
        return merge(args.shards)
    print_counts(load_json(shard_paths(args.shard)[0], {"acceptedReplayList": []}))
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
