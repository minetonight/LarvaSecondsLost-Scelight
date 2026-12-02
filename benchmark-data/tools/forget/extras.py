"""Robustness checks and macro-cycle gaps for the forget analysis.

usage: python3 -I extras.py <forget csv> <analysis json>

Adds an "extras" section to the json written by analyze.py: slice/module rate check, camera x army cross table, money
thresholds, money floated while larva waits, gaps between larva-spending rounds (per week and best/worst quarter of games).
"""
import csv
import json
import sys
from collections import defaultdict

sys.path.insert(0, __file__.rsplit('/', 1)[0])
import analyze  # noqa: E402
from analyze import GAME_COLS, week_of, BIN, LARVA_SPAWN_LOOPS, LOOPS_PER_MINUTE, LOOPS_PER_SECOND, HOME  # noqa: E402
import datetime  # noqa: E402

SESSION_MERGE = int(3 * LOOPS_PER_SECOND)


def rate(sat, hatch):
    return round(sat / LARVA_SPAWN_LOOPS / (hatch / LOOPS_PER_MINUTE), 3) if hatch else None


def med(v):
    v = sorted(v)
    return round(v[len(v) // 2], 1) if v else None


def main(path, json_path):
    analyze.START = datetime.date.fromisoformat(json.load(open(json_path))['weekStart'])
    games = {}
    module = defaultdict(float)
    slices = defaultdict(float)
    cross = defaultdict(lambda: [0.0, 0.0])
    money = defaultdict(lambda: [0.0, 0.0])
    float_min = []
    gaps_week = defaultdict(list)
    gap_game = []
    cur_file = None
    egg_loops = []

    def flush(f):
        g = games.get(f)
        if g is None or g['week'] < 0 or len(egg_loops) < 2:
            return
        sessions = []
        for loop in egg_loops:
            if not sessions or loop - sessions[-1][1] > SESSION_MERGE:
                sessions.append([loop, loop])
            else:
                sessions[-1][1] = loop
        gaps = [(b[0] - a[0]) / LOOPS_PER_SECOND for a, b in zip(sessions, sessions[1:])]
        gaps_week[g['week']].extend(gaps)
        if gaps:
            gap_game.append((med(gaps), g))

    for row in csv.reader(open(path, encoding='utf-8')):
        if not row or row[0].startswith('#'):
            continue
        if row[0] == 'game':
            g = dict(zip(GAME_COLS, row))
            g['week'], _ = week_of(int(g['utcMs']), int(g['localOffsetMs']))
            games[g['file']] = g
            module['missM'] += int(g['missedM'])
            module['eligM'] += int(g['eligibleM'])
            module['missL'] += int(g['missedL'])
            module['eligL'] += int(g['eligibleL'])
            continue
        f = row[1]
        if f != cur_file:
            if cur_file is not None:
                flush(cur_file)
            cur_file = f
            egg_loops = []
        loop, phase, H, S, minerals, sup = int(row[2]), int(row[3]), int(row[4]), int(row[5]), int(row[6]), row[7]
        cam_own, army_fight, army_orders, n_act, eggs = int(row[10]), int(row[13]), int(row[14]), int(row[21]), int(row[23])
        if phase in (1, 2) and eggs > 0:
            egg_loops.append(loop)
        if phase not in (1, 2):
            continue
        p = 'M' if phase == 1 else 'L'
        slices['sat' + p] += S * BIN
        slices['hatch' + p] += H * BIN
        if sup in ('F', 'L', 'M'):
            continue
        for thr in (50, 150, 300, 600):
            if minerals >= thr:
                money[thr][0] += H * BIN
                money[thr][1] += S * BIN
        if minerals < 50:
            continue
        if S > 0:
            float_min.append(minerals)
        key = ('camAway' if cam_own > HOME else 'camHome') + '/' + ('armyAway' if army_fight > 0 or army_orders > 0 else 'armyHome')
        cross[key][0] += H * BIN
        cross[key][1] += S * BIN
    if cur_file is not None:
        flush(cur_file)

    out = json.load(open(json_path))
    gap_game.sort(key=lambda x: x[0])
    q = len(gap_game) // 4
    def mid_rate(gs):
        m = sum(int(g['missedM']) for _, g in gs)
        e = sum(int(g['eligibleM']) for _, g in gs)
        return round(m / (e / LOOPS_PER_MINUTE), 3) if e else None
    out['extras'] = {
        'check': {'moduleMid': round(module['missM'] / (module['eligM'] / LOOPS_PER_MINUTE), 3),
                  'slicesMid': rate(slices['satM'], slices['hatchM']),
                  'moduleLate': round(module['missL'] / (module['eligL'] / LOOPS_PER_MINUTE), 3),
                  'slicesLate': rate(slices['satL'], slices['hatchL'])},
        'cross': {k: {'rate': rate(v[1], v[0]), 'share': round(v[0] / sum(x[0] for x in cross.values()), 3)} for k, v in sorted(cross.items())},
        'money': {str(k): rate(v[1], v[0]) for k, v in sorted(money.items())},
        'floatMedian': med(float_min),
        'floatQuartiles': [sorted(float_min)[len(float_min) // 4], sorted(float_min)[len(float_min) * 3 // 4]] if float_min else None,
        'gapMedianAll': med([x for v in gaps_week.values() for x in v]),
        'gapByWeek': [[w, med(gaps_week.get(w, [])), len(gaps_week.get(w, []))] for w in range(len(out['weeks']))],
        'gapQuartiles': {'fastestQuarterGap': gap_game[q][0] if q else None, 'slowestQuarterGap': gap_game[-q][0] if q else None,
                         'fastestQuarterMid': mid_rate(gap_game[:q]), 'slowestQuarterMid': mid_rate(gap_game[-q:])},
    }
    json.dump(out, open(json_path, 'w'), indent=1)
    print(json.dumps(out['extras'], indent=1)[:3000])


if __name__ == '__main__':
    main(sys.argv[1], sys.argv[2])
