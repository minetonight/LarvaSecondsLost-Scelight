#!/usr/bin/env python3
"""Epic 27, S03: the eligible player-games of the corpus index, their weights, weighted medians and the failing-cell error.

Shared by the five band tools. The rules (prompts/epic27-clean-corpus-bands.md 3.1, 3.2, OQ-4 to OQ-6, OQ-9, OQ-11):

- A player-game counts when ``corpus_index.player_games`` gives no reason against it (1v1 ladder between humans, Faster, 12 starting
  workers, from 5.0.14, 4:00 or longer, MMR gap 300 or less, no off-racing, Europe or Americas). Pro games: the Zerg pro tier is
  Serral, Reynor, Lambo and Solar; the Terran and Protoss pro tier is every T/P player of the elite corpus (as in 4.3).
- Weights, per cell of the tool (a tool chooses its cell: league and matchup, league only, ...): every league tier present counts the
  same (GM has no tiers), one player at most 10 %, one server at most 65 %; in the Zerg pro cell each of the four pros a quarter.
- A cell is usable when its effective sample size ``(sum w)^2 / sum w^2`` is at least 20 and the caps hold. Otherwise the band tool
  stops and lists every failing cell (OQ-11: no merging, no n/a).

No identities in the output of this module: rows carry the player name only to join the dumps, which already hold it.
"""

from __future__ import annotations

import json
import sys
from collections import defaultdict
from pathlib import Path

TOOLS = Path(__file__).resolve().parent
sys.path.insert(0, str(TOOLS))

import corpus_index as ci  # noqa: E402

PLAYER_CAP = 0.10                 # OQ-4: one player at most 10 % of a cell
SERVER_CAP = 0.65                 # OQ-5: one server at most 65 % of a cell
MIN_EFFECTIVE = 20.0              # 3.2: the effective sample size of a usable cell
ZERG_PROS = ("Serral", "Reynor", "Lambo", "Solar")   # OQ-9: a quarter each
CLAN_PREFIXES = ("Liquid", "Falcons", "VIT", "ENCE", "Team", "BASILISK", "Shopify", "DPG", "Gen.G", "ONSYDE")
ROUNDS = 200
TOLERANCE = 1e-6


class CellError(Exception):
    """One or more cells fail the rules; the message lists every one of them (OQ-11)."""

    def __init__(self, failures: list):
        self.failures = failures
        super().__init__("%d cell(s) fail the corpus rules, no bands written:\n%s" % (
            len(failures), "\n".join("  %s: %s" % (cell, reason) for cell, reason in failures)))


# ---------------------------------------------------------------------------------------------------------------- rows


def pro_name(name: str) -> str:
    """The pro's name without a clan prefix: FalconsSolar -> Solar, LiquidClem -> Clem, VITmaru -> maru."""
    for prefix in CLAN_PREFIXES:
        if name.startswith(prefix) and len(name) > len(prefix):
            return name[len(prefix):]
    return name


def is_pro_row(race: str, name: str) -> bool:
    """Zerg: the four pros of OQ-9 only; Terran and Protoss: every player of the elite corpus (as in 4.3)."""
    return race != "Zerg" or pro_name(name) in ZERG_PROS


def eligible_rows(games: list) -> list:
    """Every player-game that counts: file, name, race, matchup, cohort (league or "pro"), tier, server and person (the weight unit)."""
    names = {}
    releases = {}
    for game in games:
        releases[game["file"]] = game.get("release") or "?"
        for player in game["players"]:
            names[(game["file"], player["toon"])] = (player["name"], player["race"])
    rows = []
    for row in ci.player_games(games):
        if row["reason"] is not None or row["matchup"] is None or row["cohort"] is None:
            continue
        name, race = names[(row["file"], row["toon"])]
        if row["role"] == "pro" and not is_pro_row(race, name):
            continue
        person = pro_name(name) if row["role"] == "pro" else row["toon"]
        rows.append({"file": row["file"], "name": name, "race": race, "matchup": row["matchup"], "cohort": row["cohort"],
                     "tier": row["tier"] if row["role"] == "ladder" else None, "server": row["server"], "person": person,
                     "role": row["role"], "release": releases[row["file"]]})
    return rows


