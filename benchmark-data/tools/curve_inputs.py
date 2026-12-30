"""Epic 27 S12: the player-games of every rated key of the five band tools, with each game's MMR, for the MMR curves.

A key is rated when today's band file of its tool holds it (the tools' rules decide, unchanged). Every value comes from the tool's own
reader over the tool's own dump, with the corpus weights of S03, so a curve sees the same player-games, values and weights as the
tool's bands. The larva and milestone readers keep only (value, weight): they get weights that remember their player-game
(``GameWeight``), so the game of every value is known without a second reader.

S10 (statistical review F5): the game's outcome moves some values (Late larva, SQ; winners float larva while ahead), and the
corpus is not even (ladder Zerg 47 % wins, pro rows 65 %). Inside every key's league cohort and the pro cohort, wins and losses
therefore weigh half each (``balance_outcomes``); a cohort with only wins or only losses, and ties or unknown results, keep their
weights. It is applied to every key: where the outcome does not move a value, the balance changes nothing that matters.

Keys carry their tool's prefix: ``larva.spawned.EARLY``, ``milestone.DRONES_44.ALL``, ``supply.PREVENTIVE_OVERLORDS.ZVP``,
``production.workerprod.TVZ.EARLY``, ``sq.sq.ZVP``. Values are in the band file's unit (supply and production shares per mille).
"""
from __future__ import annotations

import csv
import json
import sys
from collections import defaultdict, namedtuple
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import benchmark_bands as bb  # noqa: E402
import capacity_bands as cb  # noqa: E402
import corpus_index as ci  # noqa: E402
import corpus_weights as cw  # noqa: E402
import milestone_bands as mb  # noqa: E402
import mmr_curve as mc  # noqa: E402
import production_band_writer as pbw  # noqa: E402
import production_dump as pd  # noqa: E402
import sq_bands as sq  # noqa: E402
import supply_bands as sb  # noqa: E402

EXPORTS = bb.ROOT / "benchmark-data/exports"
DUMPS = {
    "larva": [EXPORTS / "phase-rates.csv"],
    "milestone": [EXPORTS / "milestone-times.csv", EXPORTS / "milestone-times-tp.csv"],
    "supply": [EXPORTS / "supply-blocks.csv", EXPORTS / "supply-blocks-tp.csv"],
    "production": [EXPORTS / "production-dump.csv"],
    "sq": [EXPORTS / "sq-dump.csv", EXPORTS / "sq-dump-tp.csv"],
}
BAND_FILES = {"larva": bb.BANDS_FILE, "milestone": mb.BANDS_FILE, "supply": sb.BANDS_FILE, "production": pbw.BANDS_FILE,
              "sq": sq.BANDS_FILE}
TP = ("Terran", "Protoss")

# One player-game of a key: its index row's facts and its value. x: Europe-scale MMR (ladder games), None for pro games.
Obs = namedtuple("Obs", "x value weight person cell cohort")
Series = namedtuple("Series", "key higher games ids", defaults=(None,))  # ids: each game's (file stem, player), when asked


class GameWeight(float):
    """A corpus weight that remembers its player-game (file stem, player name)."""

    def __new__(cls, weight: float, game: tuple):
        obj = float.__new__(cls, weight)
        obj.game = game
        return obj


def tagged(weights: dict) -> dict:
    return {game: GameWeight(weight, game) for game, weight in weights.items()}


def rated_keys(band_file: Path) -> list:
    """The keys of a band file in file order (comments and the capacity targets are not bands)."""
    keys = []
    for line in band_file.read_text(encoding="utf-8").splitlines():
        if line and not line.startswith("#") and "=" in line and not line.startswith(pbw.TARGET_KEY + ".") \
                and not line.startswith(cb.TARGET + "."):
            keys.append(line.split("=", 1)[0])
    return keys


# ---------------------------------------------------------------------------------------------------------------- per tool
# Each returns {key without prefix: (higher is better, [(value, (file stem, player), weight)])}.


def _from_tagged(pairs: list) -> list:
    return [(value, weight.game, float(weight)) for value, weight in pairs]


