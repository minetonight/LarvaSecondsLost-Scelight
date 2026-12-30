#!/usr/bin/env python3
"""Epic 27, S07: one monotone curve per key over MMR, and the league tier starts read from it.

The rules (prompts/epic27-stories.md, S07):

- One MMR scale: an Americas MMR is mapped onto the Europe scale, piecewise linearly between the two servers' tier limits
  (MMR-Ranges); beyond the first and last limit it is shifted by the end offset.
- The curve: on a grid every GRID_STEP MMR, the weighted median of the games under a Gaussian kernel around the grid point. The
  kernel is WIDTH MMR wide, widened (up to MAX_WIDTH) until the games within one width have an effective size of
  MIN_KERNEL_EFFECTIVE. Then weighted isotonic
  regression (pool adjacent violators) makes the curve improve with MMR.
- Tier starts: a league starts at the curve's value at the league's lowest MMR (GM: the top of master 1). Pro is a separate
  reference: halfway between the curve at the GM games' median MMR and the pro median, only when pro is better.
- Percentile curves (S12): the same kernel gives the weighted quantiles of the games at every grid point. Curve q holds the value that
  beats a share q of the games there (higher is better: the q quantile; lower is better: the 1 - q quantile). Each curve is made
  monotone over MMR as the median; at every grid point the curves are then put in order, so they never cross (sorting monotone
  curves point by point keeps them monotone).

Pure functions, no file access: the band tools and the S07 report feed them.
"""

from __future__ import annotations

import bisect
import math

GRID_STEP = 25.0
WIDTH = 150.0
MAX_WIDTH = 400.0
MIN_KERNEL_EFFECTIVE = 30.0       # effective size a kernel is widened to
MIN_RATED_EFFECTIVE = 10.0        # below this (at MAX_WIDTH) the curve has no value there
LEAGUE_STARTS = (("Silver", "Silver 3"), ("Gold", "Gold 3"), ("Platinum", "Platinum 3"), ("Diamond", "Diamond 3"),
                 ("Master", "Master 3"))
GM = "GrandMaster"
SERVERS = ("Europe", "Americas")
BASE_SERVER = "Europe"


# ---------------------------------------------------------------------------------------------------------------- MMR scale


def europe_scale(mmr: float, server: str, leagues: dict) -> float:
    """``mmr`` of ``server`` on the Europe scale: piecewise linear between the two servers' matching tier limits."""
    if server == BASE_SERVER:
        return float(mmr)
    pairs = sorted(zip_limits(leagues, server))
    if mmr <= pairs[0][0]:
        return mmr + pairs[0][1] - pairs[0][0]
    if mmr >= pairs[-1][0]:
        return mmr + pairs[-1][1] - pairs[-1][0]
    for (x0, y0), (x1, y1) in zip(pairs, pairs[1:]):
        if x0 <= mmr <= x1:
            return y0 + (y1 - y0) * (mmr - x0) / (x1 - x0) if x1 > x0 else float(y0)
    raise AssertionError("unreachable")


def zip_limits(leagues: dict, server: str) -> list:
    """[(limit on ``server``, the same limit on Europe)] for every tier's low and high.

    GM gives only its top: its lowest MMR lies inside the master range (Korea: inside diamond 1), and joining it would fold the
    scale back on itself there."""
    pairs = set()
    for name, tier in leagues.items():
        for i in ((1,) if name == GM else (0, 1)):
            pairs.add((tier[server][i], tier[BASE_SERVER][i]))
    return sorted(pairs)


def league_starts(leagues: dict) -> dict:
    """{league: lowest MMR on the Europe scale}; GM starts at the top of master 1."""
    starts = {league: float(leagues[tier][BASE_SERVER][0]) for league, tier in LEAGUE_STARTS}
    starts[GM] = float(leagues["Master 1"][BASE_SERVER][1])
    return starts


# ---------------------------------------------------------------------------------------------------------------- curve


def weighted_median(pairs: list) -> float:
    """Weighted median of [(value, weight)]: the first value where the cumulative weight reaches half."""
    pairs = sorted(pair for pair in pairs if pair[1] > 0)
    total = sum(weight for _, weight in pairs)
    cumulative = 0.0
    for value, weight in pairs:
        cumulative += weight
        if cumulative >= total / 2.0:
            return value
    return pairs[-1][0]


def effective_size(weights: list) -> float:
    square = sum(weight * weight for weight in weights)
    return sum(weights) ** 2 / square if square > 0 else 0.0


