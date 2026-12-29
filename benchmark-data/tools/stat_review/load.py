"""Shared loading for the statistical review of 2026-12-25 (docs/benchmarking/statistical-review-2026-12.md).

Reads the band tools' exports in benchmark-data/exports and the corpus index benchmark-data/tmp/corpus-index.json (git-ignored;
`ant CORPUS_INDEX` on the Epic 27 branch builds it). Run each script from anywhere: python3 benchmark-data/tools/stat_review/larva.py
"""
import csv, json, sys
from collections import defaultdict, Counter
from pathlib import Path
R = Path(__file__).resolve().parents[3]
EX = R / "benchmark-data/exports"
def rows(name):
    with open(EX / name, encoding="utf-8") as h:
        return list(csv.DictReader(l for l in h if not l.startswith("#")))
def index():
    """(file stem, player name) -> player dict incl mmr, toon, tier, server; plus game dict."""
    d = json.load(open(R / "benchmark-data/tmp/corpus-index.json"))
    out = {}
    for g in d["games"]:
        stem = Path(g["file"]).name.split(".")[0]
        for p in g["players"]:
            out[(stem, p["name"])] = (p, g)
            out[(g["hash"], p["name"])] = (p, g)
    return out
LEAGUES = ["Bronze", "Silver", "Gold", "Platinum", "Diamond", "Master", "GrandMaster", "pro"]
