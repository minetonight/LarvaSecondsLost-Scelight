"""Weekly larva / supply coaching analysis from LarvaForgetContextDumpCli output.

usage: python3 -I analyze.py <forget csv> <out json> [--start yyyy-mm-dd] [--focus yyyy-mm-dd]

--start  first day of week 0 (default: the Monday of the first game's week)
--focus  the date the player started a change (marked on the charts, before/after compared); default: none, the page then
         marks the week where the mid-game rate splits best into two flat stretches

Loops convert with the game clock (22.4 loops per second, LarvaGameClock.LOOPS_PER_SECOND).
"""
import csv
import datetime
import json
import sys
from collections import defaultdict

LOOPS_PER_SECOND = 22.4
LOOPS_PER_MINUTE = LOOPS_PER_SECOND * 60
LARVA_SPAWN_LOOPS = 240          # one missed larva per 240 loops at 3 larva
BIN = 32                         # ForgetTimelineBinner.BIN_LOOPS
HOME = 20                        # cells, ForgetTimelineBinner.HOME_RADIUS
POST_BLOCK = int(20 * LOOPS_PER_SECOND)
MIN_MINERALS = 50
LOW_ACTIONS = 6                  # actions in the last 8 s, about 45 APM
START = None                     # Monday of week 0, set in main()

# primary causes, in attribution order
CAUSES = [
    ('blockedForgot', 'Supply blocked: overlords forgotten'),
    ('blockedLoss', 'Supply blocked: overlords lost'),
    ('maxed', 'Maxed out (200/200)'),
    ('broke', 'Broke (under 50 minerals)'),
    ('postBlock', 'Within 20 s after a block ended'),
    ('fightHome', 'Enemy at your bases'),
    ('armyAway', 'Your army out on the map'),
    ('spree', 'Building / creep run'),
    ('camAway', 'Camera away from your bases'),
    ('lowAct', 'Low activity'),
    ('other', 'At home, active, no clear reason'),
]

FLAGS = [
    ('fightHome', 'Enemy at your bases (last 10 s)'),
    ('armyAway', 'Army fighting or ordered away from home (last 10 s)'),
    ('camAway', 'Camera more than 20 cells from every base'),
    ('camEnemy', 'Camera nearer an enemy base than yours'),
    ('build', 'Drone build order in the last 8 s'),
    ('creep', 'Creep tumor in the last 8 s'),
    ('inject', 'Inject in the last 8 s'),
    ('lowAct', 'Low activity (under ~45 APM, last 8 s)'),
    ('postBlock', 'Within 20 s after a supply block'),
]


def week_of(utc_ms, offset_ms):
    """@return (week index from START, local date)"""
    d = datetime.datetime.fromtimestamp((utc_ms + offset_ms) / 1000.0, datetime.timezone.utc).date()
    return (d - START).days // 7, d


def week_label(i):
    return (START + datetime.timedelta(days=7 * i)).isoformat()


def parse_args(argv):
    path, out_path = argv[0], argv[1]
    opts = {'--start': None, '--focus': None}
    for i in range(2, len(argv) - 1):
        if argv[i] in opts:
            opts[argv[i]] = datetime.date.fromisoformat(argv[i + 1])
    return path, out_path, opts['--start'], opts['--focus']


def first_monday(path):
    first = None
    for row in csv.reader(open(path, encoding='utf-8')):
        if row and row[0] == 'game':
            d = datetime.datetime.fromtimestamp((int(row[2]) + int(row[3])) / 1000.0, datetime.timezone.utc).date()
            first = d if first is None or d < first else first
    if first is None:
        sys.exit('no game rows in ' + path)
    return first - datetime.timedelta(days=first.weekday())


