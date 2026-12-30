"""Epic 27 S12: the report of the MMR curves, benchmark-data/exports/mmr-curves.md (written by ``mmr_curve_writer.py curves``).

Per key: its games, the MMR range of its curve, the median at every league start with its "could be" range (the leagues where the
median's 95 % range reaches that value), and the old rank (today's band file) against the new level (the league whose median the
value is) of every ladder game of the corpus. No names or ids.
"""
from __future__ import annotations

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import benchmark_bands as bb  # noqa: E402
import curve_inputs  # noqa: E402
import mmr_curve as mc  # noqa: E402

ORDER = ["Bronze", "Silver", "Gold", "Platinum", "Diamond", "Master", "GrandMaster", "pro"]
SHORT = {"Bronze": "bronze", "Silver": "silver", "Gold": "gold", "Platinum": "plat", "Diamond": "dia", "Master": "masters",
         "GrandMaster": "GM", "pro": "pro"}
FROM_SHORT = {short: league for league, short in SHORT.items()}
SHOWN_STARTS = ("Silver", "Gold", "Platinum", "Diamond", "Master", "GrandMaster")


def league_at(x: float, leagues: dict) -> str:
    return bb.league_of(int(round(x)), mc.BASE_SERVER, leagues)


def level(fit: dict, value: float, leagues: dict) -> int:
    """The new level's index in ORDER: the league whose median the value is; pro at or beyond the pro start; below the curve's
    weakest league: one under it."""
    higher, curves = fit["higher"], fit["curves"]
    if fit["proStart"] is not None and not mc._better(fit["proStart"], value, higher):
        return ORDER.index("pro")
    x, side = mc.level_mmr(curves.median(), value, higher)
    if side < 0:
        return max(0, ORDER.index(league_at(curves.xs[0], leagues)) - 1)
    if side > 0:
        return ORDER.index(league_at(curves.xs[-1], leagues))
    return ORDER.index(league_at(x, leagues))


def could_be(fit: dict, value: float, leagues: dict) -> tuple:
    """(weakest, strongest) league index where the median's 95 % range reaches the value: the better bound reaches it at the lower
    MMR, the worse bound at the higher."""
    curves, higher = fit["curves"], fit["higher"]
    out = []
    for bound in ("better", "worse"):
        x, side = mc.level_mmr(mc.Curve(curves.xs, [], fit[bound], []), value, higher)
        if side < 0:
            out.append(max(0, ORDER.index(league_at(curves.xs[0], leagues)) - 1))
        elif side > 0:
            out.append(ORDER.index(league_at(curves.xs[-1], leagues)))
        else:
            out.append(ORDER.index(league_at(x, leagues)))
    return out[0], out[1]


def old_bands(key: str) -> list:
    """[(league indexes of the label, tier start)] weakest first, of today's band file line of a series key."""
    tool, band_key = key.split(".", 1)
    for line in curve_inputs.BAND_FILES[tool].read_text(encoding="utf-8").splitlines():
        if line.startswith(band_key + "="):
            out = []
            for part in line.split("=", 1)[1].split(","):
                label, start = part.rsplit(":", 1)
                out.append(([ORDER.index(FROM_SHORT[name]) for name in label.split("/")], float(start)))
            return out
    return []


def old_rank(bands: list, value: float, higher: bool) -> list:
    """The league indexes of the tier a value reaches in today's bands; below the first tier: one under it."""
    reached = [indexes for indexes, start in bands if not mc._better(start, value, higher)]
    return reached[-1] if reached else [max(0, bands[0][0][0] - 1)]


def agreement(fit: dict, games: list, leagues: dict) -> tuple:
    """(share of ladder games whose new level is their old rank, share within one league), by the corpus weights."""
    bands = old_bands(fit["key"])
    same = near = total = 0.0
    for game in games:
        if game.x is None or not bands:
            continue
        old = old_rank(bands, game.value, fit["higher"])
        new = level(fit, game.value, leagues)
        distance = min(abs(new - index) for index in old)
        total += game.weight
        same += game.weight if distance == 0 else 0.0
        near += game.weight if distance <= 1 else 0.0
    return (same / total, near / total) if total else (None, None)


