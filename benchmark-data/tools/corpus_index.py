#!/usr/bin/env python3
"""The corpus index of Epic 27 (S01): every replay the bands may use, read from the files, with the facts the rules need.

Sources: the three corpus manifests, the inbox of hand-collected ladder replays (benchmark-data/raw-replays/epic27-inbox) and
the inbox of tournament replays (benchmark-data/raw-replays/epic27-pro-inbox: replay packs, read as pro games). Each
replay is read once (same content once) with sc2reader, the first PlayerStats sample included (starting workers).

    python3 benchmark-data/tools/corpus_index.py build     # writes benchmark-data/tmp/corpus-index.json (git-ignored: has toons)
    python3 benchmark-data/tools/corpus_index.py report    # writes benchmark-data/exports/corpus-index.md (counts only)

The rules are the maintainer's decisions of 2026-12-22 (prompts/epic27-clean-corpus-bands.md §0.2, prompts/epic27-stories.md S01).
Times are compared in game loops; the 4:00 limit is the one other corpus tools use (4 x 1344 loops).
"""

from __future__ import annotations

import argparse
import datetime
import hashlib
import json
import sys
from collections import Counter, defaultdict
from concurrent.futures import ProcessPoolExecutor
from pathlib import Path

TOOLS = Path(__file__).resolve().parent
ROOT = TOOLS.parents[1]
if str(TOOLS) not in sys.path:
    sys.path.insert(0, str(TOOLS))

import benchmark_bands as bb  # noqa: E402

INDEX = ROOT / "benchmark-data/tmp/corpus-index.json"
REPORT = ROOT / "benchmark-data/exports/corpus-index.md"
INBOX = ROOT / "benchmark-data/raw-replays/epic27-inbox"
PRO_INBOX = ROOT / "benchmark-data/raw-replays/epic27-pro-inbox"   # tournament packs: role "pro"
MANIFESTS = (("mmr-buckets", bb.MMR_MANIFEST), ("elite", bb.PRO_MANIFEST),
             ("tp-matchups", ROOT / "benchmark-data/manifests/replay-corpus-tp-matchups.json"))
SCHEMA = "epic27-corpus-index-v1"

FIRST_DATE = "2024-11-26"          # patch 5.0.14 (OQ-1 B)
MIN_LENGTH_LOOPS = 4 * 1344        # 4:00 game clock
MAX_MMR_GAP = 300                  # OQ-10
OFF_RACE_GAP = 400                 # the same account's other race this much higher: off-racing
STARTING_WORKERS = 12              # 5.0.16 (8 workers) is out; read from the game, not the build
SERVERS = ("Europe", "Americas")
RACES = ("Zerg", "Terran", "Protoss")

# The game client writes race names in its own language (seen: Russian). Unknown names are reported, never guessed.
RACE_NAMES = {"zerg": "Zerg", "terran": "Terran", "protoss": "Protoss", "random": "Random",
              "зерг": "Zerg", "зерги": "Zerg", "терран": "Terran", "терраны": "Terran", "протосс": "Protoss", "протоссы": "Protoss",
              "случайная": "Random", "случайно": "Random", "случайная раса": "Random"}

MATCHUPS = ["ZvT", "ZvP", "ZvZ", "TvZ", "TvT", "TvP", "PvZ", "PvT", "PvP"]
LEAGUES = ["Silver", "Gold", "Platinum", "Diamond", "Master", "GrandMaster"]


# ---------------------------------------------------------------------------------------------------------------- pure rules


def race_name(raw) -> str:
    """English race name, or None for a name not in RACE_NAMES."""
    return RACE_NAMES.get(str(raw or "").strip().lower())


def tier_of(mmr: int, server: str, leagues: dict) -> str:
    """League tier by the MMR-Ranges limits of the player's server: "Diamond 2", "GrandMaster" (above Master 1), "Bronze 3"."""
    for name in bb.TABLE_ROWS[1:]:
        low, high = leagues[name][server]
        if mmr >= low:
            return "GrandMaster" if name == "Master 1" and mmr >= high else name
    return "Bronze 3"


def league_of_tier(tier: str) -> str:
    return tier.split()[0]


def off_race_best(games: list) -> dict:
    """Highest MMR per (toon, race) over ladder player-games inside the window: the evidence for off-racing."""
    best = defaultdict(dict)
    for game in games:
        for player in game["players"]:
            if game["date"] >= FIRST_DATE and player.get("mmr") and player.get("race") in RACES:
                races = best[player["toon"]]
                races[player["race"]] = max(races.get(player["race"], 0), player["mmr"])
    return best


def off_race(me: dict, best: dict) -> bool:
    """True when the same account plays another race at least OFF_RACE_GAP higher. The player's own race does
    not count: a rating that falls below its own peak is still that player's level at the time of the game."""
    others = [mmr for race, mmr in best.get(me["toon"], {}).items() if race != me["race"]]
    return max(others or [0]) - me["mmr"] >= OFF_RACE_GAP