def load_rows(index: Path = ci.INDEX) -> list:
    data = json.loads(index.read_text(encoding="utf-8"))
    return eligible_rows(data["games"] if isinstance(data, dict) else data)


# ---------------------------------------------------------------------------------------------------------------- weights


def _shares(rows: list, weights: list, key) -> dict:
    shares = defaultdict(float)
    for row, weight in zip(rows, weights):
        shares[key(row)] += weight
    return shares


def _even_groups(rows: list, weights: list, key) -> list:
    """Every group of the key gets the same total; rows keep their ratios inside a group."""
    totals = _shares(rows, weights, key)
    target = 1.0 / len(totals)
    return [weight * target / totals[key(row)] if totals[key(row)] > 0 else 0.0 for row, weight in zip(rows, weights)]


def _cap(rows: list, weights: list, key, cap: float) -> list:
    """Water filling: no group of the key above the cap; the excess goes to the others in proportion. Total stays 1."""
    weights = list(weights)
    fixed = set()
    for _ in range(len(rows) + 1):
        shares = _shares(rows, weights, key)
        over = {group for group, share in shares.items() if share > cap + TOLERANCE and group not in fixed}
        if not over:
            break
        fixed |= over
        free = sum(share for group, share in shares.items() if group not in fixed)
        room = 1.0 - cap * len(fixed)
        if free <= 0 or room <= 0:
            return weights  # infeasible: the check reports it
        weights = [weight * cap / shares[key(row)] if key(row) in fixed else weight * room / free for row, weight in zip(rows, weights)]
    return weights


def cell_weights(rows: list, pro_quarters: bool = False) -> list:
    """Weights of one cell's rows, summing to 1: equal tiers (or equal pros), player and server caps; alternated until stable."""
    if not rows:
        return []
    weights = [1.0 / len(rows)] * len(rows)
    if pro_quarters:
        return _even_groups(rows, weights, lambda row: row["person"])
    tiers = {row["tier"] for row in rows}
    has_tiers = None not in tiers and len(tiers) > 1
    for _ in range(ROUNDS):
        before = weights
        if has_tiers:
            weights = _even_groups(rows, weights, lambda row: row["tier"])
        weights = _cap(rows, weights, lambda row: row["person"], PLAYER_CAP)
        weights = _cap(rows, weights, lambda row: row["server"], SERVER_CAP)
        if max(abs(a - b) for a, b in zip(before, weights)) < TOLERANCE * TOLERANCE:
            break
    return weights


def effective_size(weights: list) -> float:
    total = sum(weights)
    square = sum(weight * weight for weight in weights)
    return total * total / square if square > 0 else 0.0


def cell_problem(rows: list, weights: list, pro_quarters: bool = False) -> str:
    """None for a usable cell, else why not (the effective size first, then the caps)."""
    if not rows:
        return "no games"
    size = effective_size(weights)
    if size < MIN_EFFECTIVE:
        return "effective size %.1f below %d (%d player-games, %d players)" % (
            size, MIN_EFFECTIVE, len(rows), len({row["person"] for row in rows}))
    if pro_quarters:
        missing = [pro for pro in ZERG_PROS if pro not in {row["person"] for row in rows}]
        return "no games of %s" % ", ".join(missing) if missing else None
    player = max(_shares(rows, weights, lambda row: row["person"]).values())
    if player > PLAYER_CAP + 1e-3:
        return "one player holds %.0f %% (at most %.0f %%; %d players)" % (
            100 * player, 100 * PLAYER_CAP, len({row["person"] for row in rows}))
    server = max(_shares(rows, weights, lambda row: row["server"]).values())
    if server > SERVER_CAP + 1e-3:
        return "one server holds %.0f %% (at most %.0f %%)" % (100 * server, 100 * SERVER_CAP)
    tiers = _shares(rows, weights, lambda row: row["tier"])
    if None not in tiers and len(tiers) > 1 and max(tiers.values()) - min(tiers.values()) > 1e-3:
        return "tiers not even after the caps (%s)" % ", ".join("%s %.0f %%" % (t, 100 * s) for t, s in sorted(tiers.items()))
    return None


