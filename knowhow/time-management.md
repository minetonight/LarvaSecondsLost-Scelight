# Time in Larva Seconds Lost

## The rule (since 2026-11-26)

- **Compute in loops.** Every replay event has a game loop; windows, thresholds, phases and durations stay in loops.
- **Show with the game clock.** Every time and every "per minute" the module shows goes through `LarvaGameClock` (loops / 22.4). A minute is 60 seconds of the game clock, 1344 loops.
- **Nothing else converts.** No `* 16`, `/ 22.4`, 960 or 1344 in other code, and no Scelight time API (`formatLoopTime`, `loopToTime`, `getLengthMs`, `convertToRealTime`, `isRealTime`, `getConverterGameSpeed`). `LarvaTimeBasisGuardTest` scans `src` and fails `ant TEST` when code breaks this.
- **Game data in loops.** A duration from the game data is a loop constant in `LarvaGameClock`, measured on replays; never "seconds × factor".

## The time bases

| base | loops per second | where it comes from | use in the module |
|---|---:|---|---|
| game loop | – | replays record every event in loops | all calculations |
| game clock second | 22.4 | the in-game timer of LotV replays (real time at Faster); Liquipedia's LotV values (hatchery 71 s) | every time and rate shown |
| Normal-speed second | 16 | Blizzard's game data (editor values: hatchery 100, inject 40, energy 0.5625 per second) | only to turn data values into loops (`LOOPS_PER_GAME_DATA_SECOND`) |
| Scelight time | 22.15 (16 × 36/26), or 16 with "use real time" off | Scelight's own pages and `IRepProcessor` time methods | never |

Scelight's factor for Faster is 36/26 = 1.385 where the game uses 1.4, so Scelight shows times about 1.1 % too high (game 7:51 is Scelight 7:56). The other speeds are exact. Scelight's own charts keep their time; the module's differ from them by that 1.1 %.

## Game data in loops (measured on replays)

| what | loops | game clock | Normal-speed seconds |
|---|---:|---:|---:|
| natural larva spawn | 240 | 10.7 s | 15 |
| back-to-back inject pops | 641 | 28.6 s | 40 (+1 loop) |
| queen build | 800 | 35.7 s | 50 |
| overlord egg (`OVERLORD_EGG_LOOPS`, also the supply block cause window) | 400 | 17.9 s | 25 |
| hatchery build | 1600 | 71.4 s | 100 |
| spawning pool build | 1040 | 46.4 s | 65 |
| evolution chamber build | 560 | 25.0 s | 35 |
| extractor build | 480 | 21.4 s | 30 |
| tracker PlayerStats interval | 160 | 7.1 s | 10 |
| queen energy | 0.03515625 per loop | 0.7875 per s | 0.5625 per s |

Build times: `UnitInit` to `UnitDone` of the same tag. Overlord egg: `Larva→Egg` to the overlord's `UnitBorn` (Epic 21, 34,682 overlords). Inject: gaps between 3-larva bursts of one hatchery (queued injects). Natural larva: gaps between single births.

Hand-picked limits (bridge limit 90 s, command lookback 40 s, tumor windows 30 s and 60 s, minimum game length 4 min) are game clock seconds, converted with `LarvaGameClock.secondsToLoops`.

Epic 22 (spending rhythm, `rhythm/`): the round merge window `SpendingRoundDetector.ROUND_MERGE_LOOPS` = `secondsToLoops( 3 )` = 67 loops, and the larva wait thresholds of the dump (`RhythmPhaseStats.WAIT_OVER_SECONDS` 5, 10, 15 s = 112, 224, 336 loops) are hand-picked game clock seconds too. The spending gap and the larva wait are means in loops (a `Double`); the phase table shows them as seconds with one decimal through `LarvaGameClock.formatSecondsTenths` (`15.7`). The gap bands are in loops (`gap.<PHASE>` in `larva-benchmark-bands.properties`).

## Terran and Protoss (Epic 23)

Game data, measured on 1,079 T/P player-games (F-10 to F-21 of [the epic](../prompts/epic23-terran-protoss.md)):

