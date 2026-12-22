"""Reads the production dump (LarvaProductionDumpCli --players-only) and turns it into metric values (Epic 23, S14 and S19).

One value per player-game, metric and window. The windows are the phases (EARLY, MID, LATE, END), the first six and seven
minutes (TO6MIN, TO7MIN) and the whole game (GAME). Values are plain numbers: shares 0..1, energy per townhall per minute,
waits in game loops, capacity as a ratio of income. `production_bands.py` ranks them (research) and writes the bands (bands).
"""

from __future__ import annotations

import csv
from collections import namedtuple
from pathlib import Path

# A game clock minute in game loops (22.4 loops per second). Only the tools use it; the module goes through LarvaGameClock.
LOOPS_PER_MINUTE = 1344
# Epic 23 F-23 / S14: games shorter than 4:00 for the T/P player are left out (the multi analysis's minimum length).
MIN_END_LOOP = 4 * LOOPS_PER_MINUTE
# The TO6MIN window counts only when the game lasts until 6:00 plus a worker's train time (12 s), so a worker in training at
# 6:00 has its birth (a unit without a birth is not production, S14). An SCV or probe trains 272 loops.
TO6MIN_END_LOOP = int(372 * 22.4 + 0.5)  # LarvaProductionBenchmarkRatingFormatter.TO6MIN_RANKED_FROM_LOOP
TO7MIN_END_LOOP = int(432 * 22.4 + 0.5)
# 5.0.16 (F-8) starts with 8 workers: its games stay out of the bands (OQ-18). The corpus has none; the goldens do.
FIRST_EIGHT_WORKER_BUILD = 97364  # 5.0.16's first base build; 97425 until 2026-12-16 (Epic 24 found 8 workers at 97364)
FIRST_TWELVE_AGAIN_BUILD = 98310  # 5.0.17 starts with 12 workers again (Epic 27); the corpus index reads the workers per game
PHASES = ["EARLY", "MID", "LATE"]
RACES = {"TERRAN": "Terran", "PROTOSS": "Protoss"}
BUCKETS = {"TERRAN": "TVZ", "PROTOSS": "PVZ"}
# Epic 24 (E24-S04): a player-game's bucket comes from the list's matchup column (the player's view: TvP for the Terran of a TvP); a
# dump without one (--replays) falls back to the race's XvZ bucket.
BUCKET_OF_MATCHUP = {"TvZ": "TVZ", "PvZ": "PVZ", "TvT": "TVT", "TvP": "TVP", "PvT": "PVT", "PvP": "PVP"}
XVZ_BUCKETS = ("TVZ", "PVZ")

Game = namedtuple("Game", "file player league role race end build stopped uptime skill game matchup", defaults=(None,))


def bucket_of(game: Game) -> str:
    return BUCKET_OF_MATCHUP.get(game.matchup) or BUCKETS[game.race]


def _number(text: str):
    return float(text) if text not in ("", None) else None


def load(path: Path) -> list:
    """The player-games of a dump, each with its uptime and skill lines per window and its skillgame line."""
    heads, players, uptime, skill, game = {}, {}, {}, {}, {}
    with path.open(encoding="utf-8") as handle:
        for row in csv.reader(handle):
            if not row:
                continue
            if row[0].startswith("#"):
                if row[0][1:] in ("player", "uptime", "skill", "skillgame"):
                    heads[row[0][1:]] = row[1:]
                continue
            fields = dict(zip(heads[row[0]], row[1:]))
            key = (fields["file"], fields["player"])
            if row[0] == "player":
                players[key] = fields
            elif row[0] == "skillgame":
                game[key] = fields
            elif row[0] == "uptime":
                uptime.setdefault(key, {})[fields["window"]] = fields
            elif row[0] == "skill":
                skill.setdefault(key, {})[fields["window"]] = fields
    games = []
    for key, fields in players.items():
        games.append(Game(key[0], key[1], fields["league"], fields["role"], fields["race"], int(fields["endLoop"]),
                          fields["baseBuild"], fields["decodingStoppedEarly"] == "true", uptime.get(key, {}), skill.get(key, {}),
                          game.get(key, {}), fields.get("matchup")))
    return games