def start_cell(fit: dict, league: str, starts: dict, leagues: dict) -> str:
    value = fit["curves"].median().value_at(starts[league])
    if value is None:
        return "-"
    low, high = could_be(fit, value, leagues)
    span = SHORT[ORDER[low]] if low == high else "%s-%s" % (SHORT[ORDER[low]], SHORT[ORDER[high]])
    return "%s (%s)" % (mc_number(value), span)


def mc_number(value: float) -> str:
    return ("%.4g" % value) if abs(value) < 100 else "%d" % round(value)


def write(fits: list, series: list, snapshot: dict, output: Path) -> None:
    leagues = snapshot["leagues"]
    starts = mc.league_starts(leagues)
    games_of = {one.key: one.games for one in series}
    rated = [fit for fit in fits if fit["curves"].xs]
    lines = ["# MMR curves (Epic 27, S12)", "",
             "Written by `benchmark-data/tools/mmr_curve_writer.py curves` (`ant MMR_CURVES`); the module reads "
             "`larva-mmr-curves.properties`. MMR-Ranges season %s, Europe scale." % snapshot.get("season"), "",
             "- **Keys:** %d rated keys of the five band tools, %d with a curve. A curve rates only when it covers at least three league"
             " starts (silver to GM); the others are not rated." % (len(fits), len(rated)),
             "- **Curve:** at every 100 MMR, the weighted 10th to 90th percentiles of the games under a kernel of %d MMR (widened to %d"
             " until the games within one width have an effective size of %d; under %d no value). Each percentile improves with MMR;"
             " they never cross." % (mc.WIDTH, mc.MAX_WIDTH, mc.MIN_KERNEL_EFFECTIVE, mc.MIN_RATED_EFFECTIVE),
             "- **League starts:** the median at the league's lowest MMR, and in brackets the leagues it *could be*: where the median's"
             " 95 % range (bootstrap by players, inside each matchup and league) reaches that value.",
             "- **Old = new:** share of the corpus's ladder games (weighted) whose new level (the league whose median the value is) is"
             " the tier today's bands give them; *within 1*: at most one league apart.", ""]
    tools = []
    for fit in fits:
        tool = fit["key"].split(".", 1)[0]
        if tool not in tools:
            tools.append(tool)
    for tool in tools:
        lines += ["## %s" % tool, "",
                  "| Key | Ladder | Pro | MMR | %s | Old = new | Within 1 |" % " | ".join(SHORT[league] for league in SHOWN_STARTS),
                  "|---|---:|---:|---|%s---:|---:|" % ("---|" * len(SHOWN_STARTS))]
        for fit in fits:
            if not fit["key"].startswith(tool + "."):
                continue
            curves = fit["curves"]
            if not curves.xs:
                lines.append("| %s | %d | %d | not rated: covers %d league start%s |%s | |" % (
                    fit["key"].split(".", 1)[1], fit["ladderGames"], fit["proGames"], fit["covered"],
                    "" if fit["covered"] == 1 else "s", " |" * len(SHOWN_STARTS)))
                continue
            same, near = agreement(fit, games_of[fit["key"]], leagues)
            lines.append("| %s | %d | %d | %d-%d | %s | %s | %s |" % (
                fit["key"].split(".", 1)[1], fit["ladderGames"], fit["proGames"], curves.xs[0], curves.xs[-1],
                " | ".join(start_cell(fit, league, starts, leagues) for league in SHOWN_STARTS),
                "-" if same is None else "%d %%" % round(100 * same), "-" if near is None else "%d %%" % round(100 * near)))
        lines.append("")
    output.write_text("\n".join(lines), encoding="utf-8")