def weigh(rows: list, cell_of) -> tuple:
    """({(file stem, name): weight inside its cell}, {cell: problem}) for the tool's cells; cell_of(row) -> cell or None (not used)."""
    cells = defaultdict(list)
    for row in rows:
        cell = cell_of(row)
        if cell is not None:
            cells[cell].append(row)
    weights, problems = {}, {}
    for cell, cell_rows in sorted(cells.items()):
        pro_quarters = all(row["cohort"] == "pro" and row["race"] == "Zerg" for row in cell_rows)
        cell_w = cell_weights(cell_rows, pro_quarters)
        problem = cell_problem(cell_rows, cell_w, pro_quarters)
        if problem:
            problems[cell] = problem
        for row, weight in zip(cell_rows, cell_w):
            weights[(stem(row["file"]), row["name"])] = weight
    return weights, problems


def require(problems: dict, cells: list) -> None:
    """Raises CellError listing every cell of ``cells`` with a problem (OQ-11: stop, do not proceed)."""
    failures = [(cell, problems[cell]) for cell in cells if cell in problems]
    if failures:
        raise CellError(failures)


def stem(file: str) -> str:
    return Path(file).name.split(".")[0]


# ---------------------------------------------------------------------------------------------------------------- medians


def weighted_quantile(values: list, weights: list, q: float) -> float:
    """The weighted q-quantile: the value where the cumulative weight reaches q of the total; halfway on an exact tie (as median)."""
    pairs = sorted((value, weight) for value, weight in zip(values, weights) if weight > 0)
    if not pairs:
        raise ValueError("no weighted values")
    total = sum(weight for _, weight in pairs)
    target = q * total
    cumulative = 0.0
    for i, (value, weight) in enumerate(pairs):
        cumulative += weight
        if abs(cumulative - target) <= TOLERANCE * total and i + 1 < len(pairs):
            return (value + pairs[i + 1][0]) / 2.0
        if cumulative > target:
            return value
    return pairs[-1][0]


def weighted_median(values: list, weights: list) -> float:
    return weighted_quantile(values, weights, 0.5)


# ---------------------------------------------------------------------------------------------------------------- band tools

LEAGUE_COHORTS = ("Silver", "Gold", "Platinum", "Diamond", "Master", "GrandMaster")   # a cell: one of these in one matchup
PRO = "pro"
RACE_BY_INITIAL = {"Z": "Zerg", "T": "Terran", "P": "Protoss"}


def required_cells(races: tuple) -> list:
    """The cells of the races' matchups that must pass (OQ-11): silver to GM, and pro apart."""
    return [(matchup, cohort) for matchup in ci.MATCHUPS if RACE_BY_INITIAL[matchup[0]] in races
            for cohort in LEAGUE_COHORTS + (PRO,)]


def tool_rows(races: tuple, index: Path = ci.INDEX) -> list:
    """The eligible rows of the races' players in the cells (bronze is not a cell)."""
    return [row for row in load_rows(index) if row["race"] in races and row["cohort"] in LEAGUE_COHORTS + (PRO,)]


def tool_weights(races: tuple, index: Path = ci.INDEX) -> dict:
    """{(file stem, player name): weight in its (matchup, league) cell}; raises CellError when a required cell fails (OQ-11)."""
    weights, problems = weigh(tool_rows(races, index), lambda row: (row["matchup"], row["cohort"]))
    require(problems, required_cells(races))
    return weights


def list_line(row: dict) -> str:
    """The list format of the dump CLIs: replay, player, cohort, matchup."""
    return "${REPO}/%s\t%s\t%s\t%s" % (row["file"], row["name"], row["cohort"], row["matchup"])


def run_checked(command) -> int:
    """Runs a band tool command; a CellError is printed and exits 2 (the tool stops, OQ-11)."""
    try:
        return command()
    except CellError as error:
        sys.stderr.write("ERROR: %s\n" % error)
        return 2
