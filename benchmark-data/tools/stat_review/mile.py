import sys; sys.path.insert(0, str(__import__("pathlib").Path(__file__).resolve().parent))
from load import *; from stats import *
mt = [r for r in rows("milestone-times.csv")]
LADDER = ["Silver", "Gold", "Platinum", "Diamond", "Master", "GrandMaster", "pro"]
def km_median(obs):
    """Kaplan-Meier median of (time, reached) with right censoring; None if the curve never falls to 0.5."""
    obs = sorted(obs); n = len(obs); s = 1.0; i = 0
    while i < n:
        t = obs[i][0]; d = sum(1 for x in obs if x[0] == t and x[1]); c = sum(1 for x in obs if x[0] == t)
        at = n - i
        if d: s *= 1 - d / at
        if s <= 0.5: return t
        i += c
    return None
fmt = lambda l: "%d:%02d" % (l / 22.4 // 60, l / 22.4 % 60) if l else "-"
for m in ("DRONES_44", "DRONES_66", "SUPPLY_100", "SUPPLY_150", "SUPPLY_200"):
    print("== %s: league: reached%% | median of reached | Kaplan-Meier median (games that ended first count as censored) | wins-losses (s)" % m)
    for c in LADDER:
        sel = [r for r in mt if r["cohort"] == c and r["role"] == "primary"]
        if not sel: continue
        obs = [(int(r[m]), True) if r[m] else (int(r["lastLiveLoop"] or r["replayLoops"]), False) for r in sel]
        reached = [t for t, ok in obs if ok]
        w = [int(r[m]) for r in sel if r[m] and r["result"] == "Victory"]; l = [int(r[m]) for r in sel if r[m] and r["result"] == "Defeat"]
        wl = "%+.0f" % ((st.median(w) - st.median(l)) / 22.4) if len(w) >= 10 and len(l) >= 10 else "-"
        print("  %-11s %3.0f%% of %3d | %s | %s | %s" % (c, 100 * len(reached) / len(sel), len(sel), fmt(st.median(reached)) if reached else "-", fmt(km_median(obs)), wl))
