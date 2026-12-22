#!/usr/bin/env python3
"""Age and server test of the rated values (Epic 27, S02).

Joins every per-game dump to the corpus index (benchmark-data/tmp/corpus-index.json, `corpus_index.py build`), so each ladder
player-game has its date, server and the league of its own MMR. Then, per value, two comparisons inside the same matchup and league:

- age: games before patch 5.0.14 against games from 5.0.14 on;
- server: Europe against Americas, games from 5.0.14 on.

One vote per player (the median of the player's games). A cell counts when both sides have MIN_PLAYERS players. Per value the report
gives the cells, the median of the cell differences in the value's unit, the same difference in units of the cell's spread
(interquartile range of the player medians) and how many cells point the same way. A value is marked "shifted" when the median
standardised difference is at least SHIFT and at least 70% of the cells agree in sign.

    python3 benchmark-data/tools/corpus_drift.py   # writes benchmark-data/exports/corpus-drift.md
"""

from __future__ import annotations

import csv
import json
import statistics
import sys
from collections import defaultdict
from pathlib import Path

TOOLS = Path(__file__).resolve().parent
ROOT = TOOLS.parents[1]
if str(TOOLS) not in sys.path:
    sys.path.insert(0, str(TOOLS))

import corpus_index as ci  # noqa: E402

EXPORTS = ROOT / "benchmark-data/exports"
REPORT = EXPORTS / "corpus-drift.md"
MIN_PLAYERS = 6
SHIFT = 0.25
MILESTONES = ["QUEENS_4", "DRONES_44", "QUEENS_6", "DRONES_55", "SUPPLY_100", "DRONES_66", "SUPPLY_150", "DRONES_80", "SUPPLY_200"]


def stem(name: str) -> str:
    return Path(name).name.split(".")[0]


def rows_with_header(path: Path, kind: str) -> list:
    """Rows of one kind from a dump whose header lines start with '#<kind>,' (production, SQ and supply dumps)."""
    header, out = None, []
    with path.open(encoding="utf-8") as handle:
        for line in handle:
            if line.startswith("#%s," % kind):
                header = line[1:].rstrip("\n").split(",")
            elif header and line.startswith(kind + ","):
                out.append(dict(zip(header, next(csv.reader([line.rstrip("\n")])))))
    return out


def plain_rows(path: Path) -> list:
    with path.open(encoding="utf-8") as handle:
        return list(csv.DictReader(line for line in handle if not line.startswith("#")))


def number(text):
    try:
        return float(text)
    except (TypeError, ValueError):
        return None


def values() -> dict:
    """{value name: [(file stem, player name, value)]} from every dump."""
    out = defaultdict(list)
    for row in plain_rows(EXPORTS / "phase-rates.csv"):
        for key in ("spawnedLarvaPerHatchPerMinute", "larvaMissedPerHatchPerMinute", "spendingGapLoops"):
            out["larva %s %s" % (key, row["phase"])].append((stem(row["file"]), row["player"], number(row[key])))
    for name in ("milestone-times.csv", "milestone-times-tp.csv"):
        for row in plain_rows(EXPORTS / name):
            for key in MILESTONES:
                out["milestone %s" % key].append((stem(row["file"]), row["player"], number(row.get(key))))
    for name in ("supply-blocks.csv", "supply-blocks-tp.csv"):
        for row in rows_with_header(EXPORTS / name, "player"):
            for key in ("blocks", "blockedLoops"):
                out["supply %s" % key].append((stem(row["file"]), row["player"], number(row[key])))
    for name in ("sq-dump.csv", "sq-dump-tp.csv"):
        for row in rows_with_header(EXPORTS / name, "sq"):
            for key in ("sqTotal", "sqMinerals", "sqGas"):
                out["sq %s" % key].append((stem(row["file"]), row["player"], number(row[key])))
    production = EXPORTS / "production-dump.csv"
    for row in rows_with_header(production, "uptime"):
        busy, available = number(row["workerBusy"]), number(row["workerAvailable"])
        if busy is not None and available:
            out["production worker uptime %s" % row["window"]].append((stem(row["file"]), row["player"], busy / available))
        out["production armyGapLoops %s" % row["window"]].append((stem(row["file"]), row["player"], number(row["armyGapLoops"])))
    for row in rows_with_header(production, "skillgame"):
        for key in ("thirdTownhallLoop", "armySupply8"):
            out["production %s" % key].append((stem(row["file"]), row["player"], number(row[key])))
    return out


