#!/usr/bin/env python3
"""Epic 27, S06: outlier player-games of the corpus, for an alternative corpus in which they weigh a quarter.

Signals (maintainer, 2026-12-30: account history, macro far from the own MMR, weird games; prompts/epic27-stories.md S06):

- account history (sc2pulse_history.py, ladder games only), from the 1v1 teams of the game's season:
  ``provisional``  fewer than 20 games on the game's race in the season and none on it the season before;
  ``climbing``     the season's rating on that race 500 or more above the game's MMR;
  ``main-elsewhere`` another race of the character, or another character of the same Battle.net account, 700 or more above the
                   game's MMR in that season.
- ``macro-far`` (ladder games with 8 or more rated values): the median over the values of the level MMR (each key's median curve
  read backwards) 1,000 MMR or more above the game's own Europe-scale MMR. Upward only: among the climbing and main-elsewhere
  games 16 % pass it against 4 % of all games; the downward side tracked no account evidence (macro reads MMR to about +-800).
- weird games (both players, pro games too): ``short`` over before 7:00 on the game clock; ``idle`` a player gave no command in the
  last 60 s; ``one-sided`` 44 workers reached 4:00 or more apart, or by one player only, by 6:00, in a game of 8:00 or more
  (a looser 2:30 / any-time rule flagged a third of the Silver and Gold games: normal play there, not weird games).

Writes benchmark-data/exports/corpus-outlier-flags.json: {"<file stem>|<player>": [reasons]} (replay hashes and player names as the
committed dumps already have them; no account ids), which mmr_curve_writer.py curves reads. The macro levels come from curves of the
uncleaned corpus (built here into benchmark-data/tmp), so a rerun does not feed on its own result.
Usage: python3 benchmark-data/tools/sc2pulse_history.py fetch, then python3 benchmark-data/tools/corpus_outliers.py
"""

from __future__ import annotations

import csv
import json
import statistics
import sys
from collections import defaultdict
from pathlib import Path

TOOLS = Path(__file__).resolve().parent
sys.path.insert(0, str(TOOLS))
import corpus_weights as cw  # noqa: E402

ROOT = TOOLS.parents[1]
FLAGS = ROOT / "benchmark-data/exports/corpus-outlier-flags.json"
UNCLEANED = ROOT / "benchmark-data/tmp/uncleaned-curves.properties"
LOOPS_PER_SECOND = 22.4                     # the game clock (knowhow/time-management.md)
SHORT_LOOPS = int(7 * 60 * LOOPS_PER_SECOND)
IDLE_LOOPS = int(60 * LOOPS_PER_SECOND)
OPENING_GAP_LOOPS = int(240 * LOOPS_PER_SECOND)
FAST_44_LOOPS = int(6 * 60 * LOOPS_PER_SECOND)
LONG_GAME_LOOPS = int(8 * 60 * LOOPS_PER_SECOND)
PROVISIONAL_GAMES = 20
CLIMB_MMR = 500
ELSEWHERE_MMR = 700
MACRO_FAR_MMR = 1000
MACRO_MIN_KEYS = 8
FACTOR = 0.25                               # the weight a flagged player-game keeps


# ---------------------------------------------------------------------------------------------------------------- account history


def history_reasons(game: dict) -> list:
    """Reasons from one player-game of sc2pulse_history.py's output."""
    season = game.get("season")
    if season is None or game.get("character") is None:
        return []
    own = game.get("own", {})
    this = own.get(str(season), {})
    before = own.get(str(season - 1), {})
    race = game["race"]
    mmr = game["mmr"]
    reasons = []
    played, rating = this.get(race, [0, None])
    if played < PROVISIONAL_GAMES and before.get(race, [0, None])[0] == 0:
        reasons.append("provisional")
    if rating is not None and rating - mmr >= CLIMB_MMR:
        reasons.append("climbing")
    others = [values for other_race, values in this.items() if other_race != race]
    others += [values for character in game.get("others", []) for values in character.get(str(season), {}).values()]
    if any(values[1] is not None and values[1] - mmr >= ELSEWHERE_MMR for values in others):
        reasons.append("main-elsewhere")
    return reasons


# ---------------------------------------------------------------------------------------------------------------- weird games


def weird_reasons(rows: list) -> dict:
    """rows: [{stem, player, replayLoops, lastCmdLoop (or None), drones44 (or None)}] of the games' players -> {(stem, player): [reasons]}."""
    games = defaultdict(list)
    for row in rows:
        games[row["stem"]].append(row)
    out = defaultdict(list)
    for stem, players in games.items():
        length = max(row["replayLoops"] for row in players)
        reasons = []
        if length < SHORT_LOOPS:
            reasons.append("short")
        if any(row["lastCmdLoop"] is not None and row["lastCmdLoop"] < length - IDLE_LOOPS for row in players):
            reasons.append("idle")
        times = [row["drones44"] for row in players]
        if len(players) == 2:
            reached = [time for time in times if time is not None]
            if len(reached) == 2 and abs(reached[0] - reached[1]) >= OPENING_GAP_LOOPS:
                reasons.append("one-sided")
            elif len(reached) == 1 and reached[0] <= FAST_44_LOOPS and length >= LONG_GAME_LOOPS:
                reasons.append("one-sided")
        for row in players:
            if reasons:
                out[(stem, row["player"])] = list(reasons)
    return out