def ladder_reason(game: dict, me: dict, other: dict, best: dict) -> str:
    """Why a ladder player-game is left out, or None when it counts. The first rule that fails wins."""
    if game["type"] != "1v1" or not (me["human"] and other["human"]):
        return "not 1v1 between humans"
    if game["speed"] != "Faster":
        return "not Faster"
    if not game["ladder"]:
        return "not ladder"
    if game["startWorkers"] != [STARTING_WORKERS, STARTING_WORKERS]:
        return "not 12 starting workers"
    if game["date"] < FIRST_DATE:
        return "before 5.0.14"
    if game["lengthLoops"] < MIN_LENGTH_LOOPS:
        return "shorter than 4:00"
    if not me.get("mmr") or not other.get("mmr"):
        return "MMR missing"
    if me["server"] not in SERVERS:
        return "server %s" % me["server"]
    if me["random"] or other["random"]:
        return "Random"
    if me["race"] is None or other["race"] is None:
        return "race name unknown"
    if abs(me["mmr"] - other["mmr"]) > MAX_MMR_GAP:
        return "MMR gap above 300"
    if off_race(me, best):
        return "off-race"
    return None


def pro_reason(game: dict, me: dict, other: dict) -> str:
    """Pro games: tournaments without MMR; the worker, date, length and race rules still hold."""
    if game["type"] != "1v1":
        return "not 1v1 between humans"
    if game["startWorkers"] != [STARTING_WORKERS, STARTING_WORKERS]:
        return "not 12 starting workers"
    if game["date"] < FIRST_DATE:
        return "before 5.0.14"
    if game["lengthLoops"] < MIN_LENGTH_LOOPS:
        return "shorter than 4:00"
    if me["race"] is None or other["race"] is None:
        return "race name unknown"
    return None


def player_games(games: list) -> list:
    """One row per player of every game: matchup, cell, and the reason it is left out (None: it counts)."""
    best = off_race_best([g for g in games if g["role"] == "ladder"])
    rows = []
    for game in games:
        if len(game["players"]) != 2:
            continue
        for i, me in enumerate(game["players"]):
            other = game["players"][1 - i]
            reason = ladder_reason(game, me, other, best) if game["role"] == "ladder" else pro_reason(game, me, other)
            matchup = "%sv%s" % (me["race"][0], other["race"][0]) if me["race"] and other["race"] else None
            cohort = "pro" if game["role"] == "pro" else (league_of_tier(me["tier"]) if me.get("tier") else None)
            rows.append({"file": game["file"], "role": game["role"], "toon": me["toon"], "matchup": matchup, "cohort": cohort,
                         "tier": me.get("tier"), "server": me["server"], "mmr": me.get("mmr"), "date": game["date"],
                         "reason": reason})
    return rows


# ---------------------------------------------------------------------------------------------------------------- reading


def sources() -> list:
    """(source, role, absolute path) of every manifest and inbox replay; the pro inbox holds tournament games (role "pro")."""
    out = []
    for source, path in MANIFESTS:
        for entry in bb.manifest_entries(path):
            role = entry.get("role") or ("pro" if source == "elite" else "ladder")
            out.append((source, role, ROOT / entry["filePath"]))
    out += [("inbox", "ladder", path) for path in sorted(INBOX.glob("*.SC2Replay"))]
    out += [("pro-inbox", "pro", path) for path in sorted(PRO_INBOX.glob("*.SC2Replay"))]
    return out


def read_one(job: tuple) -> dict:
    source, role, path = job
    import matchup_corpus_builder as mcb  # sc2reader and its paths; imported in the worker process
    data = path.read_bytes()
    replay = mcb.sc2reader.load_replay(str(path), load_level=3, load_map=False)
    first = {}
    for event in replay.tracker_events:
        if type(event).__name__ == "PlayerStatsEvent":
            first.setdefault(event.pid, event.workers_active_count)
        if len(first) == len(replay.players):
            break
    snapshot = bb.load_snapshot()
    players = []
    for player in replay.players:
        init = getattr(player, "init_data", None) or {}
        mmr = int(init.get("scaled_rating") or 0) or None
        server = bb.REGIONS.get(str(getattr(player, "toon_handle", "") or "").split("-")[0])
        players.append({"name": player.name, "toon": getattr(player, "toon_handle", None), "server": server,
                        "race": race_name(player.play_race), "rawRace": player.play_race,
                        "random": race_name(getattr(player, "pick_race", "")) == "Random",
                        "human": bool(getattr(player, "is_human", False)), "mmr": mmr,
                        "highestLeague": init.get("highest_league"),
                        "tier": tier_of(mmr, server, snapshot["leagues"]) if mmr and server in bb.REGIONS.values() else None})
    return {"source": source, "role": role, "file": str(path.relative_to(ROOT)), "hash": hashlib.sha256(data).hexdigest(),
            "date": str(replay.date)[:10], "baseBuild": int(replay.base_build), "release": replay.release_string,
            "lengthLoops": int(replay.frames), "ladder": bool(getattr(replay, "is_ladder", False)), "type": replay.real_type,
            "speed": getattr(replay, "speed", None), "startWorkers": [first.get(p.pid) for p in replay.players], "players": players}