def player_index(index: Path) -> dict:
    """{(file stem, player name): facts} for ladder player-games that the rules would keep apart from date and gap."""
    data = json.loads(index.read_text(encoding="utf-8"))
    out = {}
    for game in data["games"]:
        if game["role"] != "ladder" or len(game["players"]) != 2:
            continue
        for i, me in enumerate(game["players"]):
            other = game["players"][1 - i]
            reason = ci.ladder_reason(dict(game, date=ci.FIRST_DATE), me, dict(other, mmr=me["mmr"]), {})
            if reason is None:
                out[(stem(game["file"]), me["name"])] = {"toon": me["toon"], "server": me["server"], "date": game["date"],
                                                          "cell": "%sv%s %s" % (me["race"][0], other["race"][0],
                                                                                ci.league_of_tier(me["tier"]))}
    return out


def compare(samples: list, side) -> tuple:
    """Cell differences (A minus B) and standardised differences; side(facts) returns 'A', 'B' or None."""
    cells = defaultdict(lambda: {"A": defaultdict(list), "B": defaultdict(list)})
    for facts, value in samples:
        which = side(facts)
        if which:
            cells[facts["cell"]][which][facts["toon"]].append(value)
    diffs, scaled = [], []
    for cell in cells.values():
        a = [statistics.median(v) for v in cell["A"].values()]
        b = [statistics.median(v) for v in cell["B"].values()]
        if len(a) < MIN_PLAYERS or len(b) < MIN_PLAYERS:
            continue
        quartiles = statistics.quantiles(a + b, n=4)
        spread = quartiles[2] - quartiles[0]
        diff = statistics.median(a) - statistics.median(b)
        diffs.append(diff)
        scaled.append(diff / spread if spread else 0.0)
    return diffs, scaled


def summary(diffs: list, scaled: list) -> str:
    if not diffs:
        return "| - | - | - | - | - |"
    same = max(sum(d > 0 for d in diffs), sum(d < 0 for d in diffs))
    effect = statistics.median(scaled)
    shifted = abs(effect) >= SHIFT and same >= 0.7 * len(diffs)
    return "| %d | %+.3g | %+.2f | %d of %d | %s |" % (len(diffs), statistics.median(diffs), effect, same, len(diffs),
                                                      "**shifted**" if shifted else "no")


def main() -> int:
    facts = player_index(ci.INDEX)
    lines = ["# Age and server test (Epic 27, S02)", "",
             "Written by `benchmark-data/tools/corpus_drift.py` from the dumps in `benchmark-data/exports/` and the corpus index. "
             "Ladder player-games, one vote per player, cells with %d players or more on both sides. Columns: cells, median "
             "difference (value unit; milestones and gaps in game loops), the same in units of the cell's interquartile range, "
             "cells pointing the same way, verdict (shifted: |standardised| >= %.2f and 70%% of cells agree)." % (MIN_PLAYERS, SHIFT), "",
             "| Value | Age: cells | old minus new | std. | same sign | verdict | Server: cells | EU minus NA | std. | same sign | verdict |",
             "|---|---:|---:|---:|---:|---|---:|---:|---:|---:|---|"]
    joined = 0
    for name, rows in sorted(values().items()):
        samples = [(facts[(f, p)], v) for f, p, v in rows if v is not None and (f, p) in facts]
        joined += len(samples)
        age = summary(*compare(samples, lambda x: "A" if x["date"] < ci.FIRST_DATE else "B"))
        server = summary(*compare(samples, lambda x: None if x["date"] < ci.FIRST_DATE else
                                  ("A" if x["server"] == "Europe" else "B" if x["server"] == "Americas" else None)))
        lines.append("| %s %s %s" % (name, age, server[1:]))
    lines += ["", "%d value samples joined to the index. The inbox replays are not in the dumps yet (S03 builds the lists from the "
                  "index); a 5.0.17 comparison follows then." % joined]
    REPORT.write_text("\n".join(lines) + "\n", encoding="utf-8")
    print("report -> %s" % REPORT.relative_to(ROOT))
    return 0


if __name__ == "__main__":
    sys.exit(main())
