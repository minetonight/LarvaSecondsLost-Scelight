import math, random, statistics as st
from collections import defaultdict
def q(v, p):
    s = sorted(v); k = (len(s) - 1) * p; f = math.floor(k); c = min(f + 1, len(s) - 1)
    return s[f] + (s[c] - s[f]) * (k - f)
def iqr(v): return q(v, .75) - q(v, .25)
def rank(v):
    o = sorted(range(len(v)), key=lambda i: v[i]); r = [0.0] * len(v); i = 0
    while i < len(o):
        j = i
        while j + 1 < len(o) and v[o[j + 1]] == v[o[i]]: j += 1
        for k in range(i, j + 1): r[o[k]] = (i + j) / 2 + 1
        i = j + 1
    return r
def spearman(x, y):
    rx, ry = rank(x), rank(y); mx, my = st.mean(rx), st.mean(ry)
    num = sum((a - mx) * (b - my) for a, b in zip(rx, ry))
    return num / math.sqrt(sum((a - mx) ** 2 for a in rx) * sum((b - my) ** 2 for b in ry))
def icc1(groups):
    """One-way random-effects ICC(1) for unequal group sizes; groups: list of lists (>=2 each)."""
    groups = [g for g in groups if len(g) >= 2]
    N = sum(len(g) for g in groups); a = len(groups)
    if a < 3: return float("nan"), a, N
    grand = sum(sum(g) for g in groups) / N
    ssb = sum(len(g) * (st.mean(g) - grand) ** 2 for g in groups)
    ssw = sum(sum((x - st.mean(g)) ** 2 for x in g) for g in groups)
    msb, msw = ssb / (a - 1), ssw / (N - a)
    k0 = (N - sum(len(g) ** 2 for g in groups) / N) / (a - 1)
    return (msb - msw) / (msb + (k0 - 1) * msw), a, N
def games_for(icc, target=0.8):
    return float("inf") if icc <= 0 else target * (1 - icc) / (icc * (1 - target))
def parse_band(line):
    tiers = []
    for part in line.split(","):
        lab, val = part.split(":"); tiers.append((lab, float(val)))
    return tiers
def classify(value, tiers, higher):
    """label of the tier the value falls in; 'below' when worse than the weakest start."""
    if (value < tiers[0][1]) if higher else (value > tiers[0][1]): return "below " + tiers[0][0]
    lab = tiers[0][0]
    for l, s in tiers:
        if (value >= s) if higher else (value <= s): lab = l
    return lab
