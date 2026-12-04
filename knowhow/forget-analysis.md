# Larva leaks analysis: "when do I forget to spend larva?"

A coaching analysis of one player's ladder games, week by week: missed larva per phase, the supply block rating, and, moment by moment, what was going on while hatcheries sat at 3 larva. The output is one HTML page with SVG charts. It is a dev tool, not part of the module UI.

First built 2026-12-02 for the maintainer's March–November 2026 games (728 ladder games, EU and NA). It runs for any Zerg player whose replays you have.

## Quick start

```bash
export SCELIGHT_HOME="..."      # Scelight install folder, see knowhow/local-paths.md
T=benchmark-data/tools/forget

# 1. Who is in the replays? Prints identity keys (region-S2-realm-id), names and ladder game counts.
$T/run_forget_analysis.sh --out /some/out --replays <folder|zip>... --from 2026-03-01 --find-players

# 2. Run the analysis for the player's accounts (comma separated keys).
$T/run_forget_analysis.sh --out /some/out --replays <folder|zip>... --from 2026-03-01 \
    --players 2-S2-1-1234567,1-S2-1-7654321 [--to 2026-11-30] [--focus 2026-05-01]

# 3. Open /some/out/report.html (complete page) or publish /some/out/report-artifact.html as an artifact.
```

Runtime: about 2 minutes for 13,600 replay files (the metadata filter is fast; only the player's ladder games get a full parse, about 0.3 s each).

Requirements: Java 8 at `/usr/lib/jvm/java-8-openjdk-amd64/bin/java` (or `--java`), `ant`, `python3` (standard library only), a Scelight install, and **Scelight not running** (see Traps).

Keep outputs out of git: they hold player names, accounts and game data. Use a folder under `maintainer-analysis/` (gitignored) or outside the repository. Never write a player's identity keys into a committed file.

## Pipeline

| Step | Tool | Output in `--out` |
|---|---|---|
| Extract zips (each into its own folder) | `run_forget_analysis.sh` | `replays/<zip name>/` |
| Compile the module | `ant COMPILE` | `LarvaSecondsLostExtMod/bin` |
| Filter and analyse every replay, write one game row and the slice rows per game | `LarvaForgetContextDumpCli` (module, dev-only) | `forget.csv`, `forget.err` |
| Weekly numbers, causes, risk rates, change point | `analyze.py` | `forget.json`, `analyze.log` |
| Checks, camera × army table, money, spending rounds | `extras.py` | adds `extras` to `forget.json`, `extras.log` |
| Page | `build_report.py` + `report-template.html` | `report.html`, `report-artifact.html` |

Code: `LarvaForgetContextDumpCli.java`, `forget/ForgetContextCollector.java` (events per player), `forget/ForgetTimelineBinner.java` (slices). Scripts: `benchmark-data/tools/forget/`.

### Which games count

In this order (the reason of every skipped file is a `# skip <file>: <reason>` line in `forget.csv`; the script prints the counts):

1. Ladder: game mode AMM (`LarvaGameKinds.isLadder`).
2. Not against the computer: "Versus A.I." matchmaking is also AMM; the computer has a zero toon.
3. Exactly two players without observers. Archon (two players sharing one army) and team ladder games pass Scelight's 1v1 format check but are left out: the other player's clicks would be mixed in.
4. `--from`/`--to`: the game's local date (UTC time plus the replay's local offset), both ends included.
5. Each game once: copies of the same game (same start time and random seed, e.g. renamed backups, or the same file in two zips) count once.
6. One of `--players` is in the game and plays Zerg.
7. At least 4 minutes (as the multi analysis page).

Steps 1–6 use a cheap metadata parse; only games that pass get the full parse and the module's `LarvaReplayAnalyzer`.