def kept(games: list) -> tuple:
    """(games of at least MIN_END_LOOP outside the 8-worker builds of 5.0.16, number left out)."""
    long_enough = [g for g in games if g.end >= MIN_END_LOOP
                   and not FIRST_EIGHT_WORKER_BUILD <= int(g.build) < FIRST_TWELVE_AGAIN_BUILD]
    return long_enough, len(games) - len(long_enough)


def window_counts(game: Game, window: str) -> bool:
    """False for TO6MIN and TO7MIN when the game ends too early for the window."""
    if window == "TO6MIN":
        return game.end >= TO6MIN_END_LOOP
    if window == "TO7MIN":
        return game.end >= TO7MIN_END_LOOP
    return True


def ratio(game: Game, window: str, busy: str, available: str):
    line = game.uptime.get(window)
    if not line or not window_counts(game, window):
        return None
    total = int(line[available])
    return int(line[busy]) / total if total > 0 else None


ENERGY_COLUMNS = ("energyWait", "mainAbilityWait", "mainAbilityShare")


def army_gap(game: Game, window: str):
    """The army production gap in loops (2026-12-19): capped idle loops / idle stretches; 0 without one, none without army production."""
    line = game.uptime.get(window)
    if not line or not window_counts(game, window) or "armyGaps" not in line or int(line["armyAvailable"]) <= 0:
        return None
    gaps = int(line["armyGaps"])
    return int(line["armyGapLoops"]) / gaps if gaps > 0 else 0.0


def skill_value(game: Game, window: str, column: str):
    """A skill line's value; the energy values are none for a game whose game events stop early (F-19)."""
    if game.stopped and column in ENERGY_COLUMNS:
        return None
    line = game.skill.get(window)
    if not line or not window_counts(game, window):
        return None
    return _number(line[column])


def energy_missed_rate(game: Game, window: str):
    """Energy missed per townhall per minute (3.5); none for a game whose game events stop early (F-19)."""
    line = game.skill.get(window)
    if game.stopped or not line or not window_counts(game, window) or not line.get("townhallLoops"):
        return None
    loops = int(line["townhallLoops"])
    return float(line["energyMissed"]) / (loops / LOOPS_PER_MINUTE) if loops > 0 else None


def game_value(game: Game, column: str):
    return _number(game.game.get(column, ""))


def supply_value(game: Game, column: str):
    """Army supply at a minute; the dump writes the fixed-point supply already formatted (e.g. 24 or 24.5)."""
    return _number(game.game.get(column, ""))


# name -> (label, value(game, window), higher is better (None: two-sided), races, windows, kind)
# kind: "base" (3.2 to 3.5 values the phase table shows), "pick" (P1 to P5), "variant" (a pick's variant), "candidate" (3.11).
Metric = namedtuple("Metric", "name label value higher races windows kind")
BOTH = ("TERRAN", "PROTOSS")
TERRAN = ("TERRAN",)
PROTOSS = ("PROTOSS",)
GAME_WINDOW = ["GAME"]


