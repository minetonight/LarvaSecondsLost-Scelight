# Statistical review of the benchmark method (2026-12-25)

A statistician's review of how the module rates a player's metrics against the replay corpus: what the method assumes, where it
goes wrong, by how much, and what to change. The method itself is described in
[statistical-analysis.md](statistical-analysis.md); the corpus rework in progress is Epic 27
([prompts/epic27-clean-corpus-bands.md](../../prompts/epic27-clean-corpus-bands.md)).

**Data used.** The exports behind the released bands (`benchmark-data/exports/phase-rates.csv`, `milestone-times.csv`,
`sq-dump.csv`, `sq-dump-tp.csv`), joined to the corpus index for MMR and account. That is the released (pre-Epic-27) corpus:
1,617 Zerg player-games for the larva metrics (1,187 ladder, 430 pro), about 4,000 player-games for SQ. Every number below can be
reproduced with the scripts in [benchmark-data/tools/stat_review/](../../benchmark-data/tools/stat_review/) (section 7). Some
checks rest on few players (marked); treat them as direction and size, not as exact values.

## 1. Summary

The method is careful in many ways: medians instead of means, fixed rules instead of judgment, a monotonicity check, a minimum
count, `k/n` next to milestone ranks, an MMR-gap rule, and in Epic 27 weights for players, tiers and servers. Its weak point is
not the arithmetic but what the output claims. **One metric of one game carries much less information about skill than the
display suggests.**

The five most important findings:

1. **"top p%" is not a percentile.** "top 10% plat" means "close to where the next tier starts", not "better than 90% of plat
   games". Every reading from "top 90% gold" to "top 10% gold" is really between the top 49% and 51% of gold games (larva
   missed, Mid), between the top 53% and 43% for the spending gap.
2. **A single game says little.** Adjacent league medians are only 0.26 to 0.72 of a typical within-league spread apart. One
   game lands in its own league's tier 25–48% of the time (7 tiers: chance alone gives 14%), within one tier 52–82%.
3. **Survivorship.** Late-phase values and later milestones are measured only on games that get there: 16–25% of silver to
   diamond games reach the Late phase, 65% of pro games. For 66 drones the silver median over the games that reached it is 10:00;
   counting the games that ended first, it is 15:50.
4. **Outcome changes the values.** In the Late phase winners "miss" about one more larva per hatchery per minute than losers
   of the same league (silver, plat, diamond). Winners' SQ is 2 to 11 points higher, up to one league step. The pro rows are 65%
   wins.
5. **The multi page compares a different statistic.** It rates pooled values (sum over games) against bands built from medians
   of single games. For every larva key the pooled value reads worse, by 0.2 to 0.8 of a tier width.

The most useful changes, cheapest first: say what "top p%" means or replace it with a real percentile; rate the multi page by the
median of the games (as the milestones already do); balance wins and losses and drop or flag Late-phase ranks; use
censoring-aware milestone times; then, in Epic 27, replace league-by-league medians with one monotone curve over MMR, size cells
by players instead of games, and validate on held-out players before release (section 5).

## 2. The method as it stands

1. **Corpus.** Ladder replays with the player's MMR, put in a league by the MMR-Ranges limits of season 69 and the player's
   server; pro = tournament replays. Released Zerg bands: 2 pros (Serral, Reynor). Epic 27 adds a window from 5.0.14,
   12 starting workers, an MMR gap of at most 300, off-race removal, and weights (tiers even, a player at most 10%, a server at
   most 65%).
2. **Value per game.** A rate per phase (phases by workers: Early below 37, Mid below 67, Late below 90), a milestone time, a
   pooled supply share, a production share, the SQ.
3. **League value.** The median of the per-game values of each league (supply: the pooled league share). A league needs 20
   games. Walking down from pro, a league whose median does not improve on the next kept league above it is dropped or merged
   (`gold/plat`). The Terran and Protoss keys, SQ and the newer milestone and supply buckets are rated only when Spearman ρ with
   MMR is at least 0.30; the Zerg larva keys never had that test.
