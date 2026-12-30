"""Epic 27 S07: a self-contained HTML chart of the MMR curves from curve_report.py's JSON.

Usage: python3 benchmark-data/tools/s04/curve_chart.py <curves.json> <curves.md> <out.html>
The page holds MMR and value per game only (sampled), no names or ids.
"""
import json
import random
import sys
from pathlib import Path

POINTS = 700
PRO_POINTS = 200


def compact(key):
    rng = random.Random(3)
    digits = 0 if key["format"] in ("time", "loops") else 3
    pts = key["points"] if len(key["points"]) <= POINTS else rng.sample(key["points"], POINTS)
    pro = key["pro"] if len(key["pro"]) <= PRO_POINTS else rng.sample(key["pro"], PRO_POINTS)
    r = lambda v: round(v, digits) if digits else int(round(v))
    return {
        "k": key["key"], "h": key["higher"], "f": key["format"], "n": key["games"], "s": key["step"],
        "cx": key["curve"]["x"], "cv": [r(v) for v in key["curve"]["value"]], "cr": [r(v) for v in key["curve"]["raw"]],
        "p": [[x, r(v)] for x, v in pts], "pro": [r(v) for v in pro],
        "t": key["tiers"], "m": key["medians"], "pm": key["proMedian"],
    }


def main(src, md, out):
    data = json.loads(Path(src).read_text())
    payload = {"starts": data["leagueStarts"], "keys": [compact(k) for k in data["keys"]]}
    overview = []
    for line in Path(md).read_text().splitlines():
        cells = [c.strip() for c in line.strip("|").split("|")]
        if len(cells) == 4 and cells[0] in ("silver", "gold", "plat", "dia", "masters", "GM", "pro"):
            overview.append(cells)
    payload["overview"] = overview
    html = Path(__file__).with_name("curve_chart.html").read_text(encoding="utf-8")
    Path(out).write_text(html.replace("/*DATA*/null", json.dumps(payload, separators=(",", ":"))), encoding="utf-8")
    print("%s: %d keys, %d bytes" % (out, len(payload["keys"]), Path(out).stat().st_size))


if __name__ == "__main__":
    main(*sys.argv[1:4])
