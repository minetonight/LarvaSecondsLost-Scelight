"""Released vs new band files: keys added, removed, changed; leagues rated. Usage: python -I compare.py <released dir> <new dir> <out.md>"""
import sys
from pathlib import Path

OLD, NEW, OUT = Path(sys.argv[1]), Path(sys.argv[2]), Path(sys.argv[3])
FILES = ["larva-benchmark-bands", "larva-milestone-bands", "larva-supply-bands", "larva-production-bands", "larva-sq-bands"]
LEAGUE_ORDER = ["bronze", "silver", "gold", "plat", "dia", "masters", "GM", "pro"]


def load(path):
    out = {}
    for line in path.read_text(encoding="utf-8").splitlines():
        if line.startswith("#") or "=" not in line:
            continue
        key, value = line.split("=", 1)
        out[key] = value
    return out


def parts(value):
    """[(label, number or text)] for 'label:value,...' lines; [] otherwise."""
    out = []
    for part in value.split(","):
        if ":" not in part:
            return []
        label, number = part.rsplit(":", 1)
        try:
            out.append((label, float(number)))
        except ValueError:
            return []
    return out


def leagues(value):
    return [lab for lab, _ in parts(value)]


def mmss(loops):
    s = int(round(loops / 22.4)); return "%d:%02d" % (s // 60, s % 60)


def show(value, times):
    p = parts(value)
    if not p:
        return value
    return ", ".join("%s %s" % (lab, mmss(v) if times else ("%.4g" % v)) for lab, v in p)


lines = ["# Released bands against the first Epic 27 bands", ""]
totals = []
for name in FILES:
    old_path, new_path = OLD / ("released-%s.properties" % name), NEW / ("%s.properties" % name)
    old, new = load(old_path), load(new_path)
    times = name == "larva-milestone-bands"
    added = sorted(set(new) - set(old)); removed = sorted(set(old) - set(new))
    changed = sorted(k for k in set(old) & set(new) if old[k] != new[k])
    same = len(set(old) & set(new)) - len(changed)
    tiers_old = sum(len(leagues(v)) for v in old.values()); tiers_new = sum(len(leagues(v)) for v in new.values())
    totals.append((name, len(old), len(new), len(added), len(removed), len(changed), same, tiers_old, tiers_new))
    lines += ["## %s" % name, "", "Keys: %d released, %d new; %d added, %d removed, %d changed, %d unchanged. Tier labels: %d → %d." % (
        len(old), len(new), len(added), len(removed), len(changed), same, tiers_old, tiers_new), ""]
    if added:
        lines += ["Added:", ""] + ["- `%s` = %s" % (k, show(new[k], times)) for k in added] + [""]
    if removed:
        lines += ["Removed:", ""] + ["- `%s` (was %s)" % (k, show(old[k], times)) for k in removed] + [""]
    if changed:
        lines += ["Changed:", ""]
        for k in changed:
            lines += ["- `%s`" % k, "  - released: %s" % show(old[k], times), "  - new: %s" % show(new[k], times)]
        lines.append("")
lines[1:1] = ["", "| file | keys released | keys new | added | removed | changed | unchanged | tier labels released → new |",
              "|---|---:|---:|---:|---:|---:|---:|---|"] + ["| %s | %d | %d | %d | %d | %d | %d | %d → %d |" % t for t in totals] + [""]
OUT.write_text("\n".join(lines) + "\n", encoding="utf-8")
print("\n".join(lines[:12]))
