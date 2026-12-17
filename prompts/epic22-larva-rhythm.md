# Epic 22 — Larva spending rhythm and larva wait time

The replay page shows when a hatchery sat at 3 larva and how much larva was missed. It does not show **how often the player comes back to spend larva**. The larva leaks analysis found that this rhythm separated good games from bad ones better than any situation it tested. This epic adds two numbers to the module: the **spending gap**, the mean time between spending rounds, and the **larva wait**, the mean time a larva waits from birth until it becomes an egg. Both go into the phase tables of the replay page and the multi page. Each gets a league ranking if it separates skill on the benchmark corpus. The replay page also gets a thin **Larva spent** lane above the hatchery rails: one tick per spending round, and a box after the tick when larva, minerals and supply were all left.

Written for the maintainer and for the agents that will implement this epic. The maintainer's hand-off and decisions are in [knowhow/plan-for-larva-spending-rhythm.md](../knowhow/plan-for-larva-spending-rhythm.md) (restated in 0.1). The measured version comes from the larva leaks analysis ([knowhow/forget-analysis.md](../knowhow/forget-analysis.md), 728 of the maintainer's ladder games, March–November 2026). Unlike Epics 20 and 21, the epic was written before its corpus spike. Story S01 ran it on 2026-12-03 (F-6 to F-11); the items marked *spike* in sections 3 and 4 have their outcome in §4. Implementation details per story: [epic22-stories.md](epic22-stories.md).

## 0. Summary

- **Why.** On the maintainer's games, the fastest quarter of games by median gap (about 12.9 s) missed 2.09 larva per hatchery per minute in the mid game; the slowest quarter (about 20 s) missed 2.63. Situations (enemy at home, army out, building, creep) moved the missed-larva rate by 0–20% (F-1). A player told "you spend every 16 s, aim for 12 s" has one number to practice.
- **The module already has the inputs.** Exact egg-start loops are in `supply/PlayerSupplyEvents.getEggStarts()` (Epic 21). Larva births with their tag are seen in `LarvaReplayAnalyzer`, and a larva keeps its tag when it becomes an egg, so each larva's wait is exact. Supply zones are in `PlayerSupplyAnalysis`. Phases are in `LarvaPlayerPhaseTable` (F-2).
- **The definition is mostly decided** (0.1): count every egg, overlords included; a round is eggs at most 3 s apart; leave out gaps the player could not shorten; use the **mean**, not the median; no per-hatchery view; add the larva wait.
- **One rule needs measuring before it is fixed.** "Leave out a gap if the player had no larva for most of it" also leaves out the gaps of a player who spends all larva at once and then waits for the next larva. That player is doing it right (F-4). The spike compares that rule with subtracting the time without larva (OQ-1).
- **The spike (S01, 1,988 player-games, silver to pro):** the spending gap follows MMR more closely than any larva metric the module rates today (Mid: pros 7.4 s, silver 20.3 s, ρ −0.72 against −0.58 for the missed-larva rate), in Early, Mid and Late (F-6). No default changed (F-7, F-9). The larva wait mostly repeats the missed-larva rate (ρ 0.87–0.94, F-8), so it is shown without a ranking (OQ-10, maintainer). On the maintainer's games the exact version matches the sliced one: 15.6 s against 15.7 s (F-10).
- **Plan.** Spike → larva life collector → rounds and gaps → larva wait → report → dump CLI and golden → phase table rows → Larva spent lane → bands → ranking rows → multi page → help and release 3.5.

### 0.1 The maintainer's decisions (from the hand-off)

| Topic | Decision |
|---|---|
| Overlord eggs | **Counted.** The measurement is larva usage. |
| Gaps the player could not shorten | **Left out** if, for most of the gap, the player had no larva or was supply blocked or maxed. Supply zones and larva counts are already in the report. |
| Median or mean | **Mean.** The goal is to reward using larva often. The mean punishes long lapses. |
| Per-hatchery view | **No.** |
| Larva wait time | **Yes**, add it next to the rhythm. |
| Single replay page | A phase-table row for the gap per phase and one for the larva wait per phase, each rated if it is a skill metric. A thin **Larva spent** lane above the hatchery rails, below the supply rail: a green tick per round; a hover with the time, the resources left, supply used/cap (`70/90`) and the larva left. If larva is left and supply and resources allow more spending, a reddish rounded box right after the tick, in a red that differs from the hatchery lane's, with the number of larva left at its start, about as wide as a two-digit number. If the next tick would be drawn over the box, the box is skipped, the tick is drawn red and the tooltip gives the larva left. |
| Multi page | A row per phase-table bucket, aggregated like the other phase rows; rated if possible. |
| Benchmark | League bands as the existing ones; lower is better; only for ratings that separate skill. |

## 1. Sources

- **Hand-off:** [knowhow/plan-for-larva-spending-rhythm.md](../knowhow/plan-for-larva-spending-rhythm.md): the finding, where the measured version lives, what the module has, the decisions, UI ideas.
- **The measured version (dev tools):** `forget/ForgetContextCollector.java` (`onTypeChange` → `eggStarts`), `forget/ForgetTimelineBinner.java` (eggs per 32-loop slice), `benchmark-data/tools/forget/extras.py` (`flush`, `SESSION_MERGE` = 3 s; module phases 1 and 2 = Mid and Late). It works on 32-loop slices, so its gaps come in steps of 1.43 s.
- **Corpus for the spike and the bands:** the band list (`benchmark-data/tmp/bands-replays.tsv`, `benchmark_bands.py list`) and the milestone list with ZvZ opponents (`benchmark-data/tmp/milestone-replays.tsv`, `ant MILESTONE_BANDS`), as in Epic 21 §1.

## 2. What we know already

### F-1 The finding (larva leaks analysis, sliced)

| Games, split by their median gap | Median gap | Mid-game larva missed per hatchery per minute |
|---|---|---|
| fastest quarter | about 12.9 s | 2.09 |
| all games | 15.7 s | 2.40 |
| slowest quarter | about 20 s | 2.63 |

- Per week the median gap moved between 13 and 20 s. The weeks with the shortest gaps were the weeks with the best mid game.
- One player, median not mean, every gap kept, slices of 1.43 s. The module's numbers will be close to these, not equal.

### F-2 What the module has