def read_weird_rows() -> list:
    exports = ROOT / "benchmark-data/exports"
    last_command = {}
    for name in ("sq-dump.csv", "sq-dump-tp.csv"):
        header = None
        with (exports / name).open(encoding="utf-8", newline="") as handle:
            for fields in csv.reader(handle):
                if fields and fields[0] == "#sq":
                    header = fields
                elif header and fields and fields[0] == "sq":
                    row = dict(zip(header, fields))
                    if row.get("lastCmdLoop"):
                        last_command[(cw.stem(row["file"]), row["player"])] = int(row["lastCmdLoop"])
    rows = []
    for name in ("milestone-times.csv", "milestone-times-tp.csv"):
        with (exports / name).open(encoding="utf-8", newline="") as handle:
            for row in csv.DictReader(handle):
                key = (cw.stem(row["file"]), row["player"])
                rows.append({"stem": key[0], "player": row["player"], "replayLoops": int(row["replayLoops"]),
                             "lastCmdLoop": last_command.get(key), "drones44": int(row["DRONES_44"]) if row["DRONES_44"] else None})
    return rows


# ---------------------------------------------------------------------------------------------------------------- macro far


def macro_level(levels: list):
    """The median of a game's level MMRs, or None with fewer than MACRO_MIN_KEYS values."""
    return statistics.median(levels) if len(levels) >= MACRO_MIN_KEYS else None


def macro_reasons(series: list, curves: dict) -> dict:
    """series: curve_inputs' [Series] (with the game of each value); curves: key -> (Curve of the median, higher)."""
    import mmr_curve as mc
    levels = defaultdict(list)
    own = {}
    for item in series:
        if item.key not in curves:
            continue
        median, higher = curves[item.key]
        low, high = median.xs[0], median.xs[-1]
        for obs, game in zip(item.games, item.ids):
            if obs.x is None:
                continue
            level, side = mc.level_mmr(median, obs.value, higher)
            levels[game].append(low if side < 0 else high if side > 0 else level)
            own[game] = obs.x
    out = {}
    for game, values in levels.items():
        level = macro_level(values)
        if level is not None and level - own[game] >= MACRO_FAR_MMR:
            out[game] = ["macro-far"]
    return out


def read_curves(path: Path) -> dict:
    import mmr_curve as mc
    props = {}
    for line in path.read_text(encoding="utf-8").splitlines():
        if line and not line.startswith("#") and "=" in line:
            key, value = line.split("=", 1)
            props[key] = value
    curves = {}
    for key in {k.rsplit(".", 1)[0] for k in props if k.endswith(".p50")}:
        xs = [float(v) for v in props[key + ".x"].split(",")]
        ys = [float(v) for v in props[key + ".p50"].split(",")]
        curves[key] = (mc.Curve(xs, ys, ys, [0.0] * len(xs)), props[key + ".higher"] == "true")
    return curves


# ---------------------------------------------------------------------------------------------------------------- all


def main() -> int:
    import curve_inputs as cin
    import mmr_curve_writer as writer
    flags = defaultdict(list)
    history = json.loads((ROOT / "benchmark-data/tmp/sc2pulse/history.json").read_text(encoding="utf-8"))
    for game in history["games"]:
        flags[tuple(game["game"])] += history_reasons(game)
    for game, reasons in weird_reasons(read_weird_rows()).items():
        flags[game] += reasons
    leagues = cin.bb.load_snapshot()["leagues"]
    series = cin.all_series(leagues, with_ids=True)
    writer.write_curves(UNCLEANED, UNCLEANED.with_suffix(".md"), writer.ROUNDS, None)
    for game, reasons in macro_reasons(series, read_curves(UNCLEANED)).items():
        flags[game] += reasons
    counted = {(cw.stem(row["file"]), row["name"]): row for row in cw.load_rows()}
    out = {"%s|%s" % game: sorted(set(reasons)) for game, reasons in flags.items() if reasons and game in counted
           and (counted[game]["role"] == "ladder" or set(reasons) & {"short", "idle", "one-sided"})}
    # pro games: only the weird-game flags (the account and MMR signals need a ladder MMR)
    out = {key: [r for r in reasons if counted[tuple(key.split("|", 1))]["role"] == "ladder" or r in ("short", "idle", "one-sided")]
           for key, reasons in out.items()}
    out = {key: reasons for key, reasons in out.items() if reasons}
    FLAGS.write_text(json.dumps(out, indent=0, sort_keys=True) + "\n", encoding="utf-8")
    by_cohort = defaultdict(lambda: [0, 0])
    for game, row in counted.items():
        by_cohort[row["cohort"]][1] += 1
        if "%s|%s" % game in out:
            by_cohort[row["cohort"]][0] += 1
    print("flagged %d of %d counted player-games" % (len(out), len(counted)), file=sys.stderr)
    for cohort, (flagged, total) in sorted(by_cohort.items()):
        print("  %-12s %4d of %4d (%.0f %%)" % (cohort, flagged, total, 100.0 * flagged / total), file=sys.stderr)
    return 0


if __name__ == "__main__":
    sys.exit(main())
