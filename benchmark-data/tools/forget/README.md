# Larva leaks analysis tools

"When do I forget to spend larva?": a week-by-week coaching report for one Zerg player. Method, output format, traps and the AI checklist: [knowhow/forget-analysis.md](../../../knowhow/forget-analysis.md).

```bash
export SCELIGHT_HOME="..."   # Scelight install; Scelight must not be running
./run_forget_analysis.sh --out <dir> --replays <folder|zip>... --find-players
./run_forget_analysis.sh --out <dir> --replays <folder|zip>... --players <key,key> [--from yyyy-mm-dd] [--to yyyy-mm-dd] [--focus yyyy-mm-dd]
```

| File | Role |
|---|---|
| `run_forget_analysis.sh` | end to end: zips, compile, `LarvaForgetContextDumpCli`, analysis, page |
| `analyze.py` | weekly numbers, causes, risk rates, change point → json |
| `extras.py` | checks, camera × army, money, spending rounds → json |
| `build_report.py`, `report-template.html` | the HTML page (standalone and artifact versions) |

Outputs contain player names and game data: write them outside the repository or under `maintainer-analysis/` (gitignored).