| Need | Where | Note |
|---|---|---|
| Egg starts, exact loops, per player | `supply/SupplyEventCollector` → `PlayerSupplyEvents.getEggStarts()` (`EggEvent.start`: loop, tag) | Collected in every analysis (`SupplyAnalyzer.analyze`, `LarvaReplayAnalyzer.buildSupplyAnalyses`), but not kept on `LarvaAnalysisReport`. |
| What an egg became | `PlayerSupplyEvents.getBirths()` (unit type, creator egg tag), `getEggDeaths()` | Only needed for the tooltip ("3 drones, 1 overlord"). |
| Larva births | `LarvaReplayAnalyzer`, `UnitBorn` of `Larva` (combined tag, creator hatchery) → `larvaByTag`; leaves on `UnitTypeChange` (egg) or `UnitDied` | The larva tag is the egg tag, so birth → egg start is exact per larva. The analyzer only keeps larva that its hatchery heuristic assigned. |
| Larva count per hatchery over time | `HatcheryLarvaTimeline.getCountPointList()` | Assigned larva only. |
| Supply zones | `PlayerSupplyAnalysis.getBlocks()` (`SupplyZone.Kind`: block, maxed, opening; start and end loops) | |
| Minerals, gas, supply at a loop | `LarvaPlayerResourceSnapshot` (PlayerStats, every 160 loops = 7.1 s); `buildSnapshotTooltipLines` and `formatSupply` in `LarvaTimelineModelBuilder` | Sampled, not exact. |
| Phases | `LarvaGamePhase` EARLY, MID (36 workers), LATE (66), END (89); `LarvaPlayerPhaseTable.getPhaseInterval` | Four phases, not three. |
| Time basis | `LarvaGameClock` (`LARVA_SPAWN_LOOPS` 240, `INJECT_CYCLE_LOOPS` 641, `PLAYER_STATS_INTERVAL_LOOPS` 160) | `LarvaTimeBasisGuardTest` fails the build on any other conversion. |
| Phase bands | `benchmark_bands.py` (`phase-rates.csv` from `LarvaPhaseRateDumpCli`, per phase, All matchups, league medians; "a phase needs two tiers or more, otherwise n/a"), `larva-benchmark-bands.properties`, `LarvaPhaseBenchmarkRatingFormatter` | The new metrics can join this file and tool (3.6). |
| Lanes on the replay page | `LarvaSupplyRailModelBuilder`, `LarvaSupplyRailPainter`, `LarvaRailStyle` (the overlord lane: 6 px rounded track, 4 px above the rail, name left of it) | The Larva spent lane copies this look. |

### F-3 Larva arrive in steps

A hatchery below 3 larva makes one every 240 loops (10.7 s). An inject pops 3 at once, every 641 loops (28.6 s) per queen. With one or two hatcheries, the player often has **no larva at all** right after a round that used everything.

### F-4 The "no larva for most of the gap" rule hits good play

Take one hatchery. A good player spends all 3 larva in one round, then gets the next larva 10.7 s later and spends it at 11.5 s. The player had no larva for 10.7 of 11.5 s (93%), so the maintainer's rule leaves the gap out. A careless player keeps 3 larva for 15 s; that gap stays in. So the rule keeps mostly the gaps where larva sat unused, and the early game, with few hatcheries, loses most of its gaps.

- Mid and late game, with 3+ hatcheries and injects, the player almost always has larva, so the rule changes little there.
- **Alternative:** subtract the time without larva (and blocked or maxed time) from the gap instead of dropping it. Then 11.5 s becomes 0.8 s, and 15 s stays 15 s. That is close to the larva wait (F-5), so the two numbers may say the same thing.
- The spike measures both versions and the plain gap (OQ-1).

### F-5 The larva wait is the direct number

- Per larva: egg start minus birth, in loops. It answers "how fast do I use larva" exactly, and it has no exclusion problem: a larva that does not exist cannot wait.
- It may be close to the missed-larva rate the phase table already shows (a hatchery at 3 larva is a hatchery whose larva wait). The spike checks the correlation between them (S01).
- Larva that never become eggs: killed (with the hatchery or by splash), or alive at the game end. Default: left out of the mean, counted in the dump (OQ-4).

### How S01 measured (2026-12-03)

- **Probe.** `RhythmProbe` ([knowhow/epic22-rhythm-spike/RhythmProbe.java.txt](../knowhow/epic22-rhythm-spike/RhythmProbe.java.txt)), compiled with the module's `bin`, run with Java 8. Per listed player it runs `LarvaReplayAnalyzer.analyze` (phase intervals, missed-larva rate per phase, supply zones) and one own pass over the tracker events: every larva's birth and end (egg, died, alive at the end) and every egg start. 2,016 lines in 52 s.
- **Corpus.** `benchmark-data/tmp/milestone-replays.tsv`: primary Zergs plus the ZvZ opponents with their own league (as Epic 21 §1, second run). **1,988 player-games** (silver 147, gold 123, plat 267, dia 390, masters 269, GM 369, pro 423); 28 lines had no phase table or no larva. 390,375 eggs. Every egg start had a larva birth, and no larva ended any other way than egg, death or game end.
- **Phases reached** (games): Early 1,988, Mid 1,443, Late 668, End 124 (only GM and pro reach 20 games in End).
- **Method.** Per player-game and phase the candidate values; league medians of the per-game values; Spearman ρ with MMR over the ladder player-games (pros have no MMR); negative ρ = lower is better. Script: [rhythm_tuning.py.txt](../knowhow/epic22-rhythm-spike/rhythm_tuning.py.txt). Probe output: `benchmark-data/tmp/epic22-rhythm-probe.tsv` (not committed).

### F-6 The spending gap follows skill more closely than any rated larva metric

League medians of the per-game values, in seconds (gap: mean of kept gaps, 3 s rounds, the 50% rule; larva wait: mean). The missed-larva rate is the phase table's existing ranked metric.