4. **Tier starts.** Halfway between adjacent league medians; the weakest tier half a step below its own median.
5. **Display.** A value inside tier *k* reads `top p% <league>`, with p going linearly from 100 at the tier's start to 5 at the
   next tier's start, in steps of 5. The best tier uses the width of the tier below. Worse than the weakest tier: `top 100%`
   (larva) or `aim for` (milestones, supply).
6. **Single replay page:** one game's value against the bands. **Multi page:** larva, gap, production and supply pooled over
   the games (Σ numerator / Σ denominator); milestones as the median of the games that reached them.

## 3. Assumptions, and whether they hold

| # | Assumption | Holds? | Evidence |
|---|---|---|---|
| A1 | The league of the MMR at game time is the right reference group. | Mostly | MMR is the best skill signal a replay has. But it is a noisy rating; season 69's limits are used for every year; a league is a rank within its server. |
| A2 | The corpus games are like the ladder games of that league. | Partly | Convenience sample: three accounts gave 71% of silver to plat ZvT and ZvP (knowhow/corpus-coverage.md). Epic 27's weights address this. |
| A3 | Games are independent observations. | No | Games cluster by player. The rules count games (`n ≥ 20`, Kish effective size), not players. |
| A4 | 20 games give a precise enough league median. | No, below masters | Tier starts of the low leagues move by 0.5 to 1.5 tier widths when the players are resampled (F3). |
| A5 | Each metric improves steadily with skill; exceptions are noise. | Mostly | ρ with MMR 0.29 to 0.73; low leagues are often out of order (the drop rule hides it, F8). |
| A6 | One game's value reflects the player's skill. | Weakly | Within a league, a player's games agree little with each other: ICC 0.03 to 0.32 (F2). |
| A7 | The midpoint between two medians is the fair boundary. | Roughly | Lower leagues spread wider (larva missed Mid: robust SD 1.4 in gold, 0.7 in GM), so the even-odds boundary lies off the midpoint. Small next to F1 and F2. |
| A8 | Whether a game reaches a phase or milestone does not depend on the player's level. | No | Survivorship (F4). |
| A9 | The metric measures skill, not the game's course. | Early: yes. Late and SQ: no | Winners and losers differ (F5). |
| A10 | The multi page's value is comparable with the bands. | No | Pooled vs per-game medians (F6). |
| A11 | Pro tournament games measure the same as ladder games. | Doubtful | Other opponents, other format, 65% wins; released Zerg pro tier = 2 players (F10). |
| A12 | Old patches do not matter. | Mostly | Epic 27 S02: only Late larva and Late worker uptime moved; 8-worker games are now removed. |
| A13 | Choosing which keys to rate on the same data does not bias them. | Mildly violated | ρ's 95% range is about ±0.1 to 0.15 wide; the 0.30 cut decides by chance near it (F9). |

## 4. Findings

Severity: **High** changes what a player reads; **Medium** makes some ranks wrong or unstable; **Low** is a refinement.

### F1. "top p%" reads as a percentile but is not one (High)

The number is a linear position between two tier starts. Players and coaches read "top 10% plat" as "better than 90% of plat
players". Measured against the games of the league it names:

| Shown | Larva missed, Mid: really top … of that league's games | Spending gap, Mid: really top … |
|---|---|---|
| top 90% gold → top 10% gold | 51% → 49% | 53% → 43% |
| top 90% plat → top 10% plat | 56% → 42% | 57% → 41% |
| top 90% dia → top 10% dia | 53% → 39% | 61% → 39% |

A tier is narrow (0.3 to 0.7 robust SD), so the scale from 100 to 5 spreads a thin slice around the league median: 2 to 14% of
a league's games around its median read anything from "top 90%" to "top 5%". Rounding to steps of 5 adds a precision the data do
not have. The best tier borrows the width of the tier below, so anything a little beyond the pro median reads "top 5% pro".

### F2. One game is a weak signal (High for the single replay page)