def build(output: Path) -> int:
    jobs = sources()
    games, failed, seen = [], [], set()
    with ProcessPoolExecutor(4) as pool:
        for job, result in zip(jobs, pool.map(_safe_read, jobs, chunksize=16)):
            if isinstance(result, str):
                failed.append({"file": str(job[2].relative_to(ROOT)), "error": result})
            elif result["hash"] not in seen:
                seen.add(result["hash"])
                games.append(result)
    output.parent.mkdir(parents=True, exist_ok=True)
    output.write_text(json.dumps({"schema": SCHEMA, "built": datetime.date.today().isoformat(), "games": games,
                                  "failed": failed}, ensure_ascii=False) + "\n", encoding="utf-8")
    print("%d replays read, %d same content skipped, %d failed -> %s" % (len(games), len(jobs) - len(games) - len(failed),
                                                                       len(failed), output.relative_to(ROOT)))
    for entry in failed:  # listed in the index and in the report's "unreadable" row; the bands go on without them
        sys.stderr.write("WARNING: unreadable, left out: %s (%s)\n" % (entry["file"], entry["error"].strip().splitlines()[-1][:120]))
    return 0


def _safe_read(job: tuple):
    try:
        return read_one(job)
    except Exception as error:  # a broken file: listed in the index, never silently dropped
        return "%s: %s" % (type(error).__name__, error)


# ---------------------------------------------------------------------------------------------------------------- report


def cell_table(rows: list) -> list:
    """Markdown rows: player-games / players / tiers present per matchup and league, counted rows only."""
    counted = [r for r in rows if r["reason"] is None and r["role"] == "ladder"]
    lines = ["| Matchup | " + " | ".join(LEAGUES) + " |", "|---|" + "---|" * len(LEAGUES)]
    for matchup in MATCHUPS:
        cells = []
        for league in LEAGUES:
            cell = [r for r in counted if r["matchup"] == matchup and r["cohort"] == league]
            tiers = len({r["tier"] for r in cell})
            eu = sum(r["server"] == "Europe" for r in cell)
            cells.append("%d / %d / %s / %d%% EU" % (len(cell), len({r["toon"] for r in cell}), tiers if league != "GrandMaster" else "-",
                                                    round(100 * eu / len(cell))) if cell else "0")
        lines.append("| %s | %s |" % (matchup, " | ".join(cells)))
    return lines


def report(index: Path, output: Path) -> int:
    data = json.loads(index.read_text(encoding="utf-8"))
    games, rows = data["games"], player_games(data["games"])
    lines = ["# Corpus index (Epic 27, S01)", "",
             "Written by `benchmark-data/tools/corpus_index.py report` from the index built %s. Counts only; the index with the "
             "players stays in `benchmark-data/tmp/`. Rules: prompts/epic27-stories.md S01." % data["built"], "",
             "## Replays", "", "| Source | Replays |", "|---|---:|"]
    lines += ["| %s | %d |" % (s, n) for s, n in sorted(Counter(g["source"] for g in games).items())]
    lines += ["| unreadable | %d |" % len(data["failed"]), "", "## Player-games left out", "", "| Reason | Ladder | Pro |", "|---|---:|---:|"]
    reasons = Counter((r["reason"], r["role"]) for r in rows if r["reason"])
    for reason in sorted({r for r, _ in reasons}, key=lambda r: -reasons[(r, "ladder")] - reasons[(r, "pro")]):
        lines.append("| %s | %d | %d |" % (reason, reasons[(reason, "ladder")], reasons[(reason, "pro")]))
    counted = [r for r in rows if r["reason"] is None]
    lines += ["| **counted** | **%d** | **%d** |" % (sum(r["role"] == "ladder" for r in counted), sum(r["role"] == "pro" for r in counted)),
              "", "## Ladder player-games that count", "",
              "Per cell: player-games / players / tiers present (of 3) / share from Europe.", ""]
    lines += cell_table(rows)
    pro = Counter(r["matchup"] for r in counted if r["role"] == "pro")
    lines += ["", "Pro player-games that count: " + ", ".join("%s %d" % (m, pro[m]) for m in MATCHUPS) + "."]
    unknown = Counter(p["rawRace"] for g in games for p in g["players"] if p["race"] is None)
    if unknown:
        lines += ["", "Race names not recognised: " + ", ".join("`%s` (%d)" % kv for kv in unknown.items()) + "."]
    output.parent.mkdir(parents=True, exist_ok=True)
    output.write_text("\n".join(lines) + "\n", encoding="utf-8")
    print("report -> %s" % output.relative_to(ROOT))
    return 0


def main(argv: list) -> int:
    parser = argparse.ArgumentParser(description=__doc__.split("\n\n")[0])
    sub = parser.add_subparsers(dest="command", required=True)
    sub.add_parser("build").add_argument("--output", type=Path, default=INDEX)
    rep = sub.add_parser("report")
    rep.add_argument("--index", type=Path, default=INDEX)
    rep.add_argument("--output", type=Path, default=REPORT)
    args = parser.parse_args(argv)
    return build(args.output) if args.command == "build" else report(args.index, args.output)


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
