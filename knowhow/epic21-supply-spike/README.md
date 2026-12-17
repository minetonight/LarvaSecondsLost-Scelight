# Epic 21 spike: supply blocks

Throwaway tools behind the findings of [prompts/epic21-supply-blocks.md](../../prompts/epic21-supply-blocks.md) (2026-11-29). Not part of the build.

- `SupplyEventProbe.java.txt`: a `main` class (package `io.github.minetonight.larvasecondslostextmod`, compile it with `bin` on the classpath as in `knowhow/epic17-batch-spike/env.sh.txt`). Per replay it prints the tracker events that matter for supply: PlayerStats food used/made and workers, `UnitBorn`/`UnitInit`/`UnitDone`/`UnitTypeChange`/`UnitDied` of overlords, overseers, eggs, cocoons and town halls, with creator tag, killer and position. Run with Java 8, never while Scelight runs. The corpus run (1,625 replays of `benchmark-data/tmp/bands-replays.tsv`) took about 3 minutes and wrote 57 MB (not kept).
- `cap_ledger_check.py.txt`: rebuilds the cap from events and compares it with every PlayerStats sample (F-2).
- `supply_block_league_table.py.txt`: blocks from samples, start and end pinned to events, causes with the 10 s rule, preventive/reactive overlords, per league (F-3 to F-6). Arguments: probe output, bands list.
- `supply_tuning.py.txt` (second run, with player names and `Larva/*` commands in the probe output): the cause window (5 to 60 s) and the candidate Supply Management metrics against MMR (Spearman), command matching of overlord eggs, the per-league table with the decided rules, and the pro habits of the blog post (F-10 to F-13). Arguments: probe output, repo root (it imports `benchmark-data/tools/benchmark_bands.py` for leagues). The second probe run wrote 78 MB (not kept).