Per league and phase: the median step between adjacent leagues, in robust standard deviations (IQR / 1.349) of the games inside
a league; ρ with MMR over ladder games; how often one game lands in its own league's tier; and the within-league ICC (how much of
the spread inside a league is the player rather than the game; 1 = every game of a player alike, 0 = pure game-to-game noise).

| Key | Step / SD | ρ with MMR | Own tier | Within one tier | ICC | Games for reliability 0.8 |
|---|---|---|---|---|---|---|
| spawned Early | 0.28 | +0.29 | 26% | 52% | 0.03 | 140 |
| spawned Mid | 0.66 | +0.67 | 41% | 78% | 0.14 | 24 |
| spawned Late | 0.44 | +0.50 | 39% | 66% | 0.08 | 49 |
| missed Early | 0.26 | −0.40 | 27% | 58% | 0.14 | 24 |
| missed Mid | 0.51 | −0.61 | 38% | 70% | 0.24 | 13 |
| missed Late | 0.38 | −0.45 | 33% | 57% | 0.13 | 27 |
| gap Early | 0.44 | −0.56 | 34% | 66% | 0.32 | 9 |
| gap Mid | 0.48 | −0.73 | 44% | 80% | 0.20 | 16 |
| gap Late | 0.53 | −0.64 | 48% | 82% | 0.26 | 12 |
| SQ (9 matchups) | 0.41–0.72 | +0.40 to +0.70 | 25–44% | 59–80% | −0.06 to 0.30 | 9 to ∞ |

"Games for reliability 0.8" (Spearman-Brown) is how many games a player needs before the average tells players of the same league
apart reliably. A rating of one game against the league ladder works better than that (the leagues differ more than players inside
one), but the "own tier" column shows the limit: two in three single games land in another league's tier.

Players with 10 or more games (7 or 8 players per key, so indicative only): the tier of the median of *n* random games of theirs
against the tier of all their games agrees for 35–41% at n = 1, 41–55% at n = 3, 49–63% at n = 5.

**Spawned larva in Early** carries almost no player signal (ICC 0.03, ρ +0.29, 95% range +0.18 to +0.39). It mostly reflects the
build order (hatchery or pool first), not macro skill.

### F3. Tier starts of the low leagues are unstable (Medium)

The standard error of a median is about 1.25 σ / √n. At n = 20 that is 0.28 σ; a tier start, the mean of two medians, has about
0.2 σ. Against tier widths of 0.26 to 0.72 σ that is 0.3 to 0.8 of a tier, before clustering by player makes it worse.

A bootstrap that resamples players (the whole released rule each round, 300 rounds) agrees:

| Key | Low leagues: kept in % of rounds / median shift of the tier start in tier widths | High leagues |
|---|---|---|
| missed Early | silver 61% / 1.47, gold 99% / 0.90, plat 89% / 0.38 | masters to pro: 0.11–0.18 |
| missed Mid | silver 65% / 1.17, gold 72% / 0.91, plat 71% / 0.43 | 0.07–0.30 |
| missed Late | silver 55% / 0.89, gold 44% / 0.47, plat 62% / 0.72 | 0.17–0.24 |
| gap Early | silver 58% / 1.01, gold 89% / 0.63 | 0.06–0.12 |
| spawned Late | gold 42% / 0.45, plat 78% / 0.46 | 0.17–0.19 |

Masters, GM and pro are stable (many players); silver to plat are not. The 95% range of the diamond median of spawned Mid
(6.65 to 7.93) is nearly two tier widths.

### F4. Survivorship in phases and milestones (High for Late and late milestones)

Share of each league's games that reach a phase (larva data):

| | Silver | Gold | Plat | Dia | Masters | GM | Pro |
|---|---|---|---|---|---|---|---|
| Mid (37 workers) | 63% | 72% | 63% | 68% | 79% | 81% | 92% |
| Late (67 workers) | 25% | 19% | 16% | 23% | 42% | 42% | 65% |