def kernel_window(points: list, at: float, xs: list = None) -> tuple:
    """([(value, kernel weight)] or None, local effective size, width) of points [(x, value, weight)] around ``at``: the rules of
    ``kernel_median``."""
    if xs is None:
        points = sorted(points)
        xs = [x for x, _, _ in points]

    def window(half: float) -> list:
        return points[bisect.bisect_left(xs, at - half):bisect.bisect_right(xs, at + half)]

    width = WIDTH
    while True:
        size = effective_size([weight for _, _, weight in window(width)])
        if size >= MIN_KERNEL_EFFECTIVE or width >= MAX_WIDTH:
            break
        width = min(MAX_WIDTH, width * 1.25)
    if size < MIN_RATED_EFFECTIVE:
        return None, size, width
    return [(value, weight * math.exp(-0.5 * ((x - at) / width) ** 2)) for x, value, weight in window(2 * width)], size, width


def kernel_median(points: list, at: float, xs: list = None) -> tuple:
    """(weighted median, local effective size, width) of points [(x, value, weight)] around ``at``. The local size counts the
    games within one width of ``at`` (a far cluster does not make a kernel local); the width grows from WIDTH until that size is
    MIN_KERNEL_EFFECTIVE or the width is MAX_WIDTH. The median weighs the games within two widths by a Gaussian kernel.
    (None, size, width) when the local size stays below MIN_RATED_EFFECTIVE. ``xs``: the points' x, when points are sorted by x."""
    weighted, size, width = kernel_window(points, at, xs)
    return (None if weighted is None else weighted_median(weighted)), size, width


def isotonic(values: list, weights: list, increasing: bool) -> list:
    """Weighted least-squares isotonic fit (pool adjacent violators); non-decreasing when ``increasing``."""
    sign = 1.0 if increasing else -1.0
    blocks = []  # [mean, weight, count]
    for value, weight in zip(values, weights):
        blocks.append([sign * value, max(weight, 1e-9), 1])
        while len(blocks) > 1 and blocks[-2][0] > blocks[-1][0]:
            mean2, weight2, count2 = blocks.pop()
            mean1, weight1, count1 = blocks.pop()
            total = weight1 + weight2
            blocks.append([(mean1 * weight1 + mean2 * weight2) / total, total, count1 + count2])
    out = []
    for mean, _, count in blocks:
        out += [sign * mean] * count
    return out


class Curve:
    """A fitted curve: grid x (Europe-scale MMR), raw kernel medians, monotone values, kernel effective sizes."""

    def __init__(self, xs: list, raw: list, values: list, sizes: list):
        self.xs, self.raw, self.values, self.sizes = xs, raw, values, sizes

    def value_at(self, x: float):
        """Linear interpolation on the grid; None outside it."""
        if not self.xs or x < self.xs[0] or x > self.xs[-1]:
            return None
        for i in range(1, len(self.xs)):
            if x <= self.xs[i]:
                x0, x1 = self.xs[i - 1], self.xs[i]
                return self.values[i - 1] + (self.values[i] - self.values[i - 1]) * (x - x0) / (x1 - x0)
        return self.values[-1]


def fit(points: list, higher_is_better: bool, low: float = None, high: float = None, step: float = GRID_STEP) -> Curve:
    """Curve over points [(x, value, weight)] from ``low`` to ``high`` (default: one WIDTH below the lowest point to the highest,
    on the grid; a grid point without MIN_RATED_EFFECTIVE local games has no value)."""
    points = sorted(point for point in points if point[2] > 0)
    if not points:
        return Curve([], [], [], [])
    xs_data = [x for x, _, _ in points]  # sorted
    low = math.floor((xs_data[0] - WIDTH) / step) * step if low is None else low  # a league start just below the data
    high = math.ceil(xs_data[-1] / step) * step if high is None else high
    grid, raw, sizes = [], [], []
    x = low
    while x <= high + 1e-9:
        value, size, _ = kernel_median(points, x, xs_data)
        if value is not None:
            grid.append(x); raw.append(value); sizes.append(size)
        x += step
    values = isotonic(raw, sizes, increasing=higher_is_better)
    return Curve(grid, raw, values, sizes)


def weighted_quantile(pairs: list, q: float) -> float:
    """The weighted q-quantile of [(value, weight)]: the first value where the cumulative weight reaches q of the total
    (``weighted_median`` at q = 0.5)."""
    pairs = sorted(pair for pair in pairs if pair[1] > 0)
    total = sum(weight for _, weight in pairs)
    cumulative = 0.0
    for value, weight in pairs:
        cumulative += weight
        if cumulative >= q * total - 1e-12 * total:
            return value
    return pairs[-1][0]


PERCENTILES = (0.1, 0.2, 0.3, 0.4, 0.5, 0.6, 0.7, 0.8, 0.9)


class PercentileCurves:
    """Grid x (Europe-scale MMR) and, per share q of PERCENTILES, the value that beats q of the games at each x (monotone over x,
    in order over q)."""

    def __init__(self, xs: list, by_share: dict, sizes: list, higher_is_better: bool):
        self.xs, self.by_share, self.sizes, self.higher_is_better = xs, by_share, sizes, higher_is_better

    def median(self) -> Curve:
        return Curve(self.xs, self.by_share[0.5], self.by_share[0.5], self.sizes)