def larva_values(weights: dict) -> dict:
    tags = tagged(weights)
    values, _ = bb.read_rates(DUMPS["larva"][0], tags)
    out = {}
    for metric, (prefix, higher) in bb.METRICS.items():
        for phase in bb.PHASES:
            pairs = [pair for cohort, _ in bb.COHORTS for pair in values.get((metric, phase, cohort), [])]
            out["%s.%s" % (prefix, phase)] = (higher, _from_tagged(pairs))
    out.update(capacity_values(tags))
    return out


def capacity_targets(band_file: Path) -> dict:
    """phase -> the capacity target of the band file, per mille (Epic 30): only phases that pass the rated-set rule have one."""
    targets = {}
    for line in band_file.read_text(encoding="utf-8").splitlines():
        if line.startswith(cb.TARGET + "."):
            key, value = line.split("=", 1)
            targets[key.split(".", 1)[1]] = float(value)
    return targets


def capacity_values(tags: dict) -> dict:
    """Epic 30: ``capacitydist.<PHASE>``, the distance from the band file's target per mille (lower is better), as the module reads it."""
    targets = capacity_targets(bb.BANDS_FILE)
    rows = cb.read(DUMPS["larva"][0], lambda row: tags.get((Path(row["file"]).name.split(".")[0], row["player"])))
    out = {}
    for phase, target in targets.items():
        out["%s.%s" % (cb.DISTANCE, phase)] = (False, [(abs(ratio * 1000.0 - target), weight.game, float(weight))
                                                      for _, _, ratio, weight in rows.get(phase, [])])
    return out


def milestone_values(weights: dict) -> dict:
    milestones, reached, _, _ = mb.read_times(DUMPS["milestone"][0], DUMPS["milestone"][1], tagged(weights))
    out = {}
    for milestone in milestones:
        for bucket in mb.BUCKETS:
            pairs = [pair for cohort, _ in bb.COHORTS for pair in reached.get((milestone, bucket, cohort), [])]
            out["%s.%s" % (milestone, bucket)] = (False, _from_tagged(pairs))
    return out


def supply_values(weights: dict) -> dict:
    """The preventive share of every game with a block-ending provider, per mille. Its weight is the corpus weight times the game's
    block-ending providers: the weighted mean of the shares is then the tool's pooled share."""
    rows = [row for dump in DUMPS["supply"] for row in sb.read_players(dump) if (cw.stem(row["file"]), row["player"]) in weights]
    out = {}
    for row in rows:
        if row["blockEndingProviders"] <= 0:
            continue
        game = (cw.stem(row["file"]), row["player"])
        share = 1000.0 * row["preventiveProviders"] / row["blockEndingProviders"]
        for bucket in sb.buckets_of(row):
            key = "%s.%s" % (sb.METRICS.get(bucket, sb.METRIC), bucket)
            out.setdefault(key, (True, []))[1].append((share, game, weights[game] * row["blockEndingProviders"]))
    return out


def production_values(weights: dict) -> dict:
    games, _ = pd.kept(pd.load(DUMPS["production"][0]))
    by_bucket = pbw.values_per_bucket([game for game in games if (cw.stem(game.file), game.player) in weights])
    out = {}
    for metric, prefix, higher, unit, windows in pbw.RATED:
        for bucket, values in by_bucket.items():
            for window in pbw.windows_of(windows, bucket):
                pairs = values.values.get((pbw.RACE_OF_BUCKET[bucket], metric, window), [])
                out["%s.%s.%s" % (prefix, bucket, window)] = (higher, [
                    (pbw.band_value(value, unit), (cw.stem(game.file), game.player), weights[(cw.stem(game.file), game.player)])
                    for game, value in pairs])
    return out


def sq_values(weights: dict) -> dict:
    games = [game for dump in DUMPS["sq"] for game in sq.read_dump(dump)
             if game.loops >= sq.MIN_LOOPS and game.bucket in sq.BUCKETS and (cw.stem(game.file), game.player) in weights]
    out = {}
    for prefix, column, _ in sq.KINDS:
        for bucket in sq.BUCKETS:
            out["%s.%s" % (prefix, bucket)] = (True, [(game.values[column], (cw.stem(game.file), game.player),
                                                       weights[(cw.stem(game.file), game.player)])
                                                      for game in games if game.bucket == bucket and game.values[column] is not None])
    return out


