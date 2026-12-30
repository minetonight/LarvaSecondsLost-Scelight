#!/usr/bin/env python3
"""Epic 27, S11 and S12: the files the module rates with.

  limits  writes larva-league-limits.properties: the MMR-Ranges 1v1 limits of every tier and server, the scale of the curves (S11)

Usage:
    python3 benchmark-data/tools/mmr_curve_writer.py limits [--output <file>]
"""

from __future__ import annotations

import argparse
import sys
from pathlib import Path

TOOLS = Path(__file__).resolve().parent
ROOT = TOOLS.parents[1]
sys.path.insert(0, str(TOOLS))

import benchmark_bands as bb  # noqa: E402

MODULE = ROOT / "LarvaSecondsLostExtMod/src/io/github/minetonight/larvasecondslostextmod"
LIMITS_FILE = MODULE / "larva-league-limits.properties"
SERVERS = ("Americas", "Europe", "Korea")


def limits_key(tier: str, server: str) -> str:
    """'Diamond 3', 'Europe' -> 'DIAMOND_3.EUROPE'."""
    return "%s.%s" % (tier.upper().replace(" ", "_"), server.upper())


def limits_lines(snapshot: dict) -> list:
    leagues = snapshot["leagues"]
    lines = ["# League limits of the MMR curves (Epic 27, S11). Written by benchmark-data/tools/mmr_curve_writer.py; do not edit by hand.",
             "# MMR-Ranges 1v1, season %s (start %s). <TIER>.<SERVER>=<lowest MMR>,<highest MMR>; above master 1 is GM;" % (
                 snapshot.get("season"), snapshot.get("seasonStart")),
             "# GRANDMASTER gives the ladder's top for the Europe scale (its lowest MMR lies inside master and is not used).",
             "season=%s" % snapshot.get("season")]
    for tier in bb.TABLE_ROWS:
        for server in SERVERS:
            low, high = leagues[tier][server]
            lines.append("%s=%d,%d" % (limits_key(tier, server), low, high))
    return lines


def write_limits(output: Path) -> int:
    output.write_text("\n".join(limits_lines(bb.load_snapshot())) + "\n", encoding="ascii")
    print("Wrote %s" % output)
    return 0


def main(argv: list) -> int:
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    sub = parser.add_subparsers(dest="command", required=True)
    limits = sub.add_parser("limits")
    limits.add_argument("--output", type=Path, default=LIMITS_FILE)
    args = parser.parse_args(argv)
    if args.command == "limits":
        return write_limits(args.output)
    return 2


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