| phase | metric | silver | gold | plat | dia | masters | GM | pro | ρ with MMR |
|---|---|---:|---:|---:|---:|---:|---:|---:|---:|
| Early | spending gap | 14.8 | 14.1 | 13.0 | 12.0 | 10.9 | 9.8 | 8.4 | **−0.545** |
| Early | larva wait | 19.5 | 15.2 | 12.8 | 12.2 | 10.2 | 8.5 | 6.1 | −0.504 |
| Early | missed larva / htch / min | 1.48 | 1.27 | 0.93 | 0.80 | 0.57 | 0.42 | 0.16 | −0.357 |
| Mid | spending gap | 20.3 | 19.7 | 16.9 | 14.3 | 11.4 | 9.2 | 7.4 | **−0.715** |
| Mid | larva wait | 31.0 | 26.3 | 20.3 | 17.5 | 13.2 | 10.8 | 5.8 | −0.636 |
| Mid | missed larva / htch / min | 3.32 | 2.99 | 2.64 | 2.40 | 1.88 | 1.46 | 0.71 | −0.582 |
| Late | spending gap | 30.7 | 24.1 | 18.9 | 16.2 | 13.9 | 10.8 | 8.5 | **−0.623** |
| Late | larva wait | 43.4 | 28.1 | 24.9 | 19.5 | 17.2 | 15.1 | 12.1 | −0.401 |
| Late | missed larva / htch / min | 3.97 | 3.82 | 3.02 | 2.87 | 2.27 | 2.06 | 1.53 | −0.424 |
| End | spending gap | | | | | | 12.8 | 11.4 | −0.464 |

- The gap falls with every league in Early, Mid and Late, and its ρ is the strongest of all candidates in every phase. In Mid, pros start a round every 7.4 s, silver every 20.3 s.
- **The early game separates too** (ρ −0.55, against −0.36 for the missed-larva rate). The expectation of OQ-5, "Early will likely be `n/a`", was wrong.
- Rounds per phase are no skill metric (they follow the phase length; ρ +0.2 to +0.4, not in league order).

### F-7 The gap rule and the merge window change little (OQ-1, OQ-2, OQ-9)

ρ with MMR, ladder player-games:

| variant | Early | Mid | Late | End |
|---|---:|---:|---:|---:|
| **kept gaps, 50% rule, 3 s rounds** (default) | −0.545 | −0.715 | −0.623 | −0.464 |
| kept gaps, 75% rule | −0.561 | −0.723 | −0.631 | −0.429 |
| all gaps | −0.565 | −0.728 | −0.633 | −0.414 |
| all gaps minus their unusable time | −0.500 | −0.704 | −0.603 | −0.518 |
| kept gaps, 2 s rounds | −0.549 | −0.719 | −0.627 | −0.443 |
| kept gaps, 5 s rounds | −0.307 | −0.595 | −0.521 | −0.448 |

- No variant beats the default by 0.05 or more, so the defaults stay: the maintainer's rule at 50%, 3 s rounds.
- F-4 was right about who loses gaps: in Early, pros keep 52% of their gaps and silver 70%; in Mid 79% and 93%; in Late 89% and 92%. It does not hurt the ranking: the kept-gap mean still separates the leagues (F-6).
- 5 s rounds are clearly worse: they merge separate rounds.

### F-8 The larva wait mostly repeats the missed-larva rate

Spearman ρ between per-game values, all player-games with both:

| phase | larva wait ~ missed larva | spending gap ~ missed larva | spending gap ~ larva wait |
|---|---:|---:|---:|
| Early | +0.881 | +0.643 | +0.742 |
| Mid | +0.936 | +0.778 | +0.829 |
| Late | +0.868 | +0.705 | +0.748 |
| End | +0.826 | +0.614 | +0.717 |