# ---------------------------------------------------------------------------------------------------------------- outcomes

WIN, LOSS = "Victory", "Defeat"


def outcomes() -> dict:
    """(file stem, player) -> "Victory", "Defeat", "Tie" or "Unknown", from the milestone dumps (they hold every player-game)."""
    out = {}
    for dump in DUMPS["milestone"]:
        with dump.open(encoding="utf-8", newline="") as handle:
            for row in csv.DictReader(handle):
                out[(cw.stem(row["file"]), row["player"])] = row["result"]
    return out


def balance_outcomes(games: list, results: list) -> list:
    """S10: the weights of one key's games with wins and losses at half each inside every cohort; the cohort's total stays.

    ``results`` holds each game's outcome in the same order. Ties, unknown results and a cohort without both outcomes keep their
    weights; the balanced rows share what the others leave of the cohort's total.
    """
    totals = defaultdict(lambda: defaultdict(float))
    for game, result in zip(games, results):
        totals[game.cohort][result if result in (WIN, LOSS) else None] += game.weight
    out = []
    for game, result in zip(games, results):
        cohort = totals[game.cohort]
        if result not in (WIN, LOSS) or cohort[WIN] <= 0 or cohort[LOSS] <= 0:
            out.append(game)
            continue
        half = (cohort[WIN] + cohort[LOSS]) / 2.0
        out.append(game._replace(weight=game.weight * half / cohort[result]))
    return out


# ---------------------------------------------------------------------------------------------------------------- all keys


def index_facts(leagues: dict) -> dict:
    """(file stem, player) -> (x, person, cell, cohort) of every counted player-game; x is the Europe-scale MMR of ladder games."""
    mmr = {}
    for game in json.loads(ci.INDEX.read_text(encoding="utf-8"))["games"]:
        for player in game["players"]:
            mmr[(cw.stem(game["file"]), player["name"])] = player.get("mmr")
    facts = {}
    for row in cw.load_rows():
        if row["cohort"] not in cw.LEAGUE_COHORTS + (cw.PRO,):
            continue
        game = (cw.stem(row["file"]), row["name"])
        x = None
        if row["role"] == "ladder" and mmr.get(game):
            x = mc.europe_scale(mmr[game], row["server"], leagues)
        facts[game] = (x, row["person"], (row["matchup"], row["cohort"]), row["cohort"])
    return facts


def all_series(leagues: dict, with_ids: bool = False, factors: dict = None) -> list:
    """[Series] of every rated key of the five tools, in band-file order.

    with_ids: each Series also lists its games' (file stem, player). factors: (file stem, player) -> a factor on that game's weight
    (S06: the outlier games of the alternative corpus weigh a quarter), applied before the outcome balance.
    """
    zerg = cw.tool_weights(bb.ZERG)
    tp = cw.tool_weights(TP)
    both = dict(zerg)
    both.update(tp)
    readers = [("larva", larva_values, zerg), ("milestone", milestone_values, both), ("supply", supply_values, both),
               ("production", production_values, tp), ("sq", sq_values, both)]
    facts = index_facts(leagues)
    results = outcomes()
    out = []
    for tool, reader, weights in readers:
        values = reader(weights)
        for key in rated_keys(BAND_FILES[tool]):
            if key not in values:
                raise SystemExit("%s: rated key %s has no values in the dumps" % (bb.rel(BAND_FILES[tool]), key))
            higher, triples = values[key]
            games = []
            for value, game, weight in triples:
                x, person, cell, cohort = facts[game]
                factor = factors.get(game, 1.0) if factors else 1.0
                games.append(Obs(x, float(value), weight * factor, person, cell, cohort))
            balanced = balance_outcomes(games, [results.get(game, "Unknown") for _, game, _ in triples])
            out.append(Series("%s.%s" % (tool, key), higher, balanced, [game for _, game, _ in triples] if with_ids else None))
    return out