def _metrics() -> list:
    return [
        Metric("workerprod", "Worker production", lambda g, w: ratio(g, w, "workerBusy", "workerAvailable"), True, BOTH, PHASES, "base"),
        Metric("p1uptime6", "P1 CC/Nexus uptime 0:00-6:00", lambda g, w: ratio(g, "TO6MIN", "workerBusy", "workerAvailable"), True, BOTH,
               ["TO6MIN"], "pick"),
        Metric("p1uptime7", "P1 variant: 0:00-7:00", lambda g, w: ratio(g, "TO7MIN", "workerBusy", "workerAvailable"), True, BOTH, ["TO7MIN"],
               "variant"),
        Metric("armyprod", "Army production", lambda g, w: ratio(g, w, "armyBusy", "armyAvailable"), True, BOTH, PHASES, "base"),
        Metric("armyuptime", "Army uptime over the game", lambda g, w: ratio(g, "GAME", "armyBusy", "armyAvailable"), True, BOTH, GAME_WINDOW,
               "base"),
        Metric("armygap", "Army production gap [loops]", army_gap, False, BOTH, PHASES, "candidate"),
        Metric("armygapgame", "Army production gap over the game [loops]", lambda g, w: army_gap(g, "GAME"), False, BOTH, GAME_WINDOW,
               "candidate"),
        Metric("reactor", "Reactor slots", lambda g, w: ratio(g, w, "reactorBusy", "reactorAvailable"), True, TERRAN, PHASES, "base"),
        Metric("energymissed", "Energy missed / th / min", energy_missed_rate, False, BOTH, PHASES, "base"),
        Metric("groupidle", "P4 Group all-idle", lambda g, w: ratio(g, w, "groupAllIdle", "groupAvailable"), False, BOTH, PHASES, "pick"),
        Metric("mulewait", "P3 MULE wait (any cast)", lambda g, w: skill_value(g, w, "energyWait"), False, TERRAN, PHASES, "pick"),
        Metric("mulewaitonly", "P3 variant: MULE-only wait", lambda g, w: skill_value(g, w, "mainAbilityWait"), False, TERRAN, PHASES,
               "variant"),
        Metric("chronowait", "Chrono wait", lambda g, w: skill_value(g, w, "energyWait"), False, PROTOSS, PHASES, "candidate"),
        Metric("chronoeff", "P2 Chrono efficiency", lambda g, w: skill_value(g, w, "chronoEfficiency"), True, PROTOSS, PHASES, "pick"),
        Metric("chronoeffnores", "P2 variant: without research", lambda g, w: skill_value(g, w, "chronoEfficiencyNoResearch"), True, PROTOSS,
               PHASES, "variant"),
        Metric("capacity", "P5 Production capacity (ratio)", lambda g, w: skill_value(g, w, "capacity"), None, BOTH, PHASES, "pick"),
        Metric("capacityarmy", "P5 variant: army only (ratio)", lambda g, w: skill_value(g, w, "capacityArmyOnly"), None, BOTH, PHASES,
               "variant"),
        Metric("pauses1", "P1 variant: pauses >= 1 s, 0:00-6:00", lambda g, w: skill_value(g, "TO6MIN", "pauses1s"), False, BOTH, ["TO6MIN"],
               "variant"),
        Metric("pauses2", "P1 variant: pauses >= 2 s, 0:00-6:00", lambda g, w: skill_value(g, "TO6MIN", "pauses2s"), False, BOTH, ["TO6MIN"],
               "variant"),
        Metric("pauses5", "P1 variant: pauses >= 5 s, 0:00-6:00", lambda g, w: skill_value(g, "TO6MIN", "pauses5s"), False, BOTH, ["TO6MIN"],
               "variant"),
        Metric("sq", "Spending quotient", lambda g, w: skill_value(g, w, "spendingQuotient"), True, BOTH, PHASES, "candidate"),
        Metric("unspent", "Unspent resources", lambda g, w: skill_value(g, w, "unspent"), False, BOTH, PHASES, "candidate"),
        Metric("third", "Third townhall time [loops]", lambda g, w: game_value(g, "thirdTownhallLoop"), False, BOTH, GAME_WINDOW, "candidate"),
        Metric("townhalls6", "Townhalls at 6:00", lambda g, w: game_value(g, "townhallsAt6Min") if g.end >= TO6MIN_END_LOOP else None, True,
               BOTH, GAME_WINDOW, "candidate"),
        Metric("army6", "Army supply at 6:00", lambda g, w: supply_value(g, "armySupply6"), True, BOTH, GAME_WINDOW, "candidate"),
        Metric("army8", "Army supply at 8:00", lambda g, w: supply_value(g, "armySupply8"), True, BOTH, GAME_WINDOW, "candidate"),
        Metric("army10", "Army supply at 10:00", lambda g, w: supply_value(g, "armySupply10"), True, BOTH, GAME_WINDOW, "candidate"),
    ]


METRICS = _metrics()
BY_NAME = {metric.name: metric for metric in METRICS}