The Late medians of silver to plat describe the one game in five that reached 67 workers: the better games of those leagues. That
flattens the low end (spawned Late: silver 4.59, gold 4.52, plat 4.63) and gold is dropped in 58% of bootstrap rounds.

Milestones have the same problem, and the module already shows `k/n` for it. A Kaplan-Meier median (games that ended before the
milestone count as "not yet at the end time", not as missing) shows the size:

| Milestone | League | Reached | Median of games that reached it | Kaplan-Meier median |
|---|---|---|---|---|
| 66 drones | Silver | 27% | 10:00 | 15:50 |
| 66 drones | Diamond | 24% | 8:12 | 13:55 |
| 66 drones | Masters | 45% | 7:15 | 8:55 |
| 66 drones | Pro | 69% | 6:18 | 6:54 |
| 150 supply | Platinum | 17% | 11:47 | 16:04 |
| 100 supply | Silver | 50% | 8:23 | 9:17 |
| 44 drones | Diamond | 59% | 5:21 | 6:11 |

The survivors' times flatter the low leagues by up to 6 minutes, and the "aim for" time of a slow league is too early. Kaplan-Meier
assumes that a game ending is unrelated to the pace, which is not quite true (a slow player loses sooner), so even its median is
a little too early; but far less biased.

### F5. The game's outcome moves the values (High for Late and SQ)

Median of wins minus median of losses inside a league (released data; result from the replay):

| Key | Silver | Gold | Plat | Dia | Masters | GM | Pro |
|---|---|---|---|---|---|---|---|
| missed Early | +0.02 | +0.06 | −0.08 | 0.00 | +0.02 | +0.06 | −0.01 |
| missed Mid | −0.22 | +0.52 | +0.20 | +0.07 | +0.21 | +0.02 | −0.02 |
| missed Late | +1.09 | – | +1.07 | +1.07 | +0.18 | +0.34 | +0.71 |
| spawned Late | −0.16 | – | −0.56 | −1.04 | +0.06 | −0.34 | −0.13 |
| gap Late (s) | +14 | – | +2.4 | +5.4 | +1.5 | −0.7 | +0.7 |

Early values do not depend on the outcome; Late values do, and against intuition: winners look worse (they float larva while
ahead or maxed). A Late rank partly rates the game state. SQ: winners +1.5 (PvZ) to +11 (TvZ) SQ, with a league step of 5 to
12 SQ. Milestones: wins and losses mostly within 20 s of each other, small.

Win shares of the released corpus: ladder Zerg rows 46.8% (555 of 1,187; 2.2 standard errors below 50%); pro rows 64.7%
(278 of 430; tournaments keep the winners playing). Epic 27's S10 measures this per cell on the new corpus.

### F6. The multi page rates a different statistic than the bands (High for the multi page)

Bands: medians of per-game values. Multi page: Σ numerator / Σ denominator over the games, which weights long phases and
many-hatchery games more, and for skewed values (larva missed: many zeros, a long tail) lands above the median. For players with
4+ games (13 to 28 players per key):

| Key | Pooled minus median of games, in tier widths | Rated in another tier |
|---|---|---|
| spawned Early / Mid / Late | −0.32 / −0.32 / −0.76 | 60% / 40% / 76% |
| missed Early / Mid / Late | +0.77 / +0.36 / +0.16 | 57% / 31% / 38% |
| gap Early / Mid / Late | +0.22 / +0.19 / +0.25 | 28% / 27% / 33% |

Every key reads worse pooled. The T/P production windows have the same mismatch (bands: per-game medians; multi page: pooled
window sums). Milestones (median of games) and supply (pooled on both sides) are consistent.

### F7. Games are counted, players are what matters (Medium)

`n ≥ 20` (released) and the Kish effective size `(Σw)² / Σw²` ≥ 20 (Epic 27) both count games. Ten games of one player at the
10% cap count as ten observations, but they are one player's habits. With within-player correlation ICC, a cell's information is
nearer to the number of players: the design effect is `1 + (m − 1) × ICC` for m games per player. Released low cells: silver has
11 to 37 players for 30 to 119 games. The Zerg pro tier is 2 players: its bootstrap range is artificially narrow and it describes
Serral and Reynor, not "pro".

