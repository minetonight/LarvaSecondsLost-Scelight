#!/usr/bin/env python3
"""Epic 27, S06: the ladder history of the corpus accounts, from SC2Pulse (https://sc2pulse.nephest.com/sc2, its public web API;
non-commercial use, credited in the report).

For every counted ladder player-game it fetches the 1v1 teams of the game's season and the season before, of the game's character
and of every other character of the same Battle.net account, and keeps per (character, season, race): games and rating. The
outlier tool (corpus_outliers.py) reads the result.

Rules (OQ-7, maintainer): corpus ladder accounts only; never the maintainer's own accounts (every toon under the SC2 accounts
folder, $SC2_ACCOUNTS, is left out); the toon handles and the answers stay in benchmark-data/tmp/sc2pulse/ (ignored by git), and
no committed file gets an id. Requests: batches, a generic client name, at most 2 per second and never past the rate-limit headers
(4 per second, burst 12 when written). Downloaded data is parsed as JSON only.

Usage:  python3 -I benchmark-data/tools/sc2pulse_history.py fetch   (cached: a second run sends nothing new)
"""

from __future__ import annotations

import datetime
import json
import os
import sys
import time
import urllib.error
import urllib.parse
import urllib.request
from collections import defaultdict
from pathlib import Path

TOOLS = Path(__file__).resolve().parent
sys.path.insert(0, str(TOOLS))
import corpus_weights as cw  # noqa: E402

ROOT = TOOLS.parents[1]
CACHE = ROOT / "benchmark-data/tmp/sc2pulse"
HISTORY = CACHE / "history.json"
API = "https://sc2pulse.nephest.com/sc2/api/"
AGENT = "larva-corpus-study/1.0"
BATCH = 150
MIN_INTERVAL = 0.5
REGIONS = {"Europe": "EU", "Americas": "US", "Korea": "KR"}
RACE_DIGITS = {"1": "Terran", "2": "Protoss", "3": "Zerg", "4": "Random"}

_last = [0.0]


def own_toons() -> set:
    """The maintainer's own toon handles: the account folders' names (never looked up)."""
    accounts = os.environ.get("SC2_ACCOUNTS")
    if not accounts or not Path(accounts).is_dir():
        raise SystemExit("set SC2_ACCOUNTS to the SC2 Accounts folder (knowhow/local-paths.md), so the maintainer's toons are left out")
    return {path.name for path in Path(accounts).glob("*/*-S2-*")}


def get(path: str, params: list, cache_name: str):
    """GET API + path with params [(name, value)], cached under CACHE/cache_name; politely paced."""
    target = CACHE / cache_name
    if target.exists():
        return json.loads(target.read_text(encoding="utf-8"))
    wait = MIN_INTERVAL - (time.monotonic() - _last[0])
    if wait > 0:
        time.sleep(wait)
    request = urllib.request.Request(API + path + "?" + urllib.parse.urlencode(params), headers={"User-Agent": AGENT})
    for attempt in range(5):
        try:
            with urllib.request.urlopen(request, timeout=60) as response:
                _last[0] = time.monotonic()
                body = response.read().decode("utf-8")
                if int(response.headers.get("RateLimit-Burst", "12")) < 3:
                    time.sleep(2)
                break
        except urllib.error.HTTPError as error:
            _last[0] = time.monotonic()
            if error.code in (429, 503) and attempt < 4:
                time.sleep(5 * (attempt + 1))
                continue
            raise
    data = json.loads(body)
    target.parent.mkdir(parents=True, exist_ok=True)
    target.write_text(json.dumps(data), encoding="utf-8")
    return data


def chunks(items: list, size: int = BATCH):
    for i in range(0, len(items), size):
        yield i // size, items[i:i + size]


def season_table() -> dict:
    """region -> [(start date, end date, pulse season)] from /seasons."""
    table = defaultdict(list)
    for season in get("seasons", [], "seasons.json"):
        start = datetime.date.fromisoformat(season["start"][:10])
        end = datetime.date.fromisoformat(season["end"][:10])
        table[season["region"]].append((start, end, season["pulseSeasonId"]))
    return table