- The larva wait is above the 0.8 limit of the epic's risk in every phase: it says what the missed-larva row already says. The spending gap stays below it: it adds information.
- By ρ with MMR the wait is stronger than the missed-larva rate in Early and Mid, weaker in Late and End (F-6).
- **Wait outside supply zones** (block and maxed time taken out of each larva's wait) does not help: ρ with MMR −0.472, −0.631, −0.405 (Early, Mid, Late), still 0.82–0.92 with missed larva.
- **Share of larva that waited over N s** (OQ-4): as good as the mean in Early and Mid (over 5 s: −0.507, −0.634) and better in Late and End (−0.536 and −0.368 against −0.401 and −0.211). The mean is pulled up by a few larva that wait very long in the late game.

### F-9 The matchups need no own bands (OQ-8)

Per matchup and phase, the league medians of the gap and the wait were compared with All. A cell is flagged if it differs from All by more than the median distance between neighbouring leagues. Flagged: spending gap Mid ZvT silver; larva wait Early ZvT gold, Mid ZvT plat, Late ZvP GM, ZvT GM, ZvZ pro. Single cells in different matchups and leagues, no matchup off across its leagues: the bands stay per phase, All matchups.

### F-10 Sanity check on the maintainer's games (F-1)

The 728 games of the larva leaks analysis, probed the same way ([maintainer_sanity.py.txt](../knowhow/epic22-rhythm-spike/maintainer_sanity.py.txt); output not committed):

| | sliced analysis (F-1) | exact loops |
|---|---:|---:|
| pooled median gap, Mid and Late | 15.7 s | **15.6 s** |
| fastest quarter: game median gap at its edge, Mid missed larva | about 12.9 s, 2.09 | 12.6 s, 2.01 |
| slowest quarter: game median gap at its edge, Mid missed larva | about 20 s, 2.63 | 19.4 s, 2.62 |

- The exact version agrees with the sliced one (the missed values: pooled there, mean of games here).
- Module-style values (median over the games): Mid spending gap 18.1 s, larva wait 18.0 s; the pooled mean of the Mid and Late gaps is 19.2 s, against a median of 15.6 s (the mean weighs long lapses, as the maintainer wanted).
- Coaching note: the maintainer's Mid gap (18.1 s) lies between the gold and plat medians (19.7 and 16.9 s), while the Mid missed-larva rate (2.25) lies between dia and masters. The rhythm is the weaker skill.

### F-11 The rated set

Rule of epic 3.6: league medians fall silver to pro with at most one non-falling step, and ρ with MMR at least as strong as the missed-larva rate's in that phase.

| metric | Early | Mid | Late | End |
|---|---|---|---|---|
| spending gap | **rated** | **rated** | **rated** | passes on two leagues only (GM, pro); `benchmark_bands.py` decides (it needs two tiers from the primary list) |
| larva wait | passes | passes | fails (−0.401 vs −0.424) | fails |

The larva wait passes the rule in Early and Mid but repeats the missed-larva rate (F-8, ρ 0.88 and 0.94). The epic's risk says to rate only the stronger of two such metrics, and there the wait is the stronger one. That would take the ranking away from today's missed-larva row in Early and Mid. **Maintainer decision (2026-12-03, OQ-10): the larva wait is not rated**; the missed-larva row keeps its ranking.

### F-12 The module on the corpus (S06, S10, 2026-12-03)

- `LarvaRhythmDumpCli --summary` over `benchmark-data/tmp/milestone-replays.tsv` (4,223 player-phase lines): the league medians of the spending gap and the larva wait equal the S01 probe's in every league and phase (largest relative difference 0.0000). No egg start without a larva birth, no odd larva end.
- Bands (`ant BENCHMARK_BANDS`, primary Zergs only, loops): Early silver 334 → pro 187 (14.9 s → 8.4 s), Mid 470 → 166 (21.0 s → 7.4 s), Late 716 → 191 (32.0 s → 8.5 s); every league in order. Late gold has 19 games and is dropped (one game short of 20). The existing `spawned` and `missed` bands did not change. Report: `benchmark-data/exports/benchmark-bands.md`.

### F-13 What the replay page shows (S09, 2026-12-03)

- **Leftover boxes are rare at 1280 px for fast players.** On a 10-minute ladder ZvZ at a 1000 px page (a 1280 px window), about a third of the rounds that left larva get their box; the rest are red ticks. On a pro ZvP at the same width, one box in the whole game, everything else red ticks: pros start a round every 7–8 s, about 7 px apart, narrower than even a one-digit box. At 1640 px (a 1920 px window) boxes show well, and they sit right above the red 3-larva zones of the hatchery rails. Screenshots: `knowhow/epic22-larva-spent-lane.png` (1640 px), `knowhow/epic22-larva-spent-lane-pro-1000px.png`. The story's check (fewer than one in five boxes at 1280 px: bring options to the maintainer) is met for pro games; the lane stays as the maintainer specified, options are in §8.
- **"Could have made more" is a weak skill signal.** On all 1,573 primary player-games, with the maxed-out fix (F-14), the share of rounds flagged (larva left, and minerals and supply for more at the next snapshot, not maxed at the round end): silver 49.7%, gold 47.1%, plat 47.1%, dia 46.1%, masters 47.7%, GM 46.1%, pro 43.3%. Rounds that left any larva: silver 69% to pro 59%. (Before the fix, on 420 games, 60 per league: silver 54% to pro 43%.) Pros leave larva less often, but every league leaves larva after more than half of its rounds; the red ticks and boxes describe the round, they do not rate the player. The minerals come from the snapshot after the round (up to 7.1 s later), so they include some income.

### F-14 Maintainer review on 3.5 (2026-12-03)

- **Maxed out is not "could have made more".** At 200/200 the overlord rule (100 minerals) flagged rounds and drew boxes over the black maxed zones (Serral, ZvT, "Larva left: 11 (you could have made more)" at 200/200). Two fixes: an overlord counts only below the 200 cap (`RhythmAnalyzer.isCapReached`), and a round that ends inside a MAXED supply zone is never flagged (`maxedIntervals`, `RoundSnapshot.isMaxedAtEnd`): the snapshot comes up to 7 s after the round, and units that died in between free supply the player did not have. The tooltip says `Larva left: 11 (maxed out)` or `(maxed out at 12:44)`, with no penalty text. Boxes that remain in a maxed game sit between the black zones, after fights freed supply. Golden: 5 rounds changed to `false`.
- **Plurals:** `unitName` built `roachs`; `plural()` adds `es` after s, x, z, ch, sh and `ies` after consonant + y. The only larva unit affected is the roach.
- **No "you" in the module:** the tooltip says `(minerals and supply allowed more)`; supply loss tooltips say `near the player's bases`; the multi page help line says `the player's averages`; the help page, the multi tip and the update checkbox tool tip are impersonal (the player is often not the user: a replay of Serral is not "you"). The download page and the manifest still address the reader; they are a product page.
- **Spending is not timed by injects (blog).** An inject's larva are born as three births 4 loops apart, so pops can be found in the larva lives. In the mid game the share of rounds that start within 5 s after any of the player's inject pops equals the share of time those windows cover, in every league (all player-games: silver 24.5% of rounds in 25.2% of the time, pro 29.7% in 28.6%; at most 2.7 points apart, masters). A 3 s window and the late game give the same picture. Eggs lean a little towards the windows for pros (37% of eggs): rounds after a pop are bigger. Rounds per inject (29 s) in the mid game: silver 1.4, pro 3.9. Script: `knowhow/epic22-rhythm-spike/inject_sync.py.txt` on the S01 probe output.
- **The maintainer's four stats** (728 ladder games March–November 2026, median MMR 3,072, plat on EU and NA; pooled; league scale = position between the band medians, plat 3.0, dia 4.0): larva generated Mid 6.62 (3.3), Late 4.77 (3.1); larva missed Mid 2.40 (**4.1**), Late 3.06 (3.8); supply preventive share 42.5% (3.1); spending gap Mid 17.7 s (3.0), Late 23.1 s (**2.2**). Module ratings of the pooled values: gap top 60% plat (Mid), top 65% plat (Late, gold has no Late band), missed top 60% dia (Mid), supply top 70% plat. The rhythm is the weakest of the four (Mid: tied with supply; Late: a league behind), the missed larva the strongest. In the blog as % from the plat / dia median, + = better: generated Mid +3/−6, Late +3/−19; missed Mid +10/+3, Late +8/−3; supply +2/−20 (league pooled share); gap Mid +1/−20, Late −16/−42 (medians from `benchmark-bands.md`, supply from `supply-bands.md`). How: the forget run's game list matched to files by the replay length in the MPQ header (file names repeat, see `knowhow/forget-analysis.md`), `LarvaPhaseRateDumpCli` over that list, the scaled rating from the replays' init data.

### F-15 3.5.1: maxed out from 198.5 (2026-12-14)

- **One maxed rule:** `SupplyUnits.isMaxed`: cap 200 and **198.5 or more used** (maintainer: lenient; until 3.5 the rail used `used > 199` and the Larva spent lane "less than 1 free", the same threshold written twice). Used by the supply rail's black zones (`SupplyBlockDetector`), the lane's `RhythmAnalyzer.isMaxed` ("(maxed out at 12:44)") and `couldSpend` (a maxed snapshot is never a leftover box, even with 1 or 1.5 free).
- **Why 199.5 looked unmarked:** in the 1,850 corpus replays every 199.5/200 sample is maxed; the 68 samples at 199.5 or 200 outside a zone sit at a zone's end. A maxed zone ends at the first own unit death after the last maxed sample, whatever it cost, so a sample taken in the loop a fight starts lies on the end, and a zone of 1–15 loops is invisible on the rail. The maintainer keeps that rule ("it detects starts of fights"); documented in `SupplyZone.Kind.MAXED`, the help page and `epic21-supply-blocks.md`.
- **Effect:** corpus samples at the cap newly maxed: 1,006 at 198.5, 1,764 at 199. Goldens: supply one new 117-loop maxed zone (fixture ZvT at 16:22, maxed 84 → 201 loops); rhythm one late gap with 117 more unusable loops, still kept. Multi and scenario goldens unchanged. The bands were not regenerated (only late-game gaps near the cap can move).

## 3. Design

Items marked *spike* are defaults that S01 may change. The epic's §2 and §4 get the measured values.

### 3.1 Definitions

- **Egg start:** `UnitTypeChange Larva → Egg` of a larva the player owns (`EggEvent.start`). Every egg counts, overlords included (0.1).
- **Round:** egg starts that chain with gaps of at most `ROUND_MERGE_LOOPS` = `LarvaGameClock.secondsToLoops( 3 )` (67 loops, *spike*: 2 and 5 s checked). Round start = its first egg, round end = its last egg. A round has its egg count.
- **Gap:** start of round n+1 minus start of round n, in loops. The last round has no gap.
- **Phase of a gap:** the phase that contains the gap's first round (OQ-3).
- **Unusable time of a gap:** loops inside the gap where the player had **no larva on any hatchery**, or was in a supply zone (block, maxed or opening).
- **Kept gap:** the maintainer's rule: unusable time at most half of the gap (OQ-1, OQ-2). *Spike* alternative: every gap kept, its length minus the unusable time.
- **Spending gap of a phase:** mean of the kept gaps in loops; shown in seconds through `LarvaGameClock`. No kept gap: no value (`n/a`).
- **Player's larva count:** a step function from the player's own larva births and ends (egg start, death), every larva of the player, not only the ones the hatchery heuristic assigned.
- **Larva wait:** per larva that became an egg: egg start loop minus birth loop. The phase of the larva is the phase of its birth (OQ-3). **Larva wait of a phase:** mean over its larva. Also in the dump: median, and the share of larva that waited more than N s (N *spike*: 5, 10, 15 s) (OQ-4).

### 3.2 Per player and phase

| Value | Shown | Rated |
|---|---|---|
| Spending gap (mean of kept gaps), kept and all gaps | phase tables | if the spike says it separates leagues |
| Rounds | phase table cell, in brackets | no |
| Larva wait (mean) | phase tables | if the spike says it separates leagues |
| Larva wait median, share > N s, unused larva | dump only | no |

### 3.3 Code structure

New package `io.github.minetonight.larvasecondslostextmod.rhythm`, like `supply/`:

| Class | Job |
|---|---|
| `LarvaLifeCollector` | One pass over the tracker events, as `SupplyEventCollector`: per player every larva's birth loop, tag and creator hatchery, and its end (egg start or death, with the loop). Independent of the hatchery assignment heuristic. |
| `LarvaLife`, `PlayerLarvaLives` | Immutable larva lives; `larvaCountAt( loop )`, `noLarvaLoops( from, to )` from the step function. |
| `SpendingRoundDetector` | Rounds from the egg-start loops (`ROUND_MERGE_LOOPS`). |
| `SpendingGapFilter` | Gaps with their unusable time (larva count, `SupplyZone`s), kept flag and reason (`NO_LARVA`, `SUPPLY`, `KEPT`). |
| `LarvaWaitCalculator` | Wait per larva, per-phase mean, median, share > N s, unused count. |
| `RhythmPhaseStats`, `SpendingRound`, `SpendingGap`, `PlayerRhythmAnalysis` | Immutable results. A round also has what the lane needs: larva left after the round, resources and supply of the first sample at or after the round end, and the could-spend flag (OQ-6). |
| `RhythmAnalyzer` | Facade: collector, rounds, gaps, waits for every Zerg player, given the egg starts, supply zones and phase intervals. |

- `LarvaAnalysisReport.getRhythmAnalysisByPlayerName()`. `LarvaReplayAnalyzer` only calls `RhythmAnalyzer` after the supply analysis and the phase tables. `LarvaLifeCollector` makes its own pass over the tracker events, as `SupplyEventCollector` does, and sees the egg starts itself (a larva's `EGG` end), so `rhythm/` does not depend on the supply collector's internals.
- Constants in `LarvaGameClock` or `rhythm/` through `LarvaGameClock.secondsToLoops`: `ROUND_MERGE_LOOPS`, the wait threshold.
- Java 7 source, loops only, tests on synthetic events in `test/.../rhythm/`.

### 3.4 Replay page

**Phase table** (`LarvaPhaseTableViewModels.SINGLE_REPLAY_ROW_LABELS`), after `larva missed ranking` (OQ-7):

| Row | Cell |
|---|---|
| `Spending gap [s (rounds)]` | `15.7 (42)` |
| `spending gap ranking` | `top 30% **dia**`, as the larva rows; `n/a` without bands for that phase |
| `Larva wait [s]` | `6.4` |
| `larva wait ranking` | as above |

A ranking row exists only for a metric that gets bands in at least one phase (S01). Without bands the value row stays and the ranking row is left out.

**Larva spent lane** (per player, between the Supply Management rail and the first hatchery rail):

- In the overlord lane's look (`LarvaRailStyle`): a 6 px rounded gray track, named `Larva spent` left of it, as `Overlords` and `Inject`.
- **Tick** per round at the round start: 2 px, green (67, 160, 71) as the preventive overlord line. Long gaps show as empty track above the hatchery rails' red zones.
- **Leftover box** when larva is left after the round and the player could spend (OQ-6): a rounded box right after the tick, as wide as two digits in the lane font, the number of larva left at its start, in a red unlike the hatchery 3-larva zone (picked in S09, checked on a screenshot). If the next tick falls inside the box: no box, the tick is red, and the tooltip says the larva left.
- **Tooltip** (HTML like the supply tooltips, times through `LarvaGameClock.format`):

```
<b>Larva spent: 4 eggs</b>
Round: 7:42 - 7:44 (3 drones, 1 overlord)
Gap since the last round: 0:14
Larva left: 3 (minerals and supply allowed more)
Supply: 70/90 at 7:46
Resource snapshot: 7:46
Minerals: 325, Gas: 120
```

- Hotspots on ticks and boxes only. Supply-rail and hatchery-rail pixels must not change. The phase table grows by up to four rows, so its pixel references (`test/resources/phase-table-wide.png`, `phase-table-narrow.png`) and `LarvaTimelinePreviewComp.PHASE_TABLE_HEIGHT` are regenerated, with a reviewed diff, in S07 (value rows) and S11 (ranking rows).

### 3.5 Multi page

- In each matchup table (`LarvaMultiAnalysisViewModelBuilder.PHASE_ROW_LABELS`), the same four rows as on the replay page.
- Value: **pooled** over the bucket's games, as the larva rows are (`LarvaAggregator`, D-1/D-2: summed counts and loops). Spending gap = sum of kept-gap loops / number of kept gaps; rounds = mean rounds per game in the phase; larva wait = sum of wait loops / number of larva that became eggs. Not the median of game medians from the hand-off, since the maintainer chose the mean. `HELP_LINE` already says that these values sit closer to the middle than single games.
- Aggregated in `LarvaAggregationPlayerRecord` (per phase: kept gaps, kept-gap loops, rounds, waited larva, wait loops) → `LarvaAggregator` → `LarvaAggregatedPhaseCell`.

### 3.6 Benchmark

- **Dump:** `LarvaPhaseRateDumpCli` gets columns per phase: spending gap (kept, loops), rounds, larva wait (loops). `phase-rates.csv` then carries everything the phase bands need.
- **Bands:** `benchmark_bands.py` gets the metrics `gap` and `wait`, **lower is better**, per phase, All matchups, league medians of the per-game values, its existing rules (20 replays per league, tier start halfway between medians, a phase needs two tiers). Values in **loops**, as the milestone bands (time basis rule). Keys in `larva-benchmark-bands.properties`: `gap.MID=silver:…,gold:…`, `wait.MID=…`. `LarvaPhaseBenchmarkRatingFormatter` gets `rankSpendingGap` and `rankLarvaWait`.
- **Careful:** `LarvaPhaseBenchmarkRatingFormatter.parse` throws on any key other than `spawned.*` and `missed.*`, and a failed load turns every phase ranking into `n/a`. The parser must accept the new keys before the band file has them (S10).
- **Per matchup** only if S01 finds that the matchups differ by more than one league step in a phase (as Epic 21 needed for supply). Then a separate band file, as `larva-supply-bands.properties` (OQ-8).
- **Which metrics are rated** is decided in S01: a metric and phase is rated if its league medians go down from silver to pro with at most one tie, and its Spearman ρ with MMR is at least as strong as the missed-larva rate's in that phase (the existing ranked metric). That threshold is a default for the maintainer to change.

### 3.7 Dev tools

- `LarvaRhythmDumpCli` (dev only, like `LarvaSupplyBlockDumpCli`): `--list <tsv>` or `--replays <files>`; per round one CSV line `file,player,role,matchup,phase,startLoop,endLoop,eggs,larvaLeft,couldSpend`, per gap `#gap` (`length,unusable,kept,reason`), per player `#player` (per phase: kept gaps, all gaps, mean kept, mean all, median all, mean with unusable time subtracted, rounds, larva wait mean and median, share > 5/10/15 s, unused larva).
- Golden `test/golden/epic22-rhythm.txt` over `benchmark-data/queensMoved` and `benchmark-data/queens-scenarios`; `ant TEST_GOLDEN_RHYTHM`, `GOLDEN_RHYTHM_REGENERATE`.
- The multi golden (`ant TEST_GOLDEN_MULTI`) gets the new rows; only additions.
- **Sanity check against F-1:** run `LarvaRhythmDumpCli` on the maintainer's games (the forget analysis list). The median of all gaps, mid and late, should be near 15–16 s. The kept mean will differ, and the dump shows both so the difference can be explained.

## 4. Open questions — decided

**Decision (maintainer, 2026-12-03): every default below is accepted.** S01 still measures OQ-1, OQ-2, OQ-4, OQ-8 and OQ-9 as their rows describe. A default changes only on the evidence its row names, and those numbers go to the maintainer first.

| # | Question | Default (accepted) |
|---|---|---|
| OQ-1 | The "no larva for most of the gap" rule leaves out good play (F-4). Keep it, subtract the unusable time instead, or keep every gap? | Spike measures all three. Keep the **maintainer's rule** unless another version separates leagues clearly better (ρ with MMR higher by 0.05 or more), then bring the numbers to the maintainer. |
| OQ-2 | "Most of the gap": what share? | **More than half** of the gap's loops unusable. Spike checks 50% and 75%. |
| OQ-3 | Which phase does a gap or a larva belong to? | A gap: the phase of its first round. A larva: the phase of its birth. No splitting across phase borders. |
| OQ-4 | Larva wait: which number, and what about larva that never become eggs? | The **mean** wait (the maintainer chose means). Killed larva and larva alive at the game end are left out of the mean and counted in the dump. The share > N s is in the dump only, unless the spike shows it separates leagues better than the mean. |
| OQ-5 | Which phases? The analysis used Mid and Late; the module has Early, Mid, Late, End. | Compute and show **all four**; rate only where bands exist (Early is build-order driven and will likely be `n/a`). |
| OQ-6 | Leftover box: when could the player have spent more? Resources and supply are sampled every 7.1 s. | At the **first PlayerStats sample at or after the round's last egg**: larva left ≥ 1, and minerals ≥ 50 with free supply ≥ 1, or minerals ≥ 100 (an overlord needs no supply). Gas is ignored. The tooltip names the sample's time. |
| OQ-7 | Row labels and cell format. | `Spending gap [s (rounds)]` with `15.7 (42)`; `Larva wait [s]` with `6.4`; ranking rows `spending gap ranking` and `larva wait ranking`, after `larva missed ranking`. |
| OQ-8 | Bands per phase only (as the larva rows) or per matchup too (as supply)? | **Per phase, All matchups**, in `larva-benchmark-bands.properties`; per matchup only if S01 finds a gap of more than one league step between matchups. |
| OQ-9 | Round merge window. | **3 s** as the analysis. Spike checks 2 and 5 s; it changes only if one of them separates leagues clearly better. |
| OQ-10 | The larva wait repeats the missed-larva rate (ρ 0.83–0.94) and is the stronger of the two in Early and Mid. Rate it? | **No.** Show the larva wait as a value row without a ranking row; the missed-larva row keeps its ranking. |

**S01 outcome (2026-12-03):** OQ-1 maintainer's rule stays (F-7: no variant better by 0.05); OQ-2 50% stays (F-7); OQ-4 the mean stays as the shown number; the share over 5 s is better only in Late and End (F-8) and stays in the dump; OQ-5 all four phases, and Early is rated, not `n/a` (F-6); OQ-8 per phase, All matchups (F-9); OQ-9 3 s stays (F-7). No default changed. OQ-10: decided by the maintainer, the larva wait is not rated.

## 5. Stories

Details, files and tests for each story: [epic22-stories.md](epic22-stories.md).

| Story | Goal | Size | Needs |
|---|---|---|---|
| **Phase 0 — Spike** | | | |
| E22-S01 | Probe over the corpus: gap (three versions), larva wait (mean, median, share > N s) per league, phase and matchup; merge window 2/3/5 s; ρ with MMR and with the missed-larva rate; sanity check against F-1. Findings F-6 onward in this epic, OQ-1/2/4/8/9 answered, the rated metrics and phases named. Probe and scripts in `knowhow/epic22-rhythm-spike/`. | M | — |
| **Phase 1 — Model** | | | |
| E22-S02 | Larva life collector and the player's larva count | M | S01 |
| E22-S03 | Rounds and gaps (merge, unusable time, kept rule, phase) | M | S02 |
| E22-S04 | Larva wait per larva and phase | S | S02 |
| E22-S05 | `RhythmAnalyzer`, round snapshots (larva left, sample, could-spend), report wiring | S | S03, S04 |
| E22-S06 | `LarvaRhythmDumpCli`, golden, corpus check against S01 | M | S05 |
| **Phase 2 — Replay page** | | | |
| E22-S07 | Phase table rows (values; ranking rows in S11) | S | S05 |
| E22-S08 | Larva spent lane view model and tooltips | M | S05 |
| E22-S09 | Paint the lane: ticks, leftover boxes, red ticks; layout; screenshot | M | S08 |
| **Phase 3 — Benchmark** | | | |
| E22-S10 | Phase-rate dump columns, `benchmark_bands.py` metrics, band keys (`ant BENCHMARK_BANDS`) | M | S06 |
| E22-S11 | Rating formatter methods and the ranking rows on the replay page | S | S10, S07 |
| E22-S12 | Multi page rows, aggregation, dump formatter, multi golden | M | S10 |
| **Phase 4 — Docs and release** | | | |
| E22-S13 | Help page, `replay-tracker-facts.md` (larva birth → egg, same tag), `time-management.md` (new constants), `statistical-analysis.md` (rhythm bands), release 3.5 with the maintainer's OK | S | all above |
| **Optional** | | | |
| E22-S14 | Blog post on the findings (as E21-S15), if the spike finds something worth telling | S | S01 |
| E22-S15 | The larva leaks report uses the exact gaps from `LarvaRhythmDumpCli` instead of the 32-loop slices (`extras.py`) | S | S06 |

Order: S01 → S02 → S03 + S04 → S05 → S06 → S07 → S08 → S09 → S10 → S11 → S12 → S13. S14 any time after S01.

## 6. Risks

| Risk | Mitigation |
|---|---|
| The kept-gap rule leaves out good play and most early-game gaps (F-4). | Measured in S01 (OQ-1); the dump always shows kept and all gaps. |
| The mean is pulled by one long gap (a fight, a base trade), and a phase with few gaps jumps. | The cell shows the round count; the multi page pools the gaps of all games. By the maintainer's choice (0.1). |
| The larva wait says the same as the missed-larva rate. | S01 checks ρ between them. If above 0.8 in a phase, rate only the stronger one and keep the other unrated. |
| Resources and supply in the tooltip and the could-spend rule are up to 7.1 s off. | The tooltip names the sample time; the rule is conservative (OQ-6). |
| The lane is crowded: at 1280 px a 20-minute game puts rounds 15 s apart about 12 px apart, and a two-digit box is about 14 px wide, so many boxes give way to red ticks. | S09 checks at 1280 and 1920 px on a real mid game. If boxes almost never show, bring a screenshot and an option (narrower box, single digit, box only when there is room) to the maintainer. |
| Pros are unmeasured; the bands could come out flat. | S01 comes first. A metric without bands still ships its value row without a ranking row. |
| The corpus is older than patch 5.0.16 (Epic 21 F-9: 8 workers, hatchery 4 supply). | Same caveat as the other bands; noted in `statistical-analysis.md`. |
| `LarvaReplayAnalyzer` (1,549 lines) and `LarvaTimelinePreviewComp` are already long. | New logic in `rhythm/` and new UI classes; existing classes only call them. |
| Larva tags: a recycled tag could join two larva lives. | The collector uses the combined tag (index + recycle), as the analyzer and the supply collector do. |

**Rollback.** Everything is added: new package, new rows, new lane, new band keys. Leaving out the rows and the lane call removes the feature; the band file keeps working without the new keys (the formatter returns `n/a`).

## 7. Definition of done (epic)

- Each Zerg player's phase table on the replay page shows the spending gap with its rounds and the larva wait per phase, with ranking rows where S01 found skill separation.
- A Larva spent lane between the Supply Management rail and the hatchery rails shows a tick per round, leftover boxes or red ticks, and tooltips with time, eggs, larva left, supply and resources.
- The multi page's matchup tables show the same rows, pooled over the games.
- `ant BENCHMARK_BANDS` builds the new bands from the corpus without hand edits.
- `ant TEST`, `ant TEST_GOLDEN_MULTI`, `ant TEST_GOLDEN_SUPPLY`, `ant TEST_GOLDEN_SCENARIO` and the new `ant TEST_GOLDEN_RHYTHM` pass; goldens reviewed by the maintainer.
- Help page and knowhow updated; 3.5 published with the maintainer's OK (the Pages push needs the maintainer's login).

## 8. Status (2026-12-03)

Implemented and released into the Pages clone: **3.5 is built, checked and committed there (`35c1ae6`, with the F-14 fixes; it replaced the unpushed `08779ad`), not pushed**; the push needs the maintainer's login (then `ant SMOKE_CHECK_RELEASE`). `ant TEST` (506 tests), `ant TEST_GOLDEN_MULTI` (dump and view-model cells), `ant TEST_GOLDEN_SUPPLY`, `ant TEST_GOLDEN_SCENARIO` and the new `ant TEST_GOLDEN_RHYTHM` pass. 3.5 is installed in the local Scelight. Nothing is committed in this repository (the maintainer commits). Checked in Scelight: the replay page of a ZvZ (both players) and a pro ZvP at 1000 and 1640 px, the multi page, the help popup.

| Story | Status | Notes |
|---|---|---|
| S01 spike | done | F-6 to F-11; probe and scripts in `knowhow/epic22-rhythm-spike/` |
| S02 larva life collector | done | `rhythm/LarvaLifeCollector`, `LarvaLife`, `EggStart`, `PlayerLarvaLives` (step function, no-larva intervals), `LoopIntervals` |
| S03 rounds and gaps | done | `SpendingRoundDetector` (`ROUND_MERGE_LOOPS` 67), `SpendingGapFilter` (50% rule, reason `NO_LARVA`/`SUPPLY`), `RhythmPhases` |
| S04 larva wait | done | `LarvaWaitCalculator`, `RhythmPhaseStats` |
| S05 analyzer, report | done | `RhythmAnalyzer` (could-spend rule OQ-6), `RoundSnapshot`, `PlayerRhythmAnalysis`; `LarvaAnalysisReport.getRhythmAnalysisByPlayerName()` |
| S06 dump CLI, golden | done | `LarvaRhythmDumpCli` (`--summary` for the corpus), `test/golden/epic22-rhythm.txt` (new, waits for the maintainer's review), F-12 |
| S07 phase table rows | done | together with S11's ranking row, so the pixel references changed once: `phase-table-wide.png`, `phase-table-narrow.png` regenerated (only the three new rows and the shift below); `LarvaGameClock.formatSecondsTenths`; screenshot `knowhow/epic22-phase-table.png` |
| S08 lane model, tooltips | done | `LarvaSpendingLaneModel`, `LarvaSpendingLaneModelBuilder`, `LarvaSpendingTooltipText` |
| S09 painter | done | `LarvaSpendingLanePainter`: 14 px band, 6 px track, green tick, raspberry box (236, 64, 122), red tick; F-13 (density) |
| S10 bands | done | `LarvaPhaseRateDumpCli` columns, `benchmark_bands.py` (`gap`, `RATED_PHASES`, loops), `gap.EARLY/MID/LATE` in `larva-benchmark-bands.properties`; parser accepts `gap.*` and `wait.*` |
| S11 ranking rows | done | `rankSpendingGap`; only the spending gap is rated (OQ-10) |
| S12 multi page | done | pooled in `LarvaAggregator`, rows in `LarvaMultiAnalysisViewModelBuilder`, `rhythm` lines in the dump, golden check maps them; multi golden: 16 added lines; screenshot `knowhow/epic22-multi-rhythm.png` |
| S13 help, facts, release 3.5 | done except the push | help page (two bullets and a multi line), `replay-tracker-facts.md` (Larva), `time-management.md`, `statistical-analysis.md` (spending gap bands), `forget-analysis.md`; changelog and manifest |
| S14 blog post | done (draft) | `docs/blog/2026-12-larva-rhythm.html` with two lane figures in `docs/blog/img/`: the ladder by spending gap, the macro cycle against the inject test (F-14), ViBE's "5sd", the maintainer's four stats as a case study. The "5sd" attribution has no written source yet (an HTML comment marks it) |
| F-14 fixes | done | maxed out is not "could have made more"; plurals; no "you" in the module |
| F-15 3.5.1 | done except the push | maxed from 198.5 everywhere (`SupplyUnits.isMaxed`); built, installed, committed in the Pages clone |
| S15 exact gaps in the larva leaks report | not started | optional |

**Open for the maintainer**

- Push the Pages clone, then `ant SMOKE_CHECK_RELEASE`; commit this repository (version 3.5, source, goldens, pixel references, band file, docs).
- Review the new golden `test/golden/epic22-rhythm.txt` and the regenerated pixel references.
- **Leftover boxes at 1280 px** (F-13): as specified, a box gives way to a red tick when the next round comes too soon, so fast players mostly see red ticks at 1280 px. Options: keep it; let the box overlap the next tick and drop it only when the next box would collide; show the number above the lane without a box.
- **Help popup height:** the help is about 2,100 px tall (this epic added about 170 px); on a 1,200 px screen its end (multi analysis, updates) is cut off. This was already so before 3.5 (the popup was about 930 px in Epic 17). A scroll pane or a shorter help would fix it.

## 9. Must-knows (blog material; the S14 post is `docs/blog/2026-12-larva-rhythm.html`)

What the epic found that a Zerg player or a coach should know, with the numbers to quote (sections in brackets).

- **How often you spend larva is the best larva skill number we have.** The mean time between two rounds of eggs follows MMR more closely (ρ −0.72 in the mid game) than larva missed (−0.58), larva generated, or the supply numbers (F-6, F-11).
- **The ladder in one line (mid game):** silver starts a round every 20.3 s, gold 19.7, plat 16.9, dia 14.3, masters 11.4, GM 9.2, pros every **7.4 s** (F-6). Early game: 14.8 s silver to 8.4 s pro; late game: 30.7 s to 8.5 s.
- **Larva wait:** in the mid game a pro's larva waits 5.8 s on average from birth to egg, a silver player's 31 s (F-6). Pros use 83% of their larva within 10 s, silver 18%.
- **It is not about sitting at 3 larva:** the larva wait and the missed larva move together (ρ 0.94), the spending gap less (0.78): coming back often is a skill of its own, not the same as never floating larva (F-8).
- **Practice target:** one number per phase. In the mid game the tiers start at 18.8 s (plat), 16.3 s (dia), 13.1 s (masters), 10.3 s (GM) and 8.3 s (pro): a player at 16 s is rated dia, 12 s masters, 10 s GM (band file `gap.MID`, F-12).
- **Nobody spends at inject time:** rounds are as likely in the 5 s after an inject pop as at any other moment, in every league; the 30-second macro cycle matches only silver's late-game pace (F-14).
- **The maintainer's four stats:** generation and supply at plat (own league), missed larva at dia, the rhythm at plat in Mid and between gold and plat in Late: the rhythm is the weakest (F-14).
- **The maintainer's own games:** 15.6 s between rounds in the mid and late game; the games with the shortest gaps (fastest quarter, under 12.6 s) missed 2.0 larva per hatchery per minute in the mid game, the slowest (over 19.4 s) 2.6 (F-10). The rhythm was behind the other larva numbers: a plat rhythm (Mid median 18.1 s) with dia–masters missed larva.
- **Rules that did not matter:** whether gaps with no larva or a supply block count, and whether a round is eggs 2 or 3 s apart, changes the ranking by less than 0.02 of ρ (F-7). The matchups need no own bands (F-9).
- **What the new lane shows:** a green tick per round. Long empty stretches line up with the red 3-larva zones of the hatchery rails below. A box after a tick shows the larva left while minerals and supply allowed more; every league leaves larva after about half of its rounds, pros a little less (F-13).