### F8. The drop-and-merge rule (Medium)

Walking down from pro and dropping a league that does not improve is a pre-test on noise: which of two close leagues survives
depends on sampling, and dropped leagues take their data with them. It also hides real non-monotonicity (survivorship makes Late
low leagues flat, F4). Isotonic regression (pool-adjacent-violators: merge out-of-order neighbours into their weighted average)
is the standard fix; a curve over MMR is better (section 5).

### F9. Choosing the rated keys on the same data (Low to Medium)

Cluster-bootstrap 95% ranges of ρ: spawned Early +0.18 to +0.39, missed Early −0.51 to −0.27, missed Late −0.61 to −0.25. A fixed
cut at |ρ| = 0.30 decides keys near it by chance and, because the same data then build the bands, makes the rated set look
slightly better than it will on new players. The larva keys were never held to the ρ rule (spawned Early would fail it).

### F10. The pro tier (Medium)

Tournament games against pros, in best-of series, are another population: harder opponents depress some values, and the
winners play more games (64.7% wins). Released Zerg pro = 2 players. Epic 27's four Zerg pros at a quarter each are better, but
"pro" stays a reference point rather than a tier with a spread.

### F11. Smaller points (Low)

- **Phases by worker count** make the windows differ in length by league; together with F4 this means "Late" is not the same
  game time for a silver and a pro player. That is a defensible choice (same economic stage) but should be stated next to the
  ranks.
- **Rates per hatchery** have a denominator the player chooses (macro hatcheries), so a strategy change moves the rate without a
  change in skill.
- **Many ranks on one page.** About 30 to 40 ranked cells per player make some extreme ranks by chance alone; a "top 5%" or
  "aim for" in one cell is weak evidence by itself.
- **Equal tier weights** (Epic 27) estimate the median of an even mix of tiers 1, 2 and 3, not of the league's real population.
  Deliberate, fine; say so in the report.
- **MMR noise and season limits.** One season's league limits for every replay, and MMR's own noise, move players across tier
  borders; second-order next to F2.

## 5. Suggestions

Ordered by value for effort. Each says what to change and how to check it.

### Now (cheap, fixes what players read)

1. **Make "top p%" honest.** Either (a) replace it with a real percentile of the league's games, computed from the weighted
   empirical distribution of the cell and stored per key as a few quantiles (p10, p25, p50, p75, p90): "better than 62% of plat
   games"; or (b) keep the league and drop the percent, with a coarse position (`low plat`, `plat`, `high plat` by the cell's
   tertiles). Check: the F1 table, redone, shows shown = measured.
2. **Rate the multi page by the median of the games** for larva, gap and production, as for milestones (or build the bands from
   the same pooled statistic). Check: the F6 table goes to about 0.
3. **Flag or drop the Late ranks** (larva and gap) until S10's balancing is in, and add the share of games that reached the phase
   to the band report. Check: the win-loss gap of F5 per key after balancing is under a quarter of a tier width.
4. **Milestone bands from Kaplan-Meier medians**, or rate "reached by time t" (for example the share of plat games with 44 drones
   by 6:00). Keep `k/n`. Check: league order holds and the "aim for" times move later for low leagues.

### Epic 27 (S04 to S07 and S10)

5. **One monotone curve over MMR instead of league-by-league medians.** Fit the median (and p25, p75) of each key against MMR with
   a monotone smoother (isotonic regression on MMR bins as the minimum; a monotone spline or quantile regression with smoothing
   as the better choice), on the weighted ladder games. Tier starts are then the curve's value at the MMR where each league starts
   (from MMR-Ranges), not midpoints between medians. Every game informs its neighbours, so low leagues gain stability, and no
   league is dropped by a pre-test. Pro stays a separate reference.
