# Epic 27 — A clean, balanced replay corpus and new bands

**Status:** **done, released as 5.0 on 2026-12-30.** All questions decided (0.2; 2026-12-22). Stories and results: [epic27-stories.md](epic27-stories.md); screenshots: `knowhow/epic27-screenshots/`. Created 2026-12-21.

**Release: 5.0** (maintainer, 2026-12-30: the epic now also rates each player against players at the player's own MMR, §0.3; an unreleased Epic 27 until then is fine). Earlier: **4.6** (maintainer, 2026-12-23). This epic was planned as 4.4; the corpus takes longer to fill, so Epic 28's difference lanes shipped first as 4.4 (2026-12-22) and Epic 29's gap histograms take 4.5 (2026-12-23). Notes draft: `prompts/release-4.6-notes.md` (on `main`).

Written for the maintainer, who decides §4, and for the agents that will write and implement the stories. Earlier findings: [knowhow/corpus-coverage.md](../knowhow/corpus-coverage.md).

## 0. Summary

- **Why.** The league bands rest on a corpus that nobody balanced. A few accounts carry whole cells, the tiers inside a league are uneven, and some players sit in a league that is not theirs. A ranking is only as good as the group it compares with.
- **What.** One corpus list for all five band files, with the same rules for every replay: eligible games, at most 10% per player, equal tiers, both main servers. Then two passes: first bands, outlier players out, final bands.
- **The catch.** "2026 only and 12 workers only" means 1 January to 21 June and from 7 October 2026: patch 5.0.16 started with 8 workers in between, 5.0.17 went back to 12. Under the new rules that window supports **1 of 54** league-and-matchup cells today, and at most about 14 with every replay the source lists (F-1 to F-3). OQ-1 decides how to go on.
- **The good news.** Today's ladder games start with 12 workers again and show no clear change of pace (F-4), so the bands fit them, and the source grows by about 40 usable replays a month. Only games from the 8-worker months are ranked wrongly. OQ-2.

### 0.1 The maintainer's decisions (2026-12-21)

| Topic | Decision |
|---|---|
| Age and economy | Replays of 2026 only, 12 starting workers only. *Too few replays for that so far: OQ-1.* |
| Player share | One player gives at most 10% of a cell's statistics. |
| Tiers | Equally many replays per tier (1, 2, 3) of a league. |
| Servers | Europe and Americas roughly even. Korea is not important. |
| Outliers | After the first bands, find players who do not belong to their cell (a diamond off-racing in gold or plat), remove them, then make the final bands. |

### 0.2 The maintainer's answers (2026-12-22)

| Question | Decision |
|---|---|
| OQ-1 window | **From patch 5.0.14** (2024-11-26), 12 starting workers. |
| OQ-2 8-worker games | **Skip them everywhere and delete them.** The 10 corpus downloads with 8 workers (base build 97364, never in a manifest) were deleted on 2026-12-22. |
| OQ-3 more replays | **Other replay sites** (not Discord). |
| OQ-4 balance | **Weights.** |
| OQ-9 pro | Pros are not the focus. **Add Lambo and Solar** to the Zerg pro tier (Serral, Reynor, Lambo, Solar). |
| OQ-10 lopsided games | **Leave out a game whose players are more than 300 MMR apart:** that is not normal matchmaking. |
| OQ-11 failing cell | **The band tool stops with an error** that lists the failing cells. No merging, no `n/a`. |
| OQ-2, module | 8-worker replays keep their analysis and get **no ranks**. The two 8-worker fixtures (`queensMoved`, `injectsQueued`) stay: they test this. |
| OQ-5 to 8, 12, 13 | **The recommended defaults:** one server at most 65%; Korean ladder out, Korean pros in; SC2Pulse lookup for corpus players only; an outlier needs 2 leagues plus other evidence; league limits per season; before-and-after table, then 4.6 (was 4.4, then 4.5; swapped with Epic 28 on 2026-12-22, after Epic 29 on 2026-12-23; first swap on 2026-12-22). |
| Pro tier | Four Zerg pros, a quarter each (the 10% rule cannot hold with four). |
| Replay source | The maintainer downloads from sc2replaystats by hand (the site blocks bots); the agent sorts the folder into cells and says which cells still need games. |
| OQ-11 revised (2026-12-30) | **Work with what we have.** After 67 more replays 49 of 54 league cells and 7 of 9 pro cells pass. The tools list the failing cells as a warning and go on: silver is not critical for exact numbers, the pro tier is good enough as it is. The tools' own minimum (an effective size of 20 games that reached the value) still drops a league from a key. |

**What these rules leave today (F-15):** 1,606 player-games from 5.0.14 on (the 161 measured 5.0.17 ones included), and **11 of 54 cells pass**: ZvT plat and dia, ZvZ gold and plat, TvZ plat, TvT gold and plat, TvP plat, PvZ gold and plat, PvT gold. Masters and GM have at most 8 players per cell from 5.0.14 on, often 0 to 5. So the band tool stops until S05 brings replays for the other 43 cells. The rule on lopsided games costs 8 cells (19 without it, 13 at 500).

A **cell** is one league in one matchup from one race's side: silver to GM (6) × ZvT, ZvP, ZvZ, TvZ, TvT, TvP, PvZ, PvT, PvP (9) = 54 cells. Pro is counted apart.

### 0.3 Redirect to 5.0: rate at the player's own MMR (2026-12-30)

**Why.** S04 and S07 measured how sure the league lines are. With about 20 players per league, the line between two leagues below masters moves by about one league up or down when other players are drawn (95 % range 2 to 3 league steps; masters 1.3, GM 1.0, pro 0.6). League medians, one curve over MMR, wider curves and splines all land there; halving it would need about 4 times as many players per league. So "this value plays like plat" cannot be told apart from gold or diamond below masters.

**What instead.** The replay holds every ladder player's MMR (`scaledRating`, readable through the mod API's generic `get`; spike 2026-12-30: equal to the corpus index on 4 replays). Each key gets curves of its percentiles over MMR, and a player's value is rated among the players at the player's own MMR: a real percentile ("faster than 70 % of players at 3,450 MMR"), not a guess of a league. It answers the coaching question (where is this player weak for the player's level) and does not depend on where one league ends.

**The maintainer's decisions (2026-12-30)**

| Topic | Decision |
|---|---|
| Scope | Rating at the player's MMR is part of Epic 27, release **5.0**. |
| Failing cells | Warnings, not a stop (OQ-11 revised; §0.2). |
| Games without MMR (customs, vs AI, tournaments) | **One setting only:** the player's league and tier on the Larva hub, no MMR field (league and tier need no server). |
| Hub section | A collapsible section "league, tier": expanded while empty, collapsed once set. |
| Replay page | **One pair of combos per page**, at the top: `league [icon ▾] tier [N ▾]`, prefilled from the hub setting, changeable; the page's ranks follow every change. Shown **only when a player of the page has no MMR**; ladder players are rated at their own MMR. |
| League icons | **Scelight's own icons**: `ILeague.getRicon()` of the mod API (the icons Scelight paints); the league's name when an icon is missing. |

**What this means for the numbers.** A percentile at one MMR rests on the games near it (an effective size of 30 within about 150 MMR), so it is itself only sure to about 10 to 15 points: the text rounds it (OQ-16).

## 1. What we know (measured 2026-12-21)

All 2,223 corpus replays were read again (header, details and init data; 8 seconds). Without Random players, games under 4:00 and the Korean ladder, 2,742 ladder player-games remain.

**F-1. Most of the corpus is older than 2026.** 418 of 2,223 replays are from 2026. The Zerg ladder corpus has 90 of 1,200; it goes back to 2017. None is from 5.0.17: the newest corpus build is 96883 (5.0.15).

**F-2. What each window supports.** A cell passes with 10 or more players, all three tiers present, no player clearly over 10%, and an effective sample of 20 or more games after weighting (3.2).

| Replays from | Meaning | Player-games | Cells that pass, of 54 |
|---|---|---:|---:|
| 2026-01-01 | the decision | 679 | **1** |
| 2025-10 | patch 5.0.15 and later | 988 | 3 |
| 2025-06 | | 1,743 | 12 |
| 2024-11-26 | patch 5.0.14 and later | 1,921 | 19 |
| 2023-01-01 | | 2,213 | **30** |
| all | from 2017 | 2,903 | 35 |

8-worker games are left out everywhere. The counts include 161 player-games of 5.0.17 that are measured but not yet in the corpus (F-3); without them the last column reads 1, 2, 8, 17, 28, 31.

**F-3. SpawningTool cannot fill the 2026 window yet.** Measured by downloading, not estimated from old runs:

- **Since 1 October:** 189 listed, all read. 94 are usable ladder replays (161 player-games, 103 players; the rest are computer opponents, custom games, short or 8-worker games). That is about 40 usable replays a month. 116 of the player-games are from the Americas, which the corpus lacks. Mostly gold to dia: masters 1, GM 3.
- **1 January to 21 June:** 869 listed, 384 already held. A random sample of 138 of the other 485 had 44 usable ones, so about 155 more replays (290 player-games), nearly all plat.
- **Together** 2026 would give about 960 player-games. An even corpus of 45 per cell needs about 2,430. At most 14 cells would have 10 players and 20 games, tiers not yet checked. Masters and GM stay nearly empty.

**F-4. The 8-worker game was an episode.** 5.0.16 (22 June 2026, base builds 97364 to 97563) started with 8 workers. 5.0.17 (live on 7 October, base builds 98310 and 98745) starts with 12, with the mineral fields, geysers and town hall supply of 5.0.15 (Blizzard's notes; the starting workers are also checked on 177 replays).

- **Today's games fit the bands.** 5.0.17 games against older ones of the same matchup and league, one vote per player: 44 workers +18 s (95% range −4 to +36, 73 players), 55 workers −7 s (−46 to +43, 51), 100 supply −21 s (−36 to +18, 67). No clear shift; 100 supply may be a little earlier (−32 s, −43 to −7, against games from 5.0.14 on), so S02 repeats this test.
- **8-worker games get no ranks** (S08, 2026-12-22): the module reads each player's starting workers from the first `PlayerStats` sample; fewer than 12 leave every rank at `n/a`, with a note on the player's overview line. Before S08 they were ranked against 12-worker bands.
- **Filter by starting workers, not by build.** Custom games on build 97563 start with 12. The corpus tools (`matchup_corpus_builder.py`, `production_dump.py`) take only builds below 97364, so today they would reject every 5.0.17 game.
- **Train times of 5.0.17 measured** (S08): 59 ladder replays of 98310 and 98745. All as 5.0.15 except the reaper: 716 loops (32 s) on 98745 against 719 before. The table now runs to `builds.lastMeasured=98745`. No templar from a gateway was trained back to back, so the 40 s from the notes is not checked.

**F-5. Old replays do not look different.** Same matchup and league, one vote per player: time of 44 workers before and after patch 5.0.14 differs by a median of **0 s** over 19 cells (later in 9 of 19). 55 workers: 2 s over 14 cells. 100 supply: 0 s over 17 cells. Single cells differ by a minute or more (TvT plat and dia). Only these milestones were tested, not production, larva or SQ.

**F-6. The server does not matter much either.** Europe minus Americas, same method: −1 s for 44 workers (22 cells), 0 s for 55 (17), −11 s for 100 supply (18).

**F-7. Few accounts carry the low leagues.** Three European Zerg accounts give 197 of 279 ZvT and ZvP games from silver to plat. With the 10% rule ZvP plat and PvT plat fall to nothing: they have 8 and 4 players.

**F-8. Tiers are uneven.** Ladder player-games: dia 202/64/462 (tier 1/2/3), silver 240/138/25. "Dia" is mostly diamond 3.

**F-9. Random players are counted as their spawned race.** 211 ladder player-games. Their MMR is that of Random.

**F-10. "Highest league" alone does not find outliers.** The replay stores the highest league an account reached, not when or with which race. In silver, 178 of 301 player-games come from accounts that once were two or more leagues higher, in gold 143 of 291, in plat 96 of 446. They are not consistently better than the others: in ZvT plat they reach 44 drones later (7:30 against 5:28). Removing them all would cost more than half of silver.

**F-11. Off-racing is real where it can be seen.** 31 accounts appear with two races. For 8 of them the MMR of the races differs by 400 or more, up to about 1,200. Most accounts appear with one race, so the replays alone cannot show the main race.

**F-12. Lopsided games.** In 23% of the player-games the opponents are more than 300 MMR apart, in about 10% more than 520.

**F-13. Pro is narrow.** The Zerg pro tier against Terran and Protoss is almost only Serral and Reynor (75 games each per matchup), so the 10% rule cannot hold there.

**F-14. Leagues use one season's limits.** Season 69 (November 2026) is applied to every replay. Whether the limits moved is not known.

## 2. Goals and limits

1. Every band says: at least 10 players, no player above 10%, tiers equal.
2. All five band files (larva, milestones, production, supply, SQ) use the same list of player-games.
3. For every band: what changed against 4.3, and why.
4. A cell that cannot meet the rules shows `n/a`. No band is better than a wrong one.

Not in this epic: new metrics, per-server bands, bronze, and how games that never reached a milestone are counted (today they are left out).

## 3. Approach

### 3.1 Which games count

1v1 ladder games between humans, Faster, 4:00 or longer, 12 starting workers (read from the first `PlayerStats` sample, not from the build), from 5.0.14 on (2024-11-26), MMR known for both players and at most 300 apart, race picked (no Random), Europe or Americas. Pro games: Serral, Reynor, Lambo and Solar for Zerg, the T/P pro tier as in 4.3. Both players count, each in their own cell.

### 3.2 Balance by weights, not by throwing games away

"At most 10%" and "equal tiers" can be met by deleting games until the counts fit, or by giving games weights. Deleting wastes a scarce corpus. With weights each tier counts one third of its league, each player at most 10%, one server at most 65%, and medians become weighted medians. The effective sample size (`(Σw)² / Σw²`) says how many equal games the result is worth, and must be 20 or more. GM has no tiers.

### 3.3 Two passes

1. **First bands** from the eligible, weighted games.
2. **Outliers.** For every player, compare the metrics with the leagues in that matchup, leaving out the player's own games. A player is a candidate when the average over several metrics (larva or production, workers, supply, SQ) lies two or more leagues away from the player's own.
3. **Evidence.** A candidate is removed only when something other than the metrics agrees: another race with a much higher MMR, a highest league two or more steps up, or an account MMR history (OQ-7).
4. **Final bands** without the removed players, and the list of removals by cell with the reason (no names or ids in a committed file).

**Why the evidence matters.** Removing players only because their numbers do not fit makes every league look tidier than it is. The bands would then rate normal players too harshly, and the check "does this metric follow MMR" would confirm itself. For the same reason the rating rule is calculated before and after the removal, and a key that passes only afterwards is reported, not shipped silently.

### 3.4 Proof that the bands are stable

Split the players of each cell into two random halves, many times, and build the bands from each half. If a tier start moves by more than half a tier, the cell is too thin: merge it with its neighbor league or show `n/a`.

## 4. Open questions for the maintainer

The first three shape the epic. The rest can take the default.

| # | Question | Options | Recommendation |
|---|---|---|---|
| **OQ-1** | 2026 only leaves 1 usable cell of 54, at most about 14 with everything the source lists (F-2, F-3). Which window? | **A** 2026 only: nearly every ranking becomes `n/a`. **B** From 5.0.14 (November 2024): 19 cells. **C** From 2023, newest first: 30 cells; new 5.0.17 games push out the oldest ones as they come in. | **C.** It moves toward A by itself. Age made no measurable difference to the milestones (F-4, F-5). Repeat that test for the other metrics first; a metric that did shift gets window B. |
| **OQ-2** | What about replays from the 8-worker months, 22 June to 7 October 2026 (F-4)? | **A** Rank them as today. **B** No rank: `n/a`, and the tooltip says why. **C** Own 8-worker bands. | **B.** Those months are over, so C would build bands for games nobody plays any more. |
| **OQ-3** | Where do more replays come from? | **A** Only SpawningTool. **B** Also ask players on Discord for replay folders (silver 3, diamond 2, plat Zerg and Protoss, masters). **C** Also examine other sites. | **B**, with C as a short check. The 10% rule makes one person's folder worth only a few games per cell: many people are needed, not big folders. |
| OQ-4 | How is "10% per player" and "equal tiers" done? | Weights, or deleting games (3.2). | Weights. |
| OQ-5 | How even must the servers be? | 50/50, at most 65% for one, or no rule. | At most 65% where possible, no `n/a` because of it: the server showed no effect (F-6). |
| OQ-6 | Korea? | Leave out the Korean ladder, or keep it. Korean pros too? | Ladder out, pros in. |
| OQ-7 | May we look up the corpus accounts' MMR per race at a public ladder site (SC2Pulse)? It is the only direct proof of off-racing. It sends the accounts' public ids to that site. | Yes, or replays only. | Yes, corpus players only, never the maintainer's or a user's account. A spike first checks what the site offers and allows. |
| OQ-8 | When is a player an outlier? | 2 leagues away, or 1. With other evidence, or by numbers alone. | 2 leagues and other evidence (3.3). |
| OQ-9 | The pro tier (F-13)? | Keep Serral and Reynor. Or 10 or more pros per matchup, by tournament games from 2023. | 10 or more pros, 10% rule as everywhere. "Pro" gets slightly easier to reach for Zerg, but means pros and not two players. |
| OQ-10 | Lopsided games (F-12)? | Keep all, leave out above 300 MMR, or above 500. | Leave out above 500 (about 10%). |
| OQ-11 | A cell that fails the rules? | `n/a`, or merge with the neighbor league (`plat/dia`). | Merge when both together pass, else `n/a`. |
| OQ-12 | League limits of the season the game was played in (F-14)? | Keep season 69 for all, or limits per season. | Per season, if OQ-7's site has them. Else keep 69. |
| OQ-13 | Release? | One release with all new bands, or trial bands first. | A before-and-after table for the maintainer, then one release (4.6; planned as 4.4 until Epic 28 took that number, 2026-12-22, then 4.5 until Epic 29 took it, 2026-12-23). Players' ranks will move, so the changelog says why. |

### 4.1 Open questions of the redirect (2026-12-30)

| # | Question | Options | Recommendation |
|---|---|---|---|
| OQ-14 | Multi page: a game in the pool without MMR? | The hub setting; the page's combos as on the replay page; leave the game unrated. | The hub setting: the pool mixes games, one pair of combos would rate all of them. |
| OQ-15 | The Zerg capacity ranking (branch `epic30-capacity-ranking`, waiting for this epic): in 5.0? | In 5.0, rated the same way; later. | In 5.0: it waits for these bands anyway, and one release changes all ranks once. |
| OQ-16 | How exact is the percent? | Steps of 5; steps of 10; words (low, middle, high). | Steps of 10 ("top 30 %"): the estimate is about ±10 to 15 points. |
| OQ-17 | The rank text. | Keep `top 30% plat 2`; `faster than 70% of P2`; the stat's level in words with a colour against the player's level. | The stat's level in words: `like Diamond`, `like GM`, `like pro`, `below Silver` (league only: the level is not sure to a tier), green ▲ when the value beats 70 % or more of the players at the player's own level, red ▼ at 30 % or less, plain between, no colour without a level; the tooltip gives both answers. |

**Answers (maintainer, 2026-12-30): all four recommendations accepted.** OQ-14: the hub setting. OQ-15: the Zerg capacity ranking is in 5.0. OQ-16: steps of 10 (colour and tooltip). OQ-17: `like <league>` plus ▲/▼ colour. The maintainer's reasons for OQ-17: a bold short label (`P2`) is not visible enough, and players think in "opened like a GM, fell to plat in the late game"; red and green alone give too little.


## 5. Plan

| Story | What | Needs |
|---|---|---|
| S01 | **Corpus index.** One list from the replay files: date, build, server, race picked, MMR, tier, highest league, opponent MMR, length. Replaces the rules spread over three manifests. | — |
| S02 | **Age and server test** for every rated metric, as F-5 and F-6. Confirms or changes OQ-1. | S01 |
| S03 | **Eligible games and weights**, weighted medians in the five band tools, unit tests. **Done 2026-12-22** (`corpus_weights.py`). | S01, OQ-1, 4, 5, 6, 10 |
| S04 | **First bands** and the before-and-after report. Released bands stay untouched. | S03 |
| S05 | **More replays:** first a spike on other replay sites (what they hold, whether downloads are allowed); then downloads for the failing cells, masters and GM first; Lambo and Solar games. | OQ-3, 9 (decided) |
| S06 | **Outlier players**, with the spike of OQ-7. | S04, OQ-7, 8 |
| S07 | **Final bands**, stability check (3.4), rating rule before and after. | S05, S06 |
| S08 | **8-worker games:** never in the corpus (the tools read the starting workers); the module ranks none of them. Measure the train times of 98310 and 98745. | OQ-2 (decided) |
| S09 | Goldens, fixtures, help page, `statistical-analysis.md`, release. | S07, S08, OQ-13 |

S01 to S04 need no downloads and no change in the module. They show how much the bands move before anything else is spent.

## 6. Risks

| Risk | Answer |
|---|---|
| The band tool stops: 43 of 54 cells fail today (F-15, OQ-11). | S05 first. If the other sites cannot fill masters and GM, the maintainer decides again on OQ-1, 10 or 11. |
| The outlier step tidies the data until it confirms itself. | Independent evidence, rule before and after, at most 10% of a cell's players removed. |
| Uploaded replays are a choice by the uploader, not a random sample. | Cannot be repaired with this source. State it in the help page. |
| Private data. | No account ids or ladder names in a committed file. Player lists stay in `benchmark-data/tmp/`. |