| what | loops | game clock | where |
|---|---:|---:|---|
| orbital morph (busy-other before the type change) | 560 | 25.0 s | `ProductionStructureType.ORBITAL_MORPH_LOOPS` |
| planetary fortress morph | 800 | 35.7 s | `FORTRESS_MORPH_LOOPS` |
| gateway ↔ warp gate transform | 160 | 7.1 s | `WARP_GATE_TRANSFORM_LOOPS` |
| chrono boost (+50%, a boosted loop counts 1.5) | 448 | 20.0 s | `chrono.loops` in the train-time table |
| supply depot build (the T supply block cause window) | 480 | 21.4 s | `SupplyUnits.DEPOT_BUILD_LOOPS` |
| pylon build (the P cause window) | 400 | 17.9 s | `SupplyUnits.PYLON_BUILD_LOOPS` |
| orbital and nexus energy | 0.03515625 per loop | 0.7875 per s | as the queen's |

**The train-time table** (`larva-train-times.properties`, read by `production/TrainTimeTable`, written by `LarvaTrainTimeTableCli`): train loops, warp gate cooldowns, research loops (all races since 2026-12-16), unit costs and the chrono length, per base build. A train time is the balance-data time in loops minus one loop: births from one building come that far apart (SCV 271, marine 399). Values come from Scelight's balance data, with the measured overrides of `knowhow/epic23-tp-spike/train-time-overrides.txt`; a value holds from its first build to the next one's, builds before the first are not covered, builds after the last measured one keep the last value.

Hand-picked game clock limits, converted with `LarvaGameClock.secondsToLoops`:

- CC/Nexus uptime window 0:00 to 6:00 (`PickedMetricsCalculator.SIX_MINUTES`, 8,064 loops; the 7:00 variant 9,408); it is ranked only from 6:12 (`TO6MIN_RANKED_FROM_LOOP`, 8,333 loops: 6:00 plus a worker's 12 s train time).
- Townhall pauses of 1, 2 and 5 s (`WindowSkillMetrics.PAUSE_SECONDS`; the page shows the 2 s ones).
- Idle time under 0.4 s (9 loops, `LarvaProductionLaneModelBuilder.MIN_DRAWN_IDLE_LOOPS`) is counted but not drawn.
- An energy analysis stops more than 60 s before the end of the game counts as an early decoding stop (`EnergyAnalyzer.EARLY_STOP_LOOPS`).

Rates and waits: the MULE and chrono waits are means in loops, shown as seconds with one decimal; energy missed is per townhall per game clock minute; the `PlayerStats` collection rates are per game clock minute (1,344 loops, F-21), the income of the production capacity.

## What went wrong before

Until 2026-11-26 the module mixed three bases:

- Chart labels used "gameplay time" (loops / 16, Normal-speed seconds) while other labels used Scelight's time, which followed its real-time setting.
- Thresholds were built as "11 visible seconds × 16 × 36/26" (243 loops; the real larva interval is 240) and the inject as 29 × 16 × 36/26 (642; real 641). The game speed factor was applied to durations that do not depend on game speed.
- "Per minute" rates were per 960 loops (60 Normal-speed seconds = 42.9 s of game clock), so they were 1/1.4 of per-minute rates. Old exports (April 2026 percentiles, the spreadsheet `benchmark-data/scelight mod - larva efficiency calculations.ods`, the E19 band notes) use that unit: multiply by 1.4 to compare.
- An even older bug: replay length came from Scelight's displayed milliseconds and was turned back into loops with 16 loops per second, so charts ended 20–30 % early. Replay end comes from the header's elapsed loops.

## Rules for each element

- Chart rows, windows and the replay end use loops (`replayLengthLoops` from the header).
- Labels are `m:ss` (`LarvaGameClock.format`); tooltips may show tenths (`formatTenths`). Scoring keeps loop precision.
- Resource snapshots (tracker `PlayerStats`) are sparse: a snapshot counts for a point within one PlayerStats interval (160 loops).
- Python tools never convert loops: they take rates and times from the Java CLIs.

## Checklist

1. Is this value a loop or a shown time?
2. Is the calculation in loops?
3. Does the conversion go through `LarvaGameClock`?
4. Is a game-data duration a measured loop constant, not "seconds × factor"?
5. Does `ant TEST` (with `LarvaTimeBasisGuardTest`) pass?