def season_of(table: dict, region: str, date: str):
    day = datetime.date.fromisoformat(date[:10])
    for start, end, season in table.get(region, []):
        if start <= day < end:
            return season
    return None


def ladder_games(own: set) -> list:
    """The counted ladder player-games: (file stem, player, toon, race, MMR, region, season)."""
    index = json.loads(cw.ci.INDEX.read_text(encoding="utf-8"))["games"]
    facts = {}
    for game in index:
        for player in game["players"]:
            facts[(cw.stem(game["file"]), player["name"])] = (player.get("toon"), player.get("mmr"), game["date"])
    table = season_table()
    out = []
    for row in cw.load_rows():
        if row["role"] != "ladder" or row["server"] not in REGIONS:
            continue
        toon, mmr, date = facts[(cw.stem(row["file"]), row["name"])]
        if not toon or toon in own or not mmr:
            continue
        region = REGIONS[row["server"]]
        out.append({"game": [cw.stem(row["file"]), row["name"]], "toon": toon, "race": row["race"], "mmr": mmr, "region": region,
                    "date": date, "season": season_of(table, region, date)})
    return out


def fetch() -> int:
    own = own_toons()
    games = ladder_games(own)
    toons = sorted({game["toon"] for game in games})
    print("%d ladder player-games, %d accounts" % (len(games), len(toons)), file=sys.stderr)
    character_of, account_of = {}, {}
    for number, batch in chunks(toons):
        for entry in get("characters", [("toonHandle", ",".join(batch))], "characters-%03d.json" % number):
            member = entry["members"]
            character = member["character"]
            toon = "%d-S2-%d-%d" % ({"US": 1, "EU": 2, "KR": 3, "CN": 5}[character["region"]], character["realm"], character["battlenetId"])
            character_of[toon] = character["id"]
            if member.get("account") and member["account"].get("id") is not None:
                account_of[character["id"]] = member["account"]["id"]
    accounts = sorted(set(account_of.values()))
    linked = defaultdict(set)  # account -> character ids
    for number, batch in chunks(accounts):
        for entry in get("characters", [("accountId", ",".join(str(a) for a in batch))], "accounts-%03d.json" % number):
            character = entry["members"]["character"]
            if entry["members"].get("account") and character.get("id") is not None:
                linked[entry["members"]["account"]["id"]].add(character["id"])
    seasons = sorted({s for game in games if game["season"] for s in (game["season"], game["season"] - 1)})
    characters = sorted(set(character_of.values()) | {c for ids in linked.values() for c in ids})
    teams = defaultdict(dict)  # character -> season -> race -> [games, rating]
    for season in seasons:
        for number, batch in chunks(characters):
            for team in get("character-teams", [("characterId", ",".join(str(c) for c in batch)), ("queue", "LOTV_1V1"), ("season", season)],
                            "teams-s%03d-%03d.json" % (season, number)):
                race = RACE_DIGITS.get(team.get("legacyId", "").split(".")[-1])
                for member in team.get("members", []):
                    character = member["character"]["id"]
                    played = team.get("wins", 0) + team.get("losses", 0) + team.get("ties", 0)
                    teams[character].setdefault(str(team["season"]), {})[race] = [played, team.get("rating")]
    history = {"source": "SC2Pulse, https://sc2pulse.nephest.com/sc2", "fetched": datetime.date.today().isoformat(), "games": []}
    for game in games:
        character = character_of.get(game["toon"])
        account = account_of.get(character)
        others = sorted((linked.get(account, set()) - {character}) if account is not None else set())
        history["games"].append(dict(game, character=character, own=teams.get(character, {}),
                                     others=[teams.get(other, {}) for other in others]))
    HISTORY.write_text(json.dumps(history), encoding="utf-8")
    found = sum(1 for game in history["games"] if game["character"] is not None)
    print("wrote %s: %d player-games, %d with a character, %d seasons" % (HISTORY.relative_to(ROOT), len(games), found, len(seasons)),
          file=sys.stderr)
    return 0


if __name__ == "__main__":
    if sys.argv[1:] != ["fetch"]:
        raise SystemExit(__doc__)
    sys.exit(fetch())