def fit_percentiles(points: list, higher_is_better: bool, step: float, low: float = None, high: float = None,
                    shares: tuple = PERCENTILES) -> PercentileCurves:
    """PercentileCurves over points [(x, value, weight)], on the grid of ``fit``."""
    points = sorted(point for point in points if point[2] > 0)
    if not points:
        return PercentileCurves([], {q: [] for q in shares}, [], higher_is_better)
    xs_data = [x for x, _, _ in points]
    low = math.floor((xs_data[0] - WIDTH) / step) * step if low is None else low
    high = math.ceil(xs_data[-1] / step) * step if high is None else high
    grid, raw, sizes = [], {q: [] for q in shares}, []
    x = low
    while x <= high + 1e-9:
        weighted, size, _ = kernel_window(points, x, xs_data)
        if weighted is not None:
            grid.append(x)
            sizes.append(size)
            for q in shares:
                raw[q].append(weighted_quantile(weighted, q if higher_is_better else 1.0 - q))
        x += step
    fitted = {q: isotonic(raw[q], sizes, increasing=higher_is_better) for q in shares}
    for i in range(len(grid)):  # in order over q: a better share never has a worse value
        ordered = sorted(fitted[q][i] for q in shares)
        if not higher_is_better:
            ordered.reverse()
        for q, value in zip(shares, ordered):
            fitted[q][i] = value
    return PercentileCurves(grid, fitted, sizes, higher_is_better)


def tier_starts(curve: Curve, starts: dict, leagues: list, higher_is_better: bool, pro_median: float = None,
                gm_mmr: float = None) -> list:
    """[(league, tier start)] weakest first for ``leagues`` (in skill order) whose start MMR the curve covers, then pro when
    ``pro_median`` is better than the curve at ``gm_mmr``."""
    out = []
    for league in leagues:
        value = curve.value_at(starts[league])
        if value is not None:
            out.append((league, value))
    if pro_median is not None and gm_mmr is not None:
        top = curve.value_at(min(gm_mmr, curve.xs[-1])) if curve.xs else None
        if top is not None and (pro_median > top if higher_is_better else pro_median < top):
            out.append(("pro", (top + pro_median) / 2.0))
    return out


# ---------------------------------------------------------------------------------------------------------------- reading a value


def _better(a: float, b: float, higher_is_better: bool) -> bool:
    return a > b if higher_is_better else a < b


def level_mmr(median: Curve, value: float, higher_is_better: bool) -> tuple:
    """(Europe-scale MMR where the median curve reaches ``value``, side): the curve read backwards, the middle of a flat stretch.
    side is 0 inside the curve, -1 when the value is worse than the curve's weakest point (MMR None), +1 when better than its best."""
    xs, ys = median.xs, median.values
    if not xs:
        return None, 0
    if _better(ys[0], value, higher_is_better):
        return None, -1
    if _better(value, ys[-1], higher_is_better):
        return None, 1
    equal = [x for x, y in zip(xs, ys) if y == value]
    if equal:
        return (equal[0] + equal[-1]) / 2.0, 0
    for i in range(1, len(xs)):
        if not _better(value, ys[i], higher_is_better):  # ys[i - 1] worse than value, ys[i] at least as good
            return xs[i - 1] + (xs[i] - xs[i - 1]) * (value - ys[i - 1]) / (ys[i] - ys[i - 1]), 0
    return xs[-1], 0


def values_at(curves: PercentileCurves, x: float) -> list:
    """The percentile values at ``x`` (linear between grid points), or None outside the grid."""
    xs = curves.xs
    if not xs or x < xs[0] or x > xs[-1]:
        return None
    i = bisect.bisect_left(xs, x)
    if xs[i] == x:
        return [curves.by_share[q][i] for q in sorted(curves.by_share)]
    t = (x - xs[i - 1]) / (xs[i] - xs[i - 1])
    return [curves.by_share[q][i - 1] + t * (curves.by_share[q][i] - curves.by_share[q][i - 1]) for q in sorted(curves.by_share)]


def beaten_share(shares: list, values: list, value: float, higher_is_better: bool) -> float:
    """The share of games a value beats, from the percentile values (in order of ``shares``): linear between two percentiles, the
    middle of a run of equal ones; worse than the first: 0; better than the last: 1."""
    if _better(values[0], value, higher_is_better):
        return 0.0
    if _better(value, values[-1], higher_is_better):
        return 1.0
    equal = [q for q, v in zip(shares, values) if v == value]
    if equal:
        return (equal[0] + equal[-1]) / 2.0
    for i in range(1, len(values)):
        if _better(values[i], value, higher_is_better):
            return shares[i - 1] + (shares[i] - shares[i - 1]) * (value - values[i - 1]) / (values[i] - values[i - 1])
    return shares[-1]