Note: the multi analysis page of the module does not do steps 2, 3 and 5, so its game counts can be higher (on the maintainer's 2026 games: 29 games against the computer and 4 Archon games).

## Output format

`forget.csv` is CSV with `#` header lines. All times are game loops; convert with 22.4 loops per second (`LarvaGameClock.LOOPS_PER_SECOND`). The `file` column is `<running number>|<file name>` because file names repeat across folders (map-named replays such as `10000 Feet LE (4).SC2Replay`).

**`game` row** (one per analysed game): `file, utcMs, localOffsetMs, identityKey, name, matchup, result, replayLoops, lastLiveLoop, midStart, lateStart, endStart` (phase starts; a phase never reached has the game end as its start), `missedE/M/L/X` and `eligibleE/M/L/X` (the module's missed larva and hatchery-eligible loops per phase: rate = missed ÷ eligible loops × 1344), `blocks, blockedLoops, openingLoops, maxedLoops, preventiveOverlords, blockEndingOverlords` (the module's supply analysis, Epic 21), `forgotBlocks, forgotBlockedLoops` (red blocks only).

**`bin` row** (one per 32-loop slice, about 1.4 s, while the player has at least one finished hatchery):

| Column | Meaning |
|---|---|
| `loop` | slice start |
| `phase` | 0 early, 1 mid, 2 late, 3 end (the module's worker-count phases: mid above 36 workers, late above 66, end above 89) |
| `hatcheries`, `saturated` | finished, alive town halls; how many of them sit at 3+ larva (the module's saturation windows). One saturated hatchery for 240 loops = one missed larva |
| `minerals` | latest PlayerStats sample (every 160 loops) |
| `supply` | `-` free, `O` opening block, `F` blocked, overlords forgotten, `L` blocked by lost overlords or hatchery, `M` maxed |
| `loopsSinceBlockEnd`, `lastBlockKind` | since the last F/L block ended (−1: none yet) |
| `camOwnDist`, `camEnemyDist` | camera centre to the nearest own / enemy town hall alive, in cells (−1: no camera event yet) |
| `enemyAtHome` | enemy units seen (damaged: tracker `UnitPositions`) or killed, or own units killed by the enemy, within 20 cells of an own town hall, last 10 s |
| `armyFightingAway` | own army units seen damaged or killed more than 20 cells from every own town hall, last 10 s |
| `armyOrdersAway` | orders to army units with a target point more than 20 cells from every own town hall, last 10 s |
| `larvaOrders, buildOrders, creepOrders, injectOrders, armyOrders, otherOrders` | the player's commands by kind, last 8 s (`Larva/<unit>`, `Drone/<building>`, queen or tumor creep, `SpawnLarva`, orders with army units selected, the rest) |
| `actions` | commands, selections and control group events, last 8 s (6 = about 45 APM) |
| `loopsSinceEgg`, `eggs` | since the last larva became an egg; eggs started in this slice |

## Method

All slice analysis uses mid and late game (phases 1 and 2).

- **Weekly missed larva** (chart 1): the module's phase numbers pooled per week: sum of missed larva ÷ sum of hatchery-eligible minutes. Weeks start on Monday (the Monday of the first game, or `--start` in `analyze.py`). Weeks with fewer than 5 games are drawn hollow.
- **Supply block rating** (chart 2): the module's "preventive overlords" share, pooled per week: block-ending overlords started before the block ÷ all block-ending overlords. League lines from `larva-supply-bands.properties` (`PREVENTIVE_OVERLORDS.ALL`). Weeks with fewer than 5 block-ending overlords are not drawn. Second chart: forgotten (red) blocks per 10 minutes of game.
- **Risk rates** (the dumbbell chart, the verdicts): larva missed per hatchery per minute while a condition holds, against the same rate while it does not, counting only slices where the player **could spend**: at least 50 minerals and not blocked or maxed. This compares like with like; the share of missed larva that happens during a condition mostly measures how common the condition is.
- **Primary cause** (the stacked weekly bars, "where the larva went"): each saturated slice gets the first matching cause: blocked (forgot), blocked (lost), maxed, broke (under 50 minerals), within 20 s after a block, enemy at home, army away, build/creep run (2+ build or creep orders and no larva order in 8 s), camera away (over 20 cells), low activity, other. Read it as where, not why.
- **Camera × army table**: the risk rate in the four combinations of camera at/away from home and army at/away.
- **Spending rounds**: eggs started within 3 s of each other form one round; the gap is the time between round starts (mid and late game). Per week the median; games are split into quarters by their median gap and the mid-game rate of the fastest and slowest quarter compared. Since 3.5 the module has the exact version (Epic 22, `rhythm/`, dev dump `LarvaRhythmDumpCli`); on the maintainer's games it gives 15.6 s against the slices' 15.7 s.
- **Reaction after a block**: after an F/L block ends while hatcheries are saturated, the time to the first egg.
- **Money floated**: minerals in the saturated, could-spend slices (median and middle half).
- **Change point**: the week where the weekly mid-game rate splits into two flat stretches with the least squared error (weeks with at least 3 games, weighted by games). A guess; `--focus <date>` replaces it with the player's real date and compares before/after around it.
- **Periods** in the page text: blocks of 8 weeks (a tail under 4 weeks joins the last block).
- **Verdicts** on the five questions: rate change ≤ +5% No, ≤ +25% Partly, more Yes. Build/creep uses the larger of the two changes. Supply inertia: Yes if the post-block rate change is over 25% or the median reaction is over 10 s; Partly if the change is over 5% or the reaction is over half the median spending gap. "Something else": Yes if low activity adds over 25%, the slowest quarter misses over 15% more than the fastest, or the median float is over 400 minerals.
- **Check**: the slice-based mid and late rates must be within a few percent of the module's (`extras.check`, also in the page footer). On the maintainer's games: mid 2.46 against 2.40, late 3.10 against 3.06. A bigger gap means the slices or the saturation windows are off.

The page text is generated from the numbers (`report-template.html`), so it reads correctly for another player. Hand-written conclusions go in the chat or the page that publishes the report, not into the template.

## For an AI agent

1. Ask for the replay folders or zips, the date range, and which accounts are the player's. If unsure, run `--find-players` and show the top keys; a player can have several accounts (regions, smurfs).
2. Ask whether the player remembers when a change started (`--focus`); otherwise the page shows the detected change week and says it is a guess.
3. Stop Scelight first (`knowhow/running-scelight.md`: `exit` on the dev channel, or SIGTERM if the user allowed it).
4. Run the script. Check the skip-reason counts: many `no tracked player` lines mean a missing account key; many `ERROR` lines mean a parse problem (see `forget.err`).
5. Check `extras.check` (slices within a few percent of the module). Look at `analyze.log` for the cause table and the risk rates.
6. Open the page once (headless Chromium screenshot works: `chromium --headless --screenshot=... --window-size=1000,7400 file://...`) before handing it over. Publish `report-artifact.html` as a private artifact if the user wants a link.
7. Report findings as rates with the comparison, say that they show association, not proof, and name the limits below.

## Limits

- Enemy units are only visible in replays when they take or deal damage (`UnitPositions`, every 15 s) or die, so quiet scouting and the first seconds of a drop are missed.
- "Army away" uses fighting positions and order targets, not the army's real position between them.
- Weekly points with few games swing a lot; compare periods.
- A hatchery at 3 larva with money is counted as missed even when the player banks larva on purpose (e.g. for a remax).

## Traps (all hit while building this)

- **Single-instance lock.** The CLI boots Scelight's runtime, which allows one instance. If Scelight or another CLI run (also a hung one) is alive, the new JVM exits with code 0 and **no output at all**. The script refuses to start when `pgrep -a java` shows a Scelight or module JVM.
- **Working directory.** Run from `LarvaSecondsLostExtMod/` (the script does): the bootstrap reads `boot-settings.xml` from there.
- **Generic getters.** `IEvent.get(...)` is generic; `String.valueOf( event.get( "x" ) )` picks the `char[]` overload and throws `ClassCastException`. Cast to `Object` first. When `main` dies that way, Scelight's non-daemon threads keep the JVM alive: it looks like a hang. Catch `Throwable` in `main` and call `System.exit`.
- **File names repeat.** Map-named replays reuse names across folders and zips; never key games by file name (the CLI's `<n>|<name>` column exists for this). To find the file of a `game` row later (for another tool), match the name and `replayLoops` against the elapsed game loops in the replay's MPQ user-data header (field 3 of the versioned header struct); on the maintainer's 728 games this matched every row to exactly one file, while the running number does not map back (it counts selected games only).
- **Copies.** The same game appears in several zips and under several names; dedupe by start time and random seed, not by name or hash alone.

## Extending

A new condition: add the column in `ForgetTimelineBinner` (`HEADER` and `rows`), compute the flag in `analyze.py` (`FLAGS` and the `flags` dict; the column index list in the `bin` unpacking), and it appears in the dumbbell chart and its table automatically. Mention it in a verdict only if one of the five questions needs it.