6. **Size cells by players.** Next to the Kish size of games, require a player-level effective size `1 / Σ s_p²` (s_p = a player's
   share of the cell's weight) of at least 20, and report both.
7. **Bootstrap the whole rule by players** (resample players, rerun everything, 500 rounds) and print each tier start's 95% range
   in tier widths. Accept a key when every range is under half a tier; otherwise merge or not rated. This makes S07's stability
   check (epic 3.4) concrete.
8. **Choose keys on one half, confirm on the other.** Split the players at random; a key is rated when the cluster-bootstrap
   lower bound of |ρ| is at least 0.20 and the monotone check holds in both halves. Apply the same rule to the Zerg larva keys
   (spawned Early would likely leave).
9. **Hold-out validation before release.** Keep 20% of players out of the band building. On them, with 5+ games each: Spearman
   between the rated league (median of their games) and their MMR, share rated within one tier of their MMR league, and a
   calibration table (rated tier against median MMR). Write the numbers into the before-and-after report of S04 and S07; they are
   the acceptance criteria.
10. **S10 as written** (wins and losses half the weight each where the gap matters), with SQ and the Late keys first in line.

### Later

11. **Rate against the player's own MMR.** The replay holds the player's MMR. The coaching question is "where am I weak compared
    with players at my rating", which needs percentiles at the player's MMR from the curve of suggestion 5 ("your larva missed is
    worse than 70% of games at 3,400 MMR"), not a guess of the league from one metric. It fits the measured fact that macro values
    cannot estimate MMR (about 500 MMR error) but can show gaps at a known MMR.
12. **One composite macro score.** Average the within-league z-scores (or percentiles) of the rated keys of a game. A sum of
    several weakly reliable items is more reliable than any one (Spearman-Brown), so the composite can carry the headline and the
    single keys become diagnostics. Check its ρ with MMR and its ICC against the single keys.
13. **Shrink the multi page value.** For a player with n games: league value + B × (player value − league value), with
    B = n × ICC / (1 + (n − 1) × ICC). With ICC 0.2 and 5 games B is 0.56; with 20 games 0.83. Show the rank only from a minimum
    number of games per key.

## 6. What this means for Epic 27

- S04 (first bands): add the bootstrap ranges (suggestion 7), the reach rates (F4) and the win shares (S10) to the before-and-after
  report; it is cheap and tells the maintainer which ranks to trust.
- S05 (more replays): count players per cell, not games. Diamond and below need more *players*; extra games of the same accounts
  help little (F7).
- S06 (outliers): judge a player by several games and several keys together; one key of one game is too noisy (F2) to call a
  player an outlier.
- S07 (final bands): use the hold-out numbers (suggestion 9) as the acceptance test, and the monotone curve (suggestion 5) if the
  league medians stay unstable.
- S09 (release): change the "top p%" text (suggestion 1) in the same release, so the new bands and their meaning arrive together;
  the changelog should say that ranks moved and why.

## 7. Reproduction and limits of this review

Scripts in `benchmark-data/tools/stat_review/` (Python 3, standard library only; they read the exports and
`benchmark-data/tmp/corpus-index.json`):

| Script | Section |
|---|---|
| `larva.py` | F2 (separation, ρ, own tier, ICC), F3 (median ranges) |
| `larva2.py` | F3 (bootstrap of the rule), F4 (reach rates), F5 (wins and losses), F6 (first pass) |
| `multi.py` | F6 (pooled vs median, in tier widths) |
| `mile.py` | F4 (Kaplan-Meier), F5 (milestones) |
| `sq.py` | F2 and F5 for SQ |
| `games.py` | F2 (consistency by number of games), F9 (ρ ranges) |
| `topp.py` | F1 |

Limits: the released corpus is old (2017 to 2026), Zerg-heavy for the larva keys, and its low leagues come from few accounts, so
the low-league numbers carry the same bias they describe. The T/P production keys were not analysed one by one; F6 applies to
them by construction, F2 and F5 most likely do (SQ, which they share, behaves the same). The consistency check of F2 and the
pooled check of F6 rest on 7 to 28 players. Rerun the scripts on the Epic 27 corpus once S05 is done.
