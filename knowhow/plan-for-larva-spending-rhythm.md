# Larva spending rhythm: hand-off for a new module feature

**What it is.** How often the player comes back to their hatcheries and turns larva into units: the gap between **spending rounds**. A round is a burst of larva→egg morphs; eggs started within 3 s of each other belong to the same round. The metric is the median gap, in seconds, between the starts of consecutive rounds.

**Why it is worth a feature.** It was the strongest finding of the larva leaks analysis ([forget-analysis.md](forget-analysis.md), 728 of the maintainer's ladder games, March–November 2026). Situations (enemy at home, army out, building, creep) changed the missed-larva rate by 0–20%. The rhythm separated good games from bad ones best:

| Games, split by their median gap | Median gap | Mid-game larva missed per hatchery per minute |
|---|---|---|
| fastest quarter | about 12.9 s | 2.09 |
| all games | 15.7 s | 2.40 |
| slowest quarter | about 20 s | 2.63 |

Per week the median gap moved between 13 and 20 s, and the weeks with the shortest gaps were the weeks with the best mid game. Why it matters mechanically: an inject gives 3 larva at once, so a hatchery is at 3 larva the moment the inject pops; every second until the next spending round is lost larva. A player told "your rhythm is 16 s, aim for 12 s" gets one number to practice.

## Where the measured version lives today (dev tools, not the module UI)

| Part | Location | What it does |
|---|---|---|
| Larva→egg events | `LarvaSecondsLostExtMod/src/io/github/minetonight/larvasecondslostextmod/forget/ForgetContextCollector.java`, `onTypeChange` → field `eggStarts` | tracker `UnitTypeChange` to `Egg` from `Larva`, same tag, for the analysed player |
| Eggs per time slice | `forget/ForgetTimelineBinner.java`, columns `eggs` and `loopsSinceEgg` | counts the eggs per 32-loop slice (dev CSV of `LarvaForgetContextDumpCli`) |
| Rounds, gaps, weekly medians, quarter comparison | `benchmark-data/tools/forget/extras.py`, function `flush` (constant `SESSION_MERGE` = 3 s) | merges eggs into rounds, gap = start of round n+1 − start of round n, mid and late game only; median per week; games split into quarters by their median gap |

Limitation of the measured version: it works on 32-loop slices, so gaps come out in steps of 1.43 s (12.9, 14.3, 15.7, 17.1 …). The module version should use the exact egg loops.

## What the core module already has

- **Egg starts per player, exact loops:** `supply/SupplyEventCollector.java` collects `UnitTypeChange → Egg` into `supply/PlayerSupplyEvents.getEggStarts()` (`EggEvent`: loop, egg tag). This runs in every analysis (`LarvaReplayAnalyzer` line ~431 calls `SupplyAnalyzer.analyze`), but the egg list is not exposed on `LarvaAnalysisReport`. Exposing it (or computing the rhythm inside the supply/larva analysis and storing the result) is the cheapest start; no new event parsing is needed.
- **What each egg became:** `PlayerSupplyEvents.getBirths()` (`UnitEvent.birth`, unit type, creator egg tag) gives the unit an egg hatched into, e.g. to leave overlords out or to report drones separately. Killed eggs: `getEggDeaths()`.
- **Larva birth per hatchery:** `UnitBorn Larva` with the hatchery as creator (`knowhow/replay-tracker-facts.md`). The larva tag stays the egg tag, so the exact time each larva waited before being used is available too (birth loop → egg start loop of the same tag).
- **Phases:** `LarvaPlayerPhaseTable` / `LarvaPhaseInterval` (worker-count phases); per-phase stats are built in `LarvaReplayAnalyzer` (line ~977, `new LarvaPhaseStats(...)`).
- **Time basis:** compute in loops, show seconds only through `LarvaGameClock` (`knowhow/time-management.md`; `LarvaTimeBasisGuardTest` fails the build otherwise).

## Suggested definition for the module (open for the epic)

- Input: the player's egg starts (loops), the phase intervals.
- Round: eggs ≤ 3s apart (`LarvaGameClock.secondsToLoops(3)`) chain into one round; round start = its first egg.
- Gap: start of the next round minus start of this round, in loops. Per phase (early, mid, late) and per game: median gap and round count. The analysis used mid + late only; the early game is build-order driven. for the end user the loops are converted to seconds.
- Decisions the epic should make (the analysis did not):
  - **Overlord eggs.** Count them (an overlord is a larva spend) or leave them out (supply, not production)? The analysis counted every egg.
    + maintainer decision: count them, the measurement is larva usage.
  - **Gaps the player could not shorten.** Gaps that overlap a supply block, maxed supply, or no larva on any hatchery are not lapses of rhythm. 
    + Maintainer decision as suggested: leave out a gap if the player had no larva or was blocked/maxed for most of it (the supply zones and the hatchery larva counts are already in the report).
  - **Median or mean.** The median is robust against long fights; the mean punishes long lapses.
    + Maintainer decision: use mean. the goal is to reward larva usage often, larva spam. 
  - **Per-hatchery view.** Optional: the gap between two spends from the same hatchery (egg tag → larva creator hatchery).
    + Maintainer decision: no need.
  - A related, more direct number: **larva wait time** (larva birth → egg start, per larva), or the share of larva that waited longer than N s. It answers "how fast do I use larva" exactly and can sit next to the rhythm.  
    + Maintainer decision: yes, add that metric too.

## How it can be used in the UI (ideas for stories)

- **Single replay page:** 
  + in the phase table (`Spending rhythm: every 15.7 s (mid), 42 rounds`): 
    * a line with larva usage gap per phase, the lower the better probably. rated, if that is valuable metric. 
    * a line with larva wait time per game phase probably rated, if that is valuable metric.
  +  a thin "Larva spent" lane above the hatchery rails below the supply blocks lane (like the overlord lane of the supply rail, `LarvaSupplyRailModelBuilder` / `LarvaSupplyRailPainter`);
    * with a green tick per larva spending round started; long gaps stand out as empty stretches above the red missed-larva zones on the hatchery lanes below.
    * a hover on the tick shows: time of the larva usage; the resources leftover; the supply usage and limit like 70/90; the larva left after the spending moment;
    * if there is larva left, and supply and resources allow more spending, immediately after the usage attempt draw red-ish rounded rectangle like the one in the hatchery lane for more than three larva. the color is different shade of red in order to distinguish the different metrics. at the start of the rectangle write the number of immediately available larva. the length of the rectangle is as small as two-digit number. the rectangle is skipped if a new tick will be drawn over it - in that case draw the tick as red tick and write the larva leftover in the hover tooltip.


- **Multi analysis page:** a row per matchup bucket in the phase tables (median gap per phase), aggregated in `LarvaAggregator` like `LarvaAggregatedSupplyCell` (pool per game medians: median of the game medians, with `k/n`). rated if possible. 
- **Benchmark rating:** league bands follow the existing pattern (`benchmark-data/tools/supply_bands.py`, `milestone_bands.py`; band files `larva-*-bands.properties`; rating formatter like `LarvaSupplyBenchmarkRatingFormatter`). Lower is better. Bands need the benchmark corpus run through the new metric first; no league numbers exist yet. only for those ratings that distinguish skill; 
- **Dev check:** `LarvaForgetContextDumpCli` + `benchmark-data/tools/forget/run_forget_analysis.sh` give the reference numbers for the maintainer's games (above), useful as a sanity check once the module computes the metric on exact loops (expect values close to, not equal to, the sliced ones).

## Verification ideas

- Unit tests on synthetic egg loops: one round, merging at exactly 3 s, gaps across phase borders, a game with no eggs after the opening.
- Golden: the multi-analysis golden (`ant TEST_GOLDEN_MULTI`, fixture `benchmark-data/queensMoved`) gets the new values in its dump.
- Plausibility on real games: the maintainer's median should come out near 15–16 s in the mid and late game; pros should be clearly lower (not measured yet: worth a spike on the pro part of the benchmark corpus before fixing the definition).