def main(path, out_path, start=None, focus=None):
    global START
    START = start or first_monday(path)
    games = {}
    bins = defaultdict(list)
    for row in csv.reader(open(path, encoding='utf-8')):
        if not row or row[0].startswith('#'):
            continue
        if row[0] == 'game':
            g = dict(zip(GAME_COLS, row))
            games[g['file']] = g
        elif row[0] == 'bin':
            bins[row[1]].append([row[2]] + row[3:])
    weeks = defaultdict(lambda: defaultdict(float))
    week_games = defaultdict(list)
    for f, g in games.items():
        w, d = week_of(int(g['utcMs']), int(g['localOffsetMs']))
        if w < 0:
            continue
        g['week'] = w
        g['date'] = d.isoformat()
        week_games[w].append(f)
        W = weeks[w]
        W['games'] += 1
        W['wins'] += 1 if g['result'].lower().startswith('vic') else 0
        for i, p in enumerate('EMLX'):
            W['missed' + p] += int(g['missed' + p])
            W['elig' + p] += int(g['eligible' + p])
        W['preventive'] += int(g['preventiveOverlords'])
        W['blockEnding'] += int(g['blockEndingOverlords'])
        W['forgotBlocks'] += int(g['forgotBlocks'])
        W['forgotLoops'] += int(g['forgotBlockedLoops'])
        W['blockedLoops'] += int(g['blockedLoops'])
        W['gameLoops'] += int(g['lastLiveLoop'])

    # slice analysis: mid + late game (phases 1 and 2)
    cause_week = defaultdict(lambda: defaultdict(float))     # week -> cause -> missed larva
    expo_week = defaultdict(float)                            # week -> hatch loops (mid+late)
    flag_on = defaultdict(lambda: [0.0, 0.0])                 # flag -> [hatch loops, saturated loops] when "could spend"
    flag_off = defaultdict(lambda: [0.0, 0.0])
    flag_week = defaultdict(lambda: defaultdict(lambda: [0.0, 0.0, 0.0, 0.0]))
    cause_total = defaultdict(float)
    cause_phase = defaultdict(lambda: defaultdict(float))
    reactions = []          # (week, seconds from block end to first egg, saturated hatcheries at block end)
    episodes = defaultdict(list)   # cause at start -> episode lengths (s)
    for f, rows in bins.items():
        g = games.get(f)
        if g is None or 'week' not in g:
            continue
        w = g['week']
        last_since = None
        pending = None
        ep_len = 0
        ep_cause = None
        for r in rows:
            (loop, phase, H, S, minerals, sup, since_blk, blk_kind, cam_own, cam_en, en_home, army_fight, army_orders,
             n_larva, n_build, n_creep, n_inject, n_army, n_other, n_act, since_egg, eggs) = r
            phase = int(phase); H = int(H); S = int(S); minerals = int(minerals); since_blk = int(since_blk)
            since_egg = int(since_egg); cam_own = int(cam_own); cam_en = int(cam_en)
            # reaction after a block end
            if since_blk >= 0 and (last_since is None or since_blk < last_since):
                pending = (since_blk, S)
            last_since = since_blk if since_blk >= 0 else None
            if pending is not None and since_egg >= 0 and since_egg <= since_blk:
                reactions.append((w, (since_blk - since_egg) / LOOPS_PER_SECOND, pending[1], phase))
                pending = None
            if phase not in (1, 2):
                continue
            flags = {
                'fightHome': int(en_home) > 0,
                'armyAway': int(army_fight) > 0 or int(army_orders) > 0,
                'camAway': cam_own > HOME,
                'camEnemy': 0 <= cam_en < cam_own,
                'build': int(n_build) > 0,
                'creep': int(n_creep) > 0,
                'inject': int(n_inject) > 0,
                'lowAct': int(n_act) < LOW_ACTIONS,
                'postBlock': 0 <= since_blk <= POST_BLOCK,
            }
            if sup == 'F':
                cause = 'blockedForgot'
            elif sup == 'L':
                cause = 'blockedLoss'
            elif sup == 'M':
                cause = 'maxed'
            elif 0 <= minerals < MIN_MINERALS:
                cause = 'broke'
            elif flags['postBlock']:
                cause = 'postBlock'
            elif flags['fightHome']:
                cause = 'fightHome'
            elif flags['armyAway']:
                cause = 'armyAway'
            elif int(n_build) + int(n_creep) >= 2 and int(n_larva) == 0:
                cause = 'spree'
            elif flags['camAway']:
                cause = 'camAway'
            elif flags['lowAct']:
                cause = 'lowAct'
            else:
                cause = 'other'
            missed = S * BIN / LARVA_SPAWN_LOOPS
            expo_week[w] += H * BIN
            cause_week[w][cause] += missed
            cause_total[cause] += missed
            cause_phase[phase][cause] += missed
            could_spend = sup not in ('F', 'L', 'M') and minerals >= MIN_MINERALS
            if could_spend:
                for k, v in flags.items():
                    tgt = flag_on[k] if v else flag_off[k]
                    tgt[0] += H * BIN
                    tgt[1] += S * BIN
                    fw = flag_week[k][w]
                    if v:
                        fw[0] += H * BIN; fw[1] += S * BIN
                    else:
                        fw[2] += H * BIN; fw[3] += S * BIN
            # episodes: consecutive slices with a saturated hatchery
            if S > 0:
                if ep_len == 0:
                    ep_cause = cause
                ep_len += 1
            elif ep_len:
                episodes[ep_cause].append(ep_len * BIN / LOOPS_PER_SECOND)
                ep_len = 0
        if ep_len:
            episodes[ep_cause].append(ep_len * BIN / LOOPS_PER_SECOND)

    def rate(missed, elig_loops):
        return round(missed / (elig_loops / LOOPS_PER_MINUTE), 3) if elig_loops else None

    nweeks = max(weeks) + 1
    week_rows = []
    for w in range(nweeks):
        W = weeks.get(w, {})
        row = {'week': w, 'start': week_label(w), 'games': int(W.get('games', 0)), 'wins': int(W.get('wins', 0))}
        for p in 'EML':
            row['miss' + p] = rate(W.get('missed' + p, 0), W.get('elig' + p, 0))
        row['preventive'] = int(W.get('preventive', 0))
        row['blockEnding'] = int(W.get('blockEnding', 0))
        row['prevShare'] = round(W['preventive'] / W['blockEnding'], 3) if W.get('blockEnding') else None
        row['forgotPerGame'] = round(W['forgotBlocks'] / W['games'], 2) if W.get('games') else None
        row['forgotPer10'] = round(W['forgotBlocks'] / (W['gameLoops'] / LOOPS_PER_MINUTE) * 10, 2) if W.get('gameLoops') else None
        row['forgotSecPer10'] = round(W['forgotLoops'] / LOOPS_PER_SECOND / (W['gameLoops'] / LOOPS_PER_MINUTE) * 10, 1) if W.get('gameLoops') else None
        ex = expo_week.get(w, 0)
        row['causes'] = {c: (round(cause_week[w][c] / (ex / LOOPS_PER_MINUTE), 3) if ex else None) for c, _ in CAUSES}
        row['flags'] = {}
        for k, _ in FLAGS:
            fw = flag_week[k].get(w)
            if fw:
                row['flags'][k] = [rate(fw[1] / LARVA_SPAWN_LOOPS, fw[0]), rate(fw[3] / LARVA_SPAWN_LOOPS, fw[2]), round(fw[0] / (fw[0] + fw[2]), 3) if fw[0] + fw[2] else None]
        week_rows.append(row)

    # change point on the weekly mid-game rate (two flat segments, weighted by games)
    pts = [(r['week'], r['missM'], r['games']) for r in week_rows if r['missM'] is not None and r['games'] >= 3]
    best = None
    for k in range(2, len(pts) - 1):
        a, b = pts[:k], pts[k:]
        def seg(s):
            wsum = sum(x[2] for x in s)
            m = sum(x[1] * x[2] for x in s) / wsum
            return m, sum(x[2] * (x[1] - m) ** 2 for x in s)
        ma, sa = seg(a)
        mb, sb = seg(b)
        if best is None or sa + sb < best[0]:
            best = (sa + sb, pts[k][0], ma, mb)

    focus_out = None
    if focus is not None:
        fw = (focus - START).days // 7
        def pooled_mid(ws):
            m = sum(weeks[w]['missedM'] for w in ws if w in weeks)
            e = sum(weeks[w]['eligM'] for w in ws if w in weeks)
            return round(m / (e / LOOPS_PER_MINUTE), 3) if e else None
        focus_out = {'week': fw, 'start': week_label(fw), 'date': focus.isoformat(),
                     'before': pooled_mid([w for w in weeks if w < fw]), 'after': pooled_mid([w for w in weeks if w >= fw])}

    names = defaultdict(int)
    for g in games.values():
        if 'week' in g:
            names[g['name']] += 1

    total_missed = sum(cause_total.values())
    flags_out = []
    for k, label in FLAGS:
        on, off = flag_on[k], flag_off[k]
        flags_out.append({'key': k, 'label': label,
                          'rateOn': rate(on[1] / LARVA_SPAWN_LOOPS, on[0]), 'rateOff': rate(off[1] / LARVA_SPAWN_LOOPS, off[0]),
                          'shareOfTime': round(on[0] / (on[0] + off[0]), 3) if on[0] + off[0] else None})

    def med(v):
        v = sorted(v)
        return round(v[len(v) // 2], 1) if v else None

    react_sat = [r[1] for r in reactions if r[2] > 0 and r[3] in (1, 2)]
    out = {
        'generated': datetime.date.today().isoformat(),
        'weekStart': START.isoformat(),
        'player': max(names, key=names.get) if names else '',
        'identityKeys': sorted({g['identityKey'] for g in games.values() if 'week' in g}),
        'focus': focus_out,
        'games': len([g for g in games.values() if 'week' in g]),
        'firstDate': min(g['date'] for g in games.values() if 'date' in g),
        'lastDate': max(g['date'] for g in games.values() if 'date' in g),
        'weeks': week_rows,
        'changePoint': {'week': best[1], 'start': week_label(best[1]), 'before': round(best[2], 3), 'after': round(best[3], 3)} if best else None,
        'causes': [{'key': c, 'label': l, 'missed': round(cause_total[c], 1), 'share': round(cause_total[c] / total_missed, 3) if total_missed else 0,
                    'mid': round(cause_phase[1][c], 1), 'late': round(cause_phase[2][c], 1),
                    'episodeMedianSec': med(episodes.get(c, [])), 'episodes': len(episodes.get(c, []))} for c, l in CAUSES],
        'flags': flags_out,
        'reaction': {'count': len(react_sat), 'medianSec': med(react_sat),
                     'over10s': round(sum(1 for x in react_sat if x > 10) / len(react_sat), 3) if react_sat else None,
                     'byWeek': [[w, med([r[1] for r in reactions if r[0] == w and r[2] > 0 and r[3] in (1, 2)])] for w in range(nweeks)]},
    }
    json.dump(out, open(out_path, 'w'), indent=1)
    print('games', out['games'], out['firstDate'], '..', out['lastDate'])
    print('change point', out['changePoint'])
    for c in out['causes']:
        print('%-36s missed %7.1f share %5.1f%%  mid %6.1f late %6.1f  episodes %5d median %s s' % (
            c['label'], c['missed'], c['share'] * 100, c['mid'], c['late'], c['episodes'], c['episodeMedianSec']))
    for fl in flags_out:
        print('%-55s on %s off %s time %s' % (fl['label'], fl['rateOn'], fl['rateOff'], fl['shareOfTime']))
    print('reaction after block (saturated, mid/late):', out['reaction']['count'], 'median', out['reaction']['medianSec'], 's, >10s', out['reaction']['over10s'])
    for r in week_rows:
        print(r['start'], r['games'], r['missE'], r['missM'], r['missL'], r['prevShare'], r['forgotPerGame'])


GAME_COLS = ['kind', 'file', 'utcMs', 'localOffsetMs', 'identityKey', 'name', 'matchup', 'result', 'replayLoops', 'lastLiveLoop', 'midStart',
             'lateStart', 'endStart', 'missedE', 'missedM', 'missedL', 'missedX', 'eligibleE', 'eligibleM', 'eligibleL', 'eligibleX', 'blocks',
             'blockedLoops', 'openingLoops', 'maxedLoops', 'preventiveOverlords', 'blockEndingOverlords', 'forgotBlocks', 'forgotBlockedLoops']

if __name__ == '__main__':
    if len(sys.argv) < 3:
        sys.exit(__doc__)
    main(*parse_args(sys.argv[1:]))
